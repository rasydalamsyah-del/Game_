package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Basi
import com.rudi.game.story.Content
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Kejadian
import com.rudi.game.story.Life
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The findings of the 22 December reviews, fixed. */
class ReviewFixTest {

    private fun afterBab1(): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        return e
    }

    @Test
    fun twinChatsNeverBothArrive() {
        // Each pair: the second only when the first did not come, never one after the other.
        val e = afterBab1()
        e.w.day = 186; e.w.minutes = 12 * 60
        e.unlock("contact:gilang")
        e.refresh()
        e.w.minutes = 13 * 60 + 5
        e.refresh()
        val got = e.w.delivered.keys.filter { it.startsWith("gilang_s2") }
        assertEquals(got.toString(), 1, got.size)
        assertEquals("gilang_s2b", got.first())
        // Answering with the promise to study together still sends no second, cheerful message.
        e.w.flags += "ajari_gilang"
        e.w.minutes = 14 * 60
        e.refresh()
        assertFalse("gilang_s2a" in e.w.delivered)
    }

    @Test
    fun aNewerBatchOfFoodKeepsItsOwnDate() {
        val e = Engine(Engine.newWorld())
        e.apply(listOf(Effect.Item("roti", 1)))
        e.w.day += 2
        e.apply(listOf(Effect.Item("roti", 2)))
        e.w.day += 2      // the first loaf is 4 days old, the others 2
        Basi.morning(e)
        assertEquals(2, e.w.bag["roti"])
        assertFalse(Basi.stale(e.w, "roti"))
    }

    @Test
    fun cityJobsAreDoneWhereTheyAre() {
        val e = afterBab1()
        e.unlock("job:kurir")
        e.w.minutes = 12 * 60; e.w.location = "rumah"
        val job = Content.jobs.first { it.id == "kurir" }
        assertTrue(e.workBlocked(job)!!.contains("Peta"))
        e.w.location = "stasiun"
        assertNull(e.workBlocked(job))
    }

    @Test
    fun aPaidChoiceNeedsTheMoney() {
        val e = afterBab1()
        Kejadian.happen(e, Kejadian.event("flu"))
        e.w.money = 0
        e.w.minutes = 10 * 60
        assertNull(Kejadian.choose(e, 0))           // can't buy medicine with nothing
        assertEquals(0L, e.w.money)
        assertNotNull(Kejadian.choose(e, 2))        // tough it out
    }

    @Test
    fun theGradeLieOnlyWhenTheGradesWereBad() {
        val e = afterBab1()
        e.w.flags += "uts_bagus"
        e.w.day = 66; e.w.minutes = 19 * 60 + 5
        e.refresh()
        assertTrue("ibu_b5c" in e.w.delivered)
        assertFalse("ibu_b5a" in e.w.delivered)
    }
}
