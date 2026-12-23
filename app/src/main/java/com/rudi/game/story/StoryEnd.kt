package com.rudi.game.story

/**
 * The card on the evening the written story ends (Life.WRITTEN_DAYS, flag Life.WRITTEN_END_FLAG):
 * a short look back over four years, and the honest word that life after graduation is not written yet. Life in Kota
 * Senja goes on after it (lectures, jobs, rent and daily events), under "Bersambung".
 */
object StoryEnd {
    const val SHOWN = "kartu_bersambung"

    fun due(w: World): Boolean = w.has(Life.WRITTEN_END_FLAG) && !w.has(SHOWN) && w.ending == null

    /** The card's text. */
    fun text(w: World): String {
        val close = Content.contacts.filter { !it.isGroup && it.id != "aira" && w.v(it.id) > 0 }.sortedByDescending { w.v(it.id) }.take(3).map { it.name }
        val lines = ArrayList<String>()
        lines += if (w.has("lulus")) "Empat tahun selesai. Kamu sarjana." else "Empat tahun selesai, tapi sidangmu belum terlaksana. Wisudamu menunggu semester depan."
        when {
            w.has("lulus_pujian") -> lines += "Lulus dengan pujian."
            w.has("lulus_revisi") -> lines += "Lulus dengan revisi besar, dan Pak Seno membantumu menyelesaikannya."
        }
        if (close.isNotEmpty()) lines += "Paling dekat denganmu: " + close.joinToString(", ") + "."
        when {
            w.has("ikut_ke_pelabuhan") -> lines += "Langkah berikutnya: Kota Pelabuhan, dekat laut, dekat {lead}."
            w.has("pulang_ke_desa") -> lines += "Langkah berikutnya: pulang ke Tanjung Lentera, dua jam kereta dari {lead}."
            w.has("tetap_di_kota") -> lines += "Langkah berikutnya: tetap di Kota Senja."
        }
        when {
            w.has("terima_kerja_tu") -> lines += "Pak Harun menunggumu di kantor TU sebagai staf."
            w.has("tolak_kerja_tu") -> lines += "Kamu menolak kerja di TU untuk mencoba di luar dulu."
        }
        if (w.has("cita_nadia_pelatih")) lines += "Nadia ingin jadi pelatih badminton. Giliranmu jadi penonton."
        lines += ""
        lines += "Cerita setelah wisuda belum ditulis. Kamu tetap bisa hidup di Kota Senja: kerja, kos dan kejadian harian berjalan terus, tanpa bab baru."
        return Persona.text(lines.joinToString("\n"))
    }

    fun shown(w: World) { w.flags += SHOWN }
}
