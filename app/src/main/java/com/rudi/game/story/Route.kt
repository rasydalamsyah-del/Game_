package com.rudi.game.story

/**
 * "Rute": where the story routes are heading. The main line with Aira runs day
 * by day toward the full-moon festival; side routes (Bima, Dita, the job in Kota
 * Pelabuhan) are chains of steps. Each step reads its state from the world:
 * done, next (what to do now, where and when), still to come, missed, or hidden
 * ("???") until the story reveals it. Built from flags, doneEvents, chat choices
 * and unlocks, so it changes as soon as the player does something.
 */
object Route {

    enum class State { DONE, NEXT, LATER, MISSED, HIDDEN }

    /**
     * One step. [open] is where tapping it goes: "map:<place>", "chat:<contact>",
     * "work", "mail", "phone", "calendar". [skip] leaves the step out entirely
     * (another branch was taken); [missed] marks it as gone even before [dayTo].
     */
    class Step(
        val id: String,
        val title: String,
        val open: String,
        val dayFrom: Int,
        val dayTo: Int = dayFrom,
        val slot: Slot? = null,
        val done: (World) -> Boolean,
        val reveal: (World) -> Boolean = { true },
        val missed: (World) -> Boolean = { false },
        val skip: (World) -> Boolean = { false },
    )

    /** A route: [who] is the contact it follows, [leans] the endings it leads toward. */
    class Path(val id: String, val name: String, val theme: String, val who: String, val leans: List<String>, val steps: List<Step>)

    /** A step as the app shows it. Hidden steps have "???" as title and no place. */
    class Shown(val step: Step, val state: State, val title: String, val where: String)

    private const val LAST = World.LAST_DAY

    private fun picked(w: World, beat: String) = beat in w.choices
    private fun chose(w: World, beat: String, i: Int) = w.choices[beat] == i

