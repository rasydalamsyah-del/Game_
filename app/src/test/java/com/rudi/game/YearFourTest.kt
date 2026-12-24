package com.rudi.game

import com.rudi.game.story.AutoPlay
import com.rudi.game.story.Campus
import com.rudi.game.story.Content
import com.rudi.game.story.Engine
import com.rudi.game.story.HomeLife
import com.rudi.game.story.Life
import com.rudi.game.story.Line
import com.rudi.game.story.Mimpi
import com.rudi.game.story.Scene
import com.rudi.game.story.Skripsi
import com.rudi.game.story.StoryEnd
import com.rudi.game.story.Tanggal
import com.rudi.game.story.World
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Year four (ChatTahun4, Skripsi): the thesis, the defence and graduation; and the lunar calendar. */
class YearFourTest {

    private fun afterBab1(): Engine {
        val e = Engine(World())
        e.w.flags += Life.DONE
        e.w.day = World.LAST_DAY + 1
        e.w.minutes = 8 * 60
        return e
    }

    private fun liveTo(e: Engine, day: Int) { while (e.w.day < day) { AutoPlay.passTo(e, 21 * 60); e.sleep() } }

    /** Live on without answering any chat. */
    private fun liveSilent(e: Engine, day: Int) { while (e.w.day < day) { var g = 0; while (e.w.minutes < 21 * 60 && g++ < 40) e.advance(30); e.sleep() } }

    private fun play(e: Engine, s: Scene) {
        fun run(lines: List<Line>) {
            for (l in lines) when (l) {
                is Line.Choose -> { val o = l.options.first(); e.apply(o.effects); run(o.then) }
                is Line.Do -> e.apply(l.effects)
                is Line.Say -> Unit
            }
        }
        run(s.lines)
        e.finishScene(s)
    }

    private fun goTo(e: Engine, day: Int, minutes: Int, from: String, to: String): Scene? {
        e.w.day = day; e.w.minutes = minutes; e.w.location = from
        e.refresh()
        return e.travel(to)
    }

    @Test
    fun fourYearsOfLecturesThenNone() {
        assertEquals(8, Campus.SEMESTERS)
        assertNotNull("semester tujuh punya kuliah", (843..847).firstNotNullOfOrNull { Campus.courseOn(it) })
        assertNotNull("semester delapan punya kuliah", (983..987).firstNotNullOfOrNull { Campus.courseOn(it) })
        assertTrue(Campus.lecturesOver(1100))
        assertNull((1121..1135).firstNotNullOfOrNull { Campus.courseOn(it) })
        assertEquals("Bimbingan Skripsi", Campus.course("sos", 990).name)
    }

    @Test
    fun theMoonIsFullOnTheFestivalAndThinWhenRamadanBegins() {
        assertTrue(Life.moon(World.LAST_DAY) > 0.99f)
        for (r in Tanggal.ramadans.take(3)) {
            assertTrue("Ramadan mulai hari ${r.start} dengan bulan sabit tipis", Life.moon(r.start) < 0.25f)
            assertTrue("Idul Fitri hari ${r.lebaran} dengan bulan sabit tipis", Life.moon(r.lebaran) < 0.25f)
            assertTrue(Life.moon(r.start + 14) > 0.9f)
            assertTrue(Tanggal.calendarIndex(r.lebaran) - Tanggal.calendarIndex(r.start) in 29..30)
        }
        // Each year Ramadan comes about eleven dates earlier in the calendar.
        val (a, b, c) = Tanggal.ramadans
        assertEquals(4, Tanggal.of(a.start).second)
        for ((x, y) in Tanggal.ramadans.zipWithNext().take(5)) {
            val gap = Tanggal.calendarIndex(y.start) - Tanggal.calendarIndex(x.start)
            assertTrue("Ramadan maju $gap tanggal", gap in 352..356)
        }
        assertTrue(c.start in 561..840)
        assertTrue(Tanggal.holidayOn(a.lebaran)?.noClass == true)
    }

