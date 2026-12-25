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

    /** The makeup day: three days on, moved to Monday when that is a weekend. */
    fun day(q: Campus.Quiz): Int { var d = q.day + 3; while (Campus.weekday(d) < 0) d++; return d }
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

    /** The makeup you can sit right now (at Kampus, on its day, 09.00 to 15.00), or why not. */
    fun today(w: World): Campus.Quiz? = pending(w).firstOrNull { day(it) == w.day }
    fun blocked(w: World, q: Campus.Quiz): String? = when {
        w.day != day(q) -> "Ujian susulan ${Tanggal.full(day(q))}."
        w.location != Campus.PLACE -> "Ujian susulan di Kampus. Berangkat lewat Peta."
        w.minutes < FROM -> "Ruang ujian dibuka pukul ${World.clockText(FROM)}."
        w.minutes >= UNTIL -> "Ujian susulan sudah ditutup pukul ${World.clockText(UNTIL)}."
        else -> null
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
            val morning = Cond(dayFrom = q.day + 1, dayTo = q.day + 2, from = 7 * 60, all = setOf(missedFlag(q)))
            listOf(
                Beat("seno_susulan_sakit_" + q.id, "seno", morning.copy(all = setOf(missedFlag(q), illFlag(q))), listOf(
                    t("Selamat pagi. Kemarin kamu tidak ikut ${q.title} $name."),
                    t("Saya dengar kamu sedang kurang sehat. Bagaimana keadaanmu sekarang?"),
                    t("Kalau memang sakit, kamu boleh ikut ujian susulan."),
                ), listOf(
                    Reply("Iya, Pak. Saya sakit kemarin. Boleh ikut susulan?", listOf(Effect.Flag(grantedFlag(q))), listOf(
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
                    t("Selamat pagi. Kemarin kamu tidak ikut ${q.title} $name."),
                    t("Ujian susulan hanya untuk yang sakit atau ada halangan yang tidak bisa dihindari."),
                    t("Ada apa kemarin?"),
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
