package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Life
import com.rudi.game.story.Mimpi
import com.rudi.game.story.Percaya
import com.rudi.game.story.Romance
import com.rudi.game.story.canConfess
import com.rudi.game.story.confess
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Bab 5 and 6, trust and lies, and the parallel dreams. */
class LateLifeTest {

    private fun afterBab1(way: String = "janji"): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, way))
        Life.goOn(e)
        return e
    }

    /** Live each day up to [day], answering whatever comes with the first reply. */
    private fun liveTo(e: Engine, day: Int) { while (e.w.day < day) { AutoPlay.passTo(e, 21 * 60); e.sleep() } }

    @Test
    fun trustStartsAtFiftyAndALieCostsWhenFound() {
        val e = afterBab1()
        assertEquals(50, Percaya.trust(e.w, "ibu"))
        assertFalse(Percaya.touched(e.w, "ibu"))
        e.apply(Percaya.lie("ibu", "x"))
        assertEquals(50, Percaya.trust(e.w, "ibu"))
        assertTrue(e.w.has("bohong_x"))
        e.apply(Percaya.found("ibu", "x"))
        assertEquals(30, Percaya.trust(e.w, "ibu"))
        assertEquals("Tidak percaya", Percaya.label(30))
    }

    @Test
    fun noTrustNoYes() {
        val e = afterBab1()
        val id = if (e.w.playerGender == "L") "nayla" else "fikri"
        e.unlock("contact:$id")
        e.w.vars[id] = Romance.CONFESS_OK + 1
        e.apply(listOf(Percaya.change(id, -20)))
        if (e.canConfess(id)) assertFalse(e.confess(id).accepted)
    }

    @Test
    fun theLieAboutGradesComesOutAtTheAnniversary() {
        val e = afterBab1()
        liveTo(e, 66)
        // Answer Ibu's question about grades with the lie (the second reply), by hand.
        e.w.flags += "bohong_nilai_ibu"
        liveTo(e, 70)
        assertTrue(e.w.has("terbongkar_nilai_ibu"))
        assertEquals(30, Percaya.trust(e.w, "ibu") - (if (e.w.has("jujur_nilai")) 5 else 0))
    }

    @Test
    fun theWestWindAndTheGrant() {
        val e = afterBab1()
        liveTo(e, 81)
        assertTrue(e.messages("ibu").any { it.text.contains("angin barat") })
        assertTrue(e.w.has("daftar_beasiswa_darurat"))   // the first reply applies
        val m = e.w.money
        liveTo(e, 89)
        assertTrue(e.w.has("beasiswa_darurat"))
        assertTrue(e.w.money > m)
        assertNull(e.w.ending)
    }

    @Test
    fun dreamsOfThePathNotTaken() {
        val e = afterBab1("pisah")
        liveTo(e, 16)
        assertTrue(e.w.memos.any { it.title.startsWith("Mimpi") && it.text.contains("mengejar kereta") })
        liveTo(e, 73)
        assertTrue(Mimpi.dreamed(e.w).any { it.id == "desa" })
        // Each once.
        assertEquals(Mimpi.dreamed(e.w).size, e.w.memos.count { it.title.startsWith("Mimpi") })
    }

    @Test
    fun noDreamsInBab1() {
        val e = Engine(Engine.newWorld())
        repeat(12) { e.sleep() }
        assertTrue(Mimpi.dreamed(e.w).isEmpty())
    }

    @Test
    fun theFirstSemesterEndsWithAReportAndABreak() {
        val e = afterBab1()
        e.w.flags += "incar_beasiswa"
        // A diligent student: every task done well, every class attended.
        liveTo(e, 113)
        AutoPlay.passTo(e, 12 * 60)
        // A makeup exam granted by Pak Seno (Susulan) is taken or lapses before the report.
        com.rudi.game.story.Susulan.pending(e.w).maxOfOrNull { com.rudi.game.story.Susulan.day(it) }?.let { liveTo(e, it + 1); AutoPlay.passTo(e, 12 * 60) }
        assertTrue(e.w.vars.containsKey("ips_0"))
        assertTrue(com.rudi.game.story.Campus.onBreak(e.w.day))
        assertNull(com.rudi.game.story.Campus.courseOn(e.w.day))
        assertTrue(e.messages("ibu").any { it.text.contains("Pulang ke desa") })
        liveTo(e, 141)
        assertTrue(e.w.has("bab8_selesai"))
        assertEquals(2, com.rudi.game.story.Campus.semester(e.w.day) + 1)
        assertNull(e.w.ending)
    }

    @Test
    fun aHighIpBringsTheScholarship() {
        val e = afterBab1()
        e.w.flags += "incar_beasiswa"
        e.w.day = 113
        // Every class attended and every task and quiz top marks in the first semester.
        for (c in com.rudi.game.story.Campus.courses) for (d in com.rudi.game.story.Campus.classDays(c, 112)) e.w.flags += "hadir_${c.id}@$d"
        for (t in com.rudi.game.story.Campus.tasks) if (t.given < 113) e.w.vars["tugas_" + t.id] = 95
        for (q in com.rudi.game.story.Campus.quizzes) if (q.day < 113) e.w.vars["kuis_nilai_" + q.id] = 95
        e.unlock("app:kuliah")
        val m = e.w.money
        com.rudi.game.story.Campus.tick(e)
        assertTrue(e.w.has("beasiswa_prestasi_0"))
        assertEquals(m + com.rudi.game.story.Campus.SCHOLARSHIP, e.w.money)
    }

    @Test
    fun theSecondSemesterHasItsOwnStory() {
        assertEquals(9, Life.chapter(141).number)
        assertEquals("Mesin perahu", Life.chapter(200).title)
        assertEquals(14, Life.chapter(280).number)
        assertEquals(15, Life.chapter(281).number)
        val e = afterBab1()
        liveTo(e, 200)
        assertTrue(e.w.has("tanya_damar_mesin"))   // the first reply asks Damar
        assertTrue(e.messages("damar").any { it.text.contains("pompa injeksi") })
        liveTo(e, 205)
        e.w.minutes = 5 * 60 + 40; e.w.location = "rumah"
        liveTo(e, 281)
        assertTrue(e.w.has("tahun1_selesai"))
        assertTrue(Mimpi.dreamed(e.w).any { it.id == "setahun" })
        assertNull(e.w.ending)
    }

    @Test
    fun yearTwoRunsToTheEnd() {
        assertEquals("Penelitian di desa", Life.chapter(340).title)
        assertEquals(26, Life.chapter(560).number)
        assertEquals(27, Life.chapter(561).number)
        assertTrue(com.rudi.game.story.Campus.quizzes.any { it.title == "UAS" && it.day == 528 })
        val e = afterBab1()
        liveTo(e, 300)
        assertTrue(e.w.has("asisten_seno"))   // the first reply says yes to Pak Seno
        liveTo(e, 344)
        e.w.minutes = 5 * 60 + 40; e.w.location = "rumah"
        assertNotNull(e.travel("stasiun"))
        liveTo(e, 562)
        assertTrue(e.w.has("tahun2_selesai"))
        assertTrue(Mimpi.dreamed(e.w).any { it.id == "duatahun" })
        assertNull(e.w.ending)
    }
}
