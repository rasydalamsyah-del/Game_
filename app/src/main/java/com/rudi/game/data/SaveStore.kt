package com.rudi.game.data

import android.content.Context

data class SaveSlot(val index: Int, val line: Int, val time: Long)

/**
 * Save slots. Slot 0 is the autosave; slots 1..[SLOT_COUNT] are the player's.
 * Also remembers which gallery pictures are unlocked.
 */
class SaveStore(context: Context) {
    private val p = context.getSharedPreferences("saves", Context.MODE_PRIVATE)

    fun get(index: Int): SaveSlot? {
        if (!p.contains("s${index}_line")) return null
        return SaveSlot(index, p.getInt("s${index}_line", 0), p.getLong("s${index}_time", 0L))
    }

    fun put(index: Int, line: Int) {
        p.edit()
            .putInt("s${index}_line", line)
            .putLong("s${index}_time", System.currentTimeMillis())
            .apply()
    }

    fun latest(): SaveSlot? = (0..SLOT_COUNT).mapNotNull { get(it) }.maxByOrNull { it.time }

    /** Furthest story line the player has seen, for "skip read text". */
    var readUpTo: Int
        get() = p.getInt("readUpTo", -1)
        set(v) = p.edit().putInt("readUpTo", v).apply()

    fun isUnlocked(picture: Int): Boolean = p.getBoolean("cg_$picture", false)

    fun unlock(picture: Int) = p.edit().putBoolean("cg_$picture", true).apply()

    fun unlockedCount(): Int = (0 until GALLERY_SIZE).count { isUnlocked(it) }

    companion object {
        const val AUTOSAVE = 0
        const val SLOT_COUNT = 5
        const val GALLERY_SIZE = 12
    }
}
