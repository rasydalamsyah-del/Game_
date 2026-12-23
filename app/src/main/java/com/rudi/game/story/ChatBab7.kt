package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Bab 7, "UAS dan akhir semester" (days 92 to 112), and Bab 8, "Libur semester" (days 113 to 140),
 * docs/CERITA-LANJUTAN.md. The finals run Monday to Friday, days 108 to 112 (Campus.UAS_WEEK); the
 * report and, with an IP of 3,50 or more after Pak Seno's news in Bab 4, the merit scholarship come
 * when the break starts (Campus.tick). The break: going home to Tanjung Lentera, Aira back in
 * Kota Senja, a day at the beach with the group, Nadia's birthday, and the night before semester two.
 */
object ChatBab7 {
    /** Nadia's birthday in the first year, 26 December, in the December break. */
    val NADIA_BDAY: Int by lazy { Tanggal.dayOf(26, 12, 0) }
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Bab 7. Day 92, Saturday: the finals timetable
        Beat("seno_b7a", "seno", d(92, 9), listOf(
            t("Selamat pagi. Jadwal UAS: {tgl:108} sampai {tgl:112}, pukul 08.00 seperti UTS."),
            t("Setelah itu libur semester empat minggu. Rapor keluar hari pertama libur."),
            t("Yang mengincar beasiswa prestasi, dua minggu terakhir ini penentunya."),
        ), listOf(
            Reply("Baik, Pak. Saya siapkan dari sekarang.", listOf(friend("seno", 1)), listOf(t("Bagus. Sedikit-sedikit tiap hari lebih baik dari semalam suntuk."), t("Dan tetap makan yang benar."))),
            Reply("Terima kasih infonya, Pak.", emptyList(), listOf(t("Sama-sama."))),
        )),

        // ------------------------------------------------------------ Day 95, Tuesday: the mango tree
        Beat("wulan_b7a", "wulan", d(95, 16, all = setOf("mangga_ditanam")), listOf(
            t("Aku tadi lewat SD. Pohon mangga kita sudah setinggi lutut!"),
            t("Daunnya merah muda, katanya itu tanda daun baru"),
            t("Penjaga sekolah bilang dia yang siram tiap pagi. Aku belikan dia kopi"),
        ), listOf(
            Reply("Wah! Akhir pekan kita lihat bareng ya.", listOf(friend("wulan", 2)), listOf(t("Janji ya. Kali ini kamu yang bawa air"), t("Hehe"))),
            Reply("Nanti kalau berbuah, buah pertamanya buat kita.", listOf(friend("wulan", 1)), listOf(t("Kamu ingat juga ternyata"), t("Masih lama sih. Tiga tahun mungkin"))),
        )),

        // ------------------------------------------------------------ Day 98, Friday: Fikri runs for the student association
        Beat("fikri_b7a", "fikri", d(98, 20), listOf(
            t("Aku dicalonkan jadi ketua himpunan mahasiswa jurusan"),
            t("Aku mau, tapi cuma kalau kamu jadi wakilku"),
            t("Kerjanya rapat tiap Kamis, dan bantu mahasiswa baru semester depan"),
        ), listOf(
            Reply("Aku mau jadi wakilmu, Fik.", listOf(friend("fikri", 2), flag("wakil_himpunan"), Effect.Var(Campus.SOSIAL, 3)), listOf(t("Serius? Kelompok 3 menguasai himpunan!"), t("Nanti aku traktir mi goreng spesial"))),
            Reply("Aku dukung, tapi aku nggak sanggup jadi wakil.", listOf(friend("fikri", 1)), listOf(t("Nggak apa-apa. Makasih dukungannya"), t("Tapi kamu tetap pilih aku ya"))),
        )),

