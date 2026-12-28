package com.rudi.game.story

/**
 * The one-to-one chats of the second week (days 8 to 14): letting go. Aira's empty room, her list,
 * the farewell, the ticket and the last day; Bima's rejection and second trial; Dita's story of the
 * offer she never answered; Ibu's cookies. Calls and the two group chats live elsewhere; the hours
 * here leave room for them (see docs/CERITA.md, layers 2 and 3).
 */
object ChatWeek2 {

    /** A chat on day [d] from [h].[m], with the flags it needs or forbids and the beat it follows. */
    private fun on(
        d: Int, h: Int, m: Int = 0,
        all: Set<String> = emptySet(), none: Set<String> = emptySet(), after: String? = null,
    ) = Cond(dayFrom = d, dayTo = d, all = all, none = none, from = h * 60 + m, after = after)

    private fun them(text: String) = Msg(false, text)

    val beats: List<Beat> = listOf(

        // ------------------------------------------------ Day 8, Saturday: after the rain

        Beat("aira_d8a", "aira", on(Days.AFTER_RAIN, 9), listOf(
            them("pagi"),
            them("kardusnya sudah setengah jalan"),
            them("kamarku jadi setengah kosong. dindingnya tinggal bekas selotip poster semua, hehe"),
            them("aneh rasanya. kayak kamar orang lain"),
            them("terus tadi di laci paling bawah aku nemu kaset lama"),
            them("yang dulu sering kita putar di radio kakekku itu lho. sampai pitanya kusut terus kita gulung pakai pensil"),
        ), listOf(
            Reply("Kamarnya boleh kosong, kenangannya jangan.", listOf(love(1)), listOf(
                them("ih, sok puitis"),
                them("tapi aku suka. aku tulis di tutup kasetnya ya"),
                them("kasetnya nggak aku masukin kardus. aku bawa di tas aja"))),
            Reply("Semangat, tinggal sedikit lagi.", emptyList(), listOf(
                them("iya, makasih"),
                them("lanjut ngelakban dulu deh"))),
        )),

        // Dita heard about the application (any day from 8 until the eve, once it was mailed).
        Beat("dita_d8a", "dita", Cond(dayFrom = Days.AFTER_RAIN, dayTo = Days.EVE, all = setOf("lamaran"), from = 11 * 60), listOf(
            them("{nama}, aku dengar kabar dari ruang TU"),
            them("Katanya kamu daftar pertukaran ke Universitas Pelabuhan? Keren!"),
            them("Aku senang banget dengarnya"),
            them("Tenang, aku nggak bilang siapa-siapa kok"),
        ), listOf(
            Reply("Iya, Kak. Doain ya.", listOf(friend("dita", 1)), listOf(
                them("Pasti aku doakan"),
                them("Kalau sudah ada balasan, kabari aku ya. Aku ikut deg-degan nih"))),
            Reply("Masih coba-coba aja kok.", emptyList(), listOf(
                them("Coba-coba juga langkah, lho"),
                them("Yang penting sudah terkirim. Itu bagian paling susah"))),
        )),

        // Bima was turned down again; a long sad chat, then he asks you to call tonight.
        Beat("bima_d8a", "bima", on(Days.AFTER_RAIN, 14), listOf(
            them("Bro"),
            them("Aku ditolak lagi di seleksi tim kota"),
            them("Tadi pagi pengumumannya ditempel di Lapangan Kota. Namaku nggak ada"),
            them("Dua tahun berturut-turut, bro. Dua tahun"),
            them("Kayaknya aku memang nggak bakat-bakat amat"),
        ), listOf(
            Reply("Aku di sini, Bim. Cerita aja.", listOf(friend("bima", 1)), listOf(
                them("Makasih, bro"),
                them("Kata pelatihnya refleksku bagus, tapi aku gampang panik kalau ditekan"),
                them("Lucu ya. Di lapangan aku paling berisik, giliran dilihat pelatih malah kaku kayak tiang gawang"))),
            Reply("Yah, sayang banget, Bim.", emptyList(), listOf(
                them("Iya"),
                them("Ya sudahlah, mau gimana lagi"))),
        )),
        Beat("bima_d8b", "bima", on(Days.AFTER_RAIN, 14, after = "bima_d8a"), listOf(
            them("Sori ya, siang-siang aku curhat gini"),
            them("Sekarang aku mau rebahan dulu, kepalaku berat"),
            them("Nanti malam telepon aku ya, aku butuh ngobrol."),
        ), listOf(
            Reply("Oke, jam 8 aku telepon.", emptyList(), listOf(them("Sip. Aku tunggu"))),
            Reply("Kalau sempat ya, Bim.", emptyList(), listOf(them("Iya, nggak apa-apa"))),
        ), effects = listOf(flag("bima_minta_telepon"))),

        // (20.00: the call to Bima, written elsewhere.)

        // Dita remembers your answer to "laut atau hutan?".
        Beat("dita_d8l", "dita", on(Days.AFTER_RAIN, 21, 30, all = setOf("suka_laut")), listOf(
            them("Malam, {nama}. Maaf ganggu malam-malam"),
            them("Tadi siang aku lewat toko oleh-oleh dekat dermaga"),
            them("Ada gantungan kunci kerang kecil, warnanya kayak langit senja"),
            them("Langsung ingat jawabanmu waktu itu. Laut, karena suara ombaknya bikin tenang"),
            them("Jadi aku beli dua. Satu buatmu, Senin aku bawa ke kampus ya"),
        ), listOf(
            Reply("Wah, makasih, Kak. Kakak ingat aja.", listOf(friend("dita", 1)), listOf(
                them("Aku memang suka ingat hal-hal kecil, hehe"),
                them("Kadang jawaban kecil gitu bilang banyak soal orangnya"))),
            Reply("Nggak usah repot-repot, Kak.", emptyList(), listOf(
                them("Nggak repot kok. Harganya cuma lima ribu"))),
        )),
        Beat("dita_d8h", "dita", on(Days.AFTER_RAIN, 21, 30, all = setOf("suka_hutan")), listOf(
            them("Malam, {nama}. Maaf ganggu malam-malam"),
            them("Aku iseng cari tahu soal hutan pinus di atas Kota Pelabuhan"),
            them("Ternyata bisa didaki sejam dari kota. Ada jalan setapak sampai menara pandang"),
            them("Langsung ingat jawabanmu waktu itu. Hutan, karena sejuk dan sepi"),
            them("Kalau suatu hari kamu ke sana, itu wajib dicoba"),
        ), listOf(
            Reply("Dicatat. Makasih, Kak.", listOf(friend("dita", 1)), listOf(
                them("Sama-sama. Dulu aku juga hampir ke sana"),
                them("Ceritanya panjang. Lain kali aja ya"))),
            Reply("Jauh juga ya, sejam.", emptyList(), listOf(
                them("Sejam itu dekat kalau pemandangannya bagus"))),
        )),

        // Day 10, Monday: what Dita promised on Sunday night, on your desk at the office.
        Beat("dita_d10_kerang", "dita", on(10, 8, 30, all = setOf("suka_laut")), listOf(
            them("Pagi! Gantungan kerangnya sudah aku taruh di mejamu di ruang TU"),
            them("Yang warnanya paling senja buat kamu. Punyaku yang agak pucat, hehe"),
        ), listOf(
            Reply("Sudah aku pasang di tas, Kak. Makasih.", listOf(friend("dita", 1)), listOf(them("Cocok. Sekarang tasmu bunyi ombak"))),
        ), effects = listOf(Effect.Item("gantungan_kerang", 1), flag("gantungan_kerang"))),
        Beat("dita_d10_peta", "dita", on(10, 8, 30, all = setOf("suka_hutan")), listOf(
            them("Pagi! Aku gambarkan peta kecil jalan setapak hutan pinus yang aku ceritakan"),
            them("Aku selipkan di mejamu di ruang TU. Jangan diketawain, gambarku jelek"),
        ), listOf(
            Reply("Bagus kok, Kak. Aku simpan.", listOf(friend("dita", 1)), listOf(them("Hehe. Kalau sudah ke sana, ceritakan ya"))),
        ), effects = listOf(Effect.Item("peta_hutan", 1), flag("peta_hutan_dita"))),

        // Day 12: Ibu heard from Aira's mother what you brought; and Aira's slice of cake for one who didn't come.
        Beat("ibu_d12_bunga", "ibu", Cond(dayFrom = Days.FAREWELL + 1, dayTo = Days.FAREWELL + 1, from = 9 * 60, all = setOf("pamit_bawa_bunga")), listOf(
            them("Nak, ibunya Aira cerita kamu bawa bunga semalam. Aira sampai menyimpannya di botol"),
        ), listOf(
            Reply("Iya, Bu. Seperti pesan Ibu.", listOf(friend("ibu", 1)), listOf(them("Anak Ibu. Ibu bangga"))),
        )),
        Beat("ibu_d12_kue", "ibu", Cond(dayFrom = Days.FAREWELL + 1, dayTo = Days.FAREWELL + 1, from = 9 * 60, all = setOf("pamit_bawa_kue"), none = setOf("pamit_bawa_bunga")), listOf(
            them("Nak, ibunya Aira cerita kamu bawa kue semalam. Katanya Bima hampir menghabiskannya, hihi"),
        ), listOf(
            Reply("Iya, Bu. Untung masih kebagian.", listOf(friend("ibu", 1)), listOf(them("Anak Ibu. Ibu bangga"))),
        )),
        Beat("aira_d12_kue", "aira", Cond(dayFrom = Days.FAREWELL + 1, dayTo = Days.FAREWELL + 1, from = 10 * 60, all = setOf("undangan_pamit"), none = setOf("pamit_11")), listOf(
            them("kue yang aku simpan semalam aku titipkan di Warung Bu Sri ya"),
            them("ambil sebelum basi, hehe"),
        ), listOf(
            Reply("Makasih, Ra. Nanti aku ambil.", listOf(love(1)), listOf(them("sama-sama"))),
        ), effects = listOf(Effect.Item("kue", 1))),

        // ------------------------------------------------ Day 9, Sunday: Aira's list

        Beat("aira_d9a", "aira", on(Days.LIST, 10), listOf(
            them("{nama}"),
            them("semalam aku nggak bisa tidur, jadi aku nulis"),
            them("aku bikin daftar. hal-hal yang mau aku lakukan sebelum pergi"),
            them("isinya nggak banyak. tapi ada beberapa yang penting banget"),
        ), listOf(
            Reply("Coba lihat dong.", emptyList(), listOf(
                them("eits, belum boleh, hehe"),
                them("aku malu kalau dibaca sendiri"),
                them("Nanti malam telepon aku ya, aku mau bacain daftarnya."),
                them("jam setengah sembilan, habis aku makan malam"))),
            Reply("Kamu dari dulu suka bikin daftar ya.", emptyList(), listOf(
                them("iya dong. kalau nggak ditulis, nanti lupa"),
                them("dan yang ini nggak boleh ada yang lupa"),
                them("Nanti malam telepon aku ya, aku mau bacain daftarnya."),
                them("jam setengah sembilan, habis aku makan malam"))),
        ), effects = listOf(flag("aira_minta_telepon"))),

        // (11.00: Sekar offers to meet Aira at the station, in the group.)

        Beat("dita_d9a", "dita", on(Days.LIST, 11, 30, all = setOf("presentasi", "laporan")), listOf(
            them("{nama}, maaf ganggu hari Minggu"),
            them("Tadi Pak Harun telepon aku, nanya-nanya soal kamu"),
            them("Soal laporanmu sama presentasi kita minggu ini. Detail banget nanyanya"),
            them("Terus katanya sore ini beliau mau telepon kamu langsung"),
        ), listOf(
            Reply("Makasih, Kak. Nanti aku angkat.", listOf(friend("dita", 1)), listOf(
                them("Sama-sama. Kira-kira jam 4"),
                them("Pak Harun jarang telepon di hari libur. Berarti penting"))),
            Reply("Waduh. Aku salah apa ya?", emptyList(), listOf(
                them("Hehe, bukan gitu kayaknya"),
                them("Nadanya senang kok. Angkat ya nanti, jangan sampai kelewat"))),
        )),

        // Bima trains for tomorrow's second trial (after you cheered him up on the phone), or doubts it.
        Beat("bima_d9a", "bima", on(Days.LIST, 14, all = setOf("hibur_bima")), listOf(
            them("Bro! Aku lagi latihan di Taman Kota"),
            them("Habis teleponan semalam aku langsung daftar seleksi ulang. Besok sore jam 4 di Lapangan Kota"),
            them("Dari pagi aku lari keliling taman, terus nendang bola ke tembok, wkwk"),
            them("Jujur aku masih deg-degan"),
            them("Tapi kalau kamu datang besok, aku pasti lebih tenang"),
        ), listOf(
            Reply("Aku datang. Jam 4 di Lapangan Kota.", listOf(friend("bima", 1)), listOf(
                them("NAH GITU DONG"),
                them("Kamu jaga gawang pas pemanasan ya. Biar kakiku nggak kaku"))),
            Reply("Aku usahakan, Bim. Besok Senin soalnya.", emptyList(), listOf(
                them("Iya, aku ngerti, kamu kuliah"),
                them("Kalau bisa mampir sebentar aja udah cukup, wkwk"))),
        )),
        Beat("bima_d9x", "bima", on(Days.LIST, 14, all = setOf("bima_minta_telepon"), none = setOf("hibur_bima")), listOf(
            them("Bro"),
            them("Ada seleksi ulang besok sore di Lapangan Kota"),
            them("Tapi aku nggak yakin mau ikut lagi"),
            them("Ditolak dua kali dalam seminggu itu nggak lucu, wkwk"),
        ), listOf(
            Reply("Coba aja, Bim. Nggak ada ruginya.", listOf(friend("bima", 1)), listOf(
                them("Hmm"),
                them("Aku pikirin dulu deh. Makasih, bro"))),
            Reply("Terserah kamu, Bim.", emptyList(), listOf(them("Iya. Lihat besok aja"))),
        )),

        // (16.00: Pak Harun calls about the branch office. 20.30: the call to Aira, her list.)

        // ------------------------------------------------ Day 10, Monday: the second trial

        Beat("aira_d10a", "aira", on(Days.TRIAL, 8), listOf(
            them("pagi!"),
            them("aku mau bikin pamitan kecil. besok malam jam 7, di Kafe Lentera"),
            them("nggak rame kok. cuma teman-teman dekat"),
            them("Bima sama Dita juga aku ajak"),
            them("kamu datang kan?"),
        ), listOf(
            Reply("Pasti datang.", listOf(flag("undangan_pamit"), love(1)), listOf(
                them("janji ya"),
                them("tanpa kamu nggak seru"),
                them("aku pesan meja pojok, yang dekat jendela"))),
            Reply("Aku usahakan.", listOf(flag("undangan_pamit")), listOf(
                them("usahakan banget ya"),
                them("aku simpan satu kursi buatmu"))),
        )),

        // (09.00 office group: Yoga collects for the lantern. 14.30 school group cheers Bima. 16.00: the trial.)

        Beat("bima_d10a", "bima", on(Days.TRIAL, 19, all = setOf("lapangan_10")), listOf(
            them("Bro, makasih banget tadi sudah datang"),
            them("Sekarang aku nggak bisa diam. Dari tadi mondar-mandir di kamar"),
            them("Pengumumannya besok pagi. Ditempel di Lapangan Kota"),
            them("Pas penalti ketiga kakiku gemetar. Kelihatan nggak?"),
            them("Menurutmu tadi aku gimana? Jujur ya"),
        ), listOf(
            Reply("Kamu main bagus, Bim. Tendanganmu mantap.", listOf(friend("bima", 1)), listOf(
                them("Serius?? Kamu nggak lagi menghibur aku kan"),
                them("Oke. Aku pegang omonganmu. Malam ini aku coba tidur"))),
            Reply("Lumayan. Tunggu aja besok.", emptyList(), listOf(
                them("Lumayan... oke deh"),
                them("Doain aja ya"))),
        )),
        Beat("bima_d10x", "bima", on(Days.TRIAL, 19, all = setOf("hibur_bima"), none = setOf("lapangan_10")), listOf(
            them("Bro, tadi kamu nggak jadi datang ya"),
            them("Aku sempat nengok ke pinggir lapangan beberapa kali, wkwk"),
            them("Nggak apa-apa sih. Kamu pasti sibuk"),
            them("Aku tadi grogi. Pengumumannya besok pagi"),
        ), listOf(
            Reply("Maaf banget, Bim. Aku nggak sempat.", emptyList(), listOf(
                them("Iya, santai"),
                them("Doain aja besok ya"))),
            Reply("Gimana tadi seleksinya?", emptyList(), listOf(
                them("Ya gitu. Ada yang bagus, ada yang nggak"),
                them("Kita lihat besok"))),
        ), effects = listOf(friend("bima", -1))),

        // ------------------------------------------------ Day 11, Tuesday: the farewell

        Beat("bima_d11a", "bima", on(Days.FAREWELL, 8, all = setOf("lapangan_10")), listOf(
            them("BRO"),
            them("BRO BRO BRO"),
            them("AKU LOLOS SELEKSI ULANG"),
            them("Namaku ada di papan! Urutan ketiga dari bawah, tapi ADA"),
            them("Pelatihnya sempat nanya, kiper yang nemenin aku latihan kemarin siapa. Katanya bagus. Itu kamu, wkwkwk"),
            them("Makasih ya. Serius. Kalau kemarin kamu nggak datang, mungkin aku sudah pulang duluan"),
        ), listOf(
            Reply("SELAMAT, BIM! Aku ikut senang.", emptyList(), listOf(
                them("HAHAHA"),
                them("Nanti malam di pamitan Aira aku traktir minum. Teh manis maksudnya, wkwk"))),
            Reply("Selamat ya. Kamu memang pantas.", emptyList(), listOf(
                them("Makasih, bro"),
                them("Sampai ketemu nanti malam di Kafe Lentera"))),
        ), effects = listOf(flag("bima_lolos"), friend("bima", 1))),

        // (09.00: the school group hears the news.)

        Beat("ibu_d11a", "ibu", on(Days.FAREWELL, 12), listOf(
            them("Nak, sudah makan siang?"),
            them("Ibu dengar dari ibunya Aira, nanti malam ada pamitan di Kafe Lentera"),
            them("Kalau kamu datang, bawakan sesuatu ya. Bunga atau kue juga cukup"),
            them("Nggak usah yang mahal. Yang penting dari hati"),
        ), listOf(
            Reply("Iya, Bu. Nanti aku bawakan.", listOf(friend("ibu", 1)), listOf(
                them("Nah, begitu. Anak Ibu"),
                them("Salam buat Aira ya"))),
            Reply("Aku belum tahu sempat datang, Bu.", emptyList(), listOf(
                them("Usahakan ya, Nak"),
                them("Teman dari kecil itu nggak banyak. Dijaga baik-baik"))),
        )),

        // (19.00: the farewell at Kafe Lentera. 21.30: the farewell photo in the school group.)

        // You were invited but did not come.
        Beat("aira_d11b", "aira", on(Days.FAREWELL, 21, 30, all = setOf("undangan_pamit"), none = setOf("pamit_11")), listOf(
            them("tadi kamu nggak datang ya"),
            them("nggak apa-apa kok. aku ngerti, pasti ada urusan"),
            them("cuma tadi aku lihat ke pintu terus, tiap ada yang masuk"),
            them("Bima ngelawak terus, Kak Dita bawa kenang-kenangan dari anak TU. seru kok"),
            them("aku simpan satu potong kue buatmu, hehe"),
        ), listOf(
            Reply("Maaf banget, Aira. Aku nyesel nggak datang.", emptyList(), listOf(
                them("iya. jangan dipikirin terus"),
                them("masih ada beberapa hari lagi kok"))),
            Reply("Ada urusan mendadak tadi.", emptyList(), listOf(
                them("oh. iya"),
                them("ya sudah, istirahat ya"))),
        ), effects = listOf(love(-1))),

        // You came: Aira asks you to the station tomorrow. "tanya_tiket" keeps her from asking again
        // in the morning; a player who slept before 22.00 is asked then instead (aira_d12a).
        Beat("aira_d11a", "aira", on(Days.FAREWELL, 22, all = setOf("pamit_11")), listOf(
            them("sudah sampai rumah?"),
            them("makasih ya sudah datang tadi"),
            them("aku nggak nyangka bakal serame itu. aku hampir nangis pas Dita kasih kenang-kenangan, hehe"),
            them("besok sore aku ke stasiun, beli tiket"),
            them("rasanya kalau tiketnya sudah di tangan, semuanya jadi beneran"),
            them("temani aku, mau?"),
        ), listOf(
            Reply("Aku temani. Jam 4 ya?", listOf(flag("temani"), love(1)), listOf(
                them("iya, jam 4. ketemu di stasiun ya"),
                them("makasih. aku jadi nggak takut-takut amat"))),
            Reply("Maaf, aku ada kelas dan shift TU.", emptyList(), listOf(
                them("iya, nggak apa-apa"),
                them("semangat kuliahnya ya"))),
        ), effects = listOf(flag("tanya_tiket"))),

        // ------------------------------------------------ Day 12, Wednesday: the ticket

        // The lantern workshop in the park; the lantern comes back at the festival.
        Beat("dita_12", "dita", on(Days.TICKET, 8), listOf(
            them("Pagi, {nama}!"),
            them("Sanggar di Taman Kota lagi bagi rangka lentera gratis buat festival"),
            them("Rangkanya dari bambu, tinggal tempel kertas minyak"),
            them("Aku tiap tahun bikin satu. Tahun ini mau bikin pas istirahat siang, jam 1"),
            them("Ikut? Sekalian bikin lenteramu sendiri"),
        ), listOf(
            Reply("Ikut. Jam 1 di taman ya.", listOf(flag("janji_lentera")), listOf(
                them("Sip! Bawa spidol kalau ada"),
                them("Nanti kamu tulis harapan di lenteramu"))),
            Reply("Hari ini aku nggak sempat.", emptyList(), listOf(
                them("Oke, nggak apa-apa"),
                them("Semangat hari ini ya"))),
        )),

        // Aira asks about the station, if she has not asked last night.
        Beat("aira_d12a", "aira", on(Days.TICKET, 9, none = setOf("temani", "pamit_11", "tanya_tiket")), listOf(
            them("pagi"),
            them("sore ini aku ke stasiun, beli tiket ke Kota Pelabuhan"),
            them("jam 4. habis itu sudah nggak bisa mundur lagi, hehe"),
            them("temani aku, mau?"),
        ), listOf(
            Reply("Aku temani. Jam 4 ya?", listOf(flag("temani"), love(1)), listOf(
                them("iya, jam 4. ketemu di stasiun ya"),
                them("makasih. aku jadi nggak takut-takut amat"))),
            Reply("Maaf, aku ada kelas dan shift TU.", emptyList(), listOf(
                them("iya, nggak apa-apa"),
                them("semangat kuliahnya ya"))),
        ), effects = listOf(flag("tanya_tiket"))),

        // (13.00: the lanterns in the park. 16.00: the station, or Bima at the park.)

        Beat("bima_d12a", "bima", on(Days.TICKET, 20, all = setOf("stasiun_4")), listOf(
            them("Bro"),
            them("Gimana tadi di stasiun? Aira nangis nggak?"),
            them("Kalau kamu yang nangis, rahasiamu aman sama aku, wkwk"),
        ), listOf(
            Reply("Nggak nangis. Tapi hampir.", listOf(friend("bima", 1)), listOf(
                them("Wkwk sudah kuduga"),
                them("Aira itu kelihatan santai, padahal dari SD paling gampang terharu"),
                them("Tinggal dua hari, bro. Manfaatin"))),
            Reply("Aira tenang kok. Tiketnya sudah dibeli.", emptyList(), listOf(
                them("Syukurlah"),
                them("Jumat malam festival. Kamu datang kan? Nggak usah dijawab, pasti datang wkwk"))),
        )),

        Beat("ibu_d12a", "ibu", on(Days.TICKET, 21), listOf(
            them("Nak, belum tidur?"),
            them("Ibu tadi bikin kue nastar. Sudah Ibu bungkus satu toples buat Aira"),
            them("Besok pagi Ibu titip ke tetangga yang mau ke kotamu"),
            them("Kasih ke Aira ya. Buat bekal di kereta"),
            them("Bilang, Ibu doakan dia betah di sana"),
        ), listOf(
            Reply("Makasih, Bu. Aira pasti senang.", listOf(friend("ibu", 1)), listOf(
                them("Selai nanasnya bikinan Ibu sendiri lho"),
                them("Kamu juga kebagian. Ibu sisihkan satu toples kecil"))),
            Reply("Iya, Bu. Nanti aku kasih.", emptyList(), listOf(
                them("Jangan dimakan di jalan ya, Nak"))),
        )),

        // ------------------------------------------------ Day 13, Thursday: the eve

        Beat("aira_sarapan", "aira", on(Days.EVE, 7), listOf(
            them("pagi... sudah bangun?"),
            them("dapur rumahku sudah kosong. pancinya sudah masuk kardus semua"),
            them("nggak ada yang bisa dipakai masak, hehe"),
            them("sarapan terakhir di Warung Bu Sri yuk?"),
            them("kayak dulu sebelum berangkat sekolah"),
        ), listOf(
            Reply("Ayo. Aku ke sana sekarang.", listOf(flag("janji_sarapan"), love(1)), listOf(
                them("yeay"),
                them("nasi goreng telur ceplok, jangan lupa"),
                them("aku jalan duluan ya"))),
            Reply("Maaf, pagi ini aku nggak bisa.", emptyList(), listOf(
                them("oke, nggak apa-apa"),
                them("aku bungkus satu buat di jalan aja"))),
        )),

        // (08.00: breakfast at Warung Bu Sri.)

        Beat("aira_d13a", "aira", on(Days.EVE, 12), listOf(
            them("truknya baru berangkat"),
            them("kardus terakhir sudah naik. tadi aku lihatin sampai belok di ujung gang"),
            them("sekarang rumahku isinya cuma satu koper, satu kasur lipat, sama aku, hehe"),
            them("tinggal satu koper. dan satu malam lagi"),
        ), listOf(
            Reply("Kamu nggak sendirian kok.", emptyList(), listOf(
                them("iya. aku tahu"),
                them("makanya dari tadi aku chat kamu terus, hehe"))),
            Reply("Cepat juga ya, dua minggu.", emptyList(), listOf(
                them("iya. kayak baru kemarin kita duduk di bukit"),
                them("padahal itu sudah dua minggu lalu"))),
        )),

        // Aira's memory book; your sentence comes back at the festival.
        Beat("aira_buku", "aira", on(Days.EVE, 17), listOf(
            them("{nama}, aku mau minta tolong"),
            them("aku punya buku kenangan. sampulnya biru, dari kelas enam"),
            them("teman-teman sudah nulis di situ. Bima nulis setengah halaman, isinya ledekan semua, hehe"),
            them("Sekar juga nitip lewat chat, nanti aku salin"),
            them("kamu mau tulis apa? satu kalimat aja"),
        ), listOf(
            Reply("Terima kasih sudah jadi bagian terbaik masa kecilku.", listOf(love(1), flag("pesan_buku")), listOf(
                them("..."),
                them("curang"),
                them("aku jadi nangis beneran. aku tulis pakai tinta paling bagus"))),
            Reply("Jaga dirimu di sana ya.", emptyList(), listOf(
                them("iya. kamu juga ya"),
                them("aku tulis di halaman terakhir"))),
        )),

        // Dita tells you about the offer she let pass by not answering in time.
        Beat("dita_d13a", "dita", on(Days.EVE, 18), listOf(
            them("Besok festival ya. Apa pun yang mau kamu bilang ke Aira, bilang."),
            them("Maaf kalau aku sok tahu"),
            them("Aku cuma nggak mau kamu ngulang kesalahanku"),
        ), listOf(
            Reply("Kamu nggak sok tahu kok. Cerita aja.", listOf(friend("dita", 1)), listOf(
                them("Makasih. Bentar ya, aku ketik dulu"))),
            Reply("Kesalahan apa, Kak?", emptyList(), listOf(
                them("Ceritanya agak panjang. Bentar ya"))),
        )),
        Beat("dita_d13b", "dita", on(Days.EVE, 18, after = "dita_d13a"), listOf(
            them("Tahun lalu, waktu aku masih maba, Pak Harun nawarin aku ikut pertukaran ke Universitas Pelabuhan"),
            them("Aku senang banget. Tapi aku juga takut, jadi aku bilang \"nanti aku pikirkan\""),
            them("Balasannya sudah aku tulis di surel. Tinggal kirim. Tapi aku simpan di draf"),
            them("Seminggu kemudian kuotanya diisi orang lain. Drafnya masih ada sampai sekarang"),
            them("Jadi, jangan sampai cuma jadi draf yang nggak pernah terkirim"),
        ), listOf(
            Reply("Makasih, Kak. Besok aku bilang.", listOf(friend("dita", 1)), listOf(
                them("Nah. Aku pegang ya"),
                them("Aku sama lenteraku yang miring ikut doain dari bukit"))),
            Reply("Aku masih takut salah ngomong.", emptyList(), listOf(
                them("Wajar kok"),
                them("Tapi salah ngomong masih lebih baik daripada nggak ngomong sama sekali"))),
        )),

        // (19.00: the school group writes to Aira. 21.30: Aira calls, the last night.)

        // ------------------------------------------------ Day 14, Friday: the full moon

        Beat("aira_d14a", "aira", on(World.LAST_DAY, 8), listOf(
            them("{nama}"),
            them("Hari ini purnama"),
            them("semalam bulannya sudah hampir bulat. aku lihatin dari jendela sampai ketiduran, hehe"),
            them("festival mulai jam 7 malam di Bukit Senja"),
            them("di bangku kita ya. aku tunggu"),
        ), listOf(
            Reply("Aku pasti datang.", emptyList(), listOf(
                them("janji ya"),
                them("jangan telat kayak biasanya, hehe"))),
            Reply("Sampai nanti malam.", emptyList(), listOf(
                them("sampai nanti malam"),
                them("aku bawa kamera. langitnya harus difoto"))),
        )),

        // (09.00: Pak Harun closes the office at 15.00, in the office group.)

        Beat("ibu_d14a", "ibu", on(World.LAST_DAY, 10), listOf(
            them("Nak, Ibu dengar dari tetangga"),
            them("Katanya Aira berangkat besok pagi ya?"),
            them("Ibu nggak mau ikut campur. Tapi Ibu kenal kamu"),
            them("Kalau ada yang mau disampaikan, sampaikan. Ibu dukung kamu."),
        ), listOf(
            Reply("Makasih, Bu. Doakan aku ya.", listOf(friend("ibu", 1)), listOf(
                them("Selalu, Nak"),
                them("Pakai jaket nanti malam. Di bukit dingin"))),
            Reply("Iya, Bu. Aku pikirkan.", emptyList(), listOf(
                them("Jangan kelamaan mikir"),
                them("Kesempatan itu nggak menunggu, Nak"))),
        )),

        Beat("bima_d14a", "bima", on(World.LAST_DAY, 10, 30, all = setOf("dukungan_bima")), listOf(
            them("Bro, kabar penting"),
            them("Sepupuku sudah beresin kamarnya di Kota Pelabuhan. Jendelanya ngadep laut katanya"),
            them("Kapan pun kamu siap, tinggal datang"),
            them("Tinggal kamu yang ngomong ke Aira malam ini"),
            them("Jangan cemen"),
        ), listOf(
            Reply("Makasih, Bim. Aku nggak akan cemen.", listOf(friend("bima", 1)), listOf(
                them("NAH ITU"),
                them("Nanti malam aku berdiri di belakangmu. Kalau kamu gemetar, aku tepuk punggungmu, wkwk"))),
            Reply("Aku masih deg-degan, Bim.", emptyList(), listOf(
                them("Wajar, bro. Aku juga deg-degan pas seleksi"),
                them("Tapi akhirnya bolanya aku tendang juga. Sekarang giliranmu"))),
        )),

        Beat("dita_d14a", "dita", on(World.LAST_DAY, 11, all = setOf("rekomendasi")), listOf(
            them("{nama}! Barusan Pak Harun bilang ke aku"),
            them("Rekomendasimu sudah beliau kirim ke Universitas Pelabuhan"),
            them("Katanya, \"Yang ini bisa dipercaya.\" Pak Harun jarang ngomong gitu, lho"),
            them("Aku ikut senang banget"),
        ), listOf(
            Reply("Makasih, Kak. Kakak juga bantu banyak.", listOf(friend("dita", 1)), listOf(
                them("Ah, aku cuma kasih info"),
                them("Sisanya kamu yang kerjakan. Sana, bilang ke Aira nanti malam"))),
            Reply("Wah, aku masih nggak percaya.", emptyList(), listOf(
                them("Percaya aja"),
                them("Yang ini bukan draf. Sudah terkirim, hehe"))),
        )),

        // (17.00: "Sampai ketemu di bukit" in the school group. 19.00: the festival.)
    )
}
