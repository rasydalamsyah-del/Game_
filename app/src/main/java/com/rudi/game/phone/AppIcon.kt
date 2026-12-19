package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.MenuButton
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.spf
import kotlin.math.cos
import kotlin.math.sin

/** A round app icon with a white glyph, an optional label below and an optional red badge. */
class AppIcon(context: Context, val app: AppInfo, private val showLabel: Boolean = true, private val sizeDp: Int = 56) : View(context) {

    var badge = 0
        set(v) { field = v; invalidate() }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Fonts.medium; textSize = context.spf(12); color = 0xFFFFFFFF.toInt(); textAlign = Paint.Align.CENTER
        setShadowLayer(context.dpf(3), 0f, context.dpf(1), 0xAA000000.toInt())
    }
    private val path = Path()
    private val r = RectF()

    init {
        isClickable = true
        contentDescription = app.name
        bounceOnPress()
    }

    val iconCenterY: Float get() = context.dpf(sizeDp / 2f + 6)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val h = context.dp(sizeDp + 12) + if (showLabel) context.dp(22) else 0
        setMeasuredDimension(resolveSize(context.dp(sizeDp + 24), widthMeasureSpec), h)
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = iconCenterY
        val rad = context.dpf(sizeDp / 2f)
        p.style = Paint.Style.FILL
        p.color = 0x40000000
        canvas.drawCircle(cx, cy + context.dpf(2.5f), rad, p)
        p.color = app.color
        canvas.drawCircle(cx, cy, rad, p)

        canvas.save()
        val k = rad / 24f
        canvas.translate(cx - 24 * k, cy - 24 * k)
        canvas.scale(k, k)
        drawGlyph(canvas, app.glyph, app.color)
        canvas.restore()

        if (showLabel) canvas.drawText(app.name, cx, cy + rad + context.dpf(18), text)

        if (badge > 0) {
            val bx = cx + rad * 0.72f; val by = cy - rad * 0.78f; val br = context.dpf(10)
            p.color = 0xFFFF5A5A.toInt(); canvas.drawCircle(bx, by, br, p)
            val t = text.textSize
            text.textSize = context.spf(11)
            canvas.drawText(badge.toString(), bx, by - (text.descent() + text.ascent()) / 2, text)
            text.textSize = t
        }
    }

    /** Glyphs are drawn on a 48 x 48 grid. */
    private fun drawGlyph(c: Canvas, g: Glyph, bg: Int) {
        val white = 0xFFFFFFFF.toInt()
        val soft = MenuButton.blend(bg, white, 0.55f)
        p.color = white; s.color = white
        fun rr(l: Float, t: Float, rt: Float, b: Float, rad: Float, color: Int = white) {
            p.color = color; r.set(l, t, rt, b); c.drawRoundRect(r, rad, rad, p)
        }
        fun line(x0: Float, y0: Float, x1: Float, y1: Float, w: Float, color: Int = white) {
            s.color = color; s.strokeWidth = w; c.drawLine(x0, y0, x1, y1, s)
        }
        fun poly(color: Int, vararg pts: Float) {
            path.reset(); path.moveTo(pts[0], pts[1])
            var i = 2; while (i < pts.size) { path.lineTo(pts[i], pts[i + 1]); i += 2 }
            path.close(); p.color = color; c.drawPath(path, p)
        }
        when (g) {
            Glyph.CHAT -> {
                rr(11f, 13f, 33f, 29f, 6f); poly(white, 15f, 28f, 14f, 35f, 21f, 28f)
                rr(20f, 20f, 38f, 34f, 5f, soft); poly(soft, 33f, 33f, 36f, 38f, 29f, 33f)
            }
            Glyph.GALLERY -> {
                rr(11f, 13f, 37f, 35f, 4f); poly(bg, 13f, 33f, 21f, 22f, 27f, 29f, 30f, 26f, 35f, 33f)
                p.color = bg; c.drawCircle(30.5f, 18.5f, 2.6f, p)
            }
            Glyph.PAY -> { rr(10f, 15f, 38f, 33f, 4f); rr(10f, 19f, 38f, 23f, 0f, bg); rr(28f, 26f, 35f, 30f, 2f, bg) }
            Glyph.MEMO -> {
                rr(14f, 10f, 34f, 38f, 3f)
                for (y in floatArrayOf(17f, 22f, 27f)) line(18f, y, 30f, y, 2f, bg)
                line(18f, 32f, 25f, 32f, 2f, bg)
            }
            Glyph.WORK -> {
                s.color = white; s.strokeWidth = 2.5f
                r.set(18f, 12f, 30f, 19f); c.drawRoundRect(r, 2f, 2f, s)
                rr(10f, 17f, 38f, 36f, 4f); rr(10f, 24f, 38f, 26f, 0f, bg)
            }
            Glyph.CALENDAR -> {
                rr(11f, 12f, 37f, 37f, 4f); rr(11f, 12f, 37f, 19f, 0f, soft)
                rr(16f, 23f, 21f, 27f, 1f, bg); rr(22f, 23f, 27f, 27f, 1f, bg); rr(28f, 23f, 33f, 27f, 1f, bg)
                rr(16f, 29f, 21f, 33f, 1f, bg); rr(22f, 29f, 27f, 33f, 1f, bg)
            }
            Glyph.WEATHER -> {
                p.color = 0xFFFFD678.toInt(); c.drawCircle(19f, 19f, 7f, p)
                p.color = white; c.drawCircle(22f, 28f, 6f, p); c.drawCircle(29f, 25f, 7f, p)
                rr(14f, 27f, 38f, 35f, 4f)
            }
            Glyph.MUSIC -> {
                line(30f, 13f, 30f, 31f, 3f); poly(white, 30f, 12f, 37f, 15f, 37f, 19f, 30f, 17f)
                p.color = white; c.drawCircle(25.5f, 31.5f, 5.5f, p)
            }
            Glyph.MAP -> {
                p.color = white; c.drawCircle(24f, 19f, 9f, p); poly(white, 16f, 22f, 24f, 38f, 32f, 22f)
                p.color = bg; c.drawCircle(24f, 19f, 4f, p)
            }
            Glyph.PHONE -> {
                path.reset()
                path.moveTo(15f, 11f); path.lineTo(20f, 11f); path.lineTo(22f, 18f); path.lineTo(19f, 21f)
                path.quadTo(22f, 27f, 27f, 29f); path.lineTo(30f, 26f); path.lineTo(37f, 28f); path.lineTo(37f, 33f)
                path.quadTo(36f, 37f, 32f, 37f); path.quadTo(12f, 34f, 11f, 15f); path.quadTo(11f, 11f, 15f, 11f); path.close()
                p.color = white; c.drawPath(path, p)
            }
            Glyph.CAMERA -> {
                rr(10f, 16f, 38f, 35f, 4f); rr(18f, 13f, 28f, 18f, 2f)
                p.color = bg; c.drawCircle(24f, 25.5f, 6f, p); p.color = white; c.drawCircle(24f, 25.5f, 3f, p)
            }
            Glyph.MAIL -> {
                rr(10f, 15f, 38f, 34f, 3f)
                s.color = bg; s.strokeWidth = 2.5f
                path.reset(); path.moveTo(12f, 17f); path.lineTo(24f, 26f); path.lineTo(36f, 17f); c.drawPath(path, s)
            }
            Glyph.NEWS -> {
                rr(11f, 12f, 37f, 36f, 3f); rr(15f, 16f, 33f, 21f, 1f, bg)
                for (y in floatArrayOf(25f, 29f, 33f)) line(15f, y, 33f, y, 2f, bg)
            }
            Glyph.SETTINGS -> {
                for (i in 0 until 8) {
                    val a = i * Math.PI / 4
                    line(24f + 8f * cos(a).toFloat(), 24f + 8f * sin(a).toFloat(), 24f + 14f * cos(a).toFloat(), 24f + 14f * sin(a).toFloat(), 5f)
                }
                p.color = white; c.drawCircle(24f, 24f, 10f, p); p.color = bg; c.drawCircle(24f, 24f, 4f, p)
            }
            Glyph.WEB -> {
                s.color = white; s.strokeWidth = 2.5f
                c.drawCircle(24f, 24f, 13f, s)
                s.strokeWidth = 2f
                r.set(18f, 11f, 30f, 37f); c.drawOval(r, s)
                c.drawLine(11f, 24f, 37f, 24f, s)
            }
        }
        p.style = Paint.Style.FILL
    }
}
