package com.rudi.game

import com.rudi.game.story.Content
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Json
import com.rudi.game.story.Line
import com.rudi.game.story.Scene
import com.rudi.game.story.Slot
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoryEngineTest {

    private fun play(e: Engine, s: Scene, pick: Int = 0) {
        fun run(lines: List<Line>) {
            for (l in lines) when (l) {
                is Line.Choose -> { val o = l.options[pick.coerceAtMost(l.options.lastIndex)]; e.apply(o.effects); run(o.then) }
                is Line.Do -> e.apply(l.effects)
                is Line.Say -> Unit
            }
        }
        run(s.lines)
        e.finishScene(s)
    }

    private fun replyAll(e: Engine, pick: Int) {
        for (c in Content.contacts) {
            while (true) {
                val b = e.pendingReply(c.id) ?: break
                e.reply(b, pick.coerceAtMost(b.replies.lastIndex))
            }
        }
    }

    private fun goTo(e: Engine, place: String, pick: Int = 0) {
        val s = e.travel(place)
        if (s != null) play(e, s, pick)
    }

    private fun untilEvening(e: Engine) {
        while (e.w.slot != Slot.MALAM) e.advance(60)
    }

    @Test
    fun jsonRoundTrip() {
        val v = mapOf("a" to listOf(1L, 2L, "x\"y\n"), "b" to true, "c" to null, "d" to mapOf("e" to 1.5))
        assertEquals(v, Json.parse(Json.write(v)))
    }

    @Test
    fun worldSurvivesSaveAndLoad() {
        val w = Engine.newWorld()
        val e = Engine(w)
        replyAll(e, 0)
        e.addMemo("Tes", "isi\"aneh\"\nbaris dua")
        e.pay(-5000, "Kopi")
        e.takePhoto()
        val back = World.fromJson(w.toJson())
        assertEquals(w.toJson(), back.toJson())
        assertEquals("Tes", back.memos.first().title)
    }

    @Test
    fun brokenSaveStartsCleanInsteadOfCrashing() {
        val w = World.fromJson("{not json")
        assertEquals(1, w.day)
    }

    @Test
    fun bestEndingNeedsCareAndTheApplication() {
        val e = Engine(Engine.newWorld())
        replyAll(e, 0)
        goTo(e, "bukit", 2)               // hold her hand: +2
        replyAll(e, 0)
        e.sleep()                          // day 2
        e.advance(5 * 60)                  // midday
        replyAll(e, 0)
        assertTrue(e.buy("pembatas", 35_000, "Pembatas buku kayu"))
        e.sleep()                          // day 3
        replyAll(e, 0)
        e.advance(5 * 60)
        goTo(e, "kafe")
        val mail = e.inbox().first { it.id == "m_lowongan" }
        e.mailAction(mail, mail.actions.first())
        e.sleep(); e.sleep()               // day 5
        replyAll(e, 0)
        untilEvening(e)
        val festival = e.travel("bukit")
        assertNotNull(festival)
        play(e, festival!!)
        assertEquals("susul", e.w.ending)
    }

    @Test
    fun skippingTheFestivalEndsLate() {
        val e = Engine(Engine.newWorld())
        repeat(4) { e.sleep() }
        assertEquals(5, e.w.day)
        e.sleep()
        assertEquals("terlambat", e.w.ending)
    }

    @Test
    fun coldWeekEndsInFarewell() {
        val e = Engine(Engine.newWorld())
        replyAll(e, 1)
        repeat(4) { e.sleep(); replyAll(e, 2) }
        untilEvening(e)
        val s = e.travel("bukit")!!
        play(e, s)
        assertEquals("pisah", e.w.ending)
    }

    @Test
    fun rainClosesTheHill() {
        val e = Engine(Engine.newWorld())
        e.sleep(); e.sleep()
        assertEquals("hujan", e.weather.kind)
        untilEvening(e)
        assertFalse(e.placeOpen(Content.place("bukit")))
        assertNull(e.travel("bukit"))
    }

    @Test
    fun jobsPayAndTakeTime() {
        val e = Engine(Engine.newWorld())
        e.sleep()
        val job = Content.jobs.first { it.id == "laporan" }
        assertTrue(e.canWork(job))
        val before = e.w.money
        val earned = e.finishJob(job, 100)
        assertEquals(job.pay, earned)
        assertEquals(before + earned, e.w.money)
        assertTrue(e.w.has("laporan"))
        assertFalse(e.canWork(job))
    }

    @Test
    fun cannotSendMoreThanBalance() {
        val e = Engine(Engine.newWorld())
        assertFalse(e.send("aira", e.w.money + 1, ""))
        assertTrue(e.send("aira", 15_000, "es krim"))
        assertTrue(e.w.has("traktir"))
    }

    @Test
    fun readingClearsUnread() {
        val e = Engine(Engine.newWorld())
        assertTrue(e.unread("aira") > 0)
        e.markRead("aira")
        assertEquals(0, e.unread("aira"))
    }

    @Test
    fun contentReferencesAreValid() {
        val contacts = Content.contacts.map { it.id }.toSet()
        val places = Content.places.map { it.id }.toSet()
        val beatIds = Content.beats.map { it.id }
        assertEquals("beat ids unique", beatIds.size, beatIds.toSet().size)
        for (b in Content.beats) {
            assertTrue("unknown thread ${b.thread}", b.thread in contacts)
            for (m in b.msgs) assertTrue(m.photo < 12)
        }
        for (s in Content.scenes) assertTrue("scene ${s.id} place", s.cond.at == null || s.cond.at in places)
        for (c in Content.calls) assertTrue(c.contact in contacts)
        val allEffects = Content.scenes.flatMap { it.effects } + Content.endings.map { Effect.Cg(it.cg) }
        for (fx in allEffects) if (fx is Effect.Cg) assertTrue(fx.index in 0 until 12)
        val urls = Content.pages.map { it.url }.toSet()
        for (p in Content.pages) {
            Regex("\\]\\(([^)]+)\\)").findAll(p.body).forEach { assertTrue("dead link ${it.groupValues[1]}", it.groupValues[1] in urls) }
        }
    }

    @Test
    fun stationSceneNeedsTheAgreement() {
        val e = Engine(Engine.newWorld())
        repeat(3) { e.sleep() }           // day 4, morning
        replyAll(e, 0)                     // agree to go to the station
        assertTrue(e.w.has("temani"))
        while (e.w.slot != Slot.SORE) e.advance(60)
        val s = e.travel("stasiun")
        assertNotNull(s)
        assertEquals("stasiun_4", s!!.id)
    }
}
