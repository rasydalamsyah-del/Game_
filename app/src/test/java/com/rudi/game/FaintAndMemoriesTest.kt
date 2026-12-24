package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Life
import com.rudi.game.story.Needs
import com.rudi.game.story.Pingsan
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Review of 24 December, 11.37 and 12.37: fainting, the Log across scenes, and the memories of years two to four. */
class FaintAndMemoriesTest {

    private fun afterBab1(): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        return e
    }

    @Test fun aShiftMissedByFaintingIsNotSkipping() {
        val e = afterBab1()
        val job = Content.jobs.first { it.shifts.isNotEmpty() }
        while (!job.onShift(e.w.day)) e.sleep()
        e.w.unlocked += "job:" + job.id
        e.w.vars["kerja_mulai_" + job.id] = 0
        e.w.minutes = 12 * 60; e.w.location = "taman"
        Needs.set(e.w, Needs.SEHAT, 0)
        assertNotNull(Pingsan.happen(e))
        assertEquals("not counted as a missed shift", 0, e.w.v("shift_lewat_" + job.id))
        assertTrue("still hired", "job:" + job.id in e.w.unlocked)
        // An ordinary missed shift still counts.
        e.sleep()
        while (!job.onShift(e.w.day)) e.sleep()
        e.sleep()
        assertEquals(1, e.w.v("shift_lewat_" + job.id))
    }

    @Test fun theNurseNamesTheCause() {
        val e = afterBab1()
        e.w.minutes = 13 * 60; e.w.location = "taman"
        Needs.set(e.w, Needs.SEHAT, 15)
        Needs.hurt(e.w, "basi", 15)
        assertEquals(0, Needs.get(e.w, Needs.SEHAT))
        assertTrue(Needs.hurtLine(e.w)!!.contains("15 dari makanan basi"))
        assertEquals("basi", Pingsan.cause(e.w))
        val s = Pingsan.happen(e)!!
        val said = s.lines.filterIsInstance<com.rudi.game.story.Line.Say>().filter { it.who == "Perawat" }.joinToString(" ") { it.text }
        assertTrue(said, "keracunan" in said)
        assertTrue("no word of sleeping on the street", "bukan di jalan" !in said)
    }

    @Test fun faintingOnWakingKeepsTheSameDay() {
        val e = afterBab1()
        e.sleep()
        val day = e.w.day
        assertEquals(7 * 60, e.w.minutes)
        Needs.set(e.w, Needs.SEHAT, 0)
        val s = Pingsan.happen(e)!!
        assertEquals("the same morning goes to the IGD, not a second lost day", day, e.w.day)
        assertEquals(Pingsan.PLACE, e.w.location)
        assertTrue(s.lines.first().let { it is com.rudi.game.story.Line.Say && "bangun dari kasur" in it.text })
    }

    @Test fun warningSaysWhatHappensAtZero() {
        val w = World()
        Needs.set(w, Needs.SEHAT, 8)
        assertTrue(Needs.warnings(w).any { "pingsan" in it && "IGD" in it })
    }

    @Test fun theLogKeepsTheLastTwoHundredLines() {
        val w = World()
        for (i in 1..260) { w.day = 10 + i / 20; w.said("Adegan ${i / 20}", if (i % 2 == 0) "Aira" else "", "Baris $i") }
        assertEquals(World.DIALOG_KEEP, w.dialog.size)
        assertEquals("Baris 260", w.dialog.last().text)
        assertEquals("Baris 61", w.dialog.first().text)
        assertEquals(w.dialog, World.fromJson(w.toJson()).dialog)
    }

    @Test fun laterYearsLeaveMemories() {
        val titles = com.rudi.game.story.Kenangan.titles
        assertEquals(com.rudi.game.story.Kenangan.titles.size, titles.size)
        assertEquals(titles.size, com.rudi.game.story.Kenangan.hints.size)
        assertEquals(titles.size, com.rudi.game.story.Kenangan.notes.size)
        val scenes = (Content.scenes + Content.moreScenes).map { it.id }
        for (cg in 14 until com.rudi.game.story.Kenangan.titles.size) {
            assertTrue("picture $cg", java.io.File("src/main/assets/art/cg_$cg.jpg").exists())
            assertTrue("a scene opens memory $cg", scenes.any { Content.laterMemory(it) == cg })
        }
        assertEquals(19, Content.laterMemory("wisuda"))
        assertEquals(18, Content.laterMemory("sidang_ulang"))
        assertNull(Content.laterMemory("wisuda_aira_hadir"))
        assertTrue(java.io.File("src/main/assets/art/cg_21_f.jpg").exists())
        assertEquals("ayah_batik", Content.outfit("aula_wisuda", "ayah"))
        assertTrue(java.io.File("src/main/assets/art/portrait_ayah_batik.webp").exists())
        assertNull(Content.outfit("rumah", "ayah"))
    }

    @org.junit.After fun eventsBack() { com.rudi.game.story.Kejadian.quiet = false }

    @Test fun faintingNeverPays() {
        com.rudi.game.story.Kejadian.quiet = true   // no lost wallet on the morning in the IGD
        assertEquals(150_000L, Pingsan.bill(3_000_000))
        assertEquals(40_000L, Pingsan.bill(400_000))
        assertEquals(25_000L, Pingsan.bill(60_000))
        assertEquals("never the last Rp 20.000", 0L, Pingsan.bill(10_000))
        assertEquals(15_000L, Pingsan.bill(35_000))
        val e = afterBab1()
        assertNotNull(com.rudi.game.story.Kos.nextTransfer(e.w))
        e.w.money = 10_000
        e.w.minutes = 12 * 60; e.w.location = "taman"
        Needs.set(e.w, Needs.SEHAT, 0)
        Pingsan.happen(e)
        assertEquals("Ibu sends part of next month early", 10_000 + Pingsan.HELP, e.w.money)
        assertEquals(Pingsan.HELP.toInt(), e.w.v(Pingsan.ADVANCED))
        // A second faint soon after brings no more.
        e.sleep()
        e.w.money = 10_000
        e.w.minutes = 12 * 60; e.w.location = "taman"
        Needs.set(e.w, Needs.SEHAT, 0)
        Pingsan.happen(e)
        assertEquals("no more money, but never nothing left", 10_000L, e.w.money)
        // Rice from home instead, cooked in your room for nothing.
        assertEquals(Pingsan.RICE, e.w.bag["beras"])
        val nasi = com.rudi.game.story.HomeLife.all.first { it.id == "nasi" }
        assertEquals(0L, nasi.price)
        assertEquals("beras", nasi.needs)
        // The next monthly transfer is that much smaller.
        val due = com.rudi.game.story.Kos.nextTransfer(e.w)!!
        while (e.w.day < due) e.sleep()
        val got = e.w.txns.last { it.label.startsWith("Kiriman bulanan") }.amount
        assertEquals(com.rudi.game.story.Kos.MONTHLY - Pingsan.HELP, got)
        assertEquals(0, e.w.v(Pingsan.ADVANCED))
    }
}
