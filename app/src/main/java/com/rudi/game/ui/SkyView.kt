package com.rudi.game.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.SystemClock
import android.view.View
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * The animated dusk sky behind the menus: gradient sky, twinkling stars,
 * a glowing crescent moon, drifting clouds, a town silhouette with
 * flickering windows, and fireflies. Everything is drawn in code.
 */
class SkyView(context: Context) : View(context) {

    /** 0..255 darkness laid over the whole scene (used behind panels and in the story). */
    var dim = 0
        set(v) { field = v; invalidate() }

    /** Background motion on/off (Settings > Gerakan latar). */
    var motion = true
        set(v) { field = v; last = 0L; invalidate() }

    /** Set false while the activity is paused so nothing animates off-screen. */
    var running = true
        set(v) { field = v; last = 0L; if (v) invalidate() }

    private var t = 0f
    private var last = 0L

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val skyPaint = Paint()

    /** The painted dusk (art/wall_senja); when missing, the sky is drawn in code. */
    private val art: android.graphics.Bitmap? = com.rudi.game.art.Art.bitmap(context, "wall_senja.jpg")
    private val artPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val artRect = RectF()
    private val shadePaint = Paint()

    private class Star(val x: Float, val y: Float, val r: Float, val phase: Float, val speed: Float, val base: Float)
    private class Cloud(val x: Float, val y: Float, val scale: Float, val speed: Float)
    private class Firefly(var x: Float, var y: Float, val phase: Float, val size: Float, val speed: Float)
    private class Window(val rect: RectF, val phase: Float, val lit: Boolean)

    private val stars = ArrayList<Star>()
    private val clouds = ArrayList<Cloud>()
    private val flies = ArrayList<Firefly>()
    private val windows = ArrayList<Window>()
    private val farHills = Path()
    private val town = Path()
    private val nearHills = Path()
    private val moon = Path()
    private var moonX = 0f
    private var moonY = 0f
    private var moonR = 0f

