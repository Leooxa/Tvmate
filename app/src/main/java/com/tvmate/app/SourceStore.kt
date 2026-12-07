package com.tvmate.app

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

enum class SourceType { M3U, XTREAM, STALKER }

/** What the user typed for one source. */
data class SourceDef(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val type: SourceType = SourceType.M3U,
    /** M3U: playlist link. Xtream: server address. Stalker: portal address. */
    val url: String = "",
    val username: String = "",          // Xtream
    val password: String = "",          // Xtream
    val mac: String = "",               // Stalker
    val userAgent: String = "",
    val headers: String = "",           // "Name: value | Name: value"
    val epgUrl: String = "",
    val refreshIdx: Int = DEFAULT_REFRESH_IDX,
    val enabled: Boolean = true,
    /** Guide sources in priority order: [DEFAULT_EPG] is the playlist's own guide, others are ids of [Tm.epgSources]. */
    val epgIds: List<String> = listOf(DEFAULT_EPG),
    /** 0 = as in Settings > Appearance > Logos, 1 = prefer the playlist's logos, 2 = prefer the guide's. */
    val logoPriority: Int = 0,
    /** Catch-up: 0 none, 1 auto, 2 Xtream Codes, 3 Flussonic. */
    val catchupType: Int = 1,
    val catchupDays: Int = 3,
    val catchupOffsetSec: Int = 0,
    /** Download the channel list every time the app starts. */
    val updateOnStart: Boolean = false,
    /** Groups that appear in the playlist later are shown (on) or hidden (off). */
    val showNewGroups: Boolean = true
) {
    /** True when the other definition may give different channels or guide data. */
    fun connectionDiffers(other: SourceDef): Boolean =
        settingsOnly() != other.copy(id = id).settingsOnly()

    /** Only the guide sources differ: the channels stay, the guide is loaded again. */
    fun onlyGuideDiffers(other: SourceDef): Boolean =
        epgIds != other.epgIds && copy(epgIds = other.epgIds).settingsOnly() == other.copy(id = id).settingsOnly()

    private fun settingsOnly() = copy(
        name = "", refreshIdx = 0, enabled = true, logoPriority = 0, catchupType = 0, catchupDays = 0,
        catchupOffsetSec = 0, updateOnStart = false, showNewGroups = true
    )

    companion object {
        /** Hours between channel list downloads; 0 = never (only when you press Update now). */
        val REFRESH_HOURS = listOf(0, 2, 4, 8, 16, 24)
        const val DEFAULT_REFRESH_IDX = 5   // 24 hours, as TiviMate
        const val DEFAULT_EPG = "default"
    }
}

/** The saved sources, which one is active, and everything kept per source. */
class SourceStore(context: Context, private val prefs: SharedPreferences) {

    private val rootDir = File(context.filesDir, "sources")

    private companion object {
        const val TAG = "Sources"
        const val KEY_SOURCES = "sources"
        const val KEY_ACTIVE = "active_source"
        const val KEY_MULTI_MIGRATED = "multi_playlists_v1"
        const val KEY_SORT = "playlist_sort"
        const val KEY_STATS = "playlist_stats"

        /** Every preference that is stored once per source. */
        val PER_SOURCE_KEYS = listOf(
            "fav_urls", "category_order", "channel_order", "hidden_categories", "hidden_channels",
            "last_url", "last_cat"
        )
    }

    /** The preference name of [name] for the source [sourceId]. */
    fun key(name: String, sourceId: String): String = "$name@$sourceId"

    fun cacheDir(sourceId: String): File = File(rootDir, sourceId)

