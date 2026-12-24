package com.rudi.game

import com.rudi.game.story.Campus
import com.rudi.game.story.Catalog
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Kejadian
import com.rudi.game.story.Life
import com.rudi.game.story.Needs
import com.rudi.game.story.Puasa
import com.rudi.game.story.Sky
import com.rudi.game.story.Slot
import com.rudi.game.story.Tanggal
import com.rudi.game.story.World
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Reviews of 24 December, 17.37 to 23.37: fasting by day, the class bukber, Jelajah's pages and the five-day forecast. */
class FastingAndForecastTest {
    @Before fun quiet() { Kejadian.quiet = true }
    @After fun loud() { Kejadian.quiet = false }

    private fun afterBab1(): Engine {
        val e = Engine(World())
        e.w.flags += Life.DONE
        e.w.day = World.LAST_DAY + 1
        e.w.minutes = 8 * 60
        e.w.money = 1_000_000
        return e
    }

    private fun act(id: String) = HomeLife.all.first { it.id == id }

    @Test fun aFastHeldToMagribGivesCalm() {
        val e = afterBab1()
        val r = Tanggal.ramadans[0]
        e.w.day = r.start + 3; e.w.minutes = 3 * 60 + 40; e.w.location = "rumah"; e.refresh()
        assertNotNull(HomeLife.doIt(e, act("sahur")))
        assertNotNull(HomeLife.doIt(e, act("puasa")))
        assertTrue(e.w.has(Puasa.FLAG))
        // Noon: the canteen is not for today, and the warning says to hold on.
        e.w.minutes = 12 * 60; e.w.location = Campus.PLACE; e.w.day = maxOf(e.w.day, Campus.FIRST_DAY); e.refresh()
        val kantin = Campus.study.first { it.id == "kantin" }
        assertNotNull(Campus.activityBlocked(e, kantin))
        Needs.set(e.w, Needs.MAKAN, 10)
        assertTrue(Needs.warnings(e.w).any { it.contains("Tahan sampai magrib") })
        assertTrue(Puasa.breaks(e.w, act("mi").effects))
        // Takjil bought in the afternoon goes into the bag, not the stomach.
        e.w.location = "masjid"; e.w.minutes = 16 * 60; e.refresh()
        assertNotNull(HomeLife.doIt(e, act("takjil")))
        assertEquals(1, e.w.bag["takjil"])
        assertTrue("not eaten yet", Needs.get(e.w, Needs.MAKAN) <= 10)
        assertTrue(e.w.has(Puasa.FLAG))
        // Magrib: done, a little calmer, and breaking the fast no longer breaks anything.
        val waras = Needs.get(e.w, Needs.WARAS)
        e.advance(Puasa.MAGRIB - e.w.minutes); e.refresh()
        assertTrue(e.w.has(Puasa.DONE))
        assertFalse(e.w.has(Puasa.FLAG))
        assertTrue(Needs.get(e.w, Needs.WARAS) > waras)
        assertEquals(1, e.w.v(Puasa.COUNT))
        assertFalse(Puasa.breaks(e.w, Catalog.items.first { it.id == "takjil" }))
        // The next day starts fresh.
        e.sleep()
        assertFalse(e.w.has(Puasa.DONE))
    }

    @Test fun eatingInTheDayBreaksTheFastAndNotFastingIsFine() {
        val e = afterBab1()
        val r = Tanggal.ramadans[0]
        e.w.day = r.start + 4; e.w.minutes = 7 * 60; e.w.location = "rumah"; e.refresh()
        assertNotNull(HomeLife.doIt(e, act("puasa")))
        e.w.minutes = 11 * 60
        assertNotNull(HomeLife.doIt(e, act("mi")))
        assertFalse(e.w.has(Puasa.FLAG))
        assertTrue(e.w.has(Puasa.BROKEN))
        e.advance(Puasa.MAGRIB + 10 - e.w.minutes); e.refresh()
        assertEquals(0, e.w.v(Puasa.COUNT))
        // A player who doesn't fast: nothing is closed and no warning talks of magrib.
        e.sleep(); e.w.minutes = 12 * 60; e.refresh()
        Needs.set(e.w, Needs.MAKAN, 10)
        assertFalse(Needs.warnings(e.w).any { it.contains("magrib") })
        assertFalse(Puasa.breaks(e.w, act("mi").effects))
        // After breakfast a fast can't be started for the day.
        e.w.minutes = 7 * 60; HomeLife.doIt(e, act("mi"))
        assertFalse(HomeLife.offered(e.w, act("puasa")))
    }

    @Test fun theFastShowsInTheCalendar() {
        val r = Tanggal.ramadans[0]
        assertNotNull(Puasa.schedule(r.start + 1))
        assertTrue(Puasa.schedule(r.start + 1)!!.contains("Magrib 17.45"))
        assertNull(Puasa.schedule(r.start - 5))
    }

