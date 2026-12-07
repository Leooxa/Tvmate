package com.tvmate.app

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Xtream Codes: server address, username and password. Live TV, films and series.
 *
 * References kept in [Channel.url]:
 * - live channel: its stream id ([Channel.id] is the same id, as before films and series existed)
 * - film: "streamId.ext" ([Channel.id] "m" + id)
 * - series: nothing; [Channel.seriesId] is the series id ([Channel.id] "s" + id). Its episodes
 *   are asked from the server when the series is opened ([episodes]).
 * - episode: "episodeId.ext" ([Channel.id] "e" + id)
 */
internal class XtreamSource(def: SourceDef, dir: File) : CachedSource(def, dir) {

    override val tag = "Xtream"
    override val channelsFile = File(dir, "xtream.json")

    /** The server address without the script names people often paste along with it. */
    private val base: String = def.url.trim()
        .substringBefore("/player_api.php")
        .substringBefore("/get.php")
        .substringBefore("/xmltv.php")
        .trimEnd('/')

    /** Live formats the account allows ("ts", "m3u8"); null when the server does not say. */
    @Volatile
    private var allowed: Set<String>? = null

    /** Channels that are being played with the other format because the first one failed. */
    private val switched: MutableSet<String> = ConcurrentHashMap.newKeySet()

    private val seriesInfoCache = ConcurrentHashMap<String, JSONObject>()
    private val detailsCache = ConcurrentHashMap<String, MediaDetails>()

    private fun encode(text: String): String = URLEncoder.encode(text, "UTF-8").replace("+", "%20")

    private fun apiUrl(script: String, extra: String = ""): String =
        "$base/$script?username=${encode(def.username)}&password=${encode(def.password)}$extra"

    private fun get(extra: String): String {
        val (code, body) = httpGet(apiUrl("player_api.php", extra), userAgent, extraHeaders)
        Log.d(tag, "player_api${extra.ifEmpty { " (account)" }} -> HTTP $code, ${body.length} characters")
        if (code == 401 || code == 403) throw SourceException("The server refused the login (HTTP $code)")
        if (code !in 200..299) throw SourceException("The server answered HTTP $code")
        return body.trim()
    }

    private fun getArray(action: String): JSONArray {
        val body = get("&action=$action")
        return try {
            JSONArray(body)
        } catch (e: Exception) {
            // Some panels answer {} or "" when a list is empty
            if (body.isEmpty() || body.startsWith("{")) return JSONArray()
            Log.w(tag, "Unexpected answer to $action: ${body.take(500)}")
            throw SourceException("The server sent an unexpected answer to $action")
        }
    }

    /**
     * Reads a list of the server object by object, keeping only [keys]. The film list of a big
     * server is far more than 50 MB of text: it must never be held in memory as a whole.
     */
    private fun stream(action: String, keys: Set<String>, each: (Map<String, String>) -> Unit) {
        var count = 0
        httpStream(apiUrl("player_api.php", "&action=$action")) { input ->
            XtreamCatalog.readArray(input, keys) { count++; each(it) }
        }
        Log.d(tag, "player_api&action=$action -> $count entries")
    }

    /** A list that may be missing on some servers: nothing instead of an error. */
    private fun optionalStream(action: String, keys: Set<String>, each: (Map<String, String>) -> Unit) {
        try {
            stream(action, keys, each)
        } catch (e: java.io.IOException) {
            Log.w(tag, "$action unavailable: ${e.message}")
        } catch (e: SourceException) {
            Log.w(tag, "$action unavailable: ${e.message}")
        } catch (e: IllegalStateException) {      // not JSON
            Log.w(tag, "$action unreadable: ${e.message}")
        }
    }

    /** Checks the login and returns the account details. */
    private fun account(): JSONObject {
        val body = get("")
        val info = try {
            JSONObject(body).optJSONObject("user_info")
        } catch (e: Exception) {
            Log.w(tag, "Unexpected account answer: ${body.take(500)}")
            null
        } ?: throw SourceException("This does not look like an Xtream Codes server")
        if (info.str("auth") == "0") throw SourceException("Wrong username or password")
        val status = info.str("status")
        if (status.isNotEmpty() && !status.equals("Active", ignoreCase = true)) {
            throw SourceException("Account status: $status")
        }
        val formats = info.optJSONArray("allowed_output_formats")
        if (formats != null) {
            allowed = List(formats.length()) { formats.optString(it).lowercase() }
                .filter { it == "ts" || it == "m3u8" }.toSet().ifEmpty { null }
        }
        return info
    }

