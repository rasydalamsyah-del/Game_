package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Kejadian
import com.rudi.game.story.Life
import com.rudi.game.story.Needs
import com.rudi.game.story.Tanggal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
            ramadanOnes += today.count { f -> listOf("patroli_sahur", "bukber_grup", "bukber_alumni", "takjil_tetangga").any { f.startsWith("kej_hari_$it@") } }
            // Keep the body fed so nothing else (fainting) gets in the way.
            for (n in Needs.ALL) Needs.set(e.w, n, 80)
            Kejadian.pending(e.w)?.let { Kejadian.choose(e, it.picks.indices.last) }
            e.w.minutes = 21 * 60; e.w.location = "rumah"
        }
        assertTrue("a month of sahur has its small events ($events)", events >= 5)
        assertTrue("some of them are Ramadan's own ($ramadanOnes)", ramadanOnes >= 1)
    }

    @Test fun ramadanEventsOnlyInRamadan() {
        val ids = listOf("patroli_sahur", "bukber_grup", "bukber_alumni", "takjil_tetangga")
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        val outside = Kejadian.all.filter { it.id in ids }
        assertEquals(4, outside.size)
        e.w.day = Tanggal.ramadans[0].start - 20
        assertTrue(outside.none { it.cond(e) })
        e.w.day = Tanggal.ramadans[0].start + 3
        assertTrue(outside.any { it.cond(e) })
    }

    /** Review 16.40: the events fit the morning they arrive in, and the bukber is an evening at the warung. */
    @Test fun ramadanEventsFitTheMorning() {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        val r = Tanggal.ramadans[0]
        e.w.day = r.start + 3; e.w.minutes = 7 * 60; e.w.location = "rumah"; e.w.money = 1_000_000
        e.w.unlocked += "contact:salsa"
        val patrol = Kejadian.all.first { it.id == "patroli_sahur" }
        assertFalse("no three o'clock in a morning event", patrol.text.contains("tiga pagi"))
        assertTrue(patrol.picks.none { it.label.contains("tidur", ignoreCase = true) || it.result.contains("tidur lagi") })

        // The neighbour's kolak goes into the bag for later, not into the stomach at seven.
        val makan = Needs.get(e.w, Needs.MAKAN)
        Kejadian.happen(e, Kejadian.all.first { it.id == "takjil_tetangga" })
        assertEquals(makan, Needs.get(e.w, Needs.MAKAN))
        assertEquals(1, e.w.bag["kolak"])

        // Saying yes in the morning eats nothing; the evening at Warung Bu Sri does.
        val bukber = Kejadian.all.first { it.id == "bukber_grup" }
        Kejadian.happen(e, bukber)
        assertEquals(bukber, Kejadian.pending(e.w))
        val money = e.w.money
        assertNotNull(Kejadian.choose(e, 0))
        assertEquals(money, e.w.money)
        assertEquals(makan, Needs.get(e.w, Needs.MAKAN))
        val evening = HomeLife.all.first { it.id == "bukber_dadakan" }
        e.w.location = "warung"
        assertNotNull("not before five", HomeLife.blocked(e, evening))
        e.w.minutes = 17 * 60 + 30
        assertNull(HomeLife.blocked(e, evening))
        assertNotNull(HomeLife.doIt(e, evening))
        assertEquals(money - 30_000, e.w.money)
        assertTrue(Needs.get(e.w, Needs.MAKAN) > makan)
        // One iftar a night: the mosque's is not on top of it.
        e.w.location = "masjid"; e.w.minutes = 19 * 60
        assertFalse(HomeLife.offered(e.w, HomeLife.all.first { it.id == "buka_puasa" }))
        // Gone the next morning.
        e.sleep()
        assertFalse(HomeLife.offered(e.w, evening))

        // Never beside the class's own bukber at Kafe Lentera, and not once the class has graduated.
        e.w.day = r.start + 10; e.w.minutes = 7 * 60
        assertFalse(bukber.cond(e))
        e.w.day = r.start + 3
        e.w.flags += "lulus"
        assertFalse(bukber.cond(e))
        assertTrue("a small reunion instead", Kejadian.all.first { it.id == "bukber_alumni" }.cond(e))
    }
}
