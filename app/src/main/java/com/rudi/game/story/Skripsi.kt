package com.rudi.game.story

/**
 * The thesis of year four (ChatTahun4), decided by work rather than given away:
 *
 *  - The proposal seminar on Tuesday, day 900, at the campus. Missed, Pak Seno moves it once to
 *    day 914; missed again, he takes the proposal by mail on day 915, a little late.
 *  - Afternoons writing in the campus library (HomeLife "skripsi", days 983 to 1080). Eight
 *    afternoons make a whole draft.
 *  - The defence (sidang) on Wednesday, day 1062, for a whole draft by day 1040. A second date,
 *    Wednesday day 1083, for those who were late or missed the first. No defence by day 1085:
 *    graduation waits for next semester.
 *
 * The result of the defence comes from Akademik, the afternoons of writing, the fieldwork and the
 * seminar: lulus_pujian, lulus_sidang or lulus_revisi. Every result passes, with flag "lulus".
 *
 * Late: after day 1085 the library stays open for the thesis, and once the draft is whole Pak Seno
 * holds a second-chance defence (sidang ulang) any Wednesday morning. Graduation is held every
 * semester on a Thursday (WISUDA_DAYS), with the yudisium nine days before it, where the grade
 * (predikat) is read out from the IPK. A ceremony missed is not lost: the next one is open.
 */
object Skripsi {
    const val SESI = "skripsi_sesi"
    const val DRAFT = 8
    const val SIDANG_1 = 1062
    const val SIDANG_2 = 1083
    const val WISUDA = 1105
    const val SEMINAR = 900
    const val SEMINAR_2 = 914

    /** Days an unanswered question from a lecturer or the boss stays open. */
    const val LAPSE = 3
    /** The pick recorded for a question nobody answered: no reply is shown and no effect applied. */
    const val UNANSWERED = -1
    private val WAIT_THREADS = setOf("seno", "harun")
    /** Set on Wednesdays while a second-chance defence is open. */
    const val TODAY = "sidang_ulang_hari_ini"

    const val PUJIAN = 115
    const val LULUS = 80

    fun score(w: World): Int =
        Campus.stat(w, Campus.AKADEMIK) + 5 * minOf(w.v(SESI), 12) +
            (if (w.has("penelitian_lapangan")) 10 else 0) + (if (w.has("seminar_lancar")) 5 else 0) +
            (if (w.has("latihan_proposal")) 5 else 0)

    fun passed(w: World): Boolean = w.has("lulus")

    /** Graduation days, one per semester (all Thursdays), and the yudisium nine days before each. */
    val WISUDA_DAYS: List<Int> = (0 until 8).map { WISUDA + it * Campus.SEMESTER }
    const val YUDISIUM_BEFORE = 9
    /** The day of the defence that passed. */
    const val HARI_LULUS = "hari_lulus"
    private const val MISSED = "wisuda_lewat"

    /** The ceremony that is yours now: the first after you passed, past the ones you missed. */
    fun ceremony(w: World): Int? {
        val passedOn = w.vars[HARI_LULUS] ?: return null
        val missed = w.vars[MISSED] ?: 0
        return WISUDA_DAYS.firstOrNull { it > passedOn && it > missed }
    }

    /** IPK: the average of the semester IPs (Campus keeps them as ips_N times 100). */
    fun ipk(w: World): Double? {
        val ips = (0 until Campus.SEMESTERS).mapNotNull { w.vars["ips_$it"] }
        return if (ips.isEmpty()) Campus.ip(w) else ips.average() / 100.0
    }

    /** The grade read at the yudisium (Indonesian convention), from the IPK and graduating on time. */
    fun predikat(w: World): String {
        val v = ipk(w) ?: 0.0
        return when {
            v >= 3.51 && !w.has("wisuda_tertunda") -> "pujian"
            v >= 3.01 -> "sangat_memuaskan"
            v >= 2.76 -> "memuaskan"
            else -> "lulus"
        }
    }
    val PREDIKAT_NAMES = mapOf("pujian" to "Dengan Pujian", "sangat_memuaskan" to "Sangat Memuaskan", "memuaskan" to "Memuaskan", "lulus" to "Lulus")

    /** Called on every refresh: dates set and results decided at their hour. */
    fun tick(e: Engine) {
        val w = e.w
        if (!w.has(Life.DONE) || w.day < 841) return
        fun set(f: String) { w.flags += f }
        // A question from Pak Seno or Pak Harun left three days goes unanswered, so the next ones still come.
        for (b in ChatTahun4.beats) if (b.thread in WAIT_THREADS && b.replies.isNotEmpty() && b.id !in w.choices && b.id in w.delivered &&
            (w.deliveredDay[b.id] ?: w.day) + LAPSE <= w.day) w.choices[b.id] = UNANSWERED
        // No topic named: Pak Seno writes one down himself (the night market, close to campus).
        if (w.choices["seno_t4a"] == UNANSWERED && !w.has("skripsi_pesisir") && !w.has("skripsi_kota")) { set("skripsi_kota"); set("judul_dari_seno") }
        // The proposal.
        if (w.day > SEMINAR && !w.has("proposal_diterima") && !w.has("seminar_susulan")) set("seminar_susulan")
        if (w.day > SEMINAR_2 && !w.has("proposal_diterima")) { set("proposal_diterima"); set("proposal_terlambat") }
        // How the writing goes, halfway.
        if (w.day >= 1006 && !w.has("skripsi_lambat") && !w.has("skripsi_lancar")) set(if (w.v(SESI) >= 3) "skripsi_lancar" else "skripsi_lambat")
        // The first date.
        if (w.day >= 1040 && !w.has("jadwal_sidang_1") && !w.has("sidang_mundur")) set(if (w.v(SESI) >= DRAFT) "jadwal_sidang_1" else "sidang_mundur")
        if (w.day > SIDANG_1 && w.has("jadwal_sidang_1") && !w.has("sidang_selesai") && !w.has("sidang_mundur")) set("sidang_mundur")
        // The second date, once the draft is whole.
        if (w.day in 1066..1080 && w.has("sidang_mundur") && !w.has("jadwal_sidang_2") && w.v(SESI) >= DRAFT) set("jadwal_sidang_2")
        if (w.day > SIDANG_2 + 1 && !w.has("sidang_selesai") && !w.has("wisuda_tertunda")) set("wisuda_tertunda")
        // The result, an hour after the defence.
        if (w.has("sidang_selesai") && !passed(w)) {
            set(score(w).let { when { it >= PUJIAN -> "lulus_pujian"; it >= LULUS -> "lulus_sidang"; else -> "lulus_revisi" } })
            set("lulus")
            w.vars[HARI_LULUS] = w.day
            set("predikat_" + predikat(w))
        }
        // Late: a second-chance defence any Wednesday once the draft is whole.
        if (w.has("wisuda_tertunda") && !w.has("sidang_selesai") && w.v(SESI) >= DRAFT) set("jadwal_sidang_ulang")
        if (w.has("jadwal_sidang_ulang") && !w.has("sidang_selesai") && Campus.dayName(w.day) == "Rabu") set(TODAY) else w.flags -= TODAY
        // A graduation day that went by without you: the next one is yours.
        if (passed(w) && !w.has("wisuda_selesai")) ceremony(w)?.let { c -> if (w.day > c) { w.vars[MISSED] = c; set("wisuda_terlewat") } }
    }
}
