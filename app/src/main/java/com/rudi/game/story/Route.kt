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
                missed = { picked(it, "aira_2") && !it.has("janji_festival") }),
            Step("a_pasar", "Pasar Malam bersama Aira", "map:pasar", 2, slot = Slot.MALAM,
                done = { "pasar_2" in it.doneEvents }, reveal = { it.has("nikmati") },
                skip = { "bukit_1" in it.doneEvents && !it.has("nikmati") }),
            Step("a_kardus", "Bantu Aira berkemas di rumah", "map:rumah", 3, slot = Slot.SIANG,
                done = { "rumah_bantu" in it.doneEvents }, reveal = { it.has("bantu_aira") },
                missed = { "kafe_dita" in it.doneEvents || (picked(it, "aira_3") && !it.has("bantu_aira")) }),
            Step("a_stasiun", "Temani Aira membeli tiket", "map:stasiun", 4, slot = Slot.SORE,
                done = { "stasiun_4" in it.doneEvents }, reveal = { it.has("temani") },
                missed = { "bima_4" in it.doneEvents || (picked(it, "aira_4") && !it.has("temani")) }),
            Step("a_telepon", "Angkat telepon Aira malam itu", "phone", 4, slot = Slot.MALAM,
                done = { "aira_call_4" in it.doneEvents && it.calls.any { c -> c.contact == "aira" && c.answered && c.day == 4 } },
                reveal = { it.day >= 4 }, missed = { "aira_call_4" in it.doneEvents }),
            Step("a_festival", "Festival Lentera di Bukit Senja", "map:bukit", LAST, slot = Slot.MALAM,
                done = { "festival" in it.doneEvents }),
        )),
        Path("bima", "Bima", "Persahabatan", "bima", listOf("susul"), listOf(
            Step("b_ajak", "Jawab ajakan futsal Bima", "chat:bima", 1,
                done = { picked(it, "bima_1") }),
            Step("b_futsal", "Futsal di Taman Kota", "map:taman", 2, slot = Slot.SORE,
                done = { it.has("futsal_main") }, reveal = { it.has("futsal_ya") },
                missed = { it.has("batal_futsal") || it.has("futsal_tidak") }),
            Step("b_cerita", "Ceritakan isi hatimu pada Bima", "chat:bima", 2,
                done = { it.has("cerita_bima") }, reveal = { it.has("futsal_main") },
                missed = { picked(it, "bima_2b") && !it.has("cerita_bima") }),
            Step("b_hibur", "Hibur Bima setelah kabar buruk", "chat:bima", 3, slot = Slot.SORE,
                done = { chose(it, "bima_3", 0) }, reveal = { "bima_3" in it.delivered },
                missed = { chose(it, "bima_3", 1) }),
            Step("b_latihan", "Latihan sore bersama Bima", "map:taman", 4, slot = Slot.SORE,
                done = { "bima_4" in it.doneEvents }, reveal = { it.v("bima") >= 2 && it.day >= 3 },
                missed = { "stasiun_4" in it.doneEvents }),
            Step("b_tawaran", "Terima tawaran Bima", "chat:bima", 4,
                done = { it.has("dukungan_bima") }, reveal = { "bima_4" in it.doneEvents },
                missed = { "bima_4" in it.doneEvents && !it.has("dukungan_bima") }),
        )),
        Path("dita", "Dita", "Pekerjaan", "dita", listOf("susul"), listOf(
            Step("d_kenal", "Dapat nomor Dita dari Pak Harun", "chat:harun", 1, slot = Slot.MALAM,
                done = { "contact:dita" in it.unlocked }),
            Step("d_laporan", "Laporan mingguan untuk Pak Harun", "work", 2, 4, Slot.PAGI,
                done = { it.has("laporan") }),
            Step("d_bantu", "Bantu Dita menyusun data", "chat:dita", 2, slot = Slot.PAGI,
                done = { it.has("bantu_dita") }, reveal = { "contact:dita" in it.unlocked && it.day >= 2 },
                missed = { (picked(it, "dita_2") || picked(it, "dita_2f")) && !it.has("bantu_dita") }),
            Step("d_presentasi", "Presentasi bersama Dita", "work", 2, 3, Slot.SORE,
                done = { it.has("presentasi") }, reveal = { it.has("bantu_dita") }),
            Step("d_rekomendasi", "Balas surel Pak Harun", "mail", 4, LAST,
                done = { it.has("rekomendasi") }, reveal = { it.has("presentasi") && it.has("laporan") }),
        )),
        Path("lamaran", "Lamaran", "Jalan ke Kota Pelabuhan", "dita", listOf("susul"), listOf(
            Step("l_info_awal", "Baca info lowongan dari Dita", "mail", 2, LAST,
                done = { "m_lowongan_awal" in it.readMail || it.has("lamaran") }, reveal = { it.has("tekad") },
                skip = { "bukit_1" in it.doneEvents && !it.has("tekad") }),
            Step("l_kafe", "Dengar kabar penting dari Dita", "map:kafe", 3, slot = Slot.SIANG,
                done = { "kafe_dita" in it.doneEvents }, reveal = { "dita_3" in it.delivered },
                missed = { "rumah_bantu" in it.doneEvents }, skip = { it.has("tekad") }),
            Step("l_kirim", "Kirim lamaran lewat Surel", "mail", 2, LAST,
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

    /** What to do now on each route, main line first. */
    fun nextSteps(w: World): List<Pair<Path, Shown>> =
        paths.mapNotNull { p -> shown(w, p).firstOrNull { it.state == State.NEXT }?.let { p to it } }

    /** Whether a route can be followed yet: Dita's routes wait until you have her number. */
    fun visible(w: World, p: Path): Boolean = Unlocks.contactOpen(w, p.who) || p.id == "dita"

    /** An ending's name if found in some game, else a numbered placeholder (no spoilers). */
    fun endingLabel(id: String, found: Boolean): String =
        if (found) Content.endings.firstOrNull { it.id == id }?.title ?: id
        else "Akhir ke-" + (Content.endings.indexOfFirst { it.id == id } + 1) + " (???)"
}
