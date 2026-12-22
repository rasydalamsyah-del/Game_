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
        // The newest decision that counted, in the order it was made (not the day it could first appear).
        val byKey = ChoiceMap.forks.filter { it.branches.size > 1 }.flatMap { f -> f.branches.map { it.key to (f to it) } }.toMap()
        val last = w.picks.toList().asReversed().firstNotNullOfOrNull { byKey[it] }
            ?: ChoiceMap.forks.lastOrNull { f -> f.branches.size > 1 && ChoiceMap.taken(f, w) != null }?.let { f -> f to f.branches[ChoiceMap.taken(f, w)!!] }
        if (last != null) out += "Pilihan terakhirmu (${last.first.who}): \"${last.second.label}\""
        // What waits for you: unanswered chats, a call to return, new mail, a low bar.
        val waiting = ArrayList<String>()
        val replies = Content.threads.count { e.pendingReply(it.id) != null }
        if (replies > 0) waiting += "$replies chat belum dibalas"
        val calls = e.callsWaiting().size
        if (calls > 0) waiting += "$calls telepon perlu dibalas"
        if (e.unreadMail() > 0) waiting += "${e.unreadMail()} surel baru"
        for (n in listOf(Needs.MAKAN, Needs.MINUM, Needs.ENERGI)) if (Needs.low(w, n)) waiting += "${Needs.SHORT[n] ?: n} ${Needs.get(w, n)}"
        if (waiting.isNotEmpty()) out += "Menunggumu: " + waiting.joinToString(" · ")
        // Next: an appointment still ahead, or one under way that can still be joined.
        val next = e.calendarFor(w.day).firstOrNull { it.minutes >= w.minutes || (it.place != null && w.minutes < it.until && !Reminders.attended(w, it)) }
            ?: (w.day + 1..World.LAST_DAY).firstNotNullOfOrNull { d -> e.calendarFor(d).firstOrNull() }
        if (next != null) out += when {
            next.day != w.day -> "Berikutnya hari ${next.day}, ${next.time}: ${next.title}"
            next.minutes < w.minutes -> "Sedang berlangsung sejak ${next.time}, masih sempat sampai ${World.clockText(next.until)}: ${next.title}"
            else -> "Berikutnya hari ini, ${next.time}: ${next.title}"
        }
        return out
    }
}
