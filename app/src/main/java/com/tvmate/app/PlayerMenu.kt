package com.tvmate.app

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

// ── Tracks ──

/** One choice of a track menu: [group] null is "Auto" (video) or "Off" (subtitles). */
internal data class TrackOption(val label: String, val group: TrackGroup?, val index: Int, val selected: Boolean)

private fun languageName(code: String?): String? {
    if (code.isNullOrBlank() || code == "und" || code == C.LANGUAGE_UNDETERMINED) return null
    val name = Locale.forLanguageTag(code).getDisplayLanguage(Locale.ENGLISH)
    return (name.ifBlank { code }).replaceFirstChar { it.uppercase() }
}

private fun channelsName(n: Int): String? = when (n) {
    1 -> "Mono"
    2 -> "Stereo"
    6 -> "5.1"
    8 -> "7.1"
    Format.NO_VALUE, 0 -> null
    else -> "$n ch"
}

/** "English Stereo", "1920 × 1080", "Albanian". */
@OptIn(UnstableApi::class)
private fun formatLabel(type: Int, f: Format, n: Int): String = when (type) {
    C.TRACK_TYPE_VIDEO -> if (f.width > 0 && f.height > 0) "${f.width} × ${f.height}" else "Track $n"
    C.TRACK_TYPE_AUDIO -> listOfNotNull(f.label ?: languageName(f.language), channelsName(f.channelCount))
        .joinToString(" ").ifEmpty { "Track $n" }
    else -> f.label ?: languageName(f.language) ?: "Track $n"
}

@OptIn(UnstableApi::class)
internal fun trackOptions(player: ExoPlayer?, type: Int): List<TrackOption> {
    player ?: return emptyList()
    val groups = player.currentTracks.groups.filter { it.type == type }
    val out = ArrayList<TrackOption>()
    var anySelected = false
    var n = 1
    for (g in groups) {
        for (i in 0 until g.length) {
            if (!g.isTrackSupported(i)) continue
            val sel = g.isTrackSelected(i)
            if (sel) anySelected = true
            out.add(TrackOption(formatLabel(type, g.getTrackFormat(i), n++), g.mediaTrackGroup, i, sel))
        }
    }
    val autoVideo = type == C.TRACK_TYPE_VIDEO &&
            player.trackSelectionParameters.overrides.keys.none { k -> groups.any { it.mediaTrackGroup == k } }
    when (type) {
        C.TRACK_TYPE_TEXT -> out.add(0, TrackOption("Off", null, 0, !anySelected))
        C.TRACK_TYPE_VIDEO -> if (out.size > 1) {
            out.add(0, TrackOption("Auto", null, 0, autoVideo))
            if (autoVideo) for (k in 1 until out.size) out[k] = out[k].copy(selected = false)
        }
    }
    return out
}

internal fun selectTrack(player: ExoPlayer?, type: Int, opt: TrackOption) {
    player ?: return
    val b = player.trackSelectionParameters.buildUpon()
    if (opt.group == null) {
        b.clearOverridesOfType(type)
        if (type == C.TRACK_TYPE_TEXT) b.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
    } else {
        b.setTrackTypeDisabled(type, false)
        b.setOverrideForType(TrackSelectionOverride(opt.group, opt.index))
    }
    player.trackSelectionParameters = b.build()
}

/** What the button shows under its icon: the track playing now. */
internal fun currentTrackLabel(player: ExoPlayer?, type: Int): String {
    val opts = trackOptions(player, type)
    val real = opts.filter { it.group != null }
    return when (type) {
        C.TRACK_TYPE_TEXT -> real.firstOrNull { it.selected }?.label ?: "Off"
        else -> {
            // even on "Auto" show the track that is actually playing
            val playing = player?.currentTracks?.groups?.filter { it.type == type }
                ?.firstNotNullOfOrNull { g -> (0 until g.length).firstOrNull { g.isTrackSelected(it) }?.let { g to it } }
            if (playing != null) formatLabel(type, playing.first.getTrackFormat(playing.second), 1)
            else if (real.isEmpty()) "—" else real.first().label
        }
    }
}

// ── Display mode ──

internal val DISPLAY_MODES = listOf("Fit", "Stretch", "Zoom")

