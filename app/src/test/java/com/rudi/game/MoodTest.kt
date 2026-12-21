package com.rudi.game

import com.rudi.game.story.Content
import com.rudi.game.story.Line
import com.rudi.game.story.Mood
import com.rudi.game.story.StoryCalls
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Faces: chat words and story lines pick the painted expression that fits. */
class MoodTest {
    @Test
    fun chatWordsPickAFace() {
        assertEquals(Mood.SEDIH, Mood.read("Maaf ya, aku sedih banget"))
        assertEquals(Mood.KAGET, Mood.read("Hah? Beneran?"))
        assertEquals(Mood.SENYUM, Mood.read("Akhirnya, mantap!"))
        assertEquals(Mood.BIASA, Mood.read("Sampai jam 7 ya"))
        // Whole words only: a laugh is glad, not startled; "siapa" is not "siap".
        assertEquals(Mood.SENYUM, Mood.read("Hahaha, kamu ini"))
        assertEquals(Mood.SENYUM, Mood.read("wkwkwk parah"))
        assertEquals(Mood.BIASA, Mood.read("Siapa yang datang tadi?"))
        assertEquals(Mood.SENYUM, Mood.read("Siap, bos"))
        assertEquals(Mood.SEDIH, Mood.read("Maafin aku ya"))
        assertEquals(Mood.KAGET, Mood.read("Hah, kok bisa"))
    }

    @Test
    fun theHardMomentsShowSadFacesAndTheGoodOnesGlad() {
        fun says(lines: List<Line>): List<Line.Say> = lines.flatMap { l ->
            when (l) { is Line.Say -> listOf(l); is Line.Choose -> l.options.flatMap { says(it.then) }; else -> emptyList() }
        }
        val bima8 = says(StoryCalls.calls.first { it.id == "bima_call_8" }.lines).filter { it.who == "Bima" }
        assertTrue(bima8.count { Mood.of(it) == Mood.SEDIH } >= 3)
        val pantai = says((Content.scenes + Content.moreScenes).first { it.id == "pantai_6" }.lines).filter { it.who == "Aira" }
        assertTrue(pantai.any { Mood.of(it) == Mood.SEDIH } && pantai.any { Mood.of(it) == Mood.SENYUM })
        val bukit = says(Content.scenes.first { it.id == "bukit_1" }.lines).filter { it.who == "Aira" }
        assertTrue(bukit.any { Mood.of(it) == Mood.SEDIH } && bukit.any { Mood.of(it) == Mood.KAGET })
    }
}
