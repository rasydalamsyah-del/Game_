package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.SystemClock
import android.view.View
import com.rudi.game.ui.SkyView
import kotlin.math.sin
import kotlin.random.Random

/** Builds the home-screen wallpaper for a theme. */
object Wallpapers {
    private val shades = java.util.WeakHashMap<android.graphics.Bitmap, IntArray>()

    /**
     * Four shade colours, top to bottom, for a painting: each band's brightness is measured on a small copy,
     * and only a bright band gets darkened (up to about half), so text stays readable on any of the paintings.
     */
    fun shadeFor(bmp: android.graphics.Bitmap): IntArray = shades.getOrPut(bmp) {
        val small = android.graphics.Bitmap.createScaledBitmap(bmp, 12, 24, true)
        val px = IntArray(12 * 24); small.getPixels(px, 0, 12, 0, 0, 12, 24)
        if (small !== bmp) small.recycle()
        val lum = DoubleArray(24) { y ->
            (0 until 12).sumOf { x -> val c = px[y * 12 + x]
                (0.2126 * android.graphics.Color.red(c) + 0.7152 * android.graphics.Color.green(c) + 0.0722 * android.graphics.Color.blue(c)) / 255.0 } / 12
        }
        IntArray(4) { i -> shadeAlpha(lum.slice(i * 6 until i * 6 + 6).average()) shl 24 or 0x101830 }
    }

    /** How dark (0 to 140 of 255) a band of brightness [lum] (0 to 1) is shaded: none below 0.4. */
    fun shadeAlpha(lum: Double): Int = ((lum - 0.4) * 400).toInt().coerceIn(0, 140)

    fun create(c: Context, w: Wallpaper, slot: com.rudi.game.story.Slot? = null): View {
        val art = com.rudi.game.art.Art.bitmap(c, "wall_${w.name.lowercase()}.png")
        if (art != null) return TimedWallpaper(c, w).apply { this.slot = slot }
        return when (w) {
            Wallpaper.SENJA -> SkyView(c).apply { dim = 50 }
            else -> WallpaperView(c, w)
        }
    }

    /**
     * The painting for [w] at [slot]: wall_<theme>_<pagi|siang|sore|malam> when one was made
     * (pagi and siang stand in for each other), else the theme's own painting.
     */
    fun painting(c: Context, w: Wallpaper, slot: com.rudi.game.story.Slot?): android.graphics.Bitmap? {
        val base = "wall_${w.name.lowercase()}"
        if (slot != null) {
            val s = slot.name.lowercase()
            com.rudi.game.art.Art.bitmap(c, "${base}_$s.png")?.let { return it }
            val twin = when (slot) { com.rudi.game.story.Slot.PAGI -> "siang"; com.rudi.game.story.Slot.SIANG -> "pagi"; else -> null }
            if (twin != null) com.rudi.game.art.Art.bitmap(c, "${base}_$twin.png")?.let { return it }
        }
        return com.rudi.game.art.Art.bitmap(c, "$base.png")
    }
}

/** A painted wallpaper that follows the game's time of day, fading to the new painting when the slot changes. */
class TimedWallpaper(context: Context, private val kind: Wallpaper) : android.widget.FrameLayout(context) {
    private val back = android.widget.ImageView(context).apply { scaleType = android.widget.ImageView.ScaleType.CENTER_CROP }
    private val front = android.widget.ImageView(context).apply { scaleType = android.widget.ImageView.ScaleType.CENTER_CROP }
    private var shown: android.graphics.Bitmap? = null

    /**
     * A shade that follows the painting: where the picture is bright behind the home screen's text (the day
     * line at the top, the icon names, the hint card), it darkens just enough; a dark night painting gets none.
     */
    private val shade = View(context)

