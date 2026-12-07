package com.tvmate.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

// The pages of one playlist, laid out as TiviMate's: Settings > Playlists > (a playlist).
// Every change is saved at once; [MainActivity.updateSource] reloads only what it needs.

internal fun contentTypeName(t: ContentType): String = when (t) {
    ContentType.LIVE -> "TV"
    ContentType.MOVIE -> "Movies"
    ContentType.SERIES -> "Shows"
}

private val CATCHUP_TYPES = listOf("None", "Auto", "Xtream Codes", "Flussonic")
private val LOGO_PRIORITIES = listOf("Default", "Prefer logos from playlist", "Prefer logos from EPG")

/** "http://" in front of a link typed without it. */
private fun tidyLink(s: String): String = s.trim().let { if (it.isNotEmpty() && !it.contains("://")) "http://$it" else it }

private fun hostName(url: String): String =
    url.substringAfter("://").substringBefore('/').substringBefore('?').substringAfterLast('@')

/** "0:00:00" from seconds, with a minus sign for a negative offset. */
private fun fmtOffset(sec: Int): String {
    val a = kotlin.math.abs(sec)
    return (if (sec < 0) "-" else "") + "%d:%02d:%02d".format(a / 3600, a / 60 % 60, a % 60)
}

/** Seconds from "h:min:sec", "h:min" or "h" (a leading minus is allowed). Null when it cannot be read. */
private fun parseOffset(s: String): Int? {
    val t = s.trim()
    val neg = t.startsWith("-")
    val parts = t.removePrefix("-").split(':').map { it.trim().toIntOrNull() ?: return null }
    if (parts.isEmpty() || parts.size > 3) return null
    val sec = parts[0] * 3600 + parts.getOrElse(1) { 0 } * 60 + parts.getOrElse(2) { 0 }
    return if (neg) -sec else sec
}

@Composable
internal fun MainActivity.PlaylistPage(id: String, first: FocusRequester, modifier: Modifier) {
    val def = sources.firstOrNull { it.id == id } ?: return
    var confirmDelete by remember { mutableStateOf(false) }
    val enabled = def.id in enabledIds()
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            TmToggle("Enable playlist", enabled, focusRequester = first) { togglePlaylist(def) }
        }
        item {
            TmTextRow("Playlist name", def.name) { v -> if (v.isNotEmpty()) updateSource(def.copy(name = v)) }
        }
        item {
            val label = when (def.type) {
                SourceType.M3U -> "Playlist URL"
                SourceType.XTREAM -> "Server address"
                SourceType.STALKER -> "Portal address"
            }
            TmTextRow(label, def.url, isLink = true) { v -> if (v.isNotEmpty()) updateSource(def.copy(url = tidyLink(v))) }
        }
        if (def.type == SourceType.XTREAM) {
            item { TmTextRow("Username", def.username, isLink = true) { v -> if (v.isNotEmpty()) updateSource(def.copy(username = v)) } }
            item { TmTextRow("Password", def.password, isLink = true, secret = true) { v -> if (v.isNotEmpty()) updateSource(def.copy(password = v)) } }
        }
        if (def.type == SourceType.STALKER) {
            item {
                TmTextRow("MAC address", def.mac, isLink = true) { v ->
                    val digits = v.filter { it.isLetterOrDigit() }.uppercase()
                    if (digits.length == 12 && digits.all { it in "0123456789ABCDEF" }) updateSource(def.copy(mac = digits.chunked(2).joinToString(":")))
                    else toast("A MAC address has 12 characters, 0-9 and A-F")
                }
            }
        }
        item {
            val n = def.epgIds.size
            TmRow("EPG sources", if (n == 0) "No sources" else if (n == 1) "1 source" else "$n sources") {
                settingsPage = SettingsPage.PlaylistEpg(id)
            }
        }
        item {
            TmChoice("Logos priority", LOGO_PRIORITIES, def.logoPriority) { updateSource(def.copy(logoPriority = it)) }
        }
        item {
            TmRow("Catch-up", CATCHUP_TYPES[def.catchupType.coerceIn(0, 3)]) { settingsPage = SettingsPage.Catchup(id) }
        }
        item {
            TmTextRow("User-Agent", def.userAgent) { updateSource(def.copy(userAgent = it)) }
        }
        item {
            TmTextRow("HTTP headers", def.headers) { updateSource(def.copy(headers = it)) }
        }
        item {
            TmRow("Manage groups") { settingsPage = SettingsPage.PlaylistGroups(id) }
        }
        item { SectionLabel("Update options") }
        item {
            TmChoice(
                "Update interval, hours",
                SourceDef.REFRESH_HOURS.map { if (it == 0) "Never" else it.toString() },
                def.refreshIdx
            ) { updateSource(def.copy(refreshIdx = it)) }
        }
        item {
            TmToggle("Update on app start", def.updateOnStart) { updateSource(def.copy(updateOnStart = it)) }
        }
        item {
            TmRow("Update playlist") {
                if (!enabled) toast("Turn on \"Enable playlist\" first")
                else {
                    loadChannels(force = true, silent = rawCategories.isNotEmpty())
                    toast("Updating ${def.name}…")
                }
            }
        }
        item {
            TmRow("Delete playlist", if (confirmDelete) "Press OK again to delete it" else null) {
                if (confirmDelete) deleteSource(def) else confirmDelete = true
            }
        }
    }
}

