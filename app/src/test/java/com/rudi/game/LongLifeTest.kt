package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Life
import com.rudi.game.story.Needs
import com.rudi.game.story.Skripsi
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The whole four years in one go, after each ending of Bab 1: every day eaten like a player who
 * buys a meal at the warung, lived to the evening, answered with the first reply, then slept.
 * Long-game faults (money, promises, quiet characters) show up here and nowhere else.
 */
class LongLifeTest {

    private fun live(way: String, to: Int): Pair<Engine, Int> {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, way))
        Life.goOn(e)
        var below = 0; var worst = 0
        while (e.w.day < to && e.w.ending == null) {
            // Breakfast and dinner at the warung (Rp 30.000 a day), as a careful player would.
            if (e.w.money >= 30_000) e.apply(listOf(Effect.Money(-30_000, "Makan di warung")))
            Needs.add(e.w, Needs.MAKAN, 60); Needs.add(e.w, Needs.MINUM, 60)
            AutoPlay.passTo(e, 21 * 60)
            below = if (e.w.money < 0) below + 1 else 0
            worst = maxOf(worst, below)
            e.sleep()
        }
        return e to worst
    }

    @Test
    fun fourYearsAfterTheFestival() {
        val (e, worst) = live("janji", Skripsi.WISUDA + 30)
        assertTrue("money below zero for $worst days in a row", worst <= 7)
        // Aira writes at least once in every semester after she moves.
        for (s in 1 until 8) {
            val from = s * 140 + 1; val to = from + 139
            val aira = com.rudi.game.story.Content.beats.filter { it.thread == "aira" }.map { it.id }.toSet()
            assertTrue("no word from Aira in semester ${s + 1}", e.w.deliveredDay.any { (id, d) -> id in aira && d in from..to })
        }
    }

    @Test
    fun theExchangeAnswerComes() {
        val (e, _) = live("susul", 125)
        assertNotNull(e.mailById("surel_pertukaran"))
        assertTrue(e.w.delivered.containsKey("aira_susul_hasil"))
    }
}
