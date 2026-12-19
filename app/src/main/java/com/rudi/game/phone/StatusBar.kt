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
import java.util.Calendar

/** The in-game phone's status bar: clock on the left, network, signal and battery on the right. */
class StatusBar(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF0FFFFFF.toInt() }
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF0FFFFFF.toInt(); style = Paint.Style.STROKE }
    private val t = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF0FFFFFF.toInt(); typeface = Fonts.medium }
    private val r = RectF()
    private val tick = object : Runnable {
        override fun run() { invalidate(); postDelayed(this, 15_000) }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), context.dp(34))
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); post(tick) }
    override fun onDetachedFromWindow() { removeCallbacks(tick); super.onDetachedFromWindow() }

    override fun onDraw(canvas: Canvas) {
        val cy = height / 2f + context.dpf(2)
        val pad = context.dpf(20)
        val now = Calendar.getInstance()
        t.textSize = context.spf(14)
        val time = String.format("%02d.%02d", now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE))
        canvas.drawText(time, pad, cy - (t.descent() + t.ascent()) / 2, t)

        // Battery.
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

        // Signal bars.
        val barW = context.dpf(3); val gap = context.dpf(1.6f)
        for (i in 3 downTo 0) {
            val h = context.dpf(3.5f + i * 2.5f)
            r.set(x - barW, cy + context.dpf(6) - h, x, cy + context.dpf(6)); canvas.drawRect(r, p)
            x -= barW + gap
        }
        t.textSize = context.spf(11)
        x -= context.dpf(4)
        val w = t.measureText("4G")
        canvas.drawText("4G", x - w, cy - (t.descent() + t.ascent()) / 2, t)
    }
}
