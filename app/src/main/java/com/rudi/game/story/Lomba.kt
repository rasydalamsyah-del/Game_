package com.rudi.game.story

/**
 * The two contests of semester four, decided by effort rather than given away:
 *
 *  - The association election on day 434. Afternoons of campaigning at the campus (days 424
 *    to 433), your Sosial, the first-years you mentored and the speech at the vote count.
 *  - The essay contest. Afternoons of writing in the campus library (days 437 to 448), your
 *    Akademik and the village study count; the team sends the essay on Friday, day 448, at the latest.
 *
 * A few days before each, Fikri or Pak Seno tell you honestly how it looks: Tipis, Imbang or
 * Kuat. The results come as flags the chats of ChatSem4 answer.
 */
object Lomba {
    const val KAMPANYE = "kampanye_ketua"
    const val PIDATO = "pidato_ketua"
    const val NASKAH = "naskah_lomba"
    const val SENT = "naskah_terkirim"

    const val WIN_VOTE = 70
    const val SECOND = 90
    const val MENTION = 70

    fun voteScore(w: World): Int =
        Campus.stat(w, Campus.SOSIAL) + 10 * w.v(KAMPANYE) + (if (w.has("dampingi_maba")) 8 else 0) + w.v(PIDATO)

    fun essayScore(w: World): Int =
        Campus.stat(w, Campus.AKADEMIK) + 10 * w.v(NASKAH) + (if (w.has("jurnal_kampus")) 10 else 0) + (if (w.has("ke_desa_penelitian")) 5 else 0)

    /** "kuat", "imbang" or "tipis", counting on an ordinary speech still to come. */
    fun voteChance(w: World): String = (voteScore(w) + 6).let { when { it >= WIN_VOTE + 10 -> "kuat"; it >= WIN_VOTE - 10 -> "imbang"; else -> "tipis" } }
    fun essayChance(w: World): String = essayScore(w).let { when { it >= SECOND -> "kuat"; it >= MENTION -> "imbang"; else -> "tipis" } }

    /** Called on every refresh: chances told and results decided at their hour. */
    fun tick(e: Engine) {
        val w = e.w
        if (!w.has(Life.DONE)) return
        // The election.
        if (w.has("calon_ketua")) {
            if (w.day >= 431 && w.day < 434 && w.none("peluang_ketua_kuat", "peluang_ketua_imbang", "peluang_ketua_tipis"))
                w.flags += "peluang_ketua_" + voteChance(w)
            if ((w.day == 434 && w.minutes >= 15 * 60 || w.day > 434) && w.none("ketua_himpunan", "kalah_pemilihan"))
                w.flags += if (voteScore(w) >= WIN_VOTE) "ketua_himpunan" else "kalah_pemilihan"
        }
        // The essay.
        if (w.has("lomba_karya_tulis")) {
            if (w.day >= 446 && w.day <= 448 && w.none("peluang_lomba_kuat", "peluang_lomba_imbang", "peluang_lomba_tipis"))
                w.flags += "peluang_lomba_" + essayChance(w)
            // Not sent by the end of day 449: the team sends what there is, if anything was written.
            if (w.day > 448 && !w.has(SENT) && !w.has("naskah_tak_terkirim"))
                if (w.v(NASKAH) >= 2) { w.flags += SENT; w.flags += "naskah_dikirim_putri" } else w.flags += "naskah_tak_terkirim"
            if (w.day >= 456 && w.has(SENT) && w.none("juara_karya_tulis", "harapan_karya_tulis", "kalah_karya_tulis"))
                w.flags += essayScore(w).let { when { it >= SECOND -> "juara_karya_tulis"; it >= MENTION -> "harapan_karya_tulis"; else -> "kalah_karya_tulis" } }
        }
    }

    private fun World.none(vararg f: String) = f.none { has(it) }
}
