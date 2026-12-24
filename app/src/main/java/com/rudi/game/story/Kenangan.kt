package com.rudi.game.story

/** The memory pictures of Galeri > Kenangan: titles, where each waits, and the line each brings back. */
object Kenangan {
    val titles = listOf(
        "Senja Pertama", "Janji di Bukit", "Lampu Kota", "Hari Hujan",
        "Jalan Pulang", "Surat Lama", "Festival Lentera", "Pagi yang Sepi",
        "Stasiun Kecil", "Bulan Penuh", "Kembang Api", "Satu Tim di TU",
        "Pasar Malam", "Tiket Peron",
        "Dua Tahun di Bukit", "Lebaran Kedua", "KKN Kelompok 3", "Tiga Tahun di Bukit",
        "Sidang Skripsi", "Foto Keluarga yang Miring", "Tujuh Toga", "Wisuda di Kota Pelabuhan",
    )

    /** The year of college each memory belongs to, for the albums in Galeri (Tahun 1 to Tahun 4). */
    fun year(i: Int): Int = when { i < 14 -> 1; i < 16 -> 2; i < 18 -> 3; else -> 4 }

    /** Where a locked memory waits, said lightly (Galeri shows it under "???"). */
    val hints = listOf(
        "Di bukit, sore pertama", "Janji yang ditepati", "Lampu kota dari ketinggian", "Saat hujan turun",
        "Dalam perjalanan pulang", "Di antara barang lama", "Di salah satu akhir cerita", "Di salah satu akhir cerita",
        "Di salah satu akhir cerita", "Di salah satu akhir cerita", "Langit yang meriah", "Bersama Kak Dita di ruang TU",
        "Di pasar malam", "Di peron, sebelum berangkat",
        "Di Bukit Senja, Juli tahun kedua", "Lebaran di Tanjung Lentera", "Akhir Desember tahun ketiga, di desa", "Di Bukit Senja, Juli tahun ketiga",
        "Di ruang sidang, tahun keempat", "Hari wisudamu", "Di Bukit Senja, sesudah wisuda", "Di Kota Pelabuhan, Juni tahun keempat",
    )

    /** A line remembered from each memory, shown when it is opened. */
    val notes = listOf(
        "Langitnya masih secantik dulu, ya?", "Kamu datang. Itu yang paling penting.", "Dari sini kota kita kelihatan kecil sekali.",
        "Hujan pun terasa hangat kalau ada teman.", "Jalan ini dulu terasa jauh sekali.", "Surat itu ternyata masih disimpan.",
        "Lenteranya kamu yang pilih, ingat?", "Kota masih tidur, tapi hari sudah dimulai.", "Kereta pagi, dan satu lambaian terakhir.",
        "Purnama ini milik kita.", "Langitnya meriah, seperti hati yang lega.", "Kerja bareng ternyata menyenangkan.",
        "Lampu warna-warni, tawa di mana-mana.", "Tiketnya kecil, tapi artinya besar.",
        "Salsa lari ke barisan tepat sebelum kameranya berbunyi.", "Ketupat, teh manis, dan Nadia yang tidak berhenti bercerita.",
        "Satu bulan, satu rumah, empat orang, dan satu kamar mandi.", "Lagu tanpa judul, gelas plastik yang sama.",
        "Tiga penguji, satu naskah penuh kertas tempel.", "Hasilnya agak miring. Itu foto favorit Ibu.",
        "Toga Gilang kekecilan, dan ia memakainya dengan bangga.", "Topinya hampir jatuh waktu tertawa.",
    )
}
