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

    /** How many saves a "saves" prefs map holds, and the latest day and time among them. */
    class Count(val saves: Int, val lastDay: Int, val lastTime: Long)
    private fun count(entries: Map<String, Any?>): Count {
        val idx = entries.keys.filter { it.startsWith("w") && it.endsWith("_data") }.map { it.removePrefix("w").removeSuffix("_data") }
        fun num(k: String) = (entries[k] as? Number)?.toLong() ?: 0L
        return Count(idx.size, idx.maxOfOrNull { num("w${it}_day").toInt() } ?: 0, idx.maxOfOrNull { num("w${it}_time") } ?: 0L)
    }
    private fun fileSaves(o: JSONObject): Count {
        val s = o.optJSONObject("prefs")?.optJSONObject("saves") ?: return Count(0, 0, 0)
        val m = HashMap<String, Any?>(); for (k in s.keys()) m[k] = s.getJSONObject(k).opt("v")
        return count(m)
    }

    /**
     * What a file holds next to what this phone holds, for the question before it replaces anything
     * (two lines and, when the file is older, a warning); null when it is not a save file.
     */
    fun summary(c: Context, text: String): String? = runCatching {
        val o = JSONObject(text)
        if (o.optString("format") != FORMAT) return null
        val made = java.text.SimpleDateFormat("d MMM yyyy, HH:mm", java.util.Locale("id", "ID")).format(java.util.Date(o.optLong("made")))
        val f = fileSaves(o)
        val here = count(c.getSharedPreferences("saves", Context.MODE_PRIVATE).all)
        val story = runCatching { SaveStore.describe(GameStore.engine(c).w) }.getOrDefault("")
        "File (diekspor $made): ${o.optString("label").ifBlank { "cerita" }}, ${f.saves} simpanan" + (if (f.saves > 0) ", terbaru Hari ${f.lastDay}" else "") +
            "\nHP ini: $story, ${here.saves} simpanan" + (if (here.saves > 0) ", terbaru Hari ${here.lastDay}" else "") + ", akan diganti" +
            (if (here.lastTime > 0 && f.lastTime in 1 until here.lastTime) "\nFile ini lebih lama dari simpanan di HP ini." else "")
    }.getOrNull()

    /** The phone as it was just before the last Impor (Pengaturan > Kembalikan simpanan sebelum impor). */
    fun backup(c: Context) = File(c.filesDir, "cadangan-sebelum-impor.json")

    /**
     * Replace the game with the file's. Everything on this phone is first written to [backup], so the whole
     * Impor can be undone; the story in play also goes to Sebelum memuat. This phone's own settings stay
     * unless [withSettings]. Returns false for a bad file.
     */
    fun import(c: Context, text: String, withSettings: Boolean = false, keepBackup: Boolean = true): Boolean {
        val o = runCatching { JSONObject(text) }.getOrNull() ?: return false
        if (o.optString("format") != FORMAT || o.optInt("version") > VERSION) return false
        val before = runCatching { GameStore.engine(c).w }.getOrNull()
        val prefs = o.optJSONObject("prefs") ?: return false
        if (keepBackup) runCatching { GameStore.commit(c); backup(c).writeText(export(c)) }
        for (name in PREFS) {
            if (name == "settings" && !withSettings) continue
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
        if (before != null && keepBackup) SaveStore(c).put(SaveStore.BEFORE_LOAD, before)
        GameStore.forget()
        return true
    }

    /** Undo the last Impor: the phone goes back to [backup] (settings too), and the backup is used up. */
    fun restoreBackup(c: Context): Boolean {
        val f = backup(c); if (!f.exists()) return false
        val ok = import(c, f.readText(), withSettings = true, keepBackup = false)
        if (ok) f.delete()
        return ok
    }
}
