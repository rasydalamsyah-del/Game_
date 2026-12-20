package com.rudi.game.story

/**
 * "Sebelumnya di Langit Senja": three short lines for a player coming back to a
 * saved game. Where they are, the last choice that counted, and what's next.
 */
object Recap {
    fun lines(e: Engine): List<String> {
        val w = e.w
        val out = ArrayList<String>()
        out += "Hari ${w.day}, ${w.slot.label.lowercase()} pukul ${w.clock}. Kamu di ${Content.place(w.location).name}."
        // The latest-day decision taken in this game.
        val last = ChoiceMap.forks.lastOrNull { f -> f.branches.size > 1 && ChoiceMap.taken(f, w) != null }
        if (last != null) {
            val b = last.branches[ChoiceMap.taken(last, w)!!]
            out += "Pilihan terakhirmu (${last.who}): \"${b.label}\""
        }
        val next = e.calendarFor(w.day).firstOrNull { it.minutes >= w.minutes }
            ?: (w.day + 1..World.LAST_DAY).firstNotNullOfOrNull { d -> e.calendarFor(d).firstOrNull() }
        if (next != null) out += (if (next.day == w.day) "Berikutnya hari ini, ${next.time}: " else "Berikutnya hari ${next.day}, ${next.time}: ") + next.title
        return out
    }
}