    /** Category id to name, in the server's order. */
    private fun categories(action: String): List<Pair<String, String>> {
        val out = ArrayList<Pair<String, String>>()
        optionalStream(action, setOf("category_id", "category_name")) {
            out.add(it["category_id"].orEmpty().trim() to it["category_name"].orEmpty().trim())
        }
        return out
    }

    /**
     * Groups [items] (category id, num, channel) in the server's category order, sorted by "num"
     * inside a category, with names that are unique over all types.
     */
    private fun group(
        type: ContentType,
        cats: List<Pair<String, String>>,
        items: List<Triple<String, Long, Channel>>,
        used: MutableSet<String>
    ): List<Category> {
        val byCat = items.withIndex()
            .groupBy { it.value.first }
            .mapValues { (_, list) -> list.sortedWith(compareBy({ it.value.second }, { it.index })).map { it.value.third } }
        val out = ArrayList<Category>()
        val known = HashSet<String>()
        for ((id, name) in cats) {
            known.add(id)
            val list = byCat[id] ?: continue
            if (list.isNotEmpty()) out.add(Category(XtreamCatalog.uniqueName(name, type, used), list, type))
        }
        val rest = byCat.filterKeys { it !in known }.values.flatten()
        if (rest.isNotEmpty()) out.add(Category(XtreamCatalog.uniqueName("Other", type, used), rest, type))
        return out
    }

    private fun fetch(): List<Category> {
        val used = HashSet<String>()

        val liveCats = categories("get_live_categories")
        val live = ArrayList<Triple<String, Long, Channel>>()
        stream("get_live_streams", setOf("stream_id", "category_id", "num", "name", "stream_icon", "epg_channel_id")) { m ->
            val s = Fields(m)
            val streamId = s.str("stream_id")
            if (streamId.isEmpty()) return@stream
            val num = s.str("num").toLongOrNull()
            live.add(
                Triple(
                    s.str("category_id"), num ?: Long.MAX_VALUE,
                    Channel(
                        name = s.str("name").ifEmpty { "Channel ${live.size + 1}" },
                        url = streamId,
                        id = streamId,
                        logo = s.str("stream_icon").ifEmpty { null },
                        number = num?.toInt() ?: (live.size + 1),
                        tvgId = s.str("epg_channel_id").ifEmpty { null }
                    )
                )
            )
        }

        val movieCats = categories("get_vod_categories")
        val movies = ArrayList<Triple<String, Long, Channel>>()
        optionalStream(
            "get_vod_streams",
            setOf("stream_id", "category_id", "num", "name", "stream_icon", "rating", "container_extension")
        ) { m ->
            val s = Fields(m)
            val streamId = s.str("stream_id")
            if (streamId.isEmpty()) return@optionalStream
            val ext = s.str("container_extension").ifEmpty { "mp4" }
            val num = s.str("num").toLongOrNull()
            movies.add(
                Triple(
                    s.str("category_id"), num ?: Long.MAX_VALUE,
                    Channel(
                        name = s.str("name").ifEmpty { "Movie ${movies.size + 1}" },
                        url = "$streamId.$ext",
                        id = "m$streamId",
                        logo = s.str("stream_icon").ifEmpty { null },
                        number = num?.toInt() ?: (movies.size + 1),
                        type = ContentType.MOVIE,
                        rating = XtreamCatalog.ratingText(s.str("rating"))
                    )
                )
            )
        }

        val seriesCats = categories("get_series_categories")
        val series = ArrayList<Triple<String, Long, Channel>>()
        optionalStream("get_series", setOf("series_id", "category_id", "num", "name", "cover", "rating")) { m ->
            val s = Fields(m)
            val seriesId = s.str("series_id")
            if (seriesId.isEmpty()) return@optionalStream
            val name = s.str("name").ifEmpty { "Series ${series.size + 1}" }
            val num = s.str("num").toLongOrNull()
            series.add(
                Triple(
                    s.str("category_id"), num ?: Long.MAX_VALUE,
                    Channel(
                        name = name,
                        url = "",
                        id = "s$seriesId",
                        logo = s.str("cover").ifEmpty { null },
                        number = num?.toInt() ?: (series.size + 1),
                        type = ContentType.SERIES,
                        rating = XtreamCatalog.ratingText(s.str("rating")),
                        seriesId = seriesId,
                        seriesName = name
                    )
                )
            )
        }

        val result = group(ContentType.LIVE, liveCats, live, used) +
                group(ContentType.MOVIE, movieCats, movies, used) +
                group(ContentType.SERIES, seriesCats, series, used)
        Log.d(tag, "Loaded ${live.size} live channels, ${movies.size} movies, ${series.size} series")
        if (result.isEmpty()) throw SourceException("The account has no channels, movies or series")
        return result
    }

