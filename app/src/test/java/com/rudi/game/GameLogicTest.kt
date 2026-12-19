package com.rudi.game

import com.rudi.game.data.GameSettings
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLogicTest {
    @Test
    fun textSpeedIsMonotonicAndInstantAtMax() {
        var last = 0f
        for (s in 0..99) {
            val cps = GameSettings.charsPerSecond(s)
            assertTrue(cps > last); last = cps
        }
        assertTrue(GameSettings.charsPerSecond(100).isInfinite())
    }
}
