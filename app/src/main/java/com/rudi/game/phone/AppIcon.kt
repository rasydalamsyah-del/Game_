package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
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

/**
 * An app icon in the current theme's shape and style, with an optional label
 * and red badge. Size follows the player's icon-size setting.
 */
class AppIcon(context: Context, val app: AppInfo, private val showLabel: Boolean = true, sizeDp: Int = 0, look: Themes.Active? = null) : View(context) {

    private val sizeDp: Int = if (sizeDp > 0) sizeDp else Themes.cur.iconDp
    /** The theme it is drawn in: the phone's own, or another one in a preview (Pengaturan > Tema HP). */
    private val theme = look ?: Themes.cur

    var badge = 0
        set(v) { field = v; contentDescription = if (v > 0) "${app.name}, $v baru" else if (fresh) "${app.name}, aplikasi baru" else app.name; invalidate() }
    /** Opened in the story but not tapped yet: a small dot under the name, like a new app on a real phone. */
    var fresh = false
        set(v) { field = v; badge = badge; invalidate() }

    init { contentDescription = app.name }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val s = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = theme.t.font; textSize = context.spf(12 * theme.textScale); color = theme.t.homeText; textAlign = Paint.Align.CENTER
        if (Color.alpha(theme.t.homeShadow) > 0) setShadowLayer(context.dpf(3), 0f, context.dpf(1), theme.t.homeShadow)
    }
    private val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Fonts.medium; textSize = context.spf(11); color = 0xFFFFFFFF.toInt(); textAlign = Paint.Align.CENTER
    }
    private val path = Path()
    private val shapePath = Path()
    private val r = RectF()

    init {
        isClickable = true
        contentDescription = app.name
        bounceOnPress()
    }

    val iconCenterY: Float get() = context.dpf(sizeDp / 2f + 6)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val h = context.dp(sizeDp + 12) + if (showLabel) context.dp(22 * theme.textScale) else 0
        setMeasuredDimension(resolveSize(context.dp(sizeDp + 24), widthMeasureSpec), h)
    }

    private fun buildShape(cx: Float, cy: Float, rad: Float) {
        shapePath.reset()
        when (theme.shape) {
            IconShape.CIRCLE -> shapePath.addCircle(cx, cy, rad, Path.Direction.CW)
            IconShape.ROUNDED -> { r.set(cx - rad, cy - rad, cx + rad, cy + rad); shapePath.addRoundRect(r, rad * 0.5f, rad * 0.5f, Path.Direction.CW) }
            IconShape.DROP -> {
                r.set(cx - rad, cy - rad, cx + rad, cy + rad)
                val big = rad; val small = rad * 0.22f
                shapePath.addRoundRect(r, floatArrayOf(big, big, small, small, big, big, big, big), Path.Direction.CW)
            }
            IconShape.SQUIRCLE -> {
                // Superellipse |x|^4 + |y|^4 = r^4.
                for (k in 0..72) {
                    val a = k / 72.0 * 2 * Math.PI
                    val c = cos(a); val sn = sin(a)
                    val x = cx + rad * Math.signum(c).toFloat() * Math.pow(Math.abs(c), 0.5).toFloat()
                    val y = cy + rad * Math.signum(sn).toFloat() * Math.pow(Math.abs(sn), 0.5).toFloat()
                    if (k == 0) shapePath.moveTo(x, y) else shapePath.lineTo(x, y)
                }
                shapePath.close()
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        val cx = width / 2f
        val cy = iconCenterY
        val rad = context.dpf(sizeDp / 2f)
        val white = 0xFFFFFFFF.toInt()
        val (bg, fg, cut) = when (theme.t.style) {
            IconStyle.COLOR -> Triple(app.color, white, app.color)
            IconStyle.LIGHT -> Triple(0xFFFFFFFF.toInt(), app.color, 0xFFFFFFFF.toInt())
            IconStyle.GLASS -> Triple(0xE6101428.toInt(), MenuButton.blend(app.color, white, 0.25f), 0xFF101428.toInt())
            IconStyle.INK -> Triple(0xFFFBF6EC.toInt(), 0xFF2E2A24.toInt(), 0xFFFBF6EC.toInt())
        }
        buildShape(cx, cy + context.dpf(2.5f), rad)
        p.style = Paint.Style.FILL
        p.color = if (theme.t.dark) 0x50000000 else 0x26000000
        canvas.drawPath(shapePath, p)
        buildShape(cx, cy, rad)
        p.color = bg
        canvas.drawPath(shapePath, p)
        when (theme.t.style) {
            IconStyle.GLASS -> { s.color = app.color; s.strokeWidth = context.dpf(1.6f); canvas.drawPath(shapePath, s) }
            IconStyle.INK -> { s.color = 0xFF2E2A24.toInt(); s.strokeWidth = context.dpf(1.3f); canvas.drawPath(shapePath, s) }
            else -> Unit
        }

        canvas.save()
        val k = rad / 24f
        canvas.translate(cx - 24 * k, cy - 24 * k)
        canvas.scale(k, k)
        drawGlyph(canvas, app.glyph, fg, cut)
        canvas.restore()
        if (theme.t.style == IconStyle.INK) {
            p.color = app.color
            canvas.drawCircle(cx + rad * 0.62f, cy + rad * 0.62f, rad * 0.12f, p)
        }

        if (showLabel) {
            // A name wider than its cell shrinks to 85%, then ends in "…", so it never runs into the next icon.
            val room = width - context.dpf(4)
            val full = context.spf(12 * theme.textScale)
            text.textSize = full
            var label = app.name
            if (text.measureText(label) > room) {
                text.textSize = full * 0.85f
                while (label.length > 2 && text.measureText("$label…") > room) label = label.dropLast(1)
                if (label != app.name) label = "$label…"
            }
            val ly = cy + rad + context.dpf(18 * theme.textScale)
            canvas.drawText(label, cx, ly, text)
            if (fresh) { p.color = app.color; canvas.drawCircle(cx, ly + context.dpf(6), context.dpf(3), p) }
        }

        if (badge > 0) {
            val bx = cx + rad * 0.78f; val by = cy - rad * 0.8f; val br = context.dpf(10)
            p.color = 0xFFFF4D5E.toInt(); canvas.drawCircle(bx, by, br, p)
            s.color = if (theme.t.dark) 0xFF15112A.toInt() else 0xFFFFFFFF.toInt(); s.strokeWidth = context.dpf(1.5f)
            canvas.drawCircle(bx, by, br, s)
            canvas.drawText(if (badge > 9) "9+" else badge.toString(), bx, by - (badgeText.descent() + badgeText.ascent()) / 2, badgeText)
        }
    }

    /** Glyphs are drawn on a 48 x 48 grid. */
    private fun drawGlyph(c: Canvas, g: Glyph, white: Int, bg: Int) {
        val soft = MenuButton.blend(white, bg, 0.45f)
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
            Glyph.ROUTE -> {
                // A winding path between two stops, a dot on the way.
                s.color = white; s.strokeWidth = 3f
                path.reset(); path.moveTo(14f, 35f); path.cubicTo(14f, 24f, 34f, 26f, 34f, 14f)
                c.drawPath(path, s)
                p.color = white; c.drawCircle(14f, 35f, 4.2f, p); c.drawCircle(34f, 13.5f, 4.6f, p)
                p.color = bg; c.drawCircle(34f, 13.5f, 1.9f, p)
                p.color = soft; c.drawCircle(24f, 25f, 2.6f, p)
            }
            Glyph.HOME -> {
                // A small house: roof, walls, a door and a lit window.
                s.color = white; s.strokeWidth = 2.6f
                path.reset(); path.moveTo(10f, 24f); path.lineTo(24f, 11f); path.lineTo(38f, 24f); c.drawPath(path, s)
                rr(14f, 22f, 34f, 37f, 2.5f)
                p.color = bg; c.drawRect(21f, 28f, 27f, 37f, p)
                p.color = bg; c.drawRect(28.5f, 25.5f, 32f, 29f, p)
            }
            Glyph.BAG -> {
                // A backpack: rounded body, a flap, a front pocket and a carry loop.
                s.color = white; s.strokeWidth = 2.5f
                r.set(19f, 9f, 29f, 17f); c.drawArc(r, 180f, 180f, false, s)
                rr(13f, 14f, 35f, 38f, 7f)
                p.color = bg; r.set(17f, 26f, 31f, 34f); c.drawRoundRect(r, 3f, 3f, p)
                p.color = white; c.drawRect(13f, 20f, 35f, 22f, p)
            }
            Glyph.JENDELA -> {
                // An open window at dusk: a frame with a cross bar, a low sun in the bottom pane
                // and the curtain tied to one side.
                rr(10f, 11f, 38f, 37f, 5f)
                rr(13.5f, 14.5f, 34.5f, 33.5f, 2.5f, bg)
                p.color = white; c.save(); r.set(13.5f, 14.5f, 34.5f, 33.5f); c.clipRect(r)
                c.drawCircle(27f, 33.5f, 6.5f, p); c.restore()
                line(24f, 14.5f, 24f, 26f, 2.2f, soft); line(13.5f, 24f, 34.5f, 24f, 2.2f, soft)
                poly(white, 13.5f, 14.5f, 20.5f, 14.5f, 16.5f, 24f, 18.5f, 33.5f, 13.5f, 33.5f)
            }
            Glyph.KULIAH -> {
                // A graduation cap over an open book: the board, its band and a tassel hanging to one side.
                poly(white, 24f, 9f, 40f, 16f, 24f, 23f, 8f, 16f)
                rr(16f, 18.5f, 32f, 25f, 2f)
                line(36f, 17.5f, 36f, 25.5f, 1.8f, white); c.drawCircle(36f, 26.5f, 1.8f, p.apply { color = white })
                s.color = white; s.strokeWidth = 2.4f
                path.reset(); path.moveTo(10f, 30f); path.quadTo(17f, 27.5f, 24f, 31f); path.quadTo(31f, 27.5f, 38f, 30f)
                path.lineTo(38f, 38f); path.quadTo(31f, 35.5f, 24f, 39f); path.quadTo(17f, 35.5f, 10f, 38f); path.close(); c.drawPath(path, s)
                line(24f, 31f, 24f, 39f, 1.8f, white)
            }
            Glyph.SHOP -> {
                // A shopping bag: handle on top, body below with two rivets.
                s.color = white; s.strokeWidth = 2.5f
                r.set(18f, 11f, 30f, 25f); c.drawArc(r, 180f, 180f, false, s)
                rr(11f, 18f, 37f, 37f, 4f)
                p.color = bg; c.drawCircle(18f, 23f, 1.8f, p); c.drawCircle(30f, 23f, 1.8f, p)
            }
        }
        p.style = Paint.Style.FILL
    }
}
