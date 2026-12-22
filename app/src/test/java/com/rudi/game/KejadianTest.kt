package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Campus
import com.rudi.game.story.Engine
import com.rudi.game.story.Kejadian
import com.rudi.game.story.Kos
import com.rudi.game.story.Life
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KejadianTest {

    private fun afterBab1(): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        return e
    }

    @Test
    fun nothingHappensInBab1() {
        val e = Engine(Engine.newWorld())
        repeat(10) { e.sleep() }
        assertTrue(e.w.flags.none { it.startsWith("kej_hari_") })
    }

    @Test
    fun smallThingsHappenInTheFreeLife() {
        val e = afterBab1()
        e.w.vars["kej_seed"] = 7
        repeat(40) { e.sleep() }
        val days = e.w.flags.count { it.startsWith("kej_hari_") }
        assertTrue("only $days events in 40 days", days in 8..32)
        assertNull(e.w.ending)
    }

    @Test
    fun aChoiceWaitsAndIsAnsweredOnce() {
        val e = afterBab1()
        e.w.money = 500_000
        val ev = Kejadian.event("hp_murah")
        Kejadian.happen(e, ev)
        assertEquals("hp_murah", Kejadian.pending(e.w)?.id)
        assertEquals("hp_murah", Kejadian.today(e.w)?.id)
        val before = e.w.money
        assertNotNull(Kejadian.choose(e, 1))
        assertEquals(before, e.w.money)
        assertNull(Kejadian.pending(e.w))
        assertNull(Kejadian.choose(e, 0))
    }

    @Test
    fun theGangOnlyAtBuRatmis() {
        val e = afterBab1()
        e.w.money = 3_000_000
        assertNotNull(Kos.choose(e, Kos.option("residence")))
        assertTrue(!Kejadian.event("dipalak").cond(e))
        assertNotNull(Kos.choose(e, Kos.option("ratmi")))
        e.w.money = 100_000
        assertTrue(Kejadian.event("dipalak").cond(e))
    }

    @Test
    fun aMorningJobCannotBeTakenAtNight() {
        val e = afterBab1()
        Kejadian.happen(e, Kejadian.event("serabutan_warung"))
        e.w.minutes = 23 * 60
        assertNull(Kejadian.choose(e, 0))
        e.w.minutes = 8 * 60
        assertNotNull(Kejadian.choose(e, 0))
    }

    @Test
    fun damarPaysBackAWeekLater() {
        val e = afterBab1()
        e.unlock("contact:damar")
        e.w.money = 200_000
        Kejadian.happen(e, Kejadian.event("damar_pinjam"))
        Kejadian.choose(e, 0)
        val pay = Kejadian.event("damar_bayar")
        assertTrue(!pay.cond(e))
        e.w.day += 7
        assertTrue(pay.cond(e))
    }

    @Test
    fun classEventsOnlyOnLectureDays() {
        val e = afterBab1()
        e.unlock("contact:grup_kelas")
        for (d in 15..40) {
            e.w.day = d
            if (Campus.courseOn(d) == null) {
                assertTrue(!Kejadian.event("kuliah_batal").cond(e))
                assertTrue(!Kejadian.event("fotokopi").cond(e))
            }
        }
    }
}
