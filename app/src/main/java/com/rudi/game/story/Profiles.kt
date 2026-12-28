package com.rudi.game.story

/**
 * Character profiles, opened by tapping a name at the top of a chat.
 *
 * Who someone is opens up slowly: what they like, their hobbies, what they
 * dislike, where they come from and their birthday all start locked ("???")
 * and open as you talk more (chat replies, calls, photos and gifts), as you get
 * closer (the relationship value), as you spend time together (scenes) and as
 * they tell you things in chat. Items they like are the gifts they are glad to
 * get ([Catalog.giftFits] is read from here); places they like are where they
 * like to be invited.
 */
object Profiles {

    enum class Section(val title: String) {
        TENTANG("Tentang"), SUKA("Kesukaan"), HOBI("Hobi"), TIDAK_SUKA("Tidak suka"),
        LATAR("Latar belakang"), ULTAH("Ulang tahun"), CERITA("Yang kamu tahu"),
    }

    /** When a fact opens, and the hint shown while it is still locked. [ok] gets the world and the contact id. */
    class Gate(val hint: String, val start: Boolean = false, val hidden: Boolean = false, val ok: (World, String) -> Boolean)

    /**
     * One thing you can know about someone. [item] / [place] mark a liked item or
     * place by id; its name is shown with [text] as a small note.
     */
    class Fact(val section: Section, val text: String, val gate: Gate, val item: String? = null, val place: String? = null) {
        val key: String = section.name.lowercase() + ":" + (item?.let { "i_$it" } ?: place?.let { "p_$it" } ?: text.take(32))
    }

    class Profile(val role: String, val about: String, val facts: List<Fact>)

    // ------------------------------------------------------------- gates

    private val ALWAYS = Gate("", start = true) { _, _ -> true }
    /** Talked with them at least [n] times (see [talks]). */
    private fun talk(n: Int) = Gate("Makin sering ngobrol") { w, id -> talks(w, id) >= n }
    /** Closeness at least [n] (see [close]). */
    private fun near(n: Int) = Gate("Dekati lagi") { w, id -> close(w, id) >= n }
    /** After time spent together: a scene or call ([event]) or a flag it set. */
    private fun together(event: String) = Gate("Habiskan waktu bersama") { w, _ -> event in w.doneEvents || w.has(event) }
    /** They tell you in a chat: the beat [beat] arrived. */
    private fun told(beat: String) = Gate("Dia akan cerita sendiri di chat") { w, _ -> beat in w.delivered }
    /** Something the story reveals (a flag). */
    private fun story(flag: String) = Gate("Terungkap seiring cerita") { w, _ -> w.has(flag) }
    /** A memory of a choice you made: not shown at all (and not counted) until you made it. */
    private fun memory(flag: String) = Gate("Kenangan dari pilihanmu", hidden = true) { w, _ -> w.has(flag) }
    /** You picked at least [n] chat replies they liked. */
    private fun pleased(n: Int) = Gate("Pilih balasan yang dia suka") { w, id -> liked(w, id) >= n }
    /** You picked at least [n] chat replies they didn't like. */
    private fun displeased(n: Int) = Gate("Perhatikan reaksinya di chat") { w, id -> disliked(w, id) >= n }
    /** Either gate; the hint is the first one's. */
    private infix fun Gate.or(other: Gate) = Gate(hint) { w, id -> ok(w, id) || other.ok(w, id) }

    private fun f(s: Section, text: String, g: Gate) = Fact(s, text, g)
    private fun likes(item: String, note: String, g: Gate) = Fact(Section.SUKA, note, g, item = item)
    /** An item [id] would rather not get. Opens once you give it to them, or when you are close. */
    private fun dislikes(item: String, note: String, near: Int) =
        Fact(Section.TIDAK_SUKA, note, Gate("Perhatikan reaksinya, atau dekati lagi") { w, id -> w.has("tidaksuka_${item}_$id") || close(w, id) >= near }, item = item)
    private fun likesPlace(place: String, note: String, g: Gate) = Fact(Section.SUKA, note, g, place = place)

    private val T = Section.TENTANG
    private val H = Section.HOBI
    private val X = Section.TIDAK_SUKA
    private val L = Section.LATAR
    private val U = Section.ULTAH
    private val C = Section.CERITA

    // ----------------------------------------------------------- content

