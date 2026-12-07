package com.tvmate.app

import android.util.JsonReader
import android.util.JsonToken
import android.util.Log
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.File
import java.io.InputStream
import java.io.InputStreamReader
import java.net.URLEncoder

/**
 * An M3U link of an Xtream Codes server ("…/get.php?username=…&password=…").
 * Such a playlist often has no groups at all, so the categories and their order
 * come from the same server's player_api.php.
 */
internal class XtreamLink private constructor(
    private val base: String,
    private val username: String,
    private val password: String
) {
    private fun encode(text: String): String = URLEncoder.encode(text, "UTF-8").replace("+", "%20")

    fun api(extra: String): String =
        "$base/player_api.php?username=${encode(username)}&password=${encode(password)}$extra"

    /** A live stream in the given format ("ts" or "m3u8"). */
    fun live(streamId: String, ext: String): String =
        "$base/live/${encode(username)}/${encode(password)}/$streamId.$ext"

    /** The server's XMLTV guide. */
    fun guide(): String = "$base/xmltv.php?username=${encode(username)}&password=${encode(password)}"

    companion object {
        fun parse(url: String): XtreamLink? {
            val text = url.trim()
            val parsed = text.toHttpUrlOrNull() ?: return null
            if (!parsed.encodedPath.endsWith("/get.php")) return null
            val user = parsed.queryParameter("username")?.takeIf { it.isNotEmpty() } ?: return null
            val pass = parsed.queryParameter("password")?.takeIf { it.isNotEmpty() } ?: return null
            return XtreamLink(text.substringBefore("/get.php"), user, pass)
        }
    }
}

/** Description, cast, picture… from a get_vod_info / get_series_info answer. */
internal fun xtreamDetails(json: org.json.JSONObject, channel: Channel): MediaDetails? {
    val info = json.optJSONObject("info") ?: return null
    fun first(vararg keys: String): String =
        keys.asSequence().map { info.str(it) }.firstOrNull { it.isNotEmpty() } ?: ""
    val backdrop = info.optJSONArray("backdrop_path")?.optString(0)?.takeIf { it.startsWith("http") }
        ?: info.str("backdrop_path").takeIf { it.startsWith("http") }
    val secs = info.optLong("duration_secs", 0L)
    val minutes = if (secs > 0) secs / 60 else first("episode_run_time").toLongOrNull() ?: 0L
    val duration = when {
        minutes <= 0 -> ""
        minutes < 60 -> "${minutes}m"
        else -> "${minutes / 60}h ${minutes % 60}m"
    }
    return MediaDetails(
        title = first("name", "o_name").ifEmpty { channel.seriesName ?: channel.name },
        plot = first("plot", "description"),
        cast = first("cast", "actors"),
        director = first("director"),
        genre = first("genre"),
        year = first("releasedate", "releaseDate", "release_date").take(4),
        duration = duration,
        rating = XtreamCatalog.ratingText(first("rating")) ?: channel.rating ?: "",
        backdrop = backdrop,
        poster = first("movie_image", "cover_big", "cover").ifEmpty { null }
    )
}

/**
 * The server's categories (in the server's order) and where every live stream, film and series
 * belongs. Saved as a small text file next to the playlist and used to group it:
 * categories in the server's order, TV first, then films, then series; inside a category the
 * entries are sorted by the server's "num", exactly like the server's own lists.
 */
