package com.rudi.game

import com.rudi.game.story.Campus
import com.rudi.game.story.Engine
import com.rudi.game.story.Unlocks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusTest {

    private fun onDay(day: Int, at: Int, place: String = Campus.PLACE): Engine {
        val e = Engine(Engine.newWorld())
        while (e.w.day < day) e.sleep()
        e.w.minutes = at
        e.w.location = place
        return e
    }

    @Test
    fun lecturesAreOnWeekdaysFromMonday() {
        assertNull(Campus.courseOn(1))   // Saturday
        assertNull(Campus.courseOn(2))   // Sunday
        assertEquals("bind", Campus.courseOn(3)?.id)
        assertEquals("sos", Campus.courseOn(7)?.id)
        assertNull(Campus.courseOn(8))
        assertEquals("bind", Campus.courseOn(10)?.id)
        assertEquals("Senin", Campus.dayName(3))
        assertEquals("Jumat", Campus.dayName(14))
    }

    @Test
    fun goingToClassRaisesAkademikAndFillsTheGrade() {
        val e = onDay(3, 7 * 60 + 50)
        val before = Campus.stat(e.w, Campus.AKADEMIK)
        assertNull(Campus.attendBlocked(e))
        assertNotNull(Campus.attend(e))
        assertTrue(Campus.attended(e.w, Campus.course("bind"), 3))
        assertEquals(before + 3, Campus.stat(e.w, Campus.AKADEMIK))
        assertTrue("the lecture takes the morning", e.w.minutes >= 9 * 60 + 40)
        assertEquals(100, Campus.courseScore(e.w, Campus.course("bind")))
        assertEquals("Kamu sudah ikut kuliah hari ini.", Campus.attendBlocked(e))
    }

    @Test
    fun theDoorClosesHalfAnHourInAndAMissedClassCounts() {
        val e = onDay(3, 8 * 60 + 31)
        assertTrue(Campus.attendBlocked(e)!!.contains("Dosen tidak mengizinkan"))
        val f = onDay(3, 7 * 60, place = "rumah")
        assertTrue(Campus.attendBlocked(f)!!.contains("Peta"))
        val g = onDay(4, 7 * 60)
        assertEquals(1, Campus.absences(g.w, Campus.course("bind")))
        assertEquals(0, Campus.courseScore(g.w, Campus.course("bind")))
        assertNotNull(Campus.ip(g.w))
    }

    @Test
    fun assignmentsHaveDeadlines() {
        val e = onDay(3, 19 * 60, place = "rumah")
        val esai = Campus.task("esai")
        assertNull(Campus.taskBlocked(e, esai))
        assertNotNull(Campus.taskBlocked(e, Campus.task("lks")))   // given on day 4
        assertNotNull(Campus.doTask(e, esai))
        val score = Campus.taskScore(e.w, esai)!!
        assertTrue(score in 50..100)
        assertEquals("Sudah dikumpulkan.", Campus.taskBlocked(e, esai))
        // Left undone past its day, an assignment counts as zero.
        val late = onDay(8, 10 * 60, place = "rumah")
        assertEquals("Batas waktunya sudah lewat.", Campus.taskBlocked(late, esai))
        assertFalse(Campus.tasksOpen(late.w).any { it.id == "esai" })
    }

    @Test
    fun studyingBeforeAQuizPaysOff() {
        val quiz = Campus.quizzes.first { it.id == "kuis_ing" }
        val lazy = onDay(quiz.day, 7 * 60 + 45)
        val plain = Campus.quizScore(lazy.w, quiz)
        val keen = onDay(quiz.day - 1, 20 * 60, place = "rumah")
        assertNotNull(Campus.doActivity(keen, Campus.study.first { it.id == "belajar" }))
        assertTrue(Campus.prepared(keen.w, quiz))
        assertTrue(Campus.quizScore(keen.w, quiz) > plain)
        // The quiz is taken by going to class that day.
        while (keen.w.day < quiz.day) keen.sleep()
        keen.w.minutes = 7 * 60 + 45; keen.w.location = Campus.PLACE
        assertNotNull(Campus.attend(keen))
        assertTrue(Campus.quizKey(quiz) in keen.w.vars)
    }

    @Test
    fun aClubMeetsOnceAWeek() {
        val futsal = Campus.club("futsal")
        val day = (3..9).first { Campus.weekday(it) == futsal.weekday }
        val e = onDay(day, 16 * 60, place = futsal.place)
        assertEquals("Gabung dulu.", Campus.meetBlocked(e, futsal))
        Campus.join(e.w, "futsal")
        assertEquals("futsal", Campus.joined(e.w)?.id)
        val fisik = Campus.stat(e.w, Campus.FISIK)
        assertNotNull(Campus.meet(e, futsal))
        assertEquals(fisik + futsal.gain, Campus.stat(e.w, Campus.FISIK))
        assertEquals("Kamu sudah ikut hari ini.", Campus.meetBlocked(e, futsal))
        Campus.join(e.w, "sanggar")
        assertEquals("sanggar", Campus.joined(e.w)?.id)
        Campus.leave(e.w)
        assertNull(Campus.joined(e.w))
    }

    @Test
    fun statsStayWithinLimits() {
        val e = onDay(1, 10 * 60, place = "rumah")
        assertEquals(Campus.BASE, Campus.stat(e.w, Campus.SOSIAL))
        repeat(60) { Campus.raise(e.w, Campus.SOSIAL, 5) }
        assertEquals(Campus.MAX, Campus.stat(e.w, Campus.SOSIAL))
        assertEquals("A", Campus.letter(90).first)
        assertEquals("3,50", Campus.ipText(3.5))
    }

    @Test
    fun theAppOpensOnTheFirstDayOfLecturesAndAnnouncesWork() {
        val e = Engine(Engine.newWorld())
        assertFalse(Unlocks.appOpen(e.w, Campus.APP))
        while (e.w.day < 4) e.sleep()
        e.w.minutes = 12 * 60; e.refresh()
        assertTrue(Unlocks.appOpen(e.w, Campus.APP))
        assertTrue(e.w.notes.any { it.app == Campus.APP && it.title.startsWith("Tugas baru") })
    }

    @Test
    fun theWeeksKeepComingAfterBab1() {
        val t = Campus.tasks.filter { it.given > 14 }
        assertTrue(t.size >= 40)
        for (task in t) assertTrue(task.id, task.due > task.given)
        assertEquals(t.size, t.map { it.id }.toSet().size)
        for (q in Campus.quizzes.filter { it.day > 14 }) assertEquals(q.id, Campus.course(q.course).weekday, Campus.weekday(q.day))
        // Five courses each semester, but no written exam for the thesis seminar and supervision (semesters 5 to 8).
        assertEquals(5 * Campus.SEMESTERS - 4, Campus.quizzes.count { it.title == "UTS" })
        assertEquals(5 * Campus.SEMESTERS - 4, Campus.quizzes.count { it.title == "UAS" })
        // Nothing during the semester break, and the second semester has its own exams.
        for (task in Campus.tasks) assertTrue(task.id, Campus.inLectures(task.given))
        for (q in Campus.quizzes) assertTrue(q.id, Campus.inLectures(q.day))
        assertNull(Campus.courseOn(120))
        assertTrue(Campus.quizzes.any { it.title == "UAS" && Campus.semester(it.day) == 1 })
        assertEquals(143, Campus.nextSemesterStart(120))
    }

    @Test
    fun buLarasEssayWaitsForYourPick() {
        val e = Engine(Engine.newWorld())
        val t = Campus.task(Campus.ESSAY)
        e.w.day = t.given; e.w.minutes = 10 * 60; e.w.location = "rumah"
        assertEquals("Balas dulu surel Bu Laras untuk memilih orangnya.", Campus.taskBlocked(e, t))
        e.w.flags += "esai_ayah"
        assertNull(Campus.taskBlocked(e, t))
    }
}
