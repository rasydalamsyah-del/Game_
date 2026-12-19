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
 * The in-game status bar: game time and day on the left, network, signal and
 * battery on the right. [onLight] switches to dark ink for light screens.
 */
class StatusBar(context: Context, private val info: () -> Pair<String, Int>) : View(context) {
    var onLight = false
        set(v) { field = v; invalidate() }
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val t = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fonts.medium }
    private val r = RectF()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), context.dp(34))
    }

    override fun onDraw(canvas: Canvas) {
        val col = if (onLight) 0xE62A2433.toInt() else 0xF0FFFFFF.toInt()
        p.color = col; s.color = col; t.color = col
        val cy = height / 2f + context.dpf(2)
        val pad = context.dpf(20)
        val (time, notes) = info()
        t.textSize = context.spf(14)
        canvas.drawText(time, pad, cy - (t.descent() + t.ascent()) / 2, t)
        var lx = pad + t.measureText(time) + context.dpf(10)
        if (notes > 0) {
            p.color = 0xFFFF4D5E.toInt(); canvas.drawCircle(lx, cy, context.dpf(4), p); p.color = col
            lx += context.dpf(10)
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
