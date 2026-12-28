package com.rudi.game.story

/**
 * "Akhir Hari N": what changed today, shown before sleeping, so choices have a
 * visible result. Three fixed parts (people, work and money, body), what in the
 * routes ends or was missed today, and what sleeping now would cost, with a way to
 * act on it first. It never tells what is still to come beyond tomorrow's first
 * calendar entry.
 */
object DaySummary {

    /** A part of the card: its title and lines. */
    class Part(val title: String, val lines: List<String>)

    /** Something sleeping now would cost, and where to fix it: "chat:<id>", "needs". */
    class Warning(val text: String, val action: String, val open: String)

    /** All lines in order (the card shows them in [parts]). */
    fun lines(e: Engine): List<String> = parts(e).flatMap { it.lines } + listOfNotNull(tomorrow(e))

    fun parts(e: Engine): List<Part> {
        val w = e.w
        val people = ArrayList<String>()
        val visited = (w.doneEvents - w.startEvents).mapNotNull { id ->
            (Content.scenes + Content.moreScenes).firstOrNull { it.id == id }?.title
        }.distinct()
        if (visited.isNotEmpty()) people += "Kamu ke " + visited.joinToString(", ") + "."
        val newFlags = w.flags.filter { it !in w.startFlags }.mapNotNull { Content.flagNote(it) }.distinct()
        people += newFlags
        for (c in Content.contacts) {
            val d = w.v(c.id) - (w.startVars[c.id] ?: 0)
            // One line per person: skip anyone a line above already talks about.
            if (d == 0 || newFlags.any { c.name in it }) continue
            if (d > 0) people += "${c.name} makin dekat denganmu" + if (d >= 2) " (banyak)." else "."
            else people += "${c.name} kecewa padamu, " + why(w, c.id) + "."
        }
        val money = ArrayList<String>()
        // Today's work: what, the score and the pay.
        for ((key, score) in w.jobsDone) {
            if (!key.endsWith("@" + w.day)) continue
            val j = Content.jobs.firstOrNull { it.id == key.substringBefore("@") } ?: continue
            money += "Kerja: ${j.title}, nilai $score, +${rp(e.jobPay(j, score))}."
        }
        val dm = w.money - w.startMoney
        val todays = w.txns.filter { it.day == w.day }
        val inn = todays.filter { it.amount > 0 }.sumOf { it.amount }
        val out = todays.filter { it.amount < 0 }.sumOf { -it.amount }
        if (dm != 0L || inn > 0 || out > 0) money += "Uang hari ini: " + (if (dm >= 0) "+" else "-") + rp(kotlin.math.abs(dm)) +
            (if (inn > 0 && out > 0) " (masuk ${rp(inn)} · keluar ${rp(out)})." else ".")
        val body = listOfNotNull("Tubuh: " + listOf(Needs.SEHAT, Needs.MAKAN, Needs.MINUM, Needs.ENERGI).joinToString(" · ") { "${Needs.SHORT[it] ?: it} ${Needs.get(w, it)}" } + ".", Needs.hurtLine(w))
        val parts = ArrayList<Part>()
        if (people.isNotEmpty()) parts += Part("Orang", people)
        if (money.isNotEmpty()) parts += Part("Kerja dan uang", money)
        parts += Part("Tubuh", body)
        routes(e).takeIf { it.isNotEmpty() }?.let { parts += Part("Rute", it) }
        if (people.isEmpty() && money.isEmpty()) parts.add(0, Part("Hari ini", listOf("Hari yang tenang. Tidak banyak yang berubah.")))
        return parts
    }

    /** Tomorrow's first appointment, if any. */
    fun tomorrow(e: Engine): String? = if (e.w.day < Life.horizon(e.w)) e.calendarFor(e.w.day + 1).firstOrNull()?.let { if (it.allDay) "Besok libur: ${it.title}" else "Besok ${it.time}: ${it.title}" } else null

    /** Route steps whose last day is today: missed already, or still possible tonight. */
    fun routes(e: Engine): List<String> {
        val w = e.w
        val out = ArrayList<String>()
        for (p in Route.paths.filter { Route.visible(w, it) }) for (s in Route.shown(w, p)) {
            if (s.step.dayTo != w.day || s.title == "???" || s.state == Route.State.DONE) continue
            out += if (s.state == Route.State.MISSED || Route.hourGone(w, s.step)) "Langkah ${p.name} terlewat: ${s.title}."
            else "Langkah ${p.name} berakhir malam ini: ${s.title}."
        }
        return out
    }

    /** What sleeping now would cost: hunger or thirst hurting health, someone feeling forgotten. */
    fun warnings(e: Engine): List<Warning> {
        val w = e.w
        val out = ArrayList<Warning>()
        val hungry = Needs.get(w, Needs.MAKAN) < 20
        val thirsty = Needs.get(w, Needs.MINUM) < 20
        if (hungry || thirsty) out += Warning("Kamu " + (if (hungry && thirsty) "lapar dan haus" else if (hungry) "lapar" else "haus") +
            ". Tidur sekarang menurunkan Sehat.", if (hungry) "Makan dulu" else "Minum dulu", "needs")
        for (c in Content.contacts) {
            if (!Romance.available(w, c.id) || !Romance.courting(w, c.id) || w.v(c.id) <= 0) continue
            val st = Romance.stage(w, c.id) ?: continue
            if (st < Romance.Stage.TEMAN) continue
            val days = w.day + 1 - Romance.lastTouchDay(w, c.id)
            if (days > Romance.IGNORE_DAYS && w.romanceLog["pudar:" + c.id] != w.day + 1)
                out += Warning("${c.name} belum kamu sapa ${days - 1} hari. Malam ini kedekatan bisa turun.", "Sapa", "chat:" + c.id)
        }
        // Aira far away: no closeness lost, but a gentle note after almost two weeks.
        if (w.has(Life.DONE) && !w.has("bab1_akhir_terlambat") && w.day <= Life.WRITTEN_DAYS && AiraJauh.quietDays(w) >= AiraJauh.QUIET_DAYS - 2)
            out += Warning("${Romance.name("aira")} belum kamu sapa ${AiraJauh.quietDays(w)} hari. Satu pesan sudah cukup.", "Sapa", "chat:aira")
        return out
    }

    private fun rp(v: Long) = "Rp " + "%,d".format(v).replace(',', '.')

    /** A short reason for someone's disappointment today. */
    private fun why(w: World, who: String): String = when {
        who == "aira" && !w.has("bukit_1") -> "karena kamu tidak datang ke Bukit Senja"
        who == "aira" && "\"Kenapa baru bilang sekarang?\"" in w.picked && w.day == 1 -> "karena pertanyaanmu di bukit"
        who == "bima" && w.has("batal_futsal") -> "karena futsalnya batal"
        else -> "karena pilihanmu hari ini"
    }
}
