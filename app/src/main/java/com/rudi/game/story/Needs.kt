package com.rudi.game.story

/**
 * The player's need bars, each 0..100: health, food, drink, energy and sanity.
 * Shared rules live here; time, travel, food and fun change them.
 *
 * Time costs are counted on the clock: a bar that falls "1 per 30 minutes" loses a
 * point each time the clock passes a whole half hour, so many short waits cost the
 * same as one long one and nothing extra has to be saved.
 */
object Needs {
    const val SEHAT = "kesehatan"
    const val MAKAN = "makan"
    const val MINUM = "minum"
    const val ENERGI = "energi"
    const val WARAS = "kewarasan"
    val ALL = listOf(SEHAT, MAKAN, MINUM, ENERGI, WARAS)
    val LABEL = mapOf(SEHAT to "Kesehatan", MAKAN to "Makan", MINUM to "Minum", ENERGI to "Energi", WARAS to "Kewarasan")
    /** Short names for the home-screen strip. */
    val SHORT = mapOf(SEHAT to "Sehat", MAKAN to "Makan", MINUM to "Minum", ENERGI to "Energi", WARAS to "Waras")
    val START = mapOf(SEHAT to 90, MAKAN to 70, MINUM to 70, ENERGI to 80, WARAS to 75)

    /** Below this energy you cannot work or go anywhere more than [NEAR] minutes away. */
    const val TIRED = 10
    /** Trips up to this many minutes are still possible when tired. */
    const val NEAR = 20
    /** A bar under this shows red. */
    const val LOW = 25

    fun get(w: World, name: String): Int = w.needs[name] ?: START[name] ?: 50
    fun set(w: World, name: String, v: Int) { w.needs[name] = v.coerceIn(0, 100) }
    fun add(w: World, name: String, d: Int) = set(w, name, get(w, name) + d)
    fun init(w: World) { for (n in ALL) if (n !in w.needs) w.needs[n] = START[n]!! }
    fun low(w: World, name: String): Boolean = get(w, name) < LOW

    // ------------------------------------------------------------------ time

    /**
     * Wear from [minutes] that just passed; call after the clock moved (w.minutes is
     * the end of the span). [atHome] is resting in your room, [working] is doing a job.
     */
    /** How calm rest and sleep alone can make you. */
    const val CALM = 70

    fun decay(w: World, minutes: Int, atHome: Boolean, working: Boolean) {
        if (minutes <= 0) return
        val end = w.minutes
        val start = (end - minutes).coerceAtLeast(0)
        fun ticks(every: Int) = end / every - start / every
        add(w, MAKAN, -ticks(30))
        add(w, MINUM, -ticks(25))
        if (atHome) {
            // Resting in your room: tiredness and stress ease off, but rest is not sleep.
            if (get(w, ENERGI) < 60) add(w, ENERGI, ticks(30))
            // Rest calms you only so far; above that it takes friends, fun or a nice place.
            if (get(w, WARAS) < CALM) add(w, WARAS, minOf(ticks(60), CALM - get(w, WARAS)))
        } else {
            // Out and about wears you down slowly; trips and work cost the rest.
            add(w, ENERGI, -ticks(45))
            if (working) add(w, WARAS, -ticks(60))
        }
        // An empty stomach or no water wears the body down.
        val empty = (if (get(w, MAKAN) == 0) 1 else 0) + (if (get(w, MINUM) == 0) 1 else 0)
        if (empty > 0) add(w, SEHAT, -empty * ticks(30))
    }

    /** A night's sleep: energy back, a little hungrier and thirstier, calmer; a fed body heals. */
    fun sleep(w: World) {
        set(w, ENERGI, maxOf(get(w, ENERGI), 85))
        val fed = get(w, MAKAN) >= 20 && get(w, MINUM) >= 20
        add(w, MAKAN, -8)
        add(w, MINUM, -10)
        if (get(w, WARAS) < CALM) add(w, WARAS, minOf(6, CALM - get(w, WARAS)))
        add(w, SEHAT, if (fed) 5 else -3)
    }

    /** The extra cost of a job of [minutes] (on top of the time passing). */
    fun work(w: World, minutes: Int) {
        add(w, ENERGI, -(minutes / 20))
        add(w, WARAS, -(minutes / 30))
    }

