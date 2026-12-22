package com.rudi.game

import com.rudi.game.story.Basi
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Needs
import com.rudi.game.story.useItem
import com.rudi.game.story.giveItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BasiTest {

    @Test
    fun cookedFoodGoesOffAfterADay() {
        val e = Engine(Engine.newWorld())
        e.apply(listOf(Effect.Item("nasi_goreng", 2)))
        assertEquals(e.w.day + 1, Basi.goodUntil(e.w, "nasi_goreng"))
        Basi.morning(e)
        assertFalse(Basi.stale(e.w, "nasi_goreng"))
        e.w.day += 2
        Basi.morning(e)
        assertTrue(Basi.stale(e.w, "nasi_goreng"))
    }

    @Test
    fun eatingStaleFoodHurts() {
        val e = Engine(Engine.newWorld())
        e.apply(listOf(Effect.Item("sate", 1)))
        e.w.day += 3; e.w.minutes = 12 * 60
        Basi.morning(e)
        val before = Needs.get(e.w, Needs.SEHAT)
        assertTrue(e.useItem("sate").ok)
        assertTrue(Needs.get(e.w, Needs.SEHAT) < before)
        assertFalse(Basi.stale(e.w, "sate"))
    }

    @Test
    fun buyingAgainThrowsTheStaleOnesOut() {
        val e = Engine(Engine.newWorld())
        e.apply(listOf(Effect.Item("kue", 2)))
        e.w.day += 5
        Basi.morning(e)
        e.apply(listOf(Effect.Item("kue", 1)))
        assertEquals(1, e.w.bag["kue"])
        assertFalse(Basi.stale(e.w, "kue"))
    }

    @Test
    fun aStaleGiftPushesAway() {
        val e = Engine(Engine.newWorld())
        e.apply(listOf(Effect.Item("kue", 1)))
        e.w.day += 5
        Basi.morning(e)
        val before = e.w.v("bima")
        assertTrue(e.giveItem("kue", "bima").ok)
        assertEquals(before - 1, e.w.v("bima"))
    }

    @Test
    fun packagedFoodKeeps() {
        val e = Engine(Engine.newWorld())
        e.apply(listOf(Effect.Item("mi_instan", 3)))
        e.w.day += 30
        Basi.morning(e)
        assertFalse(Basi.stale(e.w, "mi_instan"))
    }
}
