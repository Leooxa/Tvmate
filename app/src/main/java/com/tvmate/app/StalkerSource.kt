package com.tvmate.app

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

/**
 * Stalker / MAG portal: portal address and MAC address. Live TV only for now.
 * A channel's reference is its "cmd"; a fresh link is created every time it is played.
 * Portals differ, so the answers are logged (filter logcat by "Stalker").
 */
internal class StalkerSource(def: SourceDef, dir: File) : CachedSource(def, dir) {

    override val tag = "Stalker"
    override val channelsFile = File(dir, "stalker.json")

    override val defaultAgent: String
        get() = "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) " +
                "MAG200 stbapp ver: 2 rev: 250 Safari/533.3"

    private val mac = def.mac.trim().uppercase()

    /** "http://host/stalker_portal/c/" -> "http://host/stalker_portal" */
    private val root: String = def.url.trim()
        .substringBefore('?')
        .removeSuffix("index.html")
        .trimEnd('/')
        .removeSuffix("/portal.php")
        .removeSuffix("/server/load.php")
        .removeSuffix("/c")
        .trimEnd('/')

    private val origin: String = root.substringBefore("://") + "://" + root.substringAfter("://").substringBefore('/')

    private class Session(val api: String, val token: String)

    @Volatile
    private var session: Session? = null

    /** Channels whose link is opened as HLS because the plain way failed. */
    private val asHls: MutableSet<String> = ConcurrentHashMap.newKeySet()

    private class AuthExpired(message: String) : Exception(message)

    private fun encode(text: String): String = URLEncoder.encode(text, "UTF-8").replace("+", "%20")

    private fun portalHeaders(token: String?): Map<String, String> {
        val headers = LinkedHashMap<String, String>()
        headers["Cookie"] = "mac=$mac; stb_lang=en; timezone=Europe/Paris"
        headers["X-User-Agent"] = "Model: MAG270; Link: WiFi"
        headers["Referer"] = "$root/c/"
        if (!token.isNullOrEmpty()) headers["Authorization"] = "Bearer $token"
        headers.putAll(extraHeaders)
        return headers
    }

    /** Log line without the token, the account details and the MAC address. */
    private fun safe(text: String): String = text
        .take(4000)
        .replace(Regex("\"(token|login|password|play_token)\"\\s*:\\s*\"[^\"]*\""), "\"$1\":\"***\"")
        .replace(Regex("(play_token|token|password)=[^&\\s\"]+"), "$1=***")
        .replace(mac, "**MAC**", ignoreCase = true)
        .take(1200)

    /** One portal call. Returns the "js" part of the answer. */
    private fun request(api: String, query: String, token: String?): Any {
        val (code, body) = httpGet("$api?$query&JsHttpRequest=1-xml", userAgent, portalHeaders(token))
        val name = "${api.removePrefix(origin)} ${query.substringBefore("&cmd=")}"
        Log.d(tag, "$name -> HTTP $code: ${safe(body)}")
        if (code == 401 || code == 403) throw AuthExpired("The portal refused access (HTTP $code)")
        if (code !in 200..299) throw SourceException("The portal answered HTTP $code")
        if (body.contains("Authorization failed", ignoreCase = true)) {
            throw AuthExpired("The portal says: authorization failed. Check the MAC address.")
        }
        val json = try {
            JSONObject(body.substring(body.indexOf('{').coerceAtLeast(0)))
        } catch (e: Exception) {
            throw SourceException("The portal sent an answer that is not JSON: ${safe(body).take(150)}")
        }
        return json.opt("js") ?: throw SourceException("The portal answer has no data")
    }

