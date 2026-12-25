package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.data.SaveStore
import com.rudi.game.story.Content
import com.rudi.game.story.Route
import com.rudi.game.story.Unlocks
import com.rudi.game.story.World
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf

/** The color of a route: its person's, or teal for the job route. Also used by the Kalender. */
fun routeColor(p: Route.Path): Int = when (p.id) {
    "lamaran" -> 0xFF3CB4A0.toInt()
    else -> Content.contact(p.who)?.color ?: Apps.ROUTE.color
}

/**
 * Rute: where the story is heading. The main line with Aira toward the full
 * moon, and the side routes, each a chain of steps (done, next, later, missed,
 * or "???" until the story reveals it). Tapping a step that is still open goes
 * where it happens: the map, a chat, Kerja or Surel.
 */
class RouteApp(private val h: PhoneHost) {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine

    private fun colorOf(p: Route.Path): Int = routeColor(p)

    fun build(): View {
        e.markSeen("route")
        val w = e.w
        val body = W.col(c)
        body.addView(c.ptext("${com.rudi.game.story.Life.dayLabel(w)} · ${w.slot.label} ${w.clock}", 14f, t.textDim))
        body.addView(c.ptext("Ke mana cerita ini mengarah. Langkah yang belum terbuka tertulis ???. Ketuk langkah yang masih bisa dijalani untuk menuju ke sana.", 13f, t.textDim).apply {
            setLineSpacing(0f, 1.2f); setPadding(0, c.dp(4), 0, c.dp(6))
        })

        // Only steps whose day has come; a step for a later day waits in its route below.
        val next = Route.nextSteps(w)
        if (w.ending == null) {
            body.addView(W.header(c, "Sekarang"))
            for ((p, s) in next) body.addView(nowCard(p, s), W.lp().apply { bottomMargin = c.dp(8) })
            if (next.isEmpty()) {
                val later = Route.nextOpenDay(w)
                body.addView(c.ptext("Belum ada langkah cerita untuk hari ini." + (later?.let { " Langkah berikutnya mulai hari $it." } ?: ""),
                    14f, t.textDim).apply { setLineSpacing(0f, 1.2f); setPadding(c.dp(4), 0, 0, c.dp(8)) })
            }
        }

        val store = SaveStore(c)
        body.addView(W.header(c, "Semua rute"))
        // The routes as a tree (like roots, from day 1 down to the endings), or as a list of cards.
        val tabs = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
        val content = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        fun show(asTree: Boolean) {
            treeShown = asTree
            tabs.removeAllViews()
            for ((name, on) in listOf("Pohon cerita" to asTree, "Daftar" to !asTree)) {
                tabs.addView(W.button(c, name, filled = on, color = Apps.ROUTE.color) { if (!on) show(!asTree) }.apply {
                    textSize = 13f * com.rudi.game.phone.Themes.cur.textScale; setPadding(c.dp(14), c.dp(7), c.dp(14), c.dp(7)); contentDescription = name + if (on) ", dipilih" else ""
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(8) })
            }
            content.removeAllViews()
            if (asTree) treeInto(content, store)
            else for (p in Route.paths) content.addView(if (Route.visible(w, p)) pathCard(p, store) else hiddenCard(), W.lp().apply { bottomMargin = c.dp(10) })
        }
        body.addView(tabs, W.lp().apply { bottomMargin = c.dp(10) })
        body.addView(content)
        show(treeShown)
        return h.nav.page(Apps.ROUTE.name, Apps.ROUTE.color, W.scroll(c, body))
    }