    private fun paintShade(bmp: android.graphics.Bitmap) {
        val stops = Wallpapers.shadeFor(bmp)
        shade.background = android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, stops)
    }

    init {
        addView(back, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(front, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(shade, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    var slot: com.rudi.game.story.Slot? = null
        set(v) {
            field = v
            val bmp = Wallpapers.painting(context, kind, v) ?: return
            if (bmp === shown) return
            paintShade(bmp)
            val first = shown == null
            shown = bmp
            if (first) { front.setImageBitmap(bmp); return }
            // Cross-fade: the old painting stays behind while the new one fades in.
            back.setImageDrawable(front.drawable)
            front.alpha = 0f; front.setImageBitmap(bmp)
            front.animate().alpha(1f).setDuration(900).start()
        }
}

/** The Fajar, Neon Malam and Kertas wallpapers, drawn and gently animated. */
class WallpaperView(context: Context, private val kind: Wallpaper) : View(context) {
    var motion = true
        set(v) { field = v; invalidate() }
    var running = true
        set(v) { field = v; invalidate() }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val rnd = Random(11)
    private val dots = FloatArray(240) { rnd.nextFloat() }
    private var t = 0f
    private var last = 0L

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        p.shader = null
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val now = SystemClock.uptimeMillis()
        if (motion && running && last != 0L) t += ((now - last) / 1000f).coerceAtMost(0.05f)
        last = now
        when (kind) {
            Wallpaper.FAJAR -> fajar(canvas, w, h)
            Wallpaper.NEON -> neon(canvas, w, h)
            Wallpaper.KERTAS -> kertas(canvas, w, h)
            Wallpaper.SENJA -> Unit
        }
        if (motion && running) postInvalidateOnAnimation()
    }

    private fun fajar(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h,
            intArrayOf(0xFFBFDDF2.toInt(), 0xFFF6E2D2.toInt(), 0xFFFFD2A8.toInt(), 0xFFFBEFE2.toInt()),
            floatArrayOf(0f, 0.45f, 0.7f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        val sx = w * 0.3f; val sy = h * 0.62f
        glow.shader = RadialGradient(sx, sy, w * 0.6f, 0x88FFC78A.toInt(), 0x00FFC78A, Shader.TileMode.CLAMP)
        c.drawCircle(sx, sy, w * 0.6f, glow)
        p.color = 0xFFFFE3B8.toInt(); c.drawCircle(sx, sy, w * 0.09f, p)
        // Soft clouds drifting.
        for (i in 0 until 5) {
            val cy = h * (0.18f + i * 0.09f)
            val cx = ((dots[i] * w + t * (8 + i * 3)) % (w + 300)) - 150
            p.color = 0x88FFFFFF.toInt()
            for (k in 0 until 4) c.drawOval(cx + k * 40f - 80, cy - 18f - (k % 2) * 10, cx + k * 40f + 40, cy + 18f, p)
        }
        // Layered hills.
        hill(c, w, h, 0.70f, 40f, 0xFFE9B9A0.toInt(), 1.3f)
        hill(c, w, h, 0.78f, 30f, 0xFFD69A8A.toInt(), 2.1f)
        hill(c, w, h, 0.88f, 22f, 0xFFB97C7A.toInt(), 0.7f)
        // Birds.
        p.color = 0xAA6B5560.toInt(); p.strokeWidth = 3f; p.style = Paint.Style.STROKE
        for (i in 0 until 3) {
            val bx = ((w * 0.2f + t * 25 + i * 60) % (w + 100)) - 50; val by = h * 0.3f + i * 30 + sin(t * 2 + i) * 8
            val flap = 8 + sin(t * 6 + i) * 5
            path.reset(); path.moveTo(bx - 14, by - flap); path.quadTo(bx - 6, by - 4, bx, by); path.quadTo(bx + 6, by - 4, bx + 14, by - flap)
            c.drawPath(path, p)
        }
        p.style = Paint.Style.FILL
    }

    private fun neon(c: Canvas, w: Float, h: Float) {
        p.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(0xFF05060D.toInt(), 0xFF0E0B2A.toInt(), 0xFF2A0D3A.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p); p.shader = null
        // Stars.
        for (i in 0 until 60) {
            p.color = Color.argb((80 + 120 * (0.5f + 0.5f * sin(t * 2 + i))).toInt(), 200, 230, 255)
            c.drawCircle(dots[i] * w, dots[i + 60] * h * 0.45f, 1.6f, p)
        }
        // Skyline with neon windows.
        val ground = h * 0.74f
        var x = 0f; var i = 0
        while (x < w) {
            val bw = 50 + dots[(i * 3) % 240] * 90; val bh = 120 + dots[(i * 7) % 240] * 420
            p.color = 0xFF0A0C1A.toInt(); c.drawRect(x, ground - bh, x + bw, ground, p)
            p.color = if (i % 3 == 0) 0x552EF2D0 else 0x55FF4FD8
            c.drawRect(x, ground - bh, x + bw, ground - bh + 3, p)
            var wy = ground - bh + 18
            while (wy < ground - 10) {
                if (dots[Math.floorMod((wy + x).toInt(), 240)] > 0.55f) {
                    val on = sin(t * 0.8f + wy * 0.01f + x) > -0.6f
                    p.color = if (on) (if (i % 2 == 0) 0xCC2EF2D0.toInt() else 0xCCFF4FD8.toInt()) else 0x33FFFFFF
                    c.drawRect(x + 10, wy, x + bw - 10, wy + 4, p)
                }
                wy += 22
            }
            x += bw + 6; i++
        }
        // Perspective grid floor that scrolls toward the viewer.
        p.color = 0xFF07080F.toInt(); c.drawRect(0f, ground, w, h, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 2f
        val cx = w / 2
        for (k in -10..10) { p.color = 0x552EF2D0; c.drawLine(cx + k * 18f, ground, cx + k * w * 0.18f, h, p) }
        val phase = (t * 0.25f) % 1f
        for (k in 0 until 10) {
            val f = ((k + phase) / 10f); val y = ground + (h - ground) * f * f
            p.color = Color.argb((40 + 140 * f).toInt(), 255, 79, 216); c.drawLine(0f, y, w, y, p)
        }
        p.style = Paint.Style.FILL
        glow.shader = RadialGradient(cx, ground, w * 0.7f, 0x55FF4FD8, 0x00FF4FD8, Shader.TileMode.CLAMP)
        c.drawCircle(cx, ground, w * 0.7f, glow)
    }

    private fun kertas(c: Canvas, w: Float, h: Float) {
        c.drawColor(0xFFF3EBDD.toInt())
        // Paper grain.
        for (i in 0 until 120) { p.color = 0x14000000; c.drawCircle(dots[i] * w, dots[(i + 50) % 240] * h, 1.2f + dots[(i + 7) % 240] * 1.5f, p) }
        // Red sun and ink mountains, like a print. The sun sits top right, in the empty paper beside the
        // day's title, clear of the app icons (it once sat under Pay).
        p.color = 0xFFC2533F.toInt(); c.drawCircle(w * 0.85f, h * 0.215f + sin(t * 0.3f) * 4, w * 0.065f, p)
        hill(c, w, h, 0.66f, 70f, 0x332E2A24, 0.9f)
        hill(c, w, h, 0.74f, 55f, 0x552E2A24, 1.6f)
        hill(c, w, h, 0.84f, 35f, 0xCC2E2A24.toInt(), 0.6f)
        p.style = Paint.Style.STROKE; p.strokeWidth = 2f; p.color = 0x552E2A24
        for (i in 0 until 4) {
            val y = h * 0.9f + i * 14
            path.reset(); path.moveTo(0f, y)
            var x = 0f
            while (x <= w) { path.lineTo(x, y + sin(x / 40 + t + i) * 4); x += 20 }
            c.drawPath(path, p)
        }
        p.style = Paint.Style.FILL
    }

    private fun hill(c: Canvas, w: Float, h: Float, base: Float, amp: Float, color: Int, freq: Float) {
        path.reset(); path.moveTo(0f, h)
        var x = 0f
        while (x <= w + 10) { path.lineTo(x, h * base + amp * sin(x / w * 6.28f * freq + freq)); x += 12 }
        path.lineTo(w, h); path.close()
        p.color = color; c.drawPath(path, p)
    }
}

/** Falling rain drawn over the wallpaper on rainy days. */
class RainView(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x66C8DCFF; strokeWidth = 2.5f; strokeCap = Paint.Cap.ROUND }
    private val rnd = Random(5)
    private val drops = Array(90) { floatArrayOf(rnd.nextFloat(), rnd.nextFloat(), 0.6f + rnd.nextFloat() * 0.8f) }
    private var last = 0L
    var running = true

    override fun onDraw(canvas: Canvas) {
        val now = SystemClock.uptimeMillis()
        val dt = if (last == 0L) 0f else ((now - last) / 1000f).coerceAtMost(0.05f)
        last = now
        val w = width.toFloat(); val h = height.toFloat()
        for (d in drops) {
            d[1] += dt * 1.1f * d[2]
            d[0] -= dt * 0.08f
            if (d[1] > 1f) { d[1] -= 1.05f; d[0] = rnd.nextFloat() * 1.1f }
            val x = d[0] * w; val y = d[1] * h; val len = 26f * d[2]
            canvas.drawLine(x, y, x - len * 0.18f, y + len, p)
        }
        canvas.drawColor(0x22102030)
        if (running) postInvalidateOnAnimation()
    }
}
