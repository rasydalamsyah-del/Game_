package com.rudi.game.data

import android.content.Context
import com.rudi.game.story.Engine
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

    fun engine(c: Context): Engine {
        engine?.let { return it }
        val json = prefs(c).getString("world", null)
        val e = Engine(if (json != null) World.fromJson(json) else Engine.newWorld())
        e.refresh()
        e.takeNotices()
        engine = e
        return e
    }

    fun newGame(c: Context) {
        engine = Engine(Engine.newWorld())
        commit(c)
    }

    fun restore(c: Context, json: String) {
        engine = Engine(World.fromJson(json)).also { it.refresh(); it.takeNotices() }
        commit(c)
    }

    /** Save now. Returns gallery pictures that were unlocked for the first time. */
    fun commit(c: Context): List<Int> {
        val e = engine(c)
        prefs(c).edit().putString("world", e.w.toJson()).apply()
        val store = SaveStore(c)
        val fresh = e.newCgs.filter { store.unlock(it) }
        e.newCgs.clear()
        e.w.ending?.let { store.recordEnding(it) }
        return fresh
    }
}