/** EPG sources of one playlist: what is assigned (in priority order) and what could be. */
@Composable
internal fun MainActivity.PlaylistEpgPage(id: String, first: FocusRequester, modifier: Modifier) {
    val def = sources.firstOrNull { it.id == id } ?: return
    // read the state so the page follows changes made on the sources page
    val extra = remember(Tm.epgSourcesJson.value) { Tm.epgSources() }
    fun nameOf(epgId: String) = if (epgId == SourceDef.DEFAULT_EPG) "Default" else extra.firstOrNull { it.id == epgId }?.name ?: "?"
    fun noteOf(epgId: String) =
        if (epgId == SourceDef.DEFAULT_EPG) def.epgUrl.ifEmpty { "The guide named in the playlist" }
        else extra.firstOrNull { it.id == epgId }?.url ?: ""
    val assigned = def.epgIds.filter { it == SourceDef.DEFAULT_EPG || extra.any { e -> e.id == it } }
    val unassigned = (listOf(SourceDef.DEFAULT_EPG) + extra.map { it.id }).filter { it !in assigned }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item { TmRow("Manage sources", focusRequester = first) { settingsPage = SettingsPage.EpgSources(id) } }
        item { TmRow("Change sources priority") { settingsPage = SettingsPage.EpgPriority(id) } }
        item { SectionLabel("Assigned sources") }
        if (assigned.isEmpty()) item { Hint("-") }
        assigned.forEach { e ->
            item(key = "a$e") { TmRow(nameOf(e), noteOf(e)) { updateSource(def.copy(epgIds = assigned - e)) } }
        }
        item { SectionLabel("Unassigned sources") }
        if (unassigned.isEmpty()) item { Hint("-") }
        unassigned.forEach { e ->
            item(key = "u$e") { TmRow(nameOf(e), noteOf(e)) { updateSource(def.copy(epgIds = assigned + e)) } }
        }
        item { Hint("OK moves a source between the lists. Where two sources have the same channel, the one higher up is used.") }
    }
}

