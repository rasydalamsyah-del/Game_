package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Campus
import com.rudi.game.story.Catalog
import com.rudi.game.story.Content
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Life
import com.rudi.game.story.Lowongan
import com.rudi.game.story.Mimpi
import com.rudi.game.story.Needs
import com.rudi.game.story.Puasa
import com.rudi.game.story.Susulan
import com.rudi.game.story.Tanggal
import com.rudi.game.story.courierFee
import com.rudi.game.story.giveItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The review of 26 Dec: calendar hours, makeup exams, fasting, the moon, jobs, money in chats. */
class Review27Test {

    private fun afterBab1(way: String = "janji"): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, way))
        Life.goOn(e)
        return e
    }

    @Test
    fun bukitLetsYouInAtNoonForAMeeting() {
        val e = afterBab1()
        e.w.day = 115; e.w.minutes = 12 * 60; e.w.flags += "aira_bukit_siang"; e.w.flags -= "hujan"
        assertTrue(e.placeOpen(Content.place("bukit")))
        e.w.flags -= "aira_bukit_siang"
        assertFalse(e.placeOpen(Content.place("bukit")))
    }

    @Test
    fun anEarlyPlanWakesYouInTime() {
        val e = afterBab1()
        e.w.day = 161; e.w.flags += "bantu_salsa"
        e.sleep()
        assertEquals(162, e.w.day)
        // Salsa at 05.00 at the station, 30 minutes away: up at 04.00.
        assertEquals(4 * 60, e.w.minutes)
    }

    @Test
    fun makeupsComeAfterExamWeekOnAClassDay() {
        for (q in Campus.quizzes.filter { Campus.isExam(it) }) {
            val d = Susulan.day(q)
            assertTrue(Campus.weekday(d) >= 0)
            assertFalse(Tanggal.noClass(d))
            assertTrue("makeup of ${q.id} on another exam's day", Campus.quizzes.none { Campus.isExam(it) && it.day == d })
        }
    }

    @Test
    fun aMakeupIsInKalenderAndCanBeStudiedFor() {
        val e = afterBab1()
        val q = Campus.quizzes.first { Campus.isExam(it) && it.day > e.w.day }
        e.w.flags += Susulan.grantedFlag(q)
        e.w.vars[Campus.quizKey(q)] = 0
        val d = Susulan.day(q)
        assertTrue(e.calendarFor(d).any { it.title.startsWith("Ujian susulan") })
        e.w.day = d - 1
        assertEquals(q.id, Campus.quizToStudy(e.w)?.id)
    }

    @Test
    fun everyChatCanBeAnsweredWithAnEmptyWallet() {
        for (b in Content.beats) if (b.replies.isNotEmpty())
            assertTrue("${b.id} has only replies that cost money", b.replies.any { r -> r.effects.none { it is Effect.Money && it.amount < 0 } })
    }

    @Test
    fun aMakeUpFastPaysOneDay() {
        val e = afterBab1()
        val day = (200..400).first { !Tanggal.ramadan(it) && !Tanggal.ramadan(it + 1) }
        e.w.day = day; e.w.minutes = 6 * 60; e.w.location = "rumah"
        e.w.flags -= Engine.RAMADAN
        e.w.vars[Puasa.MAKE_UP] = 2
        val a = HomeLife.all.first { it.id == "puasa_ganti" }
        assertEquals(null, HomeLife.blocked(e, a))
        assertNotNull(HomeLife.doIt(e, a))
        assertTrue(Puasa.fasting(e.w.also { it.minutes = 12 * 60 }))
        e.w.minutes = Puasa.MAGRIB
        Puasa.check(e)
        assertEquals(1, e.w.v(Puasa.MAKE_UP))
        assertEquals("Utang puasa: 1 hari", Puasa.status(e.w))
    }

    @Test
    fun aFullMoonEachLunarMonth() {
        assertTrue(Life.fullOn(14))
        assertEquals(0, Life.daysToFull(14))
        val n = (15..Life.WRITTEN_DAYS).count { Life.fullOn(it) }
        // About 13 a year over four calendar years.
        assertTrue("full moons: $n", n in 44..54)
    }

    @Test
    fun aWeakTestIsTurnedDown() {
        val e = afterBab1()
        val o = Lowongan.opening("kurir")
        e.w.vars[Campus.FISIK] = 18
        e.w.minutes = 10 * 60
        assertNotNull(Lowongan.apply(e, o, score = 20))
        e.sleep()
        assertFalse(Lowongan.hired(e.w, "kurir"))
        e.w.vars.remove("lamar_kurir")
        e.w.minutes = 10 * 60
        assertNotNull(Lowongan.apply(e, o, score = 70))
        e.sleep()
        assertTrue(Lowongan.hired(e.w, "kurir"))
    }

    @Test
    fun lebaranShiftsAreNotSkipped() {
        val e = afterBab1()
        val r = Tanggal.ramadans.first { it.lebaran > 30 }
        e.unlock("job:bengkel")
        e.w.vars["kerja_mulai_bengkel"] = r.lebaran - 10
        val job = Content.jobs.first { it.id == "bengkel" }
        e.w.day = (r.lebaran - 1..r.lebaran + 1).first { job.onShift(it) }
        e.sleep()
        assertEquals(0, e.w.v("shift_lewat_bengkel"))
    }

    @Test
    fun theGraduationDreamFollowsTheGraduation() {
        val e = afterBab1()
        e.w.day = 1000
        e.w.flags += "wisuda_selesai"
        e.sleep()
        assertTrue(e.w.has("mimpi_wisuda"))
        assertTrue(Mimpi.dreamed(e.w).any { it.title == "Mimpi: dua penumpang" })
    }

    @Test
    fun aGiftByCourierCosts() {
        val e = afterBab1()
        e.unlock("contact:ibu")
        e.w.bag["pot_melati"] = 1
        val before = e.w.money
        assertTrue(e.giveItem("pot_melati", "ibu").ok)
        assertEquals(before - e.courierFee("ibu"), e.w.money)
        assertTrue(Catalog.shop("toko_bunga")!!.items.contains("pot_melati"))
    }
}
