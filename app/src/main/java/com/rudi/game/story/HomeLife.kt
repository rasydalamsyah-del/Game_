package com.rudi.game.story

/**
 * Things to do with your time: at home (the Rumah app) and at the gym. Each takes
 * game time and moves the need bars. Rest and fun bring energy and sanity back,
 * chores and exercise spend energy for something else. Some can be done once a
 * day, some once per part of the day, some need an item from the bag.
 */
object HomeLife {

    /**
     * [place] is where it can be done; [from]..[until] the clock window (minutes),
     * [perDay]/[perSlot] how often; [needs] an item from the bag it uses up ([keeps]
     * when the item stays, like the game console).
     */
    class Activity(
        val id: String, val label: String, val desc: String, val minutes: Int,
        val effects: List<Effect>, val place: String = "rumah", val price: Long = 0,
        val from: Int = 0, val until: Int = 24 * 60, val perDay: Boolean = false, val perSlot: Boolean = false,
        val needs: String? = null, val keeps: Boolean = false,
        /** Offered only while this holds (days and flags; the clock is [from]..[until]). */
        val cond: Cond? = null,
        /** Extra effects that count toward something (see Lomba). */
        val counts: String? = null,
    )

    private fun n(name: String, add: Int) = Effect.Need(name, add)

    val all = listOf(
        Activity("minum", "Minum air putih", "Minum +20", 5, listOf(n(Needs.MINUM, 20))),
        Activity("masak", "Masak di rumah", "Makan +45, Waras +3, Energi -4. Pakai 1 bahan masakan", 45,
            listOf(n(Needs.MAKAN, 45), n(Needs.WARAS, 3), n(Needs.ENERGI, -4)), needs = "bahan_masak"),
        // Rice Ibu sent from home: a plain meal that costs nothing, so an empty wallet never means an empty stomach.
        Activity("nasi", "Masak nasi dari beras Ibu", "Makan +25, Energi -2. Pakai 1 beras kiriman Ibu · gratis", 30,
            listOf(n(Needs.MAKAN, 25), n(Needs.ENERGI, -2)), needs = "beras"),
        // The same packet as in the shops: same price, same food, same small cost to health.
        Activity("mi", "Masak mi instan", "Makan +20, Sehat -1 · Rp 4.000", 20, listOf(Effect.Money(-4_000, "Mi instan"), n(Needs.MAKAN, 20), n(Needs.SEHAT, -1)), price = 4_000),
        Activity("tidur_siang", "Tidur siang", "Energi +25, Waras +3 · antara 11.00 dan 16.00, sekali sehari", 90,
            listOf(n(Needs.ENERGI, 25), n(Needs.WARAS, 3)), from = 11 * 60, until = 16 * 60, perDay = true),
        Activity("mandi", "Mandi", "Sehat +4, Waras +4, Energi +3 pada dua mandi pertama sehari, sesudahnya Waras +2 · sekali tiap bagian hari", 15,
            listOf(n(Needs.SEHAT, 4), n(Needs.WARAS, 4), n(Needs.ENERGI, 3)), perSlot = true),
        Activity("tv", "Nonton TV", "Waras +8, Energi +3 · sekali tiap bagian hari", 60, listOf(n(Needs.WARAS, 8), n(Needs.ENERGI, 3)), perSlot = true),
        Activity("konsol", "Main konsol game", "Waras +15, Energi -3 · perlu konsol di Tas, sekali sehari", 60,
            listOf(n(Needs.WARAS, 15), n(Needs.ENERGI, -3)), perDay = true, needs = "konsol", keeps = true),
        Activity("bersih", "Bersihkan kamar", "Energi -10, Waras +10 · kamar rapi lagi untuk tiga hari · sekali sehari", 60,
            listOf(n(Needs.ENERGI, -10), n(Needs.WARAS, 10)), perDay = true),
        // Gym Raga charges a day ticket at the desk; Fisik +2 a visit (UKM Futsal, once a week, gives +4).
        Activity("latihan", "Latihan di gym", "Fisik +2, Energi -12, Sehat +6, Waras +6 · tiket harian Rp 15.000 · sekali sehari", 60,
            listOf(Effect.Money(-15_000, "Tiket harian Gym Raga"), n(Needs.ENERGI, -12), n(Needs.SEHAT, 6), n(Needs.WARAS, 6)), place = "gym", price = 15_000, perDay = true),
        // Bioskop Lentera: a ticket at the counter, this week's film (it changes every Friday).
        Activity("nonton", "Nonton film di Bioskop Lentera", "Waras +20, Energi -4 · tiket di loket Rp 35.000 · 2 jam · film baru tiap Jumat", 120,
            listOf(Effect.Money(-35_000, "Tiket di loket Bioskop Lentera"), n(Needs.WARAS, 20), n(Needs.ENERGI, -4)), place = "bioskop", price = 35_000,
            from = 12 * 60, until = 21 * 60, perDay = true),
        // A quiet moment in the mosque or the church, whoever you are (the game doesn't ask).
        Activity("tenang_masjid", "Duduk tenang sejenak", "Waras +5 · 20 menit di serambi yang sejuk · sekali sehari", 20,
            listOf(n(Needs.WARAS, 5)), place = "masjid", perDay = true),
        Activity("tenang_gereja", "Duduk tenang sejenak", "Waras +5 · 20 menit di bangku kayu yang sunyi · sekali sehari", 20,
            listOf(n(Needs.WARAS, 5)), place = "gereja", perDay = true),
        // A shower in the park or on the beach: a roof to wait under instead of the usual walk.
        Activity("berteduh_taman", "Berteduh di gazebo", "Waras +4 · mendengar hujan di atap gazebo · saat hujan, sekali sehari", 30,
            listOf(n(Needs.WARAS, 4)), place = "taman", perDay = true, cond = Cond(all = setOf("hujan"))),
        Activity("berteduh_pantai", "Berteduh di warung pantai", "Waras +4, Minum +10 · teh hangat sambil melihat hujan di laut · Rp 5.000 · saat hujan, sekali sehari", 30,
            listOf(Effect.Money(-5_000, "Teh hangat di warung pantai"), n(Needs.WARAS, 4), n(Needs.MINUM, 10)), place = "pantai", price = 5_000, perDay = true, cond = Cond(all = setOf("hujan"))),
        // Semester four (Lomba.kt): afternoons that count toward the election and the essay.
        Activity("kampanye", "Kampanye himpunan", "Sosial +2, Energi -8 · menyapa mahasiswa bersama Fikri · mulai 13.00 sampai 17.30 (kampus tutup 19.00), sekali sehari", 90,
            listOf(Effect.Var(Campus.SOSIAL, 2), n(Needs.ENERGI, -8)), place = "kantor", from = 13 * 60, until = 17 * 60 + 30, perDay = true,
            cond = Cond(dayFrom = 424, dayTo = 433, all = setOf("calon_ketua")), counts = Lomba.KAMPANYE),
        Activity("naskah", "Menulis naskah lomba di perpustakaan", "Akademik +1, Energi -10 · bersama Putri dan Nayla · mulai 13.00 sampai 17.00 (kampus tutup 19.00), sekali sehari", 120,
            listOf(Effect.Var(Campus.AKADEMIK, 1), n(Needs.ENERGI, -10)), place = "kantor", from = 13 * 60, until = 17 * 60, perDay = true,
            cond = Cond(dayFrom = 437, dayTo = 448, all = setOf("lomba_karya_tulis"), none = setOf(Lomba.SENT)), counts = Lomba.NASKAH),
        // Year four (Skripsi.kt): afternoons of thesis writing; eight make a whole draft. Open until the defence, however late.
        Activity("skripsi", "Menulis skripsi di perpustakaan", "Akademik +1, Energi -10, Waras -2 · satu bagian naskah · 13.00 sampai 20.00, sekali sehari", 150,
            listOf(Effect.Var(Campus.AKADEMIK, 1), n(Needs.ENERGI, -10), n(Needs.WARAS, -2)), place = "kantor", from = 13 * 60, until = 20 * 60, perDay = true,
            cond = Cond(dayFrom = 983, all = setOf("proposal_diterima"), none = setOf("sidang_selesai")), counts = Skripsi.SESI),
        // Ramadan (Engine.RAMADAN): sahur before dawn, takjil at the mosque's market, breaking the fast together.
        Activity("sahur", "Sahur", "Makan +30, Minum +20 · sebelum subuh, 03.00 sampai 04.45", 30,
            listOf(n(Needs.MAKAN, 30), n(Needs.MINUM, 20)), from = 3 * 60, until = 4 * 60 + 45, perDay = true,
            cond = Cond(all = setOf(Engine.RAMADAN))),
        Activity("puasa", "Niat puasa hari ini", "Tahan makan dan minum dari subuh ${World.clockText(Puasa.SUBUH)} sampai magrib ${World.clockText(Puasa.MAGRIB)} · Waras +${Puasa.CALM} bila tuntas · boleh juga tidak puasa", 1,
            listOf(Effect.Flag(Puasa.FLAG)), from = 3 * 60, until = 8 * 60, perDay = true,
            cond = Cond(all = setOf(Engine.RAMADAN), none = setOf(Puasa.FLAG, Puasa.DONE, Puasa.BROKEN, Puasa.ATE))),
        // Outside Ramadan, days broken because of illness are made up one at a time (Puasa.MAKE_UP).
        Activity("puasa_ganti", "Niat puasa ganti hari ini", "Mengganti satu hari puasa yang batal karena sakit · subuh ${World.clockText(Puasa.SUBUH)} sampai magrib ${World.clockText(Puasa.MAGRIB)} · boleh kapan saja di luar Ramadan", 1,
            listOf(Effect.Flag(Puasa.FLAG), Effect.Flag(Puasa.GANTI)), from = 3 * 60, until = 8 * 60, perDay = true,
            cond = Cond(minVar = Puasa.MAKE_UP to 1, none = setOf(Engine.RAMADAN, Puasa.FLAG, Puasa.DONE, Puasa.BROKEN, Puasa.ATE))),
        Activity("alarm_sahur_on", "Pasang alarm sahur", "Selama Ramadan kamu bangun pukul 03.30 untuk sahur, lalu bisa tidur lagi", 1,
            listOf(Effect.Flag(Engine.ALARM_SAHUR)), cond = Cond(all = setOf(Engine.RAMADAN_NIGHTS), none = setOf(Engine.ALARM_SAHUR))),
        Activity("alarm_sahur_off", "Matikan alarm sahur", "Tidur sampai pukul 07.00 seperti biasa", 1,
            emptyList(), cond = Cond(all = setOf(Engine.RAMADAN_NIGHTS, Engine.ALARM_SAHUR))),
        Activity("tidur_lagi", "Tidur lagi sampai pagi", "Energi +10 · setelah sahur, sampai sekitar pukul 07.00", 200,
            listOf(n(Needs.ENERGI, 10)), from = 3 * 60, until = 5 * 60 + 30, perDay = true, cond = Cond(all = setOf(Engine.RAMADAN))),
        // Salsa's call in the morning (Kejadian "bukber_grup"): the evening happens here, not on the phone.
        Activity("bukber_dadakan", "Bukber dadakan bersama teman sekelas", "Makan +30, Minum +25, Waras +8 · Rp 30.000 · 17.00 sampai 19.30", 90,
            listOf(Effect.Money(-30_000, "Bukber di Warung Bu Sri"), n(Needs.MAKAN, 30), n(Needs.MINUM, 25), n(Needs.WARAS, 8), Effect.Var("salsa", 1), Effect.Var("gilang", 1), Effect.Flag(Kejadian.BERBUKA)),
            place = "warung", price = 30_000, from = 17 * 60, until = 19 * 60 + 30, perDay = true, cond = Cond(all = setOf(Kejadian.BUKBER), none = setOf(Kejadian.BERBUKA))),
        // Bought before magrib, eaten at magrib: it goes into the bag (Catalog "takjil").
        Activity("takjil", "Beli takjil di pasar takjil", "Kolak, gorengan dan es buah untuk berbuka, masuk Tas · Rp 15.000 · 15.30 sampai 18.30", 30,
            listOf(Effect.Money(-15_000, "Takjil di pasar takjil"), Effect.Item("takjil", 1)), place = "masjid", price = 15_000,
            from = 15 * 60 + 30, until = 18 * 60 + 30, perDay = true, cond = Cond(all = setOf(Engine.RAMADAN))),
        Activity("buka_puasa", "Buka puasa bersama di masjid", "Makan +25, Minum +30, Waras +5 · gratis · saat azan magrib, 17.45 sampai 19.30", 45,
            listOf(n(Needs.MAKAN, 25), n(Needs.MINUM, 30), n(Needs.WARAS, 5), Effect.Flag(Kejadian.BERBUKA)), place = "masjid",
            from = 17 * 60 + 45, until = 19 * 60 + 30, perDay = true, cond = Cond(all = setOf(Engine.RAMADAN), none = setOf(Kejadian.BERBUKA))),
        Activity("igd", "Periksa di IGD", "Sehat +30, Waras +2 · Rp 75.000 · sekali sehari", 60,
            listOf(Effect.Money(-75_000, "Periksa di IGD"), n(Needs.SEHAT, 30), n(Needs.WARAS, 2)), place = "rumah_sakit", price = 75_000, perDay = true),
    )

