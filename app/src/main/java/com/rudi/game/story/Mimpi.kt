package com.rudi.game.story

/**
 * Mimpi paralel ("Living Parallel", from Rudi's own game, Threads of Destiny): now and then, on the
 * night after a big choice has settled, you dream of yourself on the path you didn't take. The dream
 * arrives in the morning as a note in Memo, with a notice. It hints at what the other path would have
 * held, and never says which was right. One dream per night at most, each once.
 */
object Mimpi {
    /** [after]: the dream comes on the first morning (from [day] on) once that flag is set, not on a fixed day. */
    class Dream(val id: String, val day: Int, val title: String, val after: String? = null, val text: (World) -> String?)

    private fun ending(w: World) = Life.bab1Ending(w)

    val all = listOf(
        // After Bab 1: the festival night the other way.
        Dream("festival", 16, "Mimpi: malam festival yang lain") { w ->
            when (ending(w)) {
                "susul" -> "Dalam mimpi kamu tidak ikut pindah. Kamu berdiri di peron Stasiun Senja melambai pada kereta yang makin kecil, lalu pulang ke kamar kos yang sepi. Anehnya, kamu tidak menangis. Kamu cuma membuka buku kuliah."
                "pisah" -> "Dalam mimpi kamu mengejar kereta Aira dan sempat naik. Kota Pelabuhan berbau garam dan cat baru. Aira menggenggam tanganmu, tapi di kejauhan kamu mendengar Ibu memanggil namamu dari desa."
                "terlambat" -> "Dalam mimpi kamu sampai di Bukit Senja tepat waktu. Lentera-lentera naik, dan Aira menoleh sambil tersenyum. Lalu lentera itu berubah jadi lampu kamar kos, dan alarmmu berbunyi."
                null -> null
                else -> "Dalam mimpi kamu tidak datang ke Bukit Senja malam itu. Kamu menonton festival dari jendela kos, dan ponselmu tetap sepi. Kamu terbangun dengan dada berat, lalu lega melihat pesan Aira masih ada."
            }
        },
        // The kos: the room you didn't take.
        Dream("kos", 23, "Mimpi: kamar yang lain") { w ->
            when (Kos.current(w)?.id) {
                "ratmi" -> "Dalam mimpi kamu tinggal di Senja Residence. Kamarnya dingin, tidurnya nyenyak, tapi tiap akhir bulan kamu menghitung sisa uang sambil makan mi instan. Tidak ada Bu Ratmi yang mengetuk pintu membawa teh."
                "residence" -> "Dalam mimpi kamu tinggal di kamar sempit dekat rel. Dinding bergetar tiap kereta lewat, tapi uang di dompetmu masih tebal, dan ibu kos selalu menyisakan sepiring nasi untukmu."
                "melati" -> "Dalam mimpi kamu tinggal di gang dekat rel. Kereta malam membangunkanmu, dan dari jendela kamu melihat lampu kota yang tidak pernah kamu lihat dari Kos Melati."
                else -> null
            }
        },
        // The Sunday before the midterms.
        Dream("uts", 45, "Mimpi: hari Minggu sebelum UTS") { w ->
            when {
                w.has("belajar_uts") -> "Dalam mimpi kamu ikut futsal bersama Gilang. Kamu mencetak gol penentu, dan seisi lapangan meneriakkan namamu. Lalu kamu membuka kertas ujian, dan semuanya kosong."
                w.has("futsal_uts") -> "Dalam mimpi kamu duduk di Kafe Lentera bersama Nayla dan Fikri. Catatan Nayla rapi sekali. Kamu menjawab semua soal dengan tenang, tapi dari jendela kamu melihat Gilang bermain sendirian."
                else -> null
            }
        },
        // The big one: the life where you never left the village.
        Dream("desa", 72, "Mimpi: kalau kamu tidak kuliah") { _ ->
            "Dalam mimpi kamu tidak pernah naik kereta ke kota. Kamu di perahu Lentera Kecil bersama Ayah, tanganmu kasar karena tali jaring. Ombak angin barat menghantam lambung perahu, dan Ayah tertawa: \"Anak Ayah sudah jadi nelayan.\" Kamu terbangun di kamar kos, dan untuk sesaat tidak tahu harus merasa lega atau rindu."
        },
        // A year on: the first train, seen from the other side.
        Dream("setahun", 281, "Mimpi: kereta pertama") { _ ->
            "Dalam mimpi kamu berdiri di peron Tanjung Lentera, setahun lalu, dengan tas yang terlalu berat. Dirimu yang sekarang duduk di bangku seberang, ingin bilang sesuatu. Kereta datang sebelum kamu sempat bicara. Kamu terbangun dan tahu apa yang ingin kamu katakan: kamu akan baik-baik saja."
        },
        // Year two: the village study, from the other side.
        Dream("peneliti", 345, "Mimpi: dua meja") { w ->
            if (!w.has("ke_desa_penelitian")) "Dalam mimpi kamu duduk di dua meja sekaligus. Di satu meja tumpukan tugas kuliahmu, di meja lain jaring Ayah yang sobek. Kamu menjahit sambil membaca, tanganmu tidak pernah cukup dua. Ayah menepuk bahumu: satu-satu saja, Nak. Kamu terbangun dan merasa lebih ringan."
            else "Dalam mimpi kamu duduk di dua meja sekaligus. Di satu meja kamu menulis laporan penelitian, di meja lain kamu menjahit jaring bersama Ayah. Pak Seno dan Ayah sama-sama bertanya hal yang sama: sudah selesai? Kamu menjawab: belum, dan itu tidak apa-apa."
        },
        Dream("kkn", 695, "Mimpi: balai desa") { w ->
            if (!w.has("kkn_selesai")) null
            else "Dalam mimpi balai desa itu masih penuh anak-anak. Mereka membaca keras-keras, tapi suaranya suara teman-temanmu: Gilang, Nayla, Putri, Fikri. Kamu terbangun di kamar kos yang terlalu sunyi, dan rindu pada keramaian yang baru kemarin kamu tinggalkan."
        },
        Dream("tigatahun", 841, "Mimpi: toga") { _ ->
            "Dalam mimpi kamu berdiri di Bukit Senja memakai toga yang kebesaran. Semua orang yang kamu kenal ada di bawah, melambai dari kota. Kamu ingin turun, tapi kakimu tidak bergerak. Lalu kamu sadar: kamu belum perlu turun. Masih ada satu tahun."
        },
        // The first night after graduation, whenever that is (a delayed defence moves it).
        Dream("wisuda", 900, "Mimpi: dua penumpang", after = "wisuda_selesai") { _ -> "Dalam mimpi kamu naik kereta pertama ke Kota Senja lagi, ransel di pangkuan, empat tahun lalu. Di kursi seberang duduk dirimu yang memakai toga. Kalian saling mengangguk seperti dua orang asing yang sopan. Lalu dirimu yang bertoga berbisik: nanti kamu tidak sendirian. Kamu terbangun tersenyum."
        },
        Dream("empattahun", 1121, "Mimpi: dermaga") { w ->
            if (w.has("wisuda_selesai"))
                "Dalam mimpi kamu berdiri di dermaga Tanjung Lentera saat purnama. Perahu Ayah, Lentera Kecil, menunggu dengan lampu menyala. Kamu tidak tahu ke mana perahu itu pergi, dan untuk pertama kalinya itu tidak menakutkan. Kamu naik."
            else
                "Dalam mimpi kamu berdiri di dermaga Tanjung Lentera saat purnama. Ayah masih mengencangkan tali Lentera Kecil dan mengecat ulang namanya. \"Belum siap berlayar,\" katanya, tanpa terburu-buru. Kamu duduk di tepi dermaga menunggu bersamanya, dan menunggu ternyata tidak apa-apa."
        },
        Dream("duatahun", 561, "Mimpi: jembatan") { _ ->
            "Dalam mimpi ada jembatan dari Bukit Senja ke dermaga Tanjung Lentera. Kamu berjalan di tengahnya, dan dari kedua ujung orang-orang melambai: teman-temanmu di kota, keluargamu di desa. Kamu tidak perlu memilih ujung. Jembatan itu memang jalanmu."
        },
        // The end of the first semester: a question, not an answer.
        Dream("semester", 114, "Mimpi: dua jalan") { _ ->
            "Dalam mimpi ada dua jalan di depan stasiun. Yang satu ke kampus, yang satu ke laut. Di ujung keduanya ada dirimu yang lain, melambai. Kamu tidak tahu siapa yang lebih bahagia. Kamu hanya tahu, keduanya masih dirimu."
        },
    )

    /** The morning after a night: the dream for today, if any (called from Engine.sleep). */
    fun morning(e: Engine) {
        val w = e.w
        if (!Life.bab1Done(w)) return
        val d = all.firstOrNull { !w.has("mimpi_" + it.id) && if (it.after != null) w.has(it.after) && w.day >= it.day else it.day == w.day } ?: return
        val text = d.text(w) ?: return
        w.flags += "mimpi_" + d.id
        e.addMemo(d.title, text)
        e.notify("memo", "Kamu bermimpi", d.title.removePrefix("Mimpi: ").replaceFirstChar { it.uppercase() }, "")
    }

    fun dreamed(w: World): List<Dream> = all.filter { w.has("mimpi_" + it.id) }
}