/**
 * Sizes the video inside its box: Fit keeps the picture whole (black bars), Stretch fills the
 * box, Zoom fills it keeping the shape (the edges are cut by the clip of the box).
 * Read in the layout step: changing the mode moves the video without recomposing anything.
 */
internal fun Modifier.videoFit(ratio: () -> Float, mode: () -> Int): Modifier = layout { m, c ->
    val bw = c.maxWidth
    val bh = c.maxHeight
    if (bw == Constraints.Infinity || bh == Constraints.Infinity || bh == 0) {
        val p = m.measure(c)
        return@layout layout(p.width, p.height) { p.place(0, 0) }
    }
    val r = ratio().takeIf { it > 0f } ?: (16f / 9f)
    val wide = bw.toFloat() / bh > r
    val (w, h) = when (mode()) {
        1 -> bw to bh
        2 -> if (wide) bw to (bw / r).roundToInt() else (bh * r).roundToInt() to bh
        else -> if (wide) (bh * r).roundToInt() to bh else bw to (bw / r).roundToInt()
    }
    val p = m.measure(Constraints.fixed(w.coerceAtLeast(1), h.coerceAtLeast(1)))
    layout(bw, bh) { p.place((bw - w) / 2, (bh - h) / 2) }
}

// ── The bar ──

/** One round button of the bar: what it shows and what OK does. */
internal class PlayerMenuItem(
    val icon: NavIcon,
    val label: String,
    /** A track menu opens above the button instead of running [onClick]. */
    val trackType: Int? = null,
    val onClick: () -> Unit = {}
)

private val BTN_IDLE = Color(0x99303338)
private val BTN_FOCUS = Color(0xFFE4E6EA)
private val INK_FOCUS = Color(0xFF15181D)
private val LIST_BG = Color(0xF2262A30)
private val LIST_BLUE = Color(0xFF8AB4F8)

/**
 * TiviMate's Menu key over the video: a row of round buttons along the bottom with what each one
 * is set to under it (the video size, the audio track, subtitles…). LEFT / RIGHT move, OK opens,
 * Back or Menu closes. A track button opens its list above the bar.
 */
