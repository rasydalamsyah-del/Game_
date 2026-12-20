package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Days
import com.rudi.game.story.Engine
import com.rudi.game.story.Line
import com.rudi.game.story.Persona
import com.rudi.game.story.Route
import com.rudi.game.story.Slot
import com.rudi.game.story.World
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The extra moments of days 12 and 13: the lantern with Dita and the last breakfast with Aira. */
class LateDaysTest {

    @After fun back() = Persona.reset()

    private fun replyAll(e: Engine, pick: (String) -> Int) {
        var again = true
        while (again) {
            again = false
            for (c in Content.threads) {
                val b = e.pendingReply(c.id) ?: continue
                e.reply(b, pick(b.id).coerceAtMost(b.replies.lastIndex)); again = true
            }
        }
    }

    /** Plays day by day to the morning of [day], answering every chat with the first reply. */
    private fun reach(day: Int, pick: (String) -> Int = { 0 }): Engine {
        val e = Engine(Engine.newWorld())
        // Live each day to bedtime, as a player would, so chats of every hour arrive and are answered.
        fun live() { replyAll(e, pick); var g = 0; while (e.w.minutes < 22 * 60 + 30 && g++ < 60) { e.advance(30); replyAll(e, pick); while (e.incomingCall()?.also { e.answerCall(it, true) } != null) Unit } }
        live()
        while (e.w.day < day - 1) { e.sleep(); live() }
        if (e.w.day < day) { e.sleep(); replyAll(e, pick) }
        // The morning of [day]: until 10.00, so its first chats have come.
        var g = 0; while (e.w.minutes < 10 * 60 && g++ < 10) { e.advance(30); replyAll(e, pick) }
        return e
    }

    private fun until(e: Engine, slot: Slot) { while (e.w.slot.ordinal < slot.ordinal) e.advance(30) }

    private fun festivalText(e: Engine) = Content.festivalScene(e.w).lines.filterIsInstance<Line.Say>().joinToString("\n") { it.text }

    @Test
    fun theLanternWithDitaOnDay12() {
        // Not offered the day before.
        val eleven = reach(Days.FAREWELL)
        assertFalse("dita_12" in eleven.w.delivered)
        val e = reach(Days.TICKET)
        assertTrue("dita_12" in e.w.delivered)
        assertEquals(Days.TICKET, e.w.deliveredDay["dita_12"])
        assertTrue(e.w.has("janji_lentera"))
        assertTrue(e.calendarFor(Days.TICKET).any { it.time == "13.00" && it.place == "taman" })
        // Too early in the morning: nothing waits at the park yet.
        assertNull(e.sceneAt("taman")?.takeIf { it.id == "taman_lentera" })
        until(e, Slot.SIANG)
        val s = e.travel("taman")
        assertNotNull(s); assertEquals("taman_lentera", s!!.id)
        e.w.picked += "\"Sampai jumpa lagi, Aira.\""
        e.apply(listOf(com.rudi.game.story.Effect.Flag("lentera_jumpa")))
        e.finishScene(s)
        assertTrue(e.w.has("lentera_12"))
        assertEquals(Route.State.DONE, Route.shown(e.w, Route.path("dita")!!).first { it.step.id == "d_lentera" }.state)
        // The lantern is lit at the festival, with what you wrote on it.
        assertTrue(festivalText(e).contains("Sampai jumpa lagi, Aira."))
        // A female player's lead is Arya, also on the lantern.
        Persona.set("Rani", Persona.FEMALE)
        assertTrue(Persona.text(festivalText(e)).contains("Sampai jumpa lagi, Arya."))
        // Only on day 12: the next day the park has no lantern scene.
        e.sleep()
        assertTrue(Content.moreScenes.first { it.id == "taman_lentera" }.cond.dayTo == Days.TICKET)
    }

    @Test
    fun saidNoToTheLanternMeansNoScene() {
        val e = reach(Days.TICKET) { if (it == "dita_12") 1 else 0 }
        assertTrue("dita_12" in e.w.choices)
        assertFalse(e.w.has("janji_lentera"))
        until(e, Slot.SIANG)
        assertTrue(e.travel("taman")?.id != "taman_lentera")
        assertFalse(festivalText(e).contains("lentera buatanmu"))
        // On the route it stays a hidden step, and is missed once the day is over.
        assertEquals(Route.State.HIDDEN, Route.shown(e.w, Route.path("dita")!!).first { it.step.id == "d_lentera" }.state)
        e.sleep()
        assertEquals(Route.State.MISSED, Route.state(e.w, Route.path("dita")!!.steps.first { it.id == "d_lentera" }))
    }

    @Test
    fun theLastBreakfastWithAiraOnDay13() {
        val twelve = reach(Days.TICKET)
        assertFalse("aira_sarapan" in twelve.w.delivered)
        val e = reach(Days.EVE)
        assertTrue("aira_sarapan" in e.w.delivered)
        assertEquals(Days.EVE, e.w.deliveredDay["aira_sarapan"])
        assertTrue(e.w.has("janji_sarapan"))
        assertTrue(e.calendarFor(Days.EVE).any { it.time == "08.00" && it.place == "warung" })
        val money = e.w.money
        val s = e.travel("warung")
        assertNotNull(s); assertEquals("warung_sarapan", s!!.id)
        val promise = (s.lines.first { it is Line.Choose } as Line.Choose).options[0]
        e.w.picked += promise.text; e.apply(promise.effects)
        e.finishScene(s)
        assertTrue(e.w.has("sarapan_13") && e.w.has("janji_warung"))
        assertTrue(e.w.money < money)
        assertEquals(Route.State.DONE, Route.shown(e.w, Route.path("aira")!!).first { it.step.id == "a_sarapan" }.state)
        assertTrue(festivalText(e).contains("sarapan di Bu Sri"))
        // Only in the morning: a later visit finds no breakfast.
        val late = reach(Days.EVE)
        until(late, Slot.SIANG)
        assertTrue(late.travel("warung")?.id != "warung_sarapan")
    }

    @Test
    fun theNewMomentsKeepEveryEnding() {
        for (st in AutoPlay.styles) {
            val e = Engine(Engine.newWorld())
            assertEquals("style ${st.id}", st.ending, AutoPlay.run(e, st.id))
            assertTrue(e.w.money >= 0)
            if (st.id == "janji") {
                // The style that sees the whole town plays both new moments and still keeps its promise.
                assertTrue("taman_lentera" in e.w.doneEvents)
                assertTrue("warung_sarapan" in e.w.doneEvents)
                assertTrue(Content.epilogue(e.w).any { "Bu Sri" in it })
                assertTrue(Content.epilogue(e.w).any { "lentera buatan kalian" in it })
            }
            if (st.id == "pisah" || st.id == "terlambat") assertFalse(e.w.has("janji_sarapan"))
        }
        // Breakfast and the lantern happen on days 12 and 13 only.
        assertEquals(Days.TICKET, Content.beats.first { it.id == "dita_12" }.cond.dayTo)
        assertEquals(Days.EVE, Content.beats.first { it.id == "aira_sarapan" }.cond.dayTo)
        assertTrue(Days.EVE < World.LAST_DAY)
    }
}
