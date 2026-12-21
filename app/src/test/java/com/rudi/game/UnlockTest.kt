package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Content
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Line
import com.rudi.game.story.Route
import com.rudi.game.story.Slot
import com.rudi.game.story.Unlocks
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockTest {

    private fun replyAll(e: Engine, pick: Int = 0) {
        var again = true
        while (again) {
            again = false
            for (c in Content.threads) {
                val b = e.pendingReply(c.id) ?: continue
                e.reply(b, pick.coerceAtMost(b.replies.lastIndex)); again = true
            }
        }
    }

    private fun playScene(e: Engine, pick: Int = 0) {
        val s = e.sceneHere() ?: return
        fun run(lines: List<Line>) {
            for (l in lines) when (l) {
                is Line.Choose -> { val o = l.options[pick.coerceAtMost(l.options.lastIndex)]; e.w.picked += o.text; e.apply(o.effects); run(o.then) }
                is Line.Do -> e.apply(l.effects)
                is Line.Say -> Unit
            }
        }
        run(s.lines)
        e.finishScene(s)
    }

    private fun deliveredIndex(w: World, beat: String) = w.delivered.keys.indexOf(beat)

    @Test
    fun theStoryStartsSmall() {
        val e = Engine(Engine.newWorld())
        val w = e.w
        for (a in Unlocks.startApps) assertTrue(a, Unlocks.appOpen(w, a))
        for (a in Unlocks.lockedApps.keys) assertFalse(a, Unlocks.appOpen(w, a))
        assertEquals(Unlocks.startContacts, Unlocks.contacts(w).map { it.id }.toSet())
        assertFalse(Unlocks.contactOpen(w, "dita"))
        assertTrue("Dita can't write before you have her number", e.beats("dita").isEmpty())
        assertFalse(e.jobsOn(2).any { it.id == "presentasi" || it.id == "lembur" })
        assertTrue("mail waits for its app", w.notes.none { it.app == "mail" || it.app == "news" || it.app == "weather" })
        assertEquals(0, e.unreadMail())
    }

    @Test
    fun ditaIntroducesHerselfOnTheFirstWorkDay() {
        val e = Engine(Engine.newWorld())
        AutoPlay.passTo(e, 22 * 60 + 30)
        AutoPlay.nextDay(e)                               // Sunday: no office yet
        assertFalse(Unlocks.contactOpen(e.w, "dita"))
        assertFalse(Unlocks.contactOpen(e.w, "grup_kantor"))
        e.sleep(); AutoPlay.passTo(e, 8 * 60)             // Monday 08.00
        assertTrue(Unlocks.contactOpen(e.w, "dita"))
        assertTrue("dita_d3a" in e.w.delivered)
        assertTrue(e.w.notes.any { it.app == "unlock" && it.ref == "contact:dita" && it.text.contains("Dita") })
        AutoPlay.passTo(e, 9 * 60)
        assertTrue("then she adds you to the office group", Unlocks.contactOpen(e.w, "grup_kantor"))
        assertTrue(deliveredIndex(e.w, "gk_d3a") > deliveredIndex(e.w, "dita_d3a"))
        assertTrue(e.messages("grup_kantor").any { it.from == "yoga" })
    }

    @Test
    fun aMissedChatStillOpensWhatItWouldHaveOpened() {
        val e = Engine(Engine.newWorld())
        repeat(3) { e.sleep() }                           // sleep through days 1 to 3: nothing answered, nothing read
        for (k in listOf("app:pay", "app:mail", "app:news", "app:web", "app:jendela", "contact:dita", "contact:grup_sd", "contact:grup_kantor", "place:gym"))
            assertTrue(k, k in e.w.unlocked)
        // Messages read in the order they arrived.
        assertEquals(e.beats("aira").map { it.id }, e.w.delivered.keys.filter { id -> e.beats("aira").any { it.id == id } })
    }

    @Test
    fun ibuSendsMoneyAndPayOpens() {
        val e = Engine(Engine.newWorld())
        replyAll(e)
        assertFalse(Unlocks.appOpen(e.w, "pay"))
        val before = e.w.money
        e.sleep()
        AutoPlay.passTo(e, 7 * 60 + 30)
        assertTrue("ibu_d2a" in e.w.delivered)
        assertTrue(Unlocks.appOpen(e.w, "pay"))
        assertTrue(Unlocks.appOpen(e.w, "belanja"))
        assertTrue(Unlocks.appOpen(e.w, "weather"))
        assertEquals(before + 50_000, e.w.money)
        assertTrue(e.w.notes.any { it.app == "unlock" && it.ref == "app:pay" && it.text == "Aplikasi baru: Pay" })
        // Pak Harun turns on the office mail at 10.00; the report mail itself comes on Monday.
        AutoPlay.passTo(e, 11 * 60)
        assertTrue(Unlocks.appOpen(e.w, "mail"))
        assertTrue(Unlocks.appOpen(e.w, "news"))
        // Later in the day: music after futsal, web and Jendela in the evening.
        AutoPlay.passTo(e, 22 * 60 + 30)
        for (a in listOf("news", "weather", "music", "web", "jendela")) assertTrue(a, Unlocks.appOpen(e.w, a))
        assertFalse("places come with their own invitations", "place:gym" in e.w.unlocked)
        e.sleep(); AutoPlay.passTo(e, 9 * 60)
        assertTrue(e.w.notes.any { it.app == "mail" && it.ref == "m_harun_format" })
        AutoPlay.passTo(e, 22 * 60 + 30)
        for (p in listOf("place:gym", "place:sekolah")) assertTrue(p, p in e.w.unlocked)
        assertFalse("place:pantai" in e.w.unlocked)
    }

    @Test
    fun routeOpensAfterTheHill() {
        val e = Engine(Engine.newWorld())
        replyAll(e)
        assertFalse(Unlocks.appOpen(e.w, "route"))
        e.travel("bukit")
        playScene(e, 2)
        assertTrue(Unlocks.appOpen(e.w, "route"))
        // Missing the hill opens it too, the next day.
        val e2 = Engine(Engine.newWorld())
        e2.sleep()
        assertTrue(Unlocks.appOpen(e2.w, "route"))
    }

    @Test
    fun nowShowsOnlyStepsWhoseDayHasCome() {
        val e = Engine(Engine.newWorld())
        val aira = Route.path("aira")!!
        e.w.doneEvents += "bukit_1"
        e.w.flags += "janji_pasar"
        // The night market is the next step, but it is on day 2: not offered on day 1.
        assertEquals(Route.State.NEXT, Route.shown(e.w, aira).first { it.step.id == "a_pasar" }.state)
        assertTrue(Route.nextSteps(e.w).none { it.first.id == "aira" })
        assertEquals(2, Route.nextOpenDay(e.w))
        assertTrue(Route.openOn(e.w, 2).any { it.second.step.id == "a_pasar" })
        assertTrue(Route.openOn(e.w, 1).none { it.second.step.id == "a_pasar" })
        e.w.day = 2
        e.w.flags += "janji_festival"    // day 2's promise in the chat is kept already
        val now = Route.nextSteps(e.w).first { it.first.id == "aira" }.second
        assertEquals("a_pasar", now.step.id)
        assertTrue("its only day is the last chance", Route.lastChance(e.w, now))
    }

    @Test
    fun routeStepsFollowTheStory() {
        val e = Engine(Engine.newWorld())
        val aira = Route.path("aira")!!
        var shown = Route.shown(e.w, aira)
        assertEquals(Route.State.NEXT, shown.first().state)
        assertEquals("map:bukit", shown.first().step.open)
        assertEquals("Bukit Senja, hari 1 sore", shown.first().where)
        assertEquals("Festival Lentera di Bukit Senja", shown.last().title)
        replyAll(e)
        e.travel("bukit"); playScene(e, 2)    // hold her hand, then "enjoy the last week" (nikmati)
        shown = Route.shown(e.w, aira)
        assertEquals(Route.State.DONE, shown.first().state)
        assertEquals(1, shown.count { it.state == Route.State.NEXT })
        assertEquals("Pasar Malam, hari 2 malam", shown.first { it.step.id == "a_pasar" }.where)
        assertEquals("???", shown.first { it.step.id == "a_kardus" }.title)
        e.w.flags += "bantu_aira"
        assertEquals("Bantu Aira berkemas di rumah", Route.shown(e.w, aira).first { it.step.id == "a_kardus" }.title)
        // On this branch the early job lead is gone; Dita's news in the cafe is still to come.
        val lamaran = Route.path("lamaran")!!
        assertTrue(Route.shown(e.w, lamaran).none { it.step.id == "l_info_awal" })
        assertEquals(Route.State.HIDDEN, Route.shown(e.w, lamaran).first { it.step.id == "l_kafe" }.state)
        // The other branch on the hill shows the early lead instead.
        val t = Engine(Engine.newWorld())
        replyAll(t)
        t.travel("bukit"); playScene(t, 0)
        assertTrue(t.w.has("tekad"))
        assertTrue(Route.shown(t.w, lamaran).first { it.step.id == "l_info_awal" }.state != Route.State.HIDDEN)
        assertTrue(Route.shown(t.w, lamaran).none { it.step.id == "l_kafe" })
        assertEquals("the night market waits for Aira's invitation", "???", Route.shown(t.w, aira).first { it.step.id == "a_pasar" }.title)

        // Bima's route, played for real: training with Bima ends done, the station is missed.
        val b = Engine(Engine.newWorld())
        val bima = Route.path("bima")!!
        assertEquals(Route.State.HIDDEN, Route.shown(b.w, bima).first { it.step.id == "b_latihan" }.state)
        assertEquals("susul", AutoPlay.run(b, "bima"))
        val after = Route.shown(b.w, bima)
        for (id in listOf("b_ajak", "b_futsal", "b_cerita", "b_latihan4", "b_hibur", "b_latihan", "b_tawaran")) assertEquals(id, Route.State.DONE, after.first { it.step.id == id }.state)
        assertTrue(after.none { it.state == Route.State.NEXT || it.state == Route.State.LATER })
        assertEquals("Taman Kota, hari 12 sore", Route.where(bima.steps.first { it.id == "b_latihan" }))
        assertEquals(Route.State.MISSED, Route.shown(b.w, aira).first { it.step.id == "a_stasiun" }.state)
        assertTrue(Route.nextSteps(b.w).isEmpty())
        assertEquals(7 to 9, Route.progress(b.w, bima))   // the gym and his second trial were left out in this game
    }

    @Test
    fun theWorkRouteOpensItsJobs() {
        val e = Engine(Engine.newWorld())
        replyAll(e)
        repeat(3) { e.sleep() }            // day 4, before anyone wrote
        assertFalse(e.jobsToday().any { it.id == "presentasi" })
        assertTrue(e.w.notes.none { it.app == "work" && it.ref == "presentasi" })
        // Dita asks at 08.00; saying yes opens the job.
        replyAll(e)
        e.advance(70)
        e.reply(e.pendingReply("dita")!!, 0)
        assertTrue("job:presentasi" in e.w.unlocked)
        while (e.w.slot != Slot.SORE) e.advance(60)
        val j = e.jobsToday().first { it.id == "presentasi" }
        assertTrue(e.canWork(j))
        assertTrue("Pak Harun mentions overtime", e.jobsToday().any { it.id == "lembur" })
    }

    @Test
    fun saveAndLoadKeepWhatOpened() {
        val e = Engine(Engine.newWorld())
        replyAll(e)
        e.travel("bukit"); playScene(e)
        AutoPlay.passTo(e, 22 * 60 + 30)
        AutoPlay.nextDay(e); AutoPlay.nextDay(e)
        e.w.bag["teh"] = 1
        e.refresh()
        assertTrue(Unlocks.appOpen(e.w, "bag"))
        val back = World.fromJson(e.w.toJson())
        assertEquals(e.w.unlocked, back.unlocked)
        for (a in Unlocks.lockedApps.keys) assertEquals(a, Unlocks.appOpen(e.w, a), Unlocks.appOpen(back, a))
        assertTrue(Unlocks.contactOpen(back, "dita"))
        assertEquals(e.w.toJson(), back.toJson())
    }

    @Test
    fun olderSavesKeepWhatTheyReached() {
        val w = World()
        w.day = 3; w.minutes = 9 * 60
        w.doneEvents += "bukit_1"; w.flags += setOf("bukit_1", "bantu_dita"); w.delivered["dita_1"] = "18.00"
        val e = Engine(w)
        e.refresh()
        assertTrue(Unlocks.appOpen(w, "route"))
        assertTrue(Unlocks.contactOpen(w, "dita"))
        assertTrue(Unlocks.jobOpen(w, "presentasi"))
        assertTrue("day-2 openers arrive late rather than never", Unlocks.appOpen(w, "pay") && Unlocks.appOpen(w, "mail"))
    }

    @Test
    fun everyWeekStillReachesItsEndingAndOpensThePhone() {
        for (st in AutoPlay.styles) {
            val e = Engine(Engine.newWorld())
            assertEquals("style ${st.id}", st.ending, AutoPlay.run(e, st.id))
            for (k in listOf("app:pay", "app:mail", "app:route", "contact:dita")) assertTrue("${st.id}: $k", k in e.w.unlocked)
            val shared = listOf("harun_dita", "harun_dita2").maxOf { deliveredIndex(e.w, it) }
            for (b in e.beats("dita")) assertTrue("${st.id}: ${b.id}", deliveredIndex(e.w, b.id) > shared)
        }
    }

    @Test
    fun unlockKeysAreValid() {
        val kinds = setOf("app", "contact", "place", "job", "shop")
        val fx = Content.beats.flatMap { b -> b.effects + b.replies.flatMap { it.effects } } +
            (Content.scenes + Content.moreScenes).flatMap { it.effects }
        val keys = fx.filterIsInstance<Effect.Unlock>().map { it.key }
        assertTrue(keys.isNotEmpty())
        for (k in keys) {
            val (kind, id) = k.substringBefore(":") to k.substringAfter(":")
            assertTrue(k, kind in kinds)
            when (kind) {
                "app" -> assertTrue(k, id in Unlocks.lockedApps)
                "contact" -> assertTrue(k, id in Unlocks.lockedContacts && Content.contact(id) != null)
                "job" -> assertTrue(k, id in Unlocks.lockedJobs && Content.jobs.any { it.id == id })
            }
        }
        // Everything locked has a way to open.
        for (a in Unlocks.lockedApps.keys - "bag") assertTrue(a, "app:$a" in keys)
        for (c in Unlocks.lockedContacts) assertTrue(c, "contact:$c" in keys)
        for (j in Unlocks.lockedJobs) assertTrue(j, "job:$j" in keys)
        for (p in listOf("gym", "pantai", "bioskop", "mall", "sekolah")) assertTrue(p, "place:$p" in keys)
        assertTrue("shop:gadgetku" in keys)
        // Route steps point at real places and people.
        for (p in Route.paths) for (s in p.steps) {
            val (app, ref) = s.open.substringBefore(":") to s.open.substringAfter(":", "")
            if (app == "map") assertNotNull(s.open, Content.places.firstOrNull { it.id == ref })
            if (app == "chat") assertNotNull(s.open, Content.contact(ref))
            assertTrue(s.id, s.dayFrom in 1..World.LAST_DAY && s.dayTo in s.dayFrom..World.LAST_DAY)
        }
    }
}
