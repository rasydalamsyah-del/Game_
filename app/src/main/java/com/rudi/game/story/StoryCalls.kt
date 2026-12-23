package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Say

/**
 * Every phone call of the story. Incoming: the character calls you. Outgoing: they asked you to
 * call, and the contact shows a lit phone until you do.
 */
object StoryCalls {
    val calls: List<Call> = listOf(

        // Day 1, Saturday: Ibu checks you arrived in the city
        Call("ibu_call_1", "ibu", true, Cond(dayFrom = 1, dayTo = 1, from = 21 * 60 + 30), listOf(
            Say("Ibu", "Halo, Nak? Sudah makan belum?"),
            Say("Ibu", "Sudah sampai di kota? Ibu dengar dari ibunya Aira, kalian mau ketemu."),
            Say("Ibu", "Kalian sudah ketemu? Ibu senang kalian masih berteman."),
            Choose(listOf(
                Option("\"Sudah, Bu. Tadi kami ketemu di bukit.\"", listOf(friend("ibu", 1)), listOf(
                    Say("Ibu", "Syukurlah. Dari kecil kalian memang susah dipisah."),
                    Say("Ibu", "Sampaikan salam Ibu buat Aira ya."),
                )),
                Option("\"Sudah, Bu. Aku capek, mau tidur.\"", emptyList(), listOf(
                    Say("Ibu", "Iya, iya. Ibu nggak lama kok."),
                )),
            )),
            Say("Ibu", "Kalau belum makan, makan dulu. Jangan cuma mi instan."),
            Say("Ibu", "Besok Minggu, istirahat ya, Nak. Jangan begadang."),
            Say("", "Telepon ditutup. Suara Ibu masih terasa hangat di telinga."),
        )),

        // Any day: the hospital called Ibu after you fainted (Pingsan.kt). Only the first time.
        Call("ibu_call_pingsan", "ibu", true, Cond(all = setOf(Pingsan.EVER), from = 8 * 60 + 20), listOf(
            Say("Ibu", "Nak? Ini Ibu. Tadi pagi rumah sakit telepon ke nomor Ibu, katanya kamu dibawa ke IGD."),
            Say("Ibu", "Ibu sampai gemetar. Sekarang gimana? Masih pusing?"),
            Choose(listOf(
                Option("\"Aku kecapekan, Bu, terus lupa makan. Maaf bikin Ibu khawatir.\"", listOf(friend("ibu", 1), Percaya.honest("ibu")), listOf(
                    Say("Ibu", "Ya Allah, Nak. Terima kasih sudah jujur sama Ibu."),
                    Say("Ibu", "Uang buat makan jangan dihemat-hemat. Kalau kurang, bilang Ibu."),
                )),
                Option("\"Nggak apa-apa kok, Bu. Cuma pusing sedikit.\"", Percaya.lie("ibu", "pingsan"), listOf(
                    Say("Ibu", "Pusing sedikit kok sampai masuk IGD..."),
                    Say("Ibu", "Ya sudah. Tapi janji, kalau ada apa-apa kamu cerita ke Ibu."),
                )),
            )),
            Say("Ibu", "Hari ini istirahat saja. Makan nasi, jangan mi instan. Minum air putih yang banyak."),
            Say("", "Telepon ditutup. Kamu memandangi gelang infus di pergelangan tanganmu sebentar, lalu pelan-pelan berdiri."),
        )),

        // Day 4, Tuesday: Ibu met Aira's mother at the market
        Call("ibu_call_4", "ibu", true, Cond(dayFrom = 4, dayTo = 4, from = 19 * 60 + 30), listOf(
            Say("Ibu", "Nak, tadi pagi Ibu ke pasar, ketemu ibunya Aira."),
            Say("Ibu", "Kami lama ngobrol di depan los sayur. Katanya Aira mau pindah ke Kota Pelabuhan, habis purnama."),
            Say("Ibu", "Kamu sudah tahu?"),
            Choose(listOf(
                Option("\"Iya, Bu... aku belum siap.\"", listOf(friend("ibu", 1)), listOf(
                    Say("Ibu", "Ibu ngerti, Nak. Teman dari kecil itu nggak gampang dilepas."),
                )),
                Option("\"Sudah, Bu. Aira cerita di bukit.\"", emptyList(), listOf(
                    Say("Ibu", "Oh, syukurlah dia cerita sendiri ke kamu."),
                )),
            )),
            Say("Ibu", "Ibunya bilang, siangnya Aira kelihatan ceria, tapi malamnya sering melamun."),
            Say("Ibu", "Hari-hari ini temani dia ya. Nggak usah banyak omong. Ada saja sudah cukup."),
            Say("Ibu", "Sudah makan malam belum? Ya sudah, Ibu tutup dulu."),
        )),

        // Day 7, Friday: the rain
        Call("ibu_call_3", "ibu", true, Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN, from = 15 * 60), listOf(
            Say("Ibu", "Halo, Nak? Di sana hujan juga?"),
            Say("Ibu", "Di sini dari subuh nggak berhenti. Ibu sampai pindahin jemuran tiga kali."),
            Say("Ibu", "Jangan hujan-hujanan ya, nanti masuk angin."),
            Say("Ibu", "Jangan lupa makan. Yang hangat-hangat."),
            Say("Ibu", "Ibu cuma mau dengar suaramu. Akhir pekan ini pulang?"),
            Choose(listOf(
                Option("\"Iya Bu, aku pulang.\"", listOf(friend("ibu", 1)), listOf(
                    Say("Ibu", "Ibu masak opor ya. Kesukaanmu."),
                )),
                Option("\"Belum tahu, Bu.\"", emptyList(), listOf(
                    Say("Ibu", "Ya sudah. Kabari Ibu kalau jadi."),
                )),
            )),
            Say("Ibu", "Jaga kesehatan, Nak. Hati-hati di jalan."),
        )),

