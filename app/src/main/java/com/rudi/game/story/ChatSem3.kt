package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Year two, semester three (days 281 to 420, docs/CERITA-LANJUTAN.md): Bab 15 "Adik tingkat"
 * (281 to 294), Bab 16 "Proyek Pak Seno" (295 to 322), Bab 17 "UTS ketiga" (323 to 336),
 * Bab 18 "Penelitian di desa" (337 to 371), Bab 19 "UAS ketiga" (372 to 392) and Bab 20 "Buah
 * pertama" (393 to 420). The calendar repeats the first year: lectures from Monday, day 283,
 * midterms days 325 to 329, finals days 388 to 392, the break from day 393. New first-years
 * arrive, Pak Seno takes students to study the fishing village of Tanjung Lentera, and the mango
 * tree from Bab 3 bears its first fruit.
 */
object ChatSem3 {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Bab 15. Day 281, Saturday: year two
        Beat("gkelas_s3a", "grup_kelas", d(281, 10), listOf(
            g("salsa", "Kita resmi kakak tingkat! Senin mahasiswa baru masuk"),
            g("gilang", "Aku mau jadi kakak tingkat yang berwibawa"),
            g("putri", "Gilang, kamu masih pakai sandal jepit ke kelas"),
            g("reza", "Berwibawa dari pinggang ke atas"),
        ), listOf(
            Reply("Hahaha. Semangat tahun kedua, semuanya.", listOf(friend("salsa", 1)), listOf(g("salsa", "Tahun kedua, foto kedua di Bukit Senja nanti"), g("fikri", "Aku bawa termos lagi"))),
        )),
        Beat("fikri_s3a", "fikri", d(283, 20), listOf(
            t("Himpunan diminta mendampingi mahasiswa baru selama orientasi. Satu kakak untuk lima adik"),
            t("Kamu mau pegang satu kelompok? Ada anak dari desa pesisir juga, kayak kamu dulu"),
            t("Cuma tiga sore, Selasa sampai Kamis"),
        ), listOf(
            Reply("Mau. Aku tahu rasanya baru turun dari kereta.", listOf(friend("fikri", 1), flag("dampingi_maba"), Effect.Var(Campus.SOSIAL, 3)), listOf(t("Pas sekali. Nanti aku kenalkan"), t("Kamu kakak yang tepat"))),
            Reply("Semester ini aku mau fokus kuliah dan kerja, Fik.", listOf(friend("fikri", 1)), listOf(t("Oke, paham"), t("Semangat juga"))),
        )),
        Beat("ibu_s3a", "ibu", d(286, 19), listOf(
            t("Nak, Nadia sekarang kelas 3 SMP. Tahun depan masuk SMA"),
            t("Dia bilang mau SMA di kota, biar dekat kakaknya"),
            t("Ibu bingung. Biayanya, kosnya, umurnya baru 15"),
        ), listOf(
            Reply("Nanti kita bicarakan sama-sama, Bu. Aku bantu cari tahu.", listOf(friend("ibu", 1), friend("nadia", 1), flag("cari_sma_nadia")), listOf(t("Makasih, Nak. Ibu lega ada kamu"), t("Jangan bilang Nadia dulu ya"))),
            Reply("Di desa juga ada SMA yang bagus, Bu.", listOf(friend("ibu", 1)), listOf(t("Iya. Tapi Nadia keras kepala, kayak kamu"), t("Kita lihat nanti"))),
        )),

