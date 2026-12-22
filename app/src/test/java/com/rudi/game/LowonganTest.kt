package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Campus
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Life
import com.rudi.game.story.Lowongan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LowonganTest {

    private fun afterBab1(): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        e.w.minutes = 9 * 60
        e.w.money = 200_000
        return e
    }

    @Test
    fun noCityJobsInBab1() {
        val e = Engine(Engine.newWorld())
        assertTrue(Lowongan.visible(e.w).isEmpty())
        for (id in Lowongan.ids) assertFalse(id, e.jobsToday().any { it.id == id })
    }

    @Test
    fun everyOpeningHasItsJobAndPlace() {
        for (o in Lowongan.openings) {
            val j = Content.jobs.first { it.id == o.job }
            assertEquals(o.at, j.at)
            assertNotNull(Content.place(j.at))
        }
    }

    @Test
    fun applyTodayHearTomorrow() {
        val e = afterBab1()
        val o = Lowongan.opening("kurir")
        e.w.vars[o.stat] = 40
        assertNotNull(Lowongan.apply(e, o))
        assertNotNull(Lowongan.whyNot(e, o))
        e.sleep()
        assertTrue(Lowongan.hired(e.w, "kurir"))
        assertNotNull(e.jobsOn(e.w.day).firstOrNull { it.id == "kurir" })
    }

    @Test
    fun tooLowMeansTryAgainNextWeek() {
        val e = afterBab1()
        val o = Lowongan.opening("barista")
        e.w.vars[o.stat] = 0
        assertNotNull(Lowongan.apply(e, o))
        e.sleep()
        assertFalse(Lowongan.hired(e.w, "barista"))
        e.w.minutes = 9 * 60
        assertNotNull(Lowongan.whyNot(e, o))
        repeat(Lowongan.RETRY) { e.sleep() }
        e.w.minutes = 9 * 60
        assertNull(Lowongan.whyNot(e, o))
    }

    @Test
    fun knowingSomeoneInsideHelps() {
        val e = afterBab1()
        val o = Lowongan.opening("bengkel")
        val before = Lowongan.asked(e.w, o)
        e.unlock("contact:damar")
        assertEquals(before - 10, Lowongan.asked(e.w, o))
        assertTrue(Campus.stat(e.w, o.stat) >= 0)
    }
}
