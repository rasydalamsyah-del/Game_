package com.rudi.game.data

/** The characters in the in-game ChatApp and their conversations. All placeholder story. */
object Chats {
    data class Contact(val id: String, val name: String, val color: Int, val status: String)

    /** [photo] is a gallery picture index, or -1 for a text message. */
    data class Msg(val fromMe: Boolean, val text: String, val time: String, val photo: Int = -1)

    /** A reply the player can pick. Its text becomes the player's message; [replies] come back. */
    data class Choice(val text: String, val time: String, val replies: List<Msg>)

    data class Thread(
        val contact: Contact,
        val history: List<Msg>,
        val unread: Int,
        val choices: List<Choice> = emptyList(),
    )

    val threads = listOf(
        Thread(
            Contact("aira", "Aira", 0xFFEC628C.toInt(), "online"),
            listOf(
                Msg(false, "Langitnya cantik banget sore ini", "18.05"),
                Msg(false, "Aku sudah di bukit, tempat biasa", "18.06"),
                Msg(true, "Wah, aku masih di jalan", "18.09"),
                Msg(false, "Lihat deh", "18.11", photo = 0),
                Msg(false, "Kamu sudah sampai?", "18.12"),
            ),
            unread = 2,
            choices = listOf(
                Choice("Sebentar lagi! Tunggu aku ya.", "18.17", listOf(
                    Msg(false, "Oke! Aku tunggu di bangku dekat pohon.", "18.18"),
                    Msg(false, "Jangan lama-lama, bulannya keburu naik.", "18.18"),
                )),
                Choice("Maaf, sepertinya aku telat...", "18.17", listOf(
                    Msg(false, "Yah... ya sudah, aku tunggu.", "18.18"),
                    Msg(false, "Tapi kamu traktir es krim, ya.", "18.18"),
                )),
            ),
        ),
        Thread(
            Contact("bima", "Bima", 0xFF5A96E6.toInt(), "terakhir dilihat 17.45"),
            listOf(
                Msg(false, "Bro, minggu ini kita kurang satu pemain", "17.38"),
                Msg(false, "Besok futsal jadi kan?", "17.40"),
            ),
            unread = 1,
            choices = listOf(
                Choice("Jadi dong, jam berapa?", "18.20", listOf(Msg(false, "Jam 4 sore, lapangan biasa. Jangan telat!", "18.21"))),
                Choice("Kayaknya aku nggak bisa", "18.20", listOf(Msg(false, "Yah... ya udah, nanti aku cari pengganti.", "18.21"))),
            ),
        ),
        Thread(
            Contact("harun", "Pak Harun", 0xFFC88C46.toInt(), "terakhir dilihat 15.10"),
            listOf(
                Msg(false, "Selamat siang. Laporan mingguan sudah sampai mana?", "14.50"),
                Msg(true, "Siang, Pak. Tinggal bagian penutup.", "14.58"),
                Msg(false, "Baik. Laporannya kirim sebelum Senin ya.", "15.03"),
            ),
            unread = 0,
        ),
        Thread(
            Contact("ibu", "Ibu", 0xFF46B482.toInt(), "terakhir dilihat 12.25"),
            listOf(
                Msg(false, "Nak, sudah makan siang?", "12.15"),
                Msg(false, "Jangan lupa makan malam, Nak.", "12.20"),
            ),
            unread = 0,
            choices = listOf(
                Choice("Iya Bu, nanti aku makan.", "18.25", listOf(Msg(false, "Bagus. Hati-hati di jalan ya.", "18.26"))),
                Choice("Lagi sibuk, Bu. Nanti saja.", "18.25", listOf(Msg(false, "Sesibuk apa pun, makan tetap nomor satu.", "18.26"))),
            ),
        ),
        Thread(
            Contact("dita", "Dita", 0xFFA06EDC.toInt(), "terakhir dilihat kemarin"),
            listOf(
                Msg(true, "Tadi rapatnya gimana?", "Kemarin"),
                Msg(false, "Lancar kok. Pak Harun malah bercanda terus", "Kemarin"),
                Msg(true, "Serius? Jarang banget", "Kemarin"),
                Msg(false, "Haha iya, nanti aku ceritain.", "Kemarin"),
            ),
            unread = 0,
        ),
    )

    fun thread(id: String): Thread? = threads.firstOrNull { it.contact.id == id }
}
