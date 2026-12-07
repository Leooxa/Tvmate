package com.tvmate.app

import android.util.Log
import android.util.Xml
import androidx.compose.runtime.Immutable
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream

/** One show in the program guide. Times are epoch milliseconds. */
@Immutable
data class Programme(
    val start: Long,
    val stop: Long,
    val title: String,
    val desc: String?,
    /** "S01 E15 The episode's own title", when the guide has it. */
    val episode: String? = null
)

/** Turns channel names from the playlist and from the guide into one comparable form. */
object EpgNames {
    private val PIPE_TAG = Regex("\\|[^|]*\\|")            // "|UK|"
    private val LEADING_TAG = Regex("^\\s*[a-z]{2,4}\\s*\\|") // "UK| "
    private val BRACKETS = Regex("\\[[^\\]]*]|\\([^)]*\\)")
    private val ACCENTS = Regex("\\p{Mn}+")
    private val NON_ALNUM = Regex("[^a-z0-9]+")
    private val NOISE = setOf(
        "hd", "fhd", "uhd", "sd", "4k", "8k", "hevc", "h265", "h264",
        "tv", "fullhd", "hdr", "hq", "lq", "live"
    )

    fun normalize(raw: String): String = tokens(raw).joinToString("")

    /** Same words, any order: "News World" and "World News" give the same key. */
    fun sortedKey(raw: String): String = sortedKeyOf(tokens(raw))

    /** Both keys from one cleaning pass (the regexes are the costly part). */
    fun keys(raw: String): Pair<String, String> {
        val t = tokens(raw)
        return t.joinToString("") to sortedKeyOf(t)
    }

    private fun sortedKeyOf(tokens: List<String>) = "~" + tokens.sorted().joinToString("")

    private fun tokens(raw: String): List<String> {
        var t = raw.lowercase()
        t = PIPE_TAG.replace(t, " ")
        t = LEADING_TAG.replace(t, " ")
        t = BRACKETS.replace(t, " ")
        t = Normalizer.normalize(t, Normalizer.Form.NFD)
        t = ACCENTS.replace(t, "")
        return NON_ALNUM.split(t).filter { it.isNotEmpty() && it !in NOISE }
    }
}

