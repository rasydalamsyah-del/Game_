package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import com.rudi.game.story.Slot
import kotlin.random.Random

/**
 * Draws a town location at a time of day and weather: the backdrop for
 * story scenes, the camera viewfinder and the photos in the gallery.
 */
class PlaceView(context: Context) : View(context) {
    var place = "rumah"; set(v) { field = v; invalidate() }
    var slot = Slot.SORE; set(v) { field = v; invalidate() }
    var rain = false; set(v) { field = v; invalidate() }
    var festival = false; set(v) { field = v; invalidate() }
    /** 0 = fill the view; otherwise height = width / ratio. */
    var ratio = 0f

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val r = RectF()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (ratio <= 0f) super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        else { val w = MeasureSpec.getSize(widthMeasureSpec); setMeasuredDimension(w, (w / ratio).toInt()) }
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        // Painted artwork for this place and time of day, when the game ships one.
        val art = if (!rain) com.rudi.game.art.Art.bitmap(context, "place_${place}_${slot.name.lowercase()}.png") else null
        if (art != null) {
            val scale = maxOf(w / art.width, h / art.height)
            val dw = art.width * scale; val dh = art.height * scale
            p.shader = null; p.alpha = 255
            r.set((w - dw) / 2, h - dh, (w + dw) / 2, h)
            c.drawBitmap(art, null, r, p)
            if (festival) lanterns(c, w, h, p, RectF(), r.left + dw * 0.73f, r.top + dh * 0.74f)
            return
        }
        paint(c, w, h, place, slot, rain, festival, p, path, r)
    }

    companion object {
        private fun skyColors(slot: Slot, rain: Boolean): IntArray = when {
            rain -> intArrayOf(0xFF4A5468.toInt(), 0xFF6B7488.toInt(), 0xFF8A90A0.toInt())
            slot == Slot.PAGI -> intArrayOf(0xFF8CC4EC.toInt(), 0xFFC9E3F2.toInt(), 0xFFFBE7CF.toInt())
            slot == Slot.SIANG -> intArrayOf(0xFF4FA3E0.toInt(), 0xFF8DC6EE.toInt(), 0xFFD8ECF7.toInt())
            slot == Slot.SORE -> intArrayOf(0xFF3A2468.toInt(), 0xFFB05480.toInt(), 0xFFF4926E.toInt())
            else -> intArrayOf(0xFF0B0A22.toInt(), 0xFF1D1846.toInt(), 0xFF3A2860.toInt())
        }

        private fun dark(slot: Slot) = slot == Slot.MALAM

        /** Paper lanterns rising over the hill on the festival night, keeping clear of the moon at ([mx], [my]). */
        fun lanterns(c: Canvas, w: Float, h: Float, p: Paint, r: RectF, mx: Float, my: Float) {
            val rnd = Random(7)
            var placed = 0; var tries = 0
            while (placed < 30 && tries++ < 200) {
                val lx = rnd.nextFloat() * w; val ly = h * (0.1f + rnd.nextFloat() * 0.55f); val s = w * (0.008f + rnd.nextFloat() * 0.012f)
                // Keep the full moon clear.
                val dx = lx - mx; val dy = ly - my
                if (dx * dx + dy * dy < (w * 0.13f) * (w * 0.13f)) continue
                placed++
                p.shader = RadialGradient(lx, ly, s * 4, 0x88FFB060.toInt(), 0x00FFB060, Shader.TileMode.CLAMP)
                c.drawCircle(lx, ly, s * 4, p); p.shader = null
                // A paper lantern: rounded body, darker rims top and bottom, a short string.
                p.color = 0x99FFE0A0.toInt(); c.drawLine(lx, ly + s * 1.3f, lx, ly + s * 2.1f, p)
                p.color = 0xFFFFC870.toInt(); r.set(lx - s, ly - s * 1.3f, lx + s, ly + s * 1.3f); c.drawRoundRect(r, s * 0.9f, s * 0.9f, p)
                p.color = 0xFFD9893A.toInt()
                c.drawRect(lx - s * 0.6f, ly - s * 1.35f, lx + s * 0.6f, ly - s * 1.05f, p)
                c.drawRect(lx - s * 0.6f, ly + s * 1.05f, lx + s * 0.6f, ly + s * 1.35f, p)
                p.color = 0x66FFF6DA; c.drawOval(lx - s * 0.45f, ly - s * 0.8f, lx + s * 0.15f, ly + s * 0.6f, p)
            }
        }

        /** Shared painter so photos and scenes look the same. */
        fun paint(c: Canvas, w: Float, h: Float, place: String, slot: Slot, rain: Boolean, festival: Boolean,
                  p: Paint, path: Path, r: RectF) {
            val sky = skyColors(slot, rain)
            val indoor = place in setOf("rumah", "kantor", "kafe")
            if (indoor) interior(c, w, h, place, slot, rain, sky, p, r)
            else exterior(c, w, h, place, slot, rain, festival, sky, p, path, r)
            if (rain) {
                p.shader = null; p.color = 0x55C8DCFF; p.strokeWidth = w / 300
                val rnd = Random(3)
                repeat(70) {
                    val x = rnd.nextFloat() * w; val y = rnd.nextFloat() * h
                    c.drawLine(x, y, x - w * 0.01f, y + h * 0.04f, p)
                }
            }
        }

        private fun exterior(c: Canvas, w: Float, h: Float, place: String, slot: Slot, rain: Boolean, festival: Boolean,
                             sky: IntArray, p: Paint, path: Path, r: RectF) {
            p.shader = LinearGradient(0f, 0f, 0f, h * 0.75f, sky, null, Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, w, h, p); p.shader = null
            val rnd = Random(place.hashCode())
            if (dark(slot) && !rain) {
                p.color = 0xCCFFFFF0.toInt()
                repeat(50) { c.drawCircle(rnd.nextFloat() * w, rnd.nextFloat() * h * 0.5f, w / 400 + rnd.nextFloat() * w / 300, p) }
                val full = festival
                p.color = 0xFFFFF0DE.toInt()
                if (full) c.drawCircle(w * 0.75f, h * 0.18f, w * 0.07f, p)
                else {
                    // A crescent cut out of the disc, so the sky behind shows through.
                    path.reset(); path.addCircle(w * 0.75f, h * 0.18f, w * 0.07f, Path.Direction.CW)
                    val bite = Path().apply { addCircle(w * 0.78f, h * 0.165f, w * 0.065f, Path.Direction.CW) }
                    path.op(bite, Path.Op.DIFFERENCE)
                    c.drawPath(path, p)
                }
            } else if (slot == Slot.SORE && !rain) {
                p.shader = RadialGradient(w * 0.3f, h * 0.6f, w * 0.5f, 0xAAFFC08A.toInt(), 0x00FFC08A, Shader.TileMode.CLAMP)
                c.drawCircle(w * 0.3f, h * 0.6f, w * 0.5f, p); p.shader = null
                p.color = 0xFFFFD8A8.toInt(); c.drawCircle(w * 0.3f, h * 0.6f, w * 0.06f, p)
            } else if (!rain) {
                p.color = 0xFFFFF4D0.toInt(); c.drawCircle(w * 0.8f, h * 0.15f, w * 0.06f, p)
            }
            val ink = if (dark(slot)) 0xFF140E26.toInt() else if (rain) 0xFF3C4254.toInt() else 0xFF2E2140.toInt()
            when (place) {
                "bukit" -> {
                    // Town lights far below, the hill, a bench and a tree.
                    p.color = (ink and 0x00FFFFFF) or 0x99000000.toInt()
                    var x = 0f
                    while (x < w) { val bh = h * (0.03f + rnd.nextFloat() * 0.06f); c.drawRect(x, h * 0.7f - bh, x + w * 0.04f, h * 0.72f, p); x += w * 0.045f }
                    if (dark(slot) || slot == Slot.SORE) {
                        p.color = 0xCCFFCC80.toInt()
                        repeat(40) { c.drawCircle(rnd.nextFloat() * w, h * (0.64f + rnd.nextFloat() * 0.07f), w / 260, p) }
                    }
                    path.reset(); path.moveTo(0f, h); path.lineTo(0f, h * 0.78f)
                    path.quadTo(w * 0.5f, h * 0.68f, w, h * 0.8f); path.lineTo(w, h); path.close()
                    p.color = ink; c.drawPath(path, p)
                    c.drawRect(w * 0.18f, h * 0.55f, w * 0.2f, h * 0.76f, p)
                    c.drawCircle(w * 0.19f, h * 0.52f, w * 0.1f, p); c.drawCircle(w * 0.12f, h * 0.56f, w * 0.07f, p); c.drawCircle(w * 0.26f, h * 0.57f, w * 0.07f, p)
                    c.drawRect(w * 0.55f, h * 0.73f, w * 0.75f, h * 0.745f, p)
                    c.drawRect(w * 0.57f, h * 0.745f, w * 0.58f, h * 0.77f, p); c.drawRect(w * 0.72f, h * 0.745f, w * 0.73f, h * 0.77f, p)
                    if (festival) {
                        lanterns(c, w, h, p, r, w * 0.75f, h * 0.18f)
                    }
                }
                "taman" -> {
                    p.color = ink
                    c.drawRect(0f, h * 0.78f, w, h, p)
                    for (i in 0 until 4) {
                        val tx = w * (0.08f + i * 0.28f)
                        c.drawRect(tx - w * 0.012f, h * 0.55f, tx + w * 0.012f, h * 0.8f, p)
                        c.drawCircle(tx, h * 0.5f, w * 0.09f, p); c.drawCircle(tx - w * 0.06f, h * 0.55f, w * 0.06f, p); c.drawCircle(tx + w * 0.06f, h * 0.55f, w * 0.06f, p)
                    }
                    // Futsal goal and lamp posts.
                    p.style = Paint.Style.STROKE; p.strokeWidth = w / 180; p.color = 0xCCFFFFFF.toInt()
                    c.drawRect(w * 0.4f, h * 0.7f, w * 0.6f, h * 0.8f, p)
                    p.style = Paint.Style.FILL; p.color = ink
                    for (lx in floatArrayOf(w * 0.25f, w * 0.78f)) {
                        c.drawRect(lx - w * 0.005f, h * 0.55f, lx + w * 0.005f, h * 0.8f, p)
                        if (dark(slot) || slot == Slot.SORE) {
                            p.shader = RadialGradient(lx, h * 0.55f, w * 0.12f, 0xAAFFD890.toInt(), 0x00FFD890, Shader.TileMode.CLAMP)
                            c.drawCircle(lx, h * 0.55f, w * 0.12f, p); p.shader = null; p.color = ink
                        }
                    }
                }
                "pasar" -> {
                    // Night market: a row of stalls under strings of coloured bulbs.
                    p.color = ink; c.drawRect(0f, h * 0.74f, w, h, p)
                    val colors = intArrayOf(0xFFE5484D.toInt(), 0xFFFFC870.toInt(), 0xFF46A0E6.toInt(), 0xFF7BC86C.toInt())
                    for (i in 0 until 4) {
                        val x0 = w * (0.02f + i * 0.25f); val x1 = x0 + w * 0.22f
                        p.color = (colors[i] and 0x00FFFFFF) or 0xCC000000.toInt()
                        path.reset(); path.moveTo(x0 - w * 0.01f, h * 0.56f); path.lineTo((x0 + x1) / 2, h * 0.5f); path.lineTo(x1 + w * 0.01f, h * 0.56f); path.close(); c.drawPath(path, p)
                        p.shader = LinearGradient(0f, h * 0.56f, 0f, h * 0.74f, 0xFF3A2A4A.toInt(), 0xFF1C1428.toInt(), Shader.TileMode.CLAMP)
                        c.drawRect(x0, h * 0.56f, x1, h * 0.74f, p); p.shader = null
                        // Warm light spilling out of each stall.
                        val cx = (x0 + x1) / 2
                        p.shader = RadialGradient(cx, h * 0.63f, w * 0.16f, 0x88FFC070.toInt(), 0x00FFC070, Shader.TileMode.CLAMP)
                        c.drawCircle(cx, h * 0.63f, w * 0.16f, p); p.shader = null
                        p.shader = LinearGradient(0f, h * 0.6f, 0f, h * 0.66f, 0xFFFFE2B0.toInt(), 0xFFE8A860.toInt(), Shader.TileMode.CLAMP)
                        c.drawRect(x0 + w * 0.02f, h * 0.6f, x1 - w * 0.02f, h * 0.66f, p); p.shader = null
                        // Goods on the counter.
                        for (k in 0 until 4) { p.color = colors[(i + k) % 4]; c.drawCircle(x0 + w * (0.04f + k * 0.045f), h * 0.655f, w * 0.012f, p) }
                        p.color = 0xFF5A3A2E.toInt(); c.drawRect(x0, h * 0.66f, x1, h * 0.68f, p)
                    }
                    p.style = Paint.Style.STROKE; p.strokeWidth = w / 260; p.color = 0x88FFFFFF.toInt()
                    path.reset(); path.moveTo(0f, h * 0.36f); path.quadTo(w * 0.5f, h * 0.48f, w, h * 0.36f); c.drawPath(path, p)
                    p.style = Paint.Style.FILL
                    for (k in 0..20) {
                        val tt = k / 20f; val bx = w * tt
                        val by = (1 - tt) * (1 - tt) * h * 0.36f + 2 * (1 - tt) * tt * h * 0.48f + tt * tt * h * 0.36f
                        val col = colors[k % 4]
                        p.shader = RadialGradient(bx, by + w * 0.012f, w * 0.04f, (col and 0x00FFFFFF) or 0x66000000, col and 0x00FFFFFF, Shader.TileMode.CLAMP)
                        c.drawCircle(bx, by + w * 0.012f, w * 0.04f, p); p.shader = null
                        p.color = col; c.drawCircle(bx, by + w * 0.012f, w * 0.011f, p)
                    }
                }
                else -> { // stasiun
                    p.color = ink
                    c.drawRect(0f, h * 0.72f, w, h, p)
                    c.drawRect(w * 0.05f, h * 0.35f, w * 0.95f, h * 0.4f, p)
                    for (i in 0..4) c.drawRect(w * (0.08f + i * 0.21f), h * 0.4f, w * (0.1f + i * 0.21f), h * 0.72f, p)
                    p.color = 0xFF8A8FA0.toInt(); c.drawRect(0f, h * 0.8f, w, h * 0.81f, p); c.drawRect(0f, h * 0.86f, w, h * 0.87f, p)
                    p.color = 0xFFFFC870.toInt(); r.set(w * 0.4f, h * 0.43f, w * 0.6f, h * 0.48f); c.drawRoundRect(r, 6f, 6f, p)
                    p.color = ink; p.textSize = h * 0.035f; p.textAlign = Paint.Align.CENTER
                    c.drawText("SENJA", w * 0.5f, h * 0.465f, p); p.textAlign = Paint.Align.LEFT
                }
            }
        }

        private fun interior(c: Canvas, w: Float, h: Float, place: String, slot: Slot, rain: Boolean, sky: IntArray, p: Paint, r: RectF) {
            val (wall, floor, accent) = when (place) {
                "kantor" -> Triple(0xFFD9DEE6.toInt(), 0xFF8C93A3.toInt(), 0xFF5A78C8.toInt())
                "kafe" -> Triple(0xFF5A3A2E.toInt(), 0xFF3A251E.toInt(), 0xFFFFC870.toInt())
                else -> Triple(0xFFE8D8C8.toInt(), 0xFF9C7A62.toInt(), 0xFFEC628C.toInt())
            }
            val dim = if (dark(slot)) 0.55f else 1f
            fun shade(col: Int): Int {
                val a = col ushr 24; val rr = ((col shr 16) and 255) * dim; val g = ((col shr 8) and 255) * dim; val b = (col and 255) * dim
                return (a shl 24) or (rr.toInt() shl 16) or (g.toInt() shl 8) or b.toInt()
            }
            p.shader = null
            p.color = shade(wall); c.drawRect(0f, 0f, w, h, p)
            p.color = shade(floor); c.drawRect(0f, h * 0.76f, w, h, p)
            // Window with the sky outside.
            r.set(w * 0.52f, h * 0.12f, w * 0.92f, h * 0.5f)
            p.shader = LinearGradient(0f, r.top, 0f, r.bottom, sky, null, Shader.TileMode.CLAMP)
            c.drawRect(r, p); p.shader = null
            if (rain) { p.color = 0x55C8DCFF; repeat(12) { i -> c.drawLine(r.left + i * r.width() / 12, r.top, r.left + i * r.width() / 12 - 6, r.bottom, p) } }
            p.color = shade(0xFFFFFFFF.toInt()); p.strokeWidth = w / 120
            c.drawLine(r.centerX(), r.top, r.centerX(), r.bottom, p); c.drawLine(r.left, r.centerY(), r.right, r.centerY(), p)
            p.style = Paint.Style.STROKE; c.drawRect(r, p); p.style = Paint.Style.FILL
            when (place) {
                "kantor" -> {
                    p.color = shade(0xFF6E5A4E.toInt()); c.drawRect(w * 0.06f, h * 0.6f, w * 0.48f, h * 0.64f, p)
                    p.color = shade(0xFF2A2A34.toInt()); r.set(w * 0.14f, h * 0.42f, w * 0.38f, h * 0.58f); c.drawRoundRect(r, 8f, 8f, p)
                    p.color = shade(accent); r.set(w * 0.16f, h * 0.44f, w * 0.36f, h * 0.56f); c.drawRect(r, p)
                    p.color = shade(0xFF6E5A4E.toInt()); c.drawRect(w * 0.08f, h * 0.64f, w * 0.1f, h * 0.76f, p); c.drawRect(w * 0.44f, h * 0.64f, w * 0.46f, h * 0.76f, p)
                }
                "kafe" -> {
                    for (i in 0 until 3) {
                        val lx = w * (0.15f + i * 0.3f)
                        p.color = 0xFF2A1A14.toInt(); c.drawLine(lx, 0f, lx, h * 0.18f, p)
                        p.shader = RadialGradient(lx, h * 0.2f, w * 0.16f, 0xAAFFC870.toInt(), 0x00FFC870, Shader.TileMode.CLAMP)
                        c.drawCircle(lx, h * 0.2f, w * 0.16f, p); p.shader = null
                        p.color = accent; c.drawCircle(lx, h * 0.2f, w * 0.025f, p)
                    }
                    p.color = shade(0xFF7A4E3A.toInt()); c.drawRect(0f, h * 0.6f, w * 0.45f, h * 0.76f, p)
                    p.color = shade(0xFFF2E6D8.toInt()); c.drawCircle(w * 0.2f, h * 0.585f, w * 0.03f, p); c.drawCircle(w * 0.32f, h * 0.585f, w * 0.03f, p)
                }
                else -> {
                    p.color = shade(0xFF7A5C4A.toInt()); c.drawRect(w * 0.04f, h * 0.62f, w * 0.46f, h * 0.76f, p)
                    p.color = shade(0xFFF6EEE4.toInt()); c.drawRect(w * 0.06f, h * 0.58f, w * 0.44f, h * 0.63f, p)
                    p.color = shade(accent); c.drawRect(w * 0.08f, h * 0.55f, w * 0.18f, h * 0.6f, p)
                    // A desk lamp glows at night.
                    if (dark(slot)) {
                        p.shader = RadialGradient(w * 0.85f, h * 0.65f, w * 0.25f, 0x88FFD890.toInt(), 0x00FFD890, Shader.TileMode.CLAMP)
                        c.drawCircle(w * 0.85f, h * 0.65f, w * 0.25f, p); p.shader = null
                    }
                    p.color = shade(0xFF5A463A.toInt()); c.drawRect(w * 0.7f, h * 0.66f, w * 0.98f, h * 0.7f, p)
                }
            }
            p.shader = null
            val vignette = RadialGradient(w / 2, h / 2, w, 0x00000000, 0x66000000, Shader.TileMode.CLAMP)
            p.shader = vignette; c.drawRect(0f, 0f, w, h, p); p.shader = null
        }
    }
}