/** The assigned guide sources of a playlist, moved up and down. */
@Composable
internal fun MainActivity.EpgPriorityPage(id: String, first: FocusRequester, modifier: Modifier) {
    val def = sources.firstOrNull { it.id == id } ?: return
    val extra = remember(Tm.epgSourcesJson.value) { Tm.epgSources() }
    val list = def.epgIds
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (list.size < 2) item { Hint("Assign two or more sources to change their order.") }
        itemsIndexed(list, key = { _, e -> e }) { i, e ->
            val name = if (e == SourceDef.DEFAULT_EPG) "Default" else extra.firstOrNull { it.id == e }?.name ?: "?"
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${i + 1}.  $name", fontSize = 20.sp, color = TvTheme.textPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 22.dp)
                )
                listOf(-1 to "▲", 1 to "▼").forEachIndexed { b, (delta, label) ->
                    val can = if (delta < 0) i > 0 else i < list.lastIndex
                    FocusBox(
                        modifier = Modifier.width(64.dp).height(62.dp).padding(2.dp),
                        plain = true,
                        focusRequester = if (i == 0 && b == 1 || list.size == 1 && b == 0) first else null,
                        onClick = {
                            if (can) {
                                val m = list.toMutableList()
                                m.add(i + delta, m.removeAt(i))
                                updateSource(def.copy(epgIds = m))
                            }
                        }
                    ) { focused ->
                        SettingsRowFrame(focused) {
                            Text(
                                label, fontSize = 18.sp,
                                color = if (can) rowText(focused) else rowSubText(focused).copy(alpha = 0.4f),
                                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MainActivity.CatchupPage(id: String, first: FocusRequester, modifier: Modifier) {
    val def = sources.firstOrNull { it.id == id } ?: return
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            TmChoice("Type", CATCHUP_TYPES, def.catchupType, first) { updateSource(def.copy(catchupType = it)) }
        }
        item {
            val days = (1..30).toList()
            TmChoice("Duration, days", days.map { it.toString() }, days.indexOf(def.catchupDays).coerceAtLeast(0)) {
                updateSource(def.copy(catchupDays = days[it]))
            }
        }
        item {
            TmTextRow("Start time offset, h:min:sec", fmtOffset(def.catchupOffsetSec)) { v ->
                val sec = parseOffset(v)
                if (sec == null) toast("Write it as h:min:sec, for example 0:30:00 or -1:00:00")
                else updateSource(def.copy(catchupOffsetSec = sec))
            }
        }
        item { Hint("Auto finds the archive from the playlist (catchup tags) or the Xtream Codes account. Catch-up playback itself comes in a later update.") }
    }
}

@Composable
internal fun MainActivity.PlaylistGroupsPage(id: String, first: FocusRequester, modifier: Modifier) {
    val enabled = id in enabledIds()
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ContentType.entries.forEachIndexed { i, t ->
            item {
                val n = playlistGroups(id, t).size
                TmRow(contentTypeName(t), if (enabled) "$n groups" else null, if (i == 0) first else null) {
                    settingsPage = SettingsPage.PlaylistGroupsType(id, t)
                }
            }
        }
        if (!enabled) item { Hint("Turn on \"Enable playlist\" to load its groups.") }
    }
}

@Composable
internal fun MainActivity.PlaylistGroupsTypePage(id: String, type: ContentType, first: FocusRequester, modifier: Modifier) {
    val def = sources.firstOrNull { it.id == id } ?: return
    val groups = playlistGroups(id, type)
    val names = groups.map { it.name }
    val ordered = categoryOrder.filter { it in names }
    val byName = names.isNotEmpty() && ordered.size == names.size && ordered == names.sortedBy { it.lowercase() }
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item {
            TmChoice("Groups sorting", listOf("By order in playlist", "By name"), if (byName) 1 else 0, first) {
                val rest = categoryOrder.filter { n -> n !in names }
                categoryOrder = if (it == 1) rest + names.sortedBy { n -> n.lowercase() } else rest
                saveOrders()
            }
        }
        item {
            TmRow("Reorder groups") {
                if (names.isEmpty()) toast("No groups")
                else {
                    selectedType = type
                    categoriesReturn = SettingsPage.PlaylistGroupsType(id, type)
                    settingsPage = SettingsPage.Categories
                }
            }
        }
        item { TmRow("Show all groups") { setGroupsHidden(names, false) } }
        item { TmRow("Hide all groups") { setGroupsHidden(names, true) } }
        item {
            TmToggle("Show newly added groups", def.showNewGroups) { updateSource(def.copy(showNewGroups = it)) }
        }
        item { SectionLabel("Groups") }
        if (groups.isEmpty()) item { Hint("-") }
        groups.forEach { cat ->
            item(key = cat.name) {
                TmToggle(cat.title ?: cat.name, cat.name !in hiddenCategories, "${cat.channels.size}") {
                    setGroupsHidden(listOf(cat.name), !it)
                }
            }
        }
    }
}

/** Settings > EPG > EPG sources: the extra guide links. Opened from a playlist, a new one is assigned to it. */
@Composable
internal fun MainActivity.EpgSourcesPage(first: FocusRequester, modifier: Modifier) {
    val list = remember(Tm.epgSourcesJson.value) { Tm.epgSources() }
    val fromPlaylist = (settingsPage as? SettingsPage.EpgSources)?.fromPlaylist
    var adding by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf<String?>(null) }

    fun reloadGuide() {
        epg = null
        loadEpg(force = true)
    }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        item { TmRow("Add source", focusRequester = first) { adding = true } }
        item { Hint("EPG sources should be assigned in the playlist settings") }
        list.forEach { e ->
            item(key = e.id) {
                TmRow(e.name, e.url) { open = if (open == e.id) null else e.id; confirmDelete = null }
            }
            if (open == e.id) {
                item(key = e.id + "n") {
                    TmTextRow("   Source name", e.name) { v ->
                        if (v.isNotEmpty()) Tm.setEpgSources(this@EpgSourcesPage, list.map { if (it.id == e.id) it.copy(name = v) else it })
                    }
                }
                item(key = e.id + "u") {
                    TmTextRow("   Source URL", e.url, isLink = true) { v ->
                        if (v.isNotEmpty()) {
                            Tm.setEpgSources(this@EpgSourcesPage, list.map { if (it.id == e.id) it.copy(url = tidyLink(v)) else it })
                            reloadGuide()
                        }
                    }
                }
                item(key = e.id + "d") {
                    TmRow("   Delete source", if (confirmDelete == e.id) "Press OK again to delete it" else null) {
                        if (confirmDelete != e.id) confirmDelete = e.id
                        else {
                            Tm.setEpgSources(this@EpgSourcesPage, list.filter { it.id != e.id })
                            sources.filter { e.id in it.epgIds }.forEach { d -> updateSource(d.copy(epgIds = d.epgIds - e.id)) }
                            open = null
                        }
                    }
                }
            }
        }
    }
    if (adding) {
        TextDialog(
            label = "EPG source URL (XMLTV, .xml or .xml.gz)",
            initial = "",
            isLink = true,
            onDone = { v ->
                adding = false
                val url = tidyLink(v)
                if (url.isNotEmpty()) {
                    val e = Tm.EpgSource(UUID.randomUUID().toString(), hostName(url), url)
                    Tm.setEpgSources(this, list + e)
                    fromPlaylist?.let { pid -> sources.firstOrNull { it.id == pid } }?.let { d ->
                        updateSource(d.copy(epgIds = d.epgIds + e.id))
                    }
                }
            },
            onCancel = { adding = false }
        )
    }
}
