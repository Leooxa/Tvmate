package com.tvmate.app

import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.Display
import androidx.annotation.OptIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.media3.common.C
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioCapabilities
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.mediacodec.MediaCodecUtil
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector

// Settings > Playback, as in TiviMate, and what the player does with it.

private val BUFFER_NAMES = listOf("None", "Small", "Medium", "Large", "Very large")
private val DECODER_NAMES = listOf("Hardware", "Software")
private val EXTERNAL_NAMES = listOf("Yes", "No", "For VOD only")
private val SKIP_STEPS = listOf(5, 10, 15, 30, 60, 120, 300, 600)

internal fun stepName(sec: Int): String = if (sec < 60) "$sec sec" else "${sec / 60} min"

/** Min buffer, max buffer, buffer to start, buffer to restart after a stall (ms), per buffer size. */
private fun bufferMs(i: Int): IntArray = when (i) {
    0 -> intArrayOf(2_000, 10_000, 500, 1_000)
    2 -> intArrayOf(25_000, 60_000, 5_000, 8_000)
    3 -> intArrayOf(40_000, 90_000, 10_000, 15_000)
    4 -> intArrayOf(60_000, 120_000, 20_000, 25_000)
    else -> intArrayOf(15_000, 50_000, 2_500, 5_000)
}

/** Settings that are given to the player when it is made: a change rebuilds it at the next channel. */
internal fun playerSettingsKey(): String =
    "${Tm.bufferSize.value}/${Tm.audioDecoder.value}/${Tm.videoDecoder.value}/${Tm.passthrough.value}/${Tm.tunneled.value}"

@OptIn(UnstableApi::class)
internal fun tmLoadControl(): DefaultLoadControl {
    val b = bufferMs(Tm.bufferSize.value)
    return DefaultLoadControl.Builder().setBufferDurationsMs(b[0], b[1], b[2], b[3]).build()
}

/** Decoders: the software ones first when the setting asks for them, the device's own otherwise. */
@OptIn(UnstableApi::class)
internal fun tmRenderers(context: Context): DefaultRenderersFactory {
    val selector = MediaCodecSelector { mime, secure, tunneling ->
        val list = MediaCodecUtil.getDecoderInfos(mime, secure, tunneling)
        val software = when {
            mime.startsWith("video/") -> Tm.videoDecoder.value == 1
            mime.startsWith("audio/") -> Tm.audioDecoder.value == 1
            else -> false
        }
        if (software) list.sortedBy { if (it.softwareOnly) 0 else 1 } else list
    }
    val passthrough = Tm.passthrough.value
    return object : DefaultRenderersFactory(context) {
        // Passthrough off: the sound is always decoded here; on: the receiver gets Dolby / DTS as it is
        override fun buildAudioSink(context: Context, enableFloatOutput: Boolean, enableAudioTrackPlaybackParams: Boolean): AudioSink =
            DefaultAudioSink.Builder(context)
                .setEnableFloatOutput(enableFloatOutput)
                .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                .setAudioCapabilities(
                    if (passthrough) AudioCapabilities.getCapabilities(context) else AudioCapabilities.DEFAULT_AUDIO_CAPABILITIES
                )
                .build()
    }.setEnableDecoderFallback(true).setMediaCodecSelector(selector)
}

@OptIn(UnstableApi::class)
internal fun applyTunneling(player: ExoPlayer) {
    val ts = player.trackSelector as? DefaultTrackSelector ?: return
    ts.parameters = ts.buildUponParameters().setTunnelingEnabled(Tm.tunneled.value).build()
}

/** "Select surround audio track by default": picks the track with the most channels once per stream. */
internal fun preferSurround(player: ExoPlayer, tracks: Tracks) {
    if (!Tm.surround.value) return
    val audio = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO && it.isSupported }
    if (audio.size < 2) return
    if (player.trackSelectionParameters.overrides.keys.any { k -> audio.any { it.mediaTrackGroup == k } }) return
    val selected = audio.firstOrNull { it.isSelected }?.getTrackFormat(0)?.channelCount ?: 0
    val best = audio.maxByOrNull { it.getTrackFormat(0).channelCount } ?: return
    if (best.getTrackFormat(0).channelCount > 2 && best.getTrackFormat(0).channelCount > selected) {
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .setOverrideForType(TrackSelectionOverride(best.mediaTrackGroup, 0))
            .build()
    }
}

