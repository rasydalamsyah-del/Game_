package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Kos
import com.rudi.game.story.Life
import com.rudi.game.story.Needs
import com.rudi.game.story.Pingsan
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The findings of the 23 December reviews, fixed. */
class Review23Test {

    private fun afterBab1(): Engine {
        val e = Engine(Engine.newWorld())
        assertNotNull(AutoPlay.run(e, "janji"))
        Life.goOn(e)
        return e
    }

    @Test
    fun rentOwedIsPaidAsSoonAsTheMoneyIsThere() {
        val e = afterBab1()
        assertNotNull(Kos.current(e.w))
        val due = Kos.dueDay(e.w)!!
        // Broke on the day rent is due: it goes on the slate, once late.
        e.w.money = 0
        e.w.vars["kiriman_berikut"] = 9_999   // no transfer from Ibu in between
        while (e.w.day < due) { e.sleep(); e.w.money = 0 }
        assertTrue(Kos.owed(e.w) > 0)
        assertEquals(1, Kos.late(e.w))
        // Money comes in; the next morning the debt is paid without pressing anything.
        e.w.money = 2_000_000
        e.sleep()
        assertEquals(0L, Kos.owed(e.w))
        assertEquals(0, Kos.late(e.w))
        // And at the next due day, with money, nobody is thrown out.
        val next = Kos.dueDay(e.w)!!
        while (e.w.day < next) e.sleep()
        assertFalse(e.w.has(Kos.EVICTED))
        assertNotNull(Kos.current(e.w))
    }

    @Test
    fun healthAtZeroEndsAtTheHospitalNotInAGameOver() {
        val e = afterBab1()
        val day = e.w.day
        e.w.money = 500_000
        Needs.set(e.w, Needs.SEHAT, 0)
        assertTrue(Pingsan.due(e.w))
        val s = Pingsan.happen(e)
        assertNotNull(s)
        assertEquals(day + 1, e.w.day)
        assertEquals(Pingsan.PLACE, e.w.location)
        assertEquals(8 * 60, e.w.minutes)
        assertEquals(-Pingsan.COST, e.w.txns.last { it.label.contains("IGD") }.amount)
        assertEquals(50, Needs.get(e.w, Needs.SEHAT))
        assertNull(e.w.ending)
        // Ibu calls, worried, the first time.
        e.advance(30)
        assertEquals("ibu_call_pingsan", e.incomingCall()?.id)
        // No money: the hospital lets it go, never below zero.
        val poor = afterBab1(); poor.w.money = 20_000
        Needs.set(poor.w, Needs.SEHAT, 0)
        Pingsan.happen(poor)
        assertEquals(0L, poor.w.money)
        // The IGD can also be visited by choice.
        val igd = HomeLife.all.first { it.id == "igd" }
        assertEquals("rumah_sakit", igd.place)
        assertNull(HomeLife.blocked(e, igd))
    }

    @Test
    fun instantNoodlesAreTheSameEverywhere() {
        val item = com.rudi.game.story.Catalog.item("mi_instan")!!
        val cook = HomeLife.all.first { it.id == "mi" }
        assertEquals(item.price, cook.price)
        val food = cook.effects.filterIsInstance<com.rudi.game.story.Effect.Need>().associate { it.name to it.add }
        assertEquals(item.needs[Needs.MAKAN], food[Needs.MAKAN])
        assertEquals(item.needs[Needs.SEHAT], food[Needs.SEHAT])
    }

    @Test
    fun tripsAreTimedFromWhereYouAre() {
        val e = afterBab1()
        e.w.minutes = 9 * 60
        e.w.location = "pantai"
        // Home from the beach is as far as the beach from home, not 0 minutes.
        assertEquals(Content.place("pantai").travel, e.travelCost(Content.place("rumah")))
        // The mall is next to the beach.
        assertTrue(e.travelCost(Content.place("mall")) < 25)
        assertTrue(e.travelCost(Content.place("mall")) >= 5)
        // From home, every place keeps its own number.
        e.w.location = "rumah"
        assertEquals(Content.place("pantai").travel, e.travelCost(Content.place("pantai")))
        // A trip never costs more than going home and out again.
        for (a in Content.places) for (b in Content.places) {
            e.w.location = a.id
            assertTrue("${a.id} to ${b.id}", e.travelCost(b) <= e.fromKos(a) + e.fromKos(b))
        }
    }

