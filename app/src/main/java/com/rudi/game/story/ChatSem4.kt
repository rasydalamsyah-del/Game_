package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Year two, semester four (days 421 to 560, docs/CERITA-LANJUTAN.md): Bab 21 "Pemilihan himpunan"
 * (421 to 434), Bab 22 "Lomba karya tulis" (435 to 462), Bab 23 "UTS keempat" (463 to 476),
 * Bab 24 "Nadia ke kota" (477 to 511), Bab 25 "UAS keempat" (512 to 532) and Bab 26 "Dua tahun"
 * (533 to 560). Lectures from Monday, day 423; midterms days 465 to 469; finals days 528 to 532;
 * the break from day 533. Fikri's term ends and you can stand for the association; the village
 * study becomes an essay contest; Reza's band records a song; Nadia starts high school in the city
 * (or stays in the village); and Pak Seno brings up community service (KKN) for next year.
 */
object ChatSem4 {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Bab 21. Day 423, Monday: who leads next
        Beat("fikri_s4a", "fikri", d(423, 20), listOf(
            t("Masa jabatanku selesai bulan ini. Pemilihan ketua himpunan hari Jumat, hari ke-434"),
            t("Banyak yang menyebut namamu. Anak-anak baru yang dulu kamu dampingi juga"),
            t("Mau maju? Aku jadi tim suksesmu"),
        ), listOf(
            Reply("Aku maju, Fik. Tapi kamu yang bikin poster.", listOf(friend("fikri", 2), flag("calon_ketua")), listOf(t("Poster dengan termos teh sebagai lambang"), t("Bercanda. Aku mulai besok"))),
            Reply("Aku dukung Putri saja. Dia lebih rapi dari aku.", listOf(friend("fikri", 1), friend("putri", 1), flag("dukung_putri_ketua")), listOf(t("Wah, ide bagus. Aku tanya dia"), t("Kamu memang tahu orang"))),
        )),
        Beat("fikri_s4b", "fikri", d(434, 19, all = setOf("calon_ketua")), listOf(
            t("HASIL PEMILIHAN"),
            t("Kamu menang. Selisih tiga puluh suara"),
            t("Anak-anak baru memilihmu hampir semua. Katanya karena kertas berisi nomor ibu kos itu"),
        ), listOf(
            Reply("Makasih, Fik. Aku nggak akan bisa tanpa kamu.", listOf(friend("fikri", 2), Effect.Var(Campus.SOSIAL, 4)), listOf(t("Selamat, Ketua"), t("Rapat pertama Kamis. Jangan lupa termos"))),
        ), effects = listOf(flag("ketua_himpunan"))),
        Beat("putri_s4a", "putri", d(434, 19, all = setOf("dukung_putri_ketua")), listOf(
            t("Aku menang jadi ketua himpunan"),
            t("Dua tahun lalu aku bahkan nggak berani bilang tidak ke Ayah"),
            t("Kamu yang pertama nyebut namaku. Makasih"),
        ), listOf(
            Reply("Kamu pantas, Put. Selamat.", listOf(friend("putri", 3)), listOf(t("Aku mau kamu jadi penasihat. Nggak boleh nolak"), t("Hehe"))),
        )),

        // ------------------------------------------------------------ Bab 22. Day 435, Saturday: the essay contest
        Beat("seno_s4a", "seno", d(435, 9, all = setOf("jurnal_kampus")), listOf(
            t("Ada lomba karya tulis mahasiswa tingkat provinsi. Batas kirim hari ke-449."),
            t("Penelitian Tanjung Lentera kita bisa dikembangkan jadi karya tulis tentang nelayan dan musim angin barat."),
            t("Kamu, Putri dan Nayla bisa jadi satu tim. Saya pembimbingnya."),
        ), listOf(
            Reply("Kami ikut, Pak.", listOf(friend("seno", 1), flag("lomba_karya_tulis")), listOf(t("Bagus. Kirim kerangka tulisan minggu ini."), t("Jujur dan berdasarkan data, itu kuncinya."))),
            Reply("Semester ini saya penuh, Pak.", listOf(friend("seno", 1)), listOf(t("Saya mengerti."), t("Mungkin tahun depan."))),
        )),
        Beat("seno_s4b", "seno", d(435, 9, none = setOf("jurnal_kampus")), listOf(
            t("Ada lomba karya tulis mahasiswa tingkat provinsi. Batas kirim hari ke-449."),
            t("Kalau kamu punya ide tentang kehidupan di kampungmu, ini kesempatan."),
            t("Putri dan Nayla sedang mencari anggota tim."),
        ), listOf(
            Reply("Saya mau ikut tim mereka, Pak.", listOf(friend("seno", 1), flag("lomba_karya_tulis")), listOf(t("Bagus. Temui mereka di perpustakaan."), t("Saya tunggu kerangkanya."))),
            Reply("Terima kasih infonya, Pak.", emptyList(), listOf(t("Sama-sama."), t("Semoga lain kali."))),
        )),
        Beat("nayla_s4a", "nayla", d(456, 19, all = setOf("lomba_karya_tulis")), listOf(
            t("Pengumuman lomba sudah keluar"),
            t("Kita juara 2 tingkat provinsi! Dapat uang pembinaan Rp 1.500.000 dibagi tiga"),
            t("Aku nangis di perpustakaan. Penjaganya sampai kasih tisu"),
        ), listOf(
            Reply("Nayla! Kita berhasil!", listOf(friend("nayla", 2), friend("putri", 1)), listOf(t("Bagianmu tentang Ayahmu yang paling dipuji juri"), t("Kita rayakan di Kafe Lentera ya"))),
        ), effects = listOf(Effect.Money(500_000, "Juara 2 lomba karya tulis (bagianmu)"), flag("juara_karya_tulis"))),

