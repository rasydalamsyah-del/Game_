package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Semester two, first half (docs/CERITA-LANJUTAN.md): Bab 9 "Semester dua" (days 141 to 154),
 * Bab 10 "Malam keakraban" (155 to 182) and Bab 11 "UTS kedua" (183 to 196). Lectures start on
 * Monday, day 143; the midterms run days 185 to 189 (Campus.UTS_WEEK in the second semester).
 * The student association (Fikri), the welcome camp at the beach, Salsa's photo contest, Reza's
 * band, and Putri finally saying no to her father.
 */
object ChatSem2a {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Bab 9. Day 141, Saturday: back to campus
        Beat("gkelas_s2a", "grup_kelas", d(141, 10), listOf(
            g("salsa", "Senin semester dua! Siapa yang sudah siap?"),
            g("gilang", "Aku siap secara fisik. Mental belum"),
            g("putri", "Jadwal praktikum sudah keluar. Kamis sore di laboratorium sosial"),
        ), listOf(
            Reply("Siap! Kangen kalian.", listOf(friend("salsa", 1)), listOf(g("salsa", "Aaa kami juga"), g("reza", "Biasa saja. Tapi iya"))),
            Reply("Gilang, mentalnya disiapkan dari sekarang.", listOf(friend("gilang", 1)), listOf(g("gilang", "Aku butuh bimbingan konseling"), g("putri", "Kamu butuh jadwal belajar"))),
        )),

        // ------------------------------------------------------------ Day 143, Monday: Pak Seno
        Beat("seno_s2a", "seno", d(143, 7, 30), listOf(
            t("Selamat datang di semester dua."),
            t("Mata kuliahnya berlanjut, ditambah praktikum tiap Kamis sore. UTS hari ke-185 sampai 189, UAS hari ke-248 sampai 252."),
            t("Kalau semester lalu ada yang berat, ceritakan ke saya. Semester baru, kesempatan baru."),
        ), listOf(
            Reply("Terima kasih, Pak. Saya mau lebih rapi semester ini.", listOf(friend("seno", 1)), listOf(t("Mulai dari kehadiran. Itu yang paling mudah dijaga."), t("Semangat."))),
            Reply("Baik, Pak.", emptyList(), listOf(t("Semoga lancar."), t("Pintu saya terbuka."))),
        )),

        // ------------------------------------------------------------ Day 144, Tuesday: the student association
        Beat("fikri_s2a", "fikri", d(144, 20, all = setOf("wakil_himpunan")), listOf(
            t("Wakil! Aku menang jadi ketua himpunan. Berarti kamu resmi wakilku"),
            t("Rapat pertama Kamis setelah praktikum. Agenda: malam keakraban mahasiswa di Pantai Senja"),
            t("Kamu yang pegang acara api unggun ya"),
        ), listOf(
            Reply("Siap, Ketua. Api unggun aman.", listOf(friend("fikri", 2), Effect.Var(Campus.SOSIAL, 2), flag("panitia_makrab"), flag("ikut_makrab")), listOf(t("Mantap. Aku urus konsumsi, tentu saja termos teh"), t("Kelompok 3 menguasai kampus"))),
            Reply("Aku bantu, tapi jangan aku yang bicara di depan ya.", listOf(friend("fikri", 1), flag("panitia_makrab"), flag("ikut_makrab")), listOf(t("Oke, kamu di belakang layar"), t("Nanti Gilang yang jadi MC, dia pasti mau"))),
        )),
        Beat("fikri_s2b", "fikri", d(144, 20, none = setOf("wakil_himpunan")), listOf(
            t("Aku jadi ketua himpunan. Doakan ya"),
            t("Kami bikin malam keakraban di Pantai Senja hari Sabtu, hari ke-162"),
            t("Kamu ikut, kan? Biayanya Rp 75.000, sudah makan dan tenda"),
        ), listOf(
            Reply("Ikut! Selamat, Pak Ketua.", listOf(friend("fikri", 1), flag("ikut_makrab")), listOf(t("Hahaha jangan panggil Pak"), t("Nanti aku catat namamu"))),
            Reply("Aku pikir-pikir dulu, Fik.", emptyList(), listOf(t("Oke. Pendaftaran sampai Kamis depan"), t("Semoga bisa ikut"))),
        )),

