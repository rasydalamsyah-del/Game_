package com.rudi.game.story

/**
 * Where you live in Kota Senja (taken from Rudi's own game, Threads of Destiny, and fitted to mylife).
 * You came from Desa Tanjung Lentera to study, so the first thing to settle is a boarding room (kos).
 * Three to choose from, each with its own price and nights: rent is taken every 30 days from your
 * money, Ibu's monthly transfer arrives every 30 days, and two missed payments mean you are asked to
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
    )

    val options = listOf(
        Option("ratmi", "Kos Bu Ratmi, Gang Rel", "Bu Ratmi", 400_000, 0,
            "Kamar 2x3 meter, kipas angin, kamar mandi bersama. Bu Ratmi cerewet tapi selalu menawarkan teh.",
            "Dinding bergetar tiap kereta lewat: Energi -10 tiap tidur.", -10, -1, 35),
        Option("melati", "Kos Melati, dekat kampus", "Bu Hartini", 650_000, 0,
            "Bersih dan tenang, sepuluh menit jalan kaki ke kampus. Ada sarapan roti tiap pagi, dan jam malam pukul 22.00.",
            "Tidur tenang: Kewarasan +2 tiap tidur.", 0, 2, 10),
        Option("residence", "Senja Residence", "Mas Bram", 1_300_000, 1_300_000,
            "AC, kamar mandi dalam, Wi-Fi kencang. Bayar deposit satu bulan di muka.",
            "Tidur paling nyenyak: Energi +10, Kewarasan +3 tiap tidur.", 10, 3, 20),
    )

    /** Ibu's help when you first rent a room, and her monthly transfer after that. */
    const val FIRST_HELP = 700_000L
    const val MONTHLY = 1_000_000L
    const val PERIOD = 30
    /** Haggling at Bu Ratmi's: sweep the yard every morning and pay a little less. */
    const val NEGO_PRICE = 375_000L
    /** The day Ibu books a room for you if you haven't chosen one. */
    const val FALLBACK_DAY = 3

    private const val DUE = "kos_bayar"
    private const val LATE = "kos_tunggak"
    private const val NEXT_TRANSFER = "kiriman_berikut"
    const val EVICTED = "kos_diusir"
    private const val NEGO = "kos_nego"

    fun option(id: String) = options.first { it.id == id }
    fun current(w: World): Option? = options.firstOrNull { w.has("kos_" + it.id) }
    fun price(w: World, o: Option): Long = if (o.id == "ratmi" && w.has(NEGO)) NEGO_PRICE else o.price
    fun dueDay(w: World): Int? = w.vars[DUE]
    fun late(w: World): Int = w.v(LATE)
    fun canNego(w: World, o: Option): Boolean = o.id == "ratmi" && !w.has(NEGO)

    /** What moving into [o] costs now: the first 30 days, plus the deposit. Ibu helps with the very first room. */
    fun moveCost(w: World, o: Option, nego: Boolean = false): Long =
        (if (nego && o.id == "ratmi") NEGO_PRICE else o.price) + o.deposit

    fun whyNot(e: Engine, o: Option, nego: Boolean = false): String? {
        val w = e.w
        return when {
            current(w)?.id == o.id -> "Kamu sudah tinggal di sini."
            w.money + firstHelp(w) < moveCost(w, o, nego) -> "Uangmu belum cukup untuk sewa pertama" + if (o.deposit > 0) " dan deposit." else "."
            else -> null
        }
    }

    private fun firstHelp(w: World): Long = if (w.has("kos_pernah")) 0 else FIRST_HELP

    /** Move into [o] (haggled at Bu Ratmi's when [nego]). Returns a line for the toast, or null. */
    fun choose(e: Engine, o: Option, nego: Boolean = false): String? {
        if (whyNot(e, o, nego) != null) return null
        val w = e.w
        if (!w.has("kos_pernah")) {
            e.pay(FIRST_HELP, "Kiriman Ibu untuk kos")
            w.flags += "kos_pernah"
            if (NEXT_TRANSFER !in w.vars) w.vars[NEXT_TRANSFER] = w.day + PERIOD
        }
        if (nego && o.id == "ratmi") w.flags += NEGO
        options.forEach { w.flags -= "kos_" + it.id }
        w.flags -= EVICTED
        w.flags += "kos_" + o.id
        e.pay(-moveCost(w, o, nego), "Sewa ${o.name}" + if (o.deposit > 0) " + deposit" else "")
        w.vars[DUE] = w.day + PERIOD
        w.vars[LATE] = 0
        e.notify("rumah", "Kos baru", "${o.name}. Sewa berikutnya hari ke-${w.day + PERIOD}.")
        return "Kamu pindah ke ${o.name}."
    }

    /** Every morning: Ibu's transfer when it is due, and the rent when it is due. */
    fun morning(e: Engine) {
        val w = e.w
        w.vars[NEXT_TRANSFER]?.let { if (w.day >= it) {
            e.pay(MONTHLY, "Kiriman bulanan dari Ibu")
            w.vars[NEXT_TRANSFER] = it + PERIOD
        } }
        // Still no room by Monday: Ibu books Kos Melati and pays the first month herself.
        if (current(w) == null && !w.has("kos_pernah") && !w.has(EVICTED) && w.day >= FALLBACK_DAY) {
            w.flags += "kos_pernah"; w.flags += "kos_melati"
            w.vars[DUE] = w.day + PERIOD
            if (NEXT_TRANSFER !in w.vars) w.vars[NEXT_TRANSFER] = w.day + PERIOD
            e.notify("rumah", "Ibu memesankan kos", "Kos Melati dekat kampus, bulan pertama sudah Ibu bayar. Bisa pindah kapan saja.")
        }
        val o = current(w) ?: return
        val due = w.vars[DUE] ?: return
        if (w.day < due) return
        val rent = price(w, o)
        if (w.money >= rent) {
            e.pay(-rent, "Sewa ${o.name}")
            w.vars[LATE] = 0
            e.notify("rumah", "Sewa kos dibayar", "${o.name}: Rp ${rent / 1000}.000. Berikutnya hari ke-${due + PERIOD}.")
        } else {
            w.vars[LATE] = late(w) + 1
            if (late(w) >= 2) {
                options.forEach { w.flags -= "kos_" + it.id }
                w.flags += EVICTED
                w.vars.remove(DUE)
                e.notify("rumah", "Kamu harus keluar dari kos", "${o.owner} meminta kamarmu dikosongkan. Cari kos lain lewat aplikasi Rumah.")
                return
            }
            e.notify("rumah", "Sewa kos belum dibayar", "${o.owner} menagih Rp ${rent / 1000}.000. Telat dua kali, kamu harus keluar.")
        }
        w.vars[DUE] = due + PERIOD
    }

    /** What the night did, on top of Needs.sleep. */
    fun night(w: World) {
        if (w.has(EVICTED)) {
            Needs.add(w, Needs.ENERGI, -30); Needs.add(w, Needs.WARAS, -10)
            return
        }
        val o = current(w) ?: return
        Needs.add(w, Needs.ENERGI, o.energy)
        Needs.add(w, Needs.WARAS, o.waras)
    }
}
