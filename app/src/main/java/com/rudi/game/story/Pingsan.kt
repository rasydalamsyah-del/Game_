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

    /**
     * The IGD bill: a tenth of what you have, at least what a short stay costs ([MIN_COST], or all you
     * have if less) and at most [COST]. Fainting never pays: Ibu's help below is part of next month's
     * transfer, sent early, and comes at most once every 30 dates.
     */
    fun bill(money: Long): Long = minOf(COST, maxOf(minOf(MIN_COST, money), money / 10 / 1000 * 1000), maxOf(0L, money - KEEP)).coerceAtLeast(0)
    /** The hospital never takes your last [KEEP]: enough for a few plain meals. */
    const val KEEP = 20_000L
    /** Rice Ibu sends when she can't send money (a second stay in a month, or after graduation). */
    const val RICE = 7
    const val MIN_COST = 25_000L
    /** Money left after the bill below which Ibu sends some, so you can eat and one faint doesn't lead to the next. */
    const val LOW_MONEY = 50_000L
    /** What Ibu sends early: enough for about a week of plain food. */
    const val HELP = 150_000L
    /** How much of next month's transfer Ibu already sent (Kos takes it off). */
    const val ADVANCED = "kiriman_dimajukan"
    private const val HELPED = "bantuan_ibu_igd"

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
        val bill = bill(maxOf(0L, w2.money))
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
        val last = w2.vars[HELPED]
        // Only while Ibu still sends money each month: after graduation you live on your own pay.
        val helped = w2.money < LOW_MONEY && Kos.nextTransfer(w2) != null && (last == null || Tanggal.pastDates(w2.day, last, 30))
        if (helped) {
            w2.vars[HELPED] = w2.day
            e.pay(HELP, "Kiriman Ibu dimajukan")
            w2.vars[ADVANCED] = w2.v(ADVANCED) + HELP.toInt()
            e.notify("chat", "Ibu", "Nak, Ibu kirim ${Kos.rp(HELP)} dulu buat makan. Nanti kiriman bulan depan Ibu kurangi segitu, ya. Yang penting kamu sehat.")
        }
        // Little money and no money from Ibu this time: a parcel of rice from home, to cook in your room.
        val rice = !helped && w2.money < LOW_MONEY
        if (rice) {
            e.apply(listOf(Effect.Item("beras", RICE)))
            e.notify("chat", "Ibu", "Nak, Ibu kirim beras dari rumah lewat travel, sudah sampai di kos. Masak nasi sendiri ya, jangan sampai tidak makan.")
        } else if (!first && w2.has("bohong_pingsan") && !w2.has("terbongkar_pingsan")) {
            // The second time, the nurse tells Ibu it was hunger both times: "cuma pusing sedikit" comes out.
            e.apply(Percaya.found("ibu", "pingsan"))
            e.notify("chat", "Ibu", "Nak, perawatnya bilang ini kedua kalinya, dan dua-duanya karena kurang makan. Dulu kamu bilang cuma pusing sedikit. Lain kali jujur sama Ibu, ya. Ibu bukan marah, Ibu takut.")
        } else if (!helped && !first) e.notify("chat", "Ibu", "Nak, Ibu dengar kamu ke rumah sakit lagi. Makan yang teratur ya, jangan begadang. Ibu doakan dari sini.")
        e.refresh()
        val paid = if (bill > 0) "Perawat menyerahkan nota ${Kos.rp(bill)} yang sudah dibayar lewat Pay." else "Perawat bilang biayanya diberi keringanan kali ini."
        val (said, plain) = nurse(why, atHome)
        // In Ramadan the nurse speaks of sahur and berbuka, and the box is kept for magrib (the drip has fed you).
        val ramadan = Tanggal.ramadan(w2.day)
        val advice = if (!ramadan) plain else when (why) {
            "lapar" -> "Kalau puasa, jangan lewatkan sahur, dan berbuka dengan air dulu. Orang sakit boleh tidak puasa dan menggantinya nanti."
            else -> "$plain Kalau puasa, sahur yang cukup dan berbuka tepat waktu. Kalau badan belum kuat, boleh tidak puasa dulu dan menggantinya nanti."
        }
        if (ramadan) e.apply(listOf(Effect.Item("nasi_kotak", 1)))
        return Scene("pingsan", "Bangun di IGD", Cond(), listOfNotNull(
            Line.Say("", if (onWaking) "Pagi itu kamu mencoba bangun dari kasur, tapi pandanganmu berkunang-kunang. Lalu semuanya gelap." else "Terakhir yang kamu ingat, pandanganmu berkunang-kunang di $where. Lalu semuanya gelap."),
            Line.Say("", if (onWaking) "Kamu sadar di ranjang IGD Rumah Sakit Harapan. Tetanggamu yang menemukanmu dan memanggil ambulans. Jam dinding menunjuk pukul delapan." else "Kamu bangun di ranjang IGD Rumah Sakit Harapan. Ada selang infus di tanganmu, dan jam dinding menunjuk pukul delapan pagi."),
            Line.Say("Perawat", said + " Infusnya sudah habis, kamu boleh pulang."),
            Line.Say("", if (ramadan) "$paid Ada nasi kotak di meja samping ranjang. Kata perawat, infusnya sudah cukup untuk pagi ini, jadi nasinya boleh kamu bawa pulang untuk berbuka. Nasi itu masuk Tas." else "$paid Ada nasi kotak dan sebotol air di meja samping ranjang. Kamu menghabiskannya."),
            if (helped) Line.Say("", "HP-mu bergetar. Ibu mengirim sebagian kiriman bulan depan lebih dulu, dengan pesan pendek: buat makan.") else null,
            if (rice) Line.Say("", "HP-mu bergetar. Ibu mengirim sekarung kecil beras dari rumah ke kosmu. Nasi bisa kamu masak sendiri di kamar, tanpa uang.") else null,
            Line.Say("Perawat", advice),
        ))
    }
}
