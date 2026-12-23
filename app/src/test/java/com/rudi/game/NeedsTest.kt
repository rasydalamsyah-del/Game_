package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Needs
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NeedsTest {

    /** A new game moved to the morning of day 2, at home. */
    private fun morning(): Engine = Engine(Engine.newWorld()).also { it.sleep() }

    private fun n(e: Engine, name: String) = Needs.get(e.w, name)

    @Test
    fun barsWearDownOverAFewHoursOut() {
        val e = morning()
        e.travel("taman")          // a scene may wait there; it doesn't matter here
        assertEquals("taman", e.w.location)
        val start = Needs.ALL.associateWith { n(e, it) }
        val from = e.w.minutes
        e.advance(180)
        assertEquals(from + 180, e.w.minutes)
        // Counted on the clock: whole half hours and 40-minute marks passed.
        assertEquals(start[Needs.MAKAN]!! - ((from + 180) / 30 - from / 30), n(e, Needs.MAKAN))
        assertEquals(start[Needs.MINUM]!! - ((from + 180) / 40 - from / 40), n(e, Needs.MINUM))
        assertEquals(40, Needs.THIRST_EVERY)
        assertEquals(start[Needs.ENERGI]!! - ((from + 180) / 45 - from / 45), n(e, Needs.ENERGI))
        assertEquals(start[Needs.SEHAT], n(e, Needs.SEHAT))
        // Many short waits cost the same as one long one.
        val a = morning(); a.travel("taman"); repeat(36) { a.advance(5) }
        assertEquals(n(e, Needs.MAKAN), n(a, Needs.MAKAN))
        assertEquals(n(e, Needs.MINUM), n(a, Needs.MINUM))
        assertEquals(n(e, Needs.ENERGI), n(a, Needs.ENERGI))
    }

    @Test
    fun restingAtHomeEasesTirednessAndStress() {
        val e = morning()
        Needs.set(e.w, Needs.ENERGI, 30); Needs.set(e.w, Needs.WARAS, 40)
        e.advance(120)
        assertTrue(n(e, Needs.ENERGI) > 30)
        assertTrue(n(e, Needs.WARAS) > 40)
        assertTrue(n(e, Needs.MAKAN) < Needs.START[Needs.MAKAN]!!)
    }

    @Test
    fun sleepRestoresEnergyAndCostsFoodAndDrink() {
        val e = Engine(Engine.newWorld())
        Needs.set(e.w, Needs.ENERGI, 5)
        val makan = n(e, Needs.MAKAN); val minum = n(e, Needs.MINUM)
        e.sleep()
        assertTrue(n(e, Needs.ENERGI) >= 85)
        assertTrue(n(e, Needs.MAKAN) < makan)
        assertTrue(n(e, Needs.MINUM) < minum)
    }

    @Test
    fun farTravelAndWorkAreBlockedWhenExhausted() {
        val e = morning()
        Needs.set(e.w, Needs.ENERGI, 5)
        val clock = e.w.minutes
        assertNotNull(e.travelBlocked("kantor"))
        assertNotNull(e.travelBlocked("bukit"))
        assertNull(e.travel("kantor"))
        assertEquals("rumah", e.w.location)
        assertEquals(clock, e.w.minutes)
        val job = Content.jobs.first { it.id == "laporan" }
        assertFalse(e.canWork(job))
        assertNotNull(Needs.workReason(e.w))
        assertTrue(Needs.warnings(e.w).any { "Energi" in it })
        // Nearby places and home stay in reach, so the player is never stuck.
        assertNull(e.travelBlocked("taman"))
        e.travel("taman")
        assertEquals("taman", e.w.location)
        assertNull(e.travelBlocked("rumah"))
        // After a night's sleep everything is open again.
        e.travel("rumah"); e.sleep()
        assertNull(e.travelBlocked("kantor"))
        assertTrue(e.canWork(job))
    }

    @Test
    fun farPlacesCostMoreEnergy() {
        val near = Content.place("taman"); val far = Content.place("bukit")
        assertTrue(Needs.travelEnergy(far.travel) > Needs.travelEnergy(near.travel))
        assertTrue(Needs.travelEnergy(0) >= 2)
        val e = morning()
        val before = n(e, Needs.ENERGI)
        val cost = e.travelEnergy(Content.place("kantor"))
        e.travel("kantor")
        assertTrue(n(e, Needs.ENERGI) <= before - cost)
        assertEquals(0, e.travelEnergy(Content.place("kantor")))   // already there
    }

    @Test
    fun theLastNightsFestivalIsNeverOutOfReach() {
        val e = Engine(Engine.newWorld())
        while (e.w.day < World.LAST_DAY) e.sleep()
        Needs.set(e.w, Needs.ENERGI, 0)
        assertNull(e.travelBlocked("bukit"))
    }

    @Test
    fun workTiresYou() {
        val e = morning()
        val job = Content.jobs.first { it.id == "laporan" }
        val energi = n(e, Needs.ENERGI); val waras = n(e, Needs.WARAS)
        e.finishJob(job, 100)
        assertTrue(n(e, Needs.ENERGI) <= energi - job.minutes / 20 - job.minutes / 45)
        assertTrue(n(e, Needs.WARAS) < waras)
    }

    @Test
    fun needEffectRaisesFoodWithinLimits() {
        val e = morning()
        Needs.set(e.w, Needs.MAKAN, 30)
        e.apply(listOf(Effect.Need(Needs.MAKAN, 20)))
        assertEquals(50, n(e, Needs.MAKAN))
        e.apply(listOf(Effect.Need(Needs.MAKAN, 500)))
        assertEquals(100, n(e, Needs.MAKAN))
        e.apply(listOf(Effect.Need(Needs.MAKAN, -500)))
        assertEquals(0, n(e, Needs.MAKAN))
    }

    @Test
    fun emptyStomachSlowlyHurtsHealth() {
        val e = morning()
        e.travel("taman")
        Needs.set(e.w, Needs.MAKAN, 0); Needs.set(e.w, Needs.MINUM, 0)
        val sehat = n(e, Needs.SEHAT)
        e.advance(120)
        assertTrue(n(e, Needs.SEHAT) < sehat)
        Needs.set(e.w, Needs.SEHAT, 20)
        assertTrue(Needs.warnings(e.w).any { "sehat" in it })
    }

    @Test
    fun homeActionsFeedYou() {
        val e = morning()
        com.rudi.game.story.AutoPlay.passTo(e, 8 * 60)   // after Ibu's morning allowance
        Needs.set(e.w, Needs.MINUM, 10); Needs.set(e.w, Needs.MAKAN, 10)
        val money = e.w.money
        for (a in Needs.HOME_ACTIONS) { assertTrue(Needs.canDo(e.w, a)); e.apply(a.effects) }
        assertTrue(n(e, Needs.MINUM) >= 25)
        assertTrue(n(e, Needs.MAKAN) >= 30)
        assertEquals(money - Needs.HOME_ACTIONS.sumOf { it.price }, e.w.money)
        e.travel("taman")
        assertFalse(Needs.canDo(e.w, Needs.HOME_ACTIONS.first()))
    }

    @Test
    fun saveAndLoadKeepTheBars() {
        val e = morning()
        Needs.set(e.w, Needs.ENERGI, 33); Needs.set(e.w, Needs.WARAS, 12)
        val back = World.fromJson(e.w.toJson())
        for (b in Needs.ALL) assertEquals(b, n(e, b), Needs.get(back, b))
        assertEquals(e.w.toJson(), back.toJson())
        // A save from before the bars gets the starting values.
        val old = World.fromJson(e.w.toJson().replace("\"needs\":{", "\"oldNeeds\":{"))
        assertTrue(old.needs.isEmpty())
        Engine(old)
        assertEquals(Needs.START.keys, old.needs.keys)
    }

    @Test
    fun everyStyleStillReachesItsEndingAndBarsStayInRange() {
        for (st in AutoPlay.styles) {
            val e = Engine(Engine.newWorld())
            assertEquals("style ${st.id}", st.ending, AutoPlay.run(e, st.id))
            for (b in Needs.ALL) assertTrue("${st.id} $b", n(e, b) in 0..100)
        }
    }
}