        // ------------------------------------------------------------ Day 101, Monday: Aira is coming home for the break
        Beat("aira_b7a", "aira", Cond(dayFrom = 101, dayTo = 101, from = 20 * 60, all = LIFE, none = setOf("bab1_akhir_terlambat")), listOf(
            t("{nama}! Aku pulang ke Kota Senja waktu libur semester"),
            t("Aku di kota {tg:115} sampai {tg:118}. Siangnya kosong"),
            t("Bukit Senja lagi? Kali ini siang hari, biar kita lihat kotanya"),
        ), listOf(
            Reply("Iya! Aku tunggu di Bukit Senja.", listOf(love(2), flag("aira_bukit_siang")), listOf(t("Aku bawa roti dari Kota Pelabuhan"), t("Jangan telat ya. Kali ini serius, hehe"))),
            Reply("Aku lihat dulu jadwalku ya, Ra.", listOf(love(1), flag("aira_lihat_jadwal")), listOf(t("Oke. Kabari aku"), t("Semangat UAS-nya"))),
        )),
        Beat("aira_b7b", "aira", Cond(dayFrom = 110, dayTo = 110, from = 19 * 60, all = LIFE + setOf("aira_lihat_jadwal"), none = setOf("bab1_akhir_terlambat")), listOf(
            t("UAS-mu tinggal tiga hari ya"),
            t("Jadi gimana, bisa ke Bukit Senja siang? Aku di kota {tg:115} sampai {tg:118}"),
            t("Kalau nggak bisa juga nggak apa-apa. Aku cuma mau tahu"),
        ), listOf(
            Reply("Bisa! Siang, di bukit. Aku bawa minum.", listOf(love(2), flag("aira_bukit_siang")), listOf(t("Yay. Aku bawa roti dari Kota Pelabuhan"), t("Sampai ketemu, {nama}"))),
            Reply("Maaf, Ra. Libur ini aku nggak bisa.", listOf(love(-1)), listOf(t("Oke. Sayang sekali"), t("Lain kali ya. Jaga dirimu"))),
        )),
        Beat("aira_b8x", "aira", Cond(dayFrom = 119, dayTo = 119, from = 9 * 60, all = LIFE + setOf("aira_bukit_siang"), none = setOf("bukit_siang", "bab1_akhir_terlambat")), listOf(
            t("Aku sudah di kereta balik ke Kota Pelabuhan"),
            t("Kemarin aku sempat duduk di bangku bukit sendirian. Ternyata enak juga, hehe"),
            t("Nggak apa-apa kok kita nggak jadi ketemu. Libur depan ya?"),
        ), listOf(
            Reply("Maaf, Ra. Libur depan aku pasti datang.", listOf(love(1)), listOf(t("Aku catat janjinya"), t("Semangat semester dua!"))),
            Reply("Iya, libur depan.", emptyList(), listOf(t("Oke"), t("Jaga diri ya"))),
        )),

        // ------------------------------------------------------------ Day 106, Saturday: the last study night
        Beat("gk3_b7a", "grup_kelompok", d(106, 10), listOf(
            g("nayla", "Besok perpustakaan kota buka. Belajar UAS terakhir bareng?"),
            g("gilang", "Aku ikut. Statistikaku sudah naik lho, berkat seseorang"),
            g("fikri", "Siapa?"),
            g("gilang", "Rahasia"),
        ), listOf(
            Reply("Aku ikut. Jam 9 ya.", listOf(friend("nayla", 1), friend("gilang", 1), Effect.Var(Campus.AKADEMIK, 2)), listOf(g("nayla", "Aku bawa ringkasan semua mata kuliah"), g("fikri", "Kelompok 3 siap UAS"))),
            Reply("Aku belajar sendiri saja kali ini.", emptyList(), listOf(g("nayla", "Oke. Semangat ya"), g("gilang", "Jangan lupa makan"))),
        )),

        // ------------------------------------------------------------ Bab 8. Day 113, Saturday: the break begins
        Beat("ibu_b8a", "ibu", d(113, 10), listOf(
            t("Nak, libur sudah mulai kan? Pulang ke desa, ya"),
            t("Ayah sudah melaut lagi. Katanya mau ajak kamu ke laut subuh-subuh, kayak dulu"),
            t("Nadia sudah beresin kamarmu"),
        ), listOf(
            Reply("Iya, Bu. Aku pulang minggu ini.", listOf(friend("ibu", 2), flag("pulang_libur")), listOf(t("Alhamdulillah. Ibu masak opor"), t("Kabari jam keretanya ya"))),
            Reply("Aku kerja dulu di kota, Bu. Pulangnya minggu depan.", listOf(friend("ibu", 1), flag("pulang_libur"), flag("kerja_libur"), Effect.Var(Campus.SOSIAL, 1)), listOf(t("Iya, nggak apa-apa. Jaga badan"), t("Ibu tunggu. Pulangnya mulai {tgl:120} ya"))),
        )),
        Beat("seno_b8a", "seno", d(113, 9), listOf(
            t("Rapor semester satu sudah ada di aplikasi Kuliah."),
            t("Apa pun angkanya, semester pertama di kota itu tidak mudah. Kamu melewatinya."),
        ), listOf(
            Reply("Terima kasih sudah membimbing, Pak.", listOf(friend("seno", 1)), listOf(t("Sama-sama. Selamat berlibur."), t("Semester dua kita mulai lagi pelan-pelan."))),
        )),

