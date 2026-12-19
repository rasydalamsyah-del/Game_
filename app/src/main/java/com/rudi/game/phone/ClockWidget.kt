package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import android.view.View
import com.rudi.game.ui.dpf
import kotlin.math.cos
import kotlin.math.sin

/**
 * The home-screen clock in the theme's style, showing the in-game time.
 * [time] returns minutes since midnight and a short day label.
 */
class ClockWidget(context: Context, private val time: () -> Pair<Int, String>) : View(context) {
    private val th = Themes.cur
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val hand = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; style = Paint.Style.STROKE }
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val shape = Path()
    private val r = RectF()
    var animating = true

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, w)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val cx = w / 2f; val cy = h / 2f; val rad = minOf(w, h) / 2f * 0.9f
        shape.reset()
        for (k in 0..360) {
            val a = Math.toRadians(k.toDouble())
            val rr = rad * (1f + 0.05f * cos(12 * a).toFloat())
            val x = cx + rr * cos(a).toFloat(); val y = cy + rr * sin(a).toFloat()
            if (k == 0) shape.moveTo(x, y) else shape.lineTo(x, y)
        }
        shape.close()
    }

    override fun onDraw(canvas: Canvas) {
        val (minutes, day) = time()
        val cx = width / 2f; val cy = height / 2f; val rad = minOf(width, height) / 2f * 0.9f
        val sec = (SystemClock.uptimeMillis() % 60_000) / 1000f
        val t = th.t
        txt.typeface = t.titleFont
        when (t.clock) {
            ClockStyle.SCALLOP -> {
                p.color = 0x40000000; canvas.save(); canvas.translate(0f, context.dpf(3)); canvas.drawPath(shape, p); canvas.restore()
                p.color = t.widget; canvas.drawPath(shape, p)
                txt.color = t.widgetText; txt.textSize = rad * 0.17f
                canvas.drawText(day, cx + rad * 0.2f, cy - rad * 0.48f, txt)
                hands(canvas, cx, cy, rad, minutes, 0xFF6E50AA.toInt(), 0xFFB05480.toInt())
                p.color = 0xFFF08C64.toInt(); dot(canvas, cx, cy, rad * 0.78f, sec, rad * 0.06f)
            }
            ClockStyle.DIGITAL -> {
                r.set(cx - rad, cy - rad * 0.62f, cx + rad, cy + rad * 0.62f)
                p.color = t.widget; canvas.drawRoundRect(r, rad * 0.3f, rad * 0.3f, p)
                txt.color = t.widgetText; txt.textSize = rad * 0.62f
                canvas.drawText(com.rudi.game.story.World.clockText(minutes).replace('.', ':'), cx, cy + rad * 0.12f, txt)
                txt.textSize = rad * 0.17f; txt.color = t.accent
                canvas.drawText(day, cx, cy + rad * 0.42f, txt)
                p.color = t.accent
                val blink = if (sec % 2 < 1) 1f else 0.3f
                p.alpha = (255 * blink).toInt(); canvas.drawCircle(cx, cy - rad * 0.42f, rad * 0.035f, p); p.alpha = 255
            }
            ClockStyle.RING -> {
                p.color = t.widget; canvas.drawCircle(cx, cy, rad, p)
                hand.color = 0x332EF2D0; hand.strokeWidth = rad * 0.1f
                r.set(cx - rad * 0.82f, cy - rad * 0.82f, cx + rad * 0.82f, cy + rad * 0.82f)
                canvas.drawArc(r, 0f, 360f, false, hand)
                hand.color = t.accent
                canvas.drawArc(r, -90f, 360f * (minutes / 1440f), false, hand)
                hand.color = 0xFFFF4FD8.toInt(); hand.strokeWidth = rad * 0.04f
                r.inset(rad * 0.14f, rad * 0.14f)
                canvas.drawArc(r, -90f + sec * 6f, 40f, false, hand)
                txt.color = t.accent; txt.textSize = rad * 0.42f
                canvas.drawText(com.rudi.game.story.World.clockText(minutes), cx, cy + rad * 0.12f, txt)
                txt.textSize = rad * 0.15f; txt.color = 0xFFE8F6FF.toInt()
                canvas.drawText(day.uppercase(), cx, cy + rad * 0.4f, txt)
            }
            ClockStyle.MINIMAL -> {
                p.color = t.widget; canvas.drawCircle(cx, cy, rad, p)
                hand.color = t.text; hand.strokeWidth = context.dpf(1.2f); canvas.drawCircle(cx, cy, rad * 0.96f, hand)
                txt.color = t.text; txt.textSize = rad * 0.17f
                for ((i, n) in listOf("XII", "III", "VI", "IX").withIndex()) {
                    val a = Math.toRadians(i * 90.0 - 90)
                    canvas.drawText(n, cx + rad * 0.74f * cos(a).toFloat(), cy + rad * 0.74f * sin(a).toFloat() + rad * 0.06f, txt)
                }
                txt.textSize = rad * 0.12f; txt.color = t.textDim
                canvas.drawText(day, cx, cy + rad * 0.38f, txt)
                hands(canvas, cx, cy, rad, minutes, t.text, t.accent)
                p.color = t.accent; canvas.drawCircle(cx, cy, rad * 0.05f, p)
            }
        }
        if (animating) postInvalidateOnAnimation()
    }

    private fun hands(c: Canvas, cx: Float, cy: Float, rad: Float, minutes: Int, hourCol: Int, minCol: Int) {
        val hr = (minutes / 60f) % 12f
        val mn = minutes % 60
        fun draw(frac: Float, len: Float, w: Float, col: Int) {
            val a = Math.toRadians((frac * 360f - 90f).toDouble())
            hand.strokeWidth = w; hand.color = col
            c.drawLine(cx, cy, cx + len * cos(a).toFloat(), cy + len * sin(a).toFloat(), hand)
        }
        draw(hr / 12f, rad * 0.45f, rad * 0.12f, hourCol)
        draw(mn / 60f, rad * 0.68f, rad * 0.08f, minCol)
    }

    private fun dot(c: Canvas, cx: Float, cy: Float, len: Float, sec: Float, size: Float) {
        val a = Math.toRadians((sec / 60f * 360f - 90f).toDouble())
        c.drawCircle(cx + len * cos(a).toFloat(), cy + len * sin(a).toFloat(), size, p)
    }
}
