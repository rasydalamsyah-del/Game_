package com.rudi.game.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import com.rudi.game.phone.PlaceView
import com.rudi.game.story.Slot
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * A memory picture for the gallery (or its locked placeholder). Each
 * memory is its own drawn scene; real artwork in assets/art/cg_<n> replaces it. A memory
 * with the lead in it also has cg_<n>_f, painted with Arya, for a perempuan player.
 */
class CgView(context: Context, private val index: Int, private val locked: Boolean) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()
    private val path = Path()
    private val r2 = RectF()

    /** Width / height ratio. */
    var ratio = 1.4f

    /** Fill the whole view edge to edge, without the frame (as a wallpaper). */
    var fill = false

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        if (fill) { setMeasuredDimension(w, MeasureSpec.getSize(heightMeasureSpec)); return }
        setMeasuredDimension(w, (w / ratio).toInt())
    }

    private class Spec(val place: String, val slot: Slot, val rain: Boolean = false, val festival: Boolean = false)

    private fun spec(i: Int) = when (i) {
        0 -> Spec("bukit", Slot.SORE)
        1 -> Spec("bukit", Slot.MALAM)
        2 -> Spec("taman", Slot.MALAM)
        3 -> Spec("kafe", Slot.SIANG, rain = true)
        4 -> Spec("taman", Slot.SORE)
        5 -> Spec("rumah", Slot.MALAM)
        6 -> Spec("bukit", Slot.MALAM, festival = true)
        7 -> Spec("stasiun", Slot.PAGI)
        8 -> Spec("stasiun", Slot.SORE)
        9 -> Spec("bukit", Slot.MALAM, festival = true)
        10 -> Spec("bukit", Slot.MALAM)
        12 -> Spec("pasar", Slot.MALAM)
        13 -> Spec("stasiun", Slot.SORE)
        // Pictures for news only (no people in them).
        20 -> Spec("warung", Slot.PAGI)
        21 -> Spec("stasiun", Slot.SIANG)
        else -> Spec("kantor", Slot.SIANG)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val r = if (fill) 0f else context.dpf(12)
        rect.set(0f, 0f, w, h)
        stroke.strokeWidth = context.dpf(1.5f)
        if (locked) {
            paint.shader = null
            paint.color = Palette.CARD_EMPTY
            canvas.drawRoundRect(rect, r, r, paint)
            stroke.color = 0x3CFFFFFF
            canvas.drawRoundRect(rect, r, r, stroke)
            val cx = w / 2; val cy = h / 2; val s = context.dpf(9)
            paint.color = 0x6EFFFFFF
            canvas.drawRoundRect(cx - s * 1.3f, cy - s * 0.2f, cx + s * 1.3f, cy + s * 1.8f, s * 0.3f, s * 0.3f, paint)
            stroke.color = 0x6EFFFFFF; stroke.strokeWidth = s * 0.4f
            canvas.drawArc(cx - s * 0.85f, cy - s * 1.6f, cx + s * 0.85f, cy + s * 0.2f, 180f, 180f, false, stroke)
            return
        }
        canvas.save()
        path.reset(); path.addRoundRect(rect, r, r, Path.Direction.CW)
        canvas.clipPath(path)
        val art = painting(context, index)
        if (art != null) {
            val scale = maxOf(w / art.width, h / art.height)
            val dw = art.width * scale; val dh = art.height * scale
            paint.shader = null
            canvas.drawBitmap(art, null, RectF((w - dw) / 2, (h - dh) / 2, (w + dw) / 2, (h + dh) / 2), paint)
        } else {
            val sp = spec(index)
            // Painted place artwork when the game has it, else the drawn place.
            val found = com.rudi.game.art.Art.place(context, sp.place, sp.slot.name.lowercase())
            val place = found?.first
            if (place != null) {
                val sc = maxOf(w / place.width, h / place.height)
                val dw = place.width * sc; val dh = place.height * sc
                // Keep the horizon (lower part of the painting) in frame.
                r2.set((w - dw) / 2, h - dh + dh * 0.12f, (w + dw) / 2, h + dh * 0.12f)
                PlaceView.drawArt(canvas, this, place, found.second, sp.place, sp.slot, sp.rain, w, h, r2, paint)
                if (sp.festival) PlaceView.lanterns(canvas, w, h, paint, RectF(), r2.left + dw * 0.73f, r2.top + dh * 0.74f)
            } else PlaceView.paint(canvas, w, h, sp.place, sp.slot, sp.rain, sp.festival, paint, path.also { it.reset() }, r2)
            paint.shader = null
            figures(canvas, w, h)
            path.reset(); path.addRoundRect(rect, r, r, Path.Direction.CW)
        }
        canvas.restore()
        if (fill) return
        stroke.color = Palette.GOLD_SOFT; stroke.strokeWidth = context.dpf(1.5f)
        canvas.drawRoundRect(rect, r, r, stroke)
    }

    /** People and props that make each memory its own picture. */
    private fun figures(c: Canvas, w: Float, h: Float) {
        val ink = 0xFF140E26.toInt()
        val aira = 0xFF5A2A48.toInt()
        // A person seen from behind: legs, a body that narrows to the waist (a skirt for
        // Aira), arms, neck, head and hair, with a thin warm rim where the light catches it.
        // The lead mirrors the player: for a perempuan player the player wears the bob and
        // skirt and the lead (Arya) the short hair and trousers.
        val female = com.rudi.game.story.Persona.female
        fun person(x: Float, base: Float, size: Float, color: Int) {
            val girl = if (female) color == ink else color == aira
            val p2 = Path()
            val sh = base - size * 1.06f          // shoulders
            val waist = base - size * 0.52f
            val hip = base - size * 0.4f
            // Body and skirt or trousers.
            p2.moveTo(x - size * 0.36f, sh + size * 0.06f)
            p2.quadTo(x - size * 0.38f, sh - size * 0.04f, x - size * 0.2f, sh - size * 0.06f)
            p2.lineTo(x + size * 0.2f, sh - size * 0.06f)
            p2.quadTo(x + size * 0.38f, sh - size * 0.04f, x + size * 0.36f, sh + size * 0.06f)
            p2.lineTo(x + size * 0.25f, waist)
            if (girl) { p2.lineTo(x + size * 0.36f, hip + size * 0.1f); p2.lineTo(x - size * 0.36f, hip + size * 0.1f) }
            else { p2.lineTo(x + size * 0.27f, hip); p2.lineTo(x - size * 0.27f, hip) }
            p2.lineTo(x - size * 0.25f, waist); p2.close()
            // Legs.
            val legTop = if (girl) hip + size * 0.06f else hip - size * 0.02f
            p2.addRoundRect(RectF(x - size * 0.19f, legTop, x - size * 0.04f, base), size * 0.06f, size * 0.06f, Path.Direction.CW)
            p2.addRoundRect(RectF(x + size * 0.04f, legTop, x + size * 0.19f, base), size * 0.06f, size * 0.06f, Path.Direction.CW)
            // Arms.
            p2.addRoundRect(RectF(x - size * 0.44f, sh, x - size * 0.31f, waist + size * 0.12f), size * 0.07f, size * 0.07f, Path.Direction.CW)
            p2.addRoundRect(RectF(x + size * 0.31f, sh, x + size * 0.44f, waist + size * 0.12f), size * 0.07f, size * 0.07f, Path.Direction.CW)
            // Neck and head.
            p2.addRect(x - size * 0.08f, sh - size * 0.16f, x + size * 0.08f, sh, Path.Direction.CW)
            p2.addCircle(x, sh - size * 0.34f, size * 0.25f, Path.Direction.CW)
            // Hair: a bob to the jaw for Aira, short and a little tousled otherwise.
            if (girl) p2.addRoundRect(RectF(x - size * 0.31f, sh - size * 0.62f, x + size * 0.31f, sh - size * 0.04f), size * 0.28f, size * 0.22f, Path.Direction.CW)
            else p2.addOval(RectF(x - size * 0.28f, sh - size * 0.64f, x + size * 0.28f, sh - size * 0.26f), Path.Direction.CW)
            paint.color = color
            c.drawPath(p2, paint)
            stroke.color = 0x55FFC88A; stroke.strokeWidth = size * 0.025f
            c.drawPath(p2, stroke)
        }
        // Two people side by side holding hands at the hip.
        fun hands(x1: Float, x2: Float, base: Float, size: Float) {
            paint.color = ink
            r2.set(x1 + size * 0.36f, base - size * 0.5f, x2 - size * 0.32f, base - size * 0.42f)
            if (r2.width() > 0) c.drawRoundRect(r2, size * 0.04f, size * 0.04f, paint)
        }
        val s = h * 0.13f
        when (index) {
            1 -> { person(w * 0.6f, h * 0.73f, s, ink); person(w * 0.68f, h * 0.73f, s * 0.92f, aira) }
            2 -> { person(w * 0.45f, h * 0.8f, s, ink); person(w * 0.56f, h * 0.8f, s * 1.05f, 0xFF1C2C4A.toInt()); ball(c, w * 0.5f, h * 0.86f, s * 0.18f) }
            3 -> { person(w * 0.2f, h * 0.76f, s * 1.1f, 0xFF3A2430.toInt()); person(w * 0.33f, h * 0.76f, s, 0xFF4A2A3A.toInt()) }
            4 -> { person(w * 0.4f, h * 0.85f, s, ink); person(w * 0.5f, h * 0.85f, s * 1.05f, 0xFF1C2C4A.toInt()) }
            5 -> { // An old letter on the desk.
                paint.color = 0xFFF6EBD4.toInt(); c.save(); c.rotate(-8f, w * 0.3f, h * 0.7f)
                r2.set(w * 0.16f, h * 0.6f, w * 0.44f, h * 0.78f); c.drawRect(r2, paint)
                paint.color = 0x553A2A20
                for (k in 0 until 4) c.drawRect(w * 0.19f, h * (0.63f + k * 0.035f), w * (0.41f - k * 0.03f), h * (0.64f + k * 0.035f), paint)
                c.restore()
            }
            6 -> { person(w * 0.45f, h * 0.73f, s, ink); person(w * 0.56f, h * 0.73f, s * 0.92f, aira); hands(w * 0.45f, w * 0.56f, h * 0.73f, s); lantern(c, w * 0.52f, h * 0.42f, w * 0.03f) }
            7 -> person(w * 0.7f, h * 0.72f, s * 0.9f, 0xFF2A2A3A.toInt())
            8 -> { person(w * 0.38f, h * 0.72f, s, ink); person(w * 0.62f, h * 0.72f, s * 0.92f, aira) }
            9 -> { person(w * 0.44f, h * 0.76f, s, ink); person(w * 0.56f, h * 0.76f, s * 0.92f, aira); hands(w * 0.44f, w * 0.56f, h * 0.76f, s)
                lantern(c, w * 0.5f, h * 0.34f, w * 0.035f); lantern(c, w * 0.66f, h * 0.24f, w * 0.022f); lantern(c, w * 0.34f, h * 0.2f, w * 0.018f) }
            10 -> fireworks(c, w, h)
            11 -> { person(w * 0.2f, h * 0.76f, s * 1.05f, 0xFF2A2A3A.toInt()); person(w * 0.3f, h * 0.76f, s, 0xFF4A2A5A.toInt()) }
            12 -> { person(w * 0.44f, h * 0.9f, s, ink); person(w * 0.54f, h * 0.9f, s * 0.92f, aira) }
            13 -> { // A platform ticket held up against the evening light.
                paint.color = 0xFFF6EBD4.toInt(); c.save(); c.rotate(-6f, w * 0.5f, h * 0.62f)
                r2.set(w * 0.3f, h * 0.52f, w * 0.7f, h * 0.72f); c.drawRoundRect(r2, w * 0.02f, w * 0.02f, paint)
                paint.color = 0xFFC2552E.toInt(); c.drawRect(w * 0.3f, h * 0.52f, w * 0.7f, h * 0.56f, paint)
                paint.color = 0x553A2A20
                for (k in 0 until 3) c.drawRect(w * 0.34f, h * (0.6f + k * 0.035f), w * (0.62f - k * 0.05f), h * (0.61f + k * 0.035f), paint)
                c.restore()
            }
        }
    }

    private fun ball(c: Canvas, x: Float, y: Float, rad: Float) { paint.color = 0xFFF2F2F2.toInt(); c.drawCircle(x, y, rad, paint) }

    private fun lantern(c: Canvas, x: Float, y: Float, s: Float) {
        paint.shader = RadialGradient(x, y, s * 5, 0xAAFFB060.toInt(), 0x00FFB060, Shader.TileMode.CLAMP)
        c.drawCircle(x, y, s * 5, paint); paint.shader = null
        paint.color = 0xFFFFC870.toInt(); r2.set(x - s, y - s * 1.3f, x + s, y + s * 1.3f); c.drawRoundRect(r2, s * 0.4f, s * 0.4f, paint)
    }

    private fun fireworks(c: Canvas, w: Float, h: Float) {
        val rnd = Random(10)
        val colors = intArrayOf(0xFFFFC870.toInt(), 0xFFFF7AA8.toInt(), 0xFF8AD8FF.toInt())
        for (b in 0 until 3) {
            val cx = w * (0.25f + b * 0.25f); val cy = h * (0.2f + rnd.nextFloat() * 0.15f); val rad = w * (0.1f + rnd.nextFloat() * 0.05f)
            stroke.color = colors[b]; stroke.strokeWidth = w / 160
            for (k in 0 until 16) {
                val a = k / 16.0 * 2 * Math.PI
                c.drawLine(cx + rad * 0.3f * cos(a).toFloat(), cy + rad * 0.3f * sin(a).toFloat(), cx + rad * cos(a).toFloat(), cy + rad * sin(a).toFloat(), stroke)
            }
        }
    }

    companion object {
        /** The painting for memory [i] as this player sees it, or null when the game has none. */
        fun painting(c: Context, i: Int): android.graphics.Bitmap? {
            val art = com.rudi.game.art.Art
            if (com.rudi.game.story.Persona.female) art.bitmap(c, "cg_${i}_f.jpg")?.let { return it }
            return art.bitmap(c, "cg_$i.jpg")
        }

        val titles = listOf(
            "Senja Pertama", "Janji di Bukit", "Lampu Kota", "Hari Hujan",
            "Jalan Pulang", "Surat Lama", "Festival Lentera", "Pagi yang Sepi",
            "Stasiun Kecil", "Bulan Penuh", "Kembang Api", "Satu Tim di TU",
            "Pasar Malam", "Tiket Peron",
        )

        /** Where a locked memory waits, said lightly (Galeri shows it under "???"). */
        val hints = listOf(
            "Di bukit, sore pertama", "Janji yang ditepati", "Lampu kota dari ketinggian", "Saat hujan turun",
            "Dalam perjalanan pulang", "Di antara barang lama", "Di salah satu akhir cerita", "Di salah satu akhir cerita",
            "Di salah satu akhir cerita", "Di salah satu akhir cerita", "Langit yang meriah", "Bersama Kak Dita di ruang TU",
            "Di pasar malam", "Di peron, sebelum berangkat",
        )

        /** A line remembered from each memory, shown when it is opened. */
        val notes = listOf(
            "Langitnya masih secantik dulu, ya?", "Kamu datang. Itu yang paling penting.", "Dari sini kota kita kelihatan kecil sekali.",
            "Hujan pun terasa hangat kalau ada teman.", "Jalan ini dulu terasa jauh sekali.", "Surat itu ternyata masih disimpan.",
            "Lenteranya kamu yang pilih, ingat?", "Kota masih tidur, tapi hari sudah dimulai.", "Kereta pagi, dan satu lambaian terakhir.",
            "Purnama ini milik kita.", "Langitnya meriah, seperti hati yang lega.", "Kerja bareng ternyata menyenangkan.",
            "Lampu warna-warni, tawa di mana-mana.", "Tiketnya kecil, tapi artinya besar.",
        )
    }
}