    val paths: List<Path> = listOf(
        Path("aira", "Aira", "Menuju malam purnama", "aira", listOf("susul", "janji", "pisah", "terlambat"), listOf(
            Step("a_bukit", "Datang ke Bukit Senja, Aira menunggu", "map:bukit", 1, slot = Slot.SORE,
                done = { "bukit_1" in it.doneEvents }),
            Step("a_janji", "Berjanji datang ke festival bersama", "chat:aira", 2, slot = Slot.SIANG,
                done = { it.has("janji_festival") }, reveal = { it.day >= 2 },
                missed = { picked(it, "aira_d2a") && !it.has("janji_festival") }),
            Step("a_pasar", "Pasar Malam bersama Aira", "map:pasar", 2, slot = Slot.MALAM,
                done = { "pasar_2" in it.doneEvents }, reveal = { it.has("janji_pasar") },
                missed = { picked(it, "aira_d2b") && !it.has("janji_pasar") }),
            Step("a_sekolah", "Mengunjungi SD kalian dulu", "map:sekolah", Days.SCHOOL, slot = Slot.SIANG,
                done = { "sekolah_4" in it.doneEvents }, reveal = { it.has("janji_sekolah") },
                missed = { picked(it, "aira_d3c") && !it.has("janji_sekolah") }),
            Step("a_pantai", "Sore di Pantai Senja", "map:pantai", Days.BEACH, slot = Slot.SORE,
                done = { "pantai_6" in it.doneEvents }, reveal = { it.has("janji_pantai") },
                missed = { picked(it, "aira_d5a") && !it.has("janji_pantai") }),
            Step("a_kardus", "Bantu Aira berkemas di rumah", "map:rumah", Days.RAIN, slot = Slot.SIANG,
                done = { "rumah_bantu" in it.doneEvents }, reveal = { it.has("bantu_aira") },
                missed = { "kafe_dita" in it.doneEvents || (picked(it, "aira_d7a") && !it.has("bantu_aira")) }),
            Step("a_pamit", "Pamitan Aira di Kafe Lentera", "map:kafe", Days.FAREWELL, slot = Slot.MALAM,
                done = { "kafe_pamit" in it.doneEvents }, reveal = { it.has("undangan_pamit") }),
            Step("a_stasiun", "Temani Aira membeli tiket", "map:stasiun", Days.TICKET, slot = Slot.SORE,
                done = { "stasiun_4" in it.doneEvents }, reveal = { it.has("temani") },
                missed = { "bima_4" in it.doneEvents || ((picked(it, "aira_d11a") || picked(it, "aira_d12a")) && !it.has("temani")) }),
            Step("a_sarapan", "Sarapan terakhir bersama Aira", "map:warung", Days.EVE, slot = Slot.PAGI,
                done = { "warung_sarapan" in it.doneEvents }, reveal = { it.has("janji_sarapan") },
                missed = { picked(it, "aira_sarapan") && !it.has("janji_sarapan") }),
            Step("a_telepon", "Angkat telepon Aira malam itu", "phone", Days.EVE, slot = Slot.MALAM,
                done = { "aira_call_4" in it.doneEvents && it.calls.any { c -> c.contact == "aira" && c.answered && c.day == Days.EVE } },
                reveal = { it.day >= Days.EVE }, missed = { "aira_call_4" in it.doneEvents }),
            Step("a_festival", "Festival Lentera di Bukit Senja", "map:bukit", LAST, slot = Slot.MALAM,
                done = { "festival" in it.doneEvents }),
        )),
        Path("bima", "Bima", "Persahabatan", "bima", listOf("susul"), listOf(
            Step("b_ajak", "Jawab ajakan futsal Bima", "chat:bima", 2, slot = Slot.PAGI,
                done = { picked(it, "bima_d2c") }, reveal = { it.has("kenal_bima") }),
            Step("b_futsal", "Futsal di Taman Kota", "map:taman", 2, slot = Slot.SORE,
                done = { it.has("futsal_main") }, reveal = { it.has("futsal_ya") },
                missed = { it.has("batal_futsal") || it.has("futsal_tidak") }),
            Step("b_cerita", "Ceritakan isi hatimu pada Bima", "chat:bima", 2,
                done = { it.has("cerita_bima") }, reveal = { it.has("futsal_main") },
                missed = { picked(it, "bima_d2b") && !it.has("cerita_bima") }),
            Step("b_gym", "Ke Gym Raga bersama Bima", "map:gym", Days.GYM, slot = Slot.SORE,
                done = { "gym_3" in it.doneEvents }, reveal = { it.has("ajak_gym") },
                missed = { picked(it, "bima_d3a") && !it.has("ajak_gym") }),
            Step("b_latihan4", "Latihan futsal bersama Bima", "map:taman", Days.FORK, slot = Slot.SORE,
                done = { "taman_latihan" in it.doneEvents }, reveal = { it.has("latihan_ya") },
                missed = { it.has("batal_futsal") }),
            Step("b_hibur", "Telepon dan hibur Bima setelah kabar buruk", "phone", Days.AFTER_RAIN, slot = Slot.MALAM,
                done = { it.has("hibur_bima") }, reveal = { it.has("bima_minta_telepon") },
                missed = { "bima_call_8" in it.doneEvents && !it.has("hibur_bima") }),
            Step("b_seleksi", "Temani Bima latihan seleksi", "map:lapangan", Days.TRIAL, slot = Slot.SORE,
                done = { "lapangan_10" in it.doneEvents }, reveal = { it.has("hibur_bima") }),
            Step("b_latihan", "Latihan sore bersama Bima", "map:taman", Days.TICKET, slot = Slot.SORE,
                done = { "bima_4" in it.doneEvents }, reveal = { it.v("bima") >= 2 && it.day >= Days.AFTER_RAIN },
                missed = { "stasiun_4" in it.doneEvents }),
            Step("b_tawaran", "Terima tawaran Bima", "chat:bima", Days.TICKET,
                done = { it.has("dukungan_bima") }, reveal = { "bima_4" in it.doneEvents },
                missed = { "bima_4" in it.doneEvents && !it.has("dukungan_bima") }),
        )),
        Path("dita", "Dita", "Kampus dan TU", "dita", listOf("susul"), listOf(
            Step("d_kenal", "Berkenalan dengan kakak tingkat di hari pertama kuliah", "chat:dita", 3, slot = Slot.PAGI,
                done = { "contact:dita" in it.unlocked }, reveal = { it.day >= 3 || "contact:dita" in it.unlocked }),
            Step("d_laporan", "Laporan mingguan untuk Pak Harun", "work", 3, Days.CINEMA, Slot.PAGI,
                done = { it.has("laporan") }),
            Step("d_bantu", "Bantu Dita menyusun data", "chat:dita", Days.FORK, slot = Slot.PAGI,
                done = { it.has("bantu_dita") }, reveal = { "contact:dita" in it.unlocked && it.day >= Days.FORK },
                missed = { (picked(it, "dita_d4a") || picked(it, "dita_d4b")) && !it.has("bantu_dita") }),
            Step("d_presentasi", "Presentasi bersama Dita", "work", Days.FORK, Days.FORK, Slot.SORE,
                done = { it.has("presentasi") }, reveal = { it.has("bantu_dita") }),
            Step("d_bioskop", "Nonton bersama Dita", "map:bioskop", Days.CINEMA, slot = Slot.MALAM,
                done = { "bioskop_5" in it.doneEvents }, reveal = { it.has("nonton_dita") },
                missed = { picked(it, "dita_d4c") && !it.has("nonton_dita") }),
            Step("d_telepon", "Angkat telepon Pak Harun", "phone", Days.LIST, slot = Slot.SORE,
                done = { it.has("minat_cabang") }, reveal = { it.has("presentasi") && it.has("laporan") },
                missed = { "harun_call_9" in it.doneEvents && !it.has("minat_cabang") }),
            Step("d_rekomendasi", "Balas surel Pak Harun", "mail", Days.TRIAL, LAST,
                done = { it.has("rekomendasi") }, reveal = { it.has("presentasi") && it.has("laporan") }),
            Step("d_lentera", "Bikin lentera bersama Dita", "map:taman", Days.TICKET, slot = Slot.SIANG,
                done = { "taman_lentera" in it.doneEvents }, reveal = { it.has("janji_lentera") },
                missed = { picked(it, "dita_12") && !it.has("janji_lentera") }),
        )),
        Path("lamaran", "Pendaftaran", "Jalan ke Kota Pelabuhan", "dita", listOf("susul"), listOf(
            Step("l_info_awal", "Baca info pertukaran dari Dita", "mail", 3, LAST,
                done = { "m_lowongan_awal" in it.readMail || it.has("lamaran") }, reveal = { it.has("tekad") },
                skip = { "bukit_1" in it.doneEvents && !it.has("tekad") }),
            Step("l_kafe", "Dengar kabar penting dari Dita", "map:kafe", Days.RAIN, slot = Slot.SIANG,
                done = { "kafe_dita" in it.doneEvents }, reveal = { "dita_d7a" in it.delivered },
                missed = { "rumah_bantu" in it.doneEvents }, skip = { it.has("tekad") }),
            Step("l_kirim", "Kirim pendaftaran pertukaran lewat Surel", "mail", 3, LAST,
                done = { it.has("lamaran") }, reveal = { it.has("tekad") || "kafe_dita" in it.doneEvents }),
        )),
    )

