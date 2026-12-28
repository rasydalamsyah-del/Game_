package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Campus
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Kejadian
import com.rudi.game.story.Life
import com.rudi.game.story.Needs
import com.rudi.game.story.Persona
import com.rudi.game.story.Susulan
import com.rudi.game.story.World
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Reviews of 25 December, 14.37 to 26 December 00.37: makeup exams, studying for exam week, mail, names. */
class Review26Test {
    @Before fun quiet() { Kejadian.quiet = true }
    @After fun loud() { Kejadian.quiet = false }

    private fun afterBab1(): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        return e
    }

    private fun uts(): Campus.Quiz = Campus.quizzes.first { it.title == "UTS" && Campus.courseOn(it.day)?.id == it.course }

    @Test fun aMissedExamBringsPakSenoNextMorning() {
        val e = afterBab1()
        val q = uts()
        e.w.day = q.day; e.w.minutes = 12 * 60; Needs.set(e.w, Needs.SEHAT, 20); e.refresh()
        assertTrue(e.w.has(Susulan.missedFlag(q)) && e.w.has(Susulan.illFlag(q)))
        e.unlock("contact:seno")
        e.w.day = q.day + 1; e.w.minutes = 7 * 60; Needs.set(e.w, Needs.SEHAT, 80); e.refresh()
        // The morning plays out, answering what comes with the first reply.
        AutoPlay.passTo(e, 11 * 60)
        assertTrue("Pak Seno writes first", "seno_susulan_sakit_" + q.id in e.w.delivered)
        assertTrue(e.w.has(Susulan.grantedFlag(q)))
        // On its day, at Kampus: scored at most 80, and the exam no longer counts as 0.
        e.w.day = Susulan.day(q); e.w.minutes = 10 * 60; e.w.location = Campus.PLACE
        assertEquals(q, Susulan.today(e.w))
        assertNull(Susulan.blocked(e.w, q))
        assertNotNull(Susulan.take(e, q))
        val score = e.w.vars[Campus.quizKey(q)]!!
        assertTrue(score in 1..Susulan.CAP)
        assertTrue(Susulan.pending(e.w).isEmpty())
    }

    @Test fun missingAnExamWhileWellIsAnsweredWithoutAMakeup() {
        val e = afterBab1()
        val q = uts()
        e.w.day = q.day; e.w.minutes = 12 * 60; Needs.set(e.w, Needs.SEHAT, 90); e.refresh()
        assertFalse(e.w.has(Susulan.illFlag(q)))
        e.unlock("contact:seno")
        e.w.day = q.day + 1; e.w.minutes = 7 * 60; e.refresh()
        AutoPlay.passTo(e, 11 * 60)
        assertTrue("seno_susulan_" + q.id in e.w.delivered)
        assertTrue(Susulan.pending(e.w).isEmpty())
        // The makeup day is a weekday.
        assertTrue(Campus.weekday(Susulan.day(q)) >= 0)
    }

    @Test fun aWeekendOfStudyReadiesMondayThenTuesday() {
        val e = afterBab1()
        val mon = Campus.quizzes.first { it.title == "UTS" && Campus.weekday(it.day) == 0 }
        val tue = Campus.quizzes.first { it.title == "UTS" && it.day == mon.day + 1 }
        e.w.day = mon.day - 2; e.w.minutes = 9 * 60; e.w.location = "rumah"; for (n in Needs.ALL) Needs.set(e.w, n, 90)
        val study = Campus.study.first { it.id == "belajar" }
        assertNotNull(Campus.doActivity(e, study))
        assertTrue(Campus.prepared(e.w, mon))
        e.w.day = mon.day - 1; e.w.minutes = 9 * 60; e.w.doneEvents.removeAll { it.contains("belajar") }; for (n in Needs.ALL) Needs.set(e.w, n, 90)
        e.w.flags.removeAll { it.startsWith("aktivitas_") || it.contains("belajar@") }
        assertEquals(tue, Campus.quizToStudy(e.w))
    }

    @Test fun mailWaitingForAReplyIsMarkedAndFoundAfterDeleting() {
        val e = afterBab1()
        // A mail still open for a reply today (some close on a date written in them).
        val m = Content.mails.first { it.actions.isNotEmpty() && it.cond.all.all { f -> f == com.rudi.game.story.Life.DONE } && it.actions.any { a -> a.dayTo >= e.w.day } }
        e.w.vars["surel_hari_" + m.id] = e.w.day
        assertTrue(e.needsReply(m))
        e.w.deletedMail += m.id
        assertTrue(e.trash().contains(m))
        assertEquals(m, e.mailById(m.id))
    }

    @Test fun namesKeepApostrophesAndHyphens() {
        assertEquals("Ma’ruf", Persona.cleanName("Ma’ruf", "L"))
        assertEquals("Nur'aini", Persona.cleanName("Nur'aini", "P"))
        assertEquals("Siti-Aisyah", Persona.cleanName("-Siti-Aisyah-", "P"))
    }
}
