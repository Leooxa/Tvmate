package com.tvmate.app

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** An M3U / M3U8 playlist link, with an optional XMLTV guide link. */
internal class M3uSource(
    def: SourceDef,
    dir: File,
    private val nameSource: () -> String
) : CachedSource(def, dir) {

    override val tag = "M3USource"
    override val channelsFile = File(dir, "playlist.m3u")

    private companion object {
        const val NO_CHANNELS = "No channels found. Is this link an M3U playlist?"
    }

    /** Set when the link is an Xtream Codes get.php link: its categories come from the server's API. */
    private val xtream: XtreamLink? = XtreamLink.parse(def.url)
    private val catalogFile = File(dir, "xtream_catalog.tsv")
    private val snapshotFile = File(dir, "playlist.parsed")

    /** What the snapshot must have been made from: this playlist file, catalog and name setting. */
    private fun snapshotStamp(): String =
        "${channelsFile.length()}:${channelsFile.lastModified()}:" +
            "${catalogFile.length()}:${catalogFile.lastModified()}:${nameSource()}"

    /** The playlist grouped by the server's catalog when there is one, otherwise by its own groups. */
    private fun parse(file: File): List<Category> {
        val catalog = if (xtream != null) XtreamCatalog.read(catalogFile) else null
        return if (catalog == null) M3UParser.parseFile(file, nameSource())
        else catalog.group(M3UParser.parseChannels(file, nameSource()))
    }

    /** Downloads the server's catalog. On failure the saved one (if any) stays. */
    private fun refreshCatalog(link: XtreamLink) {
        val tmp = File(dir, "xtream_catalog.tsv.tmp")
        try {
            XtreamCatalog.download(link, tmp) { url, read -> httpStream(url, read) }
            if (!tmp.renameTo(catalogFile)) tmp.copyTo(catalogFile, overwrite = true)
        } catch (e: Exception) {
            Log.w(tag, "Server catalog unavailable: ${describeError(e)}")
        } finally {
            tmp.delete()
        }
    }

    override fun download(): List<Category> {
        val tmp = File(dir, "playlist.m3u.tmp")
        try {
            M3UParser.download(def.url, tmp, userAgent, extraHeaders)
            xtream?.let { refreshCatalog(it) }
            val parsed = guarded { parse(tmp) }
            if (parsed.isEmpty()) throw SourceException(NO_CHANNELS)
            // Only a good playlist replaces the saved one
            if (!tmp.renameTo(channelsFile)) tmp.copyTo(channelsFile, overwrite = true)
            ParsedCache.write(snapshotFile, snapshotStamp(), parsed)   // next start skips parsing
            return parsed
        } finally {
            tmp.delete()
        }
    }

    private val detailsCache = java.util.concurrent.ConcurrentHashMap<String, MediaDetails>()

    /** Films and series of an Xtream Codes link: get_vod_info / get_series_info. */
    override suspend fun details(channel: Channel): MediaDetails? = withContext(Dispatchers.IO) {
        val link = xtream ?: return@withContext null
        val (key, url) = when (channel.type) {
            ContentType.MOVIE -> {
                val id = XtreamCatalog.streamRef(channel.url).second
                "m$id" to link.api("&action=get_vod_info&vod_id=$id")
            }
            ContentType.SERIES -> {
                val id = channel.seriesId ?: return@withContext null
                "s$id" to link.api("&action=get_series_info&series_id=$id")
            }
            else -> return@withContext null
        }
        detailsCache[key]?.let { return@withContext it }
        try {
            val (code, body) = httpGet(url, userAgent, extraHeaders)
            if (code !in 200..299) return@withContext null
            val details = xtreamDetails(org.json.JSONObject(body), channel) ?: return@withContext null
            detailsCache[key] = details
            details
        } catch (e: Exception) {
            Log.w(tag, "Details unavailable: ${e.message}")
            null
        }
    }

    override suspend fun testConnection(): String = withContext(Dispatchers.IO) {
        val tmp = File(dir, "test.m3u.tmp")
        val (channels, categories) = try {
            M3UParser.download(def.url, tmp, userAgent, extraHeaders)
            // Only counted: a second copy of a big list would not fit in memory
            guarded { M3UParser.countFile(tmp) }
        } catch (e: Exception) {
            throw SourceException(describeError(e))
        } finally {
            tmp.delete()
        }
        if (channels == 0) throw SourceException(NO_CHANNELS)
        "OK: $channels channels in $categories categories"
    }

    /** Running out of memory becomes a readable error instead of closing the app. */
    private fun <T> guarded(block: () -> T): T = try {
        block()
    } catch (_: OutOfMemoryError) {
        throw SourceException("This playlist is too big for this device's memory")
    }

    override fun readSaved(): List<Category> = try {
        if (!channelsFile.exists()) emptyList()
        else {
            val stamp = snapshotStamp()
            ParsedCache.read(snapshotFile, stamp)
                ?: guarded { parse(channelsFile) }.also { if (it.isNotEmpty()) ParsedCache.write(snapshotFile, stamp, it) }
        }
    } catch (e: Exception) {
        Log.e(tag, "Saved playlist unreadable", e)
        emptyList()
    }

    /** Live channels of an Xtream link playing in the other format because the first one failed. */
    private val switched: MutableSet<String> = java.util.concurrent.ConcurrentHashMap.newKeySet()

    override fun useFallback(channel: Channel): Boolean {
        if (xtream == null || channel.type != ContentType.LIVE) return false
        return if (switched.add(channel.id)) true else { switched.remove(channel.id); false }
    }

    override suspend fun streamUrl(channel: Channel): StreamRequest {
        // Live channels of an Xtream link: the format chosen in Settings (MPEG-TS or HLS)
        val link = xtream
        if (link != null && channel.type == ContentType.LIVE) {
            val (kind, id) = XtreamCatalog.streamRef(channel.url)
            if (kind == "live" && id.isNotEmpty() && id.all { it.isDigit() }) {
                val first = StreamFormat.ext
                val ext = if (channel.id in switched) (if (first == "ts") "m3u8" else "ts") else first
                return StreamRequest(
                    url = link.live(id, ext),
                    userAgent = userAgent,
                    headers = extraHeaders,
                    isHls = ext == "m3u8"
                )
            }
        }
        val channelAgent = channel.headers.entries.firstOrNull { it.key.equals("User-Agent", true) }?.value
        return StreamRequest(
            url = channel.url,
            userAgent = channelAgent ?: userAgent,
            headers = extraHeaders + channel.headers.filterKeys { !it.equals("User-Agent", true) },
            resolveRedirects = channel.url.startsWith("http", ignoreCase = true)
        )
    }

    /** The link typed by the user, otherwise the one named in the playlist. */
    override fun guideUrl(): String? {
        super.guideUrl()?.let { return it }
        return try {
            if (!channelsFile.exists()) null
            else channelsFile.bufferedReader().useLines { lines ->
                lines.map { it.trim().removePrefix("﻿") }.firstOrNull { it.isNotEmpty() }
            }?.let { M3UParser.guideUrl(it) } ?: xtream?.guide()
        } catch (e: Exception) {
            Log.w(tag, "Could not read the guide link: ${e.message}")
            null
        }
    }
}