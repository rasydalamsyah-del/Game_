package com.rudi.game

import com.rudi.game.story.Engine
import com.rudi.game.story.Reminders
import com.rudi.game.story.World
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderTest {

    @After fun on() { Reminders.enabled = true }

    /** Day 2 at 07.00 with futsal at Taman Kota at 16.00 on the calendar. */
    private fun futsalDay(): Engine = Engine(Engine.newWorld()).also {
        it.sleep()
        it.w.flags += "futsal_ya"
        it.takeNotices()
    }

    private fun reminders(e: Engine) = e.takeNotices().filter { it.title == "Pengingat" }

    private fun at(e: Engine, h: Int, m: Int = 0) { e.advance(h * 60 + m - e.w.minutes) }

    @Test
    fun remindsOnceAboutAnHourBefore() {
        val e = futsalDay()
        at(e, 14, 30)
        assertTrue("too early", reminders(e).isEmpty())
        at(e, 15, 0)
        val r = reminders(e)
        assertEquals(1, r.size)
        assertEquals("Futsal di Taman Kota pukul 16.00 (1 jam lagi)", r[0].text)
        assertEquals("calendar", r[0].app)
        at(e, 15, 20)
        assertTrue("only once", reminders(e).isEmpty())
        e.refresh()
        assertTrue("only once", reminders(e).isEmpty())
    }

    @Test
    fun aJumpPastTheHourMarkStillRemindsOnce() {
        val e = futsalDay()
        at(e, 14, 30)
        reminders(e)
        e.advance(60)   // 15.30
        val r = reminders(e)
        assertEquals(1, r.size)
        assertEquals("Futsal di Taman Kota pukul 16.00 (30 menit lagi)", r[0].text)
        // Kept in the save: a loaded game doesn't remind again.
        val back = Engine(World.fromJson(e.w.toJson()))
        back.refresh()
        assertTrue(reminders(back).isEmpty())
    }

    @Test
    fun noReminderOnceTheEventIsOverOrAttended() {
        val e = futsalDay()
        e.advance(10 * 60)   // 17.00, past its hour but its scene still plays until 19.00
        val r = reminders(e)
        assertEquals(1, r.size)
        assertEquals("Futsal di Taman Kota pukul 16.00 (sudah mulai, masih sempat sampai 19.00)", r[0].text)
        val late = futsalDay()
        late.advance(12 * 60 + 10)   // 19.10: over
        assertTrue(reminders(late).isEmpty())

        val f = futsalDay()
        at(f, 14, 0)
        f.w.doneEvents += "taman_futsal"
        at(f, 15, 30)
        assertTrue("already went", reminders(f).isEmpty())
    }

    @Test
    fun workCrossingAnAppointmentIsCaught() {
        val e = futsalDay()
        at(e, 14, 0)
        val ev = Reminders.wouldSkip(e, 180, dest = "kantor")
        assertNotNull(ev)
        assertEquals("Futsal di Taman Kota", ev!!.title)
        assertEquals("Kalau bekerja 3 jam, kamu akan melewatkan Futsal di Taman Kota pukul 16.00. Tetap lanjut?",
            Reminders.question("bekerja " + Reminders.duration(180), ev))
        assertNull("ends before it starts", Reminders.wouldSkip(e, 60, dest = "kantor"))
        assertNull("ends right as it starts", Reminders.wouldSkip(e, 120, dest = "kantor"))
        assertNotNull("sleeping misses it", Reminders.wouldSkipSleep(e))
    }

    @Test
    fun goingToTheEventsPlaceOrWaitingThereIsFine() {
        val e = futsalDay()
        at(e, 15, 50)
        assertNull("travel to the event", Reminders.wouldSkip(e, 20, dest = "taman"))
        assertNotNull("travel elsewhere", Reminders.wouldSkip(e, 30, dest = "bukit"))
        e.w.location = "taman"
        assertNull("waiting where it happens", Reminders.wouldSkip(e, 60))
        e.w.doneEvents += "taman_futsal"
        e.w.location = "rumah"
        assertNull("already attended", Reminders.wouldSkip(e, 6 * 60))
        assertNull(Reminders.wouldSkipSleep(e))
    }

    @Test
    fun startedEventsAndDeadlinesDontAsk() {
        val e = futsalDay()
        at(e, 16, 10)
        // Started, but still open until 19.00: three hours of work would miss it, one would not.
        val ev = Reminders.wouldSkip(e, 3 * 60, dest = "kantor")
        assertNotNull("still open", ev)
        assertTrue(Reminders.question("bekerja 3 jam", ev!!, e.w.minutes).contains("masih sempat sampai 19.00"))
        assertNull("ends while it is still open", Reminders.wouldSkip(e, 60, dest = "kantor"))
        // Day 5: the weekly report deadline at 23.59 is not an appointment.
        val d = Engine(Engine.newWorld())
        repeat(4) { d.sleep() }
        assertEquals(5, d.w.day)
        assertTrue(d.calendarFor(5).any { !it.waitable })
        assertNull(Reminders.wouldSkipSleep(d))
    }

    @Test
    fun firstEveningAiraAtTheHill() {
        val w = Engine.newWorld()
        val e = Engine(w)
        // The game starts at 18.10, 50 minutes before 19.00: the reminder is already there.
        // One notice, the Kalender's, with how long is left (not a second "Pengingat" beside it).
        assertTrue(w.notes.any { it.title == "Hari ini 19.00 (50 menit lagi)" && it.text.startsWith("Ketemu Aira di Bukit Senja") })
        assertTrue(w.notes.none { it.title == "Pengingat" })
        assertNotNull("a long wait at home misses Aira", Reminders.wouldSkip(e, 60))
        assertNull("going to the hill is fine", Reminders.wouldSkip(e, e.travelCost(com.rudi.game.story.Content.place("bukit")), dest = "bukit"))
    }

    @Test
    fun turnedOffMeansNoReminderAndNoQuestion() {
        Reminders.enabled = false
        val e = futsalDay()
        at(e, 15, 0)
        assertTrue(reminders(e).isEmpty())
        assertNull(Reminders.wouldSkip(e, 180, dest = "kantor"))
        assertNull(Reminders.wouldSkipSleep(e))
        Reminders.enabled = true
        e.refresh()
        assertEquals("on again: it comes", 1, reminders(e).size)
    }

    @Test
    fun durations() {
        assertEquals("45 menit", Reminders.duration(45))
        assertEquals("1 jam", Reminders.duration(60))
        assertEquals("2 jam 30 menit", Reminders.duration(150))
    }
}
