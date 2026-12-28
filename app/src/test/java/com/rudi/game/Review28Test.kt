package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.BelajarBareng
import com.rudi.game.story.Campus
import com.rudi.game.story.Catalog
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Life
import com.rudi.game.story.Line
import com.rudi.game.story.Mood
import com.rudi.game.story.Needs
import com.rudi.game.story.SaveRules
import com.rudi.game.story.Slot
import com.rudi.game.story.Tanggal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The routine reviews of 26 to 28 Dec: music, the room, study group, rain, later years of Kuliah, mail, news, saves. */
class Review28Test {

    private fun afterBab1(way: String = "janji"): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, way))
        Life.goOn(e)
        return e
    }

    @Test
    fun aSadSceneGetsAQuietSongAndEachHourItsOwn() {
        val sad = listOf(Line.Say("Putri", "Maaf ya.", Mood.SEDIH), Line.Say("Nayla", "Cepat sembuh.", Mood.SEDIH))
        for (place in listOf("taman", "lapangan", "gym", "rumah_sakit")) {
            val song = Content.sceneTrack(place, Slot.SIANG, false, sad)
            assertTrue("$place: $song", song == "peron" || song == "malam")
        }
        assertTrue(Content.sceneTrack("rumah_sakit", Slot.PAGI, false) in setOf("peron", "malam"))
        // A place with no song of its own follows the hour, as at home.
        for (s in Slot.values()) assertEquals(Content.homeTrack(s, false), Content.sceneTrack("warung", s, false))
        assertEquals("taman", Content.sceneTrack("gym", Slot.SORE, false))
        assertEquals("malam", Content.sceneTrack("gym", Slot.MALAM, false))
        assertEquals("Sudut Kafe", Content.tracks.first { it.id == "hujan" }.title)
    }

    @Test
    fun theRoomGetsMessyAndBathsStopHelpingTheBody() {
        val e = afterBab1()
        e.w.location = "rumah"; e.w.minutes = 8 * 60; e.w.flags -= "hujan"
        val bath = HomeLife.all.first { it.id == "mandi" }
        var sehat = 0
        for (slot in Slot.values()) {
            e.w.minutes = slot.start + 10
            Needs.set(e.w, Needs.SEHAT, 50)
            HomeLife.doIt(e, bath)
            sehat += Needs.get(e.w, Needs.SEHAT) - 50
        }
        assertTrue("four baths gave Sehat +$sehat", sehat <= 8)
        // TV: the message says when it can be watched again.
        e.w.minutes = 13 * 60
        val tv = HomeLife.all.first { it.id == "tv" }
        HomeLife.doIt(e, tv)
        assertTrue(HomeLife.blocked(e, tv)!!.contains("16.00"))
        // Three days without cleaning: rest at home lifts the mind half as much.
        e.w.vars[HomeLife.CLEANED] = e.w.day - 3
        assertTrue(HomeLife.messy(e.w))
        e.w.minutes = 17 * 60; Needs.set(e.w, Needs.WARAS, 40)
        val line = HomeLife.doIt(e, tv)!!
        assertTrue(line, line.contains("berantakan"))
        HomeLife.doIt(e, HomeLife.all.first { it.id == "bersih" })
        assertFalse(HomeLife.messy(e.w))
    }

    @Test
    fun theStudyGroupMeetsOnSundayAtTheKafe() {
        for (ask in BelajarBareng.ASKS) {
            assertEquals("Sabtu", Campus.dayName(ask))
            assertEquals("Minggu", Campus.dayName(ask + 1))
            // UAS starts on the Monday after.
            assertTrue(Campus.quizzes.any { it.title == "UAS" && it.day == ask + 2 })
        }
        assertTrue(Content.beats.none { b -> b.msgs.any { it.text.contains("perpustakaan kota") } })
        val e = afterBab1()
        val ask = BelajarBareng.ASKS[1]
        e.w.day = ask + 1; e.w.minutes = 9 * 60 + 5; e.w.location = BelajarBareng.PLACE
        e.w.flags += BelajarBareng.promise(ask)
        assertTrue(e.calendarFor(ask + 1).any { it.title.contains("Kelompok 3") })
        val s = e.sceneHere()
        assertEquals("belajar_bareng_$ask", s?.id)
        val before = Campus.stat(e.w, Campus.AKADEMIK)
        e.finishScene(s!!)
        assertTrue(Campus.stat(e.w, Campus.AKADEMIK) > before)
        // Monday's exam is ready.
        val monday = Campus.quizzes.first { it.title == "UAS" && it.day == ask + 2 }
        assertTrue(Campus.prepared(e.w, monday))
    }

    @Test
    fun rainSparesYouUnderARoofOrWithAnUmbrella() {
        fun wear(place: String, umbrella: Boolean): Int {
            val e = afterBab1()
            e.w.flags += "hujan"; e.w.location = place; e.w.minutes = 10 * 60
            if (umbrella) e.w.bag[Needs.UMBRELLA] = 1
            Needs.set(e.w, Needs.WARAS, 50)
            e.advance(120)
            return Needs.get(e.w, Needs.WARAS)
        }
        assertTrue(wear("mall", false) > wear("taman", false))
        assertEquals(wear("mall", false), wear("taman", true))
        assertTrue(Content.place("pasar").closedWhen.contains("hujan"))
        assertNotNull(Catalog.item(Needs.UMBRELLA))
        assertFalse(Needs.HURT_NAMES.containsKey("hujan"))
        assertTrue(Catalog.shop("minimarket")!!.items.contains(Needs.UMBRELLA))
    }

    @Test
    fun laterYearsHaveTheirOwnTasksAndNoThesisExams() {
        for (t in Campus.tasks.filter { Campus.stage(it.given) == 3 && it.course == "ing" })
            assertFalse(t.title, t.title.contains("Self-introduction"))
        for (t in Campus.tasks.filter { Campus.stage(it.given) == 3 && it.course == "stat" })
            assertFalse(t.title, t.title.contains("Peluang sederhana"))
        assertTrue(Campus.quizzes.none { Campus.isExam(it) && it.course == Campus.THESIS_COURSE && Campus.stage(it.day) >= 2 })
        assertTrue(Campus.quizzes.any { Campus.isExam(it) && it.course == Campus.THESIS_COURSE && Campus.stage(it.day) == 1 })
    }

    @Test
    fun aSleepyTaskScoresLowerAndAnEarlyOneHigher() {
        fun score(energi: Int, early: Boolean): Int {
            val e = afterBab1()
            val t = Campus.tasks.first { it.id != Campus.ESSAY && it.given > e.w.day + 2 && it.due - it.given >= 4 }
            e.w.day = if (early) t.given else t.due; e.w.minutes = 14 * 60; e.w.location = "rumah"
            Needs.set(e.w, Needs.ENERGI, energi); Needs.set(e.w, Needs.WARAS, 70)
            e.w.vars[Campus.AKADEMIK] = 40   // a middling student, so no score hits 100
            assertNotNull(Campus.doTask(e, t))
            return Campus.taskScore(e.w, t)!!
        }
        assertTrue(score(15, false) < score(80, false))
        assertTrue(score(80, true) > score(80, false))
    }

    @Test
    fun mailShowsTheYearAndSlipsSayWhichYear() {
        assertTrue(Tanggal.textFrom(400, 10).contains("tahun ke-"))
        assertFalse(Tanggal.textFrom(12, 10).contains("tahun"))
        val slips = Content.mails.filter { it.id.startsWith("surel_slip_") }
        assertEquals(slips.size, slips.map { it.subject }.toSet().size)
        assertTrue(slips.all { it.subject.contains("tahun ke-") })
    }

    @Test
    fun earlierNewsStaysReadable() {
        val e = afterBab1()
        e.w.day = 700
        assertTrue(e.newsFeed().size + e.newsEarlier().size > 0)
        assertTrue(e.newsEarlier().size <= 5)
        assertTrue(e.newsEarlier().all { it.cond.dayTo < e.w.day })
    }

    @Test
    fun aMorningFromTheRoadNotTakenGivesWay() {
        // Same story, other playthrough: an earlier or same-day morning gives way, a later one is kept.
        assertNull(SaveRules.keepsLater(heldStory = 2, heldDay = 5, story = 2, day = 5, heldPath = 1, path = 2))
        assertNull(SaveRules.keepsLater(heldStory = 2, heldDay = 4, story = 2, day = 5, heldPath = 1, path = 2))
        assertEquals(8, SaveRules.keepsLater(heldStory = 2, heldDay = 8, story = 2, day = 5, heldPath = 1, path = 2))
        // The same playthrough never blocks itself.
        assertNull(SaveRules.keepsLater(heldStory = 2, heldDay = 8, story = 2, day = 5, heldPath = 3, path = 3))
        assertNotEquals(0, 1)
    }

    @Test
    fun theMallSellsNothingForFree() {
        val mall = Catalog.shop("mall")!!
        assertTrue(mall.items.all { Catalog.item(it)!!.price > 0 })
    }
}
