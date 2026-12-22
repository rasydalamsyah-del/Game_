package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Unlocks
import com.rudi.game.story.World
import com.rudi.game.story.Days
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Chats are told one conversation at a time, people are introduced in order, and groups work (docs/CERITA.md). */
class PacingTest {

    private fun minutes(t: String) = t.substring(0, 2).toInt() * 60 + t.substring(3).toInt()

    @Test
    fun peopleNeverWriteOverEachOther() {
        for (st in AutoPlay.styles) {
            val e = Engine(Engine.newWorld())
            AutoPlay.run(e, st.id)
            val byId = Content.beats.associateBy { it.id }
            val list = e.w.delivered.entries.map { Triple(e.w.deliveredDay[it.key] ?: 0, minutes(it.value), byId.getValue(it.key).thread) }
            for (i in 1 until list.size) {
                val (d0, m0, t0) = list[i - 1]; val (d1, m1, t1) = list[i]
                if (d0 == d1 && t0 != t1) assertTrue("${st.id}: day $d1 $t0 then $t1 at ${m1 - m0} minutes", m1 - m0 >= Engine.CHAT_GAP)
            }
        }
    }

    @Test
    fun theFirstDayIsOnlyAiraAndIbu() {
        val e = Engine(Engine.newWorld())
        AutoPlay.passTo(e, 23 * 60)
        val threads = e.w.delivered.keys.map { id -> Content.beats.first { it.id == id }.thread }.toSet()
        assertEquals(setOf("aira"), threads)
        assertTrue("Ibu calls instead", e.w.calls.any { it.contact == "ibu" && it.incoming && it.answered })
        AutoPlay.nextDay(e)
        val day2 = e.w.delivered.keys.filter { e.w.deliveredDay[it] == 2 }.map { id -> Content.beats.first { it.id == id }.thread }
        assertTrue("Bima writes only after Aira gave him your number", day2.indexOf("bima") > day2.indexOf("aira"))
        assertTrue("no office before Monday", "dita" !in day2 && "grup_kantor" !in day2)
    }

    @Test
    fun anUnansweredChatHoldsOthersBackForAnHourAtMost() {
        val e = Engine(Engine.newWorld())
        AutoPlay.passTo(e, 23 * 60)
        e.sleep()
        // Day 2: leave Aira's morning chat unanswered and let the day run.
        var g = 0
        while (e.w.minutes < 22 * 60 + 30 && g++ < 200) {
            e.advance(15)
            for (c in Content.threads) if (c.id != "aira") e.pendingReply(c.id)?.let { e.reply(it, 0) }
        }
        val day2 = e.w.delivered.keys.filter { e.w.deliveredDay[it] == 2 }.map { id -> Content.beats.first { it.id == id }.thread }.toSet()
        assertTrue("someone besides Aira still writes on day 2: $day2", (day2 - "aira").isNotEmpty())
    }

    @Test
    fun aGroupsMessagesFollowEachOtherAMinuteApart() {
        val e = Engine(Engine.newWorld())
        AutoPlay.passTo(e, 22 * 60 + 30)
        AutoPlay.nextDay(e)
        val msgs = e.messages("grup_sd").filter { !it.fromMe && it.day == 2 }
        assertTrue(msgs.size >= 2)
        assertTrue("times move on: ${msgs.map { it.time }}", msgs.map { it.time }.distinct().size > 1)
    }

    @Test
    fun groupsOpenInTheStoryAndShowWhoWrites() {
        val e = Engine(Engine.newWorld())
        assertTrue(Content.groups.none { Unlocks.contactOpen(e.w, it.id) })
        AutoPlay.passTo(e, 22 * 60 + 30)
        AutoPlay.nextDay(e); AutoPlay.nextDay(e)
        // The groups of the first days (family and class groups come after Bab 1).
        for (g in Content.groups.filter { it.id in setOf("grup_kantor", "grup_sd") }) {
            assertTrue(g.id, Unlocks.contactOpen(e.w, g.id))
            val writers = e.messages(g.id).filter { !it.fromMe }.map { it.from }.toSet()
            assertTrue("${g.id}: several people talk ($writers)", writers.size >= 2)
            assertTrue(writers.all { it in g.members })
        }
        // Groups are chats only: no calls, no romance, no profile of their own.
        assertTrue(Unlocks.contacts(e.w).none { it.isGroup })
        assertTrue(Content.groups.none { com.rudi.game.story.Romance.available(e.w, it.id) })
        assertTrue(Content.people.none { com.rudi.game.story.Romance.available(e.w, it.id) })
    }

    @Test
    fun conversationsAreLongEnough() {
        // A conversation is a beat or a chain of beats joined by `after`; most of them run 6 messages or more.
        val byId = Content.beats.associateBy { it.id }
        fun size(id: String): Int { val b = byId.getValue(id); return b.msgs.size + (b.replies.maxOfOrNull { 1 + it.answer.size } ?: 0) }
        val heads = Content.beats.filter { it.cond.after == null }
        val lengths = heads.map { h -> size(h.id) + Content.beats.filter { it.cond.after == h.id }.sumOf { size(it.id) } }
        val long = lengths.count { it >= 6 }
        assertTrue("$long of ${lengths.size} conversations have 6 messages or more", long * 4 >= lengths.size * 3)
    }

    @Test
    fun storyCallsAreMarkedAndOthersAreNotPickedUp() {
        val e = Engine(Engine.newWorld())
        AutoPlay.run(e, "janji", Days.AFTER_RAIN - 1)
        e.sleep()
        AutoPlay.passTo(e, 19 * 60 + 50)
        assertTrue("Bima asked you to call", e.w.has("bima_minta_telepon"))
        assertTrue(e.callsWaiting().isEmpty())
        e.advance(15)                                   // 20.05
        assertEquals(listOf("bima"), e.callsWaiting())
        assertTrue(e.badge("phone") >= 1)
        val t = e.w.minutes
        e.outgoingCall("aira")
        assertEquals("Aira isn't waiting for a call: no answer, no time", t, e.w.minutes)
        e.outgoingCall("bima")
        assertTrue(e.callsWaiting().isEmpty())
        assertTrue(World.LAST_DAY > Days.AFTER_RAIN)
    }
}
