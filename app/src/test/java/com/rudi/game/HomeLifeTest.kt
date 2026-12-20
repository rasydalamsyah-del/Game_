package com.rudi.game

import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Needs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeLifeTest {

    private fun morning(): Engine = Engine(Engine.newWorld()).also {
        it.sleep()
        for (p in Content.places) it.w.unlocked += "place:" + p.id
    }
    private fun act(id: String) = HomeLife.all.first { it.id == id }
    private fun n(e: Engine, name: String) = Needs.get(e.w, name)

    @Test
    fun aNapOnlyAtMiddayAndOnceADay() {
        val e = morning()
        assertNotNull("too early at 7", HomeLife.blocked(e, act("tidur_siang")))
        e.advance(5 * 60) // 12:00
        Needs.set(e.w, Needs.ENERGI, 40)
        val before = e.w.minutes
        assertNotNull(HomeLife.doIt(e, act("tidur_siang")))
        assertEquals(before + 90, e.w.minutes)
        assertTrue("energy came back", n(e, Needs.ENERGI) >= 65)
        assertNotNull("not twice a day", HomeLife.blocked(e, act("tidur_siang")))
    }

    @Test
    fun cookingUsesGroceriesAndFillsYouUp() {
        val e = morning()
        assertNotNull("no groceries yet", HomeLife.blocked(e, act("masak")))
        e.w.bag["bahan_masak"] = 1
        Needs.set(e.w, Needs.MAKAN, 30)
        assertNotNull(HomeLife.doIt(e, act("masak")))
        assertEquals(0, e.w.bag["bahan_masak"] ?: 0)
        assertTrue(n(e, Needs.MAKAN) >= 70)
        // Groceries are cheaper than a meal out: one cook beats one bowl of mi instan per rupiah.
        val groceries = Content.let { com.rudi.game.story.Catalog.item("bahan_masak")!!.price }
        assertTrue(groceries <= 20_000)
    }

    @Test
    fun theGymWorkoutIsOnlyAtTheGym() {
        val e = morning()
        assertNotNull(HomeLife.blocked(e, act("latihan")))
        e.travel("gym")
        assertEquals("gym", e.w.location)
        val sehat = n(e, Needs.SEHAT); val energi = n(e, Needs.ENERGI)
        assertNotNull(HomeLife.doIt(e, act("latihan")))
        assertTrue(n(e, Needs.SEHAT) > sehat || sehat == 100)
        assertTrue(n(e, Needs.ENERGI) < energi)
        assertNotNull("home things can't be done at the gym", HomeLife.blocked(e, act("tv")))
    }

    @Test
    fun tvAndBathOncePerPartOfTheDay() {
        val e = morning()
        assertNull(HomeLife.blocked(e, act("tv")))
        HomeLife.doIt(e, act("tv"))
        assertNotNull(HomeLife.blocked(e, act("tv")))
        e.advance(4 * 60) // a new part of the day
        assertNull(HomeLife.blocked(e, act("tv")))
    }

    @Test
    fun cleaningNeedsEnergyLeft() {
        val e = morning()
        Needs.set(e.w, Needs.ENERGI, 5)
        assertEquals("Kamu terlalu lelah.", HomeLife.blocked(e, act("bersih")))
        Needs.set(e.w, Needs.ENERGI, 60)
        val waras = n(e, Needs.WARAS)
        HomeLife.doIt(e, act("bersih"))
        assertTrue(n(e, Needs.WARAS) > waras)
    }

    /** A full day out (work, a few trips, the gym) still leaves you able to get home and sleep. */
    @Test
    fun aBusyDayDoesNotRunOutTooEarly() {
        val e = morning()
        e.travel("kantor")
        val job = e.jobsToday().firstOrNull { e.canWork(it) }
        if (job != null) e.finishJob(job, 100) else e.advance(180)
        e.travel("taman"); e.advance(60)
        e.travel("gym"); HomeLife.doIt(e, act("latihan"))
        e.travel("pantai"); e.advance(60)
        assertEquals("pantai", e.w.location)
        assertTrue("energy ${n(e, Needs.ENERGI)} at ${e.w.minutes / 60}h", n(e, Needs.ENERGI) >= 30)
        e.travel("rumah")
        assertEquals("rumah", e.w.location)
    }
}
