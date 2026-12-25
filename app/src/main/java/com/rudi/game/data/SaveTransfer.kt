package com.rudi.game.data

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Ekspor and Impor simpanan (Pengaturan): the whole game in one file the player keeps where they like
 * (Unduhan, Google Drive), to move to another phone or to keep through a reinstall. It holds the story in
 * play, the save slots, the settings, the lines already read and the mornings of Peta Pilihan.
 */
object SaveTransfer {
    const val FORMAT = "mylife-simpanan"
    const val VERSION = 1
    private val PREFS = listOf("game", "saves", "settings", "seen_lines")

    fun export(c: Context): String {
        val root = JSONObject()
        root.put("format", FORMAT); root.put("version", VERSION); root.put("made", System.currentTimeMillis())
        root.put("label", runCatching { SaveStore.describe(GameStore.engine(c).w) }.getOrDefault(""))
        val prefs = JSONObject()
        for (name in PREFS) {
            val o = JSONObject()
            for ((k, v) in c.getSharedPreferences(name, Context.MODE_PRIVATE).all) {
                val e = JSONObject()
                when (v) {
                    is String -> { e.put("t", "s"); e.put("v", v) }
                    is Int -> { e.put("t", "i"); e.put("v", v) }
                    is Long -> { e.put("t", "l"); e.put("v", v) }
                    is Boolean -> { e.put("t", "b"); e.put("v", v) }
                    is Float -> { e.put("t", "f"); e.put("v", v.toDouble()) }
                    is Set<*> -> { e.put("t", "set"); e.put("v", JSONArray(v.map { it.toString() })) }
                    else -> continue
                }
                o.put(k, e)
            }
            prefs.put(name, o)
        }
        root.put("prefs", prefs)
        val pagi = JSONObject()
        File(c.filesDir, "pagi").listFiles()?.forEach { f -> pagi.put(f.name, Base64.encodeToString(f.readBytes(), Base64.NO_WRAP)) }
        root.put("pagi", pagi)
        return root.toString()
    }

    /** What a file holds, for the question before it replaces anything; null when it is not a save file. */
    fun summary(text: String): String? = runCatching {
        val o = JSONObject(text)
        if (o.optString("format") != FORMAT) return null
        val made = java.text.SimpleDateFormat("d MMM yyyy, HH:mm", java.util.Locale("id", "ID")).format(java.util.Date(o.optLong("made")))
        o.optString("label").ifBlank { "Simpanan" } + "\nDisimpan $made"
    }.getOrNull()

    /** Replace the game with the file's. The story in play goes to Sebelum memuat first. Returns false for a bad file. */
    fun import(c: Context, text: String): Boolean {
        val o = runCatching { JSONObject(text) }.getOrNull() ?: return false
        if (o.optString("format") != FORMAT || o.optInt("version") > VERSION) return false
        val before = runCatching { GameStore.engine(c).w }.getOrNull()
        val prefs = o.optJSONObject("prefs") ?: return false
        for (name in PREFS) {
            val src = prefs.optJSONObject(name) ?: continue
            val ed = c.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear()
            for (k in src.keys()) {
                val e = src.getJSONObject(k)
                when (e.optString("t")) {
                    "s" -> ed.putString(k, e.getString("v"))
                    "i" -> ed.putInt(k, e.getInt("v"))
                    "l" -> ed.putLong(k, e.getLong("v"))
                    "b" -> ed.putBoolean(k, e.getBoolean("v"))
                    "f" -> ed.putFloat(k, e.getDouble("v").toFloat())
                    "set" -> ed.putStringSet(k, e.getJSONArray("v").let { a -> (0 until a.length()).map { a.getString(it) }.toSet() })
                }
            }
            ed.commit()
        }
        val dir = File(c.filesDir, "pagi").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        o.optJSONObject("pagi")?.let { p -> for (k in p.keys()) if (!k.contains('/')) File(dir, k).writeBytes(Base64.decode(p.getString(k), Base64.NO_WRAP)) }
        if (before != null) SaveStore(c).put(SaveStore.BEFORE_LOAD, before)
        GameStore.forget()
        return true
    }
}