    @Test
    fun noDayNumbersAnywhereThePlayerReads() {
        val texts = Content.calendar.map { it.title } + Content.news.flatMap { listOf(it.title, it.body) } +
            Content.beats.flatMap { b -> b.msgs.map { it.text } } +
            com.rudi.game.story.Profiles.all.values.flatMap { p -> listOf(p.about) + p.facts.map { it.text } }
        val bad = texts.filter { Regex("[Hh]ari ke-\\d").containsMatchIn(it) }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun theThesisWrittenDefendedAndCelebrated() {
        val e = afterBab1()
        liveTo(e, 845)
        e.w.flags += "skripsi_pesisir"
        // The seminar on its day.
        val seminar = goTo(e, Skripsi.SEMINAR, 8 * 60 + 30, "rumah", "kantor")
        assertNotNull(seminar); play(e, seminar!!)
        assertTrue(e.w.has("proposal_diterima"))
        // Fieldwork in the break, a week in the village.
        val field = goTo(e, 956, 6 * 60, "rumah", "stasiun")
        assertEquals("penelitian_pesisir", field?.id); play(e, field!!)
        assertTrue(e.w.has("penelitian_lapangan"))
        // Eight afternoons of writing.
        val write = HomeLife.all.first { it.id == "skripsi" }
        var day = 984
        while (e.w.v(Skripsi.SESI) < Skripsi.DRAFT && day < 1080) {
            e.w.day = day++; e.w.minutes = 14 * 60; e.w.location = "kantor"
            com.rudi.game.story.Needs.ALL.forEach { com.rudi.game.story.Needs.set(e.w, it, 80) }
            if (HomeLife.offered(e.w, write)) HomeLife.blocked(e, write)?.let { println("blocked $day: $it") } ?: HomeLife.doIt(e, write)
        }
        assertTrue(day < 1040)
        e.w.day = 1040; e.w.minutes = 16 * 60; e.refresh()
        assertTrue(e.w.has("jadwal_sidang_1"))
        val sidang = goTo(e, Skripsi.SIDANG_1, 8 * 60 + 30, "rumah", "kantor")
        assertNotNull(sidang); play(e, sidang!!)
        e.refresh()
        assertTrue(e.w.has("lulus"))
        assertTrue(e.w.has("lulus_pujian") || e.w.has("lulus_sidang") || e.w.has("lulus_revisi"))
        val wisuda = goTo(e, Skripsi.WISUDA, 6 * 60 + 30, "rumah", "kantor")
        assertEquals("wisuda", wisuda?.id); play(e, wisuda!!)
        assertTrue(e.w.has("wisuda_selesai"))
        liveTo(e, 1121)
        assertTrue(e.w.has(Life.WRITTEN_END_FLAG))
        assertTrue(StoryEnd.due(e.w))
        assertTrue(StoryEnd.text(e.w).contains("sarjana"))
        assertTrue(Mimpi.dreamed(e.w).any { it.id == "wisuda" })
        assertTrue(Life.chapter(1121).title.startsWith("Bersambung"))
    }

    @Test
    fun anUnansweredTopicDoesNotStopTheYear() {
        val e = afterBab1()
        liveTo(e, 844)
        liveSilent(e, 849)
        // Nobody answered Pak Seno: he notes a topic himself, and his later messages still come.
        assertTrue(e.w.has("skripsi_kota"))
        assertTrue(e.w.has("judul_dari_seno"))
        liveSilent(e, 877)
        assertTrue("jadwal seminar tetap datang", "seno_t4b" in e.w.delivered)
        liveSilent(e, 958)
        val field = run { e.w.day = 958; e.w.minutes = 19 * 60; e.w.location = "rumah"; e.refresh(); e.travel("pasar") }
        assertEquals("penelitian_kota", field?.id)
    }

    @Test
    fun aDelayedGraduationIsNotCalledAGown() {
        val beat = Content.beats.first { it.id == "gkelas_t4c_b" }
        assertTrue(beat.replies.none { it.text.contains("toga") && !it.text.contains("Tanpa toga") })
        val scene = Content.moreScenes.first { it.id == "bukit_empat_tahun_b" }
        assertTrue(scene.lines.filterIsInstance<Line.Say>().none { it.text.startsWith("Tujuh toga") })
    }

    @Test
    fun noDefenceMeansGraduationWaits() {
        val e = afterBab1()
        liveTo(e, 1121)
        assertTrue(e.w.has("proposal_terlambat"))
        assertTrue(e.w.has("wisuda_tertunda"))
        assertFalse(e.w.has("lulus"))
        assertTrue(e.w.has(Life.WRITTEN_END_FLAG))
        assertTrue(StoryEnd.text(e.w).contains("sidang ulang"))
    }

    private fun writeDraft(e: Engine, from: Int): Int {
        val write = HomeLife.all.first { it.id == "skripsi" }
        var day = from
        while (e.w.v(Skripsi.SESI) < Skripsi.DRAFT && day < from + 60) {
            e.w.day = day++; e.w.minutes = 14 * 60; e.w.location = "kantor"
            com.rudi.game.story.Needs.ALL.forEach { com.rudi.game.story.Needs.set(e.w, it, 80) }
            if (HomeLife.offered(e.w, write) && HomeLife.blocked(e, write) == null) HomeLife.doIt(e, write)
        }
        return day
    }

    @Test
    fun aLateThesisGetsASecondChanceAndALaterGraduation() {
        val e = afterBab1()
        liveTo(e, 1090)
        assertTrue(e.w.has("wisuda_tertunda"))
        // The library stays open; a whole draft opens the second-chance defence on Wednesdays.
        val day = writeDraft(e, Skripsi.WISUDA + 1)
        e.w.day = day; e.refresh()
        assertTrue(e.w.has("jadwal_sidang_ulang"))
        assertTrue(Campus.afterLectures(e.w).contains("sidang ulang"))
        val wed = (day..day + 7).first { Campus.dayName(it) == "Rabu" }
        val s = goTo(e, wed, 8 * 60 + 30, "rumah", "kantor")
        assertEquals("sidang_ulang", s?.id); play(e, s!!)
        e.refresh()
        assertTrue(e.w.has("lulus"))
        val c = Skripsi.ceremony(e.w)!!
        assertEquals(Skripsi.WISUDA_DAYS[1], c)
        // The yudisium reads the grade, then the next graduation day.
        val y = goTo(e, c - Skripsi.YUDISIUM_BEFORE, 8 * 60 + 30, "rumah", "kantor")
        assertTrue(y?.id?.startsWith("yudisium_") == true); play(e, y!!)
        assertFalse("tidak pujian kalau terlambat", e.w.has("predikat_pujian"))
        val g = goTo(e, c, 6 * 60 + 30, "rumah", "kantor")
        assertEquals("wisuda_$c", g?.id); play(e, g!!)
        assertTrue(e.w.has("wisuda_selesai"))
    }

    @Test
    fun aMissedGraduationIsAskedAboutAndCanBeMadeUp() {
        val e = afterBab1()
        liveTo(e, 1100)
        e.w.flags += setOf("sidang_selesai")
        e.w.day = 1101; e.refresh()
        assertTrue(e.w.has("lulus"))
        liveTo(e, 1106)
        assertTrue("gkel_wisuda_lewat_1105" in e.w.delivered)
        assertTrue(e.w.has("wisuda_terlewat"))
        assertEquals(Skripsi.WISUDA_DAYS[1], Skripsi.ceremony(e.w))
        liveTo(e, 1121)
        assertTrue(StoryEnd.text(e.w).contains("belum naik panggung"))
        assertFalse(StoryEnd.text(e.w).contains("Kamu sarjana.\n"))
    }

    @Test
    fun theTownKeepsItsHolidaysAfterTheStory() {
        val later = Content.beats.filter { it.cond.dayFrom > Life.WRITTEN_DAYS }.map { it.id }
        for (kind in listOf("ramadan_", "lebaran_", "tujuh_belas_", "tahun_baru_", "ultah_ibu_", "ultah_aira_"))
            assertTrue("$kind sesudah hari ${Life.WRITTEN_DAYS}", later.any { it.startsWith(kind) })
        assertTrue(Tanggal.ramadans.any { it.lebaran > 1500 && Tanggal.holidayOn(it.lebaran) != null })
    }

    @Test
    fun movingAwayChangesWhereYouLive() {
        val e = afterBab1()
        e.w.flags += setOf("kos_melati", "kos_pernah", "lulus", "ikut_ke_pelabuhan")
        val kafe = Content.place("kafe")
        val before = e.fromKos(kafe)
        val s = goTo(e, 1116, 7 * 60, "rumah", "stasiun")
        assertEquals("pindah_pelabuhan", s?.id); play(e, s!!)
        assertEquals("pelabuhan", com.rudi.game.story.Kos.current(e.w)?.id)
        assertEquals(before + 120, e.fromKos(kafe))
        assertTrue(com.rudi.game.story.Kos.forRent.none { it.away })
    }

    @Test
    fun graduatesWorkAndPayTheirOwnWay() {
        val e = afterBab1()
        e.w.flags += setOf("magang_tu", "terima_kerja_tu", "lulus", "staf_tu", "kiriman_ibu_selesai", "kos_melati", "kos_pernah")
        val monday = (1110..1116).first { Campus.dayName(it) == "Senin" }
        val jobs = e.jobsOn(monday).map { it.id }
        assertTrue("staf_tu" in jobs)
        assertFalse("magang_tu" in jobs)
        assertEquals("Fotokopi CV dan ijazah", com.rudi.game.story.Lowongan.papers(e.w))
        assertTrue(com.rudi.game.story.Lowongan.visible(e.w.also { it.day = 1120 }).any { it.job == "asisten_peneliti" })
        e.w.vars["kiriman_berikut"] = e.w.day
        com.rudi.game.story.Kos.morning(e)
        assertNull(com.rudi.game.story.Kos.nextTransfer(e.w))
    }

    @Test
    fun fourStoryYearsAreFourCalendarYears() {
        // Day 1 is 23 August; day 281, a story year on, is 23 August again, and so is day 1121.
        for (d in listOf(1, 281, 561, 841, 1121)) assertEquals("23 Agustus", Tanggal.text(d))
        // Term days run date by date; a break day covers more than one date.
        assertEquals(1, Tanggal.datesOf(50).size)
        assertTrue(Tanggal.datesOf(120).size >= 2)
        assertTrue(Tanggal.datesOf(260).size >= 3)
        // Holidays fall where the calendar has them: Christmas and 17 August in the breaks.
        assertTrue(Campus.onBreak(Tanggal.dayOf(25, 12, 0)))
        assertTrue(Campus.onBreak(Tanggal.dayOf(17, 8, 3)))
        // No final exam on a holiday, in any of the eight semesters.
        val exams = (0 until Campus.SEMESTERS).flatMap { s -> (Campus.UAS_WEEK..Campus.UAS_WEEK + 4).map { s * Campus.SEMESTER + it } }
        assertTrue(exams.none { Tanggal.holidayOn(it)?.noClass == true && Tanggal.holidayOn(it)?.id != "lebaran" })
        // The seasons follow the months: the west wind in January, the dry season in July.
        assertEquals(com.rudi.game.story.Content.Season.ANGIN_BARAT, Content.seasonOn(Tanggal.dayOf(10, 1, 1)))
        assertEquals(com.rudi.game.story.Content.Season.KEMARAU, Content.seasonOn(Tanggal.dayOf(10, 7, 1)))
        // Graduation is in July of the fourth year.
        assertEquals(7, Tanggal.of(Skripsi.WISUDA).second)
    }

    @Test
    fun breakDaysShowTheirHolidayAndKeepTheEveApart() {
        for (y in 0..3) {
            // 17 August and the birthdays are written on the day that covers them.
            val merdeka = Tanggal.dayOf(17, 8, y)
            assertEquals("17 Agustus", Tanggal.text(merdeka))
            // New Year's Eve and New Year are two days.
            assertTrue(Tanggal.dayOf(31, 12, y) != Tanggal.dayOf(1, 1, y))
        }
        assertEquals("14 Agustus", Tanggal.text(Tanggal.dayOf(14, 8, 0)))   // Aira's birthday
        assertTrue(Tanggal.span(260).contains("–"))
    }

    @Test
    fun rentComesMonthlyByTheCalendar() {
        for (start in listOf(50, 120, 255, 600)) {
            val next = Tanggal.plusDates(start, 30)
            val gap = Tanggal.calendarIndex(next) - Tanggal.calendarIndex(start)
            assertTrue("sewa dari hari $start: $gap tanggal", gap in 28..33)
        }
    }

    @Test
    fun theStageIsNamedWhereTheDayIs() {
        assertEquals("Semester 4", Tanggal.stage(450))
        assertTrue(Tanggal.label(450).startsWith("Semester 4 · "))
        assertEquals("Libur semester 1", Tanggal.stage(120))
        assertEquals("Setelah kuliah", Tanggal.stage(1125))
    }

    @Test
    fun ramadanHasItsOwnEvenings() {
        val e = afterBab1()
        val r = Tanggal.ramadans[0]
        e.w.day = r.start + 2; e.w.minutes = 16 * 60; e.refresh()
        assertTrue(e.w.has(com.rudi.game.story.Engine.RAMADAN))
        val takjil = HomeLife.all.first { it.id == "takjil" }
        assertTrue(HomeLife.offered(e.w, takjil))
        assertTrue(Content.beats.any { it.id == "bukber_ajak_${r.start}" })
        e.w.day = r.lebaran + 10; e.refresh()
        assertFalse(e.w.has(com.rudi.game.story.Engine.RAMADAN))
        assertFalse(HomeLife.offered(e.w, takjil))
    }

    @Test
    fun theSahurAlarmWakesYouBeforeDawn() {
        val e = afterBab1()
        val r = Tanggal.ramadans[0]
        e.w.day = r.start - 1; e.w.minutes = 21 * 60; e.w.location = "rumah"; e.refresh()
        val on = HomeLife.all.first { it.id == "alarm_sahur_on" }
        assertNotNull(HomeLife.doIt(e, on))
        e.sleep()
        assertEquals(3 * 60 + 30, e.w.minutes)
        e.refresh()
        assertNotNull(HomeLife.doIt(e, HomeLife.all.first { it.id == "sahur" }))
        assertNotNull(HomeLife.doIt(e, HomeLife.all.first { it.id == "tidur_lagi" }))
    }

    @Test
    fun theCalendarHasIduladhaAndTheNationalHolidays() {
        for (r in Tanggal.ramadans.take(4)) assertEquals("iduladha", Tanggal.holidayOn(r.adha)?.id)
        val ids = Tanggal.holidays.map { it.id }.toSet()
        for (id in listOf("buruh", "pancasila", "imlek", "nyepi", "waisak", "jumat_agung", "kenaikan", "tahun_baru_islam", "maulid", "isra_mikraj"))
            assertTrue(id, id in ids)
        assertEquals("1 Mei", Tanggal.text(Tanggal.dayOf(1, 5, 0)))
        assertTrue(Content.beats.any { it.id.startsWith("iduladha_") })
    }

    @Test
    fun graduatesAreCalledGraduates() {
        val e = afterBab1()
        e.w.day = 1110; e.w.flags += "lulus"
        assertEquals("Lulus", Tanggal.stage(e.w))
        e.w.flags -= "lulus"; e.w.day = 1130
        assertEquals("Menyelesaikan skripsi", Tanggal.stage(e.w))
    }

    @Test
    fun foodKeepsByTheCalendarAndJobsPayThr() {
        val e = afterBab1()
        // Milk bought on a break day keeps three dates, not three break days.
        val buy = 120
        e.w.day = buy
        val good = com.rudi.game.story.Basi.goodUntil(e.w.also { it.vars["segar_susu"] = buy }, "susu")
        if (good != null) assertTrue(Tanggal.calendarIndex(good) - Tanggal.calendarIndex(buy) <= 3)
        // A job held before Lebaran pays THR.
        val r = Tanggal.ramadans[0]
        e.w.unlocked += "job:barista"
        e.w.day = r.lebaran - 4; e.w.minutes = 21 * 60
        val before = e.w.money
        e.sleep()
        assertTrue(e.w.money > before)
        assertTrue(e.w.txns.any { it.label.startsWith("THR") })
    }

    @Test
    fun theSaveStaysSmallAfterFourYears() {
        val e = afterBab1()
        liveTo(e, 1121)
        val size = e.w.toJson().length
        assertTrue("simpanan $size karakter", size < 300_000)
        assertTrue(e.w.txns.any { it.label.startsWith(World.SUMMARY) })
    }
}
