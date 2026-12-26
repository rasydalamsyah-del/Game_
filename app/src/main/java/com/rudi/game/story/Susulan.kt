package com.rudi.game.story

/**
 * Ujian susulan: a UTS or UAS missed. Pak Seno writes first the next morning. Someone who was ill
 * (fainted that day, or Kesehatan under 30 when the exam passed) gets a makeup exam three days later,
 * on a weekday, scored at most 80; someone who simply missed it is told how it works next time.
 * The semester's report waits until every makeup of the semester is taken or its day has passed.
 */
object Susulan {
    const val CAP = 80
    /** Set when an exam was missed, and when the player was ill at the time. */
    fun missedFlag(q: Campus.Quiz) = "ujian_lewat_" + q.id
    fun illFlag(q: Campus.Quiz) = "ujian_lewat_sakit_" + q.id
    /** Set by the player's answer: a makeup is granted. */
    fun grantedFlag(q: Campus.Quiz) = "susulan_" + q.id
    fun doneFlag(q: Campus.Quiz) = "susulan_selesai_" + q.id

    /**
     * The makeup day: three days on, but after the last exam of that exam week, on a weekday with
     * classes (not a weekend or a holiday such as Natal).
     */
    fun day(q: Campus.Quiz): Int {
        val weekEnd = Campus.quizzes.filter { Campus.isExam(it) && it.title == q.title && it.day in q.day..q.day + 6 }.maxOf { it.day }
        var d = maxOf(q.day + 3, weekEnd + 1)
        while (Campus.weekday(d) < 0 || Tanggal.noClass(d)) d++
        return d
    }
    const val FROM = 9 * 60
    const val UNTIL = 15 * 60

    /** Called when an exam is missed (Campus.tick). */
    fun missed(w: World, q: Campus.Quiz) {
        if (!Campus.isExam(q)) return
        w.flags += missedFlag(q)
        if (w.has("pingsan@${q.day}") || Needs.get(w, Needs.SEHAT) < 30) w.flags += illFlag(q)
    }

    /** A makeup that is granted, not yet taken, and whose day has not passed. */
    fun pending(w: World): List<Campus.Quiz> = Campus.quizzes.filter { Campus.isExam(it) && w.has(grantedFlag(it)) && !w.has(doneFlag(it)) && w.day <= day(it) }
        .sortedBy { day(it) }

    /** The pending makeup that studying prepares for (within three days), for Campus.quizToStudy. */
    fun toStudy(w: World): Campus.Quiz? = pending(w).firstOrNull { day(it) - w.day in 0..3 }

    /** Each granted makeup in Kalender, at 09.00 on its day; it opens the Kuliah app. */
    val calendar: List<CalEvent> by lazy {
        Campus.quizzes.filter { Campus.isExam(it) }.map { q ->
            CalEvent(day(q), World.clockText(FROM), "Ujian susulan ${Campus.course(q.course, q.day).name} di Kampus (sampai ${World.clockText(UNTIL)})",
                Cond(all = setOf(grantedFlag(q)), none = setOf(doneFlag(q))), open = Campus.APP)
        }
    }

    /** Whether the Kalender line for a makeup belongs to one already taken. */
    fun isMakeup(ev: CalEvent) = ev.open == Campus.APP && ev.title.startsWith("Ujian susulan")

    /** The makeup you can sit right now (at Kampus, on its day, 09.00 to 15.00), or why not. */
    fun today(w: World): Campus.Quiz? = pending(w).firstOrNull { day(it) == w.day }
    fun blocked(w: World, q: Campus.Quiz): String? = when {
        w.day != day(q) -> "Ujian susulan ${Tanggal.full(day(q))}."
        w.location != Campus.PLACE -> "Ujian susulan di Kampus. Berangkat lewat Peta."
        w.minutes < FROM -> "Ruang ujian dibuka pukul ${World.clockText(FROM)}."
        w.minutes >= UNTIL -> "Ujian susulan sudah ditutup pukul ${World.clockText(UNTIL)}."
        else -> null
    }

