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
        // The courier works on its own shift days (Selasa, Kamis, Sabtu), shown in the Calendar.
        val shift = (e.w.day until e.w.day + 7).first { d -> Content.jobs.first { it.id == "kurir" }.onShift(d) }
        assertNotNull(e.jobsOn(shift).firstOrNull { it.id == "kurir" })
        assertTrue(e.calendarFor(shift).any { it.title.contains("Antar paket") })
        val off = (e.w.day until e.w.day + 7).first { d -> !Content.jobs.first { it.id == "kurir" }.onShift(d) }
        assertNull(e.jobsOn(off).firstOrNull { it.id == "kurir" })
    }

    @Test
    fun missedShiftsCostTheJob() {
        val e = afterBab1()
        val o = Lowongan.opening("kurir")
        e.w.vars[o.stat] = 40
        Lowongan.apply(e, o); e.sleep()
        assertTrue(Lowongan.hired(e.w, "kurir"))
        // Three shifts slept through: a warning after two, then someone else gets the job.
        repeat(10) { e.sleep() }
        assertFalse(Lowongan.hired(e.w, "kurir"))
        // At most two city jobs at once.
        val f = afterBab1()
        for (id in listOf("kurir", "barista")) { f.w.unlocked += "job:$id" }
        f.w.vars[Lowongan.opening("bengkel").stat] = 90
        assertTrue(Lowongan.whyNot(f, Lowongan.opening("bengkel"))!!.contains("2 pekerjaan"))
    }

    @Test
    fun noApplyingWithoutTheScore() {
        val e = afterBab1()
        val o = Lowongan.opening("barista")
        e.w.vars[o.stat] = 0
        assertTrue(Lowongan.whyNot(e, o)!!.startsWith("Belum memenuhi syarat"))
        assertNull(Lowongan.apply(e, o))
        assertEquals(200_000L, e.w.money)
    }

    @Test
    fun anInsiderHelpsOnlyWhenYouAreClose() {
        val e = afterBab1()
        val o = Lowongan.opening("bengkel")
        val before = Lowongan.asked(e.w, o)
        e.unlock("contact:damar")
        e.w.vars["damar"] = 0
        assertFalse(Lowongan.canAsk(e.w, o))
        assertEquals(before, Lowongan.asked(e.w, o))
        e.w.vars["damar"] = Lowongan.CLOSE
        assertNotNull(Lowongan.ask(e, o))
        assertEquals(before - 10, Lowongan.asked(e.w, o))
        assertFalse(Lowongan.canAsk(e.w, o))
        assertTrue(Campus.stat(e.w, o.stat) >= 0)
    }
}