    // ---------------------------------------------------------------- travel

    /** Energy a trip to [p] costs: about one point per 8 minutes on the road, at least 2. */
    fun travelEnergy(p: Place): Int = maxOf(2, p.travel / 8)

    /** Why the trip to [p] can't be made now, or null. Home and nearby places are always in reach. */
    fun travelReason(w: World, p: Place): String? {
        if (p.id == w.location || p.travel <= NEAR) return null
        // The last night's festival is never taken away by tiredness.
        if (w.day >= World.LAST_DAY && p.id == "bukit") return null
        if (get(w, ENERGI) < TIRED) return "Kamu terlalu lelah untuk pergi sejauh ini. Pulang dan istirahat, atau tidur dulu."
        return null
    }

    /** Why no job can be done now, or null. */
    fun workReason(w: World): String? =
        if (get(w, ENERGI) < TIRED) "Kamu terlalu lelah untuk bekerja. Istirahat atau tidur dulu." else null

    // ------------------------------------------------------------ explaining

    /** Short warnings about the bars, most serious first. Empty when all is well. */
    fun warnings(w: World): List<String> {
        val out = ArrayList<String>()
        if (get(w, SEHAT) < 30) out += "Badanmu kurang sehat. Makan, minum, dan tidur yang cukup."
        if (get(w, ENERGI) < TIRED) out += "Energimu hampir habis. Kamu tak kuat bekerja atau pergi jauh."
        else if (get(w, ENERGI) < LOW) out += "Kamu mulai lelah."
        if (get(w, MAKAN) == 0) out += "Kamu kelaparan. Kesehatanmu turun pelan-pelan."
        else if (get(w, MAKAN) < 20) out += "Perutmu keroncongan. Cari makan."
        if (get(w, MINUM) == 0) out += "Kamu kehausan. Kesehatanmu turun pelan-pelan."
        else if (get(w, MINUM) < 20) out += "Kamu haus. Cari minum."
        if (get(w, WARAS) < LOW) out += "Pikiranmu penat. Istirahat di rumah atau cari hiburan."
        return out
    }

    /** What lowers a bar. */
    val LOWERS = mapOf(
        SEHAT to "Turun kalau makan atau minum habis, dan saat tidur dengan perut kosong.",
        MAKAN to "Turun 1 tiap 30 menit, dan sedikit saat tidur.",
        MINUM to "Turun 1 tiap 25 menit, dan sedikit saat tidur.",
        ENERGI to "Turun pelan saat di luar rumah, lebih banyak saat bekerja, bepergian jauh, latihan di gym, atau bersih-bersih kamar.",
        WARAS to "Turun saat bekerja.",
    )

    /** How to raise a bar. */
    val RAISES = mapOf(
        SEHAT to "Naik saat tidur dengan perut terisi.",
        MAKAN to "Beli makanan, atau masak di rumah.",
        MINUM to "Beli minuman, atau minum air putih di rumah.",
        ENERGI to "Tidur malam memulihkan energi. Tidur siang di aplikasi Rumah (11.00 sampai 16.00) memberi +25. Mandi dan nonton TV menambah sedikit.",
        WARAS to "Istirahat dan tidur (sampai 70). Lebih dari itu: nonton TV, main konsol, kamar yang bersih, latihan, dan waktu bersama teman.",
    )

    /** Simple things you can do in your room, so food and water never run out for good. */
    class HomeAction(val label: String, val desc: String, val price: Long, val effects: List<Effect>)

    val HOME_ACTIONS = listOf(
        HomeAction("Minum air putih", "+20 minum · 5 menit", 0, listOf(Effect.Need(MINUM, 20), Effect.Time(5))),
        HomeAction("Masak mi instan", "+25 makan · 20 menit · Rp 5.000", 5_000,
            listOf(Effect.Money(-5_000, "Mi instan"), Effect.Need(MAKAN, 25), Effect.Time(20))),
    )

    /** Whether [a] can be done now: at home, with enough money, before the story ends. */
    fun canDo(w: World, a: HomeAction): Boolean = w.location == "rumah" && w.money >= a.price && w.ending == null
}
