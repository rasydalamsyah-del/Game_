package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Life
import com.rudi.game.story.Romance
import com.rudi.game.story.Unlocks
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LifeTest {

    private fun afterBab1(way: String = "janji"): Engine {
        val e = Engine(Engine.newWorld())
        val end = AutoPlay.run(e, way)
        assertNotNull(end)
        Life.goOn(e)
        return e
    }

    @Test
    fun lifeGoesOnAfterTheFestival() {
        val e = afterBab1()
        assertNull(e.w.ending)
        assertEquals(World.LAST_DAY + 1, e.w.day)
        assertTrue(Life.bab1Done(e.w))
        assertEquals("janji", Life.bab1Ending(e.w))
        assertEquals(2, Life.chapter(e.w.day).number)
        assertEquals("Bab 2 · Semester 1", Life.dayLabel(e.w))
        // Days keep coming: no ending on the nights after the festival.
        repeat(10) { e.sleep() }
        assertNull(e.w.ending)
        assertEquals(25, e.w.day)
        assertEquals(3, Life.chapter(e.w.day).number)
        assertFalse(Content.weatherOn(e.w.day).text.contains("purnama"))
    }

    @Test
    fun bab2BringsTheFamilyHome() {
        val e = afterBab1()
        AutoPlay.passTo(e, 15 * 60 + 40)
        assertTrue("Ibu shares Ayah's number", Unlocks.contactOpen(e.w, "ayah"))
        e.w.location = "rumah"
        val scene = e.travel("stasiun")
        assertNotNull(scene)
        assertEquals("ayah_pulang", scene!!.id)
        e.finishScene(scene)
        AutoPlay.passTo(e, 21 * 60 + 30)
        assertTrue(Unlocks.contactOpen(e.w, "nadia"))
        assertTrue(Unlocks.contactOpen(e.w, "grup_keluarga"))
        assertTrue(e.messages("grup_keluarga").any { it.from == "ayah" })
        // Family never comes into romance, and Nadia is a child.
        for (w in listOf(e.w)) { assertFalse(Romance.canRomance(w, "ayah")); assertFalse(Romance.canRomance(w, "nadia")) }
    }

    @Test
    fun aGameStillInBab1SeesNothingOfBab2() {
        val e = Engine(Engine.newWorld())
        AutoPlay.run(e, "janji", World.LAST_DAY - 1)
        assertFalse(Unlocks.contactOpen(e.w, "ayah"))
        assertEquals("Hari ${e.w.day} dari ${World.LAST_DAY}", Life.dayLabel(e.w))
    }

    @Test
    fun bab3BringsTheClass() {
        val e = afterBab1()
        while (e.w.day < 24) e.sleep()   // Monday of the third week
        AutoPlay.passTo(e, 21 * 60)
        for (id in listOf("seno", "nayla", "fikri", "gilang", "grup_kelompok")) assertTrue(id, Unlocks.contactOpen(e.w, id))
        assertTrue(e.messages("grup_kelompok").map { it.from }.toSet().containsAll(setOf("fikri", "gilang", "nayla")))
        // Wulan is met in the campus canteen.
        e.sleep()
        e.w.minutes = 11 * 60 + 30; e.w.location = "rumah"
        val scene = e.travel("kantor")
        assertNotNull(scene)
        assertEquals("kantin_wulan", scene!!.id)
        e.finishScene(scene)
        assertTrue(Unlocks.contactOpen(e.w, "wulan"))
        // The advisor is a lecturer: never in romance. Classmates are adults.
        assertFalse(Romance.canRomance(e.w, "seno"))
        for (id in listOf("nayla", "fikri", "gilang", "salsa", "reza", "putri", "wulan", "damar"))
            assertTrue(id, Content.contact(id)!!.age >= 18)
        assertTrue(Romance.canRomance(e.w, if (e.w.playerGender == "L") "nayla" else "fikri"))
    }

    @Test
    fun bab4IsTheMidterms() {
        val e = afterBab1()
        // Live every day (answering what comes) up to the Saturday before the midterms.
        while (e.w.day < 43) { AutoPlay.passTo(e, 21 * 60); e.sleep() }
        AutoPlay.passTo(e, 21 * 60)
        assertTrue(e.messages("seno").any { it.text.contains("{tgl:45} sampai {tgl:49}") })
        // One midterm a day, Monday to Friday.
        for (d in 45..49) assertEquals(1, com.rudi.game.story.Campus.quizzes.count { it.title == "UTS" && it.day == d })
        while (e.w.day < 55) { AutoPlay.passTo(e, 21 * 60); e.sleep() }
        AutoPlay.passTo(e, 21 * 60)
        assertTrue(e.w.has("info_beasiswa"))
        assertNull(e.w.ending)
    }
}
