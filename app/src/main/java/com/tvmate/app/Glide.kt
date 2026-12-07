package com.tvmate.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Entrances: starts quickly and settles softly. */
internal val EaseOut: Easing = CubicBezierEasing(0.0f, 0.0f, 0.2f, 1.0f)
/** Moves from one place to another. */
internal val EaseInOut: Easing = FastOutSlowInEasing

/**
 * One highlight per list that glides from the row that had the focus to the row that has it now,
 * changing its size on the way. It is drawn behind the rows, in the draw phase only: moving it never
 * recomposes or lays out anything. A new target interrupts the running move from where the
 * highlight is right now, so quick presses on the remote never queue old moves.
 */
@Stable
internal class GlideState(
    private val scope: CoroutineScope,
    val color: Color,
    val corner: Dp,
    private val durationMs: () -> Int,
    /**
     * The list keeps its focused row in the middle (it slides under the highlight): the highlight
     * stands still in the middle instead of following the row while the list moves.
     */
    private val pinCenter: Boolean = false
) {
    internal val x = Animatable(0f)
    internal val y = Animatable(0f)
    internal val w = Animatable(0f)
    internal val h = Animatable(0f)
    internal val alpha = Animatable(0f)

    internal var host: LayoutCoordinates? = null
        set(value) {
            field = value
            // A row that took the focus before the list itself was placed reports now
            pending?.let { pending = null; it() }
        }
    internal var pending: (() -> Unit)? = null
    private var owner: Any? = null
    private var target: Rect? = null
    private var moveJob: Job? = null
    private var fadeJob: Job? = null

    /** [who] has the focus and sits at [rect] (in the host's coordinates). */
    fun focusAt(who: Any, at: Rect) {
        val hostCoords = host
        val rect = if (pinCenter && hostCoords != null) {
            val top = (hostCoords.size.height - at.height) / 2f
            Rect(at.left, top, at.right, top + at.height)
        } else at
        val wasOwner = owner === who
        owner = who
        fadeJob?.cancel()
        if (wasOwner && rect == target && alpha.targetValue == 1f) return
        target = rect
        moveJob?.cancel()
        val ms = durationMs()
        moveJob = scope.launch {
            val hidden = alpha.value < 0.05f
            if (hidden || ms == 0) {
                // Nothing on screen to glide from: appear in place
                x.snapTo(rect.left); y.snapTo(rect.top); w.snapTo(rect.width); h.snapTo(rect.height)
                if (ms == 0) alpha.snapTo(1f) else alpha.animateTo(1f, tween(ms, easing = EaseOut))
            } else {
                val spec = tween<Float>(ms, easing = EaseInOut)
                launch { alpha.animateTo(1f, tween(ms / 2)) }
                launch { x.animateTo(rect.left, spec) }
                launch { y.animateTo(rect.top, spec) }
                launch { w.animateTo(rect.width, spec) }
                launch { h.animateTo(rect.height, spec) }
            }
        }
    }

    /**
     * [who] lost the focus. The highlight waits a frame before it fades, because the next row of
     * the same list usually takes the focus in that frame and the highlight should glide there.
     */
    fun blur(who: Any) {
        if (owner !== who) return
        owner = null
        fadeJob?.cancel()
        fadeJob = scope.launch {
            withFrameNanos { }
            withFrameNanos { }
            if (owner != null) return@launch
            target = null
            val ms = durationMs()
            if (ms == 0) alpha.snapTo(0f) else alpha.animateTo(0f, tween((ms * 0.7f).toInt(), easing = EaseInOut))
        }
    }
}

internal val LocalGlide = compositionLocalOf<GlideState?> { null }

/**
 * Makes this container draw the gliding highlight for the plain focus rows inside it (see
 * [glideTarget]). Rows inside draw no focus background of their own.
 */
@Composable
internal fun GlideHost(
    modifier: Modifier = Modifier,
    color: Color,
    corner: Dp = 10.dp,
    durationMs: () -> Int,
    /** See [GlideState.pinCenter]. */
    pinCenter: Boolean = false,
    content: @Composable (Modifier) -> Unit
) {
    val scope = rememberCoroutineScope()
    val state = remember(color, corner, pinCenter) { GlideState(scope, color, corner, durationMs, pinCenter) }
    val hostModifier = modifier
        .onGloballyPositioned { state.host = it }
        .drawBehind {
            val a = state.alpha.value
            if (a <= 0.001f) return@drawBehind
            clipRect {
                drawRoundRect(
                    color = state.color.copy(alpha = state.color.alpha * a),
                    topLeft = Offset(state.x.value, state.y.value),
                    size = Size(state.w.value, state.h.value),
                    cornerRadius = CornerRadius(state.corner.toPx())
                )
            }
        }
    CompositionLocalProvider(LocalGlide provides state) { content(hostModifier) }
}

/** Reports this row's place to the list's highlight while it has the focus. */
@Composable
internal fun Modifier.glideTarget(): Modifier {
    val state = LocalGlide.current ?: return this
    val holder = remember { GlideTargetHolder() }
    DisposableEffect(state) { onDispose { if (holder.focused) state.blur(holder) } }
    return this
        .onGloballyPositioned { coords ->
            holder.coords = coords
            if (holder.focused) holder.report(state)
        }
        .onFocusChanged { fs ->
            val now = fs.isFocused
            if (now == holder.focused) return@onFocusChanged
            holder.focused = now
            if (now) holder.report(state) else state.blur(holder)
        }
}

private class GlideTargetHolder {
    var coords: LayoutCoordinates? = null
    var focused = false

    fun report(state: GlideState) {
        val c = coords ?: return
        val host = state.host
        if (host == null) { state.pending = { report(state) }; return }
        if (!c.isAttached || !host.isAttached) return
        state.focusAt(this, host.localBoundingBoxOf(c, clipBounds = false))
    }
}
