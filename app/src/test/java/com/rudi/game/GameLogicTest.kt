package com.rudi.game

import com.rudi.game.data.Chats
import com.rudi.game.data.GameSettings
import com.rudi.game.data.GameState
import com.rudi.game.data.SaveStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLogicTest {

    @Test
    fun progressSurvivesEncodeAndDecode() {
        val list = listOf(
            GameState.ThreadProgress("aira", 1, true),
            GameState.ThreadProgress("bima", -1, false),
        )
        assertEquals(list, GameState.decode(GameState.encode(list)))
    }

    @Test
    fun brokenSaveTextIsIgnoredNotFatal() {
        assertEquals(emptyList<GameState.ThreadProgress>(), GameState.decode(""))
        assertEquals(listOf(GameState.ThreadProgress("aira", -1, false)), GameState.decode("aira:x:0,bad"))
    }

    @Test
    fun textSpeedIsMonotonicAndInstantAtMax() {
        var last = 0f
        for (s in 0..99) {
            val cps = GameSettings.charsPerSecond(s)
            assertTrue(cps > last); last = cps
        }
        assertTrue(GameSettings.charsPerSecond(100).isInfinite())
    }

    @Test
    fun chatStoryIsConsistent() {
        val ids = Chats.threads.map { it.contact.id }
        assertEquals("contact ids must be unique", ids.size, ids.toSet().size)
        for (t in Chats.threads) {
            assertTrue("${t.contact.id} has no messages", t.history.isNotEmpty())
            assertTrue("${t.contact.id} unread > history", t.unread <= t.history.size)
            for (c in t.choices) assertTrue("${t.contact.id} choice without reply", c.replies.isNotEmpty())
            for (m in t.history) assertTrue(m.photo < SaveStore.GALLERY_SIZE)
        }
    }
}
