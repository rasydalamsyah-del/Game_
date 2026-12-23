package com.rudi.game.story

/**
 * The card on the evening the written story ends (Life.WRITTEN_DAYS, flag Life.WRITTEN_END_FLAG):
 * a short look back, and the honest word that the next year is not written yet. Life in Kota
 * Senja goes on after it (lectures, jobs, rent and daily events), under "Bersambung".
 */
object StoryEnd {
    const val SHOWN = "kartu_bersambung"

    fun due(w: World): Boolean = w.has(Life.WRITTEN_END_FLAG) && !w.has(SHOWN) && w.ending == null

    /** The card's text. */
    fun text(w: World): String {
        val close = Content.contacts.filter { !it.isGroup && it.id != "aira" && w.v(it.id) > 0 }.sortedByDescending { w.v(it.id) }.take(3).map { it.name }
        val lines = ArrayList<String>()
        lines += "Tahun ketiga selesai."
        if (close.isNotEmpty()) lines += "Paling dekat denganmu: " + close.joinToString(", ") + "."
        when {
            w.has("ketua_himpunan") -> lines += "Kamu ketua himpunan."
            w.has("sekretaris_himpunan") -> lines += "Kamu sekretaris himpunan."
        }
        if (w.has("kkn_selesai")) lines += "KKN di " + (if (w.has("kkn_desa")) "Tanjung Lentera" else "Desa Kaki Gunung") + " selesai."
        if (w.has("nadia_ke_kota")) lines += "Nadia sekolah di kota, tiga gang dari kosmu."
        lines += ""
        lines += "Cerita tahun keempat belum ditulis. Kamu tetap bisa hidup di Kota Senja: kuliah, kerja, kos dan kejadian harian berjalan terus, tanpa bab baru."
        return lines.joinToString("\n")
    }

    fun shown(w: World) { w.flags += SHOWN }
}
