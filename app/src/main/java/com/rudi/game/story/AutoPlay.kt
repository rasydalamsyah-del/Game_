package com.rudi.game.story

/**
 * Plays the whole week, day 1 to 5, with a fixed style of play, using the same
 * engine calls the apps use. Unit tests check every ending this way, and the
 * debug build can run it on a device to photograph the ending it reaches.
 */
object AutoPlay {
    val styles = listOf("susul", "rekomendasi", "janji", "pisah", "terlambat")

    private fun playScene(e: Engine, s: Scene, pick: Int) {
        fun run(lines: List<Line>) {
            for (l in lines) when (l) {
                is Line.Choose -> { val o = l.options[pick.coerceAtMost(l.options.lastIndex)]; e.w.picked += o.text; e.apply(o.effects); run(o.then) }
                is Line.Do -> e.apply(l.effects)
                is Line.Say -> Unit
            }
        }
        run(s.lines)
        e.finishScene(s)
    }

    private fun replyAll(e: Engine, pick: Int) {
        for (c in Content.contacts) while (true) {
            val b = e.pendingReply(c.id) ?: break
            e.reply(b, pick.coerceAtMost(b.replies.lastIndex))
        }
    }

    private fun go(e: Engine, place: String, pick: Int) { e.travel(place)?.let { playScene(e, it, pick) } }

    private fun until(e: Engine, slot: Slot) { var g = 0; while (e.w.slot != slot && g++ < 24) e.advance(60) }

    private fun work(e: Engine, id: String) {
        val j = e.jobsToday().firstOrNull { it.id == id } ?: return
        var g = 0
        while (!e.canWork(j) && g++ < 12) e.advance(60)
        if (e.canWork(j)) e.finishJob(j, 100)
    }

    private fun mail(e: Engine, id: String) {
        val m = e.inbox().firstOrNull { it.id == id } ?: return
        m.actions.firstOrNull()?.let { e.mailAction(m, it) }
    }

    private fun festival(e: Engine, pick: Int) {
        replyAll(e, pick)
        until(e, Slot.MALAM)
        go(e, "bukit", pick)
    }

    /** Runs a new week in [e] with [style]; returns the ending reached. */
    fun run(e: Engine, style: String): String? {
        val warm = style in setOf("susul", "rekomendasi", "janji")
        val pick = if (warm) 0 else 1
        replyAll(e, pick)
        if (style != "terlambat") go(e, "bukit", if (warm) 2 else 0)
        replyAll(e, pick)
        // Day 2: work, and the gift for Aira on warm weeks.
        e.sleep(); replyAll(e, pick)
        if (style == "rekomendasi") { work(e, "laporan"); work(e, "presentasi") }
        if (warm) e.buy("pembatas", 35_000, "Pembatas buku kayu")
        // Day 3: Dita's cafe on the job-application week.
        e.sleep(); replyAll(e, pick)
        if (style == "susul") { until(e, Slot.SIANG); go(e, "kafe", 0); mail(e, "m_lowongan") }
        // Day 4.
        e.sleep(); replyAll(e, pick)
        if (style == "rekomendasi") mail(e, "m_rekomendasi")
        // Day 5.
        e.sleep()
        if (style == "terlambat") e.sleep() else festival(e, pick)
        return e.w.ending
    }
}