        // ------------------------------------------------------------ Day 150, Monday: Putri's weight
        Beat("putri_s2a", "putri", d(150, 21), listOf(
            t("Ayahku lihat rapor semester satu"),
            t("Katanya IP-ku kurang. Semester ini harus 4,00. Kalau tidak, aku pindah ke kedokteran di kota lain"),
            t("Aku nggak mau jadi dokter. Aku suka di sini"),
        ), listOf(
            Reply("Kamu sudah bilang ke ayahmu kalau kamu suka di sini?", listOf(friend("putri", 2), flag("putri_bicara")), listOf(t("Belum pernah. Aku takut"), t("Tapi mungkin memang harus"))),
            Reply("Ayo belajar bareng tiap Rabu. Biar nggak sendirian.", listOf(friend("putri", 2), flag("belajar_putri")), listOf(t("Mau. Tapi beneran belajar ya"), t("Makasih. Serius"))),
        )),

        // ------------------------------------------------------------ Day 152, Wednesday: Aira
        Beat("aira_s2a", "aira", Cond(dayFrom = 152, dayTo = 152, from = 20 * 60, all = LIFE, none = setOf("bab1_akhir_terlambat")), listOf(
            t("Semester dua di sini mulai berat. Laporan praktikum tiap minggu"),
            t("Tapi aku punya kebiasaan baru: tiap malam aku lihat bulan dari jendela kos"),
            t("Rasanya kayak masih di Bukit Senja sama kamu"),
        ), listOf(
            Reply("Aku juga suka lihat bulan dari kos, Ra.", listOf(love(1)), listOf(t("Berarti kita lihat bulan yang sama"), t("Selamat malam"))),
            Reply("Semangat laporannya. Jangan begadang.", listOf(love(1)), listOf(t("Siap, Bos"), t("Kamu juga ya"))),
        )),

        // ------------------------------------------------------------ Bab 10. Day 155, Saturday: the camp
        Beat("gk3_s2a", "grup_kelompok", d(155, 10), listOf(
            g("fikri", "Pengumuman resmi: malam keakraban Sabtu depan, hari ke-162, di Pantai Senja. Berangkat jam 3 sore"),
            g("gilang", "Aku bawa gitar Reza. Reza belum tahu"),
            g("nayla", "Aku belum pernah kemah"),
        ), listOf(
            Reply("Aku ikut. Nayla, nanti kita satu tenda kelompok.", listOf(friend("nayla", 1), flag("ikut_makrab")), listOf(g("nayla", "Hehe. Aku bawa senter dua"), g("fikri", "Sudah aku catat"))),
            Reply("Aku sif kerja hari itu.", listOf(flag("batal_makrab")), listOf(g("gilang", "Yaaah"), g("fikri", "Nanti kami kirim foto"))),
        ), effects = listOf(unlock("place:pantai"))),

        // ------------------------------------------------------------ Day 157, Monday: Salsa's contest
        Beat("salsa_s2a", "salsa", d(157, 19), listOf(
            t("Ada lomba foto kota: Wajah Kota Senja. Batasnya hari ke-171"),
            t("Aku mau memotret orang-orang yang bekerja subuh: nelayan, tukang sayur, penjaga palang kereta"),
            t("Temani aku motret subuh hari Sabtu ini? Aku takut sendirian"),
        ), listOf(
            Reply("Aku temani. Subuh di Stasiun?", listOf(friend("salsa", 2), flag("bantu_salsa")), listOf(t("Iya! Jam 5 di depan stasiun"), t("Bawa jaket, dingin"))),
            Reply("Aku nggak kuat bangun subuh, Sal. Semangat ya.", listOf(friend("salsa", 1)), listOf(t("Hahaha oke"), t("Nanti aku kirim hasilnya"))),
        )),