        // Day 8, Saturday: Bima asked you to call after the rejection
        Call("bima_call_8", "bima", false, Cond(dayFrom = Days.AFTER_RAIN, dayTo = Days.AFTER_RAIN, from = 20 * 60, all = setOf("bima_minta_telepon")), listOf(
            Say("Bima", "Halo, bro. Makasih udah nelepon."),
            Say("Bima", "Maaf ya tadi siang aku curhat panjang di chat."),
            Say("Bima", "Dua tahun aku latihan buat seleksi ini. Pelatihnya bilang refleksku kurang cepat.", Mood.SEDIH),
            Say("Bima", "Rasanya kayak semua usaha itu nggak dihitung.", Mood.SEDIH),
            Say("", "Suara Bima pelan, tidak seperti biasanya."),
            Choose(listOf(
                Option("\"Kamu jago kok. Aku lihat sendiri di lapangan.\"", listOf(friend("bima", 1), flag("hibur_bima")), listOf(
                    Say("Bima", "...Serius?"),
                    Say("Bima", "Makasih, bro. Itu berarti banget."),
                    Say("Bima", "Sebenarnya ada seleksi ulang, Senin, hari ke-10. Jam 4 sore di Lapangan Kota."),
                    Say("Bima", "Datang ya? Aku mau latihan penalti dulu sebelum mulai. Kamu jaga gawang, aku yang nendang. Kiper harus ngerti cara penendang mikir."),
                    Say("Bima", "Wkwk. Oke, aku semangat lagi.", Mood.SENYUM),
                )),
                Option("\"Coba lagi tahun depan.\"", listOf(friend("bima", -1)), listOf(
                    Say("Bima", "Iya... mungkin.", Mood.SEDIH),
                    Say("Bima", "Ya udah, bro. Aku tidur dulu."),
                )),
            )),
        )),

