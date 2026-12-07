package com.tvmate.app

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStream
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream

object M3UParser {

    private const val TAG = "M3UParse"

    private val client by lazy {
        Http.client(15, 30)
    }

    /**
     * Downloads the playlist (plain or gzipped) straight into [target], so that a huge list is
     * never held in memory as one text. Throws with a readable reason when that fails.
     */
    fun download(url: String, target: File, userAgent: String, headers: Map<String, String> = emptyMap()) {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Connection", "Keep-Alive")
        headers.forEach { (name, value) -> builder.header(name, value) }

        client.newCall(builder.build()).execute().use { response ->
            Log.d(TAG, "M3U status: ${response.code}")
            if (!response.isSuccessful) throw SourceException("The server answered HTTP ${response.code}")
            val body = response.body ?: throw SourceException("The server sent an empty answer")
            target.parentFile?.mkdirs()
            val input = BufferedInputStream(body.byteStream(), 64 * 1024)
            input.mark(2)
            val gzipped = input.read() == 0x1f && input.read() == 0x8b
            input.reset()
            val plain: InputStream = if (gzipped) GZIPInputStream(input, 64 * 1024) else input
            target.outputStream().use { out -> plain.copyTo(out, 64 * 1024) }
            Log.d(TAG, "M3U downloaded: ${target.length()} bytes")
        }
    }

    /**
     * Turns a downloaded or saved playlist into categories, reading it line by line.
     *
     * @param nameSource "comma" = use name after last comma (always correct)
     *                   "tvg"   = use tvg-name attribute
     */
    fun parseFile(file: File, nameSource: String = "comma"): List<Category> =
        file.bufferedReader().useLines { parseLines(it, nameSource) }

    /** How many channels and categories a playlist has, without keeping any of them. */
    fun countFile(file: File): Pair<Int, Int> = file.bufferedReader().useLines { lines ->
        val groups = HashSet<String>()
        var channels = 0
        var info: String? = null
        var extGroup: String? = null
        for (rawLine in lines) {
            val line = rawLine.trim().removePrefix("\uFEFF")
            when {
                line.isEmpty() -> Unit
                line.startsWith("#EXTINF:") -> info = line
                line.startsWith("#EXTGRP:") -> extGroup = line.substringAfter(':').trim()
                line.startsWith("#") -> Unit
                else -> {
                    val extinf = info
                    if (extinf != null) {
                        channels++
                        groups.add(
                            extractAttr(extinf, "group-title")
                                ?: extGroup?.takeIf { it.isNotEmpty() }
                                ?: "General"
                        )
                    }
                    info = null
                    extGroup = null
                }
            }
        }
        channels to groups.size
    }

    /** Every channel of a playlist in playlist order, without grouping. */
    fun parseChannels(file: File, nameSource: String = "comma"): List<Channel> =
        file.bufferedReader().useLines { lines ->
            val result = ArrayList<Channel>()
            forEachEntry(lines, nameSource) { _, channel -> result.add(channel) }
            result
        }

    private fun parseLines(lines: Sequence<String>, nameSource: String): List<Category> {
        val categories = LinkedHashMap<String, MutableList<Channel>>()
        val count = forEachEntry(lines, nameSource) { group, channel ->
            categories.getOrPut(group) { mutableListOf() }.add(channel)
        }
        Log.d(TAG, "Parsed ${categories.size} categories, $count channels (nameSource=$nameSource)")
        return categories.entries
            .sortedBy { it.key.lowercase() }
            .map { (name, channels) -> Category(name = name, channels = channels) }
    }

