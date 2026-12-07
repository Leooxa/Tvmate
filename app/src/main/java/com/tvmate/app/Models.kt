package com.tvmate.app

import androidx.compose.runtime.Immutable

/** What a channel entry is. Only live TV for now; films and series can be added later. */
enum class ContentType { LIVE, MOVIE, SERIES }

/** Never changed after it is made: lets Compose skip rows whose channel did not change. */
@Immutable
data class Channel(
    val name: String,
    /** The source's own reference to the stream. Only the source knows how to turn it into a playable link. */
    val url: String,
    val logo: String? = null,
    val number: Int = 0,
    val tvgId: String? = null,
    /** Stable identity: favourites, hidden items and orders are saved with it. */
    val id: String = url,
    /** Headers the source attached to this channel only (for example from #EXTVLCOPT). */
    val headers: Map<String, String> = emptyMap(),
    val type: ContentType = ContentType.LIVE,
    /** Films and series: the server's rating ("7.5"), when it has one. */
    val rating: String? = null,
    /** Series episodes: the series they belong to (the server's series id and name). */
    val seriesId: String? = null,
    val seriesName: String? = null
)

@Immutable
data class Category(
    val name: String,
    val channels: List<Channel>,
    /** TV, films or series: the main page shows one of them at a time. */
    val type: ContentType = ContentType.LIVE,
    /** With several playlists on: the id of the playlist this category comes from (null otherwise). */
    val group: String? = null,
    /** The name to show when [name] carries a playlist prefix to keep it unique. */
    val title: String? = null
)