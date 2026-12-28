package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Bab 2, "Setelah festival" (days 15 to 21, docs/CERITA-LANJUTAN.md): Ayah and Nadia come from the
 * village to visit, Nadia (your little sister) fills the family group, and Damar, an old classmate from primary
 * school, turns up at the garage by the town field. Everything here waits for Bab 1 to be over
 * (flag [Life.DONE]), so a game still in its first two weeks never sees it.
 */
object ChatBab2 {
    private val LIFE = setOf(Life.DONE)

    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet(), after: String? = null) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = LIFE + all, none = none, after = after)

    private fun t(text: String) = Msg(false, text)
    private fun g(who: String, text: String) = Msg(false, text, from = who)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Day 15, Saturday: the morning after
        // Aira's first message depends on how the festival ended.
        Beat("aira_b2_janji", "aira", d(15, 7, 30, all = setOf("bab1_akhir_janji")), listOf(
            t("Pagi, {nama}. Aku sudah sampai di Kota Pelabuhan"),
            t("Kamarku kecil, tapi jendelanya menghadap laut"),
            t("Aku tempel tiket peron kemarin di dinding. Biar ingat janji kita"),
        ), listOf(
            Reply("Purnama berikutnya, ingat ya.", listOf(love(1)), listOf(t("Nggak mungkin lupa. Telepon aku Minggu malam ya"))),
            Reply("Kirim foto lautnya dong.", emptyList(), listOf(t("Nanti sore, pas langitnya jingga. Biar kayak di Bukit Senja"))),
        )),
        Beat("aira_b2_susul", "aira", d(15, 7, 30, all = setOf("bab1_akhir_susul")), listOf(
            t("{nama}! Aku sudah di Pelabuhan"),
            t("Kata Kak Dita, berkas pertukaranmu sudah masuk. Kamu menyusul semester depan, kan?"),
            t("Sampai itu, kita telepon tiap malam ya"),
        ), listOf(
            Reply("Iya. Semester depan aku di sana.", listOf(love(1)), listOf(t("Aku hitung harinya. Kayak dulu menghitung ke purnama"))),
            Reply("Doakan berkasnya lancar ya.", emptyList(), listOf(t("Pasti. Aku tanya-tanya ke kampus sini juga"))),
        )),
        Beat("aira_b2_pisah", "aira", d(15, 9, 0, all = setOf("bab1_akhir_pisah")), listOf(
            t("Aku sudah sampai. Kotanya ramai sekali"),
            t("Makasih sudah datang ke festival, walau kita banyak diam"),
        ), listOf(
            Reply("Hati-hati di sana, Ra.", emptyList(), listOf(t("Kamu juga. Semangat kuliahnya"))),
        )),
        Beat("aira_b2_terlambat", "aira", Cond(dayFrom = 22, dayTo = 22, from = 20 * 60, all = LIFE + setOf("bab1_akhir_terlambat")), listOf(
            t("Hai. Maaf baru balas"),
            t("Aku butuh waktu. Aku kira kamu bakal datang malam itu"),
            t("Tapi aku nggak marah lagi kok. Gimana kuliahmu?"),
        ), listOf(
            Reply("Maaf, Ra. Aku menyesal nggak datang.", listOf(love(1)), listOf(t("Sudah. Yang penting sekarang kamu masih di sini"))),
            Reply("Lancar. Kamu gimana di sana?", emptyList(), listOf(t("Pelan-pelan betah. Nanti aku cerita ya"))),
        )),

        // 10.00 Ibu: Ayah is coming home.
        Beat("ibu_b2a", "ibu", d(15, 10), listOf(
            t("Nak, kabar baik. Ayah dan Nadia mau menjengukmu ke kota"),
            t("Keretanya sampai jam 4 sore di Stasiun Senja. Ibu titip ikan asin dan gorengan"),
            t("Bisa jemput mereka? Ibu tidak ikut, warung lagi ramai"),
            t("Ayah sekarang pakai HP baru, nomornya ganti. Simpan ya"),
        ), listOf(
            Reply("Bisa, Bu. Aku yang jemput.", listOf(friend("ibu", 1), flag("jemput_ayah")), listOf(t("Alhamdulillah. Ayah pasti senang"))),
            Reply("Aku usahakan, Bu.", listOf(flag("jemput_ayah")), listOf(t("Jangan telat ya. Adikmu sudah kangen dari kemarin"))),
        ), effects = listOf(unlock("contact:ayah"))),
        Beat("ayah_b2a", "ayah", d(15, 12, 30, after = "ibu_b2a"), listOf(
            t("Ini Ayah."),
            t("Kereta sudah lewat Tanjung Lentera. Sampai jam 4."),
            t("Tidak usah repot. Kalau sempat saja."),
        ), listOf(
            Reply("Aku jemput, Yah. Sampai ketemu di stasiun.", listOf(friend("ayah", 1)), listOf(t("Baik."))),
            Reply("Siap, Yah.", emptyList(), listOf(t("Baik."))),
        )),

        // 19.10 If nobody came to the station: Ayah and Nadia found their own way.
        Beat("ayah_b2c", "ayah", d(15, 19, 10, none = setOf("ayah_pulang")), listOf(
            t("Kami sudah sampai penginapan. Naik angkot dari stasiun."),
            t("Tidak apa-apa. Kamu pasti sibuk."),
        ), listOf(
            Reply("Maaf, Yah. Besok pagi aku ke penginapan.", listOf(friend("ayah", 1)), listOf(t("Baik. Nadia menunggu."), t("Bawa sarapan kalau sempat."))),
            Reply("Maaf, Yah. Aku lupa.", emptyList(), listOf(t("Ya sudah."), t("Istirahat."))),
        ), effects = listOf(friend("ayah", -1), friend("nadia", -1), flag("lupa_jemput"))),

        // 19.30 From the inn: Nadia makes a family group, Ibu reads it in the village.
        Beat("gkel_b2a", "grup_keluarga", d(15, 19, 30), listOf(
            g("nadia", "Aku bikin grup keluarga dari penginapan!! Biar Ayah nggak cuma bales jempol"),
            g("ibu", "Pintar adikmu. Sudah makan semua? Jangan jajan sembarangan di kota"),
            g("ayah", "👍"),
            g("nadia", "TUH KAN"),
        ), listOf(
            Reply("Hahaha. Sudah, Bu. Tadi makan bareng.", emptyList(), listOf(g("nadia", "Kak, nanti ajarin PR matematikaku ya. Plis"))),
            Reply("Ayah, coba ketik satu kalimat.", emptyList(), listOf(g("ayah", "Selamat makan."), g("nadia", "MAJU PESAT"))),
        ), effects = listOf(unlock("contact:nadia"), unlock("contact:grup_keluarga"))),
        Beat("nadia_b2a", "nadia", d(15, 21, after = "gkel_b2a"), listOf(
            t("Kakkk"),
            t("PR matematikaku pecahan, besok dikumpul"),
            t("Aku udah coba tapi hasilnya aneh semua"),
            t("Bantuin yaaa"),
        ), listOf(
            Reply("Sini, kirim soalnya. Kita kerjakan bareng.", listOf(friend("nadia", 2), flag("bantu_nadia_pr")), listOf(
                t("YEAY. Kakak terbaik sedunia"),
                t("Eh tapi jangan bilang Ibu aku belum ngerjain dari kemarin"))),
            Reply("Coba dulu sendiri, nanti kakak cek.", listOf(friend("nadia", 1)), listOf(
                t("Hmm oke. Tapi beneran dicek ya"))),
        )),

        // ------------------------------------------------------------ Day 16, Sunday: badminton and Damar
        Beat("nadia_b2b", "nadia", d(16, 8, 30), listOf(
            t("Kak, anterin aku ke Lapangan Kota jam 10 dong"),
            t("Latihan badminton sebelum pulang ke desa. Ayah lagi ngopi di penginapan"),
        ), listOf(
            Reply("Oke, jam 10 kita berangkat.", listOf(friend("nadia", 1), flag("antar_nadia")), listOf(t("Asik. Aku bawa dua raket, kakak ikut main"))),
            Reply("Naik sepeda sendiri bisa kan?", emptyList(), listOf(t("Yaudah deh. Hati-hati sendiri nanti kalau aku diculik"), t("BERCANDA"))),
        )),
        Beat("nadia_b2c", "nadia", d(16, 12, 15, all = setOf("antar_nadia"), none = setOf("main_badminton")), listOf(
            t("Kakak nggak datang"),
            t("Aku naik angkot sama Ayah ke lapangan"),
            t("Nggak apa-apa sih. Cuma aku sudah bawa dua raket"),
        ), listOf(
            Reply("Maaf, Dik. Kakak ketiduran.", listOf(friend("nadia", 1)), listOf(t("Hmm. Lain kali di desa, Kakak harus main"), t("Janji ya"))),
            Reply("Maaf. Nanti Kakak ganti, traktir es.", emptyList(), listOf(t("Dua es"), t("Deal"))),
        ), effects = listOf(friend("nadia", -1))),
        Beat("damar_b2a", "damar", Cond(dayFrom = 16, dayTo = 18, from = 13 * 60, all = LIFE + setOf("kenal_damar")), listOf(
            t("Ini Damar. Yang tadi di bengkel"),
            t("Sumpah aku masih kaget. Terakhir ketemu kita masih main layangan di lapangan itu"),
            t("Kamu masih ingat layangan merah yang nyangkut di tiang listrik?"),
        ), listOf(
            Reply("Yang kamu panjat terus dimarahi Pak RT? Ingat banget.", listOf(friend("damar", 2)), listOf(
                t("HAHAHA. Itu legenda"),
                t("Main ke bengkel kapan-kapan ya. Kopinya gratis, ngobrolnya juga"))),
            Reply("Samar-samar. Senang ketemu lagi, Mar.", listOf(friend("damar", 1)), listOf(
                t("Sama. Main ke bengkel ya kapan-kapan"))),
        )),

        // ------------------------------------------------------------ Day 17, Monday
        Beat("harun_b2a", "harun", d(17, 8, 40), listOf(
            t("Selamat pagi. Terima kasih atas kerja kerasmu menjelang festival."),
            t("Mulai minggu ini, kerja paruh waktu di TU berjalan seperti biasa. Bila ingin jam tambahan, sampaikan pada saya."),
        ), listOf(
            Reply("Baik, Pak. Saya ingin jam tambahan.", listOf(friend("harun", 1), flag("tu_tambah")), listOf(t("Baik. Saya catat. Jangan sampai kuliahmu terganggu."))),
            Reply("Terima kasih, Pak. Jam biasa dulu.", emptyList(), listOf(t("Baik. Utamakan kuliah."))),
        )),

        // ------------------------------------------------------------ Day 18, Tuesday: a drawing and a thumbs-up
        Beat("gkel_b2b", "grup_keluarga", d(18, 19), listOf(
            g("nadia", "Gambarku menang lomba poster sekolah!! Juara 2"),
            g("ibu", "Masya Allah, pintar anak Ibu"),
            g("ayah", "👍"),
            g("nadia", "Ayahhh. Satu kalimat aja"),
        ), listOf(
            Reply("Keren, Nad! Pajang di ruang tamu.", listOf(friend("nadia", 1)), listOf(g("nadia", "Udah dipajang Ibu di kulkas hehe"))),
            Reply("Selamat ya. Traktir dong.", emptyList(), listOf(g("nadia", "Uang hadiahnya buat beli pensil warna dulu"))),
        )),
        Beat("ayah_b2b", "ayah", d(18, 20, 30, after = "gkel_b2b"), listOf(
            t("Jangan bilang adikmu."),
            t("Ayah sudah lihat gambarnya tiga kali."),
            t("Ayah bangga. Sama kamu juga. Kuliah dan kerja sekaligus."),
            t("Ayah tidak pandai bilang begini di grup."),
        ), listOf(
            Reply("Bilang langsung ke Nadia, Yah. Dia pasti senang.", listOf(friend("ayah", 1), flag("ayah_bicara")), listOf(t("Nanti Ayah coba. Besok pagi."))),
            Reply("Makasih, Yah. Aku juga senang Ayah datang.", listOf(friend("ayah", 2)), listOf(t("Ayah juga."))),
        )),

        // ------------------------------------------------------------ Day 19, Wednesday: the quiet garage
        Beat("damar_b2b", "damar", Cond(dayFrom = 19, dayTo = 19, from = 18 * 60, all = LIFE + setOf("kenal_damar")), listOf(
            t("Bengkel sepi lagi hari ini"),
            t("Sejak ada bengkel besar di jalan utama, pelanggan tinggal yang langganan lama"),
            t("Ayahku bilang nggak apa-apa. Tapi aku lihat dia hitung uang tiga kali tadi"),
        ), listOf(
            Reply("Kita pikirkan bareng, Mar. Mungkin ada cara.", listOf(friend("damar", 2), flag("peduli_damar")), listOf(
                t("Makasih. Dengar kamu bilang gitu aja udah lega"))),
            Reply("Semoga cepat ramai lagi ya.", listOf(friend("damar", 1)), listOf(t("Amin. Eh, nggak usah dipikirin. Kuliah aja yang bener"))),
        )),

        // ------------------------------------------------------------ Day 21, Friday: a cousin's wedding, lunch, and the west wind ahead
        Beat("ibu_b2b", "ibu", d(21, 8), listOf(
            t("Nak, siang ini kita makan bersama di Warung Bu Sri ya, jam 12"),
            t("Sepupumu menikah, jadi semua datang ke kota. Ayah yang traktir katanya"),
        ), listOf(
            Reply("Siap, Bu. Aku datang.", emptyList(), listOf(t("Jangan telat. Adikmu sudah lapar dari pagi"))),
        )),
    )

    val scenes = listOf(
        Scene("ayah_pulang", "Ayah menjenguk", Cond(dayFrom = 15, dayTo = 15, from = 15 * 60 + 30, until = 19 * 60, at = "stasiun", all = LIFE), listOf(
            Say("", "Kereta sore masuk pelan ke Stasiun Senja. Peron yang dua minggu lalu terasa berat, sore ini terasa lain."),
            Say("", "Ayah turun dengan kemeja kotak-kotak terbaiknya, membawa kardus bertali rafia. Nadia melompat turun di belakangnya dan langsung melambai."),
            Say("Ayah", "Baru dua minggu di kota, kamu sudah kelihatan kurus.", Mood.SENYUM),
            Choose(listOf(
                Option("Memeluk Ayah", listOf(friend("ayah", 2)), listOf(
                    Say("", "Ayah diam sebentar, lalu menepuk punggungmu dua kali. Itu caranya bilang rindu. Nadia ikut memeluk dari samping."))),
                Option("\"Sini, Yah, aku bawakan.\"", listOf(friend("ayah", 1)), listOf(
                    Say("Ayah", "Kardusnya berat. Isinya ikan asin buat kamu dan teman kos, titipan ibumu."))),
            )),
            Say("Ayah", "Bagaimana kuliahnya? Kosnya layak? Ibumu bilang kamu juga kerja di kantor kampus."),
            Say("Ayah", "Bagus. Asal jangan lupa makan.", Mood.SENYUM),
            Say("", "Malam itu kalian bertiga makan di warung dekat stasiun. Ayah dan Nadia menginap di penginapan sebelah, lalu pulang ke desa besok sore."),
        ), effects = listOf(flag("ayah_pulang"), friend("ibu", 1))),
        Scene("badminton_nadia", "Badminton bersama Nadia", Cond(dayFrom = 16, dayTo = 16, from = 9 * 60 + 30, until = 12 * 60, at = "lapangan", all = LIFE + setOf("antar_nadia")), listOf(
            Say("", "Lapangan Kota ramai anak-anak latihan. Nadia mengikat tali sepatunya dua kali, lalu menyodorkan raket."),
            Say("Nadia", "Kakak jaga belakang. Kalau kalah, traktir es.", Mood.SENYUM),
            Say("", "Kamu kalah 15-21. Nadia tertawa sampai terduduk, lalu membelikanmu es dengan uang jajannya sendiri."),
            Say("Nadia", "Besok aku pulang. Kakak jangan lupa makan, ya.", Mood.SENYUM),
        ), effects = listOf(friend("nadia", 2), flag("main_badminton"))),
        Scene("bengkel_damar", "Bengkel Damar", Cond(dayFrom = 16, dayTo = 20, from = 9 * 60, until = 17 * 60, at = "lapangan", all = LIFE), listOf(
            Say("", "Di sebelah Lapangan Kota ada bengkel kecil bercat biru yang pintunya setengah terbuka. Bau oli dan suara radio tua."),
            Say("", "Seorang pemuda berwajah coreng oli menoleh, lalu menjatuhkan kunci inggrisnya."),
            Say("Damar", "Kamu... {nama}? Anak yang dulu layangannya selalu putus duluan?", Mood.KAGET),
            Say("Damar", "Ini aku, Damar! Kelas 3 kita sebangku!", Mood.SENYUM),
            Choose(listOf(
                Option("\"Damar! Kamu nggak berubah, masih suka coreng-coreng.\"", listOf(friend("damar", 2)), listOf(
                    Say("Damar", "Bedanya sekarang corengnya oli, bukan cat air. Hahaha."))),
                Option("\"Maaf, aku hampir nggak kenal.\"", listOf(friend("damar", 1)), listOf(
                    Say("Damar", "Wajar. Sepuluh tahun. Aku juga dulu lebih pendek dari kamu."))),
            )),
            Say("Damar", "Aku kuliah Teknik Mesin di Universitas Senja, sambil bantu bengkel bapakku. Kita satu kampus ternyata."),
            Say("Damar", "Minta nomormu dong. Jangan hilang sepuluh tahun lagi."),
        ), effects = listOf(flag("kenal_damar"), unlock("contact:damar"))),
        Scene("makan_keluarga", "Makan bersama", Cond(dayFrom = 21, dayTo = 21, from = 11 * 60 + 30, until = 15 * 60, at = "warung", all = LIFE), listOf(
            Say("", "Sepupumu menikah di kota, jadi seluruh keluarga datang. Sepulang kondangan, Warung Bu Sri penuh suara sendok. Nadia menghabiskan satu es teh sebelum makanannya datang."),
            Say("Ayah", "Sebentar lagi musim angin barat. Kalau ombak tinggi, Ayah tidak bisa melaut berminggu-minggu."),
            Say("", "Ibu diam. Nadia berhenti menyendok."),
            Say("Ayah", "Jangan dipikirkan. Kamu kuliah saja yang benar. Ayah sudah biasa."),
            Choose(listOf(
                Option("\"Nanti aku telepon tiap minggu, Yah.\"", listOf(friend("ayah", 2), flag("ayah_dekat")), listOf(
                    Say("Ayah", "Ayah tunggu. Biar Ayah belajar ngetik lebih dari jempol.", Mood.SENYUM),
                    Say("", "Nadia tertawa paling keras."))),
                Option("\"Aku bisa kerja paruh waktu kalau perlu, Yah.\"", listOf(friend("ayah", 1), flag("ayah_tenang")), listOf(
                    Say("Ayah", "Asal kuliahmu tidak keteteran. Itu janji, ya."))),
                Option("\"Ayah tidak coba kerja di darat saja?\"", listOf(flag("ayah_tanya")), listOf(
                    Say("Ayah", "Laut itu kerja Ayah dari kecil. Tapi nanti kita lihat.", Mood.SEDIH))),
            )),
            Say("", "Bu Sri datang membawa piring terakhir. Untuk siang ini, kalian berempat."),
        ), effects = listOf(flag("bab2_selesai"))),
    )

    val calendar = listOf(
        CalEvent(15, "16.00", "Jemput Ayah dan Nadia di Stasiun Senja", Cond(all = LIFE), open = "map:stasiun"),
        CalEvent(16, "10.00", "Antar Nadia latihan badminton", Cond(all = LIFE + setOf("antar_nadia")), open = "map:lapangan"),
        CalEvent(21, "12.00", "Makan bersama keluarga di Warung Bu Sri", Cond(all = LIFE), open = "map:warung"),
    )

    val mails = listOf(
        Mail("m_esai_laras", "Bu Laras", "laras@unsenja.sj", "Tugas esai: orang yang paling berubah",
            "Selamat pagi.\n\nTugas esai minggu ini: \"Orang yang paling berubah dalam hidupku\". Satu halaman, jujur, dengan contoh nyata. Pilih satu orang, lalu balas surel ini dengan pilihanmu agar saya bisa mencatatnya.\n\nSalam,\nLaras",
            Cond(dayFrom = 20, all = LIFE),
            listOf(
                MailAction("Tentang Ayah", "Bu, saya memilih menulis tentang ayah saya, nelayan di Desa Tanjung Lentera.", listOf(flag("esai_ayah"), friend("ayah", 1))),
                MailAction("Tentang Aira", "Bu, saya memilih menulis tentang sahabat kecil saya yang baru pindah kota.", listOf(flag("esai_aira"), love(1))),
                MailAction("Tentang Nadia", "Bu, saya memilih menulis tentang adik saya, yang ternyata sudah besar.", listOf(flag("esai_nadia"), friend("nadia", 1))),
            ).map { it.copy(dayTo = 26) }),
    )
}
