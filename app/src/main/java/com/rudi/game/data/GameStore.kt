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

    fun started(c: Context): Boolean = prefs(c).contains("world")

    /** How long ago the game was last saved, in real time (0 when unknown). */
    fun awayMillis(c: Context): Long = prefs(c).getLong("played_at", 0L).let { if (it == 0L) 0L else System.currentTimeMillis() - it }

    fun engine(c: Context): Engine {
        com.rudi.game.story.Reminders.enabled = GameSettings(c).reminders   // the "Pengingat acara" setting
        engine?.let { return it }
        val json = prefs(c).getString("world", null)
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
        Persona.use(w)
        engine = Engine(w)
        clearDayStarts(c, 0)
        commit(c)
    }

    /** Load a saved game. Day-start points after [keepDaysUpTo] belong to another game and are dropped. */
    fun restore(c: Context, json: String, keepDaysUpTo: Int = 0) {
        engine = Engine(World.fromJson(json)).also { it.refresh(); it.takeNotices(); Persona.use(it.w) }
        clearDayStarts(c, keepDaysUpTo)
        commit(c)
    }

    /** The game as it was when [day] began, if this game passed through it. */
    fun dayStart(c: Context, day: Int): String? = prefs(c).getString("start_$day", null)

    /** Go back to the start of [day] in this game. */
    fun jumpTo(c: Context, day: Int): Boolean {
        val json = dayStart(c, day) ?: return false
        restore(c, json, keepDaysUpTo = day)
        return true
    }

    /** The first moment of a day: day 1 at the opening, later days on waking up. */
    private fun atDayStart(w: World) =
        if (w.day == 1) w.minutes == World.START_MINUTES else w.minutes == 7 * 60 && w.location == "rumah"

    private fun clearDayStarts(c: Context, keepDaysUpTo: Int) {
        val ed = prefs(c).edit()
        for (d in keepDaysUpTo + 1..maxOf(World.LAST_DAY, engine(c).w.day + 1)) ed.remove("start_$d")
        ed.commit()
    }

    /** Save now. Returns gallery pictures that were unlocked for the first time. */
    fun commit(c: Context): List<Int> {
        val e = engine(c)
        val json = e.w.toJson()
        val ed = prefs(c).edit().putString("world", json).putLong("played_at", System.currentTimeMillis())
        if (e.w.ending == null && atDayStart(e.w) && !prefs(c).contains("start_${e.w.day}")) ed.putString("start_${e.w.day}", json)
        ed.apply()
        val store = SaveStore(c)
        val fresh = e.newCgs.filter { store.unlock(it) }
        e.newCgs.clear()
        e.w.ending?.let { store.recordEnding(it) }
        store.markFound(com.rudi.game.story.ChoiceMap.keysTaken(e.w))
        return fresh
    }
}