    @Test fun oneIftarAtTheKafeAndAWordForTheAbsent() {
        val e = afterBab1()
        val r = Tanggal.ramadans.first { it.start <= Life.WRITTEN_DAYS }
        val bukber = r.start + 10
        e.w.flags += "ikut_bukber_" + r.start
        val early = Content.moreScenes.first { it.id == "bukber_${r.start}" }
        val late = Content.moreScenes.first { it.id == "bukber_telat_${r.start}" }
        e.w.day = bukber; e.w.location = "kafe"
        // Arriving after magrib: the late version, never the one that waits for the azan.
        e.w.minutes = 18 * 60 + 30
        assertFalse(early.cond.ok(e.w))
        assertTrue(late.cond.ok(e.w))
        // Already broke the fast at the mosque: no second iftar.
        e.w.flags += Kejadian.BERBUKA
        assertFalse(late.cond.ok(e.w))
        e.w.flags -= Kejadian.BERBUKA
        // Promised and never came: Salsa writes at eight, and her trust dips a little when you answer.
        val absent = Content.beats.first { it.id == "bukber_absen_${r.start}" }
        e.w.minutes = 20 * 60 + 5; e.w.location = "rumah"
        assertTrue(absent.cond.ok(e.w))
        e.w.flags += "hadir_bukber_" + r.start
        assertFalse(absent.cond.ok(e.w))
        assertTrue(absent.replies.all { rep -> rep.effects.any { it is com.rudi.game.story.Effect.Var && it.name == "percaya_salsa" && it.add < 0 } })
    }

    @Test fun jelajahGrowsUpWithTheStory() {
        val e = afterBab1()
        e.w.day = 5
        assertNotNull(e.page("lowongan.sj")); assertNull(e.page("kerja.sj")); assertNotNull(e.page("kereta.sj"))
        e.w.day = World.LAST_DAY + 30
        assertNull(e.page("lowongan.sj")); assertNotNull(e.page("kerja.sj"))
        assertTrue(Content.news.first { it.id == "n_kereta" }.body.contains("kereta.sj"))
    }

    @Test fun theForecastLastsTheWholeGame() {
        for (day in listOf(9, 14, 60, 400, 1500)) {
            val five = (day + 1..day + 5).map { Content.weatherOn(it) }
            assertEquals(5, five.size)
            assertTrue(five.all { it.text.isNotEmpty() })
        }
        // An afternoon storm leaves the morning dry: the strip shows it, and the hill is open in the morning.
        val day = (100..2000).first { Content.weatherOn(it).text.startsWith("Hujan deras sore hari") }
        val sky = Sky.at(day, 9 * 60)
        assertFalse(sky.rain)
        assertEquals("berawan", sky.kindAt(Slot.PAGI))
        assertEquals("hujan", sky.kindAt(Slot.SORE))
        assertTrue(Sky.at(day, 16 * 60).rain)
        val e = afterBab1()
        e.w.day = day; e.w.minutes = 9 * 60; e.refresh()
        assertFalse(e.w.has("hujan"))
        e.w.minutes = 16 * 60; e.refresh()
        assertTrue(e.w.has("hujan"))
    }

    /** Review 25 Dec 01.37: no random event breaks a fast, a broken fast is told, and the month is counted. */
    @Test fun eventsKeepTheFastAndTheMonthIsCounted() {
        val e = afterBab1()
        val r = Tanggal.ramadans[0]
        e.w.day = r.start + 2; e.w.minutes = 7 * 60; e.w.location = "rumah"; e.refresh()
        e.w.unlocked += setOf("contact:bima", "contact:wulan")
        // Bakso and a lunch box are not for a Ramadan morning; their Ramadan versions go into the bag.
        for (id in listOf("bima_traktir", "bekal_wulan", "teh_ratmi")) assertFalse(id, Kejadian.all.first { it.id == id }.cond(e))
        assertNotNull(HomeLife.doIt(e, act("puasa")))
        e.w.minutes = 9 * 60
        Kejadian.happen(e, Kejadian.all.first { it.id == "bima_takjil" })
        Kejadian.happen(e, Kejadian.all.first { it.id == "bekal_buka_wulan" })
        assertTrue(e.w.has(Puasa.FLAG))
        assertEquals(1, e.w.bag["takjil"]); assertEquals(1, e.w.bag["nasi_goreng"])
        // Helping Bu Sri while fasting: the rice is wrapped for magrib.
        val warung = Kejadian.all.first { it.id == "serabutan_warung" }
        Kejadian.happen(e, warung); assertNotNull(Kejadian.choose(e, 0))
        assertTrue(e.w.has(Puasa.FLAG)); assertEquals(1, e.w.bag["nasi_bungkus"])
        assertEquals("Puasa · magrib 17.45", Puasa.status(e.w))
        // Held to magrib: counted.
        e.advance(Puasa.MAGRIB - e.w.minutes); e.refresh()
        assertTrue(Puasa.tally(e.w)!!.startsWith("Puasa tuntas 1 dari 3"))
        // The next day it breaks, and the phone says so once.
        e.sleep(); e.w.minutes = 7 * 60; e.refresh()
        assertNotNull(HomeLife.doIt(e, act("puasa")))
        e.w.minutes = 10 * 60
        HomeLife.doIt(e, act("minum"))
        assertEquals("Puasa hari ini batal", Puasa.status(e.w))
        assertTrue(e.takeNotices().any { it.title == "Puasa hari ini batal" })
        e.refresh()
        assertFalse(e.takeNotices().any { it.title == "Puasa hari ini batal" })
    }

    /** Review 25 Dec 00.37: the exchange's sign-up closes with the festival, and Pak Harun's welcome is in Surel. */
    @Test fun mailsKeepTheirDeadlines() {
        val e = afterBab1()
        e.w.flags += setOf("kafe_dita", "tekad", "kenal_dita")
        e.w.day = World.LAST_DAY + 20
        val m = Content.mails.first { it.id == "m_lowongan_awal" }
        e.mailAction(m, m.actions.first())
        assertFalse(e.w.has("lamaran"))
        assertFalse(e.mailDone(m))
        val welcome = Content.mails.first { it.id == "m_harun_sambutan" }
        e.w.day = 2
        assertTrue(welcome.cond.ok(e.w))
    }
}
