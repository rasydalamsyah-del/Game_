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

    /** Money left after the bill below which Ibu sends some, so one faint doesn't lead to the next. */
    const val LOW_MONEY = 50_000L
    const val HELP = 300_000L

    /** Why you fainted, from today's falls in Kesehatan (Needs.hurt) and the bars now. */
    fun cause(w: World): String {
        val top = Needs.hurts(w).firstOrNull()?.first
        return when {
            top == "basi" -> "basi"
            top == "flu" || top == "hujan" -> "flu"
            Needs.get(w, Needs.MAKAN) == 0 || Needs.get(w, Needs.MINUM) == 0 || top == "lapar" || top == "haus" || top == "tidur_lapar" -> "lapar"
            top == "penat" -> "penat"
            else -> "lelah"
        }
    }

    /** What the IGD nurse says happened, and what to do about it. */
    fun nurse(cause: String, atHome: Boolean): Pair<String, String> = when (cause) {
        "basi" -> "Sudah sadar? Sepertinya keracunan makanan. Perutmu kosong karena muntah terus, lalu kamu lemas." to
            "Cek tanggal makanan di kulkas, ya. Yang sudah lewat, buang saja. Jangan sayang."
        "flu" -> "Sudah sadar? Demammu tinggi, flu yang dibiarkan. Badanmu kalah." to
            "Kalau flu, istirahat di rumah dan minum yang banyak. Jangan dipaksa keluar."
        "lapar" -> "Sudah sadar? Kamu kurang makan dan minum, sampai badanmu tidak kuat lagi." to
            "Makan teratur, minum yang cukup. Uang makan jangan dihemat sampai habis."
        "penat" -> "Sudah sadar? Kata dokter badanmu sehat-sehat saja, tapi kamu kurang istirahat dan pikiranmu capek sekali." to
            "Sesekali berhenti. Tidur cukup, ketemu teman, cari yang bikin senang."
        else -> "Sudah sadar? Kamu kelelahan. Energimu habis, badanmu ikut ambruk." to
            (if (atHome) "Tolong dijaga ya. Tidur yang cukup, jangan kerja terus sampai larut." else "Tolong dijaga ya. Tidur yang cukup, di kasur, bukan di jalan.")
    }

    /** Faint: the night passes, you wake in hospital. Returns the short scene to show. */
    fun happen(e: Engine): Scene? {
        val w = e.w
        if (!due(w)) return null
        val why = cause(w)
        val atHome = w.location == "rumah"
        // Kesehatan ran out in the night: you wake to it this morning, and the same morning goes to the IGD.
        val onWaking = atHome && w.minutes <= 7 * 60 + 5
        w.flags += "pingsan@${w.day}"
        val where = Content.place(w.location).name
        if (!onWaking) e.sleep()
        val w2 = e.w
        w2.flags += "pingsan@${w2.day}"
        w2.location = PLACE
        w2.minutes = 8 * 60
        val bill = minOf(COST, maxOf(0L, w2.money))
        if (bill > 0) e.pay(-bill, "Biaya IGD Rumah Sakit Harapan")
        Needs.set(w2, Needs.SEHAT, 50)
        Needs.set(w2, Needs.ENERGI, maxOf(Needs.get(w2, Needs.ENERGI), 60))
        // The hospital's breakfast box, and a bottle of water to take home.
        Needs.set(w2, Needs.MAKAN, maxOf(Needs.get(w2, Needs.MAKAN), 70))
        Needs.set(w2, Needs.MINUM, maxOf(Needs.get(w2, Needs.MINUM), 70))
        val first = !w2.has(EVER)
        w2.flags += EVER
        w2.vars[COUNT] = w2.v(COUNT) + 1
        e.notify("pay", "Biaya IGD", if (bill > 0) "Rumah Sakit Harapan: ${Kos.rp(bill)}." else "Rumah Sakit Harapan memberi keringanan, kamu tidak bisa membayar hari ini.")
        // With almost nothing left, Ibu sends money for food, so you can eat before the next faint.
        val helped = w2.money < LOW_MONEY
        if (helped) {
            e.pay(HELP, "Kiriman darurat dari Ibu")
            e.notify("chat", "Ibu", "Nak, Ibu kirim ${Kos.rp(HELP)} buat makan. Jangan dihemat-hemat, yang penting kamu sehat dulu.")
        } else if (!first) e.notify("chat", "Ibu", "Nak, Ibu dengar kamu ke rumah sakit lagi. Makan yang teratur ya, jangan begadang. Ibu doakan dari sini.")
        e.refresh()
        val paid = if (bill > 0) "Perawat menyerahkan nota ${Kos.rp(bill)} yang sudah dibayar lewat Pay." else "Perawat bilang biayanya diberi keringanan kali ini."
        val (said, advice) = nurse(why, atHome)
        return Scene("pingsan", "Bangun di IGD", Cond(), listOfNotNull(
            Line.Say("", if (onWaking) "Pagi itu kamu mencoba bangun dari kasur, tapi pandanganmu berkunang-kunang. Lalu semuanya gelap." else "Terakhir yang kamu ingat, pandanganmu berkunang-kunang di $where. Lalu semuanya gelap."),
            Line.Say("", if (onWaking) "Kamu sadar di ranjang IGD Rumah Sakit Harapan. Tetanggamu yang menemukanmu dan memanggil ambulans. Jam dinding menunjuk pukul delapan." else "Kamu bangun di ranjang IGD Rumah Sakit Harapan. Ada selang infus di tanganmu, dan jam dinding menunjuk pukul delapan pagi."),
            Line.Say("Perawat", said + " Infusnya sudah habis, kamu boleh pulang."),
            Line.Say("", "$paid Ada nasi kotak dan sebotol air di meja samping ranjang. Kamu menghabiskannya."),
            if (helped) Line.Say("", "HP-mu bergetar. Ibu baru saja mengirim uang, dengan pesan pendek: buat makan.") else null,
            Line.Say("Perawat", advice),
        ))
    }
}