        // ------------------------------------------------------------ Day 160, Thursday: Reza's band
        Beat("reza_s2a", "reza", d(160, 20), listOf(
            t("Gilang mau bikin band. Namanya Senja Akustik. Aku gitar, dia kajon"),
            t("Kami butuh satu orang lagi. Nyanyi, atau minimal pegang jadwal"),
            t("Kamu mau?"),
        ), listOf(
            Reply("Aku pegang jadwal dan promosi.", listOf(friend("reza", 2), friend("gilang", 1), flag("gabung_band")), listOf(t("Manajer band. Keren"), t("Latihan tiap Jumat malam di kos Gilang"))),
            Reply("Aku jadi penonton paling depan saja.", listOf(friend("reza", 1)), listOf(t("Itu juga penting"), t("Kalau nanti main, kamu harus datang"))),
        )),

        // ------------------------------------------------------------ Day 176, Saturday: Salsa's result
        Beat("salsa_s2b", "salsa", d(176, 19, all = setOf("bantu_salsa")), listOf(
            t("AKU JUARA 2!!!"),
            t("Foto penjaga palang kereta yang subuh itu. Yang kamu pegangi payungnya"),
            t("Mama datang ke pengumumannya. Dia peluk aku"),
        ), listOf(
            Reply("Selamat, Sal! Kamu pantas dapat itu.", listOf(friend("salsa", 2)), listOf(t("Makasih sudah percaya duluan sebelum Mama"), t("Nanti aku traktir"))),
        ), effects = listOf(flag("salsa_juara"))),

        // ------------------------------------------------------------ Day 175, Friday: Damar at a crossroads
        Beat("damar_s2a", "damar", d(175, 20), listOf(
            t("Bengkel besar di jalan utama menawariku kerja. Gajinya lumayan"),
            t("Tapi kalau aku ke sana, bengkel Bapak tinggal Bapak sendiri"),
            t("Menurutmu gimana?"),
        ), listOf(
            Reply("Tanya Bapak dulu. Mungkin Bapak justru mau kamu belajar di sana.", listOf(friend("damar", 2), flag("damar_tanya_bapak")), listOf(t("Hmm. Iya juga. Bapak nggak pernah melarang"), t("Makasih ya. Kamu selalu tenang soal beginian"))),
            Reply("Bengkel Bapak sudah bertahan. Teruskan di situ.", listOf(friend("damar", 1), flag("damar_tetap")), listOf(t("Iya. Cuci motor Minggu masih jalan"), t("Bengkel ini belum selesai"))),
        )),

        // ------------------------------------------------------------ Day 178, Monday: Wulan's library
        Beat("wulan_s2a", "wulan", d(178, 16), listOf(
            t("Aku jadi relawan di perpustakaan SD Tunas Senja tiap Sabtu pagi"),
            t("Anak-anak kelas 3 minta dibacakan cerita. Kayak kita dulu"),
            t("Sabtu ini ikut? Hari ke-183"),
        ), listOf(
            Reply("Ikut! Aku bacakan cerita nelayan.", listOf(friend("wulan", 2), flag("relawan_sd")), listOf(t("Wah, pasti mereka suka"), t("Jam 8 ya. Kita lihat pohon mangga sekalian"))),
            Reply("Sabtu itu aku belajar UTS, Lan.", listOf(friend("wulan", 1)), listOf(t("Oh iya, minggu depan UTS ya"), t("Semangat! Lain kali"))),
        )),

        // ------------------------------------------------------------ Bab 11. Day 183, Saturday: midterms again
        Beat("seno_s2b", "seno", d(183, 9), listOf(
            t("Pengingat: UTS semester dua mulai Senin, hari ke-185 sampai 189."),
            t("Kalian sudah tahu caranya sekarang. Tidur cukup, sarapan, datang tepat waktu."),
            t("Satu lagi: Putri dari kelasmu minta konsultasi minggu depan. Kalau kamu temannya, temani dia."),
        ), listOf(
            Reply("Baik, Pak. Saya temani Putri.", listOf(friend("seno", 1), friend("putri", 1), flag("temani_putri")), listOf(t("Terima kasih."), t("Teman yang hadir itu penting."))),
            Reply("Siap, Pak.", emptyList(), listOf(t("Semoga lancar UTS-nya."), t("Sampai jumpa."))),
        )),