    override fun download(): List<Category> {
        account()
        val result = fetch()
        // Written piece by piece: with every film of the server the list is tens of MB
        val tmp = File(channelsFile.path + ".tmp")
        try {
            channelsFile.parentFile?.mkdirs()
            android.util.JsonWriter(tmp.bufferedWriter(Charsets.UTF_8)).use { w ->
                w.beginObject()
                w.name("allowed").beginArray()
                allowed?.forEach { w.value(it) }
                w.endArray()
                w.name("categories")
                writeCategories(w, result)
                w.endObject()
            }
            if (!tmp.renameTo(channelsFile)) {
                channelsFile.delete()
                tmp.renameTo(channelsFile)
            }
        } catch (e: Exception) {
            // The list was downloaded fine: show it even if it could not be saved
            Log.e(tag, "Could not save the channel list", e)
            tmp.delete()
        }
        return result
    }

    override fun readSaved(): List<Category> = try {
        if (!channelsFile.exists()) emptyList()
        else android.util.JsonReader(channelsFile.bufferedReader(Charsets.UTF_8)).use { r ->
            var result: List<Category> = emptyList()
            var hasAllowed = false
            r.beginObject()
            while (r.hasNext()) {
                when (r.nextName()) {
                    "allowed" -> {
                        hasAllowed = true
                        val list = ArrayList<String>()
                        r.beginArray()
                        while (r.hasNext()) list.add(r.nextString())
                        r.endArray()
                        if (allowed == null) allowed = list.toSet().ifEmpty { null }
                    }
                    "categories" -> result = readCategories(r)
                    else -> r.skipValue()
                }
            }
            r.endObject()
            // Lists saved before films and series were loaded: download again to get them
            if (hasAllowed) result else emptyList()
        }
    } catch (e: Exception) {
        Log.e(tag, "Saved channel list unreadable", e)
        emptyList()
    }

    override suspend fun testConnection(): String = withContext(Dispatchers.IO) {
        try {
            val info = account()
            val list = fetch()
            fun count(t: ContentType) = list.filter { it.type == t }.sumOf { it.channels.size }
            val expires = info.str("exp_date").toLongOrNull()
                ?.let { SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(Date(it * 1000)) }
                ?: "no expiry date"
            val connections = info.str("max_connections").ifEmpty { "?" }
            "OK: ${count(ContentType.LIVE)} live channels, ${count(ContentType.MOVIE)} movies, " +
                    "${count(ContentType.SERIES)} series. Account ${info.str("status").ifEmpty { "active" }}, " +
                    "expires: $expires, connections allowed: $connections"
        } catch (e: Exception) {
            throw SourceException(describeError(e))
        }
    }

    /** The live format to try first: the one chosen in Settings, unless the account does not allow it. */
    private fun liveFormat(): String {
        val wanted = StreamFormat.ext
        val ok = allowed
        return if (ok == null || wanted in ok) wanted else ok.first()
    }

    override suspend fun streamUrl(channel: Channel): StreamRequest {
        val user = encode(def.username)
        val pass = encode(def.password)
        return when (channel.type) {
            ContentType.LIVE -> {
                val first = liveFormat()
                val format = if (channel.id in switched) (if (first == "ts") "m3u8" else "ts") else first
                StreamRequest(
                    url = "$base/live/$user/$pass/${channel.url}.$format",
                    userAgent = userAgent,
                    headers = extraHeaders,
                    isHls = format == "m3u8"
                )
            }
            ContentType.MOVIE -> StreamRequest("$base/movie/$user/$pass/${channel.url}", userAgent, extraHeaders)
            ContentType.SERIES -> {
                if (channel.url.isEmpty()) throw SourceException("Open the series to choose an episode")
                StreamRequest("$base/series/$user/$pass/${channel.url}", userAgent, extraHeaders)
            }
        }
    }

    /** One live format failed: try the other one. False once both have been tried. */
    override fun useFallback(channel: Channel): Boolean {
        if (channel.type != ContentType.LIVE) return false
        return if (switched.add(channel.id)) true
        else {
            switched.remove(channel.id)
            false
        }
    }

    private fun seriesInfo(seriesId: String): JSONObject? {
        seriesInfoCache[seriesId]?.let { return it }
        val body = get("&action=get_series_info&series_id=${encode(seriesId)}")
        val json = try { JSONObject(body) } catch (_: Exception) { return null }
        seriesInfoCache[seriesId] = json
        return json
    }

