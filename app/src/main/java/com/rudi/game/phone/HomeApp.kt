package com.rudi.game.phone

import android.view.View
import android.widget.LinearLayout
import com.rudi.game.story.HomeLife
import com.rudi.game.ui.dp

/**
 * "Rumah": what you can do in your room, each with the time it takes and what it
 * does to the bars. Rest, a nap, TV and games bring energy and sanity back; chores
 * cost energy but calm you; cooking is cheaper than buying food.
 */
class HomeApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private val body = W.col(c)

    fun build(): View {
        fill()
        return h.nav.page(Apps.HOME.name, Apps.HOME.color, W.scroll(c, body))
    }

    private fun fill() {
        body.removeAllViews()
        body.addView(NeedsView(c, { e.w }, t.text, t.surface).apply { setPadding(c.dp(4), c.dp(4), c.dp(4), c.dp(8)) }, W.lp())
        val home = e.w.location == "rumah"
        body.addView(c.ptext(if (home) "Sekarang ${e.w.slot.label} ${e.w.clock}. Setiap kegiatan memakan waktu."
            else "Kamu sedang tidak di rumah. Pulang lewat Peta untuk melakukan kegiatan ini.", 13.5f, t.textDim), W.lp().apply { bottomMargin = c.dp(6) })
        body.addView(W.header(c, "Di rumah"))
        for (a in HomeLife.at("rumah")) body.addView(card(a), W.lp().apply { bottomMargin = c.dp(8) })
        body.addView(W.header(c, "Di luar"))
        for (a in HomeLife.all.filter { it.place != "rumah" }) body.addView(card(a), W.lp().apply { bottomMargin = c.dp(8) })
    }

    private fun card(a: HomeLife.Activity): View {
        val box = W.card(c)
        val top = W.row(c)
        top.addView(c.ptext(a.label, 16f, t.text, bold = true), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        top.addView(W.pill(c, "${a.minutes} menit", Apps.HOME.color))
        box.addView(top)
        box.addView(c.ptext(a.desc, 13f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
        val why = HomeLife.blocked(e, a)
        if (why != null) box.addView(c.ptext(why, 12.5f, W.ink(0xFFE5484D.toInt())), W.lp().apply { topMargin = c.dp(4) })
        val go = W.button(c, "Lakukan", color = Apps.HOME.color) {
            h.unlessSkipping(a.minutes, a.label.replaceFirstChar { it.lowercase() } + " (" + com.rudi.game.story.Reminders.duration(a.minutes) + ")", dest = a.place) {
                val r = HomeLife.doIt(e, a) ?: return@unlessSkipping
                h.sfx(Sfx.POP); h.toast(r); h.changed(); fill()
            }
        }
        W.disable(go, why != null)
        box.addView(go, W.lp().apply { topMargin = c.dp(8) })
        return box
    }
}
