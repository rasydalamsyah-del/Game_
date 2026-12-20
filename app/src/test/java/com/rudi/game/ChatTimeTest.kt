package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Msg
import com.rudi.game.story.World
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Chat stamps: nothing may show a time later than the game clock. */
class ChatTimeTest {

    private fun minutes(m: Msg): Int {
        val (h, mm) = m.time.split(".").map { it.toInt() }
        return h * 60 + mm
    }

    private fun assertNotInFuture(e: Engine, where: String) {
        for (c in Content.contacts) for (m in e.messages(c.id)) {
            if (m.time.isEmpty()) continue
            val past = m.day < e.w.day || (m.day == e.w.day && minutes(m) <= e.w.minutes)
            assertTrue("$where: ${c.id} \"${m.text}\" at day ${m.day} ${m.time} is after day ${e.w.day} ${e.w.clock}", past)
        }
    }

    @Test fun newGameHasNoMessageFromTheFuture() {
        val e = Engine(Engine.newWorld())
        val all = Content.contacts.flatMap { e.messages(it.id) }
        assertFalse(all.isEmpty())
        assertNotInFuture(e, "new game")
        // Whatever is already in the phone at the start was sent before the game opens at 18.10.
        for (m in all) assertTrue("\"${m.text}\" at ${m.time}", m.day == 1 && minutes(m) < World.START_MINUTES)
    }

    @Test fun openingMessagesAreStaggeredInOrder() {
        val e = Engine(Engine.newWorld())
        for (c in Content.contacts) {
            val times = e.messages(c.id).map { minutes(it) }
            assertTrue("${c.id}: $times", times == times.sorted())
        }
    }

    @Test fun answersAndLaterChatsNeverRunAheadOfTheClock() {
        for (st in AutoPlay.styles) for (days in listOf(1, 2, 5, World.LAST_DAY)) {
            val e = Engine(Engine.newWorld())
            AutoPlay.run(e, st.id, days)
            assertNotInFuture(e, "${st.id} after $days days")
        }
    }
}
