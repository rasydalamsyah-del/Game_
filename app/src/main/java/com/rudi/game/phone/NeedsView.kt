package com.rudi.game.phone

import com.rudi.game.story.reorderFor
import com.rudi.game.story.onTheWayFor

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.rudi.game.story.Needs
import com.rudi.game.story.World
import com.rudi.game.ui.Contrast
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.spf

/**
 * The need bars drawn small: a little icon, a short name and a bar for each of the
 * five, or one wide bar when [only] names a single need. [fg] is the text colour and
 * [bg] the colour behind the view; bar colours are adjusted to stay visible on it.
 * Low bars turn red.
 */
@SuppressLint("ViewConstructor")
class NeedsView(
    context: Context,
    private val world: () -> World,
    private val fg: Int,
    private val bg: Int,
    private val only: String? = null,
) : View(context) {

    private val scale = Themes.cur.textScale
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = context.spf(11 * scale); typeface = Themes.cur.t.titleFont }
    private val path = Path()
    private val r = RectF()
    private val red = Contrast.ensure(0xFFE5484D.toInt(), bg, 3.0)
    private val redText = Contrast.ensure(0xFFE5484D.toInt(), bg, 4.5)
    private val track = (fg and 0x00FFFFFF) or 0x33000000

    init { refresh() }

    /** Re-read the bars (call when the world changed). */
    fun refresh() {
        val w = world()
        val names = if (only != null) listOf(only) else Needs.ALL
        contentDescription = "Kondisi: " + names.joinToString(", ") { "${Needs.LABEL[it]} ${Needs.get(w, it)}" } +
            if (only == null) ". Ketuk untuk rincian" else ""
        invalidate()
    }

    private fun barColor(name: String): Int = Contrast.ensure(BASE[name] ?: fg, bg, 3.0)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = if (only != null) context.dp(12) else paddingTop + paddingBottom + context.dp(14 * scale + 13)
        setMeasuredDimension(w, h)
    }

    override fun onDraw(cv: Canvas) {
        val w = world()
        if (only != null) { bar(cv, 0f, 0f, width.toFloat(), height.toFloat(), only, Needs.get(w, only)); return }
        val left = paddingLeft.toFloat(); val inner = width - paddingLeft - paddingRight.toFloat()
        val gap = context.dpf(8)
        val cw = (inner - gap * (Needs.ALL.size - 1)) / Needs.ALL.size
        val top = paddingTop.toFloat()
        val icon = context.dpf(12 * scale)
        val textY = top + context.dpf(11 * scale)
        for ((i, n) in Needs.ALL.withIndex()) {
            val v = Needs.get(w, n)
            val low = v < Needs.LOW
            val x = left + i * (cw + gap)
            val color = if (low) red else barColor(n)
            drawIcon(cv, n, x, top, icon, color)
            txt.color = if (low) redText else fg
            val label = Needs.SHORT[n] ?: n
            val withValue = "$label $v"
            val room = cw - icon - context.dpf(4)
            // The number matters most; the icon already says which bar it is.
            val shown = if (txt.measureText(withValue) <= room) withValue else "$v"
            cv.drawText(fit(shown, room), x + icon + context.dpf(4), textY, txt)
            val by = top + context.dpf(14 * scale + 5)
            bar(cv, x, by, x + cw, by + context.dpf(6), n, v)
        }
    }

    private fun fit(s: String, room: Float): String {
        if (txt.measureText(s) <= room) return s
        var k = s.length
        while (k > 1 && txt.measureText(s.substring(0, k)) > room) k--
        return s.substring(0, k)
    }

    private fun bar(cv: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, name: String, v: Int) {
        val rad = (y1 - y0) / 2
        p.style = Paint.Style.FILL
        p.color = track
        r.set(x0, y0, x1, y1); cv.drawRoundRect(r, rad, rad, p)
        if (v <= 0) return
        p.color = if (v < Needs.LOW) red else barColor(name)
        r.set(x0, y0, x0 + maxOf((x1 - x0) * v / 100f, rad * 2), y1); cv.drawRoundRect(r, rad, rad, p)
    }

    /** A tiny drawn symbol in a [s]-sized square at ([x], [y]). */
    private fun drawIcon(cv: Canvas, name: String, x: Float, y: Float, s: Float, color: Int) {
        p.color = color
        p.style = Paint.Style.FILL
        path.reset()
        when (name) {
            Needs.SEHAT -> {        // a plus, as on a first-aid box
                val k = s * 0.32f
                r.set(x + (s - k) / 2, y, x + (s + k) / 2, y + s); cv.drawRoundRect(r, k / 3, k / 3, p)
                r.set(x, y + (s - k) / 2, x + s, y + (s + k) / 2); cv.drawRoundRect(r, k / 3, k / 3, p)
            }
            Needs.MAKAN -> {        // a bowl with a rim
                r.set(x, y + s * 0.1f, x + s, y + s * 0.95f)
                cv.drawArc(r, 0f, 180f, true, p)
                r.set(x - s * 0.04f, y + s * 0.42f, x + s * 1.04f, y + s * 0.56f); cv.drawRoundRect(r, s * 0.07f, s * 0.07f, p)
            }
            Needs.MINUM -> {        // a drop
                path.moveTo(x + s / 2, y)
                path.cubicTo(x + s * 0.95f, y + s * 0.5f, x + s * 0.9f, y + s, x + s / 2, y + s)
                path.cubicTo(x + s * 0.1f, y + s, x + s * 0.05f, y + s * 0.5f, x + s / 2, y)
                path.close(); cv.drawPath(path, p)
            }
            Needs.ENERGI -> {       // a lightning bolt
                path.moveTo(x + s * 0.62f, y)
                path.lineTo(x + s * 0.15f, y + s * 0.58f)
                path.lineTo(x + s * 0.48f, y + s * 0.58f)
                path.lineTo(x + s * 0.36f, y + s)
                path.lineTo(x + s * 0.85f, y + s * 0.4f)
                path.lineTo(x + s * 0.52f, y + s * 0.4f)
                path.close(); cv.drawPath(path, p)
            }
            else -> {               // a calm face
                p.style = Paint.Style.STROKE; p.strokeWidth = s * 0.12f
                cv.drawCircle(x + s / 2, y + s / 2, s * 0.44f, p)
                r.set(x + s * 0.28f, y + s * 0.3f, x + s * 0.72f, y + s * 0.72f)
                cv.drawArc(r, 20f, 140f, false, p)
                p.style = Paint.Style.FILL
                cv.drawCircle(x + s * 0.36f, y + s * 0.4f, s * 0.07f, p)
                cv.drawCircle(x + s * 0.64f, y + s * 0.4f, s * 0.07f, p)
            }
        }
    }

    companion object {
        val BASE = mapOf(
            Needs.SEHAT to 0xFF30A46C.toInt(),
            Needs.MAKAN to 0xFFE8873D.toInt(),
            Needs.MINUM to 0xFF3E8EDE.toInt(),
            Needs.ENERGI to 0xFFD9A400.toInt(),
            Needs.WARAS to 0xFF9B6CF0.toInt(),
        )
    }
}