    private val puffShader = RadialGradient(0f, 0f, 1f, 0x55FFBEC8, 0x00FFBEC8, Shader.TileMode.CLAMP)
    private val flyShader = RadialGradient(0f, 0f, 1f, 0x70FFD282, 0x00FFD282, Shader.TileMode.CLAMP)
    private val moonGlow = RadialGradient(0f, 0f, 1f, 0x66FFDCC8, 0x00FFDCC8, Shader.TileMode.CLAMP)

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        build(w.toFloat(), h.toFloat())
    }

    private fun build(w: Float, h: Float) {
        val rnd = Random(7)
        shadePaint.shader = LinearGradient(0f, 0f, 0f, h,
            intArrayOf(0x8C0E0A24.toInt(), 0x330E0A24, 0x000E0A24, 0x260E0A24, 0xB30B0718.toInt()),
            floatArrayOf(0f, 0.3f, 0.5f, 0.62f, 1f), Shader.TileMode.CLAMP)
        skyPaint.shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(0xFF121034.toInt(), 0xFF3A2468.toInt(), 0xFFB05480.toInt(), 0xFFF4926E.toInt(), 0xFFFFC48C.toInt()),
            floatArrayOf(0f, 0.45f, 0.72f, 0.86f, 1f),
            Shader.TileMode.CLAMP,
        )
        val unit = w / 360f

        stars.clear()
        repeat(140) {
            stars += Star(
                rnd.nextFloat() * w, rnd.nextFloat() * h * 0.55f,
                (0.4f + rnd.nextFloat() * 1.1f) * unit,
                rnd.nextFloat() * 6.28f, 0.8f + rnd.nextFloat() * 2.2f,
                0.35f + rnd.nextFloat() * 0.6f,
            )
        }

        moonX = w * 0.76f; moonY = h * 0.10f; moonR = 32f * unit
        moon.reset()
        val full = Path().apply { addCircle(moonX, moonY, moonR, Path.Direction.CW) }
        val bite = Path().apply { addCircle(moonX + moonR * 0.42f, moonY - moonR * 0.22f, moonR, Path.Direction.CW) }
        moon.op(full, bite, Path.Op.DIFFERENCE)

        clouds.clear()
        clouds += Cloud(0.15f, 0.40f, 1.2f, 0.010f)
        clouds += Cloud(0.75f, 0.46f, 1.0f, 0.014f)
        clouds += Cloud(0.45f, 0.54f, 1.4f, 0.008f)
        clouds += Cloud(0.95f, 0.61f, 0.9f, 0.012f)

        // Far hills.
        farHills.reset()
        farHills.moveTo(0f, h)
        var x = 0f
        while (x <= w + 10f) {
            val y = h * 0.72f + 20f * unit * sin(x / (57f * unit)) + 10f * unit * sin(x / (18f * unit))
            farHills.lineTo(x, y); x += 6f * unit
        }
        farHills.lineTo(w, h); farHills.close()

        // Town silhouette with windows.
        town.reset(); windows.clear()
        val ground = h * 0.81f
        x = 0f
        while (x < w) {
            val bw = (14 + rnd.nextInt(24)) * unit
            val bh = (20 + rnd.nextInt(56)) * unit
            val top = ground - bh
            town.addRect(x, top, x + bw, h, Path.Direction.CW)
            if (rnd.nextFloat() < 0.3f) {
                town.moveTo(x, top); town.lineTo(x + bw / 2, top - 16 * unit); town.lineTo(x + bw, top); town.close()
            }
            var wy = top + 7 * unit
            while (wy < ground - 6 * unit) {
                var wx = x + 3 * unit
                while (wx < x + bw - 6 * unit) {
                    if (rnd.nextFloat() < 0.35f) {
                        windows += Window(RectF(wx, wy, wx + 3.4f * unit, wy + 4.6f * unit), rnd.nextFloat() * 6.28f, rnd.nextFloat() < 0.85f)
                    }
                    wx += 8.6f * unit
                }
                wy += 11f * unit
            }
            x += bw + rnd.nextInt(3) * unit
        }

        nearHills.reset()
        nearHills.moveTo(0f, h)
        x = 0f
        while (x <= w + 10f) {
            nearHills.lineTo(x, h * 0.86f + 13f * unit * sin(x / (40f * unit) + 1f)); x += 6f * unit
        }
        nearHills.lineTo(w, h); nearHills.close()

        flies.clear()
        repeat(28) {
            flies += Firefly(
                rnd.nextFloat() * w, h * 0.35f + rnd.nextFloat() * h * 0.65f,
                rnd.nextFloat() * 6.28f, (1.3f + rnd.nextFloat() * 1.6f) * unit, 6f + rnd.nextFloat() * 10f,
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        val now = SystemClock.uptimeMillis()
        val dt = if (last == 0L) 0f else ((now - last) / 1000f).coerceAtMost(0.05f)
        last = now
        val animating = motion && running
        if (animating) t += dt
        val unit = w / 360f

        val painting = art
        if (painting != null) {
            // The painted dusk over the town, breathing in and out very slowly, with shade at the top
            // for the title and at the bottom for the buttons. Fireflies and shooting stars stay.
            val zoom = 1.04f + 0.03f * sin(t * 0.12f)
            val sc = maxOf(w / painting.width, h / painting.height) * zoom
            val dw = painting.width * sc; val dh = painting.height * sc
            artRect.set((w - dw) / 2f, h - dh + (dh - h) * 0.15f, (w + dw) / 2f, h + (dh - h) * 0.15f)
            canvas.drawBitmap(painting, null, artRect, artPaint)
            canvas.drawRect(0f, 0f, w, h, shadePaint)
            drawShootingStar(canvas, w, h, unit, animating)
            drawFlies(canvas, w, h, unit, dt, animating)
            if (dim > 0) { paint.color = Color.argb(dim, 10, 6, 24); canvas.drawRect(0f, 0f, w, h, paint) }
            if (animating) postInvalidateOnAnimation()
            return
        }

        canvas.drawRect(0f, 0f, w, h, skyPaint)

        // Stars twinkle.
        paint.shader = null
        for (s in stars) {
            val a = s.base * (0.55f + 0.45f * sin(t * s.speed + s.phase))
            paint.color = Color.argb((a * 255).toInt().coerceIn(0, 255), 255, 255, 240)
            canvas.drawCircle(s.x, s.y, s.r, paint)
        }

        drawShootingStar(canvas, w, h, unit, animating)
        // Moon, clouds and town follow.
        drawSkyRest(canvas, w, h, unit, dt, animating)
    }

    private fun drawShootingStar(canvas: Canvas, w: Float, h: Float, unit: Float, animating: Boolean) {
        // A shooting star every few seconds.
        if (animating || t > 0f) {
            val cycle = 7f
            val k = (t % cycle) / 0.9f
            if (k < 1f) {
                val seed = (t / cycle).toInt()
                val sx = w * (0.15f + (seed * 37 % 50) / 100f); val sy = h * (0.05f + (seed * 13 % 20) / 100f)
                val len = w * 0.22f
                val hx = sx + len * k; val hy = sy + len * 0.45f * k
                paint.strokeWidth = 2.2f * unit / 2f
                paint.color = Color.argb((255 * (1 - k)).toInt(), 255, 250, 235)
                canvas.drawLine(hx - len * 0.25f, hy - len * 0.11f, hx, hy, paint)
            }
        }

    }

    private fun drawSkyRest(canvas: Canvas, w: Float, h: Float, unit: Float, dt: Float, animating: Boolean) {
        // Moon glow breathes slowly.
        val pulse = 1f + 0.06f * sin(t * 0.7f)
        drawGlow(canvas, moonGlow, moonX, moonY, moonR * 3.4f * pulse, moonR * 3.4f * pulse)
        paint.color = 0xFFFFF0DE.toInt()
        canvas.drawPath(moon, paint)

        // Clouds drift right and wrap around.
        for (c in clouds) {
            val span = w + 260f * unit
            val cx = ((c.x * w + t * c.speed * w) % span) - 130f * unit
            val cy = c.y * h
            for (k in 0 until 6) {
                val ox = (k - 2.5f) * 24f * unit * c.scale
                val oy = sin(k.toFloat()) * 4f * unit * c.scale
                drawGlow(canvas, puffShader, cx + ox, cy + oy, 46f * unit * c.scale, 18f * unit * c.scale)
            }
        }

        paint.color = 0xFF5C346C.toInt(); canvas.drawPath(farHills, paint)
        paint.color = 0xFF28183E.toInt(); canvas.drawPath(town, paint)
        for (win in windows) {
            if (!win.lit) continue
            val flicker = 0.75f + 0.25f * sin(t * 1.3f + win.phase * 3f)
            paint.color = Color.argb((230 * flicker).toInt(), 255, 200, 120)
            canvas.drawRect(win.rect, paint)
        }
        paint.color = 0xFF160E26.toInt(); canvas.drawPath(nearHills, paint)
        drawFlies(canvas, w, h, unit, dt, animating)

        if (dim > 0) {
            paint.color = Color.argb(dim, 10, 6, 24)
            canvas.drawRect(0f, 0f, w, h, paint)
        }

        if (animating) postInvalidateOnAnimation()
    }

    private fun drawFlies(canvas: Canvas, w: Float, h: Float, unit: Float, dt: Float, animating: Boolean) {
        // Fireflies wander and wrap.
        for (f in flies) {
            if (animating) {
                f.x += sin(t * 0.6f + f.phase) * f.speed * unit * dt
                f.y -= f.speed * 0.6f * unit * dt
                if (f.y < h * 0.3f) f.y = h + 10f
                if (f.x < -10f) f.x = w + 10f
                if (f.x > w + 10f) f.x = -10f
            }
            val glow = 0.5f + 0.5f * sin(t * 2.2f + f.phase)
            drawGlow(canvas, flyShader, f.x, f.y, f.size * (4f + 2f * glow), f.size * (4f + 2f * glow))
            paint.shader = null
            paint.color = Color.argb((140 + 110 * glow).toInt(), 255, 236, 170)
            canvas.drawCircle(f.x, f.y, f.size, paint)
        }
    }

    private fun drawGlow(canvas: Canvas, shader: Shader, x: Float, y: Float, rx: Float, ry: Float) {
        glowPaint.shader = shader
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(max(rx, 0.01f), max(ry, 0.01f))
        canvas.drawCircle(0f, 0f, 1f, glowPaint)
        canvas.restore()
    }
}
