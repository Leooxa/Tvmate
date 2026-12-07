package com.tvmate.app

import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

// What's new: release notes data, the "show once after an update" rule, and the UI.
// To ship a new version: add a ReleaseNotes entry at the TOP of RELEASES (versionName must match).

/** One release. Add a new entry at the TOP of [RELEASES] for every version you ship. */
internal data class ReleaseNotes(
    val version: String,
    val highlights: List<String>,
    val groups: List<Pair<String, List<String>>>
)

internal val RELEASES = emptyList<ReleaseNotes>()

/**
 * Returns the release to announce, or null. Call once at startup.
 * Shows only after an update (not on a fresh install) and only once per versionCode.
 */
internal fun whatsNewToShow(prefs: SharedPreferences, versionName: String, versionCode: Long): ReleaseNotes? {
    val seen = prefs.getLong("whats_new_seen", 0L)
    if (seen >= versionCode) return null
    val isUpdate = prefs.all.keys.any { it != "whats_new_seen" && it != "defaults_v4" }
    prefs.edit().putLong("whats_new_seen", versionCode).apply()
    return if (isUpdate) RELEASES.firstOrNull { it.version == versionName } else null
}

@Composable
internal fun MainActivity.WhatsNewDialog(r: ReleaseNotes, onClose: () -> Unit, onSeeAll: () -> Unit) {
    val firstButton = remember { FocusRequester() }
    LaunchedEffect(Unit) { firstButton.safeRequest() }
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) { ZoomedOut {
        Box(
            modifier = Modifier.fillMaxSize().background(TvTheme.scrim),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .widthIn(max = 520.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(TvTheme.bgSecondary)
                    .border(1.dp, TvTheme.divider, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "What's new", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                    color = TvTheme.textPrimary, textAlign = TextAlign.Center
                )
                Text(
                    "Version ${r.version}", fontSize = 13.sp, color = TvTheme.textMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    r.highlights.forEach { h ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text("•", fontSize = 15.sp, color = TvTheme.accent)
                            Spacer(Modifier.width(10.dp))
                            Text(h, fontSize = 15.sp, color = TvTheme.textPrimary, lineHeight = 21.sp)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FocusBox(
                        modifier = Modifier.height(48.dp).widthIn(min = 120.dp),
                        contentAlignment = Alignment.Center,
                        idleColor = TvTheme.bgRow,
                        focusRequester = firstButton,
                        onClick = onClose
                    ) {
                        Text("Close", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TvTheme.textPrimary)
                    }
                    FocusBox(
                        modifier = Modifier.height(48.dp).widthIn(min = 120.dp),
                        contentAlignment = Alignment.Center,
                        idleColor = TvTheme.bgRow,
                        onClick = onSeeAll
                    ) {
                        Text("See all changes", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TvTheme.textPrimary)
                    }
                }
            }
        }
    } }
}

@Composable
internal fun MainActivity.WhatsNewPage(first: FocusRequester, modifier: Modifier) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        RELEASES.forEachIndexed { ri, r ->
            item { SectionLabel("VERSION ${r.version}" + if (r.version == appVersionName()) "  (CURRENT)" else "") }
            var firstInRelease = true
            r.groups.forEach { (title, lines) ->
                item { Hint(title) }
                lines.forEach { line ->
                    val req = if (ri == 0 && firstInRelease) first else null
                    firstInRelease = false
                    // Plain text. It takes focus invisibly so the remote can still scroll the page.
                    item {
                        var mod = Modifier.fillMaxWidth()
                        if (req != null) mod = mod.focusRequester(req).trackFocusReady(req)
                        Row(
                            modifier = mod.focusable().padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("•", fontSize = 14.sp, color = TvTheme.textMuted)
                            Spacer(Modifier.width(10.dp))
                            Text(line, fontSize = 14.sp, color = TvTheme.textPrimary, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}