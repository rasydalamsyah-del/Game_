package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Do
import com.rudi.game.story.Line.Say

/**
 * All story content: five days in a small town until the full moon.
 * Aira, a childhood friend, will move away on the night of the full moon
 * (day 5). What the player says and does during the week decides the ending.
 */
object Content {

    // ------------------------------------------------------------------ people

    val contacts = listOf(
        Contact("aira", "Aira", 0xFFEC628C.toInt(), "online", "0812-3305-1717"),
        Contact("bima", "Bima", 0xFF5A96E6.toInt(), "sibuk main futsal", "0813-4420-9001"),
        Contact("harun", "Pak Harun", 0xFFC88C46.toInt(), "Kepala bagian", "0811-2000-4567"),
        Contact("ibu", "Ibu", 0xFF46B482.toInt(), "Rumah", "0812-7788-2020"),
        Contact("dita", "Dita", 0xFFA06EDC.toInt(), "rekan kerja", "0857-1212-3434"),
    )

    fun contact(id: String): Contact? = contacts.firstOrNull { it.id == id }

    // ------------------------------------------------------------------- chats

    private fun d(day: Int, vararg slots: Slot) = Cond(dayFrom = day, dayTo = day, slots = slots.toSet())

    val beats = listOf(
        // Day 1 (the game starts here, early evening).
        Beat("aira_1", "aira", Cond.ALWAYS, listOf(
            Msg(false, "Langitnya cantik banget sore ini", "18.05"),
            Msg(false, "Aku sudah di bukit, tempat biasa", "18.06"),
            Msg(true, "Wah, aku masih di jalan", "18.09"),
            Msg(false, "Lihat deh", "18.11", photo = 0),
            Msg(false, "Kamu sudah sampai?", "18.12"),
        ), listOf(
            Reply("Sebentar lagi! Tunggu aku ya.", listOf(love(1)), listOf(
                Msg(false, "Oke! Aku tunggu di bangku dekat pohon."),
                Msg(false, "Jangan lama-lama, bulannya keburu naik."))),
            Reply("Maaf, sepertinya aku telat...", listOf(flag("telat_d1")), listOf(
                Msg(false, "Yah... ya sudah, aku tunggu."),
                Msg(false, "Tapi kamu traktir es krim, ya."))),
        )),
        Beat("bima_1", "bima", Cond.ALWAYS, listOf(
            Msg(false, "Bro, minggu ini kita kurang satu pemain", "17.38"),
            Msg(false, "Besok sore futsal di taman, ikut kan?", "17.40"),
        ), listOf(
            Reply("Ikut! Jam berapa?", listOf(flag("futsal_ya"), friend("bima", 1)), listOf(Msg(false, "Jam 4 sore. Jangan telat, kiper kita cuma kamu harapannya"))),
            Reply("Kayaknya aku nggak bisa", listOf(flag("futsal_tidak")), listOf(Msg(false, "Yah... ya udah, nanti aku cari pengganti."))),
        )),
        Beat("harun_1", "harun", Cond.ALWAYS, listOf(
            Msg(false, "Selamat sore. Laporan mingguan sudah sampai mana?", "14.50"),
            Msg(true, "Sore, Pak. Masih saya kerjakan.", "14.58"),
            Msg(false, "Baik. Saya tunggu paling lambat hari ke-4. Bisa dikerjakan lewat aplikasi Kerja.", "15.03"),
        ), effects = listOf(Effect.Note("Deadline: laporan mingguan", "Dari Pak Harun: laporan mingguan paling lambat hari ke-4 pukul 23.59.\nDikerjakan lewat aplikasi Kerja (tugas Laporan mingguan, pagi atau siang, hari 2 sampai 4)."))),
        Beat("ibu_1", "ibu", Cond.ALWAYS, listOf(
            Msg(false, "Nak, sudah makan?", "12.15"),
            Msg(false, "Jangan lupa makan malam ya.", "12.20"),
        ), listOf(
            Reply("Iya Bu, nanti aku makan.", listOf(friend("ibu", 1)), listOf(Msg(false, "Bagus. Hati-hati di jalan ya."))),
            Reply("Lagi sibuk, Bu. Nanti saja.", emptyList(), listOf(Msg(false, "Sesibuk apa pun, makan tetap nomor satu."))),
        )),
        // Waits until Pak Harun shares Dita's number (see Unlocks).
        Beat("dita_1", "dita", Cond.ALWAYS, listOf(
            Msg(false, "Halo! Ini Dita. Pak Harun bilang kita satu tim mulai minggu ini"),
            Msg(true, "Halo Dita, salam kenal!"),
            Msg(false, "Salam kenal juga. Pak Harun malah bercanda terus waktu ngenalin kamu, jarang banget"),
            Msg(false, "Kalau ada waktu mampir ke Kafe Lentera ya, aku sering di sana."),
        )),

        // After the evening on the hill.
        Beat("aira_1b", "aira", Cond(all = setOf("bukit_1")), listOf(
            Msg(false, "Makasih ya sudah datang tadi"),
            Msg(false, "Maaf aku tiba-tiba cerita soal pindah"),
        ), listOf(
            Reply("Aku senang kamu cerita.", listOf(love(1)), listOf(Msg(false, "Hehe. Selamat tidur ya"))),
            Reply("Aku masih kaget, jujur.", emptyList(), listOf(Msg(false, "Aku juga. Pelan-pelan ya."))),
        )),
        Beat("aira_1x", "aira", Cond(dayFrom = 2, none = setOf("bukit_1")), listOf(
            Msg(false, "Kemarin kamu nggak jadi datang ya"),
            Msg(false, "Nggak apa-apa. Cuma... ada yang mau aku omongin sebenarnya."),
        ), effects = listOf(love(-1), unlock("app:route"))),

        // Day 2.
        Beat("aira_2", "aira", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.SIANG, Slot.SORE, Slot.MALAM)), listOf(
            Msg(false, "Kamu lihat berita? Festival Lentera jadi diadakan pas bulan purnama"),
            Msg(false, "Itu malam terakhir aku di sini"),
        ), listOf(
            Reply("Kita datang bareng ya.", listOf(love(1), flag("janji_festival")), listOf(Msg(false, "Janji ya? Aku pegang lho"))),
            Reply("Nanti kita lihat dulu ya.", emptyList(), listOf(Msg(false, "Oh... oke."))),
        ), effects = listOf(unlock("app:news"))),
        Beat("bima_2", "bima", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.PAGI, Slot.SIANG), all = setOf("futsal_ya")), listOf(
            Msg(false, "Nanti sore jadi ya, lapangan taman"),
            Msg(false, "Bawa air minum sendiri, kas tim lagi kosong"),
        )),
        Beat("bima_2b", "bima", Cond(all = setOf("futsal_main")), listOf(
            Msg(false, "Gila, penyelamatan kamu tadi keren banget"),
            Msg(false, "Kayaknya kamu lagi banyak pikiran ya? Cerita aja kalau mau"),
        ), listOf(
            Reply("Aira mau pindah kota.", listOf(friend("bima", 1), flag("cerita_bima")), listOf(
                Msg(false, "Serius?? Terus kamu diam aja?"),
                Msg(false, "Bro, kalau penting, bilang. Jangan sampai nyesel."))),
            Reply("Nggak kok, aman.", emptyList(), listOf(Msg(false, "Oke deh. Tapi aku ada kalau butuh"))),
        )),

        // Day 2, Dita's work route. If you promised Bima futsal, it's a real choice: both are at 16.00.
        Beat("dita_2f", "dita", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.PAGI, Slot.SIANG), all = setOf("futsal_ya")), listOf(
            Msg(false, "Pak Harun minta kita bikin presentasi bareng buat rapat besok"),
            Msg(false, "Bisa bantu susun datanya jam 4 sore nanti? Eh, kamu ada futsal ya..."),
        ), listOf(
            Reply("Aku bantu kamu. Futsalnya aku izin.", listOf(flag("bantu_dita"), flag("batal_futsal"), friend("dita", 1), unlock("job:presentasi")), listOf(Msg(false, "Serius? Makasih banyak! Nanti aku traktir"))),
            Reply("Maaf, aku sudah janji sama Bima.", listOf(flag("pilih_futsal")), listOf(Msg(false, "Oke, nggak apa-apa. Aku kerjakan sendiri. Semangat mainnya!"))),
        )),
        Beat("bima_2x", "bima", Cond(dayFrom = 2, all = setOf("batal_futsal")), listOf(
            Msg(false, "Yah, kamu batal? Kiper cadangan kita masih SD, bro"),
            Msg(false, "Ya udah, kerja yang bener"),
        ), effects = listOf(friend("bima", -1))),
        Beat("dita_2", "dita", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.PAGI, Slot.SIANG), none = setOf("futsal_ya")), listOf(
            Msg(false, "Pak Harun minta kita bikin presentasi bareng buat rapat besok"),
            Msg(false, "Bantu aku susun datanya sore ini? Ada di aplikasi Kerja"),
        ), listOf(
            Reply("Siap, aku bantu.", listOf(flag("bantu_dita"), friend("dita", 1), unlock("job:presentasi")), listOf(Msg(false, "Makasih banyak! Kamu penyelamatku"))),
            Reply("Maaf, sore ini aku ada janji.", emptyList(), listOf(Msg(false, "Oke, aku kerjakan sendiri deh"))),
        )),

        // Day 3 (rain).
        Beat("aira_3", "aira", Cond(dayFrom = 3, dayTo = 3, slots = setOf(Slot.PAGI, Slot.SIANG)), listOf(
            Msg(false, "Hujan terus ya hari ini"),
            Msg(false, "Aku lagi beres-beres kardus. Ternyata barangku banyak juga"),
        ), listOf(
            Reply("Mau aku bantu beres-beres?", listOf(love(1), flag("bantu_aira")), listOf(Msg(false, "Beneran? Siang ini ya, ke rumahku. Makasih!"))),
            Reply("Semangat beres-beresnya!", emptyList(), listOf(Msg(false, "Makasih"))),
        )),
        Beat("aira_3b", "aira", Cond(dayFrom = 3, all = setOf("telat_d1"), none = setOf("traktir")), listOf(
            Msg(false, "Btw, es krimku mana? Hehe"),
            Msg(false, "Kirim lewat Pay juga boleh, Rp 15.000 aja"),
        )),
        Beat("dita_3", "dita", Cond(dayFrom = 3, dayTo = 3), listOf(
            Msg(false, "Siang ini aku di Kafe Lentera. Mampir ya, ada info penting soal Aira"),
        )),

        // Day 3 evening, Bima's friendship route.
        Beat("bima_3", "bima", Cond(dayFrom = 3, dayTo = 3, slots = setOf(Slot.SORE, Slot.MALAM), minVar = "bima" to 1), listOf(
            Msg(false, "Bro, aku ditolak lagi di seleksi tim kota"),
            Msg(false, "Kayaknya aku nggak bakat-bakat amat"),
        ), listOf(
            Reply("Penyelamatan kemarin buktinya kamu bisa.", listOf(friend("bima", 1)), listOf(
                Msg(false, "Hah, itu kan penyelamatan kamu"),
                Msg(false, "Tapi makasih. Besok sore aku latihan di taman, mampir ya"))),
            Reply("Coba lagi tahun depan.", emptyList(), listOf(Msg(false, "Iya... mungkin."))),
        )),

        // Day 4.
        Beat("aira_4", "aira", Cond(dayFrom = 4, dayTo = 4, slots = setOf(Slot.PAGI, Slot.SIANG)), listOf(
            Msg(false, "Sore nanti aku ke stasiun beli tiket"),
            Msg(false, "Temani aku, mau?"),
        ), listOf(
            Reply("Aku temani. Jam 4 ya?", listOf(flag("temani")), listOf(Msg(false, "Oke! Ketemu di stasiun jam 4"))),
            Reply("Maaf, aku harus kerja.", emptyList(), listOf(Msg(false, "Iya, nggak apa-apa. Semangat kerjanya"))),
        )),
        Beat("harun_4", "harun", Cond(dayFrom = 4, dayTo = 4, none = setOf("laporan")), listOf(
            Msg(false, "Hari ini batas laporan mingguan. Saya tunggu sebelum malam."),
        ), effects = listOf(Effect.Note("Deadline HARI INI: laporan mingguan", "Pak Harun menunggu laporan sebelum malam ini (hari ke-4).\nKerja > Laporan mingguan, bisa pagi atau siang."))),
        Beat("harun_4ok", "harun", Cond(dayFrom = 2, all = setOf("laporan")), listOf(
            Msg(false, "Laporan sudah saya terima. Rapi, terima kasih."),
        ), effects = listOf(friend("harun", 1))),
        Beat("dita_4ok", "dita", Cond(dayFrom = 3, all = setOf("presentasi")), listOf(
            Msg(false, "Presentasi kita dipuji Pak Harun di rapat!"),
            Msg(false, "Katanya dia mau rekomendasikan salah satu dari kita ke kantor cabang"),
        )),
        Beat("dita_4", "dita", Cond(dayFrom = 4, dayTo = 4, all = setOf("lamaran")), listOf(
            Msg(false, "Katanya kamu melamar ke Kota Pelabuhan? Keren!"),
            Msg(false, "Aku doakan lolos. Aira pasti senang dengar ini"),
        )),

        // Day 2 evening, a small question from Dita whose answer comes back later.
        Beat("dita_2q", "dita", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.SORE, Slot.MALAM)), listOf(
            Msg(false, "Pertanyaan random sebelum tidur"),
            Msg(false, "Kalau libur, kamu lebih suka laut atau hutan?"),
        ), listOf(
            Reply("Laut. Suara ombaknya bikin tenang.", listOf(flag("suka_laut"), friend("dita", 1)), listOf(
                Msg(false, "Sama! Kota Pelabuhan itu persis di pinggir laut lho"),
                Msg(false, "Aira beruntung. Eh, siapa tahu kamu juga, hehe"))),
            Reply("Hutan. Sejuk dan sepi.", listOf(flag("suka_hutan"), friend("dita", 1)), listOf(
                Msg(false, "Wah, tipe pendaki ya"),
                Msg(false, "Di atas Kota Pelabuhan ada hutan pinus. Katanya kantor cabang sering bikin acara ke sana"))),
        )),

        // Callbacks: earlier choices come back in later chats.
        Beat("dita_4l", "dita", Cond(dayFrom = 4, dayTo = 4, slots = setOf(Slot.SIANG, Slot.SORE, Slot.MALAM), all = setOf("suka_laut")), listOf(
            Msg(false, "Tadi lewat toko oleh-oleh, ada gantungan kerang. Langsung ingat jawabanmu soal laut"),
        )),
        Beat("dita_4h", "dita", Cond(dayFrom = 4, dayTo = 4, slots = setOf(Slot.SIANG, Slot.SORE, Slot.MALAM), all = setOf("suka_hutan")), listOf(
            Msg(false, "Aku cek, hutan pinus di atas Kota Pelabuhan itu bisa didaki sejam dari kota. Kapan-kapan ke sana!"),
        )),
        Beat("aira_3t", "aira", Cond(dayFrom = 3, dayTo = 3, slots = setOf(Slot.SORE, Slot.MALAM), all = setOf("tekad")), listOf(
            Msg(false, "Kamu masih serius soal cari cara supaya kita tetap dekat?"),
        ), listOf(
            Reply("Serius. Aku sudah mulai cari kerja di sana.", listOf(love(1)), listOf(Msg(false, "...Oke. Aku jadi berani berharap sedikit."))),
            Reply("Aku masih bingung caranya.", emptyList(), listOf(Msg(false, "Nggak apa-apa. Pelan-pelan ya."))),
        )),
        Beat("aira_4g", "aira", Cond(dayFrom = 4, dayTo = 4, all = setOf("gantungan_bulan")), listOf(
            Msg(false, "Gantungan bulannya sudah aku pasang di tas"),
            Msg(false, "Tiap lihat itu aku ingat lempar gelangmu yang meleset empat kali, hehe"),
        )),
        Beat("bima_5", "bima", Cond(dayFrom = 5, dayTo = 5, all = setOf("dukungan_bima")), listOf(
            Msg(false, "Sepupuku sudah beresin kamar di Kota Pelabuhan"),
            Msg(false, "Tinggal kamu yang ngomong ke Aira malam ini. Jangan cemen"),
        )),
        Beat("dita_5", "dita", Cond(dayFrom = 5, dayTo = 5, all = setOf("rekomendasi")), listOf(
            Msg(false, "Pak Harun sudah kirim rekomendasimu ke kantor cabang!"),
            Msg(false, "Sana bilang ke Aira. Malam ini kan festivalnya"),
        )),

        // Day 5.
        Beat("aira_5", "aira", Cond(dayFrom = 5, dayTo = 5), listOf(
            Msg(false, "Hari ini purnama"),
            Msg(false, "Festival mulai jam 7 malam di bukit. Aku tunggu ya"),
        )),
        Beat("ibu_5", "ibu", Cond(dayFrom = 5, dayTo = 5), listOf(
            Msg(false, "Nak, Ibu dengar dari tetangga, Aira mau pindah ya?"),
            Msg(false, "Kalau ada yang mau disampaikan, sampaikan. Ibu dukung kamu."),
        )),
    ) + Unlocks.beats

    // ------------------------------------------------------------------ places

    /**
     * The town. [Place.x]/[Place.y] are positions on the Peta map (0..1); the
     * river runs down the middle, homes and the school are west of it, the
     * town centre east of it, the hills in the north-east and the beach along
     * the south. Hours are minutes of the day; null means always open.
     */
    val places = listOf(
        Place("rumah", "Rumah", "Kamar kecilmu dengan jendela menghadap barat.", 0.17f, 0.57f, 0, Slot.values().toSet(), kind = "rumah"),
        Place("kantor", "Kantor", "Kantor tempatmu bekerja di bagian administrasi.", 0.58f, 0.50f, 30, setOf(Slot.PAGI, Slot.SIANG, Slot.SORE), kind = "kerja"),
        Place("kafe", "Kafe Lentera", "Kafe hangat dengan lampu gantung kuning.", 0.58f, 0.30f, 20, setOf(Slot.PAGI, Slot.SIANG, Slot.SORE, Slot.MALAM), kind = "belanja"),
        Place("taman", "Taman Kota", "Lapangan futsal dan pohon-pohon tua.", 0.20f, 0.20f, 20, setOf(Slot.PAGI, Slot.SIANG, Slot.SORE, Slot.MALAM), kind = "alam"),
        Place("bukit", "Bukit Senja", "Tempat terbaik melihat matahari terbenam dan bulan.", 0.80f, 0.10f, 40, setOf(Slot.SORE, Slot.MALAM),
            closedWhen = setOf("hujan"), closedText = "Jalan ke bukit licin karena hujan.", kind = "alam"),
        Place("stasiun", "Stasiun", "Stasiun kecil di ujung kota.", 0.82f, 0.70f, 30, Slot.values().toSet(), kind = "umum"),
        Place("pasar", "Pasar Malam", "Lapak-lapak berlampu di lapangan dekat stasiun. Hanya buka malam.", 0.56f, 0.70f, 25, setOf(Slot.MALAM), kind = "belanja"),
        Place("warung", "Warung Bu Sri", "Warung makan di depan gang. Nasi rames, teh manis, dan kabar terbaru tetangga.", 0.30f, 0.50f, 10, Slot.values().toSet(),
            hours = 6 * 60 until 22 * 60, kind = "belanja"),
        Place("minimarket", "Minimarket Sinar", "Minimarket kecil di ujung jalan. Lampunya tak pernah padam.", 0.32f, 0.63f, 10, Slot.values().toSet(), kind = "belanja"),
        Place("toko_bunga", "Toko Bunga Melati", "Toko bunga mungil yang wangi. Bu Melati hafal arti setiap bunga.", 0.10f, 0.45f, 15, Slot.values().toSet(),
            hours = 8 * 60 until 18 * 60, kind = "belanja"),
        Place("masjid", "Masjid Al-Hikmah", "Masjid berkubah hijau. Azannya terdengar sampai kamarmu.", 0.10f, 0.70f, 12, Slot.values().toSet(),
            hours = 4 * 60 until 22 * 60, kind = "ibadah"),
        Place("sekolah", "SD Tunas Senja", "Sekolah dasar tempat kamu dan Aira dulu belajar. Ayunan tuanya masih ada.", 0.30f, 0.37f, 15, Slot.values().toSet(),
            hours = 7 * 60 until 15 * 60, kind = "umum", locked = true),
        Place("lapangan", "Lapangan Kota", "Lapangan bola tempat warga berolahraga sore dan upacara.", 0.12f, 0.31f, 15, Slot.values().toSet(),
            hours = 6 * 60 until 22 * 60, kind = "hiburan"),
        Place("gereja", "Gereja Kasih", "Gereja tua berlonceng di pusat kota.", 0.84f, 0.28f, 25, Slot.values().toSet(),
            hours = 6 * 60 until 20 * 60, kind = "ibadah"),
        Place("bioskop", "Bioskop Lentera", "Bioskop tua dengan papan nama berlampu. Film baru setiap Jumat.", 0.72f, 0.40f, 30, Slot.values().toSet(),
            hours = 12 * 60 until 23 * 60, kind = "hiburan", locked = true),
        Place("gym", "Gym Raga", "Tempat angkat beban dan lari di treadmill. Musiknya keras.", 0.86f, 0.49f, 25, Slot.values().toSet(),
            hours = 6 * 60 until 21 * 60, kind = "kesehatan", locked = true),
        Place("rumah_sakit", "Rumah Sakit Harapan", "Rumah sakit kota. IGD-nya buka 24 jam.", 0.72f, 0.59f, 30, Slot.values().toSet(), kind = "kesehatan"),
        Place("mall", "Mal Pelabuhan Senja", "Mal berdinding kaca dekat pelabuhan: toko baju, buku, dan pujasera.", 0.68f, 0.80f, 45, Slot.values().toSet(),
            hours = 10 * 60 until 22 * 60, kind = "belanja", locked = true),
        Place("pantai", "Pantai Senja", "Pasir hangat dan ombak tenang di ujung selatan kota. Jauh, tapi indah.", 0.88f, 0.89f, 55, Slot.values().toSet(),
            hours = 5 * 60 until 21 * 60, kind = "alam", locked = true),
    )

    fun place(id: String) = places.first { it.id == id }

    /** Scenes that play when the player arrives somewhere. The first one whose condition holds plays once. */
    val scenes = listOf(
        Scene("bukit_1", "Bukit Senja", Cond(dayFrom = 1, dayTo = 1, at = "bukit"), listOf(
            Say("", "Angin sore membawa bau rumput basah. Aira duduk di bangku dekat pohon, menatap kota di bawah."),
            Say("Aira", "Akhirnya datang juga. Lihat, lampu-lampu kota mulai menyala."),
            Say("Aira", "Aku mau bilang sesuatu... Akhir minggu ini, pas bulan purnama, aku pindah ke Kota Pelabuhan.", Mood.SEDIH),
            Choose(listOf(
                Option("\"Kenapa baru bilang sekarang?\"", listOf(love(-1)), listOf(
                    Say("Aira", "Aku takut kamu marah. Maaf ya."))),
                Option("\"Aku pasti kangen.\"", listOf(love(1)), listOf(
                    Say("Aira", "Aku juga. Makanya aku mau minggu ini jadi minggu yang bagus."))),
                Option("Diam dan menggenggam tangannya", listOf(love(2)), listOf(
                    Say("", "Aira terdiam sebentar, lalu tersenyum kecil."))),
            )),
            Say("Aira", "Janji ya, sebelum aku pergi kita lihat bulan purnama dari sini."),
            Say("Aira", "Terus... menurutmu minggu ini kita harus gimana?"),
            Choose(listOf(
                // Branch A: look for a way to stay close. Opens the early job lead and a plan in Memo.
                Option("\"Aku akan cari cara supaya kita tetap dekat.\"", listOf(flag("tekad"),
                    Effect.Note("Rencana Kota Pelabuhan", "Aira pindah saat purnama (hari ke-5).\n- Cari lowongan di Kota Pelabuhan\n- Tanya Dita, dia tahu banyak info kantor\n- Jangan lupa festival di bukit")), listOf(
                    Say("Aira", "Kamu serius? ...Aku nggak mau berharap terlalu tinggi, tapi makasih."),
                    Say("", "Malam itu kamu mulai menulis rencana di Memo."))),
                // Branch B: make the most of the week. Opens the night market with Aira tomorrow.
                Option("\"Ayo kita nikmati minggu terakhir ini.\"", listOf(flag("nikmati"), love(1)), listOf(
                    Say("Aira", "Setuju! Besok malam ada pasar malam dekat stasiun. Temani aku ya?"),
                    Say("", "Aira tersenyum lebar untuk pertama kalinya malam itu."))),
            )),
        ), listOf(flag("bukit_1"), Effect.Cg(1), unlock("app:route"))),

        // Day 2 night, only on the "nikmati" branch.
        Scene("pasar_2", "Pasar Malam", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.MALAM), all = setOf("nikmati"), at = "pasar"), listOf(
            Say("", "Lampu warna-warni bergantungan di atas lapak. Bau jagung bakar dan gulali memenuhi udara."),
            Say("Aira", "Lihat, ada lempar gelang! Hadiahnya gantungan kunci bulan."),
            Choose(listOf(
                Option("Mencoba sampai dapat (Rp 20.000)", listOf(Effect.Money(-20_000, "Pasar malam: lempar gelang"), flag("gantungan_bulan"), love(1)), listOf(
                    Say("", "Gelang kelima masuk tepat di leher botol. Penjaga lapak memberikan gantungan kunci bulan sabit."),
                    Say("Aira", "Buat aku? Aku pasang di tas, biar ikut ke Kota Pelabuhan."))),
                Option("Membelikan dua gulali (Rp 10.000)", listOf(Effect.Money(-10_000, "Pasar malam: gulali"), love(1)), listOf(
                    Say("Aira", "Manis banget. Kayak waktu kita kecil dulu, ya."))),
            )),
        ), listOf(flag("pasar_2"), Effect.Cg(12), Effect.Time(60))),

        Scene("taman_futsal", "Taman Kota", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.SORE), all = setOf("futsal_ya"), none = setOf("batal_futsal"), at = "taman"), listOf(
            Say("", "Lapangan futsal ramai. Bima melambai dari tengah lapangan."),
            Say("Bima", "Pas banget! Kamu jaga gawang ya."),
            Choose(listOf(
                Option("Lompat menyelamatkan bola", listOf(friend("bima", 1)), listOf(Say("", "Tanganmu menepis bola tepat di sudut gawang. Tim bersorak."))),
                Option("Main aman saja", emptyList(), listOf(Say("", "Kalian kalah tipis, tapi semua tertawa."))),
            )),
            Say("Bima", "Mantap. Minggu depan main lagi ya."),
        ), listOf(flag("futsal_main"), Effect.Cg(4), Effect.Time(90))),

        Scene("kafe_dita", "Kafe Lentera", Cond(dayFrom = 3, dayTo = 3, slots = setOf(Slot.SIANG, Slot.SORE), none = setOf("surat_lama"), at = "kafe"), listOf(
            Say("", "Hujan mengetuk kaca jendela. Dita melambaikan tangan dari meja pojok."),
            Say("Dita", "Kamu tahu kan Aira mau pindah? Dia diterima kerja di perpustakaan Kota Pelabuhan."),
            Say("Dita", "Kantor pelabuhan di sana juga lagi buka lowongan. Cek surelmu, aku sudah teruskan infonya."),
            Choose(listOf(
                Option("\"Aku akan coba melamar.\"", listOf(flag("niat_lamar"), friend("dita", 1)), listOf(Say("Dita", "Nah gitu! Jangan cuma dipendam."))),
                Option("\"Aku nggak tahu harus gimana.\"", emptyList(), listOf(Say("Dita", "Pikirkan baik-baik. Yang penting jangan menyesal."))),
            )),
        ), listOf(flag("kafe_dita"), Effect.Cg(3))),

        Scene("rumah_bantu", "Rumah Aira", Cond(dayFrom = 3, dayTo = 3, slots = setOf(Slot.SIANG, Slot.SORE), all = setOf("bantu_aira"), none = setOf("kafe_dita"), at = "rumah"), listOf(
            Say("", "Kamu membantu Aira menempelkan label di kardus-kardus. Di salah satu kardus ada surat lama."),
            Say("Aira", "Ini surat yang kamu tulis waktu kita SD. Aku simpan terus."),
            Choose(listOf(
                Option("\"Masih kamu simpan?\"", listOf(love(1)), listOf(Say("Aira", "Tentu. Ini salah satu hal paling berharga yang aku punya."))),
                Option("Tertawa malu", emptyList(), listOf(Say("Aira", "Tulisanmu jelek banget waktu itu, hehe."))),
            )),
            Say("Aira", "Ini alamat rumah baruku di Kota Pelabuhan. Simpan ya, siapa tahu."),
        ), listOf(flag("surat_lama"), flag("alamat_aira"), Effect.Cg(5), Effect.Time(120),
            Effect.Note("Alamat baru Aira", "Jl. Dermaga Lama 12, Kota Pelabuhan.\nPerpustakaan tempat Aira bekerja ada di ujung jalan yang sama."))),
    )

    // Added after the main list so ids stay stable.
    val moreScenes = listOf(
        Scene("bima_4", "Taman Kota", Cond(dayFrom = 4, dayTo = 4, slots = setOf(Slot.SORE, Slot.MALAM), none = setOf("stasiun_4"), at = "taman", minVar = "bima" to 2), listOf(
            Say("", "Lampu taman baru menyala. Bima menendang bola ke dinding, sendirian."),
            Say("Bima", "Eh, datang juga. Aku kepikiran omonganmu soal Aira."),
            Say("Bima", "Kalau kamu memang mau menyusul, bilang. Aku punya sepupu di Kota Pelabuhan, kamu bisa numpang dulu."),
            Choose(listOf(
                Option("\"Serius? Makasih, Bim.\"", listOf(friend("bima", 1), flag("dukungan_bima")), listOf(
                    Say("Bima", "Santai. Teman itu buat saat-saat begini."))),
                Option("\"Aku belum yakin.\"", emptyList(), listOf(Say("Bima", "Pikirin aja. Tawaranku nggak kedaluwarsa."))),
            )),
        ), listOf(flag("bima_4"), Effect.Cg(2), Effect.Time(45))),
        Scene("stasiun_4", "Stasiun", Cond(dayFrom = 4, dayTo = 4, slots = setOf(Slot.SORE), all = setOf("temani"), none = setOf("bima_4"), at = "stasiun"), listOf(
            Say("", "Peron sore itu sepi. Aira memegang tiket kereta ke Kota Pelabuhan, membolak-baliknya pelan."),
            Say("Aira", "Rasanya baru kemarin kita naik kereta ini waktu karyawisata SD."),
            Choose(listOf(
                Option("\"Nanti aku antar kamu ke sini.\"", listOf(love(1)), listOf(Say("Aira", "Janji? Jangan telat kayak biasanya."))),
                Option("\"Kota Pelabuhan nggak jauh kok.\"", listOf(love(1), flag("bilang_dekat")), listOf(Say("Aira", "Dua jam naik kereta. Iya juga ya... nggak sejauh itu."))),
                Option("Diam saja", emptyList(), listOf(Say("", "Kereta lewat. Angin sore menerbangkan ujung rambut Aira."))),
            )),
            Say("Aira", "Keretaku berangkat jam 7 pagi, sehari setelah festival. Ini tiket peron buatmu, kalau mau mengantar."),
        ), listOf(flag("stasiun_4"), flag("tiket_peron"), Effect.Cg(13), Effect.Time(60))),
    )

    // ------------------------------------------------------------------- calls

    val calls = listOf(
        Call("ibu_call_3", "ibu", true, Cond(dayFrom = 3, dayTo = 3), listOf(
            Say("Ibu", "Halo, Nak? Di sana hujan juga?"),
            Say("Ibu", "Ibu cuma mau dengar suaramu. Akhir pekan pulang?"),
            Choose(listOf(
                Option("\"Iya Bu, aku pulang.\"", listOf(friend("ibu", 1)), listOf(Say("Ibu", "Ibu masak opor ya."))),
                Option("\"Belum tahu, Bu.\"", emptyList(), listOf(Say("Ibu", "Ya sudah. Jaga kesehatan."))),
            )),
        )),
        Call("aira_call_4", "aira", true, Cond(dayFrom = 4, dayTo = 4, slots = setOf(Slot.MALAM)), listOf(
            Say("Aira", "Halo... belum tidur?"),
            Say("Aira", "Aku nggak bisa tidur. Kepikiran besok."),
            Say("Aira", "Kalau aku sudah di sana, kamu bakal tetap chat aku kan?"),
            Choose(listOf(
                Option("\"Setiap hari.\"", listOf(love(1)), listOf(Say("Aira", "Aku tagih ya. Setiap hari."))),
                Option("\"Mungkin aku bakal menyusul.\"", listOf(love(1), flag("bilang_susul")), listOf(Say("Aira", "Eh? Serius? ...Jangan bercanda soal itu."))),
                Option("\"Kita lihat nanti.\"", listOf(love(-1)), listOf(Say("Aira", "Oh. Iya, kita lihat nanti."))),
            )),
            Say("Aira", "Sampai besok di bukit ya."),
        )),
    )

    /** What a contact says when the player calls them and no story call is waiting. */
    fun idleCall(contact: String): List<Line> = when (contact) {
        "aira" -> listOf(Say("Aira", "Halo? Aku lagi di jalan, nanti aku chat ya!"))
        "bima" -> listOf(Say("Bima", "Bro! Lagi nonton bola nih. Nanti aku telepon balik."))
        "harun" -> listOf(Say("Pak Harun", "Ya, halo. Kalau soal pekerjaan, kirim lewat surel saja ya."))
        "ibu" -> listOf(Say("Ibu", "Halo, Nak. Sudah makan? Ibu lagi di pasar, nanti Ibu telepon lagi."))
        "dita" -> listOf(Say("Dita", "Halo! Aku lagi rapat, chat aja ya."))
        else -> listOf(Say("", "Nomor yang Anda tuju tidak menjawab."))
    }

    // -------------------------------------------------------------------- mail

    val mails = listOf(
        Mail("m_selamat", "Tim Langit Senja", "halo@langitsenja.sj", "Selamat datang di HP-mu",
            "Semua aplikasi di HP ini bisa dipakai. Waktu di dalam game berjalan saat kamu bekerja, bepergian, atau tidur.\n\n" +
                "Kerja memberi uang di Pay. Peta membawamu ke tempat-tempat di kota. Kalender mencatat janji penting. Tidur lewat Kalender untuk lanjut ke hari berikutnya.",
            Cond.ALWAYS),
        Mail("m_harun_format", "Pak Harun", "harun@kantor-senja.sj", "Format laporan mingguan",
            "Selamat pagi.\n\nTolong laporan mingguan memakai format baru. Datanya ada di aplikasi Kerja, tugas \"Laporan mingguan\". Batas waktunya hari ke-4.\n\nTerima kasih,\nHarun",
            Cond(dayFrom = 2), listOf(MailAction("Balas: Siap, Pak", "Siap, Pak. Akan saya kerjakan.", listOf(friend("harun", 1))))),
        Mail("m_lowongan_awal", "Dita", "dita@kantor-senja.sj", "Info yang kamu cari",
            "Kemarin kamu tanya soal kerja di Kota Pelabuhan, kan? Kebetulan aku dapat ini.\n\n---\nKantor Pelabuhan Kota Pelabuhan membuka lowongan staf administrasi. Lamaran dikirim lewat surel paling lambat malam bulan purnama.",
            Cond(dayFrom = 2, all = setOf("tekad")),
            listOf(MailAction("Kirim lamaran", "Dengan hormat, bersama surel ini saya mengirimkan lamaran untuk posisi staf administrasi.", listOf(flag("lamaran"))))),
        Mail("m_lowongan", "Dita", "dita@kantor-senja.sj", "Fwd: Lowongan Kantor Pelabuhan",
            "Ini infonya ya.\n\n---\nKantor Pelabuhan Kota Pelabuhan membuka lowongan staf administrasi. Lamaran dikirim lewat surel paling lambat malam bulan purnama.",
            Cond(dayFrom = 3, all = setOf("kafe_dita"), none = setOf("tekad")),
            listOf(MailAction("Kirim lamaran", "Dengan hormat, bersama surel ini saya mengirimkan lamaran untuk posisi staf administrasi.", listOf(flag("lamaran"))))),
        Mail("m_rekomendasi", "Pak Harun", "harun@kantor-senja.sj", "Rekomendasi ke kantor cabang",
            "Presentasi kemarin bagus. Kantor cabang Kota Pelabuhan butuh staf. Saya bisa merekomendasikan kamu jika berminat. Balas sebelum malam bulan purnama.",
            Cond(dayFrom = 4, all = setOf("presentasi", "laporan")),
            listOf(MailAction("Terima rekomendasi", "Terima kasih, Pak. Saya bersedia direkomendasikan ke kantor cabang.", listOf(flag("rekomendasi"), Effect.Cg(11))))),
        Mail("m_harun_marah", "Pak Harun", "harun@kantor-senja.sj", "Laporan mingguan belum masuk",
            "Laporan mingguan belum saya terima sampai batas waktu. Tolong lebih disiplin.",
            Cond(dayFrom = 5, none = setOf("laporan"))),
        Mail("m_toko", "Toko Buku Kenanga", "info@kenanga.sj", "Promo pembatas buku",
            "Pembatas buku kayu ukir tangan, cocok untuk hadiah. Harga Rp 35.000. Bisa dibeli lewat Jelajah di kenanga.sj.",
            Cond(dayFrom = 2)),
    )

    // -------------------------------------------------------------------- news

    val news = listOf(
        News("n_cerah", "Cuaca", "Senja paling cerah bulan ini", "Warga memadati Bukit Senja untuk menikmati matahari terbenam yang jingga keunguan.", Cond(dayTo = 2), 1),
        News("n_festival", "Kota", "Festival Lentera digelar malam bulan purnama", "Panitia memastikan Festival Lentera tahun ini digelar di Bukit Senja pada malam bulan purnama, hari ke-5, mulai pukul 19.00.", Cond(dayFrom = 2), 6),
        News("n_hujan", "Cuaca", "Hujan seharian, jalan ke bukit ditutup", "Jalur menuju Bukit Senja ditutup sementara karena licin. Diperkirakan dibuka kembali besok.", Cond(dayFrom = 3, dayTo = 3), 3),
        News("n_pelabuhan", "Ekonomi", "Kota Pelabuhan butuh banyak tenaga muda", "Pembangunan dermaga baru membuka puluhan lowongan, dari teknisi sampai staf administrasi.", Cond(dayFrom = 3), 8),
        News("n_purnama", "Kota", "Malam ini bulan purnama", "Langit diperkirakan cerah. Festival Lentera siap menerbangkan ratusan lentera kertas.", Cond(dayFrom = 5), 9),
    )

    // -------------------------------------------------------------------- jobs

    val jobs = listOf(
        Job("rekap", "Rekap data penjualan", "Kantor", "Urutkan angka penjualan dari terkecil ke terbesar.", 75_000, 180, JobGame.SORT, 1,
            Cond(dayFrom = 2, slots = setOf(Slot.PAGI))),
        Job("arsip", "Arsip dokumen", "Kantor", "Cocokkan pasangan dokumen yang sama.", 60_000, 150, JobGame.MATCH, 1,
            Cond(dayFrom = 2, slots = setOf(Slot.SIANG))),
        Job("laporan", "Laporan mingguan", "Kantor", "Susun angka laporan dengan teliti. Untuk Pak Harun.", 100_000, 180, JobGame.SORT, 2,
            Cond(dayFrom = 2, dayTo = 4, slots = setOf(Slot.PAGI, Slot.SIANG), none = setOf("laporan")), listOf(flag("laporan"))),
        Job("presentasi", "Presentasi bersama Dita", "Kantor", "Cocokkan data presentasi untuk rapat Pak Harun.", 80_000, 120, JobGame.MATCH, 2,
            Cond(dayFrom = 2, dayTo = 3, slots = setOf(Slot.SIANG, Slot.SORE), all = setOf("bantu_dita"), none = setOf("presentasi")),
            listOf(flag("presentasi"), friend("dita", 1))),
        Job("lembur", "Lembur input data", "Kantor", "Cocokkan kode barang. Bayaran lembur.", 90_000, 120, JobGame.MATCH, 2,
            Cond(dayFrom = 2, slots = setOf(Slot.SORE))),
    )

    // ----------------------------------------------------------------- weather

    val weather = listOf(
        Weather(1, "cerah", 27, "Cerah, senja jingga"),
        Weather(2, "berawan", 26, "Cerah berawan"),
        Weather(3, "hujan", 22, "Hujan seharian"),
        Weather(4, "berawan", 24, "Berawan, sisa hujan"),
        Weather(5, "cerah", 25, "Cerah, bulan purnama"),
    )

    fun weatherOn(day: Int) = weather.firstOrNull { it.day == day } ?: weather.last()

    // ------------------------------------------------------------------- music

    val tracks = listOf(
        Track("senja", "Langit Senja", "Tema utama", 7, 76),
        Track("pagi", "Pagi di Kota", "Ringan", 21, 96),
        Track("hujan", "Hari Hujan", "Tenang", 33, 64, unlock = "kafe_dita"),
        Track("lentera", "Lentera", "Hangat", 45, 84, unlock = "bukit_1"),
        Track("taman", "Sore di Taman", "Ceria", 63, 104, unlock = "futsal_main"),
        Track("kantor", "Jam Kantor", "Rapi", 71, 90, unlock = "laporan"),
        Track("peron", "Peron Sore", "Sendu", 57, 60, unlock = "stasiun_4"),
    )

    // --------------------------------------------------------------------- web

    val pages = listOf(
        WebPage("beranda.sj", "Beranda", "Selamat datang di Jelajah.\n\n[Berita Kota](berita.sj)\n[Toko Buku Kenanga](kenanga.sj)\n[Lowongan Kerja](lowongan.sj)\n[Forum Warga](forum.sj)"),
        WebPage("berita.sj", "Berita Kota", "Semua berita terbaru ada di aplikasi Berita.\n\n[Kembali ke beranda](beranda.sj)"),
        WebPage("kenanga.sj", "Toko Buku Kenanga", "Pembatas buku kayu ukir tangan. Rp 35.000.\n\n[[beli:pembatas:35000:Pembatas buku kayu]]\n\n[Kembali ke beranda](beranda.sj)", Cond(dayFrom = 2)),
        WebPage("lowongan.sj", "Lowongan Kerja", "Kantor Pelabuhan membuka lowongan staf administrasi. Lamaran lewat surel.\n\n[Kembali ke beranda](beranda.sj)", Cond(dayFrom = 3)),
        WebPage("forum.sj", "Forum Warga", "Warga1: Ada yang tahu festival lentera tahun ini jam berapa?\nWarga2: Katanya malam purnama, jam 7.\nWarga3: Bawa lentera sendiri juga boleh!\n\n[Kembali ke beranda](beranda.sj)"),
    )

    // ---------------------------------------------------------------- calendar

    val calendar = listOf(
        CalEvent(1, "19.00", "Ketemu Aira di Bukit Senja", open = "map:bukit"),
        CalEvent(2, "16.00", "Futsal di Taman Kota", Cond(all = setOf("futsal_ya")), open = "map:taman"),
        CalEvent(4, "16.00", "Temani Aira beli tiket di Stasiun", Cond(all = setOf("temani")), open = "map:stasiun"),
        CalEvent(2, "16.00", "Susun presentasi bersama Dita (Kerja)", Cond(all = setOf("bantu_dita")), open = "work"),
        CalEvent(4, "16.00", "Bima latihan di Taman Kota", Cond(minVar = "bima" to 2), open = "map:taman"),
        CalEvent(4, "23.59", "Batas laporan mingguan Pak Harun", open = "work", waitable = false),
        CalEvent(5, "19.00", "Festival Lentera di Bukit Senja (bulan purnama)", open = "map:bukit"),
    )

    // ----------------------------------------------------------------- endings

    val endings = listOf(
        Ending("susul", "Menyusul", "Kamu memutuskan menyusul ke Kota Pelabuhan. Di bawah bulan purnama, Aira menangis sambil tertawa.", 9, "Bagaimana kalau kamu ikut pindah ke Kota Pelabuhan?"),
        Ending("janji", "Janji di Bawah Bulan", "Kalian menerbangkan lentera bersama dan berjanji bertemu lagi di bulan purnama berikutnya.", 6, "Dekati Aira sepanjang minggu, walau kamu tetap tinggal."),
        Ending("pisah", "Perpisahan", "Kalian melihat lentera dalam diam. Esok paginya, Aira berangkat dari stasiun kecil.", 8, "Apa yang terjadi kalau kamu menjaga jarak?"),
        Ending("terlambat", "Terlambat", "Kamu tidak datang ke festival. Pagi itu hanya ada satu pesan dari Aira: \"Aku berangkat ya.\"", 7, "Bagaimana kalau kamu tidak datang ke festival?"),
    )

    /** How someone answers a photo of [ph], and what the first such photo does. */
    fun photoReply(who: String, ph: Photo, w: World): Pair<List<String>, List<Effect>> {
        val night = Slot.of(ph.minutes) == Slot.MALAM
        val festival = ph.location == "bukit" && night && ph.day == World.LAST_DAY
        return when (who) {
            "aira" -> when (ph.location) {
                "bukit" -> (if (festival) listOf("Lenteranya cantik banget", "Aku simpan foto ini ya") else listOf("Bukit kita!", "Aku bakal kangen bangku itu")) to listOf(love(1))
                "stasiun" -> listOf("Stasiun...", "Jangan bikin aku sedih dong, hehe") to emptyList()
                "taman" -> listOf("Taman kota! Dulu kita sering main ayunan di situ") to listOf(love(1))
                "kafe" -> listOf("Kafe Lentera! Kopi susunya juara") to emptyList()
                "pasar" -> listOf("Pasar malam! Seru banget kemarin") to listOf(love(1))
                "kantor" -> listOf("Semangat kerjanya!") to emptyList()
                else -> listOf("Kamarmu kelihatan rapi, tumben, hehe") to emptyList()
            }
            "bima" -> if (ph.location == "taman") listOf("Lapangan kita!", "Sore ini main lagi?") to listOf(friend("bima", 1))
                else listOf("Mantap fotonya, bro") to emptyList()
            "dita" -> when (ph.location) {
                "kafe" -> listOf("Itu meja favoritku!") to listOf(friend("dita", 1))
                "kantor" -> listOf("Kantor jam segini? Kamu lembur ya") to emptyList()
                else -> listOf("Bagus! Kamu ada bakat motret") to emptyList()
            }
            "harun" -> listOf("Terima kasih. Tolong tetap fokus pada pekerjaan.") to emptyList()
            "ibu" -> listOf("Fotonya bagus, Nak.", "Jaga kesehatan ya.") to listOf(friend("ibu", 1))
            else -> listOf("Bagus!") to emptyList()
        }
    }

    /** What a choice opens up, told to the player right after they make it. */
    private val flagNotes = mapOf(
        "tekad" to "Rencana baru di Memo. Info lowongan bisa datang lebih cepat",
        "nikmati" to "Aira mengajakmu ke Pasar Malam besok malam",
        "gantungan_bulan" to "Kamu mendapat gantungan kunci bulan untuk Aira",
        "batal_futsal" to "Dita terbantu, tapi Bima kecewa",
        "pilih_futsal" to "Kamu memilih futsal bersama Bima sore ini",
        "bantu_dita" to "Tugas Presentasi muncul di Kerja",
        "niat_lamar" to "Lowongan Kota Pelabuhan ada di Surel",
        "dukungan_bima" to "Bima menawarkan tempat tinggal di Kota Pelabuhan",
        "temani" to "Janji ke Stasiun besok sore tercatat di Kalender",
        "janji_festival" to "Aira memegang janjimu untuk festival",
        "lamaran" to "Lamaranmu terkirim. Jalan ke Kota Pelabuhan terbuka",
        "rekomendasi" to "Pak Harun merekomendasikanmu ke kantor cabang",
        "final_susul" to "Kamu memilih menyusul Aira",
        "final_janji" to "Kamu memilih janji di bawah bulan",
        "suka_laut" to "Dita mengingat kamu suka laut",
        "suka_hutan" to "Dita mengingat kamu suka hutan",
    )

    fun flagNote(name: String): String? = flagNotes[name]

    /** One short line on what [effects] change, or null if nothing worth telling. */
    fun consequence(effects: List<Effect>): String? {
        effects.filterIsInstance<Effect.Flag>().firstNotNullOfOrNull { flagNotes[it.name] }?.let { return it }
        val v = effects.filterIsInstance<Effect.Var>().firstOrNull { it.add != 0 } ?: return null
        val name = contact(v.name)?.name ?: return null
        return if (v.add > 0) "$name akan mengingat ini" else "$name kecewa"
    }

    /** Ways to follow Aira to Kota Pelabuhan that the week opened up. */
    fun canFollow(w: World): Boolean = w.has("lamaran") || w.has("rekomendasi") || w.has("dukungan_bima")

    /**
     * The festival on the last night. Earlier choices come back here (the keychain,
     * the bookmark, the address, the platform ticket), and the last choice decides
     * between the endings that the week left open.
     */
    fun festivalScene(w: World): Scene {
        val lines = mutableListOf<Line>(
            Say("", "Ratusan lentera kertas menyala di Bukit Senja. Bulan purnama bulat sempurna di atas kota."),
            Say("Aira", "Kamu datang.", Mood.SENYUM),
        )
        if (w.has("gantungan_bulan")) lines += Say("", "Gantungan kunci bulan dari pasar malam bergoyang di tas Aira.")
        if (w.has("beli_pembatas")) lines += listOf(
            Say("", "Kamu memberikan pembatas buku kayu. Aira memandanginya lama sekali."),
            Say("Aira", "Aku pakai di buku pertama yang aku baca di sana. Janji."))
        if (w.has("tiket_peron")) lines += Say("Aira", "Besok jam 7 pagi, ya. Tiket peronnya jangan hilang.")
        val close = closeness(w)
        val ending = mutableListOf<Option>()
        if (close >= 3) {
            if (canFollow(w)) {
                val how = when {
                    w.has("rekomendasi") -> "Pak Harun merekomendasikanku ke kantor cabang di sana."
                    w.has("lamaran") -> "Aku sudah melamar kerja di Kota Pelabuhan."
                    else -> "Bima punya sepupu di sana. Aku bisa menumpang dulu sambil cari kerja."
                }
                ending += Option("\"Aku akan menyusulmu ke Kota Pelabuhan.\"", listOf(flag("final_susul")), listOf(
                    Say("Aira", "Hah? Kamu serius? Gimana caranya?", Mood.KAGET),
                    Say("", "Kamu menjelaskan pelan-pelan. " + how),
                    Say("", "Aira menutup mulutnya, matanya berkaca-kaca."),
                    Say("Aira", if (w.has("alamat_aira")) "Kamu sudah tahu alamatku. Jadi ini bukan perpisahan, cuma sampai jumpa sebentar." else "Kalau begitu ini bukan perpisahan. Ini cuma... sampai jumpa sebentar.", Mood.SENYUM)))
            }
            ending += Option("\"Purnama berikutnya, kita lihat bulan lagi.\"", listOf(flag("final_janji")), listOf(
                Say("Aira", "Ayo terbangkan lentera kita bareng."),
                Say("Aira", "Bulan purnama berikutnya, kita lihat lagi ya. Di mana pun kita berada.", Mood.SENYUM)))
        } else {
            ending += Option("\"Terima kasih untuk minggu ini.\"", listOf(flag("final_pisah")), listOf(
                Say("", "Kalian berdiri berdampingan tanpa banyak kata."),
                Say("Aira", "Terima kasih untuk semuanya. Jaga dirimu ya.")))
            ending += Option("\"Jangan pergi.\"", listOf(flag("final_tahan")), listOf(
                Say("Aira", "...Maaf. Aku sudah memutuskan.", Mood.SEDIH),
                Say("", "Lentera kalian terbang terpisah, ke arah yang berbeda.")))
        }
        lines += Say("Aira", if (close >= 3) "Sebelum lenteranya terbang... ada yang mau kamu bilang?" else "Lenteranya sudah mau diterbangkan.")
        lines += Line.Choose(ending)
        return Scene("festival", "Festival Lentera", Cond.ALWAYS, lines, listOf(Effect.Cg(10)))
    }

    /** Short epilogue lines for the friends, shown under the ending. */
    fun epilogue(w: World): List<String> {
        val out = ArrayList<String>()
        if (w.v("bima") >= 3) out += "Bima: \"Kabari aku kalau sampai. Sepupuku sudah siapkan kamar.\""
        else if (w.v("bima") >= 1) out += "Bima masih latihan setiap sore di taman, dan kadang mengirim video golnya."
        if (w.v("dita") >= 2) out += "Dita: \"Presentasi berikutnya kita kerjakan bareng lagi ya, di mana pun kantornya.\""
        if (w.has("laporan")) out += "Pak Harun menyimpan laporanmu sebagai contoh untuk karyawan baru."
        if (w.v("ibu") >= 1) out += "Ibu memasak opor kesukaanmu akhir pekan itu."
        if (w.has("tiket_peron") && w.ending != "terlambat") out += "Pagi itu kamu mengantar Aira di peron, tepat jam 7."
        if (w.has("gantungan_bulan")) out += "Aira mengirim foto tasnya di kereta. Gantungan bulan itu ikut pergi."
        if (w.has("alamat_aira") && w.ending == "susul") out += "Alamat di Memo itu akhirnya kamu datangi sebulan kemudian."
        if (w.ending == "susul" && w.has("suka_laut")) out += "Akhir pekan pertama di Kota Pelabuhan, kamu dan Aira duduk di dermaga mendengar ombak."
        if (w.ending == "susul" && w.has("suka_hutan")) out += "Akhir pekan pertama di Kota Pelabuhan, kamu dan Aira mendaki hutan pinus di atas kota."
        return out
    }

    /** The music for a scene at [place]: each place has its own piece, rain has its own. */
    fun sceneTrack(place: String, slot: Slot, rain: Boolean): String = when {
        rain -> "hujan"
        place == "bukit" -> if (slot == Slot.MALAM) "lentera" else "senja"
        place == "taman" -> "taman"
        place == "kantor" -> "kantor"
        place == "stasiun" -> "peron"
        place == "kafe" -> "hujan"
        slot == Slot.PAGI -> "pagi"
        else -> "senja"
    }

    /** Aira's feelings, counting a gift and the ice cream treat. */
    fun closeness(w: World): Int = w.v("aira") + (if (w.has("beli_pembatas")) 1 else 0) + (if (w.has("traktir")) 1 else 0)

    fun pickEnding(w: World): Ending = when {
        w.has("final_susul") && canFollow(w) && closeness(w) >= 4 -> endings[0]
        w.has("final_susul") || w.has("final_janji") -> endings[1]
        else -> endings[2]
    }
}
