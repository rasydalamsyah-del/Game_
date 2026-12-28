package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * The town keeps living after Bab 1: news, the neighbourhood forum and Jendela posts for every
 * chapter of the first two years; birthdays from everyone's profile (Tanggal.birthdays); and the
 * holidays of the calendar (Tanggal.holidays): Hari Kemerdekaan, Natal, Tahun Baru, Ramadan and
 * Idulfitri, with the trip home for Lebaran.
 */
object KotaHidup {
    private val LIFE = setOf(Life.DONE)
    private val R1 get() = Tanggal.ramadans[0]
    private val R2 get() = Tanggal.ramadans[1]
    /** Calendar holidays as game days (Tanggal): 17 August of the first year, and the two first New Year's Eves. */
    private val MERDEKA_1 get() = Tanggal.dayOf(17, 8, 0)
    private val EVE_1 get() = Tanggal.dayOf(31, 12, 0)
    private val EVE_2 get() = Tanggal.dayOf(31, 12, 1)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    // ------------------------------------------------------------- birthdays

    /** Names as the chats show them (kept here so this file needs nothing from Content). */
    private val NAMES = mapOf("ibu" to "Ibu", "ayah" to "Ayah", "aira" to "{lead}", "bima" to "Bima", "seno" to "Pak Seno", "nayla" to "Nayla",
        "fikri" to "Fikri", "gilang" to "Gilang", "salsa" to "Salsa", "reza" to "Reza", "putri" to "Putri")

    /** What each person (or the one who reminds you) says on the day. */
    private fun birthday(who: String, day: Int): Beat? {
        val id = "ultah_${who}_$day"
        val wish = Reply("Selamat ulang tahun! Semoga tahun ini baik sama kamu.", listOf(friend(who, 2), flag("ucap_$who")))
        // After the written years everyone lives further apart; one more line says so.
        val late = day > Life.WRITTEN_DAYS
        val farLine = when (who) {
            "nadia" -> "Tahun ini aku hampir setinggi Kakak. Hampir"
            "ibu", "ayah" -> "Kakak sekarang sibuk kerja, jadi kita rayakan lewat sini dulu"
            in setOf("seno", "nayla", "fikri", "gilang", "salsa", "reza", "putri") -> "Kelas kita sudah ke mana-mana, tapi grup ini tetap hidup"
            else -> "Sudah lama kita tidak ketemu. Semoga kerjamu lancar"
        }
        fun personal(vararg lines: String, back: List<String>) = Beat(id, who, d(day, 8), lines.map { t(it) } + (if (late) listOf(t(farLine)) else emptyList()),
            listOf(wish.copy(answer = back.map { t(it) }), Reply("Wah, selamat ya. Traktirannya kapan?", listOf(friend(who, 1)), back.map { t(it) })))
        fun group(thread: String, by: String, line: String, back: List<String>, answeredBy: String = who) = Beat(id, thread, d(day, 7, 30), listOf(g(by, line), g(by, "Ayo ramaikan!")) + (if (late) listOf(g(by, farLine)) else emptyList()),
            listOf(Reply("Selamat ulang tahun, ${NAMES[who] ?: who}!", listOf(friend(who, 2), flag("ucap_$who")), back.map { g(answeredBy, it) })))
        return when (who) {
            "aira" -> personal("Hari ini aku ulang tahun", "Rencanaku sederhana: lihat senja dari atap kos, sambil ingat bukit kita",
                back = listOf("Makasih, {nama}. Kamu yang pertama ucapkan", "Aku simpan ucapan ini"))
            "bima" -> personal("Hari ini aku resmi tambah tua", "Kue bentuk bola mana kue bentuk bola",
                back = listOf("Hahaha makasih!", "Nanti malam futsal, aku yang traktir es teh"))
            "dita" -> personal("Hari ini aku ulang tahun!", "Rencananya nonton dua film sekaligus di Bioskop Lentera, seperti biasa",
                back = listOf("Makasih, adik tingkat kesayangan", "Nanti aku bawakan kue ke ruang TU"))
            "damar" -> personal("Hari ini aku ulang tahun", "Bapak masak nasi kuning. Makan bareng di bengkel nanti malam kalau sempat",
                back = listOf("Makasih, kawan sebangku", "Bapak titip salam"))
            "wulan" -> personal("Hari ini ulang tahunku", "Aku mau menanam bibit cabai di pot depan kos. Biar ada yang tumbuh tiap tahun",
                back = listOf("Makasih!", "Nanti kalau berbuah, cabainya buat kamu"))
            "nadia" -> personal("Kak! Hari ini aku ulang tahun lagi", "Tahun lalu aku minta hadiah buatan sendiri. Tahun ini aku yang bikin, buat Kakak",
                back = listOf("Makasih, Kak", "Hadiahnya aku kirim lewat pos. Jangan diintip dulu"))
            "ibu" -> group("grup_keluarga", "nadia", "Hari ini Ibu ulang tahun!", listOf("Makasih, Nak. Hadiah Ibu cuma satu: kamu sehat", "Jangan lupa makan"))
            "ayah" -> group("grup_keluarga", "nadia", "Hari ini Ayah ulang tahun! Ayah pura-pura lupa", listOf("Terima kasih.", "Ayah ingat kok. Ayah cuma malu."))
            "seno" -> if (!late && Campus.weekday(day) >= 0 && Campus.inLectures(day))
                group("grup_kelas", "fikri", "Teman-teman, hari ini Pak Seno ulang tahun. Kita bawakan kue ke kelas?", listOf("Aku sudah pesan kue di Kafe Lentera", "Nanti kita kasih sebelum kelas Pak Seno"), answeredBy = "fikri")
            else group("grup_kelas", "fikri", "Teman-teman, hari ini Pak Seno ulang tahun. Kita kirim ucapan ke beliau bareng-bareng?", listOf("Aku rangkum ucapan kalian jadi satu pesan", "Nanti aku kirim atas nama kelas kita"), answeredBy = "fikri")
            "nayla" -> group("grup_kelas", "salsa", "Hari ini Nayla ulang tahun! Dia pasti malu, jadi ramaikan pelan-pelan", listOf("Aduh, makasih...", "Jangan dirayakan ramai-ramai ya"))
            "fikri" -> group("grup_kelas", "gilang", "Hari ini ketua kelas kita ulang tahun!", listOf("Makasih semuanya", "Malam ini teh gratis di warung ibuku"))
            "gilang" -> group("grup_kelas", "reza", "Hari ini Gilang ulang tahun. Dan ini bukan lelucon 1 April", listOf("BUKAN LELUCON", "Makasih semuanya hahaha"))
            "salsa" -> group("grup_kelas", "putri", "Hari ini Salsa ulang tahun. Sekali-sekali kita yang memotret dia", listOf("Makasih!!", "Oke, hari ini aku mau difoto. Sekali saja"))
            "reza" -> group("grup_kelas", "salsa", "Hari ini Reza ulang tahun!", listOf("Makasih", "Nanti aku nyanyikan satu lagu di kafe"))
            "putri" -> group("grup_kelas", "nayla", "Hari ini Putri ulang tahun", listOf("Makasih. Aku lebih senang dikasih buku, kalau ada yang tanya", "Hehe"))
            else -> null
        }
    }

