package com.rudi.game.data

import android.content.Context
import com.rudi.game.story.World
import java.text.NumberFormat
import java.util.Locale

data class SaveSlot(val index: Int, val data: String, val label: String, val time: Long, val day: Int, val story: Int = 1, val path: Int = 0)

/**
 * Save slots. Slot 0 is the autosave; slots 1..[SLOT_COUNT] are the player's.
 * Also keeps what carries over between games: unlocked gallery pictures and endings seen.
 */
class SaveStore(context: Context) {
    private val p = context.getSharedPreferences("saves", Context.MODE_PRIVATE)

    fun get(index: Int): SaveSlot? {
        val data = p.getString("w${index}_data", null) ?: return null
        return SaveSlot(index, data, p.getString("w${index}_label", "") ?: "", p.getLong("w${index}_time", 0L), p.getInt("w${index}_day", 1), p.getInt("w${index}_story", 1),
            p.getInt("w${index}_jalur", 0))
    }

    fun put(index: Int, w: World) {
        p.edit()
            .putString("w${index}_data", w.toJson())
            .putString("w${index}_label", describe(w))
            .putInt("w${index}_day", w.day)
            .putInt("w${index}_story", storyOf(w))
            .putInt("w${index}_jalur", com.rudi.game.story.SaveRules.pathOf(w))
            .putLong("w${index}_time", System.currentTimeMillis())
            .apply()
    }

    fun latest(): SaveSlot? = (0..SLOT_COUNT + DAY_SLOTS).mapNotNull { get(it) }.maxByOrNull { it.time }

    /**
     * Saves the start of each new day by itself, in [DAY_SLOTS] slots that take turns, so the
     * last few mornings can always be gone back to. Does nothing if this morning is already saved.
     * A slot that holds a later day is kept: after loading an older save, replaying day 4 must
     * not overwrite the morning of day 7. Returns that later day when it was kept, else null.
     */
    fun saveMorning(w: World): Int? {
        if (w.ending != null) return null
        val slot = daySlot(w.day)
        // Only a morning of this same story is protected; one from an older story (before Mulai Baru) gives way.
        val held = get(slot)
        val heldStory = held?.story
        val path = com.rudi.game.story.SaveRules.pathOf(w)
        if (heldStory == storyOf(w) && held.path == path && dayOf(slot) == w.day) return null
        com.rudi.game.story.SaveRules.keepsLater(heldStory, dayOf(slot), storyOf(w), w.day, held?.path ?: 0, path)?.let { return it }
        put(slot, w)
        p.edit().putInt("w${slot}_morning", w.day).apply()
        return null
    }

    private fun dayOf(slot: Int): Int = p.getInt("w${slot}_morning", -1)

    /** Everything a slot holds, to put back with [restore] (Hapus, then Urungkan). */
    fun take(index: Int): Map<String, Any?> = p.all.filterKeys { it.startsWith("w${index}_") }
    @Suppress("UNCHECKED_CAST")
    fun restore(entries: Map<String, Any?>) {
        val ed = p.edit()
        for ((k, v) in entries) when (v) {
            is String -> ed.putString(k, v); is Int -> ed.putInt(k, v); is Long -> ed.putLong(k, v)
            is Boolean -> ed.putBoolean(k, v); is Float -> ed.putFloat(k, v)
        }
        ed.apply()
    }

    /** Empty a slot (Simpan and Muat: Hapus). */
    fun delete(index: Int) {
        p.edit().remove("w${index}_data").remove("w${index}_label").remove("w${index}_day").remove("w${index}_time")
            .remove("w${index}_story").remove("w${index}_morning").remove("w${index}_jalur").apply()
    }

    /** A new playthrough number, given to the game each time a save is loaded (SaveRules.PATH). */
    fun nextPath(): Int = (p.getInt("jalur_terakhir", 0) + 1).also { p.edit().putInt("jalur_terakhir", it).apply() }

    /**
     * The last day, from [w]'s day on, whose morning will not be saved because its slot holds a later
     * morning of another playthrough (for the notice); null when today's is saved.
     */
    fun keptUntil(w: World): Int? {
        val path = com.rudi.game.story.SaveRules.pathOf(w)
        var last: Int? = null
        for (d in w.day until w.day + DAY_SLOTS) {
            val s = daySlot(d)
            val h = get(s) ?: break
            if (com.rudi.game.story.SaveRules.keepsLater(h.story, dayOf(s), storyOf(w), d, h.path, path) == null) break
            last = d
        }
        return last
    }

    /** Whether the game in play is already kept in one of the player's own slots (as it is now, or newer). */
    fun keptInSlot(w: World): Boolean = (1..SLOT_COUNT).any { i -> get(i)?.let { it.story == storyOf(w) && it.day >= w.day } == true }

    /** A number for each new game, so slots can say which story they belong to. */
    fun nextStory(): Int = (p.getInt("cerita_terakhir", 1) + 1).also { p.edit().putInt("cerita_terakhir", it).apply() }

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
    fun anyEndingSeen(): Boolean = p.all.keys.any { it.startsWith("end_") }

    /** Answers in scenes taken in any game, by their text (for "✓ pernah dipilih"). */
    fun picked(text: String): Boolean = p.getBoolean("dipilih_" + text.hashCode(), false)
    fun markPicked(text: String) { if (!picked(text)) p.edit().putBoolean("dipilih_" + text.hashCode(), true).apply() }

    /** Choice-map branches found in any game. */
    fun found(key: String): Boolean = p.getBoolean("found_$key", false)
    fun markFound(keys: List<String>) {
        val fresh = keys.filter { !found(it) }
        if (fresh.isEmpty()) return
        val ed = p.edit()
        for (k in fresh) ed.putBoolean("found_$k", true)
        ed.apply()
    }

    companion object {
        const val AUTOSAVE = 0
        const val SLOT_COUNT = 5
        val GALLERY_SIZE get() = com.rudi.game.story.Kenangan.titles.size
        /** Slots after the player's that hold the starts of the last days, by themselves. */
        const val DAY_SLOTS = 3
        /** A hidden slot: the story in play just before a load, so a wrong tap can be undone. */
        const val BEFORE_LOAD = SLOT_COUNT + DAY_SLOTS + 1

        fun daySlot(day: Int): Int = SLOT_COUNT + 1 + (day % DAY_SLOTS)
        const val STORY = com.rudi.game.story.SaveRules.STORY
        fun storyOf(w: World): Int = com.rudi.game.story.SaveRules.storyOf(w)
        fun isDaySlot(index: Int): Boolean = index in SLOT_COUNT + 1..SLOT_COUNT + DAY_SLOTS

        fun money(v: Long): String = "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(v)

        /** "3 jam 12 menit", "45 menit". */
        fun playTime(ms: Long): String {
            val m = ms / 60_000
            return if (m >= 60) "${m / 60} jam ${m % 60} menit" else "$m menit"
        }
        fun describe(w: World): String =
            "Cerita ke-${storyOf(w)} · " + (if (w.playerName.isNotBlank()) w.playerName + " · " else "") +
                (if (w.ending != null) "Tamat" else "${com.rudi.game.story.Tanggal.now(w)} · ${w.slot.label} ${w.clock} · ${money(w.money)}") +
                    (if (w.playMs >= 60_000) " · main ${playTime(w.playMs)}" else "")
    }
}