/** A new stream starts without the audio choice of the last one. */
internal fun clearAudioChoice(player: ExoPlayer) {
    if (player.trackSelectionParameters.overrides.isEmpty()) return
    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
        .clearOverridesOfType(C.TRACK_TYPE_AUDIO).build()
}

// ── Auto frame rate ──

/** The display mode that suits a video of [fps] (and [height] lines), or null to stay as it is. */
private fun pickMode(display: Display, fps: Float, height: Int): Display.Mode? {
    val current = display.mode
    val modes = display.supportedModes.toList()
    // Resolution: the screen's own unless "Switch screen resolution" is on
    val sizeOk: (Display.Mode) -> Boolean = if (Tm.afrResolution.value && height > 0) {
        val wanted = modes.map { it.physicalHeight }.filter { it >= height }.minOrNull() ?: current.physicalHeight
        { it.physicalHeight == wanted }
    } else {
        { it.physicalHeight == current.physicalHeight && it.physicalWidth == current.physicalWidth }
    }
    val sameSize = modes.filter(sizeOk)
    if (!Tm.afrRefresh.value || fps <= 0f) {
        return sameSize.minByOrNull { kotlin.math.abs(it.refreshRate - current.refreshRate) }?.takeIf { it.modeId != current.modeId }
    }
    if (Tm.afrHighFpsOnly.value && fps !in 49f..61f) return null
    // The lowest rate that is a whole multiple of the video's (25 fps -> 50 Hz, 23.976 -> 23.976 or 47.95)
    val match = sameSize
        .mapNotNull { m ->
            val k = Math.round(m.refreshRate / fps)
            if (k >= 1 && kotlin.math.abs(m.refreshRate - k * fps) < 0.05f * k) k to m else null
        }
        .sortedWith(compareBy({ it.first }, { -it.second.refreshRate }))
        .firstOrNull()?.second
    return match?.takeIf { it.modeId != current.modeId }
}

/** Called when the video's format is known. */
internal fun MainActivity.autoFrameRate(player: ExoPlayer, isVod: Boolean) {
    if (!(if (isVod) Tm.afrVod.value else Tm.afrTv.value)) return
    val f = player.videoFormat ?: return
    val display = (if (Build.VERSION.SDK_INT >= 30) display else null)
        ?: @Suppress("DEPRECATION") windowManager.defaultDisplay ?: return
    val mode = pickMode(display, f.frameRate, f.height) ?: return
    val apply = Runnable {
        window.attributes = window.attributes.also { it.preferredDisplayModeId = mode.modeId }
    }
    val delay = Tm.afrDelay.value * 1000L
    if (delay > 0) window.decorView.postDelayed(apply, delay) else apply.run()
}

/** Back to the screen's normal mode when nothing is playing. */
internal fun MainActivity.restoreDisplayMode() {
    if (window.attributes.preferredDisplayModeId != 0) {
        window.attributes = window.attributes.also { it.preferredDisplayModeId = 0 }
    }
}

/** Opens the stream in another app. True when an app took it. */
internal fun MainActivity.openExternally(url: String, title: String, userAgent: String): Boolean {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(url.toUri(), "video/*")
        putExtra("title", title)
        putExtra("headers", arrayOf("User-Agent", userAgent))      // MX Player, Just Player and others read this
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        startActivity(Intent.createChooser(intent, "Open with").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); true
    } catch (_: Exception) {
        false
    }
}

internal fun usesExternalPlayer(type: ContentType): Boolean = when (Tm.externalPlayer.value) {
    0 -> true
    2 -> type != ContentType.LIVE
    else -> false
}

// ── Pages ──

