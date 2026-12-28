package com.rudi.game.story

/**
 * Where you live in Kota Senja (taken from Rudi's own game, Threads of Destiny, and fitted to mylife).
 * You came from Desa Tanjung Lentera to study, so the first thing to settle is a boarding room (kos).
 * Three to choose from, each with its own price and nights: rent is taken every 30 dates (a month
 * by the calendar, so fewer game days in a break) from your money, Ibu's monthly transfer arrives as often, and two missed payments mean you are asked to
 * leave until you find another room. The place id stays "rumah", so the map and saves keep working.
 */
object Kos {
    class Option(
        val id: String, val name: String, val owner: String, val price: Long, val deposit: Long,
        val desc: String, val nights: String,
        /** What a night here does on top of an ordinary sleep. */
        val energy: Int, val waras: Int,
        /** Minutes to the campus from here. */
        val toCampus: Int,
        /** Homes outside Kota Senja after graduation (ChatTahun4): not for rent in Rumah, reached by train. */
        val away: Boolean = false,
        /** Extra minutes by train to anywhere in Kota Senja. */
        val commute: Int = 0,
    )

    val options = listOf(
        Option("ratmi", "Kos Bu Ratmi, Gang Rel", "Bu Ratmi", 400_000, 0,
            "Kamar 2x3 meter, kipas angin, kamar mandi bersama. Bu Ratmi cerewet tapi selalu menawarkan teh.",
            "Dinding bergetar tiap kereta lewat: Energi -10 tiap tidur.", -10, -1, 35),
        Option("melati", "Kos Cempaka, dekat kampus", "Bu Hartini", 650_000, 0,
            "Bersih dan tenang, sepuluh menit jalan kaki ke kampus. Ada sarapan roti tiap pagi, dan jam malam pukul 22.00.",
            "Tidur tenang: Kewarasan +2 tiap tidur.", 0, 2, 10),
        Option("residence", "Senja Residence", "Mas Bram", 1_300_000, 1_300_000,
            "AC, kamar mandi dalam, Wi-Fi kencang. Bayar deposit satu bulan di muka.",
            "Tidur paling nyenyak: Energi +10, Kewarasan +3 tiap tidur.", 10, 3, 20),
        // After graduation, if you chose to move (ChatTahun4).
        Option("pelabuhan", "Kos Gang Dermaga, Kota Pelabuhan", "Bu Ratih", 700_000, 0,
            "Kamar kecil berpintu hijau, dua pintu dari kos Aira. Dari jendela, laut kelihatan sedikit di antara dua atap.",
            "Angin laut: Kewarasan +3 tiap tidur. Kota Senja dua jam naik kereta.", 0, 3, 150, away = true, commute = 120),
        Option("desa", "Rumah di Tanjung Lentera", "Ibu", 0, 0,
            "Kamar lamamu di rumah Ayah dan Ibu. Suara ombak dan bau gorengan Ibu tiap pagi.",
            "Rumah sendiri: Energi +5, Kewarasan +5 tiap tidur. Kota Senja dua jam naik kereta.", 5, 5, 150, away = true, commute = 120),
    )
    /** The rooms you can rent in the Rumah app. */
    val forRent get() = options.filter { !it.away }
    /** Extra minutes by train from home to anywhere in Kota Senja. */
    fun commute(w: World): Int = current(w)?.commute ?: 0
    private val MOVES = listOf("pindah_pelabuhan" to "pelabuhan", "pindah_desa" to "desa")

    /** Ibu's help when you first rent a room, and her monthly transfer after that. */
    const val FIRST_HELP = 700_000L
    const val MONTHLY = 1_000_000L
    const val PERIOD = 30
    /** Haggling at Bu Ratmi's: sweep the yard every morning and pay a little less. */
    const val NEGO_PRICE = 375_000L
    /** The day Ibu books a room for you if you haven't chosen one. */
    const val FALLBACK_DAY = 3

    private const val DUE = "kos_bayar"
    /** Rent that is owed and not yet paid (in thousands of rupiah, since vars are Int). */
    private const val OWED = "kos_utang_rb"
    /** Kos Cempaka locks its door at 22.00 (after the first fortnight, when Bu Hartini still lets it go). */
    const val CURFEW = 22 * 60
    const val LOCKED_OUT = "kos_terkunci"
    private const val LATE = "kos_tunggak"
    private const val NEXT_TRANSFER = "kiriman_berikut"
    const val EVICTED = "kos_diusir"
    private const val NEGO = "kos_nego"

