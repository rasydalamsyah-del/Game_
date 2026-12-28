package com.rudi.game.data

import android.content.Context
import com.rudi.game.story.Engine
import com.rudi.game.story.Persona
import com.rudi.game.story.World

/**
 * Holds the one live game (world + engine) for the whole app and keeps it saved.
 * Call [commit] after every action: it saves and moves newly earned gallery
 * pictures into the permanent gallery.
 */
object GameStore {
    private var engine: Engine? = null

    private fun prefs(c: Context) = c.getSharedPreferences("game", Context.MODE_PRIVATE)

    /** Drop the game held in memory, so the next use reads it again from storage (after Impor simpanan). */
    fun forget() { engine = null }

    fun started(c: Context): Boolean = prefs(c).contains("world")

    /** How long ago the game was last saved, in real time (0 when unknown). */
    fun awayMillis(c: Context): Long = prefs(c).getLong("played_at", 0L).let { if (it == 0L) 0L else System.currentTimeMillis() - it }

    fun engine(c: Context): Engine {
        com.rudi.game.story.Reminders.enabled = GameSettings(c).reminders   // the "Pengingat acara" setting
        engine?.let { return it }
        val json = prefs(c).getString("world", null)
        if (prefs(c).getBoolean(SCENE_CUT, false)) { sceneCutPending = true; prefs(c).edit().remove(SCENE_CUT).apply() }
        val e = Engine(if (json != null) World.fromJson(json) else Engine.newWorld())
        e.refresh()
        e.takeNotices()
        Persona.use(e.w)
        engine = e
        return e
    }

    /**
     * Start a new story for the player made on Mulai Baru ([gender] "L" or "P"; an empty
     * name gives that gender's default). Left out, they stay those of the current game.
     */
    fun newGame(c: Context, name: String? = null, gender: String? = null) {
        val old = if (engine != null || started(c)) engine(c).w else null
        val w = Engine.newWorld()
        w.playerGender = Persona.cleanGender(gender ?: old?.playerGender ?: Persona.MALE)
        w.playerName = Persona.cleanName(name ?: old?.playerName?.takeIf { gender == null } ?: "", w.playerGender)
        // A new story number, unless this is the very first game (story 1).
        w.vars[SaveStore.STORY] = if (old == null) 1 else SaveStore(c).nextStory()
        Persona.use(w)
        engine = Engine(w)
        clearDayStarts(c, 0)
        commit(c)
    }

    /**
     * Load [slot], keeping what a player could lose by it: the story in play goes to the hidden
     * "Sebelum memuat" slot first, and the mornings of Peta Pilihan stay up to the slot's day when the
     * slot is from the same story (another story's mornings are dropped).
     */
    fun load(c: Context, slot: SaveSlot) {
        val store = SaveStore(c)
        val now = if (engine != null || started(c)) engine(c).w else null
        if (now != null && slot.index != SaveStore.BEFORE_LOAD) store.put(SaveStore.BEFORE_LOAD, now)
        val keep = com.rudi.game.story.SaveRules.keepDays(now?.let { SaveStore.storyOf(it) }, slot.story, slot.day)
        restore(c, slot.data, keep)
        // A load starts a new road: mornings saved from here on can be told from the old road's.
        engine?.w?.vars?.set(com.rudi.game.story.SaveRules.PATH, store.nextPath())
        commit(c)
    }

    /** Load a saved game. Day-start points after [keepDaysUpTo] belong to another game and are dropped. */
    fun restore(c: Context, json: String, keepDaysUpTo: Int = 0) {
        engine = Engine(World.fromJson(json)).also { it.refresh(); it.takeNotices(); Persona.use(it.w) }
        clearDayStarts(c, keepDaysUpTo)
        commit(c)
    }

    /**
     * The game as it was when [day] began, if this game passed through it. Morning points are kept as
     * small gzip files in files/pagi (not in the save itself): the last [KEEP_DAYS] mornings, every
     * day of Bab 1, and the first morning of each chapter. Older ones are removed.
     */
    fun dayStart(c: Context, day: Int): String? {
        val f = morningFile(c, day)
        if (f.exists()) return runCatching { java.util.zip.GZIPInputStream(f.inputStream()).bufferedReader().use { it.readText() } }.getOrNull()
        return prefs(c).getString("start_$day", null)
    }

    const val KEEP_DAYS = 30
    private fun morningDir(c: Context) = java.io.File(c.filesDir, "pagi").apply { mkdirs() }
    private fun morningFile(c: Context, day: Int) = java.io.File(morningDir(c), "d$day.json.gz")
    private fun hasMorning(c: Context, day: Int) = morningFile(c, day).exists() || prefs(c).contains("start_$day")