@Composable
internal fun MainActivity.PlayerMenuBar(
    visible: Boolean,
    items: List<PlayerMenuItem>,
    player: ExoPlayer?,
    firstFocus: FocusRequester,
    onClose: () -> Unit
) {
    var openList by remember { mutableStateOf<Int?>(null) }   // track type whose list is open
    var listButton by remember { mutableIntStateOf(0) }
    var interact by remember { mutableIntStateOf(0) }
    var trackTick by remember { mutableIntStateOf(0) }        // bumped after a choice: labels read again
    LaunchedEffect(visible) {
        if (visible) {
            openList = null
            delay(80)
            firstFocus.safeRequest()
        }
    }
    // closes by itself after a while without a key press, like TiviMate's
    LaunchedEffect(visible, interact, openList) {
        if (visible && openList == null) {
            delay(15_000)
            onClose()
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.fillMaxSize(),
        enter = fadeIn(tween(ms(220))) + slideInVertically(tween(ms(260), easing = FastOutSlowInEasing)) { it / 12 },
        exit = fadeOut(tween(ms(180))) + slideOutVertically(tween(ms(200), easing = FastOutSlowInEasing)) { it / 12 }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.42f).align(Alignment.BottomStart)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.35f to Color(0x40000000),
                            0.7f to Color(0x99000000),
                            1f to Color(0xD9000000)
                        )
                    )
            )
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 40.dp, end = 40.dp, bottom = 26.dp)) {
                // the open track list sits above its button
                val type = openList
                if (type != null) {
                    val opts = remember(type, trackTick) { trackOptions(player, type) }
                    TrackList(
                        options = opts,
                        startPad = (listButton * 104).dp,
                        onPick = { o ->
                            selectTrack(player, type, o)
                            trackTick++
                            openList = null
                            interact++
                        },
                        onClose = { openList = null; interact++ }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.forEachIndexed { i, item ->
                        val sub = if (item.trackType != null) {
                            remember(item.trackType, trackTick, player?.currentTracks) { currentTrackLabel(player, item.trackType) }
                        } else null
                        MenuButton(
                            item = item,
                            sub = sub,
                            focusRequester = if (i == 0) firstFocus else null,
                            enabled = openList == null,
                            isFirst = i == 0,
                            isLast = i == items.lastIndex,
                            onKeyUsed = { interact++ },
                            onClose = onClose,
                            onClick = {
                                interact++
                                if (item.trackType != null) {
                                    listButton = i
                                    openList = item.trackType
                                } else item.onClick()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainActivity.MenuButton(
    item: PlayerMenuItem,
    sub: String?,
    focusRequester: FocusRequester?,
    enabled: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onKeyUsed: () -> Unit,
    onClose: () -> Unit,
    onClick: () -> Unit
) {
    FocusBox(
        modifier = Modifier.width(96.dp).height(118.dp),
        plain = true,
        contentAlignment = Alignment.TopCenter,
        focusRequester = focusRequester,
        onKey = { ev ->
            if (ev.type == KeyEventType.KeyDown) onKeyUsed()
            when {
                !enabled -> false
                ev.isDown(Key.Menu) -> { onClose(); true }
                ev.isDown(Key.DirectionUp) || ev.isDown(Key.DirectionDown) -> true
                isFirst && ev.isDown(Key.DirectionLeft) -> true
                isLast && ev.isDown(Key.DirectionRight) -> true
                else -> false
            }
        },
        onClick = { if (enabled) onClick() }
    ) { focused ->
        val bg = animateColorAsState(if (focused) BTN_FOCUS else BTN_IDLE, tween(ms(170)), label = "menuBtn")
        val ink by animateColorAsState(if (focused) INK_FOCUS else Color.White, tween(ms(170)), label = "menuInk")
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.size(60.dp).clip(CircleShape).drawBehind { drawRect(bg.value) },
                contentAlignment = Alignment.Center
            ) {
                NavIconView(item.icon, ink, size = 28.dp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.label,
                fontSize = 13.sp,
                fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Normal,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (sub != null) {
                Text(
                    text = sub,
                    fontSize = 12.sp,
                    color = Color(0xFFB4B7BC),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MainActivity.TrackList(
    options: List<TrackOption>,
    startPad: androidx.compose.ui.unit.Dp,
    onPick: (TrackOption) -> Unit,
    onClose: () -> Unit
) {
    val first = remember { FocusRequester() }
    val sel = options.indexOfFirst { it.selected }.coerceAtLeast(0)
    val state = rememberLazyListState((sel - 2).coerceAtLeast(0))
    LaunchedEffect(options) {
        delay(40)
        first.safeRequest()
    }
    androidx.activity.compose.BackHandler { onClose() }
    Column(
        modifier = Modifier
            .padding(start = startPad)
            .width(300.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(LIST_BG)
            .padding(vertical = 8.dp)
    ) {
        if (options.isEmpty()) {
            Text("No tracks", fontSize = 15.sp, color = Color(0xFFB4B7BC), modifier = Modifier.padding(16.dp))
            LaunchedEffect(Unit) { delay(1500); onClose() }
            return@Column
        }
        LazyColumn(state = state, modifier = Modifier.heightIn(max = 340.dp)) {
            itemsIndexed(options) { i, o ->
                FocusBox(
                    modifier = Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 8.dp),
                    plain = true,
                    focusRequester = if (i == sel) first else null,
                    onKey = { ev ->
                        when {
                            ev.isDown(Key.Menu) || ev.isDown(Key.DirectionLeft) || ev.isDown(Key.DirectionRight) -> {
                                if (ev.key == Key.Menu) onClose(); true
                            }
                            i == 0 && ev.isDown(Key.DirectionUp) -> true
                            i == options.lastIndex && ev.isDown(Key.DirectionDown) -> true
                            else -> false
                        }
                    },
                    onClick = { onPick(o) }
                ) { focused ->
                    val bg = animateColorAsState(if (focused) BTN_FOCUS else BTN_FOCUS.copy(alpha = 0f), tween(ms(170)), label = "trackBg")
                    val ink = when {
                        focused -> INK_FOCUS
                        o.selected -> LIST_BLUE
                        else -> Color.White
                    }
                    Row(
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)).drawBehind { drawRect(bg.value) }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = o.label,
                            fontSize = 16.sp,
                            color = ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (o.selected) Text("✓", fontSize = 16.sp, color = ink)
                    }
                }
            }
        }
    }
}
