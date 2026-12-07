package com.tvmate.app

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.Canvas
import androidx.compose.ui.unit.TextUnit
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import android.os.Bundle
import android.view.TextureView
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.unit.lerp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.C
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.layout.onGloballyPositioned
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

private const val ALL_NAME = "All channels"
private const val FAV_NAME = "★ Favourites"
private const val NO_INFO = "No information"

/** How much settings, dialogs and the other screens are zoomed out, to match the compact main page. */
internal const val SECTION_SCALE = 0.85f

// Main page guide layout
private val GUIDE_NUM_WIDTH = 36.dp
private val GUIDE_LOGO = 30.dp
private val GUIDE_NAME_WIDTH = 158.dp
private val GUIDE_CELLS_GAP = 8.dp
/** Where the programme blocks start, measured from the left of the guide (list padding included). */
private val GUIDE_CELLS_START = 8.dp + GUIDE_NUM_WIDTH + GUIDE_LOGO + 10.dp + GUIDE_NAME_WIDTH + GUIDE_CELLS_GAP
private val GUIDE_BAR_HEIGHT = 30.dp
private val PREVIEW_HEIGHT = 182.dp
/** The preview box with its margins: the guide starts below it. */
private val PREVIEW_BLOCK = PREVIEW_HEIGHT + 18.dp
private const val GUIDE_DP_PER_MIN = 5.4f
private val GUIDE_FOCUS_BG = Color(0xFFE4E6EA)
private val GUIDE_FOCUS_TEXT = Color(0xFF15181D)
private val OVERLAY_PANEL_BG = Color(0xCC1C1F24)
private val OVERLAY_HEADER_BG = Color(0xFF262A30)
private val OVERLAY_CARD_BG = Color(0xF2262A30)
private val OVERLAY_HEADER_H = 44.dp
/** The day column right of the overlay's schedule (while the schedule has the focus). */
private val OVERLAY_DAY_COL_W = 96.dp
private val PLAYLIST_OPTION_H = 60.dp
/** Soft light blue of the overlay: what is on now, the current programme, day labels. */
private val OVERLAY_BLUE = Color(0xFF8AB4F8)
private val PLAYLIST_LEFT_BG = Color(0xFF232629)
private val PLAYLIST_RIGHT_BG = Color(0xFF131619)

private enum class PanelSide { Left, Right }

/** One row of the category list: a category, or the header of a playlist (several playlists on). */
private sealed interface SidebarEntry {
    val key: String

    data class Cat(val category: Category) : SidebarEntry {
        override val key: String get() = category.name
    }

    data class Header(val id: String, val title: String, val open: Boolean, val count: Int) : SidebarEntry {
        override val key: String get() = "\u0000playlist:$id"
    }
}

/**
 * Lives as long as the app's process, not the screen. When Android destroys the screen in the
 * background but keeps the process, the new screen picks everything up from here instead of
 * downloading the channel list again.
 */
private object AppState {
    var categories: List<Category>? = null
    var epg: EpgData? = null
    var sourceId: String? = null     // the source all of this belongs to
    var selectedCategoryName: String? = null
    var selectedType = ContentType.LIVE
    var focusedIndex = 0
    var playingCategoryName = ""
    var resume: Channel? = null
    var wasFullscreen = false
    var wasMini = false

    /** The user closed the app on purpose: next launch starts fresh (new channel list). */
    fun clearSession() {
        categories = null
        selectedCategoryName = null; selectedType = ContentType.LIVE; focusedIndex = 0; playingCategoryName = ""
        resume = null; wasFullscreen = false; wasMini = false
    }
}

/** What a colour button / long-press OK can do. */
private val ACTION_NAMES = listOf(
    "Nothing", "Add / remove favourite", "Reload channel", "Open settings",
    "Next channel", "Previous channel", "Small window / fullscreen"
)

internal sealed interface SettingsPage {
    data object Main : SettingsPage
    data object Categories : SettingsPage
    data object ChannelCategories : SettingsPage
    data class Channels(val category: String) : SettingsPage
    data object Appearance : SettingsPage
    data object LayoutPage : SettingsPage
    data object PlaybackPage : SettingsPage
    data object RemotePage : SettingsPage
    data object ChannelsMenu : SettingsPage
    data object GuidePage : SettingsPage
    data object SourcesPage : SettingsPage
    data object ReorderPlaylists : SettingsPage
    data class EditSource(val sourceId: String?, val type: SourceType? = null) : SettingsPage   // null = a new one
    data object OtherPage : SettingsPage
    data object ManageGroups : SettingsPage
    data object AfrPage : SettingsPage
    data object SkipStepsPage : SettingsPage
    data class Playlist(val id: String) : SettingsPage
    data class PlaylistEpg(val id: String) : SettingsPage
    data class EpgPriority(val id: String) : SettingsPage
    data class Catchup(val id: String) : SettingsPage
    data class PlaylistGroups(val id: String) : SettingsPage
    data class PlaylistGroupsType(val id: String, val type: ContentType) : SettingsPage
    /** The list of extra guide sources; opened from a playlist's EPG sources or from the EPG page. */
    data class EpgSources(val fromPlaylist: String?) : SettingsPage
    data object AboutPage : SettingsPage
    data object WhatsNewPage : SettingsPage
}

/**
 * After a row was moved, scroll just enough to keep it on screen (with one row of margin),
 * so the highlighted row never slides out of view while it is moved repeatedly.
 */
internal suspend fun androidx.compose.foundation.lazy.LazyListState.keepVisible(target: Int) {
    delay(60)   // let the list lay out the new order first
    val visible = layoutInfo.visibleItemsInfo
    if (visible.isEmpty()) return
    val first = visible.first().index
    val last = visible.last().index
    when {
        target <= first + 1 -> scrollToItem((target - 2).coerceAtLeast(0))
        target >= last - 1 -> scrollToItem((target - (last - first) + 2).coerceAtLeast(0))
    }
}

/** Which focus requesters are attached to a laid-out element right now (filled by [trackFocusReady]). */
internal object FocusReady {
    val attached = HashSet<FocusRequester>()
    val version = MutableStateFlow(0)
}

/**
 * Marks [requester] as ready the moment its element has been laid out, and as gone when it leaves the
 * screen. [safeRequest] listens for this instead of waiting a guessed number of frames.
 */
@Composable
internal fun Modifier.trackFocusReady(requester: FocusRequester?): Modifier {
    if (requester == null) return this
    DisposableEffect(requester) {
        onDispose {
            FocusReady.attached.remove(requester)
            FocusReady.version.value++
        }
    }
    return this.onGloballyPositioned {
        if (FocusReady.attached.add(requester)) FocusReady.version.value++
    }
}

/**
 * Requests focus as soon as the target exists: at once when it is already laid out, otherwise the
 * moment it reports in (see [trackFocusReady]). A short frame-by-frame retry stays as a safety net.
 */
internal suspend fun FocusRequester.safeRequest() {
    val me = this
    if (me !in FocusReady.attached) {
        withTimeoutOrNull(400L) { FocusReady.version.first { me in FocusReady.attached } }
    }
    repeat(10) {
        try { requestFocus(); return } catch (_: Exception) { }
        withFrameNanos { }
    }
}

/**
 * When focus enters this container (for example after the gear, or after coming back from
 * fullscreen), send it straight to [requester] instead of the first child, so the wrong row never
 * lights up for a moment. [ready] must say whether the target row exists right now.
 */
@kotlin.OptIn(ExperimentalComposeUiApi::class)
internal fun Modifier.enterAt(requester: FocusRequester, ready: () -> Boolean): Modifier =
    this
        .focusProperties { enter = { if (ready()) requester else FocusRequester.Default } }
        .focusGroup()

private fun uniqueKeys(items: List<String>): List<String> {
    val seen = HashMap<String, Int>()
    return items.map { s ->
        val n = seen[s] ?: 0
        seen[s] = n + 1
        "$s#$n"
    }
}