/** The parsed guide plus the logic that finds the guide channel for a playlist channel. */
class EpgData(
    private val programmes: Map<String, List<Programme>>,
    private val nameIndex: Map<String, String>,
    val fileInfo: String = "",
    private val logos: Map<String, String> = emptyMap()
) {
    private val idCache = ConcurrentHashMap<String, String>()   // channel id -> guide id, "" = none

    /** The plain (not "~" word-order) guide names, sorted: prefix searches use binary search. */
    private val sortedNames: Array<String> by lazy {
        nameIndex.keys.filter { !it.startsWith("~") }.sorted().toTypedArray()
    }

    val channelCount: Int get() = programmes.size
    val programmeCount: Int = programmes.values.sumOf { it.size }

    /**
     * Guide id for this channel, trying in order: the playlist tvg-id, the exact cleaned-up
     * name ("|UK| News HD" and the guide's "News.uk" can both become "news"), and finally
     * a name that starts with a guide name.
     */
    fun idFor(ch: Channel): String? {
        idCache[ch.id]?.let { return it.ifEmpty { null } }
        val found = ch.tvgId?.lowercase()?.takeIf { programmes.containsKey(it) } ?: run {
            val (key, sorted) = EpgNames.keys(ch.name)
            nameIndex[key] ?: nameIndex[sorted] ?: fuzzy(key)
        }
        idCache[ch.id] = found ?: ""
        return found
    }

    /**
     * Both searches used to walk the whole name index for every channel without an exact match
     * (17 000 channels x 20 000 names). Now: hash lookups of the key's prefixes, and a binary search
     * in the sorted names.
     */
    private fun fuzzy(key: String): String? {
        if (key.length < 3) return null

        // The channel name starts with a guide name: the longest guide name wins.
        // The whole key was already tried; "rtk1" must not borrow the guide of "rtk".
        for (len in key.length - 1 downTo 3) {
            if (key.substring(len).all { it.isDigit() }) continue
            nameIndex[key.substring(0, len)]?.let { return it }
        }

        // The channel name is the beginning of a longer guide name: the shortest one wins.
        if (key.length >= 4) {
            val names = sortedNames
            var i = names.binarySearch(key).let { if (it < 0) -it - 1 else it }
            var shortest: String? = null
            var shortestLen = Int.MAX_VALUE
            while (i < names.size && names[i].startsWith(key)) {
                val k = names[i]
                if (k.length < shortestLen) {
                    shortest = nameIndex[k]
                    shortestLen = k.length
                }
                i++
            }
            return shortest
        }
        return null
    }

    /** The guide's picture for this channel, or null when it has none. */
    fun logoFor(ch: Channel): String? = idFor(ch)?.let { logos[it] }

    fun current(ch: Channel, now: Long): Programme? {
        val id = idFor(ch) ?: return null
        return programmes[id]?.firstOrNull { now >= it.start && now < it.stop }
    }

    fun next(ch: Channel, now: Long): Programme? {
        val id = idFor(ch) ?: return null
        return programmes[id]?.firstOrNull { it.start >= now }
    }

    /** The programme on now and the ones after it (at most [limit]); empty when the channel has no guide. */
    fun upcoming(ch: Channel, now: Long, limit: Int = 40): List<Programme> {
        val id = idFor(ch) ?: return emptyList()
        return programmes[id].orEmpty().filter { it.stop > now }.take(limit)
    }

    /** Every programme that ends after [from] (at most [limit]), for a channel's full schedule. */
    fun schedule(ch: Channel, from: Long, limit: Int = 120): List<Programme> {
        val id = idFor(ch) ?: return emptyList()
        return programmes[id].orEmpty().filter { it.stop > from }.take(limit)
    }

    /**
     * Programmes whose title contains [key] (lower case) and that have not ended, on the guide ids in
     * [ids] (the channels of the playlist), soonest first, at most [limit].
     */
    fun search(key: String, now: Long, ids: Set<String>, limit: Int): List<Pair<String, Programme>> {
        val out = ArrayList<Pair<String, Programme>>()
        // titles are shared between programmes: test each one once
        val verdict = HashMap<String, Boolean>()
        for (id in ids) {
            val list = programmes[id] ?: continue
            for (p in list) {
                if (p.stop <= now) continue
                if (verdict.getOrPut(p.title) { p.title.contains(key, ignoreCase = true) }) out.add(id to p)
            }
        }
        out.sortBy { it.second.start }
        return if (out.size > limit) out.subList(0, limit).toList() else out
    }

    /** This guide with [other] added: where both know a channel, this one wins. */
    fun mergedWith(other: EpgData): EpgData = EpgData(
        programmes = other.programmes + programmes,
        nameIndex = other.nameIndex + nameIndex,
        fileInfo = listOf(fileInfo, other.fileInfo).filter { it.isNotBlank() }.joinToString(" "),
        logos = other.logos + logos
    )

    /** A few "cleaned name -> guide id" pairs, for the log. */
    fun sample(n: Int): String =
        nameIndex.entries.take(n).joinToString(", ") { "${it.key}=${it.value}" }
}

object EpgRepository {

    private const val TAG = "EPG"
    private const val HOUR = 60L * 60 * 1000

    private val client by lazy {
        Http.client(20, 60)
    }

    /** Why the last download failed, shown in Settings. */
    @Volatile
    var lastError: String = ""

    fun isStale(file: File): Boolean =
        !file.exists() || System.currentTimeMillis() - file.lastModified() > Tm.epgUpdateHours.value.coerceAtLeast(1) * HOUR