    /** The tree, scrolling sideways when it is wider than the screen, with what its colours mean under it. */
    private fun treeInto(into: LinearLayout, store: SaveStore) {
        val w = e.w
        val tree = com.rudi.game.story.RouteTree.build(w)
        val view = RouteTreeView(c, tree, w.day, { store.endingSeen(it) }, w.ending) { _, s -> go(s.step) }
        view.pageWidth = c.resources.displayMetrics.widthPixels - c.dp(32)
        val pan = android.widget.HorizontalScrollView(c).apply { isHorizontalScrollBarEnabled = true; addView(view) }
        pan.viewTreeObserver.addOnScrollChangedListener { view.panX = pan.scrollX }
        into.addView(pan, W.lp())
        into.addView(c.ptext("Batang utama: rute Aira. Cabang tumbuh di hari rute lain dimulai. Kotak bercincin: langkah sekarang, ketuk untuk menuju ke sana. ??? belum terbuka, coret: terlewat. Di bawah: akhir baik (hijau), netral (kuning) dan buruk (merah).",
            12.5f, t.textDim).apply { setLineSpacing(0f, 1.2f); setPadding(c.dp(4), c.dp(10), c.dp(4), 0) })
    }

    companion object {
        /** Tree or list, as last chosen (the tree first). */
        private var treeShown = true
    }

    private fun go(s: Route.Step) {
        val app = s.open.substringBefore(":")
        if (!Unlocks.appOpen(e.w, app)) { h.toast("Aplikasi itu belum ada di HP-mu."); return }
        h.openApp(app, s.open.substringAfter(":", ""))
    }