        // ------------------------------------------------------------ Day 186, Tuesday: Gilang
        Beat("gilang_s2a", "gilang", d(186, 13, all = setOf("ajari_gilang"), none = setOf("gilang_uts2_jelek")), listOf(
            t("UTS Statistika barusan"),
            t("AKU BISA KERJAKAN SEMUA. Pertama kali seumur hidup"),
            t("Ini gara-gara belajar tiap Selasa sama kamu"),
        ), listOf(
            Reply("Itu kerjamu sendiri, Lang. Aku cuma menemani.", listOf(friend("gilang", 2)), listOf(t("Tetap saja. Es teh seumur hidup buatmu"), t("Rahasia kita masih aman ya"))),
        ), effects = listOf(flag("gilang_bangkit"))),
        Beat("gilang_s2b", "gilang", d(186, 13, none = setOf("ajari_gilang")), listOf(
            t("UTS Statistika barusan"),
            t("Aku cuma bisa tiga soal dari sepuluh"),
            t("Kayaknya aku memang nggak bakat"),
        ), listOf(
            Reply("Bukan soal bakat. Mulai minggu ini kita belajar bareng tiap Selasa.", listOf(friend("gilang", 2), flag("ajari_gilang")), listOf(t("Serius kamu mau?"), t("Aku traktir es teh tiap Selasa"))),
            Reply("Masih ada UAS, Lang. Tenang.", listOf(friend("gilang", 1)), listOf(t("Iya... semoga"), t("Makasih"))),
        ), effects = listOf(flag("gilang_uts2_jelek"))),

