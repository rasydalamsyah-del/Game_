package com.rudi.game

import com.rudi.game.story.Campus
import com.rudi.game.story.Engine
import com.rudi.game.story.Kejadian
import com.rudi.game.story.Needs
import com.rudi.game.story.Panduan
import com.rudi.game.story.Saran
import com.rudi.game.story.SaveRules
import com.rudi.game.story.World
import com.rudi.game.ui.Contrast
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/** Reviews of 25 December, 09.37 to 11.37: phone themes, Mulai Baru and saves, the Saran card and the guide. */
class ThemeSaveSaranTest {
    @Before fun quiet() { Kejadian.quiet = true }
    @After fun loud() { Kejadian.quiet = false }

    private fun full(w: World) { for (n in Needs.ALL) Needs.set(w, n, 90) }

    private fun themeSource(): String = listOf("app/src/main/java/com/rudi/game/phone/PhoneTheme.kt", "../app/src/main/java/com/rudi/game/phone/PhoneTheme.kt",
        "/home/user/game_/app/src/main/java/com/rudi/game/phone/PhoneTheme.kt").map { File(it) }.first { it.exists() }.readText()

    @Test fun everyThemesAccentFillReadsAtFourAndAHalf() {
        val pairs = Regex("""accent = 0x([0-9A-F]{8})\.toInt\(\), onAccent = 0x([0-9A-F]{8})""").findAll(themeSource())
            .map { it.groupValues[1].toLong(16).toInt() to it.groupValues[2].toLong(16).toInt() }.toList()
        assertEquals("four themes", 4, pairs.size)
        // Senja's violet with white was 3.8:1, the reason for the fix.
        assertTrue(pairs.any { (a, on) -> Contrast.ratio(a, on) < 4.5 })
        for ((a, on) in pairs) assertTrue("accent ${Integer.toHexString(a)}", Contrast.ratio(Contrast.ensure(a, on, 4.5), on) >= 4.5)
    }

    @Test fun anOlderStorysMorningGivesWay() {
        // Story 1 played to day 10 left day slot mornings up to day 10. Story 2's day 2 must still be saved.
        assertNull(SaveRules.keepsLater(heldStory = 1, heldDay = 8, story = 2, day = 2))
        // Same story: a later morning is kept when replaying an older day.
        assertEquals(8, SaveRules.keepsLater(heldStory = 2, heldDay = 8, story = 2, day = 2))
        assertNull(SaveRules.keepsLater(heldStory = null, heldDay = -1, story = 2, day = 2))
        // Loading Awal hari 4 of the story in play keeps the mornings up to day 4; another story's keeps none.
        assertEquals(4, SaveRules.keepDays(nowStory = 2, slotStory = 2, slotDay = 4))
        assertEquals(0, SaveRules.keepDays(nowStory = 3, slotStory = 2, slotDay = 4))
        assertEquals(0, SaveRules.keepDays(nowStory = null, slotStory = 1, slotDay = 4))
        val w = World(); assertEquals(1, SaveRules.storyOf(w)); w.vars[SaveRules.STORY] = 3; assertEquals(3, SaveRules.storyOf(w))
        assertEquals(3, SaveRules.storyOf(World.fromJson(w.toJson())))
    }

    @Test fun firstLectureMorningSaysTheClass() {
        val e = Engine(World()); full(e.w)
        e.w.day = Campus.FIRST_DAY; e.w.minutes = 7 * 60 + 30; e.w.location = "rumah"; e.refresh(); full(e.w)
        val c = Campus.courseOn(e.w.day)!!
        val (text, app) = Saran.of(e)
        assertTrue(text, text.contains("Kuliah") && text.contains(c.name) && text.contains(World.clockText(c.start)))
        assertEquals("map:" + Campus.PLACE, app)
        // At campus it opens Kuliah; once attended or past the late limit it is gone.
        e.w.location = Campus.PLACE
        assertEquals(Campus.APP, Saran.lecture(e)?.second)
        e.w.minutes = c.start + Campus.LATE + 1
        assertNull(Saran.lecture(e))
    }

    @Test fun aQuizDaySaysSo() {
        val q = Campus.quizzes.first { Campus.courseOn(it.day)?.id == it.course }
        val e = Engine(World()); e.w.day = q.day; e.w.minutes = 7 * 60; full(e.w); e.w.unlocked += "app:" + Campus.APP
        val c = Campus.courseOn(q.day)!!
        assertTrue("day ${q.day} ${c.id} ${c.start} end=${e.w.ending} att=${Campus.attended(e.w, c, q.day)} open=${com.rudi.game.story.Unlocks.appOpen(e.w, Campus.APP)} min=${e.w.minutes}", Saran.lecture(e)?.first?.contains("ada kuis") == true)
    }