        // ------------------------------------------------------------ Day 115, Monday: Aira (see the scene at Bukit Senja)

        // ------------------------------------------------------------ Day 121, Sunday: the beach
        Beat("gk3_b8a", "grup_kelompok", d(121, 10), listOf(
            g("gilang", "Libur kok sepi. Ke Pantai Senja yuk, Rabu"),
            g("fikri", "Aku bawa termos teh, tentu saja"),
            g("nayla", "Aku belum pernah ke pantai di kota ini"),
        ), listOf(
            Reply("Ayo! Rabu ke pantai.", listOf(flag("pantai_kelompok")), listOf(g("gilang", "Berangkat jam 10, ketemu di pantai"), g("nayla", "Aku bawa topi"))),
            Reply("Aku masih di desa, kalian duluan.", emptyList(), listOf(g("fikri", "Oke. Kami kirim foto"), g("gilang", "Pasir buat oleh-oleh"))),
        ), effects = listOf(unlock("place:pantai"))),

        // ------------------------------------------------------------ 26 December (Tanggal): Nadia's birthday
        Beat("nadia_b8a", "nadia", d(NADIA_BDAY, 8), listOf(
            t("Kak! Hari ini aku 15 tahun"),
            t("Aku nggak mau hadiah beli. Maunya buatan Kakak sendiri"),
            t("Apa saja. Asal bikin sendiri"),
        ), listOf(
            Reply("Kakak tulis surat panjang buat kamu.", listOf(friend("nadia", 3), flag("surat_nadia")), listOf(t("Surat? Aku simpan selamanya"), t("Jangan yang lebay ya, Kak"))),
            Reply("Kakak gambar kamu lagi main badminton.", listOf(friend("nadia", 2), flag("gambar_nadia")), listOf(t("Gambar Kakak jelek, tapi aku mau"), t("Hahaha bercanda. Aku tunggu"))),
        )),
        Beat("nadia_b8b", "nadia", d(NADIA_BDAY, 20, all = setOf("surat_nadia")), listOf(
            t("Kak, suratnya sudah aku baca"),
            t("Tiga kali. Yang bagian waktu aku kecil takut ombak, aku nangis"),
            t("Aku simpan di kotak sepatu bareng gambar-gambarku. Jangan bilang Ibu aku nangis"),
        ), listOf(
            Reply("Rahasia aman. Selamat ulang tahun, Dik.", listOf(friend("nadia", 1)), listOf(t("Makasih, Kak"), t("Nanti kalau aku ke kota, suratnya aku bawa"))),
        )),
        Beat("nadia_b8c", "nadia", d(NADIA_BDAY, 20, all = setOf("gambar_nadia")), listOf(
            t("Kak! Gambarnya sudah sampai"),
            t("Raketnya kebesaran, kakiku kayak lidi. Tapi aku suka banget"),
            t("Sudah aku tempel di dinding kamar. Di sebelah gambarku sendiri"),
        ), listOf(
            Reply("Nanti Kakak gambar lagi yang lebih bagus.", listOf(friend("nadia", 1)), listOf(t("Nggak usah. Yang ini sudah paling bagus"), t("Selamat malam, Kak"))),
        )),

        // ------------------------------------------------------------ Day 133, Friday: semester two registration
        Beat("seno_b8b", "seno", d(133, 10), listOf(
            t("Pengisian rencana studi semester dua dibuka sampai {tgl:140}."),
            t("Mata kuliahnya sama dengan semester ini, ditambah praktikum. Kalau ingin pindah UKM, sekarang waktunya."),
        ), listOf(
            Reply("Baik, Pak. Saya isi minggu ini.", listOf(friend("seno", 1)), listOf(t("Bagus."), t("Sampai jumpa di semester dua."))),
        )),

