package com.rudi.game.story

/** The one-to-one chats of the first week (days 1 to 7), following docs/CERITA.md layer 2. */
object ChatWeek1 {

    /** A chat that waits for [day] at [h].[m]. */
    private fun d(day: Int, h: Int, m: Int = 0, all: Set<String> = emptySet(), none: Set<String> = emptySet(), after: String? = null) =
        Cond(dayFrom = day, dayTo = day, from = h * 60 + m, all = all, none = none, after = after)

    /** A message from them. */
    private fun t(text: String) = Msg(false, text)

    val beats: List<Beat> = listOf(
        // ------------------------------------------------------------ Day 1, Saturday: the hill
        // Sent before the game opens at 18.10: no stamp may be later than that.
        Beat("aira_1", "aira", Cond(dayFrom = 1, dayTo = 1), listOf(
            Msg(false, "Langitnya cantik banget sore ini", "18.02"),
            Msg(false, "Kamu sudah sampai di Kota Senja, kan? Akhirnya balik juga, hehe", "18.03"),
            Msg(false, "Ibumu yang kabari aku kamu kuliah di sini. Sembilan tahun, lho", "18.04"),
            Msg(false, "Tadi aku naik ke Bukit Senja sebentar", "18.06"),
            Msg(false, "Lihat deh", "18.07", photo = 0),
            Msg(false, "Kamu masih ingat bangku kita di sana?", "18.07"),
            Msg(false, "Jam 7 nanti ke sana ya? Ada yang mau aku omongin", "18.08"),
        ), listOf(
            Reply("Pasti datang, tunggu aku ya.", listOf(love(1)), listOf(
                t("Yeay! Aku tunggu di bangku dekat pohon ya"),
                t("Jangan telat, nanti lampu kotanya keburu nyala semua hehe"))),
            Reply("Maaf, sepertinya aku telat...", listOf(flag("telat_d1")), listOf(
                t("Yah... ya sudah, aku tunggu kok"),
                t("Tapi kamu utang es krim ya, hehe"),
                t("Satu. Rasa cokelat"))),
        )),
        // After the evening on the hill.
        Beat("aira_1b", "aira", Cond(dayFrom = 1, dayTo = 1, from = 20 * 60 + 30, all = setOf("bukit_1")), listOf(
            t("Makasih ya sudah datang tadi"),
            t("Maaf aku tiba-tiba cerita soal pindah"),
            t("Jujur aku sendiri belum kebayang Kota Pelabuhan kayak apa"),
            t("Yang aku tahu cuma dari foto: banyak kapal, ada mercusuar, anginnya kencang"),
            t("Eh, tadi pas turun aku lewat Taman Kota"),
            t("Bima masih main futsal tiap Minggu, lho. Dia pasti heboh kalau tahu kamu balik"),
            t("Pokoknya makasih untuk malam ini"),
        ), listOf(
            Reply("Aku senang kamu cerita.", listOf(love(1)), listOf(
                t("Hehe. Aku juga lega sudah bilang"),
                t("Istirahat ya, {nama}. Besok Minggu"))),
            Reply("Aku masih kaget, jujur.", emptyList(), listOf(
                t("Aku juga, hehe. Pelan-pelan ya"),
                t("Istirahat ya, {nama}"))),
        )),

        // ------------------------------------------------------------ Day 2, Sunday: the town again
        // Only if you didn't come to the hill: the news reaches you the next morning.
        Beat("aira_1x", "aira", Cond(dayFrom = 2, dayTo = 2, none = setOf("bukit_1")), listOf(
            t("Kemarin kamu nggak jadi datang ya"),
            t("Aku nunggu sampai lampu kota nyala semua"),
            t("Nggak apa-apa kok"),
            t("Sebenarnya aku mau bilang langsung..."),
            t("Habis Festival Lentera, pas purnama, aku pindah ke Kota Pelabuhan"),
            t("Aku dapat beasiswa pindah kuliah ke Universitas Pelabuhan"),
        ), listOf(
            Reply("Maaf banget, Aira. Aku nyesel nggak datang.", emptyList(), listOf(
                t("Iya, udah. Yang penting sekarang kamu tahu"),
                t("Masih ada dua minggu kok, hehe"))),
            Reply("Pindah? Kok mendadak?", emptyList(), listOf(
                t("Aku juga baru pasti minggu lalu"),
                t("Nanti aku cerita lebih lengkap ya"))),
        ), effects = listOf(love(-1), unlock("app:route"))),

        Beat("ibu_d2a", "ibu", d(2, 7, 15), listOf(
            t("Pagi, Nak. Sudah bangun?"),
            t("Sudah sarapan belum?"),
            t("Ibu kirim sedikit uang jajan ya. Sudah masuk ke Pay."),
            t("Kalau malas masak, pesan makan lewat Belanja saja. Jangan sampai telat makan."),
            t("Satu lagi, lihat Cuaca sebelum keluar. Kata tetangga minggu ini mulai musim hujan."),
        ), listOf(
            Reply("Makasih banyak, Bu. Nanti aku sarapan.", listOf(friend("ibu", 1)), listOf(
                t("Nah, gitu. Anak Ibu memang pintar."),
                t("Salam buat Aira ya kalau ketemu."))),
            Reply("Bu, nggak usah repot-repot kirim uang.", emptyList(), listOf(
                t("Sudah, terima saja, Nak."),
                t("Namanya juga Ibu."))),
        ), effects = listOf(unlock("app:pay"), unlock("app:belanja"), unlock("app:weather"), Effect.Money(50_000, "Kiriman dari Ibu"))),

        Beat("aira_d2a", "aira", d(2, 8), listOf(
            t("Pagi, {nama}!"),
            t("Kamu lihat berita pagi ini?"),
            t("Festival Lentera jadi diadakan pas bulan purnama"),
            t("Lenteranya diterbangkan dari Bukit Senja, katanya"),
            t("Itu malam terakhirku di sini"),
        ), listOf(
            Reply("Kita datang bareng ya.", listOf(love(1), flag("janji_festival")), listOf(
                t("Janji ya? Aku pegang lho, hehe"))),
            Reply("Nanti kita lihat dulu ya.", listOf(love(-1)), listOf(
                t("Oh... oke"),
                t("Iya, masih lama juga sih"))),
        ), effects = listOf(unlock("app:news"))),
        // The night market: asked here, unless the hill already settled it (janji_pasar).
        Beat("aira_d2b", "aira", Cond(dayFrom = 2, dayTo = 2, none = setOf("janji_pasar"), after = "aira_d2a"), listOf(
            t("Eh iya, nanti malam ada pasar malam dekat stasiun"),
            t("Ke sana yuk, jam setengah 8? Aku pengin jagung bakar sama gulali kayak dulu"),
        ), listOf(
            Reply("Ayo, jam setengah 8 aku ke sana.", listOf(flag("janji_pasar"), love(1)), listOf(
                t("Asyik! Ketemu di gerbang pasar ya"),
                t("Oh iya, Bima nanyain nomormu. Aku kasih ya, katanya timnya butuh kiper hehe"))),
            Reply("Aku belum tahu, lihat nanti ya.", emptyList(), listOf(
                t("Oke, kabari aja"),
                t("Oh iya, Bima nanyain nomormu. Aku kasih ya, katanya timnya butuh kiper hehe"))),
        ), effects = listOf(flag("kenal_bima"))),
        Beat("aira_d2c", "aira", Cond(dayFrom = 2, dayTo = 2, all = setOf("janji_pasar"), after = "aira_d2a"), listOf(
            t("Terus nanti malam jadi kan ke pasar malam?"),
            t("Jam setengah 8, ketemu di gerbang dekat stasiun ya"),
            t("Aku udah bayangin gulali dari tadi hehe"),
            t("Oh iya, Bima nanyain nomormu"),
            t("Aku kasih ya. Katanya timnya butuh kiper, hehe"),
        ), effects = listOf(flag("kenal_bima"))),

        // Bima, introduced by Aira.
        Beat("bima_d2a", "bima", d(2, 8, 20, all = setOf("kenal_bima")), listOf(
            t("Bro! Ini Bima"),
            t("Aira bilang kamu juga lagi di Kota Senja? Kok nggak bilang-bilang wkwk"),
            t("Masih ingat aku nggak? Yang dulu duduk di belakangmu kelas 4"),
            t("Yang ketahuan Bu Ratna nyontek PR matematika dari bukumu itu"),
        ), listOf(
            Reply("Ingat lah! Gara-gara kamu aku ikut dihukum.", listOf(friend("bima", 1)), listOf(
                t("WKWKWK iya, kita berdua disuruh berdiri di depan kelas"),
                t("Aira yang ketawa paling kencang"))),
            Reply("Bima yang mana ya? Hehe", emptyList(), listOf(
                t("Jahat bener wkwk"),
                t("Bima yang tiap jam olahraga jaga gawang lah"))),
        )),
        Beat("bima_d2c", "bima", Cond(dayFrom = 2, dayTo = 2, after = "bima_d2a"), listOf(
            t("Eh, serius nih"),
            t("Sore ini tim futsalku kurang satu kiper, yang biasa lagi sakit"),
            t("Main di Taman Kota jam 4. Ikut ya? Nggak usah jago, yang penting berani lompat wkwk"),
        ), listOf(
            Reply("Ikut! Jam 4 di Taman Kota.", listOf(flag("futsal_ya"), friend("bima", 1)), listOf(
                t("MANTAP! Jangan telat ya"),
                t("Bawa air minum sendiri, kas tim lagi kosong wkwk"))),
            Reply("Kayaknya aku nggak bisa, Bim.", listOf(flag("futsal_tidak")), listOf(
                t("Yah... ya udah, nanti aku cari pengganti"),
                t("Lain kali wajib ya"))),
        )),

        Beat("harun_d2a", "harun", d(2, 10), listOf(
            t("Selamat pagi, {nama}. Maaf mengganggu hari Minggu."),
            t("Surel kampus kamu sudah aktif. Surat sambutan dan jadwal kerja paruh waktumu sudah saya kirim, silakan cek aplikasi Surel."),
            t("Mulai besok, Senin, selain kuliah kamu bergabung dengan Dita di Tata Usaha fakultas."),
            t("Bila ingin tambahan uang saku, ada shift tambahan input data di ruang TU pada sore hari."),
        ), listOf(
            Reply("Baik, Pak. Terima kasih.", emptyList(), listOf(
                t("Sama-sama. Sampai bertemu besok pukul 08.00."))),
            Reply("Siap, Pak. Saya cek surelnya sekarang.", emptyList(), listOf(
                t("Baik. Sampai bertemu besok pukul 08.00."))),
        ), effects = listOf(unlock("app:mail"), unlock("job:lembur"))),

        // After the futsal (or without it). Each one sends the song.
        Beat("bima_d2b", "bima", Cond(dayFrom = 2, dayTo = 2, from = 18 * 60, all = setOf("futsal_main")), listOf(
            t("Bro! Penyelamatanmu tadi keren banget"),
            t("Yang di sudut kiri itu, aku sampai teriak wkwk"),
            t("Lagu yang diputar di pinggir lapangan tadi udah aku kirim ke Musik-mu"),
            t("Seleksi tim kota tinggal sebentar lagi. Kalau kiper cadanganku kayak kamu, aku tenang"),
            t("Tapi tadi kamu kayak lagi banyak pikiran ya? Bengong terus pas istirahat"),
            t("Cerita aja kalau mau"),
        ), listOf(
            Reply("Aira mau pindah kota.", listOf(friend("bima", 1), flag("cerita_bima")), listOf(
                t("Serius?? Kapan?"),
                t("Habis festival... cepat banget"),
                t("Bro, kalau ada yang penting, bilang ke dia. Jangan sampai nyesel"))),
            Reply("Nggak kok, aman.", emptyList(), listOf(
                t("Oke deh. Tapi aku ada kalau butuh"))),
        ), effects = listOf(unlock("app:music"))),
        Beat("bima_d2x", "bima", Cond(dayFrom = 2, dayTo = 2, from = 18 * 60, all = setOf("futsal_ya"), none = setOf("futsal_main")), listOf(
            t("Bro, tadi kamu nggak jadi datang ya?"),
            t("Aku tungguin sampai mulai, akhirnya aku jaga gawang sendirian"),
            t("Kalah 7-3 wkwk"),
            t("Nih, aku kirim lagu ke Musik-mu. Biar semangat, sama biar ingat utang main sama aku"),
        ), listOf(
            Reply("Maaf, Bim. Tadi ada urusan.", emptyList(), listOf(
                t("Iya, santai. Minggu depan ganti ya"))),
            Reply("Lain kali aku pasti datang.", emptyList(), listOf(
                t("Pegang omonganmu ya, bro"))),
        ), effects = listOf(friend("bima", -1), unlock("app:music"))),
        Beat("bima_d2y", "bima", Cond(dayFrom = 2, dayTo = 2, from = 18 * 60, all = setOf("futsal_tidak")), listOf(
            t("Bro, tadi seru. Sayang kamu nggak ikut"),
            t("Seleksi tim kota sebentar lagi, aku latihan terus nih"),
            t("Nih aku kirim lagu yang kami putar di pinggir lapangan. Udah masuk ke Musik-mu"),
        ), effects = listOf(unlock("app:music"))),

        // 21.00 the school group opens (other part). Then Aira counts the days.
        Beat("aira_d2d", "aira", d(2, 21, 30), listOf(
            t("Udah sampai rumah, kakiku pegal hehe"),
            t("Tadi aku coret satu kotak lagi di kalender kamar"),
            t("Dua belas hari lagi, ya"),
            t("Eh iya, sekarang aku rajin unggah foto di Jendela"),
            t("Follow aku ya. Nanti dari Kota Pelabuhan aku tetap posting, biar kamu bisa lihat kabarku"),
        ), listOf(
            Reply("Udah aku follow. Posting yang banyak ya.", listOf(love(1)), listOf(
                t("Hehe siap! Foto langit tiap sore"),
                t("Selamat tidur, {nama}"))),
            Reply("Dua belas hari itu masih lama kok.", emptyList(), listOf(
                t("Iya ya... aku coba mikir gitu juga"),
                t("Makasih. Tidur gih"))),
        ), effects = listOf(flag("kenal_jendela"), unlock("app:jendela"))),

        // ------------------------------------------------------------ Day 3, Monday: the first work day
        Beat("dita_d3a", "dita", d(3, 7, 30), listOf(
            t("Halo, {nama}! Ini Dita, kakak tingkatmu"),
            t("Mulai hari ini kita satu tim kerja paruh waktu di TU fakultas"),
            t("Nomormu aku dapat dari Pak Harun, semoga nggak apa-apa hehe"),
            t("Ruang TU kita kecil kok. Ada kita berdua, Pak Harun, sama Yoga yang jaga lab komputer"),
            t("Pak Harun kelihatannya galak, tapi sebenarnya adil. Yang penting kerjaan tepat waktu, kuliah juga jangan bolos"),
            t("Nanti aku masukkan kamu ke grup tim ya"),
            t("Oh iya, jadwal kuliahmu udah keluar. Cek aplikasi Kuliah, kelas pertamamu jam 08.00"),
        ), listOf(
            Reply("Halo Kak Dita, salam kenal! Makasih infonya.", listOf(friend("dita", 1)), listOf(
                t("Sama-sama! Mejamu di sebelahku, dekat jendela. Habis kelas pagimu langsung ke TU ya"),
                t("Sampai ketemu di kampus ya"))),
            Reply("Tepat waktu... semoga aku aman.", emptyList(), listOf(
                t("Tenang, nanti aku bantu kalau bingung"),
                t("Sampai ketemu di kampus"))),
        ), effects = listOf(unlock("contact:dita"), flag("kenal_dita"), unlock("app:kuliah"))),

        // 08.10 the office group (other part).
        Beat("harun_d3a", "harun", d(3, 8, 40), listOf(
            t("Selamat pagi, {nama}. Selamat bergabung."),
            t("Format laporan mingguan sudah saya kirim lewat surel. Mohon dikerjakan lewat aplikasi Kerja."),
            t("Batasnya hari Rabu, hari ke-5, paling lambat pukul 23.59."),
        ), listOf(
            Reply("Baik, Pak. Akan saya kerjakan.", emptyList(), listOf(
                t("Terima kasih. Bila ada yang kurang jelas, tanyakan pada Dita."))),
            Reply("Siap, Pak. Saya baca formatnya dulu.", emptyList(), listOf(
                t("Silakan. Bila ada yang kurang jelas, tanyakan pada Dita."))),
        ), effects = listOf(Effect.Note("Deadline: laporan mingguan", "Dari Pak Harun: laporan mingguan paling lambat hari ke-5 pukul 23.59.\nDikerjakan lewat aplikasi Kerja (tugas Laporan mingguan, pagi atau siang, hari 3 sampai 5)."))),

        Beat("aira_d3a", "aira", d(3, 12, 30), listOf(
            t("Aku lagi di kantor kelurahan, ngurus surat pindah"),
            t("Antreannya panjang bangeet"),
            t("Nomorku 47, yang dipanggil baru 29"),
            t("Kipas anginnya cuma satu, itu pun muternya ke arah bapak-bapak di depan hehe"),
            t("Kamu lagi istirahat siang? Gimana hari pertama kuliah?"),
        ), listOf(
            Reply("Lumayan. Kakak tingkat di TU baik, namanya Dita.", listOf(love(1)), listOf(
                t("Syukurlah! Aku ikut senang"),
                t("Eh, nomorku dipanggil... eh bukan, baru 35 deng hehe"))),
            Reply("Capek, tapi aman. Semangat antrenya!", emptyList(), listOf(
                t("Makasih! Kamu juga semangat ya"),
                t("Nanti aku kabari kalau suratnya sudah jadi"))),
        )),
        // Only if you were late on day 1: the ice cream you owe.
        Beat("aira_d3t", "aira", Cond(dayFrom = 3, dayTo = 6, all = setOf("telat_d1"), none = setOf("traktir"), after = "aira_d3a"), listOf(
            t("Btw, es krimku mana? Hehe"),
            t("Yang telat waktu itu, ingat kan"),
            t("Kirim lewat Pay juga boleh, Rp 15.000 aja"),
        ), listOf(
            Reply("Siap, nanti aku kirim.", emptyList(), listOf(
                t("Hehe ditunggu ya"))),
            Reply("Masih ingat aja kamu.", emptyList(), listOf(
                t("Ingat lah. Utang tetap utang, hehe"))),
        )),

        Beat("bima_d3a", "bima", d(3, 17, all = setOf("kenal_bima")), listOf(
            t("Bro, udah pulang kuliah?"),
            t("Hari pertama gimana, aman?"),
            t("Aku mau ke Gym Raga jam 6, yang dekat taman"),
            t("Baru daftar minggu lalu, biar refleks makin tajam sebelum seleksi tim kota"),
            t("Ikut yuk, sekalian aku kenalin ke pelatihnya"),
        ), listOf(
            Reply("Ayo, jam 6 sore ya.", listOf(flag("ajak_gym"), friend("bima", 1)), listOf(
                t("Sip! Bawa handuk, di sana panas"),
                t("Jangan kabur di set kedua wkwk"))),
            Reply("Lain kali deh, Bim. Capek.", emptyList(), listOf(
                t("Wkwk hari pertama kuliah sambil kerja emang berat"),
                t("Oke. Tawaran tetap berlaku"))),
        ), effects = listOf(flag("kenal_gym"), unlock("place:gym"))),

        Beat("aira_d3c", "aira", d(3, 21), listOf(
            t("Kamu udah mau tidur?"),
            t("Suratku jadi juga akhirnya, hehe"),
            t("Terus pas pulang aku lewat depan SD kita"),
            t("Ayunan di halamannya masih ada lho"),
            t("Besok siang aku mau mampir. Bu Ratna katanya masih mengajar di sana"),
            t("Ikut? Jam 1, pas jam istirahatmu kan"),
        ), listOf(
            Reply("Ikut! Jam 1 siang ya.", listOf(flag("janji_sekolah"), love(1)), listOf(
                t("Asyik! Jangan lupa, sekolahnya tutup jam 3"),
                t("Aku bawain roti buat Bu Ratna"))),
            Reply("Besok aku kuliah pagi, maaf.", emptyList(), listOf(
                t("Iya, nggak apa-apa"),
                t("Nanti aku kirim fotonya ya"))),
        ), effects = listOf(flag("kenal_sekolah"), unlock("place:sekolah"))),

        // ------------------------------------------------------------ Day 4, Tuesday: two asks at 16.00
        Beat("bima_d4a", "bima", d(4, 7, 30, all = setOf("futsal_ya")), listOf(
            t("Pagi bro! Udah bangun?"),
            t("Sore ini tim latihan di Taman Kota jam 4"),
            t("Katanya pelatih tim kota mau mampir lihat-lihat, jadi semua harus datang"),
            t("Kamu ikut ya? Kiper kita cuma kamu harapannya wkwk"),
        ), listOf(
            Reply("Ikut! Jam 4 aku ke sana.", listOf(flag("latihan_ya"), friend("bima", 1)), listOf(
                t("MANTAP! Aku tunggu di lapangan"),
                t("Bawa sepatu yang kemarin ya"))),
            Reply("Hari ini aku nggak bisa, Bim.", emptyList(), listOf(
                t("Yah... oke deh"),
                t("Kabari kalau berubah pikiran"))),
        )),
        // Dita's presentation. If you promised Bima's practice, both are at 16.00.
        Beat("dita_d4a", "dita", d(4, 8, all = setOf("latihan_ya")), listOf(
            t("Pagi, {nama}!"),
            t("Pak Harun minta kita bikin presentasi buat rapat besok pagi"),
            t("Datanya banyak, aku nggak sanggup sendirian"),
            t("Bisa bantu susun jam 4 sore nanti di ruang TU?"),
            t("Eh, tapi aku lihat di Jendela, Bima posting kamu ikut latihan futsal sore ini ya..."),
            t("Nggak apa-apa kalau nggak bisa, beneran"),
        ), listOf(
            Reply("Aku bantu kamu. Latihannya aku izin.", listOf(flag("bantu_dita"), flag("batal_futsal"), friend("dita", 1), unlock("job:presentasi")), listOf(
                t("Serius? Makasih banyak!"),
                t("Tugasnya sudah aku masukkan ke aplikasi Kerja ya"),
                t("Nanti aku traktir kopi di Kafe Lentera"))),
            Reply("Maaf, aku sudah janji sama Bima.", listOf(flag("pilih_futsal"), friend("bima", 1)), listOf(
                t("Oke, nggak apa-apa. Aku kerjakan sendiri"),
                t("Semangat latihannya!"))),
        )),
        Beat("dita_d4b", "dita", d(4, 8, none = setOf("latihan_ya")), listOf(
            t("Pagi, {nama}!"),
            t("Pak Harun minta kita bikin presentasi buat rapat besok pagi"),
            t("Datanya banyak, aku nggak sanggup sendirian"),
            t("Bisa bantu susun jam 4 sore nanti di ruang TU?"),
        ), listOf(
            Reply("Siap, aku bantu.", listOf(flag("bantu_dita"), friend("dita", 1), unlock("job:presentasi")), listOf(
                t("Makasih banyak! Kamu penyelamatku"),
                t("Tugasnya sudah aku masukkan ke aplikasi Kerja ya"))),
            Reply("Maaf, sore ini aku nggak bisa.", emptyList(), listOf(
                t("Oke, nggak apa-apa"),
                t("Aku kerjakan sendiri deh"))),
        )),
        // 10.00 Pak Harun announces the meeting in the office group (other part).
        Beat("bima_d4x", "bima", d(4, 12, 10, all = setOf("batal_futsal")), listOf(
            t("Bro, aku baca pesan izinmu"),
            t("Jadi sore ini kamu nggak ikut latihan ya"),
            t("Yah... padahal pelatih tim kota mau datang"),
            t("Kiper cadangan kita masih SMP, bro wkwk"),
            t("Ya udah, kerja yang bener"),
        ), listOf(
            Reply("Maaf, Bim. Kerjaan mendadak.", emptyList(), listOf(
                t("Iya, iya. Paham kok"))),
            Reply("Lain kali aku pasti datang.", emptyList(), listOf(
                t("Pegang omonganmu ya"))),
        ), effects = listOf(friend("bima", -1))),

        Beat("aira_d4a", "aira", d(4, 15, all = setOf("sekolah_4")), listOf(
            t("Makasih ya tadi udah nemenin ke sekolah"),
            t("Bu Ratna masih ingat nama kita, aku kaget banget hehe"),
            t("Pas pulang aku jadi kepikiran"),
            t("Di sini aku hafal setiap gang, setiap warung"),
            t("Di Kota Pelabuhan aku nggak kenal siapa-siapa. Jalannya aja belum hafal"),
            t("Aneh ya, pindah ke tempat yang sama sekali asing"),
        ), listOf(
            Reply("Nanti kamu juga hafal. Kamu kan cepat akrab.", listOf(love(1)), listOf(
                t("Hehe, semoga ya"),
                t("Foto ayunan tadi aku kirim ke grup ya, biar Bima sama Sekar ikut kangen"))),
            Reply("Wajar kok kalau masih asing.", emptyList(), listOf(
                t("Iya. Pelan-pelan aja ya"),
                t("Foto ayunan tadi aku kirim ke grup ya"))),
        )),
        // 15.30 the school group, 19.30 Ibu's call (other part).
        Beat("dita_d4c", "dita", d(4, 21), listOf(
            t("Malam, {nama}"),
            t("Besok malam aku mau nonton di Bioskop Lentera, yang di mall baru dekat stasiun"),
            t("Filmnya tentang penjaga mercusuar di kota pelabuhan. Pas banget ya"),
            t("Mau ikut? Sekalian ngobrol, ada yang mau aku ceritain"),
            t("Mulainya jam 7, tiketnya Rp 35.000"),
        ), listOf(
            Reply("Boleh. Jam 7 malam?", listOf(flag("nonton_dita"), friend("dita", 1)), listOf(
                t("Oke! Tiketnya beli di sana aja"),
                t("Sampai ketemu besok di depan bioskop"))),
            Reply("Aku lagi hemat, lain kali ya.", emptyList(), listOf(
                t("Siap, nggak apa-apa"),
                t("Hemat itu bagus kok, hehe"))),
        ), effects = listOf(flag("kenal_mall"), unlock("place:bioskop"), unlock("place:mall"))),

        // ------------------------------------------------------------ Day 5, Wednesday: the report is due
        Beat("harun_d5a", "harun", d(5, 8, none = setOf("laporan")), listOf(
            t("Selamat pagi, {nama}."),
            t("Hari ini batas laporan mingguan. Saya tunggu sebelum malam."),
        ), listOf(
            Reply("Baik, Pak. Hari ini saya selesaikan.", emptyList(), listOf(
                t("Terima kasih."))),
            Reply("Siap, Pak.", emptyList(), listOf(
                t("Baik."))),
        ), effects = listOf(Effect.Note("Deadline HARI INI: laporan mingguan", "Pak Harun menunggu laporan sebelum malam ini (hari ke-5).\nKerja > Laporan mingguan, bisa pagi atau siang."))),
        // 10.30 Pak Harun in the office group (other part).
        Beat("dita_d5a", "dita", Cond(dayFrom = 5, dayTo = 6, from = 11 * 60, all = setOf("presentasi")), listOf(
            t("{nama}! Kamu lihat muka Pak Harun tadi di rapat?"),
            t("Dia senyum, lho. Pak Harun senyum!"),
            t("Katanya presentasi kita paling rapi bulan ini"),
            t("Terus habis rapat dia bilang ke aku..."),
            t("Dia mau merekomendasikan satu mahasiswa baru untuk pertukaran"),
            t("Ke Universitas Pelabuhan, satu semester"),
        ), listOf(
            Reply("Kerja bagus, Kak. Makasih sudah ngajak.", listOf(friend("dita", 1)), listOf(
                t("Kita berdua yang kerja bagus, hehe"))),
            Reply("Kota Pelabuhan? Serius?", emptyList(), listOf(
                t("Serius. Aku juga kaget"),
                t("Nanti aku ceritain lebih lengkap ya"))),
        )),
        Beat("aira_d5a", "aira", d(5, 12), listOf(
            t("Aku lagi berkemas"),
            t("Baru dua kardus, tapi kamarku udah kayak kapal pecah hehe"),
            t("Eh, ketemu foto karyawisata SD kita ke Pantai Senja"),
            t("Aku baru sadar, udah lama banget nggak ke sana"),
            t("Kata Cuaca besok cerah seharian"),
            t("Ke pantai yuk, sore-sore? Aku pengin lihat ombak sekali lagi"),
        ), listOf(
            Reply("Ayo! Pulang kuliah aku jemput ya, jam 5.", listOf(flag("janji_pantai"), love(1)), listOf(
                t("Yeay! Aku bawa tikar, kamu bawa jajan ya"),
                t("Jagung bakar wajib, hehe"))),
            Reply("Aku mau istirahat dulu besok.", emptyList(), listOf(
                t("Oke, istirahat yang cukup ya"),
                t("Aku lanjut ngardus dulu"))),
        ), effects = listOf(flag("kenal_pantai"), unlock("place:pantai"))),
        // Whenever the report is done.
        Beat("harun_d5b", "harun", Cond(dayFrom = 3, all = setOf("laporan")), listOf(
            t("Laporan sudah saya terima. Rapi, terima kasih."),
            t("Pertahankan cara kerja seperti ini."),
        ), effects = listOf(friend("harun", 1))),

        // After the cinema: Dita thanks you and lets slip a little of her own story.
        Beat("dita_d5c", "dita", d(5, 21, 30, all = setOf("bioskop_5")), listOf(
            t("Makasih ya sudah nemenin nonton tadi"),
            t("Filmnya bikin aku kepikiran terus"),
            t("Penjaga mercusuar yang kelamaan nunggu itu..."),
            t("Aku dulu juga pernah gitu. Ada tawaran bagus, tapi aku kelamaan mikir"),
            t("Pas aku siap jawab, kesempatannya sudah lewat"),
            t("Udah ah, kok jadi curhat hehe"),
        ), listOf(
            Reply("Makasih sudah cerita, Dita.", listOf(friend("dita", 1)), listOf(
                t("Hehe, sama-sama. Kamu pendengar yang baik"))),
            Reply("Filmnya memang bagus.", emptyList(), listOf(
                t("Iya! Mercusuarnya cantik banget"))),
        )),
        Beat("dita_d5b", "dita", d(5, 21, 30), listOf(
            t("Eh, pertanyaan random sebelum tidur, hehe"),
            t("Aku lagi iseng nanya ke semua orang"),
            t("Kalau libur, kamu lebih suka laut atau hutan?"),
        ), listOf(
            Reply("Laut. Suara ombaknya bikin tenang.", listOf(flag("suka_laut"), friend("dita", 1)), listOf(
                t("Sama! Kota Pelabuhan itu persis di pinggir laut lho"),
                t("Kata teman yang kuliah di sana, dari jendela perpustakaannya kelihatan kapal-kapal"),
                t("Oke, jawabanmu aku simpan hehe. Selamat tidur!"))),
            Reply("Hutan. Sejuk dan sepi.", listOf(flag("suka_hutan"), friend("dita", 1)), listOf(
                t("Wah, tipe pendaki ya"),
                t("Di atas Kota Pelabuhan ada hutan pinus. Katanya mapala Universitas Pelabuhan sering bikin acara ke sana"),
                t("Oke, jawabanmu aku simpan hehe. Selamat tidur!"))),
        )),

        // ------------------------------------------------------------ Day 6, Thursday: the sea
        Beat("bima_d6a", "bima", d(6, 9, all = setOf("kenal_bima")), listOf(
            t("Bro, hari ini aku libur shift"),
            t("Rencanaku: main game dari pagi sampai sore, nggak ada yang boleh ganggu wkwk"),
            t("Kamu kuliah ya? Kasihan"),
            t("Eh, toko Gadgetku lagi diskon besar. Konsol, headset, casing HP"),
            t("HP-mu itu casingnya udah retak kan, cek deh"),
            t("Kalau ada waktu, main online bareng kita"),
        ), listOf(
            Reply("Nanti malam aku cek.", listOf(friend("bima", 1)), listOf(
                t("Sip! Kalau kalah jangan nangis wkwk"))),
            Reply("Enak banget yang libur.", emptyList(), listOf(
                t("Wkwk sabar, bro. Weekend sebentar lagi"))),
        ), effects = listOf(unlock("shop:gadgetku"))),
        // 19.00 the school group (other part).
        Beat("aira_d6a", "aira", d(6, 20, all = setOf("pantai_6")), listOf(
            t("Makasih untuk hari ini"),
            t("Jagung bakarnya enak, ombaknya juga baik hati hehe"),
            t("Foto matahari terbenamnya udah aku unggah di Jendela"),
            t("Tadi aku cerita banyak ya. Maaf kalau jadi berat"),
            t("Tapi rasanya lega"),
        ), listOf(
            Reply("Aku senang kamu cerita. Kapan pun.", listOf(love(1)), listOf(
                t("Hehe. Makasih ya, {nama}"),
                t("Selamat malam"))),
            Reply("Besok pasti lebih ringan.", emptyList(), listOf(
                t("Semoga ya"),
                t("Selamat malam"))),
        )),
        Beat("aira_d6b", "aira", d(6, 20, none = setOf("pantai_6")), listOf(
            t("Sore tadi langitnya bagus banget"),
            t("Aku lihat laut dari jendela kamar aja"),
            t("Kelihatan kecil dari sini, tapi ombaknya tetap kedengaran kalau lagi sepi"),
            t("Nggak apa-apa kok. Kardusnya juga belum selesai hehe"),
        ), listOf(
            Reply("Maaf ya, Aira.", emptyList(), listOf(
                t("Hehe, nggak usah minta maaf"),
                t("Selamat malam, {nama}"))),
            Reply("Lain kali kita ke sana.", emptyList(), listOf(
                t("Iya... semoga masih sempat"))),
        )),

        // ------------------------------------------------------------ Day 7, Friday: the rain
        Beat("aira_d7a", "aira", d(7, 7, 30), listOf(
            t("Hujan terus ya dari subuh"),
            t("Atapku bunyi tik-tik-tik terus, aku jadi nggak bisa tidur lagi hehe"),
            t("Akhirnya aku lanjut ngardus"),
            t("Ternyata barangku banyak banget. Udah tujuh kardus, belum selesai"),
            t("Tinggal seminggu lagi, tapi rasanya kayak besok"),
        ), listOf(
            Reply("Mau aku bantu beres-beres?", listOf(love(1), flag("bantu_aira")), listOf(
                t("Beneran? Siang nanti ya, jam 12 ke rumahku"),
                t("Aku siapin teh hangat. Makasih!"))),
            Reply("Semangat beres-beresnya!", emptyList(), listOf(
                t("Makasih!"),
                t("Hati-hati di jalan ya, licin"))),
        )),
        // 07.45 the office group (other part).
        Beat("dita_d7a", "dita", d(7, 9), listOf(
            t("Pagi, {nama}. Hujannya awet banget ya"),
            t("Siang ini aku ngerjain tugas di Kafe Lentera, mulai jam 12"),
            t("Ada info pertukaran ke Universitas Pelabuhan, aku pengin ceritain langsung"),
            t("Kalau sempat, mampir ya. Meja pojok dekat jendela"),
        )),
        // 15.00 Ibu's call (other part).
        Beat("aira_d7b", "aira", d(7, 20, all = setOf("tekad")), listOf(
            t("Hujannya udah reda"),
            t("Aku duduk di depan kardus-kardus, jadi kepikiran omonganmu di bukit"),
            t("Kamu masih serius soal cari cara supaya kita tetap dekat?"),
        ), listOf(
            Reply("Serius. Aku sudah mulai cari info pertukaran ke kampusmu.", listOf(love(1)), listOf(
                t("...Beneran?"),
                t("Aku nggak mau berharap terlalu tinggi"),
                t("Tapi makasih. Malam ini aku bisa tidur nyenyak, hehe"))),
            Reply("Aku masih bingung caranya.", emptyList(), listOf(
                t("Nggak apa-apa"),
                t("Aku juga bingung kok"),
                t("Yang penting kamu masih mikirin, hehe"))),
        )),
        Beat("aira_d7c", "aira", d(7, 20, all = setOf("surat_lama"), none = setOf("tekad")), listOf(
            t("Makasih ya tadi udah bantu"),
            t("Tanganku pegal ngelakban, tapi kardusnya hampir beres hehe"),
            t("Surat lama itu aku taruh di tas, nggak aku kardusin"),
            t("Biar aku baca lagi di kereta nanti"),
            t("Kamu dulu nulis \"kita teman selamanya\" pakai spidol tiga warna, ingat nggak?"),
        ), listOf(
            Reply("Ingat. Dan itu masih berlaku.", listOf(love(1)), listOf(
                t("Hehe. Iya, masih berlaku"),
                t("Selamat malam, {nama}"))),
            Reply("Duh, malu aku bacanya.", emptyList(), listOf(
                t("Hehe, justru itu lucunya"),
                t("Selamat malam"))),
        )),
        Beat("dita_d7b", "dita", d(7, 20, 30, all = setOf("kafe_dita")), listOf(
            t("Udah cek surel?"),
            t("Info pertukarannya aku teruskan tadi siang"),
            t("Batas pendaftarannya nggak lama, jangan ditunda ya"),
            t("Aku nggak mau kamu kayak aku dulu, hehe"),
        ), listOf(
            Reply("Udah. Malam ini aku baca baik-baik.", listOf(friend("dita", 1)), listOf(
                t("Nah gitu!"),
                t("Kalau butuh bantuan nyusun esai pendaftaran, bilang aja"))),
            Reply("Belum sempat, besok ya.", emptyList(), listOf(
                t("Oke. Tapi jangan kelamaan ya"))),
        )),
    )
}