    @Test fun lowHealthComesFirst() {
        val e = Engine(World()); e.w.day = Campus.FIRST_DAY; e.w.minutes = 7 * 60 + 30; e.w.location = "rumah"; full(e.w)
        Needs.set(e.w, Needs.SEHAT, 10)
        val (text, app) = Saran.of(e)
        assertTrue(text, text.startsWith("Kesehatanmu hampir habis"))
        assertEquals("calendar", app)
        full(e.w); Needs.set(e.w, Needs.MAKAN, 10)
        assertTrue(Saran.of(e).first.startsWith("Kamu lapar"))
        assertEquals("rumah", Saran.of(e).second)
    }

    @Test fun firstTimeGuidesShowOnceEach() {
        val w = World(); full(w)
        w.day = 1; w.minutes = 8 * 60
        assertNull(Panduan.due(w, emptySet()))
        Needs.set(w, Needs.MAKAN, 20)
        assertEquals("butuh", Panduan.due(w, emptySet())?.key)
        assertNull(Panduan.due(w, setOf("butuh")))
        w.day = Campus.FIRST_DAY
        assertEquals("kuliah", Panduan.due(w, setOf("butuh"))?.key)
        // Card 3 of the first guide speaks of the four years and the Simpan button, not only the festival.
        val three = Panduan.intro[2].body
        assertTrue(three.contains("empat tahun") && three.contains("Pengaturan > Simpan permainan"))
        assertTrue(Panduan.firsts.first { it.key == "pagi" }.body.contains("Pengaturan > Muat permainan"))
        assertEquals(Panduan.intro.size + Panduan.firsts.size, Panduan.all.size)
        assertNotNull(Panduan.firsts.firstOrNull { it.key == "puasa" })
    }

    @Test fun tooIllWhileFastingMayBreakTheFast() {
        val r = com.rudi.game.story.Tanggal.ramadans[0]
        val e = Engine(World()); e.w.flags += com.rudi.game.story.Life.DONE
        e.w.day = r.start + 3; e.w.minutes = 13 * 60; e.w.location = "rumah"; full(e.w)
        e.w.flags += com.rudi.game.story.Puasa.FLAG
        Needs.set(e.w, Needs.MAKAN, 0); Needs.set(e.w, Needs.SEHAT, 5)
        val (text, app) = Saran.of(e)
        assertTrue(text, text.startsWith("Kesehatanmu hampir habis") && text.contains("berbuka karena sakit") && !text.contains("Tahan"))
        assertEquals("rumah", app)
        // Merely hungry while fasting: hold on to magrib.
        Needs.set(e.w, Needs.SEHAT, 80)
        assertTrue(Saran.of(e).first.contains("Tahan sampai magrib"))
    }

    @Test fun guidesUseTheScreensWords() {
        val text = Panduan.all.joinToString(" ") { it.body }
        assertTrue(!text.contains("Pikiran") && text.contains("Kewarasan"))
        assertTrue(Panduan.firsts.first { it.key == "tas" }.body.contains("kurir"))
    }

    @Test fun breakingTheFastWhenIllIsToldKindly() {
        val r = com.rudi.game.story.Tanggal.ramadans[0]
        val e = Engine(World()); e.w.flags += com.rudi.game.story.Life.DONE
        e.w.day = r.start + 3; e.w.minutes = 13 * 60; e.w.location = "rumah"; full(e.w)
        e.w.flags += com.rudi.game.story.Puasa.FLAG
        Needs.set(e.w, Needs.SEHAT, 5); Needs.set(e.w, Needs.MAKAN, 0)
        Needs.add(e.w, Needs.MAKAN, 30)
        e.refresh()
        val notes = e.takeNotices().map { it.title }
        assertTrue(notes.toString(), notes.contains("Kamu berbuka karena sakit") && !notes.contains("Puasa hari ini batal"))
        assertEquals(1, e.w.v(com.rudi.game.story.Puasa.MAKE_UP))
        // Every bar name the guide uses is one the screen shows.
        for (n in Needs.ALL) assertTrue(Panduan.firsts.first { it.key == "butuh" }.body.contains(Needs.LABEL.getValue(n)))
    }
}
