package com.rudi.game.phone

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.rudi.game.story.Content
import com.rudi.game.story.Place
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import kotlin.math.hypot
import kotlin.math.sin

/** Peta: a drawn map of the town. Pick a place to see if it's open and how long it takes; go there to trigger scenes. */
class MapApp(private val h: PhoneHost, private val focus: String = "") {
    private val c = h.ctx
    private val t get() = Themes.cur.t
    private val e get() = h.engine
    private var selected: Place? = null
    private lateinit var sheet: LinearLayout
    private lateinit var map: TownMap

    fun build(): View {
        val root = FrameLayout(c)
        map = TownMap(c) { p -> selected = p; showSheet() }
        root.addView(map, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        sheet = W.card(c, 22f).apply { elevation = c.dpf(8) }
        root.addView(sheet, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, android.view.Gravity.BOTTOM).apply {
            setMargins(c.dp(12), 0, c.dp(12), c.dp(30))
        })
        selected = Content.places.firstOrNull { it.id == focus } ?: Content.place(e.w.location)
        showSheet()
        return h.nav.page(Apps.MAP.name, Apps.MAP.color, root)
    }

    private fun showSheet() {
        val p = selected ?: return
        map.invalidate()
        sheet.removeAllViews()
        val here = p.id == e.w.location
        val open = e.placeOpen(p)
        val top = W.row(c)
        top.addView(c.ptext(p.name, 19f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        top.addView(W.pill(c, if (here) "Kamu di sini" else if (open) "Buka" else "Tutup", if (here) Apps.MAP.color else if (open) 0xFF30A46C.toInt() else 0xFFE5484D.toInt()))
        sheet.addView(top)
        sheet.addView(c.ptext(p.desc, 14f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
        val info = if (!open) (if (p.closedWhen.any { e.w.has(it) }) p.closedText else "Buka: " + p.open.joinToString(", ") { it.label })
            else if (here) "Sekarang ${e.w.slot.label} ${e.w.clock}" else "Perjalanan ${e.travelCost(p)} menit · sekarang ${e.w.clock}"
        sheet.addView(c.ptext(info, 13f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
        val tired = if (here) null else e.travelBlocked(p.id)
        if (!here && open) sheet.addView(c.ptext("Energi -${e.travelEnergy(p)}" + (tired?.let { "\n$it" } ?: ""), 13f,
            if (tired != null) W.ink(0xFFE5484D.toInt()) else t.textDim, bold = tired != null), W.lp().apply { topMargin = c.dp(2) })
        val events = e.calendarFor(e.w.day).filter { it.place == p.id }
        for (ev in events) sheet.addView(c.ptext("Hari ini ${ev.time}: ${ev.title}", 13.5f, W.ink(Apps.CALENDAR.color), bold = true), W.lp().apply { topMargin = c.dp(4) })
        val hasScene = if (here) e.sceneHere() != null else false
        val go = W.button(c, if (here) (if (hasScene) "Lihat yang terjadi" else "Kamu sudah di sini") else "Pergi ke sini", color = Apps.MAP.color) { go(p) }
        W.disable(go, !open || (here && !hasScene) || tired != null)
        sheet.addView(go, W.lp().apply { topMargin = c.dp(12) })
    }

    private fun go(p: Place) {
        val scene = if (p.id == e.w.location) e.sceneHere() else e.travel(p.id)
        h.changed()
        if (scene != null) {
            h.playScene(scene.title, p.id, scene.lines) { e.finishScene(scene); h.changed(); showSheet() }
        } else {
            h.toast("Kamu tiba di ${p.name}")
            showSheet()
        }
    }

    /** The drawn town: river, roads, park, hill, and a pin per place. */
    @SuppressLint("ViewConstructor")
    private inner class TownMap(context: Context, val onPick: (Place) -> Unit) : View(context) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val path = Path()
        private var pulse = 0f
        private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1400; repeatCount = ValueAnimator.INFINITE
            addUpdateListener { pulse = it.animatedValue as Float; invalidate() }
        }
        override fun onAttachedToWindow() { super.onAttachedToWindow(); anim.start() }
        override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }

        private fun pos(pl: Place): Pair<Float, Float> = width * pl.x to (height * 0.75f) * pl.y + height * 0.03f

        override fun onDraw(cv: Canvas) {
            val w = width.toFloat(); val hgt = height * 0.78f
            val land = if (t.dark) 0xFF1C2333.toInt() else 0xFFEDE8DC.toInt()
            val road = if (t.dark) 0xFF39405A.toInt() else 0xFFFFFFFF.toInt()
            val green = if (t.dark) 0xFF1F3B32.toInt() else 0xFFCDE5C4.toInt()
            val water = if (t.dark) 0xFF183A5A.toInt() else 0xFFB9DDF3.toInt()
            cv.drawColor(land)
            // River.
            p.style = Paint.Style.STROKE; p.strokeWidth = w * 0.07f; p.color = water; p.strokeCap = Paint.Cap.ROUND
            path.reset(); path.moveTo(-20f, hgt * 0.15f); path.cubicTo(w * 0.3f, hgt * 0.3f, w * 0.2f, hgt * 0.6f, w * 0.55f, hgt * 0.9f); path.lineTo(w * 0.7f, height.toFloat()); cv.drawPath(path, p)
            // Park and hill.
            p.style = Paint.Style.FILL; p.color = green
            cv.drawOval(w * 0.18f, hgt * 0.38f, w * 0.44f, hgt * 0.6f, p)
            cv.drawOval(w * 0.62f, hgt * 0.08f, w * 0.92f, hgt * 0.36f, p)
            // Roads between all places.
            p.style = Paint.Style.STROKE; p.strokeWidth = c.dpf(7); p.color = road
            val home = Content.place("rumah")
            for (pl in Content.places) {
                if (pl.id == "rumah") continue
                val (x0, y0) = pos(home); val (x1, y1) = pos(pl)
                path.reset(); path.moveTo(x0, y0); path.quadTo((x0 + x1) / 2, y0, x1, y1); cv.drawPath(path, p)
            }
            p.style = Paint.Style.FILL
            for (pl in Content.places) {
                val (x, y) = pos(pl)
                val here = pl.id == e.w.location; val sel = pl.id == selected?.id
                val open = e.placeOpen(pl)
                if (here) { p.color = (Apps.MAP.color and 0x00FFFFFF) or (((1 - pulse) * 120).toInt() shl 24); cv.drawCircle(x, y, c.dpf(14 + 22 * pulse), p) }
                p.color = if (open) Apps.MAP.color else 0xFF8A8A9A.toInt()
                cv.drawCircle(x, y - c.dpf(18), c.dpf(if (sel) 15f else 12f), p)
                path.reset(); path.moveTo(x - c.dpf(9), y - c.dpf(12)); path.lineTo(x, y); path.lineTo(x + c.dpf(9), y - c.dpf(12)); path.close(); cv.drawPath(path, p)
                p.color = 0xFFFFFFFF.toInt(); cv.drawCircle(x, y - c.dpf(18), c.dpf(5), p)
                p.color = t.text; p.textSize = c.dpf(13 * Themes.cur.textScale); p.textAlign = Paint.Align.CENTER; p.typeface = t.titleFont
                cv.drawText(pl.name, x, y + c.dpf(16) + sin(0f), p)
                // Today's event time, or a star where something is waiting right now.
                val ev = e.calendarFor(e.w.day).firstOrNull { it.place == pl.id && it.minutes >= e.w.minutes - 120 }
                val waiting = open && e.sceneAt(pl.id) != null
                if (ev != null || waiting) {
                    val label = if (waiting) "★ Sekarang" else ev!!.time
                    p.textSize = c.dpf(11 * Themes.cur.textScale); p.typeface = android.graphics.Typeface.DEFAULT_BOLD
                    val tw = p.measureText(label) + c.dpf(12)
                    val bx = x + c.dpf(12); val by = y - c.dpf(40)
                    p.color = if (waiting) 0xFFE8A33D.toInt() else Apps.CALENDAR.color
                    cv.drawRoundRect(bx, by, bx + tw, by + c.dpf(20), c.dpf(10), c.dpf(10), p)
                    p.color = 0xFF1E1230.toInt().takeIf { waiting } ?: 0xFFFFFFFF.toInt()
                    p.textAlign = Paint.Align.LEFT
                    cv.drawText(label, bx + c.dpf(6), by + c.dpf(14), p)
                }
            }
        }

        @SuppressLint("ClickableViewAccessibility")
        override fun onTouchEvent(ev: MotionEvent): Boolean {
            if (ev.action == MotionEvent.ACTION_UP) {
                val hit = Content.places.minByOrNull { val (x, y) = pos(it); hypot(x - ev.x, y - c.dpf(10) - ev.y) }
                if (hit != null) { val (x, y) = pos(hit); if (hypot(x - ev.x, y - ev.y) < c.dpf(48)) { h.sfx(Sfx.TAP); onPick(hit) } }
            }
            return true
        }
    }
}