    /** Handshake on the first address that answers, then the profile call portals expect. */
    private fun connect(): Session {
        val candidates = linkedSetOf(
            "$root/portal.php",
            "$root/server/load.php",
            "$origin/portal.php",
            "$origin/stalker_portal/server/load.php"
        )
        var failure: Exception? = null
        for (api in candidates) {
            try {
                val js = request(api, "type=stb&action=handshake&token=", null)
                val token = (js as? JSONObject)?.str("token").orEmpty()
                if (token.isEmpty()) throw SourceException("The portal gave no token")
                try {
                    // The same details a MAG270 (and TiviMate) sends: some portals only give the
                    // account's current stream links after a profile call that looks like a real box
                    val ver = "ImageDescription: 0.2.18-r22-pub-270; ImageDate: Tue Dec 19 11:33:53 EET 2017; " +
                            "PORTAL version: 5.6.1; API Version: JS API version: 328; STB API version: 134; " +
                            "Player Engine version: 0x566"
                    val profile = request(
                        api,
                        "type=stb&action=get_profile&hd=1&ver=${encode(ver)}&num_banks=2&stb_type=MAG270" +
                                "&client_type=STB&image_version=218&video_out=hdmi&auth_second_step=1" +
                                "&hw_version=1.7-BD-00&not_valid_token=0",
                        token
                    ) as? JSONObject
                    val blocked = profile?.str("block_msg").orEmpty()
                    if (blocked.isNotEmpty()) Log.w(tag, "Portal message: $blocked")
                } catch (e: Exception) {
                    Log.w(tag, "get_profile failed: ${e.message}")
                }
                return Session(api, token).also { session = it }
            } catch (e: Exception) {
                Log.w(tag, "No handshake at ${api.removePrefix(origin)}: ${e.message}")
                if (failure == null || e is AuthExpired) failure = e
            }
        }
        throw SourceException("Could not connect to the portal. ${failure?.message ?: ""}")
    }

    /** A call with the current token; an expired token is renewed once. */
    @Synchronized
    private fun call(query: String): Any {
        val current = session ?: connect()
        return try {
            request(current.api, query, current.token)
        } catch (e: AuthExpired) {
            Log.w(tag, "Token expired, new handshake")
            session = null
            val renewed = connect()
            try {
                request(renewed.api, query, renewed.token)
            } catch (again: AuthExpired) {
                throw SourceException(again.message ?: "The portal refused access")
            }
        }
    }

    /** Some answers are an array, others an object with the array in "data". */
    private fun dataOf(js: Any): JSONArray? = js as? JSONArray ?: (js as? JSONObject)?.optJSONArray("data")

    private fun allChannels(): List<JSONObject> {
        val all = try {
            dataOf(call("type=itv&action=get_all_channels"))
        } catch (e: Exception) {
            Log.w(tag, "get_all_channels failed, reading page by page: ${e.message}")
            null
        }
        if (all != null && all.length() > 0) return List(all.length()) { all.optJSONObject(it) }.filterNotNull()

        val result = ArrayList<JSONObject>()
        var page = 1
        while (page <= 2000) {
            val js = call("type=itv&action=get_ordered_list&genre=*&fav=0&sortby=number&p=$page") as? JSONObject
                ?: break
            val data = js.optJSONArray("data") ?: break
            if (data.length() == 0) break
            for (i in 0 until data.length()) data.optJSONObject(i)?.let { result.add(it) }
            val total = js.str("total_items").toIntOrNull() ?: 0
            if (total > 0 && result.size >= total) break
            page++
        }
        return result
    }

    private fun logoUrl(logo: String): String? = when {
        logo.isEmpty() -> null
        logo.startsWith("http", ignoreCase = true) -> logo
        logo.startsWith("/") -> origin + logo
        else -> "$root/misc/logos/320/$logo"
    }

    private fun fetch(): List<Category> {
        session = null      // a fresh login for every download
        val builder = CategoryBuilder()
        val genres = HashMap<String, String>()
        dataOf(call("type=itv&action=get_genres"))?.let { list ->
            for (i in 0 until list.length()) {
                val g = list.optJSONObject(i) ?: continue
                val genreId = g.str("id")
                if (genreId == "*") continue
                val title = g.str("title")
                genres[genreId] = title
                builder.declare(title)
            }
        }

        var number = 0
        for (c in allChannels()) {
            val channelId = c.str("id")
            val cmd = c.str("cmd")
            if (channelId.isEmpty() || cmd.isEmpty()) continue
            number++
            builder.add(
                genres[c.str("tv_genre_id")] ?: "General",
                Channel(
                    name = c.str("name").ifEmpty { "Channel $number" },
                    url = cmd,
                    id = channelId,
                    logo = logoUrl(c.str("logo")),
                    number = c.str("number").toIntOrNull() ?: number,
                    tvgId = c.str("xmltv_id").ifEmpty { null }
                )
            )
        }
        val result = builder.build()
        if (result.isEmpty()) throw SourceException("The portal returned no channels. Is the MAC address active?")
        return result
    }