    fun path(id: String): Path? = paths.firstOrNull { it.id == id }

    /** Where and when, e.g. "Taman Kota, hari 4 sore" or "Chat Dita, hari 2". */
    fun where(s: Step): String {
        val target = s.open.substringAfter(":", "")
        val place = when (s.open.substringBefore(":")) {
            "map" -> Content.places.firstOrNull { it.id == target }?.name ?: target
            "chat" -> "Chat " + (Content.contact(target)?.name ?: target)
            "work" -> "Kerja"
            "mail" -> "Surel"
            "phone" -> "Telepon"
            "calendar" -> "Kalender"
            else -> s.open
        }
        val days = if (s.dayTo == s.dayFrom) "hari ${s.dayFrom}" else "hari ${s.dayFrom}–${s.dayTo}"
        return "$place, $days" + (s.slot?.let { " " + it.label.lowercase() } ?: "")
    }

    fun state(w: World, s: Step): State = when {
        s.done(w) -> State.DONE
        !s.reveal(w) -> if (w.ending != null || w.day > s.dayTo) State.MISSED else State.HIDDEN
        s.missed(w) || w.day > s.dayTo || w.ending != null -> State.MISSED
        else -> State.LATER
    }

    /** The steps of [p] as they stand: the first open one is what to do next. */
    fun shown(w: World, p: Path): List<Shown> {
        var nextGiven = false
        return p.steps.filter { !it.skip(w) }.map { s ->
            var st = state(w, s)
            if (st == State.LATER && !nextGiven) { st = State.NEXT; nextGiven = true }
            val hidden = st == State.HIDDEN || (st == State.MISSED && !s.reveal(w))
            Shown(s, st, if (hidden) "???" else s.title, if (hidden) "" else where(s))
        }
    }

