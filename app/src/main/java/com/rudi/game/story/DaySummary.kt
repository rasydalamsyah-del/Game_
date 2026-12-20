package com.rudi.game.story

/**
 * "Akhir Hari N": what changed today, shown before sleeping, so choices have a
 * visible result. Lists only what happened; it never tells what is still to come
 * beyond tomorrow's first calendar entry.
 */
object DaySummary {
    fun lines(e: Engine): List<String> {
        val w = e.w
        val out = ArrayList<String>()
        val visited = (w.doneEvents - w.startEvents).mapNotNull { id ->
            (Content.scenes + Content.moreScenes).firstOrNull { it.id == id }?.title
        }.distinct()
        if (visited.isNotEmpty()) out += "Kamu ke " + visited.joinToString(", ") + "."
        val newFlags = w.flags.filter { it !in w.startFlags }.mapNotNull { Content.flagNote(it) }.distinct()
        out += newFlags
        for (c in Content.contacts) {
            val d = w.v(c.id) - (w.startVars[c.id] ?: 0)
            // One line per person: skip anyone a line above already talks about.
            if (d == 0 || newFlags.any { c.name in it }) continue
            if (d > 0) out += "${c.name} makin dekat denganmu" + if (d >= 2) " (banyak)." else "."
            else out += "${c.name} kecewa padamu, " + why(w, c.id) + "."
        }
        val dm = w.money - w.startMoney
        if (dm != 0L) out += "Uang hari ini: " + (if (dm > 0) "+" else "-") + "Rp " + "%,d".format(kotlin.math.abs(dm)).replace(',', '.') + "."
        if (out.isEmpty()) out += "Hari yang tenang. Tidak banyak yang berubah."
        if (w.day < World.LAST_DAY) e.calendarFor(w.day + 1).firstOrNull()?.let { out += "Besok ${it.time}: ${it.title}" }
        return out
    }

    /** A short reason for someone's disappointment today. */
    private fun why(w: World, who: String): String = when {
        who == "aira" && !w.has("bukit_1") -> "karena kamu tidak datang ke Bukit Senja"
        who == "aira" && "\"Kenapa baru bilang sekarang?\"" in w.picked && w.day == 1 -> "karena pertanyaanmu di bukit"
        who == "bima" && w.has("batal_futsal") -> "karena futsalnya batal"
        else -> "karena pilihanmu hari ini"
    }
}
