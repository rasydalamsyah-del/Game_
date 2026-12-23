package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Year three (days 561 to 840, docs/CERITA-LANJUTAN.md). Semester five: lectures from Monday,
 * day 563; midterms days 605 to 609; finals days 668 to 672; the break from day 673, when the
 * class goes on Kuliah Kerja Nyata (KKN) for two weeks, days 680 to 693. Semester six: lectures
 * from Monday, day 703; midterms days 745 to 749; finals days 808 to 812; the break from day 813.
 *
 * Bab 27 "Semester lima" (561 to 588), Bab 28 "Rencana KKN" (589 to 616), Bab 29 "Sebelum
 * berangkat" (617 to 672), Bab 30 "KKN" (673 to 700), Bab 31 "Semester enam" (701 to 744),
 * Bab 32 "Pameran" (745 to 790) and Bab 33 "Tiga tahun" (791 to 840).
 *
 * KKN goes to Tanjung Lentera when you asked for it in Bab 23 (flag kkn_desa), otherwise to the
 * mountain village of Kaki Gunung, near Nayla's home.
 */
object ChatTahun3 {
    private val LIFE = setOf(Life.DONE)
    private val NOT_LATE = setOf("bab1_akhir_terlambat")
    /** Ramadan of the third year (Tanggal.ramadans), the third Lebaran of the story. */
    private val R2 get() = Tanggal.ramadans[2]
    /** 17 August at the end of the second year (Tanggal), in the long break. */
    private val MERDEKA_2 get() = Tanggal.dayOf(17, 8, 1)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet()) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Bab 27. Day 561, Saturday: year three
        Beat("gkelas_t3a", "grup_kelas", d(561, 10), listOf(
            g("salsa", "Tahun ketiga! Kita resmi kakak tingkat paling tua kedua"),
            g("gilang", "Aku mulai merasa tua. Lututku bunyi waktu futsal"),
            g("putri", "Itu bukan karena tua, Lang. Kamu jarang pemanasan"),
            g("fikri", "Semester ini ada KKN. Siap-siap"),
        ), listOf(
            Reply("Semangat tahun ketiga, semuanya.", listOf(friend("salsa", 1), friend("fikri", 1)), listOf(g("nayla", "Semoga kita satu kelompok KKN"), g("reza", "Aku bawa gitar ke mana pun kita dikirim"))),
        )),
        // Lebaran of year three (Tanggal.ramadans).
        Beat("lebaran2_ajak", "grup_keluarga", d(R2.lebaran - 6, 19), listOf(
            g("ibu", "Nak, Lebaran tinggal seminggu. Kampusmu libur {tg:${R2.holiday.first}} sampai {tg:${R2.holiday.last}}"),
            g("nadia", "Pulang bareng aku ya, Kak! Kalau aku di kota, kita naik kereta yang sama"),
            g("ayah", "Ayah jemput di stasiun."),
        ), listOf(
            Reply("Pulang, Bu. Kereta pagi {tgl:${R2.lebaran - 1}}.", listOf(friend("ibu", 2), flag("mudik_lebaran2")), listOf(g("ibu", "Alhamdulillah"), g("nadia", "Yay. Aku bawa camilan"))),
            Reply("Maaf, Bu. Tahun ini aku di kota. Aku telepon pagi Lebaran.", listOf(friend("ibu", 1)), listOf(g("ibu", "Ya sudah, Nak. Yang penting sehat"), g("nadia", "Nanti aku kirim foto ketupat lagi"))),
        )),

        // ------------------------------------------------------------ Bab 28. Day 589, Saturday: KKN plans
        Beat("seno_t3a", "seno", d(589, 9, all = setOf("kkn_desa")), listOf(
            t("Selamat pagi. Usulanmu untuk KKN di Tanjung Lentera disetujui fakultas."),
            t("Kelompok kalian: kamu, Putri, Nayla, Fikri, dan Gilang. Berangkat di libur semester, {tgl:680}, selama dua minggu."),
            t("Siapkan satu program yang benar-benar dibutuhkan warga. Bukan yang bagus di laporan."),
        ), listOf(
            Reply("Saya sudah punya ide, Pak: pembukuan sederhana untuk nelayan.", listOf(friend("seno", 2), flag("kkn_program_buku")), listOf(t("Bagus. Utang ke juragan itu masalah lama di sana."), t("Bicarakan dengan kelompokmu."))),
            Reply("Saya ingin membuka perpustakaan kecil untuk anak-anak, Pak.", listOf(friend("seno", 2), flag("kkn_program_pustaka")), listOf(t("Anak-anak nelayan jarang punya buku. Itu berharga."), t("Kumpulkan buku dari kampus."))),
        )),
        Beat("seno_t3b", "seno", d(589, 9, none = setOf("kkn_desa")), listOf(
            t("Selamat pagi. Pembagian lokasi KKN sudah keluar."),
            t("Kelompokmu ke Desa Kaki Gunung, dekat kampung Nayla: kamu, Putri, Nayla, Fikri, dan Gilang. Berangkat {tgl:680}, selama dua minggu."),
            t("Siapkan satu program yang benar-benar dibutuhkan warga."),
        ), listOf(
            Reply("Saya ingin membuka perpustakaan kecil untuk anak-anak, Pak.", listOf(friend("seno", 2), flag("kkn_program_pustaka")), listOf(t("Anak-anak di sana jarang punya buku. Itu berharga."), t("Kumpulkan buku dari kampus."))),
            Reply("Kami akan bantu petani kopi mencatat panennya, Pak.", listOf(friend("seno", 2), flag("kkn_program_buku")), listOf(t("Nayla pasti tahu masalahnya."), t("Bicarakan dengan kelompokmu."))),
        )),
        Beat("nayla_t3a", "nayla", d(596, 20, none = setOf("kkn_desa")), listOf(
            t("KKN di Kaki Gunung! Itu dua jam dari rumahku"),
            t("Aku agak takut. Kalau kalian lihat desaku dan merasa aneh gimana?"),
            t("Tapi Ibuku sudah heboh mau masak untuk satu kelompok"),
        ), listOf(
            Reply("Aku dulu juga takut kalian lihat desaku. Ternyata nggak apa-apa.", listOf(friend("nayla", 2)), listOf(t("Iya. Kamu benar"), t("Aku tunjukkan kebun kopi paling bagus"))),
        )),
        Beat("ayah_t3a", "ayah", d(596, 20, all = setOf("kkn_desa")), listOf(
            t("Pak Seno telepon. Katanya kamu KKN di desa kita."),
            t("Ayah sudah bilang ke Pak Kades. Balai desa bisa dipakai."),
            t("Teman-temanmu boleh menginap di rumah kita. Ibumu sudah menghitung piring."),
        ), listOf(
            Reply("Makasih, Yah. Kami akan kerja yang benar.", listOf(friend("ayah", 2)), listOf(t("Ayah tahu."), t("Ajari teman-temanmu bangun subuh."))),
        )),
        Beat("seno_t3c", "seno", d(603, 9), listOf(
            t("Pengingat: UTS semester lima {tg:605} sampai {tg:609}."),
            t("Setelah UAS ada KKN. Setelah KKN, mulai pikirkan topik skripsi."),
        ), listOf(
            Reply("Baik, Pak. Terima kasih.", listOf(friend("seno", 1)), listOf(t("Semangat."), t("Satu langkah dulu."), t("UTS dulu, baru yang lain."))),
        )),

        // ------------------------------------------------------------ Bab 29. Before leaving
        Beat("gk3_t3a", "grup_kkn", d(617, 19), listOf(
            g("fikri", "Rapat KKN pertama. Program kita sudah disetujui"),
            g("putri", "Aku bikin jadwal piket masak. Gilang tidak boleh masak sendirian"),
            g("gilang", "Fitnah. Mi instanku legendaris"),
            g("nayla", "Kita perlu buku sumbangan. Ada yang punya?"),
        ), listOf(
            Reply("Aku kumpulkan buku dari perpustakaan kampus dan teman kos.", listOf(friend("nayla", 1), friend("fikri", 1), flag("kkn_kumpul_buku")), listOf(g("nayla", "Terima kasih!"), g("fikri", "Kamu koordinator logistik"))),
            Reply("Aku urus izin dan surat ke desa.", listOf(friend("fikri", 1), friend("putri", 1), flag("kkn_urus_surat")), listOf(g("putri", "Rapi. Aku suka"), g("fikri", "Kamu koordinator surat-menyurat"))),
        ), effects = listOf(unlock("contact:grup_kkn"))),
        Beat("damar_t3a", "damar", d(626, 20), listOf(
            t("Kabar baik: bengkel Bapak ambil satu montir lagi"),
            t("Pesanan mesin perahu dari desa-desa pesisir makin banyak"),
            t("Bapak bilang ini berkat Lentera Kecil. Dari mulut nelayan ke nelayan"),
        ), listOf(
            Reply("Kamu dan Bapakmu memang hebat, Mar.", listOf(friend("damar", 2)), listOf(t("Kamu asistennya"), t("Kalau KKN-mu butuh tukang, panggil aku"))),
        )),
        Beat("reza_t3a", "reza", d(640, 20), listOf(
            t("Senja Akustik diundang ke festival musik Kota Pelabuhan"),
            t("{tgl:646}. Satu lagu saja, tapi panggungnya besar"),
            t("Peron Sore kami nyanyikan di kota asalku. Rasanya aneh dan bagus"),
        ), listOf(
            Reply("Rekam ya, Rez. Aku mau dengar.", listOf(friend("reza", 2)), listOf(t("Salsa yang rekam"), t("Dia sudah pesan tempat paling depan"))),
            Reply("Bilang kalau butuh penonton. Aku naik kereta.", listOf(friend("reza", 2), flag("nonton_reza_pelabuhan")), listOf(t("Serius?"), t("Oke. Aku sisakan satu tempat"))),
        )),
        Beat("reza_t3b", "reza", d(647, 19, all = setOf("festival_reza_datang")), listOf(
            t("Aku masih belum percaya kamu benar-benar naik kereta dua jam cuma buat satu lagu"),
            t("Ibuku nonton juga. Dia tanya siapa yang teriak paling keras. Aku bilang: temanku dari Kota Senja"),
        ), listOf(
            Reply("Lagunya pantas ditempuh dua jam, Rez.", listOf(friend("reza", 1)), listOf(t("Makasih"), t("Lagu berikutnya aku tulis di kereta pulang"), t("Belum ada judulnya"))),
        )),
        Beat("reza_t3c", "reza", d(647, 19, all = setOf("nonton_reza_pelabuhan"), none = setOf("festival_reza_datang")), listOf(
            t("Kemarin aku cari kamu di depan panggung"),
            t("Nggak apa-apa. Salsa merekam semuanya, ini videonya"),
        ), listOf(
            Reply("Maaf, Rez. Aku nggak jadi berangkat.", listOf(friend("reza", -1)), listOf(t("Iya, nggak apa-apa"), t("Lain kali kami main di Kota Senja lagi"), t("Datang ya yang itu"))),
        )),
        Beat("seno_t3d", "seno", d(660, 9), listOf(
            t("Jadwal UAS semester lima: {tg:668} sampai {tg:672}."),
            t("Setelah itu kalian berangkat KKN. Saya akan berkunjung di minggu kedua."),
        ), listOf(
            Reply("Kami tunggu, Pak.", listOf(friend("seno", 1)), listOf(t("Siapkan teh untuk saya."), t("Kopi juga boleh."), t("Semangat UAS."))),
        )),

        // ------------------------------------------------------------ Bab 30. KKN (see the scene at the station)
        Beat("gk3_t3b", "grup_kkn", d(676, 19), listOf(
            g("fikri", "{tgl:680}, kumpul di Stasiun Senja jam 6 pagi"),
            g("putri", "Bawa sendal, jas hujan, obat pribadi. Daftarnya aku kirim"),
            g("gilang", "Dan senter. Nayla selalu bawa dua, tapi tetap"),
        ), listOf(
            Reply("Siap. Jam 6 di stasiun.", listOf(friend("fikri", 1), flag("kkn_siap")), listOf(g("nayla", "Dua minggu. Kita bisa"), g("fikri", "Jangan telat. Keretanya tidak menunggu"))),
        )),
        Beat("gk3_t3c", "grup_kkn", d(681, 9, none = setOf("kkn_selesai")), listOf(
            g("fikri", "Kami sudah sampai. Kamu di mana?"),
            g("gilang", "Kereta berikutnya hari Senin. Kami tunggu"),
            g("nayla", "Kalau berhalangan, kabari Pak Seno ya"),
        ), listOf(
            Reply("Maaf, aku telat. Aku menyusul kereta Senin.", listOf(friend("fikri", -1)), listOf(g("fikri", "Oke. Program jalan dulu"), g("gilang", "Kamu yang cuci piring minggu pertama"))),
        )),
        Beat("seno_t3e", "seno", d(694, 10, none = setOf("kkn_selesai")), listOf(
            t("KKN kelompokmu sudah selesai kemarin."),
            t("Teman-temanmu menyelesaikan programnya. Laporanmu tetap perlu ditulis, tetapi nilaimu tidak bisa penuh."),
            t("Kalau ada masalah di rumah atau di kos, ruangan saya terbuka."),
        ), listOf(
            Reply("Maaf, Pak. Saya akan menulis bagian saya dengan jujur.", listOf(friend("seno", 1)), listOf(t("Itu yang saya harapkan."), t("Semester depan kita mulai lagi."))),
        )),
        Beat("gk3_t3d", "grup_kkn", Cond(dayFrom = 694, dayTo = 696, from = 19 * 60, all = LIFE + setOf("kkn_selesai")), listOf(
            g("nayla", "Sudah sampai kos. Rasanya sepi tanpa suara kalian"),
            g("gilang", "Aku kangen piket cuci piring. Jangan dibilang ke siapa-siapa"),
            g("putri", "Laporan KKN kumpul {tgl:708}. Aku sudah mulai"),
            g("fikri", "Putri, istirahat dulu sehari saja"),
        ), listOf(
            Reply("Dua minggu terbaik selama kuliah. Makasih semuanya.", listOf(friend("nayla", 1), friend("gilang", 1), friend("putri", 1), friend("fikri", 1)), listOf(g("nayla", "Makasih juga"), g("fikri", "Kelompok 3 selamanya"))),
        )),

        // ------------------------------------------------------------ Bab 31. Day 701, Saturday: semester six
        Beat("seno_t3f", "seno", d(701, 9), listOf(
            t("Semester enam dimulai {tgl:703}."),
            t("Mulai sekarang, carilah satu pertanyaan yang ingin kamu jawab di skripsi. Satu saja, tapi yang membuatmu penasaran."),
        ), listOf(
            Reply("Saya ingin meneliti nelayan dan musim angin barat lebih dalam, Pak.", listOf(friend("seno", 2), flag("skripsi_nelayan")), listOf(t("Itu sudah kamu mulai sejak semester tiga."), t("Kita susun pelan-pelan."))),
            Reply("Saya ingin meneliti anak rantau di kota kecil, Pak.", listOf(friend("seno", 2), flag("skripsi_rantau")), listOf(t("Kamu salah satunya. Itu kekuatan dan juga jebakan."), t("Kita susun pelan-pelan."))),
        )),
        Beat("harun_t3a", "harun", d(708, 10), listOf(
            t("Selamat pagi. Ruang TU membuka posisi magang administrasi untuk mahasiswa tingkat akhir."),
            t("Saya ingat kerjamu yang rapi di tahun pertama. Kalau berminat, dua sore seminggu."),
        ), listOf(
            Reply("Saya berminat, Pak. Terima kasih masih ingat.", listOf(friend("harun", 2), flag("magang_tu")), listOf(t("Mulai Selasa depan."), t("Jangan terlambat. Itu juga masih saya ingat."))),
            Reply("Terima kasih, Pak. Semester ini saya fokus ke skripsi.", listOf(friend("harun", 1)), listOf(t("Keputusan yang masuk akal."), t("Semoga lancar."))),
        )),
        Beat("gkelas_t3b", "grup_kelas", d(MERDEKA_2 - 1, 18), listOf(
            g("gilang", "Besok tujuh belasan lagi! Panjat pinang tahun ini hadiahnya kipas angin"),
            g("salsa", "Aku jadi fotografer resmi panitia RT"),
            g("fikri", "Kampus libur. Ayo"),
        ), listOf(
            Reply("Aku ikut. Kali ini kita menang kipas angin.", listOf(friend("gilang", 1), flag("ikut_17an_2")), listOf(g("gilang", "Tim ember berjaya lagi"), g("reza", "Aku bagian bersorak, seperti biasa"))),
            Reply("Aku nonton dari pinggir saja.", emptyList(), listOf(g("gilang", "Penonton juga penting"), g("salsa", "Nanti aku foto kamu juga"))),
        )),

        // ------------------------------------------------------------ Bab 32. The exhibition
        Beat("salsa_t3a", "salsa", d(752, 20), listOf(
            t("Aku mau bilang sesuatu dan aku gemetar"),
            t("Aku dapat pameran foto tunggal pertama. Di Kafe Lentera, {tgl:763}"),
            t("Judulnya Tiga Tahun di Kota Senja. Kamu ada di beberapa fotonya"),
        ), listOf(
            Reply("Aku pasti datang, Sal. Jam berapa?", listOf(friend("salsa", 2), flag("datang_pameran")), listOf(t("Jam 7 malam"), t("Mama juga datang. Mama!"))),
            Reply("Selamat, Sal! Kalau sempat aku mampir.", listOf(friend("salsa", 1)), listOf(t("Makasih"), t("Kalau nggak sempat, aku kirim fotonya"))),
        )),
        Beat("putri_t3a", "putri", d(757, 21), listOf(
            t("Ayahku datang ke kampus kemarin. Pertama kali"),
            t("Dia ikut duduk di rapat himpunan, diam saja dari awal sampai akhir"),
            t("Di parkiran dia bilang: kamu tidak harus jadi dokter. Aku menangis di motor"),
        ), listOf(
            Reply("Akhirnya, Put. Kamu sudah lama menunggu kalimat itu.", listOf(friend("putri", 3)), listOf(t("Iya"), t("Makasih sudah jadi teman waktu aku belum berani"))),
        )),
        Beat("nadia_t3a", "nadia", d(770, 20, all = setOf("nadia_ke_kota")), listOf(
            t("Kak, aku masuk tim badminton SMA. Pemain inti!"),
            t("Pelatihnya bilang footwork-ku kayak orang yang tumbuh di pasir. Katanya itu pujian"),
            t("Turnamen antar-SMA {tgl:792}. Nonton ya?"),
        ), listOf(
            Reply("Kakak nonton. Kakak bawa spanduk.", listOf(friend("nadia", 2), flag("nonton_nadia_sma")), listOf(t("JANGAN SPANDUK"), t("Oke, spanduk kecil saja"))),
        )),
        Beat("nadia_t3b", "nadia", d(770, 20, all = setOf("nadia_di_desa")), listOf(
            t("Kak, aku masuk tim badminton kabupaten!"),
            t("Latihannya di kota kecamatan tiap Sabtu. Ayah yang antar naik motor"),
            t("Kata Ayah aku mirip Kakak waktu dulu ngotot kuliah"),
        ), listOf(
            Reply("Kakak bangga, Dik. Jaga lututmu.", listOf(friend("nadia", 2)), listOf(t("Siap"), t("Nanti aku kirim videonya"))),
        )),

        // ------------------------------------------------------------ Bab 33. Three years
        Beat("seno_t3g", "seno", d(801, 9), listOf(
            t("Jadwal UAS semester enam: {tg:808} sampai {tg:812}."),
            t("Setelah ini tinggal satu tahun lagi. Proposal skripsimu saya tunggu di semester tujuh."),
        ), listOf(
            Reply("Terima kasih atas tiga tahun ini, Pak.", listOf(friend("seno", 2)), listOf(t("Belum selesai."), t("Tapi saya juga berterima kasih."), t("Kelas kalian istimewa."))),
        )),
        Beat("gkelas_t3c", "grup_kelas", d(826, 17), listOf(
            g("salsa", "Tiga tahun! Bukit Senja nanti malam, foto keempat?"),
            g("reza", "Aku bawa gitar. Lagu baru, belum ada judulnya"),
            g("putri", "Aku bawa kue lagi. Kali ini resepnya dari Ayahku"),
            g("gilang", "Aku tetap bawa diri"),
        ), listOf(
            Reply("Aku datang. Jam 7 di Bukit Senja.", listOf(friend("salsa", 1), friend("reza", 1), friend("putri", 1), friend("gilang", 1), flag("bukit_tiga_tahun")), listOf(g("fikri", "Termos teh siap, tahun ketiga"), g("nayla", "Senter dua, seperti biasa"))),
        )),
        Beat("gkel_t3a", "grup_keluarga", d(840, 19), listOf(
            g("ibu", "Tiga tahun, Nak. Tinggal satu tahun lagi"),
            g("ayah", "Ayah sudah mulai menabung untuk baju wisudamu."),
            g("nadia", "Aku yang foto waktu wisuda. Sudah aku booking"),
            g("ibu", "Ibu doakan semuanya lancar"),
        ), listOf(
            Reply("Satu tahun lagi. Makasih sudah menunggu aku.", listOf(friend("ibu", 1), friend("ayah", 1), friend("nadia", 1)), listOf(g("ayah", "Ayah tidak menunggu. Ayah menemani."), g("nadia", "Kakak lebay, edisi ketiga"))),
        ), effects = listOf(flag("tahun3_selesai"))),

        // ------------------------------------------------------------ Aira, year three
        Beat("aira_t3a", "aira", Cond(dayFrom = 598, dayTo = 598, from = 20 * 60, all = LIFE, none = NOT_LATE), listOf(
            t("Kata Ibuku kamu mau KKN. Di mana?"),
            t("Aku magang lab sampai semester depan. Tiap pagi ambil sampel air di dermaga"),
        ), listOf(
            Reply("Nanti aku kabari. Kamu jaga kesehatan di dermaga ya.", listOf(love(1)), listOf(t("Iya"), t("Anginnya kencang tapi aku suka"), t("Semangat KKN-nya"))),
        )),
        Beat("aira_t3b", "aira", Cond(dayFrom = 694, dayTo = 696, from = 21 * 60, all = LIFE + setOf("kkn_selesai"), none = NOT_LATE), listOf(
            t("Gimana KKN-nya?"),
            t("Aku lihat foto di Jendela Salsa. Kamu kelihatan bahagia"),
        ), listOf(
            Reply("Capek, tapi bahagia. Nanti aku cerita panjang.", listOf(love(1)), listOf(t("Aku tunggu"), t("Telepon ya, kalau sudah tidur cukup"), t("Hehe"))),
        )),
        Beat("aira_t3c", "aira", Cond(dayFrom = 780, dayTo = 780, from = 20 * 60, all = LIFE, none = NOT_LATE), listOf(
            t("Laboratorium tempatku magang menawari kerja setelah lulus"),
            t("Aku belum jawab. Aku mau tanya kamu dulu"),
            t("Kamu sendiri, setelah lulus mau di mana?"),
        ), listOf(
            Reply("Aku belum tahu, Ra. Tapi aku mau tempat yang dekat laut.", listOf(love(2), flag("rencana_laut")), listOf(t("Kota Pelabuhan dekat laut"), t("Cuma bilang lho"))),
            Reply("Ambil kalau itu yang kamu mau. Jangan tunggu aku.", listOf(love(1)), listOf(t("Hmm. Oke"), t("Tapi aku tetap mau tahu pendapatmu"))),
        )),
        Beat("aira_t3d", "aira", Cond(dayFrom = 813, dayTo = 813, from = 19 * 60, all = LIFE, none = NOT_LATE), listOf(
            t("Libur semester nanti aku pulang ke Kota Senja lagi"),
            t("{tg:816} sampai {tg:819}. Bukit Senja, siang hari?"),
        ), listOf(
            Reply("Iya. Aku tunggu di bangku dekat pohon.", listOf(love(2), flag("aira_kunjung_t3")), listOf(t("Yay"), t("Aku bawa roti lagi. Tradisi"))),
            Reply("Maaf, Ra. Libur ini aku di desa.", listOf(love(-1)), listOf(t("Oke"), t("Lain kali ya"))),
        )),
        Beat("aira_t3e", "aira", Cond(dayFrom = 826, dayTo = 826, from = 21 * 60 + 30, all = LIFE, none = NOT_LATE), listOf(
            t("Tiga tahun, {nama}"),
            t("Bulannya masih sama. Kita yang berubah"),
        ), listOf(
            Reply("Berubah, tapi masih lihat bulan yang sama.", listOf(love(2)), listOf(t("Iya"), t("Selamat malam"), t("Sampai purnama berikutnya"))),
        )),
    )

    val scenes = listOf(
        Scene("festival_reza", "Festival musik Kota Pelabuhan", Cond(dayFrom = 646, dayTo = 646, from = 7 * 60, until = 12 * 60, at = "stasiun", all = LIFE + setOf("nonton_reza_pelabuhan")), listOf(
            Say("", "Kereta ke Kota Pelabuhan penuh anak muda dengan kaus band. Dua jam kemudian kamu berdiri di lapangan dekat dermaga, di depan panggung besar."),
            Say("", "Senja Akustik tampil sore hari. Reza memetik pembuka Peron Sore, dan Gilang di kahon memejamkan mata."),
            Say("Reza", "Lagu ini untuk teman yang datang jauh-jauh dari Kota Senja hari ini.", Mood.SENYUM),
            Say("", "Kereta malam membawamu pulang. Di grup, Salsa mengirim foto kalian bertiga dengan lampu panggung di belakang."),
        ), effects = listOf(friend("reza", 3), friend("gilang", 1), Effect.Money(-90_000, "Tiket kereta dan festival"), Effect.Need(Needs.WARAS, 15), Effect.Time(14 * 60), flag("festival_reza_datang"))),
        Scene("mudik_lebaran2", "Lebaran ketiga di Tanjung Lentera", Cond(dayFrom = R2.lebaran - 1, dayTo = R2.lebaran - 1, from = 6 * 60, until = 11 * 60, at = "stasiun", all = LIFE + setOf("mudik_lebaran2")), listOf(
            Say("", "Kereta mudik penuh seperti tahun lalu. Kali ini kamu tahu harus duduk di gerbong paling belakang, dekat jendela yang bisa dibuka."),
            Say("", "Malam takbiran, Nadia sudah terlalu besar untuk memukul bedug sendiri. Ia menarikmu ikut."),
            Line.Do(listOf(Effect.Overnight(6 * 60))),
            Say("", "Pagi Lebaran. Salat Id di lapangan dekat pantai, lalu bersalaman dengan tetangga yang bertanya kapan wisuda."),
            Say("Ibu", "Mohon maaf lahir dan batin, Nak. Tahun depan, semoga kamu pulang membawa toga.", Mood.SENYUM),
            Line.Do(listOf(Effect.Overnight(7 * 60))),
            Say("", "Hari kedua Lebaran kalian bersilaturahmi ke rumah Pak Karta dan Pak Kades. Di setiap rumah ada kue nastar dan pertanyaan yang sama: kapan wisuda?"),
            Say("Ayah", "Besok Ayah antar ke stasiun. Ibumu sudah membungkus rendang untuk teman-teman kosmu.", Mood.SENYUM),
            Line.Do(listOf(Effect.Overnight(7 * 60))),
            Say("", "Kereta sore membawamu kembali ke kota dengan sekantong ketupat dan rendang."),
            Line.Do(listOf(Effect.Time(10 * 60))),
        ), effects = listOf(friend("ibu", 2), friend("ayah", 1), friend("nadia", 1), Effect.Money(-70_000, "Tiket kereta mudik"), Effect.Item("bahan_masak", 2), Effect.Need(Needs.WARAS, 20), flag("lebaran2_di_desa"))),
        // KKN: two weeks in one scene, days 680 to 693. Each night passes where you are.
        Scene("kkn_tanjung", "KKN di Tanjung Lentera", Cond(dayFrom = 680, dayTo = 680, from = 5 * 60 + 30, until = 10 * 60, at = "stasiun", all = LIFE + setOf("kkn_desa")), kknLines(true, late = false),
            effects = kknEnd()),
        Scene("kkn_gunung", "KKN di Desa Kaki Gunung", Cond(dayFrom = 680, dayTo = 680, from = 5 * 60 + 30, until = 10 * 60, at = "stasiun", all = LIFE, none = setOf("kkn_desa")), kknLines(false, late = false),
            effects = kknEnd()),
        // Missed the group's train: alone on a later one, two nights fewer, and Gilang's welcome.
        Scene("kkn_tanjung_susul", "Menyusul KKN di Tanjung Lentera", Cond(dayFrom = 681, dayTo = 682, from = 5 * 60 + 30, until = 10 * 60, at = "stasiun", all = LIFE + setOf("kkn_desa"), none = setOf("kkn_selesai")), kknLines(true, late = true),
            effects = kknEnd() + flag("kkn_menyusul")),
        Scene("kkn_gunung_susul", "Menyusul KKN di Desa Kaki Gunung", Cond(dayFrom = 681, dayTo = 682, from = 5 * 60 + 30, until = 10 * 60, at = "stasiun", all = LIFE, none = setOf("kkn_desa", "kkn_selesai")), kknLines(false, late = true),
            effects = kknEnd() + flag("kkn_menyusul")),
        Scene("tujuh_belasan2", "Tujuh belasan kedua", Cond(dayFrom = MERDEKA_2, dayTo = MERDEKA_2, from = 7 * 60 + 30, until = 12 * 60, at = "lapangan", all = LIFE + setOf("ikut_17an_2")), listOf(
            Say("", "Lapangan Kota lagi. Batang pinang yang sama, oli yang sama, dan Gilang yang sama bersemangatnya."),
            Say("Gilang", "Strategi tahun ini: Fikri di bawah, aku di tengah, kamu di puncak. Seperti tahun lalu, tapi lebih yakin.", Mood.SENYUM),
            Say("", "Kalian jatuh dua kali. Di percobaan ketiga, tanganmu menyentuh kotak hadiah. Isinya kipas angin kecil dan dua bungkus kopi."),
            Say("", "Salsa memotret kalian bertiga yang belepotan oli, tertawa di bawah bendera."),
        ), effects = listOf(friend("gilang", 2), friend("fikri", 1), friend("salsa", 1), Effect.Need(Needs.WARAS, 15), Effect.Time(3 * 60), flag("lomba_17an_2"))),
        Scene("pameran_salsa", "Pameran foto Salsa", Cond(dayFrom = 763, dayTo = 763, from = 18 * 60 + 30, until = 22 * 60, at = "kafe", all = LIFE + setOf("datang_pameran")), listOf(
            Say("", "Dinding Kafe Lentera penuh foto berbingkai kayu. Bukit Senja, tiga kali, dengan orang yang sama di barisan depan."),
            Say("", "Di satu foto kamu sedang tertawa di malam keakraban, wajahmu setengah tertutup asap api unggun."),
            Say("Salsa", "Itu foto favoritku. Kamu nggak tahu aku foto, makanya bagus.", Mood.SENYUM),
            Say("", "Mama Salsa berdiri lama di depan foto Pantai Senja. Ia menyeka mata, lalu membeli foto itu dengan harga penuh."),
        ), effects = listOf(friend("salsa", 3), Effect.Need(Needs.WARAS, 12), flag("pameran_salsa_datang"))),
        Scene("turnamen_nadia", "Turnamen badminton Nadia", Cond(dayFrom = 792, dayTo = 792, from = 8 * 60, until = 14 * 60, at = "lapangan", all = LIFE + setOf("nonton_nadia_sma")), listOf(
            Say("", "Gedung olahraga pinjaman penuh suara sepatu berdecit. Nadia mengikat tali sepatunya tiga kali."),
            Say("Nadia", "Spanduknya kecil kan? Oke. Oke. Aku main.", Mood.KAGET),
            Say("", "Ia kalah di semifinal setelah tiga set. Di pinggir lapangan ia menangis sebentar, lalu tertawa karena spandukmu terbalik."),
            Say("Nadia", "Tahun depan semifinal lagi, tapi menang.", Mood.SENYUM),
        ), effects = listOf(friend("nadia", 3), Effect.Need(Needs.WARAS, 10), flag("turnamen_nadia_ditonton"))),
        Scene("aira_kunjung_t3", "Bukit Senja, libur semester enam", Cond(dayFrom = 816, dayTo = 819, from = 11 * 60, until = 17 * 60, at = "bukit", all = LIFE + setOf("aira_kunjung_t3")), listOf(
            Say("", "Aira datang dengan jaket laboratorium yang lupa dilepas. Ada noda biru kecil di lengannya."),
            Say("Aira", "Jangan tanya. Ada larutan yang meledak sedikit. Sedikit saja.", Mood.SENYUM),
            Say("", "Kalian bicara soal skripsi, laut, dan kota mana yang akan kalian sebut rumah setelah lulus."),
            Choose(listOf(
                Option("\"Ke mana pun nanti, aku mau kita tetap ke bukit ini.\"", listOf(love(2)), listOf(
                    Say("Aira", "Setuju. Bukit ini tidak boleh dijual ke siapa pun.", Mood.SENYUM))),
                Option("Diam saja, mendengarkan angin", listOf(love(1)), listOf(
                    Say("", "Kalian diam lama. Sampai roti di pangkuan Aira habis dimakan burung gereja."))),
            )),
        ), effects = listOf(love(2), flag("aira_kunjung_t3_selesai"), Effect.Need(Needs.WARAS, 15))),
        Scene("bukit_tiga_tahun", "Tiga tahun di Bukit Senja", Cond(dayFrom = 826, dayTo = 826, from = 18 * 60 + 30, until = 22 * 60, at = "bukit", all = LIFE + setOf("bukit_tiga_tahun")), listOf(
            Say("", "Reza memetik lagu baru tanpa judul. Fikri menuang teh ke gelas-gelas plastik yang sama sejak tahun pertama."),
            Say("", "Salsa memasang kamera di atas batu yang sama, lalu berlari ke barisan."),
            Say("Nayla", "Tahun depan foto terakhir. Aku nggak siap.", Mood.SEDIH),
            Say("Putri", "Tahun depan foto pakai toga. Itu lain. Itu awal.", Mood.SENYUM),
            Say("", "Lampu kota menyala di bawah kalian, satu per satu, seperti tiga tahun lalu."),
        ), effects = listOf(flag("foto_tiga_tahun"), Effect.Need(Needs.WARAS, 20))),
    )

    /** The two weeks of KKN, night by night. [home] is Tanjung Lentera, your own village. */
    private fun kknLines(home: Boolean, late: Boolean): List<Line> {
        val night = Line.Do(listOf(Effect.Overnight(6 * 60), Effect.Need(Needs.MAKAN, 30), Effect.Need(Needs.MINUM, 30)))
        val start = if (!late) listOf(
            Say("", "Kelompok 3 berkumpul di peron dengan ransel besar. Fikri membawa termos, Nayla dua senter, Putri map berisi jadwal, Gilang kardus mi instan."),
            Say("", if (home) "Ayah menunggu di stasiun kecil Tanjung Lentera. Ia membawa teman-temanmu ke balai desa satu per satu dengan motornya."
                else "Bus kecil membawa kalian naik ke Desa Kaki Gunung. Kebun kopi menghijau di lereng, dan udara pagi dingin sekali."),
            Say("", "Minggu pertama: mengenal warga. Kalian mendatangi rumah satu per satu, mencatat, minum teh yang terlalu manis."),
            night, night, night,
        ) else listOf(
            Say("", "Peron hampir kosong. Kamu naik kereta sendirian dengan ransel besar, dua hari setelah kelompokmu berangkat."),
            Say("", if (home) "Ayah menjemput di stasiun kecil Tanjung Lentera tanpa bertanya apa-apa. Di balai desa, teman-temanmu sudah menempel jadwal di dinding."
                else "Bus kecil membawamu naik ke Desa Kaki Gunung. Di balai desa, teman-temanmu sudah menempel jadwal di dinding."),
            Say("Gilang", "Akhirnya! Selamat datang. Kamu piket cuci piring seminggu, itu hukumnya.", Mood.SENYUM),
            Say("", "Kamu menyusul mendatangi rumah-rumah warga yang belum sempat dicatat."),
            night,
        )
        return start + listOf(
            Choose(listOf(
                Option("Mengajar anak-anak membaca di balai desa", listOf(Effect.Var(Campus.SOSIAL, 3), flag("kkn_ajar_anak")), listOf(
                    Say("", "Sore-sore balai desa penuh anak kecil. Satu anak membaca keras-keras buku cerita tentang mercusuar, lalu memeluk bukunya."))),
                Option(if (home) "Membantu nelayan mencatat hasil tangkapan dan utang" else "Membantu petani kopi mencatat panen dan utang",
                    listOf(Effect.Var(Campus.AKADEMIK, 3), flag("kkn_buku_warga")), listOf(
                    Say("", if (home) "Pak Karta membawa buku tulis lusuh berisi angka-angka. Untuk pertama kalinya ia tahu berapa sebenarnya utangnya ke juragan."
                        else "Bapak Nayla membawa catatan panen dari lima tahun. Kalian menyusunnya jadi tabel, dan ia menatap angka-angka itu lama sekali."))),
            )),
            night, night, night,
            Say("", "Minggu kedua, Pak Seno datang dengan kereta pagi. Ia duduk di lantai balai desa, minum teh, dan mendengarkan warga lebih lama dari siapa pun."),
            Say("Pak Seno", "Program yang baik itu yang masih berjalan setelah kalian pulang. Pastikan ada yang meneruskan.", Mood.SENYUM),
            night, night, night,
            Say("", if (home) "Malam terakhir, Ibu memasak untuk satu kelompok. Gilang menambah nasi tiga kali, dan Nadia menunjukkan semua gambarnya pada Putri."
                else "Malam terakhir, ibu Nayla memasak untuk satu kelompok. Nayla tertawa lebih keras dari yang pernah kalian dengar di kota."),
            night, night, night, night,
            Say("", "Pagi kepulangan, anak-anak berlari mengejar mobil bak terbuka sampai ujung jalan desa. Gilang pura-pura tidak menangis."),
            Say("", "Kereta sore membawa kalian kembali ke Stasiun Senja. Dua minggu terasa seperti satu musim penuh."),
            Line.Do(listOf(Effect.Time(10 * 60))),
        )
    }

    private fun kknEnd(): List<Effect> = listOf(friend("putri", 2), friend("nayla", 2), friend("fikri", 2), friend("gilang", 2), friend("seno", 2),
        Effect.Money(-120_000, "Iuran dan tiket KKN"), Effect.Need(Needs.WARAS, 20), flag("kkn_selesai"))

    val calendar = listOf(
        CalEvent(R2.lebaran - 1, "06.00", "Mudik Lebaran: kereta pagi ke Tanjung Lentera", Cond(all = LIFE + setOf("mudik_lebaran2")), open = "map:stasiun"),
        CalEvent(605, "08.00", "UTS semester lima mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(646, "07.00", "Festival musik Kota Pelabuhan: kereta pagi dari Stasiun Senja", Cond(all = LIFE + setOf("nonton_reza_pelabuhan")), open = "map:stasiun"),
        CalEvent(668, "08.00", "UAS semester lima mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(680, "06.00", "Berangkat KKN dari Stasiun Senja (sampai {tgl:693})", Cond(all = LIFE), open = "map:stasiun"),
        CalEvent(MERDEKA_2, "08.00", "Lomba tujuh belasan di Lapangan Kota", Cond(all = LIFE + setOf("ikut_17an_2")), open = "map:lapangan"),
        CalEvent(745, "08.00", "UTS semester enam mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(763, "19.00", "Pameran foto Salsa di Kafe Lentera", Cond(all = LIFE + setOf("datang_pameran")), open = "map:kafe"),
        CalEvent(792, "08.00", "Turnamen badminton Nadia", Cond(all = LIFE + setOf("nonton_nadia_sma")), open = "map:lapangan"),
        CalEvent(808, "08.00", "UAS semester enam mulai", Cond(all = LIFE), open = "map:kantor"),
        CalEvent(816, "12.00", "Bertemu {lead} di Bukit Senja (sampai {tgl:819})", Cond(all = LIFE + setOf("aira_kunjung_t3")), open = "map:bukit"),
        CalEvent(826, "19.00", "Foto tiga tahun di Bukit Senja", Cond(all = LIFE + setOf("bukit_tiga_tahun")), open = "map:bukit"),
    )
}