    /** One card per route under "Sekarang": the step to take now, where and when. */
    private fun nowCard(p: Route.Path, s: Route.Shown): View {
        val col = colorOf(p)
        val card = W.card(c)
        val top = W.row(c)
        top.addView(W.pill(c, p.name, col), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = c.dp(8) })
        top.addView(c.ptext(p.theme, 12.5f, t.textDim), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        // A step for later today: say when it starts instead of offering a place where nothing happens yet.
        val now = Route.hourCome(e.w, s.step)
        if (now) top.addView(c.ptext("Buka ›", 13f, W.ink(col), bold = true))
        card.addView(top)
        card.addView(c.ptext(s.title, 16f, t.text, bold = true), W.lp().apply { topMargin = c.dp(6) })
        card.addView(c.ptext(s.where, 13.5f, W.ink(col)))
        val slot = s.step.slot
        if (!now && slot != null) {
            card.addView(c.ptext("Mulai ${slot.label.lowercase()}, sekitar ${World.clockText(slot.start)}", 13f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
            val wait = slot.start - e.w.minutes
            val how = com.rudi.game.story.Reminders.duration(wait)
            card.addView(W.button(c, "Tunggu sampai ${slot.label.lowercase()} ($how)", filled = false, color = col) {
                val go = { e.advance(wait); e.refresh(); h.changed(); h.nav.back(); h.openApp("route") }
                if (com.rudi.game.story.Reminders.wouldSkip(e, wait) != null) h.unlessSkipping(wait, "menunggu $how sampai ${World.clockText(slot.start)}") { go() }
                else h.overlay.confirm("Tunggu $how sampai pukul ${World.clockText(slot.start)}?", "Tunggu") { go() }
            }.apply { textSize = 13f * com.rudi.game.phone.Themes.cur.textScale; setPadding(c.dp(14), c.dp(7), c.dp(14), c.dp(7)) }, W.lp(ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(8) })
        }
        if (Route.lastChance(e.w, s)) card.addView(lastPill(s.step, col), W.lp().apply { topMargin = c.dp(6) })
        if (Route.hourGone(e.w, s.step)) card.addView(LinearLayout(c).apply { addView(W.pill(c, "Jamnya sudah lewat", WorkApp.CLASH)) }, W.lp().apply { topMargin = c.dp(6) })
        card.contentDescription = "${p.name}: ${s.title}, ${s.where}" + (if (Route.lastChance(e.w, s)) ", hari ini kesempatan terakhir" else "") +
            if (now) ". Ketuk untuk membuka" else ". Mulai pukul ${World.clockText(slot?.start ?: 0)}"
        if (now) W.tappable(card) { go(s.step) }
        return card
    }

    private fun pathCard(p: Route.Path, store: SaveStore): View {
        val w = e.w
        val col = colorOf(p)
        val card = W.card(c)
        val head = W.row(c)
        head.addView(View(c).apply { background = com.rudi.game.ui.roundRect(col, c.dpf(6)) }, LinearLayout.LayoutParams(c.dp(12), c.dp(12)).apply { marginEnd = c.dp(10) })
        head.addView(c.ptext(p.name, 17f, t.text, bold = true))
        head.addView(c.ptext("  ·  " + p.theme, 13.5f, t.textDim), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val (done, all) = Route.progress(w, p)
        head.addView(c.ptext("$done/$all", 13f, W.ink(col), bold = true))
        card.addView(head)
        // The endings this route leans toward: names only for endings already found.
        val leans = p.leans.joinToString("  ·  ") { Route.endingLabel(it, store.endingSeen(it)) }
        card.addView(c.ptext("Mengarah ke: $leans", 12.5f, t.textDim).apply { setLineSpacing(0f, 1.2f) }, W.lp().apply { topMargin = c.dp(4); bottomMargin = c.dp(4) })
        // Following Aira is closed while you are with someone else: say so where the route promises it.
        if ("susul" in p.leans && !com.rudi.game.story.Romance.festivalFollowOk(w))
            card.addView(c.ptext("Menyusul hanya bila kamu tidak berpacaran dengan orang lain.", 12.5f, W.ink(WorkApp.CLASH)), W.lp().apply { bottomMargin = c.dp(4) })
        // For endings found before (on Aira's route), what each needs and whether it holds now.
        if (p.id == "aira") for (id in p.leans.filter { store.endingSeen(it) }) {
            val needs = Route.endingNeeds(w, id)
            if (needs.isEmpty()) continue
            card.addView(c.ptext("Syarat ${Route.endingLabel(id, true)}:", 12.5f, t.text, bold = true), W.lp().apply { topMargin = c.dp(4) })
            for ((what, ok) in needs) card.addView(c.ptext((if (ok) "✓ " else "○ ") + what, 12.5f, if (ok) W.ink(0xFF3CAA78.toInt()) else t.textDim).apply { setPadding(c.dp(8), 0, 0, 0) })
        }
        card.addView(View(c), W.lp(h = c.dp(6)))

        val steps = Route.shown(w, p)
        for ((i, s) in steps.withIndex()) card.addView(stepRow(s, col, i == 0, i == steps.lastIndex))
        return card
    }

    private fun stepRow(s: Route.Shown, col: Int, first: Boolean, last: Boolean): View {
        val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(ChainNode(c, s.state, col, first, last), LinearLayout.LayoutParams(c.dp(28), ViewGroup.LayoutParams.MATCH_PARENT))
        val texts = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(c.dp(8), c.dp(2), 0, c.dp(12)) }
        val dim = s.state == Route.State.MISSED || s.state == Route.State.HIDDEN
        texts.addView(c.ptext(s.title, 15f, if (dim) t.textDim else t.text, bold = s.state == Route.State.NEXT))
        val (label, ink) = when (s.state) {
            Route.State.DONE -> "Selesai" to W.ink(0xFF3CAA78.toInt())
            Route.State.NEXT -> "Berikutnya · " + s.where to W.ink(col)
            Route.State.LATER -> "Nanti · " + s.where to t.textDim
            Route.State.MISSED -> "Terlewat" to t.textDim
            Route.State.HIDDEN -> "Belum terbuka" to t.textDim
        }
        texts.addView(c.ptext(label, 12.5f, ink, bold = s.state == Route.State.NEXT))
        if (Route.lastChance(e.w, s)) texts.addView(lastPill(s.step, col), W.lp().apply { topMargin = c.dp(4) })
        row.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        // Only a step whose day has come opens; a later one is shown, not offered.
        if ((s.state == Route.State.NEXT || s.state == Route.State.LATER) && Route.ready(e.w, s.step)) {
            row.addView(c.ptext("›", 20f, W.ink(col), bold = true, gravity = Gravity.CENTER), LinearLayout.LayoutParams(c.dp(24), ViewGroup.LayoutParams.WRAP_CONTENT))
            W.tappable(row) { go(s.step) }
        }
        return row
    }

    /** "Hari terakhir" in red for a step of several days that ends today; "Hanya hari ini" in the route's colour for a one-day step. */
    private fun lastPill(s: Route.Step, col: Int): View = LinearLayout(c).apply {
        addView(if (Route.oneDay(s)) W.pill(c, "Hanya hari ini", col) else W.pill(c, "Hari terakhir", 0xFFE5484D.toInt()))
    }

    /** A route whose person you haven't met yet. */
    private fun hiddenCard(): View = W.card(c).apply {
        alpha = 0.75f
        addView(c.ptext("???", 17f, t.textDim, bold = true))
        addView(c.ptext("Rute ini terbuka setelah kamu mengenal seseorang yang baru.", 13f, t.textDim))
    }

    /** The dot on a route's line: filled when done, ringed when next, "?" when hidden. */
    private class ChainNode(context: Context, val state: Route.State, val color: Int, val first: Boolean, val last: Boolean) : View(context) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        private val q = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; isFakeBoldText = true }
        private val path = Path()

        override fun onDraw(cv: Canvas) {
            val t = Themes.cur.t
            val cx = width / 2f
            val cy = context.dpf(12)
            val r = context.dpf(7)
            val lw = context.dpf(2.5f)
            val dim = (t.textDim and 0x00FFFFFF) or 0x55000000
            p.style = Paint.Style.FILL
            p.color = if (state == Route.State.DONE) color else dim
            if (!first) cv.drawRect(cx - lw / 2, 0f, cx + lw / 2, cy, p)
            p.color = dim
            if (!last) cv.drawRect(cx - lw / 2, cy, cx + lw / 2, height.toFloat(), p)
            s.strokeWidth = context.dpf(2f)
            when (state) {
                Route.State.DONE -> {
                    p.color = color; cv.drawCircle(cx, cy, r, p)
                    s.color = 0xFFFFFFFF.toInt()
                    path.reset(); path.moveTo(cx - r * 0.45f, cy); path.lineTo(cx - r * 0.1f, cy + r * 0.35f); path.lineTo(cx + r * 0.5f, cy - r * 0.35f)
                    cv.drawPath(path, s)
                }
                Route.State.NEXT -> {
                    p.color = (color and 0x00FFFFFF) or 0x44000000; cv.drawCircle(cx, cy, r * 1.6f, p)
                    p.color = color; cv.drawCircle(cx, cy, r, p)
                    p.color = 0xFFFFFFFF.toInt(); cv.drawCircle(cx, cy, r * 0.38f, p)
                }
                Route.State.LATER -> {
                    p.color = t.surface; cv.drawCircle(cx, cy, r, p)
                    s.color = color; cv.drawCircle(cx, cy, r, s)
                }
                Route.State.MISSED -> {
                    p.color = t.surface; cv.drawCircle(cx, cy, r, p)
                    s.color = dim; cv.drawCircle(cx, cy, r, s)
                    cv.drawLine(cx - r * 0.4f, cy - r * 0.4f, cx + r * 0.4f, cy + r * 0.4f, s)
                    cv.drawLine(cx + r * 0.4f, cy - r * 0.4f, cx - r * 0.4f, cy + r * 0.4f, s)
                }
                Route.State.HIDDEN -> {
                    p.color = t.surface; cv.drawCircle(cx, cy, r, p)
                    s.color = dim; cv.drawCircle(cx, cy, r, s)
                    q.color = t.textDim; q.textSize = r * 1.3f
                    cv.drawText("?", cx, cy - (q.descent() + q.ascent()) / 2, q)
                }
            }
        }
    }
}
