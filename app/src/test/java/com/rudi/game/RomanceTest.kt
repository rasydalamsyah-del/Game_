package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Days
import com.rudi.game.story.Catalog
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.Line
import com.rudi.game.story.Romance
import com.rudi.game.story.Romance.Stage
import com.rudi.game.story.Scene
import com.rudi.game.story.World
import com.rudi.game.story.canConfess
import com.rudi.game.story.canPropose
import com.rudi.game.story.confess
import com.rudi.game.story.dateBlocked
import com.rudi.game.story.datePlaces
import com.rudi.game.story.finishDate
import com.rudi.game.story.giveItem
import com.rudi.game.story.invite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RomanceTest {

    private fun world(gender: String = "L"): Engine {
        val w = Engine.newWorld()
        w.playerGender = gender
        return Engine(w)
    }

    private fun replyAll(e: Engine) {
        var again = true
        while (again) {
            again = false
            for (c in Content.threads) { val b = e.pendingReply(c.id) ?: continue; e.reply(b, 0); again = true }
        }
    }

    /** Plays a date scene as the player would (first option), then finishes it. */
    private fun playDate(e: Engine, s: Scene) {
        fun run(lines: List<Line>) {
            for (l in lines) when (l) {
                is Line.Choose -> { val o = l.options[0]; e.apply(o.effects); run(o.then) }
                is Line.Do -> e.apply(l.effects)
                is Line.Say -> Unit
            }
        }
        run(s.lines)
        e.finishDate(s)
    }

    /** A game with Dita in the phone and nobody waiting for an answer. */
    private fun withDita(gender: String = "L"): Engine {
        val e = world(gender)
        e.w.unlocked += "contact:dita"
        e.refresh(); replyAll(e)
        return e
    }

    @Test
    fun whoCanBeRomanced() {
        val l = World().apply { playerGender = "L" }
        val p = World().apply { playerGender = "P" }
        assertTrue(Romance.canRomance(l, "aira")); assertTrue(Romance.canRomance(p, "aira"))
        assertTrue(Romance.canRomance(l, "dita")); assertFalse(Romance.canRomance(p, "dita"))
        assertTrue(Romance.canRomance(p, "bima")); assertFalse(Romance.canRomance(l, "bima"))
        for (w in listOf(l, p)) {
            assertFalse("never family", Romance.canRomance(w, "ibu"))
            assertFalse("never the boss", Romance.canRomance(w, "harun"))
            assertNull(Romance.stage(w, "ibu")); assertNull(Romance.stage(w, "harun"))
            assertNull(Romance.statusLine(w, "harun"))
            // The rule itself: adults only, never family, the other gender.
            for (c in Content.contacts) if (Romance.canRomance(w, c.id)) {
                assertTrue(c.age >= 18); assertFalse(c.family)
                assertTrue(Romance.genderOf(w, c) != w.playerGender)
            }
        }
        // The lead is always the other gender from the player.
        assertEquals("P", Romance.genderOf(l, Content.contact("aira")!!))
        assertEquals("L", Romance.genderOf(p, Content.contact("aira")!!))
    }

    @Test
    fun stagesFollowCloseness() {
        val w = World()
        w.vars["dita"] = 1; assertEquals(Stage.KENAL, Romance.stage(w, "dita"))
        w.vars["dita"] = 2; assertEquals(Stage.TEMAN, Romance.stage(w, "dita"))
        w.vars["dita"] = 5; assertEquals(Stage.DEKAT, Romance.stage(w, "dita"))
        // Aira's closeness counts the bookmark and the treat, as the story does.
        w.vars["aira"] = 4; assertEquals(Stage.TEMAN, Romance.stage(w, "aira"))
        w.flags += "beli_pembatas"; assertEquals(Stage.DEKAT, Romance.stage(w, "aira"))
        w.romance["dita"] = "pacaran"; assertEquals(Stage.PACARAN, Romance.stage(w, "dita"))
        w.romance["dita"] = "tunangan"; assertEquals(Stage.TUNANGAN, Romance.stage(w, "dita"))
        assertEquals("dita", Romance.partner(w)); assertEquals("dita", Romance.engagedTo(w))
    }

    @Test
    fun confessionIsOfferedOnlyWhenItWouldBeAccepted() {
        val e = withDita()
        e.w.vars["dita"] = 4
        assertFalse("only from Dekat", e.canConfess("dita"))
        e.w.vars["dita"] = 5
        assertFalse("not offered while it would only be declined", e.canConfess("dita"))
        assertFalse("nothing happens before then", e.confess("dita").ok)
        assertNull(e.w.romance["dita"])
        e.w.vars["dita"] = 6
        assertTrue(e.canConfess("dita"))
        val yes = e.confess("dita")
        assertTrue(yes.accepted)
        assertEquals(Stage.PACARAN, Romance.stage(e.w, "dita"))
        assertTrue("the answer shows in the chat", e.messages("dita").any { it.fromMe && it.text.contains("pacarku") })
        // One sweetheart at a time.
        e.w.vars["aira"] = 7
        assertFalse(e.canConfess("aira"))
        assertFalse(e.canConfess("dita"))
    }

    @Test
    fun ignoredPeopleDriftAwayButFamilyDoesNot() {
        val e = withDita()
        val w = e.w
        w.vars["dita"] = 3; w.vars["ibu"] = 3; w.vars["harun"] = 3; w.vars["bima"] = 3
        w.lastTouch["dita"] = 1; w.lastTouch["ibu"] = 1; w.lastTouch["harun"] = 1; w.lastTouch["bima"] = 1
        w.romanceLog["kencan:dita"] = 1   // you asked Dita out once: from now on she notices being ignored
        for (id in listOf("ibu", "harun", "bima")) w.romanceLog["kencan:$id"] = 1
        // No replies, gifts, dates or scenes from here on.
        repeat(3) { e.sleep() }           // days 2, 3, 4: not yet
        assertEquals(4, w.day); assertEquals(3, w.v("dita"))
        e.sleep()                         // day 5: three full days ignored
        assertEquals(2, w.v("dita"))
        e.sleep()                         // day 6: once a day
        assertEquals(1, w.v("dita"))
        e.sleep()                         // day 7: below Teman, it stops
        assertEquals(1, w.v("dita"))
        assertEquals("one notice per three days", 1, w.notes.count { it.text.contains("dilupakan") && it.ref == "dita" })
        assertEquals(3, w.v("ibu")); assertEquals(3, w.v("harun"))
        assertEquals("Bima isn't romanceable for a male player", 3, w.v("bima"))
        // Never below zero, and a gift keeps someone close.
        w.vars["dita"] = 2
        w.bag["kopi"] = 1
        assertTrue(e.giveItem("kopi", "dita").ok)
        repeat(3) { e.sleep() }
        assertTrue(w.v("dita") >= 2)
        // Someone you never asked out doesn't drift: the story's own closeness stays.
        val f = withDita()
        f.w.vars["dita"] = 3; f.w.lastTouch["dita"] = 1
        repeat(6) { f.sleep() }
        assertEquals(3, f.w.v("dita"))
    }

    @Test
    fun aRingIsNeededToBecomeEngaged() {
        assertEquals(listOf("mall"), Catalog.shops.filter { "cincin" in it.items }.map { it.id })
        assertFalse(Catalog.item("cincin")!!.gift)
        val e = withDita()
        e.w.romance["dita"] = "pacaran"
        e.w.vars["dita"] = 8
        assertFalse("no ring", e.canPropose("dita"))
        assertFalse(e.invite("dita", "kafe", propose = true).ok)
        e.w.bag["cincin"] = 1
        assertTrue(e.canPropose("dita"))
        val place = e.datePlaces("dita").first()
        val r = e.invite("dita", place.id, propose = true)
        assertTrue(r.message, r.accepted)
        assertEquals(place.id, e.w.location)
        playDate(e, r.scene!!)
        assertEquals(Stage.TUNANGAN, Romance.stage(e.w, "dita"))
        assertNull(e.w.bag["cincin"])
        assertTrue(Romance.statusLine(e.w, "dita")!!.startsWith("Tunangan"))
    }

    @Test
    fun oneDatePerPersonPerDay() {
        val e = world()
        replyAll(e)
        e.w.doneEvents += "bukit_1"; e.w.flags += "bukit_1"
        e.sleep()                                  // day 2, Sunday: nobody works
        while (e.w.minutes < 16 * 60) { e.advance(60); replyAll(e) }
        val w = e.w
        w.flags -= "janji_pasar"                   // no night market planned with her tonight
        w.vars["aira"] = 3
        val places = e.datePlaces("aira")
        assertTrue(places.isNotEmpty())
        assertTrue("liked places come first", Romance.liked("aira", places.first().id))
        val before = Romance.points(w, "aira")
        val r = e.invite("aira", places.first().id)
        assertTrue(r.message, r.accepted)
        assertNotNull(r.scene)
        val chooses = r.scene!!.lines.filterIsInstance<Line.Choose>()
        assertEquals("one choice", 1, chooses.size)
        assertEquals(2, chooses[0].options.size)
        // One option suits her (+1), the other is kind but plain; neither hurts.
        fun warmth(o: com.rudi.game.story.Option) = o.effects.filterIsInstance<com.rudi.game.story.Effect.Var>().filter { it.name == "aira" }.sumOf { it.add }
        assertEquals("one option suits her", 1, chooses[0].options.count { warmth(it) == 1 })
        assertTrue("neither hurts", chooses[0].options.all { warmth(it) >= 0 })
        assertTrue(r.scene!!.lines.count { it is Line.Say } in 3..5)
        assertTrue("she answers in the chat", e.messages("aira").any { it.fromMe && it.text.startsWith("Mau jalan ke") })
        playDate(e, r.scene!!)
        assertEquals("+1 for the date, +1 for a place they like", before + 2, Romance.points(w, "aira"))
        assertNotNull(e.dateBlocked("aira"))
        assertFalse(e.invite("aira", places.first().id).ok)
        e.sleep(); replyAll(e)
        while (e.w.minutes < 16 * 60) e.advance(60)
        replyAll(e)
        assertNull(e.dateBlocked("aira"))
        // Someone you hardly know says "lain kali", and nobody travels.
        e.w.unlocked += "contact:dita"; e.refresh(); replyAll(e)
        e.w.vars["dita"] = 0
        val home = e.w.location
        val no = e.invite("dita", e.datePlaces("dita").first().id)
        assertTrue(no.ok); assertFalse(no.accepted)
        assertEquals(home, e.w.location)
        assertNull(no.scene)
        // Nobody else gets the date options at all.
        assertTrue(e.datePlaces("ibu").isEmpty()); assertTrue(e.datePlaces("harun").isEmpty()); assertTrue(e.datePlaces("bima").isEmpty())
        // A "no" still counts as today's invitation: no asking again and again.
        assertTrue(e.dateBlocked("dita")!!.contains("sudah mengajak"))
        assertFalse(e.invite("dita", e.datePlaces("dita").first().id).ok)
    }

    @Test
    fun peopleAreBusyByTheirOwnDayAndTheStory() {
        val e = world()
        e.w.vars["aira"] = 3; e.w.vars["dita"] = 3
        // Day 1: Aira is waiting at the hill, she isn't asked anywhere else.
        assertTrue(e.dateBlocked("aira")!!.contains("Bukit Senja"))
        // Monday: Dita is on campus until 16.00, free after.
        while (e.w.day < 3) e.sleep()
        e.w.unlocked += "contact:dita"
        e.w.minutes = 11 * 60
        assertTrue(e.dateBlocked("dita")!!.contains("kampus"))
        e.w.minutes = 16 * 60 + 30
        assertNull(e.dateBlocked("dita"))
        // A meeting with Aira already planned for later today comes first.
        while (e.w.day < Days.SCHOOL) e.sleep()
        e.w.flags += "janji_sekolah"
        e.w.minutes = 11 * 60
        assertTrue(e.dateBlocked("aira")!!.contains("13.00"))
        e.w.minutes = 14 * 60 + 30                 // the visit is over
        AutoPlay.answer(e)
        assertNull(e.dateBlocked("aira"))
        // The rainy day: Aira packs, unless you are helping her.
        while (e.w.day < Days.RAIN) e.sleep()
        e.w.minutes = 13 * 60
        assertTrue(e.dateBlocked("aira")!!.contains("berkemas"))
        // The full moon: everyone meets at the festival.
        while (e.w.day < World.LAST_DAY) e.sleep()
        e.w.minutes = 13 * 60
        assertTrue(e.dateBlocked("aira")!!.contains("festival"))
    }

    @Test
    fun romanceIsSavedAndOldSavesLoad() {
        val w = World()
        w.lastTouch["aira"] = 4; w.romance["aira"] = "tunangan"; w.romanceLog["kencan:aira"] = 4
        val back = World.fromJson(w.toJson())
        assertEquals(4, back.lastTouch["aira"]); assertEquals("tunangan", back.romance["aira"]); assertEquals(4, back.romanceLog["kencan:aira"])
        val old = World.fromJson("{\"v\":1,\"day\":3}")
        assertTrue(old.lastTouch.isEmpty() && old.romance.isEmpty() && old.romanceLog.isEmpty())
    }

    @Test
    fun autoPlayEndingsHoldForBothPlayers() {
        for (g in listOf("L", "P")) for (st in AutoPlay.styles) {
            val e = world(g)
            assertEquals("style ${st.id} ($g)", st.ending, AutoPlay.run(e, st.id))
            assertNull("AutoPlay never dates", Romance.partner(e.w))
            assertTrue("nobody drifts away in ${st.id} ($g)", e.w.romanceLog.keys.none { it.startsWith("pudar:") })
        }
    }

    @Test
    fun aSweetheartElsewhereClosesTheHarbourAndTheEpilogueTellsOfLove() {
        // Dating Dita: the festival offers no following Aira, and the epilogue says so.
        val e = world("L")
        e.w.romance["dita"] = "pacaran"
        assertEquals("janji", AutoPlay.run(e, "susul"))
        val fest = Content.festivalScene(e.w)
        assertTrue(fest.lines.any { it is Line.Say && it.text.contains("Salam buat Dita") })
        assertTrue(fest.lines.filterIsInstance<Line.Choose>().flatMap { it.options }.none { it.text.contains("menyusulmu") })
        assertTrue(Content.epilogue(e.w).any { it.startsWith("Dita dan kamu masih berpacaran") })
        // Engaged to Aira and following her: a wedding in the harbour town.
        val f = world("P")
        f.w.romance["aira"] = "tunangan"
        assertEquals("susul", AutoPlay.run(f, "susul"))
        assertTrue(Content.epilogue(f.w).any { it.contains("bertunangan") && it.contains("Kota Pelabuhan") })
        // Engaged and staying: a long-distance engagement.
        val g = world("L")
        g.w.romance["aira"] = "tunangan"
        assertEquals("janji", AutoPlay.run(g, "janji"))
        assertTrue(Content.epilogue(g.w).any { it.contains("jarak jauh") })
    }

    @Test
    fun noDateStartsLateAtNight() {
        val e = withDita()
        e.w.minutes = 21 * 60 + 30
        assertNull(e.dateBlocked("dita"))
        e.w.minutes = 22 * 60
        assertNotNull(e.dateBlocked("dita"))
    }
}
