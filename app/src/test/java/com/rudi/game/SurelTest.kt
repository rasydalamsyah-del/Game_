package com.rudi.game

import com.rudi.game.story.Campus
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Kejadian
import com.rudi.game.story.Life
import com.rudi.game.story.Persona
import com.rudi.game.story.Puasa
import com.rudi.game.story.Skripsi
import com.rudi.game.story.Surel
import com.rudi.game.story.Tanggal
import com.rudi.game.story.World
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Rudi's ask of 25 December: official mail from the schedules (KRS, UTS, UAS, grades, graduation, payslips), and Ibu on Idulfitri. */
class SurelTest {
    @Before fun quiet() { Kejadian.quiet = true }
    @After fun loud() { Kejadian.quiet = false }

    private fun afterBab1(day: Int): Engine {
        val e = Engine(World())
        e.w.flags += Life.DONE
        e.w.unlocked += "app:mail"
        e.w.day = day; e.w.minutes = 9 * 60
        Persona.use(e.w)
        return e
    }

    @Test fun aSemesterSendsItsTimetablesAndGrades() {
        val s = 1; val base = s * Campus.SEMESTER
        val e = afterBab1(base + 1); e.refresh()
        assertTrue(e.inbox().any { it.id == "surel_krs_2" })
        e.w.day = base + Campus.UTS_WEEK - 6; e.refresh()
        val uts = e.inbox().first { it.id == "surel_uts_2" }
        assertEquals(Campus.APP, uts.open)
        assertTrue(Persona.text(e.mailBody(uts)).contains(Tanggal.text(base + Campus.UTS_WEEK)))
        e.w.day = base + Campus.LECTURE_END + 1; e.refresh()
        val grades = e.inbox().first { it.id == "surel_nilai_2" }
        assertTrue(e.mailBody(grades).startsWith("Nilai semester 2 sudah keluar"))
        // Newest first.
        assertEquals("surel_nilai_2", e.inbox().first().id)
        // A timetable whose exams are over never arrives late, but one that came stays.
        val late = afterBab1(base + Campus.UTS_WEEK + 20); late.refresh()
        assertFalse(late.inbox().any { it.id == "surel_uts_2" })
        assertTrue(e.inbox().any { it.id == "surel_uts_2" })
        // A graduate gets no more timetables.
        e.w.flags += "lulus"; e.w.day = 4 * Campus.SEMESTER + Campus.UTS_WEEK; e.refresh()
        assertFalse(e.inbox().any { it.id == "surel_uts_5" })
    }

    @Test fun theInvitationIsForYourOwnCeremony() {
        val e = afterBab1(Skripsi.WISUDA - 20)
        e.w.flags += "lulus"; e.w.vars[Skripsi.HARI_LULUS] = Skripsi.WISUDA - 30
        e.w.day = Skripsi.WISUDA - 10; e.refresh()
        assertTrue(e.inbox().any { it.id == "surel_wisuda_${Skripsi.WISUDA}" })
        assertFalse(e.inbox().any { it.id == "surel_wisuda_${Skripsi.WISUDA_DAYS[1]}" })
        // Once arrived it stays, even after the day.
        e.w.day = Skripsi.WISUDA + 30; e.refresh()
        assertTrue(e.inbox().any { it.id == "surel_wisuda_${Skripsi.WISUDA}" })
    }

    @Test fun aMonthWithWagesGetsItsPayslip() {
        val first = (World.LAST_DAY + 40..World.LAST_DAY + 120).first { d -> Tanggal.datesOf(d).any { it.first == 1 } }
        val e = afterBab1(first - 5)
        Surel.countWage(e.w, 120_000); Surel.countWage(e.w, 80_000)
        e.w.day = first; e.refresh()
        val slip = e.inbox().first { it.id.startsWith("surel_slip_") }
        assertEquals("pay", slip.open)
        assertTrue(e.mailBody(slip), e.mailBody(slip).contains("2 kali kerja, total Rp 200.000"))
        // A month without wages sends nothing.
        val next = (first + 1..first + 40).first { d -> Tanggal.datesOf(d).any { it.first == 1 } }
        e.w.day = next; e.refresh()
        assertEquals(1, e.inbox().count { it.id.startsWith("surel_slip_") })
    }