/** TiviMate's rows of Settings > Playback; the app's own playback options follow them on the page. */
internal fun LazyListScope.tmPlaybackItems(act: MainActivity, first: FocusRequester) {
    item {
        act.TmChoice("Buffer size", BUFFER_NAMES, Tm.bufferSize.value, first) { Tm.bufferSize.value = it; Tm.save(act) }
    }
    item { act.Hint("More buffer means fewer pauses on a slow connection, but channels take longer to start.") }
    item {
        act.TmChoice("Audio decoder", DECODER_NAMES, Tm.audioDecoder.value) { Tm.audioDecoder.value = it; Tm.save(act) }
    }
    item {
        act.TmChoice("Video decoder", DECODER_NAMES, Tm.videoDecoder.value) { Tm.videoDecoder.value = it; Tm.save(act) }
    }
    item { act.Hint("Choose Software if a channel shows a black picture, stutters or has no sound with Hardware.") }
    item {
        val on = listOfNotNull("TV".takeIf { Tm.afrTv.value }, "VOD".takeIf { Tm.afrVod.value })
        act.TmRow("Auto frame rate (AFR)", if (on.isEmpty()) "Off" else on.joinToString(", ")) {
            act.settingsPage = SettingsPage.AfrPage
        }
    }
    item {
        act.TmToggle("Select surround audio track by default", Tm.surround.value) { Tm.surround.value = it; Tm.save(act) }
    }
    item {
        act.TmToggle("Audio passthrough", Tm.passthrough.value, "Sends Dolby and DTS sound to the receiver or soundbar as it is") {
            Tm.passthrough.value = it; Tm.save(act)
        }
    }
    item {
        act.TmToggle("Tunneled playback", Tm.tunneled.value, "Smoother video on some TVs (Shield included); turn off if the picture or sound misbehaves") {
            Tm.tunneled.value = it; Tm.save(act)
        }
    }
    item {
        act.TmChoice("Use external player", EXTERNAL_NAMES, Tm.externalPlayer.value) { Tm.externalPlayer.value = it; Tm.save(act) }
    }
    item {
        act.TmRow("Skip steps", "Back ${stepName(Tm.skipBarBack.value)} · forward ${stepName(Tm.skipBarFwd.value)}") {
            act.settingsPage = SettingsPage.SkipStepsPage
        }
    }
    item { act.Hint("Buffer, decoders, passthrough and tunneling apply from the next channel you open.") }
}

@Composable
internal fun MainActivity.AfrPage(first: FocusRequester, modifier: Modifier) {
    val ctx = this
    val on = Tm.afrTv.value || Tm.afrVod.value
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item { TmToggle("Enable for TV", Tm.afrTv.value, focusRequester = first) { Tm.afrTv.value = it; Tm.save(ctx) } }
        item { TmToggle("Enable for VOD", Tm.afrVod.value) { Tm.afrVod.value = it; Tm.save(ctx) } }
        if (on) {
            item { TmToggle("Switch screen refresh rate", Tm.afrRefresh.value) { Tm.afrRefresh.value = it; Tm.save(ctx) } }
            item { TmToggle("Switch rate for 50/60 FPS only", Tm.afrHighFpsOnly.value) { Tm.afrHighFpsOnly.value = it; Tm.save(ctx) } }
            item { TmToggle("Switch screen resolution", Tm.afrResolution.value) { Tm.afrResolution.value = it; Tm.save(ctx) } }
            item {
                TmChoice("Delay before switching, sec", (0..10).map { it.toString() }, Tm.afrDelay.value) { Tm.afrDelay.value = it; Tm.save(ctx) }
            }
        }
        item {
            Hint("Changes the TV's refresh rate to match the video (for example 50 Hz for 25 fps channels) for smoother motion. Not every TV or device allows it.")
        }
    }
}

@Composable
internal fun MainActivity.SkipStepsPage(first: FocusRequester, modifier: Modifier) {
    val ctx = this
    val names = SKIP_STEPS.map { stepName(it) }
    fun idx(v: Int) = SKIP_STEPS.indexOf(v).coerceAtLeast(0)
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item { TmChoice("Skip step for time bar (backward)", names, idx(Tm.skipBarBack.value), first) { Tm.skipBarBack.value = SKIP_STEPS[it]; Tm.save(ctx) } }
        item { TmChoice("Skip step for time bar (forward)", names, idx(Tm.skipBarFwd.value)) { Tm.skipBarFwd.value = SKIP_STEPS[it]; Tm.save(ctx) } }
        item { TmChoice("Skip step for RW button", names, idx(Tm.skipRw.value)) { Tm.skipRw.value = SKIP_STEPS[it]; Tm.save(ctx) } }
        item { TmChoice("Skip step for FF button", names, idx(Tm.skipFf.value)) { Tm.skipFf.value = SKIP_STEPS[it]; Tm.save(ctx) } }
        item { Hint("Films and episodes in fullscreen: LEFT / RIGHT use the time bar steps, the RW / FF buttons their own.") }
    }
}