        // ------------------------------------------------------------ Day 140, Friday: the night before semester two
        Beat("gkel_b8a", "grup_keluarga", d(140, 19), listOf(
            g("ibu", "Besok kamu mulai semester dua ya, Nak"),
            g("ayah", "Belajar yang benar. Laut aman, Ayah aman"),
            g("nadia", "Kak, setengah tahun cepat banget"),
            g("ibu", "Ibu bangga sama kamu. Apa pun nilainya"),
        ), listOf(
            Reply("Makasih semuanya. Aku sayang kalian.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("nadia", "IH KAKAK"), g("ayah", "Ayah juga."))),
        ), effects = listOf(flag("bab8_selesai"))),
    )

    val scenes = listOf(
        Scene("pulang_desa", "Pulang ke Tanjung Lentera", Cond(dayFrom = 114, dayTo = 127, from = 6 * 60, until = 10 * 60, at = "stasiun", all = LIFE + setOf("pulang_libur"), none = setOf("kerja_libur")), listOf(
            Say("", "Kereta pagi membawamu keluar kota. Sawah, lalu tambak, lalu bau garam yang kamu kenal sejak kecil."),
            Say("", "Di stasiun kecil Tanjung Lentera, Nadia berlari lebih dulu. Ayah berdiri di belakang, tangannya di saku, tersenyum."),
            Say("", "Ibu memasak opor. Malamnya kalian makan di tikar depan televisi, dan Nadia memamerkan semua gambarnya satu per satu."),
            Say("Ayah", "Besok subuh, ikut ke laut?", Mood.SENYUM),
            Choose(listOf(
                Option("Ikut melaut bersama Ayah", listOf(friend("ayah", 3), flag("melaut_ayah")), listOf(
                    Line.Do(listOf(Effect.Overnight(4 * 60 + 30))),
                    Say("", "Subuh itu laut tenang. Lentera Kecil bergoyang pelan. Ayah mengajarimu lagi menebar jaring, seperti waktu kamu kecil."),
                    Say("Ayah", "Kamu masih ingat. Tanganmu saja yang jadi halus.", Mood.SENYUM),
                    Say("", "Kamu teringat mimpimu tentang hidup sebagai nelayan. Ternyata dua jalan itu tidak harus saling meniadakan."),
                    Line.Do(listOf(Effect.Time(12 * 60))))),
                Option("Membantu Ibu di warung gorengan", listOf(friend("ibu", 3), flag("bantu_warung_ibu")), listOf(
                    Line.Do(listOf(Effect.Overnight(6 * 60 + 30))),
                    Say("", "Paginya kamu menggoreng bakwan sampai tanganmu bau minyak. Tetangga-tetangga mampir hanya untuk bertanya soal kota."),
                    Say("Ibu", "Laku semua. Kamu pembawa rezeki.", Mood.SENYUM),
                    Line.Do(listOf(Effect.Time(10 * 60))))),
            )),
            Say("", "Semalam di desa terasa sebentar. Saat kereta sore membawamu kembali ke kota, Nadia melambai sampai kereta menikung."),
        ), effects = listOf(Effect.Money(-60_000, "Tiket kereta pulang pergi"), Effect.Need(Needs.WARAS, 25), flag("libur_di_desa"))),
        // Working the first week in the city: the train home waits until day 120.
        Scene("pulang_desa_b", "Pulang ke Tanjung Lentera", Cond(dayFrom = 120, dayTo = 133, from = 6 * 60, until = 10 * 60, at = "stasiun", all = LIFE + setOf("pulang_libur", "kerja_libur"), none = setOf("libur_di_desa")), listOf(
            Say("", "Kereta pagi membawamu keluar kota. Sawah, lalu tambak, lalu bau garam yang kamu kenal sejak kecil."),
            Say("", "Di stasiun kecil Tanjung Lentera, Nadia berlari lebih dulu. Ayah berdiri di belakang, tangannya di saku, tersenyum."),
            Say("", "Ibu memasak opor. Malamnya kalian makan di tikar depan televisi, dan Nadia memamerkan semua gambarnya satu per satu."),
            Say("Ayah", "Besok subuh, ikut ke laut?", Mood.SENYUM),
            Choose(listOf(
                Option("Ikut melaut bersama Ayah", listOf(friend("ayah", 3), flag("melaut_ayah")), listOf(
                    Line.Do(listOf(Effect.Overnight(4 * 60 + 30))),
                    Say("", "Subuh itu laut tenang. Lentera Kecil bergoyang pelan. Ayah mengajarimu lagi menebar jaring, seperti waktu kamu kecil."),
                    Say("Ayah", "Kamu masih ingat. Tanganmu saja yang jadi halus.", Mood.SENYUM),
                    Say("", "Kamu teringat mimpimu tentang hidup sebagai nelayan. Ternyata dua jalan itu tidak harus saling meniadakan."),
                    Line.Do(listOf(Effect.Time(12 * 60))))),
                Option("Membantu Ibu di warung gorengan", listOf(friend("ibu", 3), flag("bantu_warung_ibu")), listOf(
                    Line.Do(listOf(Effect.Overnight(6 * 60 + 30))),
                    Say("", "Paginya kamu menggoreng bakwan sampai tanganmu bau minyak. Tetangga-tetangga mampir hanya untuk bertanya soal kota."),
                    Say("Ibu", "Laku semua. Kamu pembawa rezeki.", Mood.SENYUM),
                    Line.Do(listOf(Effect.Time(10 * 60))))),
            )),
            Say("", "Semalam di desa terasa sebentar. Saat kereta sore membawamu kembali ke kota, Nadia melambai sampai kereta menikung."),
        ), effects = listOf(Effect.Money(-60_000, "Tiket kereta pulang pergi"), Effect.Need(Needs.WARAS, 25), flag("libur_di_desa"))),
        Scene("bukit_siang", "Bukit Senja, siang hari", Cond(dayFrom = 115, dayTo = 118, from = 11 * 60, until = 17 * 60, at = "bukit", all = LIFE + setOf("aira_bukit_siang")), listOf(
            Say("", "Siang hari, Bukit Senja terasa lain. Kota terlihat jelas sampai ke pelabuhan, atap-atapnya berkilau."),
            Say("Aira", "Ternyata kotanya kecil ya, kalau dilihat dari sini.", Mood.SENYUM),
            Say("", "Aira membuka bungkusan roti dari Kota Pelabuhan. Kalian saling bercerita tentang semester yang berat dan teman-teman baru."),
            Say("Aira", "Aku senang kita masih bisa duduk di sini.", Mood.SENYUM),
        ), effects = listOf(love(2), flag("bukit_siang"))),
        Scene("pantai_kelompok", "Pantai Senja", Cond(dayFrom = 124, dayTo = 124, from = 10 * 60, until = 17 * 60, at = "pantai", all = LIFE + setOf("pantai_kelompok")), listOf(
            Say("", "Gilang langsung berlari ke ombak dengan baju lengkap. Fikri menuang teh dari termos untuk semua."),
            Say("Nayla", "Laut di desaku warnanya lebih gelap. Tapi ini juga indah.", Mood.SENYUM),
            Say("", "Kalian menulis nama Kelompok 3 besar-besar di pasir, lalu menunggu ombak menghapusnya sambil tertawa."),
        ), effects = listOf(friend("nayla", 1), friend("fikri", 1), friend("gilang", 1), Effect.Need(Needs.WARAS, 15))),
    )

