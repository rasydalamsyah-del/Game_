package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Aira in the second and third semesters: she lives in Kota Pelabuhan now, so she is a voice
 * on the phone and a few lines a chapter, a call each semester and one visit in the long break.
 * Not after "Terlambat" (she left without a goodbye). If two weeks go by without a word from
 * you, she writes first: missing you, never blaming ([nightly]).
 */
object AiraJauh {
    private val LIFE = setOf(Life.DONE)
    private val NOT_LATE = setOf("bab1_akhir_terlambat")
    private val PISAH = setOf("bab1_akhir_pisah")
    const val QUIET_DAYS = 14

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = NOT_LATE + none)

    private fun t(text: String) = Msg(false, text)

    val beats: List<Beat> = listOf(
        // The "Menyusul" ending: the exchange answer came (Surel, day 120); Aira hears it the next evening.
        Beat("aira_susul_hasil", "aira", Cond(dayFrom = 121, from = 19 * 60, all = LIFE + setOf("bab1_akhir_susul"), none = NOT_LATE), listOf(
            t("{nama}, Kak Dita bilang surel pertukaranmu sudah datang"),
            t("Kamu nggak harus cerita sekarang kalau belum mau. Aku di sini"),
        ), listOf(
            Reply("Belum lolos, Ra. Tempatnya cuma dua.", listOf(love(2), Percaya.honest("aira")), listOf(t("Aku sedih. Tapi aku bangga kamu sudah mencoba"), t("Kota Pelabuhan nggak ke mana-mana. Liburan nanti, aku yang pulang ke Bukit Senja"))),
            Reply("Nggak apa-apa. Kita tetap telepon.", listOf(love(1)), listOf(t("Iya. Tetap telepon"), t("Aku simpan kursi di dermaga buat kamu, suatu hari"))),
        )),
        Beat("aira_s2b", "aira", d(190, 20), listOf(
            t("UTS di sini selesai! Aku hampir menangis di ujian Kimia Dasar"),
            t("Tapi temanku traktir es kelapa di pelabuhan. Hidup kembali"),
            t("UTS-mu gimana, {nama}?"),
        ), listOf(
            Reply("Lancar. Statistika masih musuhku, tapi aku menang tipis.", listOf(love(1)), listOf(t("Hahaha. Kamu selalu menang tipis"), t("Dari dulu"))),
            Reply("Berat, Ra. Tapi sudah lewat.", listOf(love(1)), listOf(t("Yang penting sudah lewat"), t("Bangga sama kamu"))),
        )),
        Beat("aira_s2c", "aira", d(240, 20), listOf(
            t("Di sini ada mercusuar tua dekat kampus"),
            t("Tiap sore lampunya berputar. Aku sering duduk di bawahnya"),
            t("Rasanya kayak Bukit Senja versi laut"),
        ), listOf(
            Reply("Kirim fotonya, Ra. Aku mau lihat.", listOf(love(1)), listOf(t("Nanti sore ya. Cahayanya lagi bagus"), t("Kamu harus lihat langsung suatu hari"))),
            Reply("Bukit Senja tetap nomor satu.", listOf(love(1)), listOf(t("Iya, iya. Nomor satu"), t("Mercusuarnya nomor dua"))),
        )),
        // Day 294 is 5 September a year on: a year to the day since she moved (day 14).
        Beat("aira_s2d", "aira", d(294, 20), listOf(
            t("Hari ini tepat setahun sejak aku pindah"),
            t("Aku buka lagi foto lentera kita. Masih yang paling aku suka"),
            t("Setahun ternyata cepat ya"),
        ), listOf(
            Reply("Cepat. Tapi aku ingat semua harinya.", listOf(love(2), flag(MOON_CALLS)), listOf(t("Aku juga"), t("Mulai purnama depan, kita lihat bulan bareng lewat telepon ya"), t("Malamnya kamu yang telepon, jam tujuh sampai sebelas"))),
            Reply("Setahun lagi juga pasti cepat.", listOf(love(1)), listOf(t("Semoga"), t("Jaga dirimu di sana"))),
        )),
        Beat("aira_s3a", "aira", d(300, 20), listOf(
            t("Aku jadi asisten praktikum! Mengajari anak semester satu menimbang zat"),
            t("Satu anak menumpahkan larutan ke sepatuku. Aku jadi ingat aku dulu"),
        ), listOf(
            Reply("Kamu pasti asisten yang sabar.", listOf(love(1)), listOf(t("Sabar di luar, panik di dalam"), t("Kamu juga jadi kakak tingkat kan?"), t("Kita sama-sama tua sekarang"))),
        )),
        Beat("aira_s3b", "aira", d(352, 20), listOf(
            t("Angin barat sampai juga di Kota Pelabuhan. Kapal-kapal tidak berangkat"),
            t("Aku kepikiran ayahmu. Beliau sehat?"),
        ), listOf(
            Reply("Sehat, Ra. Ayah libur melaut, malah jadi rajin memperbaiki jaring.", listOf(love(1), friend("ayah", 1)), listOf(t("Syukurlah"), t("Salam buat Ayah dan Ibu ya"), t("Bilang Nadia aku kangen"))),
        )),
        Beat("aira_s3c", "aira", d(365, 20), listOf(
            t("Libur semester nanti aku pulang ke Kota Senja!"),
            t("{tg:396} sampai {tg:399}. Siangnya aku kosong"),
            t("Bukit Senja? Aku bawa roti dari Pelabuhan lagi"),
        ), listOf(
            Reply("Iya! Aku tunggu di Bukit Senja.", listOf(love(2), flag("aira_kunjung_s3")), listOf(t("Yay"), t("Kali ini jangan sampai batal ya, hehe"))),
            Reply("Maaf, Ra. Libur nanti aku di desa.", listOf(love(-1)), listOf(t("Oh. Oke"), t("Lain kali ya. Salam buat Nadia"))),
        )),
        Beat("aira_s3d", "aira", d(400, 10, all = setOf("aira_kunjung_s3"), none = setOf("aira_kunjung_selesai")), listOf(
            t("Aku sudah di kereta pulang ke Pelabuhan"),
            t("Kemarin aku duduk di bangku bukit sendirian, makan rotinya berdua sama burung gereja"),
            t("Nggak apa-apa. Kita masih punya banyak libur"),
        ), listOf(
            Reply("Maaf, Ra. Aku benar-benar lupa waktu.", listOf(love(1)), listOf(t("Aku tahu kamu sibuk"), t("Telepon aku malam ini ya"))),
        )),
        Beat("aira_s4a", "aira", d(430, 20), listOf(
            t("Aku ikut seleksi magang di laboratorium pelabuhan"),
            t("Wawancaranya pakai bahasa Inggris. Doakan aku nggak gagap"),
        ), listOf(
            Reply("Kamu pasti bisa. Ingat waktu kamu baca puisi di SD?", listOf(love(2)), listOf(t("Yang aku menangis di tengah?"), t("Hahaha. Oke, aku lebih siap dari itu"), t("Makasih, {nama}"))),
        )),
        Beat("aira_s4b", "aira", d(470, 20), listOf(
            t("AKU LOLOS MAGANG"),
            t("Mulai semester depan aku di laboratorium kualitas air laut"),
            t("Orang pertama yang aku kabari: kamu"),
        ), listOf(
            Reply("Selamat, Ra! Aku bangga sekali.", listOf(love(2)), listOf(t("Makasih"), t("Nanti aku cerita soal air laut sampai kamu bosan"))),
        )),
        Beat("aira_s4c", "aira", d(505, 20), listOf(
            t("Kata Ibuku, Nadia mau SMA di kota ya? Atau sudah?"),
            t("Bilang ke dia, kalau perlu kakak kedua, ada aku"),
        ), listOf(
            Reply("Nanti aku sampaikan. Dia pasti senang.", listOf(love(1), friend("nadia", 1)), listOf(t("Nadia dulu suka ikut kita ke bukit"), t("Sekarang sudah SMA"), t("Waktu cepat sekali"))),
        )),
        Beat("aira_s4d", "aira", d(546, 21, 30), listOf(
            t("Malam ini bulannya bagus"),
            t("Aku lihat bulan dari sini juga. Hampir dua tahun, {nama}"),
        ), listOf(
            Reply("Dari Bukit Senja juga kelihatan. Hampir dua tahun, Ra.", listOf(love(2)), listOf(t("Kita lihat bulan yang sama"), t("Masih"), t("Selamat malam"))),
        )),
        Beat("aira_s4e", "aira", d(560, 21), listOf(
            t("Semester empat selesai. Separuh jalan, katanya"),
            t("Separuh jalan berikutnya, semoga kita lebih sering ketemu"),
        ), listOf(
            Reply("Semoga. Aku akan usahakan.", listOf(love(1), flag(MOON_CALLS)), listOf(t("Aku juga"), t("Tiap purnama kita telepon ya, kamu yang telepon"), t("Janji"))),
        )),
    ) + (1..6).map { k ->
        val lines = listOf(
            listOf("{nama}, lagi sibuk ya?", "Nggak apa-apa. Aku cuma kangen ngobrol"),
            listOf("Hari ini aku lewat toko roti yang mirip di dekat stasiun Senja", "Jadi ingat kamu. Kamu baik-baik saja?"),
            listOf("Sudah dua minggu kita nggak ngobrol", "Aku tahu kuliahmu padat. Kabari kalau sempat ya"),
            listOf("Tadi aku lihat senja dari mercusuar", "Kamu lagi lihat langit juga nggak?"),
            listOf("Aku kangen suaramu", "Nggak harus telepon. Satu pesan juga cukup"),
            listOf("Masih ingat aku kan? Hehe", "Bercanda. Semoga harimu baik"),
        )[k - 1]
        Beat("aira_rindu_$k", "aira", Cond(all = LIFE + setOf("aira_rindu_$k"), none = NOT_LATE + PISAH, from = 19 * 60), lines.map { t(it) }, listOf(
            Reply("Maaf, Ra. Aku baik. Kamu gimana?", listOf(love(1)), listOf(t("Aku baik juga"), t("Senang dengar kabarmu"))),
            Reply("Lagi banyak tugas. Nanti aku telepon.", listOf(flag("aira_janji_tel_$k")), listOf(t("Oke, aku tunggu"), t("Malam ini jam tujuh sampai sepuluh aku di kamar"), t("Jangan lupa makan"))),
        ))
    } + (1..6).map { k ->
        // After "Perpisahan" (you kept your distance at the festival): polite, a little awkward, no "kangen".
        val lines = listOf(
            listOf("Hai. Sudah lama ya", "Aku cuma mau tanya kabar. Nggak usah dibalas kalau sibuk"),
            listOf("Tadi aku lewat toko roti yang mirip di dekat stasiun Senja", "Ya sudah, itu saja. Semoga kuliahmu lancar"),
            listOf("Hai. Aku nggak tahu harus mulai dari mana", "Semoga kamu baik-baik saja di sana"),
            listOf("Aku lihat senja dari mercusuar tadi", "Entah kenapa aku jadi ingat Bukit Senja. Maaf, random"),
            listOf("Hai. Ibuku titip salam buat ibumu", "Itu saja. Hehe"),
            listOf("Sudah lama ya kita nggak ngobrol", "Nggak apa-apa. Aku cuma memastikan kamu baik"),
        )[k - 1]
        Beat("aira_rindu_pisah_$k", "aira", Cond(all = LIFE + PISAH + setOf("aira_rindu_$k"), none = NOT_LATE, from = 19 * 60), lines.map { t(it) }, listOf(
            Reply("Aku baik, Ra. Makasih sudah tanya.", listOf(love(1)), listOf(t("Syukurlah"), t("Jaga dirimu"))),
            Reply("Iya. Kamu juga ya.", emptyList(), listOf(t("Iya"))),
        ))
    }

    /** Set when Aira and you agree to call on full-moon nights: from then the call goes through on each (19.00 to 23.00). */
    const val MOON_CALLS = "aira_telepon_purnama"
    /** Full-moon nights after Bab 1 for Aira's calls (not the night of her own purnama call, day 341). */
    val moonDays: List<Int> by lazy { (World.LAST_DAY + 1..Life.WRITTEN_DAYS).filter { Life.fullOn(it) && it !in 340..342 } }

    private val moonTalk = listOf(
        listOf("Purnama, {nama}. Aku sudah di jendela dari tadi", "Kamu lihat juga? Bulannya bulat sekali malam ini"),
        listOf("Hai. Di sini anginnya kencang, tapi bulannya jelas", "Tiap purnama aku jadi ingat lentera kita"),
        listOf("Akhirnya kamu telepon. Aku sengaja belum tidur", "Ceritain harimu, sambil kita lihat bulan yang sama"),
    )

    val calls: List<Call> = (1..6).map { k ->
        // "Nanti aku telepon" in a rindu message: she waits that evening, and later evenings too, until you call.
        Call("aira_janji_tel_$k", "aira", false, Cond(from = 19 * 60, until = 22 * 60, all = LIFE + setOf("aira_janji_tel_$k"), none = NOT_LATE), listOf(
            Say("Aira", "Halo? Kamu beneran telepon. Aku kira lupa.", Mood.SENYUM),
            Say("Aira", "Nggak usah lama. Aku cuma mau dengar suaramu, lalu kamu lanjut tugas."),
            Choose(listOf(
                Option("\"Maaf baru sempat, Ra.\"", listOf(love(1)), listOf(Say("Aira", "Nggak apa-apa. Yang penting kamu telepon."))),
                Option("\"Ceritakan harimu dulu.\"", listOf(love(1)), listOf(Say("Aira", "Oke. Pendek saja, janji. Tadi pagi..."))),
            )),
        ))
    } + moonDays.mapIndexed { i, day ->
        val talk = moonTalk[i % moonTalk.size]
        Call("aira_purnama_$day", "aira", false, Cond(dayFrom = day, dayTo = day, from = 19 * 60, until = 23 * 60, all = LIFE + setOf(MOON_CALLS), none = NOT_LATE), listOf(
            Say("Aira", talk[0], Mood.SENYUM),
            Say("Aira", talk[1]),
            Say("", "Kalian bicara pelan sambil memandang bulan yang sama dari dua kota."),
        ), effects = listOf(love(1), Effect.Need(Needs.WARAS, 5)))
    } + listOf(
        Call("aira_call_s2", "aira", true, Cond(dayFrom = 213, dayTo = 213, from = 21 * 60, all = LIFE, none = NOT_LATE), listOf(
            Say("Aira", "Halo? Akhirnya diangkat. Aku cuma mau dengar suaramu."),
            Say("Aira", "Di sini baru hujan. Kamarku bau tanah basah, kayak Kota Senja."),
            Choose(listOf(
                Option("\"Aku juga kangen, Ra.\"", listOf(love(2)), listOf(Say("Aira", "Hehe. Sudah, itu saja yang mau aku dengar."))),
                Option("\"Ceritakan harimu.\"", listOf(love(1)), listOf(Say("Aira", "Panjang. Kamu yakin? Oke, dari pagi ya..."))),
            )),
            Say("", "Kalian bicara sampai baterai ponselmu tinggal sepuluh persen."),
        )),
        Call("aira_call_s3", "aira", true, Cond(dayFrom = 341, dayTo = 341, from = 21 * 60, all = LIFE, none = NOT_LATE), listOf(
            Say("Aira", "Purnama, {nama}. Kamu lihat ke luar?"),
            Say("", "Kamu membuka jendela kos. Bulannya bulat sempurna di atas atap tetangga."),
            Say("Aira", "Aku juga lagi lihat. Jadi kita lihat bulan yang sama.", Mood.SENYUM),
            Choose(listOf(
                Option("\"Seperti malam festival.\"", listOf(love(2)), listOf(Say("Aira", "Iya. Bedanya, sekarang lenteranya di dalam kepala.", Mood.SENYUM))),
                Option("\"Kamu masih ingat semuanya ya.\"", listOf(love(1)), listOf(Say("Aira", "Mana mungkin lupa."))),
            )),
        )),
        Call("aira_call_s4", "aira", true, Cond(dayFrom = 481, dayTo = 481, from = 21 * 60, all = LIFE, none = NOT_LATE), listOf(
            Say("Aira", "Hari pertama magang! Aku memakai jas laboratorium yang kebesaran."),
            Say("Aira", "Kepala lab bilang aku teliti. Kata itu aku simpan baik-baik."),
            Choose(listOf(
                Option("\"Dari dulu kamu memang teliti.\"", listOf(love(2)), listOf(Say("Aira", "Kamu satu-satunya yang bilang begitu sejak SD.", Mood.SENYUM))),
                Option("\"Jangan lupa istirahat.\"", listOf(love(1)), listOf(Say("Aira", "Iya, iya. Kamu juga."))),
            )),
        )),
    )

    val voicemail = mapOf(
        "aira_call_s2" to "Halo, {nama}. Ini Aira. Cuma kangen dengar suaramu. Telepon balik kalau sempat ya.",
        "aira_call_s3" to "Halo, {nama}. Malam ini purnama. Lihat ke luar jendela ya. Telepon aku kalau sempat.",
        "aira_call_s4" to "Halo, {nama}. Aku mulai magang hari ini! Mau cerita. Telepon balik ya.",
    )

    val scenes = listOf(
        Scene("aira_kunjung", "Bukit Senja bersama {lead}", Cond(dayFrom = 396, dayTo = 399, from = 11 * 60, until = 17 * 60, at = "bukit", all = LIFE + setOf("aira_kunjung_s3")), listOf(
            Say("", "Aira sudah duduk di bangku dekat pohon, rambutnya lebih pendek dari yang kamu ingat. Bungkusan roti di pangkuannya."),
            Say("Aira", "Kamu tambah hitam. Kebanyakan di lapangan ya?", Mood.SENYUM),
            Say("", "Kalian bercerita soal adik tingkat, mercusuar, Nadia yang tumbuh cepat, dan ombak di dua kota."),
            Choose(listOf(
                Option("Menunjukkan pohon mangga yang kamu tanam dari jauh", listOf(love(2)), listOf(
                    Say("Aira", "Kamu menanam pohon? Kamu yang dulu menyiram kaktus sampai busuk?", Mood.SENYUM))),
                Option("Diam saja, menikmati angin siang", listOf(love(1)), listOf(
                    Say("", "Kalian diam lama. Ternyata diam berdua masih terasa sama nyamannya."))),
            )),
            Say("Aira", "Libur depan lagi ya. Janji.", Mood.SENYUM),
        ), effects = listOf(love(2), flag("aira_kunjung_selesai"), Effect.Need(Needs.WARAS, 15))),
    )

    private val calendarFixed = listOf(
        CalEvent(396, "12.00", "Bertemu {lead} di Bukit Senja (sampai {tgl:399})", Cond(all = LIFE + setOf("aira_kunjung_s3")), open = "map:bukit"),
    )

    /**
     * After Bab 1 (except "Terlambat"): two weeks without a word from you and Aira writes first,
     * up to six times over the two years, a few weeks apart. It costs no closeness.
     */
    fun nightly(e: Engine) {
        val w = e.w
        if (!w.has(Life.DONE) || w.has("bab1_akhir_terlambat") || w.day > Life.WRITTEN_DAYS) return
        if (w.day - Romance.lastTouchDay(w, "aira") < QUIET_DAYS) return
        val sent = (1..6).count { w.has("aira_rindu_$it") }
        if (sent >= 6) return
        val last = w.vars["aira_rindu_hari"] ?: 0
        if (w.day - last < QUIET_DAYS) return
        w.flags += "aira_rindu_${sent + 1}"
        w.vars["aira_rindu_hari"] = w.day
    }

    /** Full-moon calls in Kalender, once the two of you agreed on them. */
    val calendar: List<CalEvent> by lazy { moonDays.map { day ->
        CalEvent(day, "19.00", "Purnama: telepon {lead} (sampai 23.00)", Cond(all = LIFE + setOf(MOON_CALLS), none = NOT_LATE), open = "phone")
    } + calendarFixed }

    /** Days since you last wrote to or heard from Aira, for the end-of-day card. */
    fun quietDays(w: World): Int = w.day - Romance.lastTouchDay(w, "aira")
}