    /** Downloads the guide to [target]. The old file is kept if anything goes wrong. */
    fun download(url: String, target: File, userAgent: String, headers: Map<String, String> = emptyMap()): Boolean {
        val tmp = File(target.parentFile, target.name + ".tmp")
        return try {
            val builder = Request.Builder().url(url).header("User-Agent", userAgent)
            headers.forEach { (name, value) -> builder.header(name, value) }
            client.newCall(builder.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "EPG HTTP ${response.code}")
                    lastError = "HTTP ${response.code}"
                    return false
                }
                val body = response.body ?: return false
                body.byteStream().use { input -> tmp.outputStream().use { out -> input.copyTo(out) } }
            }
            if (tmp.length() < 1024) {
                Log.e(TAG, "EPG download too small: ${tmp.length()} bytes")
                lastError = "file too small (${tmp.length()} bytes)"
                tmp.delete()
                false
            } else {
                target.delete()
                val ok = tmp.renameTo(target)
                Log.d(TAG, "EPG downloaded: ${target.length()} bytes, saved=$ok")
                ok
            }
        } catch (e: Exception) {
            Log.e(TAG, "EPG download failed", e)
            lastError = "${e.javaClass.simpleName}: ${e.message}"
            tmp.delete()
            false
        }
    }

    private fun openStream(file: File): InputStream {
        val raw = BufferedInputStream(FileInputStream(file), 64 * 1024)
        raw.mark(2)
        val b0 = raw.read()
        val b1 = raw.read()
        raw.reset()
        return if (b0 == 0x1f && b1 == 0x8b) GZIPInputStream(raw, 64 * 1024) else raw
    }

    /** XMLTV time such as "20261029203000 +0100" -> epoch milliseconds. */
    private fun parseTime(raw: String?): Long {
        if (raw == null || raw.length < 14) return 0L
        return try {
            val base = LocalDateTime.of(
                raw.substring(0, 4).toInt(), raw.substring(4, 6).toInt(), raw.substring(6, 8).toInt(),
                raw.substring(8, 10).toInt(), raw.substring(10, 12).toInt(), raw.substring(12, 14).toInt()
            ).toEpochSecond(ZoneOffset.UTC) * 1000
            val off = raw.substring(14).trim()
            val offsetMs = if (off.length >= 5 && (off[0] == '+' || off[0] == '-')) {
                val sign = if (off[0] == '-') -1L else 1L
                sign * (off.substring(1, 3).toInt() * 60L + off.substring(3, 5).toInt()) * 60_000L
            } else 0L
            base - offsetMs
        } catch (_: Exception) {
            0L
        }
    }

    /**
     * Reads the file once, keeping only shows from 3 hours ago to 36 hours ahead
     * so memory stays small however big the file is.
     */
    /** "S02 E10" from <episode-num>: xmltv_ns counts from 0 ("1.9.0/1"), onscreen is shown as written. */
    private fun episodeLabel(system: String, raw: String): String? {
        val v = raw.trim()
        if (v.isEmpty()) return null
        if (system == "xmltv_ns") {
            val parts = v.split('.')
            val season = parts.getOrNull(0)?.substringBefore('/')?.trim()?.toIntOrNull()
            val ep = parts.getOrNull(1)?.substringBefore('/')?.trim()?.toIntOrNull()
            return when {
                season != null && ep != null -> "S%02d E%02d".format(season + 1, ep + 1)
                ep != null -> "E%02d".format(ep + 1)
                season != null -> "S%02d".format(season + 1)
                else -> null
            }
        }
        if (system == "onscreen" || system.isEmpty()) {
            // "S2E10", "S02 E10", "2x10"
            Regex("""[Ss](\d+)\s*[Ee](\d+)""").find(v)?.let { m ->
                return "S%02d E%02d".format(m.groupValues[1].toInt(), m.groupValues[2].toInt())
            }
            Regex("""^(\d+)x(\d+)$""").find(v)?.let { m ->
                return "S%02d E%02d".format(m.groupValues[1].toInt(), m.groupValues[2].toInt())
            }
            return v.take(16)
        }
        return null
    }

    fun parse(file: File, nowMs: Long): EpgData {
        // "Past days to keep EPG": at least the last 3 hours
        val from = nowMs - maxOf(3 * HOUR, Tm.epgPastDays.value * 24 * HOUR)
        val keepDesc = Tm.epgDescriptions.value
        val to = nowMs + 36 * HOUR
        val names = HashMap<String, MutableList<String>>()
        val progs = HashMap<String, MutableList<Programme>>()
        val logos = HashMap<String, String>()
        // The same titles come back all day ("News", "Weather"): keep one copy of each
        val titlePool = HashMap<String, String>()
        var allProgs = 0
        var minStart = Long.MAX_VALUE
        var maxStop = 0L

        openStream(file).use { input ->
            val parser = Xml.newPullParser()
            parser.setInput(input, null)

            var channelId: String? = null
            var progChannel: String? = null
            var start = 0L
            var stop = 0L
            var title: String? = null
            var desc: String? = null
            var subTitle: String? = null
            var epNum: String? = null
            var epSystem = ""
            var capture: String? = null
            val buf = StringBuilder()

            var ev = parser.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                when (ev) {
                    XmlPullParser.START_TAG -> when (parser.name) {
                        "channel" -> channelId = parser.getAttributeValue(null, "id")?.trim()?.lowercase()
                        "icon" -> if (channelId != null && progChannel == null) {
                            val src = parser.getAttributeValue(null, "src")?.trim()
                            if (!src.isNullOrEmpty()) logos.putIfAbsent(channelId!!, src)
                        }
                        "display-name" -> if (channelId != null) {
                            capture = "name"
                            buf.setLength(0)
                        }
                        "programme" -> {
                            progChannel = parser.getAttributeValue(null, "channel")?.trim()?.lowercase()
                            start = parseTime(parser.getAttributeValue(null, "start"))
                            stop = parseTime(parser.getAttributeValue(null, "stop"))
                            title = null
                            desc = null
                            subTitle = null
                            epNum = null
                        }
                        "title" -> if (progChannel != null && title == null) {
                            capture = "title"
                            buf.setLength(0)
                        }
                        "sub-title" -> if (keepDesc && progChannel != null && subTitle == null) {
                            capture = "sub"
                            buf.setLength(0)
                        }
                        "episode-num" -> if (keepDesc && progChannel != null) {
                            epSystem = parser.getAttributeValue(null, "system") ?: ""
                            capture = "ep"
                            buf.setLength(0)
                        }
                        "desc" -> if (keepDesc && progChannel != null && desc == null) {
                            capture = "desc"
                            buf.setLength(0)
                        }
                    }
                    XmlPullParser.TEXT -> if (capture != null) buf.append(parser.text)
                    XmlPullParser.END_TAG -> when (parser.name) {
                        "display-name" -> if (capture == "name") {
                            val id = channelId
                            val text = buf.toString().trim()
                            if (id != null && text.isNotEmpty()) names.getOrPut(id) { mutableListOf() }.add(text)
                            capture = null
                        }
                        "title" -> if (capture == "title") {
                            title = buf.toString().trim()
                            capture = null
                        }
                        "sub-title" -> if (capture == "sub") {
                            subTitle = buf.toString().trim().take(120)
                            capture = null
                        }
                        "episode-num" -> if (capture == "ep") {
                            episodeLabel(epSystem, buf.toString())?.let { if (epNum == null || epSystem == "onscreen") epNum = it }
                            capture = null
                        }
                        "desc" -> if (capture == "desc") {
                            desc = buf.toString().trim().take(400)
                            capture = null
                        }
                        "channel" -> channelId = null
                        "programme" -> {
                            val id = progChannel
                            val t = title
                            if (stop > start) {
                                allProgs++
                                if (start < minStart) minStart = start
                                if (stop > maxStop) maxStop = stop
                            }
                            if (id != null && !t.isNullOrEmpty() && stop > start && stop > from && start < to) {
                                progs.getOrPut(id) { mutableListOf() }
                                    .add(
                                        Programme(
                                            start, stop, titlePool.getOrPut(t) { t }, desc?.takeIf { it.isNotEmpty() },
                                            listOfNotNull(epNum, subTitle?.takeIf { it.isNotEmpty() && it != t })
                                                .joinToString(" ").ifEmpty { null }
                                        )
                                    )
                            }
                            progChannel = null
                        }
                    }
                }
                ev = parser.next()
            }
        }

        progs.values.forEach { list -> list.sortBy { it.start } }

        val index = HashMap<String, String>()
        for ((id, list) in names) {
            if (!progs.containsKey(id) && !logos.containsKey(id)) continue
            for (n in list) {
                val (key, sorted) = EpgNames.keys(n)
                if (key.isNotEmpty()) {
                    index.putIfAbsent(key, id)
                    index.putIfAbsent(sorted, id)
                }
            }
        }
        for (id in progs.keys + logos.keys) {
            val base = id.substringBeforeLast('.', id)
            // '.' is not a letter or digit, so the cleaned name is the same with or without it:
            // one cleaning pass gives both keys
            val (key, sorted) = EpgNames.keys(base.replace('.', ' '))
            if (key.isNotEmpty()) {
                index.putIfAbsent(key, id)
                index.putIfAbsent(sorted, id)
            }
        }

        val fmt = SimpleDateFormat("d MMM HH:mm", Locale.ENGLISH)
        val range = if (allProgs > 0) "${fmt.format(Date(minStart))} to ${fmt.format(Date(maxStop))}" else "no shows"
        val info = "File has ${names.size} channels and $allProgs shows ($range)."

        val data = EpgData(progs, index, info, logos)
        Log.d(TAG, "EPG parsed: ${data.channelCount} channels with shows, ${data.programmeCount} shows")
        return data
    }
}