    /** Hands every channel and its group to [action], in playlist order. Returns how many there were. */
    private fun forEachEntry(
        lines: Sequence<String>,
        nameSource: String,
        action: (group: String, channel: Channel) -> Unit
    ): Int {
        var channelNumber = 0

        var info: String? = null                          // the #EXTINF line waiting for its link
        var extGroup: String? = null                      // from #EXTGRP
        val headers = LinkedHashMap<String, String>()     // from #EXTVLCOPT / #EXTHTTP
        var lastHeaders: Map<String, String> = emptyMap() // shared by channels with equal headers

        for (rawLine in lines) {
            val line = rawLine.trim().removePrefix("\uFEFF")
            when {
                line.isEmpty() -> Unit
                line.startsWith("#EXTINF:") -> info = line
                line.startsWith("#EXTGRP:") -> extGroup = line.substringAfter(':').trim()
                line.startsWith("#EXTVLCOPT:") -> readVlcOption(line.substringAfter(':'), headers)
                line.startsWith("#EXTHTTP:") -> readHttpJson(line.substringAfter(':'), headers)
                line.startsWith("#") -> Unit
                else -> {
                    val extinf = info
                    if (extinf != null) {
                        val group = extractAttr(extinf, "group-title")
                            ?: extGroup?.takeIf { it.isNotEmpty() }
                            ?: "General"
                        // Name: after the last comma is ALWAYS the display name
                        val commaName = extractCommaName(extinf)
                        val tvgName = extractAttr(extinf, "tvg-name")
                        // Standard M3U reading: the tvg-name value, the text after the comma when it is missing
                        val name = tvgName?.trim()?.takeIf { it.isNotEmpty() } ?: commaName ?: "Unknown"
                        channelNumber++
                        if (headers != lastHeaders) lastHeaders = LinkedHashMap(headers)
                        action(
                            group,
                            Channel(
                                name = name,
                                url = line,
                                logo = extractAttr(extinf, "tvg-logo"),
                                number = channelNumber,
                                tvgId = extractAttr(extinf, "tvg-id")?.trim()?.takeIf { it.isNotEmpty() },
                                headers = lastHeaders
                            )
                        )
                    }
                    info = null
                    extGroup = null
                    headers.clear()
                }
            }
        }
        return channelNumber
    }

    /** The guide link in the playlist's first line (url-tvg or x-tvg-url), or null. */
    fun guideUrl(headerLine: String): String? {
        if (!headerLine.startsWith("#EXTM3U")) return null
        val value = extractAttr(headerLine, "url-tvg") ?: extractAttr(headerLine, "x-tvg-url")
        return value?.split(',')?.map { it.trim() }?.firstOrNull { it.startsWith("http", ignoreCase = true) }
    }

    private fun readVlcOption(option: String, headers: MutableMap<String, String>) {
        val key = option.substringBefore('=').trim().lowercase()
        val value = option.substringAfter('=', "").trim()
        val name = when (key) {
            "http-user-agent" -> "User-Agent"
            "http-referrer", "http-referer" -> "Referer"
            "http-origin" -> "Origin"
            else -> return
        }
        if (isValidHeader(name, value)) headers[name] = value
    }

    private fun readHttpJson(json: String, headers: MutableMap<String, String>) {
        try {
            val o = JSONObject(json.trim())
            o.keys().forEach { key ->
                val value = o.optString(key).trim()
                val name = if (key.equals("user-agent", ignoreCase = true)) "User-Agent" else key
                if (isValidHeader(name, value)) headers[name] = value
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unreadable #EXTHTTP line: ${e.message}")
        }
    }

    /**
     * The value of `key="…"` in an #EXTINF line, or null. Plain index scanning instead of a regex:
     * a playlist of 20 000 channels asks this about 100 000 times, and a regex match allocates
     * a matcher, groups and strings each time.
     */
    private fun extractAttr(line: String, key: String): String? {
        var from = 0
        while (true) {
            val at = line.indexOf(key, from)
            if (at < 0) return null
            val eq = at + key.length
            if (eq + 1 < line.length && line[eq] == '=' && line[eq + 1] == '"') {
                val valueStart = eq + 2
                val end = line.indexOf('"', valueStart)
                if (end < 0) return null
                return line.substring(valueStart, end)
            }
            from = at + 1
        }
    }

    /** The display name is always after the last comma in #EXTINF */
    private fun extractCommaName(line: String): String? {
        val idx = line.lastIndexOf(',')
        if (idx > 0) {
            val name = line.substring(idx + 1).trim()
            if (name.isNotEmpty()) return name
        }
        return null
    }
}