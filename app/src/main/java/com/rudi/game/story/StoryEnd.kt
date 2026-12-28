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
        lines += when {
            w.has("lulus") && w.has("wisuda_selesai") -> "Empat tahun selesai. Kamu sarjana."
            w.has("lulus") -> "Empat tahun selesai. Kamu sarjana, tapi belum naik panggung wisuda." +
                (Skripsi.ceremony(w)?.let { " Wisuda berikutnya {tgl:$it}." } ?: "")
            else -> "Empat tahun selesai, tapi sidangmu belum terlaksana. Selesaikan naskahmu di perpustakaan kampus, lalu sidang ulang Rabu pagi; wisuda ikut gelombang berikutnya."
        }
        Skripsi.PREDIKAT_NAMES.entries.firstOrNull { w.has("predikat_" + it.key) }?.let { lines += "Predikat kelulusan: ${it.value}." }
        if (w.has("lulus_revisi")) lines += "Revisi besar setelah sidang, dan Pak Seno membantumu menyelesaikannya."
        if (close.isNotEmpty()) lines += "Paling dekat denganmu: " + close.joinToString(", ") + "."
        when {
            w.has("pindah_pelabuhan") -> lines += "Kamu tinggal di Kota Pelabuhan, dua pintu dari {lead}."
            w.has("pindah_desa") -> lines += "Kamu pulang ke rumah di Tanjung Lentera, dua jam kereta dari {lead}."
            w.has("ikut_ke_pelabuhan") -> lines += "Langkah berikutnya: Kota Pelabuhan, dekat laut, dekat {lead}. Kereta pindahan berangkat dari Stasiun Senja."
            w.has("pulang_ke_desa") -> lines += "Langkah berikutnya: pulang ke Tanjung Lentera. Kereta pagi berangkat dari Stasiun Senja."
            w.has("tetap_di_kota") -> lines += "Langkah berikutnya: tetap di Kota Senja."
        }
        when {
            w.has("staf_tu") -> lines += "Kamu staf TU fakultas, Senin sampai Jumat, di meja dekat jendela."
            w.has("terima_kerja_tu") -> lines += "Pak Harun menunggumu di kantor TU sebagai staf."
            w.has("tolak_kerja_tu") -> lines += "Kamu menolak kerja di TU untuk mencoba di luar dulu."
        }
        if (w.has("cita_nadia_pelatih")) lines += "Nadia ingin jadi pelatih badminton. Giliranmu jadi penonton."
        lines += ""
        lines += "Cerita setelah wisuda belum ditulis. Hidupmu tetap berjalan: kerja, tempat tinggal, ulang tahun, Lebaran dan hari besar lainnya terus datang, tanpa bab baru."
        return Persona.text(lines.joinToString("\n"))
    }

    fun shown(w: World) { w.flags += SHOWN }

    /** The four-year endings, by where life goes: recorded across games (Pencapaian), with a hint for the ones not seen. */
    class Path(val id: String, val title: String, val hint: String)
    val paths = listOf(
        Path("empat_pelabuhan", "Empat tahun: Kota Pelabuhan", "Pindah ke kota tempat Aira tinggal sesudah lulus."),
        Path("empat_desa", "Empat tahun: pulang ke Tanjung Lentera", "Pulang ke rumah Ibu dan Ayah sesudah lulus."),
        Path("empat_kota", "Empat tahun: tetap di Kota Senja", "Lulus dan memilih tinggal di kota tempatmu kuliah."),
        Path("empat_sidang", "Empat tahun: sidang belum selesai", "Sampai di hari terakhir yang tertulis sebelum sidang skripsi selesai."),
    )
    fun pathId(w: World): String = when {
        !w.has("lulus") -> "empat_sidang"
        w.has("pindah_pelabuhan") || w.has("ikut_ke_pelabuhan") -> "empat_pelabuhan"
        w.has("pindah_desa") || w.has("pulang_ke_desa") -> "empat_desa"
        else -> "empat_kota"
    }
}