    fun option(id: String) = options.first { it.id == id }
    fun current(w: World): Option? = options.firstOrNull { w.has("kos_" + it.id) }
    fun price(w: World, o: Option): Long = if (o.id == "ratmi" && w.has(NEGO)) NEGO_PRICE else o.price
    fun dueDay(w: World): Int? = w.vars[DUE]
    fun late(w: World): Int = w.v(LATE)
    fun owed(w: World): Long = w.v(OWED) * 1000L
    fun nextTransfer(w: World): Int? = w.vars[NEXT_TRANSFER]
    fun rp(n: Long): String = "Rp " + "%,d".format(n).replace(',', '.')
    /** Minutes between your kos and the campus (the faculty office place, "kantor"). */
    fun toCampus(w: World): Int? = current(w)?.toCampus
    fun canNego(w: World, o: Option): Boolean = o.id == "ratmi" && !w.has(NEGO)

    /** What moving into [o] costs now: the first 30 days, plus the deposit. Ibu helps with the very first room. */
    fun moveCost(w: World, o: Option, nego: Boolean = false): Long =
        (if (nego && o.id == "ratmi") NEGO_PRICE else o.price) + o.deposit

    fun whyNot(e: Engine, o: Option, nego: Boolean = false): String? {
        val w = e.w
        return when {
            current(w)?.id == o.id -> "Kamu sudah tinggal di sini."
            owed(w) > 0 -> "Lunasi dulu sewa yang tertunggak (${rp(owed(w))})."
            w.money + firstHelp(w) + refund(w) < moveCost(w, o, nego) -> "Uangmu belum cukup untuk sewa pertama" + if (o.deposit > 0) " dan deposit." else "."
            else -> null
        }
    }

    fun firstHelp(w: World): Long = if (w.has("kos_pernah")) 0 else FIRST_HELP
    /** The deposit you get back when you move out of a room that took one. */
    fun refund(w: World): Long = current(w)?.deposit ?: 0

    /** Move into [o] (haggled at Bu Ratmi's when [nego]). Returns a line for the toast, or null. */
    fun choose(e: Engine, o: Option, nego: Boolean = false): String? {
        if (whyNot(e, o, nego) != null) return null
        val w = e.w
        if (!w.has("kos_pernah")) {
            e.pay(FIRST_HELP, "Kiriman Ibu untuk kos")
            w.flags += "kos_pernah"
            if (NEXT_TRANSFER !in w.vars) w.vars[NEXT_TRANSFER] = Tanggal.plusDates(w.day, PERIOD)
        }
        if (nego && o.id == "ratmi") w.flags += NEGO
        current(w)?.let { old -> if (old.deposit > 0) e.pay(old.deposit, "Deposit ${old.name} kembali") }
        options.forEach { w.flags -= "kos_" + it.id }
        w.flags -= EVICTED
        w.flags += "kos_" + o.id
        e.pay(-moveCost(w, o, nego), "Sewa ${o.name}" + if (o.deposit > 0) " + deposit" else "")
        w.vars[DUE] = Tanggal.plusDates(w.day, PERIOD)
        w.vars[LATE] = 0
        e.notify("rumah", "Kos baru", "${o.name}. Sewa berikutnya ${Tanggal.text(Tanggal.plusDates(w.day, PERIOD))}." + if (o.id == "melati") " Pintu dikunci pukul 22.00." else "")
        return "Kamu pindah ke ${o.name}."
    }

