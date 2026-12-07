package com.tvmate.app

import android.util.Log
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

/**
 * A finished, parsed channel list saved in a compact binary form. Reading it back is several times
 * faster than parsing the playlist text again, and makes far fewer temporary objects.
 *
 * [stamp] describes what the list was made from (file size and date, settings): when it differs,
 * the snapshot is ignored and the caller parses the original again.
 */
internal object ParsedCache {
    private const val TAG = "ParsedCache"
    private const val VERSION = 1

    fun write(file: File, stamp: String, categories: List<Category>) {
        val tmp = File(file.parentFile, file.name + ".tmp")
        try {
            DataOutputStream(BufferedOutputStream(tmp.outputStream(), 64 * 1024)).use { out ->
                out.writeInt(VERSION)
                out.writeUTF(stamp)
                // Headers are shared by many channels: write each distinct map once
                val headerIds = HashMap<Map<String, String>, Int>()
                val headerList = ArrayList<Map<String, String>>()
                for (c in categories) for (ch in c.channels) {
                    if (ch.headers.isNotEmpty() && ch.headers !in headerIds) {
                        headerIds[ch.headers] = headerList.size
                        headerList.add(ch.headers)
                    }
                }
                out.writeInt(headerList.size)
                for (h in headerList) {
                    out.writeInt(h.size)
                    for ((k, v) in h) { out.writeUTF(k); out.writeUTF(v) }
                }
                out.writeInt(categories.size)
                for (c in categories) {
                    out.writeUTF(c.name)
                    out.writeByte(c.type.ordinal)
                    out.writeInt(c.channels.size)
                    for (ch in c.channels) {
                        out.writeLongString(ch.name)
                        out.writeLongString(ch.url)
                        out.writeOptional(ch.logo)
                        out.writeInt(ch.number)
                        out.writeOptional(ch.tvgId)
                        out.writeOptional(if (ch.id == ch.url) null else ch.id)
                        out.writeInt(if (ch.headers.isEmpty()) -1 else headerIds.getValue(ch.headers))
                        out.writeByte(ch.type.ordinal)
                        out.writeOptional(ch.rating)
                        out.writeOptional(ch.seriesId)
                        out.writeOptional(ch.seriesName)
                    }
                }
            }
            if (!tmp.renameTo(file)) { tmp.copyTo(file, overwrite = true); tmp.delete() }
        } catch (e: Exception) {
            Log.w(TAG, "Snapshot not saved: ${e.message}")
            tmp.delete()
        }
    }

    /** The saved list, or null when there is none, it is from another [stamp], or it is unreadable. */
    fun read(file: File, stamp: String): List<Category>? {
        if (!file.exists()) return null
        return try {
            DataInputStream(BufferedInputStream(file.inputStream(), 64 * 1024)).use { inp ->
                if (inp.readInt() != VERSION || inp.readUTF() != stamp) return null
                val headers = List(inp.readInt()) {
                    val n = inp.readInt()
                    val m = LinkedHashMap<String, String>(n)
                    repeat(n) { m[inp.readUTF()] = inp.readUTF() }
                    m as Map<String, String>
                }
                val types = ContentType.entries
                List(inp.readInt()) {
                    val name = inp.readUTF()
                    val type = types[inp.readByte().toInt()]
                    val count = inp.readInt()
                    val channels = ArrayList<Channel>(count)
                    repeat(count) {
                        val chName = inp.readLongString()
                        val url = inp.readLongString()
                        val logo = inp.readOptional()
                        val number = inp.readInt()
                        val tvgId = inp.readOptional()
                        val id = inp.readOptional() ?: url
                        val h = inp.readInt()
                        val chType = types[inp.readByte().toInt()]
                        channels.add(
                            Channel(
                                name = chName, url = url, logo = logo, number = number, tvgId = tvgId,
                                id = id, headers = if (h < 0) emptyMap() else headers[h], type = chType,
                                rating = inp.readOptional(), seriesId = inp.readOptional(),
                                seriesName = inp.readOptional()
                            )
                        )
                    }
                    Category(name = name, channels = channels, type = type)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Snapshot unreadable, parsing again: ${e.message}")
            null
        }
    }

    // writeUTF is limited to 64 KB; links with long tokens can come close, so these use a length prefix
    private fun DataOutputStream.writeLongString(s: String) {
        val b = s.toByteArray(Charsets.UTF_8)
        writeInt(b.size); write(b)
    }

    private fun DataInputStream.readLongString(): String {
        val b = ByteArray(readInt())
        readFully(b)
        return String(b, Charsets.UTF_8)
    }

    private fun DataOutputStream.writeOptional(s: String?) {
        if (s == null) writeBoolean(false) else { writeBoolean(true); writeLongString(s) }
    }

    private fun DataInputStream.readOptional(): String? = if (readBoolean()) readLongString() else null
}