    /** Steps done and steps in all (skipped branches left out). */
    fun progress(w: World, p: Path): Pair<Int, Int> {
        val steps = p.steps.filter { !it.skip(w) }
        return steps.count { it.done(w) } to steps.size
    }

    /** Whether [s] can be taken today: its first day has come. */
    fun ready(w: World, s: Step): Boolean = w.day >= s.dayFrom

    /** Whether the hour of [s] has come today (a step for the evening waits until 19.00); true when it has no hour. */
    fun hourCome(w: World, s: Step): Boolean = s.slot == null || w.day > s.dayFrom || w.minutes >= s.slot.start

    /** On its last day, the hour of [s] has gone by (its part of the day is over). */
    fun hourGone(w: World, s: Step): Boolean {
        val slot = s.slot ?: return false
        val end = Slot.values().getOrNull(slot.ordinal + 1)?.start ?: (24 * 60)
        return w.day == s.dayTo && w.minutes >= end
    }

    /** Today is the last day an open step can still be taken. */
    fun lastChance(w: World, s: Shown): Boolean =
        (s.state == State.NEXT || s.state == State.LATER) && w.day == s.step.dayTo && ready(w, s.step)

    /** A step open for one day only: its "last day" is every day it has, so it is said more gently. */
    fun oneDay(s: Step): Boolean = s.dayFrom == s.dayTo

    /**
     * What an ending found before needs, each with whether it holds now, so a second run has a goal
     * (only shown for endings already seen).
     */
    fun endingNeeds(w: World, id: String): List<Pair<String, Boolean>> = when (id) {
        "susul" -> listOf(
            "Sangat dekat dengan Aira" to (Content.closeness(w) >= Content.CLOSE_FOLLOW),
            "Punya jalan ke Kota Pelabuhan: pendaftaran pertukaran, rekomendasi Pak Harun, atau tawaran Bima" to Content.canFollow(w),
            "Tidak berpacaran dengan orang lain" to Romance.festivalFollowOk(w),
            "Datang ke festival dan memilih menyusul" to w.has("final_susul"))
        "janji" -> listOf(
            "Dekat dengan Aira" to (Content.closeness(w) >= Content.CLOSE_PROMISE),
            "Datang ke festival dan berjanji bertemu lagi" to w.has("final_janji"))
        "pisah" -> listOf("Datang ke festival tanpa banyak mendekat pada Aira" to (w.has("final_pisah") || w.has("final_tahan")))
        "terlambat" -> listOf("Tidak datang ke festival" to (w.ending == "terlambat"))
        else -> emptyList()
    }

    /**
     * What can be done now on each route, main line first: the first open step whose day has
     * come. A step that only opens on a later day is left out, so nothing is offered too early.
     */
    fun nextSteps(w: World): List<Pair<Path, Shown>> = paths.filter { visible(w, it) }.mapNotNull { p ->
        shown(w, p).firstOrNull { (it.state == State.NEXT || it.state == State.LATER) && ready(w, it.step) }?.let { p to it }
    }

    /** The first later day on which some route's next step opens, or null. */
    fun nextOpenDay(w: World): Int? = paths.filter { visible(w, it) }.flatMap { shown(w, it) }
        .filter { (it.state == State.NEXT || it.state == State.LATER) && !ready(w, it.step) }
        .minOfOrNull { it.step.dayFrom }

    /** Open steps whose days include [day], for the Kalender. */
    fun openOn(w: World, day: Int): List<Pair<Path, Shown>> = paths.filter { visible(w, it) }.flatMap { p ->
        shown(w, p).filter { (it.state == State.NEXT || it.state == State.LATER) && day in it.step.dayFrom..it.step.dayTo }.map { p to it }
    }

    /** Whether a route can be followed yet: Dita's routes wait for the first work day, when you meet her. */
    fun visible(w: World, p: Path): Boolean = Unlocks.contactOpen(w, p.who) || (p.id == "dita" && w.day >= 3)

    /** An ending's name if found in some game, else a numbered placeholder (no spoilers). */
    fun endingLabel(id: String, found: Boolean): String =
        if (found) Content.endings.firstOrNull { it.id == id }?.title ?: id
        else "Akhir ke-" + (Content.endings.indexOfFirst { it.id == id } + 1) + " (???)"
}