    override suspend fun details(channel: Channel): MediaDetails? = withContext(Dispatchers.IO) {
        val key = when (channel.type) {
            ContentType.MOVIE -> channel.id
            ContentType.SERIES -> "s" + (channel.seriesId ?: return@withContext null)
            else -> return@withContext null
        }
        detailsCache[key]?.let { return@withContext it }
        try {
            val json = when (channel.type) {
                ContentType.MOVIE -> JSONObject(get("&action=get_vod_info&vod_id=${channel.url.substringBefore('.')}"))
                else -> seriesInfo(channel.seriesId!!)
            } ?: return@withContext null
            val details = xtreamDetails(json, channel) ?: return@withContext null
            detailsCache[key] = details
            details
        } catch (e: Exception) {
            Log.w(tag, "Details unavailable: ${e.message}")
            null
        }
    }

    override suspend fun episodes(series: Channel): List<Channel>? = withContext(Dispatchers.IO) {
        val seriesId = series.seriesId ?: return@withContext null
        val json = try { seriesInfo(seriesId) } catch (e: Exception) {
            Log.w(tag, "Episodes unavailable: ${e.message}")
            null
        } ?: return@withContext null
        val seasons = json.optJSONObject("episodes") ?: return@withContext emptyList<Channel>()
        val out = ArrayList<Pair<Pair<Int, Int>, Channel>>()
        seasons.keys().forEach { seasonKey ->
            val list = seasons.optJSONArray(seasonKey) ?: return@forEach
            for (i in 0 until list.length()) {
                val e = list.optJSONObject(i) ?: continue
                val id = e.str("id")
                if (id.isEmpty()) continue
                val season = e.str("season").toIntOrNull() ?: seasonKey.toIntOrNull() ?: 0
                val number = e.str("episode_num").toIntOrNull() ?: (i + 1)
                val title = e.str("title")
                val code = String.format(Locale.US, "S%02dE%02d", season, number)
                val name = if (Regex("S\\d+\\s*E\\d+", RegexOption.IGNORE_CASE).containsMatchIn(title)) title
                else "$code - ${title.ifEmpty { "Episode $number" }}"
                val ext = e.str("container_extension").ifEmpty { "mp4" }
                out.add(
                    (season to number) to Channel(
                        name = name,
                        url = "$id.$ext",
                        id = "e$id",
                        logo = series.logo,
                        number = number,
                        type = ContentType.SERIES,
                        rating = series.rating,
                        seriesId = seriesId,
                        seriesName = series.seriesName ?: series.name
                    )
                )
            }
        }
        out.sortedWith(compareBy({ it.first.first }, { it.first.second })).map { it.second }
    }

    override fun guideUrl(): String = super.guideUrl() ?: apiUrl("xmltv.php")

    /** The values of one streamed list entry, read like a JSON object. */
    private class Fields(private val m: Map<String, String>) {
        fun str(key: String): String = m[key]?.trim().orEmpty()
    }

    /** The server refused get_short_epg: do not ask again for every channel. */
    @Volatile
    private var shortEpgRefused = false

    override suspend fun shortEpg(channel: Channel): List<Programme> = withContext(Dispatchers.IO) {
        if (shortEpgRefused || channel.type != ContentType.LIVE) return@withContext emptyList<Programme>()
        val body = try {
            get("&action=get_short_epg&stream_id=${encode(channel.url)}&limit=10")
        } catch (e: SourceException) {
            if (e.message.orEmpty().contains("refused")) {
                shortEpgRefused = true
                Log.w(tag, "The server refuses the short guide; not asking again")
            }
            return@withContext emptyList<Programme>()
        }
        val list = try { JSONObject(body).optJSONArray("epg_listings") } catch (_: Exception) { null }
            ?: return@withContext emptyList<Programme>()
        val result = ArrayList<Programme>()
        for (i in 0 until list.length()) {
            val p = list.optJSONObject(i) ?: continue
            val start = (p.str("start_timestamp").toLongOrNull() ?: continue) * 1000
            val stop = (p.str("stop_timestamp").toLongOrNull() ?: continue) * 1000
            val title = decode(p.str("title"))
            if (title.isNotEmpty() && stop > start) {
                result.add(Programme(start, stop, title, decode(p.str("description")).ifEmpty { null }))
            }
        }
        result.sortedBy { it.start }
    }

    /** Titles and descriptions of the short guide are Base64. */
    private fun decode(text: String): String = try {
        String(Base64.decode(text, Base64.DEFAULT), Charsets.UTF_8).trim()
    } catch (_: Exception) {
        text
    }
}
