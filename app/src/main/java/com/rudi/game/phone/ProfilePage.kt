package com.rudi.game.phone

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.story.Contact
import com.rudi.game.story.Profiles
import com.rudi.game.ui.dp

/** A contact's profile, like a messaging app's: picture, number, status, and what you know about them. */
class ProfilePage(private val h: PhoneHost, private val ct: Contact) {
    fun build(): View {
        val c = h.ctx
        val t = Themes.cur.t
        val w = h.engine.w
        val p = Profiles.all[ct.id]
        val body = W.col(c)
        val top = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        top.addView(Avatar(c, ct.name, ct.color), LinearLayout.LayoutParams(c.dp(132), c.dp(132)))
        top.addView(c.ptext(ct.name, 24f, t.text, bold = true, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(12) })
        if (p != null) top.addView(c.ptext(p.role, 14f, t.textDim, gravity = Gravity.CENTER))
        // Who someone is opens up as the story goes; early on the picture is still thin.
        val knownCount = Profiles.facts(w, ct.id).size
        if (p != null && knownCount * 2 < p.facts.size) {
            top.addView(W.pill(c, "Identitas belum lengkap · ${knownCount} dari ${p.facts.size} hal", ct.color), LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(6) })
        }
        top.addView(c.ptext(ct.phone, 14f, t.textDim, gravity = Gravity.CENTER), W.lp().apply { topMargin = c.dp(2) })
        body.addView(top, W.lp().apply { bottomMargin = c.dp(14) })

        val info = W.card(c)
        fun row(label: String, value: String) {
            val r = W.row(c)
            r.addView(c.ptext(label, 13.5f, t.textDim), LinearLayout.LayoutParams(c.dp(96), ViewGroup.LayoutParams.WRAP_CONTENT))
            r.addView(c.ptext(value, 15f, t.text), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            info.addView(r, W.lp().apply { topMargin = c.dp(4) })
        }
        row("Status", ct.status)
        row("Hubungan", Profiles.closeness(w, ct.id))
        body.addView(info, W.lp().apply { bottomMargin = c.dp(10) })

        if (p != null) {
            body.addView(W.header(c, "Tentang"))
            body.addView(W.card(c).apply { addView(c.ptext(p.about, 15f, t.text).apply { setLineSpacing(0f, 1.3f) }) }, W.lp().apply { bottomMargin = c.dp(10) })
            body.addView(W.header(c, "Yang kamu tahu"))
            val facts = W.card(c)
            val known = Profiles.facts(w, ct.id)
            for (f in known) facts.addView(c.ptext("•  $f", 14.5f, t.text).apply { setLineSpacing(0f, 1.25f) }, W.lp().apply { topMargin = c.dp(4) })
            val hidden = p.facts.size - known.size
            if (hidden > 0) facts.addView(c.ptext("$hidden hal lagi akan kamu ketahui seiring cerita.", 13f, t.textDim), W.lp().apply { topMargin = c.dp(8) })
            body.addView(facts)
        }
        val row = W.row(c).apply { setPadding(0, c.dp(16), 0, 0) }
        row.addView(W.button(c, "Telepon", filled = false, color = Apps.PHONE.color) { CallFlow(h).outgoing(ct.id) }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = c.dp(6) })
        row.addView(W.button(c, "Kirim uang", filled = false, color = Apps.PAY.color) { h.nav.home(); h.openApp("pay", ct.id) }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = c.dp(6) })
        body.addView(row)
        return h.nav.page("Info kontak", ct.color, W.scroll(c, body))
    }
}