        // ------------------------------------------------------------ Bab 16. Day 295, Saturday: Pak Seno's project
        Beat("seno_s3a", "seno", d(295, 9), listOf(
            t("Selamat pagi. Saya sedang menyusun penelitian tentang kehidupan nelayan saat musim angin barat."),
            t("Lokasinya di Desa Tanjung Lentera. Saya dengar itu desamu."),
            t("Saya butuh dua asisten mahasiswa. Putri sudah setuju. Kamu mau jadi yang kedua?"),
        ), listOf(
            Reply("Mau, Pak. Saya kenal hampir semua nelayan di sana.", listOf(friend("seno", 2), flag("asisten_seno"), Effect.Var(Campus.AKADEMIK, 3)), listOf(t("Itu yang saya harapkan."), t("Rapat pertama Kamis sore di ruang dosen."))),
            Reply("Saya belum sanggup, Pak. Jadwal kerja saya padat.", listOf(friend("seno", 1)), listOf(t("Saya mengerti."), t("Kalau berubah pikiran, kabari saya."))),
        )),
        Beat("putri_s3a", "putri", d(297, 21, all = setOf("asisten_seno")), listOf(
            t("Kita satu tim penelitian! Aku senang banget"),
            t("Aku sudah bikin tabel jadwal wawancara. Warna-warni"),
            t("Kamu yang ngobrol sama nelayan ya. Aku yang mencatat. Aku masih kaku ngobrol sama orang baru"),
        ), listOf(
            Reply("Deal. Kamu catat, aku ngobrol.", listOf(friend("putri", 2)), listOf(t("Tim terbaik"), t("Ayahku sampai tanya, penelitian apa. Aku jawab dengan bangga"))),
        )),
        Beat("damar_s3a", "damar", d(304, 20), listOf(
            t("Ada kabar. Bengkel Bapak sekarang juga servis mesin perahu"),
            t("Gara-gara aku cerita soal mesin ayahmu, nelayan-nelayan dari pelabuhan kota datang ke sini"),
            t("Bapak bilang, ini rezeki dari temanmu"),
        ), listOf(
            Reply("Itu rezeki dari tanganmu sendiri, Mar.", listOf(friend("damar", 2)), listOf(t("Hehe. Tetap saja"), t("Nanti kalau aku buka cabang, namanya Bengkel Lentera"))),
        ), effects = listOf(flag("bengkel_perahu"))),
        Beat("nayla_s3a", "nayla", d(311, 21), listOf(
            t("Aku mau cerita sesuatu"),
            t("Semester ini aku berani presentasi tanpa catatan. Bu Laras sampai tepuk tangan"),
            t("Dulu aku nggak bisa ngomong di depan empat orang. Ingat?"),
        ), listOf(
            Reply("Ingat. Aku bangga sama kamu, Nay.", listOf(friend("nayla", 2)), listOf(t("Kamu yang pertama bilang nggak apa-apa diam dulu"), t("Makasih ya"))),
        )),

        // ------------------------------------------------------------ Bab 17. Day 323, Saturday: the third midterms
        Beat("seno_s3b", "seno", d(323, 9), listOf(
            t("Pengingat: UTS semester tiga {tgl:325} sampai {tgl:329}."),
            t("Bagi asisten penelitian: kunjungan ke Tanjung Lentera {tgl:344}, setelah UTS."),
            t("Semoga lancar."),
        ), listOf(
            Reply("Terima kasih, Pak.", listOf(friend("seno", 1)), listOf(t("Sama-sama."), t("Jangan begadang."))),
        )),
        Beat("gilang_s3a", "gilang", d(324, 19), listOf(
            t("Plot twist: aku jadi tutor Statistika untuk anak baru"),
            t("Pak Danu yang minta. Katanya aku contoh mahasiswa yang naik dari bawah"),
            t("Aku pakai cara kamu dulu. Pelan-pelan, tanpa ketawa"),
        ), listOf(
            Reply("Gilang tutor Statistika. Aku ikut bangga.", listOf(friend("gilang", 2)), listOf(t("Rahasia nilai 41 masih aman, kan?"), t("Hehe"))),
        )),