        // Day 9, Sunday: Pak Harun about the exchange semester (three variants, at most one plays)
        Call("harun_call_9", "harun", true, Cond(dayFrom = Days.LIST, dayTo = Days.LIST, from = 16 * 60, all = setOf("presentasi", "laporan")), listOf(
            Say("Pak Harun", "Selamat sore, {nama}. Maaf saya menelepon di hari Minggu."),
            Say("Pak Harun", "Ada kabar yang menurut saya perlu kamu dengar langsung."),
            Say("Pak Harun", "Universitas Pelabuhan membuka satu kuota pertukaran untuk mahasiswa baru dari fakultas kita, sambil kerja paruh waktu di tata usaha mereka."),
            Say("Pak Harun", "Saya kuliah di sana dua puluh lima tahun lalu. Istri saya juga berasal dari sana. Kotanya baik, orang-orangnya ramah."),
            Say("Pak Harun", "Laporanmu minggu ini tepat waktu, dan presentasimu bersama Dita bagus. Saya bersedia merekomendasikanmu."),
            Say("Pak Harun", "Apakah kamu berminat?"),
            Choose(listOf(
                Option("\"Saya berminat, Pak.\"", listOf(flag("minat_cabang"), friend("harun", 1)), listOf(
                    Say("Pak Harun", "Baik. Besok saya kirimkan suratnya lewat surel."),
                    Say("Pak Harun", "Mohon dibalas sebelum purnama. Universitas Pelabuhan menunggu jawaban sesudah festival."),
                )),
                Option("\"Saya pikirkan dulu, Pak.\"", emptyList(), listOf(
                    Say("Pak Harun", "Tentu. Ini keputusan besar."),
                    Say("Pak Harun", "Tawaran ini berlaku sampai purnama. Kabari saya kapan saja."),
                )),
            )),
            Say("Pak Harun", "Selamat menikmati sisa hari Minggu."),
        )),
        Call("harun_call_9b", "harun", true, Cond(dayFrom = Days.LIST, dayTo = Days.LIST, from = 16 * 60, none = setOf("presentasi", "minat_cabang", "rekomendasi_info")), listOf(
            Say("Pak Harun", "Selamat sore, {nama}. Maaf saya menelepon di hari Minggu."),
            Say("Pak Harun", "Universitas Pelabuhan sedang membuka program pertukaran untuk mahasiswa baru. Saya rasa kamu perlu tahu."),
            Say("Pak Harun", "Saya kuliah di sana dua puluh lima tahun lalu, jadi saya cukup mengenal kampusnya."),
            Say("Pak Harun", "Terus terang, saya hanya merekomendasikan orang yang laporan dan presentasinya sudah saya lihat sendiri."),
            Say("Pak Harun", "Minggu ini hal itu belum terjadi. Itu bukan teguran, hanya keadaannya."),
            Say("Pak Harun", "Kalau kamu tertarik, kamu tetap boleh mendaftar sendiri. Pendaftarannya terbuka sampai purnama."),
            Choose(listOf(
                Option("\"Terima kasih sudah memberi tahu, Pak.\"", listOf(friend("harun", 1)), listOf(
                    Say("Pak Harun", "Sama-sama. Saya senang kamu menerimanya dengan baik."),
                )),
                Option("\"Saya mengerti, Pak.\"", emptyList(), listOf(
                    Say("Pak Harun", "Baik. Semoga ada jalan lain yang terbuka untukmu."),
                )),
            )),
            Say("Pak Harun", "Selamat sore."),
        ), listOf(flag("rekomendasi_info"))),
        Call("harun_call_9c", "harun", true, Cond(dayFrom = Days.LIST, dayTo = Days.LIST, from = 16 * 60, all = setOf("presentasi"), none = setOf("laporan", "minat_cabang", "rekomendasi_info")), listOf(
            Say("Pak Harun", "Selamat sore, {nama}. Maaf saya menelepon di hari Minggu."),
            Say("Pak Harun", "Universitas Pelabuhan sedang membuka program pertukaran untuk mahasiswa baru. Saya rasa kamu perlu tahu."),
            Say("Pak Harun", "Saya kuliah di sana dua puluh lima tahun lalu, jadi saya cukup mengenal kampusnya."),
            Say("Pak Harun", "Terus terang, saya hanya merekomendasikan orang yang laporan dan presentasinya sudah saya lihat sendiri."),
            Say("Pak Harun", "Presentasimu bersama Dita bagus. Tetapi laporan mingguanmu belum saya terima, jadi minggu ini saya belum bisa merekomendasikan."),
            Say("Pak Harun", "Kalau kamu tertarik, kamu tetap boleh mendaftar sendiri. Pendaftarannya terbuka sampai purnama."),
            Choose(listOf(
                Option("\"Terima kasih sudah memberi tahu, Pak.\"", listOf(friend("harun", 1)), listOf(
                    Say("Pak Harun", "Sama-sama. Saya senang kamu menerimanya dengan baik."),
                )),
                Option("\"Saya mengerti, Pak.\"", emptyList(), listOf(
                    Say("Pak Harun", "Baik. Semoga ada jalan lain yang terbuka untukmu."),
                )),
            )),
            Say("Pak Harun", "Selamat sore."),
        ), listOf(flag("rekomendasi_info"))),

