package com.rudi.game.story

import com.rudi.game.story.Line.Choose
import com.rudi.game.story.Line.Do
import com.rudi.game.story.Line.Say

/** The days the big moments fall on. Day 1 is the crescent, [World.LAST_DAY] the full moon. */
object Days {
    const val FORK = 2        // futsal with Bima or Dita's presentation; the night market
    const val GYM = 3         // Bima at the gym
    const val SCHOOL = 4      // the old school with Aira
    const val CINEMA = 5      // the cinema with Dita; the weekly report is due
    const val BEACH = 6       // the beach with Aira (weekend)
    const val RAIN = 7        // packing with Aira or the cafe with Dita
    const val AFTER_RAIN = 8  // Bima's bad news, Dita remembers your answer
    const val LIST = 9        // Aira's list of last things
    const val TRIAL = 10      // Bima's second trial at the town field
    const val FAREWELL = 11   // the farewell evening at Kafe Lentera
    const val TICKET = 12     // the station with Aira or Bima at the park
    const val EVE = 13        // the night before the full moon
}

/**
 * All story content: two weeks in a small town, from the crescent moon to the
 * full moon. Aira, a childhood friend, will move away on the night of the full
 * moon (the last day). The first week is getting to know the town again; the
 * second is Aira's packing, the farewells and the choices that decide the ending.
 */
object Content {

    // ------------------------------------------------------------------ people

    val contacts = listOf(
        Contact("aira", "Aira", 0xFFEC628C.toInt(), "online", "0812-3305-1717", gender = "P", age = 24),
        Contact("bima", "Bima", 0xFF5A96E6.toInt(), "sibuk main futsal", "0813-4420-9001", gender = "L", age = 25),
        Contact("harun", "Pak Harun", 0xFFC88C46.toInt(), "Kepala bagian", "0811-2000-4567", gender = "L", age = 48),
        Contact("ibu", "Ibu", 0xFF46B482.toInt(), "Rumah", "0812-7788-2020", gender = "P", age = 52, family = true),
        Contact("dita", "Dita", 0xFFA06EDC.toInt(), "rekan kerja", "0857-1212-3434", gender = "P", age = 26),
    )

    /**
     * People who only write in a group chat. They have no chat of their own, no number to call
     * and no romance: Yoga from the office and Sekar, an old classmate who lives out of town.
     */
    val people = listOf(
        Contact("yoga", "Yoga", 0xFF3FB8AF.toInt(), "IT kantor", "", gender = "L", age = 29),
        Contact("sekar", "Sekar", 0xFFE8A23A.toInt(), "teman SD", "", gender = "P", age = 24),
    )

    /** Group chats. They open in the story like a contact (see Unlocks.lockedContacts). */
    val groups = listOf(
        Contact("grup_kantor", "Tim Administrasi", 0xFFC88C46.toInt(), "Pak Harun, Dita, Yoga, kamu", "", members = listOf("harun", "dita", "yoga")),
        Contact("grup_sd", "Anak Tunas Senja", 0xFFEC628C.toInt(), "Aira, Bima, Sekar, kamu", "", members = listOf("aira", "bima", "sekar")),
    )

    /** Every chat thread: people first, then the groups. */
    val threads: List<Contact> get() = contacts + groups

    private val beatIndex by lazy { beats.associateBy { it.id } }
    fun beatById(id: String): Beat? = beatIndex[id]

    fun contact(id: String): Contact? = contacts.firstOrNull { it.id == id } ?: groups.firstOrNull { it.id == id } ?: people.firstOrNull { it.id == id }

    // ------------------------------------------------------------------- chats

    private fun d(day: Int, vararg slots: Slot) = Cond(dayFrom = day, dayTo = day, slots = slots.toSet())