    /** The morning before a makeup: a notice with when and where (Engine.sleep). */
    fun morning(e: Engine) {
        for (q in pending(e.w).filter { day(it) == e.w.day + 1 }) e.announce("susulan_besok:" + q.id, true) {
            e.notify(Campus.APP, "Besok ujian susulan", "${Campus.course(q.course, q.day).name}, ${Tanggal.full(day(q))} pukul ${World.clockText(FROM)} sampai ${World.clockText(UNTIL)} di Kampus. Belajar hari ini menyiapkannya.")
        }
    }

    /** Sit the makeup: scored like the exam, at most [CAP]. */
    fun take(e: Engine, q: Campus.Quiz): String? {
        if (blocked(e.w, q) != null) return null
        val score = minOf(CAP, Campus.quizScore(e.w, q))
        e.w.vars[Campus.quizKey(q)] = score
        e.w.flags += doneFlag(q)
        e.apply(listOf(Effect.Need(Needs.ENERGI, -8), Effect.Need(Needs.WARAS, -2)))
        e.advance(90)
        e.refresh()
        return "Ujian susulan ${Campus.course(q.course, q.day).name}: nilaimu $score (paling tinggi $CAP)."
    }

    private fun t(text: String) = Msg(false, text)

    val beats: List<Beat> by lazy {
        Campus.quizzes.filter { Campus.isExam(it) }.flatMap { q ->
            val name = Campus.course(q.course, q.day).name
            // Pak Seno writes from the next morning until the day before the makeup would be.
            val morning = Cond(dayFrom = q.day + 1, dayTo = maxOf(q.day + 2, day(q) - 1), from = 7 * 60, all = setOf(missedFlag(q)))
            val missedOn = "${Tanggal.full(q.day)} kamu tidak ikut ${q.title} $name."
            listOf(
                Beat("seno_susulan_sakit_" + q.id, "seno", morning.copy(all = setOf(missedFlag(q), illFlag(q))), listOf(
                    t("Selamat pagi. $missedOn"),
                    t("Saya dengar kamu sedang kurang sehat. Bagaimana keadaanmu sekarang?"),
                    t("Kalau memang sakit, kamu boleh ikut ujian susulan."),
                ), listOf(
                    Reply("Iya, Pak. Saya sakit waktu itu. Boleh ikut susulan?", listOf(Effect.Flag(grantedFlag(q))), listOf(
                        t("Boleh. Semoga cepat pulih."),
                        t("Ujian susulan $name ${Tanggal.full(day(q))}, pukul ${World.clockText(FROM)} sampai ${World.clockText(UNTIL)} di Kampus. Datang lewat Kuliah."),
                        t("Nilai susulan paling tinggi $CAP, ya. Jaga kesehatan."),
                    )),
                    Reply("Saya tidak usah susulan, Pak. Terima kasih.", emptyList(), listOf(
                        t("Baik. Nilai ujiannya tetap 0, jadi kejar di tugas dan ujian berikutnya."),
                        t("Istirahat yang cukup."),
                    )),
                )),
                Beat("seno_susulan_" + q.id, "seno", morning.copy(none = setOf(illFlag(q))), listOf(
                    t("Selamat pagi. $missedOn"),
                    t("Ujian susulan hanya untuk yang sakit."),
                    t("Ada apa waktu itu?"),
                ), listOf(
                    Reply("Maaf, Pak. Saya lupa jadwalnya.", emptyList(), listOf(
                        t("Kali ini nilainya 0. Pasang pengingat di Kalender, ya."),
                        t("Kalender juga memberi kabar sehari sebelum ujian."),
                        t("Masih ada tugas dan ujian lain untuk mengejar."),
                    )),
                    Reply("Maaf, Pak. Saya terlambat dan tidak boleh masuk.", emptyList(), listOf(
                        t("Pintu ditutup 30 menit sesudah mulai, itu aturan untuk semua."),
                        t("Nilainya 0 kali ini. Berangkat lebih pagi di ujian berikutnya."),
                        t("Semangat."),
                    )),
                )),
            )
        }
    }
}
