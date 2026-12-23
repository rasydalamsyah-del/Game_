package com.rudi.game.phone

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.story.giftsTo
import com.rudi.game.story.Contact
import com.rudi.game.story.Profiles
import com.rudi.game.ui.dp

/**
 * A contact's profile, like a messaging app's: picture, number, status, and what
 * you know about them. Likes, hobbies, dislikes, background and birthday start as
 * "???" with a hint, and open as you talk and get closer (see story/Profiles).
 */
class ProfilePage(private val h: PhoneHost, private val ct: Contact) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val w get() = h.engine.w

    fun build(): View {
        val p = Profiles.all[ct.id]
        val body = W.col(c)
        val top = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        top.addView(Avatar(c, ct.name, com.rudi.game.story.Persona.colorOf(ct.id, ct.color)), LinearLayout.LayoutParams(c.dp(132), c.dp(132)))
        top.addView(c.ptext(ct.name, 24f, t.text, bold = true, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(12) })
        if (p != null) top.addView(c.ptext(p.role, 14f, t.textDim, gravity = Gravity.CENTER))
        top.addView(c.ptext(ct.phone, 14f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(2) })
        if (p != null) {
            // Who someone is opens up as you get to know them.
            val (known, total) = Profiles.known(w, ct.id)
            top.addView(W.pill(c, "Kamu tahu $known dari $total hal tentang ${ct.name}", W.ink(com.rudi.game.story.Persona.colorOf(ct.id, ct.color), t.bg)), LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(8) })
        }
        body.addView(top, W.lp().apply { bottomMargin = c.dp(14) })

        val info = W.card(c)
        info.addView(infoRow("Status", ct.status))
        info.addView(relationRow(), W.lp().apply { topMargin = c.dp(4) })
        com.rudi.game.story.Romance.statusLine(w, ct.id)?.let { info.addView(infoRow("Asmara", it), W.lp().apply { topMargin = c.dp(4) }) }
        if (com.rudi.game.story.Percaya.touched(w, ct.id)) com.rudi.game.story.Percaya.trust(w, ct.id).let {
            info.addView(infoRow("Kepercayaan", com.rudi.game.story.Percaya.label(it) + " ($it)"), W.lp().apply { topMargin = c.dp(4) })
        }
        body.addView(info, W.lp().apply { bottomMargin = c.dp(6) })

        if (p != null) {
            for (s in Profiles.Section.values()) {
                // A memory of a choice shows only once you made it (Profiles.memory), never as "???".
                val facts = p.facts.filter { it.section == s && (!it.gate.hidden || Profiles.isOpen(w, ct.id, it)) }
                if (facts.isEmpty() && s != Profiles.Section.TENTANG) continue
                body.addView(W.header(c, s.title))
                val card = W.card(c)
                if (s == Profiles.Section.TENTANG) card.addView(c.ptext(p.about, 15f, t.text).apply { setLineSpacing(0f, 1.3f) })
                for ((i, f) in facts.withIndex()) {
                    val first = i == 0 && s != Profiles.Section.TENTANG
                    card.addView(factRow(f), W.lp().apply { topMargin = if (first) 0 else c.dp(10) })
                }
                body.addView(card, W.lp().apply { bottomMargin = c.dp(6) })
            }
        }
        // "Hadiah darimu": what you have sent them by courier, and how it landed.
        val gifts = h.engine.giftsTo(ct.id)
        body.addView(W.header(c, "Hadiah darimu"))
        val giftCard = W.card(c)
        if (gifts.isEmpty()) giftCard.addView(c.ptext("Belum ada. Hadiah bisa dikirim dari Tas lewat kurir.", 14f, t.textDim))
        for ((i, g) in gifts.withIndex()) {
            val r = W.row(c)
            val mid = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
            mid.addView(c.ptext(g.name, 15f, t.text, bold = true))
            mid.addView(c.ptext(com.rudi.game.story.Tanggal.text(g.day), 12.5f, t.textDim))
            r.addView(mid, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            when {
                g.liked -> r.addView(W.pill(c, "♥ suka", 0xFFEC628C.toInt()))
                g.disliked -> r.addView(W.pill(c, "kurang suka", 0xFFE5A93D.toInt()))
            }
            r.contentDescription = "${g.name}, hari ${g.day}" + when { g.liked -> ", ${ct.name} suka"; g.disliked -> ", ${ct.name} kurang suka"; else -> "" }
            giftCard.addView(r, W.lp().apply { topMargin = if (i == 0) 0 else c.dp(10) })
        }
        body.addView(giftCard, W.lp().apply { bottomMargin = c.dp(6) })
        val row = W.row(c).apply { setPadding(0, c.dp(16), 0, 0) }
        row.addView(W.button(c, "Telepon", filled = false, color = Apps.PHONE.color) { CallFlow(h).outgoing(ct.id) }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = c.dp(6) })
        row.addView(W.button(c, "Kirim uang", filled = false, color = Apps.PAY.color) { h.nav.home(); h.openApp("pay", ct.id) }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = c.dp(6) })
        body.addView(row)
        if (com.rudi.game.story.Romance.available(w, ct.id)) body.addView(W.button(c, "Ajak jalan", filled = false, color = com.rudi.game.story.Persona.colorOf(ct.id, ct.color)) { DateSheet.open(h, ct) },
            W.lp().apply { topMargin = c.dp(8) })
        return h.nav.page("Info kontak", com.rudi.game.story.Persona.colorOf(ct.id, ct.color), W.scroll(c, body))
    }

    private fun infoRow(label: String, value: String): View {
        val r = W.row(c)
        r.addView(c.ptext(label, 13.5f, t.textDim), LinearLayout.LayoutParams(c.dp(96), ViewGroup.LayoutParams.WRAP_CONTENT))
        r.addView(c.ptext(value, 15f, t.text), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return r
    }

    /**
     * The "Hubungan" row. ROMANCE HOOK: the coordinator swaps the value for
     * Romance.statusLine(w, ct.id) once story/Romance.kt is merged; until then it
     * shows how close you are in words.
     */
    private fun relationRow(): View = infoRow("Hubungan", Profiles.closeness(w, ct.id))

    /** One fact: open (an item or place name in small bold over its note, or plain text) or "???" with a hint. */
    private fun factRow(f: Profiles.Fact): View {
        val box = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        if (!Profiles.isOpen(w, ct.id, f)) {
            box.addView(c.ptext("???", 15f, t.textDim, bold = true))
            box.addView(c.ptext("Terkunci · " + f.gate.hint, 12.5f, t.textDim))
            return box
        }
        val thing = Profiles.thingName(f)
        if (thing != null) {
            val head = W.row(c)
            head.addView(c.ptext(thing, 13f, W.ink(com.rudi.game.story.Persona.colorOf(ct.id, ct.color)), bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            head.addView(c.ptext(if (f.item != null) "Barang" else "Tempat", 11.5f, t.textDim))
            box.addView(head)
        }
        box.addView(c.ptext(f.text, 14.5f, t.text).apply { setLineSpacing(0f, 1.25f) })
        return box
    }
}
