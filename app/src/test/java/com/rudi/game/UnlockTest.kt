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
            for (c in Content.contacts) {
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
    fun ditaAppearsAfterPakHarunSharesHerNumber() {
        val e = Engine(Engine.newWorld())
        replyAll(e)
        while (e.w.slot != Slot.MALAM) e.advance(60)
        assertTrue(Unlocks.contactOpen(e.w, "dita"))
        assertTrue("harun_dita" in e.w.delivered)
        assertTrue(e.w.notes.any { it.app == "unlock" && it.ref == "contact:dita" && it.text.contains("Dita") })
        val shared = deliveredIndex(e.w, "harun_dita")
        assertTrue("dita_1" in e.w.delivered)
        assertTrue(deliveredIndex(e.w, "dita_1") > shared)
        assertTrue(e.unread("dita") > 0)
        // The next morning Pak Harun doesn't introduce her again.
        e.sleep(); replyAll(e)
        assertFalse("harun_dita2" in e.w.delivered)
    }

    @Test
    fun skippingTheEveningStillBringsDitaNextMorning() {
        val e = Engine(Engine.newWorld())
        replyAll(e)
        e.sleep()
        assertTrue("harun_dita2" in e.w.delivered)
        assertTrue(Unlocks.contactOpen(e.w, "dita"))
        replyAll(e)
        assertTrue("Dita's day 2 question arrives the same morning", "dita_2f" in e.w.delivered || "dita_2" in e.w.delivered)
        val shared = deliveredIndex(e.w, "harun_dita2")
        for (b in e.beats("dita")) assertTrue(b.id, deliveredIndex(e.w, b.id) > shared)
        // Messages read in the order they arrived.
        assertEquals(e.beats("dita").map { it.id }, e.w.delivered.keys.filter { id -> e.beats("dita").any { it.id == id } })
    }

    @Test
    fun ibuSendsMoneyAndPayOpens() {
        val e = Engine(Engine.newWorld())
        replyAll(e)
        assertFalse(Unlocks.appOpen(e.w, "pay"))
        val before = e.w.money
        e.sleep()
        assertTrue("ibu_uang" in e.w.delivered)
        assertTrue(Unlocks.appOpen(e.w, "pay"))
        assertTrue(Unlocks.appOpen(e.w, "belanja"))
        assertEquals(before + 50_000, e.w.money)
        assertTrue(e.w.notes.any { it.app == "unlock" && it.ref == "app:pay" && it.text == "Aplikasi baru: Pay" })
        // Pak Harun's mail about the report opens Surel, and the waiting mail is announced.
        assertTrue(Unlocks.appOpen(e.w, "mail"))
        assertTrue(e.w.notes.any { it.app == "mail" && it.ref == "m_harun_format" })
        assertTrue(e.unreadMail() > 0)
        // Later in the day: news, weather, web and the places mentioned in chats.
        e.advance(5 * 60); replyAll(e)
        e.advance(5 * 60); replyAll(e)
        for (a in listOf("news", "weather", "music", "web")) assertTrue(a, Unlocks.appOpen(e.w, a))
        for (p in listOf("place:gym", "place:sekolah", "place:mall", "place:bioskop")) assertTrue(p, p in e.w.unlocked)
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
        assertEquals(Route.State.NEXT, Route.shown(t.w, lamaran).first { it.step.id == "l_info_awal" }.state)
        assertTrue(Route.shown(t.w, lamaran).none { it.step.id == "l_kafe" })
        assertTrue(Route.shown(t.w, aira).none { it.step.id == "a_pasar" })

        // Bima's route, played for real: training with Bima ends done, the station is missed.
        val b = Engine(Engine.newWorld())
        val bima = Route.path("bima")!!
        assertEquals(Route.State.HIDDEN, Route.shown(b.w, bima).first { it.step.id == "b_latihan" }.state)
        assertEquals("susul", AutoPlay.run(b, "bima"))
        val after = Route.shown(b.w, bima)
        for (id in listOf("b_ajak", "b_futsal", "b_cerita", "b_latihan", "b_tawaran")) assertEquals(id, Route.State.DONE, after.first { it.step.id == id }.state)
        assertTrue(after.none { it.state == Route.State.NEXT || it.state == Route.State.LATER })
        assertEquals("Taman Kota, hari 12 sore", Route.where(bima.steps.first { it.id == "b_latihan" }))
        assertEquals(Route.State.MISSED, Route.shown(b.w, aira).first { it.step.id == "a_stasiun" }.state)
        assertTrue(Route.nextSteps(b.w).isEmpty())
        assertEquals(5 to 8, Route.progress(b.w, bima))   // the gym, cheering him up and his second trial were left out in this game
    }

    @Test
    fun theWorkRouteOpensItsJobs() {
        val e = Engine(Engine.newWorld())
        replyAll(e)
        e.sleep()
        assertFalse(e.jobsToday().any { it.id == "presentasi" })
        assertTrue(e.w.notes.none { it.app == "work" && it.ref == "presentasi" })
        // Dita asks; saying yes opens the job.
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
        e.sleep(); replyAll(e)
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