    private fun writeMorning(c: Context, day: Int, json: String) {
        runCatching { java.util.zip.GZIPOutputStream(morningFile(c, day).outputStream()).bufferedWriter().use { it.write(json) } }
    }

    /** Which morning points stay: Bab 1, the start of every chapter, and the last few weeks. */
    fun keeps(day: Int, today: Int): Boolean =
        day <= World.LAST_DAY + 1 || day > today - KEEP_DAYS || com.rudi.game.story.Life.chapters.any { it.from == day }

    /** Move morning points saved in the old way (inside the save file) out to files, and drop old ones. */
    private fun tidyMornings(c: Context, today: Int) {
        val old = prefs(c).all.keys.filter { it.startsWith("start_") }
        if (old.isNotEmpty()) {
            val ed = prefs(c).edit()
            for (k in old) {
                val d = k.removePrefix("start_").toIntOrNull()
                if (d != null && keeps(d, today) && !morningFile(c, d).exists()) prefs(c).getString(k, null)?.let { writeMorning(c, d, it) }
                ed.remove(k)
            }
            ed.apply()
        }
        morningDir(c).listFiles()?.forEach { f ->
            val d = f.name.removePrefix("d").substringBefore('.').toIntOrNull() ?: return@forEach
            if (!keeps(d, today)) f.delete()
        }
    }

    /** Go back to the start of [day] in this game. */
    fun jumpTo(c: Context, day: Int): Boolean {
        val json = dayStart(c, day) ?: return false
        restore(c, json, keepDaysUpTo = day)
        engine?.w?.vars?.set(com.rudi.game.story.SaveRules.PATH, SaveStore(c).nextPath())
        commit(c)
        return true
    }

    /** The first moment of a day: day 1 at the opening, later days on waking up. */
    private fun atDayStart(w: World) =
        if (w.day == 1) w.minutes == World.START_MINUTES else (w.minutes == 7 * 60 && w.location == "rumah") || wokeInHospital(w)
    /** The morning after fainting starts at 08.00 in hospital, bill paid (Pingsan): that is the morning point, not home at 07.00. */
    private fun wokeInHospital(w: World) = w.has("pingsan@${w.day}") && w.minutes == 8 * 60 && w.location == com.rudi.game.story.Pingsan.PLACE

    private fun clearDayStarts(c: Context, keepDaysUpTo: Int) {
        val ed = prefs(c).edit()
        for (d in keepDaysUpTo + 1..maxOf(World.LAST_DAY, engine(c).w.day + 1)) ed.remove("start_$d")
        ed.commit()
        morningDir(c).listFiles()?.forEach { f -> if ((f.name.removePrefix("d").substringBefore('.').toIntOrNull() ?: 0) > keepDaysUpTo) f.delete() }
    }

    private const val SCENE_CUT = "scene_cut"

    /**
     * Android may close the game in the middle of a scene: then the save holds the moment before
     * the scene ([atStart]), so the scene plays again from its beginning and nothing counts twice.
     */
    fun saveSceneStart(c: Context, atStart: String) {
        prefs(c).edit().putString("world", atStart).putLong("played_at", System.currentTimeMillis()).putBoolean(SCENE_CUT, true).apply()
    }

    private var sceneCutPending = false
    /** True once after the game was reopened from a scene Android closed. */
    fun takeSceneCut(): Boolean = sceneCutPending.also { sceneCutPending = false }

    /** Save now. Returns gallery pictures that were unlocked for the first time. */
    fun commit(c: Context): List<Int> {
        val e = engine(c)
        val json = e.w.toJson()
        prefs(c).edit().putString("world", json).putLong("played_at", System.currentTimeMillis()).remove(SCENE_CUT).apply()
        if (e.w.ending == null && atDayStart(e.w) && (!hasMorning(c, e.w.day) || wokeInHospital(e.w))) {
            writeMorning(c, e.w.day, json)
            tidyMornings(c, e.w.day)
        }
        val store = SaveStore(c)
        val fresh = e.newCgs.filter { store.unlock(it) }
        // Saves from before these memories existed: the scenes already played open them quietly.
        for (id in e.w.doneEvents) com.rudi.game.story.Content.laterMemory(id)?.let { store.unlock(it) }
        e.newCgs.clear()
        e.w.ending?.let { store.recordEnding(it) }
        store.markFound(com.rudi.game.story.ChoiceMap.keysTaken(e.w))
        return fresh
    }
}
