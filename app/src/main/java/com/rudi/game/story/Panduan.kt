package com.rudi.game.story

/**
 * The guide: three cards the first time the phone opens, and small cards the first time something new
 * happens (a need runs low, the first lecture, the first thing in Tas, the first fast, the first morning
 * kept by itself). Each small card shows once; all of them can be read again in Pengaturan > Lihat panduan.
 */
object Panduan {

    class Guide(val key: String, val title: String, val body: String, val due: (World) -> Boolean = { false })

    val intro = listOf(
        Guide("hp", "HP ini adalah dunia game", "Pesan, surel dan telepon datang sesuai cerita. Aplikasi, kontak dan tempat baru terbuka saat ada yang bercerita padamu di chat. Angka merah di status bar adalah notifikasi baru; ketuk status bar untuk melihat semuanya. Bulan kecil di sebelahnya makin penuh menuju malam purnama."),
        Guide("waktu", "Waktu berjalan karena kamu", "Bekerja di Kerja dan bepergian lewat Peta memakan waktu. Di Kalender kamu bisa menunggu 1 jam atau tidur ke hari berikutnya."),
        Guide("pilihan", "Pilihanmu diingat", "Balasan chat dan pilihan di adegan diingat orang-orang di sekitarmu, selama empat tahun kuliah sampai hari wisuda. Kartu Saran di layar utama memberi petunjuk langkah berikutnya. Simpan ceritamu kapan saja di Pengaturan > Simpan permainan, atau Simpan cepat di panel notifikasi (ketuk status bar)."),
    )

    val firsts = listOf(
        Guide("butuh", "Kebutuhanmu", "${names()} turun seiring waktu. Ketuk baris kebutuhan di layar utama untuk melihat apa yang menaikkannya. Makan di Rumah atau di warung, dan tidur cukup. Kalau Kesehatan habis, kamu pingsan.") { w ->
            Needs.ALL.any { Needs.get(w, it) < 25 }
        },
        Guide("kuliah", "Hari kuliah", "Kelas dibuka 30 menit sebelum mulai di Kampus. Datang lewat Peta, lalu buka Kuliah. Terlambat lebih dari ${Campus.LATE} menit, dosen tidak mengizinkan masuk. Kehadiran dan kuis menentukan nilaimu di akhir semester.") { w ->
            w.ending == null && Campus.courseOn(w.day) != null
        },
        Guide("tas", "Tas", "Barang yang kamu beli atau terima masuk ke Tas. Ketuk sebuah barang untuk memakainya: makanan dan minuman menaikkan kebutuhanmu. Ketuk Beri untuk mengirim hadiah lewat kurir, tanpa perlu bertemu; balasannya muncul di ChatApp. Makanan punya tanggal basi, lihat di Tas, dan hadiah yang basi membuat kedekatan turun.") { w ->
            w.bag.values.any { it > 0 }
        },
        Guide("puasa", "Puasa Ramadan", "Kamu sedang berpuasa. Makan dan minum ditahan sampai magrib, pukul ${World.clockText(Puasa.MAGRIB)}. Lapar dan haus siang hari itu wajar; ${Needs.LABEL[Needs.ENERGI]} dan ${Needs.LABEL[Needs.WARAS]} dijaga dengan istirahat. Sahur sebelum imsak membuat hari lebih ringan. Kalau Kesehatanmu hampir habis, kamu sakit dan boleh berbuka.") { w ->
            Puasa.fasting(w)
        },
        Guide("percaya", "Kepercayaan", "Selain kedekatan, tiap orang punya kepercayaan padamu, mulai dari 50. Jawaban jujur menaikkannya sedikit. Kebohongan dicatat, dan kalau suatu hari terbongkar, kepercayaan turun banyak. Lihat angkanya di Info kontak. Orang yang tidak percaya padamu menolak saat kamu menyatakan perasaan.") { w ->
            w.vars.keys.any { it.startsWith("percaya_") }
        },
        Guide("pagi", "Pagi tersimpan sendiri", "Setiap pagi disimpan otomatis sebagai Awal hari, untuk tiga pagi terakhir. Kalau ingin mengulang sebuah hari, buka Pengaturan > Muat permainan. Untuk simpanan yang tetap, pakai Pengaturan > Simpan permainan.") { w ->
            w.ending == null && w.day >= 2
        },
    )

    val all get() = intro + firsts

    /** The bars by the names the screen shows (Needs.LABEL), so a rename reaches the guide too. */
    private fun names(): String = Needs.ALL.map { Needs.LABEL.getValue(it) }.let { it.dropLast(1).joinToString(", ") + " dan " + it.last() }

    /** The first small guide that is due now and not seen yet. */
    fun due(w: World, seen: Set<String>): Guide? = firsts.firstOrNull { it.key !in seen && it.due(w) }
}
