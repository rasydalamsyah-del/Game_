package com.rudi.game.phone

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import com.rudi.game.story.Contact
import com.rudi.game.story.Place
import com.rudi.game.story.Reminders
import com.rudi.game.story.Romance
import com.rudi.game.story.World
import com.rudi.game.story.canConfess
import com.rudi.game.story.canPropose
import com.rudi.game.story.confess
import com.rudi.game.story.dateBlocked
import com.rudi.game.story.datePlaces
import com.rudi.game.story.finishDate
import com.rudi.game.story.invite
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.roundRect

/**
 * The "Ajak" sheet of a chat with someone you can date: places open now (♥ for
 * the ones they love), "Nyatakan perasaan" once you are close, and "Lamar" once
 * you are together and carry a ring. [show] plays the new chat messages (from the
 * first [before] on) and then calls its second argument; from a page without the
 * chat on screen it can simply call it.
 */
class DateSheet(private val h: PhoneHost, private val ct: Contact, private val show: (before: Int, next: () -> Unit) -> Unit) {
    private val c = h.ctx
    private val e get() = h.engine
    private val t get() = Themes.cur.t
    private var propose = false
    private val pink = 0xFFEC628C.toInt()

    fun open() { h.overlay.push(build(), fullHeight = false) }

    private fun reopen() { h.overlay.pop(); open() }

    private fun build(): View {
        val panel = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = roundRect(t.surface, c.dpf(22)); setPadding(c.dp(16), c.dp(18), c.dp(16), c.dp(16))
        }
        panel.addView(c.ptext(if (propose) "Lamar ${ct.name}" else "Ajak ${ct.name}", 18f, t.text, bold = true))
        Romance.statusLine(e.w, ct.id)?.let { panel.addView(c.ptext(it, 13.5f, W.ink(pink), bold = true), W.lp().apply { topMargin = c.dp(2) }) }
        if (!propose && e.canConfess(ct.id)) {
            panel.addView(W.button(c, "Nyatakan perasaan", color = pink) { confess() }.apply { contentDescription = "Nyatakan perasaan ke ${ct.name}" },
                W.lp().apply { topMargin = c.dp(12) })
        }
        if (!propose && e.canPropose(ct.id)) {
            panel.addView(W.button(c, "Lamar dengan cincin", filled = false, color = pink) { propose = true; reopen() },
                W.lp().apply { topMargin = c.dp(12) })
        }
        val blocked = e.dateBlocked(ct.id)
        if (blocked != null) {
            panel.addView(c.ptext(blocked, 14f, t.textDim), W.lp().apply { topMargin = c.dp(12) })
        } else {
            val places = e.datePlaces(ct.id)
            panel.addView(c.ptext(if (propose) "Pilih tempat untuk melamar. Kalian berangkat sekarang."
                else "Tempat yang buka sekarang. Tanda ♥ berarti ${ct.name} suka tempat itu.", 13.5f, t.textDim),
                W.lp().apply { topMargin = c.dp(12); bottomMargin = c.dp(6) })
            if (places.isEmpty()) panel.addView(c.ptext("Tidak ada tempat yang bisa dikunjungi sekarang. Coba di jam lain.", 14f, t.textDim))
            val list = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            for (p in places) list.addView(placeRow(p), W.lp())
            val scroll = ScrollView(c).apply { isVerticalScrollBarEnabled = false; addView(list) }
            panel.addView(scroll, W.lp(h = if (places.size > 5) c.dp(320) else ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        panel.addView(W.button(c, "Batal", filled = false) { h.overlay.pop() }, W.lp().apply { topMargin = c.dp(10) })
        return panel
    }

    private fun placeRow(p: Place): View {
        val row = W.row(c).apply { setPadding(c.dp(4), c.dp(10), c.dp(4), c.dp(10)) }
        val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        mid.addView(c.ptext(p.name, 15.5f, t.text, bold = true))
        val trip = e.travelCost(p)
        val end = World.clockText(e.w.minutes + trip + Romance.DATE_MINUTES)
        mid.addView(c.ptext((if (trip == 0) "Kamu sudah di sini" else "$trip menit perjalanan") + " · selesai sekitar $end", 12.5f, t.textDim))
        row.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (Romance.liked(ct.id, p.id)) row.addView(W.pill(c, "♥ disukai", pink))
        row.contentDescription = p.name + if (Romance.liked(ct.id, p.id)) ", disukai ${ct.name}" else ""
        W.tappable(row) { ask(p) }
        return row
    }

    /** Asks before leaving: where, how long, when it ends, and what it would miss in the Kalender. */
    private fun ask(p: Place) {
        val trip = e.travelCost(p)
        val minutes = trip + Romance.DATE_MINUTES
        val end = World.clockText(e.w.minutes + minutes)
        val lead = if (propose) "Lamar ${ct.name} di ${p.name}?" else "Ajak ${ct.name} ke ${p.name}?"
        val how = (if (trip == 0) "" else "$trip menit perjalanan, lalu ") + "sekitar ${Reminders.duration(Romance.DATE_MINUTES)} bersama. Selesai sekitar pukul $end."
        val miss = Reminders.wouldSkip(e, minutes, p.id)?.let { "\n\nKamu akan melewatkan ${it.title} pukul ${it.time}." } ?: ""
        h.overlay.confirm("$lead\n$how$miss", "Berangkat", "Batal") { go(p) }
    }

    private fun go(p: Place) {
        h.overlay.pop()
        val before = e.messages(ct.id).size
        val r = e.invite(ct.id, p.id, propose)
        if (!r.ok) { h.sfx(Sfx.ERROR); h.toast(r.message); return }
        h.sfx(Sfx.POP)
        show(before) {
            h.changed()
            val scene = r.scene
            if (!r.accepted || scene == null) { h.toast(r.message); return@show }
            h.toast(r.message)
            h.playScene(scene.title, com.rudi.game.story.Content.backdrop(scene.id, p.id), scene.lines) {
                val after = e.messages(ct.id).size
                e.finishDate(scene)
                h.sfx(Sfx.SUCCESS)
                if (scene.id.startsWith("lamar:")) h.toast("Kamu dan ${ct.name} resmi bertunangan")
                show(after) {
                    h.changed()
                    // A story moment that became due at the place plays after the date.
                    r.then?.let { st -> h.playScene(st.title, com.rudi.game.story.Content.backdrop(st.id, p.id), st.lines) { e.finishScene(st); h.changed() } }
                }
            }
        }
    }

    private fun confess() {
        h.overlay.pop()
        val before = e.messages(ct.id).size
        val r = e.confess(ct.id)
        if (!r.ok) { h.toast(r.message); return }
        h.sfx(Sfx.POP)
        show(before) {
            if (r.accepted) h.sfx(Sfx.SUCCESS)
            h.toast(r.message)
            h.changed()
        }
    }

    companion object {
        /** The sheet from a page with no conversation on screen (e.g. the profile): messages just land in the chat. */
        fun open(h: PhoneHost, ct: Contact) = DateSheet(h, ct) { _, next -> next() }.open()
    }
}
