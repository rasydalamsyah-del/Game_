package com.rudi.game

import com.rudi.game.art.ColorTable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorTableTest {
    @Test
    fun anUntouchedStripChangesNothing() {
        val n = 16
        val t = ColorTable.fromStrip(ColorTable.identityStrip(n), n * n, n)!!
        for (c in listOf(0x000000, 0xFFFFFF, 0x80402A, 0x12F0A0, 0x7F7F7F)) {
            val m = t.map(c shr 16 and 0xFF, c shr 8 and 0xFF, c and 0xFF)
            for (sh in listOf(16, 8, 0)) assertTrue("channel off by at most 1", Math.abs((m shr sh and 0xFF) - (c shr sh and 0xFF)) <= 1)
        }
    }

    @Test
    fun aPaintedStripRecolours() {
        val n = 8
        // Every entry darkened by half: the table halves any colour.
        val px = ColorTable.identityStrip(n).map { p -> -0x1000000 or ((p shr 16 and 0xFF) / 2 shl 16) or ((p shr 8 and 0xFF) / 2 shl 8) or ((p and 0xFF) / 2) }.toIntArray()
        val t = ColorTable.fromStrip(px, n * n, n)!!
        val out = intArrayOf(0xFFFFFFFF.toInt())
        t.apply(out)
        assertEquals("alpha kept", 0xFF, out[0] ushr 24)
        assertTrue((out[0] shr 16 and 0xFF) in 126..128)
    }

    @Test
    fun anImageOfTheWrongShapeIsNoTable() {
        assertNull(ColorTable.fromStrip(IntArray(10 * 10), 10, 10))
    }
}
