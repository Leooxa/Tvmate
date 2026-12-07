package com.tvmate.app

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/** What every source type shares: the saved channel list, the user agent and the XMLTV guide. */
internal abstract class CachedSource(
    protected val def: SourceDef,
    protected val dir: File                       // this source's own cache folder
) : ChannelSource {

    override val id: String get() = def.id

    protected abstract val tag: String
    protected abstract val channelsFile: File
    protected open val defaultAgent: String get() = DEFAULT_USER_AGENT

    private val epgFile = File(dir, "epg.xml.gz")
    private val sourceHeaders: Map<String, String> = parseHeaderText(def.headers)

    protected val userAgent: String by lazy {
        def.userAgent.trim().takeIf { isValidHeader("User-Agent", it) }
            ?: sourceHeaders.entries.firstOrNull { it.key.equals("User-Agent", true) }?.value
            ?: defaultAgent
    }
    protected val extraHeaders: Map<String, String> =
        sourceHeaders.filterKeys { !it.equals("User-Agent", true) }

    /** The saved channel list, empty when there is none or it cannot be read. */
    protected abstract fun readSaved(): List<Category>

    /** Downloads the channel list and saves it. Throws when there is nothing usable. */
    protected abstract fun download(): List<Category>

    override fun channelsSavedAt(): Long = if (channelsFile.exists()) channelsFile.lastModified() else 0L

    override suspend fun loadChannels(force: Boolean): ChannelLoad = withContext(Dispatchers.IO) {
        val hours = SourceDef.REFRESH_HOURS[def.refreshIdx.coerceIn(0, SourceDef.REFRESH_HOURS.lastIndex)]
        val saved = channelsSavedAt()
        val recent = saved > 0L && (hours == 0 || System.currentTimeMillis() - saved < hours * 3_600_000L)
        val fromCache = if (recent && !force) readSaved() else emptyList()

        if (fromCache.isNotEmpty()) {
            ChannelLoad(fromCache)
        } else {
            try {
                // A new source (or one whose folder was cleared) has no cache folder yet
                dir.mkdirs()
                ChannelLoad(download())
            } catch (e: Exception) {
                Log.e(tag, "Channel list download failed", e)
                // Server not reachable: fall back to the saved copy, however old
                val old = readSaved()
                if (old.isEmpty()) throw SourceException(describeError(e))
                ChannelLoad(old, fromOldCopy = true)
            }
        }
    }

    protected fun saveText(file: File, text: String) {
        try {
            dir.mkdirs()
            val tmp = File(dir, file.name + ".tmp")
            tmp.writeText(text)
            if (!tmp.renameTo(file)) {
                file.writeText(text)
                tmp.delete()
            }
        } catch (e: Exception) {
            Log.e(tag, "Could not save ${file.name}", e)
        }
    }

    /** A plain GET. Returns the HTTP code and the body. */
    protected fun httpGet(url: String, agent: String, headers: Map<String, String>): Pair<Int, String> {
        val builder = Request.Builder().url(url).header("User-Agent", agent)
        headers.forEach { (name, value) -> builder.header(name, value) }
        return client.newCall(builder.build()).execute().use { response ->
            response.code to (response.body?.string() ?: "")
        }
    }

    /** A GET whose answer is read as it arrives (for big lists). Throws when the server refuses. */
    protected fun httpStream(url: String, read: (java.io.InputStream) -> Unit) {
        val builder = Request.Builder().url(url).header("User-Agent", userAgent)
        extraHeaders.forEach { (name, value) -> builder.header(name, value) }
        client.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) throw SourceException("The server answered HTTP ${response.code}")
            val body = response.body ?: throw SourceException("The server sent an empty answer")
            body.byteStream().use(read)
        }
    }

    // ── Program guide ──

    /** The XMLTV link, or null when this source has none. */
    protected open fun guideUrl(): String? = def.epgUrl.trim().takeIf { it.isNotEmpty() }

    protected open val noGuideMessage: String get() = "This source has no program guide link."

    /** The guide sources of this playlist in priority order: (file, link). The playlist's own may have no link. */
    private fun guideParts(): List<Pair<File, String?>> {
        val extra = Tm.epgSources().associateBy { it.id }
        return def.epgIds.distinct().mapNotNull { id ->
            if (id == SourceDef.DEFAULT_EPG) epgFile to guideUrl()
            else extra[id]?.let { File(dir, "epg_${it.id}.xml.gz") to it.url.trim().ifEmpty { null } }
        }
    }

    override fun isEpgStale(): Boolean = guideParts().any { (file, url) -> url != null && EpgRepository.isStale(file) }

    override suspend fun epg(
        nowMs: Long,
        current: EpgData?,
        force: Boolean,
        onSaved: (EpgData) -> Unit
    ): EpgResult = withContext(Dispatchers.IO) {
        val parts = guideParts().filter { it.second != null }
        if (parts.isEmpty()) return@withContext EpgResult(null, noGuideMessage)

        // The saved copies first, so the guide shows at once
        val saved = parts.map { (file, _) -> if (file.exists()) parseGuide(file, nowMs) else null }
        if (current == null) merge(saved)?.let(onSaved)

        val notes = ArrayList<String>()
        val fresh = parts.mapIndexed { i, (file, url) ->
            if (!force && !EpgRepository.isStale(file)) return@mapIndexed saved[i]
            dir.mkdirs()
            val label = if (parts.size > 1) "Guide ${i + 1}: " else ""
            if (EpgRepository.download(url!!, file, userAgent, extraHeaders)) {
                parseGuide(file, nowMs) ?: saved[i].also { notes.add(label + if (it != null) "Could not read the new guide" else "Could not read the guide") }
            } else {
                notes.add(
                    label + if (saved[i] == null) "Could not download the guide (${EpgRepository.lastError})"
                    else "Could not refresh (${EpgRepository.lastError}), using the saved guide"
                )
                saved[i]
            }
        }
        val data = merge(fresh) ?: (if (parts.size == 1) null else current)
        EpgResult(data, notes.takeIf { it.isNotEmpty() }?.joinToString(". ") ?: if (data == null) "Could not read the guide" else null)
    }

    /** First source wins where several have the same channel. */
    private fun merge(list: List<EpgData?>): EpgData? =
        list.filterNotNull().takeIf { it.isNotEmpty() }?.reduce { acc, next -> acc.mergedWith(next) }

    private fun parseGuide(file: File, nowMs: Long): EpgData? =
        runCatching { EpgRepository.parse(file, nowMs) }
            .onFailure { Log.e(tag, "Parsing the guide failed", it) }
            .getOrNull()

    private companion object {
        val client: OkHttpClient by lazy {
            Http.client(15, 45)
        }
    }
}

