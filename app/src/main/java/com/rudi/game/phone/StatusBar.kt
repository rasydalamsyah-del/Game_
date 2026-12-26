package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.spf

/**
 * The in-game status bar: game time and day, a moon that fills up toward the
 * full moon of the last day, and the number of new notifications on the left; network,
 * signal and battery on the right. [onLight] switches to dark ink for light screens.
 */
class StatusBar(context: Context, private val info: () -> Triple<String, Int, Int>) : View(context) {
    companion object { const val SEP = "  ·  " }
    var onLight = false
        set(v) { field = v; invalidate() }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val t = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fonts.medium }
    private val r = RectF()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), context.dp(34))
    }

    /** The moon as TalkBack says it: "Bulan separuh, purnama 4 hari lagi". */
    private fun moonWords(day: Int): String {
        val frac = com.rudi.game.story.Life.moon(day)
        val phase = when { frac >= 0.99f -> "Bulan purnama"; frac >= 0.75f -> "Bulan hampir purnama"; frac >= 0.4f -> "Bulan separuh"; else -> "Bulan sabit" }
        val left = com.rudi.game.story.Life.daysToFull(day) ?: return phase
        return if (left == 0) "Purnama malam ini" else "$phase, purnama $left hari lagi"
    }

    override fun onDraw(canvas: Canvas) {
        val col = if (onLight) 0xE62A2433.toInt() else 0xF0FFFFFF.toInt()
        p.color = col; s.color = col; t.color = col
        val cy = height / 2f + context.dpf(2)
        val pad = context.dpf(20)
        val (full, notes, day) = info()
        // Read out by TalkBack: the clock, the day, the moon, and what a tap opens.
        val say = "$full. ${moonWords(day)}. " + (if (notes > 0) "$notes notifikasi baru. " else "") + "Ketuk untuk membuka notifikasi"
        if (contentDescription != say) contentDescription = say
        // What the left side may use: the network, signal and battery take the right.
        t.textSize = context.spf(11)
        val right = pad + context.dpf(20 + 8 + 4 * 4.6f + 4 + 8) + t.measureText("4G")
        val moonAndBadge = context.dpf(12 + 12 + 10) + if (notes > 0) context.dpf(26) else 0f
        t.textSize = context.spf(14)
        // Too narrow (a small phone, large system text): drop the stage, then the date; the clock stays.
        val parts = full.split(SEP)
        var time = full
        for (n in parts.size downTo 1) {
            time = parts.take(n).joinToString(SEP)
            if (pad + t.measureText(time) + moonAndBadge <= width - right) break
        }
        canvas.drawText(time, pad, cy - (t.descent() + t.ascent()) / 2, t)
        var lx = pad + t.measureText(time) + context.dpf(12)
        // Moon phase: a thin crescent on day 1, full on the night of the festival.
        val mr = context.dpf(6)
        val mx = lx + mr
        // A faint outline of the whole moon, the lit part solid.
        s.strokeWidth = context.dpf(1f)
        s.alpha = 90
        canvas.drawCircle(mx, cy, mr, s)
        s.alpha = 255
        // A visible crescent on day 1, growing evenly to full on the festival, then waning and waxing (Life.moon).
        val frac = com.rudi.game.story.Life.moon(day)
        r.set(mx - mr, cy - mr, mx + mr, cy + mr)
        if (frac >= 0.99f) canvas.drawCircle(mx, cy, mr, p)
        else {
            // A waning moon is the waxing shape seen in a mirror.
            canvas.save()
            if (com.rudi.game.story.Life.moonWaning(day)) canvas.scale(-1f, 1f, mx, cy)
            val half = android.graphics.Path().apply { addArc(r, -90f, 180f); close() }
            val k = 1f - 2f * frac                                   // >0: shadow eats into the right half, <0: light grows past it
            val ew = mr * kotlin.math.abs(k)
            val oval = android.graphics.Path().apply { addOval(RectF(mx - ew, cy - mr, mx + ew, cy + mr), android.graphics.Path.Direction.CW) }
            half.op(oval, if (k > 0) android.graphics.Path.Op.DIFFERENCE else android.graphics.Path.Op.UNION)
            canvas.drawPath(half, p)
            canvas.restore()
        }
        lx = mx + mr + context.dpf(10)
        if (notes > 0) {
            // A small count badge rather than a bare dot, so it reads as "new notifications".
            val label = if (notes > 9) "9+" else notes.toString()
            t.textSize = context.spf(11)
            val bw = maxOf(context.dpf(18), t.measureText(label) + context.dpf(10))
            r.set(lx, cy - context.dpf(8), lx + bw, cy + context.dpf(8))
            p.color = 0xFFFF4D5E.toInt(); canvas.drawRoundRect(r, context.dpf(8), context.dpf(8), p)
            p.color = 0xFFFFFFFF.toInt(); canvas.drawText(label, r.centerX() - t.measureText(label) / 2, cy - (t.descent() + t.ascent()) / 2, p.also { it.textSize = t.textSize; it.typeface = t.typeface })
            p.color = col; t.textSize = context.spf(14)
            lx += bw + context.dpf(8)
        }

        var x = width - pad
        val bh = context.dpf(11); val bw = context.dpf(20)
        s.strokeWidth = context.dpf(1.4f)
        r.set(x - bw, cy - bh / 2, x - context.dpf(2), cy + bh / 2)
        canvas.drawRoundRect(r, context.dpf(2.5f), context.dpf(2.5f), s)
        r.set(x - context.dpf(2), cy - bh / 4, x, cy + bh / 4); canvas.drawRect(r, p)
        val inset = context.dpf(2.2f)
        r.set(x - bw + inset, cy - bh / 2 + inset, x - context.dpf(2) - inset - context.dpf(4), cy + bh / 2 - inset)
        canvas.drawRect(r, p)
        x -= bw + context.dpf(8)
        val barW = context.dpf(3); val gap = context.dpf(1.6f)
        for (i in 3 downTo 0) {
            val h = context.dpf(3.5f + i * 2.5f)
            r.set(x - barW, cy + context.dpf(6) - h, x, cy + context.dpf(6)); canvas.drawRect(r, p)
            x -= barW + gap
        }
        t.textSize = context.spf(11)
        x -= context.dpf(4)
        canvas.drawText("4G", x - t.measureText("4G"), cy - (t.descent() + t.ascent()) / 2, t)
    }
}