/** The card that explains the bars: each value, what lowers it, how to raise it, and warnings. */
object NeedsCard {
    /** Below this, the card offers to order food or drink again. */
    private const val REORDER_BELOW = 50

    fun open(h: PhoneHost) {
        val c = h.ctx
        val t = Themes.cur.t
        val panel = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = roundRect(t.surface, c.dpf(22)); setPadding(c.dp(16), c.dp(18), c.dp(16), c.dp(16))
        }
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        fun fill() {
            body.removeAllViews()
            val e = h.engine
            body.addView(c.ptext("Kondisi tubuh", 18f, t.text, bold = true))
            body.addView(c.ptext("${com.rudi.game.story.Tanggal.full(e.w.day)} · ${e.w.clock}. Bar turun seiring waktu dan aktivitas.", 13f, t.textDim), W.lp().apply { bottomMargin = c.dp(6) })
            // Ramadan: where today's fast stands, as a small pill.
            com.rudi.game.story.Puasa.status(e.w)?.let { body.addView(LinearLayout(c).apply { addView(W.pill(c, it, Apps.CALENDAR.color)) }, W.lp().apply { bottomMargin = c.dp(6) }) }
            val warn = Needs.warnings(e.w)
            val red = W.ink(0xFFE5484D.toInt())
            for (s in warn) body.addView(c.ptext("! $s", 13.5f, red, bold = true), W.lp().apply { topMargin = c.dp(4) })
            for (n in Needs.ALL) {
                val v = Needs.get(e.w, n)
                val top = W.row(c)
                top.addView(c.ptext(Needs.LABEL[n] ?: n, 15f, t.text, bold = true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                top.addView(c.ptext("$v/100", 14f, if (v < Needs.LOW) red else t.text, bold = true))
                body.addView(top, W.lp().apply { topMargin = c.dp(12) })
                body.addView(NeedsView(c, { e.w }, t.text, t.surface, only = n), W.lp().apply { topMargin = c.dp(4) })
                body.addView(c.ptext(Needs.LOWERS[n] ?: "", 12.5f, t.textDim), W.lp().apply { topMargin = c.dp(4) })
                body.addView(c.ptext(Needs.RAISES[n] ?: "", 12.5f, t.text), W.lp().apply { topMargin = c.dp(2) })
                // Running low on food or drink: order the last thing that helped again, in two taps.
                if ((n == Needs.MAKAN || n == Needs.MINUM) && v < REORDER_BELOW && e.w.ending == null) {
                    // Something for it is already on its way: say when, and offer no second order.
                    e.onTheWayFor(n)?.let { o ->
                        val name = (com.rudi.game.story.Catalog.item(o.item)?.name ?: o.item) + if (o.qty > 1) " ×${o.qty}" else ""
                        body.addView(c.ptext("$name sedang diantar, tiba ${ShopUi.arrival(o.day, o.minutes, e.w.day)}.", 13f, W.ink(Apps.BELANJA.color), bold = true), W.lp().apply { topMargin = c.dp(6) })
                    }
                    e.reorderFor(n)?.let { (s, i) ->
                        body.addView(W.button(c, "Pesan lagi: ${i.name} · ${s.name}", filled = false, color = Apps.BELANJA.color) {
                            h.overlay.pop()
                            ShopApp(h).orderSheet(s.id, i.id)
                        }, W.lp().apply { topMargin = c.dp(6) })
                    }
                }
            }
            if (e.w.location == "rumah" && e.w.ending == null && com.rudi.game.story.Kos.lockedOut(e.w)) {
                body.addView(W.header(c, "Di rumah"))
                body.addView(c.ptext("Pintu kos terkunci sampai pagi. Malam ini kamu tidur di teras.", 13f, t.textDim))
            } else if (e.w.location == "rumah" && e.w.ending == null) {
                body.addView(W.header(c, "Di rumah"))
                for (a in Needs.HOME_ACTIONS) {
                    val b = W.button(c, a.label + "  ·  " + a.desc + if (com.rudi.game.story.Puasa.breaks(h.engine.w, a.effects)) com.rudi.game.story.Puasa.NOTE else "", filled = false) {
                        if (!Needs.canDo(h.engine.w, a)) return@button
                        h.engine.apply(a.effects)
                        h.sfx(Sfx.POP)
                        h.changed()
                        fill()
                    }
                    W.disable(b, !Needs.canDo(e.w, a))
                    body.addView(b, W.lp().apply { topMargin = c.dp(6) })
                }
            }
        }
        fill()
        panel.addView(W.scroll(c, body).apply { setPadding(0, 0, 0, 0) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, minOf(c.resources.displayMetrics.heightPixels * 62 / 100, c.dp(560))))
        panel.addView(W.button(c, "Tutup", filled = true) { h.overlay.pop() }, W.lp().apply { topMargin = c.dp(12) })
        h.overlay.push(panel, fullHeight = false)
    }
}
