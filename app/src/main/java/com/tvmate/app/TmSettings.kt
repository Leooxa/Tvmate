package com.tvmate.app

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit

/**
 * The settings that follow TiviMate's settings screens. Each one is a Compose state (screens update
 * by themselves) saved under its own key in the player preferences. Add a setting with [bool],
 * [int] or [text]; [load] and [save] handle every setting at once.
 */
internal object Tm {
    private val bools = LinkedHashMap<String, Pair<MutableState<Boolean>, Boolean>>()
    private val ints = LinkedHashMap<String, Pair<MutableState<Int>, Int>>()
    private val texts = LinkedHashMap<String, Pair<MutableState<String>, String>>()

    private fun bool(key: String, default: Boolean) = mutableStateOf(default).also { bools[key] = it to default }
    private fun int(key: String, default: Int) = mutableStateOf(default).also { ints[key] = it to default }
    private fun text(key: String, default: String) = mutableStateOf(default).also { texts[key] = it to default }

    // ── General ──
    val bootStart = bool("tm_boot_start", false)
    val wakeStart = bool("tm_wake_start", false)
    val confirmExit = bool("tm_confirm_exit", false)
    val userAgent = text("tm_user_agent", "")
    val udpProxy = text("tm_udp_proxy", "")

    // ── Playback ──
    val bufferSize = int("tm_buffer", 1)              // None, Small, Medium, Large, Very large
    val audioDecoder = int("tm_audio_dec", 0)         // 0 hardware, 1 software
    val videoDecoder = int("tm_video_dec", 0)
    val afrTv = bool("tm_afr_tv", false)
    val afrVod = bool("tm_afr_vod", false)
    val afrRefresh = bool("tm_afr_refresh", true)
    val afrHighFpsOnly = bool("tm_afr_5060", false)
    val afrResolution = bool("tm_afr_res", false)
    val afrDelay = int("tm_afr_delay", 0)             // seconds
    val surround = bool("tm_surround", false)
    val passthrough = bool("tm_passthrough", false)
    val tunneled = bool("tm_tunneled", false)
    val displayMode = int("tm_display_mode", 0)       // 0 fit, 1 stretch, 2 zoom (player Menu key)
    val externalPlayer = int("tm_external", 1)        // 0 yes, 1 no, 2 for VOD only
    val skipBarBack = int("tm_skip_bar_back", 60)     // seconds
    val skipBarFwd = int("tm_skip_bar_fwd", 60)
    val skipRw = int("tm_skip_rw", 10)
    val skipFf = int("tm_skip_ff", 10)

    // ── EPG ──
    val epgPastDays = int("tm_epg_past_days", 1)
    val epgDescriptions = bool("tm_epg_desc", true)
    val epgUpdateHours = int("tm_epg_update_hours", 6)
    val epgOnStart = bool("tm_epg_on_start", false)
    val epgOnPlaylistChange = bool("tm_epg_on_playlist", false)
    /** The guide sources added in Settings > EPG > EPG sources, as JSON [{id, name, url}]. */
    val epgSourcesJson = text("tm_epg_sources", "[]")

    data class EpgSource(val id: String, val name: String, val url: String)

    fun epgSources(): List<EpgSource> = try {
        val a = org.json.JSONArray(epgSourcesJson.value)
        List(a.length()) { a.getJSONObject(it).let { o -> EpgSource(o.getString("id"), o.optString("name"), o.optString("url")) } }
    } catch (_: Exception) {
        emptyList()
    }

    fun setEpgSources(c: Context, list: List<EpgSource>) {
        val a = org.json.JSONArray()
        list.forEach { a.put(org.json.JSONObject().put("id", it.id).put("name", it.name).put("url", it.url)) }
        epgSourcesJson.value = a.toString()
        save(c)
    }