        // ------------------------------------------------------------ Bab 18. Day 337, Saturday: to the village
        Beat("ibu_s3b", "ibu", d(337, 10, all = setOf("asisten_seno")), listOf(
            t("Nak, Pak Seno dan temanmu Putri jadi datang Sabtu depan?"),
            t("Ibu mau masak besar. Ayah sudah bersihkan perahu, katanya mau ajak dosenmu melaut"),
            t("Ibu deg-degan, baru kali ini ada dosen datang ke rumah"),
        ), listOf(
            Reply("Iya, Bu. Masak seperti biasa saja, Pak Seno orangnya sederhana.", listOf(friend("ibu", 1)), listOf(t("Opor dan ikan bakar, sederhana kan?"), t("Hehe"))),
        )),
        Beat("nadia_s3a", "nadia", d(352, 20, all = setOf("ke_desa_penelitian")), listOf(
            t("Kak, waktu Pak Seno ke rumah, aku diam-diam dengar ngobrolnya"),
            t("Katanya anak desa juga bisa jadi peneliti"),
            t("Aku jadi mau kuliah juga. Tapi SMA dulu. Di kota"),
        ), listOf(
            Reply("Kita yakinkan Ibu bareng-bareng, Dik.", listOf(friend("nadia", 2), flag("dukung_nadia_kota")), listOf(t("YES. Kakak sekutuku"), t("Ayah sudah setuju sebenarnya. Tinggal Ibu"))),
            Reply("SMA di desa juga bisa membawamu ke kampus, Dik.", listOf(friend("nadia", 1), flag("nadia_sma_desa")), listOf(t("Hmm. Iya juga sih"), t("Aku pikir-pikir dulu"))),
        )),
        Beat("nadia_s3b", "nadia", d(352, 20, none = setOf("ke_desa_penelitian")), listOf(
            t("Kak, tadi guru BK-ku bilang anak desa juga bisa kuliah, bahkan jadi peneliti"),
            t("Kayak Kakak. Aku jadi mau kuliah juga"),
            t("Tapi SMA dulu. Di kota"),
        ), listOf(
            Reply("Kita yakinkan Ibu bareng-bareng, Dik.", listOf(friend("nadia", 2), flag("dukung_nadia_kota")), listOf(t("YES. Kakak sekutuku"), t("Ayah sudah setuju sebenarnya. Tinggal Ibu"))),
            Reply("SMA di desa juga bisa membawamu ke kampus, Dik.", listOf(friend("nadia", 1), flag("nadia_sma_desa")), listOf(t("Hmm. Iya juga sih"), t("Aku pikir-pikir dulu"))),
        )),
        Beat("seno_s3c", "seno", d(365, 10, all = setOf("ke_desa_penelitian")), listOf(
            t("Laporan penelitian kita diterima jurnal kampus."),
            t("Namamu dan Putri tercantum sebagai penulis pendamping. Terima kasih atas wawancara yang jujur dengan para nelayan."),
            t("Ayahmu orang yang bijak. Sampaikan salam saya."),
        ), listOf(
            Reply("Terima kasih sudah mengajak saya, Pak.", listOf(friend("seno", 2), Effect.Var(Campus.AKADEMIK, 4)), listOf(t("Itu kerja tim."), t("Semester depan ada lomba karya tulis. Pikirkan."))),
        ), effects = listOf(flag("jurnal_kampus"))),
        Beat("seno_s3f", "seno", d(365, 10, all = setOf("bantu_laporan_seno"), none = setOf("ke_desa_penelitian")), listOf(
            t("Laporan penelitian Tanjung Lentera diterima jurnal kampus."),
            t("Komentarmu pada catatan wawancara membuat bagian tentang musim angin barat jauh lebih tajam."),
            t("Namamu tercantum sebagai pembantu peneliti. Terima kasih."),
        ), listOf(
            Reply("Terima kasih masih melibatkan saya, Pak.", listOf(friend("seno", 2), Effect.Var(Campus.AKADEMIK, 2)), listOf(t("Kamu yang paling paham konteksnya."), t("Semester depan ada lomba karya tulis. Pikirkan."))),
        ), effects = listOf(flag("jurnal_kampus"))),

        // ------------------------------------------------------------ Bab 19. Day 372, Saturday: the third finals
        Beat("seno_s3d", "seno", d(372, 9), listOf(
            t("Jadwal UAS semester tiga: {tgl:388} sampai {tgl:392}."),
            t("Setelah itu libur. Setengah jalan kuliah kalian sudah lewat."),
            t("Beasiswa prestasi tetap berlaku untuk IP 3,50 ke atas."),
        ), listOf(
            Reply("Siap, Pak.", listOf(friend("seno", 1)), listOf(t("Semangat."), t("Tidur cukup."))),
        )),
        Beat("gk3_s3a", "grup_kelompok", d(386, 10), listOf(
            g("fikri", "Kelompok 3 belajar UAS bareng lagi? Demi tradisi"),
            g("gilang", "Aku sekarang tutor. Aku yang bawa soal latihan"),
            g("nayla", "Aku bawa ringkasan bergambar edisi ketiga"),
        ), listOf(
            Reply("Tradisi harus dijaga. Jam 9 di perpustakaan kota.", listOf(friend("nayla", 1), friend("fikri", 1), friend("gilang", 1), Effect.Var(Campus.AKADEMIK, 2)), listOf(g("fikri", "Siap"), g("gilang", "Siapkan es teh"))),
            Reply("Aku belajar sendiri dulu kali ini.", emptyList(), listOf(g("nayla", "Oke. Semangat!"), g("gilang", "Jangan lupa makan"))),
        )),

