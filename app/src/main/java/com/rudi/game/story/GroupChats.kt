package com.rudi.game.story

/** The two group chats: Tim Administrasi (Pak Harun, Dita, Yoga) and Anak Tunas Senja (Aira, Bima, Sekar). */
object GroupChats {
    val beats: List<Beat> by lazy { listOf(

        // Day 2, Sunday: Bima makes the old classmates' group
        Beat("gs_d2a", "grup_sd", Cond(dayFrom = 2, dayTo = 2, from = 21 * 60), listOf(
            Msg(false, "WOI ANAK TUNAS SENJA, BERKUMPUL!", from = "bima"),
            Msg(false, "Grup ini aku bikin biar reuni beneran, bukan cuma wacana wkwk", from = "bima"),
            Msg(false, "hahaha bima masih sama aja", from = "aira"),
            Msg(false, "Haloo! Ini Sekar, masih ingat kan? Yang dulu duduk di belakang {nama}", from = "sekar"),
            Msg(false, "Aku nyapa dari Kota Pelabuhan, udah tiga tahun tinggal di sini", from = "sekar"),
            Msg(false, "Eh kalian ingat Bu Ratna nggak? Yang tiap mau pulang nyuruh kita nyanyi dulu", from = "bima"),
            Msg(false, "Ingat banget. Kamu yang selalu fals, Bim", from = "sekar"),
            Msg(false, "Fitnah. Suaraku cuma terlalu maju buat zamannya", from = "bima"),
        ), listOf(
            Reply("Katanya Bu Ratna masih ngajar. Kangen juga.", listOf(friend("bima", 1)), listOf(
                Msg(false, "iya! aku pengin mampir ke sd kita, hehe", from = "aira"),
                Msg(false, "Titip salam buat beliau ya kalau ketemu", from = "sekar"),
                Msg(false, "Oh iya, Forum Warga di Web lagi rame ngomongin festival lentera. Cek deh, katanya tahun ini paling besar", from = "bima"))),
            Reply("Wkwk, Bima emang fals dari dulu.", emptyList(), listOf(
                Msg(false, "{nama} juga ikut-ikutan?? Grup ini isinya pengkhianat semua", from = "bima"),
                Msg(false, "hahaha", from = "aira"),
                Msg(false, "Udah ah. Btw Forum Warga di Web lagi rame ngomongin festival lentera. Cek deh", from = "bima"))),
        ), effects = listOf(unlock("contact:grup_sd"), unlock("app:web"))),

        // Day 3, Monday: Dita adds you to the office group
        Beat("gk_d3a", "grup_kantor", Cond(dayFrom = 3, dayTo = 3, from = 8 * 60 + 10, all = setOf("kenal_dita")), listOf(
            Msg(false, "Teman-teman, aku tambahkan {nama} ke grup ya. Mulai hari ini satu tim sama kita.", from = "dita"),
            Msg(false, "Selamat datang di Tim TU Fakultas, {nama}. Semoga betah, dan kuliahnya tetap nomor satu.", from = "harun"),
            Msg(false, "Grup ini kita gunakan untuk pengumuman dan koordinasi. Tugas tetap saya kirim lewat surel.", from = "harun"),
            Msg(false, "Selamat datang! Aku Yoga, IT. Kalau printer macet, panggil aku", from = "yoga"),
            Msg(false, "Abis itu kita berdoa bareng. Aku juga cuma bisa itu wkwk", from = "yoga"),
            Msg(false, "Yoga, bukankah printernya sudah diperbaiki minggu lalu?", from = "harun"),
            Msg(false, "Sudah Pak. Diperbaiki, lalu macet lagi, lalu diperbaikki lagi", from = "yoga"),
            Msg(false, "Pokoknya kertasnya dikipas dulu sebelum dimasukin, {nama}. Rahasia ruang TU.", from = "dita"),
        ), listOf(
            Reply("Salam kenal semua, mohon bimbingannya.", listOf(friend("harun", 1)), listOf(
                Msg(false, "Terima kasih, {nama}. Format laporan mingguan saya kirim lewat surel pagi ini.", from = "harun"),
                Msg(false, "formal bgt, aman, Pak Harun suka yang begini", from = "yoga"))),
            Reply("Siap, rahasia kertasnya aku hafalin.", listOf(friend("dita", 1)), listOf(
                Msg(false, "Nah ini baru anggota tim sejati", from = "yoga"),
                Msg(false, "Hehe. Selamat datang, {nama}!", from = "dita"),
                Msg(false, "Selamat bekerja dan selamat kuliah, semuanya.", from = "harun"))),
        ), effects = listOf(unlock("contact:grup_kantor"))),

        // Day 4, Tuesday: the meeting tomorrow, and the swing at the old school
        Beat("gk_d4a", "grup_kantor", Cond(dayFrom = 4, dayTo = 4, from = 10 * 60, all = setOf("bantu_dita")), listOf(
            Msg(false, "Selamat pagi, semua. Besok pukul 09.00 kita rapat presentasi di ruang rapat.", from = "harun"),
            Msg(false, "Terima kasih kepada Dita dan {nama} yang bersedia menyiapkan materinya.", from = "harun"),
            Msg(false, "Siap, Pak. Nanti sore kami rapikan slidenya.", from = "dita"),
            Msg(false, "Proyektor udah aku cek, nyala. Remote-nya yang ilang", from = "yoga"),
            Msg(false, "Remote-nya ada di laci meja saya, Yoga. Kamu sendiri yang menaruhnya di sana minggu lalu.", from = "harun"),
            Msg(false, "Oh iya. Maaf Pak, ingatan saya lagi dalam pemeliharaan", from = "yoga"),
        ), listOf(
            Reply("Siap, Pak. Kami siapkan sebaik mungkin.", listOf(friend("harun", 1)), listOf(
                Msg(false, "Baik. Saya percaya kalian berdua.", from = "harun"),
                Msg(false, "Semangat, {nama}! Nanti sore jam 4 kita kerjain ya.", from = "dita"))),
            Reply("Kalau remote-nya hilang lagi, aku ganti slide manual.", listOf(friend("dita", 1)), listOf(
                Msg(false, "deal. kamu jadi remote manusia", from = "yoga"),
                Msg(false, "Hahaha. Jangan, nanti kamu capek bolak-balik.", from = "dita"))),
        )),
        Beat("gk_d4b", "grup_kantor", Cond(dayFrom = 4, dayTo = 4, from = 10 * 60, none = setOf("bantu_dita")), listOf(
            Msg(false, "Selamat pagi, semua. Besok pukul 09.00 kita rapat presentasi di ruang rapat.", from = "harun"),
            Msg(false, "Dita akan mempresentasikan materinya. Yang lain mohon hadir tepat waktu.", from = "harun"),
            Msg(false, "Siap, Pak. Aku kerjain sendiri, aman kok.", from = "dita"),
            Msg(false, "Dita presentasi sendirian, kami bantu doa", from = "yoga"),
            Msg(false, "Bantuan doa diterima, Yoga, tetapi pastikan proyektornya juga menyala.", from = "harun"),
            Msg(false, "Siap Pak, proyektor sama doa dua-duanya", from = "yoga"),
        ), listOf(
            Reply("Semangat, Dita! Kabari kalau butuh sesuatu.", listOf(friend("dita", 1)), listOf(
                Msg(false, "Makasih, {nama}. Nanti aku kabari ya.", from = "dita"))),
            Reply("Siap, Pak. Saya hadir besok.", emptyList(), listOf(
                Msg(false, "Terima kasih.", from = "harun"))),
        )),
        Beat("gs_d4a", "grup_sd", Cond(dayFrom = 4, dayTo = 4, from = 15 * 60 + 30, all = setOf("sekolah_4")), listOf(
            Msg(false, "tadi aku sama {nama} mampir ke sd kita", from = "aira"),
            Msg(false, "ayunannya masih ada!! catnya aja yang ganti", from = "aira"),
            Msg(false, "SERIUS? Yang rantainya bunyi ngik-ngik itu?", from = "sekar"),
            Msg(false, "Ayunan itu saksi aku jatuh pas kelas tiga", from = "bima"),
            Msg(false, "Kamu jatuh karena sok berdiri di ayunan, Bim. Aku lihat sendiri", from = "sekar"),
            Msg(false, "Itu namanya latihan keseimbangan, Kar", from = "bima"),
            Msg(false, "hahaha kalian berdua masih sama aja", from = "aira"),
            Msg(false, "bu ratna nitip salam buat semua, hehe", from = "aira"),
        ), listOf(
            Reply("Bu Ratna masih hafal nama kita semua, lho.", emptyList(), listOf(
                Msg(false, "Ya ampun, aku jadi pengin pulang", from = "sekar"),
                Msg(false, "Pasti namaku yang paling diingat. Murid terfavorit", from = "bima"),
                Msg(false, "murid paling sering disetrap maksudnya, hehe", from = "aira"))),
            Reply("Bim, ayunannya sekarang lebih tinggi. Mau coba berdiri lagi?", listOf(friend("bima", 1)), listOf(
                Msg(false, "Tantangan diterima. Lain kali aku buktiin wkwk", from = "bima"),
                Msg(false, "Aku mau lihat. Rekam ya, {nama}", from = "sekar"))),
        )),

        // Day 5, Wednesday: after the presentation meeting
        Beat("gk_d5a", "grup_kantor", Cond(dayFrom = 5, dayTo = 5, from = 10 * 60 + 30, all = setOf("presentasi")), listOf(
            Msg(false, "Terima kasih untuk presentasi tadi pagi. Materinya jelas dan tertata.", from = "harun"),
            Msg(false, "Dita dan {nama}, kerja yang baik.", from = "harun"),
            Msg(false, "Makasih, Pak! {nama} yang bikin grafiknya rapi.", from = "dita"),
            Msg(false, "Grafiknya bagus bgt, aku sampe ngerti. Itu prestasi", from = "yoga"),
            Msg(false, "Itu pujian yang aneh, Yoga, tetapi saya rasa maksudmu baik.", from = "harun"),
            Msg(false, "Jangan lupa, laporan mingguan tetap saya tunggu sebelum malam ini.", from = "harun"),
        ), listOf(
            Reply("Terima kasih, Pak. Laporannya juga saya selesaikan hari ini.", listOf(friend("harun", 1)), listOf(
                Msg(false, "Baik. Saya tunggu.", from = "harun"))),
            Reply("Makasih, Kak Dita. Kerja bareng Kakak enak.", listOf(friend("dita", 1)), listOf(
                Msg(false, "Sama-sama! Tim kita keren, hehe.", from = "dita"),
                Msg(false, "aku juga tim kan? kan?", from = "yoga"))),
        )),
        Beat("gk_d5b", "grup_kantor", Cond(dayFrom = 5, dayTo = 5, from = 10 * 60 + 30, none = setOf("presentasi")), listOf(
            Msg(false, "Selamat pagi. Rapat tadi berjalan baik. Terima kasih, Dita.", from = "harun"),
            Msg(false, "Saya ingatkan sekali lagi: laporan mingguan paling lambat malam ini.", from = "harun"),
            Msg(false, "Laporan IT: printer sehat, semangat tim juga sehat", from = "yoga"),
            Msg(false, "Laporan IT tidak termasuk laporan mingguan, Yoga. Tetapi terima kasih.", from = "harun"),
            Msg(false, "Kalau ada yang bingung formatnya, tanya aku aja ya.", from = "dita"),
        ), listOf(
            Reply("Siap, Pak. Sedang saya kerjakan.", emptyList(), listOf(
                Msg(false, "Baik.", from = "harun"))),
            Reply("Dita, nanti aku tanya soal formatnya ya.", listOf(friend("dita", 1)), listOf(
                Msg(false, "Boleh! Aku di meja kok.", from = "dita"))),
        )),

        // Day 6, Thursday: Bima's day off
        Beat("gs_d6a", "grup_sd", Cond(dayFrom = 6, dayTo = 6, from = 19 * 60), listOf(
            Msg(false, "PENGUMUMAN. Skor tertinggi game balap hari ini: punya Bima.", from = "bima"),
            Msg(false, "Libur seharian nggak sia-sia wkwk", from = "bima"),
            Msg(false, "Berapa skornya?", from = "sekar"),
            Msg(false, "Rahasia negara. Pokoknya tinggi banget", from = "bima"),
            Msg(false, "Aku main game itu tiap pulang kuliah, Bim. Ayo adu malam ini", from = "sekar"),
            Msg(false, "Eh. Kayaknya sinyal di rumahku lagi jelek nih", from = "bima"),
            Msg(false, "hahaha bima kabur", from = "aira"),
            Msg(false, "aku jadi penonton aja ya, hehe", from = "aira"),
        ), listOf(
            Reply("Aku ikut adu juga, Bim. Jangan kabur.", listOf(friend("bima", 1)), listOf(
                Msg(false, "Wah dikeroyok. Oke, jam 9. Yang kalah traktir es kelapa", from = "bima"),
                Msg(false, "Deal!", from = "sekar"))),
            Reply("Aku pegang Sekar.", emptyList(), listOf(
                Msg(false, "Nah. {nama} paham", from = "sekar"),
                Msg(false, "Kalian kompak banget ngejatuhin aku wkwk", from = "bima"))),
        )),

        // Day 7, Friday: rain
        Beat("gk_d7a", "grup_kantor", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN, from = 7 * 60 + 45), listOf(
            Msg(false, "Selamat pagi. Hujan sejak subuh, mohon semua berhati-hati di jalan.", from = "harun"),
            Msg(false, "Yang terhalang genangan boleh datang terlambat. Kabari saya lebih dulu.", from = "harun"),
            Msg(false, "Laporan lapangan dari parkiran: air sudah semata kaki", from = "yoga"),
            Msg(false, "Motor pak satpam aman. Sandal saya hanyut satu", from = "yoga"),
            Msg(false, "Yoga, kamu ke kampus memakai sandal?", from = "harun"),
            Msg(false, "Sepatunya di tas Pak. Strategi musim hujan", from = "yoga"),
            Msg(false, "{nama}, lewat jalan belakang pasar aja, lebih tinggi.", from = "dita"),
        ), listOf(
            Reply("Makasih infonya. Aku jalan pelan-pelan.", emptyList(), listOf(
                Msg(false, "Baik. Hati-hati.", from = "harun"))),
            Reply("Semoga sandalnya ketemu, Ga.", emptyList(), listOf(
                Msg(false, "Kalau ketemu aku kabari grup. Ini berita besar", from = "yoga"),
                Msg(false, "Hahaha.", from = "dita"))),
        )),

        // Day 9, Sunday: Sekar offers to meet Aira at the station
        Beat("gs_d9a", "grup_sd", Cond(dayFrom = Days.LIST, dayTo = Days.LIST, from = 11 * 60), listOf(
            Msg(false, "Aira, kata Bima kamu mau pindah ke Kota Pelabuhan?", from = "sekar"),
            Msg(false, "iya, hehe. habis festival lentera", from = "aira"),
            Msg(false, "jujur aku agak takut. nggak kenal siapa-siapa di sana", from = "aira"),
            Msg(false, "Hei, sekarang kenal dong. Ada aku", from = "sekar"),
            Msg(false, "Nanti aku jemput di stasiun ya. Hari pertama aku temenin keliling: pasar ikan, kampus barumu, warung bakso dekat dermaga", from = "sekar"),
            Msg(false, "beneran?? sekar makasih banget", from = "aira"),
            Msg(false, "rasanya lega banget, serius", from = "aira"),
            Msg(false, "Kar, aku juga dijemput ya kalau main di sana. Kiper juga butuh dijemput", from = "bima"),
            Msg(false, "Kamu jalan kaki aja, Bim. Sekalian latihan", from = "sekar"),
        ), listOf(
            Reply("Makasih, Sekar. Aku jadi tenang Aira ada yang nemenin.", listOf(love(1)), listOf(
                Msg(false, "hehe makasih juga, {nama}", from = "aira"),
                Msg(false, "Tenang aja. Kotanya baik kok, cuma anginnya kencang", from = "sekar"))),
            Reply("Bim, kamu fokus seleksi dulu.", listOf(friend("bima", 1)), listOf(
                Msg(false, "Iya iya. Doain ya, semua", from = "bima"),
                Msg(false, "Pasti, Bim", from = "sekar"))),
        )),

        // Day 10, Monday: the office lanterns, Bima's second trial
        Beat("gk_d10a", "grup_kantor", Cond(dayFrom = Days.TRIAL, dayTo = Days.TRIAL, from = 9 * 60), listOf(
            Msg(false, "Halo tim! Mohon perhatian, kali ini bukan soal printer", from = "yoga"),
            Msg(false, "Kayak tiap tahun, anak-anak TU nerbangin lentera bareng di festival. Iuran 10 ribu per orang ya, buat kertas sama lilin", from = "yoga"),
            Msg(false, "Benar. Ini tradisi fakultas sejak lama. Tidak wajib, tetapi selalu menyenangkan.", from = "harun"),
            Msg(false, "Aku udah kirim ke Yoga ya. Tahun ini aku yang bikin rangkanya.", from = "dita"),
            Msg(false, "Dita lunas. Pak Harun?", from = "yoga"),
            Msg(false, "Sudah saya titipkan tadi pagi di mejamu, Yoga. Di dalam amplop cokelat.", from = "harun"),
            Msg(false, "Oh itu amplop iuran. Saya kira undangan nikahan", from = "yoga"),
        ), listOf(
            Reply("Aku ikut. Aku kirim sekarang ya.", listOf(Effect.Money(-10_000, "Iuran lentera TU"), friend("dita", 1)), listOf(
                Msg(false, "Mantap, lunas! Namamu aku tulis di lentera TU", from = "yoga"),
                Msg(false, "Yeay, lenteranya bakal lengkap.", from = "dita"))),
            Reply("Nanti ya, Ga.", emptyList(), listOf(
                Msg(false, "Siap, aku catat. Jangan lupa, nanti aku tagih pakai stiker", from = "yoga"))),
        )),
        Beat("gs_d10a", "grup_sd", Cond(dayFrom = Days.TRIAL, dayTo = Days.TRIAL, from = 14 * 60 + 30, all = setOf("hibur_bima")), listOf(
            Msg(false, "bima! hari ini seleksi ulangnya kan?", from = "aira"),
            Msg(false, "Iya. Jam 4 di Lapangan Kota. Tanganku udah dingin dari pagi", from = "bima"),
            Msg(false, "Semangat, Bim! Aku nonton dari jauh lewat doa", from = "sekar"),
            Msg(false, "kamu pasti bisa. kiper paling berani yang aku kenal", from = "aira"),
            Msg(false, "{nama} juga datang kok, mau bantu aku latihan penalti", from = "bima"),
            Msg(false, "Tuh kan, ada suporter resmi", from = "sekar"),
            Msg(false, "Wkwk. Oke. Kali ini aku nggak mau nyesel", from = "bima"),
        ), listOf(
            Reply("Aku datang jam 4. Jangan telat ya.", listOf(friend("bima", 1)), listOf(
                Msg(false, "Siap bro. Kalau lolos aku traktir es kelapa", from = "bima"),
                Msg(false, "aku tagih juga, hehe", from = "aira"))),
            Reply("Tarik napas, Bim. Main kayak biasa aja.", emptyList(), listOf(
                Msg(false, "Iya. Kayak main di taman tiap Minggu", from = "bima"),
                Msg(false, "Nah, itu", from = "sekar"))),
        )),
        Beat("gs_d10b", "grup_sd", Cond(dayFrom = Days.TRIAL, dayTo = Days.TRIAL, from = 14 * 60 + 30, none = setOf("hibur_bima")), listOf(
            Msg(false, "Bim, katanya ada seleksi ulang hari ini?", from = "sekar"),
            Msg(false, "Ada sih. Tapi aku skip tahun ini", from = "bima"),
            Msg(false, "Lagi nggak mood. Tahun depan aja wkwk", from = "bima"),
            Msg(false, "yakin, bim?", from = "aira"),
            Msg(false, "Yakin. Udah, jangan dibahas ya. Mending bahas festival", from = "bima"),
        ), listOf(
            Reply("Kalau berubah pikiran, kabari ya.", listOf(friend("bima", 1)), listOf(
                Msg(false, "Iya, makasih bro", from = "bima"))),
            Reply("Oke, Bim.", emptyList(), listOf(
                Msg(false, "Kami tetap dukung kamu, Bim", from = "sekar"))),
        )),

        // Day 11, Tuesday: Bima's result and the farewell evening
        Beat("gs_d11a", "grup_sd", Cond(dayFrom = Days.FAREWELL, dayTo = Days.FAREWELL, from = 9 * 60, all = setOf("bima_lolos")), listOf(
            Msg(false, "ANAK TUNAS SENJA, AKU LOLOS SELEKSI ULANG!!!", from = "bima"),
            Msg(false, "BIMAAA! Selamat!!", from = "sekar"),
            Msg(false, "aaa selamat bima!! aku ikut seneng banget", from = "aira"),
            Msg(false, "Kemarin {nama} nemenin aku latihan penalti sampai magrib. Ini lolos berdua sebenernya", from = "bima"),
            Msg(false, "Kalau tim kota main di Kota Pelabuhan, aku sama Aira jadi suporter", from = "sekar"),
            Msg(false, "iya! aku bawa spanduk, hehe", from = "aira"),
            Msg(false, "Jangan spanduk, nanti aku grogi wkwk", from = "bima"),
        ), listOf(
            Reply("Selamat, Bim! Kamu pantas dapat ini.", listOf(friend("bima", 1)), listOf(
                Msg(false, "Makasih bro. Serius, makasih", from = "bima"),
                Msg(false, "nanti malam rayain sekalian di pamitanku ya", from = "aira"))),
            Reply("Es kelapanya jangan lupa.", emptyList(), listOf(
                Msg(false, "Iya iya, nanti malam di kafe aku traktir wkwk", from = "bima"),
                Msg(false, "Aku titip satu, kirim ke Kota Pelabuhan", from = "sekar"))),
        )),
        Beat("gs_d11c", "grup_sd", Cond(dayFrom = Days.FAREWELL, dayTo = Days.FAREWELL, from = 9 * 60, all = setOf("hibur_bima"), none = setOf("bima_lolos")), listOf(
            Msg(false, "Bim, gimana seleksinya kemarin?", from = "sekar"),
            Msg(false, "Belum rezeki, Kar wkwk", from = "bima"),
            Msg(false, "Penaltinya kebobolan semua. Kayaknya gawangnya kegedean", from = "bima"),
            Msg(false, "Bim. Gawangnya ukuran standar", from = "sekar"),
            Msg(false, "Tapi aku bangga kamu tetap datang. Itu nggak gampang", from = "sekar"),
            Msg(false, "iya, kamu keren udah berani coba lagi", from = "aira"),
            Msg(false, "Makasih ya. Tahun depan aku balik lagi, lebih siap", from = "bima"),
        ), listOf(
            Reply("Tahun depan aku temenin latihan dari awal.", listOf(friend("bima", 1)), listOf(
                Msg(false, "Pegang omonganmu ya wkwk", from = "bima"),
                Msg(false, "Aku saksinya", from = "sekar"))),
            Reply("Maaf ya, Bim, kemarin aku nggak bisa datang.", emptyList(), listOf(
                Msg(false, "Santai bro. Kamu udah nyemangatin aku di telepon, itu udah banyak", from = "bima"))),
        )),
        Beat("gs_d11b", "grup_sd", Cond(dayFrom = Days.FAREWELL, dayTo = Days.FAREWELL, from = 21 * 60 + 30, all = setOf("pamit_11")), listOf(
            Msg(false, "ini foto pamitan tadi, hehe. makasih semua udah datang", from = "aira"),
            Msg(false, "Kenapa mukaku merem di semua foto", from = "bima"),
            Msg(false, "itu ciri khas kamu, bim", from = "aira"),
            Msg(false, "Ya ampun, kalian di Kafe Lentera ya? Aku pengin banget ada di situ", from = "sekar"),
            Msg(false, "Rasanya kayak lihat kelas lima lagi, cuma sekarang lebih tinggi semua", from = "sekar"),
            Msg(false, "nanti di sana kita foto berdua ya, sekar", from = "aira"),
            Msg(false, "Janji. Foto pertama di peron", from = "sekar"),
        ), listOf(
            Reply("Lain kali kita foto berempat, Sekar.", emptyList(), listOf(
                Msg(false, "Harus! Pas Aira pulang ke sini, kita kumpul", from = "sekar"),
                Msg(false, "Aku pastiin nggak merem", from = "bima"))),
            Reply("Bima merem pun tetap fotogenik kok.", listOf(friend("bima", 1)), listOf(
                Msg(false, "Akhirnya ada yang ngerti seni", from = "bima"),
                Msg(false, "hahaha", from = "aira"))),
        )),

        // Day 13, Thursday: everyone writes to Aira
        Beat("gs_d13a", "grup_sd", Cond(dayFrom = Days.EVE, dayTo = Days.EVE, from = 19 * 60), listOf(
            Msg(false, "Aira, lusa aku tunggu di peron ya. Kabari keretanya jam berapa", from = "sekar"),
            Msg(false, "kereta pagi, sampai sana jam 11 katanya", from = "aira"),
            Msg(false, "Siap. Aku bawa papan nama biar kayak artis, hihi", from = "sekar"),
            Msg(false, "Aira, jaga diri di sana. Kalau ada apa-apa, bilang. Aku langsung berangkat", from = "bima"),
            Msg(false, "Naik bus sih, tapi tetap berangkat", from = "bima"),
            Msg(false, "hahaha makasih, bim", from = "aira"),
            Msg(false, "Semua, tulis sesuatu buat Aira dong. Biar dibaca di kereta", from = "sekar"),
        ), listOf(
            Reply("Aira, kamu berani kok. Kota Pelabuhan beruntung kedatangan kamu.", listOf(love(1)), listOf(
                Msg(false, "{nama}... aku simpan ini ya", from = "aira"),
                Msg(false, "nanti aku baca lagi di kereta, hehe", from = "aira"))),
            Reply("Jangan lupa makan bakso dekat dermaga sama Sekar.", emptyList(), listOf(
                Msg(false, "hehe pasti", from = "aira"),
                Msg(false, "Itu udah masuk jadwal hari pertama", from = "sekar"))),
        )),

        // Day 14, Friday: the full moon
        Beat("gk_d14a", "grup_kantor", Cond(dayFrom = World.LAST_DAY, dayTo = World.LAST_DAY, from = 9 * 60), listOf(
            Msg(false, "Selamat pagi. Hari ini kuliah dan ruang TU selesai pukul 15.00 untuk Festival Lentera.", from = "harun"),
            Msg(false, "Silakan selesaikan pekerjaan yang mendesak sebelum itu. Sisanya bisa menunggu hari Senin.", from = "harun"),
            Msg(false, "Lentera TU udah jadi! Dita yang bikin, aku yang nempel nama", from = "yoga"),
            Msg(false, "Nama kita semua ada di situ. Nanti kita terbangkan bareng di bukit ya.", from = "dita"),
            Msg(false, "Pak Harun ikut nerbangin kan Pak?", from = "yoga"),
            Msg(false, "Tentu. Sejak saya pindah ke kota ini, belum sekali pun saya melewatkannya.", from = "harun"),
        ), listOf(
            Reply("Terima kasih, Pak. Sampai ketemu di bukit.", listOf(friend("harun", 1)), listOf(
                Msg(false, "Sampai nanti malam. Selamat menikmati festival.", from = "harun"))),
            Reply("Dita, makasih udah bikin lenteranya.", listOf(friend("dita", 1)), listOf(
                Msg(false, "Sama-sama! Sampai ketemu di bukit, {nama}.", from = "dita"),
                Msg(false, "aku jg dong dimakasihin, aku yg nempel nama", from = "yoga"))),
        )),
        Beat("gs_d14a", "grup_sd", Cond(dayFrom = World.LAST_DAY, dayTo = World.LAST_DAY, from = 17 * 60), listOf(
            Msg(false, "Sampai ketemu di bukit, semua!", from = "bima"),
            Msg(false, "sampai ketemu di bukit", from = "aira"),
            Msg(false, "aku bawa kamera, hehe", from = "aira"),
            Msg(false, "Kirim foto lenteranya ya. Yang banyak!", from = "sekar"),
            Msg(false, "Dari sini aku juga bisa lihat bulannya. Bulan yang sama, hihi", from = "sekar"),
            Msg(false, "Siap. Aku kirim seratus foto, sembilan puluhnya burem wkwk", from = "bima"),
        ), listOf(
            Reply("Nanti aku kirim foto lentera paling tinggi buat kamu, Sekar.", listOf(Effect.Note("Janji: foto lentera untuk Sekar", "Kirim foto lentera dari Bukit Senja ke grup Anak Tunas Senja, lewat tombol Foto di chat grup.")), listOf(
                Msg(false, "Makasih! Aku tunggu ya", from = "sekar"),
                Msg(false, "jangan lupa fotoin langitnya juga, hehe", from = "aira"))),
            Reply("Sampai ketemu, semua.", emptyList(), listOf(
                Msg(false, "sampai nanti, {nama}", from = "aira"))),
        )),
    ) + later }

    private fun g(who: String, text: String) = Msg(false, text, from = who)
    private val LIFE = setOf(Life.DONE)

    /**
     * After Bab 1 the two groups live slowly: Aira's first photo on the harbour platform with Sekar,
     * each Idul Fitri, the start of each year at the office, and your graduation.
     */
    private val later: List<Beat> by lazy {
        val r = Tanggal.ramadans.filter { it.lebaran in (World.LAST_DAY + 1)..Life.WRITTEN_DAYS }
        listOf(
            Beat("gs_peron", "grup_sd", Cond(dayFrom = World.LAST_DAY + 1, dayTo = World.LAST_DAY + 3, from = 18 * 60, all = LIFE), listOf(
                g("sekar", "Foto pertama di peron, sesuai janji!"),
                g("sekar", "Aku dan Aira di Stasiun Pelabuhan. Dia bawa ransel segede kulkas"),
                g("aira", "jangan dibesar-besarkan, hehe. makasih sudah jemput, sekar"),
                g("bima", "Sekar, titip Aira ya. Kalau dia lupa makan, laporin ke grup"),
            ), listOf(
                Reply("Titip Aira, Sekar. Makasih.", listOf(friend("sekar", 1)), listOf(g("sekar", "Siap. Kamarnya cuma dua gang dari rumahku"))),
                Reply("Akhirnya kalian satu kota.", emptyList(), listOf(g("aira", "tinggal kamu dan bima yang jauh, hehe"))),
            )),
            // Sekar, the friend in Kota Pelabuhan: a word about Aira when she is busy.
            Beat("gs_sekar_kabar", "grup_sd", Cond(dayFrom = 300, dayTo = 300, from = 19 * 60, all = LIFE), listOf(
                g("sekar", "Laporan cuaca dari Kota Pelabuhan: Aira lagi dikejar laporan praktikum"),
                g("sekar", "Tadi aku antar martabak ke kosnya. Dia titip salam, katanya nanti chat"),
            ), listOf(
                Reply("Makasih, Sekar. Salam balik buat dia.", listOf(friend("sekar", 1)), listOf(g("sekar", "Siap, aku sampaikan"))),
            )),
            Beat("gs_wisuda", "grup_sd", Cond(from = 19 * 60, all = LIFE + setOf("wisuda_selesai")), listOf(
                g("bima", "SARJANA! Anak Tunas Senja ada yang sarjana!"),
                g("sekar", "Selamat ya! Bu Ratna pasti bangga"),
                g("aira", "selamat, {nama}. aku lihat fotomu pakai toga, cocok"),
            ), listOf(
                Reply("Makasih semua. Ini juga berkat kalian.", listOf(friend("bima", 1), friend("sekar", 1)), listOf(g("bima", "Traktirannya kapan?"))),
            )),
            Beat("gk_wisuda", "grup_kantor", Cond(from = 16 * 60, all = LIFE + setOf("wisuda_selesai")), listOf(
                g("dita", "Selamat wisuda! Dulu mahasiswa baru yang bingung cari ruang TU, sekarang sarjana"),
                g("harun", "Selamat. Kerja kerasmu di kantor ini tidak saya lupakan."),
                g("yoga", "Selamat! Map biru yang dulu kamu pinjam masih di rakku, hehe"),
            ), listOf(
                Reply("Terima kasih, Pak Harun, Kak Dita, Yoga.", listOf(friend("harun", 1), friend("dita", 1)), listOf(g("dita", "Sukses terus ya"))),
            )),
        ) + r.flatMap { x ->
            listOf(
                Beat("gs_lebaran_${x.lebaran}", "grup_sd", Cond(dayFrom = x.lebaran, dayTo = x.lebaran, from = 8 * 60, all = LIFE), listOf(
                    g("bima", "Mohon maaf lahir dan batin, Anak Tunas Senja!"),
                    g("sekar", "Minal aidin wal faizin. Ketupat di rumahku sudah habis duluan"),
                    g("aira", "maaf lahir batin semua. kangen kumpul lengkap"),
                ), listOf(
                    Reply("Mohon maaf lahir dan batin juga, semua.", listOf(friend("sekar", 1)), listOf(g("bima", "Lebaran depan reuni beneran ya"))),
                )),
                Beat("gk_lebaran_${x.lebaran}", "grup_kantor", Cond(dayFrom = x.lebaran, dayTo = x.lebaran, from = 9 * 60, all = LIFE), listOf(
                    g("harun", "Selamat Hari Raya Idul Fitri. Mohon maaf lahir dan batin."),
                    g("dita", "Maaf lahir batin, tim! Kantor buka lagi sesudah cuti bersama"),
                ), listOf(
                    Reply("Mohon maaf lahir dan batin, Pak, Kak.", listOf(friend("harun", 1)), listOf(g("yoga", "Sama-sama!"))),
                )),
            )
        } + (1..3).map { y ->
            // The first Monday of a new academic year: the office gets ready for the new students.
            Beat("gk_tahun_$y", "grup_kantor", Cond(dayFrom = y * World.YEAR_DAYS + 1, dayTo = y * World.YEAR_DAYS + 3, from = 8 * 60, all = LIFE), listOf(
                g("dita", "Tahun ajaran baru! Mahasiswa baru mulai daftar ulang minggu ini"),
                g("harun", "Berkas daftar ulang ada di rak kedua. Kita kerjakan seperti biasa."),
                g("yoga", "Aku siap jadi penunjuk jalan ruang TU lagi"),
            ), listOf(
                Reply("Semangat, tim. Aku ingat dulu juga bingung.", listOf(friend("dita", 1)), listOf(g("dita", "Hehe. Kamu dulu tanya jalan ke Yoga dua kali"))),
            ))
        }
    }
}