    // Aira's lines are shown as "Arya" for a female player, so they use no gendered words.
    val all: Map<String, Profile> = mapOf(
        "aira" to Profile("Teman masa kecil", "Tetanggamu waktu kecil, dua gang dari rumah lamamu di Kota Senja. Sembilan tahun kalian hanya berkirim pesan sejak kamu pindah ke desa. Pendiam di depan orang baru, tapi selalu jujur padamu.", listOf(
            f(T, "Selalu memesan es krim vanila, lalu mencicipi punyamu. Sejak kecil begitu.", talk(1)),
            f(T, "Takut petir, tapi suka sekali suara hujan di atap.", talk(4)),
            f(T, "Kalau gugup, memainkan tali tas tanpa sadar.", near(7)),
            f(T, "Suka kalau kamu jujur dan menepati janji, sekecil apa pun.", pleased(2)),
            f(T, "Kecewa kalau kamu menjawab setengah hati.", displeased(1) or near(9)),
            likes("buku", "Novel apa saja, asal ada laut di ceritanya.", talk(2)),
            likes("cokelat", "Cokelat susu, bukan yang pahit.", near(3)),
            likes("kue", "Kue cokelat Kafe Lentera, dimakan pelan-pelan.", talk(5)),
            likes("bunga", "Melati. Wanginya mengingatkan pada rumah nenek.", near(5)),
            likesPlace("bukit", "Bangku dekat pohon, tempat kalian melihat senja.", ALWAYS),
            likesPlace("pantai", "Ombak sore dan jagung bakar.", told("aira_pantai")),
            likesPlace("sekolah", "Ayunan tua di halaman SD kalian.", together("sekolah_4") or near(8)),
            f(H, "Memotret langit sore dengan HP.", ALWAYS),
            f(H, "Membaca di bangku bukit sampai lampu kota menyala.", talk(3)),
            f(H, "Menulis daftar: belanja, mimpi, hal-hal sebelum pergi.", told("aira_9")),
            f(X, "Janji yang tidak ditepati.", near(4)),
            f(X, "Kopi pahit tanpa gula.", talk(6)),
            dislikes("keripik", "Yang terlalu pedas. Lidahnya langsung merah.", 6),
            f(X, "Pamitan yang terlalu lama. Bikin susah pergi.", together("kafe_pamit") or near(10)),
            f(L, "Dulu kalian berangkat sekolah bareng setiap pagi, lewat jalan pintas di belakang pasar.", ALWAYS),
            f(L, "Sejak kecil ingin bekerja di antara rak-rak buku. Perpustakaan Universitas Pelabuhan adalah mimpi itu.", near(4) or story("kafe_dita")),
            f(L, "Keluarganya dari pesisir. Kota Pelabuhan terasa seperti pulang ke tempat yang belum pernah ditinggali.", near(9)),
            f(U, "14 Agustus. Selalu merayakannya dengan melihat senja.", near(3) or talk(4)),
            f(C, "Akan pindah ke Kota Pelabuhan saat bulan purnama.", story("bukit_1")),
            f(C, "Dapat beasiswa ke Universitas Pelabuhan, sambil kerja di perpustakaannya.", story("kafe_dita")),
            f(C, "Masih menyimpan surat yang kamu tulis waktu SD.", story("surat_lama")),
            f(C, "Alamat baru: Jl. Dermaga Lama 12, Kota Pelabuhan.", story("alamat_aira")),
            f(C, "Keretanya berangkat jam 7 pagi, sehari setelah festival.", story("tiket_peron")),
            f(C, "Gantungan kunci bulan darimu dipasang di tasnya.", story("gantungan_bulan")),
            f(C, "Kamu bilang Kota Pelabuhan tidak jauh. Dua jam naik kereta.", memory("bilang_dekat")),
            f(C, "Kamu pernah bilang mungkin akan menyusul.", memory("bilang_susul")),
            f(C, "Kamu berjanji menyusul ke Kota Pelabuhan.", memory("tawar_susul")),
            f(C, "Kamu bilang ingin tinggal dekat laut setelah lulus.", memory("rencana_laut")),
            f(C, "Kalian bertemu lagi di Bukit Senja di libur semester enam.", memory("aira_kunjung_t3_selesai")),
            f(C, "Kalian berjanji saling membaca bab pertama skripsi.", memory("baca_skripsi_aira")),
            f(C, "Kalian saling membaca skripsi di Bukit Senja.", memory("aira_kunjung_t4_selesai")),
            f(C, "Kamu datang ke wisudanya di Kota Pelabuhan, membawa bunga melati.", memory("wisuda_aira_datang")),
            f(C, "Ia datang ke wisudamu dan berdiri di samping Nadia.", memory("aira_di_wisuda")),
            f(C, "Setelah wisuda, kamu memilih ke Kota Pelabuhan, dekat laut dan dekat dengannya.", memory("ikut_ke_pelabuhan")),
            f(C, "Kamu pindah ke kos berpintu hijau, dua pintu dari kosnya.", memory("pindah_pelabuhan")),
            f(C, "Setelah wisuda, kamu pulang ke Tanjung Lentera. Dua jam kereta darinya.", memory("pulang_ke_desa")),
            f(C, "Setelah wisuda, kamu tetap di Kota Senja. Ia bilang Bukit Senja tetap tempat kalian.", memory("tetap_di_kota")),
        )),
        "bima" to Profile("Sahabat", "Sahabatmu sejak SD di Kota Senja. Dulu menangis paling keras waktu kamu pindah ke desa. Kapten tim futsal kampung, berisik dan setia kawan.", listOf(
            f(T, "Selalu ada bola di bagasi motornya, buat jaga-jaga.", talk(1)),
            f(T, "Tertawanya paling keras justru waktu sedang sedih.", near(3)),
            f(T, "Suka kalau kamu datang saat dia butuh teman.", pleased(2)),
            f(T, "Kesal kalau mimpinya dianggap remeh.", displeased(1) or near(4)),
            likes("pizza", "Pizza keju, satu loyang sendirian.", talk(1)),
            likes("konsol", "Game sepak bola, tentu saja.", told("bima_6")),
            likes("keripik", "Keripik pedas buat nonton bola.", talk(3)),
            likes("tiket_bioskop", "Film laga, yang banyak ledakannya.", near(3)),
            likesPlace("taman", "Lapangan futsal Taman Kota, tiap sore.", ALWAYS),
            likesPlace("gym", "Gym Raga, biar tendangannya makin keras.", told("bima_gym")),
            likesPlace("lapangan", "Lapangan Kota, tempat seleksi tim kota.", told("bima_3") or near(4)),
            f(H, "Futsal, posisi apa saja asal bukan kiper.", ALWAYS),
            f(H, "Main game sampai lupa makan.", told("bima_6") or talk(2)),
            f(H, "Angkat beban di Gym Raga.", together("gym_3") or near(4)),
            f(X, "Teman yang memendam masalah sendirian.", told("bima_2b") or talk(2)),
            f(X, "Kalah adu penalti.", talk(3)),
            f(X, "Sayur pare. Katanya rasanya seperti kekalahan.", near(5)),
            dislikes("bunga", "Bingung mau ditaruh di mana. Bilangnya sih \"lucu\".", 6),
            f(L, "Anak sulung dari empat bersaudara. Adik-adiknya memanggilnya Kapten.", near(2)),
            f(L, "Pagi hari membantu di bengkel motor pamannya, sore hari latihan.", talk(2)),
            f(L, "Sudah dua kali ikut seleksi tim kota sejak lulus SMA.", told("bima_3") or near(4)),
            f(U, "3 Februari. Tiap tahun minta kue berbentuk bola.", near(3) or talk(4)),
            f(C, "Main futsal tiap sore di Taman Kota.", ALWAYS),
            f(C, "Tahu soal Aira yang akan pindah.", story("cerita_bima")),
            f(C, "Ditolak di seleksi tim kota, tapi masih latihan.", story("bima_4")),
            f(C, "Sepupunya di Kota Pelabuhan bisa memberimu tempat tinggal.", story("dukungan_bima")),
        )),
        "dita" to Profile("Kakak tingkat", "Mahasiswi semester lima, rekan satu meja di ruang TU. Cepat, rapi, dan tahu semua kabar kampus lebih dulu dari siapa pun.", listOf(
            f(T, "Mejanya penuh catatan tempel warna-warni, semuanya rapi.", talk(1)),
            f(C, "Memberimu gantungan kunci kerang yang warnanya seperti langit senja.", memory("gantungan_kerang")),
            f(C, "Menggambar peta kecil jalan setapak hutan pinus untukmu.", memory("peta_hutan_dita")),
            f(T, "Diam-diam penasaran dengan jawaban-jawabanmu.", told("dita_2q") or near(3)),
            f(T, "Suka kalau kamu menepati tenggat dan mau kerja bareng.", pleased(2)),
            likes("kopi", "Kopi susu, gulanya sedikit.", talk(1)),
            likes("buku", "Novel misteri, dibaca saat makan siang.", talk(2)),
            likes("tiket_bioskop", "Film di jadwal paling malam, biar bioskopnya sepi.", told("dita_nonton") or near(3)),
            likes("cokelat", "Cokelat buat teman begadang nugas.", near(3)),
            likesPlace("kafe", "Meja pojok Kafe Lentera.", ALWAYS),
            likesPlace("bioskop", "Bioskop Lentera, kursi barisan tengah.", told("dita_mall") or near(2)),
            likesPlace("pantai", "Laut. Suara ombak membuatnya tenang.", story("suka_laut") or near(4)),
            f(H, "Menonton film sendirian, lalu menceritakannya ke semua orang.", together("bioskop_5") or talk(3)),
            f(H, "Membaca novel misteri dan menebak pelakunya duluan.", talk(2)),
            f(H, "Mengoleksi gantungan kunci dari tiap kota yang didatangi.", told("dita_4l") or near(4)),
            f(X, "Rapat yang sebenarnya cukup lewat surel.", talk(1)),
            f(X, "Pekerjaan yang ditunda sampai menit terakhir.", near(2) or story("laporan")),
            f(X, "Kopi sachet.", talk(3)),
            dislikes("pizza", "Makanan berminyak di jam kuliah.", 5),
            f(L, "Pindah ke kota ini dua tahun lalu untuk kuliah. Keluarganya di kota sebelah.", talk(2)),
            f(L, "Dulu ingin jadi wartawan. Kebiasaan tahu kabar duluan katanya sisa mimpi itu.", near(3)),
            f(L, "Pernah ditawari pertukaran ke Universitas Pelabuhan, tapi menolak karena belum siap jauh dari ibunya.", near(5)),
            f(U, "22 Oktober. Merayakannya dengan menonton dua film sekaligus.", near(2) or talk(3)),
            f(C, "Sering nongkrong di Kafe Lentera.", ALWAYS),
            f(C, "Kamu membantunya menyusun presentasi.", story("bantu_dita")),
            f(C, "Yang memberitahumu soal pertukaran ke Universitas Pelabuhan.", story("kafe_dita")),
            f(C, "Sama-sama suka laut sepertimu.", story("suka_laut")),
            f(C, "Tahu kamu suka hutan, dan sering cerita soal hutan pinus.", story("suka_hutan")),
        )),
        "harun" to Profile("Kepala TU fakultas", "Atasanmu di kerja paruh waktu, staf kampus. Tegas soal tenggat, tapi menghargai kerja yang rapi.", listOf(
            f(T, "Datang paling pagi dan pulang paling akhir.", talk(1) or near(1)),
            f(T, "Menghargai kalau kamu bekerja rapi dan tepat waktu.", story("laporan") or pleased(1)),
            likes("kopi", "Kopi hitam, diminum sambil membaca koran.", near(1) or talk(1)),
            likes("buku", "Buku tua bersampul kulit, apa saja temanya.", near(2)),
            likesPlace("kantor", "Ruang arsip yang tenang di lantai dua.", ALWAYS),
            likesPlace("taman", "Jalan pagi keliling Taman Kota setiap Minggu.", near(3)),
            f(H, "Mengisi teka-teki silang koran pagi.", talk(1) or near(1)),
            f(H, "Mengoleksi buku tua dari pasar loak.", near(2)),
            f(H, "Merawat anggrek di teras rumah.", near(3)),
            f(X, "Laporan yang terlambat.", ALWAYS),
            f(X, "Alasan yang dibuat-buat.", near(1)),
            f(X, "Rapat yang molor dari jadwal.", talk(2) or near(2)),
            dislikes("keripik", "Camilan berisik di ruang rapat.", 4),
            f(L, "Bekerja di fakultas ini sejak masih staf magang, lebih dari dua puluh tahun lalu.", near(1)),
            f(L, "Dulu kuliah di Universitas Pelabuhan.", story("tanya_cabang") or near(3)),
            f(L, "Anaknya kuliah di luar kota. Diam-diam sering menanyakan kabarnya.", near(4)),
            f(U, "9 Juni. Tidak suka dirayakan, tapi senang diingat.", near(2)),
            f(C, "Menunggu laporan mingguan paling lambat {tgl:5}.", ALWAYS),
            f(C, "Puas dengan laporan mingguanmu.", story("laporan")),
            f(C, "Memuji presentasimu bersama Dita.", story("presentasi")),
            f(C, "Merekomendasikanmu untuk pertukaran ke Universitas Pelabuhan.", story("rekomendasi")),
            f(C, "Memberimu jam tambahan di ruang TU.", memory("tu_tambah")),
            f(C, "Menerimamu magang administrasi di ruang TU di semester enam.", memory("magang_tu")),
            f(C, "Kamu menerima tawarannya jadi staf TU setelah lulus.", memory("terima_kerja_tu")),
            f(C, "Kamu menolak tawarannya dengan sopan untuk mencoba di luar dulu.", memory("tolak_kerja_tu")),
            f(C, "Kamu jadi staf TU fakultas setelah lulus.", memory("staf_tu")),
        )),
        "ayah" to Profile("Ayah", "Nelayan di Desa Tanjung Lentera, perahunya bernama Lentera Kecil. Menjengukmu di kota di {tgl:15}. Pendiam, sayangnya lewat perbuatan.", listOf(
            f(T, "Membalas apa pun di grup dengan satu jempol.", ALWAYS),
            f(T, "Diam-diam melihat gambar Nadia berkali-kali.", story("ayah_pulang")),
            likes("kopi", "Kopi hitam tanpa gula, pagi dan sore.", near(1)),
            likes("keripik", "Keripik singkong pedas, teman mendengarkan radio.", near(2)),
            likesPlace("pantai", "Pantai Senja: laut selalu membuatnya merasa di rumah.", near(1)),
            f(H, "Memperbaiki jaring dan mendengarkan radio di teras.", ALWAYS),
            f(X, "Dibantu ketika ia merasa masih sanggup sendiri.", near(3)),
            f(L, "Melaut sejak umur 15. Fotomu waktu kecil disimpan di dompet, terbungkus plastik biar tidak basah.", near(2)),
            f(U, "3 Agustus. Lebih suka makan bersama daripada kado.", near(2)),
            f(C, "Datang menjengukmu ke Kota Senja di {tgl:15}.", story("ayah_pulang")),
            f(C, "Kamu yang menjemputnya di stasiun saat ia datang ke kota.", memory("jemput_ayah")),
            f(C, "Pernah menunggumu di stasiun yang tak kunjung datang. Ia tidak pernah mengungkitnya.", memory("lupa_jemput")),
            f(C, "Kamu menyarankannya bicara langsung pada Nadia. Ia mencobanya keesokan pagi.", memory("ayah_bicara")),
            f(C, "Kamu berjanji menelepon tiap minggu. Ia menunggu telepon itu.", memory("ayah_dekat")),
            f(C, "Lega saat kamu bilang bisa kerja paruh waktu.", memory("ayah_tenang")),
            f(C, "Kamu pernah bertanya kenapa ia tidak kerja di darat. Jawabannya: laut itu rumah.", memory("ayah_tanya")),
            f(C, "Kamu menyimpan keluhannya dari Ibu.", memory("rahasia_ayah")),
            f(C, "Kalian melaut subuh berdua saat libur semester satu.", memory("melaut_ayah")),
            f(C, "Onderdil mesin Lentera Kecil dibayar dari tabunganmu.", memory("bayar_onderdil")),
            f(C, "Ia menemanimu meneliti nelayan Tanjung Lentera dan membaca catatanmu.", memory("penelitian_pesisir_selesai")),
            f(C, "Ia memakai batik baru di hari wisudamu.", memory("wisuda_selesai")),
        )),
        "nadia" to Profile("Adikmu", "Kelas 2 SMP di Desa Tanjung Lentera. Suka menggambar dan badminton. Ribut di grup keluarga, tapi paling peka kalau ada yang sedih. Sejak kamu kuliah, kamarmu dipakainya untuk menggambar.", listOf(
            f(T, "Menggambar di pinggir buku tulis, sama seperti kamu dulu.", ALWAYS),
            f(T, "Juara 2 lomba poster sekolah.", talk(1)),
            likes("cokelat", "Cokelat batang, disimpan di kulkas biar tidak meleleh.", near(1)),
            likes("buku", "Buku gambar dan komik, apa saja.", near(2)),
            likesPlace("lapangan", "Lapangan Kota, tempat latihan badminton.", near(1)),
            f(H, "Badminton tiap Minggu pagi.", ALWAYS),
            f(X, "Pecahan di pelajaran matematika.", talk(1)),
            f(L, "Dulu menangis tiap kamu berangkat sekolah karena ingin ikut.", near(3)),
            f(U, "26 Desember, di libur semester. Ingin hadiah buatan tangan.", near(2)),
            f(C, "Membuat grup Keluarga Kita di {tgl:15}.", ALWAYS),
            f(C, "Kamu mengajarinya PR pecahan lewat chat.", memory("bantu_nadia_pr")),
            f(C, "Kamu membayar pendaftaran lomba badmintonnya.", memory("bayar_lomba_nadia")),
            f(C, "Kamu menyarankannya meminta keringanan pada pelatih. Ia berani bertanya.", memory("nadia_minta_pelatih")),
            f(C, "Juara 2 badminton tingkat provinsi.", memory("nadia_juara_provinsi")),
            f(C, "Kamu menonton turnamen badmintonnya di kota, dengan spanduk kecil yang terbalik.", memory("turnamen_nadia_ditonton")),
            f(C, "Ia ingin kuliah Pendidikan Olahraga dan jadi pelatih badminton.", memory("cita_nadia_pelatih")),
        )),
        "damar" to Profile("Teman masa kecil", "Teman sebangku di kelas 3 SD, sebelum kamu pindah ke desa. Kuliah Teknik Mesin di Universitas Senja sambil membantu bengkel bapaknya di dekat Lapangan Kota.", listOf(
            f(T, "Paling jago bikin layangan waktu SD.", ALWAYS),
            f(T, "Wajahnya hampir selalu ada coreng oli.", near(1)),
            likes("kopi", "Kopi sachet dari warung sebelah bengkel.", near(1)),
            likes("keripik", "Keripik pedas buat teman begadang di bengkel.", near(2)),
            likesPlace("lapangan", "Lapangan Kota, di sebelah bengkelnya.", near(1)),
            f(H, "Membongkar mesin motor tua, lalu memasangnya lagi.", ALWAYS),
            f(X, "Bengkel besar di jalan utama yang mengambil pelanggan.", story("peduli_damar") or near(3)),
            f(L, "Bengkel itu dibangun kakeknya. Damar generasi ketiga.", near(3)),
            f(U, "12 Februari. Biasanya lupa sendiri.", near(2)),
            f(C, "Bertemu lagi denganmu di bengkel, {tgl:16}.", story("kenal_damar")),
            f(C, "Kamu menyemangatinya membuka bengkel lagi.", memory("bengkel_bertahan")),
            f(C, "Kamu menyarankannya bertanya pada bapaknya soal kuliah.", memory("damar_tanya_bapak")),
            f(C, "Kamu menyarankannya meneruskan bengkel bapaknya.", memory("damar_tetap")),
            f(C, "Bengkelnya kini juga memperbaiki mesin perahu nelayan.", memory("bengkel_perahu")),
        )),
        "wulan" to Profile("Teman masa kecil", "Duduk di depanmu di kelas 3 SD. Ia yang mengantarmu sampai gerbang sekolah waktu kamu pindah ke desa. Sekarang mahasiswi Pendidikan Biologi.", listOf(
            f(T, "Ingat hal-hal kecil dari masa SD yang kamu sendiri sudah lupa.", ALWAYS),
            f(T, "Selalu membawa botol minum berstiker daun.", near(1)),
            likes("tanaman_pot", "Bunga apa saja, asal masih hidup di pot.", near(1)),
            likes("buku", "Buku tentang tumbuhan, makin tebal makin senang.", near(2)),
            likesPlace("sekolah", "SD Tunas Senja, tempat janji kecil kalian.", story("janji_mangga") or near(2)),
            f(H, "Merawat bibit di jendela kosnya.", talk(1)),
            f(X, "Orang yang mencabut tanaman sembarangan.", near(3)),
            f(L, "Pindah kota karena ayahnya dipindah tugas. Ia menangis di hari terakhir kelas 3.", near(3)),
            f(C, "Menanam pohon mangga bersamamu di SD.", story("mangga_ditanam")),
            f(U, "5 Mei. Ingin dirayakan dengan menanam sesuatu.", near(2)),
            f(C, "Pernah mengajakmu menanam mangga di hari Minggu, dan kamu tidak bisa.", memory("tolak_mangga")),
            f(C, "Kalian membacakan cerita untuk anak-anak SD bersama.", memory("baca_sd")),
        )),
        "nayla" to Profile("Teman sekelompok", "Perantau dari desa di lereng gunung. Pendiam, catatannya paling lengkap di kelas.", listOf(
            f(T, "Menggambar di pinggir setiap halaman catatan.", ALWAYS),
            f(T, "Takut logatnya ditertawakan.", story("nayla_diajak") or near(3)),
            likes("buku", "Buku sketsa kertas tebal.", near(1)),
            likes("cokelat", "Cokelat kecil, dimakan sepotong-sepotong.", near(2)),
            likesPlace("taman", "Taman Kota, tempat menggambar pohon tua.", near(2)),
            f(H, "Menggambar orang-orang di kereta dan pasar.", talk(1)),
            f(X, "Disuruh bicara mendadak di depan kelas.", near(1)),
            f(L, "Anak pertama di keluarganya yang kuliah.", near(3)),
            f(C, "Bicara di presentasi kelompok.", story("presentasi_kelompok")),
            f(U, "21 Januari. Malu kalau dirayakan ramai-ramai.", near(2)),
            f(C, "Kamu mendengarkannya berlatih presentasi sampai ia tidak gemetar.", memory("latih_nayla")),
            f(C, "Kamu pernah memintanya ikut bicara di kelompok.", memory("nayla_ditegur")),
            f(C, "Di malam keakraban, kamu jujur padanya soal takut mengecewakan keluarga.", memory("jujur_makrab")),
            f(C, "Kamu mengumpulkan buku sumbangan untuk KKN.", memory("kkn_kumpul_buku")),
            f(C, "Di KKN kalian mengajar anak-anak membaca di balai desa.", memory("kkn_ajar_anak")),
        )),
        "fikri" to Profile("Ketua kelas", "Rajin, selalu membawa termos teh. Malam hari membantu warung tenda ibunya.", listOf(
            f(T, "Membuat grup Kelompok 3 di hari pertama.", ALWAYS),
            f(T, "Sering kurang tidur.", near(2)),
            likes("kopi", "Kopi hitam supaya kuat begadang.", near(1)),
            likes("kue", "Kue basah dari pasar pagi.", near(2)),
            likesPlace("pasar", "Pasar dekat stasiun, tempat belanja untuk warung.", near(2)),
            f(H, "Menyusun jadwal dan daftar tugas.", talk(1)),
            f(X, "Orang yang datang terlambat ke kerja kelompok.", near(1)),
            f(L, "Ayahnya meninggal waktu ia SMA. Warung itu dibangun ibunya sendirian.", near(4)),
            f(C, "Tertidur di kelas setelah jaga warung sampai larut.", story("bantu_fikri") or near(3)),
            f(U, "9 September. Biasanya ia sedang jaga warung.", near(2)),
            f(C, "Kamu menyarankannya bicara pada Pak Seno soal kesulitannya.", memory("lapor_fikri")),
            f(C, "Kamu menjadi panitia malam keakraban bersamanya.", memory("panitia_makrab")),
            f(C, "Kamu menjadi sekretaris himpunan setelah pemilihan.", memory("sekretaris_himpunan")),
            f(C, "Kamu berbagi cerita mencari kos dengan mahasiswa baru yang ia titipkan padamu.", memory("cerita_kos_maba")),
            f(C, "Kamu mengurus surat izin KKN ke desa.", memory("kkn_urus_surat")),
            f(C, "Kalian berangkat KKN bersama dari Stasiun Senja.", memory("kkn_siap")),
            f(C, "Kamu ikut latihan presentasi proposal yang ia siapkan.", memory("latihan_proposal")),
        )),
        "gilang" to Profile("Teman sekelompok", "Pelawak kelas dan anggota UKM Futsal. Nilainya pas-pasan, semangatnya penuh.", listOf(
            f(T, "Selalu telat sepuluh menit, katanya tradisi.", ALWAYS),
            f(T, "Diam-diam takut mengecewakan ayahnya yang polisi.", near(4)),
            likes("keripik", "Kerupuk dan keripik, satu kaleng sendirian.", near(1)),
            likes("pizza", "Pizza, apalagi habis futsal.", near(2)),
            likesPlace("lapangan", "Lapangan Kota, untuk futsal sore.", near(1)),
            f(H, "Futsal dan menirukan suara dosen.", talk(1)),
            f(X, "Hening yang terlalu lama.", near(2)),
            f(L, "Anak bungsu dari empat bersaudara.", near(3)),
            f(C, "Membuka presentasi kelompok dengan lelucon.", story("presentasi_kelompok")),
            f(U, "1 April. Katanya bukan lelucon.", near(2)),
            f(C, "Kamu menyimpan rahasianya, dan tidak menertawakannya.", memory("rahasia_gilang")),
            f(C, "Nilainya bangkit lagi. Katanya ia berutang es teh seumur hidup padamu.", memory("gilang_bangkit")),
            f(C, "Kalian memenangkan panjat pinang tujuh belasan, kipas angin kecil.", memory("lomba_17an_2")),
            f(C, "Kalian menulis skripsi bersama di perpustakaan kampus.", memory("nulis_bareng_gilang")),
            f(C, "Ia meminjamkan toganya untuk foto kelima, waktu wisudamu mundur.", memory("foto_toga_pinjaman")),
        )),
        "salsa" to Profile("Teman sekelas", "Anggota UKM Fotografi, ceria, pengikutnya banyak di Jendela. Ingin jadi fotografer.", listOf(
            f(T, "Kameranya selalu menggantung di leher.", ALWAYS),
            f(T, "Orang tuanya ingin ia jadi guru.", near(2)),
            likes("tiket_bioskop", "Film dengan gambar yang cantik.", near(1)),
            likes("kopi", "Kopi susu, sambil menyunting foto.", near(2)),
            likesPlace("pantai", "Pantai Senja saat matahari terbenam.", near(1)),
            f(H, "Memotret orang yang sedang tertawa.", talk(1)),
            f(X, "Disuruh berhenti memotret.", near(3)),
            f(L, "Kamera pertamanya hadiah dari kakek.", near(3)),
            f(C, "Mengumpulkan foto untuk portofolio.", talk(2)),
            f(U, "14 Oktober. Ingin difoto, sekali saja, bukan memotret.", near(2)),
            f(C, "Mamanya akhirnya setuju ia jadi fotografer.", memory("mama_salsa_setuju")),
            f(C, "Menang di pengumuman lomba, dan mamanya datang memeluknya.", memory("salsa_juara")),
            f(C, "Kalian berfoto setahun di Bukit Senja.", memory("foto_setahun")),
            f(C, "Kalian berfoto dua tahun di Bukit Senja, foto ketiga.", memory("foto_dua_tahun")),
            f(C, "Kalian melihat kembang api tahun baru dari Bukit Senja.", memory("tahun_baru_bersama")),
            f(C, "Kamu datang ke pameran foto tunggal pertamanya.", memory("pameran_salsa_datang")),
            f(C, "Kalian berfoto tiga tahun di Bukit Senja, foto keempat.", memory("foto_tiga_tahun")),
            f(C, "Foto kelima di Bukit Senja diambil dengan toga.", memory("foto_empat_tahun")),
        )),
        "reza" to Profile("Teman sekelas", "Perantau dari Kota Pelabuhan, pendiam, pemain gitar. Sepupu teman kos Aira.", listOf(
            f(T, "Main gitar di taman kampus tiap sore.", ALWAYS),
            f(T, "Lebih suka duduk di barisan belakang.", near(1)),
            likes("kopi", "Kopi tubruk, kebiasaan dari rumah.", near(1)),
            likes("buku", "Buku lagu dan kunci gitar bekas.", near(2)),
            likesPlace("taman", "Taman Kota, tempat paling enak untuk bermain gitar.", near(2)),
            f(H, "Menulis lagu yang tidak pernah ia mainkan di depan orang.", near(3)),
            f(X, "Disorot saat tampil.", near(2)),
            f(L, "Ayahnya nelayan di Kota Pelabuhan.", near(3)),
            f(C, "Ternyata kenal Aira lewat sepupunya.", story("bab3_selesai") or talk(2)),
            f(U, "30 Juni. Pulang ke Pelabuhan kalau bisa.", near(2)),
            f(C, "Berlatih di dekat lapangan futsal sampai lagunya utuh.", memory("reza_siap")),
            f(C, "Kamu menjadi manajer band Senja Akustik.", memory("gabung_band")),
            f(C, "Kamu menonton pentas pertama Senja Akustik.", memory("band_main")),
            f(C, "Menulis lagu Peron Sore. Katanya bukan tentang kamu.", memory("lagu_peron_sore")),
            f(C, "Kamu berjanji menonton Senja Akustik di festival Kota Pelabuhan.", memory("nonton_reza_pelabuhan")),
            f(C, "Kamu datang ke peluncuran album Senja Akustik dan membeli dua CD.", memory("rilis_reza_datang")),
        )),
        "putri" to Profile("Teman sekelas", "Ambisius, saingan nilai di kelas. Belajar paling keras, tidur paling sedikit.", listOf(
            f(T, "Selalu duduk di barisan paling depan.", ALWAYS),
            f(T, "Ayahnya ingin nilainya selalu di atas 90.", talk(1)),
            likes("vitamin", "Vitamin, supaya kuat begadang.", near(1)),
            likes("pembatas", "Pembatas buku, ia punya banyak sekali buku.", near(2)),
            likesPlace("kafe", "Kafe Lentera, pojok yang tenang untuk belajar.", near(2)),
            f(H, "Menyusun catatan berwarna-warni.", talk(1)),
            f(X, "Nilai di bawah 90.", talk(1)),
            f(L, "Kakaknya lulus terbaik di angkatannya. Putri merasa harus menyamai.", near(4)),
            f(C, "Senang ada yang bilang ia sudah cukup.", story("hibur_putri")),
            f(U, "2 Maret. Lebih senang dapat buku daripada pesta.", near(2)),
            f(C, "Kamu pernah bilang satu nilai tidak sebanding dengan kesehatannya.", memory("putri_istirahat")),
            f(C, "Kamu memberinya rangkuman catatan Bahasa Inggris.", memory("bantu_putri")),
            f(C, "Kalian belajar bersama tiap Rabu.", memory("belajar_putri")),
            f(C, "Pertama kali berani bicara jujur pada ayahnya.", memory("putri_bebas")),
        )),
        "seno" to Profile("Dosen wali", "Dosen Pengantar Ilmu Sosial sekaligus dosen wali kelasmu. Sabar, selalu membaca berkas mahasiswanya.", listOf(
            f(T, "Memanggil setiap mahasiswa sekali per semester untuk bimbingan.", ALWAYS),
            f(T, "Ruangannya selalu berbau kopi.", story("bimbingan_1")),
            likes("kopi", "Kopi tubruk tanpa gula.", near(2)),
            likes("buku", "Buku sejarah kota-kota kecil.", near(2)),
            f(H, "Membaca koran pagi sampai habis.", talk(1)),
            f(X, "Mahasiswa yang tidak jujur soal kesulitannya.", near(2)),
            f(L, "Dulu kuliah sambil bekerja di percetakan.", near(3)),
            f(C, "Bimbingan pertama di {tgl:29}.", story("bimbingan_1")),
            f(U, "17 November. Mahasiswa kelasnya biasa membawakan kue.", near(2)),
            f(C, "Kamu datang ke bimbingan pertama dengannya.", memory("janji_bimbingan")),
            f(C, "Tahu kamu kuliah sambil bekerja, dan mengingatkan kuliah tetap utama.", memory("seno_tahu_kerja")),
            f(C, "Kamu pernah bertanya soal ujian susulan kalau sakit.", memory("tanya_susulan")),
            f(C, "Ia yang memberitahumu soal beasiswa prestasi.", memory("info_beasiswa")),
            f(C, "Ia yang mengusulkan beasiswa darurat untukmu saat uang menipis.", memory("beasiswa_darurat")),
            f(C, "Memintamu menemani Putri saat ia sedang berat.", memory("temani_putri")),
            f(C, "Kamu mengusulkan pembukuan sederhana untuk warga desa di KKN.", memory("kkn_program_buku")),
            f(C, "Kamu mengusulkan perpustakaan kecil untuk anak-anak desa di KKN.", memory("kkn_program_pustaka")),
            f(C, "Kamu ingin meneliti nelayan dan musim angin barat untuk skripsi.", memory("skripsi_nelayan")),
            f(C, "Kamu ingin meneliti anak rantau di kota kecil untuk skripsi.", memory("skripsi_rantau")),
            f(C, "Kamu menyusul KKN dengan kereta hari Senin.", memory("kkn_menyusul")),
            f(C, "Di KKN kalian membantu warga mencatat hasil dan utang mereka.", memory("kkn_buku_warga")),
            f(C, "Seminar proposalmu lancar. Bu Wening memuji jawabanmu.", memory("seminar_lancar")),
            f(C, "Nilai sidangmu A, nilai tertinggi.", memory("lulus_pujian")),
            f(C, "Kamu lulus lewat sidang ulang, satu semester lebih lambat. Ia memintamu jangan menghilang, dan kamu tidak menghilang.", memory("sidang_ulang_selesai")),
            f(C, "Sidangmu lulus, hanya revisi kecil di bab empat.", memory("lulus_sidang")),
            f(C, "Revisi besar setelah sidang. Ia membantumu menyelesaikannya.", memory("lulus_revisi")),
            f(C, "Waktu meneliti, kamu menanyakan harapan orang-orang, bukan hanya angka.", memory("tanya_harapan_nelayan")),
            f(C, "Kamu menulis cerita ibu penjual kopi tanpa namanya, seperti permintaannya.", memory("tanya_tanpa_nama")),
            f(C, "Skripsimu tentang nelayan Tanjung Lentera dan musim angin barat.", memory("skripsi_pesisir")),
            f(C, "Skripsimu tentang pedagang Pasar Malam Kota Senja.", memory("skripsi_kota")),
            f(C, "Ia mencatat judul skripsimu sendiri karena kamu tidak membalas.", memory("judul_dari_seno")),
        )),
        "ibu" to Profile("Ibu", "Tinggal di Desa Tanjung Lentera, berjualan gorengan di depan rumah. Selalu menanyakan apakah kamu sudah makan.", listOf(
            f(T, "Masih menyimpan rapor SD-mu di lemari.", near(2)),
            f(T, "Senang kalau kamu mengabari dan tidak lupa makan.", pleased(1)),
            likes("pot_melati", "Melati, untuk pot-pot di teras.", talk(1) or near(1)),
            likes("kue", "Kue yang manis, buat teman teh sore.", near(1)),
            likes("vitamin", "Katanya biar kuat ke pasar setiap pagi.", near(2)),
            likesPlace("toko_bunga", "Toko Bunga Melati, selalu mampir tiap kali ke kota.", near(2)),
            likesPlace("pasar", "Pasar dekat stasiun, tempat belanja kalau ke kota.", told("ibu_4") or talk(2)),
            f(H, "Memasak opor ayam, apalagi kalau kamu pulang.", ALWAYS),
            f(H, "Merawat pot-pot melati di teras.", talk(1)),
            f(H, "Menonton sinetron sore sambil melipat baju.", talk(2)),
            f(X, "Kamu telat makan.", ALWAYS),
            f(X, "Rumah yang terlalu sepi.", near(2)),
            f(X, "Telepon yang tidak diangkat.", Gate("Dekati lagi") { w, id -> w.calls.any { it.contact == id && it.incoming && !it.answered } || close(w, id) >= 3 }),
            dislikes("pizza", "Makanan cepat saji. Lebih baik masak sendiri, katanya.", 4),
            f(L, "Membesarkanmu sambil berjualan gorengan di depan rumah.", near(1)),
            f(L, "Resep opornya warisan nenekmu. Rahasianya santan yang dimasak pelan-pelan.", together("ibu_call_3") or talk(3)),
            f(L, "Dulu bercita-cita jadi guru.", near(3)),
            f(U, "27 April. Hadiah favoritnya: kamu pulang.", near(2) or talk(2)),
            f(C, "Masakan andalannya: opor ayam.", ALWAYS),
            f(C, "Kamu mengirim uang untuk obat Nadia waktu UTS pertama.", memory("kirim_obat_nadia")),
            f(C, "Kamu memintanya maklum karena sedang fokus UTS. Ia mengerti.", memory("fokus_uts")),
            f(C, "Kamu jujur padanya soal nilai yang turun.", memory("jujur_nilai")),
            f(C, "Kamu membantunya menggoreng bakwan di warung saat libur. Laku semua.", memory("bantu_warung_ibu")),
            f(C, "Kamu berjanji membantu mencari tahu soal SMA untuk Nadia.", memory("cari_sma_nadia")),
            f(C, "Kamu pulang untuk Lebaran ketiga.", memory("lebaran2_di_desa")),
            f(C, "Kamu pulang untuk Lebaran keempat, di semester skripsi.", memory("lebaran3_di_desa")),
            f(C, "Kamu pulang untuk Lebaran kedua. Ketupat anyaman Nadia bentuknya aneh.", memory("lebaran_t2_di_desa")),
            f(C, "Kamu ikut membagikan daging kurban di Masjid Al-Hikmah.", memory("pernah_iduladha")),
            f(C, "Setelah kamu sarjana, kiriman bulanannya berhenti. Ia bangga.", memory("kiriman_ibu_selesai")),
            f(C, "Kamu pulang tinggal di rumah setelah lulus.", memory("pindah_desa")),
        )),
    )

