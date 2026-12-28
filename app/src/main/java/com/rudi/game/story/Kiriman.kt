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
        val traktir = isTreat(who, amount, w)
        val k = w.day / 7
        return when (who) {
            "aira" -> if (traktir) listOf("Eh, beneran dikirim! Makasih ya", "Es krimnya aku makan sambil antre di stasiun, hehe")
                else listOf("Lho, $rp? Buat apa ini?", "Makasih ya. Nanti aku traktir balik")
            "ibu" -> if (left < 100_000) listOf("Nak, uangnya Ibu kembalikan ya.", "Kamu lebih butuh di kota. Simpan buat makan")
                else listOf("Nak, kok kirim uang ke Ibu?", when {
                    Tanggal.ramadans.any { w.day in (it.lebaran - 14) until it.lebaran } -> "Makasih ya. Ibu pakai buat beli bahan ketupat Lebaran"
                    w.has("wisuda_selesai") -> "Anak Ibu sudah sarjana, sudah bisa kirim uang. Ibu terharu, Nak"
                    w.has("nadia_sakit") -> "Makasih, Nak. Ibu belikan obat dan buah buat Nadia"
                    else -> listOf("Makasih ya. Ibu belikan bibit melati buat teras", "Makasih ya. Ibu simpan buat genteng yang bocor", "Makasih, Nak. Ibu masakkan ikan kesukaan Ayah", "Makasih ya. Ibu tabung buat sepatu sekolah Nadia")[k.mod(4)]
                })
            "ayah" -> if (left < 100_000) listOf("Uangnya Ayah kembalikan. Pegang dulu buat kebutuhanmu") else listOf("Terima kasih, Nak. Ayah simpan buat ongkos kamu pulang nanti")
            "nadia" -> if (amount >= 50_000) listOf("HAH $rp??", "Kakak terbaik sedunia. Aku beli spidol warna yang mahal itu") else listOf("Wah makasih kak!", "Buat jajan cilok ya")
            "bima" -> listOf("Wih, transferan masuk. Makasih, bro", "Kubalas pakai traktir es teh habis futsal")
            "damar" -> listOf("Masuk. Makasih, ya", "Kalau motormu rewel, bawa ke bengkel. Gratis cek")
            else -> listOf("Uangnya sudah masuk, makasih ya", "Nanti aku balas traktir")
        }
    }

    /** The ice cream Aira was owed on day 1 (telat_d1), paid during the first two weeks: her answer remembers it. */
    fun isTreat(who: String, amount: Long, w: World) = who == "aira" && amount >= 15_000 && w.has("telat_d1") && w.day <= World.LAST_DAY && !w.has("traktir_dibalas")

    /** Whether this answer sends the money back (Ibu or Ayah, when the player is short). */
    fun returns(who: String, left: Long) = (who == "ibu" || who == "ayah") && left < 100_000
}
