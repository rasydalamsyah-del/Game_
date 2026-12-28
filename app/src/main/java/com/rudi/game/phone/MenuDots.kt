package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.rudi.game.ui.dpf

/**
 * The home screen's condition button: five small bars whose heights follow the five needs (Kesehatan,
 * Makan, Minum, Energi, Kewarasan), so it reads as "how am I doing" and not as a menu. It folds into a
 * chevron while the bars are open. When a need runs low, a red dot with a white ring and a "!" shows,
 * so the warning is a shape and not only a colour.
 */
class MenuDots(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE5484D.toInt() }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val mark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); textAlign = Paint.Align.CENTER; isFakeBoldText = true }

    var open = false
        set(v) { field = v; invalidate() }
    var alert = false
        set(v) { if (field != v) { field = v; invalidate() } }
    /** The five needs, 0..100, in the order of the bars. */
    var levels: List<Int> = listOf(70, 70, 70, 70, 70)
        set(v) { if (field != v) { field = v; invalidate() } }

    override fun onDraw(c: Canvas) {
        val cx = width / 2f; val cy = height / 2f
        val half = context.dpf(9); val gap = context.dpf(6)
        p.color = 0xFF6E5A82.toInt()
        if (open) {
            // A chevron pointing up: tap again to fold the bars away.
            p.strokeWidth = context.dpf(2.4f)
            c.drawLine(cx - half, cy + gap / 2, cx, cy - gap / 2, p)
            c.drawLine(cx, cy - gap / 2, cx + half, cy + gap / 2, p)
        } else {
            // Five mini bars standing on one line, each as tall as its need.
            p.strokeWidth = context.dpf(2.6f)
            val step = context.dpf(4.6f); val base = cy + context.dpf(7); val full = context.dpf(14)
            levels.forEachIndexed { k, v ->
                val x = cx + (k - 2) * step
                c.drawLine(x, base, x, base - context.dpf(2) - full * v.coerceIn(0, 100) / 100f, p)
            }
        }
        if (alert) {
            val x = width - context.dpf(12); val y = context.dpf(12)
            c.drawCircle(x, y, context.dpf(6.5f), ring)
            c.drawCircle(x, y, context.dpf(5.2f), dot)
            mark.textSize = context.dpf(8.5f)
            c.drawText("!", x, y + context.dpf(3.1f), mark)
        }
    }
}
