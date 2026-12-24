package com.rudi.game.phone

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import com.rudi.game.story.Slot
import kotlin.math.cos
import kotlin.math.sin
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
    /**
     * How far (a part of the height) the painting's bottom is raised. A scene raises it so the horizon
     * and the town sit above the story box instead of behind it (Bukit Senja showed only sky).
     */
    var lift = 0f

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
        // On a rainy day the painting is still used, greyed and with rain over it (a dry sunset would contradict the story).
        val found = com.rudi.game.art.Art.place(context, place, slot.name.lowercase())
        val art = found?.first
        if (art != null) {
            val scale = maxOf(w / art.width, h / art.height)
            val dw = art.width * scale; val dh = art.height * scale
            p.shader = null; p.alpha = 255
            val bottom = h * (1f - lift)
            r.set((w - dw) / 2, bottom - dh, (w + dw) / 2, bottom)
            drawArt(c, this, art, found.second, place, slot, rain, w, h, r, p)
            if (lift > 0f) {
                // Under the raised painting: its last row stretched down, then darkened, behind the story box.
                p.shader = null
                val src = android.graphics.Rect(0, art.height - 2, art.width, art.height)
                c.drawBitmap(art, src, RectF(r.left, bottom, r.right, h), p)
                p.shader = LinearGradient(0f, bottom - h * 0.04f, 0f, h, 0x00000000, 0xE6000000.toInt(), Shader.TileMode.CLAMP)
                c.drawRect(0f, bottom - h * 0.04f, w, h, p); p.shader = null
            }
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
            // Rooms of a scene, not places on the map: the campus hall and the defence room.
            if (place in ROOMS) { room(c, w, h, place, slot, p, r); return }
            val indoor = place in setOf("rumah", "kantor", "kafe")
            if (indoor) interior(c, w, h, place, slot, rain, sky, p, r)
            else exterior(c, w, h, place, slot, rain, festival, sky, p, path, r)
            if (rain) rainOver(c, w, h, p)
        }

        /**
         * Draw a place painting into [r] with the light of [slot]: a whole-day (dusk) painting gets its
         * daytime look in the morning and at noon, and is darkened at night. Rain greys it, falling
         * outdoors and running down the window glass indoors.
         */
        fun drawArt(c: Canvas, view: View, art: Bitmap, wholeDay: Boolean, place: String, slot: Slot, rain: Boolean,
                    w: Float, h: Float, r: RectF, p: Paint) {
            val slotName = slot.name.lowercase()
            val day = wholeDay && !rain && (slot == Slot.PAGI || slot == Slot.SIANG)
            // A part of the day with a painted colour table uses it (it carries its own wash); else the built-in look.
            val hasTable = wholeDay && !rain && com.rudi.game.art.Art.table(view.context, slotName) != null
            // Android 13 and later: the table is applied on the GPU while drawing, nothing to wait for.
            if (hasTable && android.os.Build.VERSION.SDK_INT >= 33) {
                val base = if (day) com.rudi.game.art.Art.daylight(art, view) else art
                val strip = com.rudi.game.art.Art.tableStrip(view.context, slotName)
                if (base != null && strip != null) {
                    p.colorFilter = null; p.alpha = 255
                    p.shader = com.rudi.game.art.GpuGrade.shader(base, strip, r)
                    c.drawRect(r, p); p.shader = null
                    return
                }
            }
            val painted = if (hasTable && android.os.Build.VERSION.SDK_INT < 33) com.rudi.game.art.Art.painted(art, slotName, view) else null
            val graded = painted ?: if (day && !hasTable) com.rudi.game.art.Art.daylight(art, view) else null
            p.shader = null; p.alpha = 255
            // Rain takes the colour out of the sky: a dusk painting's orange window or horizon would read as dry.
            if (rain) p.colorFilter = android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix().apply { setSaturation(0.25f) })
            c.drawBitmap(graded ?: art, null, r, p)
            p.colorFilter = null
            when {
                rain && place in com.rudi.game.art.Art.indoor -> {
                    c.drawColor(0x4A2C3446)
                    // A cool grey over the upper part, where the windows are, so the sky outside reads as rain.
                    p.shader = android.graphics.LinearGradient(0f, 0f, 0f, h * 0.65f, 0x7A55627A, 0x0055627A, android.graphics.Shader.TileMode.CLAMP)
                    c.drawRect(0f, 0f, w, h * 0.65f, p); p.shader = null
                    rainOnGlass(c, w, h, p)
                }
                rain -> { c.drawColor(0x8C2C3446.toInt()); rainOver(c, w, h, p) }
                painted != null -> {}
                wholeDay && graded == null -> com.rudi.game.art.Art.placeTint(slotName).let { if (it != 0) c.drawColor(it) }
                wholeDay && slotName == "malam" -> c.drawColor(com.rudi.game.art.Art.placeTint(slotName))
            }
        }

        /** Backdrops a scene names for itself (Content.backdrop): the campus hall, and the room for seminars and the defence. */
        val ROOMS = setOf("aula", "aula_wisuda", "ruang_sidang")

        private fun room(c: Canvas, w: Float, h: Float, place: String, slot: Slot, p: Paint, r: RectF) {
            val dim = if (dark(slot)) 0.7f else 1f
            fun shade(col: Int): Int = mixColor(col, 0xFF000000.toInt(), 1f - dim)
            p.shader = null; p.style = Paint.Style.FILL
            if (place == "ruang_sidang") {
                // A small seminar room: pale walls, a long table with three chairs for the examiners, a screen with the title slide.
                p.color = shade(0xFFE4E6EA.toInt()); c.drawRect(0f, 0f, w, h, p)
                p.color = shade(0xFF9AA0AA.toInt()); c.drawRect(0f, h * 0.7f, w, h, p)
                p.color = shade(0xFFC9CDD4.toInt()); c.drawRect(0f, h * 0.68f, w, h * 0.7f, p)
                // Window with blinds, cool morning light.
                r.set(w * 0.06f, h * 0.19f, w * 0.34f, h * 0.5f)
                p.shader = LinearGradient(0f, r.top, 0f, r.bottom, skyColors(slot, false), null, Shader.TileMode.CLAMP); c.drawRect(r, p); p.shader = null
                p.color = shade(0xCCF2F2F2.toInt()); var y = r.top; while (y < r.bottom) { c.drawRect(r.left, y, r.right, y + h * 0.008f, p); y += h * 0.02f }
                // The screen: a title slide, below the scene's title chip at the top left.
                p.color = shade(0xFF2A2E38.toInt()); c.drawRect(w * 0.42f, h * 0.18f, w * 0.94f, h * 0.19f, p)
                p.color = shade(0xFFFAFAFA.toInt()); r.set(w * 0.44f, h * 0.19f, w * 0.92f, h * 0.46f); c.drawRect(r, p)
                p.color = shade(0xFF3A5A9A.toInt()); c.drawRect(w * 0.48f, h * 0.235f, w * 0.88f, h * 0.255f, p)
                p.color = shade(0xFFB8BEC8.toInt()); for (i in 0 until 4) c.drawRect(w * 0.48f, h * (0.3f + i * 0.035f), w * (0.84f - i * 0.06f), h * (0.312f + i * 0.035f), p)
                // The examiners' table, with water bottles and papers.
                p.color = shade(0xFF6B4E3C.toInt()); c.drawRect(w * 0.08f, h * 0.56f, w * 0.92f, h * 0.6f, p)
                p.color = shade(0xFF4A3628.toInt()); c.drawRect(w * 0.08f, h * 0.6f, w * 0.92f, h * 0.68f, p)
                for (i in 0 until 3) {
                    val cx = w * (0.24f + i * 0.26f)
                    p.color = shade(0xFF2E3440.toInt()); r.set(cx - w * 0.06f, h * 0.47f, cx + w * 0.06f, h * 0.56f); c.drawRoundRect(r, w * 0.02f, w * 0.02f, p)
                    p.color = shade(0xFFF7F7F2.toInt()); c.drawRect(cx - w * 0.05f, h * 0.548f, cx + w * 0.02f, h * 0.558f, p)
                    p.color = shade(0xCC8FC4E8.toInt()); c.drawRect(cx + w * 0.035f, h * 0.525f, cx + w * 0.05f, h * 0.558f, p)
                }
            } else {
                val toga = place == "aula_wisuda"
                // The hall: warm wooden walls, a stage with a deep red curtain and the university banner, ceiling lamps.
                p.shader = LinearGradient(0f, 0f, 0f, h * 0.7f, shade(0xFF7A5238.toInt()), shade(0xFFB88A5E.toInt()), Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w, h, p); p.shader = null
                // Wall panels.
                p.color = shade(0x22000000); for (i in 0..6) c.drawRect(w * (i / 6f) - w * 0.004f, 0f, w * (i / 6f) + w * 0.004f, h * 0.5f, p)
                // Curtain and valance.
                r.set(w * 0.1f, h * 0.1f, w * 0.9f, h * 0.44f)
                p.shader = LinearGradient(r.left, 0f, r.right, 0f, intArrayOf(shade(0xFF5A0E1A.toInt()), shade(0xFF9A1E2E.toInt()), shade(0xFF5A0E1A.toInt()), shade(0xFF9A1E2E.toInt()), shade(0xFF5A0E1A.toInt())), null, Shader.TileMode.CLAMP)
                c.drawRect(r, p); p.shader = null
                p.color = shade(0x33000000); for (i in 1 until 16) c.drawRect(r.left + r.width() * i / 16f - w * 0.003f, r.top, r.left + r.width() * i / 16f + w * 0.003f, r.bottom, p)
                p.color = shade(0xFF6E1422.toInt()); c.drawRect(w * 0.08f, h * 0.08f, w * 0.92f, h * 0.13f, p)
                p.color = shade(0xFFD9A441.toInt()); c.drawRect(w * 0.08f, h * 0.128f, w * 0.92f, h * 0.134f, p)
                // Banner over the curtain.
                p.color = shade(0xFF16305A.toInt()); r.set(w * 0.2f, h * 0.16f, w * 0.8f, h * 0.25f); c.drawRect(r, p)
                p.color = shade(0xFFD9A441.toInt()); p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.DEFAULT_BOLD
                p.textSize = w * 0.045f; c.drawText(if (toga) "WISUDA SARJANA" else "YUDISIUM", w / 2, h * 0.198f, p)
                p.textSize = w * 0.026f; p.typeface = Typeface.DEFAULT; c.drawText("UNIVERSITAS SENJA", w / 2, h * 0.232f, p)
                p.textAlign = Paint.Align.LEFT
                // The stage and a lectern with flowers.
                p.color = shade(0xFF4A2E1E.toInt()); c.drawRect(w * 0.04f, h * 0.44f, w * 0.96f, h * 0.5f, p)
                p.color = shade(0xFF6B4430.toInt()); c.drawRect(w * 0.04f, h * 0.43f, w * 0.96f, h * 0.445f, p)
                p.color = shade(0xFF5A3A26.toInt()); r.set(w * 0.44f, h * 0.33f, w * 0.56f, h * 0.43f); c.drawRect(r, p)
                p.color = shade(0xFFD9A441.toInt()); c.drawCircle(w / 2, h * 0.37f, w * 0.018f, p)
                for ((fx, col) in listOf(0.12f to 0xFFF2F2F2.toInt(), 0.16f to 0xFFE8C05A.toInt(), 0.84f to 0xFFF2F2F2.toInt(), 0.88f to 0xFFE8C05A.toInt())) {
                    p.color = shade(0xFF3F6B3A.toInt()); c.drawRect(w * fx - w * 0.012f, h * 0.39f, w * fx + w * 0.012f, h * 0.43f, p)
                    p.color = shade(col); c.drawCircle(w * fx, h * 0.385f, w * 0.028f, p)
                }
                // Lamps hanging from the ceiling, lit.
                for (i in 0 until 4) {
                    val lx = w * (0.14f + i * 0.24f)
                    p.color = shade(0xFF2A1A12.toInt()); c.drawRect(lx - 1f, 0f, lx + 1f, h * 0.04f, p)
                    p.shader = RadialGradient(lx, h * 0.05f, w * 0.12f, 0x88FFE2A8.toInt(), 0x00FFE2A8, Shader.TileMode.CLAMP); c.drawCircle(lx, h * 0.05f, w * 0.12f, p); p.shader = null
                    p.color = 0xFFFFF2D0.toInt(); c.drawCircle(lx, h * 0.05f, w * 0.014f, p)
                }
                // The floor and rows of seated people from behind, the nearest rows larger.
                p.color = shade(0xFF8A6A4E.toInt()); c.drawRect(0f, h * 0.5f, w, h, p)
                val rnd = Random(11)
                val hair = intArrayOf(0xFF1E1612.toInt(), 0xFF2A1E18.toInt(), 0xFF151010.toInt(), 0xFF3A2A20.toInt())
                val shirts = intArrayOf(0xFFF4F4F0.toInt(), 0xFFE8ECF2.toInt(), 0xFFF0E8DC.toInt(), 0xFF2E3A5A.toInt())
                for (row in 0 until 5) {
                    val y = h * (0.56f + row * 0.065f); val s = w * (0.03f + row * 0.008f)
                    val n = 9 - row; val gap = w / n
                    // Chair backs.
                    p.color = shade(0xFF3A2A22.toInt()); c.drawRect(0f, y + s * 1.6f, w, y + s * 2.2f, p)
                    for (i in 0 until n) {
                        val x = gap * (i + 0.5f) + (rnd.nextFloat() - 0.5f) * gap * 0.2f
                        p.color = shade(if (toga) 0xFF15151C.toInt() else shirts[rnd.nextInt(shirts.size)])
                        r.set(x - s * 1.3f, y + s * 0.6f, x + s * 1.3f, y + s * 2.6f); c.drawRoundRect(r, s, s, p)
                        p.color = shade(hair[rnd.nextInt(hair.size)]); c.drawCircle(x, y, s * 0.8f, p)
                        if (toga) {
                            // A mortarboard: a flat square seen at an angle, and its gold tassel.
                            p.color = shade(0xFF0C0C12.toInt())
                            val path = Path(); path.moveTo(x - s * 1.25f, y - s * 0.55f); path.lineTo(x, y - s * 0.95f); path.lineTo(x + s * 1.25f, y - s * 0.55f); path.lineTo(x, y - s * 0.15f); path.close()
                            c.drawPath(path, p)
                            p.color = shade(0xFFD9A441.toInt()); c.drawRect(x + s * 0.5f, y - s * 0.55f, x + s * 0.58f, y + s * 0.2f, p)
                        }
                    }
                }
            }
            p.shader = RadialGradient(w / 2, h / 2, w, 0x00000000, 0x55000000, Shader.TileMode.CLAMP); c.drawRect(0f, 0f, w, h, p); p.shader = null
        }

        private fun mixColor(a: Int, b: Int, t: Float): Int {
            fun ch(sh: Int) = (((a shr sh) and 255) * (1 - t) + ((b shr sh) and 255) * t).toInt().coerceIn(0, 255) shl sh
            return (a and 0xFF000000.toInt()) or ch(16) or ch(8) or ch(0)
        }

        /** Rain seen from inside: drops beaded on the window glass, a few running down, in the upper part. */
        fun rainOnGlass(c: Canvas, w: Float, h: Float, p: Paint) {
            p.shader = null; p.style = Paint.Style.FILL
            val rnd = Random(11)
            repeat(55) {
                val x = rnd.nextFloat() * w; val y = rnd.nextFloat() * h * 0.62f
                val rad = w * (0.004f + rnd.nextFloat() * 0.007f)
                if (rnd.nextFloat() < 0.35f) {
                    p.color = 0x2EDCE8FF; p.strokeWidth = rad * 0.7f
                    c.drawLine(x, y, x + rad * 0.3f, y + rad * (4f + rnd.nextFloat() * 8f), p)
                }
                p.color = 0x45DCE8FF; c.drawCircle(x, y, rad, p)
                p.color = 0x99FFFFFF.toInt(); c.drawCircle(x - rad * 0.35f, y - rad * 0.35f, rad * 0.28f, p)
            }
        }

        /** Slanted rain streaks over the whole picture. */
        fun rainOver(c: Canvas, w: Float, h: Float, p: Paint) {
            p.shader = null; p.color = 0x55C8DCFF; p.strokeWidth = w / 300
            val rnd = Random(3)
            repeat(70) {
                val x = rnd.nextFloat() * w; val y = rnd.nextFloat() * h
                c.drawLine(x, y, x - w * 0.01f, y + h * 0.04f, p)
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
                "pantai", "masjid", "gereja", "rumah_sakit", "sekolah", "bioskop", "gym", "mall",
                "warung", "minimarket", "toko_bunga", "lapangan" ->
                    Brush(c, w, h, slot, rain, ink, sky, p, path, r).paint(place)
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
                    // Two cups of coffee on the counter: saucer, cup, handle and a curl of steam.
                    for (cx in floatArrayOf(w * 0.2f, w * 0.32f)) {
                        val cw = w * 0.05f; val top = h * 0.555f; val bottom = h * 0.598f
                        p.color = shade(0xFFE8D6C2.toInt()); r.set(cx - cw * 0.9f, bottom - h * 0.004f, cx + cw * 0.9f, bottom + h * 0.006f); c.drawOval(r, p)
                        p.color = shade(0xFFF7EDE2.toInt()); r.set(cx - cw / 2, top, cx + cw / 2, bottom); c.drawRoundRect(r, cw * 0.18f, cw * 0.18f, p)
                        p.color = shade(0xFF6B3E2A.toInt()); r.set(cx - cw / 2 + cw * 0.08f, top, cx + cw / 2 - cw * 0.08f, top + h * 0.006f); c.drawRect(r, p)
                        p.style = Paint.Style.STROKE; p.strokeWidth = w / 160; p.color = shade(0xFFF7EDE2.toInt())
                        r.set(cx + cw / 2 - cw * 0.05f, top + h * 0.008f, cx + cw / 2 + cw * 0.3f, top + h * 0.028f); c.drawArc(r, -90f, 180f, false, p)
                        p.color = 0x66FFFFFF; p.strokeWidth = w / 220
                        val steam = Path(); steam.moveTo(cx, top - h * 0.004f)
                        steam.cubicTo(cx - cw * 0.3f, top - h * 0.015f, cx + cw * 0.3f, top - h * 0.025f, cx, top - h * 0.04f)
                        c.drawPath(steam, p); p.style = Paint.Style.FILL
                    }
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

/**
 * Paints the town's newer places in the same flat, warm style as the park
 * and the station: dark silhouettes against the sky, faces a shade lighter,
 * a few warm colours, and lamplight once the sun goes down. Coordinates are
 * fractions of the picture; sizes are fractions of its width.
 */
private class Brush(
    val c: Canvas, val w: Float, val h: Float, val slot: Slot, val rain: Boolean,
    val ink: Int, val sky: IntArray, val p: Paint, val path: Path, val r: RectF,
) {
    val night = slot == Slot.MALAM
    /** Lamps are on from late afternoon, and on grey rainy days. */
    val lit = night || slot == Slot.SORE || rain
    /** Building faces: a little lighter than the silhouettes. */
    val face = mix(ink, sky[2], if (night) 0.14f else 0.3f)
    val face2 = mix(ink, sky[2], if (night) 0.07f else 0.16f)
    /** Window glass: warm lamplight after dark, the sky by day. */
    val window = if (lit) 0xFFFFD27A.toInt() else mix(sky[1], 0xFFFFFFFF.toInt(), 0.35f)
    /** Window glass in a light wall: darker by day so it still shows. */
    val glass = if (lit) window else mix(sky[0], 0xFF2E4A6A.toInt(), 0.4f)
    val white = 0xFFFFFFFF.toInt()
    private val rnd = Random(17)

    fun paint(place: String) {
        p.shader = null; p.style = Paint.Style.FILL; p.textAlign = Paint.Align.LEFT
        when (place) {
            "pantai" -> beach()
            "masjid" -> mosque()
            "gereja" -> church()
            "rumah_sakit" -> hospital()
            "sekolah" -> school()
            "bioskop" -> cinema()
            "gym" -> gym()
            "mall" -> mall()
            "warung" -> warung()
            "minimarket" -> minimarket()
            "toko_bunga" -> florist()
            "lapangan" -> field()
        }
        p.shader = null; p.style = Paint.Style.FILL; p.textAlign = Paint.Align.LEFT; p.typeface = null
    }

    // ------------------------------------------------------------- helpers

    /** A colour dimmed for the time of day. */
    fun tone(col: Int): Int = scale(col, when { night -> 0.55f; rain -> 0.75f; slot == Slot.SORE -> 0.86f; else -> 1f })

    fun rect(x0: Float, y0: Float, x1: Float, y1: Float, col: Int) {
        p.shader = null; p.style = Paint.Style.FILL; p.color = col; c.drawRect(x0 * w, y0 * h, x1 * w, y1 * h, p)
    }
    fun round(x0: Float, y0: Float, x1: Float, y1: Float, rad: Float, col: Int) {
        p.shader = null; p.style = Paint.Style.FILL; p.color = col
        r.set(x0 * w, y0 * h, x1 * w, y1 * h); c.drawRoundRect(r, rad * w, rad * w, p)
    }
    fun circle(x: Float, y: Float, rad: Float, col: Int) {
        p.shader = null; p.style = Paint.Style.FILL; p.color = col; c.drawCircle(x * w, y * h, rad * w, p)
    }
    /** The top half of a circle sitting on (x, y). */
    fun dome(x: Float, y: Float, rad: Float, col: Int) {
        p.shader = null; p.style = Paint.Style.FILL; p.color = col
        r.set(x * w - rad * w, y * h - rad * w, x * w + rad * w, y * h + rad * w); c.drawArc(r, 180f, 180f, true, p)
    }
    /** An arched opening: a rectangle with a round top. */
    fun arch(x0: Float, y0: Float, x1: Float, y1: Float, col: Int) {
        val rad = (x1 - x0) / 2
        dome((x0 + x1) / 2, y0 + rad * w / h, rad, col)
        rect(x0, y0 + rad * w / h, x1, y1, col)
    }
    fun poly(col: Int, vararg pts: Float) {
        p.shader = null; p.style = Paint.Style.FILL; p.color = col
        path.reset(); path.moveTo(pts[0] * w, pts[1] * h)
        var i = 2
        while (i + 1 < pts.size) { path.lineTo(pts[i] * w, pts[i + 1] * h); i += 2 }
        path.close(); c.drawPath(path, p)
    }
    fun line(x0: Float, y0: Float, x1: Float, y1: Float, width: Float, col: Int) {
        p.shader = null; p.style = Paint.Style.STROKE; p.strokeWidth = width * w; p.strokeCap = Paint.Cap.ROUND; p.color = col
        c.drawLine(x0 * w, y0 * h, x1 * w, y1 * h, p)
        p.style = Paint.Style.FILL; p.strokeCap = Paint.Cap.BUTT
    }
    fun glow(x: Float, y: Float, rad: Float, col: Int, alpha: Int = 0xAA) {
        val rgb = col and 0x00FFFFFF
        p.shader = RadialGradient(x * w, y * h, rad * w, rgb or (alpha shl 24), rgb, Shader.TileMode.CLAMP)
        c.drawCircle(x * w, y * h, rad * w, p); p.shader = null
    }
    fun text(s: String, x: Float, y: Float, size: Float, col: Int) {
        p.shader = null; p.style = Paint.Style.FILL; p.color = col; p.textSize = size * w
        p.typeface = Typeface.DEFAULT_BOLD; p.textAlign = Paint.Align.CENTER
        c.drawText(s, x * w, y * h + p.textSize * 0.35f, p)
        p.textAlign = Paint.Align.LEFT; p.typeface = null
    }
    fun ground(y: Float) = rect(0f, y, 1f, 1f, ink)
    /** A round tree like the ones in the park. */
    fun tree(x: Float, base: Float, s: Float) {
        rect(x - s * 0.13f, base - s * 2.2f * w / h, x + s * 0.13f, base, ink)
        val top = base - s * 2.4f * w / h
        circle(x, top, s, ink); circle(x - s * 0.65f, top + s * 0.5f * w / h, s * 0.7f, ink); circle(x + s * 0.65f, top + s * 0.5f * w / h, s * 0.7f, ink)
    }
    /** A grid of windows; after dark a few stay unlit. */
    fun windows(x0: Float, y0: Float, x1: Float, y1: Float, cols: Int, rows: Int, gap: Float, pane: Int = window) {
        val cw = (x1 - x0 - gap * (cols - 1)) / cols
        val rh = (y1 - y0 - gap * w / h * (rows - 1)) / rows
        for (i in 0 until cols) for (j in 0 until rows) {
            val on = !lit || rnd.nextFloat() < 0.75f
            val wx = x0 + i * (cw + gap); val wy = y0 + j * (rh + gap * w / h)
            rect(wx, wy, wx + cw, wy + rh, if (on) pane else face2)
        }
    }

    // -------------------------------------------------------------- places

    private fun beach() {
        val (top, bottom) = when {
            rain -> 0xFF4E5C70 to 0xFF6A7890
            night -> 0xFF0E1838 to 0xFF1E2C5C
            slot == Slot.SORE -> 0xFF5A3A78 to 0xFFE0906E
            slot == Slot.SIANG -> 0xFF2A80C4 to 0xFF72C4E8
            else -> 0xFF4896CE to 0xFFA2D6EE
        }
        p.shader = LinearGradient(0f, h * 0.6f, 0f, h * 0.8f, top.toInt(), bottom.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, h * 0.6f, w, h * 0.82f, p); p.shader = null
        // The sun or the moon laid across the water.
        if (!rain && (slot == Slot.SORE || night)) {
            val sx = if (night) 0.75f else 0.3f
            val col = if (night) 0x66FFF0DE else 0x99FFD8A8.toInt()
            for (i in 0 until 7) { val half = 0.07f - i * 0.008f; rect(sx - half, 0.61f + i * 0.026f, sx + half, 0.618f + i * 0.026f, col) }
        }
        // Small waves and a boat on the horizon.
        for (i in 0 until 12) {
            val x = rnd.nextFloat(); val y = 0.63f + rnd.nextFloat() * 0.15f
            line(x, y, x + 0.04f, y, 0.004f, 0x55FFFFFF)
        }
        poly(ink, 0.6f, 0.6f, 0.68f, 0.6f, 0.665f, 0.612f, 0.615f, 0.612f)
        poly(ink, 0.64f, 0.598f, 0.64f, 0.55f, 0.665f, 0.598f)
        // Sand, wet near the water, with a line of foam.
        val wet = tone(0xFFD6B27E.toInt()); val sand = tone(0xFFEFD29C.toInt())
        path.reset(); path.moveTo(0f, h * 0.8f)
        path.quadTo(w * 0.25f, h * 0.77f, w * 0.5f, h * 0.795f); path.quadTo(w * 0.75f, h * 0.82f, w, h * 0.785f)
        path.lineTo(w, h); path.lineTo(0f, h); path.close()
        p.color = wet; c.drawPath(path, p)
        path.reset(); path.moveTo(0f, h * 0.835f)
        path.quadTo(w * 0.3f, h * 0.81f, w * 0.55f, h * 0.83f); path.quadTo(w * 0.8f, h * 0.85f, w, h * 0.82f)
        path.lineTo(w, h); path.lineTo(0f, h); path.close()
        p.color = sand; c.drawPath(path, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = w / 200; p.color = 0x99FFFFFF.toInt()
        path.reset(); path.moveTo(0f, h * 0.8f)
        path.quadTo(w * 0.25f, h * 0.77f, w * 0.5f, h * 0.795f); path.quadTo(w * 0.75f, h * 0.82f, w, h * 0.785f)
        c.drawPath(path, p); p.style = Paint.Style.FILL
        // A leaning palm.
        p.style = Paint.Style.STROKE; p.strokeWidth = w * 0.022f; p.color = ink; p.strokeCap = Paint.Cap.ROUND
        path.reset(); path.moveTo(w * 0.9f, h); path.quadTo(w * 0.9f, h * 0.7f, w * 0.8f, h * 0.48f); c.drawPath(path, p)
        p.style = Paint.Style.FILL; p.strokeCap = Paint.Cap.BUTT
        val tx = w * 0.8f; val ty = h * 0.48f
        for (a in floatArrayOf(-170f, -135f, -100f, -60f, -25f, 10f)) {
            val rad = Math.toRadians(a.toDouble())
            val len = w * 0.17f
            val ex = tx + (cos(rad) * len).toFloat(); val ey = ty + (sin(rad) * len).toFloat() + w * 0.06f
            path.reset(); path.moveTo(tx, ty)
            path.quadTo((tx + ex) / 2, (ty + ey) / 2 - w * 0.05f, ex, ey)
            path.quadTo((tx + ex) / 2, (ty + ey) / 2 + w * 0.0f, tx, ty + w * 0.01f)
            path.close(); p.color = ink; c.drawPath(path, p)
        }
        circle(0.8f, 0.49f, 0.015f, ink)
        if (!night && !rain) {
            // A striped beach umbrella.
            line(0.3f, 0.95f, 0.3f, 0.72f, 0.006f, tone(0xFF5A463A.toInt()))
            val cx = 0.3f * w; val cy = 0.73f * h; val rad = 0.11f * w
            r.set(cx - rad, cy - rad * 0.6f, cx + rad, cy + rad * 0.6f)
            for (k in 0 until 6) {
                p.color = if (k % 2 == 0) tone(0xFFE5484D.toInt()) else tone(0xFFF8F2E8.toInt())
                c.drawArc(r, 180f + k * 30f, 30f, true, p)
            }
            round(0.22f, 0.9f, 0.38f, 0.92f, 0.006f, tone(0xFF46A0E6.toInt()))
        } else if (night && !rain) {
            // A small bonfire on the sand.
            glow(0.32f, 0.88f, 0.22f, 0xFFFFA050.toInt(), 0x99)
            poly(0xFFFFB050.toInt(), 0.3f, 0.9f, 0.32f, 0.84f, 0.34f, 0.9f)
            poly(0xFFFFE08A.toInt(), 0.31f, 0.9f, 0.32f, 0.865f, 0.33f, 0.9f)
            line(0.29f, 0.905f, 0.35f, 0.895f, 0.008f, ink)
        }
    }

    private fun mosque() {
        tree(0.92f, 0.8f, 0.07f)
        ground(0.8f)
        rect(0f, 0.74f, 1f, 0.8f, face2)
        for (i in 0..12) rect(i * 0.08f, 0.72f, i * 0.08f + 0.02f, 0.74f, face2)
        // Hall, drum and the green dome.
        rect(0.24f, 0.54f, 0.76f, 0.8f, face)
        rect(0.38f, 0.49f, 0.62f, 0.55f, face)
        val green = tone(0xFF2F9E66.toInt())
        dome(0.5f, 0.495f, 0.13f, green)
        dome(0.27f, 0.545f, 0.035f, green); dome(0.73f, 0.545f, 0.035f, green)
        val gold = tone(0xFFE8B84A.toInt())
        line(0.5f, 0.495f - 0.13f * w / h, 0.5f, 0.495f - 0.13f * w / h - 0.06f, 0.006f, gold)
        circle(0.5f, 0.495f - 0.13f * w / h - 0.07f, 0.014f, gold)
        circle(0.506f, 0.495f - 0.13f * w / h - 0.074f, 0.012f, face)
        for (i in 0 until 3) arch(0.33f + i * 0.13f, 0.62f, 0.41f + i * 0.13f, 0.8f, if (lit) window else face2)
        if (lit) glow(0.5f, 0.74f, 0.3f, 0xFFFFD27A.toInt(), 0x66)
        // The minaret.
        rect(0.12f, 0.24f, 0.17f, 0.8f, face)
        rect(0.105f, 0.36f, 0.185f, 0.38f, face2); rect(0.105f, 0.52f, 0.185f, 0.54f, face2)
        rect(0.135f, 0.42f, 0.155f, 0.48f, if (lit) window else face2)
        dome(0.145f, 0.245f, 0.028f, green)
        line(0.145f, 0.245f - 0.028f * w / h, 0.145f, 0.245f - 0.028f * w / h - 0.05f, 0.005f, gold)
    }

    private fun church() {
        tree(0.12f, 0.8f, 0.08f); tree(0.9f, 0.8f, 0.07f)
        ground(0.8f)
        val roof = tone(0xFF9A4A3A.toInt())
        rect(0.28f, 0.53f, 0.72f, 0.8f, face)
        poly(roof, 0.25f, 0.54f, 0.5f, 0.4f, 0.75f, 0.54f)
        for (x in floatArrayOf(0.31f, 0.37f, 0.6f, 0.66f)) arch(x, 0.6f, x + 0.035f, 0.72f, if (lit) window else face2)
        // The tower with its steeple, bell and cross.
        rect(0.43f, 0.3f, 0.57f, 0.8f, face)
        poly(roof, 0.41f, 0.31f, 0.5f, 0.1f, 0.59f, 0.31f)
        val gold = tone(0xFFE8B84A.toInt())
        line(0.5f, 0.1f, 0.5f, 0.035f, 0.006f, gold); line(0.48f, 0.06f, 0.52f, 0.06f, 0.006f, gold)
        arch(0.47f, 0.33f, 0.53f, 0.41f, face2)
        circle(0.5f, 0.395f, 0.014f, gold)
        circle(0.5f, 0.49f, 0.035f, if (lit) window else face2)
        line(0.5f, 0.49f - 0.035f * w / h, 0.5f, 0.49f + 0.035f * w / h, 0.003f, face)
        line(0.465f, 0.49f, 0.535f, 0.49f, 0.003f, face)
        arch(0.465f, 0.64f, 0.535f, 0.8f, tone(0xFF6A3A28.toInt()))
        if (lit) glow(0.5f, 0.66f, 0.28f, 0xFFFFD27A.toInt(), 0x55)
    }

    private fun hospital() {
        ground(0.8f)
        val wall = tone(0xFFE4E9EE.toInt()); val blue = tone(0xFF4FA3C8.toInt()); val red = tone(0xFFE5484D.toInt())
        rect(0.08f, 0.38f, 0.92f, 0.8f, wall)
        rect(0.08f, 0.38f, 0.92f, 0.41f, blue)
        windows(0.12f, 0.45f, 0.88f, 0.64f, 8, 3, 0.02f, glass)
        // The red cross on the roof, glowing at night.
        if (lit) glow(0.5f, 0.3f, 0.16f, 0xFFFF6A6A.toInt(), 0x88)
        rect(0.49f, 0.34f, 0.51f, 0.38f, face2)
        round(0.43f, 0.2f, 0.57f, 0.34f, 0.01f, tone(0xFFFFFFFF.toInt()))
        val cy = 0.27f; val arm = 0.045f; val th = 0.014f
        rect(0.5f - th, cy - arm * w / h, 0.5f + th, cy + arm * w / h, red)
        rect(0.5f - arm, cy - th * w / h, 0.5f + arm, cy + th * w / h, red)
        // Entrance with the IGD sign.
        rect(0.36f, 0.67f, 0.64f, 0.69f, blue)
        rect(0.41f, 0.69f, 0.59f, 0.8f, glass)
        line(0.5f, 0.69f, 0.5f, 0.8f, 0.004f, wall)
        rect(0.45f, 0.62f, 0.55f, 0.665f, red)
        text("IGD", 0.5f, 0.642f, 0.032f, white)
        // An ambulance waiting outside.
        round(0.72f, 0.72f, 0.88f, 0.8f, 0.012f, tone(0xFFF8F8F8.toInt()))
        rect(0.72f, 0.755f, 0.88f, 0.768f, red)
        rect(0.83f, 0.73f, 0.87f, 0.75f, glass)
        rect(0.76f, 0.71f, 0.79f, 0.72f, if (night) 0xFFFF5A5A.toInt() else tone(0xFF3C78D8.toInt()))
        circle(0.75f, 0.8f, 0.018f, ink); circle(0.85f, 0.8f, 0.018f, ink)
    }

    private fun school() {
        ground(0.76f)
        poly(tone(0xFFC9A57A.toInt()), 0f, 1f, 0.06f, 0.79f, 0.9f, 0.79f, 1f, 1f)
        val wall = tone(0xFFF0E2C4.toInt()); val roof = tone(0xFFB5523A.toInt())
        rect(0.05f, 0.54f, 0.69f, 0.78f, wall)
        poly(roof, 0.02f, 0.555f, 0.1f, 0.44f, 0.64f, 0.44f, 0.72f, 0.555f)
        rect(0.22f, 0.465f, 0.52f, 0.52f, tone(0xFF2F6E4E.toInt()))
        text("SD TUNAS SENJA", 0.37f, 0.492f, 0.028f, white)
        // Classrooms: a door and a window each.
        val door = tone(0xFF7A4E3A.toInt())
        for (i in 0 until 4) {
            val x = 0.08f + i * 0.155f
            rect(x, 0.62f, x + 0.04f, 0.78f, door)
            rect(x + 0.055f, 0.61f, x + 0.13f, 0.7f, window)
            line(x + 0.0925f, 0.61f, x + 0.0925f, 0.7f, 0.003f, wall)
        }
        rect(0.05f, 0.555f, 0.69f, 0.57f, scale(wall, 0.85f))
        // Flag pole, the flag up in daytime.
        line(0.78f, 0.3f, 0.78f, 0.79f, 0.006f, tone(0xFFD8D8D8.toInt()))
        rect(0.765f, 0.78f, 0.795f, 0.8f, face)
        if (!night) {
            rect(0.783f, 0.31f, 0.86f, 0.345f, tone(0xFFE5484D.toInt()))
            rect(0.783f, 0.345f, 0.86f, 0.38f, tone(0xFFF8F8F8.toInt()))
        }
        // The old swing.
        line(0.83f, 0.8f, 0.85f, 0.6f, 0.008f, ink); line(0.87f, 0.8f, 0.85f, 0.6f, 0.008f, ink)
        line(0.95f, 0.8f, 0.97f, 0.6f, 0.008f, ink); line(0.99f, 0.8f, 0.97f, 0.6f, 0.008f, ink)
        line(0.85f, 0.6f, 0.97f, 0.6f, 0.008f, ink)
        line(0.89f, 0.6f, 0.89f, 0.72f, 0.003f, ink); line(0.93f, 0.6f, 0.93f, 0.72f, 0.003f, ink)
        rect(0.885f, 0.72f, 0.935f, 0.73f, tone(0xFFB5523A.toInt()))
    }

    private fun cinema() {
        ground(0.8f)
        val wall = tone(0xFF6E2E3E.toInt())
        rect(0.14f, 0.24f, 0.86f, 0.8f, wall)
        rect(0.12f, 0.24f, 0.88f, 0.27f, face)
        windows(0.2f, 0.3f, 0.8f, 0.37f, 6, 1, 0.03f)
        // The marquee, framed with bulbs.
        if (lit) glow(0.5f, 0.5f, 0.5f, 0xFFFFC870.toInt(), 0x77)
        rect(0.08f, 0.41f, 0.92f, 0.56f, tone(0xFF2A1A2E.toInt()))
        val bulb = if (lit) 0xFFFFE08A.toInt() else tone(0xFFE8D0A0.toInt())
        var x = 0.1f
        while (x < 0.91f) { circle(x, 0.425f, 0.008f, bulb); circle(x, 0.545f, 0.008f, bulb); x += 0.04f }
        text("LENTERA", 0.5f, 0.485f, 0.075f, if (lit) 0xFFFFD27A.toInt() else tone(0xFFF2C46A.toInt()))
        // Two posters and glass doors.
        rect(0.18f, 0.6f, 0.32f, 0.78f, tone(0xFF46A0E6.toInt()))
        circle(0.25f, 0.66f, 0.03f, tone(0xFFFFE08A.toInt()))
        poly(tone(0xFF2A4A7A.toInt()), 0.18f, 0.78f, 0.25f, 0.69f, 0.32f, 0.78f)
        rect(0.68f, 0.6f, 0.82f, 0.78f, tone(0xFFE8A33D.toInt()))
        circle(0.75f, 0.68f, 0.035f, tone(0xFF6E2E3E.toInt()))
        rect(0.38f, 0.61f, 0.62f, 0.8f, window)
        line(0.5f, 0.61f, 0.5f, 0.8f, 0.004f, wall)
        line(0.44f, 0.61f, 0.44f, 0.8f, 0.002f, wall); line(0.56f, 0.61f, 0.56f, 0.8f, 0.002f, wall)
    }

    private fun gym() {
        ground(0.8f)
        rect(0.06f, 0.34f, 0.94f, 0.8f, face)
        rect(0.06f, 0.34f, 0.94f, 0.42f, tone(0xFF2FA58F.toInt()))
        text("GYM RAGA", 0.5f, 0.38f, 0.05f, white)
        val inside = if (lit) 0xFFFFE6B0.toInt() else mix(sky[1], white, 0.5f)
        rect(0.1f, 0.46f, 0.9f, 0.77f, inside)
        val kit = mix(ink, inside, 0.15f)
        // Two treadmills.
        for (x0 in floatArrayOf(0.13f, 0.32f)) {
            poly(kit, x0, 0.76f, x0 + 0.15f, 0.76f, x0 + 0.15f, 0.735f, x0, 0.75f)
            line(x0 + 0.13f, 0.74f, x0 + 0.12f, 0.6f, 0.008f, kit)
            line(x0 + 0.12f, 0.6f, x0 + 0.06f, 0.61f, 0.008f, kit)
        }
        // A barbell over a bench.
        line(0.53f, 0.6f, 0.73f, 0.6f, 0.006f, kit)
        round(0.535f, 0.55f, 0.555f, 0.65f, 0.004f, kit); round(0.705f, 0.55f, 0.725f, 0.65f, 0.004f, kit)
        rect(0.57f, 0.7f, 0.69f, 0.715f, kit)
        line(0.59f, 0.715f, 0.59f, 0.76f, 0.006f, kit); line(0.67f, 0.715f, 0.67f, 0.76f, 0.006f, kit)
        // A dumbbell rack.
        rect(0.77f, 0.66f, 0.88f, 0.68f, kit)
        line(0.78f, 0.68f, 0.78f, 0.76f, 0.006f, kit); line(0.87f, 0.68f, 0.87f, 0.76f, 0.006f, kit)
        for (i in 0 until 4) circle(0.785f + i * 0.03f, 0.65f, 0.011f, kit)
        // Window frames.
        for (x in floatArrayOf(0.3f, 0.5f, 0.7f)) line(x, 0.46f, x, 0.77f, 0.004f, face)
        if (lit) glow(0.5f, 0.8f, 0.4f, 0xFFFFE6B0.toInt(), 0x55)
    }

    private fun mall() {
        tree(0.03f, 0.8f, 0.05f); tree(0.97f, 0.8f, 0.05f)
        ground(0.8f)
        // A glass face that mirrors the sky by day and shows lit floors at night.
        val top = mix(sky[0], face, 0.45f); val bottom = mix(sky[2], face, 0.45f)
        p.shader = LinearGradient(0f, h * 0.32f, 0f, h * 0.8f, top, bottom, Shader.TileMode.CLAMP)
        c.drawRect(w * 0.06f, h * 0.32f, w * 0.94f, h * 0.8f, p); p.shader = null
        val floors = floatArrayOf(0.32f, 0.44f, 0.56f, 0.68f, 0.8f)
        if (lit) for (i in 0 until 4) rect(0.06f, floors[i] + 0.015f, 0.94f, floors[i + 1] - 0.01f, if (i % 2 == 0) 0x99FFD27A.toInt() else 0x66FFD27A)
        else for (i in 0 until 3) poly(0x33FFFFFF, 0.1f + i * 0.28f, 0.8f, 0.2f + i * 0.28f, 0.8f, 0.34f + i * 0.28f, 0.32f, 0.24f + i * 0.28f, 0.32f)
        line(0.6f, 0.79f, 0.74f, 0.57f, 0.006f, face)
        for (y in floors) line(0.06f, y, 0.94f, y, 0.006f, face)
        var x = 0.06f
        while (x < 0.95f) { line(x, 0.32f, x, 0.8f, 0.003f, face); x += 0.08f }
        // Sign and entrance.
        rect(0.27f, 0.235f, 0.73f, 0.305f, face2)
        if (lit) glow(0.5f, 0.27f, 0.2f, 0xFFFFD27A.toInt(), 0x55)
        text("PELABUHAN SENJA", 0.5f, 0.27f, 0.038f, if (lit) 0xFFFFD27A.toInt() else tone(0xFFF4EEE0.toInt()))
        rect(0.36f, 0.66f, 0.64f, 0.685f, face2)
        rect(0.4f, 0.685f, 0.6f, 0.8f, if (lit) 0xFFFFE6B0.toInt() else window)
        line(0.5f, 0.685f, 0.5f, 0.8f, 0.004f, face2)
    }

    private fun warung() {
        tree(0.88f, 0.8f, 0.09f)
        ground(0.8f)
        val wall = tone(0xFFE8C9A0.toInt()); val wood = tone(0xFF7A4E3A.toInt()); val cream = tone(0xFFF4EEE0.toInt())
        rect(0.12f, 0.5f, 0.74f, 0.8f, wall)
        poly(tone(0xFF8A4A32.toInt()), 0.08f, 0.51f, 0.18f, 0.4f, 0.68f, 0.4f, 0.78f, 0.51f)
        rect(0.24f, 0.43f, 0.62f, 0.49f, cream)
        text("WARUNG BU SRI", 0.43f, 0.46f, 0.034f, tone(0xFF8A4A32.toInt()))
        // The open front, the counter and the glass case.
        rect(0.16f, 0.6f, 0.7f, 0.7f, face2)
        if (lit) glow(0.43f, 0.62f, 0.3f, 0xFFFFC870.toInt(), 0x88)
        val green = tone(0xFF2F9E66.toInt())
        for (i in 0 until 8) {
            val x0 = 0.12f + i * 0.0775f
            poly(if (i % 2 == 0) green else cream, x0, 0.54f, x0 + 0.0775f, 0.54f, x0 + 0.0775f + 0.01f, 0.6f, x0 + 0.01f, 0.6f)
        }
        rect(0.16f, 0.7f, 0.7f, 0.75f, wood)
        rect(0.2f, 0.65f, 0.38f, 0.7f, mix(window, white, 0.3f))
        for (i in 0 until 4) circle(0.225f + i * 0.04f, 0.68f, 0.01f, tone(0xFFE8A33D.toInt()))
        for (i in 0 until 3) { rect(0.46f + i * 0.07f, 0.64f, 0.5f + i * 0.07f, 0.7f, mix(window, white, 0.4f)); circle(0.48f + i * 0.07f, 0.64f, 0.02f, wood) }
        // Hanging lamp and a bench.
        line(0.43f, 0.6f, 0.43f, 0.615f, 0.002f, ink)
        circle(0.43f, 0.622f, 0.01f, if (lit) 0xFFFFE08A.toInt() else cream)
        rect(0.22f, 0.765f, 0.62f, 0.78f, wood)
        rect(0.24f, 0.78f, 0.25f, 0.8f, wood); rect(0.59f, 0.78f, 0.6f, 0.8f, wood)
    }

    private fun minimarket() {
        ground(0.8f)
        val wall = tone(0xFFF0F0EC.toInt())
        rect(0.1f, 0.4f, 0.9f, 0.8f, wall)
        rect(0.1f, 0.4f, 0.9f, 0.47f, tone(0xFF2E6FD0.toInt()))
        rect(0.1f, 0.47f, 0.9f, 0.485f, tone(0xFFE5484D.toInt()))
        text("SINAR", 0.42f, 0.435f, 0.05f, white)
        round(0.7f, 0.415f, 0.86f, 0.455f, 0.01f, tone(0xFFFFC870.toInt()))
        text("24 JAM", 0.78f, 0.435f, 0.026f, tone(0xFF2E3A60.toInt()))
        // A bright shop seen through the glass: shelves of goods and a sliding door.
        val inside = if (lit) 0xFFF4FAFF.toInt() else mix(sky[1], white, 0.55f)
        if (lit) glow(0.5f, 0.82f, 0.5f, 0xFFE8F2FF.toInt(), 0x66)
        rect(0.14f, 0.52f, 0.86f, 0.78f, inside)
        val goods = intArrayOf(0xFFE5484D.toInt(), 0xFFFFC870.toInt(), 0xFF46A0E6.toInt(), 0xFF7BC86C.toInt(), 0xFFEC628C.toInt())
        for (row in 0 until 3) {
            val y = 0.57f + row * 0.065f
            rect(0.16f, y + 0.035f, 0.58f, y + 0.042f, tone(0xFF8A8FA0.toInt()))
            var x = 0.17f
            while (x < 0.56f) { rect(x, y, x + 0.022f, y + 0.035f, tone(goods[rnd.nextInt(goods.size)])); x += 0.03f }
        }
        rect(0.62f, 0.54f, 0.84f, 0.78f, mix(inside, sky[1], 0.25f))
        line(0.73f, 0.54f, 0.73f, 0.78f, 0.004f, tone(0xFF8A8FA0.toInt()))
        line(0.14f, 0.52f, 0.86f, 0.52f, 0.005f, tone(0xFF8A8FA0.toInt()))
    }

    private fun florist() {
        ground(0.8f)
        val pink = tone(0xFFEC628C.toInt()); val cream = tone(0xFFFFF6F0.toInt()); val plum = tone(0xFF8A5A6A.toInt())
        rect(0.18f, 0.44f, 0.82f, 0.8f, tone(0xFFF4C9CF.toInt()))
        rect(0.16f, 0.42f, 0.84f, 0.45f, plum)
        rect(0.32f, 0.465f, 0.68f, 0.52f, cream)
        text("MELATI", 0.5f, 0.492f, 0.04f, tone(0xFFB0476A.toInt()))
        // A scalloped awning.
        rect(0.2f, 0.54f, 0.8f, 0.575f, pink)
        for (i in 0 until 10) dome(0.23f + i * 0.06f, 0.575f + 0.03f * w / h, 0.03f, if (i % 2 == 0) pink else cream)
        rect(0.24f, 0.62f, 0.5f, 0.76f, window)
        if (lit) glow(0.37f, 0.69f, 0.22f, 0xFFFFD27A.toInt(), 0x66)
        rect(0.58f, 0.61f, 0.72f, 0.8f, plum)
        rect(0.6f, 0.63f, 0.7f, 0.71f, window)
        // Buckets of flowers out front.
        val petals = intArrayOf(0xFFEC628C.toInt(), 0xFFE5484D.toInt(), 0xFFFFD27A.toInt(), 0xFFFFFFFF.toInt(), 0xFFB07CE0.toInt(), 0xFFFF9A5A.toInt())
        val stem = tone(0xFF4E8A3E.toInt())
        for (i in 0 until 8) {
            val x = 0.06f + i * 0.125f
            if (x > 0.53f && x < 0.75f) continue
            for (k in 0 until 5) {
                val fx = x + (k - 2) * 0.014f; val fy = 0.72f - (k % 2) * 0.03f
                line(x, 0.77f, fx, fy, 0.003f, stem)
                circle(fx, fy, 0.012f, tone(petals[(i + k) % petals.size]))
            }
            poly(tone(0xFF7A8699.toInt()), x - 0.035f, 0.76f, x + 0.035f, 0.76f, x + 0.028f, 0.8f, x - 0.028f, 0.8f)
        }
    }

    private fun field() {
        // Trees behind the stand.
        for (i in 0 until 9) circle(i * 0.125f, 0.62f, 0.06f, ink)
        rect(0f, 0.62f, 1f, 0.7f, ink)
        // A small covered stand.
        rect(0.32f, 0.58f, 0.68f, 0.67f, face)
        poly(face2, 0.3f, 0.585f, 0.5f, 0.55f, 0.7f, 0.585f)
        for (i in 0 until 3) line(0.33f, 0.605f + i * 0.02f, 0.67f, 0.605f + i * 0.02f, 0.003f, face2)
        ground(0.7f)
        val grass = tone(0xFF5E9E4E.toInt()); val grass2 = tone(0xFF6AAE58.toInt())
        poly(grass, 0f, 1f, 0.1f, 0.69f, 0.9f, 0.69f, 1f, 1f)
        for (i in 0 until 5) {
            val y0 = 0.69f + i * 0.062f; val y1 = y0 + 0.031f
            val k0 = (y0 - 0.69f) / 0.31f; val k1 = (y1 - 0.69f) / 0.31f
            poly(grass2, 0.1f - 0.1f * k0, y0, 0.9f + 0.1f * k0, y0, 0.9f + 0.1f * k1, y1, 0.1f - 0.1f * k1, y1)
        }
        // Lines and the far goal.
        val chalk = if (night) 0x99FFFFFF.toInt() else 0xDDFFFFFF.toInt()
        line(0.16f, 0.71f, 0.84f, 0.71f, 0.004f, chalk)
        line(0.16f, 0.71f, 0.06f, 0.98f, 0.004f, chalk); line(0.84f, 0.71f, 0.94f, 0.98f, 0.004f, chalk)
        line(0.11f, 0.83f, 0.89f, 0.83f, 0.004f, chalk)
        p.style = Paint.Style.STROKE; p.strokeWidth = w * 0.004f; p.color = chalk
        c.drawOval(w * 0.4f, h * 0.8f, w * 0.6f, h * 0.86f, p); p.style = Paint.Style.FILL
        line(0.44f, 0.71f, 0.44f, 0.655f, 0.005f, chalk); line(0.56f, 0.71f, 0.56f, 0.655f, 0.005f, chalk)
        line(0.44f, 0.655f, 0.56f, 0.655f, 0.005f, chalk)
        // Floodlights, burning from dusk.
        for (x in floatArrayOf(0.05f, 0.95f)) {
            line(x, 0.32f, x, 0.7f, 0.008f, ink)
            rect(x - 0.04f, 0.29f, x + 0.04f, 0.33f, ink)
            if (lit) {
                glow(x, 0.31f, 0.3f, 0xFFFFF4D0.toInt(), 0x99)
                for (k in 0 until 3) circle(x - 0.025f + k * 0.025f, 0.31f, 0.009f, 0xFFFFF8E0.toInt())
            }
        }
    }

    companion object {
        fun mix(a: Int, b: Int, t: Float): Int {
            fun ch(s: Int) = (((a shr s) and 255) * (1 - t) + ((b shr s) and 255) * t).toInt().coerceIn(0, 255) shl s
            return (0xFF shl 24) or ch(16) or ch(8) or ch(0)
        }
        fun scale(col: Int, k: Float): Int {
            fun ch(s: Int) = (((col shr s) and 255) * k).toInt().coerceIn(0, 255) shl s
            return (col and 0xFF000000.toInt()) or ch(16) or ch(8) or ch(0)
        }
    }
}

/** A photo's picture: its place in the light and weather of when it was taken (rain shows as rain everywhere). */
fun PlaceView.photo(ph: com.rudi.game.story.Photo): PlaceView = apply {
    val sky = com.rudi.game.story.Sky.at(ph.day, ph.minutes)
    place = ph.location; slot = sky.slot; rain = sky.rain
}