    fun load(p: SharedPreferences) {
        bools.forEach { (k, v) -> v.first.value = p.getBoolean(k, v.second) }
        ints.forEach { (k, v) -> v.first.value = p.getInt(k, v.second) }
        texts.forEach { (k, v) -> v.first.value = p.getString(k, v.second) ?: v.second }
    }

    fun save(c: Context) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            bools.forEach { (k, v) -> putBoolean(k, v.first.value) }
            ints.forEach { (k, v) -> putInt(k, v.first.value) }
            texts.forEach { (k, v) -> putString(k, v.first.value) }
        }
    }

    /** Reads one saved switch without loading the screen (boot / wake receivers). */
    fun savedBool(c: Context, s: MutableState<Boolean>): Boolean {
        val key = bools.entries.firstOrNull { it.value.first === s }?.key ?: return false
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(key, false)
    }

    const val PREFS = "player_prefs"

    /** "udp://@239.1.1.1:1234" through a udpxy-style proxy: "http://proxy/udp/239.1.1.1:1234". */
    fun proxied(url: String): String {
        val proxy = udpProxy.value.trim().removePrefix("http://").trimEnd('/')
        if (proxy.isEmpty()) return url
        val scheme = url.substringBefore("://", "").lowercase()
        if (scheme != "udp" && scheme != "rtp") return url
        val target = url.substringAfter("://").removePrefix("@")
        return "http://$proxy/$scheme/$target"
    }
}

// ── Rows in TiviMate's style: the title, and the value or a note under it ─────────────────────

/** A switch like TiviMate's: a track with a round knob that slides to the right when on. */
@Composable
private fun Switch(on: Boolean, focused: Boolean) {
    val knob by animateFloatAsState(if (on) 1f else 0f, tween(160), label = "switchKnob")
    val track by animateColorAsState(
        if (on) TvTheme.accent.copy(alpha = 0.45f) else (if (focused) Color(0x33000000) else Color(0x33FFFFFF)),
        tween(160), label = "switchTrack"
    )
    val dot by animateColorAsState(if (on) TvTheme.accent else Color(0xFFBDBDBD), tween(160), label = "switchDot")
    Canvas(Modifier.size(width = 52.dp, height = 30.dp)) {
        val h = size.height
        val trackH = h * 0.5f
        drawRoundRect(
            track, topLeft = Offset(h * 0.25f, (h - trackH) / 2f),
            size = Size(size.width - h * 0.5f, trackH), cornerRadius = CornerRadius(trackH / 2f)
        )
        val r = h * 0.42f
        val x = r + (size.width - 2 * r) * knob
        drawCircle(dot, radius = r, center = Offset(x, h / 2f))
    }
}

/** Title (and a grey note under it) with a switch on the right. OK flips it. */
@Composable
internal fun MainActivity.TmToggle(
    title: String,
    checked: Boolean,
    note: String? = null,
    focusRequester: FocusRequester? = null,
    onChange: (Boolean) -> Unit
) {
    FocusBox(
        modifier = Modifier.fillMaxWidth().heightIn(min = 66.dp).padding(vertical = 2.dp),
        plain = true,
        focusRequester = focusRequester,
        onClick = { onChange(!checked) }
    ) { focused ->
        SettingsRowFrame(focused) {
            Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(title, fontSize = 18.sp, color = rowText(focused))
                if (note != null) Text(note, fontSize = 14.sp, color = rowSubText(focused))
            }
            Spacer(Modifier.width(16.dp))
            Switch(checked, focused)
        }
    }
}