    fun at(place: String) = all.filter { it.place == place }

    /** The film at Bioskop Lentera this week (a new one each Friday): titles made up for the town. */
    fun film(day: Int): String = listOf("Layang-Layang di Atas Dermaga", "Kopi Terakhir di Stasiun", "Lima Hari Musim Hujan", "Rumah di Ujung Rel",
        "Surat untuk Mercusuar", "Pasar Malam Kota Kecil", "Nelayan yang Pulang", "Bintang di Atap Kos")[((day + 1) / 7).mod(8)]

    /** Whether [a] is on offer at all today (a campaign afternoon only during the campaign). */
    fun offered(w: World, a: Activity): Boolean = a.cond?.copy(from = 0, until = 24 * 60, slots = emptySet())?.ok(w) ?: true

    private fun key(w: World, a: Activity) = "aksi_${a.id}@${w.day}" + if (a.perSlot) "_" + w.slot.name else ""

    /** Why [a] can't be done right now, or null when it can. */
    fun blocked(e: Engine, a: Activity): String? {
        val w = e.w
        val placeName = Content.places.firstOrNull { it.id == a.place }?.name ?: a.place
        return when {
            w.ending != null -> "Cerita sudah selesai."
            !offered(w, a) -> "Tidak ada hari ini."
            w.location != a.place -> "Hanya bisa di $placeName."
            a.place == "rumah" && Kos.lockedOut(w) -> "Pintu kos terkunci sampai pagi."
            a.place != "rumah" && !e.placeOpen(Content.place(a.place)) -> "$placeName sedang tutup."
            w.minutes < a.from -> "Bisa mulai pukul ${World.clockText(a.from)}."
            w.minutes >= a.until -> "Sudah lewat. Hanya sampai pukul ${World.clockText(a.until)}."
            w.minutes + a.minutes > 23 * 60 + 59 -> "Sudah terlalu malam."
            w.has(key(w, a)) -> if (!a.perSlot) "Sudah hari ini. Besok lagi."
                else Slot.values().getOrNull(w.slot.ordinal + 1)?.let { "Sudah tadi. Bisa lagi mulai pukul ${World.clockText(it.start)}." } ?: "Sudah tadi. Bisa lagi besok pagi."
            a.needs != null && (w.bag[a.needs] ?: 0) <= 0 -> "Perlu ${(Catalog.item(a.needs)?.name ?: a.needs).lowercase()} di Tas."
            w.money < a.price -> "Uangmu tidak cukup."
            a.effects.any { it is Effect.Need && it.name == Needs.ENERGI && it.add < 0 && Needs.get(w, Needs.ENERGI) + it.add < 0 } -> "Kamu terlalu lelah."
            else -> null
        }
    }

