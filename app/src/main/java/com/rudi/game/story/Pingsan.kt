package com.rudi.game.story

/**
 * When Kesehatan reaches 0 you faint: a soft setback, not a loss. You wake at
 * Rumah Sakit Harapan at 08.00 the next morning, the IGD bill comes out of Pay
 * (only what you have), the bars are partly restored, and the first time Ibu
 * calls, worried. Nothing is taken from your closeness with anyone.
 */
object Pingsan {
    const val COST = 150_000L
    const val EVER = "pernah_pingsan"
    const val COUNT = "pingsan_kali"
    const val PLACE = "rumah_sakit"

    /** Whether you faint now. Not on the festival night of Bab 1, and only once a day. */
    fun due(w: World): Boolean =
        Needs.get(w, Needs.SEHAT) <= 0 && w.ending == null && !w.has("pingsan@${w.day}") &&
            !(w.day >= World.LAST_DAY && !Life.bab1Done(w))

    /** Faint: the night passes, you wake in hospital. Returns the short scene to show. */
    fun happen(e: Engine): Scene? {
        val w = e.w
        if (!due(w)) return null
        w.flags += "pingsan@${w.day}"
        val where = Content.place(w.location).name
        e.sleep()
        val w2 = e.w
        w2.flags += "pingsan@${w2.day}"
        w2.location = PLACE
        w2.minutes = 8 * 60
        val bill = minOf(COST, maxOf(0L, w2.money))
        if (bill > 0) e.pay(-bill, "Biaya IGD Rumah Sakit Harapan")
        Needs.set(w2, Needs.SEHAT, 50)
        Needs.set(w2, Needs.ENERGI, maxOf(Needs.get(w2, Needs.ENERGI), 60))
        Needs.set(w2, Needs.MAKAN, maxOf(Needs.get(w2, Needs.MAKAN), 45))
        Needs.set(w2, Needs.MINUM, maxOf(Needs.get(w2, Needs.MINUM), 60))
        val first = !w2.has(EVER)
        w2.flags += EVER
        w2.vars[COUNT] = w2.v(COUNT) + 1
        e.notify("pay", "Biaya IGD", if (bill > 0) "Rumah Sakit Harapan: ${Kos.rp(bill)}." else "Rumah Sakit Harapan memberi keringanan, kamu tidak bisa membayar hari ini.")
        if (!first) e.notify("chat", "Ibu", "Nak, Ibu dengar kamu ke rumah sakit lagi. Makan yang teratur ya, jangan begadang. Ibu doakan dari sini.")
        e.refresh()
        val paid = if (bill > 0) "Perawat menyerahkan nota ${Kos.rp(bill)} yang sudah dibayar lewat Pay." else "Perawat bilang biayanya diberi keringanan kali ini."
        return Scene("pingsan", "Bangun di IGD", Cond(), listOf(
            Line.Say("", "Terakhir yang kamu ingat, pandanganmu berkunang-kunang di $where. Lalu semuanya gelap."),
            Line.Say("", "Kamu bangun di ranjang IGD Rumah Sakit Harapan. Ada selang infus di tanganmu, dan jam dinding menunjuk pukul delapan pagi."),
            Line.Say("Perawat", "Sudah sadar? Kamu kelelahan dan kurang makan minum. Infusnya sudah habis, kamu boleh pulang."),
            Line.Say("", paid),
            Line.Say("Perawat", "Tolong dijaga ya. Makan teratur, minum yang cukup, dan tidur di kasur, bukan di jalan."),
        ))
    }
}