internal class XtreamCatalog private constructor(
    private val categories: Map<ContentType, List<Pair<String, String>>>,   // id to name, server order
    private val live: Map<String, Place>,
    private val movies: Map<String, Place>,
    private val series: Map<String, Place>,
    private val seriesByName: Map<String, List<String>>,
    private val episodeSeries: Map<String, String>
) {
    /** Where one item sits: its category, its "num" and its position in the server's list. */
    private class Place(
        val categoryId: String,
        val num: Long,
        val order: Int,
        val icon: String?,
        val rating: String? = null,
        val name: String? = null
    )

    private class Entry(val num: Long, val order: Int, val index: Int, val channel: Channel)

    /** Groups the playlist's channels (in playlist order) into the server's categories. */
    fun group(channels: List<Channel>): List<Category> {
        val buckets = HashMap<Pair<ContentType, String>, MutableList<Entry>>()
        var unmatched = 0
        channels.forEachIndexed { index, channel ->
            val (kind, streamId) = streamRef(channel.url)
            val type: ContentType
            val place: Place?
            var seriesId: String? = null
            when (kind) {
                "movie" -> {
                    type = ContentType.MOVIE
                    place = movies[streamId]
                }
                "series" -> {
                    type = ContentType.SERIES
                    seriesId = episodeSeries[streamId] ?: seriesIdByName(channel.name)
                    place = seriesId?.let { series[it] }
                    if (place == null) seriesId = null
                }
                else -> {
                    type = ContentType.LIVE
                    place = live[streamId]
                }
            }
            if (place == null) unmatched++
            val withType = channel.copy(
                type = type,
                logo = channel.logo ?: place?.icon,
                rating = place?.rating,
                seriesId = seriesId,
                seriesName = if (seriesId != null) place?.name else null
            )
            buckets.getOrPut(type to (place?.categoryId ?: OTHER)) { mutableListOf() }
                .add(Entry(place?.num ?: Long.MAX_VALUE, place?.order ?: Int.MAX_VALUE, index, withType))
        }
        if (unmatched > 0) Log.w(TAG, "$unmatched playlist entries are not in the server's lists")

        val used = HashSet<String>()
        val result = ArrayList<Category>()
        for (type in TYPE_ORDER) {
            val ids = categories[type].orEmpty() + (OTHER to "Other")
            for ((id, name) in ids) {
                val entries = buckets.remove(type to id) ?: continue
                if (entries.isEmpty()) continue
                entries.sortWith(compareBy<Entry>({ it.num }, { it.order }, { it.index }))
                result.add(Category(uniqueName(name, type, used), entries.map { it.channel }, type))
            }
        }
        // Categories a stream names that the category list does not have
        for ((key, entries) in buckets) {
            entries.sortWith(compareBy<Entry>({ it.num }, { it.order }, { it.index }))
            result.add(Category(uniqueName("Other", key.first, used), entries.map { it.channel }, key.first))
        }
        Log.d(TAG, "Grouped ${channels.size} entries into ${result.size} categories")
        return result
    }

    /**
     * An episode's playlist name starts with its series' name followed by " S01 " (for example
     * "Bad Monkey (2024) S01 Bad Monkey (2024) - S01E01 - …"). Every such place is tried, so a series
     * name that itself contains " S1 " is still found.
     */
    private fun seriesIdByName(name: String): String? {
        for (m in SEASON.findAll(name)) {
            val ids = seriesByName[name.substring(0, m.range.first).trim()]
            if (ids != null) return ids.first()
        }
        return seriesByName[name.trim()]?.first()
    }

    companion object {
        private const val TAG = "XtreamCatalog"
        private const val HEADER = "#XTCATALOG 1"
        private const val OTHER = ""
        private val SEASON = Regex(" S\\d+ ")
        private val TYPE_ORDER = listOf(ContentType.LIVE, ContentType.MOVIE, ContentType.SERIES)
        private val TYPE_CODE = mapOf(ContentType.LIVE to "L", ContentType.MOVIE to "M", ContentType.SERIES to "S")

        /** "movie" / "series" / "live" and the stream id from a playlist link. */
        fun streamRef(url: String): Pair<String, String> {
            val path = url.substringAfter("://", url).substringAfter('/', "")
                .substringBefore('?').substringBefore('#')
            val parts = path.split('/').filter { it.isNotEmpty() }
            val kind = when (parts.firstOrNull()?.lowercase()) {
                "movie" -> "movie"
                "series" -> "series"
                else -> "live"
            }
            return kind to (parts.lastOrNull()?.substringBefore('.') ?: "")
        }

        /** "7" -> "7.0", "6.33" -> "6.3"; nothing for 0 or no rating. */
        fun ratingText(raw: String): String? {
            val v = raw.trim().replace(',', '.').toDoubleOrNull() ?: return null
            if (v <= 0.0) return null
            return String.format(java.util.Locale.US, "%.1f", v)
        }

        fun uniqueName(name: String, type: ContentType, used: MutableSet<String>): String {
            var n = name.trim().ifEmpty { "Other" }
            if (n == "All channels" || n == "★ Favourites") n = "$n (server)"
            if (used.add(n)) return n
            val label = when (type) {
                ContentType.LIVE -> "TV"
                ContentType.MOVIE -> "Movies"
                ContentType.SERIES -> "Series"
            }
            val typed = "$n · $label"
            if (used.add(typed)) return typed
            var i = 2
            while (!used.add("$typed ($i)")) i++
            return "$typed ($i)"
        }

        private fun clean(text: String?): String =
            text.orEmpty().replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim()

        // ── Download ──

        /**
         * Reads the server's lists and writes them to [target].
         * [get] opens one link and hands its answer to the reader; it throws when that fails.
         */
        fun download(link: XtreamLink, target: File, get: (String, (InputStream) -> Unit) -> Unit) {
            val out = StringBuilder(HEADER).append('\n')
            for ((type, action) in listOf(
                ContentType.LIVE to "get_live_categories",
                ContentType.MOVIE to "get_vod_categories",
                ContentType.SERIES to "get_series_categories"
            )) {
                var count = 0
                get(link.api("&action=$action")) { input ->
                    readArray(input, setOf("category_id", "category_name")) { o ->
                        val id = clean(o["category_id"])
                        out.append("C\t").append(TYPE_CODE[type]).append('\t').append(id).append('\t')
                            .append(clean(o["category_name"])).append('\n')
                        count++
                    }
                }
                Log.d(TAG, "$action: $count")
            }

            val streamKeys = setOf("stream_id", "category_id", "num", "stream_icon", "rating")
            for ((code, action) in listOf("L" to "get_live_streams", "M" to "get_vod_streams")) {
                var count = 0
                get(link.api("&action=$action")) { input ->
                    readArray(input, streamKeys) { o ->
                        val id = clean(o["stream_id"])
                        if (id.isNotEmpty()) {
                            out.append(code).append('\t').append(id).append('\t').append(clean(o["category_id"]))
                                .append('\t').append(clean(o["num"])).append('\t').append(clean(o["stream_icon"]))
                                .append('\t').append(clean(o["rating"])).append('\n')
                            count++
                        }
                    }
                }
                Log.d(TAG, "$action: $count")
            }

            val names = HashMap<String, MutableList<String>>()
            get(link.api("&action=get_series")) { input ->
                readArray(input, setOf("series_id", "category_id", "num", "cover", "name", "rating")) { o ->
                    val id = clean(o["series_id"])
                    if (id.isNotEmpty()) {
                        val name = clean(o["name"])
                        out.append("R\t").append(id).append('\t').append(clean(o["category_id"]))
                            .append('\t').append(clean(o["num"])).append('\t').append(clean(o["cover"]))
                            .append('\t').append(name).append('\t').append(clean(o["rating"])).append('\n')
                        names.getOrPut(name) { mutableListOf() }.add(id)
                    }
                }
            }

            // Series that share a name: the playlist name can not tell them apart, so their
            // episodes are looked up one by one.
            for ((name, ids) in names) {
                if (ids.size < 2) continue
                for (id in ids) {
                    try {
                        get(link.api("&action=get_series_info&series_id=$id")) { input ->
                            readEpisodeIds(input) { episodeId ->
                                out.append("E\t").append(episodeId).append('\t').append(id).append('\n')
                            }
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Episodes of \"$name\" ($id) unavailable: ${e.message}")
                    }
                }
            }

            target.parentFile?.mkdirs()
            target.writeText(out.toString())
        }

        /** Calls [each] with the wanted fields of every object of a JSON array (anything else is skipped). */
        fun readArray(input: InputStream, keys: Set<String>, each: (Map<String, String>) -> Unit) {
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { r ->
                if (r.peek() != JsonToken.BEGIN_ARRAY) {
                    r.skipValue()      // an empty list is sometimes sent as {}
                    return
                }
                r.beginArray()
                while (r.hasNext()) {
                    if (r.peek() != JsonToken.BEGIN_OBJECT) { r.skipValue(); continue }
                    val values = HashMap<String, String>()
                    r.beginObject()
                    while (r.hasNext()) {
                        val key = r.nextName()
                        when {
                            key !in keys -> r.skipValue()
                            r.peek() == JsonToken.STRING || r.peek() == JsonToken.NUMBER -> values[key] = r.nextString()
                            else -> r.skipValue()
                        }
                    }
                    r.endObject()
                    each(values)
                }
                r.endArray()
            }
        }

        /** The ids of all episodes in a get_series_info answer ("episodes" is an object or an array). */
        private fun readEpisodeIds(input: InputStream, each: (String) -> Unit) {
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { r ->
                if (r.peek() != JsonToken.BEGIN_OBJECT) { r.skipValue(); return }
                r.beginObject()
                while (r.hasNext()) {
                    if (r.nextName() != "episodes") { r.skipValue(); continue }
                    when (r.peek()) {
                        JsonToken.BEGIN_OBJECT -> {
                            r.beginObject()
                            while (r.hasNext()) { r.nextName(); readEpisodeList(r, each) }
                            r.endObject()
                        }
                        JsonToken.BEGIN_ARRAY -> {
                            r.beginArray()
                            while (r.hasNext()) readEpisodeList(r, each)
                            r.endArray()
                        }
                        else -> r.skipValue()
                    }
                }
                r.endObject()
            }
        }

        /** One season (an array of episodes) or a single episode object. */
        private fun readEpisodeList(r: JsonReader, each: (String) -> Unit) {
            when (r.peek()) {
                JsonToken.BEGIN_ARRAY -> {
                    r.beginArray()
                    while (r.hasNext()) readEpisodeList(r, each)
                    r.endArray()
                }
                JsonToken.BEGIN_OBJECT -> {
                    r.beginObject()
                    while (r.hasNext()) {
                        if (r.nextName() == "id" && (r.peek() == JsonToken.STRING || r.peek() == JsonToken.NUMBER)) {
                            r.nextString().trim().takeIf { it.isNotEmpty() }?.let(each)
                        } else {
                            r.skipValue()
                        }
                    }
                    r.endObject()
                }
                else -> r.skipValue()
            }
        }

        // ── Saved copy ──

        /** The saved catalog, or null when it is missing or unreadable. */
        fun read(file: File): XtreamCatalog? = try {
            if (!file.exists()) null
            else file.bufferedReader().useLines { lines -> parse(lines) }
        } catch (e: Exception) {
            Log.e(TAG, "Saved catalog unreadable", e)
            null
        }

        private fun parse(lines: Sequence<String>): XtreamCatalog? {
            val it = lines.iterator()
            if (!it.hasNext() || it.next() != HEADER) return null
            val categories = HashMap<ContentType, MutableList<Pair<String, String>>>()
            val live = HashMap<String, Place>()
            val movies = HashMap<String, Place>()
            val series = HashMap<String, Place>()
            val seriesByName = HashMap<String, MutableList<String>>()
            val episodeSeries = HashMap<String, String>()
            val codeType = TYPE_CODE.entries.associate { (k, v) -> v to k }
            var order = 0
            while (it.hasNext()) {
                val f = it.next().split('\t')
                order++
                when (f[0]) {
                    "C" -> if (f.size >= 4) {
                        val type = codeType[f[1]] ?: continue
                        categories.getOrPut(type) { mutableListOf() }.add(f[2] to f[3])
                    }
                    "L", "M" -> if (f.size >= 5) {
                        val place = Place(
                            f[2], f[3].toLongOrNull() ?: Long.MAX_VALUE, order, f[4].ifEmpty { null },
                            rating = f.getOrNull(5)?.let(::ratingText)
                        )
                        (if (f[0] == "L") live else movies)[f[1]] = place
                    }
                    "R" -> if (f.size >= 6) {
                        series[f[1]] = Place(
                            f[2], f[3].toLongOrNull() ?: Long.MAX_VALUE, order, f[4].ifEmpty { null },
                            rating = f.getOrNull(6)?.let(::ratingText), name = f[5]
                        )
                        seriesByName.getOrPut(f[5]) { mutableListOf() }.add(f[1])
                    }
                    "E" -> if (f.size >= 3) episodeSeries[f[1]] = f[2]
                }
            }
            if (categories.isEmpty()) return null
            return XtreamCatalog(categories, live, movies, series, seriesByName, episodeSeries)
        }
    }
}
