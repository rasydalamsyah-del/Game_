package com.rudi.game.data

import android.content.Context
import com.rudi.game.story.World
import java.text.NumberFormat
import java.util.Locale

data class SaveSlot(val index: Int, val data: String, val label: String, val time: Long, val day: Int)

/**
 * Save slots. Slot 0 is the autosave; slots 1..[SLOT_COUNT] are the player's.
 * Also keeps what carries over between games: unlocked gallery pictures and endings seen.
 */
class SaveStore(context: Context) {
    private val p = context.getSharedPreferences("saves", Context.MODE_PRIVATE)

    fun get(index: Int): SaveSlot? {
        val data = p.getString("w${index}_data", null) ?: return null
        return SaveSlot(index, data, p.getString("w${index}_label", "") ?: "", p.getLong("w${index}_time", 0L), p.getInt("w${index}_day", 1))
    }

    fun put(index: Int, w: World) {
        p.edit()
            .putString("w${index}_data", w.toJson())
            .putString("w${index}_label", describe(w))
            .putInt("w${index}_day", w.day)
            .putLong("w${index}_time", System.currentTimeMillis())
            .apply()
    }

    fun latest(): SaveSlot? = (0..SLOT_COUNT).mapNotNull { get(it) }.maxByOrNull { it.time }

    fun isUnlocked(picture: Int): Boolean = p.getBoolean("cg_$picture", false)

    /** Returns true if the picture was newly unlocked. */
    fun unlock(picture: Int): Boolean {
        if (picture !in 0 until GALLERY_SIZE || isUnlocked(picture)) return false
        p.edit().putBoolean("cg_$picture", true).apply()
        return true
    }

    fun unlockedCount(): Int = (0 until GALLERY_SIZE).count { isUnlocked(it) }

    fun recordEnding(id: String) = p.edit().putBoolean("end_$id", true).apply()
    fun endingSeen(id: String): Boolean = p.getBoolean("end_$id", false)

    companion object {
        const val AUTOSAVE = 0
        const val SLOT_COUNT = 5
        const val GALLERY_SIZE = 12

        fun money(v: Long): String = "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(v)

        fun describe(w: World): String =
            if (w.ending != null) "Tamat" else "Hari ${w.day} · ${w.slot.label} ${w.clock} · ${money(w.money)}"
    }
}