    private val birthdayBeats: List<Beat> = Tanggal.birthdays.flatMap { (who, date, month) ->
        Tanggal.daysOn(date, month, from = World.LAST_DAY + 1, to = Life.LIVED_DAYS)
            .filter { !(who == "nadia" && it == ChatBab7.NADIA_BDAY) }   // Nadia's first one is Bab 8's (ChatBab7)
            .mapNotNull { birthday(who, it) }
    }

    // ------------------------------------------------------------- holidays

    private val holidayBeats = listOf(
        // Ramadan begins (Tanggal.ramadans: day 207 in year one).
        Beat("ramadan_1", "grup_keluarga", d(R1.start - 1, 19), listOf(
            g("ibu", "Besok mulai puasa, Nak. Sahur jangan sampai kelewat"),
            g("ayah", "Ayah melaut setelah tarawih. Doakan ombaknya tenang."),
            g("nadia", "Aku mau puasa penuh tahun ini. Kakak juga ya"),
        ), listOf(
            Reply("Iya, Bu. Mohon maaf lahir batin sebelum puasa.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ibu", "Sama-sama, Nak"), g("nadia", "Kalau buka puasa sendirian, video call ya"))),
        )),
        // Lebaran: Ibu asks you home.
        Beat("lebaran_ajak", "grup_keluarga", d(R1.lebaran - 10, 19), listOf(
            g("ibu", "Nak, kampusmu libur Lebaran {tg:${R1.holiday.first}} sampai {tg:${R1.holiday.last}} kan?"),
            g("ibu", "Pulang ya. Ibu masak opor dan ketupat"),
            g("nadia", "Takbiran di dermaga, Kak! Ada lomba bedug"),
        ), listOf(
            Reply("Pulang, Bu. Aku naik kereta pagi {tgl:${R1.lebaran - 1}}.", listOf(friend("ibu", 2), flag("mudik_lebaran")), listOf(g("ibu", "Alhamdulillah"), g("ayah", "Ayah jemput di stasiun."))),
            Reply("Maaf, Bu. Tiketnya habis dan aku ada sif kerja. Aku telepon pagi Lebaran ya.", listOf(friend("ibu", 1), flag("lebaran_kota")), listOf(g("ibu", "Ya sudah, Nak. Yang penting sehat"), g("nadia", "Nanti aku kirim foto opornya biar Kakak iri"))),
        )),
        Beat("lebaran_jauh", "grup_keluarga", d(R1.lebaran, 8, none = setOf("mudik_lebaran_pulang")), listOf(
            g("nadia", "Selamat Idulfitri, Kak! Ini opornya. Iri kan"),
            g("ibu", "Mohon maaf lahir dan batin, Nak. Ibu sisihkan ketupat buat kamu"),
            g("ayah", "Selamat Lebaran. Ayah bangga kamu kuat di sana."),
        ), listOf(
            Reply("Mohon maaf lahir batin, Bu, Yah, Dik. Aku kangen.", listOf(friend("ibu", 2), friend("ayah", 1), friend("nadia", 1)), listOf(g("ibu", "Kami juga kangen"), g("nadia", "Libur semester nanti pulang ya!"))),
        )),
        Beat("ramadan_2", "grup_keluarga", d(R2.start - 1, 19), listOf(
            g("ibu", "Besok puasa lagi, Nak. Dua tahun kamu sahur sendiri di kos"),
            g("nadia", "Tahun ini aku yang bangunin Kakak lewat telepon"),
        ), listOf(
            Reply("Siap. Jam 3 pagi, jangan telat, Dik.", listOf(friend("ibu", 1), friend("nadia", 1)), listOf(g("nadia", "Aku pasang tiga alarm"), g("ibu", "Mohon maaf lahir batin ya, Nak"), g("ayah", "Selamat berpuasa."))),
        )),
        // Idulfitri of the second year: the same question as every year, then from home or from the city.
        Beat("lebaran2_tanya", "grup_keluarga", d(R2.lebaran - 8, 19), listOf(
            g("ibu", "Nak, Lebaran sebentar lagi. Kampusmu libur {tg:${R2.holiday.first}} sampai {tg:${R2.holiday.last}} kan?"),
            g("nadia", "Pulang ya, Kak. Tahun ini aku yang anyam ketupat"),
            g("ayah", "Ayah jemput di stasiun."),
        ), listOf(
            Reply("Pulang, Bu. Kereta pagi {tgl:${R2.lebaran - 1}}.", listOf(friend("ibu", 2), flag("mudik_lebaran_t2")), listOf(g("ibu", "Alhamdulillah"), g("nadia", "Ketupatnya aku sisakan yang paling rapi"))),
            Reply("Maaf, Bu. Tahun ini aku di kota. Aku telepon pagi Lebaran.", listOf(friend("ibu", 1)), listOf(g("ibu", "Ya sudah, Nak. Jaga kesehatan"), g("ayah", "Lebaran depan, pulang ya."))),
        )),
        Beat("lebaran_2", "grup_keluarga", d(R2.lebaran, 8, none = setOf("mudik_lebaran_t2_pulang")), listOf(
            g("ibu", "Selamat Idulfitri, Nak. Mohon maaf lahir dan batin"),
            g("nadia", "Ketupat tahun ini aku yang anyam. Bentuknya agak aneh, tapi enak"),
            g("ayah", "Kami kangen. Telepon ya, Nak."),
        ), listOf(
            Reply("Mohon maaf lahir dan batin. Aku telepon habis salat Id.", listOf(friend("ibu", 1), friend("nadia", 1)), listOf(g("ibu", "Ibu tunggu, Nak"), g("nadia", "Aku kirim foto ketupat anehnya"))),
        )),
        // Hari Kemerdekaan, 17 August of the first year (Tanggal): the neighbourhood games.
        Beat("tujuh_belas_ajak", "grup_kelas", d(MERDEKA_1 - 1, 18), listOf(
            g("gilang", "Besok lomba tujuh belasan di Lapangan Kota! Panjat pinang hadiahnya sepeda"),
            g("fikri", "Kampus libur. Ada balap karung dan makan kerupuk juga"),
            g("salsa", "Aku bawa kamera"),
        ), listOf(
            Reply("Aku ikut. Jam 8 di lapangan.", listOf(friend("gilang", 1), friend("fikri", 1), flag("ikut_17an")), listOf(g("gilang", "Kita satu tim panjat pinang"), g("reza", "Aku bagian bersorak"))),
            Reply("Aku istirahat di kos saja.", emptyList(), listOf(g("gilang", "Yaah"), g("salsa", "Nanti aku kirim fotonya"))),
        )),
        // New Year.
        Beat("tahun_baru_1", "grup_keluarga", d(EVE_1, 20), listOf(
            g("ibu", "Malam ini tahun baru. Di dermaga ada kembang api kecil dari kepala desa"),
            g("nadia", "Aku mau begadang sampai jam 12!"),
            g("ayah", "Ayah tidur jam 9. Besok melaut."),
        ), listOf(
            Reply("Selamat tahun baru dari kota. Semoga tahun ini lautnya baik.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ibu", "Aamiin. Selamat tahun baru, Nak"), g("nadia", "Aku kirim video kembang apinya nanti"))),
        )),
        Beat("tahun_baru_2", "grup_kelas", d(EVE_2, 17), listOf(
            g("salsa", "Malam tahun baru ke Bukit Senja? Kembang api Pelabuhan kelihatan dari sana"),
            g("reza", "Aku bawa gitar"),
            g("putri", "Jam setengah dua belas malam. Jangan ada yang telat"),
        ), listOf(
            Reply("Aku datang. Jam setengah dua belas di Bukit Senja.", listOf(friend("salsa", 1), friend("reza", 1), flag("tahun_baru_bukit")), listOf(g("fikri", "Termos teh hangat siap"), g("gilang", "Aku bawa jagung"))),
            Reply("Aku tidur cepat malam ini.", emptyList(), listOf(g("salsa", "Oke, nanti aku kirim fotonya"), g("gilang", "Selamat tahun baru duluan!"))),
        )),
    )

    private val holidayScenes = listOf(
        Scene("mudik_lebaran_t2", "Lebaran kedua di Tanjung Lentera", Cond(dayFrom = R2.lebaran - 1, dayTo = R2.lebaran - 1, from = 6 * 60, until = 11 * 60, at = "stasiun", all = LIFE + setOf("mudik_lebaran_t2")), listOf(
            Say("", "Kereta mudik penuh lagi. Kali ini kamu sudah tahu harus berdiri di dekat pintu supaya bisa turun lebih dulu."),
            Say("", "Malam takbiran, Nadia menunjukkan ketupat anyamannya. Bentuknya memang aneh, dan Ayah memujinya tiga kali."),
            Line.Do(listOf(Effect.Overnight(6 * 60), flag("mudik_lebaran_t2_pulang"))),
            Say("", "Pagi Lebaran. Salat Id di lapangan dekat pantai, lalu bersalaman dengan tetangga yang bertanya kapan wisuda, padahal kamu baru tahun kedua."),
            Say("Ibu", "Mohon maaf lahir dan batin, Nak. Dua Lebaran kamu pulang. Ibu catat.", Mood.SENYUM),
            Line.Do(listOf(Effect.Overnight(14 * 60))),
            Say("", "Kereta sore membawamu kembali ke kota dengan sekantong ketupat yang bentuknya aneh."),
            Line.Do(listOf(Effect.Time(4 * 60))),
        ), effects = listOf(friend("ibu", 2), friend("ayah", 1), friend("nadia", 2), Effect.Money(-60_000, "Tiket kereta mudik"), Effect.Item("bahan_masak", 2), Effect.Need(Needs.WARAS, 20), flag("lebaran_t2_di_desa"))),
        Scene("mudik_lebaran", "Lebaran di Tanjung Lentera", Cond(dayFrom = R1.lebaran - 1, dayTo = R1.lebaran - 1, from = 6 * 60, until = 11 * 60, at = "stasiun", all = LIFE + setOf("mudik_lebaran")), listOf(
            Say("", "Kereta pagi penuh pemudik. Orang membawa kardus berisi kue kering, dan seorang anak tertidur di pangkuan neneknya."),
            Say("", "Ayah menunggu di stasiun kecil Tanjung Lentera dengan motor tuanya. Nadia membonceng di belakang, melambai dengan dua tangan."),
            Say("", "Malamnya takbir terdengar dari masjid desa. Nadia ikut memukul bedug di dermaga, dan Ibu menyiapkan ketupat sampai larut."),
            Line.Do(listOf(Effect.Overnight(6 * 60), flag("mudik_lebaran_pulang"))),
            Say("", "Pagi Lebaran. Kalian salat Id di lapangan dekat pantai, lalu bersalaman dengan para tetangga satu per satu."),
            Say("Ibu", "Mohon maaf lahir dan batin, Nak. Ibu senang kamu pulang.", Mood.SENYUM),
            Choose(listOf(
                Option("Memeluk Ibu dan Ayah lama-lama", listOf(friend("ibu", 2), friend("ayah", 2)), listOf(
                    Say("Ayah", "Sudah, sudah. Opornya keburu dingin.", Mood.SENYUM))),
                Option("Memberi Nadia amplop dari gajimu", listOf(friend("nadia", 3), Effect.Money(-50_000, "Amplop Lebaran untuk Nadia")), listOf(
                    Say("Nadia", "Kakak kaya sekarang! Aku tabung buat beli raket baru.", Mood.SENYUM))),
            )),
            Say("", "Sorenya kereta membawamu kembali ke kota dengan sekantong ketupat dan rendang di tas."),
            Line.Do(listOf(Effect.Time(11 * 60))),
        ), effects = listOf(Effect.Money(-70_000, "Tiket kereta mudik"), Effect.Item("bahan_masak", 2), Effect.Need(Needs.WARAS, 25), flag("lebaran_di_desa"))),
        Scene("tujuh_belasan", "Lomba tujuh belasan", Cond(dayFrom = MERDEKA_1, dayTo = MERDEKA_1, from = 7 * 60 + 30, until = 12 * 60, at = "lapangan", all = LIFE + setOf("ikut_17an")), listOf(
            Say("", "Lapangan Kota penuh bendera kecil. Pak RT memimpin upacara singkat, lalu pengeras suara mengumumkan lomba pertama."),
            Say("Gilang", "Balap karung! Kalau jatuh, jatuhnya gaya.", Mood.SENYUM),
            Choose(listOf(
                Option("Ikut panjat pinang satu tim dengan Gilang dan Fikri", listOf(friend("gilang", 2), friend("fikri", 2), Effect.Var(Campus.FISIK, 2)), listOf(
                    Say("", "Batangnya licin oleh oli. Kamu berdiri di bahu Fikri, Gilang di bawah sekali, dan setelah tiga kali jatuh kalian sampai di puncak."),
                    Say("", "Hadiahnya bukan sepeda, melainkan ember plastik dan sabun cuci. Kalian tertawa sampai perut sakit."))),
                Option("Ikut lomba makan kerupuk", listOf(friend("salsa", 1), Effect.Need(Needs.MAKAN, 10)), listOf(
                    Say("", "Tangan di belakang, kerupuk bergoyang di tali. Salsa memotret wajahmu yang belepotan."))),
            )),
            Say("", "Siangnya kalian makan nasi bungkus di bawah pohon, sementara anak-anak kecil masih berlari dengan bendera di tangan."),
        ), effects = listOf(Effect.Need(Needs.WARAS, 15), Effect.Time(3 * 60), flag("lomba_17an"))),
        Scene("tahun_baru_bukit", "Malam tahun baru", Cond(dayFrom = EVE_2, dayTo = EVE_2, from = 23 * 60 + 30, until = 23 * 60 + 58, at = "bukit", all = LIFE + setOf("tahun_baru_bukit")), listOf(
            Say("", "Bukit Senja dingin dan ramai. Reza memetik gitar pelan, Fikri menuang teh dari termos ke gelas-gelas plastik."),
            Say("Fikri", "Tadi Bu Hartini bilang ke anak-anak Kos Cempaka: malam ini pintu dibuka sampai jam satu."),
            Say("Salsa", "Lima menit lagi. Semua lihat ke arah pelabuhan.", Mood.SENYUM),
            Say("", "Tepat tengah malam kembang api pertama pecah di atas pelabuhan. Cahayanya memantul di laut, merah, hijau, keemasan."),
            Say("Putri", "Tahun lalu aku belajar sampai pagi di malam tahun baru. Ini jauh lebih baik.", Mood.SENYUM),
        ), effects = listOf(friend("salsa", 1), friend("reza", 1), friend("putri", 1), Effect.Need(Needs.WARAS, 15), flag("tahun_baru_bersama"), flag(Kos.NEW_YEAR_OPEN), Effect.Time(30))),
    )

    private val holidayCalendar = listOf(
        CalEvent(R1.lebaran - 1, "06.00", "Mudik Lebaran: kereta pagi ke Tanjung Lentera", Cond(all = LIFE + setOf("mudik_lebaran")), open = "map:stasiun"),
        CalEvent(R2.lebaran - 1, "06.00", "Mudik Lebaran: kereta pagi ke Tanjung Lentera", Cond(all = LIFE + setOf("mudik_lebaran_t2")), open = "map:stasiun"),
        CalEvent(MERDEKA_1, "08.00", "Lomba tujuh belasan di Lapangan Kota", Cond(all = LIFE + setOf("ikut_17an")), open = "map:lapangan"),
        CalEvent(EVE_2, "23.30", "Malam tahun baru di Bukit Senja", Cond(all = LIFE + setOf("tahun_baru_bukit")), open = "map:bukit"),
    ) + Tanggal.holidays.filter { it.id != "ramadan" && it.days.first in (World.LAST_DAY + 1)..Life.LIVED_DAYS }
        .map { CalEvent(it.days.first, "00.00", it.name + if (it.noClass && !Campus.lecturesOver(it.days.first)) " · libur kuliah" else "", Cond(all = LIFE), waitable = false, allDay = true) } +
        Tanggal.holidays.filter { it.id == "ramadan" && it.days.first <= Life.LIVED_DAYS }.map { CalEvent(it.days.first - 1, "20.00", "Besok puasa Ramadan pertama · alarm sahur bisa dipasang di Kos", Cond(all = LIFE)) } +
        listOf("ibu", "ayah", "aira", "bima").flatMap { who ->
            Tanggal.birthdays.filter { it.first == who }.flatMap { (_, date, month) -> Tanggal.daysOn(date, month, World.LAST_DAY + 1, Life.LIVED_DAYS) }
                .filter { !(who == "nadia" && it == ChatBab7.NADIA_BDAY) }
                .map { CalEvent(it, "08.00", "Ulang tahun " + (NAMES[who] ?: who), Cond(all = LIFE)) }
        }

    // ------------------------------------------------------------------ news

    private fun n(id: String, cat: String, title: String, body: String, day: Int, place: String, at: Slot = Slot.SIANG, rainy: Boolean = false, days: Int = 14, all: Set<String> = emptySet()) =
        News(id, cat, title, body, Cond(dayFrom = day, dayTo = day + days, all = LIFE + all), place = place, at = at, rainy = rainy)

    val news = listOf(
        n("n2_bersih", "Kota", "Warga bersihkan Bukit Senja setelah festival", "Panitia dan relawan mengumpulkan sisa rangka lentera. Bambunya akan dipakai lagi tahun depan.", 15, "bukit", Slot.PAGI, days = 6),
        n("n3_kuliah", "Kampus", "Universitas Senja mulai perkuliahan penuh", "Perpustakaan kampus kini buka sampai pukul 20.00 selama masa kuliah.", 22, "kantor"),
        n("n4_uts", "Kampus", "Pekan UTS: kantin kampus buka lebih pagi", "Selama ujian tengah semester, kantin menyediakan sarapan murah mulai pukul 06.30.", 43, "kantor", Slot.PAGI, days = 8),
        n("n5_dies", "Kampus", "Dies Natalis Universitas Senja dimeriahkan pameran UKM", "Stan UKM memenuhi halaman fakultas. Panggung musik dibuka setiap sore.", 57, "kantor", Slot.SORE),
        n("n6_angin", "Cuaca", "Musim angin barat datang, nelayan diminta waspada", "Gelombang tinggi diperkirakan sampai beberapa minggu ke depan. Harga ikan di pasar mulai naik.", 71, "pantai", Slot.SORE, rainy = true, days = 20),
        n("n6_pantai", "Kota", "Pantai Senja sepi saat angin barat", "Pedagang jagung bakar memilih libur. Penjaga pantai memasang bendera merah di dekat dermaga.", 80, "pantai", Slot.SIANG, rainy = true),
        n("n7_uas", "Kampus", "Perpustakaan kampus penuh menjelang UAS", "Mahasiswa antre sejak pagi untuk mendapat meja dekat stopkontak.", 99, "kantor"),
        n("n8_libur", "Kota", "Stasiun Senja ramai pemudik libur semester", "Kereta pagi ke Tanjung Lentera dan Kota Pelabuhan ditambah satu rangkaian.", 113, "stasiun", Slot.PAGI),
        n("n8_natal", "Kota", "Lonceng Gereja Kasih sambut Natal", "Gereja tua di pusat kota dihias lampu kecil. Warga dari berbagai kampung datang menonton paduan suara.", Tanggal.dayOf(24, 12, 0), "gereja", Slot.MALAM, days = 4),
        n("n8_tahunbaru", "Kota", "Kembang api tahun baru dari Pelabuhan Senja", "Pesta kembang api digelar tepat tengah malam. Bukit Senja jadi tempat menonton paling ramai.", Tanggal.dayOf(1, 1, 0), "bukit", Slot.MALAM, days = 4),
        n("n9_semester", "Kampus", "Semester genap dimulai, mahasiswa baru jalur kedua tiba", "Fakultas membuka layanan konsultasi kos untuk mahasiswa yang baru datang.", 141, "kantor"),
        n("n10_makrab", "Kampus", "Musim malam keakraban, villa di lereng bukit penuh", "Pengelola villa meminta rombongan mahasiswa memesan lebih awal.", 155, "bukit", Slot.SORE),
        n("n11_ramadan", "Kota", "Pasar takjil buka di dekat Masjid Al-Hikmah", "Selama Ramadan, puluhan lapak kolak, gorengan dan es buah buka mulai pukul 15.30.", R1.start, "masjid", Slot.SORE, days = 28),
        n("n12_perahu", "Ekonomi", "Bengkel kecil kota ramai pesanan mesin perahu", "Nelayan dari desa-desa pesisir memperbaiki mesin sebelum musim tangkap.", 204, "lapangan"),
        n("n12_lebaran", "Kota", "Arus mudik Lebaran: kereta tambahan ke desa pesisir", "Stasiun Senja menambah jadwal kereta pagi dan sore selama libur Idulfitri.", R1.lebaran - 6, "stasiun", Slot.PAGI, days = 10),
        n("n13_uas", "Kampus", "UAS semester genap, kampus terapkan jam tenang", "Pengeras suara di halaman fakultas dimatikan selama pekan ujian.", 246, "kantor"),
        n("n14_kemarau", "Cuaca", "Kemarau tiba, Pantai Senja kembali ramai", "Langit cerah diperkirakan bertahan beberapa minggu. Penjual layang-layang bermunculan.", 253, "pantai", Slot.SORE, days = 20),
        n("n15_maba", "Kampus", "Mahasiswa baru angkatan ketiga tiba", "Lebih dari seribu mahasiswa baru mengikuti orientasi. Banyak yang datang dari desa pesisir.", 281, "kantor", Slot.PAGI),
        n("n16_merdeka", "Kota", "Lomba tujuh belasan digelar di Lapangan Kota", "Panjat pinang, balap karung dan makan kerupuk. Panitia menyiapkan hadiah dari warga.", MERDEKA_1 - 3, "lapangan", Slot.PAGI, days = 4),
        n("n18_penelitian", "Kampus", "Dosen Universitas Senja teliti kehidupan nelayan Tanjung Lentera", "Penelitian tentang musim angin barat melibatkan mahasiswa dan warga desa.", 346, "stasiun", all = setOf("ke_desa_penelitian")),
        n("n19_angin", "Cuaca", "Angin barat kembali, nelayan Tanjung Lentera libur melaut", "Pemerintah desa membagikan beras bagi keluarga nelayan selama gelombang tinggi.", 351, "pantai", rainy = true, days = 20),
        n("n20_mangga", "Kota", "Musim mangga, pedagang buah memenuhi pasar", "Mangga dari desa-desa sekitar masuk kota. Harganya turun setengah dari bulan lalu.", 400, "pasar", Slot.MALAM),
        n("n21_himpunan", "Kampus", "Himpunan mahasiswa memilih ketua baru", "Pemungutan suara digelar di aula kampus {tgl:434}, pukul 13.00.", 428, "kantor", days = 7),
        n("n22_lomba", "Kampus", "Tim Universitas Senja masuk daftar juara lomba karya tulis provinsi", "Karya tentang nelayan pesisir dan musim angin barat mendapat perhatian juri.", 457, "kantor", all = setOf("juara_karya_tulis")),
        n("n24_sma", "Kota", "SMA Negeri 2 Kota Senja sambut siswa pindahan dari desa", "Sekolah membuka asrama kecil bagi siswa dari desa pesisir mulai semester genap.", 490, "sekolah", Slot.PAGI),
        n("n24_natal", "Kota", "Natal kedua di Gereja Kasih: paduan suara anak", "Anak-anak dari tiga kampung bernyanyi bersama di malam Natal.", Tanggal.dayOf(24, 12, 1), "gereja", Slot.MALAM, days = 4),
        n("n25_uas", "Kampus", "Pekan UAS: kantin kampus buka sampai malam", "Kantin melayani mahasiswa yang belajar di perpustakaan sampai pukul 20.00.", 526, "kantor"),
        n("n26_ramadan", "Kota", "Pasar takjil kembali buka di dekat Masjid Al-Hikmah", "Lapak-lapak Ramadan buka sejak sore. Es buah dan kolak jadi buruan.", R2.start, "masjid", Slot.SORE, days = 20),
    )

    // ----------------------------------------------------------------- forum

    val forum = listOf(
        ForumPost(16, "Bu Ratna (RT 03)", "Terima kasih yang sudah bantu bersih-bersih bukit setelah festival. Bambunya disimpan di balai RT.", listOf("Pak Darto" to "Tahun depan saya bantu lagi, Bu.")),
        ForumPost(30, "Mbak Lilis", "Kafe Lentera ada menu baru: teh jahe. Cocok buat yang lembur tugas.", emptyList()),
        ForumPost(50, "Yoga Futsal", "UKM Futsal kampus buka latihan bareng warga tiap Sabtu sore.", listOf("Ardi" to "Siap, bawa air minum sendiri ya.")),
        ForumPost(72, "Pak Darto", "Angin barat mulai kencang. Jemuran diikat, genteng dicek.", listOf("Bu Ratna (RT 03)" to "Selokan depan gang sudah dibersihkan.")),
        ForumPost(92, "Nining", "Ada yang jual lampu belajar murah? Anak kos sebelah begadang terus menjelang UAS.", listOf("Mbak Lilis" to "Minimarket Sinar ada, yang kuning hangat.")),
        ForumPost(Tanggal.dayOf(25, 12, 0), "Bu Ratna (RT 03)", "Selamat Natal untuk tetangga yang merayakan. Jalan depan Gereja Kasih ditutup sore ini.", emptyList()),
        ForumPost(Tanggal.dayOf(1, 1, 0), "Kiki Sinema", "Selamat tahun baru, warga Senja! Bioskop Lentera putar film keluarga gratis siang ini.", listOf("Nining" to "Wah, anak-anak pasti senang.")),
        ForumPost(150, "Mbak Lilis", "Kos-kosan dekat kampus banyak yang penuh. Yang punya kamar kosong, kabari di sini.", emptyList()),
        ForumPost(R1.start, "Bu Ratna (RT 03)", "Selamat menunaikan ibadah puasa. Pasar takjil depan masjid buka mulai jam setengah empat.", listOf("Pak Darto" to "Kolak Bu Sri jangan lupa.")),
        ForumPost(R1.lebaran, "Pak Darto", "Mohon maaf lahir dan batin, warga Senja. Kota sepi, separuh kampung mudik.", listOf("Nining" to "Sama-sama, Pak. Jalan jadi lengang.")),
        ForumPost(256, "Yoga Futsal", "Lapangan Kota kering, enak buat main. Kemarau datang.", emptyList()),
        ForumPost(284, "Nining", "Banyak mahasiswa baru bingung cari kos. Kalau lihat yang bawa koper di gang, bantu tunjukkan ya.", listOf("Bu Ratna (RT 03)" to "Kos Bu Hartini masih ada satu kamar.")),
        ForumPost(MERDEKA_1 - 2, "Bu Ratna (RT 03)", "Lusa tujuh belasan! Lomba anak jam 8, panjat pinang jam 10. Sumbangan hadiah dikumpulkan di balai RT.", listOf("Pak Darto" to "Saya sumbang ember dan sabun.")),
        ForumPost(352, "Pak Darto", "Kabar dari desa pesisir: nelayan libur melaut, ombak tinggi. Harga ikan naik.", emptyList()),
        ForumPost(402, "Mbak Lilis", "Mangga di pasar murah sekali minggu ini. Saya buat jus mangga di kafe.", emptyList()),
        ForumPost(430, "Ardi", "Poster calon ketua himpunan kampus sampai ke warung kopi. Semangat, adik-adik.", emptyList()),
        ForumPost(Tanggal.dayOf(25, 12, 1), "Bu Ratna (RT 03)", "Selamat Natal untuk yang merayakan. Paduan suara anak di Gereja Kasih nanti malam.", emptyList()),
        ForumPost(Tanggal.dayOf(1, 1, 1), "Kiki Sinema", "Selamat tahun baru! Semalam kembang api pelabuhan paling ramai sejak lima tahun terakhir.", listOf("Nining" to "Dari Bukit Senja kelihatan jelas.")),
        ForumPost(520, "Nining", "Ada siswi SMA baru dari desa di kos Bu Hartini. Anaknya ramah, suka badminton.", listOf("Bu Ratna (RT 03)" to "Ajak ke lapangan RT, ada net baru.")),
        ForumPost(R2.start + 1, "Bu Ratna (RT 03)", "Selamat berpuasa lagi, warga Senja. Pasar takjil buka seperti tahun lalu.", emptyList()),
    )

    // ------------------------------------------------------------ Jendela posts

    private fun o(text: String, answer: String, fits: Boolean = true) = Social.Option(text, answer, fits)
    private fun p(id: String, who: String, day: Int, time: String, place: String, caption: String, likes: Int, vararg opts: Social.Option, all: Set<String> = emptySet()) =
        Social.Post(id, who, day, time, place, caption, likes, opts.toList(), all = LIFE + all)

    val posts: List<Social.Post> by lazy { listOf(
        p("bima_d16", "bima", 16, "17.30", "taman", "Futsal pertama setelah festival. Kipernya tetap kamu, sudah kontrak", 26,
            o("Kontrak seumur hidup", "Hahaha deal"), o("Aku pensiun dulu ya", "Nggak boleh!", fits = false)),
        p("dita_d29", "dita", 29, "12.10", "kantor", "Ruang TU kedatangan tumpukan berkas KRS. Doakan kami", 17,
            o("Semangat, Kak!", "Makasih. Kopinya kamu yang beli ya"), o("Aku bantu sore nanti", "Penyelamat!")),
        p("gilang_d44", "gilang", 44, "21.40", "rumah", "Malam sebelum UTS Statistika. Rumusnya kelihatan seperti puisi", 19,
            o("Puisi yang bisa dihitung", "Kamu terlalu pintar untuk jam segini"), o("Tidur, Lang. Besok ujian", "Iya Bu Dosen")),
        p("salsa_d58", "salsa", 58, "18.20", "kantor", "Stan UKM Fotografi di Dies Natalis. Datang, nanti aku foto", 41,
            o("Aku mampir!", "Aku tunggu di stan paling ujung"), o("Fotonya bagus-bagus", "Makasih!! Itu hasil seminggu")),
        p("ibu_d73", "ibu", 73, "06.30", "rumah", "Angin barat. Ayah tidak melaut hari ini. Kami minum teh berdua di teras", 12,
            o("Salam buat Ayah, Bu", "Ayah senyum baca ini"), o("Hati-hati angin, Bu", "Iya, Nak. Jendela sudah Ibu tutup")),
        p("reza_d100", "reza", 100, "20.30", "kafe", "Belajar UAS sambil dengar hujan. Gitar ditaruh dulu", 15,
            o("Gitarnya pasti kangen", "Sabtu nanti aku main lagi"), o("Semangat UAS, Rez", "Kamu juga")),
        p("nayla_d114", "nayla", 114, "09.00", "stasiun", "Pulang ke desa di lereng gunung. Sampai jumpa, Kota Senja", 22,
            o("Hati-hati di jalan, Nay", "Makasih. Nanti aku bawa kopi dari kebun"), o("Kabari kalau sudah sampai", "Siap")),
        p("nadia_d127", "nadia", 127, "16.00", "rumah", "Hadiah ulang tahun dari Kakak. Disimpan di kotak paling penting", 30,
            o("Kakak senang kamu suka", "Suka banget"), o("Jangan diumbar, Dik", "Biarin, wkwk"), all = setOf("surat_nadia")),
        p("fikri_d142", "fikri", 142, "05.50", "warung", "Termos baru untuk semester baru", 18,
            o("Termos legendaris", "Isinya tetap teh"), o("Bagi tehnya, Fik", "Datang ke kelas, gratis")),
        p("salsa_d156", "salsa", 156, "20.10", "bukit", "Malam keakraban. Api unggun dan lagu yang salah lirik semua", 47,
            o("Malam terbaik semester ini", "Setuju!"), o("Liriknya Gilang paling salah", "Hahaha betul")),
        p("putri_d190", "putri", 190, "22.30", "kafe", "UTS kedua. Tidur empat jam itu cukup kan?", 14,
            o("Nggak cukup, Put. Tidur", "Oke, oke. Kamu menang"), o("Semangat, sainganku", "Kamu juga, sainganku")),
        p("ibu_d227", "ibu", R1.lebaran + 1, "10.00", "rumah", "Ketupat dan opor. Lebaran tahun ini lengkap", 23,
            o("Mohon maaf lahir batin, Bu", "Sama-sama, Nak"), o("Opornya juara", "Resep Nenek"), all = setOf("lebaran_di_desa")),
        p("nadia_d227", "nadia", R1.lebaran + 1, "11.00", "rumah", "Lebaran tanpa Kakak. Ketupatnya aku sisakan satu", 20,
            o("Kangen, Dik", "Aku juga!"), o("Simpan buat libur nanti", "Nanti basi, Kak"), all = setOf("lebaran_kota")),
        p("damar_d205", "damar", 205, "19.00", "lapangan", "Mesin perahu Lentera Kecil hidup lagi. Bapakku bangga, aku juga", 21,
            o("Kamu montir terbaik", "Kamu asisten terbaik"), o("Ayahku titip terima kasih", "Sama-sama"), all = setOf("mesin_diperbaiki")),
        p("wulan_d257", "wulan", 257, "07.00", "sekolah", "Pohon mangga kita sudah setinggi pundak. Pelan-pelan saja", 16,
            o("Nanti berbuah, kita bagi", "Janji ya"), o("Aku siram minggu depan", "Aku catat"), all = setOf("mangga_ditanam")),
        p("gilang_d285", "gilang", 285, "16.00", "kantor", "Jadi kakak tingkat. Sandal jepitnya sudah diganti sepatu", 28,
            o("Berwibawa sekali", "Dari pinggang ke bawah, iya"), o("Mana sandalnya?", "Disimpan untuk kenangan")),
        p("salsa_d360", "salsa", 360, "11.30", "lapangan", "Panjat pinang kampus Kelompok 3. Hadiahnya ember", 52,
            o("Ember terbaik sepanjang masa", "Dipajang di kos Gilang"), o("Aku masih bau oli", "Semua juga"), all = setOf("lomba_17an")),
        p("reza_d380", "reza", 380, "21.00", "kafe", "Senja Akustik rekaman demo pertama. Belum ada judul", 33,
            o("Nggak sabar dengar", "Sabar, masih mentah"), o("Judulnya nanti aku usul", "Usul yang bagus ya")),
        p("nayla_d395", "nayla", 395, "08.00", "rumah", "Ibuku kirim kopi dari kebun. Satu toples untuk Kelompok 3", 19,
            o("Kopi kebun terbaik", "Ambil di kos ya"), o("Makasih, Nay!", "Sama-sama")),
        p("putri_d435", "putri", 435, "18.00", "kantor", "Hari pertama setelah pemilihan. Ternyata banyak rapatnya", 24,
            o("Semangat, Bu Ketua", "Kamu penasihatku, ingat"), o("Jangan lupa tidur", "Iya, iya"), all = setOf("dukung_putri_ketua")),
        p("fikri_d436", "fikri", 436, "08.00", "kantor", "Serah terima jabatan himpunan. Termosnya ikut diserahkan", 30,
            o("Termos itu warisan budaya", "Rawat baik-baik"), o("Makasih, Fik, untuk dua tahun ini", "Sama-sama, teman"), all = setOf("ketua_himpunan")),
        p("nayla_d457", "nayla", 457, "20.00", "kafe", "Piagam pertama kami. Tiga nama, satu meja pojok", 45,
            o("Tim terbaik", "Tahun depan lagi"), o("Piagamnya buat ibumu, Nay", "Sudah dipajang di warung"), all = setOf("juara_karya_tulis")),
        p("nadia_d494", "nadia", 494, "17.00", "sekolah", "Seragam putih abu-abu, sekolah di kota. Kakak cuma tiga gang dari sini", 37,
            o("Kakak bangga, Dik", "Aku juga bangga sama aku hehe"), o("Jangan lupa makan", "Kakak kayak Ibu"), all = setOf("nadia_ke_kota")),
        p("salsa_d546", "salsa", 546, "21.30", "bukit", "Foto ketiga di Bukit Senja. Dua tahun, kota yang sama, orang-orang yang sama", 68,
            o("Foto terbaik", "Semua matanya terbuka kali ini!"), o("Dua tahun lagi pakai toga", "Janji")),
    ) }

    // ------------------------------------------------------------- after graduation

    /**
     * The holidays go on after the written years (Life.WRITTEN_DAYS to Life.LIVED_DAYS): the family
     * at Ramadan and Lebaran, the village games on 17 August, and the class at New Year, wherever
     * everyone lives now.
     */
    private val laterHolidayBeats: List<Beat> by lazy {
        val after = Life.WRITTEN_DAYS + 1..Life.LIVED_DAYS
        val out = ArrayList<Beat>()
        for (r in Tanggal.ramadans.filter { it.start - 1 in after }) {
            out += Beat("ramadan_${r.start}", "grup_keluarga", d(r.start - 1, 19), listOf(
                g("ibu", "Besok puasa lagi, Nak. Jangan lupa sahur, sesibuk apa pun kerjamu"),
                g("nadia", "Aku tetap bangunin Kakak jam 3. Tradisi"),
            ), listOf(
                Reply("Selamat berpuasa semua. Nadia, jam 3 lewat lima saja.", listOf(friend("ibu", 1), friend("nadia", 1)), listOf(g("nadia", "Jam 3 tepat. Tidak ada tawar-menawar"), g("ayah", "Selamat berpuasa."), g("ibu", "Mohon maaf lahir batin ya, Nak"))),
            ))
            out += Beat("lebaran_${r.lebaran}", "grup_keluarga", d(r.lebaran, 7), listOf(
                g("ibu", "Selamat Idulfitri, Nak. Mohon maaf lahir dan batin"),
                g("ayah", "Ketupat sudah matang sejak subuh."),
                g("nadia", "Pulang, Kak? Kalau tidak, aku foto semua kue nastarnya"),
            ), listOf(
                Reply("Mohon maaf lahir dan batin. Aku telepon setelah salat Id.", listOf(friend("ibu", 1), friend("ayah", 1)), listOf(g("ibu", "Ibu tunggu"), g("nadia", "Aku yang angkat duluan"))),
            ))
        }
        for (day in Tanggal.daysOn(17, 8, from = after.first, to = after.last)) out += Beat("tujuh_belas_$day", "grup_keluarga", d(day - 1, 19), listOf(
            g("ayah", "Besok tujuh belasan. Ayah jadi juri lomba perahu hias di dermaga."),
            g("nadia", "Ayah jurinya paling galak. Semua perahu dikasih nilai tujuh"),
            g("ibu", "Di kotamu ada lomba juga, Nak?"),
        ), listOf(
            Reply("Ada, Bu. Aku nonton panjat pinang, mengenang masa kuliah.", listOf(friend("ayah", 1), friend("ibu", 1)), listOf(g("ayah", "Jangan ikut panjat. Punggungmu sudah bukan punggung mahasiswa."), g("nadia", "Hahaha"))),
        ))
        for (day in Tanggal.daysOn(1, 1, from = after.first, to = after.last)) out += Beat("tahun_baru_$day", "grup_kelas", d(day - 1, 20), listOf(
            g("salsa", "Malam tahun baru! Siapa yang masih di Kota Senja? Bukit Senja kosong tanpa kita"),
            g("fikri", "Aku di Kota Pelabuhan. Kembang apinya kelihatan dari jendela kos"),
            g("gilang", "Aku di Lapangan Kota. Sendirian. Tapi ada jagung"),
        ), listOf(
            Reply("Selamat tahun baru, semuanya. Kita masih satu kelas.", listOf(friend("salsa", 1), friend("gilang", 1), friend("fikri", 1)), listOf(g("nayla", "Selamat tahun baru dari Kaki Gunung. Dingin sekali di sini"), g("reza", "Satu lagu lagi untuk kelas kita, nanti aku kirim rekamannya"))),
        ))
        out
    }

    // ------------------------------------------------------------- Ramadan with friends

    /** The Ramadans of the four years: a fast-breaking with the class, and an evening message from {lead}. */
    private val writtenRamadans get() = Tanggal.ramadans.filter { it.start <= Life.WRITTEN_DAYS }

    private val ramadanBeats: List<Beat> by lazy {
        writtenRamadans.flatMap { r ->
            val bukber = r.start + 10
            listOf(
                Beat("bukber_ajak_${r.start}", "grup_kelas", d(bukber - 1, 16), listOf(
                    g("salsa", "Bukber besok di Kafe Lentera? Mbak Lilis bikin kolak spesial"),
                    g("gilang", if (Campus.dayInSemester(bukber) in Campus.UTS_WEEK..Campus.UTS_WEEK + 4) "Paginya UTS, sorenya bukber. Hidup mahasiswa memang begini" else "Aku datang dari jam 5. Biar dapat kursi dekat kipas"),
                    g("putri", "Yang tidak puasa juga datang ya. Bukber itu soal kumpulnya"),
                ), listOf(
                    Reply("Aku datang. Jam setengah enam di kafe.", listOf(friend("salsa", 1), friend("gilang", 1), flag("ikut_bukber_" + r.start)), listOf(g("fikri", "Aku bawa kurma dari ibuku"), g("nayla", "Aku pesan tempat untuk tujuh orang"))),
                    Reply("Aku buka di masjid saja kali ini.", emptyList(), listOf(g("salsa", "Oke, nanti aku kirim fotonya"), g("reza", "Sisakan satu doa buat kami"))),
                )),
                // Salsa keeps her word to those who broke the fast at the mosque.
                Beat("bukber_foto_${r.start}", "grup_kelas", Cond(dayFrom = bukber, dayTo = bukber, from = 19 * 60 + 30, all = LIFE, none = setOf("ikut_bukber_" + r.start)), listOf(
                    g("salsa", "Foto bukber tadi, seperti janjiku. Ada kursi kosong di ujung buat kamu"),
                    g("gilang", "Kolaknya habis dalam lima menit. Fikri yang paling cepat"),
                    g("fikri", "Fitnah. Aku cuma tiga mangkuk"),
                ), listOf(
                    Reply("Seru sekali. Tahun depan aku ikut.", listOf(friend("salsa", 1)), listOf(g("salsa", "Aku tagih"), g("nayla", "Selamat berbuka juga di masjid tadi"))),
                )),
                // Said "Aku datang" and never came: Salsa asks after you, and a promise to seven friends counts.
                Beat("bukber_absen_${r.start}", "grup_kelas", Cond(dayFrom = bukber, dayTo = bukber, from = 20 * 60, all = LIFE + setOf("ikut_bukber_" + r.start), none = setOf("hadir_bukber_" + r.start)), listOf(
                    g("salsa", "Kursimu kosong sampai akhir. Kamu baik-baik saja?"),
                    g("nayla", "Aku sudah pesan tempat untuk tujuh orang, yang datang enam"),
                ), listOf(
                    Reply("Maaf, aku tidak jadi datang. Harusnya aku kabari.", listOf(Percaya.change("salsa", -3), friend("salsa", -1)), listOf(g("salsa", "Lain kali kabari ya. Kami sempat menunggu"), g("gilang", "Kolakmu aku yang habiskan, jadi tenang saja"))),
                    Reply("Maaf, ada urusan mendadak. Aku traktir es teh minggu depan.", listOf(Percaya.change("salsa", -2), friend("nayla", -1)), listOf(g("salsa", "Aku catat. Es teh ukuran besar"), g("nayla", "Yang penting kamu baik-baik saja"))),
                )),
                Beat("ngabuburit_${r.start}", "aira", Cond(dayFrom = r.start + 5, dayTo = r.start + 5, from = 16 * 60 + 30, until = 18 * 60, all = LIFE, none = setOf("bab1_akhir_terlambat")), listOf(
                    t("Lagi ngabuburit di dermaga. Langitnya oranye sekali"),
                    t("Di sini ada yang jual es kelapa muda, antreannya sampai ujung"),
                    t("Di Kota Senja kamu ngabuburit di mana?"),
                ), listOf(
                    Reply("Di Bukit Senja. Langitnya sama oranyenya.", listOf(love(1)), listOf(t("Berarti kita lihat langit yang sama"), t("Selamat berbuka nanti, {nama}"))),
                    Reply("Di kos, menunggu azan sambil baca.", listOf(love(1)), listOf(t("Rajin"), t("Jangan lupa minum yang banyak waktu berbuka"))),
                )),
            )
        }
    }
    private val ramadanScenes: List<Scene> by lazy {
        writtenRamadans.flatMap { r ->
            val bukber = r.start + 10
            val came = "hadir_bukber_" + r.start
            val promised = LIFE + setOf("ikut_bukber_" + r.start)
            // Already broke the fast tonight (mosque, warung): no second iftar at the kafe.
            val notYet = setOf(Kejadian.BERBUKA, came)
            val shared = listOf(friend("salsa", 1), friend("fikri", 1), friend("gilang", 1), Effect.Flag(Kejadian.BERBUKA), flag(came))
            listOf(
                Scene("bukber_${r.start}", "Buka bersama", Cond(dayFrom = bukber, dayTo = bukber, from = 17 * 60, until = Puasa.MAGRIB, at = "kafe", all = promised, none = notYet), listOf(
                    Say("", "Kafe Lentera penuh meja panjang. Gelas-gelas es teh berembun menunggu azan, dan tidak ada yang berani menyentuhnya."),
                    Say("", "Azan magrib terdengar dari Masjid Al-Hikmah. Fikri membagikan kurma dari ibunya, satu untuk tiap orang, dua untuk Gilang."),
                    Say("Salsa", "Foto dulu sebelum kolaknya habis. Satu, dua...", Mood.SENYUM),
                    Say("", "Kalian makan, tertawa, lalu tinggal sampai lampu kafe dimatikan setengah."),
                ), effects = listOf(Effect.Time(90)) + shared + listOf(Effect.Money(-35_000, "Bukber di Kafe Lentera"), Effect.Need(Needs.MAKAN, 35), Effect.Need(Needs.MINUM, 35), Effect.Need(Needs.WARAS, 10))),
                // Coming after magrib: the azan has gone, the chair hasn't.
                Scene("bukber_telat_${r.start}", "Buka bersama", Cond(dayFrom = bukber, dayTo = bukber, from = Puasa.MAGRIB, until = 20 * 60, at = "kafe", all = promised, none = notYet), listOf(
                    Say("", "Azan magrib sudah lewat waktu kamu sampai. Meja panjang di Kafe Lentera penuh piring setengah kosong."),
                    Say("Salsa", "Akhirnya! Kursimu masih ada. Kolaknya tinggal sedikit, tapi Gilang belum sempat menghabiskan.", Mood.SENYUM),
                    Say("Gilang", "Aku menjaganya dengan sepenuh hati. Hampir gagal."),
                    Say("", "Kamu makan sambil mendengar cerita yang tadi kamu lewatkan, lalu tinggal sampai lampu kafe dimatikan setengah."),
                ), effects = listOf(Effect.Time(60)) + shared + listOf(Effect.Money(-30_000, "Bukber di Kafe Lentera"), Effect.Need(Needs.MAKAN, 30), Effect.Need(Needs.MINUM, 30), Effect.Need(Needs.WARAS, 8))),
            )
        }
    }

    val beats: List<Beat> = birthdayBeats + holidayBeats + laterHolidayBeats + ramadanBeats
    /** Christmas Eve: the choir at Gereja Kasih, which anyone in town may come and listen to. */
    private val natalScenes: List<Scene> = (0..3).map { y -> Tanggal.dayOf(24, 12, y) }.filter { it > World.LAST_DAY }.map { day ->
        Scene("natal_paduan_$day", "Malam Natal di Gereja Kasih", Cond(dayFrom = day, dayTo = day, from = 18 * 60, until = 20 * 60, at = "gereja", all = LIFE), listOf(
            Say("", "Halaman Gereja Kasih dihias lampu kecil. Pintu dibuka lebar, dan warga dari berbagai kampung berdiri sampai ke pagar."),
            Say("", "Paduan suara anak-anak bernyanyi pelan, lalu makin keras. Lonceng tua berbunyi sekali di akhir lagu."),
            Say("", "Seorang ibu di sebelahmu membagikan kue kering ke siapa saja yang berdiri di dekatnya. \"Selamat malam, Nak. Terima kasih sudah datang.\""),
        ), effects = listOf(Effect.Need(Needs.WARAS, 8), Effect.Time(45)))
    }

    val scenes: List<Scene> = holidayScenes + ramadanScenes + natalScenes
    val calendar: List<CalEvent> = holidayCalendar + writtenRamadans.map { r ->
        CalEvent(r.start + 10, "17.30", "Bukber kelas di Kafe Lentera", Cond(all = LIFE + setOf("ikut_bukber_" + r.start)), open = "map:kafe")
    }
}
