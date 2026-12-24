package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Kejadian
import com.rudi.game.story.Life
import com.rudi.game.story.Needs
import com.rudi.game.story.Tanggal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Review of 24 December, 15.37: a month of sahur alarms keeps its small events, and Ramadan has its own. */
class RamadanEventsTest {

    @Test fun sahurMorningsStillHaveEvents() {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        val r = Tanggal.ramadans[0]
        e.w.day = r.start - 1; e.w.minutes = 21 * 60; e.w.location = "rumah"; e.w.money = 5_000_000; e.refresh()
        assertNotNull(HomeLife.doIt(e, HomeLife.all.first { it.id == "alarm_sahur_on" }))
        var events = 0; var ramadanOnes = 0
        while (e.w.day < r.lebaran - 1) {
            e.sleep()
            assertTrue("woke for sahur on day ${e.w.day}", e.w.minutes < Kejadian.DAWN)
            val before = e.w.flags.count { it.startsWith("kej_hari_") && it.endsWith("@${e.w.day}") }
            assertEquals("nothing happens in the dark", 0, before)
            HomeLife.doIt(e, HomeLife.all.first { it.id == "sahur" })
            assertNotNull(HomeLife.doIt(e, HomeLife.all.first { it.id == "tidur_lagi" }))
            val today = e.w.flags.filter { it.startsWith("kej_hari_") && it.endsWith("@${e.w.day}") }
            events += today.size
            ramadanOnes += today.count { f -> listOf("patroli_sahur", "bukber_grup", "takjil_tetangga").any { f.startsWith("kej_hari_$it@") } }
            // Keep the body fed so nothing else (fainting) gets in the way.
            for (n in Needs.ALL) Needs.set(e.w, n, 80)
            Kejadian.pending(e.w)?.let { Kejadian.choose(e, it.picks.indices.last) }
            e.w.minutes = 21 * 60; e.w.location = "rumah"
        }
        assertTrue("a month of sahur has its small events ($events)", events >= 5)
        assertTrue("some of them are Ramadan's own ($ramadanOnes)", ramadanOnes >= 1)
    }

    @Test fun ramadanEventsOnlyInRamadan() {
        val ids = listOf("patroli_sahur", "bukber_grup", "takjil_tetangga")
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        val outside = Kejadian.all.filter { it.id in ids }
        assertEquals(3, outside.size)
        e.w.day = Tanggal.ramadans[0].start - 20
        assertTrue(outside.none { it.cond(e) })
        e.w.day = Tanggal.ramadans[0].start + 3
        assertTrue(outside.any { it.cond(e) })
    }
}
