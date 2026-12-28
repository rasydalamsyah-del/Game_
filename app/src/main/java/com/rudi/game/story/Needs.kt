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
    /** Change a bar by [d]. A sanity gain counts less near the top (see [soften]). */
    fun add(w: World, name: String, d: Int) {
        if (d > 0 && (name == MAKAN || name == MINUM)) Puasa.ate(w)   // eating in the fasting hours of Ramadan
        set(w, name, get(w, name) + if (name == WARAS && d > 0) soften(get(w, WARAS), d) else d)
    }
    fun init(w: World) { for (n in ALL) if (n !in w.needs) w.needs[n] = START[n]!! }
    fun low(w: World, name: String): Boolean = get(w, name) < LOW

    // ------------------------------------------------------------------ time

    /** How calm rest and sleep alone can make you; above this a good mood slowly fades back. */
    const val CALM = 70
    /** Above this, sanity gains count half (a quarter above [GLAD] + 10), so fun and friends don't pin the bar at 100. */
    const val GLAD = 80
    /** Thirst: one point of drink per this many minutes. */
    const val THIRST_EVERY = 40
    /** A good mood above [CALM] fades one point per this many minutes. */
    const val FADE_EVERY = 90
    /** Sanity lost per point of closeness lost (a quarrel, a broken promise, a missed call). */
    const val HURT = 3

    /**
     * How much of a sanity gain of [d] counts when the bar is at [from]: every point
     * up to [GLAD], half a point each up to [GLAD] + 10, a quarter above that (rounded up).
     */
    fun soften(from: Int, d: Int): Int {
        if (d <= 0) return d
        var v = from.toDouble()
        repeat(d) { v += when { v < GLAD -> 1.0; v < GLAD + 10 -> 0.5; else -> 0.25 } }
        return kotlin.math.ceil(v).toInt() - from
    }

    /**
     * Wear from [minutes] that just passed; call after the clock moved (w.minutes is
     * the end of the span). [atHome] is resting in your room, [working] is doing a job.
     */
    /** The folding umbrella (Catalog): kept in the bag, never used up. */
    const val UMBRELLA = "payung"

    fun decay(w: World, minutes: Int, atHome: Boolean, working: Boolean, sheltered: Boolean = false) {
        if (minutes <= 0) return
        val end = w.minutes
        val start = (end - minutes).coerceAtLeast(0)
        fun ticks(every: Int) = end / every - start / every
        add(w, MAKAN, -ticks(30))
        add(w, MINUM, -ticks(THIRST_EVERY))
        if (atHome) {
            // Resting in your room: tiredness and stress ease off, but rest is not sleep.
            if (get(w, ENERGI) < 60) add(w, ENERGI, ticks(30))
            // Rest calms you only so far; above that it takes friends, fun or a nice place.
            if (get(w, WARAS) < CALM) add(w, WARAS, minOf(ticks(60), CALM - get(w, WARAS)))
        } else {
            // Out and about wears you down slowly; trips and work cost the rest.
            add(w, ENERGI, -ticks(45))
            if (working) add(w, WARAS, -ticks(60))
            // Out in the rain (on the way, or in a place with no roof) dampens the mood; a kafe or the mall keeps you dry.
            else if (w.has("hujan") && !sheltered && (w.bag[UMBRELLA] ?: 0) <= 0) add(w, WARAS, -ticks(60))
        }
        // A good mood fades back toward calm on its own; it takes fun and friends to keep it up.
        // Above GLAD it fades twice as fast, so even a day full of fun rarely touches 100.
        if (get(w, WARAS) > GLAD) add(w, WARAS, -minOf(ticks(FADE_EVERY), get(w, WARAS) - GLAD))
        if (get(w, WARAS) > CALM) add(w, WARAS, -minOf(ticks(FADE_EVERY), get(w, WARAS) - CALM))
        // An empty stomach or no water wears the body down.
        if (get(w, MAKAN) == 0) hurt(w, "lapar", ticks(30))
        if (get(w, MINUM) == 0) hurt(w, "haus", ticks(30))
        // Running on empty, or worn out in mind, wears the body down too, slowly.
        if (get(w, ENERGI) < TIRED) hurt(w, "lelah", ticks(120))
        else if (get(w, WARAS) < LOW) hurt(w, "penat", ticks(120))
    }

    /** A night's sleep: energy back, a little hungrier and thirstier, calmer; a fed body heals. */
    fun sleep(w: World) {
        set(w, ENERGI, maxOf(get(w, ENERGI), 85))
        val fed = get(w, MAKAN) >= 20 && get(w, MINUM) >= 20
        add(w, MAKAN, -8)
        add(w, MINUM, -10)
        // A night's sleep settles the mind toward calm, from either side.
        if (get(w, WARAS) < CALM) add(w, WARAS, minOf(6, CALM - get(w, WARAS)))
        else add(w, WARAS, -minOf(6, get(w, WARAS) - CALM))
        if (fed) add(w, SEHAT, 3) else hurt(w, "tidur_lapar", 3)
    }

    /**
     * Lower Kesehatan by [n] for a reason, and keep today's total per reason, so the end-of-day card
     * and the IGD nurse can say why it fell ("12 dari perut kosong"). Reasons: lapar, haus, lelah,
     * penat, tidur_lapar, basi, flu, hujan.
     */
    fun hurt(w: World, cause: String, n: Int) {
        if (n <= 0) return
        val before = get(w, SEHAT)
        add(w, SEHAT, -n)
        val lost = before - get(w, SEHAT)
        if (lost > 0) w.vars[FELL + cause] = w.v(FELL + cause) + lost
    }
    const val FELL = "sehat_turun_"
    /** Today's falls in Kesehatan, biggest first: (reason, points). */
    fun hurts(w: World): List<Pair<String, Int>> = w.vars.filterKeys { it.startsWith(FELL) }.map { it.key.removePrefix(FELL) to it.value }.filter { it.second > 0 }.sortedByDescending { it.second }
    val HURT_NAMES = mapOf("lapar" to "perut kosong", "haus" to "kurang minum", "lelah" to "kelelahan", "penat" to "pikiran penat",
        "tidur_lapar" to "tidur dengan perut kosong", "basi" to "makanan basi", "flu" to "flu")
    /** "Kesehatan turun 18 hari ini: 12 dari perut kosong, 6 dari kelelahan.", or null. */
    fun hurtLine(w: World): String? {
        val h = hurts(w); if (h.isEmpty()) return null
        return "Kesehatan turun ${h.sumOf { it.second }} hari ini: " + h.joinToString(", ") { "${it.second} dari ${HURT_NAMES[it.first] ?: it.first}" } + "."
    }

    /** The extra cost of a job of [minutes] (on top of the time passing). */
    fun work(w: World, minutes: Int) {
        add(w, ENERGI, -(minutes / 20))
        add(w, WARAS, -(minutes / 30))
    }

    // ---------------------------------------------------------------- travel

    /** Energy a trip of [minutes] on the road costs: about one point per 8 minutes, at least 2. */
    fun travelEnergy(minutes: Int): Int = maxOf(2, minutes / 8)

    /** Sanity a long trip costs: one point per 25 minutes on the road, only for trips of 30 minutes or more. */
    fun tripStress(minutes: Int): Int = if (minutes >= 30) minutes / 25 else 0

    /** A quarrel or broken promise with a contact ([add] < 0 closeness) weighs on your mind. */
    fun upset(w: World, contact: String, add: Int) {
        if (add < 0 && Content.contact(contact) != null) add(w, WARAS, HURT * add)
    }

    /** Why the trip to [p] can't be made now, or null. Home and nearby places are always in reach. */
    fun travelReason(w: World, p: Place, minutes: Int = p.travel): String? {
        // Going home is always possible, however tired (you get there slowly).
        if (p.id == w.location || minutes <= NEAR || p.id == "rumah") return null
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
        if (get(w, SEHAT) <= 10) out += "Kesehatanmu hampir habis. Kalau sampai 0, kamu pingsan, kehilangan sisa hari ini, dan dibawa ke IGD. Biayanya sepersepuluh uangmu, ${Kos.rp(Pingsan.MIN_COST)} sampai ${Kos.rp(Pingsan.COST)}."
        else if (get(w, SEHAT) < 30) out += "Badanmu kurang sehat. Makan, minum, dan tidur yang cukup. Kalau Kesehatan habis, kamu pingsan."
        if (get(w, ENERGI) < TIRED) out += "Energimu hampir habis. Kamu tak kuat bekerja atau pergi jauh."
        else if (get(w, ENERGI) < LOW) out += "Kamu mulai lelah."
        if (get(w, MAKAN) == 0) out += "Kamu kelaparan. Kesehatanmu turun pelan-pelan."
        else if (get(w, MAKAN) < 20) out += Puasa.hungerLine(w) ?: "Perutmu keroncongan. Cari makan."
        if (get(w, MINUM) == 0) out += "Kamu kehausan. Kesehatanmu turun pelan-pelan."
        else if (get(w, MINUM) < 20) out += Puasa.thirstLine(w) ?: "Kamu haus. Cari minum."
        if (get(w, WARAS) < LOW) out += "Pikiranmu penat. Istirahat di rumah atau cari hiburan."
        return out
    }

    /** What lowers a bar. */
    val LOWERS = mapOf(
        SEHAT to "Turun kalau makan atau minum habis, saat energi hampir habis atau pikiran penat, dan saat tidur dengan perut kosong.",
        MAKAN to "Turun 1 tiap 30 menit, dan sedikit saat tidur.",
        MINUM to "Turun 1 tiap 40 menit, dan sedikit saat tidur.",
        ENERGI to "Turun pelan saat di luar rumah, lebih banyak saat bekerja, bepergian jauh, latihan di gym, atau bersih-bersih kamar.",
        WARAS to "Turun saat bekerja, bepergian jauh, kehujanan di luar, bertengkar, atau ingkar janji. Di atas 70, suasana hati pelan-pelan kembali biasa.",
    )

    /** How to raise a bar. */
    val RAISES = mapOf(
        SEHAT to "Naik saat tidur dengan perut terisi.",
        MAKAN to "Beli makanan, atau masak di rumah.",
        MINUM to "Beli minuman, atau minum air putih di rumah.",
        ENERGI to "Tidur malam memulihkan energi. Tidur siang di aplikasi Rumah (11.00 sampai 16.00) memberi +25. Mandi dan nonton TV menambah sedikit.",
        WARAS to "Istirahat dan tidur (sampai 70). Lebih dari itu: nonton TV, main konsol, kamar yang bersih, latihan, tempat yang indah, dan waktu bersama teman. Di atas 80 hasilnya tinggal separuh, di atas 90 seperempat.",
    )

    /** Simple things you can do in your room, so food and water never run out for good. */
    class HomeAction(val label: String, val desc: String, val price: Long, val effects: List<Effect>)

    val HOME_ACTIONS = listOf(
        HomeAction("Minum air putih", "+20 minum · 5 menit", 0, listOf(Effect.Need(MINUM, 20), Effect.Time(5))),
        HomeAction("Masak mi instan", "+20 makan, -1 sehat · 20 menit · Rp 4.000", 4_000,
            listOf(Effect.Money(-4_000, "Mi instan"), Effect.Need(MAKAN, 20), Effect.Need(SEHAT, -1), Effect.Time(20))),
    )

    /** Whether [a] can be done now: at home, with enough money, before the story ends. */
    fun canDo(w: World, a: HomeAction): Boolean = w.location == "rumah" && !Kos.lockedOut(w) && w.money >= a.price && w.ending == null
}