    override fun download(): List<Category> {
        val result = fetch()
        saveText(channelsFile, JSONObject().put("categories", categoriesToJson(result)).toString())
        return result
    }

    override fun readSaved(): List<Category> = try {
        if (!channelsFile.exists()) emptyList()
        else {
            // The binary snapshot is much faster to read than the JSON text (no whole-file string)
            val snapshot = File(dir, "stalker.parsed")
            val stamp = "${channelsFile.length()}:${channelsFile.lastModified()}"
            ParsedCache.read(snapshot, stamp)
                ?: categoriesFromJson(JSONObject(channelsFile.readText()).getJSONArray("categories"))
                    .also { if (it.isNotEmpty()) ParsedCache.write(snapshot, stamp, it) }
        }
    } catch (e: Exception) {
        Log.e(tag, "Saved channel list unreadable", e)
        emptyList()
    }

    override suspend fun testConnection(): String = withContext(Dispatchers.IO) {
        try {
            val result = fetch()
            "OK: ${result.sumOf { it.channels.size }} channels in ${result.size} categories"
        } catch (e: Exception) {
            throw SourceException(describeError(e))
        }
    }

    /**
     * How far the fallbacks of a channel have gone: 0 the first way, 1 the other way (direct link or
     * create_link), 2 the same as HLS.
     */
    private val attempt = ConcurrentHashMap<String, Int>()

    /**
     * The account's current "user/password" path of stream links, learned from a create_link answer.
     * Some portals list channels with an old password (404) while create_link knows the current one.
     */
    @Volatile
    private var streamCreds: Pair<String, String>? = null

    @Volatile
    private var credsChecked = false

    /** The playable link inside a "cmd" ("ffmpeg http://server/user/pass/id"), when it is a real one. */
    private fun directLink(cmd: String): String? {
        val link = cmd.split(' ').lastOrNull { it.contains("://") } ?: return null
        val host = link.substringAfter("://").substringBefore('/').substringBefore(':').lowercase()
        // "localhost" / no host: only the portal knows the real address (create_link is needed)
        if (host.isEmpty() || host == "localhost" || host == "127.0.0.1") return null
        return withCreds(link, streamCreds)
    }

    /** "http://host/user/OLD/3396" -> "http://host/user/NEW/3396" when the user matches. */
    private fun withCreds(link: String, creds: Pair<String, String>?): String {
        if (creds == null) return link
        val scheme = link.substringBefore("://")
        val rest = link.substringAfter("://")
        val host = rest.substringBefore('/')
        val pathAndQuery = rest.substringAfter('/', "")
        val path = pathAndQuery.substringBefore('?')
        val query = pathAndQuery.substringAfter('?', "")
        val parts = path.split('/').toMutableList()
        if (parts.size < 3 || parts[0] != creds.first) return link
        parts[1] = creds.second
        return "$scheme://$host/${parts.joinToString("/")}" + if (query.isNotEmpty()) "?$query" else ""
    }

    /**
     * From a broken create_link answer like "http://mag.x:80/USER/PASS/other.host:80/USER/OLD/3396",
     * the USER/PASS in front of the embedded "host:port".
     */
    private fun credsFrom(created: String): Pair<String, String>? {
        val path = created.substringAfter("://").substringAfter('/', "").substringBefore('?')
        val parts = path.split('/')
        val hostAt = parts.indexOfFirst { Regex("[A-Za-z0-9-]+[.][A-Za-z0-9.-]+:[0-9]+").matches(it) }
        if (hostAt < 2) return null
        return parts[hostAt - 2] to parts[hostAt - 1]
    }

    /**
     * A create_link answer that is plainly broken: its path holds another "host:port", as in
     * "http://mag.server:80/user/pass/other.host:80/user/pass/3396" (a 404 on such panels).
     */
    private fun looksBroken(link: String): Boolean {
        val path = link.substringAfter("://").substringAfter('/', "").substringBefore('?')
        return Regex("[A-Za-z0-9-]+[.][A-Za-z0-9.-]+:[0-9]+/").containsMatchIn(path)
    }

