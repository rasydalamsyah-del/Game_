package com.rudi.game.story

/**
 * Money sent with Pay: the person answers in their chat (once a day each), so a player who kept a
 * promise sees that the money arrived. Ibu and Ayah send it back when the player is short themselves.
 * Lecturers and the office are not on the Kirim ke list: money to them would mean nothing.
 */
object Kiriman {
    /** Who can be sent money: family and friends with a chat of their own. */
    val NOT_TO = setOf("harun", "seno")
    fun canSendTo(c: Contact) = !c.isGroup && c.id !in NOT_TO && Content.threads.any { it.id == c.id }

    /** What [who] says to [amount] (the player has [left] afterwards); empty when nothing is said. */
    fun reply(who: String, amount: Long, left: Long, w: World): List<String> {
        val rp = Kos.rp(amount)
        val traktir = who == "aira" && amount >= 15_000 && !w.has("traktir_dibalas")
        return when (who) {
            "aira" -> if (traktir) listOf("Eh, beneran dikirim! Makasih ya", "Es krimnya aku makan sambil antre di stasiun, hehe")
                else listOf("Lho, $rp? Buat apa ini?", "Makasih ya. Nanti aku traktir balik")
            "ibu" -> if (left < 100_000) listOf("Nak, uangnya Ibu kembalikan ya.", "Kamu lebih butuh di kota. Simpan buat makan")
                else listOf("Nak, kok kirim uang ke Ibu?", "Makasih ya. Ibu belikan bibit melati buat teras")
            "ayah" -> if (left < 100_000) listOf("Uangnya Ayah kembalikan. Pegang dulu buat kebutuhanmu") else listOf("Terima kasih, Nak. Ayah simpan buat ongkos kamu pulang nanti")
            "nadia" -> if (amount >= 50_000) listOf("HAH $rp??", "Kakak terbaik sedunia. Aku beli spidol warna yang mahal itu") else listOf("Wah makasih kak!", "Buat jajan cilok ya")
            "bima" -> listOf("Wih, transferan masuk. Makasih, bro", "Kubalas pakai traktir es teh habis futsal")
            "damar" -> listOf("Masuk. Makasih, ya", "Kalau motormu rewel, bawa ke bengkel. Gratis cek")
            else -> listOf("Uangnya sudah masuk, makasih ya", "Nanti aku balas traktir")
        }
    }

    /** Whether this answer sends the money back (Ibu or Ayah, when the player is short). */
    fun returns(who: String, left: Long) = (who == "ibu" || who == "ayah") && left < 100_000
}