        // ------------------------------------------------------------ Day 190, Saturday: Putri decides
        Beat("putri_s2b", "putri", d(190, 19, all = setOf("putri_bicara"), none = setOf("putri_belum_bicara")), listOf(
            t("Aku sudah bicara sama Ayah. Ditemani Pak Seno"),
            t("Aku bilang aku suka ilmu sosial, dan aku mau jadi peneliti"),
            t("Ayah diam lama. Lalu bilang: kalau begitu, jadilah peneliti yang baik"),
        ), listOf(
            Reply("Putri, aku bangga sama kamu.", listOf(friend("putri", 3), Percaya.honest("putri")), listOf(t("Aku juga bangga sama diriku. Pertama kali"), t("Makasih sudah menyuruhku bicara"))),
        ), effects = listOf(flag("putri_bebas"))),
        Beat("putri_s2c", "putri", d(190, 19, none = setOf("putri_bicara")), listOf(
            t("UTS-ku bagus, tapi Ayah bilang belum cukup"),
            t("Aku capek terus mengejar angka orang lain"),
            t("Menurutmu aku harus bilang ke Ayah?"),
        ), listOf(
            Reply("Iya. Kamu berhak memilih jalanmu sendiri.", listOf(friend("putri", 2), flag("putri_bicara")), listOf(t("Aku coba minggu depan. Pak Seno mau menemani"), t("Doakan ya"))),
            Reply("Pelan-pelan saja. Yang penting kamu sehat.", listOf(friend("putri", 1)), listOf(t("Iya. Makasih"), t("Kamu teman yang baik"))),
        ), effects = listOf(flag("putri_belum_bicara"))),
    )

    val scenes = listOf(
        Scene("subuh_salsa", "Subuh bersama Salsa", Cond(dayFrom = 162, dayTo = 162, from = 4 * 60 + 30, until = 7 * 60, at = "stasiun", all = LIFE + setOf("bantu_salsa")), listOf(
            Say("", "Kota masih gelap. Lampu stasiun kuning, dan penjaga palang kereta menyeruput kopi dari gelas plastik."),
            Say("Salsa", "Pegang payung ini di atasnya, ya. Jangan sampai bayanganmu masuk.", Mood.SENYUM),
            Say("", "Kereta pertama lewat. Salsa memotret tanpa bernapas. Penjaga palang itu tersenyum tepat ketika lampu kereta menyorot wajahnya."),
            Say("Salsa", "Itu. Itu fotonya.", Mood.KAGET),
        ), effects = listOf(friend("salsa", 1), Effect.Need(Needs.ENERGI, -10))),
        Scene("makrab", "Malam keakraban", Cond(dayFrom = 162, dayTo = 162, from = 15 * 60, until = 22 * 60, at = "pantai", all = LIFE + setOf("ikut_makrab"), none = setOf("batal_makrab")), listOf(
            Say("", "Tenda-tenda berdiri di pasir. Matahari turun ke laut, dan api unggun mulai menyala."),
            Say("Gilang", "Permainan wajib malam keakraban: jujur atau tantangan!", Mood.SENYUM),
            Say("", "Botol berputar dan berhenti di depanmu. Nayla yang bertanya, pelan."),
            Say("Nayla", "Apa yang paling kamu takutkan sejak pindah ke kota?"),
            Choose(listOf(
                Option("Menjawab jujur: takut mengecewakan keluarga di desa", listOf(Percaya.honest("nayla"), friend("nayla", 2), flag("jujur_makrab")), listOf(
                    Say("", "Api unggun berderak. Tidak ada yang tertawa."),
                    Say("Nayla", "Aku juga. Persis itu.", Mood.SEDIH),
                    Say("Fikri", "Kita semua anak rantau di sini. Berarti kita saling jaga.", Mood.SENYUM))),
                Option("Bercanda: takut kehabisan pulsa", listOf(friend("gilang", 1)), listOf(
                    Say("", "Semua tertawa. Nayla ikut tersenyum, tapi matanya masih menunggu jawaban yang lain."))),
            )),
            Say("", "Malam itu kalian tidur dengan pasir di mana-mana dan suara ombak sebagai lagu pengantar."),
        ), effects = listOf(flag("makrab"), friend("fikri", 1), Effect.Need(Needs.WARAS, 15), Effect.Need(Needs.ENERGI, -10), Effect.Money(-75_000, "Iuran malam keakraban"))),
        Scene("relawan_sd", "Perpustakaan SD", Cond(dayFrom = 183, dayTo = 183, from = 7 * 60 + 30, until = 12 * 60, at = "sekolah", all = LIFE + setOf("relawan_sd")), listOf(
            Say("", "Perpustakaan SD Tunas Senja kecil dan berdebu. Lima belas anak duduk bersila di tikar."),
            Say("", "Kamu membacakan cerita tentang nelayan dan perahunya. Seorang anak bertanya apakah nelayan takut ombak."),
            Say("Wulan", "Kamu bacanya kayak sudah pernah ke laut beneran.", Mood.SENYUM),
            Say("", "Sepulangnya kalian mampir ke pohon mangga. Sudah setinggi pinggang, daunnya hijau tua sekarang."),
        ), effects = listOf(friend("wulan", 2), Effect.Var(Campus.SOSIAL, 2), flag("baca_sd"))),
    )

    val calendar = listOf(
        CalEvent(162, "05.00", "Memotret subuh bersama Salsa di Stasiun", Cond(all = LIFE + setOf("bantu_salsa")), open = "map:stasiun"),
        CalEvent(162, "15.00", "Malam keakraban di Pantai Senja (iuran Rp 75.000)", Cond(all = LIFE + setOf("ikut_makrab"), none = setOf("batal_makrab")), open = "map:pantai"),
        CalEvent(183, "08.00", "Relawan perpustakaan SD bersama Wulan", Cond(all = LIFE + setOf("relawan_sd")), open = "map:sekolah"),
        CalEvent(185, "08.00", "UTS semester dua mulai", Cond(all = LIFE), open = "map:kantor"),
    )
}