    @Test
    fun theWeatherFollowsTheSeasons() {
        fun rainy(days: IntRange) = days.count { Content.weatherOn(it).kind == "hujan" }
        // The west wind (Bab 6) is wetter than the dry season.
        assertTrue(rainy(62..104) > rainy(160..202) + 8)
        // No 12-day loop: rain does not fall on the same days of each fortnight.
        val pattern = (15..200).map { Content.weatherOn(it).kind }
        assertFalse((0 until pattern.size - 12).all { pattern[it] == pattern[it + 12] })
        // The text says which season it is.
        assertTrue(Content.weatherOn(80).text.contains("angin barat"))
        // A day with a story scene on the hill stays dry.
        for (s in Content.scenes.filter { it.cond.at == "bukit" && it.cond.dayFrom > World.LAST_DAY })
            assertTrue(s.id, Content.weatherOn(s.cond.dayFrom).kind != "hujan")
    }

    /**
     * Every choice flag the story sets is read again somewhere: a chat or scene condition, a
     * profile memory ("Yang kamu tahu"), or code. The exceptions are markers that only close a
     * chapter or open year three, and keys built in code (like "siap_" + an exam).
     */
    @Test
    fun everyChoiceIsAnsweredLater() {
        val dir = listOf("src/main/java/com/rudi/game", "app/src/main/java/com/rudi/game").map { java.io.File(it) }.firstOrNull { it.isDirectory }
            ?: return   // sources not next to the tests (nothing to scan)
        val all = dir.walkTopDown().filter { it.extension == "kt" }.joinToString("\n") { it.readText() }
        val set = Regex("flag\\(\"([a-z0-9_]+)\"\\)").findAll(all).map { it.groupValues[1] }.groupingBy { it }.eachCount()
        val markers = setOf("bab2_selesai", "bab4_selesai", "bab6_selesai", "bab8_selesai", "tahun1_selesai", "sem3_selesai", "tahun2_selesai",
            "orientasi_selesai", "kelompok_mulai", "pulang_libur2", "latihan_4", "siap_uts1_bind",
            "kenal_jendela", "kenal_gym", "kenal_sekolah", "kenal_mall", "kenal_pantai")
        val orphans = set.filter { (f, n) -> f !in markers && Regex("\"" + Regex.escape(f) + "\"").findAll(all).count() <= n }.keys
        assertTrue("Pilihan yang tidak pernah dibalas: $orphans", orphans.isEmpty())
    }

    /** The story never calls the player "Mas" or "Mbak" outright: {mas} fits both (Persona). */
    @Test
    fun formsOfAddressFitBothPlayers() {
        val dir = listOf("src/main/java/com/rudi/game/story", "app/src/main/java/com/rudi/game/story").map { java.io.File(it) }.firstOrNull { it.isDirectory } ?: return
        val bad = dir.walkTopDown().filter { it.extension == "kt" }.flatMap { f ->
            Regex("\"[^\"\\n]*\\b(Mas|Mbak)[,.!?][^\"\\n]*\"").findAll(f.readText()).map { f.name + ": " + it.value }.toList()
        }.toList()
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
        com.rudi.game.story.Persona.set("Rani", com.rudi.game.story.Persona.FEMALE)
        assertEquals("Cabai lagi mahal, Mbak.", com.rudi.game.story.Persona.text("Cabai lagi mahal, {mas}."))
        assertEquals("arya", com.rudi.game.story.Persona.artId("aira"))
        com.rudi.game.story.Persona.reset()
        assertEquals("Cabai lagi mahal, Mas.", com.rudi.game.story.Persona.text("Cabai lagi mahal, {mas}."))
        assertEquals("aira", com.rudi.game.story.Persona.artId("aira"))
    }
}
