package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Line
import com.rudi.game.story.Persona
import com.rudi.game.story.World
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The player character (name, gender) and how the story's words fit them. */
class PersonaTest {

    @After fun back() = Persona.reset()

    @Test
    fun defaultPlayerSeesTheStoryAsWritten() {
        Persona.reset()
        assertEquals("Raka", Persona.name)
        assertFalse(Persona.female)
        assertEquals("Aira mau pindah. Bro, bilang!", Persona.text("Aira mau pindah. Bro, bilang!"))
        assertEquals("Raka, kamu sudah sampai?", Persona.text("{nama}, kamu sudah sampai?"))
        assertEquals("Aira", Persona.leadName())
        assertEquals("P", Persona.leadGender())
        assertEquals("P", Persona.genderOf("aira"))
        assertTrue(Persona.ownArt("aira"))
    }

    @Test
    fun aPerempuanPlayerHasArya() {
        Persona.set("Rani", "P")
        assertEquals("Arya duduk di bangku.", Persona.text("Aira duduk di bangku."))
        assertEquals("Ketemu Arya di Bukit Senja", Persona.text("Ketemu Aira di Bukit Senja"))
        assertEquals("PESAN ARYA", Persona.text("PESAN AIRA"))
        assertEquals("Arya", Persona.leadName())
        assertEquals("L", Persona.leadGender())
        assertEquals("L", Persona.genderOf("aira"))
        assertEquals("L", Persona.genderOf("bima"))
        assertEquals("P", Persona.genderOf("dita"))
        assertFalse(Persona.ownArt("aira"))
        assertTrue(Persona.ownArt("bima"))
        assertEquals("Halo, Rani... belum tidur?", Persona.text("Halo, {nama}... belum tidur?"))
    }

    @Test
    fun broBecomesHerName() {
        Persona.set("Rani", "P")
        assertEquals("Rani, minggu ini kita kurang satu pemain", Persona.text("Bro, minggu ini kita kurang satu pemain"))
        assertEquals("Kiper cadangan kita masih SD, Rani", Persona.text("Kiper cadangan kita masih SD, bro"))
        assertEquals("RANI AKU LOLOS SELEKSI ULANG", Persona.text("BRO AKU LOLOS SELEKSI ULANG"))
        assertEquals("Rani! Lagi nonton bola nih.", Persona.text("Bro! Lagi nonton bola nih."))
        // Only the whole word.
        assertEquals("Sayur brokoli dan bros perak", Persona.text("Sayur brokoli dan bros perak"))
    }

    @Test
    fun onlyWholeWordsChange() {
        Persona.set("Rani", "P")
        // Indonesian suffixes stay attached to the name...
        assertEquals("Rumah Aryanya dekat, Aryalah yang datang", Persona.text("Rumah Airanya dekat, Airalah yang datang"))
        // ...but other words that only contain the letters do not change.
        assertEquals("Kaira dan Airani", Persona.text("Kaira dan Airani"))
        assertEquals("kamu-Arya", Persona.text("kamu-Aira"))
    }

    @Test
    fun thePlayersOwnNameIsNeverSwapped() {
        Persona.set("Aira", "P")
        assertEquals("Aira dan Arya", Persona.text("{nama} dan Aira"))
        Persona.set("Bro", "P")
        assertEquals("Bro", Persona.text("{nama}"))
    }

    @Test
    fun genderTokens() {
        Persona.set("Raka", "L")
        assertEquals("Aira, kamu ganteng, cowok paling sabar", Persona.text("{lead}, kamu {ganteng}, {cowok} paling sabar"))
        Persona.set("Rani", "P")
        assertEquals("Arya, kamu cantik, cewek paling sabar", Persona.text("{lead}, kamu {ganteng}, {cowok} paling sabar"))
    }

    @Test
    fun namesAreCleaned() {
        assertEquals("Dewi Sari", Persona.cleanName("  Dewi   Sari!! 9 ", "P"))
        assertEquals("Rani", Persona.cleanName("   ", "P"))
        assertEquals("Raka", Persona.cleanName("", "L"))
        assertEquals("Raka", Persona.cleanName("123", "L"))
        assertEquals(Persona.MAX_NAME, Persona.cleanName("Abcdefghijklmnopqrstu", "L").length)
        assertEquals("Abc", Persona.cleanName("Ab@c", "L"))
        assertEquals("Putri Ayu Lest", Persona.cleanName("Putri Ayu Lestari", "P"))
        assertEquals("L", Persona.cleanGender("x"))
        Persona.set("", "P")
        assertEquals("Rani", Persona.name)
    }

    @Test
    fun playerIsSavedAndLoaded() {
        val w = Engine.newWorld()
        w.playerName = "Sinta"; w.playerGender = "P"
        val back = World.fromJson(w.toJson())
        assertEquals("Sinta", back.playerName)
        assertEquals("P", back.playerGender)
        assertEquals(w.toJson(), back.toJson())
        Persona.use(back)
        assertEquals("Sinta", Persona.name)
        assertTrue(Persona.female)
        // A save from before character creation is the default player.
        val old = World.fromJson(w.toJson().replace("\"playerName\"", "\"x1\"").replace("\"playerGender\"", "\"x2\""))
        assertEquals("Raka", old.playerName)
        assertEquals("L", old.playerGender)
        Persona.use(old)
        assertFalse(Persona.female)
    }

    @Test
    fun everyEndingIsReachedAsAPerempuanPlayer() {
        for (st in AutoPlay.styles) {
            val w = Engine.newWorld()
            w.playerName = "Rani"; w.playerGender = "P"
            Persona.use(w)
            val e = Engine(w)
            assertEquals("style ${st.id}", st.ending, AutoPlay.run(e, st.id))
            assertEquals("P", e.w.playerGender)
        }
    }

    @Test
    fun everyStoryLineFitsAPerempuanPlayer() {
        Persona.set("Rani", "P")
        val texts = ArrayList<String>()
        fun lines(ls: List<Line>) {
            for (l in ls) when (l) {
                is Line.Say -> { texts += l.who; texts += l.text }
                is Line.Choose -> l.options.forEach { o -> texts += o.text; lines(o.then) }
                is Line.Do -> Unit
            }
        }
        for (b in Content.beats) {
            b.msgs.forEach { texts += it.text }
            b.replies.forEach { r -> texts += r.text; r.answer.forEach { texts += it.text } }
        }
        (Content.scenes + Content.moreScenes).forEach { texts += it.title; lines(it.lines) }
        Content.calls.forEach { lines(it.lines) }
        Content.mails.forEach { texts += it.subject; texts += it.body }
        Content.news.forEach { texts += it.title; texts += it.body }
        Content.endings.forEach { texts += it.toString() }
        Content.contacts.forEach { texts += it.name }
        for (t in texts) {
            val shown = Persona.text(t)
            assertFalse("token left in: $shown", Regex("\\{[a-z]+\\}").containsMatchIn(shown))
            assertFalse("Aira shown to a perempuan player: $shown", Regex("\\bAira").containsMatchIn(shown))
            assertFalse("bro shown to a perempuan player: $shown", Regex("(?i)\\bbro\\b").containsMatchIn(shown))
        }
    }
}