private fun currentTime(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

internal fun KeyEvent.isDown(k: Key): Boolean = type == KeyEventType.KeyDown && key == k

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "IPTV"
        private const val MAX_ERROR_RETRIES = 5
        private const val PREFS_NAME = "player_prefs"
        private const val KEY_EPG_OFFSET = "epg_offset_hours"
        private const val KEY_LOGO_SOURCE = "logo_source"
        private const val KEY_CAT_ORDER = "category_order"
        private const val KEY_CH_ORDER = "channel_order"
        private const val KEY_HIDDEN_CATS = "hidden_categories"
        private const val KEY_HIDDEN_CHS = "hidden_channels"

        // Live-stream watchdog
        private const val WATCHDOG_MS = 2_000L          // how often we check the stream
        private const val FROZEN_MS = 3_000L            // no new video frame for this long = frozen
        private const val BUFFERING_MS = 20_000L        // buffering this long mid-stream = stuck
        private const val HEALTHY_RESET_MS = 30_000L    // this long of smooth playback resets the retry counter
        private const val MAX_AUTO_RETRIES = 3
        private const val SPINNER_DELAY_MS = 2_000L     // loading spinner only appears after this long
        private const val SKIPPED_FRAMES_LIMIT = 30    // frames skipped while buffering = timestamps restarted
    }

    // ── State ─────────────────────────────────────────────────────────────────

    internal var rawCategories by mutableStateOf<List<Category>>(emptyList())

    internal var categoryOrder by mutableStateOf<List<String>>(emptyList())
    private var channelOrder by mutableStateOf<Map<String, List<String>>>(emptyMap())
    internal var hiddenCategories by mutableStateOf<Set<String>>(emptySet())
    private var hiddenChannels by mutableStateOf<Set<String>>(emptySet())   // channel ids

    // ── Sources ──
    /** Set while the source form is open: its finished source when it should be saved on Back, else null. */
    internal var sourceDraftOnBack: (() -> SourceDef?)? = null

    internal val sourceStore by lazy { SourceStore(this, getSharedPreferences(PREFS_NAME, MODE_PRIVATE)) }
    internal var sources by mutableStateOf<List<SourceDef>>(emptyList())
    /** Channels, films, series of every playlist, as last loaded. */
    internal var playlistStats by mutableStateOf<Map<String, IntArray>>(emptyMap())
    /** Playlist headers of the category list that are unfolded (several playlists on). */
    private val expandedGroups = mutableStateMapOf<String, Boolean>()
    private var playlistOrderChanged = false
    internal var source by mutableStateOf<ChannelSource?>(null)     // the active one
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var loadJob: Job? = null
    private var epgJob: Job? = null
    private var playJob: Job? = null
    private var sourceGeneration = 0     // bumped on every source change: late results are dropped

    /** TV, films or series: the main page shows the categories of one of them. */
    internal var selectedType by mutableStateOf(ContentType.LIVE)
    /** The category last selected in each type, so going back to a type comes back to it. */
    private val typeCategoryMemory = HashMap<ContentType, String>()

    /** The types the source has, in TV, films, series order. Two or more show the type panel. */
    private val availableTypes: List<ContentType> by derivedStateOf {
        val present = rawCategories.mapTo(HashSet()) { it.type }
        ContentType.entries.filter { it in present }
    }

    /** The source's categories of the selected type. */
    private val typedCategories: List<Category> by derivedStateOf {
        rawCategories.filter { it.type == selectedType }
    }

    /**
     * Every category of the selected type INCLUDING "All channels", with the user's order applied
     * and nothing hidden. This is what the settings pages work on.
     */
    internal val settingsCategories: List<Category> by derivedStateOf {
        val all = typedCategories.flatMap { it.channels }.associateBy { it.id }
        val extra = buildList {
            val favs = favouriteIds.mapNotNull { all[it] }
            if (favs.isNotEmpty()) add(Category(FAV_NAME, favs, selectedType))
        }
        buildOrdered(typedCategories, categoryOrder, channelOrder, extra, selectedType)
    }

    /** What the sidebar / channel list actually show: hidden items removed. */
    private val displayCategories: List<Category> by derivedStateOf {
        settingsCategories
            .filter { it.name !in hiddenCategories }
            .map { cat -> cat.copy(channels = cat.channels.filter { it.id !in hiddenChannels }) }
    }

    private var isLoading by mutableStateOf(true)
    private var loadError by mutableStateOf("")

    internal var selectedCategoryName by mutableStateOf(ALL_NAME)
    internal var focusedChannelIndex by mutableIntStateOf(0)
    private var playingChannel by mutableStateOf<Channel?>(null)

    /** Category the playing channel was started from (used for overlay focus + UP/DOWN zapping). */
    private var playingCategoryName by mutableStateOf("")

    /** Last channel the user asked for (also valid while an error screen is shown). */
    private var lastChannel: Channel? = null

    /** Channel to restart when the app comes back to the foreground. */
    private var resumeChannel: Channel? = null

    /** One-shot: the next channel list that appears should focus the playing channel. */
    private var focusPlayingPending by mutableStateOf(false)
    private var restoreChannelIdx by mutableIntStateOf(-1)   // one-shot: focus this channel row (after the gear)
    private var lastFocusInChannels = false                   // where the focus was before it moved to the gear
    private var gearReturnIdx = -1                            // channel that had the focus when the gear took it

    private var isFullscreen by mutableStateOf(false)
    private var miniPlayer by mutableStateOf(false)   // Back from fullscreen: keep playing in a corner window
    private var showOverlay by mutableStateOf(false)

    private var showSettings by mutableStateOf(false)
    internal var settingsPage by mutableStateOf<SettingsPage>(SettingsPage.Main)
    private var settingsMainIdx = 0          // row of the main settings page that was last opened
    private var settingsOrderCatIdx = 0      // row of the "Channels order" category list that was last opened

    private var statusText by mutableStateOf("")

    private var playbackError by mutableStateOf<String?>(null)

    // Loading spinner: true while a channel is starting or the stream is re-buffering.
    private var isLoadingStream by mutableStateOf(false)
    private var loadSession by mutableIntStateOf(0)   // new value per channel request, restarts the 2 s delay

    // Program guide (EPG)
    internal var epg by mutableStateOf<EpgData?>(null)
    // Programmes asked channel by channel, for channels the full guide does not cover
    private var shortGuide by mutableStateOf<Map<String, List<Programme>>>(emptyMap())
    private val shortGuideAsked = HashMap<String, Long>()
    internal var epgStatus by mutableStateOf("Not loaded yet")
    private var whatsNewRelease by mutableStateOf<ReleaseNotes?>(null)

    // ── Customization (all saved in preferences) ──
    private var textSize by mutableIntStateOf(1)          // 0 small, 1 normal, 2 large
    private var rowDensity by mutableIntStateOf(1)        // 0 compact, 1 comfortable
    private var logoStyle by mutableIntStateOf(0)         // 0 rounded, 1 square, 2 none
    private var cornerStyle by mutableIntStateOf(2)       // 0 normal, 1 sharp, 2 round
    private var panelStyle by mutableIntStateOf(2)        // 0 square, 1 rounded, 2 very round (categories + details panels)
    private var focusStyle by mutableIntStateOf(2)        // 0 classic, 1 outline, 2 fill
    private var animMode by mutableIntStateOf(0)          // 0 full, 1 reduced, 2 off
    private var detailsMode by mutableIntStateOf(0)       // 0 right, 1 left, 2 off
    private var sidebarWidthIdx by mutableIntStateOf(1)   // 0 narrow, 1 normal, 2 wide
    private var miniEnabled by mutableStateOf(true)
    private var miniCorner by mutableIntStateOf(0)        // 0 top right, 1 top left, 2 bottom right, 3 bottom left
    private var miniSize by mutableIntStateOf(0)          // 0 fit panel, 1 quarter, 2 third, 3 half
    private var overlayWidthIdx by mutableIntStateOf(1)   // 0 narrow, 1 normal, 2 wide
    private var overlayDimIdx by mutableIntStateOf(1)     // 0 light, 1 normal, 2 dark
    private var bannerSecsIdx by mutableIntStateOf(1)     // 0 = 2 s, 1 = 4 s, 2 = 8 s, 3 = always
    private var bannerProgress by mutableStateOf(true)
    private var bannerNextShow by mutableStateOf(true)
    private var bannerClock by mutableStateOf(false)
    private var bannerNumber by mutableStateOf(false)
    private var bannerResolution by mutableStateOf(false)
    private var blackOnSwitch by mutableStateOf(false)     // setting: black picture while a new channel loads
    private var switchBlack by mutableStateOf(false)       // true from channel pick until the first frame
    private var epgGridEnabled by mutableStateOf(true)       // guide next to the channel overlay in fullscreen
    private var streamHls by mutableStateOf(StreamFormat.hls)
    private var scheduleProg by mutableStateOf<Programme?>(null)  // the programme focused in the overlay's schedule
    private var scheduleFocused by mutableStateOf(false)  // the overlay's schedule (or its days) has the focus
    private var epgEnterHandled = 0                      // the last RIGHT the schedule has acted on
    private var epgEnterTick by mutableIntStateOf(0)   // bumped when RIGHT asks to enter the programme guide
    private var mainCategoriesShown by mutableStateOf(false)   // main page: categories are hidden until LEFT brings them in
    private var overlayCategoriesShown by mutableStateOf(false)   // fullscreen overlay: category list slid in
    private var navExpanded by mutableStateOf(false)      // main page: the side menu shows its labels (focus is in it)
    private var guideFocusTime by mutableLongStateOf(0L)  // guide: start of the programme the focus is on, 0 = now
    private var searchOpen by mutableStateOf(false)
    private var retryNotice by mutableStateOf("")          // "An error occurred … Retrying (2/10)…" while retrying
    private var showTypeChooser by mutableStateOf(false)    // "Playlist type" screen from Settings > Playlists
    private var openSeries by mutableStateOf<VodItem?>(null)  // the episodes page of a series
    private val vodGridStates = HashMap<String, LazyGridState>()
    private val seriesEpisodeMemory = HashMap<String, Int>()
    /** Where the preview box of the main page is (window pixels): the small window plays there. */
    private var previewBounds by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    // Kept in memory so the lists remember where they were: scroll position and last focused row per category
    private val channelListStates = HashMap<String, LazyListState>()
    private val channelFocusMemory = HashMap<String, Int>()
    private var overlayRestoreIdx by mutableIntStateOf(-1)   // one-shot: focus this channel row in the overlay
    private var videoW by mutableIntStateOf(0)    // size of the stream being played (0 = unknown)
    private var videoH by mutableIntStateOf(0)
    private var numberJump by mutableStateOf(true)
    internal var startMode by mutableIntStateOf(0)         // 0 main list, 1 last channel, 2 last category
    private val errorMode = 2                             // on a failure: retry MAX_ERROR_RETRIES times, then the error screen
    internal var keepAlive by mutableStateOf(true)         // foreground service so the Shield does not kill the app
    private val retryLevel = 2                            // frozen streams: normal auto-reload
    private var favouriteIds by mutableStateOf<List<String>>(emptyList())
    // actions for: red, green, yellow, blue, long-press OK
    private var shortcuts by mutableStateOf(listOf(1, 2, 3, 0, 1))
    private var numberBuffer by mutableStateOf("")
    private var showBanner by mutableStateOf(false)      // the now-playing banner is on screen
    private var bannerTick by mutableIntStateOf(0)       // bumped to show the banner again (RIGHT in fullscreen)
    private var bannerFocusTick by mutableIntStateOf(0)  // bumped when RIGHT asks for the panel's tiles
    private var bannerInteract by mutableIntStateOf(0)   // bumped when the focus moves between the tiles
    private var panelFocused = false                     // a tile of the panel has the focus
    private var playerMenu by mutableStateOf(false)      // the Menu key's button bar over the video
    private var subtitleText by mutableStateOf("")       // subtitle cues of the chosen text track
    private var panelTiles by mutableStateOf(false)      // the panel shows its tiles (RIGHT), not only the info (channel switch)
    private var recentIds by mutableStateOf<List<String>>(emptyList())   // channels watched last
    internal var logoSource by mutableStateOf("m3u")   // "m3u" or "epg"
    private var epgOffsetHours by mutableIntStateOf(0)   // guide clock shift, -12..+12 h
    private var nowMs by mutableLongStateOf(System.currentTimeMillis())   // refreshed every 30 s
    private var errorChannelName by mutableStateOf("")

    // ── Player ────────────────────────────────────────────────────────────────

    private var player by mutableStateOf<ExoPlayer?>(null)
    private var videoRatio by mutableFloatStateOf(16f / 9f)   // width / height of the current video
    private var httpFactory: OkHttpDataSource.Factory? = null
    private var playerBuiltWith = ""

    // Watchdog state (main thread only)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var autoRetryCount = 0
    private var failRetryCount = 0          // consecutive failed loads of the current channel
    private var retryRunnable: Runnable? = null
    private var streamWasHealthy = false     // true once the current stream has shown a frame
    private var bufferingSince = 0L
    private var skippedAtBufferingStart = 0
    private var lastRendered = -1L
    private var lastRenderedChange = 0L
    private var healthySince = 0L
    private val watchdog = object : Runnable {
        override fun run() {
            checkStreamHealth()
            mainHandler.postDelayed(this, WATCHDOG_MS)
        }
    }

    // Channel switching: every request gets a token; only the newest one may touch the player.
    private val playToken = AtomicInteger(0)
    @Volatile private var resolveCall: okhttp3.Call? = null

    private val httpClient by lazy {
        Http.client(15, 15)
    }

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        epgOffsetHours = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getInt(KEY_EPG_OFFSET, 0)
        loadUiPrefs()
        checkWhatsNew()
        logoSource = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(KEY_LOGO_SOURCE, "m3u") ?: "m3u"
        sourceStore.migrate()
        sources = sourceStore.sorted()
        source = openEnabled()
        playlistStats = sourceStore.stats()
        loadSourcePrefs()

        // Process still alive from before (screen was destroyed in the background): reuse it all.
        val cached = AppState.categories?.takeIf { AppState.sourceId == source?.id }
        if (cached != null) {
            rawCategories = cached
            isLoading = false
            AppState.epg?.let { epg = it }
            selectedType = AppState.selectedType
            AppState.selectedCategoryName?.let { selectedCategoryName = it }
            focusedChannelIndex = AppState.focusedIndex
            playingCategoryName = AppState.playingCategoryName
            resumeChannel = AppState.resume
            val canResume = AppState.resume != null
            isFullscreen = AppState.wasFullscreen && canResume
            miniPlayer = AppState.wasMini && canResume
        } else {
            // Fresh process. If the last run was never closed by the user, Android killed it:
            // come back to the channel that was playing.
            resumeAfterKill = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getBoolean("session_open", false)
        }

        setContent {
            CompositionLocalProvider(LocalDensity provides appDensity(1f)) {
                SmoothScrolling { TvRoot() }
            }
        }

        if (cached == null) loadChannels()
    }

    /**
     * How lists follow the focus. The list moves before the focus reaches its edge (about one row
     * of look-ahead), and it jumps there at once, without a sliding animation. Items that are
     * already well inside stay put.
     */
    @OptIn(ExperimentalFoundationApi::class)
    private fun smoothScrollSpec(): BringIntoViewSpec = object : BringIntoViewSpec {
        override val scrollAnimationSpec: AnimationSpec<Float> = snap()

        override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
            if (size >= containerSize) return offset            // taller than the list: show its top
            val margin = minOf(containerSize * 0.16f, (containerSize - size) / 2f)
            val trailing = offset + size
            return when {
                offset < margin -> offset - margin                               // near the top: scroll up
                trailing > containerSize - margin -> trailing - (containerSize - margin)  // near the bottom
                else -> 0f
            }
        }
    }

    /**
     * The focused row slides to the middle of the list (over [durationMs]), so the focus stays in
     * one place and the list moves under it.
     */
    @OptIn(ExperimentalFoundationApi::class)
    private fun centeredScrollSpec(durationMs: Int): BringIntoViewSpec = object : BringIntoViewSpec {
        override val scrollAnimationSpec: AnimationSpec<Float> =
            if (durationMs == 0) snap() else tween(durationMs, easing = EaseOut)

        override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
            if (size >= containerSize) offset else offset - (containerSize - size) / 2f
    }

    /** Every list inside follows the focus with [smoothScrollSpec]. */
    @Composable
    private fun SmoothScrolling(content: @Composable () -> Unit) {
        val spec = remember { smoothScrollSpec() }
        ProvideScrollSpec(spec, content)
    }

    /** The text size chosen in Appearance. */
    private fun textFactor() = when (textSize) { 0 -> 0.88f; 2 -> 1.18f; else -> 1f }

    /**
     * The app's density, with the chosen text size. [scale] below 1 draws everything smaller,
     * as if zoomed out. Built from the resources, because a Dialog brings its own density.
     */
    internal fun appDensity(scale: Float): Density =
        Density(resources.displayMetrics.density * scale, resources.configuration.fontScale * textFactor())

    /**
     * Draws [content] at the main page's scale. The main page is designed compact; settings,
     * dialogs and the other screens use bigger sizes, so they are drawn zoomed out to match.
     */
    @Composable
    internal fun ZoomedOut(content: @Composable () -> Unit) {
        CompositionLocalProvider(LocalDensity provides appDensity(SECTION_SCALE), content = content)
    }

    internal fun updateKeepAlive() {
        val intent = android.content.Intent(this, KeepAliveService::class.java)
        try {
            if (keepAlive || Tm.wakeStart.value) androidx.core.content.ContextCompat.startForegroundService(this, intent)
            else stopService(intent)
        } catch (e: Exception) {
            Log.w(TAG, "Keep-alive service: ${e.message}")
        }
    }

    override fun onStart() {
        super.onStart()
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { putBoolean("session_open", true) }
        updateKeepAlive()
        mainHandler.removeCallbacks(watchdog)
        mainHandler.postDelayed(watchdog, WATCHDOG_MS)
        if (rawCategories.isNotEmpty()) loadEpg()
        // Coming back to the app: restart the channel that was playing when we left.
        resumeChannel?.let {
            resumeChannel = null
            autoRetryCount = 0
            playChannel(it, playingCategoryName, auto = true)
        }
    }

    override fun onStop() {
        super.onStop()
        mainHandler.removeCallbacks(watchdog)
        retryRunnable?.let { mainHandler.removeCallbacks(it) }
        retryRunnable = null
        // Leaving the app (Home button, TV standby, other app): kill the stream so
        // no sound keeps playing in the background.
        resumeChannel = playingChannel ?: resumeChannel
        if (isFullscreen) showOverlay = false   // coming back shows the picture, not the channel panel
        if (isFinishing) {
            AppState.clearSession()
        } else {
            AppState.selectedCategoryName = selectedCategoryName
            AppState.selectedType = selectedType
            AppState.focusedIndex = focusedChannelIndex
            AppState.playingCategoryName = playingCategoryName
            AppState.resume = resumeChannel
            AppState.wasFullscreen = isFullscreen
            AppState.wasMini = miniPlayer
        }
        playToken.incrementAndGet()
        playJob?.cancel()
        resolveCall?.cancel()
        player?.release()
        player = null
    }

    override fun onDestroy() {
        super.onDestroy()
        // The user closed the app: let the service go too.
        if (isFinishing) {
            stopService(android.content.Intent(this, KeepAliveService::class.java))
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { putBoolean("session_open", false) }
        }
        player?.release()
        player = null
        mainHandler.removeCallbacks(watchdog)
        scope.cancel()
    }

    // ─── Ordering (logic + persistence) ───────────────────────────────────────

    private fun applyChannelOrder(cat: Category, chOrder: Map<String, List<String>>): Category {
        val order = chOrder[cat.name] ?: return cat
        val idx = HashMap<String, Int>()
        order.forEachIndexed { i, u -> if (!idx.containsKey(u)) idx[u] = i }
        return cat.copy(channels = cat.channels.sortedBy { idx[it.id] ?: Int.MAX_VALUE })
    }

    /** Real categories + "All channels", all orderable. "All channels" is first by default. */
    private fun buildOrdered(
        raw: List<Category>,
        catOrder: List<String>,
        chOrder: Map<String, List<String>>,
        extra: List<Category> = emptyList(),
        type: ContentType = ContentType.LIVE
    ): List<Category> {
        if (raw.isEmpty()) return emptyList()

        val catIdx = HashMap<String, Int>()
        catOrder.forEachIndexed { i, n -> catIdx[n] = i }

        fun prio(name: String): Int? = catIdx[name]

        val real = raw
            .sortedBy { prio(it.name) ?: Int.MAX_VALUE }
            .map { applyChannelOrder(it, chOrder) }
        val all = applyChannelOrder(Category(ALL_NAME, real.flatMap { it.channels }, type), chOrder)

        val extraOrdered = extra.map { applyChannelOrder(it, chOrder) }
        return (listOf(all) + extraOrdered + real).sortedBy {
            prio(it.name) ?: when (it.name) {
                FAV_NAME -> -3
                ALL_NAME -> -1
                else -> Int.MAX_VALUE
            }
        }
    }

    // ─── Favourites, shortcuts, number jump, start ────────────────────────────

    private var longOkHandled = false
    private var resumeAfterKill = false

    private fun toggleFavourite(ch: Channel) {
        val adding = ch.id !in favouriteIds
        favouriteIds = if (adding) favouriteIds + ch.id else favouriteIds - ch.id
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { putString(sourceKey("fav_urls"), JSONArray(favouriteIds).toString()) }
        android.widget.Toast.makeText(
            this,
            if (adding) "★ ${ch.name} added to favourites" else "${ch.name} removed from favourites",
            android.widget.Toast.LENGTH_SHORT
        ).show()
        if (!adding && selectedCategoryName == FAV_NAME && displayCategories.none { it.name == FAV_NAME }) {
            selectedCategoryName = ALL_NAME
            focusedChannelIndex = 0
        }
    }

    /** The channel an action like "favourite" refers to. */
    private fun targetChannel(): Channel? =
        if (isFullscreen && !showOverlay) playingChannel
        else currentCategory().channels.getOrNull(focusedChannelIndex) ?: playingChannel

    private fun runAction(action: Int, ch: Channel? = null) {
        when (action) {
            1 -> (ch ?: targetChannel())?.let { toggleFavourite(it) }
            2 -> lastChannel?.let {
                autoRetryCount = 0
                playChannel(it, playingCategoryName, auto = true)
            }
            3 -> openSettings()
            4 -> zapChannel(+1)
            5 -> zapChannel(-1)
            6 -> when {
                isFullscreen && playbackError == null && miniEnabled -> minimizeToCorner()
                miniPlayer -> { miniPlayer = false; isFullscreen = true; showOverlay = false }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent): Boolean {
        val slot = when (keyCode) {
            android.view.KeyEvent.KEYCODE_PROG_RED -> 0
            android.view.KeyEvent.KEYCODE_PROG_GREEN -> 1
            android.view.KeyEvent.KEYCODE_PROG_YELLOW -> 2
            android.view.KeyEvent.KEYCODE_PROG_BLUE -> 3
            else -> -1
        }
        if (slot >= 0 && !showSettings) {
            val action = shortcuts[slot]
            if (action != 0) { runAction(action); return true }
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun digitOf(k: Key): Int? = when (k) {
        Key.Zero, Key.NumPad0 -> 0
        Key.One, Key.NumPad1 -> 1
        Key.Two, Key.NumPad2 -> 2
        Key.Three, Key.NumPad3 -> 3
        Key.Four, Key.NumPad4 -> 4
        Key.Five, Key.NumPad5 -> 5
        Key.Six, Key.NumPad6 -> 6
        Key.Seven, Key.NumPad7 -> 7
        Key.Eight, Key.NumPad8 -> 8
        Key.Nine, Key.NumPad9 -> 9
        else -> null
    }

    /** Plays the channel whose list number was typed, in the category of the playing channel. */
    private fun jumpToNumber() {
        val n = numberBuffer.toIntOrNull()
        numberBuffer = ""
        if (n == null) return
        syncTypeToPlaying()
        val cat = displayCategories.firstOrNull { it.name == playingCategoryName } ?: currentCategory()
        val ch = cat.channels.getOrNull(n - 1)
        if (ch != null) playChannel(ch, cat.name)
        else android.widget.Toast.makeText(this, "No channel $n", android.widget.Toast.LENGTH_SHORT).show()
    }

    /** Position of this channel in the category it is playing from (what the list shows). */
    private fun numberOf(ch: Channel): Int {
        val cat = displayCategories.firstOrNull { it.name == playingCategoryName } ?: return 0
        return cat.channels.indexOfFirst { it.id == ch.id } + 1
    }

    private fun applyStartMode() {
        val p = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val cat = p.getString(sourceKey("last_cat"), null)
        val mode = if (resumeAfterKill) 1 else startMode
        val id = if (mode == 1) p.getString(sourceKey("last_url"), null) else null
        val ch = if (mode == 1) rawCategories.firstNotNullOfOrNull { c -> c.channels.firstOrNull { it.id == id } } else null
        // The saved channel or category may belong to films or series: show that type first
        val type = ch?.type
            ?: p.getString(sourceKey("last_type"), null)?.let { t -> ContentType.entries.firstOrNull { it.name == t } }
        if (mode != 0 && type != null && type in availableTypes) selectedType = type
        val catOk = cat != null && displayCategories.any { it.name == cat }
        when (mode) {
            1 -> {
                if (ch != null) {
                    if (catOk) selectedCategoryName = cat!!
                    playChannel(ch, if (catOk) cat!! else ALL_NAME)
                }
            }
            2 -> if (catOk) { selectedCategoryName = cat!!; focusedChannelIndex = 0 }
        }
    }

    // ─── Customization settings ───────────────────────────────────────────────

    private fun loadUiPrefs() {
        val p = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        // New defaults (Navy, Blue, Round corners, Very round panels, Fill only): apply them once
        // to installs that still hold the old choices. After that the user's choices stick.
        if (!p.getBoolean("defaults_v4", false)) {
            p.edit {
                remove("ui_theme"); remove("ui_accent"); remove("ui_corner")
                remove("ui_panel"); remove("ui_focus")
                putBoolean("defaults_v4", true)
            }
        }
        TvTheme.themeIndex = p.getInt("ui_theme", 0)
        TvTheme.accentIndex = p.getInt("ui_accent", 0)
        textSize = p.getInt("ui_text", 1)
        rowDensity = p.getInt("ui_density", 1)
        logoStyle = p.getInt("ui_logo", 0)
        cornerStyle = p.getInt("ui_corner", 2)
        focusStyle = p.getInt("ui_focus", 2)
        panelStyle = p.getInt("ui_panel", 2)
        animMode = p.getInt("ui_anim", 0)
        detailsMode = p.getInt("ui_details", 0)
        sidebarWidthIdx = p.getInt("ui_sidebar", 1)
        // The small window has no settings any more: always on, top right, sized to the details panel.
        overlayWidthIdx = p.getInt("ui_ov_width", 1)
        overlayDimIdx = p.getInt("ui_ov_dim", 1)
        bannerSecsIdx = p.getInt("ui_banner_secs", 1)
        bannerProgress = p.getBoolean("ui_banner_prog", true)
        bannerNextShow = p.getBoolean("ui_banner_next", true)
        bannerClock = p.getBoolean("ui_banner_clock", false)
        bannerNumber = p.getBoolean("ui_banner_num", false)
        bannerResolution = p.getBoolean("ui_banner_res", true)
        blackOnSwitch = p.getBoolean("ui_black_switch", false)
        epgGridEnabled = p.getBoolean("ui_epg_grid", true)
        numberJump = p.getBoolean("ui_num_jump", true)
        startMode = p.getInt("ui_start", 0)
        StreamFormat.hls = p.getInt("stream_format", 0) == 1
        Tm.load(p)
        keepAlive = p.getBoolean("ui_keep_alive", true)
        shortcuts = listOf(
            p.getInt("sc_red", 1), p.getInt("sc_green", 2), p.getInt("sc_yellow", 3),
            p.getInt("sc_blue", 0), p.getInt("sc_ok", 1)
        )
    }

    internal fun putInt(key: String, v: Int) = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { putInt(key, v) }
    internal fun putBool(key: String, v: Boolean) = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { putBoolean(key, v) }

    private fun setShortcut(slot: Int, action: Int) {
        shortcuts = shortcuts.toMutableList().also { it[slot] = action }
        putInt(listOf("sc_red", "sc_green", "sc_yellow", "sc_blue", "sc_ok")[slot], action)
    }

    /** Animation length following the "Animations" setting. */
    internal fun ms(v: Int): Int = when (animMode) { 0 -> v; 1 -> v / 2; else -> 0 }

    /**
     * The light highlight behind a focused row, faded in and out instead of switched, so moving
     * the focus looks like a glide from row to row. Fades from a see-through copy of the same
     * colour (fading from plain transparent black would flash dark grey on the way).
     */
    @Composable
    private fun focusFill(focused: Boolean, on: Color = GUIDE_FOCUS_BG, off: Color = Color.Transparent): Color =
        focusFillState(focused, on, off).value

    /**
     * [focusFill] as a state, for [fill]: read while drawing, the fade repaints the row each frame
     * instead of rebuilding it.
     */
    @Composable
    private fun focusFillState(focused: Boolean, on: Color = GUIDE_FOCUS_BG, off: Color = Color.Transparent): State<Color> {
        val offColor = if (off == Color.Transparent) on.copy(alpha = 0f) else off
        // Inside a list with a gliding highlight, the highlight shows the focus instead
        val glide = LocalGlide.current
        val target = if (focused && (glide == null || glide.color != on)) on else offColor
        return animateColorAsState(target, tween(ms(170)), label = "focusFill")
    }

    /** Paints an animated colour behind the content, in the draw step only (put a clip before it for corners). */
    private fun Modifier.fill(color: State<Color>): Modifier = drawBehind {
        val c = color.value
        if (c.alpha > 0f) drawRect(c)
    }

    /** Text / icon colour that changes together with [focusFill]. */
    @Composable
    private fun focusInk(focused: Boolean, normal: Color, on: Color = GUIDE_FOCUS_TEXT): Color =
        animateColorAsState(if (focused) on else normal, tween(ms(170)), label = "focusInk").value

    /** Any colour that should change smoothly instead of jumping. */
    @Composable
    private fun Color.smooth(): Color = animateColorAsState(this, tween(ms(170)), label = "smoothColor").value

    /** Corner radius of the categories and details panels. */
    private fun panelRadius() = when (panelStyle) { 1 -> 18.dp; 2 -> 30.dp; else -> 0.dp }

    /** Gives a panel rounded corners and a little breathing room so the rounding is visible. */
    private fun Modifier.panelFrame(sides: PanelSide): Modifier {
        if (panelStyle == 0) return this
        val gap = 8.dp
        return this
            .padding(
                start = if (sides == PanelSide.Left) gap else 0.dp,
                end = if (sides == PanelSide.Right) gap else 0.dp,
                top = 4.dp,
                bottom = gap
            )
            .clip(RoundedCornerShape(panelRadius()))
    }

    private fun rowHeight() = if (rowDensity == 0) 56.dp else 68.dp
    private fun catRowHeight() = if (rowDensity == 0) 34.dp else 39.dp
    private fun sidebarWidth() = when (sidebarWidthIdx) { 0 -> 200.dp; 2 -> 320.dp; else -> 260.dp }
    private fun overlayListWidth() = when (overlayWidthIdx) { 0 -> 320.dp; 2 -> 460.dp; else -> 380.dp }
    private fun overlayDim() = when (overlayDimIdx) { 0 -> 0.35f; 2 -> 0.8f; else -> 0.6f }
    private fun bannerHideMs(): Long? = when (bannerSecsIdx) { 0 -> 2_000L; 2 -> 8_000L; 3 -> null; else -> 4_000L }

    // Auto-reload strictness: off / gentle / normal / aggressive
    private val frozenMs get() = when (retryLevel) { 1 -> 6_000L; 3 -> 1_500L; else -> FROZEN_MS }
    private val bufferingMs get() = when (retryLevel) { 1 -> 30_000L; 3 -> 10_000L; else -> BUFFERING_MS }
    private val maxRetries get() = when (retryLevel) { 0 -> 0; 1 -> 2; 3 -> 5; else -> MAX_AUTO_RETRIES }
    private val skippedLimit get() = when (retryLevel) { 1 -> 60; 3 -> 15; else -> SKIPPED_FRAMES_LIMIT }

    private fun detailsVisible(maxW: Dp) = maxW >= 880.dp && detailsMode != 2

    /** With the details panel showing, the small window sits inside it, at the top. */
    private fun miniFitsPanel(maxW: Dp): Boolean = detailsVisible(maxW)

    private val detailsPanelWidth = 380.dp   // width of the details panel (the small window fills it)
    private val miniInset = 0.dp   // space between the small window and the edge of the panel
    private fun panelGapOut() = if (panelStyle != 0) 8.dp else 0.dp
    private fun panelGapTop() = if (panelStyle != 0) 4.dp else 0.dp
    private fun miniFitWidth() = detailsPanelWidth - panelGapOut() - miniInset * 2

    // ─── Sources ──────────────────────────────────────────────────────────────

    internal fun openSource(def: SourceDef): ChannelSource = sourceStore.open(def) { "tvg" }

    /** The enabled playlists: one of them as it is, several combined into one. Null when there is none. */
    internal fun openEnabled(): ChannelSource? {
        val list = sourceStore.enabled()
        return when (list.size) {
            0 -> null
            1 -> openSource(list[0])
            else -> MultiSource(list.map { it to openSource(it) })
        }
    }

    /** Ids of the playlists the main page shows right now. */
    internal fun enabledIds(): Set<String> = sourceStore.enabled().mapTo(HashSet()) { it.id }

    /** Preference name of something that is saved separately for every source. */
    private fun sourceKey(name: String): String {
        val id = source?.id
        return sourceStore.key(name, if (MultiSource.isMulti(id)) MultiSource.PREFS_ID else id ?: "none")
    }

    /** Turns a playlist on or off in the main page. The last enabled one stays on. */
    internal fun togglePlaylist(def: SourceDef) {
        val on = enabledIds()
        if (def.id in on && on.size <= 1) {
            toast(getString(R.string.playlist_keep_one))
            return
        }
        sourceStore.setEnabled(def.id, def.id !in on)
        sources = sourceStore.sorted()
        activateSources()
    }

    /** Stops everything belonging to the current playlists and shows the enabled ones. */
    internal fun activateSources() {
        sourceGeneration++
        loadJob?.cancel()
        epgJob?.cancel()
        cancelPlayback()
        playingChannel = null
        lastChannel = null
        resumeChannel = null
        resumeAfterKill = false
        playingCategoryName = ""
        playbackError = null
        statusText = ""
        showOverlay = false
        miniPlayer = false
        isFullscreen = false
        AppState.clearSession()
        AppState.epg = null
        channelListStates.clear(); channelFocusMemory.clear()
        rawCategories = emptyList()
        epg = null
        shortGuide = emptyMap()
        shortGuideAsked.clear()
        epgStatus = "Not loaded yet"
        selectedType = ContentType.LIVE
        typeCategoryMemory.clear()
        openSeries = null
        vodGridStates.clear()
        seriesEpisodeMemory.clear()
        detailsMemo.clear()
        selectedCategoryName = ALL_NAME
        focusedChannelIndex = 0
        loadError = ""

        source = openEnabled()
        sourceStore.activeId = sourceStore.enabled().firstOrNull()?.id
        expandedGroups.clear()
        loadSourcePrefs()
        loadChannels()
    }

    private fun saveSource(def: SourceDef) {
        val old = sources.firstOrNull { it.id == def.id }
        val isActive = def.id in enabledIds()
        // A new playlist starts enabled, next to the ones already on
        sourceStore.save(if (old == null) def.copy(enabled = true) else def)
        sources = sourceStore.sorted()
        // A new source, or the connection of an enabled one changed: load it now
        if (old == null || (isActive && old.connectionDiffers(def))) {
            showSettings = false
            settingsPage = SettingsPage.Main
            activateSources()
        } else {
            if (isActive && source?.id == def.id) source = openSource(def)
            settingsPage = SettingsPage.SourcesPage
        }
    }

    internal fun deleteSource(def: SourceDef) {
        val wasActive = def.id in enabledIds()
        sourceStore.delete(def.id)
        sources = sourceStore.sorted()
        settingsPage = SettingsPage.SourcesPage
        if (wasActive) activateSources()
    }

    /** Where Back from "Reorder groups" goes when it was opened from a playlist's Manage groups. */
    internal var categoriesReturn: SettingsPage? = null

    internal fun playlistName(id: String): String = sources.firstOrNull { it.id == id }?.name ?: ""

    /**
     * Saves a change made on a playlist's page right away, as TiviMate does. Only what the change
     * needs is reloaded: nothing, the guide, or the playlists.
     */
    internal fun updateSource(def: SourceDef) {
        val old = sources.firstOrNull { it.id == def.id } ?: return
        if (old == def) return
        sourceStore.save(def)
        sources = sourceStore.sorted()
        if (def.id !in enabledIds()) return
        when {
            old.onlyGuideDiffers(def) -> {
                source = openEnabled()
                epg = null
                epgJob?.cancel(); epgJob = null
                loadEpg()
            }
            old.connectionDiffers(def) -> activateSources()
            else -> source = openEnabled()
        }
    }

    /** The categories of one playlist (all categories with a single playlist on) of one type. */
    internal fun playlistGroups(id: String, type: ContentType): List<Category> =
        rawCategories.filter { it.type == type && (it.group == null || it.group == id) }

    internal fun setGroupsHidden(names: Collection<String>, hidden: Boolean) {
        hiddenCategories = if (hidden) hiddenCategories + names else hiddenCategories - names.toSet()
        saveOrders()
    }

    /**
     * A playlist with "Show newly added groups" off: groups it did not have before start hidden.
     * The first load only remembers what is there.
     */
    private fun hideNewGroups(loaded: List<Category>) {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        var hide = emptySet<String>()
        sourceStore.enabled().forEach { def ->
            val names = loaded.filter { it.group == null || it.group == def.id }.map { it.name }
            val key = "known_groups@" + def.id
            val known = prefs.getString(key, null)?.let { j -> JSONArray(j).let { a -> List(a.length()) { a.getString(it) }.toSet() } }
            if (known != null && !def.showNewGroups) hide = hide + names.filter { it !in known }
            prefs.edit { putString(key, JSONArray(names.distinct()).toString()) }
        }
        if (hide.isNotEmpty()) setGroupsHidden(hide, true)
    }

    private var startUpdateDone = false
    private var epgStartDone = false

    /** "Clear EPG": the saved guides of every playlist go; the next update downloads them again. */
    internal fun clearEpg() {
        epgJob?.cancel(); epgJob = null
        sources.forEach { d ->
            sourceStore.cacheDir(d.id).listFiles { f -> f.name.startsWith("epg") }?.forEach { it.delete() }
        }
        epg = null
        AppState.epg = null
        shortGuide = emptyMap()
        shortGuideAsked.clear()
        epgStatus = "Cleared"
    }

    /** Favourites, hidden items and orders of the active source. */
    private fun loadSourcePrefs() {
        favouriteIds = emptyList()
        recentIds = emptyList()
        hiddenCategories = emptySet()
        hiddenChannels = emptySet()
        categoryOrder = emptyList()
        channelOrder = emptyMap()
        if (source == null) return
        try {
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(sourceKey("fav_urls"), null)?.let { j ->
                val a = JSONArray(j); favouriteIds = List(a.length()) { a.getString(it) }
            }
            recentIds = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(sourceKey("recent"), null)
                ?.let { j -> val a = JSONArray(j); List(a.length()) { a.getString(it) } } ?: emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load favourites", e)
        }
        loadOrders()
    }

    // ─── Order storage ────────────────────────────────────────────────────────

    private fun loadOrders() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        try {
            prefs.getString(sourceKey(KEY_HIDDEN_CATS), null)?.let { s ->
                val arr = JSONArray(s)
                hiddenCategories = List(arr.length()) { arr.getString(it) }.toSet()
            }
            prefs.getString(sourceKey(KEY_HIDDEN_CHS), null)?.let { s ->
                val arr = JSONArray(s)
                hiddenChannels = List(arr.length()) { arr.getString(it) }.toSet()
            }
            prefs.getString(sourceKey(KEY_CAT_ORDER), null)?.let { s ->
                val arr = JSONArray(s)
                categoryOrder = List(arr.length()) { arr.getString(it) }
            }
            prefs.getString(sourceKey(KEY_CH_ORDER), null)?.let { s ->
                val obj = JSONObject(s)
                val map = HashMap<String, List<String>>()
                obj.keys().forEach { key ->
                    val arr = obj.getJSONArray(key)
                    map[key] = List(arr.length()) { arr.getString(it) }
                }
                channelOrder = map
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load order", e)
        }
    }

    internal fun saveOrders() {
        if (source == null) return
        val chObj = JSONObject()
        channelOrder.forEach { (k, v) -> chObj.put(k, JSONArray(v)) }
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit {
            putString(sourceKey(KEY_CAT_ORDER), JSONArray(categoryOrder).toString())
            putString(sourceKey(KEY_CH_ORDER), chObj.toString())
            putString(sourceKey(KEY_HIDDEN_CATS), JSONArray(hiddenCategories.toList()).toString())
            putString(sourceKey(KEY_HIDDEN_CHS), JSONArray(hiddenChannels.toList()).toString())
        }
    }

    private fun toggleCategoryHidden(name: String) {
        hiddenCategories = if (name in hiddenCategories) hiddenCategories - name else hiddenCategories + name
        saveOrders()
    }

    private fun toggleChannelHidden(id: String) {
        hiddenChannels = if (id in hiddenChannels) hiddenChannels - id else hiddenChannels + id
        saveOrders()
    }

    private fun unhideAll() {
        hiddenCategories = emptySet()
        hiddenChannels = emptySet()
        saveOrders()
    }

    private fun moveCategory(name: String, delta: Int) {
        val names = settingsCategories.map { it.name }.toMutableList()
        val i = names.indexOf(name)
        val j = i + delta
        if (i < 0 || j !in names.indices) return
        names.add(j, names.removeAt(i))
        categoryOrder = names
        saveOrders()
    }

    private fun moveChannel(catName: String, index: Int, delta: Int) {
        val ids = settingsCategories.firstOrNull { it.name == catName }
            ?.channels?.map { it.id }?.toMutableList() ?: return
        val j = index + delta
        if (index !in ids.indices || j !in ids.indices) return
        ids.add(j, ids.removeAt(index))
        channelOrder = channelOrder + (catName to ids)
        saveOrders()
    }

    internal fun sortCategoriesAz() {
        categoryOrder = settingsCategories.map { it.name }.sortedBy { it.lowercase() }
        saveOrders()
    }

    private fun sortChannelsAz(catName: String) {
        val sorted = settingsCategories.firstOrNull { it.name == catName }
            ?.channels?.sortedBy { it.name.lowercase() }?.map { it.id } ?: return
        channelOrder = channelOrder + (catName to sorted)
        saveOrders()
    }

    private fun resetOrder() {
        categoryOrder = emptyList()
        channelOrder = emptyMap()
        saveOrders()
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private fun currentCategory(): Category =
        displayCategories.firstOrNull { it.name == selectedCategoryName }
            ?: displayCategories.firstOrNull()
            ?: Category(ALL_NAME, emptyList())

    /** Opens the channel overlay on top of the video, focused on the channel that is playing. */
    private fun openOverlay() {
        syncTypeToPlaying()
        val pc = playingCategoryName
        if (pc.isNotEmpty() && displayCategories.any { it.name == pc }) {
            selectedCategoryName = pc
        }
        val playingId = playingChannel?.id
        focusPlayingPending = playingId != null &&
                currentCategory().channels.any { it.id == playingId }
        overlayCategoriesShown = false     // the overlay opens on the channels; LEFT brings the categories
        scheduleFocused = false
        showOverlay = true
    }

    /**
     * OK on a channel. If it is the one already playing (and not failed) it is NOT reloaded:
     * we only go to / stay in fullscreen. Any other channel starts normally.
     */
    private fun openChannel(ch: Channel) {
        if (ch.id == playingChannel?.id && playbackError == null) {
            miniPlayer = false
            isFullscreen = true
            showOverlay = false
        } else {
            // On the main page a TV channel first plays in the preview window; clicking the playing
            // one again goes fullscreen (above). Films, the overlay and "small window off" go fullscreen.
            val stayMini = !isFullscreen && miniEnabled && ch.type == ContentType.LIVE
            playChannel(ch)
            if (stayMini) { miniPlayer = true; isFullscreen = false }
            showOverlay = false
        }
    }

    /** Fullscreen -> small window, with the list showing the playing channel highlighted. */
    private fun minimizeToCorner() {
        syncTypeToPlaying()
        val pc = playingCategoryName
        if (pc.isNotEmpty() && displayCategories.any { it.name == pc }) {
            selectedCategoryName = pc
        }
        val playingId = playingChannel?.id
        focusPlayingPending = playingId != null &&
                currentCategory().channels.any { it.id == playingId }
        showOverlay = false
        miniPlayer = true
        isFullscreen = false
    }

    /** UP = next channel (+1), DOWN = previous channel (-1), wrapping around. */
    private fun zapChannel(delta: Int) {
        val current = lastChannel ?: return
        if (current.type != ContentType.LIVE) return
        syncTypeToPlaying()
        val cat = displayCategories.firstOrNull { it.name == playingCategoryName } ?: currentCategory()
        val list = cat.channels
        if (list.isEmpty()) return
        val idx = list.indexOfFirst { it.id == current.id }
        val next = if (idx < 0) 0 else (idx + delta + list.size) % list.size
        playChannel(list[next], cat.name)
    }

    /**
     * Selecting the category that is already selected changes nothing (it used to reset the highlighted
     * channel to the first one, which flashed the first channel's logo in the details panel).
     * On the main page a newly selected category starts on the row its list remembers.
     */
    private fun selectCategory(category: Category, remember: Boolean = false) {
        if (selectedCategoryName == category.name) return
        selectedCategoryName = category.name
        guideFocusTime = 0L
        focusedChannelIndex = if (remember)
            (channelFocusMemory[listKey(category)] ?: 0).coerceIn(0, (category.channels.size - 1).coerceAtLeast(0))
        else 0
    }

    /** "All channels" and "★ Favourites" exist once per type: lists remember their place per type. */
    private fun listKey(category: Category): String = "${category.type.name}|${category.name}"

    /** Shows the categories of [type], on the category last selected there. */
    private fun selectType(type: ContentType) {
        if (type == selectedType) return
        // Leaving TV for films or series: the TV channel in the small window stops (like Back on it)
        if (type != ContentType.LIVE && !isFullscreen && playingChannel?.type == ContentType.LIVE) {
            cancelPlayback()
            playingChannel = null
            playbackError = null
            statusText = ""
            retryNotice = ""
            miniPlayer = false
        }
        typeCategoryMemory[selectedType] = selectedCategoryName
        selectedType = type
        val name = typeCategoryMemory[type]?.takeIf { n -> displayCategories.any { it.name == n } } ?: ALL_NAME
        selectedCategoryName = name
        val cat = currentCategory()
        focusedChannelIndex = (channelFocusMemory[listKey(cat)] ?: 0)
            .coerceIn(0, (cat.channels.size - 1).coerceAtLeast(0))
    }

    /** Before the player's lists are used: show the type of the playing channel. */
    private fun syncTypeToPlaying() {
        val type = (playingChannel ?: lastChannel)?.type ?: return
        if (type != selectedType && type in availableTypes) {
            typeCategoryMemory[selectedType] = selectedCategoryName
            selectedType = type
            selectedCategoryName = typeCategoryMemory[type] ?: ALL_NAME
        }
    }

    private fun openSettings() {
        settingsPage = SettingsPage.Main
        settingsMainIdx = 0
        showSettings = true
    }

    private fun settingsBack() {
        when (settingsPage) {
            SettingsPage.Main -> showSettings = false
            SettingsPage.Categories -> {
                settingsPage = categoriesReturn ?: SettingsPage.ManageGroups
                categoriesReturn = null
            }
            SettingsPage.ChannelCategories -> settingsPage = SettingsPage.ManageGroups
            is SettingsPage.Playlist -> settingsPage = SettingsPage.SourcesPage
            is SettingsPage.PlaylistEpg -> settingsPage = SettingsPage.Playlist(settingsPage.let { (it as SettingsPage.PlaylistEpg).id })
            is SettingsPage.Catchup -> settingsPage = SettingsPage.Playlist((settingsPage as SettingsPage.Catchup).id)
            is SettingsPage.PlaylistGroups -> settingsPage = SettingsPage.Playlist((settingsPage as SettingsPage.PlaylistGroups).id)
            is SettingsPage.EpgPriority -> settingsPage = SettingsPage.PlaylistEpg((settingsPage as SettingsPage.EpgPriority).id)
            is SettingsPage.PlaylistGroupsType -> settingsPage = SettingsPage.PlaylistGroups((settingsPage as SettingsPage.PlaylistGroupsType).id)
            is SettingsPage.EpgSources -> settingsPage =
                (settingsPage as SettingsPage.EpgSources).fromPlaylist?.let { SettingsPage.PlaylistEpg(it) } ?: SettingsPage.GuidePage
            SettingsPage.ManageGroups -> settingsPage = SettingsPage.ChannelsMenu
            SettingsPage.AfrPage, SettingsPage.SkipStepsPage -> settingsPage = SettingsPage.PlaybackPage
            SettingsPage.Appearance, SettingsPage.PlaybackPage, SettingsPage.RemotePage,
            SettingsPage.ChannelsMenu, SettingsPage.GuidePage, SettingsPage.SourcesPage, SettingsPage.OtherPage ->
                settingsPage = SettingsPage.Main
            SettingsPage.LayoutPage -> settingsPage = SettingsPage.Appearance
            SettingsPage.AboutPage, SettingsPage.WhatsNewPage -> settingsPage = SettingsPage.OtherPage
            is SettingsPage.Channels -> settingsPage = SettingsPage.ChannelCategories
            SettingsPage.ReorderPlaylists -> {
                settingsPage = SettingsPage.SourcesPage
                // the category list follows the new order (reloaded once, when leaving the page)
                if (playlistOrderChanged && MultiSource.isMulti(source?.id)) activateSources()
                playlistOrderChanged = false
            }
            // Back from the source form keeps what was typed: a complete new source (or a changed
            // one) is saved just as with "Save". An incomplete form is left without saving; with no
            // playlist yet that goes back to the playlist type screen.
            is SettingsPage.EditSource -> {
                val draft = sourceDraftOnBack?.invoke()
                if (draft != null) saveSource(draft)
                else if (sources.isEmpty()) showSettings = false
                else settingsPage = SettingsPage.SourcesPage
            }
        }
    }

    internal fun changeLogoSource(source: String) {
        logoSource = source
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { putString(KEY_LOGO_SOURCE, source) }
    }

    /** Picture for a channel, following the setting; falls back to the other source when one is missing. */
    private fun logoFor(ch: Channel): String? {
        val fromEpg = epg?.logoFor(ch)
        val fromM3u = ch.logo?.takeIf { it.isNotBlank() }
        val preferEpg = when (logoPrefs[ch.id]) {
            1 -> false
            2 -> true
            else -> logoSource == "epg"
        }
        return if (preferEpg) fromEpg ?: fromM3u else fromM3u ?: fromEpg
    }

    /** Channel id -> the playlist's "Logos priority", only for playlists that do not use the default. */
    private val logoPrefs: Map<String, Int> by derivedStateOf {
        val own = sources.filter { it.logoPriority != 0 }.associate { it.id to it.logoPriority }
        if (own.isEmpty()) emptyMap()
        else {
            val single = sourceStore.enabled().singleOrNull()?.id
            val m = HashMap<String, Int>()
            rawCategories.forEach { cat ->
                val pref = own[cat.group ?: single ?: return@forEach] ?: return@forEach
                cat.channels.forEach { m[it.id] = pref }
            }
            m
        }
    }

    // ─── Program guide (EPG) ──────────────────────────────────────────────────

    /** Real time moved by the user's guide offset. */
    private fun epgNow(): Long = System.currentTimeMillis() + epgOffsetHours * 3_600_000L

    private fun changeEpgOffset(delta: Int) {
        val v = (epgOffsetHours + delta).coerceIn(-12, 12)
        if (v == epgOffsetHours) return
        epgOffsetHours = v
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { putInt(KEY_EPG_OFFSET, v) }
        nowMs = epgNow()
        epg = null          // forces a re-read of the saved file around the new time
        loadEpg()
    }

    private fun currentProgramme(ch: Channel): Programme? =
        epg?.current(ch, nowMs) ?: shortGuide[ch.id]?.firstOrNull { nowMs >= it.start && nowMs < it.stop }

    private fun nextProgramme(ch: Channel): Programme? =
        epg?.next(ch, nowMs) ?: shortGuide[ch.id]?.firstOrNull { it.start >= nowMs }

    /**
     * What one guide row shows: the programme on now and the ones after it. A channel without guide
     * data gets one-hour "No information" blocks, so it can still be browsed like the others.
     */
    private fun guideProgrammes(ch: Channel): List<Programme> {
        if (ch.type != ContentType.LIVE) return emptyList()
        val start = floorHour(nowMs)
        return fillGaps(upcomingProgrammes(ch), start, start + 24 * 3_600_000L)
    }

    /** Start of the local hour of [ms] (plain arithmetic: called for every guide block). */
    private fun floorHour(ms: Long): Long = floorLocal(ms, 3_600_000L)

    /** [ms] rounded down to a whole [step] of local time. */
    private fun floorLocal(ms: Long, step: Long): Long {
        val off = java.util.TimeZone.getDefault().getOffset(ms)
        return Math.floorDiv(ms + off, step) * step - off
    }

    /**
     * [list] from [from] to [to] with no holes: time without a programme becomes "No information"
     * blocks that end on the hour, so rows with little or no guide data still line up with the others.
     */
    private fun fillGaps(list: List<Programme>, from: Long, to: Long): List<Programme> {
        val out = ArrayList<Programme>(list.size + 8)
        var cursor = from
        fun fillTo(end: Long) {
            while (cursor < end) {
                val next = minOf(floorHour(cursor) + 3_600_000L, end)
                out.add(Programme(cursor, next, NO_INFO, null))
                cursor = next
            }
        }
        for (p in list) {
            if (p.stop <= cursor) continue
            fillTo(p.start)
            out.add(p)
            cursor = maxOf(cursor, p.stop)
        }
        fillTo(to)
        return out
    }

    /** The time the guide focus stands at: never in the past. */
    private fun guideTime(): Long = if (guideFocusTime == 0L) nowMs else maxOf(guideFocusTime, nowMs)

    /** Index of the programme the guide focus is on in [list], -1 when there is none. */
    private fun guideIndex(list: List<Programme>): Int {
        val t = guideTime()
        return list.indexOfFirst { it.stop > t }
    }

    /**
     * Moves the guide focus one programme along [ch]'s row. False when it can not move left any more
     * (the focus is on the programme on now): LEFT then goes on to the categories.
     */
    private fun guideStep(ch: Channel, delta: Int): Boolean {
        val list = guideProgrammes(ch)
        val i = guideIndex(list)
        if (i < 0) return delta > 0
        val j = i + delta
        // Never onto a programme that is already over (the row can start with a filler block that
        // ended before now): stepping there changed nothing and LEFT never reached the categories.
        val nowIdx = list.indexOfFirst { it.stop > nowMs }.coerceAtLeast(0)
        if (j < nowIdx) return false
        if (j > list.lastIndex) return true
        guideFocusTime = if (j == nowIdx) 0L else list[j].start
        return true
    }

    private fun upcomingProgrammes(ch: Channel): List<Programme> =
        epg?.upcoming(ch, nowMs).orEmpty().ifEmpty { shortGuide[ch.id].orEmpty().filter { it.stop > nowMs } }

    /** Asks the source for one channel's programmes, at most every 10 minutes. */
    private suspend fun fetchShortGuide(ch: Channel) {
        val src = source ?: return
        if (epg?.upcoming(ch, nowMs, 1)?.isNotEmpty() == true) return
        val asked = shortGuideAsked[ch.id]
        if (asked != null && SystemClock.elapsedRealtime() - asked < 600_000L) return
        val generation = sourceGeneration
        try {
            val list = src.shortEpg(ch)
            if (generation != sourceGeneration) return
            shortGuideAsked[ch.id] = SystemClock.elapsedRealtime()
            if (list.isNotEmpty()) shortGuide = shortGuide + (ch.id to list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (generation == sourceGeneration) shortGuideAsked[ch.id] = SystemClock.elapsedRealtime()
            Log.w("EPG", "Short guide failed for ${ch.name}: ${e.message}")
        }
    }

    private fun progressOf(p: Programme): Float {
        val total = (p.stop - p.start).toFloat()
        return if (total <= 0f) 0f else ((nowMs - p.start) / total).coerceIn(0f, 1f)
    }

    private fun fmtTime(ms: Long): String = HHMM.format(java.time.Instant.ofEpochMilli(ms))

    /** One formatter for every time on screen (it is thread-safe; a new one per call cost a lot in the guide). */
    private val HHMM: java.time.format.DateTimeFormatter =
        java.time.format.DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()).withZone(java.time.ZoneId.systemDefault())

    /**
     * Shows the saved guide right away, then downloads a new one if it is old.
     * Runs in the background; [force] downloads even if the saved file is recent.
     */
    internal fun loadEpg(force: Boolean = false) {
        val src = source ?: return
        if (!force && epg != null && !src.isEpgStale()) return
        if (epgJob?.isActive == true) return
        epgStatus = "Loading…"
        val generation = sourceGeneration
        val channels = rawCategories.flatMap { it.channels }
        val current = epg
        val time = epgNow()

        epgJob = scope.launch {
            try {
                val result = src.epg(time, current, force) { saved -> publishEpg(saved, channels, generation) }
                if (generation != sourceGeneration) return@launch
                val data = result.data
                if (data != null) {
                    withContext(Dispatchers.Default) { publishEpg(data, channels, generation, result.message) }
                } else {
                    epgStatus = result.message ?: "No program guide"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("EPG", "EPG load failed", e)
                if (generation == sourceGeneration) epgStatus = "Guide error"
            }
        }
    }

    /** Called from a background thread. */
    private fun publishEpg(data: EpgData, channels: List<Channel>, generation: Int, note: String? = null) {
        val nowT = epgNow()
        val matched = channels.count { data.idFor(it) != null }
        val showingNow = channels.count { data.current(it, nowT) != null }
        Log.d("EPG", "Matched $matched of ${channels.size} playlist channels")
        Log.d("EPG", "Guide names sample: ${data.sample(15)}")
        channels.asSequence().filter { data.idFor(it) != null }.take(15).forEach {
            val c = data.current(it, nowT)
            Log.d("EPG", "MATCH '${it.name}' -> ${data.idFor(it)} now=${c?.title ?: "NONE"} (${c?.let { p -> fmtTime(p.start) + "-" + fmtTime(p.stop) } ?: ""})")
        }
        Log.d(
            "EPG",
            "Unmatched sample: " + channels.asSequence().filter { data.idFor(it) == null }.take(15)
                .joinToString(", ") { "'${it.name}' tvgId=${it.tvgId} -> ${EpgNames.normalize(it.name)}" }
        )
        runOnUiThread {
            if (generation != sourceGeneration) return@runOnUiThread   // the source was switched meanwhile
            epg = data
            AppState.epg = data
            val status = "Updated ${fmtTime(System.currentTimeMillis())}. ${data.fileInfo} " +
                    "${data.channelCount} guide channels have shows in the next 36 h. " +
                    "Matched $matched of ${channels.size} playlist channels, $showingNow with a show right now."
            epgStatus = if (note != null) "$note. $status" else status
        }
    }

    // ─── Channel Loading ──────────────────────────────────────────────────────

    /**
     * Loads the channels of the active source. The source decides between its saved copy and
     * a download. [force] always downloads. [silent] updates without the loading screen.
     */
    internal fun loadChannels(force: Boolean = false, silent: Boolean = false) {
        loadJob?.cancel()
        val src = source
        if (src == null) {
            isLoading = false
            loadError = ""
            return
        }
        if (!silent) {
            isLoading = true
            loadError = ""
        }

        loadJob = scope.launch {
            val result = try {
                src.loadChannels(force)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Loading the channels failed", e)
                if (silent) {
                    toast(getString(R.string.update_failed) + ": " + describeError(e))
                } else {
                    loadError = getString(R.string.load_failed) + "\n" + describeError(e)
                    isLoading = false
                }
                return@launch
            }

            if (result.fromOldCopy) toast(getString(R.string.using_saved_list))
            val loaded = result.categories
            AppState.categories = loaded
            AppState.sourceId = src.id
            rawCategories = loaded
            hideNewGroups(loaded)
            // "Update on app start": the first list may be the saved one, so download it once now
            if (!startUpdateDone) {
                startUpdateDone = true
                if (!force && sourceStore.enabled().any { it.updateOnStart }) mainHandler.post { loadChannels(force = true, silent = true) }
            }
            saveStats(src, loaded)
            if (selectedType !in availableTypes) selectedType = availableTypes.firstOrNull() ?: ContentType.LIVE
            isLoading = false
            loadError = ""
            Log.d(TAG, "Loaded ${loaded.size} categories")
            epgJob?.cancel()     // match the guide against the new list
            epgJob = null
            // "Update on app start" / "Update on playlists change" download the guide again
            val freshGuide = (!epgStartDone && Tm.epgOnStart.value) ||
                    (force && !result.fromOldCopy && Tm.epgOnPlaylistChange.value)
            epgStartDone = true
            loadEpg(force = freshGuide)
            if (silent) {
                if (!result.fromOldCopy) toast(getString(R.string.update_done))
            } else {
                channelListStates.clear(); channelFocusMemory.clear()
                typeCategoryMemory.clear()
                selectedType = availableTypes.firstOrNull() ?: ContentType.LIVE
                selectedCategoryName = ALL_NAME
                focusedChannelIndex = 0
                applyStartMode()
            }
        }
    }

    /** Remembers how many channels, films and series each playlist has, for the Playlists page. */
    private fun saveStats(src: ChannelSource, loaded: List<Category>) {
        val stats = HashMap<String, IntArray>()
        loaded.forEach { cat ->
            val id = cat.group ?: src.id
            val v = stats.getOrPut(id) { IntArray(3) }
            v[cat.type.ordinal] += cat.channels.size
        }
        sourceStore.saveStats(stats)
        playlistStats = sourceStore.stats()
    }

    internal fun toast(text: String) {
        android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_LONG).show()
    }

    // ─── Reusable focusable box ───────────────────────────────────────────────

    @Composable
    internal fun FocusBox(
        modifier: Modifier = Modifier,
        shape: RoundedCornerShape = RoundedCornerShape(10.dp),
        selected: Boolean = false,
        idleColor: Color = Color.Transparent,
        contentAlignment: Alignment = Alignment.CenterStart,
        focusRequester: FocusRequester? = null,
        extraFocusRequester: FocusRequester? = null,
        memoryFocusRequester: FocusRequester? = null,
        onKey: ((KeyEvent) -> Boolean)? = null,
        onFocus: (() -> Unit)? = null,
        /** No focus colour, border or zoom of its own: the content shows the focus itself. */
        plain: Boolean = false,
        onClick: () -> Unit,
        content: @Composable BoxScope.(Boolean) -> Unit
    ) {
        val interaction = remember { MutableInteractionSource() }
        val focused by interaction.collectIsFocusedAsState()
        val effShape = if (plain) shape
        else when (cornerStyle) { 1 -> RoundedCornerShape(3.dp); 2 -> RoundedCornerShape(18.dp); else -> shape }

        if (onFocus != null) {
            LaunchedEffect(focused) { if (focused) onFocus() }
        }

        // The animated values are only read while drawing (never during composition), so a fade
        // repaints the box each frame instead of rebuilding it and its content.
        val bgColor = animateColorAsState(
            targetValue = when {
                plain -> idleColor
                focused && focusStyle != 1 -> TvTheme.focusBg
                selected -> TvTheme.selectedBg
                else -> idleColor
            },
            animationSpec = tween(ms(170)),
            label = "focusBg"
        )
        val borderAlpha = animateFloatAsState(if (!plain && focused && focusStyle != 2) 1f else 0f, tween(ms(170)), label = "focusBorder")
        val scale = animateFloatAsState(if (!plain && focused && focusStyle != 1) 1.03f else 1f, tween(ms(200), easing = FastOutSlowInEasing), label = "focusScale")
        val borderWidth = if (focusStyle == 1) 3.dp else 2.dp
        val accent = TvTheme.accent

        Box(
            modifier = modifier
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(effShape)
                .drawWithCache {
                    val outline = effShape.createOutline(size, layoutDirection, this)
                    // Twice as wide, centred on the edge: the clip above keeps the inner half,
                    // exactly the border width, following the corners
                    val stroke = Stroke(width = borderWidth.toPx() * 2f)
                    onDrawWithContent {
                        val bg = bgColor.value
                        if (bg.alpha > 0f) drawOutline(outline, bg)
                        drawContent()
                        val a = borderAlpha.value
                        if (a > 0f) drawOutline(outline, accent.copy(alpha = a), style = stroke)
                    }
                }
                .then(if (onKey != null) Modifier.onPreviewKeyEvent { onKey(it) } else Modifier)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .then(if (extraFocusRequester != null) Modifier.focusRequester(extraFocusRequester) else Modifier)
                .then(if (memoryFocusRequester != null) Modifier.focusRequester(memoryFocusRequester) else Modifier)
                .trackFocusReady(focusRequester)
                .trackFocusReady(extraFocusRequester)
                .trackFocusReady(memoryFocusRequester)
                .then(if (plain) Modifier.glideTarget() else Modifier)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick),
            contentAlignment = contentAlignment
        ) {
            this.content(focused)
        }
    }

    // ─── Root ─────────────────────────────────────────────────────────────────

    @Composable
    private fun TvRoot() {
        LaunchedEffect(Unit) {
            while (true) {
                nowMs = epgNow()
                delay(30_000)
            }
        }

        // Guide for the highlighted and the playing channel, when the full guide has nothing
        LaunchedEffect(Unit) {
            snapshotFlow {
                Triple(
                    currentCategory().channels.getOrNull(focusedChannelIndex),
                    playingChannel,
                    nowMs / 600_000L
                )
            }.collectLatest { (focused, playing, _) ->
                delay(600)      // not while scrolling through the list
                focused?.let { fetchShortGuide(it) }
                playing?.let { fetchShortGuide(it) }
            }
        }

        // Lowest priority: with "Confirm exit" on, the first Back on the main screen only asks
        var exitArmedAt by remember { mutableLongStateOf(0L) }
        // Auto frame rate: the screen goes back to its own mode when nothing plays
        LaunchedEffect(Unit) {
            snapshotFlow { playingChannel == null }.collect { if (it) restoreDisplayMode() }
        }
        BackHandler(enabled = Tm.confirmExit.value) {
            val now = System.currentTimeMillis()
            if (now - exitArmedAt < 2500) finish()
            else { exitArmedAt = now; toast("Press Back again to exit") }
        }

        // Back priority: settings → overlay → leave fullscreen → (system: exit app)
        BackHandler(enabled = showSettings || isFullscreen || miniPlayer) {
            when {
                showSettings -> settingsBack()
                isFullscreen && playerMenu -> playerMenu = false
                showOverlay -> showOverlay = false
                // Back while the now-playing banner is showing only hides it
                isFullscreen && showBanner && playbackError == null -> showBanner = false
                isFullscreen && playingChannel?.type.let { it != null && it != ContentType.LIVE } -> {
                    cancelPlayback()
                    playingChannel = null
                    playbackError = null
                    statusText = ""
                    retryNotice = ""
                    miniPlayer = false
                    isFullscreen = false
                }
                isFullscreen && playbackError == null && miniEnabled && failRetryCount == 0 -> {
                    // Keep the channel playing, in a window in the top right corner.
                    minimizeToCorner()
                }
                else -> {
                    // Error screen, or Back pressed again with the small window: stop everything.
                    cancelPlayback()
                    playingChannel = null
                    playbackError = null
                    statusText = ""
                    miniPlayer = false
                    isFullscreen = false
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TvTheme.bgPrimary)
        ) {
            val screen = when {
                isLoading -> 0
                source == null -> 4
                loadError.isNotEmpty() -> 1
                isFullscreen -> 2
                else -> 3
            }
            Crossfade(targetState = screen, animationSpec = tween(ms(220)), label = "screen") { target ->
                when (target) {
                    0 -> LoadingScreen()
                    1 -> ErrorScreen(loadError)
                    2 -> Box(Modifier.fillMaxSize().background(Color.Black))   // the video itself is PlayerSurface
                    4 -> PlaylistTypeScreen(
                        onPick = { type ->
                            settingsPage = SettingsPage.EditSource(null, type)
                            showSettings = true
                        },
                        onCancel = { finish() }
                    )
                    else -> MainLayout()
                }
            }

            openSeries?.let { if (screen == 3) SeriesScreen(it) }

            // One video surface for both modes: it grows and shrinks between the corner window
            // and the full screen, so the change is a smooth morph instead of a cut.
            PlayerSurface()

            // Fullscreen controls (scrim, banner, overlay) sit on top of the video.
            AnimatedVisibility(
                visible = screen == 2,
                enter = fadeIn(tween(ms(300))),
                exit = fadeOut(tween(ms(160)))
            ) {
                FullscreenView()
            }

            if (searchOpen && screen == 3) SearchOverlay()
            if (showTypeChooser && screen != 4) PlaylistTypeScreen(
                onPick = { type ->
                    showTypeChooser = false
                    settingsPage = SettingsPage.EditSource(null, type)
                    showSettings = true
                },
                onCancel = {
                    showTypeChooser = false
                    settingsPage = SettingsPage.SourcesPage
                    showSettings = true
                }
            )
            // Kept on screen while it slides out, then removed
            val settingsState = remember { MutableTransitionState(false) }
            settingsState.targetState = showSettings
            if (settingsState.targetState || settingsState.currentState || !settingsState.isIdle) SettingsDialog(settingsState)
            whatsNewRelease?.let { r ->
                WhatsNewDialog(
                    r,
                    onClose = { whatsNewRelease = null },
                    onSeeAll = {
                        whatsNewRelease = null
                        settingsPage = SettingsPage.WhatsNewPage
                        showSettings = true
                    }
                )
            }
        }
    }

    /**
     * The picture. Fullscreen it fills the screen; in the small window it is a rounded card.
     * Moving between the two animates position, size, corner radius and border together.
     */
    @Composable
    private fun PlayerSurface() {
        val loaded = !isLoading && loadError.isEmpty() && source != null
        val show = loaded && player != null && playingChannel != null &&
                (isFullscreen || (miniEnabled && miniPlayer))
        val target = if (isFullscreen) 0f else 1f      // 0 = full screen, 1 = small window

        val progress = remember { Animatable(0f) }
        var wasShown by remember { mutableStateOf(false) }
        LaunchedEffect(show, target) {
            val firstFrame = show && !wasShown
            wasShown = show
            if (show) {
                if (firstFrame) progress.snapTo(target)    // appearing: no morph, just fade in
                else progress.animateTo(target, tween(ms(420), easing = FastOutSlowInEasing))
            }
        }

        LaunchedEffect(switchBlack) {
            if (switchBlack) { delay(12_000); switchBlack = false }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // Where the small window sits (same rules as before).
            val fit = miniFitsPanel(maxWidth)
            val frac = when (miniSize) { 1 -> 0.25f; 3 -> 0.5f; else -> 1f / 3f }
            var mw = if (fit) miniFitWidth() else maxWidth * frac
            var mh = mw * 9 / 16
            val corner = if (fit && detailsMode == 1) 1 else if (fit) 0 else miniCorner
            val onTop = corner < 2
            val onLeft = corner == 1 || corner == 3
            val margin = if (fit) panelGapOut() + miniInset else 16.dp
            val topPad = 64.dp + (if (fit) panelGapTop() + miniInset else 8.dp)
            var mx = if (onLeft) margin else maxWidth - margin - mw
            var my = if (onTop) topPad else maxHeight - margin - mh
            var radius = if (fit && panelStyle != 0) (panelRadius() - miniInset).coerceAtLeast(14.dp) else 22.dp

            // On the main page the small window is the preview box at the top of the guide
            val pb = previewBounds
            val density = LocalDensity.current
            if (pb != null && pb.width > 0f) {
                with(density) {
                    mx = pb.left.toDp(); my = pb.top.toDp(); mw = pb.width.toDp(); mh = pb.height.toDp()
                }
                radius = 14.dp
            }

            val p = progress.value
            val shape = RoundedCornerShape(lerp(0.dp, radius, p))

            AnimatedVisibility(
                visible = show,
                enter = fadeIn(tween(ms(220))),
                exit = fadeOut(tween(ms(220)))
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = lerp(0.dp, mx, p), y = lerp(0.dp, my, p))
                        .size(lerp(maxWidth, mw, p), lerp(maxHeight, mh, p))
                        .clip(shape)
                        .background(Color.Black)
                        .border(1.dp, TvTheme.divider.copy(alpha = p), shape),
                    contentAlignment = Alignment.Center
                ) {
                    // A TextureView is drawn like a normal view, so it can not come back black
                    // after the app returns from the background (a SurfaceView sometimes does).
                    AndroidView(
                        // Fit / Stretch / Zoom from the player's Menu key, read while laying out
                        modifier = Modifier.fillMaxSize().videoFit({ videoRatio }, { Tm.displayMode.value }),
                        factory = { context -> TextureView(context).apply { keepScreenOn = true } },
                        update = { view -> player?.setVideoTextureView(view) }
                    )
                    // "Black screen when switching": hide the previous picture until the new one renders
                    // (also while a failed channel is retried: black, not its frozen last picture)
                    val black = switchBlack || retryNotice.isNotEmpty()
                    val blackAlpha by animateFloatAsState(
                        targetValue = if (black) 1f else 0f,
                        animationSpec = if (black) snap() else tween(ms(180)),
                        label = "switchBlack"
                    )
                    if (blackAlpha > 0f) {
                        Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = blackAlpha)))
                    }
                    // Loading: in the middle of the picture, small window or full screen
                    LoadingSpinner()
                }
            }
        }
    }

    /** The grey cloud with a frown of the error screen. */
    @Composable
    private fun SadCloud(modifier: Modifier = Modifier, color: Color = Color(0xFF474747)) {
        Canvas(modifier = modifier.size(120.dp, 72.dp)) {
            val w = size.width
            val h = size.height
            // body: a long rounded base with two bumps on top
            drawRoundRect(
                color = color,
                topLeft = Offset(0f, h * 0.46f),
                size = Size(w, h * 0.54f),
                cornerRadius = CornerRadius(h * 0.27f)
            )
            drawCircle(color, radius = h * 0.40f, center = Offset(w * 0.375f, h * 0.41f))
            drawCircle(color, radius = h * 0.34f, center = Offset(w * 0.66f, h * 0.60f))
            // the frown
            drawArc(
                color = Color.Black,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.27f, h * 0.63f),
                size = Size(w * 0.40f, h * 0.30f),
                style = Stroke(width = h * 0.055f, cap = StrokeCap.Round)
            )
        }
    }

    /** Spinner in the middle of the picture, shown only if loading lasts longer than SPINNER_DELAY_MS. */
    @Composable
    private fun LoadingSpinner() {
        var visible by remember { mutableStateOf(false) }

        LaunchedEffect(isLoadingStream, loadSession) {
            visible = false
            if (isLoadingStream) {
                delay(SPINNER_DELAY_MS)
                visible = true
            }
        }

        AnimatedVisibility(
            visible = visible && isLoadingStream,
            enter = fadeIn(tween(ms(200))) + scaleIn(tween(ms(200)), initialScale = 0.8f),
            exit = fadeOut(tween(ms(150))) + scaleOut(tween(ms(150)), targetScale = 0.8f)
        ) {
            // A plain blue arc, no box behind it
            CircularProgressIndicator(
                modifier = Modifier.size(40.dp),
                color = TvTheme.accent,
                strokeWidth = 3.dp
            )
        }
    }

    // ─── Main Layout ──────────────────────────────────────────────────────────

    @Composable
    private fun MainLayout() {
        val sidebarFocus = remember { FocusRequester() }
        val firstChannelFocus = remember { FocusRequester() }
        val scope = rememberCoroutineScope()
        val category = currentCategory()
        // The focused row is NOT read here: this whole page would rebuild on every press of the
        // remote. Only the info panel and the guide window read it (see PreviewAndInfo, window).

        // Start on the channels; with nothing to show there, bring the categories in instead.
        LaunchedEffect(Unit) {
            if (!focusPlayingPending && openSeries == null) {
                if (category.channels.isEmpty()) mainCategoriesShown = true
                else firstChannelFocus.safeRequest()
            }
        }
        LaunchedEffect(category.channels.isEmpty()) { if (category.channels.isEmpty()) mainCategoriesShown = true }
        // The categories were just brought in: put the focus on the selected one.
        LaunchedEffect(mainCategoriesShown) { if (mainCategoriesShown && !navExpanded) sidebarFocus.safeRequest() }

        // Back with the menu or the categories showing: back to the guide, on the row it was on
        BackHandler(
            enabled = mainCategoriesShown && !showSettings && !searchOpen && !isFullscreen && openSeries == null &&
                    category.channels.isNotEmpty()
        ) {
            navExpanded = false
            mainCategoriesShown = false
            restoreChannelIdx = focusedChannelIndex.coerceIn(0, category.channels.lastIndex)
        }

        Row(modifier = Modifier.fillMaxSize()) {
            // Side menu + categories: shown together; the focus in the guide hides both
            AnimatedVisibility(
                visible = mainCategoriesShown,
                enter = fadeIn(tween(ms(220), easing = EaseOut)) + expandHorizontally(tween(ms(260), easing = EaseOut)),
                exit = fadeOut(tween(ms(180), easing = EaseInOut)) + shrinkHorizontally(tween(ms(240), easing = EaseInOut))
            ) {
                Row(modifier = Modifier.fillMaxHeight()) {
                    NavMenu(
                        expanded = navExpanded,
                        onDone = {
                            navExpanded = false
                            scope.launch { sidebarFocus.safeRequest() }
                        }
                    )
                    // A new type starts a fresh list (scrolled to its selected category)
                    key(selectedType) {
                        CategorySidebar(
                            categories = displayCategories,
                            selectedName = category.name,
                            onCategorySelected = { lastFocusInChannels = false; selectCategory(it, remember = true) },
                            selectedFocus = sidebarFocus,
                            firstChannelFocus = firstChannelFocus,
                            playingId = playingChannel?.id,
                            onFocusPlaying = { focusPlayingPending = true },
                            showHeader = false,
                            onAnyFocus = { navExpanded = false },
                            pinFocus = true,
                            modifier = Modifier
                                .width(sidebarWidth())
                                .fillMaxHeight()
                                .background(TvTheme.bgPrimary)
                        )
                    }
                }
            }

            if (selectedType != ContentType.LIVE) {
                VodBrowser(
                    category,
                    firstChannelFocus,
                    LocalConfiguration.current.screenWidthDp.dp,
                    Modifier.weight(1f).fillMaxHeight()
                )
            } else Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                PreviewAndInfo()

                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    val live = selectedType == ContentType.LIVE
                    val dpPerMin = GUIDE_DP_PER_MIN
                    val spanMs = ((maxWidth - GUIDE_CELLS_START).value / dpPerMin * 60_000f).toLong()
                        .coerceAtLeast(1_800_000L)
                    // The time bar starts at the last half hour, and follows the focus to later programmes.
                    // Worked out on its own: the page and the rows only rebuild when the window
                    // really moves, not on every focus move.
                    val window by remember(spanMs, dpPerMin) {
                        derivedStateOf(structuralEqualityPolicy()) {
                            var start = floorHalfHour(nowMs)
                            if (guideFocusTime != 0L) {
                                val focusedChannel = currentCategory().channels.getOrNull(focusedChannelIndex)
                                val selStart = focusedChannel?.let { c ->
                                    val list = guideProgrammes(c)
                                    list.getOrNull(guideIndex(list))?.start
                                }
                                if (selStart != null && selStart > start + spanMs - 1_800_000L) {
                                    start = floorHalfHour(selStart) - 1_800_000L
                                }
                            }
                            GuideWindow(start, start + spanMs, dpPerMin)
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        GuideTimeBar(window, live, labelOf(category.name))
                        ChannelList(
                            category = category,
                            playingId = playingChannel?.id,
                            playingFailed = playbackError != null,
                            statusText = statusText,
                            firstFocus = firstChannelFocus,
                            sidebarFocus = sidebarFocus,
                            focusPlayingOnEnter = focusPlayingPending,
                            onPlayingFocusHandled = { focusPlayingPending = false },
                            onChannelFocused = { i ->
                                lastFocusInChannels = true
                                navExpanded = false
                                mainCategoriesShown = false      // in the guide: menu and categories go away
                                focusedChannelIndex = i
                            },
                            onChannelClick = { openChannel(it) },
                            onLeft = { if (!mainCategoriesShown) { mainCategoriesShown = true; true } else false },
                            restoreIndex = restoreChannelIdx,
                            remembersPosition = true,
                            onRestoreHandled = { restoreChannelIdx = -1 },
                            guide = window,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    }

                    // The "now" line through the time bar and all rows
                    if (live && nowMs >= window.start && nowMs < window.end) {
                        val x = GUIDE_CELLS_START + ((nowMs - window.start) / 60_000f * dpPerMin).dp
                        Box(
                            modifier = Modifier
                                .offset(x = x)
                                .padding(top = GUIDE_BAR_HEIGHT - 4.dp)
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(TvTheme.accent.copy(alpha = 0.55f))
                        )
                        Box(
                            modifier = Modifier
                                .offset(x = x - 4.dp, y = GUIDE_BAR_HEIGHT - 8.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(TvTheme.accent)
                        )
                    }
                }
            }
        }
    }

    // ─── Main page parts ──────────────────────────────────────────────────────

    /** The part of the time line the guide shows, and how wide a minute is. */
    internal data class GuideWindow(val start: Long, val end: Long, val dpPerMin: Float)

    private fun guideRowHeight() = when (rowDensity) { 0 -> 34.dp; 2 -> 46.dp; else -> 39.dp }

    private fun floorHalfHour(ms: Long): Long = floorLocal(ms, 1_800_000L)

    /** The category a channel really belongs to (also when it is shown in "All channels" or favourites). */
    private fun realCategoryOf(ch: Channel): String =
        typedCategories.firstOrNull { c -> c.channels.any { it.id == ch.id } }?.let { it.title ?: it.name } ?: ""

    /** A category name as shown: without the playlist prefix it carries when several playlists are on. */
    private fun labelOf(name: String): String =
        if (MultiSource.isMulti(source?.id) && '§' in name) name.substringAfter('§') else name

    /** "12 channels", plus the playlist when several are on. */
    private fun catSubtitle(cat: Category): String {
        val n = "${cat.channels.size} channels"
        val playlist = cat.group?.let { g -> sources.firstOrNull { it.id == g }?.name }
        return if (playlist != null) "$n · $playlist" else n
    }

    /** Preview window (the small player plays here) and what the focused row is showing. */
    @Composable
    private fun PreviewAndInfo() {
        // Read here, not in MainLayout: a focus move rebuilds only this panel
        val channel = currentCategory().channels.getOrNull(focusedChannelIndex)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(PREVIEW_BLOCK)
                .padding(start = 12.dp, top = 7.dp, end = 24.dp, bottom = 11.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(PREVIEW_HEIGHT * 16 / 9)
                    .height(PREVIEW_HEIGHT)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black)
                    .onGloballyPositioned { previewBounds = it.boundsInRoot() }
            )
            Spacer(modifier = Modifier.width(22.dp))
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                if (channel == null) return@Column
                val prog = remember(channel.id, guideFocusTime, nowMs, epg, shortGuide) {
                    val list = guideProgrammes(channel)
                    list.getOrNull(guideIndex(list))
                }
                val catName = remember(channel.id, typedCategories) { realCategoryOf(channel) }
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = liveTitle(prog?.title ?: channel.name, prog != null && nowMs >= prog.start && nowMs < prog.stop),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = TvTheme.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    val fav = channel.id in favouriteIds
                    NavIconView(
                        if (fav) NavIcon.STAR_FILLED else NavIcon.STAR,
                        if (fav) TvTheme.accent else TvTheme.textSecondary,
                        size = 26.dp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (prog != null) {
                        Text(
                            text = "${fmtTime(prog.start)} — ${fmtTime(prog.stop)}",
                            fontSize = 14.sp,
                            color = TvTheme.textSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                        if (nowMs >= prog.start && nowMs < prog.stop) {
                            Spacer(modifier = Modifier.width(18.dp))
                            ProgressBar(progressOf(prog), Modifier.width(64.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            val left = (prog.stop - nowMs + 59_999L) / 60_000L
                            // one line: with the categories in, the panel is narrow and it broke letter by letter
                            Text(text = "$left min", fontSize = 14.sp, color = TvTheme.textSecondary, maxLines = 1, softWrap = false)
                        }
                    } else {
                        Text(
                            text = channel.name,
                            fontSize = 14.sp,
                            color = TvTheme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = catName,
                        fontSize = 14.sp,
                        color = TvTheme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 360.dp)
                    )
                }
                // "S01 E15 Episode title" on its own line above the description, as in TiviMate
                val desc = listOfNotNull(prog?.episode, prog?.desc?.takeIf { it.isNotBlank() }).joinToString("\n")
                if (desc.isNotBlank()) {
                    Text(
                        text = desc,
                        fontSize = 14.sp,
                        color = TvTheme.textSecondary,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }

    /** Date and time on the left, the half hours above the programme blocks. */
    @Composable
    private fun GuideTimeBar(window: GuideWindow, live: Boolean, categoryName: String) {
        val dateFmt = remember { SimpleDateFormat("EEE, MMM d, HH:mm", Locale.getDefault()) }
        Column(modifier = Modifier.fillMaxWidth().height(GUIDE_BAR_HEIGHT)) {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateFmt.format(Date(nowMs)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TvTheme.accent,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 16.dp).width(GUIDE_CELLS_START - 16.dp)
                )
                if (live) {
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().clipToBounds()) {
                        var t = floorHalfHour(window.start)
                        if (t < window.start) t += 1_800_000L
                        while (t < window.end) {
                            val x = ((t - window.start) / 60_000f * window.dpPerMin).dp
                            Text(
                                text = fmtTime(t),
                                fontSize = 14.sp,
                                color = TvTheme.textSecondary,
                                maxLines = 1,
                                modifier = Modifier.align(Alignment.CenterStart).offset(x = x + 2.dp)
                            )
                            t += 1_800_000L
                        }
                    }
                } else {
                    Text(
                        text = categoryName,
                        fontSize = 14.sp,
                        color = TvTheme.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 24.dp)
                    )
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(TvTheme.divider))
        }
    }

    /** One row of the guide: number, logo, name, then the programme blocks (TV only). */
    @Composable
    private fun GuideRow(
        index: Int,
        channel: Channel,
        isPlaying: Boolean,
        playingFailed: Boolean,
        focused: Boolean,
        window: GuideWindow
    ) {
        val live = channel.type == ContentType.LIVE
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${index + 1}",
                fontSize = 15.sp,
                color = (if (focused || isPlaying) TvTheme.accent else TvTheme.textPrimary).smooth(),
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.width(GUIDE_NUM_WIDTH)
            )
            Box(modifier = Modifier.width(GUIDE_LOGO), contentAlignment = Alignment.Center) {
                ChannelLogo(channel, GUIDE_LOGO)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Row(
                modifier = if (live) Modifier.width(GUIDE_NAME_WIDTH) else Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChannelName(
                    name = channel.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = (if (focused || isPlaying) TvTheme.accent else TvTheme.textPrimary).smooth(),
                    roll = focused,
                    modifier = Modifier.weight(1f)
                )
                if (isPlaying) {
                    Spacer(modifier = Modifier.width(6.dp))
                    if (playingFailed) Text("⚠", fontSize = 15.sp, color = TvTheme.live)
                    else PlayMark(TvTheme.accent, 14.dp)
                }
            }
            if (live) {
                Spacer(modifier = Modifier.width(GUIDE_CELLS_GAP))
                GuideCells(channel, focused, window, Modifier.weight(1f).fillMaxHeight())
            } else {
                if (channel.id in favouriteIds) {
                    NavIconView(NavIcon.STAR_FILLED, TvTheme.accent, size = 18.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                }
                if (isPlaying && !playingFailed) LivePill()
                Spacer(modifier = Modifier.width(16.dp))
            }
        }
    }

    @Composable
    private fun GuideCells(channel: Channel, focused: Boolean, window: GuideWindow, modifier: Modifier) {
        val programmes = remember(channel.id, nowMs / 60_000L, epg, shortGuide) { guideProgrammes(channel) }
        val sel = if (focused) guideIndex(programmes) else -1
        Box(modifier = modifier.clipToBounds()) {
            programmes.forEachIndexed { i, p ->
                if (p.stop <= window.start || p.start >= window.end) return@forEachIndexed
                val from = maxOf(p.start, window.start)
                val to = minOf(p.stop, window.end)
                val x = ((from - window.start) / 60_000f * window.dpPerMin).dp
                val w = ((to - from) / 60_000f * window.dpPerMin).dp - 4.dp
                if (w < 3.dp) return@forEachIndexed
                val isSel = i == sel
                val placeholder = p.desc == null && p.title == NO_INFO
                // keyed by the programme, so each cell keeps its own colour animation
                key(p.start) {
                    // The highlight fades between cells (and rows) instead of jumping
                    // read only while drawing: the fade repaints the cell, it does not rebuild it
                    val cellBg = animateColorAsState(
                        when {
                            isSel -> GUIDE_FOCUS_BG
                            focused -> TvTheme.focusBg
                            else -> TvTheme.bgRow
                        },
                        tween(ms(170)),
                        label = "cellBg"
                    )
                    val cellInk = when {
                        isSel -> GUIDE_FOCUS_TEXT
                        placeholder -> if (focused) TvTheme.textSecondary else TvTheme.textMuted
                        else -> TvTheme.textPrimary
                    }.smooth()
                    Box(
                        modifier = Modifier
                            .offset(x = x)
                            .width(w)
                            .fillMaxHeight()
                            .drawBehind {
                                drawRoundRect(cellBg.value, cornerRadius = CornerRadius(4.dp.toPx()))
                            }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = p.title,
                            fontSize = 15.sp,
                            color = cellInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    // ─── Side menu ────────────────────────────────────────────────────────────

    private fun typeLabel(type: ContentType): String = when (type) {
        ContentType.LIVE -> "TV"
        ContentType.MOVIE -> "Movies"
        ContentType.SERIES -> "Shows"
    }

    /**
     * Search, TV, Movies, Shows and Settings. Narrow (icons only) next to the categories,
     * wide with labels while the focus is in it. RIGHT goes back to the categories.
     */
    @Composable
    private fun NavMenu(expanded: Boolean, onDone: () -> Unit) {
        val selectedFocus = remember { FocusRequester() }
        val width by animateDpAsState(
            targetValue = if (expanded) 210.dp else 56.dp,
            animationSpec = tween(ms(240), easing = FastOutSlowInEasing),
            label = "navWidth"
        )
        val types = listOf(ContentType.LIVE) + availableTypes.filter { it != ContentType.LIVE }
        // Rows from top to bottom: Search, the types, Settings
        val rowCount = types.size + 2

        GlideHost(color = GUIDE_FOCUS_BG, corner = 12.dp, durationMs = { ms(180) }) { glide ->
        Column(
            modifier = Modifier
                .width(width)
                .fillMaxHeight()
                .background(TvTheme.bgSecondary)
                .enterAt(selectedFocus) { true }
                .padding(horizontal = 6.dp, vertical = 20.dp)
                .then(glide)
        ) {
            Box(modifier = Modifier.height(56.dp).padding(start = 10.dp), contentAlignment = Alignment.CenterStart) {
                val name = getString(R.string.app_name)
                Text(
                    text = if (expanded) name else name.split(' ').mapNotNull { it.firstOrNull() }.take(2).joinToString(""),
                    fontSize = if (expanded) 26.sp else 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TvTheme.accent,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            NavItem(NavIcon.SEARCH, "Search", expanded, false, null, 0, rowCount, onDone) {
                searchOpen = true
            }
            types.forEachIndexed { i, type ->
                val icon = when (type) {
                    ContentType.LIVE -> NavIcon.TV
                    ContentType.MOVIE -> NavIcon.MOVIES
                    ContentType.SERIES -> NavIcon.SHOWS
                }
                val isSel = type == selectedType
                NavItem(icon, typeLabel(type), expanded, isSel, if (isSel) selectedFocus else null, i + 1, rowCount, onDone) {
                    selectType(type)
                    onDone()
                }
            }
            Spacer(modifier = Modifier.weight(1.6f))
            NavItem(NavIcon.SETTINGS, getString(R.string.settings_button), expanded, false, null, rowCount - 1, rowCount, onDone) {
                openSettings()
            }
        }
        }
    }

    @Composable
    private fun NavItem(
        icon: NavIcon,
        label: String,
        expanded: Boolean,
        selected: Boolean,
        focusRequester: FocusRequester?,
        row: Int,
        rowCount: Int,
        onRight: () -> Unit,
        onClick: () -> Unit
    ) {
        FocusBox(
            modifier = Modifier.fillMaxWidth().height(46.dp).padding(vertical = 2.dp),
            plain = true,
            focusRequester = focusRequester,
            onFocus = { navExpanded = true },
            onKey = { ev ->
                when {
                    ev.isDown(Key.DirectionRight) -> { onRight(); true }
                    ev.isDown(Key.DirectionLeft) -> true
                    ev.isDown(Key.DirectionUp) && row == 0 -> true
                    ev.isDown(Key.DirectionDown) && row == rowCount - 1 -> true
                    else -> false
                }
            },
            onClick = onClick
        ) { focused ->
            val content = when {
                focused -> GUIDE_FOCUS_TEXT
                selected -> TvTheme.textPrimary
                else -> TvTheme.textSecondary
            }.smooth()
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .fill(focusFillState(focused))
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavIconView(icon, content, size = 22.dp)
                if (expanded) {
                    Spacer(modifier = Modifier.width(20.dp))
                    Text(
                        text = label,
                        fontSize = 17.sp,
                        fontWeight = if (selected || focused) FontWeight.SemiBold else FontWeight.Normal,
                        color = content,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }

    // ─── Search ───────────────────────────────────────────────────────────────

    /** Plays a search result: its type and "All channels" become the selection. */
    private fun playFromSearch(ch: Channel) {
        searchOpen = false
        if (ch.type == ContentType.SERIES && ch.url.isEmpty()) {
            if (ch.type in availableTypes) selectType(ch.type)
            openSeries = VodItem(ch, ch.seriesName ?: ch.name, ch.logo, ch.rating, listOf(ch))
            return
        }
        if (ch.type != selectedType && ch.type in availableTypes) selectType(ch.type)
        selectedCategoryName = ALL_NAME
        focusedChannelIndex = currentCategory().channels.indexOfFirst { it.id == ch.id }.coerceAtLeast(0)
        playChannel(ch, ALL_NAME)
    }

    /** Every channel with its name already in lower case, so each typed letter does not redo 17 000 lowercase(). */
    private class SearchIndex(val source: List<Category>, val names: Array<String>, val channels: Array<Channel>)

    @Volatile private var searchIndex: SearchIndex? = null

    /** The index of [all], built once per loaded playlist (off the main thread). */
    private fun searchIndexFor(all: List<Category>): SearchIndex {
        searchIndex?.let { if (it.source === all) return it }
        val chans = ArrayList<Channel>()
        for (c in all) chans.addAll(c.channels)
        return SearchIndex(
            all,
            Array(chans.size) { chans[it].name.lowercase() },
            chans.toTypedArray()
        ).also { searchIndex = it }
    }

    /** What one search found, one row each (TiviMate's sections). */
    private class SearchResults(
        val channels: List<Channel> = emptyList(),
        val programs: List<Pair<Channel, Programme>> = emptyList(),
        val movies: List<Channel> = emptyList(),
        val shows: List<VodItem> = emptyList()
    ) {
        val isEmpty get() = channels.isEmpty() && programs.isEmpty() && movies.isEmpty() && shows.isEmpty()
    }

    /** Guide id -> the first live channel using it, built once per guide (for the Programs row). */
    @Volatile private var guideChannels: Pair<EpgData, Map<String, Channel>>? = null

    private fun guideChannelsFor(data: EpgData, all: List<Category>): Map<String, Channel> {
        guideChannels?.let { if (it.first === data) return it.second }
        val map = HashMap<String, Channel>()
        for (c in all) {
            if (c.type != ContentType.LIVE) continue
            for (ch in c.channels) data.idFor(ch)?.let { map.putIfAbsent(it, ch) }
        }
        guideChannels = data to map
        return map
    }

    private fun loadSearchHistory(): List<String> =
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString("search_history", "").orEmpty()
            .split('\n').filter { it.isNotBlank() }

    private fun saveSearchHistory(list: List<String>) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit().putString("search_history", list.joinToString("\n")).apply()
    }

    @Composable
    private fun SearchOverlay() = ZoomedOut {
        var query by remember { mutableStateOf("") }
        var results by remember { mutableStateOf(SearchResults()) }
        var searching by remember { mutableStateOf(false) }
        var history by remember { mutableStateOf(loadSearchHistory()) }
        val fieldFocus = remember { FocusRequester() }
        BackHandler { searchOpen = false }
        LaunchedEffect(Unit) { fieldFocus.safeRequest() }

        /** The query goes to the top of the history (on Search, or when a result is opened). */
        fun addToHistory(q: String) {
            val t = q.trim()
            if (t.length < 2) return
            history = (listOf(t) + history.filter { !it.equals(t, ignoreCase = true) }).take(20)
            saveSearchHistory(history)
        }

        LaunchedEffect(query) {
            val key = query.trim().lowercase()
            if (key.length < 2) {
                results = SearchResults(); searching = false
                return@LaunchedEffect
            }
            delay(300)      // wait until typing pauses
            searching = true
            val all = rawCategories
            val guide = epg
            val now = nowMs
            results = withContext(Dispatchers.Default) {
                val index = searchIndexFor(all)
                val chans = ArrayList<Channel>()
                val movies = ArrayList<Channel>()
                val showGroups = LinkedHashMap<String, MutableList<Channel>>()
                val seen = HashSet<String>()
                for (i in index.names.indices) {
                    if (!index.names[i].contains(key)) continue
                    val c = index.channels[i]
                    if (!seen.add(c.id)) continue
                    when (c.type) {
                        ContentType.LIVE -> if (chans.size < 100) chans.add(c)
                        ContentType.MOVIE -> if (movies.size < 100) movies.add(c)
                        ContentType.SERIES -> if (showGroups.size < 100 || (c.seriesId ?: c.id) in showGroups) {
                            showGroups.getOrPut(c.seriesId ?: c.id) { mutableListOf() }.add(c)
                        }
                    }
                }
                val shows = showGroups.values.map { eps ->
                    val f = eps.first()
                    VodItem(f, f.seriesName ?: f.name, f.logo, f.rating, eps)
                }
                // Programs: titles in the guide, on now or later, soonest first
                val programs = if (guide != null) {
                    val byId = guideChannelsFor(guide, all)
                    guide.search(key, now, byId.keys, 100).mapNotNull { (id, p) -> byId[id]?.let { it to p } }
                } else emptyList()
                SearchResults(chans, programs, movies, shows)
            }
            searching = false
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TvTheme.bgPrimary)
                .padding(start = 48.dp, end = 48.dp, top = 30.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // the field: a rounded grey box with the magnifier, as in TiviMate
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .background(TvTheme.bgSecondary)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavIconView(NavIcon.SEARCH, TvTheme.textSecondary, size = 22.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text("Search", fontSize = 19.sp, color = TvTheme.textMuted)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = TvTheme.textPrimary, fontSize = 19.sp),
                            cursorBrush = SolidColor(TvTheme.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { addToHistory(query) }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(fieldFocus)
                                .trackFocusReady(fieldFocus)
                        )
                    }
                    if (searching) {
                        Text("Searching…", fontSize = 13.sp, color = TvTheme.textMuted)
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))

                if (query.trim().length < 2) {
                    // ── Search history ──
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Search history",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TvTheme.textPrimary,
                            modifier = Modifier.weight(1f).padding(start = 6.dp)
                        )
                        if (history.isNotEmpty()) {
                            FocusBox(
                                modifier = Modifier.size(44.dp),
                                plain = true,
                                contentAlignment = Alignment.Center,
                                onClick = { history = emptyList(); saveSearchHistory(history) }
                            ) { focused ->
                                Box(
                                    modifier = Modifier.fillMaxSize().clip(CircleShape).fill(focusFillState(focused)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    NavIconView(NavIcon.TRASH, focusInk(focused, TvTheme.textSecondary), size = 22.dp)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (history.isEmpty()) {
                        Text("No history", fontSize = 15.sp, color = TvTheme.textMuted, modifier = Modifier.padding(start = 6.dp))
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                            itemsIndexed(history, key = { _, h -> h }) { _, h ->
                                FocusBox(
                                    modifier = Modifier.fillMaxWidth().height(46.dp),
                                    plain = true,
                                    onClick = { query = h }
                                ) { focused ->
                                    Row(
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                                            .fill(focusFillState(focused)).padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        NavIconView(NavIcon.HISTORY, focusInk(focused, TvTheme.textMuted), size = 18.dp)
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Text(h, fontSize = 17.sp, color = focusInk(focused, TvTheme.textPrimary), maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                } else if (results.isEmpty && !searching) {
                    Text("Nothing found", fontSize = 15.sp, color = TvTheme.textMuted, modifier = Modifier.padding(start = 6.dp))
                } else {
                    // ── Results: a row per kind ──
                    val r = results
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = PaddingValues(bottom = 30.dp)
                    ) {
                        if (r.channels.isNotEmpty()) item(key = "ch") {
                            SearchSection("TV channels", r.channels.size) {
                                items(r.channels, key = { it.id }) { c ->
                                    SearchChannelTile(c) { addToHistory(query); playFromSearch(c) }
                                }
                            }
                        }
                        if (r.programs.isNotEmpty()) item(key = "pr") {
                            SearchSection("Programs", r.programs.size) {
                                items(r.programs, key = { (c, p) -> c.id + p.start }) { (c, p) ->
                                    SearchProgramTile(c, p) { addToHistory(query); playFromSearch(c) }
                                }
                            }
                        }
                        if (r.movies.isNotEmpty()) item(key = "mo") {
                            SearchSection("Movies", r.movies.size) {
                                items(r.movies, key = { it.id }) { c ->
                                    Box(modifier = Modifier.width(132.dp)) {
                                        VodCard(VodItem(c, c.name, c.logo, c.rating, listOf(c)), null, null, { false }, {}) {
                                            addToHistory(query); playFromSearch(c)
                                        }
                                    }
                                }
                            }
                        }
                        if (r.shows.isNotEmpty()) item(key = "sh") {
                            SearchSection("Shows", r.shows.size) {
                                items(r.shows, key = { it.channel.seriesId ?: it.channel.id }) { v ->
                                    Box(modifier = Modifier.width(132.dp)) {
                                        VodCard(v, null, null, { false }, {}) {
                                            addToHistory(query)
                                            searchOpen = false
                                            if (ContentType.SERIES in availableTypes) selectType(ContentType.SERIES)
                                            openSeries = v
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /** A titled horizontal row of search results. */
    @Composable
    private fun SearchSection(title: String, count: Int, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)) {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TvTheme.textPrimary)
                Spacer(modifier = Modifier.width(10.dp))
                Text(if (count >= 100) "100+" else "$count", fontSize = 13.sp, color = TvTheme.textMuted)
            }
            SmoothScrolling {
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    content = content
                )
            }
        }
    }

    /** A channel found: logo, name, what is on and how far it is. */
    @Composable
    private fun SearchChannelTile(c: Channel, onClick: () -> Unit) {
        val prog = remember(c.id, nowMs / 60_000L, epg, shortGuide) { nowAndNext(c).first }
        FocusBox(modifier = Modifier.width(200.dp).height(118.dp), plain = true, onClick = onClick) { focused ->
            Column(
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                    .fill(focusFillState(focused, off = TvTheme.bgRow))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChannelLogo(c, 44.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = c.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = focusInk(focused, TvTheme.textPrimary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = prog?.title ?: NO_INFO,
                    fontSize = 13.sp,
                    color = if (focused) Color(0xFF3A3F47) else OVERLAY_BLUE,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(if (focused) Color(0x22000000) else Color(0x22FFFFFF))) {
                    if (prog != null) Box(
                        Modifier.fillMaxHeight().fillMaxWidth(progressOf(prog))
                            .background(if (focused) Color(0xFF2A2E35) else Color(0xFFD0D3D8))
                    )
                }
            }
        }
    }

    /** A programme found in the guide: its title, the channel and when it is on. */
    @Composable
    private fun SearchProgramTile(c: Channel, p: Programme, onClick: () -> Unit) {
        val dayFmt = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }
        val live = nowMs >= p.start && nowMs < p.stop
        FocusBox(modifier = Modifier.width(260.dp).height(118.dp), plain = true, onClick = onClick) { focused ->
            Column(
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                    .fill(focusFillState(focused, off = TvTheme.bgRow))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = liveTitle(p.title, live),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = focusInk(focused, TvTheme.textPrimary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = (if (sameDay(p.start, nowMs)) "Today" else dayFmt.format(Date(p.start))) +
                            "  ${fmtTime(p.start)} — ${fmtTime(p.stop)}",
                    fontSize = 13.sp,
                    color = if (focused) Color(0xFF3A3F47) else OVERLAY_BLUE,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChannelLogo(c, 20.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = c.name,
                        fontSize = 13.sp,
                        color = focusInk(focused, TvTheme.textSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    @Composable
    private fun DetailsSlot(channel: Channel?, fitPanel: Boolean) {
        val miniOnPanel = fitPanel && miniEnabled && miniPlayer && !isFullscreen && playingChannel != null
        val inset by animateDpAsState(
            targetValue = if (miniOnPanel) miniInset * 2 + miniFitWidth() * 9 / 16 - 24.dp else 0.dp,
            animationSpec = tween(ms(420), easing = FastOutSlowInEasing),
            label = "detailsInset"
        )
        DetailsPanel(
            channel = channel,
            topInset = inset,
            modifier = Modifier.width(detailsPanelWidth).fillMaxHeight()
                .panelFrame(if (detailsMode == 1) PanelSide.Left else PanelSide.Right)
        )
    }

    @Composable
    private fun TopBar(onGearFocus: () -> Unit = {}, onGearDown: () -> Unit = {}) {
        var time by remember { mutableStateOf(currentTime()) }
        LaunchedEffect(Unit) {
            while (true) {
                time = currentTime()
                delay(10_000)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, TvTheme.divider, RoundedCornerShape(6.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = getString(R.string.app_name),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TvTheme.textPrimary
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(text = time, fontSize = 18.sp, color = TvTheme.textSecondary)
            Spacer(modifier = Modifier.width(20.dp))

            if (miniEnabled && miniPlayer && !isFullscreen && playingChannel != null) {
                Spacer(modifier = Modifier.size(44.dp))   // no gear while the small window is showing
            } else {
                FocusBox(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center,
                    idleColor = TvTheme.bgSecondary,
                    onFocus = onGearFocus,
                    onKey = { ev ->
                        // DOWN from the gear goes back to where we were, not to some row in the middle
                        if (ev.isDown(Key.DirectionDown)) { onGearDown(); true } else false
                    },
                    onClick = { openSettings() }
                ) {
                    Text(text = "⚙", fontSize = 22.sp, color = TvTheme.textSecondary)
                }
            }
        }
    }

    @Composable
    private fun DetailsPanel(channel: Channel?, modifier: Modifier = Modifier, topInset: Dp = 0.dp) {
        Column(
            modifier = modifier
                .background(TvTheme.bgSidebar)
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp, top = 24.dp + topInset),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (channel != null) {
                ChannelLogo(channel, 96.dp)
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = channel.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TvTheme.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val nowShow = currentProgramme(channel)
                val nextShow = nextProgramme(channel)
                if (nowShow != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "${fmtTime(nowShow.start)} – ${fmtTime(nowShow.stop)}",
                        fontSize = 12.sp,
                        color = TvTheme.accent
                    )
                    Text(
                        text = nowShow.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TvTheme.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    ProgressBar(
                        progressOf(nowShow),
                        Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                    if (!nowShow.desc.isNullOrBlank()) {
                        Text(
                            text = nowShow.desc,
                            fontSize = 12.sp,
                            color = TvTheme.textSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (nextShow != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = getString(R.string.next_programme, fmtTime(nextShow.start), nextShow.title),
                            fontSize = 12.sp,
                            color = TvTheme.textMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    // ─── Fullscreen Video ─────────────────────────────────────────────────────

    @Composable
    private fun FullscreenView() {
        // Dim the video with a scrim ON TOP of it. Applying alpha to the layer that
        // contains the SurfaceView makes the picture go black (only audio remains).
        // Read only while drawing the scrim: the fade does not rebuild this whole screen every frame
        val dimAlpha = animateFloatAsState(
            // in the schedule the panel has its own background and the video beside it stays bright (TiviMate)
            targetValue = if (!showOverlay) 0f else if (scheduleFocused && !overlayCategoriesShown) 0f else overlayDim(),
            animationSpec = tween(ms(200))
        )

        val sidebarFocus = remember { FocusRequester() }
        val firstChannelFocus = remember { FocusRequester() }
        val catcherFocus = remember { FocusRequester() }
        val epgFocus = remember { FocusRequester() }
        val firstTileFocus = remember { FocusRequester() }
        val menuFocus = remember { FocusRequester() }
        // the Menu bar closed: the keys go back to the video
        LaunchedEffect(playerMenu) {
            if (!playerMenu && !showOverlay && !showSettings && !panelFocused) catcherFocus.safeRequest()
        }
        LaunchedEffect(showOverlay) { if (showOverlay) playerMenu = false }
        val category = currentCategory()
        // Guide of the channel the focus is on (nothing is shown when it has no guide data).
        // Kept as states and read only by the schedule and the info card, so moving the focus
        // rebuilds those two and not this whole screen.
        val guideChannelState = remember {
            derivedStateOf { currentCategory().channels.getOrNull(focusedChannelIndex) }
        }
        val guideState = remember {
            derivedStateOf {
                val c = guideChannelState.value
                if (epgGridEnabled && c != null) overlaySchedule(c) else emptyList()
            }
        }

        LaunchedEffect(showOverlay, showSettings) {
            if (showSettings) return@LaunchedEffect
            if (showOverlay) {
                // When the playing channel is in this category the channel list focuses it itself.
                if (!focusPlayingPending) {
                    if (overlayCategoriesShown) sidebarFocus.safeRequest()
                    else if (category.channels.isEmpty()) {
                        overlayCategoriesShown = true       // nothing to focus: show the categories
                        sidebarFocus.safeRequest()
                    } else firstChannelFocus.safeRequest()
                }
            } else {
                catcherFocus.safeRequest()
            }
        }
        LaunchedEffect(overlayCategoriesShown) {
            if (overlayCategoriesShown && showOverlay) sidebarFocus.safeRequest()
        }
        // A new channel: only the info card (no tiles)
        LaunchedEffect(playingChannel?.id) { panelTiles = false }
        LaunchedEffect(playingChannel?.id, bannerSecsIdx, bannerTick, bannerInteract) {
            showBanner = true
            // While the tiles have the focus the panel stays a little longer after each move
            val hideAfter = if (panelFocused) 8_000L else bannerHideMs()
            if (hideAfter != null) {
                delay(hideAfter)
                showBanner = false
            }
        }
        // RIGHT: the panel with the focus on its first tile
        LaunchedEffect(bannerFocusTick) {
            if (bannerFocusTick > 0) {
                delay(60)
                firstTileFocus.safeRequest()
            }
        }
        // The panel went away (Back, time out) while a tile had the focus: back to the video
        LaunchedEffect(showBanner) {
            if (!showBanner && panelFocused) {
                panelFocused = false
                if (!showOverlay && !showSettings) catcherFocus.safeRequest()
            }
        }
        LaunchedEffect(numberBuffer) {
            if (numberBuffer.isNotEmpty()) {
                delay(1500)
                jumpToNumber()
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val a = dimAlpha.value
                        if (a > 0f) drawRect(Color.Black.copy(alpha = a))
                    }
            )

            if (!showOverlay) {
                // ── Error screen: black background + centered notice ──
                val error = playbackError
                if (error != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        // Sad cloud and one line: what went wrong (after the retries ran out)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            SadCloud()
                            Spacer(modifier = Modifier.height(30.dp))
                            Text(
                                text = "An error occurred: $error",
                                fontSize = 18.sp,
                                color = Color(0xFFADADAD),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 900.dp)
                            )
                        }
                    }
                }
                // OK / tap opens the overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onPreviewKeyEvent { ev ->
                            val vod = playingChannel?.type.let { it != null && it != ContentType.LIVE }
                            when {
                                // Films and episodes: the time bar (Settings > Playback > Skip steps)
                                vod && ev.isDown(Key.DirectionLeft) -> { seekBy(-Tm.skipBarBack.value); true }
                                vod && ev.isDown(Key.DirectionRight) -> { seekBy(Tm.skipBarFwd.value); true }
                                vod && ev.isDown(Key.MediaRewind) -> { seekBy(-Tm.skipRw.value); true }
                                vod && ev.isDown(Key.MediaFastForward) -> { seekBy(Tm.skipFf.value); true }
                                vod && (ev.isDown(Key.MediaPlayPause) || ev.isDown(Key.MediaPlay) || ev.isDown(Key.MediaPause)) -> {
                                    player?.let { p -> if (p.isPlaying) p.pause() else p.play() }
                                    seekTick++; true
                                }
                                // UP = next channel, DOWN = previous channel
                                ev.isDown(Key.DirectionUp) || ev.isDown(Key.ChannelUp) -> {
                                    zapChannel(+1); true
                                }
                                ev.isDown(Key.DirectionDown) || ev.isDown(Key.ChannelDown) -> {
                                    zapChannel(-1); true
                                }
                                // RIGHT shows the panel with its tiles (TV guide, History, …)
                                ev.isDown(Key.DirectionRight) -> {
                                    panelTiles = true; bannerTick++; bannerFocusTick++; true
                                }
                                // LEFT: the channel list with the guide (TiviMate)
                                ev.isDown(Key.DirectionLeft) -> {
                                    openOverlay(); true
                                }
                                // Menu: the row of buttons (tracks, display mode, …)
                                ev.isDown(Key.Menu) -> {
                                    showBanner = false; playerMenu = true; true
                                }
                                // Typed channel number: jump to it
                                numberJump && ev.type == KeyEventType.KeyDown && digitOf(ev.key) != null -> {
                                    if (numberBuffer.length < 4) numberBuffer += digitOf(ev.key)
                                    true
                                }
                                numberBuffer.isNotEmpty() &&
                                        (ev.isDown(Key.DirectionCenter) || ev.isDown(Key.Enter)) -> {
                                    jumpToNumber(); true
                                }
                                // Long press OK: the action chosen in Settings
                                ev.type == KeyEventType.KeyDown &&
                                        (ev.key == Key.DirectionCenter || ev.key == Key.Enter) &&
                                        ev.nativeKeyEvent.repeatCount >= 1 -> {
                                    if (!longOkHandled) {
                                        longOkHandled = true
                                        if (shortcuts[4] != 0) runAction(shortcuts[4])
                                    }
                                    true
                                }
                                ev.type == KeyEventType.KeyUp &&
                                        (ev.key == Key.DirectionCenter || ev.key == Key.Enter) && longOkHandled -> {
                                    longOkHandled = false; true
                                }
                                // Short OK: the same as LEFT, the channel list with the guide
                                ev.type == KeyEventType.KeyDown && (ev.key == Key.DirectionCenter || ev.key == Key.Enter) -> true
                                ev.type == KeyEventType.KeyUp && (ev.key == Key.DirectionCenter || ev.key == Key.Enter) -> {
                                    openOverlay(); true
                                }
                                else -> false
                            }
                        }
                        .focusRequester(catcherFocus)
                        .trackFocusReady(catcherFocus)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { openOverlay() }
                )

                SeekBar()

                // Typed channel number
                if (numberBuffer.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(32.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xE6101620))
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Text(numberBuffer, fontSize = 44.sp, fontWeight = FontWeight.Bold, color = TvTheme.textPrimary)
                    }
                }

                // "Now playing" panel (TiviMate style)
                val ch = playingChannel
                AnimatedVisibility(
                    visible = ch != null && showBanner && playbackError == null && !showOverlay,
                    modifier = Modifier.fillMaxSize(),
                    enter = fadeIn(tween(ms(300), easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(ms(260), easing = FastOutSlowInEasing))
                ) {
                    if (ch != null) FullscreenInfoPanel(ch, panelTiles, firstTileFocus) {
                        panelFocused = true
                        bannerInteract++
                    }
                }

                if (subtitleText.isNotEmpty() && !playerMenu) {
                    Text(
                        text = subtitleText,
                        fontSize = 26.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 48.dp, start = 80.dp, end = 80.dp)
                            .background(Color(0x99000000), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                val pc = playingChannel
                PlayerMenuBar(
                    visible = playerMenu && pc != null && !showOverlay,
                    items = remember(pc?.id, favouriteIds, Tm.displayMode.value) {
                        if (pc == null) emptyList() else playerMenuItems(pc)
                    },
                    player = player,
                    firstFocus = menuFocus,
                    onClose = { playerMenu = false }
                )
            }

            AnimatedVisibility(
                visible = showOverlay,
                enter = fadeIn(tween(ms(160))),
                exit = fadeOut(tween(ms(140)))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Scrim BEHIND the panels: tap outside closes
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { showOverlay = false }
                    )

                    // The categories sit just off the left edge. LEFT slides the whole row to the
                    // right so they glide in; going back to the channels glides them out again.
                    val catWidth = 240.dp
                    val slide by animateDpAsState(
                        targetValue = if (overlayCategoriesShown) 0.dp else -catWidth,
                        animationSpec = tween(ms(280), easing = FastOutSlowInEasing),
                        label = "categorySlide"
                    )
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds()
                            .animateEnterExit(
                                enter = slideInHorizontally(tween(ms(220))) { -it / 5 },
                                exit = slideOutHorizontally(tween(ms(160))) { -it / 5 }
                            )
                    ) {
                        val listW = maxWidth * when (overlayWidthIdx) { 0 -> 0.27f; 2 -> 0.36f; else -> 0.31f }
                        val scheduleW = maxWidth * 0.28f
                        val cardW = maxWidth - listW - scheduleW - 72.dp
                        // Eight channel rows fill the height under the header (6dp padding top and bottom, no gaps)
                        val ovRowH = ((maxHeight - OVERLAY_HEADER_H - 12.dp) / 8).coerceAtLeast(40.dp)
                        // In the schedule the channel list slides out to the left and the schedule widens (TiviMate).
                        // Read only in layout / draw: the slide does not recompose the overlay each frame.
                        val schedT = animateFloatAsState(
                            targetValue = if (scheduleFocused && !overlayCategoriesShown) 1f else 0f,
                            animationSpec = tween(ms(280), easing = FastOutSlowInEasing),
                            label = "scheduleSlide"
                        )
                        val schedExtra = (maxWidth * 0.57f - scheduleW - OVERLAY_DAY_COL_W).coerceAtLeast(0.dp)
                        Row(
                            modifier = Modifier
                                // wider than the screen, but anchored at the left edge (requiredWidth would centre it)
                                .wrapContentWidth(Alignment.Start, unbounded = true)
                                .width(maxWidth + catWidth)
                                .fillMaxHeight()
                                // read in the placement step: the slide moves the row without recomposing it
                                .offset { IntOffset((slide - listW * schedT.value).roundToPx(), 0) }
                        ) {
                            CategorySidebar(
                                categories = displayCategories,
                                selectedName = category.name,
                                onCategorySelected = { selectCategory(it) },
                                selectedFocus = sidebarFocus,
                                firstChannelFocus = firstChannelFocus,
                                playingId = playingChannel?.id,
                                onFocusPlaying = { focusPlayingPending = true },
                                pinFocus = true,
                                modifier = Modifier
                                    .width(catWidth)
                                    .fillMaxHeight()
                                    .background(TvTheme.bgSidebar.copy(alpha = 0.88f))
                            )

                            // Channel list: header with the category, rows with logo, programme and progress
                            Column(
                                modifier = Modifier
                                    .width(listW)
                                    .fillMaxHeight()
                                    .background(OVERLAY_PANEL_BG)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(OVERLAY_HEADER_H)
                                        .background(OVERLAY_HEADER_BG)
                                        .padding(horizontal = 18.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = labelOf(category.name),
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TvTheme.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                ChannelList(
                                    category = category,
                                    playingId = playingChannel?.id,
                                    playingFailed = playbackError != null,
                                    statusText = statusText,
                                    firstFocus = firstChannelFocus,
                                    sidebarFocus = sidebarFocus,
                                    focusPlayingOnEnter = focusPlayingPending,
                                    onPlayingFocusHandled = { focusPlayingPending = false },
                                    onChannelFocused = {
                                        focusedChannelIndex = it
                                        overlayCategoriesShown = false      // back on the channels: slide the categories away
                                    },
                                    onChannelClick = { openChannel(it) },
                                    onLeft = {
                                        if (!overlayCategoriesShown) { overlayCategoriesShown = true; true } else false
                                    },
                                    restoreIndex = overlayRestoreIdx,
                                    onRestoreHandled = { overlayRestoreIdx = -1 },
                                    onRight = {
                                        // the schedule scrolls to its remembered row itself, then takes the focus
                                        if (guideState.value.isNotEmpty()) { epgEnterTick++; true } else false
                                    },
                                    overlay = true,
                                    overlayRowHeight = ovRowH,
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                )
                            }

                            OverlayScheduleSlot(guideChannelState, guideState, scheduleW, schedExtra, schedT, ovRowH, epgFocus)
                        }

                        OverlayInfoCardSlot(guideChannelState, cardW)
                    }

                }
            }

            RetryNotice(Modifier.align(Alignment.BottomEnd).padding(end = 40.dp, bottom = 32.dp).widthIn(max = 560.dp))
        }
    }

    /** The overlay's schedule column: the only part (with the info card) that follows the focused row. */
    @Composable
    private fun RowScope.OverlayScheduleSlot(
        channelState: State<Channel?>,
        guideState: State<List<Programme>>,
        scheduleW: Dp,
        extraW: Dp,
        focusT: State<Float>,
        ovRowH: Dp,
        epgFocus: FocusRequester
    ) {
        val guideChannel = channelState.value
        val guide = guideState.value
        // The schedule steps aside while the categories are in
        AnimatedVisibility(
            visible = guide.isNotEmpty() && guideChannel != null && !overlayCategoriesShown,
            modifier = Modifier.width(scheduleW + extraW + OVERLAY_DAY_COL_W).fillMaxHeight(),
            enter = fadeIn(tween(ms(200))),
            exit = fadeOut(tween(ms(120)))
        ) {
            if (guideChannel != null) OverlaySchedule(
                channel = guideChannel,
                number = focusedChannelIndex + 1,
                programmes = guide,
                firstFocus = epgFocus,
                enterTick = epgEnterTick,
                onLeft = { overlayRestoreIdx = focusedChannelIndex },
                rowHeight = (ovRowH * 0.6f).coerceAtLeast(30.dp),
                scheduleW = scheduleW,
                extraW = extraW,
                focusT = focusT,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    /** What is on, top right of the overlay, for the focused row. */
    @Composable
    private fun BoxScope.OverlayInfoCardSlot(channelState: State<Channel?>, cardW: Dp) {
        val guideChannel = channelState.value
        if (guideChannel != null && !overlayCategoriesShown && cardW >= 260.dp) {
            OverlayInfoCard(
                guideChannel,
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 30.dp, end = 36.dp)
                    .width(cardW)
            )
        }
    }

    // ─── Movies / Shows page ──────────────────────────────────────────────────

    /** One card of the films / shows grid. For a series: its first episode and all of them. */
    internal class VodItem(
        val channel: Channel,
        val title: String,
        val poster: String?,
        val rating: String?,
        val episodes: List<Channel>
    )

    /** Films are a card each; the episodes of a series become one card for the series. */
    private fun vodItems(category: Category): List<VodItem> {
        if (category.type != ContentType.SERIES) {
            return category.channels.map { VodItem(it, it.name, it.logo, it.rating, listOf(it)) }
        }
        val groups = LinkedHashMap<String, MutableList<Channel>>()
        category.channels.forEach { groups.getOrPut(it.seriesId ?: it.id) { mutableListOf() }.add(it) }
        return groups.values.map { eps ->
            val first = eps.first()
            VodItem(first, first.seriesName ?: first.name, first.logo, first.rating, eps)
        }
    }

    /** What the category list and the page header call a category. */
    private fun displayName(category: Category): String = when {
        category.title != null -> category.title
        category.name == ALL_NAME -> if (category.type == ContentType.MOVIE) "All movies" else "All shows"
        category.name == FAV_NAME -> "Favorites"
        else -> category.name
    }

    private val detailsMemo = HashMap<String, MediaDetails>()

    /** Details of the focused film or series, asked from the source a moment after the focus stops. */
    @Composable
    private fun rememberDetails(ch: Channel?): MediaDetails? {
        val key = ch?.let { if (it.type == ContentType.SERIES) "s" + (it.seriesId ?: it.id) else "m" + it.id }
        var details by remember { mutableStateOf<MediaDetails?>(null) }
        LaunchedEffect(key) {
            if (ch == null || key == null) { details = null; return@LaunchedEffect }
            val known = detailsMemo[key]
            if (known != null) { details = known; return@LaunchedEffect }
            details = null
            delay(350)          // not while moving quickly through the grid
            val got = try { source?.details(ch) } catch (e: CancellationException) { throw e } catch (_: Exception) { null }
            if (got != null) detailsMemo[key] = got
            details = got
        }
        return details
    }

    /** The picture behind the page, faded into the background towards the left and the bottom. */
    @Composable
    private fun VodBackdrop(image: String?) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!image.isNullOrBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(image).crossfade(true).build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .fillMaxWidth(0.72f)
                        .fillMaxHeight(0.78f)
                        .alpha(0.5f)
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to TvTheme.bgPrimary,
                            0.3f to TvTheme.bgPrimary.copy(alpha = 0.9f),
                            0.75f to Color.Transparent
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.4f to Color.Transparent,
                            0.8f to TvTheme.bgPrimary
                        )
                    )
            )
        }
    }

    /** Title, rating, year • length • genre, cast, director and the story. */
    @Composable
    private fun VodInfoHeader(item: VodItem?, details: MediaDetails?, modifier: Modifier = Modifier) {
        if (item == null) return
        Column(modifier = modifier) {
            Text(
                text = details?.title?.ifEmpty { null } ?: item.title,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = TvTheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val rating = details?.rating?.ifEmpty { null } ?: item.rating
                if (rating != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF8A8F97))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(rating, fontSize = 16.sp, color = Color(0xFF1A1D21))
                    }
                    Spacer(modifier = Modifier.width(18.dp))
                }
                val facts = listOfNotNull(details?.year, details?.duration, details?.genre).filter { it.isNotBlank() }
                if (facts.isNotEmpty()) {
                    Text(
                        text = facts.joinToString("  •  "),
                        fontSize = 19.sp,
                        color = TvTheme.textPrimary.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            listOf("Cast:" to details?.cast, "Director:" to details?.director).forEach { (label, value) ->
                if (!value.isNullOrBlank()) {
                    Row {
                        Text(label, fontSize = 18.sp, color = TvTheme.textSecondary, modifier = Modifier.width(100.dp))
                        Text(
                            text = value,
                            fontSize = 18.sp,
                            color = TvTheme.textPrimary.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            val plot = details?.plot
            if (!plot.isNullOrBlank()) {
                Text(
                    text = plot,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    color = TvTheme.textPrimary.copy(alpha = 0.88f),
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }

    /** Films or shows of the selected category: info and picture on top, posters below. */
    @Composable
    private fun VodBrowser(category: Category, firstFocus: FocusRequester, screenWidthFull: Dp, modifier: Modifier) = ZoomedOut {
        val screenWidth = screenWidthFull / SECTION_SCALE      // in the zoomed-out dp
        val items = remember(category.channels, category.type) { vodItems(category) }
        val key = listKey(category)
        val gap = 14.dp
        val pad = 24.dp
        val titleH = 42.dp
        val gridTop = 8.dp
        val scope = rememberCoroutineScope()
        val gridState = remember(key) { vodGridStates.getOrPut(key) { LazyGridState() } }
        var memIdx by remember(key) { mutableIntStateOf(channelFocusMemory[key] ?: 0) }
        val enterIdx = memIdx.coerceIn(0, (items.size - 1).coerceAtLeast(0))
        val focusedItem = items.getOrNull(enterIdx)
        val details = rememberDetails(focusedItem?.channel)
        val restoreFocus = remember { FocusRequester() }

        // Back from the categories: back to the card that had the focus
        LaunchedEffect(restoreChannelIdx) {
            if (restoreChannelIdx >= 0) {
                if (gridState.layoutInfo.visibleItemsInfo.none { it.index == enterIdx }) {
                    val cols = gridState.layoutInfo.maxSpan.coerceAtLeast(1)
                    gridState.scrollToItem((enterIdx / cols) * cols)
                    delay(80)
                }
                try { restoreFocus.requestFocus() } catch (_: Exception) {}
                restoreChannelIdx = -1
            }
        }

        BoxWithConstraints(modifier = modifier.clipToBounds()) {
            val infoHeight = maxHeight * 0.47f
            VodBackdrop(details?.backdrop ?: details?.poster ?: focusedItem?.poster)
            Column(modifier = Modifier.fillMaxSize()) {
                VodInfoHeader(
                    focusedItem,
                    details,
                    Modifier
                        .height(infoHeight)
                        .widthIn(max = 640.dp)
                        .padding(start = pad, top = 22.dp, end = 16.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = pad).padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayName(category),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TvTheme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (items.isNotEmpty()) {
                        Text("${enterIdx + 1} / ${items.size}", fontSize = 20.sp, color = TvTheme.textPrimary)
                    }
                }
                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                    // A whole card (poster and title) always fits in the height left for the grid
                    val cardW = ((maxHeight - gridTop - titleH - 6.dp) / 1.5f).coerceIn(96.dp, 170.dp)
                    // As many columns as fit on the whole screen: the grid keeps them when the menu slides in (it is cut off)
                    val columns = ((screenWidth - pad * 2 + gap) / (cardW + gap)).toInt().coerceAtLeast(3)
                    val gridW = cardW * columns + gap * (columns - 1) + pad * 2
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        state = gridState,
                        modifier = Modifier
                            .wrapContentWidth(Alignment.Start, unbounded = true)
                            .width(gridW)
                            .fillMaxHeight()
                            .enterAt(firstFocus) { gridState.layoutInfo.visibleItemsInfo.any { it.index == enterIdx } },
                        contentPadding = PaddingValues(start = pad, end = pad, top = gridTop, bottom = 40.dp),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                        verticalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        itemsIndexed(items, key = { _, it -> it.channel.id }) { i, item ->
                            VodCard(
                                item = item,
                                focusRequester = if (i == enterIdx) firstFocus else null,
                                extraFocusRequester = if (i == enterIdx) restoreFocus else null,
                                onKey = { ev ->
                                    when {
                                        ev.isDown(Key.DirectionLeft) && i % columns == 0 -> {
                                            mainCategoriesShown = true; true
                                        }
                                        ev.isDown(Key.DirectionUp) && i < columns -> true
                                        // Long press OK: the action chosen in Settings (favourite by default)
                                        ev.type == KeyEventType.KeyDown &&
                                                (ev.key == Key.DirectionCenter || ev.key == Key.Enter) &&
                                                ev.nativeKeyEvent.repeatCount >= 1 -> {
                                            if (!longOkHandled) {
                                                longOkHandled = true
                                                if (shortcuts[4] != 0) runAction(shortcuts[4], item.channel)
                                            }
                                            true
                                        }
                                        ev.type == KeyEventType.KeyUp &&
                                                (ev.key == Key.DirectionCenter || ev.key == Key.Enter) && longOkHandled -> {
                                            longOkHandled = false; true
                                        }
                                        else -> false
                                    }
                                },
                                onFocus = {
                                    // The focused row goes to the top of the grid, so the whole card is seen
                                    val rowStart = (i / columns) * columns
                                    val first = gridState.layoutInfo.visibleItemsInfo.firstOrNull()
                                    if (first == null || first.index != rowStart || first.offset.y != 0) {
                                        scope.launch { gridState.animateScrollToItem(rowStart) }
                                    }
                                    memIdx = i
                                    channelFocusMemory[key] = i
                                    navExpanded = false
                                    mainCategoriesShown = false
                                    focusedChannelIndex = category.channels.indexOfFirst { it.id == item.channel.id }.coerceAtLeast(0)
                                },
                                onClick = {
                                    if (category.type == ContentType.SERIES) openSeries = item
                                    else openChannel(item.channel)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun VodCard(
        item: VodItem,
        focusRequester: FocusRequester?,
        extraFocusRequester: FocusRequester?,
        onKey: (KeyEvent) -> Boolean,
        onFocus: () -> Unit,
        onClick: () -> Unit
    ) {
        FocusBox(
            modifier = Modifier.fillMaxWidth(),
            plain = true,
            shape = RoundedCornerShape(10.dp),
            focusRequester = focusRequester,
            extraFocusRequester = extraFocusRequester,
            onKey = onKey,
            onFocus = onFocus,
            onClick = onClick
        ) { focused ->
            val shape = RoundedCornerShape(10.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(if (focused) GUIDE_FOCUS_BG else TvTheme.bgRow)
                    .border(if (focused) 3.dp else 0.dp, if (focused) Color.White else Color.Transparent, shape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f / 3f)
                        .background(TvTheme.bgSecondary)
                ) {
                    if (!item.poster.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(item.poster).crossfade(true).build(),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = item.title.take(1).uppercase(),
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = TvTheme.textMuted,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    val rating = item.rating
                    if (rating != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(TvTheme.accent)
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(rating, fontSize = 15.sp, color = Color.White)
                        }
                    }
                    if (item.channel.id in favouriteIds) {
                        NavIconView(
                            NavIcon.STAR_FILLED, TvTheme.accent, size = 20.dp,
                            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier.fillMaxWidth().height(42.dp).padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = item.title,
                        fontSize = 16.sp,
                        color = focusInk(focused, TvTheme.textPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    // ─── Series page (episodes) ───────────────────────────────────────────────

    private val episodeRegex = Regex("S(\\d+)\\s*E(\\d+)", RegexOption.IGNORE_CASE)

    /** Season, episode and title from a playlist name like "Show (2024) S01 Show (2024) - S01E02 - Title". */
    private fun episodeInfo(ch: Channel): Triple<Int?, Int?, String> {
        val m = episodeRegex.findAll(ch.name).lastOrNull() ?: return Triple(null, null, ch.name)
        val title = ch.name.substring(m.range.last + 1).trim().trimStart('-', ' ', '–').trim()
        return Triple(m.groupValues[1].toIntOrNull(), m.groupValues[2].toIntOrNull(), title)
    }

    @Composable
    private fun SeriesScreen(item: VodItem) = ZoomedOut {
        BackHandler { openSeries = null }
        val details = rememberDetails(item.channel)
        val key = item.channel.seriesId ?: item.channel.id
        var loaded by remember(key) { mutableStateOf<List<Channel>?>(null) }
        var loading by remember(key) { mutableStateOf(true) }
        LaunchedEffect(key) {
            loaded = try { source?.episodes(item.channel) } catch (e: CancellationException) { throw e } catch (_: Exception) { emptyList() }
            loading = false
        }
        if (loading && item.episodes.all { it.url.isEmpty() }) {
            Box(modifier = Modifier.fillMaxSize().background(TvTheme.bgPrimary)) {
                VodBackdrop(details?.backdrop ?: details?.poster ?: item.poster)
                Column(modifier = Modifier.padding(start = 48.dp, top = 30.dp, end = 48.dp)) {
                    VodInfoHeader(item, details, Modifier.widthIn(max = 760.dp))
                    Text("Loading episodes…", fontSize = 18.sp, color = TvTheme.textSecondary, modifier = Modifier.padding(top = 18.dp))
                }
            }
            return@ZoomedOut
        }
        val episodes = (loaded ?: item.episodes).filter { it.url.isNotEmpty() }
        if (episodes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().background(TvTheme.bgPrimary)) {
                VodBackdrop(details?.backdrop ?: details?.poster ?: item.poster)
                Column(modifier = Modifier.padding(start = 48.dp, top = 30.dp, end = 48.dp)) {
                    VodInfoHeader(item, details, Modifier.widthIn(max = 760.dp))
                    Text("No episodes found for this series.", fontSize = 18.sp, color = TvTheme.textSecondary, modifier = Modifier.padding(top = 18.dp))
                }
            }
            return@ZoomedOut
        }
        // Rows: a season label (text) or an episode (its index)
        val entries = remember(key, episodes) {
            val out = ArrayList<Pair<String?, Int>>()
            var lastSeason: Int? = -1
            episodes.forEachIndexed { i, ep ->
                val season = episodeInfo(ep).first
                if (season != lastSeason) {
                    if (season != null) out.add("Season $season" to -1)
                    lastSeason = season
                }
                out.add(null to i)
            }
            out
        }
        var memIdx by remember(key) { mutableIntStateOf((seriesEpisodeMemory[key] ?: 0).coerceIn(0, episodes.lastIndex)) }
        val first = remember { FocusRequester() }
        val entryOfMem = entries.indexOfFirst { it.first == null && it.second == memIdx }.coerceAtLeast(0)
        val listState = remember(key) { LazyListState((entryOfMem - 2).coerceAtLeast(0)) }
        LaunchedEffect(key) { first.safeRequest() }

        Box(modifier = Modifier.fillMaxSize().background(TvTheme.bgPrimary)) {
            VodBackdrop(details?.backdrop ?: details?.poster ?: item.poster)
            Column(modifier = Modifier.fillMaxSize().padding(start = 48.dp, top = 30.dp, end = 48.dp)) {
                VodInfoHeader(item, details, Modifier.widthIn(max = 760.dp))
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "${episodes.size} episodes",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TvTheme.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    itemsIndexed(entries, contentType = { _, e -> if (e.first != null) "day" else "programme" }) { _, (label, i) ->
                        if (label != null) {
                            Text(
                                text = label,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = TvTheme.accent,
                                modifier = Modifier.padding(start = 12.dp, top = 14.dp, bottom = 6.dp)
                            )
                        } else {
                            val ep = episodes[i]
                            val (_, number, title) = remember(ep.id) { episodeInfo(ep) }
                            FocusBox(
                                modifier = Modifier.fillMaxWidth().height(54.dp).padding(vertical = 2.dp),
                                plain = true,
                                focusRequester = if (i == memIdx) first else null,
                                onFocus = { memIdx = i; seriesEpisodeMemory[key] = i },
                                onKey = { ev ->
                                    when {
                                        // the page has nothing else: never let the focus fall to the grid underneath
                                        ev.isDown(Key.DirectionLeft) || ev.isDown(Key.DirectionRight) -> true
                                        i == 0 && ev.isDown(Key.DirectionUp) -> true
                                        i == episodes.lastIndex && ev.isDown(Key.DirectionDown) -> true
                                        else -> false
                                    }
                                },
                                onClick = { playChannel(ep, selectedCategoryName) }
                            ) { focused ->
                                SettingsRowFrame(focused) {
                                    Text(
                                        text = if (number != null) "E%02d".format(number) else "${i + 1}",
                                        fontSize = 18.sp,
                                        color = focusInk(focused, TvTheme.textSecondary),
                                        modifier = Modifier.width(64.dp)
                                    )
                                    Text(
                                        text = title.ifEmpty { ep.name },
                                        fontSize = 18.sp,
                                        color = rowText(focused),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (ep.id == playingChannel?.id) {
                                        Text("▶", fontSize = 15.sp, color = rowText(focused))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ─── Fullscreen info panel (TiviMate style) ───────────────────────────────

    /** The channels watched last, most recent first (live channels of this source). */
    private fun rememberRecent(ch: Channel) {
        if (ch.type != ContentType.LIVE) return
        recentIds = (listOf(ch.id) + recentIds.filter { it != ch.id }).take(10)
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { putString(sourceKey("recent"), JSONArray(recentIds).toString()) }
    }

    /** The buttons of the player's Menu bar, in TiviMate's order (without recordings, multiview and PiP). */
    private fun playerMenuItems(ch: Channel): List<PlayerMenuItem> {
        val fav = ch.id in favouriteIds
        return listOf(
            PlayerMenuItem(NavIcon.SEARCH, "Search") {
                playerMenu = false
                showBanner = false
                if (ch.type == ContentType.LIVE && miniEnabled) minimizeToCorner()
                else { showOverlay = false; isFullscreen = false }
                searchOpen = true
            },
            PlayerMenuItem(NavIcon.LIST, "Channels list") { playerMenu = false; openOverlay() },
            PlayerMenuItem(if (fav) NavIcon.STAR_FILLED else NavIcon.STAR, if (fav) "Remove favourite" else "Add to Favorites") {
                toggleFavourite(ch)
            },
            PlayerMenuItem(NavIcon.VIDEO, "Video", trackType = C.TRACK_TYPE_VIDEO),
            PlayerMenuItem(NavIcon.AUDIO, "Audio", trackType = C.TRACK_TYPE_AUDIO),
            PlayerMenuItem(NavIcon.SUBTITLES, "Subtitles", trackType = C.TRACK_TYPE_TEXT),
            PlayerMenuItem(NavIcon.ASPECT, DISPLAY_MODES[Tm.displayMode.value.coerceIn(0, 2)]) {
                Tm.displayMode.value = (Tm.displayMode.value + 1) % DISPLAY_MODES.size
                Tm.save(this)
            },
            PlayerMenuItem(NavIcon.INFO, "Info") {
                playerMenu = false
                panelTiles = false
                bannerTick++
            }
        )
    }

    private fun clearRecent() {
        recentIds = playingChannel?.takeIf { it.type == ContentType.LIVE }?.let { listOf(it.id) } ?: emptyList()
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { putString(sourceKey("recent"), JSONArray(recentIds).toString()) }
    }

    /** Plays a channel from the panel, in the playing category when it is there. */
    private fun playFromPanel(c: Channel) {
        val inPlaying = displayCategories.firstOrNull { it.name == playingCategoryName }?.channels?.any { it.id == c.id } == true
        playChannel(c, if (inPlaying) playingCategoryName else ALL_NAME)
    }

    /** The programme on now and the next one, "No information" blocks included. */
    private fun nowAndNext(ch: Channel): Pair<Programme?, Programme?> {
        if (ch.type != ContentType.LIVE) return null to null
        val list = guideProgrammes(ch)
        val i = list.indexOfFirst { nowMs >= it.start && nowMs < it.stop }
        if (i < 0) return null to list.firstOrNull { it.start >= nowMs }
        return list[i] to list.getOrNull(i + 1)
    }

    /** "FHD", "25 FPS", "STEREO" of the stream that plays. */
    @OptIn(UnstableApi::class)
    private fun streamBadges(): List<String> {
        val out = ArrayList<String>()
        if (videoW > 0 && videoH > 0) out.add(resolutionLabel(videoW, videoH))
        val p = player ?: return out
        val fps = p.videoFormat?.frameRate ?: -1f
        if (fps > 0f) out.add("${kotlin.math.round(fps).toInt()} FPS")
        when (p.audioFormat?.channelCount ?: -1) {
            1 -> out.add("MONO")
            2 -> out.add("STEREO")
            6 -> out.add("5.1")
            8 -> out.add("7.1")
        }
        return out
    }

    /**
     * The bottom panel over the video: category and clock at the top, logo, programme, times and
     * channel at the bottom, the programme's progress across the screen and a row of tiles
     * (TV guide, History, the channels watched last, Clear).
     */
    @Composable
    private fun androidx.compose.animation.AnimatedVisibilityScope.FullscreenInfoPanel(
        ch: Channel, withTiles: Boolean, firstTile: FocusRequester, onTileFocus: () -> Unit
    ) {
        val (now, _) = remember(ch.id, nowMs, epg, shortGuide) { nowAndNext(ch) }
        val shadeHeight by animateFloatAsState(if (withTiles) 0.66f else 0.46f, tween(ms(320), easing = FastOutSlowInEasing), label = "shade")
        val startPad by animateDpAsState(if (withTiles) 30.dp else 20.dp, tween(ms(320), easing = FastOutSlowInEasing), label = "padS")
        val bottomPad by animateDpAsState(if (withTiles) 2.dp else 18.dp, tween(ms(320), easing = FastOutSlowInEasing), label = "padB")
        val recent = remember(recentIds, rawCategories, ch.id) {
            val wanted = recentIds.filter { it != ch.id }.take(3)
            val found = HashMap<String, Channel>()
            for (c in rawCategories) {
                if (c.type != ContentType.LIVE) continue
                for (x in c.channels) if (x.id in wanted && x.id !in found) found[x.id] = x
                if (found.size == wanted.size) break
            }
            wanted.mapNotNull { found[it] }
        }
        val dateFmt = remember { SimpleDateFormat("EEE, MMM d, HH:mm", Locale.getDefault()) }
        val catName = remember(ch.id, playingCategoryName, typedCategories) {
            realCategoryOf(ch).ifEmpty { labelOf(playingCategoryName) }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // shade at the top for the category and the clock, and at the bottom for the panel
            Box(
                modifier = Modifier.fillMaxWidth().height(90.dp).align(Alignment.TopStart)
                    .background(Brush.verticalGradient(0f to Color(0x8C000000), 0.5f to Color(0x33000000), 1f to Color.Transparent))
            )
            Box(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(shadeHeight).align(Alignment.BottomStart)
                    // many soft steps: no visible edge where the shade begins
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.2f to Color(0x14000000),
                            0.4f to Color(0x40000000),
                            0.6f to Color(0x80000000),
                            0.8f to Color(0xB3000000),
                            1f to Color(0xD9000000)
                        )
                    )
            )
            Text(
                text = catName,
                fontSize = 15.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopStart).padding(start = 14.dp, top = 6.dp).widthIn(max = 520.dp)
            )
            Text(
                text = dateFmt.format(Date(System.currentTimeMillis())),
                fontSize = 17.sp,
                color = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = 18.dp, top = 5.dp)
            )

            Column(
                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                    // only the text and tiles glide a little; the shades just fade
                    .animateEnterExit(
                        enter = slideInVertically(tween(ms(300), easing = FastOutSlowInEasing)) { it / 10 },
                        exit = slideOutVertically(tween(ms(240), easing = FastOutSlowInEasing)) { it / 10 }
                    )
                    .padding(start = startPad, end = 30.dp, bottom = bottomPad)
            ) {
                // A new channel fades in over the old one instead of jumping
                Crossfade(targetState = ch, animationSpec = tween(ms(260)), label = "panelInfo") { c -> PanelInfoRow(c) }
                AnimatedVisibility(
                    visible = withTiles,
                    enter = expandVertically(tween(ms(320), easing = FastOutSlowInEasing), expandFrom = Alignment.Top) +
                            fadeIn(tween(ms(260), delayMillis = ms(60))),
                    exit = shrinkVertically(tween(ms(260), easing = FastOutSlowInEasing), shrinkTowards = Alignment.Top) +
                            fadeOut(tween(ms(160)))
                ) {
                Column {
                Spacer(modifier = Modifier.height(10.dp))
                // the programme's progress across the whole panel
                if (bannerProgress) {
                    val f = now?.let { progressOf(it) } ?: 0f
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(10.dp).padding(horizontal = 8.dp)) {
                        Box(
                            modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth().height(2.dp)
                                .background(Color(0x66FFFFFF))
                        )
                        Box(
                            modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(f).height(2.dp)
                                .background(TvTheme.accent)
                        )
                        if (now != null) Box(
                            modifier = Modifier.align(Alignment.CenterStart).offset(x = maxWidth * f - 4.5.dp)
                                .size(9.dp).clip(CircleShape).background(Color(0xFFD5D7DB))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    val tiles = ArrayList<@Composable (FocusRequester?, Boolean, Boolean) -> Unit>()
                    tiles.add { fr, isFirst, isLast ->
                        PanelTile(fr, isFirst, isLast, onTileFocus, onClick = {
                            showBanner = false
                            if (ch.type == ContentType.LIVE && miniEnabled) minimizeToCorner()
                            else { showOverlay = false; isFullscreen = false }
                        }) { focused -> PanelIconLabel(NavIcon.GUIDE, "TV guide", focused) }
                    }
                    tiles.add { fr, isFirst, isLast ->
                        PanelTile(fr, isFirst, isLast, onTileFocus, onClick = {
                            recent.firstOrNull()?.let { playFromPanel(it) }
                        }) { focused -> PanelIconLabel(NavIcon.HISTORY, "History", focused) }
                    }
                    recent.forEach { c ->
                        tiles.add { fr, isFirst, isLast ->
                            PanelTile(fr, isFirst, isLast, onTileFocus, onClick = { playFromPanel(c) }) { focused ->
                                PanelChannelTile(c, focused)
                            }
                        }
                    }
                    tiles.add { fr, isFirst, isLast ->
                        PanelTile(fr, isFirst, isLast, onTileFocus, onClick = { clearRecent() }) { focused ->
                            PanelIconLabel(NavIcon.TRASH, "Clear", focused)
                        }
                    }
                    tiles.forEachIndexed { i, tile -> tile(if (i == 0) firstTile else null, i == 0, i == tiles.lastIndex) }
                }
                Box(modifier = Modifier.fillMaxWidth().height(22.dp), contentAlignment = Alignment.Center) {
                    NavIconView(NavIcon.CHEVRON_DOWN, Color(0xFFBFC2C7), size = 16.dp)
                }
                }
                }
            }
        }
    }

    /** Logo, programme, times, channel, description and next programme of the panel. */
    @Composable
    private fun PanelInfoRow(ch: Channel) {
        val (now, next) = remember(ch.id, nowMs, epg, shortGuide) { nowAndNext(ch) }
        val badges = remember(ch.id, videoW, videoH, nowMs) { if (bannerResolution) streamBadges() else emptyList() }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 8.dp)) {
                    PanelLogo(ch, Modifier.width(126.dp).height(76.dp))
                    Spacer(modifier = Modifier.width(17.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = now?.title ?: if (ch.type == ContentType.LIVE) NO_INFO else ch.name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (now != null) {
                                Text(
                                    text = "${fmtTime(now.start)} — ${fmtTime(now.stop)}",
                                    fontSize = 14.sp,
                                    color = Color(0xFFC9CCD1)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier.width(40.dp).height(3.dp).clip(RoundedCornerShape(2.dp))
                                        .background(Color(0x55FFFFFF))
                                ) {
                                    Box(Modifier.fillMaxHeight().fillMaxWidth(progressOf(now)).background(Color(0xFFE6E6E6)))
                                }
                                Spacer(modifier = Modifier.width(13.dp))
                                val left = ((now.stop - nowMs) / 60_000L).coerceAtLeast(0)
                                Text("$left min", fontSize = 14.sp, color = Color(0xFFC9CCD1))
                                Spacer(modifier = Modifier.width(20.dp))
                            }
                            val num = if (bannerNumber) numberOf(ch) else 0
                            Text(
                                text = (if (num > 0) "$num  " else "") + ch.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            badges.forEach { b ->
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = b,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1C1E21),
                                    modifier = Modifier.clip(RoundedCornerShape(3.dp)).background(Color(0xFFB9BCC1))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        val desc = now?.desc?.trim().orEmpty()
                        if (desc.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = desc,
                                fontSize = 13.sp,
                                color = Color(0xFFC9CCD1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (bannerNextShow && next != null) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${fmtTime(next.start)} — ${fmtTime(next.stop)}",
                                    fontSize = 14.sp,
                                    color = Color(0xFFC9CCD1)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = next.title,
                                    fontSize = 14.sp,
                                    color = Color(0xFFC9CCD1),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
    }

    /** The channel logo on a light box, as wide as TiviMate's. */
    @Composable
    private fun PanelLogo(ch: Channel, modifier: Modifier) {
        Box(
            modifier = modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFFD9DBDE)),
            contentAlignment = Alignment.Center
        ) {
            val url = logoFor(ch)
            if (!url.isNullOrBlank() && logoStyle != 2) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(url).crossfade(true).build(),
                    contentDescription = ch.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(4.dp)
                )
            } else {
                Text(
                    text = ch.name.trim().take(12),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF24272B),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier.padding(4.dp)
                )
            }
        }
    }

    @Composable
    private fun PanelTile(
        focusRequester: FocusRequester?,
        isFirst: Boolean,
        isLast: Boolean,
        onTileFocus: () -> Unit,
        onClick: () -> Unit,
        content: @Composable (Boolean) -> Unit
    ) {
        FocusBox(
            modifier = Modifier.width(128.dp).height(96.dp),
            plain = true,
            shape = RoundedCornerShape(6.dp),
            focusRequester = focusRequester,
            onFocus = onTileFocus,
            onKey = { ev ->
                when {
                    ev.isDown(Key.DirectionUp) || ev.isDown(Key.DirectionDown) -> true
                    isFirst && ev.isDown(Key.DirectionLeft) -> true
                    isLast && ev.isDown(Key.DirectionRight) -> true
                    else -> false
                }
            },
            onClick = onClick
        ) { focused ->
            Box(
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(6.dp))
                    .background(if (focused) GUIDE_FOCUS_BG else Color(0xB3303338)),
                contentAlignment = Alignment.Center
            ) { content(focused) }
        }
    }

    @Composable
    private fun PanelIconLabel(icon: NavIcon, label: String, focused: Boolean) {
        val color = focusInk(focused, Color.White)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            NavIconView(icon, color, size = 34.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(label, fontSize = 16.sp, color = color, maxLines = 1)
        }
    }

    @Composable
    private fun PanelChannelTile(c: Channel, focused: Boolean) {
        val prog = remember(c.id, nowMs, epg, shortGuide) { nowAndNext(c).first }
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (!logoFor(c).isNullOrBlank() && logoStyle != 2) {
                    PanelLogo(c, Modifier.width(78.dp).height(46.dp))
                } else {
                    Text(
                        text = c.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = focusInk(focused, Color.White),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
            Text(
                text = prog?.title ?: NO_INFO,
                fontSize = 12.sp,
                color = if (focused) Color(0xFF4A4F57) else Color(0xFFB4B7BC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Color(0x33FFFFFF))) {
                if (prog != null) Box(
                    Modifier.fillMaxHeight().fillMaxWidth(progressOf(prog))
                        .background(if (focused) Color(0xFF6A7078) else Color(0xFFBFC2C7))
                )
            }
        }
    }

    // ─── Fullscreen overlay parts ─────────────────────────────────────────────

    /** The whole day around now for the overlay's schedule. Channels without a guide get one-hour blocks. */
    private fun overlaySchedule(ch: Channel): List<Programme> {
        if (ch.type != ContentType.LIVE) return emptyList()
        // past days as far back as the guide keeps them (Settings > EPG), so they can be browsed
        val from = nowMs - maxOf(5 * 3_600_000L, Tm.epgPastDays.value * 86_400_000L)
        val list = epg?.schedule(ch, from, 800).orEmpty()
            .ifEmpty { shortGuide[ch.id].orEmpty().filter { it.stop > from } }
        // no guide: one-hour blocks from a few hours back only
        val start = floorHour(list.firstOrNull()?.start?.coerceAtLeast(from) ?: (nowMs - 5 * 3_600_000L))
        return fillGaps(list, start, maxOf(start + 30 * 3_600_000L, list.lastOrNull()?.stop ?: 0L))
    }

    /** A channel of the overlay list: logo, number and name, what is on, and how far it is. */
    /**
     * A channel name on one line. When it does not fit it ends with "…", and while [roll] is on
     * (the row has the focus) it scrolls slowly so the whole name can be read.
     */
    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    private fun ChannelName(
        name: String,
        fontSize: TextUnit,
        fontWeight: FontWeight,
        color: Color,
        roll: Boolean,
        modifier: Modifier = Modifier
    ) {
        if (roll) {
            Text(
                text = name,
                fontSize = fontSize,
                fontWeight = fontWeight,
                color = color,
                maxLines = 1,
                softWrap = false,
                modifier = modifier.basicMarquee(
                    iterations = Int.MAX_VALUE,
                    initialDelayMillis = 1200,
                    repeatDelayMillis = 1500,
                    velocity = 40.dp
                )
            )
        } else {
            Text(
                text = name,
                fontSize = fontSize,
                fontWeight = fontWeight,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = modifier
            )
        }
    }

    /** The filled triangle shown after the channel that is playing. */
    @Composable
    private fun PlayMark(color: Color, size: Dp) {
        Canvas(modifier = Modifier.size(size)) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(this@Canvas.size.width * 0.18f, 0f)
                lineTo(this@Canvas.size.width * 0.95f, this@Canvas.size.height / 2f)
                lineTo(this@Canvas.size.width * 0.18f, this@Canvas.size.height)
                close()
            }
            drawPath(path, color)
        }
    }

    @Composable
    private fun OverlayRow(
        index: Int,
        channel: Channel,
        isPlaying: Boolean,
        playingFailed: Boolean,
        focused: Boolean,
        rowHeight: Dp = 84.dp
    ) {
        val prog = remember(channel.id, nowMs / 60_000L, epg, shortGuide) {
            if (channel.type == ContentType.LIVE) guideProgrammes(channel).firstOrNull() else null
        }
        val main = focusInk(focused, TvTheme.textPrimary)
        // what is on: blue on the dark panel, dark grey on the light highlight
        val progColor = if (focused) Color(0xFF3A3F47) else OVERLAY_BLUE
        // text and logo follow the row height (eight rows fill the screen)
        val nameSize = (rowHeight.value * 0.26f).coerceIn(12f, 24f)
        val progSize = (rowHeight.value * 0.245f).coerceIn(11f, 22f)
        val logoSize = rowHeight * 0.66f
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .fill(focusFillState(focused))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(logoSize * 1.2f), contentAlignment = Alignment.Center) {
                ChannelLogo(channel, logoSize)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChannelName(
                        name = "${index + 1}  ${channel.name}",
                        fontSize = nameSize.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = main,
                        roll = focused,
                        modifier = Modifier.weight(1f)
                    )
                    if (isPlaying) {
                        Spacer(modifier = Modifier.width(10.dp))
                        if (playingFailed) Text("⚠", fontSize = nameSize.sp, color = TvTheme.live)
                        else PlayMark(OVERLAY_BLUE, (nameSize * 0.8f).dp)
                    }
                }
                if (prog != null) {
                    Text(
                        text = prog.title,
                        fontSize = progSize.sp,
                        lineHeight = (progSize * 1.25f).sp,
                        color = progColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (focused) Color(0x33000000) else Color(0x33FFFFFF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressOf(prog))
                                .fillMaxHeight()
                                .background(if (focused) Color(0xFF2A2E35) else Color(0xFFD0D3D8))
                        )
                    }
                }
            }
        }
    }

    /**
     * The schedule of the highlighted channel, between the channel list and the info card. RIGHT in the
     * channel list moves the focus here, LEFT goes back. Days after today get a label ("Tomorrow").
     */
    @Composable
    private fun OverlaySchedule(
        channel: Channel,
        number: Int,
        programmes: List<Programme>,
        firstFocus: FocusRequester,
        enterTick: Int,
        onLeft: () -> Unit,
        rowHeight: Dp = 50.dp,
        scheduleW: Dp,
        /** How much wider the schedule gets once it has the focus (TiviMate: about 57% of the screen). */
        extraW: Dp,
        /** 0 = next to the channel list, 1 = the schedule has the focus (animated, read only in layout/draw). */
        focusT: State<Float>,
        modifier: Modifier = Modifier
    ) {
        val dayFmt = remember { SimpleDateFormat("EEEE d MMM", Locale.getDefault()) }
        val dayColFmt = remember { SimpleDateFormat("EEE,\nMMM d", Locale.getDefault()) }
        fun dayKey(ms: Long): Int = Calendar.getInstance().run {
            timeInMillis = ms
            get(Calendar.YEAR) * 1000 + get(Calendar.DAY_OF_YEAR)
        }
        val today = dayKey(nowMs)
        val tomorrow = dayKey(nowMs + 86_400_000L)
        val yesterday = dayKey(nowMs - 86_400_000L)
        // Rows: a day label (text) or a programme (its index). Days: (day, label for the day column, first programme).
        val (entries, days) = remember(programmes, today) {
            val out = ArrayList<Pair<String?, Int>>()
            val dayList = ArrayList<Triple<Int, String, Int>>()
            var lastDay = Int.MIN_VALUE
            programmes.forEachIndexed { i, p ->
                val d = dayKey(p.start)
                if (d != lastDay) {
                    // the first day gets a header too when it is not today
                    if (lastDay != Int.MIN_VALUE || d != today) out.add(
                        when (d) {
                            today -> "Today"
                            tomorrow -> "Tomorrow"
                            yesterday -> "Yesterday"
                            else -> dayFmt.format(Date(p.start)).replaceFirstChar { it.uppercase() }
                        } to -1
                    )
                    dayList.add(Triple(d, dayColFmt.format(Date(p.start)), i))
                    lastDay = d
                }
                out.add(null to i)
            }
            out to dayList
        }
        fun entryOf(i: Int): Int = entries.indexOfFirst { it.first == null && it.second == i }.coerceAtLeast(0)
        val nowIdx = programmes.indexOfFirst { nowMs >= it.start && nowMs < it.stop }
            .let { if (it >= 0) it else programmes.indexOfFirst { p -> p.start >= nowMs }.coerceAtLeast(0) }
        // the programme on now stands in the middle (the list has half a height of room above and below)
        val listState = remember(channel.id) { LazyListState(entryOf(nowIdx)) }
        var memIdx by remember(channel.id) { mutableIntStateOf(nowIdx) }
        val enterIdx = memIdx.coerceIn(0, (programmes.size - 1).coerceAtLeast(0))
        val scope = rememberCoroutineScope()
        val dayFocus = remember { FocusRequester() }
        var dayPick by remember(channel.id) { mutableIntStateOf(-1) }   // day row with the focus, -1 = in the programmes
        val shownDay = if (dayPick >= 0) days.getOrNull(dayPick)?.first
            else programmes.getOrNull(enterIdx)?.let { dayKey(it.start) }

        /** Back from the day column into the programmes, on programme [i]. */
        fun focusProgramme(i: Int) {
            memIdx = i.coerceIn(0, (programmes.size - 1).coerceAtLeast(0))
            dayPick = -1
            scope.launch {
                listState.scrollToItem(entryOf(memIdx))
                delay(40)
                firstFocus.safeRequest()
            }
        }
        LaunchedEffect(enterTick) {
            if (enterTick > epgEnterHandled && programmes.isNotEmpty()) {
                epgEnterHandled = enterTick
                val e = entryOf(enterIdx)
                if (listState.layoutInfo.visibleItemsInfo.none { it.index == e }) listState.scrollToItem(e)
                firstFocus.safeRequest()
            }
        }
        val catName = remember(channel.id, typedCategories) { realCategoryOf(channel) }
        val centerSpec = remember(animMode) { centeredScrollSpec(ms(200)) }

        val schedFont = (rowHeight.value * 0.44f).coerceIn(12f, 22f).sp
        val headerH = OVERLAY_HEADER_H + 20.dp
        Row(modifier = modifier.onFocusChanged { scheduleFocused = it.hasFocus }) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                // widens as the channel list slides away; measured in the layout step, nothing recomposes
                .layout { m, c ->
                    val w = (scheduleW + extraW * focusT.value).roundToPx()
                    val p = m.measure(Constraints(w, w, c.minHeight, c.maxHeight))
                    layout(w, p.height) { p.place(0, 0) }
                }
                // its own dark panel (and header band) once it has the focus; the video beside it is not dimmed
                .drawBehind {
                    val a = focusT.value
                    if (a > 0f) {
                        drawRect(OVERLAY_PANEL_BG.copy(alpha = OVERLAY_PANEL_BG.alpha * a))
                        drawRect(OVERLAY_HEADER_BG.copy(alpha = a), size = Size(size.width, headerH.toPx()))
                    }
                }
                .padding(start = 12.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().height(headerH).padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChannelLogo(channel, 54.dp)
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$number  ${channel.name}",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TvTheme.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (catName.isNotEmpty()) {
                        Text(
                            text = catName,
                            fontSize = 16.sp,
                            color = TvTheme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
            val pad = ((maxHeight - rowHeight) / 2).coerceAtLeast(0.dp)
            ProvideScrollSpec(centerSpec) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = pad, bottom = pad)
            ) {
                itemsIndexed(entries, contentType = { _, e -> if (e.first != null) "day" else "programme" }) { _, (label, i) ->
                    if (label != null) {
                        Text(
                            text = label,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            color = OVERLAY_BLUE,
                            modifier = Modifier.padding(start = 10.dp, top = 16.dp, bottom = 8.dp)
                        )
                    } else {
                        val p = programmes[i]
                        val isNow = nowMs >= p.start && nowMs < p.stop
                        FocusBox(
                            modifier = Modifier.fillMaxWidth().height(rowHeight),
                            plain = true,
                            focusRequester = if (i == enterIdx) firstFocus else null,
                            onFocus = { memIdx = i; dayPick = -1 },
                            onKey = { ev ->
                                when {
                                    ev.isDown(Key.DirectionLeft) -> { onLeft(); true }
                                    // RIGHT: the day column
                                    ev.isDown(Key.DirectionRight) -> {
                                        if (days.size > 1) scope.launch { delay(30); dayFocus.safeRequest() }
                                        true
                                    }
                                    i == 0 && ev.isDown(Key.DirectionUp) -> true
                                    i == programmes.lastIndex && ev.isDown(Key.DirectionDown) -> true
                                    else -> false
                                }
                            },
                            onClick = { }
                        ) { focused ->
                            val color = when {
                                focused -> GUIDE_FOCUS_TEXT
                                isNow -> OVERLAY_BLUE
                                else -> TvTheme.textPrimary
                            }.smooth()
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .fill(focusFillState(focused))
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = fmtTime(p.start),
                                    fontSize = schedFont,
                                    color = color,
                                    maxLines = 1,
                                    modifier = Modifier.width(96.dp)
                                )
                                Text(
                                    text = p.title,
                                    fontSize = schedFont,
                                    color = color,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                // on now: the play mark and a LIVE box at the end of the row
                                if (isNow) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    PlayMark(color, 12.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "LIVE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = color,
                                        maxLines = 1,
                                        modifier = Modifier
                                            .border(1.dp, color, RoundedCornerShape(3.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
            }
        }
        // The days of the guide, shown while the schedule has the focus. The day on screen is lit and
        // stays level with the focused programme (both lists keep their focus in the middle).
        AnimatedVisibility(
            visible = scheduleFocused && days.size > 1,
            enter = fadeIn(tween(ms(200))),
            exit = fadeOut(tween(ms(140)))
        ) {
            val shownIdx = days.indexOfFirst { it.first == shownDay }.coerceAtLeast(0)
            val dayState = remember(channel.id) { LazyListState(shownIdx) }
            LaunchedEffect(shownIdx) {
                if (dayPick < 0) dayState.animateScrollToItem(shownIdx)
            }
            Column(
                modifier = Modifier.width(OVERLAY_DAY_COL_W).fillMaxHeight()
                    .drawBehind {
                        drawRect(OVERLAY_PANEL_BG)
                        drawRect(OVERLAY_HEADER_BG, size = Size(size.width, headerH.toPx()))
                        // the thin line between the programmes and the days
                        drawRect(Color(0x33FFFFFF), topLeft = Offset(0f, headerH.toPx()), size = Size(1.dp.toPx(), size.height))
                    }
            ) {
                Spacer(modifier = Modifier.height(headerH))
                BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    val dayRowH = 64.dp
                    val dpad = ((maxHeight - dayRowH) / 2).coerceAtLeast(0.dp)
                    ProvideScrollSpec(centerSpec) {
                    LazyColumn(
                        state = dayState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = dpad, bottom = dpad)
                    ) {
                        itemsIndexed(days) { di, (d, label, first) ->
                            val lit = d == shownDay
                            FocusBox(
                                modifier = Modifier.fillMaxWidth().height(dayRowH).padding(horizontal = 8.dp, vertical = 3.dp),
                                plain = true,
                                contentAlignment = Alignment.Center,
                                focusRequester = if (lit) dayFocus else null,
                                onFocus = {
                                    dayPick = di
                                    // the schedule shows that day while its row has the focus
                                    scope.launch { listState.scrollToItem(entryOf(if (d == today) nowIdx else first)) }
                                },
                                onKey = { ev ->
                                    when {
                                        ev.isDown(Key.DirectionLeft) -> { focusProgramme(if (d == today) nowIdx else first); true }
                                        ev.isDown(Key.DirectionRight) -> true
                                        di == 0 && ev.isDown(Key.DirectionUp) -> true
                                        di == days.lastIndex && ev.isDown(Key.DirectionDown) -> true
                                        else -> false
                                    }
                                },
                                onClick = { focusProgramme(if (d == today) nowIdx else first) }
                            ) { focused ->
                                val ink = when {
                                    focused -> GUIDE_FOCUS_TEXT
                                    lit -> OVERLAY_BLUE
                                    else -> TvTheme.textPrimary
                                }.smooth()
                                Box(
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                                        .fill(focusFillState(focused, off = if (lit) Color(0x26FFFFFF) else Color.Transparent)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 14.sp,
                                        lineHeight = 17.sp,
                                        color = ink,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
        }
    }


    /** Top right of the overlay: what is on now on the highlighted channel. */
    @Composable
    private fun OverlayInfoCard(channel: Channel, modifier: Modifier = Modifier) {
        val onNow = remember(channel.id, nowMs / 60_000L, epg, shortGuide) {
            if (channel.type == ContentType.LIVE) guideProgrammes(channel).firstOrNull() else null
        }
        // in the schedule: the programme with the focus (another day shows its date)
        val picked = scheduleProg.takeIf { scheduleFocused && it?.title != NO_INFO }
        val prog = picked ?: onNow
        val dateFmt = remember { SimpleDateFormat("EEE, MMM d", Locale.getDefault()) }
        val otherDay = prog != null && !sameDay(prog.start, nowMs)
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(16.dp))
                .background(OVERLAY_CARD_BG)
                .padding(horizontal = 26.dp, vertical = 20.dp)
        ) {
            Text(
                text = liveTitle(prog?.title ?: channel.name, prog != null && nowMs >= prog.start && nowMs < prog.stop),
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold,
                color = TvTheme.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (prog != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = (if (otherDay) dateFmt.format(Date(prog.start)) + "   " else "") +
                                "${fmtTime(prog.start)} — ${fmtTime(prog.stop)}",
                        fontSize = 18.sp,
                        color = TvTheme.textSecondary
                    )
                    if (nowMs >= prog.start && nowMs < prog.stop) {
                        Spacer(modifier = Modifier.width(18.dp))
                        ProgressBar(progressOf(prog), Modifier.width(64.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "${(prog.stop - nowMs + 59_999L) / 60_000L} min",
                            fontSize = 18.sp,
                            color = TvTheme.textSecondary
                        )
                    }
                }
                val desc = listOfNotNull(prog.episode, prog.desc?.takeIf { it.isNotBlank() }).joinToString("\n")
                if (desc.isNotBlank()) {
                    Text(
                        text = desc,
                        fontSize = 14.sp,
                        color = TvTheme.textSecondary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        }
    }

    /** A programme title with TiviMate's small raised "Live" after it while it is on. */
    private fun liveTitle(title: String, live: Boolean): androidx.compose.ui.text.AnnotatedString =
        androidx.compose.ui.text.buildAnnotatedString {
            append(title)
            if (live) {
                append(" ")
                pushStyle(
                    androidx.compose.ui.text.SpanStyle(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TvTheme.textSecondary,
                        baselineShift = androidx.compose.ui.text.style.BaselineShift.Superscript
                    )
                )
                append("Live")
                pop()
            }
        }

    private fun sameDay(a: Long, b: Long): Boolean {
        val ca = Calendar.getInstance().apply { timeInMillis = a }
        val cb = Calendar.getInstance().apply { timeInMillis = b }
        return ca.get(Calendar.YEAR) == cb.get(Calendar.YEAR) && ca.get(Calendar.DAY_OF_YEAR) == cb.get(Calendar.DAY_OF_YEAR)
    }

    /** Bottom right while a failed channel is being retried. */
    @Composable
    private fun RetryNotice(modifier: Modifier = Modifier) {
        AnimatedVisibility(
            visible = retryNotice.isNotEmpty(),
            modifier = modifier,
            enter = fadeIn(tween(ms(200))),
            exit = fadeOut(tween(ms(200)))
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xF0C8CACE))
                    .padding(horizontal = 26.dp, vertical = 18.dp)
            ) {
                Text(
                    text = retryNotice,
                    fontSize = 17.sp,
                    color = GUIDE_FOCUS_TEXT,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    // ─── Playlist type (first launch, and "Add playlist") ─────────────────────

    @Composable
    private fun PlaylistTypeScreen(onPick: (SourceType) -> Unit, onCancel: () -> Unit) = ZoomedOut {
        val first = remember { FocusRequester() }
        LaunchedEffect(Unit) { first.safeRequest() }
        BackHandler { onCancel() }
        Row(modifier = Modifier.fillMaxSize().background(PLAYLIST_RIGHT_BG)) {
            Box(
                modifier = Modifier.weight(0.49f).fillMaxHeight().background(PLAYLIST_LEFT_BG),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.padding(start = 56.dp, end = 24.dp).offset(y = (-60).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavIconView(NavIcon.PLAYLIST_ADD, TvTheme.textPrimary, size = 104.dp)
                    Spacer(modifier = Modifier.width(36.dp))
                    Text(
                        text = "Playlist type",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Light,
                        color = TvTheme.textPrimary,
                        maxLines = 1
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
                    .padding(horizontal = 22.dp)
                    .offset(y = (-24).dp),
                verticalArrangement = Arrangement.Center
            ) {
                // One highlight slides between the three options (down: it glides down to the next one)
                var optIdx by remember { mutableIntStateOf(0) }
                var optsFocused by remember { mutableStateOf(false) }
                val hlY by animateDpAsState(
                    PLAYLIST_OPTION_H * optIdx, tween(ms(260), easing = FastOutSlowInEasing), label = "optSlide"
                )
                val hlAlpha by animateFloatAsState(if (optsFocused) 1f else 0f, tween(ms(160)), label = "optHl")
                Box(modifier = Modifier.fillMaxWidth().onFocusChanged { optsFocused = it.hasFocus }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(PLAYLIST_OPTION_H)
                            .offset { IntOffset(0, hlY.roundToPx()) }
                            .padding(vertical = 3.dp)
                            .graphicsLayer { alpha = hlAlpha }
                            .clip(RoundedCornerShape(10.dp))
                            .background(GUIDE_FOCUS_BG)
                    )
                    Column {
                        // Focus never leaves this screen: LEFT / the outer edges go nowhere
                        PlaylistOption("M3U playlist", first, blocked = setOf(Key.DirectionLeft, Key.DirectionUp),
                            sliding = true, onFocused = { optIdx = 0 }) { onPick(SourceType.M3U) }
                        PlaylistOption("Xtream Codes", blocked = setOf(Key.DirectionLeft),
                            sliding = true, onFocused = { optIdx = 1 }) { onPick(SourceType.XTREAM) }
                        PlaylistOption("Stalker Portal", blocked = setOf(Key.DirectionLeft, Key.DirectionDown),
                            sliding = true, onFocused = { optIdx = 2 }) { onPick(SourceType.STALKER) }
                    }
                }
                Spacer(modifier = Modifier.height(54.dp))
            }
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(TvTheme.divider))
            Column(
                modifier = Modifier
                    .weight(0.16f)
                    .fillMaxHeight()
                    .padding(horizontal = 18.dp)
                    .offset(y = (-24).dp),
                verticalArrangement = Arrangement.Center
            ) {
                PlaylistOption(
                    "Cancel",
                    blocked = setOf(Key.DirectionRight, Key.DirectionUp, Key.DirectionDown),
                    onClick = onCancel
                )
                Spacer(modifier = Modifier.height(174.dp))
            }
        }
    }

    @Composable
    private fun PlaylistOption(
        label: String,
        focusRequester: FocusRequester? = null,
        /** Arrow keys that would take the focus off the screen: they do nothing here. */
        blocked: Set<Key> = emptySet(),
        /** The highlight is drawn by the group and slides between its options. */
        sliding: Boolean = false,
        onFocused: (() -> Unit)? = null,
        onClick: () -> Unit
    ) {
        FocusBox(
            modifier = Modifier.fillMaxWidth().height(PLAYLIST_OPTION_H).padding(vertical = 3.dp),
            plain = true,
            focusRequester = focusRequester,
            onFocus = onFocused,
            onKey = { ev -> blocked.any { ev.isDown(it) } },
            onClick = onClick
        ) { focused ->
            // Moving between the options: the highlight fades across, the focused one grows a little
            // and its text slides in slightly.
            val bg by animateColorAsState(
                if (focused && !sliding) GUIDE_FOCUS_BG else GUIDE_FOCUS_BG.copy(alpha = 0f), tween(ms(180)), label = "optBg"
            )
            val fg by animateColorAsState(
                focusInk(focused, TvTheme.textPrimary), tween(ms(180)), label = "optFg"
            )
            val scale by animateFloatAsState(
                if (focused && !sliding) 1.04f else 1f, tween(ms(200), easing = FastOutSlowInEasing), label = "optScale"
            )
            val shift by animateDpAsState(
                if (focused) 6.dp else 0.dp, tween(ms(200), easing = FastOutSlowInEasing), label = "optShift"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = label,
                    fontSize = 20.sp,
                    fontWeight = if (focused) FontWeight.Medium else FontWeight.Normal,
                    color = fg,
                    maxLines = 1,
                    modifier = Modifier.offset { IntOffset(shift.roundToPx(), 0) }
                )
            }
        }
    }

    // ─── Settings rows (light highlight on focus) ─────────────────────────────

    /** The background and colours every settings row uses. */
    @Composable
    internal fun SettingsRowFrame(focused: Boolean, content: @Composable RowScope.() -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .fill(focusFillState(focused))
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }

    @Composable
    internal fun rowText(focused: Boolean) = focusInk(focused, TvTheme.textPrimary)
    @Composable
    internal fun rowSubText(focused: Boolean) = focusInk(focused, TvTheme.textMuted, on = Color(0xFF575C64))

    /** One line of the main settings menu. */
    @Composable
    private fun SettingsMenuRow(title: String, focusRequester: FocusRequester?, onClick: () -> Unit) {
        FocusBox(
            modifier = Modifier.fillMaxWidth().height(62.dp).padding(vertical = 2.dp),
            plain = true,
            focusRequester = focusRequester,
            onClick = onClick
        ) { focused ->
            SettingsRowFrame(focused) {
                Text(title, fontSize = 20.sp, color = rowText(focused), maxLines = 1)
            }
        }
    }

    @Composable
    private fun OtherSettingsPage(first: FocusRequester, modifier: Modifier) {
        val hasNews = RELEASES.isNotEmpty()
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (hasNews) {
                item {
                    NavRow("What's new", "Changes in version ${appVersionName()}", first) { settingsPage = SettingsPage.WhatsNewPage }
                }
            }
            item {
                NavRow("About", "Version ${appVersionName()}", if (hasNews) null else first) { settingsPage = SettingsPage.AboutPage }
            }
        }
    }

    // ─── Settings ─────────────────────────────────────────────────────────────

    /** How deep a settings page is, so page changes slide the right way. */
    private fun settingsDepth(page: SettingsPage): Int = when (page) {
        SettingsPage.Main -> 0
        SettingsPage.Appearance, SettingsPage.PlaybackPage, SettingsPage.RemotePage, SettingsPage.ChannelsMenu,
        SettingsPage.GuidePage, SettingsPage.SourcesPage, SettingsPage.OtherPage -> 1
        is SettingsPage.Channels -> 3
        is SettingsPage.PlaylistEpg, is SettingsPage.Catchup, is SettingsPage.PlaylistGroups -> 3
        is SettingsPage.EpgPriority, is SettingsPage.PlaylistGroupsType -> 4
        is SettingsPage.EpgSources -> if (page.fromPlaylist != null) 4 else 2
        SettingsPage.Categories -> if (categoriesReturn != null) 5 else 2
        else -> 2
    }

    @Composable
    private fun SettingsDialog(visible: MutableTransitionState<Boolean>) {
        val page = settingsPage

        Dialog(
            onDismissRequest = { if (showSettings) settingsBack() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) { ZoomedOut {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    // while it slides out, the remote's keys do nothing here
                    .onPreviewKeyEvent { !showSettings }
                    .pointerInput(Unit) { detectTapGestures { showSettings = false } },
                contentAlignment = Alignment.CenterEnd
            ) {
                // The background darkens and brightens again smoothly
                AnimatedVisibility(
                    visibleState = visible,
                    enter = fadeIn(tween(ms(200), easing = EaseOut)),
                    exit = fadeOut(tween(ms(200), easing = EaseInOut))
                ) {
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)))
                }
                AnimatedVisibility(
                    visibleState = visible,
                    enter = slideInHorizontally(tween(ms(280), easing = EaseOut)) { it } + fadeIn(tween(ms(200), easing = EaseOut)),
                    exit = slideOutHorizontally(tween(ms(240), easing = EaseInOut)) { it } + fadeOut(tween(ms(200), easing = EaseInOut))
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.38f)
                        .widthIn(min = 440.dp)
                        .background(TvTheme.bgSecondary)
                        .pointerInput(Unit) { detectTapGestures { } }
                ) {
                    val title = when (page) {
                        SettingsPage.Main -> "Settings"
                        SettingsPage.Appearance -> "Appearance"
                        SettingsPage.LayoutPage -> "Layout"
                        SettingsPage.PlaybackPage -> "Playback"
                        SettingsPage.RemotePage -> "Remote control"
                        SettingsPage.ChannelsMenu -> "General"
                        SettingsPage.GuidePage -> "EPG"
                        SettingsPage.SourcesPage -> "Playlists"
                        SettingsPage.ReorderPlaylists -> "Reorder playlists"
                        is SettingsPage.EditSource -> when {
                            page.sourceId != null -> getString(R.string.source_edit_title)
                            page.type == SourceType.M3U -> "M3U playlist"
                            page.type == SourceType.XTREAM -> "Xtream Codes"
                            page.type == SourceType.STALKER -> "Stalker Portal"
                            else -> getString(R.string.source_add_title)
                        }
                        SettingsPage.OtherPage -> "Other"
                        SettingsPage.ManageGroups -> "Manage groups and channels"
                        SettingsPage.AfrPage -> "Auto frame rate (AFR)"
                        SettingsPage.SkipStepsPage -> "Skip steps"
                        is SettingsPage.Playlist -> playlistName(page.id)
                        is SettingsPage.PlaylistEpg -> "EPG sources (${playlistName(page.id)})"
                        is SettingsPage.EpgPriority -> "Change sources priority"
                        is SettingsPage.Catchup -> "Catch-up"
                        is SettingsPage.PlaylistGroups -> "Manage groups"
                        is SettingsPage.PlaylistGroupsType -> "Manage groups  •  " + contentTypeName(page.type)
                        is SettingsPage.EpgSources -> "EPG sources"
                        SettingsPage.AboutPage -> "About"
                        SettingsPage.WhatsNewPage -> "What's new"
                        SettingsPage.Categories -> "Categories order"
                        SettingsPage.ChannelCategories -> "Channels order"
                        is SettingsPage.Channels -> labelOf(page.category)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(88.dp)
                            .background(androidx.compose.ui.graphics.lerp(TvTheme.bgSecondary, Color.White, 0.07f))
                            .padding(horizontal = 36.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Crossfade(targetState = title, animationSpec = tween(ms(200), easing = EaseInOut), label = "settingsTitle") { title ->
                        Text(
                            text = title,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Medium,
                            color = TvTheme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        }
                    }

                    GlideHost(color = GUIDE_FOCUS_BG, corner = 10.dp, durationMs = { ms(180) }) { glide ->
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 18.dp).then(glide)) {
                    // A deeper page comes in from the right, going back comes in from the left
                    AnimatedContent(
                        targetState = page,
                        transitionSpec = {
                            val dir = if (settingsDepth(targetState) >= settingsDepth(initialState)) 1 else -1
                            (slideInHorizontally(tween(ms(240), easing = EaseOut)) { dir * it / 6 } +
                                    fadeIn(tween(ms(220), easing = EaseOut)))
                                .togetherWith(
                                    slideOutHorizontally(tween(ms(200), easing = EaseInOut)) { -dir * it / 6 } +
                                            fadeOut(tween(ms(150), easing = EaseInOut))
                                )
                                .using(SizeTransform(clip = false))
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        label = "settingsPage"
                    ) { page ->
                    val firstFocus = remember { FocusRequester() }
                    LaunchedEffect(Unit) { firstFocus.safeRequest() }
                    Column(Modifier.fillMaxSize()) {
                    when (page) {
                        SettingsPage.Main -> MainSettingsPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.Appearance -> AppearancePage(firstFocus, Modifier.weight(1f))
                        SettingsPage.LayoutPage -> LayoutSettingsPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.PlaybackPage -> PlaybackSettingsPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.RemotePage -> RemoteSettingsPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.ChannelsMenu -> GeneralSettingsPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.ManageGroups -> ChannelsSettingsPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.AfrPage -> AfrPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.SkipStepsPage -> SkipStepsPage(firstFocus, Modifier.weight(1f))
                        is SettingsPage.Playlist -> PlaylistPage(page.id, firstFocus, Modifier.weight(1f))
                        is SettingsPage.PlaylistEpg -> PlaylistEpgPage(page.id, firstFocus, Modifier.weight(1f))
                        is SettingsPage.EpgPriority -> EpgPriorityPage(page.id, firstFocus, Modifier.weight(1f))
                        is SettingsPage.Catchup -> CatchupPage(page.id, firstFocus, Modifier.weight(1f))
                        is SettingsPage.PlaylistGroups -> PlaylistGroupsPage(page.id, firstFocus, Modifier.weight(1f))
                        is SettingsPage.PlaylistGroupsType -> PlaylistGroupsTypePage(page.id, page.type, firstFocus, Modifier.weight(1f))
                        is SettingsPage.EpgSources -> EpgSourcesPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.GuidePage -> GuideSettingsPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.SourcesPage -> SourcesPage(
                            sources = sources,
                            enabledIds = enabledIds(),
                            stats = playlistStats,
                            sortMode = sourceStore.sortMode,
                            first = firstFocus,
                            modifier = Modifier.weight(1f),
                            onToggle = { togglePlaylist(it) },
                            onEdit = { settingsPage = SettingsPage.Playlist(it.id) },
                            onSortChange = { mode ->
                                sourceStore.sortMode = mode
                                sources = sourceStore.sorted()
                                // the category list shows the playlists in this order too
                                if (MultiSource.isMulti(source?.id)) activateSources()
                            },
                            onReorder = { settingsPage = SettingsPage.ReorderPlaylists },
                            onAdd = {
                                // pick the type first, on the full "Playlist type" screen
                                showSettings = false
                                showTypeChooser = true
                            },
                            onUpdateNow = {
                                loadChannels(force = true, silent = rawCategories.isNotEmpty())
                                showSettings = false
                                settingsPage = SettingsPage.Main
                            }
                        )
                        is SettingsPage.EditSource -> EditSourcePage(
                            original = sources.firstOrNull { it.id == page.sourceId },
                            initialType = page.type,
                            first = firstFocus,
                            modifier = Modifier.weight(1f),
                            onTest = { openSource(it).testConnection() },
                            onSave = { saveSource(it) },
                            onDelete = { deleteSource(it) }
                        )
                        SettingsPage.ReorderPlaylists -> ReorderPlaylistsPage(
                            sources = sources,
                            first = firstFocus,
                            modifier = Modifier.weight(1f),
                            onMove = { def, delta ->
                                sourceStore.move(def.id, delta)
                                sourceStore.sortMode = 1
                                sources = sourceStore.sorted()
                                playlistOrderChanged = true
                            }
                        )
                        SettingsPage.AboutPage -> AboutPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.WhatsNewPage -> WhatsNewPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.Categories -> CategoriesOrderPage(firstFocus, Modifier.weight(1f))
                        SettingsPage.ChannelCategories -> ChannelCategoriesPage(firstFocus, Modifier.weight(1f))
                        is SettingsPage.Channels -> ChannelsOrderPage(page.category, firstFocus, Modifier.weight(1f))
                        SettingsPage.OtherPage -> OtherSettingsPage(firstFocus, Modifier.weight(1f))
                    }
                    }
                    }
                    }
                    }
                }
                }
            }
        } }
    }

    @Composable
    private fun MainSettingsPage(first: FocusRequester, modifier: Modifier) {
        // Coming back from a sub page puts the focus on the row that was opened.
        val idx = settingsMainIdx
        val rows = listOf<Pair<String, SettingsPage>>(
            "General" to SettingsPage.ChannelsMenu,
            "Playlists" to SettingsPage.SourcesPage,
            "EPG" to SettingsPage.GuidePage,
            "Appearance" to SettingsPage.Appearance,
            "Playback" to SettingsPage.PlaybackPage,
            "Remote control" to SettingsPage.RemotePage,
            "Other" to SettingsPage.OtherPage
        )
        val state = rememberLazyListState()
        LazyColumn(
            state = state,
            modifier = modifier.enterAt(first) { state.layoutInfo.visibleItemsInfo.any { it.index == idx + 1 } },
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item {
                val active = sources.filter { it.id in enabledIds() }.map { it.name }
                Text(
                    text = when {
                        active.isEmpty() -> "No playlist yet"
                        active.size == 1 -> "Playlist: ${active[0]}"
                        else -> "Playlists: " + active.joinToString(", ")
                    },
                    fontSize = 17.sp,
                    color = TvTheme.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 22.dp, top = 4.dp, bottom = 12.dp)
                )
            }
            rows.forEachIndexed { i, (title, target) ->
                item {
                    SettingsMenuRow(title, if (i == idx) first else null) {
                        settingsMainIdx = i
                        settingsPage = target
                    }
                }
            }
        }
    }

    @Composable
    private fun AppearancePage(first: FocusRequester, modifier: Modifier) {
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { SectionLabel("COLOURS") }
            item {
                CycleRow("Theme", TvTheme.themeNames, TvTheme.themeIndex, first) {
                    TvTheme.themeIndex = it; putInt("ui_theme", it)
                }
            }
            item {
                CycleRow("Accent colour", TvTheme.accents.map { it.first }, TvTheme.accentIndex, swatch = TvTheme.accent) {
                    TvTheme.accentIndex = it; putInt("ui_accent", it)
                }
            }
            item { SectionLabel("TEXT AND LISTS") }
            item {
                CycleRow("Text size", listOf("Small", "Normal", "Large"), textSize) { textSize = it; putInt("ui_text", it) }
            }
            item {
                CycleRow("Row size", listOf("Compact", "Comfortable"), rowDensity) { rowDensity = it; putInt("ui_density", it) }
            }
            item {
                CycleRow("Channel logos", listOf("Rounded", "Square", "Hidden"), logoStyle) { logoStyle = it; putInt("ui_logo", it) }
            }
            item { SectionLabel("SHAPE AND FOCUS") }
            item {
                CycleRow("Corners", listOf("Normal", "Sharp", "Round"), cornerStyle) { cornerStyle = it; putInt("ui_corner", it) }
            }
            item {
                CycleRow("Panels (categories, details)", listOf("Square", "Rounded", "Very round"), panelStyle) { panelStyle = it; putInt("ui_panel", it) }
            }
            item {
                CycleRow("Focus highlight", listOf("Classic", "Outline only", "Fill only"), focusStyle) { focusStyle = it; putInt("ui_focus", it) }
            }
            item {
                CycleRow("Animations", listOf("Full", "Reduced", "Off"), animMode) { animMode = it; putInt("ui_anim", it) }
            }
            item { Hint("Press OK to change a value, or use LEFT and RIGHT.") }
            item { NavRow("Layout", "Categories width, channel overlay") { settingsPage = SettingsPage.LayoutPage } }
        }
    }

    @Composable
    private fun LayoutSettingsPage(first: FocusRequester, modifier: Modifier) {
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { SectionLabel("MAIN SCREEN") }
            item {
                CycleRow("Details panel", listOf("Right", "Left", "Off"), detailsMode, first) { detailsMode = it; putInt("ui_details", it) }
            }
            item {
                CycleRow("Categories width", listOf("Narrow", "Normal", "Wide"), sidebarWidthIdx) { sidebarWidthIdx = it; putInt("ui_sidebar", it) }
            }
            item { SectionLabel("CHANNEL OVERLAY (OK OR LEFT IN FULLSCREEN)") }
            item {
                CycleRow("Overlay width", listOf("Narrow", "Normal", "Wide"), overlayWidthIdx) { overlayWidthIdx = it; putInt("ui_ov_width", it) }
            }
            item {
                CycleRow("Video darkness behind it", listOf("Light", "Normal", "Dark"), overlayDimIdx) { overlayDimIdx = it; putInt("ui_ov_dim", it) }
            }
        }
    }

    @Composable
    private fun PlaybackSettingsPage(first: FocusRequester, modifier: Modifier) {
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tmPlaybackItems(this@MainActivity, first)
            item { SectionLabel("NOW-PLAYING BANNER") }
            item {
                CycleRow("Show for", listOf("2 seconds", "4 seconds", "8 seconds", "Always"), bannerSecsIdx) { bannerSecsIdx = it; putInt("ui_banner_secs", it) }
            }
            item {
                CycleRow("Progress bar", listOf("Off", "On"), if (bannerProgress) 1 else 0) { bannerProgress = it == 1; putBool("ui_banner_prog", bannerProgress) }
            }
            item {
                CycleRow("Next show", listOf("Off", "On"), if (bannerNextShow) 1 else 0) { bannerNextShow = it == 1; putBool("ui_banner_next", bannerNextShow) }
            }
            item {
                CycleRow("Clock", listOf("Off", "On"), if (bannerClock) 1 else 0) { bannerClock = it == 1; putBool("ui_banner_clock", bannerClock) }
            }
            item {
                CycleRow("Channel number", listOf("Off", "On"), if (bannerNumber) 1 else 0) { bannerNumber = it == 1; putBool("ui_banner_num", bannerNumber) }
            }
            item {
                CycleRow("Resolution", listOf("Off", "On"), if (bannerResolution) 1 else 0) { bannerResolution = it == 1; putBool("ui_banner_res", bannerResolution) }
            }
            item { SectionLabel("STREAM FORMAT") }
            item {
                CycleRow("Xtream live format", listOf("MPEG-TS", "HLS"), if (streamHls) 1 else 0) {
                    streamHls = it == 1; StreamFormat.hls = streamHls; putInt("stream_format", it)
                }
            }
            item { Hint("For Xtream Codes accounts. MPEG-TS is one steady connection and suits most servers. Choose HLS only if channels do not play with MPEG-TS. Applies from the next channel you open.") }
            item { SectionLabel("CHANNEL SWITCHING") }
            item {
                CycleRow("Black screen when switching", listOf("Off", "On"), if (blackOnSwitch) 1 else 0) {
                    blackOnSwitch = it == 1; putBool("ui_black_switch", blackOnSwitch)
                    if (!blackOnSwitch) switchBlack = false
                }
            }
            item { Hint("On: the picture goes black as soon as you pick another channel and the new channel fades in when it starts. Off: the last picture stays until the new one is ready.") }
            item { SectionLabel("CHANNEL NUMBERS") }
            item {
                CycleRow("Type a number to jump", listOf("Off", "On"), if (numberJump) 1 else 0) { numberJump = it == 1; putBool("ui_num_jump", numberJump) }
            }
            item { Hint("In fullscreen, type the number shown in the list (for example 12) and wait a moment, or press OK.") }
            item { SectionLabel("WHEN THE APP STARTS") }
            item {
                CycleRow("Open on", listOf("Main list", "Last channel watched", "Last category"), startMode) { startMode = it; putInt("ui_start", it) }
            }
            item { SectionLabel("BACKGROUND") }
            item {
                CycleRow("Keep the app running", listOf("Off", "On"), if (keepAlive) 1 else 0) {
                    keepAlive = it == 1; putBool("ui_keep_alive", keepAlive); updateKeepAlive()
                }
            }
            item { Hint("Stops the Shield from closing the app while you use another app. A small notification is kept while it runs. The channel still stops when you leave.") }
        }
    }

    @Composable
    private fun RemoteSettingsPage(first: FocusRequester, modifier: Modifier) {
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { SectionLabel("BUTTONS") }
            item {
                CycleRow("Long press OK", ACTION_NAMES, shortcuts[4], first) { setShortcut(4, it) }
            }
            item { CycleRow("Red button", ACTION_NAMES, shortcuts[0]) { setShortcut(0, it) } }
            item { CycleRow("Green button", ACTION_NAMES, shortcuts[1]) { setShortcut(1, it) } }
            item { CycleRow("Yellow button", ACTION_NAMES, shortcuts[2]) { setShortcut(2, it) } }
            item { CycleRow("Blue button", ACTION_NAMES, shortcuts[3]) { setShortcut(3, it) } }
            item { Hint("Not every remote has colour buttons (the Shield remote does not); long press OK works on all of them.") }
            item { SectionLabel("FAVOURITES") }
            item {
                NavRow("Clear favourites", "${favouriteIds.size} channels") {
                    favouriteIds = emptyList()
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit { remove(sourceKey("fav_urls")) }
                    if (selectedCategoryName == FAV_NAME) { selectedCategoryName = ALL_NAME; focusedChannelIndex = 0 }
                }
            }
        }
    }

    @Composable
    private fun ChannelsSettingsPage(first: FocusRequester, modifier: Modifier) {
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { SectionLabel("ORDER") }
            item {
                NavRow("Reorder categories", "${settingsCategories.size} categories", first) {
                    settingsPage = SettingsPage.Categories
                }
            }
            item {
                NavRow("Reorder channels", "Pick a category, then move channels up or down") {
                    settingsOrderCatIdx = 0
                    settingsPage = SettingsPage.ChannelCategories
                }
            }
            item {
                NavRow("Reset order to default", "Playlist category and channel order") {
                    resetOrder()
                }
            }
            item {
                NavRow(
                    "Show all hidden items",
                    "${hiddenCategories.size} categories and ${hiddenChannels.size} channels hidden"
                ) {
                    unhideAll()
                }
            }

        }
    }

    /** Settings > EPG, in TiviMate's order, then this app's own guide options. */
    @Composable
    private fun GuideSettingsPage(first: FocusRequester, modifier: Modifier) {
        val ctx = this
        val hours = listOf(2, 4, 6, 8, 12, 24, 48)
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            item {
                val n = Tm.epgSources().size
                TmRow("EPG sources", if (n == 0) "Only the playlists' own guides" else "$n added", first) {
                    settingsPage = SettingsPage.EpgSources(null)
                }
            }
            item {
                TmChoice("Past days to keep EPG", (0..14).map { it.toString() }, Tm.epgPastDays.value) {
                    Tm.epgPastDays.value = it; Tm.save(ctx)
                }
            }
            item {
                TmToggle("Store program descriptions", Tm.epgDescriptions.value) {
                    Tm.epgDescriptions.value = it; Tm.save(ctx)
                }
            }
            item { SectionLabel("Update options") }
            item {
                TmChoice("Update interval, hours", hours.map { it.toString() }, hours.indexOf(Tm.epgUpdateHours.value).coerceAtLeast(0)) {
                    Tm.epgUpdateHours.value = hours[it]; Tm.save(ctx)
                }
            }
            item {
                TmToggle("Update on app start", Tm.epgOnStart.value) { Tm.epgOnStart.value = it; Tm.save(ctx) }
            }
            item {
                TmToggle("Update on playlists change", Tm.epgOnPlaylistChange.value) {
                    Tm.epgOnPlaylistChange.value = it; Tm.save(ctx)
                }
            }
            item { TmRow("Update EPG") { loadEpg(force = true) } }
            item { TmRow("Clear EPG") { clearEpg() } }
            item { TmRow("Latest update status", epgStatus.ifEmpty { "—" }) { } }
            item { Hint("Past days and descriptions apply from the next update. More past days use more memory.") }

            item { SectionLabel("Guide display") }
            item {
                TmToggle("Guide in the channel list", epgGridEnabled) {
                    epgGridEnabled = it; putBool("ui_epg_grid", epgGridEnabled)
                }
            }
            item {
                TmChoice("Guide time shift, hours", (-12..12).map { (if (it > 0) "+" else "") + it }, epgOffsetHours + 12) {
                    changeEpgOffset(it - 12 - epgOffsetHours)
                }
            }
            // Moves to Appearance > Logos with that batch
            item {
                TmChoice("Logos priority", listOf("Prefer logos from playlist", "Prefer logos from EPG"), if (logoSource == "epg") 1 else 0) {
                    changeLogoSource(if (it == 1) "epg" else "m3u")
                }
            }
        }
    }

    @Composable
    private fun CategoriesOrderPage(first: FocusRequester, modifier: Modifier) {
        val cats = settingsCategories
        val listState = rememberLazyListState()
        var follow by remember { mutableIntStateOf(-1) }     // list item to keep in view after a move
        var followTick by remember { mutableIntStateOf(0) }
        LaunchedEffect(followTick) { if (follow >= 0) listState.keepVisible(follow) }
        LazyColumn(state = listState, modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                NavRow("Sort A–Z", "Order all categories alphabetically", first) { sortCategoriesAz() }
            }
            itemsIndexed(cats, key = { _, c -> c.name }) { index, cat ->
                MoveRow(
                    title = labelOf(cat.name),
                    subtitle = catSubtitle(cat),
                    canUp = index > 0,
                    canDown = index < cats.lastIndex,
                    hidden = cat.name in hiddenCategories,
                    onToggleHide = { toggleCategoryHidden(cat.name) },
                    onUp = { moveCategory(cat.name, -1); follow = index - 1 + 1; followTick++ },
                    onDown = { moveCategory(cat.name, 1); follow = index + 1 + 1; followTick++ }
                )
            }
        }
    }

    @Composable
    private fun ChannelCategoriesPage(first: FocusRequester, modifier: Modifier) {
        val cats = settingsCategories
        val keep = settingsOrderCatIdx.coerceIn(0, (cats.size - 1).coerceAtLeast(0))
        val state = rememberLazyListState(initialFirstVisibleItemIndex = (keep - 3).coerceAtLeast(0))
        LazyColumn(
            state = state,
            modifier = modifier.enterAt(first) { cats.isNotEmpty() && state.layoutInfo.visibleItemsInfo.any { it.index == keep } },
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(cats, key = { _, c -> c.name }) { index, cat ->
                NavRow(
                    title = labelOf(cat.name),
                    subtitle = catSubtitle(cat),
                    focusRequester = if (index == keep) first else null
                ) { settingsOrderCatIdx = index; settingsPage = SettingsPage.Channels(cat.name) }
            }
        }
    }

    @Composable
    private fun ChannelsOrderPage(catName: String, first: FocusRequester, modifier: Modifier) {
        val channels = settingsCategories.firstOrNull { it.name == catName }?.channels.orEmpty()
        val keys = remember(channels) { uniqueKeys(channels.map { it.id }) }
        val listState = rememberLazyListState()
        var follow by remember { mutableIntStateOf(-1) }
        var followTick by remember { mutableIntStateOf(0) }
        LaunchedEffect(followTick) { if (follow >= 0) listState.keepVisible(follow) }

        LazyColumn(state = listState, modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                NavRow("Sort A–Z", "Order this category's channels alphabetically", first) {
                    sortChannelsAz(catName)
                }
            }
            itemsIndexed(channels, key = { i, _ -> keys[i] }) { index, ch ->
                MoveRow(
                    title = ch.name,
                    subtitle = null,
                    canUp = index > 0,
                    canDown = index < channels.lastIndex,
                    hidden = ch.id in hiddenChannels,
                    onToggleHide = { toggleChannelHidden(ch.id) },
                    onUp = { moveChannel(catName, index, -1); follow = index - 1 + 1; followTick++ },
                    onDown = { moveChannel(catName, index, 1); follow = index + 1 + 1; followTick++ }
                )
            }
        }
    }

    private fun checkWhatsNew() {
        whatsNewRelease = whatsNewToShow(
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE), appVersionName(), appVersionCode()
        )
    }

    /** 4K / FHD / HD for the standard sizes, otherwise the size in pixels (for example 640x512). */
    private fun resolutionLabel(w: Int, h: Int): String = when {
        w >= 3800 || h >= 2100 -> "4K"
        w == 1920 || h == 1080 -> "FHD"
        w == 1280 || h == 720 -> "HD"
        else -> "${w}x$h"
    }

    internal fun appVersionName(): String = try {
        packageManager.getPackageInfo(packageName, 0).versionName ?: "?"
    } catch (_: Exception) { "?" }

    private fun appVersionCode(): Long = try {
        packageManager.getPackageInfo(packageName, 0).longVersionCode
    } catch (_: Exception) { 0L }

    /** One line of information. It can take focus so the page scrolls with the remote. */
    @Composable
    private fun InfoRow(label: String, value: String, focusRequester: FocusRequester? = null, onClick: () -> Unit = { }) {
        FocusBox(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 2.dp),
            plain = true,
            focusRequester = focusRequester,
            onClick = onClick
        ) { focused ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .fill(focusFillState(focused))
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, fontSize = 15.sp, color = rowSubText(focused), modifier = Modifier.width(150.dp))
                Text(value, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = rowText(focused), modifier = Modifier.weight(1f))
            }
        }
    }

    @Composable
    private fun AboutPage(first: FocusRequester, modifier: Modifier) {
        val isDebug = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        getString(R.string.app_name),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TvTheme.textPrimary
                    )
                }
            }
            item { SectionLabel("APP") }
            item { InfoRow("Version", appVersionName(), first) }
            item { InfoRow("Build number", "${appVersionCode()}") }
            item { InfoRow("Build type", if (isDebug) "Debug" else "Release") }
            item { InfoRow("Package", packageName) }
            item { SectionLabel("YOUR DEVICE") }
            item { InfoRow("Device", "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}") }
            item { InfoRow("Android", "${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})") }
            item { SectionLabel("DATA") }
            item { InfoRow("Channels", "${rawCategories.sumOf { it.channels.size }} in ${rawCategories.size} categories") }
            item { InfoRow("Program guide", epgStatus.lineSequence().firstOrNull() ?: "") }
            item { InfoRow("Source", sources.filter { it.id in enabledIds() }.joinToString(", ") { it.name }.ifEmpty { "None" }) }
            item { SectionLabel("BUILT WITH") }
            item { InfoRow("Player", "AndroidX Media3 (ExoPlayer) 1.11.1") }
            item { InfoRow("Network", "OkHttp 5.5.1") }
            item { InfoRow("Images", "Coil 2.6") }
            item { InfoRow("Interface", "Jetpack Compose for TV") }
        }
    }

    @Composable
    internal fun Hint(text: String) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = TvTheme.textMuted,
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 2.dp)
        )
    }

    /** A setting with a few values. OK or RIGHT picks the next one, LEFT the previous one. */
    @Composable
    internal fun CycleRow(
        title: String,
        options: List<String>,
        index: Int,
        focusRequester: FocusRequester? = null,
        swatch: Color? = null,
        onChange: (Int) -> Unit
    ) {
        val n = options.size
        val i = index.coerceIn(0, n - 1)
        FocusBox(
            modifier = Modifier.fillMaxWidth().height(62.dp).padding(vertical = 2.dp),
            plain = true,
            focusRequester = focusRequester,
            onKey = { ev ->
                when {
                    ev.isDown(Key.DirectionRight) -> { onChange((i + 1) % n); true }
                    ev.isDown(Key.DirectionLeft) -> { onChange((i - 1 + n) % n); true }
                    else -> false
                }
            },
            onClick = { onChange((i + 1) % n) }
        ) { focused ->
            SettingsRowFrame(focused) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    color = rowText(focused),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (swatch != null) {
                    Box(Modifier.size(14.dp).clip(RoundedCornerShape(50)).background(swatch))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = options[i],
                    fontSize = 16.sp,
                    color = if (focused) TvTheme.accentDim else TvTheme.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 230.dp)
                )
                Text("  ‹ ›", fontSize = 15.sp, color = rowSubText(focused))
            }
        }
    }

    @Composable
    internal fun SectionLabel(text: String) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TvTheme.accent,
            modifier = Modifier.padding(start = 22.dp, top = 12.dp, bottom = 4.dp)
        )
    }

    @Composable
    internal fun NavRow(
        title: String,
        subtitle: String?,
        focusRequester: FocusRequester? = null,
        onClick: () -> Unit
    ) {
        FocusBox(
            modifier = Modifier.fillMaxWidth().height(if (subtitle != null) 70.dp else 62.dp).padding(vertical = 2.dp),
            plain = true,
            focusRequester = focusRequester,
            onClick = onClick
        ) { focused ->
            SettingsRowFrame(focused) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        color = rowText(focused),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) {
                        Text(text = subtitle, fontSize = 14.sp, color = rowSubText(focused), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Text("›", fontSize = 22.sp, color = rowSubText(focused))
            }
        }
    }

    @Composable
    internal fun RadioRow(
        label: String,
        description: String,
        isSelected: Boolean,
        focusRequester: FocusRequester? = null,
        onClick: () -> Unit
    ) {
        FocusBox(
            modifier = Modifier.fillMaxWidth().height(70.dp).padding(vertical = 2.dp),
            plain = true,
            focusRequester = focusRequester,
            onClick = onClick
        ) { focused ->
            SettingsRowFrame(focused) {
                val ring = when {
                    focused -> GUIDE_FOCUS_TEXT
                    isSelected -> TvTheme.accent
                    else -> TvTheme.textMuted
                }.smooth()
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(50))
                        .border(2.dp, ring, RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(50)).background(ring))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        fontSize = 18.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = rowText(focused),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(text = description, fontSize = 14.sp, color = rowSubText(focused), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }

    @Composable
    private fun MoveRow(
        title: String,
        subtitle: String?,
        canUp: Boolean,
        canDown: Boolean,
        hidden: Boolean,
        onToggleHide: () -> Unit,
        onUp: () -> Unit,
        onDown: () -> Unit
    ) {
        // The whole row lights up while any of its buttons has the focus
        var rowFocused by remember { mutableStateOf(false) }
        val shape = when (cornerStyle) { 1 -> RoundedCornerShape(3.dp); 2 -> RoundedCornerShape(18.dp); else -> RoundedCornerShape(10.dp) }
        val rowBg by animateColorAsState(
            if (rowFocused && focusStyle != 1) TvTheme.focusBg else TvTheme.bgRow, tween(ms(130)), label = "moveRowBg"
        )
        val rowBorder by animateFloatAsState(if (rowFocused && focusStyle != 2) 1f else 0f, tween(ms(130)), label = "moveRowBorder")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .onFocusChanged { rowFocused = it.hasFocus }
                .clip(shape)
                .background(rowBg)
                .border(2.dp, TvTheme.accent.copy(alpha = rowBorder), shape)
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    color = if (hidden) TvTheme.textMuted else TvTheme.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(text = subtitle, fontSize = 12.sp, color = TvTheme.textMuted)
                }
            }
            FocusBox(
                modifier = Modifier.width(64.dp).height(44.dp),
                contentAlignment = Alignment.Center,
                idleColor = if (hidden) TvTheme.live.copy(alpha = 0.25f) else TvTheme.bgSecondary,
                onClick = onToggleHide
            ) {
                Text(if (hidden) "Show" else "Hide", fontSize = 13.sp, color = TvTheme.textPrimary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            MoveButton("▲", canUp, onUp)
            Spacer(modifier = Modifier.width(8.dp))
            MoveButton("▼", canDown, onDown)
        }
    }

    @Composable
    private fun MoveButton(label: String, enabled: Boolean, onClick: () -> Unit) {
        FocusBox(
            modifier = Modifier.size(44.dp).alpha(if (enabled) 1f else 0.3f),
            contentAlignment = Alignment.Center,
            idleColor = TvTheme.bgSecondary,
            onClick = { if (enabled) onClick() }
        ) {
            Text(label, fontSize = 16.sp, color = TvTheme.textPrimary)
        }
    }

    // ─── Loading / Error ──────────────────────────────────────────────────────

    @Composable
    private fun LoadingScreen() = ZoomedOut {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = getString(R.string.loading_channels), fontSize = 18.sp, color = TvTheme.textSecondary)
        }
    }

    @Composable
    private fun ErrorScreen(message: String) = ZoomedOut {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "⚠", fontSize = 48.sp, color = TvTheme.textMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message, fontSize = 16.sp, color = TvTheme.textSecondary,
                textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 640.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            FocusBox(
                modifier = Modifier.width(220.dp).height(48.dp),
                contentAlignment = Alignment.Center,
                idleColor = TvTheme.bgSecondary,
                onClick = { loadChannels(force = true) }
            ) {
                Text(getString(R.string.try_again), fontSize = 15.sp, color = TvTheme.textPrimary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            FocusBox(
                modifier = Modifier.width(220.dp).height(48.dp),
                contentAlignment = Alignment.Center,
                idleColor = TvTheme.bgSecondary,
                onClick = { openSettings() }
            ) {
                Text(getString(R.string.settings_button), fontSize = 15.sp, color = TvTheme.textPrimary)
            }
        }
    }

    // ─── Category Sidebar ─────────────────────────────────────────────────────

    @Composable
    private fun CategorySidebar(
        categories: List<Category>,
        selectedName: String,
        onCategorySelected: (Category) -> Unit,
        selectedFocus: FocusRequester,
        firstChannelFocus: FocusRequester,
        playingId: String?,
        onFocusPlaying: () -> Unit,
        modifier: Modifier = Modifier,
        showHeader: Boolean = true,
        onAnyFocus: () -> Unit = {},
        /**
         * The focused row stays in the middle of the list and the list slides under it (the
         * highlight does not move). Used by the main page.
         */
        pinFocus: Boolean = false
    ) {
        val focusManager = LocalFocusManager.current
        // The selected category changes only when the user moves UP or DOWN here (or clicks).
        // The automatic focus that a freshly shown list gets must not change it.
        val lastNavKey = remember { LongArray(1) }

        // With several playlists on, every playlist is a header that unfolds its own categories.
        // Categories of no playlist ("All channels", favourites) stay on top.
        val selectedGroup = categories.firstOrNull { it.name == selectedName }?.group
        // Built once per category list (and again only when playlists or folds change), not on every
        // rebuild of the list: the rows then see the same entries and skip their work.
        val entries: List<SidebarEntry> by remember(categories) { derivedStateOf {
            if (categories.none { it.group != null }) return@derivedStateOf categories.map { SidebarEntry.Cat(it) }
            val byGroup = categories.filter { it.group != null }.groupBy { it.group!! }
            val order = sources.map { it.id }.filter { it in byGroup } + byGroup.keys.filter { id -> sources.none { it.id == id } }
            buildList {
                categories.filter { it.group == null }.forEach { add(SidebarEntry.Cat(it)) }
                order.forEach { id ->
                    val open = expandedGroups[id] == true
                    val cats = byGroup[id].orEmpty()
                    add(SidebarEntry.Header(id, sources.firstOrNull { it.id == id }?.name ?: "Playlist", open, cats.sumOf { it.channels.size }))
                    if (open) cats.forEach { add(SidebarEntry.Cat(it)) }
                }
            }
        } }
        /** The row the focus belongs on: the selected category, or the header of its folded playlist. */
        val selectedEntry = entries.indexOfFirst { it is SidebarEntry.Cat && it.category.name == selectedName }
            .takeIf { it >= 0 }
            ?: entries.indexOfFirst { it is SidebarEntry.Header && it.id == selectedGroup }
        // A pinned list opens with the selected row already in the middle (no slide on opening):
        // with the padding below, the first visible item sits exactly in the middle.
        val listState = rememberLazyListState(
            initialFirstVisibleItemIndex = if (pinFocus && selectedEntry >= 0) selectedEntry + 1 else 0
        )

        // Bring the selected category into view (e.g. after Back from fullscreen) so that
        // moving LEFT from the channels can actually reach it.
        LaunchedEffect(selectedName) {
            val idx = selectedEntry
            if (idx < 0) return@LaunchedEffect
            val target = idx + 1   // the "CATEGORIES" header is item 0
            if (listState.layoutInfo.visibleItemsInfo.none { it.index == target }) {
                listState.scrollToItem(if (pinFocus) target else (target - 2).coerceAtLeast(0))
            }
        }

        val centerSpec = remember(animMode) { centeredScrollSpec(ms(220)) }
        GlideHost(color = GUIDE_FOCUS_BG, corner = 12.dp, durationMs = { ms(180) }, pinCenter = pinFocus) { glide ->
        @Composable
        fun TheList(listModifier: Modifier, padding: PaddingValues) = LazyColumn(
            state = listState,
            modifier = listModifier.enterAt(selectedFocus) {
                val idx = selectedEntry
                idx >= 0 && listState.layoutInfo.visibleItemsInfo.any { it.index == idx + 1 }
            }.then(glide),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                if (showHeader) {
                    Text(
                        text = getString(R.string.categories_header),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TvTheme.textMuted,
                        modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 10.dp)
                    )
                } else if (!pinFocus) {
                    Spacer(modifier = Modifier.height(PREVIEW_BLOCK))   // first category level with the guide
                }
            }

            itemsIndexed(entries, key = { _, e -> e.key }) { catIndex, entry ->
                if (entry is SidebarEntry.Header) {
                    PlaylistHeaderRow(
                        entry = entry,
                        focusRequester = if (catIndex == selectedEntry) selectedFocus else null,
                        isFirst = catIndex == 0,
                        firstChannelFocus = firstChannelFocus,
                        onAnyFocus = onAnyFocus
                    )
                    return@itemsIndexed
                }
                val category = (entry as SidebarEntry.Cat).category
                val isSelected = category.name == selectedName
                val nameColor by animateColorAsState(
                    if (isSelected) TvTheme.textPrimary else TvTheme.textSecondary, tween(ms(150)), label = "catName"
                )

                FocusBox(
                    modifier = Modifier.fillMaxWidth().height(catRowHeight()),
                    shape = RoundedCornerShape(12.dp),
                    plain = true,   // same highlight as the nav rail: the content draws it
                    focusRequester = if (isSelected) selectedFocus else null,
                    onKey = { ev ->
                        when {
                            // RIGHT: live (playing) channel if it is in this category,
                            // otherwise the first channel of the category
                            ev.isDown(Key.DirectionRight) -> {
                                if (playingId != null && category.channels.any { it.id == playingId }) {
                                    onCategorySelected(category)
                                    onFocusPlaying()
                                } else {
                                    // Let the focus move right into the list: it goes to the row that list
                                    // remembers (the first row may be scrolled out and not exist at all).
                                    if (!focusManager.moveFocus(FocusDirection.Right)) {
                                        try { firstChannelFocus.requestFocus() } catch (_: Exception) {}
                                    }
                                }
                                true
                            }
                            // do not leave the list upwards to the gear button
                            ev.isDown(Key.DirectionUp) && catIndex == 0 -> true
                            ev.isDown(Key.DirectionUp) || ev.isDown(Key.DirectionDown) -> {
                                lastNavKey[0] = System.currentTimeMillis(); false
                            }
                            else -> false
                        }
                    },
                    onFocus = {
                        onAnyFocus()
                        if (System.currentTimeMillis() - lastNavKey[0] < 500L) onCategorySelected(category)
                    },
                    onClick = { onCategorySelected(category) }
                ) { focused ->
                    val glides = LocalGlide.current != null
                    val rowBg = animateColorAsState(
                        when {
                            // with the gliding highlight, the focused row stays see-through so it shows
                            focused -> if (glides) TvTheme.selectedBg.copy(alpha = 0f) else GUIDE_FOCUS_BG
                            isSelected -> TvTheme.selectedBg
                            else -> TvTheme.selectedBg.copy(alpha = 0f)
                        }, tween(ms(170)), label = "catBg"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .fill(rowBg)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayName(category),
                            fontSize = 16.sp,
                            fontWeight = if (isSelected || focused) FontWeight.SemiBold else FontWeight.Normal,
                            color = focusInk(focused, nameColor),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${category.channels.size}",
                            fontSize = 12.sp,
                            color = if (focused) GUIDE_FOCUS_TEXT.copy(alpha = 0.7f) else TvTheme.textMuted
                        )
                    }
                }
            }
        }
        if (pinFocus) {
            // Room above the first and below the last row, so every row can stand in the middle
            BoxWithConstraints(modifier) {
                val pad = ((maxHeight - catRowHeight()) / 2).coerceAtLeast(12.dp)
                ProvideScrollSpec(centerSpec) {
                    TheList(Modifier.fillMaxSize(), PaddingValues(horizontal = 12.dp, vertical = pad))
                }
            }
        } else {
            TheList(modifier, PaddingValues(12.dp))
        }
        }
    }

    /** The header of one playlist in the category list. OK folds or unfolds its categories. */
    @Composable
    private fun PlaylistHeaderRow(
        entry: SidebarEntry.Header,
        focusRequester: FocusRequester?,
        isFirst: Boolean,
        firstChannelFocus: FocusRequester,
        onAnyFocus: () -> Unit
    ) {
        val focusManager = LocalFocusManager.current
        val turn by animateFloatAsState(if (entry.open) 180f else 0f, tween(ms(200)), label = "chevron")
        FocusBox(
            modifier = Modifier.fillMaxWidth().height(catRowHeight() + 8.dp),
            shape = RoundedCornerShape(12.dp),
            plain = true,
            focusRequester = focusRequester,
            onKey = { ev ->
                when {
                    ev.isDown(Key.DirectionRight) -> {
                        if (!focusManager.moveFocus(FocusDirection.Right)) {
                            try { firstChannelFocus.requestFocus() } catch (_: Exception) {}
                        }
                        true
                    }
                    ev.isDown(Key.DirectionUp) && isFirst -> true
                    else -> false
                }
            },
            onFocus = onAnyFocus,
            onClick = { expandedGroups[entry.id] = !entry.open }
        ) { focused ->
            val rowBg = animateColorAsState(
                if (focused && LocalGlide.current == null) GUIDE_FOCUS_BG else GUIDE_FOCUS_BG.copy(alpha = 0f),
                tween(ms(170)), label = "hdrBg"
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .fill(rowBg)
                    .padding(start = 14.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = focusInk(focused, TvTheme.textPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                NavIconView(
                    NavIcon.CHEVRON_DOWN,
                    focusInk(focused, TvTheme.textSecondary),
                    size = 20.dp,
                    modifier = Modifier.graphicsLayer { rotationZ = turn }
                )
            }
        }
    }

    // ─── Channel List ─────────────────────────────────────────────────────────

    @Composable
    private fun ChannelList(
        category: Category,
        playingId: String?,
        playingFailed: Boolean = false,
        programmeFor: (Channel) -> Programme? = { null },
        statusText: String,
        firstFocus: FocusRequester,
        sidebarFocus: FocusRequester,
        onChannelFocused: (Int) -> Unit,
        onChannelClick: (Channel) -> Unit,
        modifier: Modifier = Modifier,
        focusPlayingOnEnter: Boolean = false,
        onPlayingFocusHandled: () -> Unit = {},
        restoreIndex: Int = -1,
        onRestoreHandled: () -> Unit = {},
        onRight: (() -> Boolean)? = null,
        onLeft: (() -> Boolean)? = null,
        remembersPosition: Boolean = false,
        /** Main page look: rows of the programme guide (TV) or plain rows (films, series) under a time bar. */
        guide: GuideWindow? = null,
        /** Fullscreen overlay look: logo, number and name, programme and progress, light highlight. */
        overlay: Boolean = false,
        overlayRowHeight: Dp = 84.dp
    ) {
        // key() resets the scroll position whenever the category changes
        val listKey = listKey(category)
        key(listKey) {
            val listFade = remember { Animatable(0.35f) }
            LaunchedEffect(Unit) { listFade.animateTo(1f, tween(ms(160))) }
            val playingIdx = remember(category.channels, playingId) {
                category.channels.indexOfFirst { it.id == playingId }
            }
            // The list starts exactly where it should (no visible scroll jump). The main list keeps
            // its state in memory, so it comes back where it was; when the playing channel is to be
            // focused it starts at that channel.
            val listState = remember(listKey) {
                val startAtPlaying = focusPlayingOnEnter && playingIdx >= 0
                if (remembersPosition && !startAtPlaying) {
                    channelListStates.getOrPut(listKey) { LazyListState() }
                } else {
                    LazyListState(if (startAtPlaying) (playingIdx + 1 - 2).coerceAtLeast(0) else 0)
                        .also { if (remembersPosition) channelListStates[listKey] = it }
                }
            }
            // Last focused row of this list, and the row that focus entering the list goes to
            var memIdx by remember(listKey) {
                mutableIntStateOf(if (remembersPosition) channelFocusMemory[listKey] ?: -1 else -1)
            }
            val enterIdx = when {
                category.channels.isEmpty() -> -1
                focusPlayingOnEnter && playingIdx >= 0 -> playingIdx
                memIdx in category.channels.indices -> memIdx
                playingIdx >= 0 -> playingIdx
                else -> 0
            }
            val enterFocus = remember { FocusRequester() }
            val playingFocus = remember { FocusRequester() }
            val restoreFocus = remember { FocusRequester() }
            // Wrap around: UP on the first channel goes to the last, DOWN on the last goes to the first
            var wrapIdx by remember { mutableIntStateOf(-1) }
            val targetIdx = if (wrapIdx >= 0) wrapIdx else restoreIndex

            // Focus a given row (after the gear, or when wrapping around), scrolling to it if needed
            LaunchedEffect(targetIdx) {
                if (targetIdx >= 0) {
                    // Row already on screen: move the focus at once (no visible jump).
                    // Otherwise scroll it into view first.
                    val onScreen = listState.layoutInfo.visibleItemsInfo.any { it.index == targetIdx + 1 }
                    if (!onScreen) {
                        listState.scrollToItem((targetIdx + 1 - 2).coerceAtLeast(0))
                        delay(120)
                    }
                    try {
                        (if (targetIdx == playingIdx) playingFocus else restoreFocus).requestFocus()
                    } catch (_: Exception) {}
                    if (wrapIdx >= 0) wrapIdx = -1 else onRestoreHandled()
                }
            }

            LaunchedEffect(focusPlayingOnEnter) {
                if (focusPlayingOnEnter) {
                    if (playingIdx >= 0) {
                        // +1 for the header item, keep two rows visible above the playing channel
                        val onScreen = listState.layoutInfo.visibleItemsInfo.any { it.index == playingIdx + 1 }
                        if (!onScreen) {
                            listState.scrollToItem((playingIdx + 1 - 2).coerceAtLeast(0))
                            delay(120)
                        }
                        try { playingFocus.requestFocus() } catch (_: Exception) {}
                    }
                    // clear the one-shot flag last: clearing it earlier restarts this effect and cancels it
                    onPlayingFocusHandled()
                }
            }

            // The focused row slides to the middle and stays there while the list moves under it
            // (at the top and bottom of the list the focus moves instead: no empty space)
            val centerSpec = remember(animMode) { centeredScrollSpec(ms(220)) }
            ProvideScrollSpec(centerSpec) {
            LazyColumn(
                state = listState,
                modifier = modifier
                    .graphicsLayer { alpha = listFade.value }
                    .enterAt(enterFocus) {
                        enterIdx >= 0 && listState.layoutInfo.visibleItemsInfo.any { it.index == enterIdx + 1 }
                    },
                contentPadding = when {
                    guide != null -> PaddingValues(start = 8.dp, end = 0.dp, top = 6.dp, bottom = 24.dp)
                    overlay -> PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                    else -> PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                },
                verticalArrangement = Arrangement.spacedBy(
                    when {
                        overlay -> 0.dp     // eight rows fill the height exactly
                        guide != null -> 5.dp
                        else -> 6.dp
                    }
                )
            ) {
                if (guide != null || overlay) item(contentType = "top") { Spacer(Modifier.height(0.dp)) } else item(contentType = "top") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = labelOf(category.name),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TvTheme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${category.channels.size}",
                            fontSize = 14.sp,
                            color = TvTheme.textMuted
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (statusText.isNotEmpty()) {
                            Text(text = statusText, fontSize = 13.sp, color = TvTheme.textSecondary)
                        }
                    }
                }

                // One row type per list look: Compose reuses rows of the same type while scrolling
                itemsIndexed(category.channels, contentType = { _, _ -> "channel" }) { index, channel ->
                    val isPlaying = channel.id == playingId
                    val guideRow = guide != null && channel.type == ContentType.LIVE

                    FocusBox(
                        modifier = Modifier.fillMaxWidth().height(
                            when {
                                guide != null -> guideRowHeight()
                                overlay -> overlayRowHeight
                                else -> rowHeight()
                            }
                        ),
                        idleColor = if (guide != null || overlay) Color.Transparent else TvTheme.bgRow,
                        selected = isPlaying,
                        plain = guideRow || overlay,
                        focusRequester = if (index == 0) firstFocus else null,
                        extraFocusRequester = if (index == playingIdx) playingFocus else if (index == targetIdx) restoreFocus else null,
                        memoryFocusRequester = if (index == enterIdx) enterFocus else null,
                        onKey = { ev ->
                            when {
                                // Long press OK: the action chosen in Settings (favourite by default)
                                ev.type == KeyEventType.KeyDown &&
                                        (ev.key == Key.DirectionCenter || ev.key == Key.Enter) &&
                                        ev.nativeKeyEvent.repeatCount >= 1 -> {
                                    if (!longOkHandled) {
                                        longOkHandled = true
                                        if (shortcuts[4] != 0) runAction(shortcuts[4], channel)
                                    }
                                    true
                                }
                                ev.type == KeyEventType.KeyUp &&
                                        (ev.key == Key.DirectionCenter || ev.key == Key.Enter) && longOkHandled -> {
                                    longOkHandled = false; true
                                }
                                // Guide: LEFT / RIGHT walk through the programmes of the row
                                guideRow && ev.isDown(Key.DirectionRight) -> { guideStep(channel, +1); true }
                                guideRow && ev.isDown(Key.DirectionLeft) && guideStep(channel, -1) -> true
                                guide != null && ev.isDown(Key.DirectionRight) -> true
                                // LEFT returns to the SELECTED category, not the nearest one
                                ev.isDown(Key.DirectionLeft) -> {
                                    if (onLeft != null && onLeft()) true
                                    else try { sidebarFocus.requestFocus(); true } catch (_: Exception) { false }
                                }
                                // RIGHT jumps to the programme guide (when this list has one beside it)
                                ev.isDown(Key.DirectionRight) && onRight != null -> onRight()
                                // first channel: UP goes round to the last channel (never to the gear button)
                                index == 0 && ev.isDown(Key.DirectionUp) -> {
                                    wrapIdx = category.channels.lastIndex; true
                                }
                                // last channel: DOWN goes round to the first channel
                                index == category.channels.lastIndex && ev.isDown(Key.DirectionDown) -> {
                                    wrapIdx = 0; true
                                }
                                else -> false
                            }
                        },
                        onFocus = {
                            memIdx = index
                            if (remembersPosition) channelFocusMemory[listKey] = index
                            onChannelFocused(index)
                        },
                        onClick = { onChannelClick(channel) }
                    ) { focused ->
                        if (guide != null) {
                            GuideRow(index, channel, isPlaying, playingFailed, focused, guide)
                            return@FocusBox
                        }
                        if (overlay) {
                            OverlayRow(index, channel, isPlaying, playingFailed, focused, overlayRowHeight)
                            return@FocusBox
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = when {
                                    isPlaying -> TvTheme.accent
                                    focused -> TvTheme.textSecondary
                                    else -> TvTheme.textMuted
                                },
                                modifier = Modifier.width(40.dp)
                            )

                            ChannelLogo(channel, 44.dp)
                            Spacer(modifier = Modifier.width(14.dp))

                            val prog = programmeFor(channel)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = channel.name,
                                    fontSize = 16.sp,
                                    fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.Normal,
                                    color = TvTheme.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (prog != null) {
                                    Text(
                                        text = prog.title,
                                        fontSize = 12.sp,
                                        color = TvTheme.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    ProgressBar(progressOf(prog), Modifier.fillMaxWidth())
                                }
                            }

                            if (channel.id in favouriteIds) {
                                Text("★", fontSize = 16.sp, color = TvTheme.accent)
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            if (isPlaying && playingFailed) {
                                Text("⚠", fontSize = 18.sp, color = TvTheme.live)
                            } else if (isPlaying) {
                                LivePill()
                            }
                        }
                    }
                }
            }
            }
        }
    }

    @Composable
    private fun ChannelLogo(channel: Channel, size: Dp) {
        if (logoStyle == 2) return   // logos switched off
        Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(if (logoStyle == 1) 0.dp else 8.dp))
                .background(TvTheme.bgSecondary),
            contentAlignment = Alignment.Center
        ) {
            val logoUrl = logoFor(channel)
            if (!logoUrl.isNullOrBlank()) {
                // No crossfade in the fast-scrolling lists; the request is built once per logo. The
                // picture is decoded at the size of this box, not at the logo's full size.
                val ctx = LocalContext.current
                val request = remember(logoUrl) { ImageRequest.Builder(ctx).data(logoUrl).build() }
                AsyncImage(
                    model = request,
                    contentDescription = channel.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(4.dp)
                )
            } else {
                Text(
                    text = channel.name.take(1).uppercase(),
                    fontSize = (size.value * 0.4f).sp,
                    fontWeight = FontWeight.Bold,
                    color = TvTheme.textMuted
                )
            }
        }
    }

    @Composable
    private fun ProgressBar(fraction: Float, modifier: Modifier = Modifier) {
        Box(
            modifier = modifier
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(TvTheme.divider)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(TvTheme.accent)
            )
        }
    }

    @Composable
    private fun LivePill() {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(TvTheme.live)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = "LIVE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }

    // ─── Seeking in films ─────────────────────────────────────────────────────

    private var seekTick by mutableIntStateOf(0)

    private fun seekBy(seconds: Int) {
        val p = player ?: return
        val dur = p.duration.takeIf { it != C.TIME_UNSET && it > 0 } ?: return
        p.seekTo((p.currentPosition + seconds * 1000L).coerceIn(0L, dur - 1000L))
        seekTick++
    }

    private fun clockOf(ms: Long): String {
        val t = ms / 1000
        return if (t >= 3600) "%d:%02d:%02d".format(t / 3600, t / 60 % 60, t % 60) else "%d:%02d".format(t / 60, t % 60)
    }

    /** Time bar at the bottom for a few seconds after a seek or pause. */
    @Composable
    private fun BoxScope.SeekBar() {
        var visible by remember { mutableStateOf(false) }
        var pos by remember { mutableLongStateOf(0L) }
        var dur by remember { mutableLongStateOf(0L) }
        var paused by remember { mutableStateOf(false) }
        LaunchedEffect(seekTick) {
            if (seekTick == 0) return@LaunchedEffect
            visible = true
            val until = SystemClock.elapsedRealtime() + 3000
            while (SystemClock.elapsedRealtime() < until || paused) {
                player?.let { pos = it.currentPosition; dur = it.duration.coerceAtLeast(0); paused = !it.playWhenReady }
                delay(250)
            }
            visible = false
        }
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(tween(ms(200))),
            exit = fadeOut(tween(ms(300)))
        ) {
            Column(
                Modifier
                    .padding(horizontal = 64.dp, vertical = 40.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xE6101620))
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (paused) "❚❚" else "▶", fontSize = 18.sp, color = TvTheme.textPrimary)
                    Spacer(Modifier.width(16.dp))
                    Text(clockOf(pos), fontSize = 18.sp, color = TvTheme.textPrimary)
                    Spacer(Modifier.weight(1f))
                    Text(clockOf(dur), fontSize = 18.sp, color = TvTheme.textSecondary)
                }
                Spacer(Modifier.height(10.dp))
                val frac = if (dur > 0) (pos.toFloat() / dur).coerceIn(0f, 1f) else 0f
                Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0x33FFFFFF))) {
                    Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(TvTheme.accent))
                }
            }
        }
    }

    // ─── Player ───────────────────────────────────────────────────────────────

    @OptIn(UnstableApi::class)
    private fun initPlayer() {
        // Buffer, decoders, passthrough and tunneling are fixed when the player is made
        if (player != null && playerBuiltWith == playerSettingsKey()) return
        player?.release()
        player = null
        playerBuiltWith = playerSettingsKey()

        // Same connection pool as the rest of the app; redirects (also http <-> https) are followed
        // by the client. Zapping between channels of one server reuses its open connections.
        val dataSourceFactory = OkHttpDataSource.Factory(httpClient)
            .setUserAgent(DEFAULT_USER_AGENT)
            .also { httpFactory = it }

        // Settings > Playback: buffer size, decoders (with fallback to the device's others), passthrough
        val loadControl = tmLoadControl()
        val renderers = tmRenderers(this)

        player = ExoPlayer.Builder(this, renderers)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setLoadControl(loadControl)
            .build()
            .also { exo ->
                exo.playWhenReady = true
                applyTunneling(exo)
                exo.addListener(object : Player.Listener {
                    override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                        preferSurround(exo, tracks)
                        autoFrameRate(exo, isVod = playingChannel?.type.let { it != null && it != ContentType.LIVE })
                    }

                    override fun onCues(cueGroup: androidx.media3.common.text.CueGroup) {
                        subtitleText = cueGroup.cues.mapNotNull { it.text?.toString()?.trim() }
                            .filter { it.isNotEmpty() }.joinToString("\n")
                    }

                    override fun onVideoSizeChanged(videoSize: VideoSize) {
                        Log.d(TAG, "Video size changed: ${videoSize.width}x${videoSize.height}")
                        videoW = videoSize.width
                        videoH = videoSize.height
                        if (videoSize.width > 0 && videoSize.height > 0) {
                            videoRatio = videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
                        }
                    }

                    override fun onRenderedFirstFrame() {
                        Log.d(TAG, "First frame rendered")
                        runOnUiThread {
                            switchBlack = false
                            streamWasHealthy = true
                            isLoadingStream = false
                            lastRendered = -1L
                            lastRenderedChange = SystemClock.elapsedRealtime()
                            healthySince = 0L
                        }
                    }

                    override fun onPositionDiscontinuity(
                        oldPosition: Player.PositionInfo,
                        newPosition: Player.PositionInfo,
                        reason: Int
                    ) {
                        Log.d(TAG, "Discontinuity reason=$reason ${oldPosition.positionMs} -> ${newPosition.positionMs}")
                    }

                    override fun onPlaybackStateChanged(state: Int) {
                        Log.d(TAG, "Player state=$state")
                        if (state == Player.STATE_BUFFERING) runOnUiThread { isLoadingStream = true }
                        if (state == Player.STATE_ENDED) {
                            // A live stream should never end: the server closed it, ask for it again.
                            runOnUiThread { reloadStalledStream("stream ended") }
                        }
                        if (state == Player.STATE_READY) {
                            runOnUiThread {
                                isLoadingStream = false
                                playbackError = null
                                failRetryCount = 0
                                retryNotice = ""
                                if (!isFullscreen && !miniPlayer) {
                                    isFullscreen = true
                                    showOverlay = false
                                }
                            }
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        Log.e(TAG, "Playback error", error)
                        runOnUiThread {
                            // The most useful detail: the HTTP code if the server answered with one,
                            // otherwise ExoPlayer's error name plus what the underlying error says.
                            val http = generateSequence<Throwable>(error) { it.cause }
                                .filterIsInstance<HttpDataSource.InvalidResponseCodeException>().firstOrNull()
                            val detail = if (http != null) "HTTP ${http.responseCode}"
                            else error.errorCodeName + (error.cause?.message?.let { ": $it" } ?: "")
                            val unsupported = unsupportedVideo(error)
                            if (unsupported != null) {
                                // The device has no decoder for this picture: another format or a
                                // retry gives the same result, so say it straight away
                                Log.w(TAG, "Not playable on this device: $unsupported")
                                showPlaybackError(playingChannel, unsupported)
                            } else if (streamWasHealthy && autoRetryCount < maxRetries && lastChannel != null) {
                                // It was playing fine before: try to reload instead of giving up.
                                reloadStalledStream("error ${error.errorCodeName}")
                            } else {
                                handleFailure(playingChannel, detail)
                            }
                        }
                    }
                })
            }
    }

    /**
     * A description like "3840x2160 HEVC 10-bit HDR" when [error] means this device can not decode the
     * stream's video (a 4K HDR channel on a box without a 4K HEVC Main10 decoder), otherwise null.
     */
    @OptIn(UnstableApi::class)
    private fun unsupportedVideo(error: PlaybackException): String? {
        val exo = error as? androidx.media3.exoplayer.ExoPlaybackException ?: return null
        if (exo.type != androidx.media3.exoplayer.ExoPlaybackException.TYPE_RENDERER) return null
        val decoderProblem = exo.rendererFormatSupport != C.FORMAT_HANDLED ||
                error.errorCode == PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ||
                error.errorCode == PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED ||
                error.errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED ||
                error.errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES ||
                error.errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED
        if (!decoderProblem) return null
        val f = exo.rendererFormat ?: return null
        val mime = f.sampleMimeType ?: return null
        if (!mime.startsWith("video/")) return null
        val codec = when (mime) {
            MimeTypes.VIDEO_H265 -> "HEVC"
            MimeTypes.VIDEO_H264 -> "H.264"
            MimeTypes.VIDEO_AV1 -> "AV1"
            MimeTypes.VIDEO_VP9 -> "VP9"
            else -> mime.removePrefix("video/").uppercase()
        }
        val parts = ArrayList<String>()
        if (f.width > 0 && f.height > 0) parts.add("${f.width}x${f.height}")
        parts.add(codec)
        val color = f.colorInfo
        if (color != null) {
            if (color.lumaBitdepth >= 10) parts.add("${color.lumaBitdepth}-bit")
            if (color.colorTransfer == C.COLOR_TRANSFER_ST2084) parts.add("HDR10")
            else if (color.colorTransfer == C.COLOR_TRANSFER_HLG) parts.add("HLG")
        }
        return "Video decoder: this device cannot decode ${parts.joinToString(" ")} video"
    }

    /** Gives the player the user agent and headers of the stream it is about to open. */
    @OptIn(UnstableApi::class)
    private fun applyRequest(request: StreamRequest) {
        httpFactory?.setUserAgent(Tm.userAgent.value.ifEmpty { request.userAgent })
        httpFactory?.setDefaultRequestProperties(request.headers)
    }

    /**
     * A channel failed to load or play (HTTP error, network error, player error).
     * With "Keep retrying" on we never stop: wait a little and load it again, forever,
     * until the user picks another channel or leaves. Otherwise show the error screen.
     */
    private fun handleFailure(channel: Channel?, reason: String) {
        // It never started: let the source try another way of opening it first
        if (channel != null && !streamWasHealthy && lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) &&
            source?.useFallback(channel) == true
        ) {
            Log.w(TAG, "Failed (${channel.name}: $reason) - trying another way to open it")
            playChannel(channel, playingCategoryName, auto = true)
            return
        }
        if (errorMode == 0 || (errorMode == 2 && failRetryCount >= MAX_ERROR_RETRIES) ||
            channel == null || !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            showPlaybackError(channel, reason)
            return
        }
        val wait = when (failRetryCount) { 0 -> 1_500L; 1 -> 3_000L; 2 -> 5_000L; else -> 8_000L }
        failRetryCount++
        Log.w(TAG, "Failed (${channel.name}: $reason) - retry #$failRetryCount in ${wait / 1000.0} s")
        val of = if (errorMode == 2) "/$MAX_ERROR_RETRIES" else ""
        retryNotice = "An error occurred: $reason\nRetrying ($failRetryCount$of)..."
        player?.stop()
        isLoadingStream = true            // spinner instead of the error screen
        playbackError = null
        retryRunnable?.let { mainHandler.removeCallbacks(it) }
        val r = Runnable {
            retryRunnable = null
            if (playingChannel?.id == channel.id && playbackError == null) {
                playChannel(channel, playingCategoryName, auto = true)
            }
        }
        retryRunnable = r
        mainHandler.postDelayed(r, wait)
    }

    private fun showPlaybackError(channel: Channel?, reason: String) {
        player?.stop()
        switchBlack = false
        isLoadingStream = false
        statusText = ""
        if (channel != null) playingChannel = channel   // keep it highlighted in the list
        errorChannelName = channel?.name ?: ""
        playbackError = reason
        showOverlay = false
        miniPlayer = false
        isFullscreen = true
    }
    /** Stops the current stream and aborts anything still loading. */
    private fun cancelPlayback() {
        videoW = 0; videoH = 0
        retryRunnable?.let { mainHandler.removeCallbacks(it) }
        retryRunnable = null
        playToken.incrementAndGet()
        playJob?.cancel()
        resolveCall?.cancel()
        resolveCall = null
        player?.stop()
        isLoadingStream = false
        streamWasHealthy = false
        bufferingSince = 0L
        lastRendered = -1L
        healthySince = 0L
    }

    /**
     * Live channels sometimes end an "emission" and the stream silently stops or freezes
     * (black screen) until the link is requested again. Reload it automatically,
     * a limited number of times so a really dead channel still ends on the error screen.
     */
    private fun reloadStalledStream(reason: String) {
        val ch = lastChannel ?: return
        if (autoRetryCount >= maxRetries) {
            Log.w(TAG, "Auto-reloads used up for ${ch.name} after $autoRetryCount ($reason)")
            handleFailure(ch, "Stream stopped ($reason)")
            return
        }
        autoRetryCount++
        Log.w(TAG, "Auto-reload $autoRetryCount/$maxRetries: ${ch.name} ($reason)")
        playChannel(ch, playingCategoryName, auto = true)
    }

    /** One-line snapshot of what ExoPlayer thinks is happening. Filter logcat by "IPTV" and "STATS". */
    @OptIn(UnstableApi::class)
    private fun statsLine(p: ExoPlayer): String {
        val c = p.videoDecoderCounters
        c?.ensureUpdated()
        val size = p.videoSize
        return "STATS state=${p.playbackState} pos=${p.currentPosition} buf=${p.bufferedPosition} " +
                "size=${size.width}x${size.height} " +
                "rendered=${c?.renderedOutputBufferCount} dropped=${c?.droppedBufferCount} " +
                "skipped=${c?.skippedOutputBufferCount} maxConsecDropped=${c?.maxConsecutiveDroppedBufferCount} " +
                "toKeyframe=${c?.droppedToKeyframeCount} queuedIn=${c?.queuedInputBufferCount} " +
                "decoderInits=${c?.decoderInitCount} mime=${p.videoFormat?.sampleMimeType}"
    }

    /** Runs every WATCHDOG_MS: detects a stream that stopped buffering or stopped showing frames. */
    @OptIn(UnstableApi::class)
    private fun checkStreamHealth() {
        val p = player ?: return
        if (retryLevel == 0 || lastChannel == null || playbackError != null || !streamWasHealthy) return
        val now = SystemClock.elapsedRealtime()
        Log.d(TAG, statsLine(p))

        when (p.playbackState) {
            Player.STATE_BUFFERING -> {
                val counters = p.videoDecoderCounters
                counters?.ensureUpdated()
                val skipped = counters?.skippedOutputBufferCount ?: 0
                if (bufferingSince == 0L) {
                    bufferingSince = now
                    skippedAtBufferingStart = skipped
                } else if (skipped - skippedAtBufferingStart >= skippedLimit) {
                    // Data keeps arriving but every frame is thrown away: the new emission restarted
                    // its timestamps, so the player waits for a time that already passed.
                    bufferingSince = 0L
                    reloadStalledStream("timestamps restarted")
                } else if (now - bufferingSince > bufferingMs) {
                    bufferingSince = 0L
                    reloadStalledStream("buffering too long")
                }
            }
            Player.STATE_READY -> {
                bufferingSince = 0L
                if (!p.playWhenReady || p.videoFormat == null) return   // paused / audio-only
                val counters = p.videoDecoderCounters ?: return
                counters.ensureUpdated()
                val rendered = counters.renderedOutputBufferCount.toLong()
                if (rendered != lastRendered) {
                    lastRendered = rendered
                    lastRenderedChange = now
                    if (healthySince == 0L) healthySince = now
                    if (now - healthySince > HEALTHY_RESET_MS) autoRetryCount = 0
                } else if (now - lastRenderedChange > frozenMs) {
                    Log.w(TAG, "FROZEN -> ${statsLine(p)}")
                    lastRenderedChange = now
                    reloadStalledStream("video frozen")
                }
            }
            else -> bufferingSince = 0L
        }
    }

    private fun playChannel(
        channel: Channel,
        categoryName: String = selectedCategoryName,
        auto: Boolean = false
    ) {
        val src = source ?: return
        if (!auto && blackOnSwitch) switchBlack = true
        if (!auto) {
            autoRetryCount = 0
            failRetryCount = 0
            retryNotice = ""
            miniPlayer = false      // a channel picked by the user goes fullscreen again
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit {
                putString(sourceKey("last_url"), channel.id)
                putString(sourceKey("last_cat"), categoryName)
                putString(sourceKey("last_type"), channel.type.name)
            }
            rememberRecent(channel)
        }
        // Drop whatever is playing or loading right now, then start the new channel.
        cancelPlayback()
        val token = playToken.get()

        lastChannel = channel
        playingCategoryName = categoryName
        playingChannel = channel          // highlighted right away, even if it later fails
        playbackError = null
        statusText = ""
        loadSession++
        isLoadingStream = true

        playJob = scope.launch {
            var failReason = ""
            // The source is asked again for every play and reload: links can be short-lived.
            val ready: Pair<StreamRequest, String>? = try {
                val request = src.streamUrl(channel)
                val finalUrl =
                    if (request.resolveRedirects) withContext(Dispatchers.IO) { resolveRedirect(request, token) }
                    else request.url
                request to Tm.proxied(finalUrl)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to resolve ${channel.name}", e)
                failReason = e.message ?: "Network error"
                null
            }

            // The user already switched to another channel (or left): ignore this result.
            if (token != playToken.get()) return@launch
            if (isFinishing || isDestroyed) return@launch

            // The app went to the background while the URL was being resolved:
            // do not start playback, remember it and resume when we come back.
            if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                resumeChannel = channel
                isLoadingStream = false
                return@launch
            }

            if (ready == null) {
                handleFailure(channel, failReason)
                return@launch
            }
            val (request, finalUrl) = ready

            Log.d(TAG, "Playing: ${channel.name} → $finalUrl")

            // "Use external player": hand the stream to another app
            if (usesExternalPlayer(channel.type) &&
                openExternally(finalUrl, channel.name, Tm.userAgent.value.ifEmpty { request.userAgent })
            ) {
                isLoadingStream = false
                playingChannel = null
                isFullscreen = false
                miniPlayer = false
                return@launch
            }

            initPlayer()
            applyRequest(request)
            player?.let { clearAudioChoice(it) }
            player?.apply {
                val item = MediaItem.Builder().setUri(finalUrl.toUri())
                if (request.isHls) item.setMimeType(MimeTypes.APPLICATION_M3U8)
                setMediaItem(item.build())
                prepare()
                play()
            }
        }
    }

    private fun resolveRedirect(stream: StreamRequest, token: Int): String {
        val builder = Request.Builder()
            .url(stream.url)
            .header("User-Agent", stream.userAgent)
            .header("Icy-MetaData", "1")
            .header("Connection", "Keep-Alive")
        stream.headers.forEach { (name, value) -> builder.header(name, value) }

        val call = httpClient.newCall(builder.build())
        resolveCall = call
        // A newer channel may have been requested before this call was registered.
        if (token != playToken.get()) call.cancel()

        return call.execute().use { response ->
            Log.d(TAG, "Stream: ${response.code} ← ${response.request.url}")

            if (response.isSuccessful) {
                response.request.url.toString()
            } else {
                val hdrs = response.headers.joinToString("\n") { "${it.first}: ${it.second}" }
                val body = response.body?.string()?.take(300)
                Log.e(TAG, "HTTP ${response.code}\n$hdrs\n$body")
                throw IllegalStateException("HTTP ${response.code}")
            }
        }
    }
}