        // ------------------------------------------------------------ Bab 23. Day 463, Saturday: the fourth midterms, and a song
        Beat("seno_s4c", "seno", d(463, 9), listOf(
            t("Pengingat: UTS semester empat hari ke-465 sampai 469."),
            t("Setelah semester ini, tahun depan ada Kuliah Kerja Nyata. Mulai pikirkan desa tujuan."),
            t("Semoga lancar."),
        ), listOf(
            Reply("Saya ingin KKN di Tanjung Lentera, Pak.", listOf(friend("seno", 1), flag("kkn_desa")), listOf(t("Itu bisa diusulkan."), t("Kamu sudah punya hubungan baik dengan warganya."))),
            Reply("Terima kasih, Pak. Saya pikirkan dulu.", emptyList(), listOf(t("Silakan."), t("Masih ada waktu."))),
        )),
        Beat("reza_s4a", "reza", d(470, 20), listOf(
            t("Senja Akustik rekam lagu pertama. Judulnya Peron Sore"),
            t("Liriknya tentang orang yang datang dari jauh, lalu merasa pulang di kota baru"),
            t("Itu tentang kamu sebenarnya. Jangan geer"),
        ), listOf(
            Reply("Aku dengar sekarang. Kamu hebat, Rez.", listOf(friend("reza", 2)), listOf(t("Gilang nangis waktu rekaman. Dia bilang kena debu"), t("Sabtu kami main di Kafe Lentera lagi"))),
        ), effects = listOf(flag("lagu_peron_sore"))),

        // ------------------------------------------------------------ Bab 24. Nadia comes to the city (or not)
        Beat("ibu_s4a", "ibu", d(477, 19), listOf(
            t("Nak, pengumuman SMA sudah keluar"),
            t("Nadia diterima di SMA Negeri 2 Kota Senja. Dan juga di SMA di desa"),
            t("Ibu dan Ayah ikut maunya Nadia. Tapi kami ingin tahu pendapatmu dulu"),
        ), listOf(
            Reply("Kalau dia mau di kota, aku yang jaga, Bu.", listOf(friend("ibu", 2), friend("nadia", 2), flag("nadia_ke_kota")), listOf(t("Ibu tenang kalau ada kamu"), t("Dia akan kos dekat kosmu, di tempat Bu Hartini"))),
            Reply("Di desa dia dekat Ibu dan Ayah. Itu juga berharga.", listOf(friend("ibu", 1), flag("nadia_di_desa")), listOf(t("Iya. Nadia juga bilang begitu semalam"), t("Dia akan sering telepon kamu"))),
        )),
        Beat("nadia_s4a", "nadia", d(492, 19, all = setOf("nadia_ke_kota")), listOf(
            t("Kak, aku sudah sampai kos! Bu Hartini galak tapi kasih teh"),
            t("Kamarku kecil tapi jendelanya menghadap Bukit Senja"),
            t("Besok antar aku ke sekolah ya? Sekali saja. Biar nggak nyasar"),
        ), listOf(
            Reply("Besok jam 6 Kakak jemput.", listOf(friend("nadia", 2), flag("antar_nadia_sma")), listOf(t("Jangan telat. Aku nggak mau terlambat di hari pertama"), t("Kayak Kakak dulu ke Bukit Senja, kata Aira"))),
        )),
        Beat("nadia_s4b", "nadia", d(493, 19, all = setOf("nadia_di_desa")), listOf(
            t("Kak, hari pertama SMA di desa"),
            t("Aku jadi ketua kelas! Kayak Kak Fikri katanya"),
            t("Nanti aku kuliah di kampusmu. Tunggu aku ya"),
        ), listOf(
            Reply("Kakak tunggu. Belajar yang rajin, Ketua.", listOf(friend("nadia", 2)), listOf(t("Siap, Kak"), t("Nanti aku telepon tiap Minggu"))),
        )),

        // ------------------------------------------------------------ Bab 25. Day 512, Saturday: the fourth finals
        Beat("seno_s4d", "seno", d(512, 9), listOf(
            t("Jadwal UAS semester empat: hari ke-528 sampai 532."),
            t("Dua tahun kuliah kalian akan selesai. Saya senang melihat perkembangan kelas ini."),
            t("Beasiswa prestasi tetap berlaku untuk IP 3,50 ke atas."),
        ), listOf(
            Reply("Terima kasih atas bimbingannya selama dua tahun, Pak.", listOf(friend("seno", 2)), listOf(t("Masih dua tahun lagi."), t("Jangan berpamitan dulu."))),
        )),

