package com.tvmate.app

/** Used when a source has no user agent of its own. */
internal const val DEFAULT_USER_AGENT = "IPTVPlayer/1.0 (Linux; Android)"

/** Everything the player needs to open one channel. */
data class StreamRequest(
    val url: String,
    val userAgent: String,
    val headers: Map<String, String> = emptyMap(),
    /** Follow redirects before handing the link to the player. Off for single-use links. */
    val resolveRedirects: Boolean = false,
    /** Open the link as HLS even when its address does not end in .m3u8. */
    val isHls: Boolean = false
)

/** The result of loading the channel list. */
class ChannelLoad(
    val categories: List<Category>,
    /** The download failed and this is the older saved copy. */
    val fromOldCopy: Boolean = false
)

/** The result of loading the program guide. [message] says why there is no (new) guide. */
class EpgResult(
    val data: EpgData?,
    val message: String? = null
)

/** What the server tells about a film or a series, for the info at the top of the films / shows page. */
data class MediaDetails(
    val title: String,
    val plot: String = "",
    val cast: String = "",
    val director: String = "",
    val genre: String = "",
    val year: String = "",
    val duration: String = "",
    val rating: String = "",
    val backdrop: String? = null,
    val poster: String? = null
)

/** Live stream format of Xtream Codes servers, chosen in Settings > Playback. MPEG-TS by default. */
internal object StreamFormat {
    @Volatile
    var hls: Boolean = false
    val ext: String get() = if (hls) "m3u8" else "ts"
}

/** An error with a message that can be shown to the user as it is. */
class SourceException(message: String) : Exception(message)

/** One place channels come from. Nothing above this layer knows which type it is. */
interface ChannelSource {
    val id: String

    /**
     * The channels grouped in categories. The saved copy is used while it is recent enough;
     * [force] always downloads. Throws [SourceException] when there is nothing to show.
     */
    suspend fun loadChannels(force: Boolean = false): ChannelLoad

    /** The link and headers to play [channel] right now. Asked again for every play and reload. */
    suspend fun streamUrl(channel: Channel): StreamRequest

    /**
     * [channel] did not start. Returns true when the source has another way to open it,
     * which the next [streamUrl] call will use.
     */
    fun useFallback(channel: Channel): Boolean = false

    /** Description, cast, picture… of a film or series. Null when the source can not tell. */
    suspend fun details(channel: Channel): MediaDetails? = null

    /** The episodes of a series card, when the source loads them only on demand. Null: use the card's own. */
    suspend fun episodes(series: Channel): List<Channel>? = null

    /** A few programmes for one channel, for channels the full guide does not cover. */
    suspend fun shortEpg(channel: Channel): List<Programme> = emptyList()

    /**
     * The program guide around [nowMs]. A saved guide is handed to [onSaved] first, then a newer
     * one is downloaded if the saved one is old or [force] is set. [current] is the guide in memory.
     */
    suspend fun epg(
        nowMs: Long,
        current: EpgData? = null,
        force: Boolean = false,
        onSaved: (EpgData) -> Unit = {}
    ): EpgResult

    /** True when the saved guide is missing or old. */
    fun isEpgStale(): Boolean

    /** When the channel list was last downloaded (epoch milliseconds), 0 = never. */
    fun channelsSavedAt(): Long

    /** Contacts the source without saving anything and describes what it found, or throws. */
    suspend fun testConnection(): String
}

/** "Referer: http://a.com | Origin: http://a.com" -> map. Lines or "|" separate the headers. */
internal fun parseHeaderText(text: String): Map<String, String> {
    val result = LinkedHashMap<String, String>()
    text.split('|', '\n').forEach { part ->
        val i = part.indexOf(':')
        if (i > 0) {
            val name = part.substring(0, i).trim()
            val value = part.substring(i + 1).trim()
            if (isValidHeader(name, value)) result[name] = value
        }
    }
    return result
}

/** The network libraries reject other characters with an exception. */
internal fun isValidHeader(name: String, value: String): Boolean =
    name.isNotEmpty() && name.all { it.code in 0x21..0x7E && it != ':' } &&
            value.isNotEmpty() && value.all { it == '\t' || it.code in 0x20..0x7E }
