package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.ChoiceMap
import com.rudi.game.story.DaySummary
import com.rudi.game.story.Content
import com.rudi.game.story.Effect
import com.rudi.game.story.Engine
import com.rudi.game.story.Json
import com.rudi.game.story.Line
import com.rudi.game.story.Mood
import com.rudi.game.story.Recap
import com.rudi.game.story.Sky
import com.rudi.game.story.Scene
import com.rudi.game.story.Slot
import com.rudi.game.story.World
import com.rudi.game.story.Days
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StoryEngineTest {

    private fun play(e: Engine, s: Scene, pick: Int = 0) {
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

    private fun replyAll(e: Engine, pick: Int) {
        // Answering one person can release the next person's question, so loop until none waits.
        var again = true
        while (again) {
            again = false
            for (c in Content.threads) {
                val b = e.pendingReply(c.id) ?: continue
                e.reply(b, pick.coerceAtMost(b.replies.lastIndex)); again = true
            }
        }
    }

    private fun goTo(e: Engine, place: String, pick: Int = 0) {
        val s = e.travel(place)
        if (s != null) play(e, s, pick)
    }

    private fun untilEvening(e: Engine) {
        while (e.w.slot != Slot.MALAM) e.advance(60)
    }

    @Test
    fun messagesKnowTheDayTheyArrived() {
        val e = Engine(Engine.newWorld())
        AutoPlay.passTo(e, 22 * 60 + 30)
        AutoPlay.nextDay(e); AutoPlay.nextDay(e)          // day 3: Dita introduces herself
        AutoPlay.nextDay(e)                               // day 4: she asks for help
        val dita = e.messages("dita")
        assertEquals("Dita's hello came on day 3, the first work day", 3, dita.first().day)
        assertTrue("and her day-4 question on day 4", dita.any { it.day == 4 })
        val back = World.fromJson(e.w.toJson())
        assertEquals(e.w.deliveredDay, back.deliveredDay)
    }

    @Test
    fun aChatShowsOneBubbleUntilItIsOpened() {
        val e = Engine(Engine.newWorld())
        val all = e.messages("aira")
        assertTrue(all.size >= 3)
        assertEquals(0, e.seen("aira"))
        assertEquals("one unread conversation, not one per bubble", 1, e.unread("aira"))
        assertEquals(all.first { !it.fromMe }.text, e.firstUnseen("aira")!!.text)
        assertEquals("the notification shows the first bubble", all.first { !it.fromMe }.text,
            e.w.notes.last { it.app == "chat" && it.ref == "aira" }.text)
        e.markSeen("aira", 2)
        assertEquals(2, e.seen("aira"))
        assertEquals(1, e.unread("aira"))
        e.markRead("aira")
        assertEquals(all.size, e.seen("aira"))
        assertEquals(0, e.unread("aira"))
        assertEquals(e.seen("aira"), Engine(World.fromJson(e.w.toJson())).seen("aira"))
    }

    @Test
    fun jsonRoundTrip() {
        val v = mapOf("a" to listOf(1L, 2L, "x\"y\n"), "b" to true, "c" to null, "d" to mapOf("e" to 1.5))
        assertEquals(v, Json.parse(Json.write(v)))
    }

    @Test
    fun worldSurvivesSaveAndLoad() {
        val w = Engine.newWorld()
        val e = Engine(w)
        replyAll(e, 0)
        e.addMemo("Tes", "isi\"aneh\"\nbaris dua")
        e.pay(-5000, "Kopi")
        e.takePhoto()
        val back = World.fromJson(w.toJson())
        assertEquals(w.toJson(), back.toJson())
        assertEquals("Tes", back.memos.first().title)
    }

    @Test
    fun brokenSaveStartsCleanInsteadOfCrashing() {
        val w = World.fromJson("{not json")
        assertEquals(1, w.day)
    }

    @Test
    fun bestEndingNeedsCareAndTheApplication() {
        val e = Engine(Engine.newWorld())
        AutoPlay.answer(e)
        goTo(e, "bukit", 2)               // hold her hand: +2
        AutoPlay.passTo(e, 22 * 60 + 30)
        e.sleep()                          // day 2
        AutoPlay.passTo(e, 12 * 60)
        assertTrue(e.buy("pembatas", 35_000, "Pembatas buku kayu"))
        AutoPlay.passTo(e, 22 * 60 + 30)
        while (e.w.day < Days.RAIN - 1) AutoPlay.nextDay(e)
        e.sleep()                          // the rainy day
        AutoPlay.passTo(e, 12 * 60)
        goTo(e, "kafe")
        val mail = e.inbox().first { it.id == "m_lowongan" }
        e.mailAction(mail, mail.actions.first())
        while (e.w.day < World.LAST_DAY) AutoPlay.nextDay(e)
        AutoPlay.answer(e)
        untilEvening(e)
        val festival = e.travel("bukit")
        assertNotNull(festival)
        play(e, festival!!)
        assertEquals("susul", e.w.ending)
    }

    @Test
    fun skippingTheFestivalEndsLate() {
        val e = Engine(Engine.newWorld())
        repeat(World.LAST_DAY - 1) { e.sleep() }
        assertEquals(World.LAST_DAY, e.w.day)
        e.sleep()
        assertEquals("terlambat", e.w.ending)
    }

    @Test
    fun coldWeekEndsInFarewell() {
        val e = Engine(Engine.newWorld())
        replyAll(e, 1)
        repeat(World.LAST_DAY - 1) { e.sleep(); replyAll(e, 2) }
        untilEvening(e)
        val s = e.travel("bukit")!!
        play(e, s)
        assertEquals("pisah", e.w.ending)
    }

    @Test
    fun rainClosesTheHill() {
        val e = Engine(Engine.newWorld())
        repeat(Days.RAIN - 1) { e.sleep() }
        assertEquals("hujan", e.weather.kind)
        untilEvening(e)
        assertFalse(e.placeOpen(Content.place("bukit")))
        assertNull(e.travel("bukit"))
    }

    @Test
    fun jobsPayAndTakeTime() {
        val e = Engine(Engine.newWorld())
        e.sleep(); e.sleep()               // day 3, Monday: the first work day
        val job = Content.jobs.first { it.id == "laporan" }
        assertTrue(e.canWork(job))
        val before = e.w.money
        val earned = e.finishJob(job, 100)
        assertEquals(job.pay, earned)
        assertEquals(before + earned, e.w.money)
        assertTrue(e.w.has("laporan"))
        assertFalse(e.canWork(job))
    }

    @Test
    fun leavingAJobHalfwayLowersItsBestScore() {
        val e = Engine(Engine.newWorld())
        e.sleep(); e.sleep()
        val job = Content.jobs.first { it.id == "laporan" }
        assertEquals(100, e.jobCap(job))
        e.startJob(job)                    // first try, left halfway
        assertEquals(100, e.jobCap(job))
        e.startJob(job)                    // second try
        assertEquals(80, e.jobCap(job))
        val earned = e.finishJob(job, 100)
        assertEquals(80, e.w.jobsDone[e.jobKey(job)])
        assertEquals(e.jobPay(job, 80), earned)
        assertEquals(job.pay * 90 / 100, earned)
        // Never below 50.
        val other = Engine(Engine.newWorld()); other.sleep(); other.sleep()
        repeat(6) { other.startJob(job) }
        assertEquals(50, other.jobCap(job))
    }

    @Test
    fun relaxedGamesAreOfferedOnceAfterTwoLowScores() {
        val e = Engine(Engine.newWorld())
        e.w.jobsDone["a@3"] = 40
        assertFalse(e.shouldOfferRelaxed())
        e.w.jobsDone["b@3"] = 85
        assertFalse(e.shouldOfferRelaxed())
        e.w.jobsDone["c@4"] = 30; e.w.jobsDone["d@4"] = 45
        assertTrue(e.shouldOfferRelaxed())
        e.markRelaxedOffered()
        assertFalse("only once", e.shouldOfferRelaxed())
    }

    @Test
    fun cannotSendMoreThanBalance() {
        val e = Engine(Engine.newWorld())
        assertFalse(e.send("aira", e.w.money + 1, ""))
        // The ice cream promised for being late on the first day (ChatWeek1).
        e.w.flags += "telat_d1"
        assertTrue(e.send("aira", 15_000, "es krim"))
        assertTrue(e.w.has("traktir"))
    }

    @Test
    fun readingClearsUnread() {
        val e = Engine(Engine.newWorld())
        assertTrue(e.unread("aira") > 0)
        e.markRead("aira")
        assertEquals(0, e.unread("aira"))
    }

    @Test
    fun contentReferencesAreValid() {
        val contacts = Content.contacts.map { it.id }.toSet()
        val threads = Content.threads.map { it.id }.toSet()
        val writers = contacts + Content.people.map { it.id }
        val places = Content.places.map { it.id }.toSet()
        val beatIds = Content.beats.map { it.id }
        assertEquals("beat ids unique", beatIds.size, beatIds.toSet().size)
        for (b in Content.beats) {
            assertTrue("unknown thread ${b.thread}", b.thread in threads)
            val group = Content.contact(b.thread)!!.isGroup
            for (m in b.msgs + b.replies.flatMap { it.answer }) {
                assertTrue(m.photo < 14)
                // In a group every message from someone else says who wrote it, and they are in the group.
                if (group && !m.fromMe) assertTrue("${b.id}: '${m.text}' needs a writer", m.from in Content.contact(b.thread)!!.members)
                if (!group) assertTrue("${b.id}: a writer only in groups", m.from.isEmpty())
                if (m.from.isNotEmpty()) assertTrue(m.from in writers)
            }
            b.cond.after?.let { assertNotNull("${b.id} follows ${it}", Content.beatById(it)) }
        }
        for (s in Content.scenes) assertTrue("scene ${s.id} place", s.cond.at == null || s.cond.at in places)
        for (c in Content.calls) assertTrue(c.contact in contacts)
        val allEffects = Content.scenes.flatMap { it.effects } + Content.endings.map { Effect.Cg(it.cg) }
        for (fx in allEffects) if (fx is Effect.Cg) assertTrue(fx.index in 0 until 14)
        val urls = Content.pages.map { it.url }.toSet()
        for (p in Content.pages) {
            Regex("\\]\\(([^)]+)\\)").findAll(p.body).forEach { assertTrue("dead link ${it.groupValues[1]}", it.groupValues[1] in urls) }
        }
    }

    @Test
    fun stationSceneNeedsTheAgreement() {
        val e = Engine(Engine.newWorld())
        repeat(Days.TICKET - 1) { e.sleep() }   // the ticket day, morning
        AutoPlay.passTo(e, 10 * 60)        // agree to go to the station when Aira asks at 09.00
        assertTrue(e.w.has("temani"))
        while (e.w.slot != Slot.SORE) e.advance(60)
        val s = e.travel("stasiun")
        assertNotNull(s)
        assertEquals("stasiun_4", s!!.id)
    }

    @Test
    fun bimaRouteOpensTheTrainingScene() {
        val e = Engine(Engine.newWorld())
        assertEquals("susul", AutoPlay.run(e, "bima"))
        assertTrue("bima_4" in e.w.doneEvents)
        assertTrue(e.w.has("dukungan_bima"))
        assertFalse(e.w.has("lamaran") || e.w.has("rekomendasi"))
        assertTrue(Content.epilogue(e.w).any { it.startsWith("Bima") })
    }

    @Test
    fun helpingDitaCostsTheFutsal() {
        val e = Engine(Engine.newWorld())
        AutoPlay.passTo(e, 22 * 60 + 30)
        AutoPlay.nextDay(e)                // day 2: say yes to futsal
        assertTrue(e.w.has("futsal_ya"))
        AutoPlay.nextDay(e)                // day 3
        e.sleep()                          // day 4: Bima asks to practise at 16.00, then Dita asks for help at 16.00
        AutoPlay.passTo(e, 9 * 60)
        assertTrue(e.w.has("latihan_ya"))
        assertTrue(e.w.has("batal_futsal"))
        val before = e.w.v("bima")
        AutoPlay.passTo(e, 13 * 60)
        assertTrue("Bima says he is disappointed", "bima_d4x" in e.w.delivered)
        assertEquals(before - 1, e.w.v("bima"))
        while (e.w.slot != Slot.SORE) e.advance(60)
        assertNull("no practice for you today", e.travel("taman"))
    }

    @Test
    fun ditaRouteGivesTheRecommendation() {
        val e = Engine(Engine.newWorld())
        AutoPlay.answer(e)
        goTo(e, "bukit", 2)
        AutoPlay.passTo(e, 22 * 60 + 30)
        AutoPlay.nextDay(e)                // day 2
        assertTrue(e.buy("pembatas", 35_000, "Pembatas buku kayu"))
        e.sleep()                          // day 3: the weekly report
        AutoPlay.passTo(e, 9 * 60)
        val laporan = e.jobsToday().first { it.id == "laporan" }
        assertTrue(e.canWork(laporan))
        e.finishJob(laporan, 100)
        AutoPlay.passTo(e, 22 * 60 + 30)
        e.sleep()                          // day 4: agree to help Dita
        AutoPlay.passTo(e, 9 * 60)
        assertTrue(e.w.has("bantu_dita"))
        val pres = e.jobsToday().first { it.id == "presentasi" }
        var guard = 0
        while (!e.canWork(pres) && guard++ < 12) { e.advance(60); AutoPlay.answer(e) }
        assertTrue(e.canWork(pres))
        e.finishJob(pres, 100)
        assertTrue(e.w.has("presentasi"))
        AutoPlay.passTo(e, 22 * 60 + 30)
        while (e.w.day < Days.LIST) AutoPlay.nextDay(e)   // Pak Harun calls on day 9
        assertTrue(e.w.has("minat_cabang"))
        AutoPlay.nextDay(e)                // the recommendation mail comes the next day
        val mail = e.inbox().first { it.id == "m_rekomendasi" }
        e.mailAction(mail, mail.actions.first())
        assertTrue(e.w.has("rekomendasi"))
        while (e.w.day < World.LAST_DAY) AutoPlay.nextDay(e)
        untilEvening(e)
        play(e, e.travel("bukit")!!)
        assertEquals("susul", e.w.ending)
    }

    @Test
    fun closenessWithoutMovingEndsInAPromise() {
        val e = Engine(Engine.newWorld())
        AutoPlay.answer(e)
        goTo(e, "bukit", 2)                // +2
        AutoPlay.passTo(e, 22 * 60 + 30)
        AutoPlay.nextDay(e)
        assertTrue(e.buy("pembatas", 35_000, "Pembatas buku kayu"))   // +1
        while (e.w.day < World.LAST_DAY) AutoPlay.nextDay(e)
        assertFalse(e.w.has("lamaran") || e.w.has("rekomendasi") || e.w.has("dukungan_bima"))
        untilEvening(e)
        play(e, e.travel("bukit")!!)
        assertEquals("janji", e.w.ending)
        assertTrue(Content.epilogue(e.w).isNotEmpty())
    }

    @Test
    fun choiceMapFollowsThePlay() {
        val keys = ChoiceMap.forks.flatMap { f -> f.branches.map { it.key } }
        assertEquals("branch keys unique", keys.size, keys.toSet().size)
        assertTrue(ChoiceMap.forks.all { it.day in 1..World.LAST_DAY })
        val e = Engine(Engine.newWorld())
        assertTrue(ChoiceMap.keysTaken(e.w).isEmpty())
        replyAll(e, 0)
        goTo(e, "bukit", 2)
        val taken = ChoiceMap.keysTaken(e.w)
        assertTrue("visit recorded", "v:bukit_1" in taken)
        val hill = ChoiceMap.forks.first { it.id == "bukit_1#0" }
        assertEquals(2, ChoiceMap.taken(hill, e.w))
        val back = World.fromJson(e.w.toJson())
        assertEquals(taken, ChoiceMap.keysTaken(back))
    }

    @Test
    fun facesFollowTheWords() {
        assertEquals(Mood.SENYUM, Mood.of(Line.Say("Aira", "Akhirnya datang juga.")))
        assertEquals(Mood.SEDIH, Mood.of(Line.Say("", "Aira menutup mulutnya, matanya berkaca-kaca.")))
        assertEquals(Mood.KAGET, Mood.of(Line.Say("Bima", "Serius?? Terus kamu diam aja?")))
        assertEquals(Mood.BIASA, Mood.of(Line.Say("Aira", "Lihat, lampu-lampu kota mulai menyala.")))
        assertEquals(Mood.SEDIH, Mood.of(Line.Say("Aira", "Hehe", Mood.SEDIH)))
        assertTrue(Content.endings.all { it.hint.isNotBlank() })
    }

    @Test
    fun followingAiraIsOnlyPromisedWhenItCanHappen() {
        fun finalOptions(close: Int): List<com.rudi.game.story.Option> {
            val w = Engine.newWorld()
            w.vars["aira"] = close
            w.flags += "lamaran"
            return Content.festivalScene(w).lines.filterIsInstance<com.rudi.game.story.Line.Choose>().last().options
        }
        val near = finalOptions(Content.CLOSE_FOLLOW - 2).first { it.text.contains("menyusul") }
        assertTrue("close but not enough: she answers with a promise", com.rudi.game.story.Effect.Flag("final_janji") in near.effects)
        assertFalse(com.rudi.game.story.Effect.Flag("final_susul") in near.effects)
        val close = finalOptions(Content.CLOSE_FOLLOW).first { it.text.contains("menyusul") }
        assertTrue(com.rudi.game.story.Effect.Flag("final_susul") in close.effects)
    }

    @Test
    fun calendarHelpsThePlayerWait() {
        val e = Engine(Engine.newWorld())
        val ev = e.nextEvent()
        assertNotNull(ev)
        assertEquals("bukit", ev!!.place)
        e.waitFor(ev)
        assertEquals("an evening scene starts on the hour, so the wait ends at 19.00", ev.arrive, e.w.minutes)
        assertNotNull(e.sceneAt("bukit"))
        assertEquals("rumah", e.w.location)
        assertTrue(e.jobsOn(3).any { it.id == "laporan" })
        assertTrue("no office work on Sunday", e.jobsOn(2).isEmpty())
    }

    @Test
    fun recapSaysWhereYouAreAndWhatIsNext() {
        val e = Engine(Engine.newWorld())
        replyAll(e, 0)
        goTo(e, "bukit", 2)
        e.sleep()
        val lines = Recap.lines(e)
        assertTrue(lines[0].startsWith("Hari 2"))
        assertTrue(lines.any { it.startsWith("Pilihan terakhirmu") })
        assertTrue(lines.last().startsWith("Berikutnya"))
    }

    @Test
    fun aWholeWeekReachesEachEnding() {
        val reached = HashSet<String>()
        for (st in AutoPlay.styles) {
            val e = Engine(Engine.newWorld())
            assertEquals("style ${st.id}", st.ending, AutoPlay.run(e, st.id))
            assertEquals(World.LAST_DAY, e.w.day)
            reached += st.ending
        }
        assertEquals(Content.endings.map { it.id }.toSet(), reached)
    }

    @Test
    fun everyMajorForkHasEachBranchPlayed() {
        val found = HashSet<String>()
        for (st in AutoPlay.styles) {
            val e = Engine(Engine.newWorld())
            AutoPlay.run(e, st.id)
            found += ChoiceMap.keysTaken(e.w)
        }
        val forks = listOf("bukit_1#1", "c:dita_d4a", "pasar_2#0", "c:dita_d5b", "bima_call_8#0", "festival#final")
        for (id in forks) {
            val f = ChoiceMap.forks.first { it.id == id }
            for (b in f.branches) assertTrue("$id: ${b.label}", b.key in found)
        }
        // The rainy day and the ticket day each offer two places, and each is visited in some game.
        for (visit in listOf("v:kafe_dita", "v:rumah_bantu", "v:stasiun_4", "v:bima_4", "v:pasar_2", "v:taman_futsal", "v:taman_latihan")) assertTrue(visit, visit in found)
        // The places of the town days are each visited in some game.
        for (visit in listOf("v:gym_3", "v:sekolah_4", "v:bioskop_5", "v:pantai_6", "v:lapangan_10", "v:kafe_pamit")) assertTrue(visit, visit in found)
    }

    @Test
    fun dayEndSummaryShowsWhatTheChoicesDid() {
        val e = Engine(Engine.newWorld())
        AutoPlay.passTo(e, 22 * 60 + 30)
        AutoPlay.nextDay(e); AutoPlay.nextDay(e)   // futsal yes on day 2
        e.sleep()                          // day 4: practice yes, then help Dita: practice cancelled
        AutoPlay.passTo(e, 9 * 60)
        val j = e.jobsToday().first { it.id == "presentasi" }
        while (!e.canWork(j)) { e.advance(60); AutoPlay.answer(e) }
        e.finishJob(j, 100)
        val lines = DaySummary.lines(e)
        assertTrue(lines.toString(), lines.any { "Dita" in it })
        assertTrue(lines.toString(), lines.any { "Bima" in it })
        assertTrue(lines.toString(), lines.any { it.startsWith("Uang hari ini: +Rp") })
        assertTrue(lines.toString(), lines.any { it.startsWith("Kerja: Presentasi bersama Dita, nilai 100") })
        assertTrue(DaySummary.parts(e).map { it.title }.containsAll(listOf("Orang", "Kerja dan uang", "Tubuh")))
        assertTrue(lines.toString(), lines.any { it.contains("Bima kecewa") || it.contains("Dita terbantu") })
        val back = World.fromJson(e.w.toJson())
        assertEquals(e.w.startMoney, back.startMoney)
    }

    @Test
    fun oneQuestionAtATime() {
        val e = Engine(Engine.newWorld())
        val waiting = Content.threads.filter { e.pendingReply(it.id) != null }
        assertEquals(listOf("aira"), waiting.map { it.id })
        e.reply(e.pendingReply("aira")!!, 0)
        e.sleep()                          // day 2: Ibu writes at 07.15 and asks something
        e.pendingReply("aira")?.let { e.reply(it, 0) }   // Aira's note about the missed evening
        e.advance(20)                      // 07.20: Ibu
        e.advance(45)                      // 08.05: Aira's news is due at 08.00, but Ibu waited less than an hour
        assertNotNull(e.pendingReply("ibu"))
        assertFalse("Aira waits until Ibu is answered", "aira_d2a" in e.w.delivered)
        e.reply(e.pendingReply("ibu")!!, 0)
        assertTrue("then Aira writes", "aira_d2a" in e.w.delivered)
        e.reply(e.pendingReply("aira")!!, 0)
        assertFalse("Bima, who is right behind Aira, waits a while", "bima_d2a" in e.w.delivered)
        AutoPlay.passTo(e, 9 * 60 + 30)
        assertTrue("and then he writes", "bima_d2a" in e.w.delivered)
    }

    @Test
    fun sendingAPhotoGetsAnAnswerAboutThePlace() {
        val e = Engine(Engine.newWorld())
        replyAll(e, 0)
        e.travel("bukit")?.let { play(e, it) }
        val ph = e.takePhoto()
        replyAll(e, 0)
        val before = e.w.v("aira")
        assertTrue(e.sendPhoto("aira", ph.id))
        val msgs = e.messages("aira")
        val i = msgs.indexOfFirst { it.snap == ph.id }
        assertTrue(i >= 0 && msgs[i].fromMe)
        assertEquals("Bukit kita!", msgs[i + 1].text)
        assertEquals(before + 1, e.w.v("aira"))
        assertFalse("the same place can't be sent twice", e.sendPhoto("aira", ph.id))
        assertEquals(before + 1, e.w.v("aira"))
        assertTrue(e.sendablePhotos("aira").none { it.location == "bukit" })
        assertEquals(e.w.toJson(), World.fromJson(e.w.toJson()).toJson())
    }

    @Test
    fun rainAddsRainUnderTheMusic() {
        assertTrue(Content.sceneTrack("kafe", Slot.SIANG, rain = true).endsWith(Content.RAIN_LAYER))
        assertFalse(Content.sceneTrack("kafe", Slot.SIANG, rain = false).contains(Content.RAIN_LAYER))
        // The base track exists, so the music app can show what is playing.
        assertTrue(Content.tracks.any { it.id == Content.sceneTrack("taman", Slot.SORE, rain = true).substringBefore('+') })
    }

    @Test
    fun photosOnlyForPlacesTheyCareAbout() {
        val e = Engine(Engine.newWorld())
        replyAll(e, 0)
        e.w.location = "masjid"
        val ph = e.takePhoto()
        assertTrue("Bima has nothing to say about the mosque", e.sendablePhotos("bima").isEmpty())
        assertFalse(e.sendPhoto("bima", ph.id))
        assertTrue("Ibu likes any photo", e.sendablePhotos("ibu").any { it.id == ph.id })
        assertTrue("nothing for the boss", e.sendablePhotos("harun").isEmpty())
    }

    @Test
    fun callsOutsideTheStoryAreNotPickedUp() {
        val e = Engine(Engine.newWorld())
        e.sleep()                                   // day 2, 07.00
        replyAll(e, 0)
        assertNull("nothing waits for a call to Bima now", e.callWaiting("bima"))
        val t0 = e.w.minutes
        val near = e.w.vars.toMap()
        repeat(5) {
            val lines = e.outgoingCall("bima")
            assertTrue((lines.single() as Line.Say).text.contains("tidak mengangkat"))
            assertFalse(e.w.calls.last().answered)
        }
        assertEquals("an unanswered call takes no time", t0, e.w.minutes)
        assertEquals("and changes nothing", near, e.w.vars.toMap())
        // Every contact has a reason that fits the hour, late at night too.
        for (h in listOf(8, 13, 17, 20, 23)) {
            e.w.minutes = h * 60
            for (ct in Content.contacts) assertTrue(Content.busyReason(ct.id, e.w).isNotBlank())
        }
        assertTrue(Content.busyReason("harun", e.w).contains("Pak Harun"))
    }

    @Test
    fun aStoryCallIsMarkedAndGoesThrough() {
        val call = Content.calls.firstOrNull { !it.incoming } ?: return
        val e = Engine(Engine.newWorld())
        while (e.w.day < call.cond.dayFrom) { replyAll(e, 0); e.sleep() }
        call.cond.all.forEach { e.w.flags += it }
        e.w.minutes = maxOf(call.cond.from, call.cond.slots.firstOrNull()?.start ?: 0) + 5
        assertNotNull(e.callWaiting(call.contact))
        assertTrue(call.contact in e.callsWaiting())
        assertTrue(e.badge("phone") >= 1)
        e.outgoingCall(call.contact)
        assertTrue(e.w.calls.last().answered)
        assertNull("only once", e.callWaiting(call.contact))
    }

    @Test
    fun everyScreenReadsTheSameSky() {
        val e = Engine(Engine.newWorld())
        val sky = e.sky
        assertEquals(e.tempNow, sky.temp)
        assertEquals(e.w.slot, sky.slot)
        assertEquals(e.weather, sky.weather)
        val rainy = Sky.at(Days.RAIN, 13 * 60)
        assertTrue(rainy.rain)
        assertFalse(Sky.at(Days.RAIN, 13 * 60).night)
        assertTrue(Sky.at(1, 21 * 60).night)
        assertTrue("a cool morning, a warm noon", rainy.tempAt(Slot.PAGI) < rainy.tempAt(Slot.SIANG))
    }
}
