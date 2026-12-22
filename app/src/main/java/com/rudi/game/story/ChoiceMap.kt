package com.rudi.game.story

/**
 * "Peta Pilihan": every decision of the story, day by day, built from the story
 * content itself so new beats and scenes show up without extra work.
 *
 * A branch [key] is stable across games, so the app can remember which branches
 * the player has found in any playthrough.
 */
object ChoiceMap {

    /** [note] says what the branch opens up, shown once the branch has been found. */
    class Branch(val key: String, val label: String, val taken: (World) -> Boolean, val note: String? = null)
    class Fork(val id: String, val day: Int, val who: String, val title: String, val branches: List<Branch>)

    private fun short(t: String, n: Int = 70) = if (t.length <= n) t else t.take(n - 1).trimEnd() + "…"

    private fun optionForks(id: String, day: Int, who: String, title: String, lines: List<Line>): List<Fork> {
        val out = ArrayList<Fork>()
        var n = 0
        fun walk(ls: List<Line>) {
            for (l in ls) if (l is Line.Choose) {
                val k = n++
                out += Fork("$id#$k", day, who, title, l.options.map { o ->
                    Branch("s:$id:${o.text.hashCode()}", o.text.trim('"'), { w -> o.text in w.picked }, Content.consequence(o.effects))
                })
                l.options.forEach { walk(it.then) }
            }
        }
        walk(lines)
        return out
    }

    val forks: List<Fork> by lazy {
        val out = ArrayList<Fork>()
        // Only chats whose answer changes the story (a reply sets a flag): small talk is no fork.
        for (b in Content.beats) if (b.replies.size >= 2 && b.replies.any { r -> r.effects.any { it is Effect.Flag } }) {
            val name = Content.contact(b.thread)?.name ?: b.thread
            out += Fork("c:" + b.id, b.cond.dayFrom, name, short(b.msgs.last().text),
                b.replies.mapIndexed { i, r -> Branch("c:${b.id}:$i", r.text, { w -> w.choices[b.id] == i }, Content.consequence(r.effects)) })
        }
        for (s in Content.scenes + Content.moreScenes) {
            out += Fork("v:" + s.id, s.cond.dayFrom, s.title, "Datang ke ${s.title}", listOf(
                Branch("v:${s.id}", "Datang", { w -> s.id in w.doneEvents })))
            out += optionForks(s.id, s.cond.dayFrom, s.title, short((s.lines.firstOrNull { it is Line.Say && it.who.isNotEmpty() } as? Line.Say)?.text ?: s.title), s.lines)
        }
        for (c in Content.calls) {
            val name = Content.contact(c.contact)?.name ?: c.contact
            out += optionForks(c.id, c.cond.dayFrom, "Telepon $name", short((c.lines.firstOrNull { it is Line.Say } as? Line.Say)?.text ?: name), c.lines)
        }
        for (m in Content.mails) for ((i, a) in m.actions.withIndex()) {
            out += Fork("m:${m.id}:$i", m.cond.dayFrom, "Surel ${m.from}", m.subject,
                listOf(Branch("m:${m.id}:$i", a.label, { w -> "mail:" + m.id in w.doneEvents })))
        }
        for (j in Content.jobs) if (j.effects.any { it is Effect.Flag }) {
            out += Fork("j:" + j.id, j.cond.dayFrom, "Kerja", j.title,
                listOf(Branch("j:" + j.id, "Selesaikan", { w -> w.jobsDone.keys.any { it.startsWith(j.id + "@") } })))
        }
        out += Fork("festival", World.LAST_DAY, "Bukit Senja", "Festival Lentera di malam purnama", listOf(
            Branch("festival", "Datang ke festival", { w -> "festival" in w.doneEvents })))
        out += Fork("festival#final", World.LAST_DAY, "Bukit Senja", "Yang kamu katakan sebelum lentera terbang", listOf(
            Branch("f:susul", "Aku akan menyusulmu ke Kota Pelabuhan.", { w -> w.has("final_susul") }, "Butuh kedekatan dan jalan ke Kota Pelabuhan"),
            Branch("f:janji", "Purnama berikutnya, kita lihat bulan lagi.", { w -> w.has("final_janji") }, "Butuh kedekatan dengan Aira"),
            Branch("f:pisah", "Terima kasih untuk dua minggu ini.", { w -> w.has("final_pisah") }),
            Branch("f:tahan", "Jangan pergi.", { w -> w.has("final_tahan") }),
        ))
        // The map is Bab 1's: the chapters after the festival have no fixed shape to map.
        out.filter { it.day <= World.LAST_DAY }.sortedBy { it.day }
    }

    /** Index of the branch taken in this game, or null. */
    fun taken(f: Fork, w: World): Int? = f.branches.indexOfFirst { it.taken(w) }.takeIf { it >= 0 }

    fun keysTaken(w: World): List<String> = forks.flatMap { f -> f.branches.filter { it.taken(w) }.map { it.key } }

    fun total(): Int = forks.sumOf { it.branches.size }
}