    var activeId: String?
        get() = prefs.getString(KEY_ACTIVE, null)
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_ACTIVE) else putString(KEY_ACTIVE, value)
            }.apply()
        }

    /** 0 = by name, 1 = the order the user set (Reorder playlists). */
    var sortMode: Int
        get() = prefs.getInt(KEY_SORT, 0)
        set(value) { prefs.edit().putInt(KEY_SORT, value).apply() }

    /**
     * Before several playlists could be on at once, only the active one was used. The first run of
     * this version keeps it that way: only that playlist starts enabled.
     */
    fun migrate() {
        if (prefs.getBoolean(KEY_MULTI_MIGRATED, false)) return
        val list = all()
        if (list.isNotEmpty()) {
            val keep = list.firstOrNull { it.id == activeId }?.id ?: list.first().id
            write(list.map { it.copy(enabled = it.id == keep) })
        }
        prefs.edit().putBoolean(KEY_MULTI_MIGRATED, true).apply()
    }

    /** Every playlist in the order chosen in "Playlists sorting". */
    fun sorted(): List<SourceDef> {
        val list = all()
        return if (sortMode == 0) list.sortedBy { it.name.lowercase() } else list
    }

    /** The enabled playlists, in display order. When none is enabled, the first one is used. */
    fun enabled(): List<SourceDef> {
        val list = sorted()
        return list.filter { it.enabled }.ifEmpty { listOfNotNull(list.firstOrNull()) }
    }

    fun setEnabled(sourceId: String, on: Boolean) {
        write(all().map { if (it.id == sourceId) it.copy(enabled = on) else it })
    }

    /** Moves a playlist one place up ([delta] -1) or down (+1) in the manual order. */
    fun move(sourceId: String, delta: Int) {
        val list = all().toMutableList()
        val i = list.indexOfFirst { it.id == sourceId }
        val j = i + delta
        if (i < 0 || j !in list.indices) return
        list.add(j, list.removeAt(i))
        write(list)
    }

    /** Channels, films and series last loaded from each playlist. */
    fun stats(): Map<String, IntArray> = try {
        val o = JSONObject(prefs.getString(KEY_STATS, "{}") ?: "{}")
        o.keys().asSequence().associateWith { k ->
            val a = o.getJSONArray(k)
            IntArray(3) { a.optInt(it) }
        }
    } catch (e: Exception) {
        emptyMap()
    }

    fun saveStats(values: Map<String, IntArray>) {
        val o = try { JSONObject(prefs.getString(KEY_STATS, "{}") ?: "{}") } catch (e: Exception) { JSONObject() }
        values.forEach { (id, v) -> o.put(id, JSONArray(v.toList())) }
        prefs.edit().putString(KEY_STATS, o.toString()).apply()
    }

    fun all(): List<SourceDef> = try {
        val array = JSONArray(prefs.getString(KEY_SOURCES, "[]") ?: "[]")
        List(array.length()) { fromJson(array.getJSONObject(it)) }
    } catch (e: Exception) {
        Log.e(TAG, "Saved sources unreadable", e)
        emptyList()
    }

    /** The active source, or the first one when the saved choice is gone. */
    fun active(): SourceDef? {
        val list = all()
        return list.firstOrNull { it.id == activeId } ?: list.firstOrNull()
    }

    /** Adds or replaces a source. Saved data of the old connection is thrown away. */
    fun save(def: SourceDef) {
        val list = all().toMutableList()
        val i = list.indexOfFirst { it.id == def.id }
        if (i >= 0) {
            if (list[i].connectionDiffers(def)) cacheDir(def.id).deleteRecursively()
            list[i] = def
        } else {
            list.add(def)
        }
        write(list)
    }

    fun delete(sourceId: String) {
        write(all().filter { it.id != sourceId })
        val editor = prefs.edit()
        PER_SOURCE_KEYS.forEach { editor.remove(key(it, sourceId)) }
        editor.apply()
        cacheDir(sourceId).deleteRecursively()
        if (activeId == sourceId) activeId = null
        try {
            val o = JSONObject(prefs.getString(KEY_STATS, "{}") ?: "{}")
            o.remove(sourceId)
            prefs.edit().putString(KEY_STATS, o.toString()).apply()
        } catch (_: Exception) { }
    }

    /** The object that does the work for a saved definition. */
    fun open(def: SourceDef, nameSource: () -> String): ChannelSource = when (def.type) {
        SourceType.M3U -> M3uSource(def, cacheDir(def.id), nameSource)
        SourceType.XTREAM -> XtreamSource(def, cacheDir(def.id))
        SourceType.STALKER -> StalkerSource(def, cacheDir(def.id))
    }

    private fun write(list: List<SourceDef>) {
        val array = JSONArray()
        list.forEach { array.put(toJson(it)) }
        prefs.edit().putString(KEY_SOURCES, array.toString()).apply()
    }

    private fun toJson(d: SourceDef): JSONObject = JSONObject()
        .put("id", d.id).put("name", d.name).put("type", d.type.name).put("url", d.url)
        .put("username", d.username).put("password", d.password).put("mac", d.mac)
        .put("userAgent", d.userAgent).put("headers", d.headers).put("epgUrl", d.epgUrl)
        .put("refreshIdx", d.refreshIdx).put("enabled", d.enabled)
        .put("epgIds", JSONArray(d.epgIds)).put("logoPriority", d.logoPriority).put("catchupType", d.catchupType)
        .put("catchupDays", d.catchupDays).put("catchupOffsetSec", d.catchupOffsetSec)
        .put("updateOnStart", d.updateOnStart).put("showNewGroups", d.showNewGroups)

    private fun fromJson(o: JSONObject): SourceDef = SourceDef(
        id = o.getString("id"),
        name = o.optString("name"),
        type = SourceType.entries.firstOrNull { it.name == o.optString("type") } ?: SourceType.M3U,
        url = o.optString("url"),
        username = o.optString("username"),
        password = o.optString("password"),
        mac = o.optString("mac"),
        userAgent = o.optString("userAgent"),
        headers = o.optString("headers"),
        epgUrl = o.optString("epgUrl"),
        refreshIdx = o.optInt("refreshIdx", SourceDef.DEFAULT_REFRESH_IDX),
        enabled = o.optBoolean("enabled", true),
        epgIds = o.optJSONArray("epgIds")?.let { a -> List(a.length()) { a.getString(it) } } ?: listOf(SourceDef.DEFAULT_EPG),
        logoPriority = o.optInt("logoPriority", 0),
        catchupType = o.optInt("catchupType", 1),
        catchupDays = o.optInt("catchupDays", 3),
        catchupOffsetSec = o.optInt("catchupOffsetSec", 0),
        updateOnStart = o.optBoolean("updateOnStart", false),
        showNewGroups = o.optBoolean("showNewGroups", true)
    )
}