    /** Every morning: Ibu's transfer when it is due, and the rent when it is due. */
    fun morning(e: Engine) {
        val w = e.w
        // Graduated: Ibu's monthly transfer has ended (ChatTahun4).
        if (w.has("kiriman_ibu_selesai")) w.vars.remove(NEXT_TRANSFER)
        // The move you chose after graduation, done on the morning after the train.
        for ((f, id) in MOVES) if (w.has(f) && current(w)?.id != id && !w.has(f + "_selesai")) {
            w.flags += f + "_selesai"
            val o = option(id)
            current(w)?.let { old -> if (old.deposit > 0) e.pay(old.deposit, "Deposit ${old.name} kembali") }
            options.forEach { w.flags -= "kos_" + it.id }
            w.flags -= EVICTED
            w.flags += "kos_" + o.id
            w.vars[OWED] = 0; w.vars[LATE] = 0
            w.vars[DUE] = w.day
            e.notify("rumah", "Rumah baru", o.name + if (o.price > 0) ". Sewa ${rp(o.price)} tiap 30 hari." else ". Tidak ada sewa.")
        }
        w.vars[NEXT_TRANSFER]?.let { if (w.day >= it) {
            // Money Ibu sent early after a stay in the IGD (Pingsan) comes off this month's transfer.
            val early = minOf(w.v(Pingsan.ADVANCED).toLong(), MONTHLY)
            w.vars.remove(Pingsan.ADVANCED)
            e.pay(MONTHLY - early, if (early > 0) "Kiriman bulanan dari Ibu (dipotong ${rp(early)} yang sudah dikirim lebih dulu)" else "Kiriman bulanan dari Ibu")
            w.vars[NEXT_TRANSFER] = Tanggal.plusDates(it, PERIOD)
        } }
        // Still no room by Monday: Ibu books Kos Cempaka and pays the first month herself.
        if (current(w) == null && !w.has("kos_pernah") && !w.has(EVICTED) && w.day >= FALLBACK_DAY) {
            w.flags += "kos_pernah"; w.flags += "kos_melati"
            w.vars[DUE] = Tanggal.plusDates(w.day, PERIOD)
            if (NEXT_TRANSFER !in w.vars) w.vars[NEXT_TRANSFER] = Tanggal.plusDates(w.day, PERIOD)
            e.notify("rumah", "Ibu memesankan kos", "Kos Cempaka dekat kampus, bulan pertama sudah Ibu bayar. Bisa pindah kapan saja.")
        }
        val o = current(w) ?: return
        val due = w.vars[DUE] ?: return
        // Rent still owed from before: paid by itself as soon as the money is there.
        if (owed(w) > 0 && w.money >= owed(w)) payOwed(e)
        if (w.day < due) return
        val rent = price(w, o)
        w.vars[DUE] = Tanggal.plusDates(due, PERIOD)
        if (rent == 0L) return
        if (owed(w) == 0L && w.money >= rent) {
            e.pay(-rent, "Sewa ${o.name}")
            w.vars[LATE] = 0
            e.notify("rumah", "Sewa kos dibayar", "${o.name}: ${rp(rent)}. Berikutnya ${Tanggal.text(Tanggal.plusDates(due, PERIOD))}.")
            return
        }
        w.vars[OWED] = w.v(OWED) + (rent / 1000).toInt()
        w.flags += "kos_pernah_telat"
        if (w.day in 71..91) w.flags += "kos_telat_b6"   // read by Bab 6 (ChatBab6)
        w.vars[LATE] = late(w) + 1
        if (late(w) >= 2) {
            options.forEach { w.flags -= "kos_" + it.id }
            w.flags += EVICTED
            w.vars.remove(DUE)
            // The deposit (if any) goes to what is owed; the rest is forgiven by the owner.
            if (o.deposit > 0) e.notify("pay", "Deposit dipakai", "${o.owner} memakai deposit ${rp(o.deposit)} untuk menutup tunggakan.")
            w.vars[OWED] = 0; w.vars[LATE] = 0
            e.notify("rumah", "Kamu harus keluar dari kos", "${o.owner} meminta kamarmu dikosongkan. Cari kos lain lewat aplikasi Rumah.")
            return
        }
        e.notify("rumah", "Sewa kos belum dibayar", "${o.owner} menagih ${rp(owed(w))}. Bayar lewat aplikasi Rumah sebelum ${Tanggal.text(Tanggal.plusDates(due, PERIOD))}, atau kamu harus keluar.")
    }

    /** Pay what is owed now. Returns a line for the toast, or null if the money isn't enough. */
    fun payOwed(e: Engine): String? {
        val w = e.w
        val o = current(w) ?: return null
        val n = owed(w)
        if (n <= 0 || w.money < n) return null
        e.pay(-n, "Tunggakan sewa ${o.name}")
        w.vars[OWED] = 0
        w.vars[LATE] = 0
        e.notify("rumah", "Tunggakan lunas", "${o.owner} berterima kasih. Sewa berikutnya ${dueDay(w)?.let { Tanggal.text(it) } ?: "bulan depan"}.")
        return "Tunggakan sewa ${rp(n)} lunas."
    }

    /** Coming home to Kos Cempaka after the door is locked (only after Bab 1). */
    fun arriveHome(w: World) {
        // (The id "melati" is Kos Cempaka's: kept from before its rename so saves still find it.)
        if (locksAt(w, w.minutes)) w.flags += LOCKED_OUT
    }

    /** Whether coming home at [minutes] finds Kos Cempaka's door locked (not on New Year's Eve, when it stays open till 01.00). */
    fun locksAt(w: World, minutes: Int): Boolean = current(w)?.id == "melati" && Life.bab1Done(w) && minutes >= CURFEW &&
        !w.has(NEW_YEAR_OPEN)
    /** Set by the New Year scene: Bu Hartini leaves the door open until one tonight. */
    const val NEW_YEAR_OPEN = "izin_larut_tahun_baru"
    /** Whether the door is locked tonight (you're out on the porch): no room, no kitchen, no rest in bed. */
    fun lockedOut(w: World): Boolean = w.has(LOCKED_OUT)

    /** What the night did, on top of Needs.sleep. */
    fun night(w: World) {
        w.flags -= NEW_YEAR_OPEN   // only for that one night
        if (w.has(LOCKED_OUT)) {
            w.flags -= LOCKED_OUT
            Needs.add(w, Needs.ENERGI, -20); Needs.add(w, Needs.WARAS, -6)
            return
        }
        if (w.has(EVICTED)) {
            Needs.add(w, Needs.ENERGI, -30); Needs.add(w, Needs.WARAS, -10)
            return
        }
        val o = current(w) ?: return
        Needs.add(w, Needs.ENERGI, o.energy)
        Needs.add(w, Needs.WARAS, o.waras)
    }
}
