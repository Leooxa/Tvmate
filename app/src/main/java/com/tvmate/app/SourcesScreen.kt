package com.tvmate.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * The playlists. OK turns one on or off: every enabled playlist shows in the category list under
 * its own header. RIGHT on a playlist goes to its Edit button.
 */
@Composable
internal fun MainActivity.SourcesPage(
    sources: List<SourceDef>,
    enabledIds: Set<String>,
    stats: Map<String, IntArray>,
    sortMode: Int,
    first: FocusRequester,
    modifier: Modifier,
    onToggle: (SourceDef) -> Unit,
    onEdit: (SourceDef) -> Unit,
    onAdd: () -> Unit,
    onUpdateNow: () -> Unit,
    onSortChange: (Int) -> Unit,
    onReorder: () -> Unit
) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        itemsIndexed(sources, key = { _, d -> d.id }) { i, def ->
            // As in TiviMate: OK opens the playlist's own page (Enable playlist is the first line there)
            FocusBox(
                modifier = Modifier.fillMaxWidth().height(84.dp).padding(vertical = 2.dp),
                plain = true,
                focusRequester = if (i == 0) first else null,
                onClick = { onEdit(def) }
            ) { focused ->
                SettingsRowFrame(focused) {
                    CheckMark(def.id in enabledIds, focused)
                    Spacer(Modifier.width(22.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            def.name, fontSize = 20.sp, color = rowText(focused),
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            if (def.id in enabledIds) statsText(stats[def.id]) else "Disabled",
                            fontSize = 15.sp, color = rowSubText(focused),
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        item {
            PlainRow(stringResource(R.string.playlist_add), null, if (sources.isEmpty()) first else null, onAdd)
        }
        if (sources.isNotEmpty()) {
            item { PlainRow(stringResource(R.string.playlist_update_all), null, null, onUpdateNow) }
            item {
                val names = listOf(stringResource(R.string.playlist_sort_name), stringResource(R.string.playlist_sort_manual))
                PlainRow(stringResource(R.string.playlist_sorting), names[sortMode.coerceIn(0, 1)], null) {
                    onSortChange((sortMode + 1) % 2)
                }
            }
            if (sources.size > 1) {
                item { PlainRow(stringResource(R.string.playlist_reorder), null, null, onReorder) }
            }
        }
    }
}

/** "Channels: 3512, movies: 2" from the counts saved at the last load. */
@Composable
private fun statsText(v: IntArray?): String {
    if (v == null) return stringResource(R.string.playlist_not_loaded)
    val parts = mutableListOf(stringResource(R.string.playlist_channels, v[0]))
    if (v[1] > 0) parts.add(stringResource(R.string.playlist_movies, v[1]))
    if (v[2] > 0) parts.add(stringResource(R.string.playlist_series, v[2]))
    return parts.joinToString(", ")
}

/** A blue round check when [on], an empty ring when off. */
@Composable
private fun CheckMark(on: Boolean, focused: Boolean) {
    val blue = Color(0xFF2196F3)
    val ring = if (focused) Color(0xFF575C64) else TvTheme.textMuted
    Canvas(Modifier.size(34.dp)) {
        val w = size.width
        if (on) {
            drawCircle(blue, radius = w / 2f)
            val path = Path().apply {
                moveTo(w * 0.27f, w * 0.52f)
                lineTo(w * 0.43f, w * 0.67f)
                lineTo(w * 0.73f, w * 0.36f)
            }
            drawPath(path, Color.White, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        } else {
            drawCircle(ring, radius = w / 2f - w * 0.04f, style = Stroke(width = w * 0.08f))
        }
    }
}

/** A settings line with a title and an optional value under it, as on the Playlists page. */
@Composable
private fun MainActivity.PlainRow(title: String, value: String?, focusRequester: FocusRequester?, onClick: () -> Unit) {
    FocusBox(
        modifier = Modifier.fillMaxWidth().height(if (value != null) 78.dp else 66.dp).padding(vertical = 2.dp),
        plain = true,
        focusRequester = focusRequester,
        onClick = onClick
    ) { focused ->
        SettingsRowFrame(focused) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 20.sp, color = rowText(focused), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (value != null) {
                    Text(value, fontSize = 15.sp, color = rowSubText(focused), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Manual order of the playlists: UP / DOWN buttons move the playlist one place. */
@Composable
internal fun MainActivity.ReorderPlaylistsPage(
    sources: List<SourceDef>,
    first: FocusRequester,
    modifier: Modifier,
    onMove: (SourceDef, Int) -> Unit
) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        itemsIndexed(sources, key = { _, d -> d.id }) { i, def ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    def.name, fontSize = 20.sp, color = TvTheme.textPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 22.dp)
                )
                listOf(-1 to "▲", 1 to "▼").forEachIndexed { b, (delta, label) ->
                    val enabled = if (delta < 0) i > 0 else i < sources.lastIndex
                    FocusBox(
                        modifier = Modifier.width(64.dp).height(62.dp).padding(2.dp),
                        plain = true,
                        focusRequester = if (i == 0 && b == 1) first else null,
                        onClick = { if (enabled) onMove(def, delta) }
                    ) { focused ->
                        SettingsRowFrame(focused) {
                            Text(
                                label, fontSize = 18.sp,
                                color = if (enabled) rowText(focused) else rowSubText(focused).copy(alpha = 0.4f),
                                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Add or edit one source. [original] is null for a new one. */
@Composable
internal fun MainActivity.EditSourcePage(
    original: SourceDef?,
    /** A new source of this type (picked on the playlist type screen): the type row is not shown. */
    initialType: SourceType? = null,
    first: FocusRequester,
    modifier: Modifier,
    onTest: suspend (SourceDef) -> String,
    onSave: (SourceDef) -> Unit,
    onDelete: (SourceDef) -> Unit
) {
    var draft by remember(original?.id, initialType) {
        mutableStateOf(original ?: SourceDef(type = initialType ?: SourceType.M3U))
    }
    var message by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val needLink = stringResource(R.string.source_need_link)
    val needLogin = stringResource(R.string.source_need_login)
    val needMac = stringResource(R.string.source_need_mac)
    val testingText = stringResource(R.string.source_testing)

    fun fail(text: String): SourceDef? {
        message = text
        failed = true
        return null
    }

    /** The draft with a tidy link and a name, or null (with a message) when something is missing. */
    fun checked(): SourceDef? {
        var url = draft.url.trim()
        if (url.isEmpty()) return fail(needLink)
        if (!url.contains("://")) url = "http://$url"
        var epgUrl = draft.epgUrl.trim()
        if (epgUrl.isNotEmpty() && !epgUrl.contains("://")) epgUrl = "http://$epgUrl"
        if (draft.type == SourceType.XTREAM && (draft.username.isBlank() || draft.password.isBlank())) {
            return fail(needLogin)
        }
        var mac = draft.mac.trim()
        if (draft.type == SourceType.STALKER) {
            val digits = mac.filter { it.isLetterOrDigit() }.uppercase()
            if (digits.length != 12 || digits.any { it !in "0123456789ABCDEF" }) return fail(needMac)
            mac = digits.chunked(2).joinToString(":")
        }
        return draft.copy(
            url = url,
            username = draft.username.trim(),
            password = draft.password.trim(),
            mac = mac,
            epgUrl = epgUrl,
            name = draft.name.trim().ifEmpty { hostOf(url) },
            userAgent = draft.userAgent.trim(),
            headers = draft.headers.trim()
        )
    }

    // Back saves a complete form (a new source, or changes to this one) instead of losing it
    DisposableEffect(original?.id, initialType) {
        sourceDraftOnBack = {
            val hasInput = draft.url.isNotBlank()
            if (!hasInput) null else checked()?.takeIf { original == null || it != original }
        }
        onDispose { sourceDraftOnBack = null }
    }

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // The type is chosen once, when the source is added
        if (original == null && initialType == null) {
            item {
                CycleRow(
                    stringResource(R.string.field_type),
                    SourceType.entries.map { typeName(it) },
                    draft.type.ordinal,
                    focusRequester = first
                ) { draft = draft.copy(type = SourceType.entries[it]); message = null }
            }
        }
        item {
            FieldRow(
                stringResource(R.string.field_name), draft.name, stringResource(R.string.optional),
                if (original != null || initialType != null) first else null
            ) {
                draft = draft.copy(name = it)
            }
        }
        item {
            val label = when (draft.type) {
                SourceType.M3U -> stringResource(R.string.field_m3u_url)
                SourceType.XTREAM -> stringResource(R.string.field_server_url)
                SourceType.STALKER -> stringResource(R.string.field_portal_url)
            }
            val example = when (draft.type) {
                SourceType.M3U -> "http://…"
                SourceType.XTREAM -> "http://server:port"
                SourceType.STALKER -> "http://server/c/"
            }
            FieldRow(label, draft.url, example, isLink = true) {
                draft = draft.copy(url = it); message = null
            }
        }
        if (draft.type == SourceType.XTREAM) {
            item {
                FieldRow(stringResource(R.string.field_username), draft.username, "", isLink = true) {
                    draft = draft.copy(username = it); message = null
                }
            }
            item {
                FieldRow(stringResource(R.string.field_password), draft.password, "", isLink = true, secret = true) {
                    draft = draft.copy(password = it); message = null
                }
            }
        }
        if (draft.type == SourceType.STALKER) {
            item {
                FieldRow(stringResource(R.string.field_mac), draft.mac, "00:1A:79:XX:XX:XX", isLink = true) {
                    draft = draft.copy(mac = it); message = null
                }
            }
        }
        item {
            FieldRow(stringResource(R.string.field_epg_url), draft.epgUrl, epgHint(draft.type), isLink = true) {
                draft = draft.copy(epgUrl = it)
            }
        }
        item {
            FieldRow(stringResource(R.string.field_user_agent), draft.userAgent, stringResource(R.string.optional)) {
                draft = draft.copy(userAgent = it)
            }
        }
        item {
            FieldRow(stringResource(R.string.field_headers), draft.headers, stringResource(R.string.field_headers_hint)) {
                draft = draft.copy(headers = it)
            }
        }
        item {
            CycleRow(
                stringResource(R.string.field_refresh),
                listOf("Never", "Every 2 hours", "Every 4 hours", "Every 8 hours", "Every 16 hours", "Every 24 hours"),
                draft.refreshIdx
            ) { draft = draft.copy(refreshIdx = it) }
        }
        message?.let { m ->
            item {
                Text(
                    m, fontSize = 13.sp,
                    color = if (failed) TvTheme.live else TvTheme.textPrimary,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
        }
        item {
            NavRow(stringResource(R.string.source_save), stringResource(R.string.source_save_hint)) {
                checked()?.let(onSave)
            }
        }
        item {
            NavRow(stringResource(R.string.source_test), stringResource(R.string.source_test_hint)) {
                val def = checked()
                if (def != null && !testing) {
                    testing = true
                    failed = false
                    message = testingText
                    scope.launch {
                        try {
                            message = onTest(def)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            failed = true
                            message = describeError(e)
                        } finally {
                            testing = false
                        }
                    }
                }
            }
        }
        if (original != null) {
            item {
                NavRow(
                    if (confirmDelete) stringResource(R.string.source_delete_confirm)
                    else stringResource(R.string.source_delete),
                    stringResource(R.string.source_delete_hint)
                ) {
                    if (confirmDelete) onDelete(original) else confirmDelete = true
                }
            }
        }
    }
}

/** A text setting. OK opens a box with the keyboard, so the remote never gets stuck in a text field. */
@Composable
private fun MainActivity.FieldRow(
    label: String,
    value: String,
    placeholder: String,
    focusRequester: FocusRequester? = null,
    isLink: Boolean = false,
    secret: Boolean = false,
    onChange: (String) -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    FocusBox(
        modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp),
        idleColor = TvTheme.bgRow,
        focusRequester = focusRequester,
        onClick = { editing = true }
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(label, fontSize = 12.sp, color = TvTheme.textSecondary)
            Text(
                if (value.isEmpty()) placeholder else if (secret) "••••••••" else value,
                fontSize = 15.sp,
                color = if (value.isEmpty()) TvTheme.textMuted else TvTheme.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    if (editing) {
        TextDialog(
            label = label,
            initial = value,
            isLink = isLink,
            onDone = { onChange(it); editing = false },
            onCancel = { editing = false }
        )
    }
}

@Composable
internal fun MainActivity.TextDialog(
    label: String,
    initial: String,
    isLink: Boolean,
    onDone: (String) -> Unit,
    onCancel: () -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    val fieldFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { fieldFocus.safeRequest() }

    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) { ZoomedOut {
        Box(
            modifier = Modifier.fillMaxSize().background(TvTheme.scrim),
            contentAlignment = Alignment.TopCenter     // the keyboard covers the lower half
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 48.dp)
                    .fillMaxWidth(0.8f)
                    .widthIn(max = 640.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(TvTheme.bgSecondary)
                    .border(1.dp, TvTheme.divider, RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TvTheme.textPrimary)
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(TvTheme.bgRow)
                        .border(1.dp, TvTheme.accent, RoundedCornerShape(10.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TvTheme.textPrimary, fontSize = 16.sp),
                        cursorBrush = SolidColor(TvTheme.accent),
                        keyboardOptions = KeyboardOptions(
                            autoCorrectEnabled = false,
                            keyboardType = if (isLink) KeyboardType.Uri else KeyboardType.Text,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { onDone(text) }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(fieldFocus)
                            .trackFocusReady(fieldFocus)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FocusBox(
                        modifier = Modifier.width(140.dp).height(44.dp),
                        contentAlignment = Alignment.Center,
                        idleColor = TvTheme.bgRow,
                        onClick = { onDone(text) }
                    ) {
                        Text(stringResource(R.string.ok), fontSize = 15.sp, color = TvTheme.textPrimary)
                    }
                    FocusBox(
                        modifier = Modifier.width(140.dp).height(44.dp),
                        contentAlignment = Alignment.Center,
                        idleColor = TvTheme.bgRow,
                        onClick = onCancel
                    ) {
                        Text(stringResource(R.string.cancel), fontSize = 15.sp, color = TvTheme.textPrimary)
                    }
                }
            }
        }
    } }
}

private fun typeName(type: SourceType): String = when (type) {
    SourceType.M3U -> "M3U"
    SourceType.XTREAM -> "Xtream Codes"
    SourceType.STALKER -> "Stalker / MAC"
}

@Composable
private fun epgHint(type: SourceType): String = stringResource(
    when (type) {
        SourceType.M3U -> R.string.field_epg_hint
        SourceType.XTREAM -> R.string.field_epg_hint_xtream
        SourceType.STALKER -> R.string.optional
    }
)

/** The server name of a link. Used in lists so account details in the link are not shown. */
private fun hostOf(url: String): String =
    url.substringAfter("://").substringBefore('/').substringBefore('?').substringAfterLast('@')