        // Day 9, Sunday: Aira asked you to call and reads her list
        Call("aira_call_9", "aira", false, Cond(dayFrom = Days.LIST, dayTo = Days.LIST, from = 20 * 60 + 30, all = setOf("aira_minta_telepon")), listOf(
            Say("Aira", "Halo! Eh, kamu beneran nelepon, hehe."),
            Say("Aira", "Tunggu, aku ambil bukunya dulu."),
            Say("", "Terdengar halaman dibalik. Aira berdeham pelan."),
            Say("Aira", "Oke. Daftar hal yang mau aku lakuin sebelum pergi."),
            Say("Aira", "Satu, lihat senja dari bukit. Dua, makan jagung bakar di pantai."),
            Say("Aira", "Tiga, pamitan sama teman-teman."),
            Say("Aira", "Empat... lihat lentera terbang bareng kamu."),
            Say("Aira", "Nomor empat paling penting, hehe."),
            Choose(listOf(
                Option("\"Nomor empat, aku pastikan terwujud.\"", listOf(love(1)), listOf(
                    Say("Aira", "Beneran ya? Aku centang duluan deh."),
                    Say("Aira", "Eh, jangan. Nanti nggak seru, hehe."),
                )),
                Option("\"Daftarnya bagus. Semoga kesampaian semua.\"", emptyList(), listOf(
                    Say("Aira", "Iya, semoga ya."),
                )),
            )),
            Say("Aira", "Makasih udah dengerin. Tidur yang nyenyak, {nama}."),
        )),

        // Day 13, Thursday: the last night
        Call("aira_call_4", "aira", true, Cond(dayFrom = Days.EVE, dayTo = Days.EVE, from = 21 * 60 + 30), listOf(
            Say("Aira", "Halo, {nama}... belum tidur?"),
            Say("Aira", "Aku nggak bisa tidur. Kepikiran besok malam.", Mood.SEDIH),
            Say("Aira", "Kamarku tinggal kasur sama satu tas. Kalau aku ngomong, suaranya jadi bergema, hehe."),
            Say("Aira", "Dari tadi aku baca buku kenanganku. Isinya tulisan teman-teman, foto langit, tiket bioskop zaman sekolah..."),
            Say("Aira", "Ada tulisan yang bikin aku senyum sendiri. Aku bacanya pelan-pelan, biar nggak cepat habis."),
            Say("Aira", "{nama}..."),
            Say("Aira", "Kalau aku sudah di sana, kamu bakal tetap chat aku kan?", Mood.SEDIH),
            Choose(listOf(
                Option("\"Setiap hari.\"", listOf(love(1)), listOf(Say("Aira", "Aku tagih ya. Setiap hari.", Mood.SENYUM))),
                Option("\"Mungkin aku bakal menyusul.\"", listOf(love(1), flag("bilang_susul")), listOf(Say("Aira", "Eh? Serius? ...Jangan bercanda soal itu."))),
                Option("\"Kita lihat nanti.\"", listOf(love(-1)), listOf(Say("Aira", "Oh. Iya, kita lihat nanti.", Mood.SEDIH))),
            )),
            Say("Aira", "Sampai besok di bukit ya."),
        )),
    )

    /**
     * What a caller says on the voice message when an incoming call goes unanswered. Short, in
     * their own voice, and it never gives away the choice the call would have offered.
     */
    val voicemail: Map<String, String> = AiraJauh.voicemail + mapOf(
        "ibu_call_pingsan" to "Nak, ini Ibu. Rumah sakit telepon, katanya kamu masuk IGD. Ibu khawatir sekali. Telepon Ibu begitu bisa ya.",
        "ibu_call_1" to "Nak, ini Ibu. Sudah sampai di kota? Jangan lupa cari kos yang bersih. Telepon Ibu ya kalau sempat. Jangan lupa makan.",
        "ibu_call_4" to "Nak, Ibu tadi ketemu ibunya Aira di pasar. Ada yang mau Ibu ceritakan. Telepon Ibu ya.",
        "ibu_call_3" to "Halo, Nak? Di sini hujan dari subuh. Ibu cuma mau dengar suaramu. Telepon balik ya.",
        "harun_call_9" to "Selamat sore, {nama}. Ini Pak Harun. Ada kabar soal pertukaran mahasiswa yang perlu kamu dengar langsung. Mohon telepon balik hari ini.",
        "harun_call_9b" to "Selamat sore, {nama}. Ini Pak Harun. Ada kabar soal program pertukaran ke Universitas Pelabuhan. Telepon saya kalau sempat.",
        "harun_call_9c" to "Selamat sore, {nama}. Ini Pak Harun. Ada kabar soal program pertukaran ke Universitas Pelabuhan. Telepon saya kalau sempat.",
        "aira_call_4" to "Hai... ini aku. Aku nggak bisa tidur. Nggak apa-apa kalau kamu sudah tidur. Kalau belum, telepon aku ya.",
    )
}