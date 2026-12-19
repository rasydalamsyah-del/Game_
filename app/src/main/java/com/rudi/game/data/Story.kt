package com.rudi.game.data

/** A placeholder prologue so New Game, Continue, Save and Load have something to work on. */
object Story {
    data class Line(val speaker: String, val text: String)

    const val CHAPTER = "Prolog"

    val lines = listOf(
        Line("", "Senja turun perlahan di atas kota kecil itu. Lampu-lampu rumah mulai menyala satu per satu."),
        Line("Aira", "Kamu datang juga. Aku kira kamu sudah lupa janji kita."),
        Line("Kamu", "Mana mungkin lupa. Langitnya sama seperti waktu itu, ya?"),
        Line("Aira", "Iya. Warnanya seperti jeruk yang terlalu matang."),
        Line("", "Dia tertawa kecil, lalu menunjuk bulan sabit yang baru muncul di atas atap-atap rumah."),
        Line("Aira", "Kalau bulan itu sudah penuh, aku harus pergi. Jadi dengarkan baik-baik, ya..."),
        Line("", "Bersambung."),
    )
}
