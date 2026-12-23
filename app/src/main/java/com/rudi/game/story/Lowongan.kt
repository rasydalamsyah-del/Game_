package com.rudi.game.story

/**
 * Lowongan: part-time work around Kota Senja after Bab 1 (from the job system in Rudi's own game,
 * Threads of Destiny: apply with your papers, pass a test, and someone you know inside helps).
 * Each opening asks for something from your Kuliah stats. Applying takes an hour and Rp 5.000 for
 * printing your CV and student card; the answer comes the next morning. Knowing the right person
 * ("orang dalam") lowers what is asked by 10. A rejection lets you try again after a week.
 * An accepted job then shows in Kerja like the jobs at the faculty office.
 */
object Lowongan {
    class Opening(
        val job: String, val employer: String, val at: String,
        /** Kuliah stat that is tested, and how much is asked. */
        val stat: String, val needs: Int,
        /** The contact who can put in a word for you, or null. */
        val insider: String?,
        val test: String,
        val fromDay: Int = 15,
        /** Open only to those with this flag (a graduate's opening needs "lulus"). */
        val needsFlag: String? = null,
    )

    val openings = listOf(
        Opening("warung_tenda", "Warung tenda ibu Fikri", "pasar", Campus.SOSIAL, 15, "fikri",
            "Melayani pembeli dan mencatat pesanan dengan ramah.", fromDay = 22),
        Opening("bengkel", "Bengkel bapak Damar", "lapangan", Campus.FISIK, 20, "damar",
            "Mengangkat ban dan menyortir baut sesuai ukuran."),
        Opening("kurir", "Kurir paket Kilat Senja", "stasiun", Campus.FISIK, 18, null,
            "Tes rute: menyusun urutan antar paket paling cepat."),
        Opening("barista", "Barista Kafe Lentera", "kafe", Campus.SOSIAL, 25, null,
            "Wawancara dan tes meracik tiga minuman."),
        Opening("les_privat", "Guru les anak SD", "sekolah", Campus.AKADEMIK, 28, "wulan",
            "Tes mengajar: menjelaskan pecahan kepada anak kelas 4."),
        Opening("asisten_peneliti", "Proyek penelitian Pak Seno", "kantor", Campus.AKADEMIK, 40, "seno",
            "Wawancara singkat soal skripsimu dan cara mengolah data lapangan.", fromDay = Skripsi.WISUDA + 1, needsFlag = "lulus"),
    )

    val ids: Set<String> = openings.map { it.job }.toSet()
    const val FEE = 5_000L
    const val MINUTES = 60
    const val RETRY = 7

    fun opening(job: String) = openings.first { it.job == job }
    /** What you print to apply: the student card while studying, the diploma once you graduated. */
    fun papers(w: World): String = if (w.has("lulus")) "Fotokopi CV dan ijazah" else "Fotokopi CV dan KTM"
    /** At most this many city jobs at once. */
    const val MAX_JOBS = 2
    fun visible(w: World): List<Opening> = if (!Life.bab1Done(w)) emptyList() else openings.filter { w.day >= it.fromDay && (it.needsFlag == null || w.has(it.needsFlag)) }
    fun hired(w: World, job: String): Boolean = "job:$job" in w.unlocked
    fun appliedDay(w: World, job: String): Int? = w.vars["lamar_$job"]
    fun waiting(w: World, job: String): Boolean = w.has("lamar_tunggu_$job")
    /** How close you must be to someone before you can ask them to put in a word for you. */
    const val CLOSE = 3
    /** Whether you can ask [o]'s insider for help now: you know them, are close enough, and haven't asked yet. */
    fun canAsk(w: World, o: Opening): Boolean = o.insider != null && Unlocks.contactOpen(w, o.insider) && w.v(o.insider) >= CLOSE && !helped(w, o)
    /** Why you can't ask the insider yet, or null (also null when there is no insider). */
    fun askHint(w: World, o: Opening): String? {
        val who = o.insider ?: return null
        if (helped(w, o)) return null
        val name = Content.contact(who)?.name ?: who
        return when {
            !Unlocks.contactOpen(w, who) -> "Kenal $name? Ia bisa membantumu masuk."
            w.v(who) < CLOSE -> "Akrabkan diri dengan $name dulu supaya bisa minta tolong."
            else -> null
        }
    }
    /** Ask the insider to put in a word (they only do it once you are close). */
    fun ask(e: Engine, o: Opening): String? {
        if (!canAsk(e.w, o)) return null
        e.w.flags += "orang_dalam_" + o.job
        val name = Content.contact(o.insider!!)?.name
        e.notify("work", "$name mau membantu", "$name akan menitipkan namamu ke ${o.employer}. Syaratnya turun 10.")
        return "$name akan menitipkan namamu."
    }
    fun helped(w: World, o: Opening): Boolean = w.has("orang_dalam_" + o.job)
    fun asked(w: World, o: Opening): Int = o.needs - if (helped(w, o)) 10 else 0
    fun passes(w: World, o: Opening): Boolean = Campus.stat(w, o.stat) >= asked(w, o)

