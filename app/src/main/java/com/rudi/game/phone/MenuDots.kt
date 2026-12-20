package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.rudi.game.ui.dpf

/**
 * The home screen's menu button: three lines that fold into a chevron while the
 * need bars are open, with a small red dot when one of the bars is running low.
 */
class MenuDots(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE5484D.toInt() }

    var open = false
        set(v) { field = v; invalidate() }
    var alert = false
        set(v) { if (field != v) { field = v; invalidate() } }

    override fun onDraw(c: Canvas) {
        val cx = width / 2f; val cy = height / 2f
        val half = context.dpf(9); val gap = context.dpf(6)
        p.strokeWidth = context.dpf(2.4f); p.color = 0xFF6E5A82.toInt()
        if (open) {
            // A chevron pointing up: tap again to fold the bars away.
            c.drawLine(cx - half, cy + gap / 2, cx, cy - gap / 2, p)
            c.drawLine(cx, cy - gap / 2, cx + half, cy + gap / 2, p)
        } else {
            for (k in -1..1) c.drawLine(cx - half, cy + k * gap, cx + half, cy + k * gap, p)
        }
        if (alert) c.drawCircle(width - context.dpf(13), context.dpf(13), context.dpf(4.5f), dot)
    }
}
