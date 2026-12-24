package com.rudi.game.phone

import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.rudi.game.data.GameStore
import com.rudi.game.data.SaveStore
import com.rudi.game.story.ChoiceMap
import com.rudi.game.story.World
import com.rudi.game.ui.dp

/**
 * "Peta Pilihan": the week's decisions day by day. Shows what was picked in this
 * game, what was found in earlier games, and what is still hidden. After the
 * first ending the player can go back to the start of any day of this game.
 */
class ChoiceMapPage(private val h: PhoneHost, private val onJump: () -> Unit) {

    fun build(): View {
        val c = h.ctx
        val t = Themes.cur.t
        val store = SaveStore(c)
        val w = h.engine.w
        val canJump = store.anyEndingSeen()
        // After two endings, hidden branches hint at what they open (never their words).
        val hints = com.rudi.game.story.Content.endings.count { store.endingSeen(it.id) } >= 2
        val body = W.col(c)

        val keys = ChoiceMap.forks.flatMap { f -> f.branches.map { it.key } }
        val found = keys.count { store.found(it) }
        val intro = W.card(c)
        intro.addView(c.ptext("Pilihan ditemukan: $found / ${keys.size}", 16f, t.text, bold = true))
        intro.addView(c.ptext("● pilihanmu di permainan ini\n○ pernah kamu pilih di permainan lain\n??? belum pernah ditemukan" + if (hints) "\nSetelah dua akhir cerita, ??? memberi sedikit petunjuk." else "", 13.5f, t.textDim).apply { setLineSpacing(0f, 1.25f) }, W.lp().apply { topMargin = c.dp(6) })
        intro.addView(c.ptext(if (canJump) "Ketuk \"Mulai dari Hari ...\" untuk kembali ke awal hari itu dan mencoba jalan lain." else "Temukan satu akhir cerita untuk bisa mengulang dari awal hari tertentu.", 13.5f, t.textDim), W.lp().apply { topMargin = c.dp(8) })
        body.addView(intro, W.lp().apply { bottomMargin = c.dp(6) })

        for (day in 1..World.LAST_DAY) {
            val head = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            head.addView(W.header(c, "Hari $day" + if (day == w.day && w.ending == null) " · hari ini" else ""), LinearLayout.LayoutParams(0, W.lp().height, 1f))
            if (canJump && GameStore.dayStart(c, day) != null) {
                head.addView(W.button(c, "Mulai dari Hari $day", filled = false) {
                    h.overlay.confirm("Kembali ke awal Hari $day?\nPermainan sekarang disimpan dulu di simpanan otomatis.", "Ulangi") {
                        SaveStore(c).put(SaveStore.AUTOSAVE, h.engine.w)
                        if (GameStore.jumpTo(c, day)) onJump()
                    }
                })
            }
            body.addView(head, W.lp().apply { topMargin = c.dp(10) })

            val dayForks = ChoiceMap.forks.filter { it.day == day }
            // A day still ahead with nothing found in any game: say how many choices wait, not what they are,
            // so the map doesn't give away scenes before they happen.
            val ahead = w.ending == null && day > w.day
            if (ahead && dayForks.none { f -> ChoiceMap.taken(f, w) != null || f.branches.any { store.found(it.key) } }) {
                val card = W.card(c)
                card.addView(c.ptext(if (dayForks.isEmpty()) "Belum ada pilihan yang diketahui" else "${dayForks.size} pilihan menunggu di hari ini", 14.5f, t.textDim))
                body.addView(card, W.lp().apply { topMargin = c.dp(6) })
                continue
            }
            for (f in dayForks) {
                val taken = ChoiceMap.taken(f, w)
                val anyFound = taken != null || f.branches.any { store.found(it.key) }
                val card = W.card(c)
                card.addView(c.ptext(com.rudi.game.story.Persona.text(f.who), 12f, W.ink(t.accent), bold = true))
                if (!anyFound) {
                    card.addView(c.ptext("Belum ditemukan", 14.5f, t.textDim), W.lp().apply { topMargin = c.dp(2) })
                } else {
                    card.addView(c.ptext(com.rudi.game.story.Persona.text(f.title), 14.5f, t.text), W.lp().apply { topMargin = c.dp(2) })
                    f.branches.forEachIndexed { i, b ->
                        val (mark, color) = when {
                            i == taken -> "●  " + com.rudi.game.story.Persona.text(b.label) to W.ink(t.accent)
                            store.found(b.key) -> "○  " + com.rudi.game.story.Persona.text(b.label) to t.text
                            else -> (if (hints && b.note != null) "○  ???  · ${com.rudi.game.story.Persona.text(b.note)}" else "○  ???") to t.textDim
                        }
                        card.addView(c.ptext(mark, 14f, color, bold = i == taken), W.lp().apply { topMargin = c.dp(4) })
                        val note = b.note?.let { com.rudi.game.story.Persona.text(it) }
                        if (note != null && (i == taken || store.found(b.key))) card.addView(c.ptext("     → $note", 12.5f, t.textDim))
                    }
                }
                body.addView(card, W.lp().apply { topMargin = c.dp(6) })
            }
        }
        return h.nav.page("Peta Pilihan", Apps.SETTINGS.color, W.scroll(c, body))
    }
}
