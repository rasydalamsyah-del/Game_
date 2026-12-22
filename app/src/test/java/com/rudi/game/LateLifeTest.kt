package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Life
import com.rudi.game.story.Mimpi
import com.rudi.game.story.Percaya
import com.rudi.game.story.Romance
import com.rudi.game.story.canConfess
import com.rudi.game.story.confess
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Bab 5 and 6, trust and lies, and the parallel dreams. */
class LateLifeTest {

    private fun afterBab1(way: String = "janji"): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, way))
        Life.goOn(e)
        return e
    }

    /** Live each day up to [day], answering whatever comes with the first reply. */
    private fun liveTo(e: Engine, day: Int) { while (e.w.day < day) { AutoPlay.passTo(e, 21 * 60); e.sleep() } }

    @Test
    fun trustStartsAtFiftyAndALieCostsWhenFound() {
        val e = afterBab1()
        assertEquals(50, Percaya.trust(e.w, "ibu"))
        assertFalse(Percaya.touched(e.w, "ibu"))
        e.apply(Percaya.lie("ibu", "x"))
        assertEquals(50, Percaya.trust(e.w, "ibu"))
        assertTrue(e.w.has("bohong_x"))
        e.apply(Percaya.found("ibu", "x"))
        assertEquals(30, Percaya.trust(e.w, "ibu"))
        assertEquals("Tidak percaya", Percaya.label(30))
    }

    @Test
    fun noTrustNoYes() {
        val e = afterBab1()
        val id = if (e.w.playerGender == "L") "nayla" else "fikri"
        e.unlock("contact:$id")
        e.w.vars[id] = Romance.CONFESS_OK + 1
        e.apply(listOf(Percaya.change(id, -20)))
        if (e.canConfess(id)) assertFalse(e.confess(id).accepted)
    }

    @Test
    fun theLieAboutGradesComesOutAtTheAnniversary() {
        val e = afterBab1()
        liveTo(e, 66)
        // Answer Ibu's question about grades with the lie (the second reply), by hand.
        e.w.flags += "bohong_nilai_ibu"
        liveTo(e, 70)
        assertTrue(e.w.has("terbongkar_nilai_ibu"))
        assertEquals(30, Percaya.trust(e.w, "ibu") - (if (e.w.has("jujur_nilai")) 5 else 0))
    }

    @Test
    fun theWestWindAndTheGrant() {
        val e = afterBab1()
        liveTo(e, 81)
        assertTrue(e.messages("ibu").any { it.text.contains("angin barat") })
        assertTrue(e.w.has("daftar_beasiswa_darurat"))   // the first reply applies
        val m = e.w.money
        liveTo(e, 89)
        assertTrue(e.w.has("beasiswa_darurat"))
        assertTrue(e.w.money > m)
        assertNull(e.w.ending)
    }

    @Test
    fun dreamsOfThePathNotTaken() {
        val e = afterBab1("pisah")
        liveTo(e, 16)
        assertTrue(e.w.memos.any { it.title.startsWith("Mimpi") && it.text.contains("mengejar kereta") })
        liveTo(e, 73)
        assertTrue(Mimpi.dreamed(e.w).any { it.id == "desa" })
        // Each once.
        assertEquals(Mimpi.dreamed(e.w).size, e.w.memos.count { it.title.startsWith("Mimpi") })
    }

    @Test
    fun noDreamsInBab1() {
        val e = Engine(Engine.newWorld())
        repeat(12) { e.sleep() }
        assertTrue(Mimpi.dreamed(e.w).isEmpty())
    }
}
