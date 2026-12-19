package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.dpf
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/** A soft scalloped analog clock showing the phone's real time, with a smooth second dot. */
class ClockWidget(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hand = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val t = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fonts.medium; color = 0xFF5A3C78.toInt(); textAlign = Paint.Align.CENTER }
    private val shape = Path()
    private val day = SimpleDateFormat("EEE d", Locale("id", "ID"))
    var animating = true

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, w)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val cx = w / 2f; val cy = h / 2f; val r = minOf(w, h) / 2f * 0.9f
        shape.reset()
        for (k in 0..360) {
            val a = Math.toRadians(k.toDouble())
            val rr = r * (1f + 0.05f * cos(12 * a).toFloat())
            val x = cx + rr * cos(a).toFloat(); val y = cy + rr * sin(a).toFloat()
            if (k == 0) shape.moveTo(x, y) else shape.lineTo(x, y)
        }
        shape.close()
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f; val cy = height / 2f; val r = minOf(width, height) / 2f * 0.9f
        p.color = 0x40000000
        canvas.save(); canvas.translate(0f, context.dpf(3)); canvas.drawPath(shape, p); canvas.restore()
        p.color = 0xF5FFF0E6.toInt()
        canvas.drawPath(shape, p)

        val now = Calendar.getInstance()
        t.textSize = r * 0.17f
        canvas.drawText(day.format(now.time).replaceFirstChar { it.uppercase() }, cx + r * 0.22f, cy - r * 0.5f, t)

        val sec = now.get(Calendar.SECOND) + now.get(Calendar.MILLISECOND) / 1000f
        val min = now.get(Calendar.MINUTE) + sec / 60f
        val hr = (now.get(Calendar.HOUR) + min / 60f)
        fun drawHand(fraction: Float, length: Float, width: Float, color: Int) {
            val a = Math.toRadians((fraction * 360f - 90f).toDouble())
            hand.strokeWidth = width; hand.color = color
            canvas.drawLine(cx, cy, cx + length * cos(a).toFloat(), cy + length * sin(a).toFloat(), hand)
        }
        drawHand(hr / 12f, r * 0.45f, r * 0.13f, 0xFF6E50AA.toInt())
        drawHand(min / 60f, r * 0.68f, r * 0.09f, 0xFFB05480.toInt())
        val a = Math.toRadians((sec / 60f * 360f - 90f).toDouble())
        p.color = 0xFFF08C64.toInt()
        canvas.drawCircle(cx + r * 0.78f * cos(a).toFloat(), cy + r * 0.78f * sin(a).toFloat(), r * 0.06f, p)
        if (animating) postInvalidateOnAnimation()
    }
}
