package com.tvmate.app

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.util.concurrent.ConcurrentHashMap

/**
 * Several enabled playlists shown as one. Every category and channel gets a short prefix of its
 * playlist, so names and ids stay unique even when two playlists hold the same channels, and every
 * request about a channel is handed to the playlist it came from.
 */
class MultiSource(private val parts: List<Pair<SourceDef, ChannelSource>>) : ChannelSource {

    companion object {
        private const val TAG = "MultiSource"
        private const val SEP = '§'
        /** The preference id favourites, orders and hidden items of the combined view are saved under. */
        const val PREFS_ID = "multi"

        fun isMulti(id: String?): Boolean = id?.startsWith("$PREFS_ID:") == true
    }

    override val id: String = "$PREFS_ID:" + parts.joinToString(",") { it.first.id }

    /** Short, stable tag of a playlist, used as the prefix. */
    private fun tagOf(def: SourceDef): String = def.id.filter { it != '-' }.take(8)

    private val byTag: Map<String, ChannelSource> = parts.associate { (def, src) -> tagOf(def) to src }

    private fun wrap(def: SourceDef, ch: Channel): Channel = ch.copy(id = tagOf(def) + SEP + ch.id)

    /** The playlist of [ch] and the channel as that playlist knows it. */
    private fun unwrap(ch: Channel): Pair<ChannelSource, Channel>? {
        val i = ch.id.indexOf(SEP)
        if (i <= 0) return null
        val src = byTag[ch.id.substring(0, i)] ?: return null
        return src to ch.copy(id = ch.id.substring(i + 1))
    }

    private fun partOf(src: ChannelSource): SourceDef? = parts.firstOrNull { it.second === src }?.first

    override suspend fun loadChannels(force: Boolean): ChannelLoad = coroutineScope {
        val results = parts.map { (def, src) ->
            async {
                try {
                    def to src.loadChannels(force)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Playlist ${def.name} failed", e)
                    def to e
                }
            }
        }.awaitAll()

        val loaded = results.mapNotNull { (def, r) -> (r as? ChannelLoad)?.let { def to it } }
        if (loaded.isEmpty()) {
            val first = results.firstNotNullOfOrNull { it.second as? Exception }
            throw (first as? SourceException) ?: SourceException(first?.message ?: "No playlist could be loaded")
        }
        val categories = loaded.flatMap { (def, load) ->
            val tag = tagOf(def)
            load.categories.map { cat ->
                cat.copy(
                    name = tag + SEP + cat.name,
                    title = cat.title ?: cat.name,
                    group = def.id,
                    channels = cat.channels.map { wrap(def, it) }
                )
            }
        }
        ChannelLoad(categories, fromOldCopy = loaded.any { it.second.fromOldCopy } || loaded.size < parts.size)
    }

    override suspend fun streamUrl(channel: Channel): StreamRequest {
        val (src, ch) = unwrap(channel) ?: throw SourceException("Unknown playlist for ${channel.name}")
        return src.streamUrl(ch)
    }

    override fun useFallback(channel: Channel): Boolean =
        unwrap(channel)?.let { (src, ch) -> src.useFallback(ch) } ?: false

    override suspend fun details(channel: Channel): MediaDetails? =
        unwrap(channel)?.let { (src, ch) -> src.details(ch) }

    override suspend fun episodes(series: Channel): List<Channel>? {
        val (src, ch) = unwrap(series) ?: return null
        val def = partOf(src) ?: return null
        return src.episodes(ch)?.map { wrap(def, it) }
    }

    override suspend fun shortEpg(channel: Channel): List<Programme> =
        unwrap(channel)?.let { (src, ch) -> src.shortEpg(ch) } ?: emptyList()

    /** The last guide of every playlist, so a new one only replaces its own part. */
    private val guides = ConcurrentHashMap<String, EpgData>()

    private fun merged(): EpgData? =
        parts.mapNotNull { guides[it.first.id] }.reduceOrNull { a, b -> a.mergedWith(b) }

    override suspend fun epg(
        nowMs: Long,
        current: EpgData?,
        force: Boolean,
        onSaved: (EpgData) -> Unit
    ): EpgResult = coroutineScope {
        if (current == null) guides.clear()
        val messages = parts.map { (def, src) ->
            async {
                try {
                    val r = src.epg(nowMs, guides[def.id], force) { saved ->
                        guides[def.id] = saved
                        merged()?.let(onSaved)
                    }
                    r.data?.let { guides[def.id] = it }
                    r.message?.let { "${def.name}: $it" }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Guide of ${def.name} failed: ${e.message}")
                    "${def.name}: guide error"
                }
            }
        }.awaitAll().filterNotNull()
        EpgResult(merged(), messages.takeIf { it.isNotEmpty() }?.joinToString(". "))
    }

    override fun isEpgStale(): Boolean = parts.any { it.second.isEpgStale() }

    override fun channelsSavedAt(): Long =
        parts.map { it.second.channelsSavedAt() }.filter { it > 0L }.minOrNull() ?: 0L

    override suspend fun testConnection(): String {
        val lines = ArrayList<String>()
        for ((def, src) in parts) lines.add("${def.name}: " + src.testConnection())
        return lines.joinToString("\n")
    }
}