    // ----------------------------------------------------------- reading

    private val beatById: Map<String, Beat> by lazy { Content.beats.associateBy { it.id } }

    /** Closeness: for Aira the story's [Content.closeness], for others their relationship value. */
    fun close(w: World, id: String): Int = if (id == "aira") Content.closeness(w) else w.v(id)

    /**
     * How often you've talked with [id]: chat replies given in their thread, plus
     * each day you spoke on the phone and each day you sent them a photo or gift.
     */
    fun talks(w: World, id: String): Int =
        w.choices.keys.count { beatById[it]?.thread == id } +
            w.calls.filter { it.contact == id && it.answered }.map { it.day }.toSet().size +
            w.sent.filter { it.thread == id }.map { it.day }.toSet().size

    /** Chat replies you gave that changed [id]'s closeness in the direction of [sign] (1 liked, -1 disliked). */
    private fun replies(w: World, id: String, sign: Int): Int = w.choices.count { (beatId, i) ->
        beatById[beatId]?.replies?.getOrNull(i)?.effects?.any { it is Effect.Var && it.name == id && it.add * sign > 0 } == true
    }

    /** Chat replies [id] liked (they brought you closer). */
    fun liked(w: World, id: String): Int = replies(w, id, 1)

    /** Chat replies [id] didn't like. */
    fun disliked(w: World, id: String): Int = replies(w, id, -1)