internal fun describeError(e: Exception): String =
    if (e is SourceException) e.message ?: "Unknown error"
    else "${e.javaClass.simpleName}: ${e.message ?: "no details"}"

/** The text of a JSON value, "" when it is missing or null. */
internal fun JSONObject.str(key: String): String = if (isNull(key)) "" else optString(key).trim()

/**
 * Builds categories from a server's lists. Equal names are merged, and names the app uses
 * itself are changed, because every category name has to be unique.
 */
internal class CategoryBuilder {
    private val categories = LinkedHashMap<String, MutableList<Channel>>()

    private fun clean(name: String): String {
        val n = name.trim().ifEmpty { "General" }
        return if (n == "All channels" || n == "★ Favourites") "$n (server)" else n
    }

    /** Fixes the order of a category before channels arrive. */
    fun declare(name: String) {
        categories.getOrPut(clean(name)) { mutableListOf() }
    }

    fun add(category: String, channel: Channel) {
        categories.getOrPut(clean(category)) { mutableListOf() }.add(channel)
    }

    fun build(): List<Category> =
        categories.entries.filter { it.value.isNotEmpty() }.map { Category(it.key, it.value) }
}

/**
 * Writes a channel list in the same form as [categoriesToJson], piece by piece, so that very large
 * lists (100 000 films) never have to exist as one big text in memory.
 */
