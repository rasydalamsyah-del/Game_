package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import com.rudi.game.data.GameSettings
import com.rudi.game.story.World
import com.rudi.game.ui.dpf
import kotlin.math.cos
import kotlin.math.sin

/**
 * The home-screen clock, showing the in-game time: an analog clock face with the numbers 1 to 12,
 * minute marks and hour and minute hands (the default), or a digital clock, as chosen in Pengaturan.
 * Colours come from the phone theme. [time] returns minutes since midnight and a short day label.
 * It has no second hand: the game clock moves in whole minutes, and a hand running on real seconds
 * would disagree with the rest of the phone.
 */
class ClockWidget(context: Context, private val time: () -> Pair<Int, String>) : View(context) {
    private val th = Themes.cur
    private val digital = GameSettings(context).clockDigital
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; style = Paint.Style.STROKE }
    private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val handPath = Path()
    private val r = RectF()
    private var shown = -1

    /** Kept for the settings switch on background motion; the clock itself only redraws when the minute changes. */
    var animating = true

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, w)
    }

    override fun onDraw(canvas: Canvas) {
        val (minutes, day) = time()
        shown = minutes
        contentDescription = "Jam ${World.clockText(minutes)}, $day. Ketuk untuk membuka Kalender"
        val cx = width / 2f; val cy = height / 2f; val rad = minOf(width, height) / 2f * 0.92f
        if (digital) digital(canvas, cx, cy, rad, minutes, day) else analog(canvas, cx, cy, rad, minutes, day)
        // Check now and then whether the game clock has moved on (cheap: nothing is drawn unless it did).
        removeCallbacks(watch); postDelayed(watch, 1000)
    }

    private val watch: Runnable = Runnable {
        if (!isAttachedToWindow) return@Runnable
        if (time().first != shown) invalidate() else postDelayed(watch, 1000)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(watch)
    }

    // ------------------------------------------------------------------ analog

    private fun analog(c: Canvas, cx: Float, cy: Float, rad: Float, minutes: Int, day: String) {
        val t = th.t
        val ink = t.widgetText
        // Soft shadow, then the case: a rim in the theme's accent around a light dial.
        p.shader = null
        p.color = 0x38000000; c.drawCircle(cx, cy + context.dpf(3), rad, p)
        p.color = mix(t.accent, 0xFF000000.toInt(), 0.15f); c.drawCircle(cx, cy, rad, p)
        val dial = rad * 0.93f
        p.shader = RadialGradient(cx, cy - dial * 0.3f, dial * 1.3f, mix(t.widget, 0xFFFFFFFF.toInt(), 0.35f), t.widget, Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, dial, p)
        p.shader = null
        ring.color = mix(ink, t.widget, 0.75f); ring.strokeWidth = rad * 0.012f
        c.drawCircle(cx, cy, dial * 0.985f, ring)

        // Sixty minute marks; the twelve hour marks longer and heavier.
        for (i in 0 until 60) {
            val a = Math.toRadians(i * 6.0 - 90)
            val hour = i % 5 == 0
            val outer = dial * 0.95f
            val inner = if (hour) dial * 0.84f else dial * 0.9f
            tick.color = if (hour) ink else mix(ink, t.widget, 0.45f)
            tick.strokeWidth = if (hour) rad * 0.028f else rad * 0.011f
            c.drawLine(cx + inner * cos(a).toFloat(), cy + inner * sin(a).toFloat(), cx + outer * cos(a).toFloat(), cy + outer * sin(a).toFloat(), tick)
        }

        // The numbers 1 to 12.
        txt.typeface = t.titleFont
        txt.color = ink
        txt.textSize = rad * 0.17f
        val numR = dial * 0.69f
        for (n in 1..12) {
            val a = Math.toRadians(n * 30.0 - 90)
            val x = cx + numR * cos(a).toFloat()
            val y = cy + numR * sin(a).toFloat() - (txt.descent() + txt.ascent()) / 2
            c.drawText(n.toString(), x, y, txt)
        }

        // A small digital readout between the centre and the six; the day goes under it, drawn after the hands.
        txt.textSize = rad * 0.11f
        txt.color = t.accent
        r.set(cx - rad * 0.24f, cy + dial * 0.26f, cx + rad * 0.24f, cy + dial * 0.26f + rad * 0.17f)
        p.color = mix(t.widget, ink, 0.08f); c.drawRoundRect(r, rad * 0.05f, rad * 0.05f, p)
        c.drawText(World.clockText(minutes), cx, r.centerY() - (txt.descent() + txt.ascent()) / 2, txt)

        // Hands: the hour hand moves on through the hour, the minute hand by the minute.
        val m = ((minutes % 1440) + 1440) % 1440
        val hourAngle = (m % 720) / 720f * 360f
        val minuteAngle = (m % 60) / 60f * 360f
        hand(c, cx, cy, hourAngle, dial * 0.5f, rad * 0.075f, ink)
        hand(c, cx, cy, minuteAngle, dial * 0.78f, rad * 0.05f, ink)
        // Centre cap.
        p.color = t.accent; c.drawCircle(cx, cy, rad * 0.055f, p)
        p.color = mix(t.widget, 0xFFFFFFFF.toInt(), 0.5f); c.drawCircle(cx, cy, rad * 0.02f, p)
        // The day, under the readout and above the hands, so a hand never hides it.
        txt.typeface = t.font
        txt.textSize = rad * 0.085f
        txt.color = mix(ink, t.widget, 0.25f)
        txt.setShadowLayer(rad * 0.03f, 0f, 0f, t.widget)
        c.drawText(day.uppercase(), cx, cy + dial * 0.26f + rad * 0.17f + rad * 0.11f, txt)
        txt.clearShadowLayer()
    }

    /** A tapered hand at [deg] degrees from twelve, with a short tail past the centre and a soft shadow. */
    private fun hand(c: Canvas, cx: Float, cy: Float, deg: Float, len: Float, width: Float, color: Int) {
        handPath.reset()
        handPath.moveTo(-width / 2f, len * 0.16f)
        handPath.lineTo(width / 2f, len * 0.16f)
        handPath.lineTo(width * 0.18f, -len)
        handPath.lineTo(-width * 0.18f, -len)
        handPath.close()
        c.save()
        c.translate(cx, cy)
        c.rotate(deg)
        c.save(); c.translate(context.dpf(1.2f), context.dpf(1.8f)); p.color = 0x33000000; c.drawPath(handPath, p); c.restore()
        p.color = color
        c.drawPath(handPath, p)
        c.restore()
    }

    // ------------------------------------------------------------------ digital

    private fun digital(c: Canvas, cx: Float, cy: Float, rad: Float, minutes: Int, day: String) {
        val t = th.t
        r.set(cx - rad, cy - rad * 0.56f, cx + rad, cy + rad * 0.56f)
        p.color = 0x38000000; c.save(); c.translate(0f, context.dpf(3)); c.drawRoundRect(r, rad * 0.28f, rad * 0.28f, p); c.restore()
        p.color = t.widget; c.drawRoundRect(r, rad * 0.28f, rad * 0.28f, p)
        ring.color = t.accent; ring.strokeWidth = rad * 0.025f
        r.inset(rad * 0.04f, rad * 0.04f)
        c.drawRoundRect(r, rad * 0.24f, rad * 0.24f, ring)
        txt.typeface = t.titleFont
        txt.color = t.widgetText; txt.textSize = rad * 0.58f
        c.drawText(World.clockText(minutes), cx, cy + rad * 0.12f, txt)
        txt.typeface = t.font
        txt.textSize = rad * 0.15f; txt.color = t.accent
        c.drawText(day.uppercase(), cx, cy + rad * 0.38f, txt)
    }

    private fun mix(a: Int, b: Int, f: Float): Int {
        fun ch(s: Int) = (((a shr s) and 0xFF) * (1 - f) + ((b shr s) and 0xFF) * f).toInt() shl s
        return (0xFF shl 24) or ch(16) or ch(8) or ch(0)
    }
}