    fun isOpen(w: World, id: String, f: Fact): Boolean =
        f.gate.start || f.gate.ok(w, id) ||
            (f.section == Section.SUKA && f.item != null && w.has("hadiah_${f.item}_$id"))   // a gift that suited them told you

    /** Item ids [id] would rather not get, known yet or not. */
    fun dislikedItems(id: String): Set<String> = all[id]?.facts.orEmpty().mapNotNull { if (it.section == Section.TIDAK_SUKA) it.item else null }.toSet()

    /** The profile line about [item] for [id] (liked or not), for "Ternyata …" notes. */
    fun itemFact(id: String, item: String): Fact? = all[id]?.facts?.firstOrNull { it.item == item }

    /** What is known so far, as plain lines. */
    fun facts(w: World, id: String): List<String> = all[id]?.facts.orEmpty().filter { isOpen(w, id, it) }.map { label(it) }

    /** How many facts about [id] are open, and how many there are. */
    fun known(w: World, id: String): Pair<Int, Int> = all[id]?.facts.orEmpty().filter { !it.gate.hidden || isOpen(w, id, it) }
        .let { fs -> fs.count { isOpen(w, id, it) } to fs.size }

    /** The name of a fact's item or place, or null. */
    fun thingName(f: Fact): String? = when {
        f.item != null -> Catalog.item(f.item)?.name ?: f.item
        f.place != null -> Content.places.firstOrNull { it.id == f.place }?.name ?: f.place
        else -> null
    }