        // ------------------------------------------------------------ Bab 26. Two years
        Beat("gkelas_s4a", "grup_kelas", d(546, 17), listOf(
            g("salsa", "Dua tahun! Bukit Senja nanti malam, foto ketiga?"),
            g("reza", "Aku bawa gitar. Lagu Peron Sore versi akustik"),
            g("putri", "Aku bawa kue. Buatan sendiri, jangan protes"),
            g("gilang", "Aku bawa diri"),
        ), listOf(
            Reply("Aku datang. Jam 7 di Bukit Senja.", listOf(friend("salsa", 1), friend("reza", 1), friend("putri", 1), friend("gilang", 1), flag("bukit_dua_tahun")), listOf(g("fikri", "Termos teh siap"), g("nayla", "Aku bawa senter dua, seperti biasa"))),
        )),
        Beat("gkel_s4a", "grup_keluarga", d(560, 19), listOf(
            g("ibu", "Dua tahun, Nak. Separuh jalan"),
            g("ayah", "Lentera Kecil sudah dicat ulang. Biru, warna kampusmu"),
            g("nadia", "Aku juga mau kuliah di sana. Catat ya"),
            g("ibu", "Ibu doakan kalian berdua"),
        ), listOf(
            Reply("Dua tahun lagi. Aku sayang kalian.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ayah", "Ayah juga."), g("nadia", "Kakak lebay, edisi kedua"))),
        ), effects = listOf(flag("tahun2_selesai"))),
    )

    val scenes = listOf(
        Scene("kafe_juara", "Merayakan karya tulis", Cond(dayFrom = 457, dayTo = 457, from = 18 * 60 + 30, until = 22 * 60, at = "kafe", all = LIFE + setOf("juara_karya_tulis")), listOf(
            Say("", "Kafe Lentera, meja pojok yang sama dengan dua tahun lalu. Putri memesan kue cokelat, Nayla memesan teh."),
            Say("Putri", "Ayahku menelepon. Dia bilang bangga. Kata itu langka sekali dari dia.", Mood.SENYUM),
            Say("Nayla", "Ibuku mau memajang piagamnya di warung.", Mood.SENYUM),
            Say("", "Kamu mengirim foto piagam itu ke grup keluarga. Ayah membalas dengan satu kalimat panjang, pertama kalinya."),
        ), effects = listOf(friend("putri", 1), friend("nayla", 1), Effect.Need(Needs.WARAS, 15))),
        Scene("antar_nadia_sma", "Hari pertama Nadia", Cond(dayFrom = 493, dayTo = 493, from = 5 * 60 + 45, until = 7 * 60 + 30, at = "warung", all = LIFE + setOf("antar_nadia_sma")), listOf(
            Say("", "Nadia menunggu di depan Warung Bu Sri dengan seragam putih abu-abu yang masih kaku. Ia berjalan setengah langkah di belakangmu menuju SMA Negeri 2."),
            Say("Nadia", "Kak, kalau nanti aku nggak punya teman gimana?", Mood.SEDIH),
            Say("", "Kamu bercerita soal Nayla yang dulu takut bicara, dan Gilang yang dulu nilai Statistika-nya 41. Nadia tertawa."),
            Say("Nadia", "Oke. Aku masuk. Jangan lihat aku, malu.", Mood.SENYUM),
        ), effects = listOf(friend("nadia", 2), flag("nadia_hari_pertama"))),
        Scene("bukit_dua_tahun", "Dua tahun di Bukit Senja", Cond(dayFrom = 546, dayTo = 546, from = 18 * 60 + 30, until = 22 * 60, at = "bukit", all = LIFE + setOf("bukit_dua_tahun")), listOf(
            Say("", "Reza memetik lagu Peron Sore. Semua sudah hafal refrainnya."),
            Say("", "Salsa memasang kamera di atas batu dan berlari ke barisan. Lampu kota menyala di bawah kalian."),
            Say("Fikri", "Dua tahun lagi kita di sini, pakai toga.", Mood.SENYUM),
            Say("", "Kamu memandang kota itu lama. Kota yang dulu asing, sekarang penuh nama yang kamu kenal."),
        ), effects = listOf(flag("foto_dua_tahun"), Effect.Need(Needs.WARAS, 20))),
    )

    val calendar = listOf(
        CalEvent(434, "13.00", "Pemilihan ketua himpunan", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(449, "23.00", "Batas kirim lomba karya tulis", Cond(all = LIFE + setOf("lomba_karya_tulis"))),
        CalEvent(465, "08.00", "UTS semester empat mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(493, "06.00", "Mengantar Nadia ke SMA (bertemu di Warung Bu Sri)", Cond(all = LIFE + setOf("antar_nadia_sma")), open = "map:warung"),
        CalEvent(528, "08.00", "UAS semester empat mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(546, "19.00", "Foto dua tahun di Bukit Senja", Cond(all = LIFE + setOf("bukit_dua_tahun")), open = "map:bukit"),
    )
}
