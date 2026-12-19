package com.rudi.game.data

import android.content.Context

data class SaveSlot(val index: Int, val data: String, val replies: Int, val time: Long)

/**
 * Save slots. Slot 0 is the autosave; slots 1..[SLOT_COUNT] are the player's.
 * Also remembers which gallery pictures are unlocked (kept across games).
 */
class SaveStore(context: Context) {
    private val p = context.getSharedPreferences("saves", Context.MODE_PRIVATE)

    fun get(index: Int): SaveSlot? {
        val data = p.getString("s${index}_data", null) ?: return null
        return SaveSlot(index, data, p.getInt("s${index}_replies", 0), p.getLong("s${index}_time", 0L))
    }

    fun put(index: Int, state: GameState) {
        p.edit()
            .putString("s${index}_data", state.serialize())
            .putInt("s${index}_replies", state.repliesMade())
            .putLong("s${index}_time", System.currentTimeMillis())
            .apply()
    }

    fun latest(): SaveSlot? = (0..SLOT_COUNT).mapNotNull { get(it) }.maxByOrNull { it.time }

    fun isUnlocked(picture: Int): Boolean = p.getBoolean("cg_$picture", false)

    /** Returns true if the picture was newly unlocked. */
    fun unlock(picture: Int): Boolean {
        if (isUnlocked(picture)) return false
        p.edit().putBoolean("cg_$picture", true).apply()
        return true
    }

    fun unlockedCount(): Int = (0 until GALLERY_SIZE).count { isUnlocked(it) }

    companion object {
        const val AUTOSAVE = 0
        const val SLOT_COUNT = 5
        const val GALLERY_SIZE = 12
    }
}