    /** A fact as one line: an item's or place's name with its note, or the text. */
    fun label(f: Fact): String = thingName(f)?.let { "$it: ${f.text}" } ?: f.text

    /** Item ids [id] likes, known yet or not. These are the gifts that suit them. */
    fun likedItems(id: String): Set<String> = all[id]?.facts.orEmpty().mapNotNull { if (it.section == Section.SUKA) it.item else null }.toSet()

    /** Place ids [id] likes to go to, known yet or not. */
    fun likedPlaces(id: String): Set<String> = all[id]?.facts.orEmpty().mapNotNull { if (it.section == Section.SUKA) it.place else null }.toSet()

    /** Liked places you have found out about. */
    fun knownPlaces(w: World, id: String): Set<String> = all[id]?.facts.orEmpty()
        .filter { it.section == Section.SUKA && it.place != null && isOpen(w, id, it) }.mapNotNull { it.place }.toSet()

    /** Gifts that suit each person, read by [Catalog.giftFits]. */
    fun giftFits(): Map<String, Set<String>> = all.keys.associateWith { likedItems(it) }

    private fun noteKey(id: String, f: Fact) = "profil:$id:${f.key}"

    /**
     * Raise one notice per person when facts about them opened since the last look
     * ("Profil Dita: hal baru"). Each fact is announced at most once (kept in
     * [World.announced], so saves remember it); facts open from the start never
     * notify. Called at the end of [Engine.refresh].
     */
    fun checkNew(e: Engine) {
        val w = e.w
        for ((id, p) in all) {
            if (!Unlocks.contactOpen(w, id)) continue
            val fresh = p.facts.filter { !it.gate.start && noteKey(id, it) !in w.announced && it.gate.ok(w, id) }
            if (fresh.isEmpty()) continue
            for (f in fresh) w.announced += noteKey(id, f)
            val name = Content.contact(id)?.name ?: id
            val text = if (fresh.size == 1) fresh[0].section.title + ": " + label(fresh[0]) else "${fresh.size} hal baru tentang $name"
            e.notify("unlock", "Profil $name: hal baru", text, "contact:$id")
        }
    }

    /** How close you are, in words, from the relationship value. */
    fun closeness(w: World, id: String): String {
        if (id == "aira") {
            val a = Content.closeness(w)
            return when {
                a >= Content.CLOSE_FOLLOW -> "Sangat dekat"
                a >= Content.CLOSE_PROMISE -> "Dekat"
                a >= 1 -> "Akrab"
                a == 0 -> "Biasa"
                else -> "Sedang renggang"
            }
        }
        val v = w.v(id)
        return when {
            v >= 5 -> "Sangat dekat"
            v >= 3 -> "Dekat"
            v >= 1 -> "Akrab"
            v == 0 -> "Biasa"
            else -> "Sedang renggang"
        }
    }
}