    val beats = listOf(
        // Day 1 (the game starts here, early evening).
        Beat("aira_1", "aira", Cond.ALWAYS, listOf(
            // Sent before the game opens at 18.10 (World.START_MINUTES): no stamp may be later than now.
            Msg(false, "Langitnya cantik banget sore ini", "18.02"),
            Msg(false, "Aku sudah di bukit, tempat biasa", "18.03"),
            Msg(true, "Wah, aku masih di jalan", "18.05"),
            Msg(false, "Lihat deh", "18.07", photo = 0),
            Msg(false, "{nama}, kamu sudah sampai?", "18.08"),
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
            Msg(false, "Selamat sore, {nama}. Laporan mingguan sudah sampai mana?", "14.50"),
            Msg(true, "Sore, Pak. Masih saya kerjakan.", "14.58"),
            Msg(false, "Baik. Saya tunggu paling lambat hari ke-5, Jumat ini. Bisa dikerjakan lewat aplikasi Kerja.", "15.03"),
        ), effects = listOf(Effect.Note("Deadline: laporan mingguan", "Dari Pak Harun: laporan mingguan paling lambat hari ke-5 pukul 23.59.\nDikerjakan lewat aplikasi Kerja (tugas Laporan mingguan, pagi atau siang, hari 2 sampai 5)."))),
        Beat("ibu_1", "ibu", Cond.ALWAYS, listOf(
            Msg(false, "Nak, sudah makan?", "12.15"),
            Msg(false, "Jangan lupa makan malam ya, {nama}.", "12.20"),
        ), listOf(
            Reply("Iya Bu, nanti aku makan.", listOf(friend("ibu", 1)), listOf(Msg(false, "Bagus. Hati-hati di jalan ya."))),
            Reply("Lagi sibuk, Bu. Nanti saja.", listOf(friend("ibu", -1)), listOf(Msg(false, "Sesibuk apa pun, makan tetap nomor satu."))),
        )),
        // Waits until Pak Harun shares Dita's number (see Unlocks).
        Beat("dita_1", "dita", Cond.ALWAYS, listOf(
            Msg(false, "Halo, {nama}! Ini Dita. Pak Harun bilang kita satu tim mulai minggu ini"),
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
            Reply("Nanti kita lihat dulu ya.", listOf(love(-1)), listOf(Msg(false, "Oh... oke."))),
        ), effects = listOf(unlock("app:news"))),
        Beat("bima_2", "bima", Cond(dayFrom = 2, dayTo = 2, slots = setOf(Slot.PAGI, Slot.SIANG), all = setOf("futsal_ya")), listOf(
            Msg(false, "Nanti sore jadi ya, lapangan taman"),
            Msg(false, "Bawa air minum sendiri, kas tim lagi kosong"),
        )),
        Beat("bima_2b", "bima", Cond(all = setOf("futsal_main")), listOf(
            Msg(false, "Gila, {nama}, penyelamatan kamu tadi keren banget"),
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
            Reply("Maaf, aku sudah janji sama Bima.", listOf(flag("pilih_futsal"), friend("bima", 1)), listOf(Msg(false, "Oke, nggak apa-apa. Aku kerjakan sendiri. Semangat mainnya!"))),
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

        // The rainy day.
        Beat("aira_3", "aira", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN, slots = setOf(Slot.PAGI, Slot.SIANG)), listOf(
            Msg(false, "Hujan terus ya hari ini"),
            Msg(false, "Aku lagi beres-beres kardus. Ternyata barangku banyak juga"),
            Msg(false, "Tinggal seminggu lagi, tapi rasanya kayak besok"),
        ), listOf(
            Reply("Mau aku bantu beres-beres?", listOf(love(1), flag("bantu_aira")), listOf(Msg(false, "Beneran? Siang ini ya, ke rumahku. Makasih!"))),
            Reply("Semangat beres-beresnya!", emptyList(), listOf(Msg(false, "Makasih"))),
        )),
        Beat("aira_3b", "aira", Cond(dayFrom = 3, all = setOf("telat_d1"), none = setOf("traktir")), listOf(
            Msg(false, "Btw, es krimku mana? Hehe"),
            Msg(false, "Kirim lewat Pay juga boleh, Rp 15.000 aja"),
        )),
        Beat("dita_3", "dita", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN), listOf(
            Msg(false, "Siang ini aku di Kafe Lentera. Mampir ya, ada info penting soal Aira"),
        )),

        // The day after the rain, Bima's friendship route.
        Beat("bima_3", "bima", Cond(dayFrom = Days.AFTER_RAIN, dayTo = Days.AFTER_RAIN, slots = setOf(Slot.SORE, Slot.MALAM), minVar = "bima" to 1), listOf(
            Msg(false, "Bro, aku ditolak lagi di seleksi tim kota"),
            Msg(false, "Kayaknya aku nggak bakat-bakat amat"),
        ), listOf(
            Reply("Kamu jago kok. Aku lihat sendiri di lapangan.", listOf(friend("bima", 1), flag("hibur_bima")), listOf(
                Msg(false, "Hah, kamu ngomong gitu karena teman aja"),
                Msg(false, "Tapi makasih. Ada seleksi ulang hari ke-10 di Lapangan Kota. Temani aku latihan sorenya, ya"))),
            Reply("Coba lagi tahun depan.", listOf(friend("bima", -1)), listOf(Msg(false, "Iya... mungkin."))),
        )),

        // The day of the ticket.
        Beat("aira_4", "aira", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.PAGI, Slot.SIANG)), listOf(
            Msg(false, "Sore nanti aku ke stasiun beli tiket"),
            Msg(false, "Temani aku, mau?"),
        ), listOf(
            Reply("Aku temani. Jam 4 ya?", listOf(flag("temani"), love(1)), listOf(Msg(false, "Oke! Ketemu di stasiun jam 4"))),
            Reply("Maaf, aku harus kerja.", emptyList(), listOf(Msg(false, "Iya, nggak apa-apa. Semangat kerjanya"))),
        )),
        Beat("harun_4", "harun", Cond(dayFrom = Days.CINEMA, dayTo = Days.CINEMA, none = setOf("laporan")), listOf(
            Msg(false, "Hari ini batas laporan mingguan. Saya tunggu sebelum malam."),
        ), effects = listOf(Effect.Note("Deadline HARI INI: laporan mingguan", "Pak Harun menunggu laporan sebelum malam ini (hari ke-5).\nKerja > Laporan mingguan, bisa pagi atau siang."))),
        Beat("harun_4ok", "harun", Cond(dayFrom = 2, all = setOf("laporan")), listOf(
            Msg(false, "Laporan sudah saya terima. Rapi, terima kasih."),
        ), effects = listOf(friend("harun", 1))),
        Beat("dita_4ok", "dita", Cond(dayFrom = 3, all = setOf("presentasi")), listOf(
            Msg(false, "Presentasi kita dipuji Pak Harun di rapat!"),
            Msg(false, "Katanya dia mau rekomendasikan salah satu dari kita ke kantor cabang"),
        )),
        Beat("dita_4", "dita", Cond(dayFrom = Days.AFTER_RAIN, dayTo = Days.EVE, all = setOf("lamaran")), listOf(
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

        // ---------------------------------------------------- the first week: the town

        // Day 3: Bima's gym, a visit to the old school planned.
        Beat("bima_gym3", "bima", Cond(dayFrom = Days.GYM, dayTo = Days.GYM, slots = setOf(Slot.PAGI, Slot.SIANG), all = setOf("kenal_gym")), listOf(
            Msg(false, "Sore ini aku ke Gym Raga. Ikut yuk, sekalian aku kenalin ke pelatihnya"),
        ), listOf(
            Reply("Ayo, jam 6 sore ya.", listOf(flag("ajak_gym"), friend("bima", 1)), listOf(Msg(false, "Sip! Bawa handuk, di sana panas"))),
            Reply("Lain kali deh, Bim.", emptyList(), listOf(Msg(false, "Oke. Tawaran tetap berlaku"))),
        )),
        Beat("aira_sekolah3", "aira", Cond(dayFrom = Days.GYM, dayTo = Days.GYM, slots = setOf(Slot.SORE, Slot.MALAM), all = setOf("kenal_sekolah")), listOf(
            Msg(false, "Besok siang aku mau mampir ke SD kita. Bu Ratna katanya masih mengajar di sana"),
            Msg(false, "Ikut?"),
        ), listOf(
            Reply("Ikut! Jam 1 siang ya.", listOf(flag("janji_sekolah"), love(1)), listOf(Msg(false, "Asyik! Jangan lupa, sekolahnya tutup jam 3"))),
            Reply("Besok aku kerja, maaf.", emptyList(), listOf(Msg(false, "Iya, nanti aku kirim fotonya ya"))),
        )),

        // Day 4: Dita asks you to the cinema.
        Beat("dita_nonton", "dita", Cond(dayFrom = Days.SCHOOL, dayTo = Days.SCHOOL, slots = setOf(Slot.SIANG, Slot.SORE, Slot.MALAM), all = setOf("kenal_mall")), listOf(
            Msg(false, "Besok malam aku mau nonton di Bioskop Lentera. Filmnya tentang kota pelabuhan, pas banget"),
            Msg(false, "Mau ikut? Sekalian ngobrol soal kerjaan, ada yang mau aku ceritain"),
        ), listOf(
            Reply("Boleh. Jam 7 malam?", listOf(flag("nonton_dita"), friend("dita", 1)), listOf(Msg(false, "Oke! Tiketnya beli di sana aja, Rp 35.000"))),
            Reply("Aku lagi hemat, lain kali ya.", emptyList(), listOf(Msg(false, "Siap, nggak apa-apa"))),
        )),
        Beat("ibu_4", "ibu", Cond(dayFrom = Days.SCHOOL, dayTo = Days.SCHOOL, slots = setOf(Slot.MALAM)), listOf(
            Msg(false, "Nak, Ibu tadi ketemu ibunya Aira di pasar"),
            Msg(false, "Katanya Aira sering cerita soal kamu. Baik-baik sama dia ya, sebelum dia pergi"),
        )),

        // Day 5: the report is due; Aira plans the weekend.
        Beat("aira_pantai5", "aira", Cond(dayFrom = Days.CINEMA, dayTo = Days.CINEMA, slots = setOf(Slot.PAGI, Slot.SIANG, Slot.SORE), all = setOf("kenal_pantai")), listOf(
            Msg(false, "Kata Cuaca besok cerah seharian"),
            Msg(false, "Ke Pantai Senja yuk, sore-sore? Aku pengin lihat ombak sekali lagi"),
        ), listOf(
            Reply("Ayo! Jam 4 sore aku jemput.", listOf(flag("janji_pantai"), love(1)), listOf(Msg(false, "Yeay! Aku bawa tikar, kamu bawa jajan ya"))),
            Reply("Aku mau istirahat dulu besok.", emptyList(), listOf(Msg(false, "Oke, istirahat yang cukup ya"))),
        )),

        // Day 6 (weekend).
        Beat("bima_6", "bima", Cond(dayFrom = Days.BEACH, dayTo = Days.BEACH, slots = setOf(Slot.PAGI, Slot.SIANG)), listOf(
            Msg(false, "Weekend nih. Aku main game seharian, nggak ada yang boleh ganggu"),
            Msg(false, "Kalau bosan, Gadgetku lagi diskon konsol. Main bareng online kita"),
        )),
        Beat("dita_6", "dita", Cond(dayFrom = Days.BEACH, dayTo = Days.BEACH, slots = setOf(Slot.SORE, Slot.MALAM), all = setOf("bioskop_5")), listOf(
            Msg(false, "Makasih ya sudah nemenin nonton kemarin"),
            Msg(false, "Soal kantor cabang itu, aku serius. Kamu cocok di sana"),
        )),

        // ---------------------------------------------------- the second week: Aira's last days

        // Day 8, after the rain.
        Beat("aira_8", "aira", Cond(dayFrom = Days.AFTER_RAIN, dayTo = Days.AFTER_RAIN, slots = setOf(Slot.PAGI, Slot.SIANG)), listOf(
            Msg(false, "Kardusnya sudah setengah. Kamarku jadi kosong, aneh rasanya"),
            Msg(false, "Tadi aku nemu kaset lagu yang dulu sering kita dengar"),
        ), listOf(
            Reply("Kamarnya boleh kosong, kenangannya jangan.", listOf(love(1)), listOf(Msg(false, "Ih, sok puitis. Tapi aku suka"))),
            Reply("Semangat, tinggal sedikit lagi.", emptyList(), listOf(Msg(false, "Iya, makasih"))),
        )),

        // Day 9: Aira's list.
        Beat("aira_9", "aira", Cond(dayFrom = Days.LIST, dayTo = Days.LIST, slots = setOf(Slot.PAGI, Slot.SIANG, Slot.SORE)), listOf(
            Msg(false, "Aku bikin daftar hal yang mau aku lakukan sebelum pergi"),
            Msg(false, "1. Lihat senja dari bukit. 2. Makan jagung bakar di pantai. 3. Pamitan sama teman-teman. 4. Festival lentera sama kamu"),
            Msg(false, "Nomor 4 paling penting, hehe"),
        )),
        Beat("bima_9", "bima", Cond(dayFrom = Days.LIST, dayTo = Days.LIST, all = setOf("hibur_bima")), listOf(
            Msg(false, "Besok sore seleksi ulang di Lapangan Kota"),
            Msg(false, "Aku latihan dari jam 4. Kalau kamu datang, aku pasti lebih tenang"),
        )),
        Beat("dita_9", "dita", Cond(dayFrom = Days.LIST, dayTo = Days.LIST, all = setOf("presentasi", "laporan")), listOf(
            Msg(false, "Pak Harun dari tadi nanyain kamu terus. Kayaknya ada kabar baik"),
            Msg(false, "Cek surelmu ya!"),
        )),

        // Day 10: the invitation to the farewell.
        Beat("aira_10", "aira", Cond(dayFrom = Days.TRIAL, dayTo = Days.TRIAL), listOf(
            Msg(false, "Besok malam aku bikin pamitan kecil di Kafe Lentera, jam 7"),
            Msg(false, "Bima dan Dita juga aku ajak. Kamu datang kan?"),
        ), listOf(
            Reply("Pasti datang.", listOf(flag("undangan_pamit"), love(1)), listOf(Msg(false, "Janji ya. Tanpa kamu nggak seru"))),
            Reply("Aku usahakan.", listOf(flag("undangan_pamit")), listOf(Msg(false, "Usahakan banget ya"))),
        )),

        // Day 11.
        Beat("bima_11", "bima", Cond(dayFrom = Days.FAREWELL, dayTo = Days.FAREWELL, all = setOf("lapangan_10")), listOf(
            Msg(false, "BRO AKU LOLOS SELEKSI ULANG"),
            Msg(false, "Pelatihnya bilang kipernya bagus, padahal kipernya kamu waktu latihan, hahaha. Makasih ya"),
        ), effects = listOf(flag("bima_lolos"), friend("bima", 1))),
        Beat("ibu_11", "ibu", Cond(dayFrom = Days.FAREWELL, dayTo = Days.FAREWELL, slots = setOf(Slot.PAGI, Slot.SIANG)), listOf(
            Msg(false, "Nak, kalau ke pamitan Aira, bawakan sesuatu ya. Bunga atau kue juga cukup"),
            Msg(false, "Yang penting dari hati"),
        )),

        // Day 12.
        Beat("bima_12", "bima", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.MALAM), all = setOf("stasiun_4")), listOf(
            Msg(false, "Gimana tadi di stasiun? Aira nangis nggak?"),
            Msg(false, "Kalau kamu yang nangis, rahasiamu aman sama aku"),
        )),
        Beat("ibu_12", "ibu", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.PAGI, Slot.SIANG)), listOf(
            Msg(false, "Nak, Ibu sudah bungkus kue nastar buat Aira. Nanti Ibu titip ke tetangga yang ke kotamu"),
            Msg(false, "Bilang ke Aira, Ibu doakan dia betah di sana"),
        )),
        // The lantern workshop in the park (see the news "n_lentera"); the lantern comes back at the festival.
        Beat("dita_12", "dita", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.PAGI, Slot.SIANG)), listOf(
            Msg(false, "Sanggar di Taman Kota bagi rangka lentera gratis buat festival"),
            Msg(false, "Jam istirahat siang aku mau bikin satu. Ikut? Sekalian bikin lenteramu sendiri"),
        ), listOf(
            Reply("Ikut. Jam 1 di taman ya.", listOf(flag("janji_lentera")), listOf(Msg(false, "Sip! Bawa spidol kalau ada"))),
            Reply("Hari ini aku nggak sempat.", emptyList(), listOf(Msg(false, "Oke, nggak apa-apa. Semangat hari ini"))),
        )),

        // Day 13, the eve.
        Beat("aira_13", "aira", Cond(dayFrom = Days.EVE, dayTo = Days.EVE, slots = setOf(Slot.PAGI, Slot.SIANG, Slot.SORE)), listOf(
            Msg(false, "Kardus terakhir sudah diangkut truk tadi pagi"),
            Msg(false, "Tinggal satu koper. Dan satu malam lagi"),
        )),
        Beat("aira_sarapan", "aira", Cond(dayFrom = Days.EVE, dayTo = Days.EVE, slots = setOf(Slot.PAGI)), listOf(
            Msg(false, "Dapur rumahku sudah kosong, pancinya ikut truk"),
            Msg(false, "Sarapan terakhir di Warung Bu Sri yuk? Kayak dulu sebelum berangkat sekolah"),
        ), listOf(
            Reply("Ayo. Aku ke sana sekarang.", listOf(flag("janji_sarapan"), love(1)), listOf(Msg(false, "Yeay. Nasi goreng telur ceplok, jangan lupa"))),
            Reply("Maaf, pagi ini aku nggak bisa.", emptyList(), listOf(Msg(false, "Oke. Aku bungkus satu buat di jalan aja"))),
        )),
        Beat("aira_buku", "aira", Cond(dayFrom = Days.EVE, dayTo = Days.EVE, slots = setOf(Slot.SORE, Slot.MALAM)), listOf(
            Msg(false, "Aku punya buku kenangan. Teman-teman sudah menulis di situ"),
            Msg(false, "Kamu mau tulis apa? Satu kalimat aja, nanti aku salin"),
        ), listOf(
            Reply("Terima kasih sudah jadi bagian terbaik masa kecilku.", listOf(love(1), flag("pesan_buku")), listOf(Msg(false, "...Curang. Aku jadi nangis beneran"))),
            Reply("Jaga dirimu di sana ya.", emptyList(), listOf(Msg(false, "Iya. Kamu juga"))),
        )),
        Beat("dita_13", "dita", Cond(dayFrom = Days.EVE, dayTo = Days.EVE, slots = setOf(Slot.SORE, Slot.MALAM)), listOf(
            Msg(false, "Besok festival ya. Apa pun yang mau kamu bilang ke Aira, bilang"),
            Msg(false, "Jangan sampai cuma jadi draf yang nggak pernah terkirim"),
        )),

        // Callbacks: earlier choices come back in later chats.
        Beat("dita_4l", "dita", Cond(dayFrom = Days.AFTER_RAIN, dayTo = Days.AFTER_RAIN, slots = setOf(Slot.SIANG, Slot.SORE, Slot.MALAM), all = setOf("suka_laut")), listOf(
            Msg(false, "Tadi lewat toko oleh-oleh, ada gantungan kerang. Langsung ingat jawabanmu soal laut"),
        )),
        Beat("dita_4h", "dita", Cond(dayFrom = Days.AFTER_RAIN, dayTo = Days.AFTER_RAIN, slots = setOf(Slot.SIANG, Slot.SORE, Slot.MALAM), all = setOf("suka_hutan")), listOf(
            Msg(false, "Aku cek, hutan pinus di atas Kota Pelabuhan itu bisa didaki sejam dari kota. Kapan-kapan ke sana!"),
        )),
        Beat("aira_3t", "aira", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN, slots = setOf(Slot.SORE, Slot.MALAM), all = setOf("tekad")), listOf(
            Msg(false, "Kamu masih serius soal cari cara supaya kita tetap dekat?"),
        ), listOf(
            Reply("Serius. Aku sudah mulai cari kerja di sana.", listOf(love(1)), listOf(Msg(false, "...Oke. Aku jadi berani berharap sedikit."))),
            Reply("Aku masih bingung caranya.", emptyList(), listOf(Msg(false, "Nggak apa-apa. Pelan-pelan ya."))),
        )),
        Beat("aira_4g", "aira", Cond(dayFrom = 3, dayTo = 3, all = setOf("gantungan_bulan")), listOf(
            Msg(false, "Gantungan bulannya sudah aku pasang di tas"),
            Msg(false, "Tiap lihat itu aku ingat lempar gelangmu yang meleset empat kali, hehe"),
        )),
        Beat("bima_5", "bima", Cond(dayFrom = World.LAST_DAY, dayTo = World.LAST_DAY, all = setOf("dukungan_bima")), listOf(
            Msg(false, "Sepupuku sudah beresin kamar di Kota Pelabuhan"),
            Msg(false, "Tinggal kamu yang ngomong ke Aira malam ini. Jangan cemen"),
        )),
        Beat("dita_5", "dita", Cond(dayFrom = World.LAST_DAY, dayTo = World.LAST_DAY, all = setOf("rekomendasi")), listOf(
            Msg(false, "Pak Harun sudah kirim rekomendasimu ke kantor cabang!"),
            Msg(false, "Sana bilang ke Aira. Malam ini kan festivalnya"),
        )),

        // The full moon.
        Beat("aira_5", "aira", Cond(dayFrom = World.LAST_DAY, dayTo = World.LAST_DAY), listOf(
            Msg(false, "Hari ini purnama"),
            Msg(false, "Festival mulai jam 7 malam di bukit. Aku tunggu ya"),
        )),
        Beat("ibu_5", "ibu", Cond(dayFrom = World.LAST_DAY, dayTo = World.LAST_DAY), listOf(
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
            Say("Aira", "Akhirnya datang juga, {nama}. Lihat, lampu-lampu kota mulai menyala."),
            Say("Aira", "Aku mau bilang sesuatu... Dua minggu lagi, pas bulan purnama, aku pindah ke Kota Pelabuhan.", Mood.SEDIH),
            Choose(listOf(
                Option("\"Kenapa baru bilang sekarang?\"", listOf(love(-1)), listOf(
                    Say("Aira", "Aku takut kamu marah. Maaf ya."))),
                Option("\"Aku pasti kangen.\"", listOf(love(1)), listOf(
                    Say("Aira", "Aku juga. Makanya aku mau dua minggu ini jadi hari-hari yang bagus."))),
                Option("Diam dan menggenggam tangannya", listOf(love(2)), listOf(
                    Say("", "Aira terdiam sebentar, lalu tersenyum kecil."))),
            )),
            Say("Aira", "Janji ya, sebelum aku pergi kita lihat bulan purnama dari sini."),
            Say("Aira", "Terus... menurutmu dua minggu ini kita harus gimana?"),
            Choose(listOf(
                // Branch A: look for a way to stay close. Opens the early job lead and a plan in Memo.
                Option("\"Aku akan cari cara supaya kita tetap dekat.\"", listOf(flag("tekad"),
                    Effect.Note("Rencana Kota Pelabuhan", "Aira pindah saat purnama (hari ke-14).\n- Cari lowongan di Kota Pelabuhan\n- Tanya Dita, dia tahu banyak info kantor\n- Jangan lupa festival di bukit")), listOf(
                    Say("Aira", "Kamu serius? ...Aku nggak mau berharap terlalu tinggi, tapi makasih."),
                    Say("", "Malam itu kamu mulai menulis rencana di Memo."))),
                // Branch B: make the most of the week. Opens the night market with Aira tomorrow.
                Option("\"Ayo kita nikmati dua minggu terakhir ini.\"", listOf(flag("nikmati"), love(1)), listOf(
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

        Scene("kafe_dita", "Kafe Lentera", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN, slots = setOf(Slot.SIANG, Slot.SORE), none = setOf("surat_lama"), at = "kafe"), listOf(
            Say("", "Hujan mengetuk kaca jendela. Dita melambaikan tangan dari meja pojok."),
            Say("Dita", "Kamu tahu kan Aira mau pindah? Dia diterima kerja di perpustakaan Kota Pelabuhan."),
            Say("Dita", "Kantor pelabuhan di sana juga lagi buka lowongan. Cek surelmu, aku sudah teruskan infonya."),
            Choose(listOf(
                Option("\"Aku akan coba melamar.\"", listOf(flag("niat_lamar"), friend("dita", 1)), listOf(Say("Dita", "Nah gitu! Jangan cuma dipendam."))),
                Option("\"Aku nggak tahu harus gimana.\"", emptyList(), listOf(Say("Dita", "Pikirkan baik-baik. Yang penting jangan menyesal."))),
            )),
        ), listOf(flag("kafe_dita"), Effect.Cg(3))),

        Scene("rumah_bantu", "Rumah Aira", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN, slots = setOf(Slot.SIANG, Slot.SORE), all = setOf("bantu_aira"), none = setOf("kafe_dita"), at = "rumah"), listOf(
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
        Scene("bima_4", "Taman Kota", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.SORE, Slot.MALAM), none = setOf("stasiun_4"), at = "taman", minVar = "bima" to 2), listOf(
            Say("", "Lampu taman baru menyala. Bima menendang bola ke dinding, sendirian."),
            Say("Bima", "Eh, datang juga. Aku kepikiran omonganmu soal Aira."),
            Say("Bima", "Kalau kamu memang mau menyusul, bilang. Aku punya sepupu di Kota Pelabuhan, kamu bisa numpang dulu."),
            Choose(listOf(
                Option("\"Serius? Makasih, Bim.\"", listOf(friend("bima", 1), flag("dukungan_bima")), listOf(
                    Say("Bima", "Santai. Teman itu buat saat-saat begini."))),
                Option("\"Aku belum yakin.\"", emptyList(), listOf(Say("Bima", "Pikirin aja. Tawaranku nggak kedaluwarsa."))),
            )),
        ), listOf(flag("bima_4"), Effect.Cg(2), Effect.Time(45))),
        Scene("stasiun_4", "Stasiun", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.SORE), all = setOf("temani"), none = setOf("bima_4"), at = "stasiun"), listOf(
            Say("", "Peron sore itu sepi. Aira memegang tiket kereta ke Kota Pelabuhan, membolak-baliknya pelan."),
            Say("Aira", "Rasanya baru kemarin kita naik kereta ini waktu karyawisata SD."),
            Choose(listOf(
                Option("\"Nanti aku antar kamu ke sini.\"", listOf(love(1)), listOf(Say("Aira", "Janji? Jangan telat kayak biasanya."))),
                Option("\"Kota Pelabuhan nggak jauh kok.\"", listOf(love(1), flag("bilang_dekat")), listOf(Say("Aira", "Dua jam naik kereta. Iya juga ya... nggak sejauh itu."))),
                Option("Diam saja", emptyList(), listOf(Say("", "Kereta lewat. Angin sore menerbangkan ujung rambut Aira."))),
            )),
            Say("Aira", "Keretaku berangkat jam 7 pagi, sehari setelah festival. Ini tiket peron buatmu, kalau mau mengantar."),
        ), listOf(flag("stasiun_4"), flag("tiket_peron"), Effect.Cg(13), Effect.Time(60))),

        // ---------------------------------------------------- new places, new days

        Scene("gym_3", "Gym Raga", Cond(dayFrom = Days.GYM, dayTo = Days.GYM, slots = setOf(Slot.SORE, Slot.MALAM), all = setOf("ajak_gym"), at = "gym"), listOf(
            Say("", "Musik berdentum dari pengeras suara. Bima sudah berkeringat di depan rak barbel."),
            Say("Bima", "Akhirnya! Pelatih, ini {nama}, temanku yang kiper itu."),
            Say("Bima", "Jujur ya, aku ke sini biar nggak kepikiran seleksi tim kota terus."),
            Choose(listOf(
                Option("Angkat beban bareng Bima", listOf(friend("bima", 1), Effect.Need(Needs.ENERGI, -15)), listOf(
                    Say("", "Lenganmu gemetar di set ketiga. Bima tertawa sampai hampir menjatuhkan barbelnya."),
                    Say("Bima", "Besok kita berdua pasti nggak bisa angkat sendok, hahaha."))),
                Option("Lari santai di treadmill", listOf(Effect.Need(Needs.WARAS, 8), Effect.Need(Needs.ENERGI, -8)), listOf(
                    Say("", "Kamu berlari pelan sambil melihat lampu kota dari jendela. Pikiranmu jadi lebih jernih."))),
            )),
            Say("Bima", "Makasih sudah datang. Rasanya lebih ringan kalau ada teman."),
        ), listOf(flag("gym_3"), Effect.Time(60))),

        Scene("sekolah_4", "SD Tunas Senja", Cond(dayFrom = Days.SCHOOL, dayTo = Days.SCHOOL, slots = setOf(Slot.SIANG), all = setOf("janji_sekolah"), at = "sekolah"), listOf(
            Say("", "Halaman sekolah sepi. Ayunan tua di bawah pohon mangga berderit pelan tertiup angin."),
            Say("Aira", "Masih sama ya. Bahkan cat merah di tiang benderanya masih mengelupas.", Mood.SENYUM),
            Say("Aira", "Ingat nggak, kelas lima kita mengubur kotak kenangan di bawah pohon itu? Kita janji buka waktu sudah besar."),
            Choose(listOf(
                Option("\"Ayo kita gali sekarang.\"", listOf(love(1), flag("kotak_kenangan")), listOf(
                    Say("", "Tanahnya lembap. Di dalam kotak kaleng itu ada dua kelereng, foto kelas, dan secarik kertas bertuliskan namamu dan nama Aira."),
                    Say("Aira", "Aku bawa fotonya ya. Kelerengnya buat kamu."))),
                Option("Duduk berdua di ayunan", listOf(love(1)), listOf(
                    Say("", "Kalian berayun pelan tanpa banyak bicara, seperti dua puluh tahun lalu."),
                    Say("Aira", "Kotaknya biar tetap di situ. Biar ada yang menunggu kita pulang."))),
            )),
        ), listOf(flag("sekolah_4"), Effect.Need(Needs.WARAS, 10), Effect.Time(60))),

        Scene("bioskop_5", "Bioskop Lentera", Cond(dayFrom = Days.CINEMA, dayTo = Days.CINEMA, slots = setOf(Slot.MALAM), all = setOf("nonton_dita"), at = "bioskop"), listOf(
            Say("", "Papan nama bioskop berkedip-kedip. Dita melambai sambil memegang dua gelas teh."),
            Say("Dita", "Tiketnya sudah aku beli, kamu ganti nanti aja."),
            Say("", "Filmnya tentang seorang penjaga mercusuar di kota pelabuhan. Dita menonton sambil sesekali melirikmu."),
            Say("Dita", "Kantor cabang kita di Kota Pelabuhan lagi cari orang. Pak Harun yang pilih siapa yang direkomendasikan."),
            Choose(listOf(
                Option("\"Apa yang harus aku lakukan supaya dipilih?\"", listOf(friend("dita", 1), flag("tanya_cabang"),
                    Effect.Note("Kantor cabang Kota Pelabuhan", "Dari Dita: Pak Harun memilih siapa yang direkomendasikan ke kantor cabang.\n- Kirim laporan mingguan tepat waktu\n- Kerjakan presentasi bersama Dita\nRekomendasi datang lewat Surel.")), listOf(
                    Say("Dita", "Laporan tepat waktu, dan presentasi kita kemarin. Pak Harun suka orang yang bisa dipercaya."))),
                Option("\"Aku belum kepikiran pindah.\"", emptyList(), listOf(
                    Say("Dita", "Iya, nggak apa-apa. Tapi pikirkan, sebelum terlambat."))),
            )),
        ), listOf(flag("bioskop_5"), Effect.Money(-35_000, "Tiket bioskop"), Effect.Need(Needs.WARAS, 10), Effect.Time(120))),

        Scene("pantai_6", "Pantai Senja", Cond(dayFrom = Days.BEACH, dayTo = Days.BEACH, slots = setOf(Slot.SORE), all = setOf("janji_pantai"), at = "pantai"), listOf(
            Say("", "Ombak datang pelan-pelan. Langit jingga memantul di pasir yang basah."),
            Say("Aira", "Jagung bakarnya enak banget. Di Kota Pelabuhan ada pantai juga sih, tapi pasti beda.", Mood.SENYUM),
            Say("", "Aira menulis sesuatu di pasir dengan ranting, lalu menghapusnya cepat-cepat sebelum kamu sempat membaca."),
            Choose(listOf(
                Option("\"Tadi kamu nulis apa?\"", listOf(love(1)), listOf(
                    Say("Aira", "Rahasia. Nanti aku kasih tahu, kalau waktunya pas.", Mood.SENYUM))),
                Option("\"Aku takut kehilangan kamu.\"", listOf(love(1), flag("jujur_pantai")), listOf(
                    Say("", "Aira berhenti mengunyah. Ombak menyapu kaki kalian."),
                    Say("Aira", "Aku juga. Makanya aku mau semua hari terakhir ini diingat.", Mood.SEDIH))),
                Option("Diam menikmati ombak", emptyList(), listOf(
                    Say("", "Matahari tenggelam. Kalian menunggu sampai bintang pertama muncul."))),
            )),
        ), listOf(flag("pantai_6"), Effect.Need(Needs.WARAS, 12), Effect.Time(120))),

        Scene("lapangan_10", "Lapangan Kota", Cond(dayFrom = Days.TRIAL, dayTo = Days.TRIAL, slots = setOf(Slot.SORE), all = setOf("hibur_bima"), at = "lapangan"), listOf(
            Say("", "Lapangan Kota ramai calon pemain. Bima memantul-mantulkan bola, wajahnya tegang."),
            Say("Bima", "Kamu datang! Tolong jaga gawang, aku mau latihan tendangan penalti."),
            Choose(listOf(
                Option("Jaga gawang sampai Bima yakin", listOf(friend("bima", 1), Effect.Need(Needs.ENERGI, -12)), listOf(
                    Say("", "Tendangan kesepuluh menghujam sudut atas. Kamu tidak bisa menjangkaunya, dan Bima berteriak kegirangan."),
                    Say("Bima", "Itu dia! Sekarang aku siap."))),
                Option("Semangati dari pinggir lapangan", emptyList(), listOf(
                    Say("Bima", "Oke, oke. Kalau aku gagal, kamu traktir bakso ya."))),
            )),
        ), listOf(flag("lapangan_10"), Effect.Time(90))),

        Scene("kafe_pamit", "Kafe Lentera", Cond(dayFrom = Days.FAREWELL, dayTo = Days.FAREWELL, slots = setOf(Slot.MALAM), all = setOf("undangan_pamit"), at = "kafe"), listOf(
            Say("", "Lampu gantung kuning menyala hangat. Meja pojok penuh kue, teh, dan foto-foto lama yang Aira bawa."),
            Say("Aira", "Semuanya sudah datang! Aku kira bakal sepi.", Mood.SENYUM),
            Say("Bima", "Mana mungkin. Siapa lagi yang bisa aku ledekin kalau kamu pergi?"),
            Say("Dita", "Aira, ini kenang-kenangan dari kantor. Jangan lupakan kota kecil ini ya."),
            Choose(listOf(
                Option("Bersulang untuk Aira", listOf(love(1)), listOf(
                    Say("", "Gelas-gelas teh beradu. Aira menunduk, tapi senyumnya kelihatan."),
                    Say("Aira", "Makasih. Kalian bikin aku susah pergi, tahu nggak?", Mood.SEDIH))),
                Option("Ceritakan kisah lucu kalian waktu kecil", listOf(love(1), friend("bima", 1)), listOf(
                    Say("", "Kamu bercerita soal Aira yang pernah tersangkut di pohon mangga sekolah. Satu kafe tertawa."),
                    Say("Aira", "Itu rahasia! Kamu jahat!", Mood.SENYUM))),
            )),
            Say("Aira", "Sampai ketemu di festival ya. Jangan ada yang telat."),
        ), listOf(flag("pamit_11"), Effect.Money(-40_000, "Patungan pamitan Aira"), Effect.Time(90))),

        // Day 12: making a lantern with Dita at the park workshop. It is lit at the festival.
        Scene("taman_lentera", "Taman Kota", Cond(dayFrom = Days.TICKET, dayTo = Days.TICKET, slots = setOf(Slot.SIANG), all = setOf("janji_lentera"), at = "taman"), listOf(
            Say("", "Di bawah tenda sanggar, rangka bambu bertumpuk di atas tikar. Dita sudah memegang gunting dan kertas minyak kuning."),
            Say("Dita", "Kata ibu sanggarnya, lentera yang ditulisi harapan terbangnya lebih tinggi. Mitos sih, tapi lucu."),
            Say("", "Kalian menempel kertas pelan-pelan. Lentera Dita agak miring. Punyamu lebih parah."),
            Say("Dita", "Mau tulis apa di lenteramu?"),
            Choose(listOf(
                Option("\"Sampai jumpa lagi, Aira.\"", listOf(flag("lentera_jumpa")), listOf(
                    Say("Dita", "Singkat, tapi pas. Dia pasti senyum baca itu."))),
                Option("\"Terima kasih, kota kecil.\"", listOf(flag("lentera_kota")), listOf(
                    Say("Dita", "Buat semua orang, ya. Aku jadi ikut terharu."))),
                Option("Biarkan kosong dulu", emptyList(), listOf(
                    Say("Dita", "Oke, misterius. Tulis di bukit nanti, jangan sampai lupa."))),
            )),
            Say("Dita", "Punyaku? Rahasia. Nanti kamu lihat sendiri terbangnya."),
        ), listOf(flag("lentera_12"), friend("dita", 1), Effect.Need(Needs.WARAS, 8), Effect.Time(60))),

        // Day 13: the last breakfast with Aira at Warung Bu Sri.
        Scene("warung_sarapan", "Warung Bu Sri", Cond(dayFrom = Days.EVE, dayTo = Days.EVE, slots = setOf(Slot.PAGI), all = setOf("janji_sarapan"), at = "warung"), listOf(
            Say("", "Uap nasi goreng mengepul dari wajan. Bu Sri langsung mengenali kalian dan menaruh dua gelas teh manis tanpa ditanya."),
            Say("Aira", "Bu Sri masih ingat pesanan kita dari zaman seragam merah putih. Hebat ya.", Mood.SENYUM),
            Say("", "Bu Sri menambahkan telur ceplok di piring Aira. \"Buat bekal di kota orang,\" katanya sambil tertawa."),
            Say("Aira", "Di Kota Pelabuhan nanti, siapa yang tahu aku suka kecapnya banyak?"),
            Choose(listOf(
                Option("\"Kalau kamu pulang, kita sarapan di sini lagi.\"", listOf(flag("janji_warung")), listOf(
                    Say("Aira", "Janji? Bu Sri jadi saksinya.", Mood.SENYUM),
                    Say("", "Dari balik wajan, Bu Sri mengacungkan jempol."))),
                Option("\"Nanti aku kirim resep kecap ala Bu Sri.\"", emptyList(), listOf(
                    Say("Aira", "Mana ada resepnya. Rahasia dagang, tahu."),
                    Say("", "Kalian tertawa sampai teh manisnya hampir tumpah."))),
            )),
            Say("Aira", "Makasih ya, {nama}. Pagi ini rasanya kayak hari biasa. Aku butuh itu."),
        ), listOf(flag("sarapan_13"), Effect.Money(-25_000, "Sarapan di Warung Bu Sri"), Effect.Need(Needs.MAKAN, 35), Effect.Need(Needs.MINUM, 15),
            Effect.Need(Needs.WARAS, 8), Effect.Time(45))),
    )

    // ------------------------------------------------------------------- calls

    val calls = listOf(
        Call("ibu_call_3", "ibu", true, Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN), listOf(
            Say("Ibu", "Halo, Nak? Di sana hujan juga?"),
            Say("Ibu", "Ibu cuma mau dengar suaramu. Akhir pekan pulang?"),
            Choose(listOf(
                Option("\"Iya Bu, aku pulang.\"", listOf(friend("ibu", 1)), listOf(Say("Ibu", "Ibu masak opor ya."))),
                Option("\"Belum tahu, Bu.\"", emptyList(), listOf(Say("Ibu", "Ya sudah. Jaga kesehatan."))),
            )),
        )),
        Call("aira_call_4", "aira", true, Cond(dayFrom = Days.EVE, dayTo = Days.EVE, slots = setOf(Slot.MALAM)), listOf(
            Say("Aira", "Halo, {nama}... belum tidur?"),
            Say("Aira", "Aku nggak bisa tidur. Kepikiran besok malam."),
            Say("Aira", "Kalau aku sudah di sana, kamu bakal tetap chat aku kan?"),
            Choose(listOf(
                Option("\"Setiap hari.\"", listOf(love(1)), listOf(Say("Aira", "Aku tagih ya. Setiap hari."))),
                Option("\"Mungkin aku bakal menyusul.\"", listOf(love(1), flag("bilang_susul")), listOf(Say("Aira", "Eh? Serius? ...Jangan bercanda soal itu."))),
                Option("\"Kita lihat nanti.\"", listOf(love(-1)), listOf(Say("Aira", "Oh. Iya, kita lihat nanti."))),
            )),
            Say("Aira", "Sampai besok di bukit ya."),
        )),
    )

    /**
     * Why [contact] does not pick up a call the story has not asked for. It fits the person and the
     * hour: at work, on the road, in a meeting, asleep. Nothing else happens.
     */
    fun busyReason(contact: String, w: World): String {
        val name = contact(contact)?.name ?: return "Nomor yang kamu tuju tidak menjawab."
        val m = w.minutes
        if (m >= 22 * 60 || m < 6 * 60) return when (contact) {
            "harun" -> "Pak Harun tidak mengangkat. Di luar jam kantor beliau tidak menerima telepon."
            "ibu" -> "Ibu tidak mengangkat. Ibu biasa tidur sebelum jam sepuluh."
            else -> "$name tidak mengangkat. Sudah larut, mungkin sudah tidur."
        }
        val pick = (w.day + m / 90) % 2
        return when (contact) {
            "aira" -> when (w.slot) {
                Slot.PAGI -> if (pick == 0) "Aira tidak mengangkat. Pagi begini dia sedang mengepak kardus di rumah." else "Aira tidak mengangkat. Mungkin dia sedang di jalan ke kantor pos."
                Slot.SIANG -> if (pick == 0) "Aira tidak mengangkat. Dia sedang mengurus surat pindah, nanti dia chat." else "Aira tidak mengangkat. Mungkin sedang membantu ibunya memilah barang."
                Slot.SORE -> "Aira tidak mengangkat. Sore begini dia suka jalan sendiri tanpa melihat HP."
                Slot.MALAM -> "Aira tidak mengangkat. Mungkin dia sedang makan malam bersama keluarganya."
            }
            "bima" -> when (w.slot) {
                Slot.PAGI, Slot.SIANG, Slot.SORE -> if (pick == 0) "Bima tidak mengangkat. Jam segini dia latihan di lapangan." else "Bima tidak mengangkat. HP-nya pasti di dalam tas, dia sedang latihan."
                Slot.MALAM -> "Bima tidak mengangkat. Mungkin dia masih di gym."
            }
            "dita" -> when (w.slot) {
                Slot.PAGI, Slot.SIANG -> if (pick == 0) "Dita menolak panggilan. Dia sedang rapat dengan tim." else "Dita tidak mengangkat. Mungkin sedang di depan klien."
                Slot.SORE -> "Dita tidak mengangkat. Dia sedang mengejar tenggat sebelum jam pulang."
                Slot.MALAM -> "Dita tidak mengangkat. Mungkin dia masih di jalan pulang."
            }
            "harun" -> when (w.slot) {
                Slot.PAGI, Slot.SIANG, Slot.SORE -> "Pak Harun tidak mengangkat. Beliau sedang rapat. Urusan kerja lebih baik lewat surel."
                Slot.MALAM -> "Pak Harun tidak mengangkat. Di luar jam kantor beliau tidak menerima telepon."
            }
            "ibu" -> when (w.slot) {
                Slot.PAGI -> "Ibu tidak mengangkat. Pagi begini Ibu biasanya ke pasar."
                Slot.SIANG -> "Ibu tidak mengangkat. Mungkin Ibu sedang tidur siang."
                Slot.SORE -> "Ibu tidak mengangkat. Sore begini Ibu biasanya menyiram tanaman di halaman."
                Slot.MALAM -> "Ibu tidak mengangkat. Mungkin Ibu sedang di rumah tetangga."
            }
            else -> "$name tidak mengangkat."
        }
    }

    // -------------------------------------------------------------------- mail

    val mails = listOf(
        Mail("m_selamat", "Tim Langit Senja", "halo@langitsenja.sj", "Selamat datang di HP-mu",
            "Aplikasi lain akan muncul di HP ini seiring cerita, lewat obrolan dengan orang-orang di sekitarmu. Waktu berjalan saat kamu bekerja, bepergian, atau tidur.\n\n" +
                "Jaga makan, minum, dan energimu: bepergian jauh itu melelahkan. Kerja memberi uang di Pay. Peta membawamu ke tempat-tempat di kota. Kalender mencatat janji penting. Tidur lewat Kalender untuk lanjut ke hari berikutnya.",
            Cond.ALWAYS),
        Mail("m_harun_format", "Pak Harun", "harun@kantor-senja.sj", "Format laporan mingguan",
            "Selamat pagi.\n\nTolong laporan mingguan memakai format baru. Datanya ada di aplikasi Kerja, tugas \"Laporan mingguan\". Batas waktunya hari ke-5.\n\nTerima kasih,\nHarun",
            Cond(dayFrom = 2), listOf(MailAction("Balas: Siap, Pak", "Siap, Pak. Akan saya kerjakan.", listOf(friend("harun", 1))))),
        Mail("m_lowongan_awal", "Dita", "dita@kantor-senja.sj", "Info yang kamu cari",
            "Kemarin kamu tanya soal kerja di Kota Pelabuhan, kan? Kebetulan aku dapat ini.\n\n---\nKantor Pelabuhan Kota Pelabuhan membuka lowongan staf administrasi. Lamaran dikirim lewat surel paling lambat malam bulan purnama.",
            Cond(dayFrom = 2, all = setOf("tekad")),
            listOf(MailAction("Kirim lamaran", "Dengan hormat, bersama surel ini saya mengirimkan lamaran untuk posisi staf administrasi.", listOf(flag("lamaran"))))),
        Mail("m_lowongan", "Dita", "dita@kantor-senja.sj", "Fwd: Lowongan Kantor Pelabuhan",
            "Ini infonya ya.\n\n---\nKantor Pelabuhan Kota Pelabuhan membuka lowongan staf administrasi. Lamaran dikirim lewat surel paling lambat malam bulan purnama.",
            Cond(dayFrom = Days.RAIN, all = setOf("kafe_dita"), none = setOf("tekad")),
            listOf(MailAction("Kirim lamaran", "Dengan hormat, bersama surel ini saya mengirimkan lamaran untuk posisi staf administrasi.", listOf(flag("lamaran"))))),
        Mail("m_rekomendasi", "Pak Harun", "harun@kantor-senja.sj", "Rekomendasi ke kantor cabang",
            "Presentasi kemarin bagus. Kantor cabang Kota Pelabuhan butuh staf. Saya bisa merekomendasikan kamu jika berminat. Balas sebelum malam bulan purnama.",
            Cond(dayFrom = Days.LIST, all = setOf("presentasi", "laporan")),
            listOf(MailAction("Terima rekomendasi", "Terima kasih, Pak. Saya bersedia direkomendasikan ke kantor cabang.", listOf(flag("rekomendasi"), Effect.Cg(11))))),
        Mail("m_harun_marah", "Pak Harun", "harun@kantor-senja.sj", "Laporan mingguan belum masuk",
            "Laporan mingguan belum saya terima sampai batas waktu. Tolong lebih disiplin.",
            Cond(dayFrom = Days.BEACH, none = setOf("laporan"))),
        Mail("m_toko", "Toko Buku Kenanga", "info@kenanga.sj", "Promo pembatas buku",
            "Pembatas buku kayu ukir tangan, cocok untuk hadiah. Harga Rp 35.000. Bisa dibeli lewat Jelajah di kenanga.sj.",
            Cond(dayFrom = 2)),
    )

    // -------------------------------------------------------------------- news

    val news = listOf(
        News("n_warung", "Kota", "Warung Bu Sri kini buka sejak pukul enam", "Pelanggan pagi tidak perlu menunggu lagi. Nasi uduk dan teh manis sudah siap sebelum orang berangkat kerja.", Cond(dayTo = 3), 20),
        News("n_kereta", "Kota", "Kereta sore ke Kota Pelabuhan ditambah", "Mulai minggu depan ada keberangkatan tambahan setiap sore dari Stasiun Senja. Tiket bisa dibeli di loket atau lewat Jelajah.", Cond(dayTo = 4), 21),
        News("n_cerah", "Cuaca", "Senja paling cerah bulan ini", "Warga memadati Bukit Senja untuk menikmati matahari terbenam yang jingga keunguan.", Cond(dayTo = 2), 0),   // the hill at dusk, nobody in it
        News("n_festival", "Kota", "Festival Lentera digelar malam bulan purnama", "Panitia memastikan Festival Lentera tahun ini digelar di Bukit Senja pada malam bulan purnama, hari ke-14, mulai pukul 19.00.", Cond(dayFrom = 2), 6),
        News("n_bioskop", "Hiburan", "Bioskop Lentera putar film kota pelabuhan", "Film tentang penjaga mercusuar di kota pelabuhan diputar setiap malam pukul 19.00 sepanjang minggu ini.", Cond(dayFrom = Days.SCHOOL, dayTo = Days.BEACH), 4),
        News("n_pantai", "Cuaca", "Akhir pekan cerah, Pantai Senja ramai", "Ombak tenang dan langit cerah diperkirakan sepanjang akhir pekan. Pedagang jagung bakar kembali buka.", Cond(dayFrom = Days.CINEMA, dayTo = Days.BEACH), 5),
        News("n_seleksi", "Olahraga", "Seleksi ulang tim futsal kota digelar hari ke-10", "Panitia membuka seleksi ulang di Lapangan Kota untuk pemain yang belum lolos tahap pertama.", Cond(dayFrom = Days.AFTER_RAIN, dayTo = Days.TRIAL), 7),
        News("n_lentera", "Kota", "Warga mulai membuat lentera kertas", "Sanggar di taman kota membagikan rangka bambu gratis bagi warga yang ingin membuat lentera sendiri untuk festival.", Cond(dayFrom = Days.FAREWELL), 8),
        News("n_hujan", "Cuaca", "Hujan seharian, jalan ke bukit ditutup", "Jalur menuju Bukit Senja ditutup sementara karena licin. Diperkirakan dibuka kembali besok.", Cond(dayFrom = Days.RAIN, dayTo = Days.RAIN), 3),
        News("n_pelabuhan", "Ekonomi", "Kota Pelabuhan butuh banyak tenaga muda", "Pembangunan dermaga baru membuka puluhan lowongan, dari teknisi sampai staf administrasi.", Cond(dayFrom = Days.RAIN), 8),
        News("n_purnama", "Kota", "Malam ini bulan purnama", "Langit diperkirakan cerah. Festival Lentera siap menerbangkan ratusan lentera kertas.", Cond(dayFrom = World.LAST_DAY), 9),
    )

    // -------------------------------------------------------------------- jobs

    val jobs = listOf(
        Job("rekap", "Rekap data penjualan", "Kantor", "Urutkan angka penjualan dari terkecil ke terbesar.", 75_000, 180, JobGame.SORT, 1,
            Cond(dayFrom = 2, slots = setOf(Slot.PAGI))),
        Job("arsip", "Arsip dokumen", "Kantor", "Cocokkan pasangan dokumen yang sama.", 60_000, 150, JobGame.MATCH, 1,
            Cond(dayFrom = 2, slots = setOf(Slot.SIANG))),
        Job("laporan", "Laporan mingguan", "Kantor", "Susun angka laporan dengan teliti. Untuk Pak Harun.", 100_000, 180, JobGame.SORT, 2,
            Cond(dayFrom = 2, dayTo = Days.CINEMA, slots = setOf(Slot.PAGI, Slot.SIANG), none = setOf("laporan")), listOf(flag("laporan"))),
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
        Weather(3, "cerah", 28, "Cerah dan hangat"),
        Weather(4, "berawan", 27, "Berawan tipis"),
        Weather(5, "cerah", 28, "Cerah"),
        Weather(6, "cerah", 29, "Cerah, cocok ke pantai"),
        Weather(Days.RAIN, "hujan", 22, "Hujan seharian"),
        Weather(8, "berawan", 24, "Berawan, sisa hujan"),
        Weather(9, "cerah", 26, "Cerah berangin"),
        Weather(10, "berawan", 26, "Berawan"),
        Weather(11, "cerah", 27, "Cerah, malam berbintang"),
        Weather(12, "berawan", 25, "Cerah berawan"),
        Weather(13, "cerah", 26, "Cerah, bulan hampir bulat"),
        Weather(World.LAST_DAY, "cerah", 25, "Cerah, bulan purnama"),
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
        CalEvent(Days.TICKET, "16.00", "Temani Aira beli tiket di Stasiun", Cond(all = setOf("temani")), open = "map:stasiun"),
        CalEvent(2, "16.00", "Susun presentasi bersama Dita (Kerja)", Cond(all = setOf("bantu_dita")), open = "work"),
        CalEvent(Days.TICKET, "16.00", "Bima latihan di Taman Kota", Cond(minVar = "bima" to 2), open = "map:taman"),
        CalEvent(Days.CINEMA, "23.59", "Batas laporan mingguan Pak Harun", open = "work", waitable = false),
        CalEvent(Days.GYM, "18.00", "Ke Gym Raga bersama Bima", Cond(all = setOf("ajak_gym")), open = "map:gym"),
        CalEvent(Days.SCHOOL, "13.00", "Ke SD Tunas Senja bersama Aira", Cond(all = setOf("janji_sekolah")), open = "map:sekolah"),
        CalEvent(Days.CINEMA, "19.00", "Nonton bersama Dita di Bioskop Lentera", Cond(all = setOf("nonton_dita")), open = "map:bioskop"),
        CalEvent(Days.BEACH, "16.00", "Ke Pantai Senja bersama Aira", Cond(all = setOf("janji_pantai")), open = "map:pantai"),
        CalEvent(Days.TRIAL, "16.00", "Temani Bima latihan seleksi di Lapangan Kota", Cond(all = setOf("hibur_bima")), open = "map:lapangan"),
        CalEvent(Days.FAREWELL, "19.00", "Pamitan Aira di Kafe Lentera", Cond(all = setOf("undangan_pamit")), open = "map:kafe"),
        CalEvent(Days.TICKET, "13.00", "Bikin lentera bersama Dita di Taman Kota", Cond(all = setOf("janji_lentera")), open = "map:taman"),
        CalEvent(Days.EVE, "08.00", "Sarapan bersama Aira di Warung Bu Sri", Cond(all = setOf("janji_sarapan")), open = "map:warung"),
        CalEvent(World.LAST_DAY, "19.00", "Festival Lentera di Bukit Senja (bulan purnama)", open = "map:bukit"),
    )

    // ----------------------------------------------------------------- endings

    val endings = listOf(
        Ending("susul", "Menyusul", "Kamu memutuskan menyusul ke Kota Pelabuhan. Di bawah bulan purnama, Aira menangis sambil tertawa.", 9, "Bagaimana kalau kamu ikut pindah ke Kota Pelabuhan?"),
        Ending("janji", "Janji di Bawah Bulan", "Kalian menerbangkan lentera bersama dan berjanji bertemu lagi di bulan purnama berikutnya.", 6, "Dekati Aira sepanjang minggu, walau kamu tetap tinggal."),
        Ending("pisah", "Perpisahan", "Kalian melihat lentera dalam diam. Esok paginya, Aira berangkat dari stasiun kecil.", 8, "Apa yang terjadi kalau kamu menjaga jarak?"),
        Ending("terlambat", "Terlambat", "Kamu tidak datang ke festival. Pagi itu hanya ada satu pesan dari Aira: \"Aku berangkat ya.\"", 7, "Bagaimana kalau kamu tidak datang ke festival?"),
    )

    /** How someone answers a photo of [ph], and what the first such photo does. */
    /**
     * Places each person has something to say about in a photo. A photo of anywhere else gets no
     * Foto button: there is nothing for them to answer. Ibu likes any photo of where you are.
     */
    val photoTopics: Map<String, Set<String>> = mapOf(
        "aira" to setOf("bukit", "stasiun", "taman", "kafe", "pasar", "kantor", "sekolah", "pantai", "rumah"),
        "bima" to setOf("taman", "lapangan", "gym"),
        "dita" to setOf("kafe", "bioskop", "kantor"),
    )

    /** Whether [who] would answer a photo of [place] with something of their own. */
    fun photoTopic(who: String, place: String): Boolean = if (who == "ibu") true else place in photoTopics[who].orEmpty()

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
                "sekolah" -> listOf("SD kita!", "Ayunannya masih ada ya") to listOf(love(1))
                "pantai" -> listOf("Pantai Senja...", "Nanti aku kirim foto pantai Kota Pelabuhan, biar kamu bandingin") to listOf(love(1))
                "rumah" -> listOf("Kamarmu kelihatan rapi, tumben, hehe") to emptyList()
                else -> listOf("Wah, kamu lagi jalan-jalan ya?") to emptyList()
            }
            "bima" -> when (ph.location) {
                "taman", "lapangan" -> listOf("Lapangan kita!", "Sore ini main lagi?") to listOf(friend("bima", 1))
                "gym" -> listOf("Wah, rajin! Aku nyusul") to listOf(friend("bima", 1))
                else -> listOf("Mantap fotonya, bro") to emptyList()
            }
            "dita" -> when (ph.location) {
                "kafe" -> listOf("Itu meja favoritku!") to listOf(friend("dita", 1))
                "bioskop" -> listOf("Filmnya masih diputar? Bagus kan") to emptyList()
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
        "ajak_gym" to "Janji ke Gym Raga sore ini tercatat di Kalender",
        "janji_sekolah" to "Janji ke SD bersama Aira besok siang tercatat di Kalender",
        "nonton_dita" to "Janji nonton bersama Dita besok malam tercatat di Kalender",
        "janji_pantai" to "Janji ke Pantai Senja besok sore tercatat di Kalender",
        "hibur_bima" to "Bima menunggumu di Lapangan Kota, hari ke-10 sore",
        "undangan_pamit" to "Pamitan Aira besok malam di Kafe Lentera tercatat di Kalender",
        "tanya_cabang" to "Cara mendapat rekomendasi tercatat di Memo",
        "kotak_kenangan" to "Kamu menyimpan kelereng dari kotak kenangan",
        "jujur_pantai" to "Aira mendengar isi hatimu",
        "janji_lentera" to "Janji bikin lentera bersama Dita siang ini tercatat di Kalender",
        "lentera_jumpa" to "Lentera buatanmu akan menyala di festival",
        "lentera_kota" to "Lentera buatanmu akan menyala di festival",
        "janji_sarapan" to "Janji sarapan bersama Aira pagi ini tercatat di Kalender",
        "janji_warung" to "Aira memegang janji sarapan kalian berikutnya",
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
            Say("Aira", "Kamu datang, {nama}.", Mood.SENYUM),
        )
        if (w.has("gantungan_bulan")) lines += Say("", "Gantungan kunci bulan dari pasar malam bergoyang di tas Aira.")
        if (w.has("beli_pembatas")) lines += listOf(
            Say("", "Kamu memberikan pembatas buku kayu. Aira memandanginya lama sekali."),
            Say("Aira", "Aku pakai di buku pertama yang aku baca di sana. Janji."))
        if (w.has("tiket_peron")) lines += Say("Aira", "Besok jam 7 pagi, ya. Tiket peronnya jangan hilang.")
        if (w.has("kotak_kenangan")) lines += Say("Aira", "Foto kelas dari kotak kenangan itu aku selipkan di dompet. Kelerengnya masih kamu simpan?")
        if (w.has("jujur_pantai")) lines += listOf(
            Say("Aira", "Waktu di pantai, aku menulis sesuatu di pasir. Kamu mau tahu apa?"),
            Say("Aira", "\"Semoga dia ikut.\" Itu tulisanku. Bodoh ya.", Mood.SEDIH))
        if (w.has("pesan_buku")) lines += Say("Aira", "Kalimatmu sudah aku salin di halaman pertama buku kenanganku.", Mood.SENYUM)
        if (w.has("pamit_11")) lines += Say("", "Bima dan Dita melambai dari kejauhan, lalu sengaja menjauh supaya kalian berdua saja.")
        if (w.has("lentera_12")) lines += when {
            w.has("lentera_jumpa") -> listOf(
                Say("", "Kamu menyalakan lentera buatanmu sendiri. Aira membaca tulisannya pelan: \"Sampai jumpa lagi, Aira.\""),
                Say("Aira", "Kamu bikin sendiri? Miring, tapi aku suka.", Mood.SENYUM))
            w.has("lentera_kota") -> listOf(Say("", "Kamu menyalakan lentera buatanmu sendiri. Tulisan \"Terima kasih, kota kecil\" bergoyang tertiup angin."))
            else -> listOf(Say("", "Kamu menyalakan lentera buatanmu sendiri dan menulis satu kalimat di kertasnya, yang hanya kamu yang tahu."))
        }
        if (w.has("janji_warung")) lines += Say("Aira", "Ingat ya, sarapan di Bu Sri tiap aku pulang. Bu Sri sudah jadi saksi.", Mood.SENYUM)
        else if (w.has("sarapan_13")) lines += Say("Aira", "Nasi goreng Bu Sri tadi pagi masih terasa. Makasih sudah menemani.")
        lines += Romance.festivalLines(w)   // a sweetheart's hand, a ring, or kind words for your partner
        val close = closeness(w)
        val ending = mutableListOf<Option>()
        if (close >= CLOSE_PROMISE) {
            if (canFollow(w) && Romance.festivalFollowOk(w)) {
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
            ending += Option("\"Terima kasih untuk dua minggu ini.\"", listOf(flag("final_pisah")), listOf(
                Say("", "Kalian berdiri berdampingan tanpa banyak kata."),
                Say("Aira", "Terima kasih untuk semuanya, {nama}. Jaga dirimu ya.")))
            ending += Option("\"Jangan pergi.\"", listOf(flag("final_tahan")), listOf(
                Say("Aira", "...Maaf. Aku sudah memutuskan.", Mood.SEDIH),
                Say("", "Lentera kalian terbang terpisah, ke arah yang berbeda.")))
        }
        lines += Say("Aira", if (close >= CLOSE_PROMISE) "Sebelum lenteranya terbang... ada yang mau kamu bilang?" else "Lenteranya sudah mau diterbangkan.")
        lines += Line.Choose(ending)
        return Scene("festival", "Festival Lentera", Cond.ALWAYS, lines, listOf(Effect.Cg(10)))
    }

    /** Short epilogue lines for the friends, shown under the ending. */
    fun epilogue(w: World): List<String> {
        val out = ArrayList<String>()
        if (w.v("bima") >= 3) out += "Bima: \"Kabari aku kalau sampai. Sepupuku sudah siapkan kamar.\""
        else if (w.v("bima") >= 1) out += "Bima masih latihan setiap sore di taman, dan kadang mengirim video golnya."
        if (w.v("dita") >= 2) out += "Dita: \"Presentasi berikutnya kita kerjakan bareng lagi ya, di mana pun kantornya.\""
        if (w.has("bima_lolos")) out += "Bima main di pertandingan pertamanya bersama tim kota, dan memasang fotomu di grup tim sebagai \"kiper latihan terbaik\"."
        if (w.has("laporan")) out += "Pak Harun menyimpan laporanmu sebagai contoh untuk karyawan baru."
        if (w.v("ibu") >= 1) out += "Ibu memasak opor kesukaanmu akhir pekan itu."
        if (w.has("tiket_peron") && w.ending != "terlambat") out += "Pagi itu kamu mengantar Aira di peron, tepat jam 7."
        if (w.has("gantungan_bulan")) out += "Aira mengirim foto tasnya di kereta. Gantungan bulan itu ikut pergi."
        if (w.has("kotak_kenangan")) out += "Kelereng dari kotak kenangan kini ada di meja kerjamu."
        if (w.has("alamat_aira") && w.ending == "susul") out += "Alamat di Memo itu akhirnya kamu datangi sebulan kemudian."
        if (w.ending == "susul" && w.has("suka_laut")) out += "Akhir pekan pertama di Kota Pelabuhan, kamu dan Aira duduk di dermaga mendengar ombak."
        if (w.ending == "susul" && w.has("suka_hutan")) out += "Akhir pekan pertama di Kota Pelabuhan, kamu dan Aira mendaki hutan pinus di atas kota."
        if (w.has("lentera_12") && w.ending != "terlambat") out += "Kata Dita, lentera buatan kalian terbang paling tinggi malam itu. Mitos sanggar itu ternyata benar."
        if (w.has("janji_warung")) out += when (w.ending) {
            "susul" -> "Di Kota Pelabuhan, kalian mencari warung yang nasi gorengnya seenak buatan Bu Sri. Belum ketemu juga."
            "janji" -> "Setiap Aira pulang, kalian sarapan di Warung Bu Sri. Bu Sri selalu ingat: kecapnya yang banyak."
            else -> "Kadang kamu sarapan sendiri di Warung Bu Sri. Bu Sri selalu menanyakan kabar Aira."
        }
        out += Romance.epilogue(w)   // dating on, or the wedding a few months later
        return out
    }

    /** The music for a scene at [place]: each place has its own piece, rain has its own. */
    /** Added to a track id: the same music with rain under it. */
    const val RAIN_LAYER = "+rintik"

    fun sceneTrack(place: String, slot: Slot, rain: Boolean): String = when {
        rain -> "hujan$RAIN_LAYER"
        place == "bukit" -> if (slot == Slot.MALAM) "lentera" else "senja"
        place == "taman" -> "taman"
        place == "kantor" -> "kantor"
        place == "stasiun" -> "peron"
        place == "kafe" -> "hujan"
        place == "lapangan" || place == "gym" -> "taman"
        place == "pantai" || place == "sekolah" -> "senja"
        slot == Slot.PAGI -> "pagi"
        else -> "senja"
    }

    /** How close to Aira the last night needs: a promise needs [CLOSE_PROMISE], following her [CLOSE_FOLLOW]. */
    const val CLOSE_PROMISE = 5
    const val CLOSE_FOLLOW = 8

    /** Aira's feelings, counting a gift and the ice cream treat. */
    fun closeness(w: World): Int = w.v("aira") + (if (w.has("beli_pembatas")) 1 else 0) + (if (w.has("traktir")) 1 else 0)

    fun pickEnding(w: World): Ending = when {
        w.has("final_susul") && canFollow(w) && closeness(w) >= CLOSE_FOLLOW -> endings[0]
        w.has("final_susul") || w.has("final_janji") -> endings[1]
        else -> endings[2]
    }
}
