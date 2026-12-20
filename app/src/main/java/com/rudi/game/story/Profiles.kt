package com.rudi.game.story

/**
 * Character profiles, opened by tapping a name at the top of a chat. The basic
 * details are always there; "Yang kamu tahu" grows as the story reveals more.
 */
object Profiles {
    class Profile(val role: String, val about: String, val facts: List<Pair<(World) -> Boolean, String>>)

    private fun always(text: String): Pair<(World) -> Boolean, String> = { _: World -> true } to text
    private fun after(flag: String, text: String): Pair<(World) -> Boolean, String> = { w: World -> w.has(flag) } to text

    val all = mapOf(
        "aira" to Profile("Teman masa kecil", "Teman sejak SD, tinggal dua gang dari rumahmu. Suka buku, langit sore dan es krim. Pendiam di depan orang baru, tapi selalu jujur padamu.", listOf(
            always("Tempat favoritnya: bangku di Bukit Senja."),
            after("bukit_1", "Akan pindah ke Kota Pelabuhan saat bulan purnama."),
            after("kafe_dita", "Diterima kerja di perpustakaan Kota Pelabuhan."),
            after("surat_lama", "Masih menyimpan surat yang kamu tulis waktu SD."),
            after("alamat_aira", "Alamat baru: Jl. Dermaga Lama 12, Kota Pelabuhan."),
            after("tiket_peron", "Keretanya berangkat jam 7 pagi, sehari setelah festival."),
            after("gantungan_bulan", "Gantungan kunci bulan darimu dipasang di tasnya."),
        )),
        "bima" to Profile("Sahabat", "Sahabatmu sejak SMA. Kapten tim futsal kampung, berisik dan setia kawan. Kalau kamu diam saja, dia yang pertama bertanya ada apa.", listOf(
            always("Main futsal tiap sore di Taman Kota."),
            after("cerita_bima", "Tahu soal Aira yang akan pindah."),
            after("bima_4", "Ditolak di seleksi tim kota, tapi masih latihan."),
            after("dukungan_bima", "Sepupunya di Kota Pelabuhan bisa memberimu tempat tinggal."),
        )),
        "harun" to Profile("Kepala bagian di kantor", "Atasanmu di bagian administrasi. Tegas soal tenggat, tapi menghargai kerja yang rapi.", listOf(
            always("Menunggu laporan mingguan paling lambat hari ke-4."),
            after("laporan", "Puas dengan laporan mingguanmu."),
            after("presentasi", "Memuji presentasimu bersama Dita."),
            after("rekomendasi", "Merekomendasikanmu ke kantor cabang Kota Pelabuhan."),
        )),
        "ibu" to Profile("Ibu", "Tinggal di rumah lama di ujung kota. Selalu menanyakan apakah kamu sudah makan.", listOf(
            always("Masakan andalannya: opor ayam."),
        )),
        "dita" to Profile("Rekan kerja", "Rekan satu meja di kantor. Cepat, rapi, dan tahu semua kabar kantor lebih dulu dari siapa pun.", listOf(
            always("Sering nongkrong di Kafe Lentera."),
            after("bantu_dita", "Kamu membantunya menyusun presentasi."),
            after("kafe_dita", "Yang memberitahumu soal lowongan di Kota Pelabuhan."),
            after("suka_laut", "Sama-sama suka laut sepertimu."),
            after("suka_hutan", "Tahu kamu suka hutan, dan sering cerita soal hutan pinus."),
        )),
    )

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

    fun facts(w: World, id: String): List<String> = all[id]?.facts?.filter { it.first(w) }?.map { it.second }.orEmpty()
}
