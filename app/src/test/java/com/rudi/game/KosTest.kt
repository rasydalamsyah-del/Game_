package com.rudi.game

import com.rudi.game.story.Engine
import com.rudi.game.story.Kos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KosTest {

    @Test
    fun ibuBooksMelatiIfYouNeverChoose() {
        val e = Engine(Engine.newWorld())
        assertNull(Kos.current(e.w))
        while (e.w.day < Kos.FALLBACK_DAY) e.sleep()
        assertEquals("melati", Kos.current(e.w)?.id)
    }

    @Test
    fun haggledRatmiCostsLessAndIbuHelpsWithTheFirstRoom() {
        val e = Engine(Engine.newWorld())
        val before = e.w.money
        val o = Kos.option("ratmi")
        assertTrue(Kos.canNego(e.w, o))
        assertNotNull(Kos.choose(e, o, nego = true))
        assertEquals(before + Kos.FIRST_HELP - Kos.NEGO_PRICE, e.w.money)
        assertEquals(Kos.NEGO_PRICE, Kos.price(e.w, o))
        assertFalse(Kos.canNego(e.w, o))
    }

    @Test
    fun residenceNeedsTheDepositToo() {
        val e = Engine(Engine.newWorld())
        e.w.money = 0
        assertNotNull(Kos.whyNot(e, Kos.option("residence")))
        assertNull(Kos.whyNot(e, Kos.option("ratmi")))
    }

    @Test
    fun twoMissedRentsMeanLeaving() {
        val e = Engine(Engine.newWorld())
        Kos.choose(e, Kos.option("melati"))
        val due = Kos.dueDay(e.w)!!
        e.w.day = due
        e.w.money = 0
        e.w.vars.remove("kiriman_berikut")
        Kos.morning(e)
        assertEquals(1, Kos.late(e.w))
        e.w.day = due + Kos.PERIOD
        e.w.money = 0
        Kos.morning(e)
        assertNull(Kos.current(e.w))
        assertTrue(e.w.has(Kos.EVICTED))
        // Finding a new room clears it.
        e.w.money = 2_000_000
        assertNotNull(Kos.choose(e, Kos.option("ratmi")))
        assertFalse(e.w.has(Kos.EVICTED))
    }

    @Test
    fun ibuSendsMoneyEveryThirtyDays() {
        val e = Engine(Engine.newWorld())
        Kos.choose(e, Kos.option("ratmi"))
        val next = e.w.vars["kiriman_berikut"]!!
        e.w.day = next - 1
        val m = e.w.money
        e.w.day = next
        e.w.vars["kos_bayar"] = next + 5
        Kos.morning(e)
        assertEquals(m + Kos.MONTHLY, e.w.money)
        assertEquals(next + Kos.PERIOD, e.w.vars["kiriman_berikut"])
    }
}
