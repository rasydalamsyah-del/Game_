package com.rudi.game.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.SystemClock
import android.view.View
import kotlin.math.sin

/** Two gold lines with a softly pulsing diamond between them, under the title. */
class Ornament(context: Context) : View(context) {
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = context.dpf(1.5f); color = Palette.GOLD_SOFT }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Palette.GOLD }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    var animating = true

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(context.dp(230), context.dp(24))
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f; val cy = height / 2f
        val gap = context.dpf(18)
        canvas.drawLine(0f, cy, cx - gap, cy, line)
        canvas.drawLine(cx + gap, cy, width.toFloat(), cy, line)
        val t = SystemClock.uptimeMillis() / 1000f
        val p = 0.5f + 0.5f * sin(t * 2f)
        val s = context.dpf(6f + 1.5f * p)
        glow.color = ((60 + 60 * p).toInt() shl 24) or 0xFFD696
        canvas.drawCircle(cx, cy, s * 1.8f, glow)
        path.reset()
        path.moveTo(cx, cy - s); path.lineTo(cx + s, cy); path.lineTo(cx, cy + s); path.lineTo(cx - s, cy); path.close()
        canvas.drawPath(path, fill)
        if (animating) postInvalidateOnAnimation()
    }
}
