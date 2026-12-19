package com.rudi.game.data

import android.content.Context

/**
 * The live game progress: which chat replies the player picked and which
 * chats they have read. Saved slots hold a copy of this as text.
 */
class GameState(context: Context) {
    private val p = context.getSharedPreferences("game", Context.MODE_PRIVATE)

    val started: Boolean get() = p.getBoolean("started", false)

    fun newGame() {
        p.edit().clear().putBoolean("started", true).apply()
    }

    fun choice(threadId: String): Int = p.getInt("choice_$threadId", -1)
    fun setChoice(threadId: String, index: Int) = p.edit().putInt("choice_$threadId", index).apply()

    fun isRead(threadId: String): Boolean = p.getBoolean("read_$threadId", false)
    fun markRead(threadId: String) = p.edit().putBoolean("read_$threadId", true).apply()

    fun unread(t: Chats.Thread): Int =
        if (isRead(t.contact.id)) 0 else t.unread

    fun totalUnread(): Int = Chats.threads.sumOf { unread(it) }

    /** Number of replies picked so far; shown on save slots. */
    fun repliesMade(): Int = Chats.threads.count { choice(it.contact.id) >= 0 }

    /** Messages as the player currently sees them, picked replies included. */
    fun messages(t: Chats.Thread): List<Chats.Msg> {
        val c = choice(t.contact.id)
        if (c < 0 || c >= t.choices.size) return t.history
        val pick = t.choices[c]
        return t.history + Chats.Msg(true, pick.text, pick.time) + pick.replies
    }

    fun serialize(): String = encode(Chats.threads.map { ThreadProgress(it.contact.id, choice(it.contact.id), isRead(it.contact.id)) })

    fun restore(data: String) {
        val e = p.edit().clear().putBoolean("started", true)
        for (t in decode(data)) {
            e.putInt("choice_${t.id}", t.choice)
            e.putBoolean("read_${t.id}", t.read)
        }
        e.apply()
    }

    data class ThreadProgress(val id: String, val choice: Int, val read: Boolean)

    companion object {
        fun encode(list: List<ThreadProgress>): String =
            list.joinToString(",") { "${it.id}:${it.choice}:${if (it.read) 1 else 0}" }

        fun decode(data: String): List<ThreadProgress> = data.split(",").mapNotNull { part ->
            val f = part.split(":")
            if (f.size != 3 || f[0].isEmpty()) null
            else ThreadProgress(f[0], f[1].toIntOrNull() ?: -1, f[2] == "1")
        }
    }
}
