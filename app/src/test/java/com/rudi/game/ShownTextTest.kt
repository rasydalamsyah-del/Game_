package com.rudi.game

import com.rudi.game.story.Content
import com.rudi.game.story.Line
import com.rudi.game.story.Persona
import com.rudi.game.story.Romance
import com.rudi.game.story.SceneText
import com.rudi.game.story.World
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Everything a scene shows, through the same path as SceneView (SceneText): the speaker, the line, each
 * choice and the note after it. A perempuan player never sees "Aira" (her lead is Arya), and no player
 * sees a raw token such as {nama} or {tgl:10}. New lines that forget a token are caught here.
 */
class ShownTextTest {
    @After fun back() = Persona.reset()

    private val airaWord = Regex("\\b[Aa][Ii][Rr][Aa]\\b")

    private fun allScenes(): List<Pair<String, List<Line>>> {
        val out = ArrayList<Pair<String, List<Line>>>()
        for (s in Content.scenes + Content.moreScenes) out += s.id to s.lines
        for (c in Content.calls) out += "call:${c.id}" to c.lines
        val w = World()
        for (id in listOf("aira", "bima", "dita", "nayla", "gilang", "salsa", "reza", "putri", "fikri", "damar", "wulan"))
            for (p in Content.places) for (propose in listOf(false, true))
                runCatching { Romance.dateScene(w, id, p, propose) }.getOrNull()?.let { out += it.id to it.lines }
        return out
    }

    /** Every string the scene would draw for this player, with where it comes from. */
    private fun shown(): List<Pair<String, String>> {
        val out = ArrayList<Pair<String, String>>()
        fun walk(where: String, lines: List<Line>) {
            for (l in lines) when (l) {
                is Line.Say -> SceneText.say(l).let { (who, text) -> out += "$where (nama)" to who; out += where to text }
                is Line.Choose -> for (o in l.options) {
                    out += "$where (pilihan)" to SceneText.option(o)
                    SceneText.note(o)?.let { out += "$where (catatan)" to it }
                    walk(where, o.then)
                }
                is Line.Do -> {}
            }
        }
        for ((id, lines) in allScenes()) walk(id, lines)
        return out
    }

    @Test fun perempuanPlayerNeverSeesAira() {
        Persona.set("Rani", Persona.FEMALE)
        val all = shown()
        assertTrue("scenes read: ${all.size}", all.size > 3000)
        assertTrue("Arya is shown somewhere", all.any { "Arya" in it.second })
        val leaks = all.filter { airaWord.containsMatchIn(it.second) }
        assertEquals("Aira shown to a perempuan player:\n" + leaks.take(20).joinToString("\n") { "${it.first}: ${it.second}" }, 0, leaks.size)
    }

    @Test fun noRawTokensForEitherPlayer() {
        for (g in listOf(Persona.MALE, Persona.FEMALE)) {
            Persona.set(Persona.defaultName(g), g)
            val leaks = shown().filter { '{' in it.second || '}' in it.second }
            assertEquals("tokens shown ($g):\n" + leaks.take(20).joinToString("\n") { "${it.first}: ${it.second}" }, 0, leaks.size)
        }
    }

    @Test fun choiceNoteNamesArya() {
        Persona.set("Rani", Persona.FEMALE)
        val note = Content.consequence(listOf(com.rudi.game.story.Effect.Var("aira", 2)))
        assertEquals("Arya akan mengingat ini", note)
        val cafe = (Content.scenes + Content.moreScenes).first { it.id == "kafe_pamit" }
        val options = cafe.lines.filterIsInstance<Line.Choose>().flatMap { it.options }.map { SceneText.option(it) }
        assertTrue(options.toString(), options.any { "Arya" in it })
    }

    @Test fun narrationBeforeAnySpeakerShowsWhoItNames() {
        assertEquals("Ayah", Content.namedIn("Aula Universitas Senja penuh toga hitam dan keluarga yang memakai baju terbaik mereka. Ayah memakai batik baru, dan kerahnya masih kaku."))
        assertEquals(null, Content.namedIn("Kemeja putih, map biru, dan tangan yang dingin."))
        assertEquals(null, Content.namedIn("Ibu kos mengetuk pintu."))
    }

    @Test fun ceremoniesHaveTheirOwnRooms() {
        assertEquals("aula_wisuda", Content.backdrop("wisuda", "kantor"))
        assertEquals("aula_wisuda", Content.backdrop("wisuda_1245", "kantor"))
        assertEquals("aula", Content.backdrop("yudisium_1096_pujian", "kantor"))
        assertEquals("ruang_sidang", Content.backdrop("sidang_1", "kantor"))
        assertEquals("ruang_sidang", Content.backdrop("seminar_proposal", "kantor"))
        assertEquals("kafe", Content.backdrop("wisuda_aira_hadir", "kafe"))
        assertEquals("stasiun", Content.backdrop("wisuda_aira", "stasiun"))
    }
}