internal fun writeCategories(w: android.util.JsonWriter, categories: List<Category>) {
    w.beginArray()
    categories.forEach { category ->
        w.beginObject()
        w.name("name").value(category.name)
        w.name("type").value(category.type.name)
        w.name("channels").beginArray()
        category.channels.forEach { c ->
            w.beginObject()
            w.name("name").value(c.name)
            w.name("ref").value(c.url)
            w.name("id").value(c.id)
            w.name("logo").value(c.logo ?: "")
            w.name("number").value(c.number.toLong())
            w.name("tvgId").value(c.tvgId ?: "")
            if (c.type != ContentType.LIVE) w.name("type").value(c.type.name)
            c.rating?.let { w.name("rating").value(it) }
            c.seriesId?.let { w.name("seriesId").value(it) }
            c.seriesName?.let { w.name("seriesName").value(it) }
            w.endObject()
        }
        w.endArray()
        w.endObject()
    }
    w.endArray()
}

/** Reads what [writeCategories] (or [categoriesToJson]) wrote, piece by piece. */
internal fun readCategories(r: android.util.JsonReader): List<Category> {
    fun text(): String = when (r.peek()) {
        android.util.JsonToken.NULL -> { r.nextNull(); "" }
        android.util.JsonToken.STRING, android.util.JsonToken.NUMBER -> r.nextString().trim()
        else -> { r.skipValue(); "" }
    }
    fun typeOf(t: String) = ContentType.entries.firstOrNull { it.name == t } ?: ContentType.LIVE
    val out = ArrayList<Category>()
    r.beginArray()
    while (r.hasNext()) {
        var name = ""
        var type = ContentType.LIVE
        val channels = ArrayList<Channel>()
        r.beginObject()
        while (r.hasNext()) {
            when (r.nextName()) {
                "name" -> name = text()
                "type" -> type = typeOf(text())
                "channels" -> {
                    r.beginArray()
                    while (r.hasNext()) {
                        val f = HashMap<String, String>(12)
                        r.beginObject()
                        while (r.hasNext()) { val k = r.nextName(); f[k] = text() }
                        r.endObject()
                        channels.add(
                            Channel(
                                name = f["name"].orEmpty(),
                                url = f["ref"].orEmpty(),
                                id = f["id"].orEmpty(),
                                logo = f["logo"]?.ifEmpty { null },
                                number = f["number"]?.toIntOrNull() ?: 0,
                                tvgId = f["tvgId"]?.ifEmpty { null },
                                type = typeOf(f["type"].orEmpty()),
                                rating = f["rating"]?.ifEmpty { null },
                                seriesId = f["seriesId"]?.ifEmpty { null },
                                seriesName = f["seriesName"]?.ifEmpty { null }
                            )
                        )
                    }
                    r.endArray()
                }
                else -> r.skipValue()
            }
        }
        r.endObject()
        out.add(Category(name, channels, type))
    }
    r.endArray()
    return out
}

/** The saved form of a channel list. It never contains playable links. */
internal fun categoriesToJson(categories: List<Category>): JSONArray {
    val result = JSONArray()
    categories.forEach { category ->
        val channels = JSONArray()
        category.channels.forEach { c ->
            channels.put(
                JSONObject().put("name", c.name).put("ref", c.url).put("id", c.id)
                    .put("logo", c.logo ?: "").put("number", c.number).put("tvgId", c.tvgId ?: "")
                    .apply {
                        if (c.type != ContentType.LIVE) put("type", c.type.name)
                        c.rating?.let { put("rating", it) }
                        c.seriesId?.let { put("seriesId", it) }
                        c.seriesName?.let { put("seriesName", it) }
                    }
            )
        }
        result.put(JSONObject().put("name", category.name).put("type", category.type.name).put("channels", channels))
    }
    return result
}

internal fun categoriesFromJson(array: JSONArray): List<Category> = List(array.length()) { i ->
    val category = array.getJSONObject(i)
    val channels = category.getJSONArray("channels")
    fun typeOf(o: JSONObject) = ContentType.entries.firstOrNull { it.name == o.str("type") } ?: ContentType.LIVE
    Category(
        category.getString("name"),
        List(channels.length()) { j ->
            val c = channels.getJSONObject(j)
            Channel(
                name = c.str("name"),
                url = c.str("ref"),
                id = c.str("id"),
                logo = c.str("logo").ifEmpty { null },
                number = c.optInt("number", 0),
                tvgId = c.str("tvgId").ifEmpty { null },
                type = typeOf(c),
                rating = c.str("rating").ifEmpty { null },
                seriesId = c.str("seriesId").ifEmpty { null },
                seriesName = c.str("seriesName").ifEmpty { null }
            )
        },
        typeOf(category)
    )
}
