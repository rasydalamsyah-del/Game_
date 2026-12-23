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

    const val PUJIAN = 115
    const val LULUS = 80

    fun score(w: World): Int =
        Campus.stat(w, Campus.AKADEMIK) + 5 * minOf(w.v(SESI), 12) +
            (if (w.has("penelitian_lapangan")) 10 else 0) + (if (w.has("seminar_lancar")) 5 else 0) +
            (if (w.has("latihan_proposal")) 5 else 0)

    fun passed(w: World): Boolean = w.has("lulus")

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
        }
    }
}