    override suspend fun streamUrl(channel: Channel): StreamRequest = withContext(Dispatchers.IO) {
        // First play of the session: one create_link call tells whether the listed links carry the
        // account's current password (and which one), so the first channel does not wait for a 404
        if (streamCreds == null && !credsChecked && directLink(channel.url) != null) {
            credsChecked = true
            try {
                val created = createLink(channel)
                if (looksBroken(created)) credsFrom(created)?.let {
                    streamCreds = it
                    Log.w(tag, "Channel links have an old password; using the one create_link gave")
                }
            } catch (e: Exception) {
                Log.w(tag, "create_link check failed: ${e.message}")
            }
        }
        val direct = directLink(channel.url)
        val step = attempt[channel.id] ?: 0
        // Like TiviMate: a channel whose list entry already has a real link is played from it, the
        // server redirects to the stream itself. create_link only when there is no such link, or
        // when the direct link failed.
        val useDirect = direct != null && step != 1
        val link = if (useDirect) direct!! else {
            val created = try { createLink(channel) } catch (e: SourceException) {
                if (direct == null) throw e
                Log.w(tag, "create_link failed (${e.message}), using the channel's own link")
                direct
            }
            if (direct != null && looksBroken(created)) {
                // The broken answer still holds the account's current password: put it in the
                // channel's own link, and use it for every channel from now on
                val creds = credsFrom(created)
                val repaired = withCreds(direct, creds)
                if (creds != null && repaired != direct) {
                    streamCreds = creds
                    Log.w(tag, "Channel links have an old password; using the one create_link gave")
                    repaired
                } else {
                    Log.w(tag, "create_link gave a broken link, using the channel's own link")
                    direct
                }
            } else created
        }
        Log.d(tag, "Stream link (${if (link == direct) "from the channel list" else "create_link / repaired"}, try ${step + 1})")
        StreamRequest(
            url = link,
            // The portal's stream servers expect a player, not the MAG browser (TiviMate sends this)
            userAgent = def.userAgent.trim().ifEmpty { STREAM_AGENT },
            headers = extraHeaders,
            isHls = step >= 2 || channel.id in asHls
        )
    }

    private fun createLink(channel: Channel): String {
        val js = call(
            "type=itv&action=create_link&cmd=${encode(channel.url)}&series=&forced_storage=0&disable_ad=0"
        ) as? JSONObject ?: throw SourceException("The portal did not create a link")
        val error = js.str("error")
        // The answer looks like "ffmpeg http://server/stream"
        return js.str("cmd").split(' ').lastOrNull { it.contains("://") }
            ?: throw SourceException(
                if (error.isNotEmpty()) "The portal says: $error" else "The portal did not create a link"
            )
    }

    /** The other way of getting the link (direct / create_link), then the same link as HLS. */
    override fun useFallback(channel: Channel): Boolean {
        val next = (attempt[channel.id] ?: 0) + 1
        if (next > 2) {
            attempt.remove(channel.id)
            return false
        }
        attempt[channel.id] = next
        return true
    }

    override val noGuideMessage: String
        get() = "This portal gives the guide channel by channel: it appears for the highlighted channel."

    override suspend fun shortEpg(channel: Channel): List<Programme> = withContext(Dispatchers.IO) {
        val list = dataOf(call("type=itv&action=get_short_epg&ch_id=${encode(channel.id)}&size=10"))
            ?: return@withContext emptyList<Programme>()
        val result = ArrayList<Programme>()
        for (i in 0 until list.length()) {
            val p = list.optJSONObject(i) ?: continue
            val start = (p.str("start_timestamp").toLongOrNull() ?: continue) * 1000
            val stop = (p.str("stop_timestamp").toLongOrNull() ?: continue) * 1000
            val title = p.str("name")
            if (title.isNotEmpty() && stop > start) {
                result.add(Programme(start, stop, title, p.str("descr").ifEmpty { null }))
            }
        }
        result.sortedBy { it.start }
    }
}

/** The user agent TiviMate sends to a Stalker portal's stream servers. */
private const val STREAM_AGENT = "Lavf53.32.100"