    /** Do [a]: time passes, the bars move, the item is used. Returns a short line, or null if it can't be done. */
    fun doIt(e: Engine, a: Activity): String? {
        if (blocked(e, a) != null) return null
        val w = e.w
        if (a.perDay || a.perSlot) w.flags += key(w, a)
        if (a.needs != null && !a.keeps) e.apply(listOf(Effect.Item(a.needs, -1)))
        // The room: tidy for three days after a clean, then rest at home lifts the mind only half as much.
        if (a.place == "rumah" && CLEANED !in w.vars) w.vars[CLEANED] = w.day
        val untidy = a.place == "rumah" && a.id != "bersih" && messy(w)
        // Only the first two baths of a day do the body good; the rest just feel nice.
        if (a.id == "mandi") { if (w.v(BATH_DAY) != w.day) { w.vars[BATH_DAY] = w.day; w.vars[BATHS] = 0 }; w.vars[BATHS] = w.v(BATHS) + 1 }
        val effects = if (a.id == "mandi" && w.v(BATHS) > 2) listOf(n(Needs.WARAS, 2)) else a.effects
        e.apply(if (!untidy) effects else effects.map { if (it is Effect.Need && it.name == Needs.WARAS && it.add > 0) n(Needs.WARAS, (it.add + 1) / 2) else it })
        if (a.id == "bersih") w.vars[CLEANED] = w.day
        if (a.id == "latihan") Campus.raise(w, Campus.FISIK, 2)
        if (a.id == "alarm_sahur_off") w.flags -= Engine.ALARM_SAHUR
        a.counts?.let { w.vars[it] = w.v(it) + 1 }
        e.advance(a.minutes)
        e.refresh()
        val line = when (a.id) {
            "tidur_siang" -> "Tidur siang yang nyenyak. Energimu pulih."
            "masak" -> "Masakanmu sederhana tapi enak, dan lebih hemat."
            "bersih" -> "Kamarmu rapi lagi. Rasanya lega."
            "latihan" -> "Badan pegal, tapi pikiran segar."
            "nonton" -> "Kamu menonton \"${film(w.day)}\". Lampu bioskop menyala lagi, dan kamu keluar sambil tersenyum."
            "berteduh_taman" -> "Kamu duduk di gazebo taman. Hujan memukul atap seng pelan-pelan, dan kolam di tengah taman penuh lingkaran kecil."
            "berteduh_pantai" -> "Teh hangat di bangku kayu warung pantai. Hujan turun di laut, dan garis cakrawala hilang jadi abu-abu."
            "tenang_masjid" -> "Kamu duduk di serambi masjid. Angin dari halaman membuat pikiranmu pelan lagi."
            "tenang_gereja" -> "Kamu duduk di bangku kayu paling belakang. Cahaya dari kaca jendela jatuh di lantai."
            "kampanye" -> "Kalian menempel poster dan menyapa kelas-kelas. Fikri mencatat siapa yang tertarik. Sudah ${w.v(Lomba.KAMPANYE)} sore berkampanye."
            "naskah" -> "Dua jam di perpustakaan. Naskahnya bertambah beberapa halaman. Sudah ${w.v(Lomba.NASKAH)} sore menulis."
            "alarm_sahur_on" -> "Alarm sahur terpasang. Selama Ramadan kamu bangun pukul 03.30."
            "alarm_sahur_off" -> "Alarm sahur dimatikan."
            "tidur_lagi" -> "Kamu tidur lagi sampai matahari naik."
            "sahur" -> "Nasi, telur dan teh hangat sebelum imsak pukul ${World.clockText(Puasa.IMSAK)}. Kos masih gelap, tapi dari jauh terdengar orang membangunkan sahur."
            "bukber_dadakan" -> "Es teh, ayam bakar dan obrolan sampai azan isya. Gilang menghabiskan dua porsi, Salsa memotret semua piring."
            "takjil" -> "Kolak pisang, dua gorengan dan es buah dibungkus plastik, masuk Tas untuk berbuka. Lapak-lapak penuh orang yang menunggu azan."
            "puasa_ganti" -> "Bismillah. Kamu berniat puasa ganti hari ini, sampai azan magrib pukul ${World.clockText(Puasa.MAGRIB)}. Utangmu ${w.v(Puasa.MAKE_UP)} hari."
            "puasa" -> "Bismillah. Kamu berniat puasa hari ini, sampai azan magrib pukul ${World.clockText(Puasa.MAGRIB)}."
            "buka_puasa" -> "Azan magrib. Kurma, teh manis dan nasi kotak dibagikan di serambi masjid, dan kamu duduk di antara tetangga yang belum kamu kenal namanya."
            "skripsi" -> "Satu bagian skripsimu selesai. Naskahnya makin tebal, dan kopimu makin dingin."
            "igd" -> "Dokter jaga memeriksamu dan memberi vitamin. Kata dokter, kamu cuma perlu makan dan tidur yang cukup."
            "tv" -> "Acara TV-nya lumayan menghibur."
            "konsol" -> "Satu jam main game. Pikiranmu lebih ringan."
            "mandi" -> if (w.v(BATHS) > 2) "Segar setelah mandi, walau sudah mandi dua kali hari ini." else "Segar setelah mandi."
            else -> "Selesai."
        }
        return if (untidy && effects.any { it is Effect.Need && it.name == Needs.WARAS && it.add > 0 }) "$line Kamarmu mulai berantakan, jadi istirahatnya kurang terasa. Bersihkan kamar dulu." else line
    }

    const val CLEANED = "kamar_dibersihkan_hari"
    private const val BATH_DAY = "mandi_hari"
    private const val BATHS = "mandi_kali"

    /** Three days or more since the room was last cleaned. */
    fun messy(w: World): Boolean = CLEANED in w.vars && w.day - w.v(CLEANED) >= 3
}