    fun whyNot(e: Engine, o: Opening): String? {
        val w = e.w
        val last = appliedDay(w, o.job)
        return when {
            hired(w, o.job) -> "Kamu sudah bekerja di sini."
            openings.count { hired(w, it.job) } >= MAX_JOBS -> "Kamu sudah punya $MAX_JOBS pekerjaan di kota. " + if (w.has("lulus")) "Waktumu juga terbatas." else "Kuliahmu juga butuh waktu."
            waiting(w, o.job) -> "Lamaranmu sedang dibaca. Jawabannya besok pagi."
            last != null && w.day < last + RETRY -> "Kamu bisa melamar lagi ${Tanggal.text(last + RETRY)}."
            !passes(w, o) -> "Belum memenuhi syarat: ${Campus.statName(o.stat)} ${Campus.stat(w, o.stat)} dari ${asked(w, o)}. ${Campus.statHint(o.stat)}"
            w.money < FEE -> "Butuh Rp 5.000 untuk fotokopi berkas."
            w.minutes + MINUTES > 21 * 60 -> "Sudah terlalu malam untuk melamar."
            else -> null
        }
    }

    /** Hand in your papers. Returns a line for the toast, or null. */
    fun apply(e: Engine, o: Opening): String? {
        if (whyNot(e, o) != null) return null
        val w = e.w
        e.pay(-FEE, papers(w))
        w.vars["lamar_${o.job}"] = w.day
        w.flags += "lamar_tunggu_${o.job}"
        e.advance(MINUTES)
        return "Lamaran ke ${o.employer} sudah diserahkan. Jawabannya besok pagi."
    }

    /** Every morning: the answers to yesterday's applications. */
    fun morning(e: Engine) {
        val w = e.w
        for (o in openings) {
            if (!waiting(w, o.job)) continue
            w.flags -= "lamar_tunggu_${o.job}"
            val job = Content.jobs.first { it.id == o.job }
            val inside = if (helped(w, o)) " ${Content.contact(o.insider!!)?.name} sudah menitipkan namamu." else ""
            if (passes(w, o)) {
                e.unlock("job:${o.job}")
                w.vars["kerja_mulai_${o.job}"] = w.day
                val days = if (job.shifts.isEmpty()) "" else " Shift tiap ${job.shiftText}."
                e.notify("work", "Lamaran diterima", "${o.employer}: kamu mulai bekerja. ${job.title}, ${Kos.rp(job.pay)} per shift.$days$inside")
            } else {
                e.notify("work", "Lamaran belum diterima", "${o.employer} mencari yang ${Campus.statName(o.stat)}-nya minimal ${asked(w, o)}. Coba lagi setelah seminggu.$inside")
            }
        }
    }
}