        // ------------------------------------------------------------ Bab 20. The break: the first fruit
        Beat("wulan_s3a", "wulan", d(400, 9, all = setOf("mangga_ditanam")), listOf(
            t("KAMU HARUS LIHAT INI"),
            t("Pohon mangga kita berbuah! Cuma tiga, kecil-kecil, tapi berbuah"),
            t("Janji kita dulu: buah pertama buat kita berdua. Sabtu ini, {tg:407}?"),
        ), listOf(
            Reply("Sabtu ini. Aku bawa pisau, kamu bawa garam.", listOf(friend("wulan", 2), flag("petik_mangga")), listOf(t("Garam dan cabai"), t("Jam 9 di SD ya"))),
            Reply("Aku masih di desa, Lan. Petik saja duluan, sisakan satu.", listOf(friend("wulan", 1), flag("mangga_tunggu")), listOf(t("Nggak mau. Aku tunggu kamu pulang"), t("Buah pertama harus berdua"))),
        )),
        Beat("gkel_s3a", "grup_keluarga", d(420, 19, all = setOf("jurnal_kampus")), listOf(
            g("ibu", "Besok semester empat ya, Nak"),
            g("nadia", "Dan aku sudah daftar SMA. Rahasia dulu di mana"),
            g("ayah", "Pak Seno kirim jurnal kalian. Ayah simpan di lemari"),
            g("ibu", "Ayahmu baca tiga kali, padahal katanya kacamatanya hilang"),
        ), listOf(
            Reply("Makasih sudah percaya sama aku, Yah, Bu.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ayah", "Kamu yang membuat Ayah percaya."), g("nadia", "Aku nangis baca ini. Jangan bilang siapa-siapa"))),
        ), effects = listOf(flag("sem3_selesai"))),
        Beat("gkel_s3b", "grup_keluarga", d(420, 19, none = setOf("jurnal_kampus")), listOf(
            g("ibu", "Besok semester empat ya, Nak"),
            g("nadia", "Dan aku sudah daftar SMA. Rahasia dulu di mana"),
            g("ayah", "Nilai semester tigamu sudah Ibu tempel di dinding dapur"),
            g("ibu", "Ayahmu lihat tiap pagi sebelum melaut"),
        ), listOf(
            Reply("Makasih sudah percaya sama aku, Yah, Bu.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ayah", "Kamu yang membuat Ayah percaya."), g("nadia", "Aku nangis baca ini. Jangan bilang siapa-siapa"))),
        ), effects = listOf(flag("sem3_selesai"))),
        // Day 344 went by without you: Pak Seno and Ibu, who had cooked for the guests.
        Beat("seno_s3e", "seno", d(345, 9, all = setOf("asisten_seno"), none = setOf("ke_desa_penelitian")), listOf(
            t("Kemarin kami berangkat tanpa kamu. Putri dan saya tetap mewawancarai para nelayan."),
            t("Ayahmu yang mengantar kami ke dermaga. Beliau bilang kamu pasti sedang sibuk."),
            t("Tidak apa-apa. Laporannya masih butuh bantuanmu membaca catatan wawancara."),
        ), listOf(
            Reply("Maaf, Pak. Saya akan bantu menyusun laporannya.", listOf(friend("seno", 1), flag("bantu_laporan_seno")), listOf(t("Baik. Kirim komentarmu minggu ini."), t("Namamu tetap saya tulis sebagai pembantu peneliti."))),
            Reply("Maaf, Pak. Saya tidak bisa melanjutkan.", listOf(friend("seno", -1)), listOf(t("Saya mengerti."), t("Semoga lain kali waktunya lebih longgar."))),
        )),
        Beat("ibu_s3c", "ibu", d(344, 20, all = setOf("asisten_seno"), none = setOf("ke_desa_penelitian")), listOf(
            t("Nak, tadi Pak Seno dan temanmu Putri sampai di desa"),
            t("Ibu sudah masak ikan bakar banyak, kirain kamu ikut"),
            t("Nggak apa-apa. Ibu bungkuskan buat Pak Seno. Kamu sehat kan?"),
        ), listOf(
            Reply("Maaf, Bu. Aku ketiduran dan ketinggalan kereta.", listOf(friend("ibu", 1), Percaya.honest("ibu")), listOf(t("Ya Allah. Pasang alarm dua kali, Nak"), t("Pak Seno baik sekali. Ayahmu senang ngobrol sama beliau"))),
            Reply("Ada urusan kampus mendadak, Bu.", Percaya.lie("ibu", "penelitian"), listOf(t("Oh, ya sudah"), t("Pak Seno baik sekali. Ayahmu senang ngobrol sama beliau"))),
        )),
        // Day 352: Ayah spoke with Pak Seno, and the "urusan kampus" comes out (Percaya).
        Beat("ibu_s3d", "ibu", d(352, 20, all = setOf("bohong_penelitian")), listOf(
            t("Nak, kemarin Ayah telepon Pak Seno untuk berterima kasih soal ikan bakar"),
            t("Kata Pak Seno kamu ketinggalan kereta hari itu. Kok bilangnya urusan kampus?"),
        ), listOf(
            Reply("Maaf, Bu. Aku malu ketiduran.", listOf(friend("ibu", 1), Percaya.change("ibu", 5)), listOf(t("Ketiduran itu manusiawi, Nak"), t("Yang bikin Ibu sedih itu kamu nggak cerita"))),
            Reply("Itu nggak penting, Bu.", emptyList(), listOf(t("Buat Ibu penting, Nak"))),
        ), effects = Percaya.found("ibu", "penelitian")),
        Beat("wulan_s3b", "wulan", d(413, 19, all = setOf("mangga_tunggu"), none = setOf("mangga_berbuah")), listOf(
            t("Mangganya masih aku jaga dari anak-anak SD, hahaha"),
            t("Besok {tgl:414}. Kamu sudah balik ke kota?"),
            t("Jam 9 di SD. Aku bawa garam dan cabai"),
        ), listOf(
            Reply("Sudah. Jam 9, aku datang.", listOf(friend("wulan", 2), flag("petik_mangga_b")), listOf(t("Akhirnya!"), t("Buah pertama tetap buah pertama"))),
            Reply("Maaf, Lan. Petik saja, aku nggak bisa.", listOf(friend("wulan", -1)), listOf(t("Yah. Ya sudah"), t("Aku sisakan satu di kulkas kos"))),
        )),
    )

    val scenes = listOf(
        Scene("orientasi_maba", "Orientasi mahasiswa baru", Cond(dayFrom = 284, dayTo = 286, from = 14 * 60, until = 17 * 60, at = "kantor", all = LIFE + setOf("dampingi_maba")), listOf(
            Say("", "Lima mahasiswa baru duduk melingkar di bawah pohon ketapang. Satu dari mereka memegang tas kain yang terlalu besar, persis tasmu dulu."),
            Say("", "Ia bercerita datang dari desa nelayan di pesisir timur, dan belum punya kos."),
            Choose(listOf(
                Option("Menceritakan pengalamanmu mencari kos tahun lalu", listOf(Effect.Var(Campus.SOSIAL, 2), flag("cerita_kos_maba")), listOf(
                    Say("", "Kamu menuliskan nomor Bu Ratmi, Bu Hartini dan Mas Bram di kertas kecil. Anak itu memeluk kertas itu seperti peta harta karun."))),
                Option("Mengajak mereka keliling kampus", listOf(Effect.Var(Campus.SOSIAL, 2)), listOf(
                    Say("", "Kamu menunjukkan kantin, perpustakaan, dan jalan pintas ke ruang TU. Mereka mencatat semuanya."))),
            )),
            Say("", "Pulangnya kamu sadar: setahun lalu, kamulah yang duduk di lingkaran itu."),
        ), effects = listOf(flag("orientasi_selesai"), Effect.Need(Needs.WARAS, 10))),
        Scene("penelitian_desa", "Penelitian di Tanjung Lentera", Cond(dayFrom = 344, dayTo = 344, from = 5 * 60 + 30, until = 9 * 60, at = "stasiun", all = LIFE + setOf("asisten_seno")), listOf(
            Say("", "Pak Seno duduk di kereta dengan topi lapangan dan buku catatan tebal. Putri menyusun daftar pertanyaan untuk ketiga kalinya."),
            Say("", "Di dermaga Tanjung Lentera, Ayah sudah menunggu bersama lima nelayan lain. Mereka canggung melihat dosen dari kota."),
            Say("Ayah", "Silakan, Pak. Tanya apa saja. Anak saya yang terjemahkan kalau bahasa kami terlalu kasar.", Mood.SENYUM),
            Choose(listOf(
                Option("Memimpin wawancara dengan para nelayan", listOf(friend("ayah", 2), friend("seno", 1), Effect.Var(Campus.AKADEMIK, 2)), listOf(
                    Say("", "Kamu bertanya soal ombak, utang ke juragan, dan anak-anak yang ingin sekolah. Pak Karta bercerita sampai matanya basah."),
                    Say("Pak Seno", "Kamu bertanya seperti orang yang paham. Karena kamu memang paham.", Mood.SENYUM))),
                Option("Membantu Putri mencatat dan memotret", listOf(friend("putri", 2)), listOf(
                    Say("Putri", "Aku baru pertama kali lihat laut sedekat ini. Nggak heran kamu kangen terus.", Mood.SENYUM))),
            )),
            Say("", "Sorenya Ayah mengajak Pak Seno melaut sebentar. Dari dermaga, kamu melihat dua lelaki itu tertawa di atas Lentera Kecil."),
            Say("", "Kereta malam membawa kalian kembali ke Stasiun Senja. Putri tertidur memeluk buku catatannya."),
        ), effects = listOf(flag("ke_desa_penelitian"), Effect.Money(-40_000, "Tiket kereta ke Tanjung Lentera"), Effect.Time(14 * 60))),
        Scene("petik_mangga", "Buah pertama", Cond(dayFrom = 407, dayTo = 407, from = 8 * 60 + 30, until = 12 * 60, at = "sekolah", all = LIFE + setOf("petik_mangga")), listOf(
            Say("", "Pohon mangga itu sekarang lebih tinggi dari kalian berdua. Tiga buah hijau kekuningan menggantung di dahan terendah."),
            Say("Wulan", "Kamu yang petik. Dulu kamu yang gali lubangnya.", Mood.SENYUM),
            Say("", "Mangganya masih agak asam. Kalian memakannya dengan garam dan cabai, duduk di ayunan tua, tertawa seperti anak kelas 3."),
            Say("Wulan", "Tiga tahun lagi buahnya pasti banyak. Kita bagi ke anak-anak SD.", Mood.SENYUM),
        ), effects = listOf(friend("wulan", 3), flag("mangga_berbuah"), Effect.Need(Needs.WARAS, 15))),
        Scene("petik_mangga_b", "Buah pertama", Cond(dayFrom = 414, dayTo = 414, from = 8 * 60 + 30, until = 12 * 60, at = "sekolah", all = LIFE + setOf("petik_mangga_b")), listOf(
            Say("", "Wulan sudah duduk di ayunan tua, kakinya menggantung, satu tangan memegang kantong garam."),
            Say("Wulan", "Akhirnya. Aku sampai mengusir tiga anak kelas 5 yang mau memanjat.", Mood.SENYUM),
            Say("", "Kamu memetik mangga dari dahan terendah. Masih agak asam, tapi kalian memakannya dengan garam dan cabai sambil tertawa."),
            Say("Wulan", "Buah pertama harus berdua. Aku nggak menyesal menunggu.", Mood.SENYUM),
        ), effects = listOf(friend("wulan", 3), flag("mangga_berbuah"), Effect.Need(Needs.WARAS, 15))),
    )

    val calendar = listOf(
        CalEvent(284, "14.00", "Mendampingi mahasiswa baru (tiga sore)", Cond(all = LIFE + setOf("dampingi_maba")), open = "map:kantor"),
        CalEvent(325, "08.00", "UTS semester tiga mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(344, "06.00", "Penelitian di Tanjung Lentera bersama Pak Seno (kereta 05.30 sampai 09.00)", Cond(all = LIFE + setOf("asisten_seno")), open = "map:stasiun"),
        CalEvent(414, "09.00", "Memetik mangga bersama Wulan di SD Tunas Senja", Cond(all = LIFE + setOf("petik_mangga_b")), open = "map:sekolah"),
        CalEvent(388, "08.00", "UAS semester tiga mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(407, "09.00", "Memetik mangga pertama bersama Wulan", Cond(all = LIFE + setOf("petik_mangga")), open = "map:sekolah"),
    )
}