/** Title with its value (or a note) under it. OK runs [onClick]. */
@Composable
internal fun MainActivity.TmRow(
    title: String,
    value: String? = null,
    focusRequester: FocusRequester? = null,
    onClick: () -> Unit
) {
    FocusBox(
        modifier = Modifier.fillMaxWidth().heightIn(min = 66.dp).padding(vertical = 2.dp),
        plain = true,
        focusRequester = focusRequester,
        onClick = onClick
    ) { focused ->
        SettingsRowFrame(focused) {
            Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(title, fontSize = 18.sp, color = rowText(focused), maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (value != null) Text(value, fontSize = 14.sp, color = rowSubText(focused), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** A value from a short list, shown under the title. OK / RIGHT picks the next one, LEFT the previous. */
@Composable
internal fun MainActivity.TmChoice(
    title: String,
    options: List<String>,
    index: Int,
    focusRequester: FocusRequester? = null,
    onChange: (Int) -> Unit
) {
    val n = options.size
    val i = index.coerceIn(0, n - 1)
    FocusBox(
        modifier = Modifier.fillMaxWidth().heightIn(min = 66.dp).padding(vertical = 2.dp),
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
            Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(title, fontSize = 18.sp, color = rowText(focused), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(options[i], fontSize = 14.sp, color = rowSubText(focused), maxLines = 1)
            }
            Text("‹ ›", fontSize = 15.sp, color = rowSubText(focused))
        }
    }
}

/** A text value ("Not set" when empty). OK opens the keyboard box. */
@Composable
internal fun MainActivity.TmTextRow(
    title: String,
    value: String,
    isLink: Boolean = false,
    secret: Boolean = false,
    focusRequester: FocusRequester? = null,
    onChange: (String) -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    TmRow(title, if (value.isEmpty()) "Not set" else if (secret) "••••••••" else value, focusRequester) { editing = true }
    if (editing) {
        TextDialog(
            label = title,
            initial = value,
            isLink = isLink,
            onDone = { onChange(it.trim()); editing = false },
            onCancel = { editing = false }
        )
    }
}

// ── General ───────────────────────────────────────────────────────────────────────────────────

@Composable
internal fun MainActivity.GeneralSettingsPage(first: FocusRequester, modifier: Modifier) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            TmToggle("Auto start app on boot", Tm.bootStart.value, focusRequester = first) {
                Tm.bootStart.value = it; Tm.save(this@GeneralSettingsPage)
            }
        }
        item {
            TmToggle("Auto start app on wake up from sleep mode", Tm.wakeStart.value, "May not work on all devices") {
                Tm.wakeStart.value = it; Tm.save(this@GeneralSettingsPage); updateKeepAlive()
            }
        }
        // Starting by itself needs "Display over other apps" on recent Android versions
        if ((Tm.bootStart.value || Tm.wakeStart.value) && !Settings.canDrawOverlays(this@GeneralSettingsPage)) {
            item {
                TmRow("Allow starting by itself", "Needs \"Display over other apps\". Press OK to open the setting.") {
                    try {
                        startActivity(
                            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:$packageName"))
                        )
                    } catch (_: Exception) {
                        toast("This device has no such setting")
                    }
                }
            }
        }
        item {
            TmToggle("Turn on last channel on app start", startMode == 1) {
                startMode = if (it) 1 else 0; putInt("ui_start", startMode)
            }
        }
        item {
            TmToggle("Confirm exit by second press Back", Tm.confirmExit.value) {
                Tm.confirmExit.value = it; Tm.save(this@GeneralSettingsPage)
            }
        }
        item {
            TmTextRow("User-Agent", Tm.userAgent.value) {
                Tm.userAgent.value = it; Tm.save(this@GeneralSettingsPage)
            }
        }
        item {
            TmTextRow("UDP proxy (address:port)", Tm.udpProxy.value, isLink = true) {
                Tm.udpProxy.value = it; Tm.save(this@GeneralSettingsPage)
            }
        }
        item {
            TmRow("Manage groups and channels", "Reorder, hide and show categories and channels") {
                settingsPage = SettingsPage.ManageGroups
            }
        }
        item {
            TmToggle(
                "Keep the app running", keepAlive,
                "Stops the Shield from closing the app while another app is in front"
            ) {
                keepAlive = it; putBool("ui_keep_alive", keepAlive); updateKeepAlive()
            }
        }
    }
}
