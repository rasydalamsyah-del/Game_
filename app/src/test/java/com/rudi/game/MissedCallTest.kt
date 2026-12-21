package com.rudi.game

import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Needs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A call that rings out is not a call turned down: no penalty, and it can be returned that day. */
class MissedCallTest {
    private fun ringing(): Pair<Engine, com.rudi.game.story.Call> {
        val e = Engine(Engine.newWorld())
        e.w.unlocked += "contact:ibu"
        e.w.minutes = 21 * 60 + 40
        val call = Content.calls.first { it.id == "ibu_call_1" }
        return e to call
    }

    @Test
    fun aMissedCallCostsNothingAndCanBeReturnedToday() {
        val (e, call) = ringing()
        val close = e.w.v("ibu"); val waras = Needs.get(e.w, Needs.WARAS)
        e.missCall(call)
        assertEquals(close, e.w.v("ibu"))
        assertEquals(waras, Needs.get(e.w, Needs.WARAS))
        assertNull(e.incomingCall())
        assertNotNull(e.callWaiting("ibu"))
        assertTrue("ibu" in e.callsWaiting())
        // Calling back plays the story call; after that nothing is waiting.
        val lines = e.outgoingCall("ibu")
        assertEquals(call.lines, lines)
        assertNull(e.callWaiting("ibu"))
        assertTrue(e.w.calls.last().answered)
    }

    @Test
    fun aMissedCallLeavesAVoiceMessage() {
        val (e, call) = ringing()
        e.missCall(call)
        val vm = e.voicemailFor(e.w.calls.last())
        assertEquals(call.id, vm?.id)
        assertTrue(e.voicemailText(vm!!).contains("Ibu"))
        assertFalse(e.voicemailHeard(vm))
        e.hearVoicemail(vm)
        assertTrue(e.voicemailHeard(vm))
        // Every incoming story call has its message.
        for (c in Content.calls.filter { it.incoming }) assertTrue(c.id, c.id in com.rudi.game.story.StoryCalls.voicemail)
    }

    @Test
    fun theCallBackLastsUntilTheDayEnds() {
        val (e, call) = ringing()
        e.missCall(call)
        e.sleep()
        assertNull(e.callWaiting("ibu"))
        assertFalse("ibu" in e.callsWaiting())
    }

    @Test
    fun turningACallDownStillHurts() {
        val (e, call) = ringing()
        val close = e.w.v("ibu")
        e.answerCall(call, false)
        assertEquals(close - 1, e.w.v("ibu"))
        assertNull(e.callWaiting("ibu"))
    }
}