    @Test fun neverMoreThanTwoInAWeek() {
        // Two lives: one who passes at the first defence (no timetables after, the first ceremony), one still
        // studying (no invitation). Each with a payslip every month.
        val student = Surel.mails.filter { !it.id.startsWith("surel_wisuda_") }
        val graduate = Surel.mails.filter { m -> if (m.id.startsWith("surel_wisuda_")) m.id == "surel_wisuda_${Skripsi.WISUDA}" else ("lulus" !in m.cond.none || m.cond.dayFrom <= Skripsi.SIDANG_1) }
        for (life in listOf(student, graduate)) {
            // Two answers to one choice (Pak Seno's notes) come on the same day, and only one of them arrives.
            val days = life.distinctBy { it.id.removeSuffix("_jawab").removeSuffix("_bimbingan") + "@" + it.cond.dayFrom }.map { it.cond.dayFrom }.sorted()
            for (d in days) assertTrue("week of ${Tanggal.text(d)}", days.count { it in d until d + 7 } <= 2)
        }
    }

    @Test fun ibuNamesTheFastOnIdulFitri() {
        val r = Tanggal.ramadans[0]
        val e = afterBab1(r.start + 1)
        e.w.minutes = 7 * 60; e.w.location = "rumah"; e.refresh()
        assertNotNull(HomeLife.doIt(e, HomeLife.all.first { it.id == "puasa" }))
        e.advance(Puasa.MAGRIB - e.w.minutes); e.refresh()
        assertEquals(1, e.w.v(Surel.fastVar(r)))
        val held = Content.beats.first { it.id == "ibu_idulfitri_puasa_${r.start}" }
        val plain = Content.beats.first { it.id == "ibu_idulfitri_${r.start}" }
        e.w.day = r.lebaran; e.w.minutes = 21 * 60
        assertTrue(held.cond.ok(e.w)); assertFalse(plain.cond.ok(e.w))
        assertTrue(Persona.text(held.msgs[1].text).contains("tuntas 1 hari"))
        // One who didn't fast hears only that Ibu is proud.
        val other = afterBab1(r.lebaran); other.w.minutes = 21 * 60
        assertTrue(plain.cond.ok(other.w)); assertFalse(held.cond.ok(other.w))
        assertFalse(plain.msgs.any { it.text.contains("puasa") })
    }

    /** Review 25 Dec: no scholarship congratulations without the scholarship, Ibu reaches those home for Lebaran, and the invitation fits the story. */
    @Test fun theMailsTellOnlyWhatHappened() {
        val base = Campus.SEMESTER
        val e = afterBab1(base + Campus.LECTURE_END + 1)
        val grades = Content.mails.first { it.id == "surel_nilai_2" }
        assertFalse(e.mailBody(grades).contains("beasiswa"))
        e.w.flags += "beasiswa_prestasi_1"
        assertTrue(e.mailBody(grades).contains("beasiswa prestasi Rp 1.500.000 sudah masuk"))
        val invite = Content.mails.first { it.id == "surel_wisuda_${Skripsi.WISUDA}" }
        assertFalse(invite.body.contains("Tata Usaha")); assertFalse(invite.body.contains("dua tamu"))
        // Home for Lebaran: the night away wakes on Idulfitri, and Ibu writes once you're back.
        val r = Tanggal.ramadans[0]
        val home = afterBab1(r.lebaran - 1)
        home.apply(listOf(com.rudi.game.story.Effect.Overnight(6 * 60)))
        assertTrue(home.w.has(Surel.homeFlag(r)))
        home.w.day = r.lebaran + 1; home.w.minutes = 21 * 60
        val back = Content.beats.first { it.id == "ibu_idulfitri_pulang_${r.start}" }
        assertTrue(back.cond.ok(home.w))
        assertFalse(Content.beats.first { it.id == "ibu_idulfitri_${r.start}" }.cond.ok(home.w))
    }
}