    val calendar = listOf(
        CalEvent(108, "08.00", "UAS Bahasa Indonesia Akademik", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(109, "08.00", "UAS Pengantar Statistika", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(110, "08.00", "UAS Sejarah Kota Pesisir", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(111, "08.00", "UAS Bahasa Inggris", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(112, "08.00", "UAS Pengantar Ilmu Sosial", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(115, "12.00", "Bertemu Aira di Bukit Senja (sampai {tgl:118})", Cond(all = LIFE + setOf("aira_bukit_siang")), open = "map:bukit"),
        CalEvent(114, "06.00", "Kereta pagi ke Tanjung Lentera (sampai {tgl:127})", Cond(all = LIFE + setOf("pulang_libur"), none = setOf("kerja_libur", "libur_di_desa")), open = "map:stasiun"),
        CalEvent(120, "06.00", "Kereta pagi ke Tanjung Lentera (sampai {tgl:133})", Cond(all = LIFE + setOf("pulang_libur", "kerja_libur"), none = setOf("libur_di_desa")), open = "map:stasiun"),
        CalEvent(124, "10.00", "Ke Pantai Senja bersama Kelompok 3", Cond(all = LIFE + setOf("pantai_kelompok")), open = "map:pantai"),
        CalEvent(NADIA_BDAY, "08.00", "Ulang tahun Nadia", Cond(all = LIFE)),
    )
}
