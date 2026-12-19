package com.rudi.game.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import kotlin.math.sin

/**
 * A gallery picture (or its locked placeholder). The pictures are small
 * scenes drawn in code until real artwork exists.
 */
class CgView(context: Context, private val index: Int, private val locked: Boolean) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val rect = RectF()
    private val path = Path()

    /** Width / height ratio. */
    var ratio = 1.4f

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        setMeasuredDimension(w, (w / ratio).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val r = context.dpf(12)
        rect.set(0f, 0f, w, h)
        stroke.strokeWidth = context.dpf(1.5f)
        if (locked) {
            paint.shader = null
            paint.color = Palette.CARD_EMPTY
            canvas.drawRoundRect(rect, r, r, paint)
            stroke.color = 0x3CFFFFFF
            canvas.drawRoundRect(rect, r, r, stroke)
            // Padlock.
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
        val art = com.rudi.game.art.Art.bitmap(context, "cg_$index.png")
        if (art != null) {
            // Centre-crop the artwork into the frame.
            val scale = maxOf(w / art.width, h / art.height)
            val dw = art.width * scale; val dh = art.height * scale
            paint.shader = null
            canvas.drawBitmap(art, null, RectF((w - dw) / 2, (h - dh) / 2, (w + dw) / 2, (h + dh) / 2), paint)
            canvas.restore()
            stroke.color = Palette.GOLD_SOFT; stroke.strokeWidth = context.dpf(1.5f)
            canvas.drawRoundRect(rect, r, r, stroke)
            return
        }
        val hue = index * 0.13f
        paint.shader = LinearGradient(0f, 0f, 0f, h,
            intArrayOf(0xFF241A50.toInt(), MenuButton.blend(0xFFB05480.toInt(), 0xFF5470B0.toInt(), hue.coerceIn(0f, 1f)), 0xFFF4926E.toInt()),
            floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP)
        canvas.drawRect(rect, paint)
        paint.shader = null
        paint.color = 0xFFFFF0DE.toInt()
        canvas.drawCircle(w * 0.78f, h * 0.24f, h * 0.1f, paint)
        // Two figures on a hill, watching the moon.
        path.reset(); path.moveTo(0f, h)
        var x = 0f
        while (x <= w) { path.lineTo(x, h * 0.72f + h * 0.06f * sin(x / w * 5f)); x += w / 40 }
        path.lineTo(w, h); path.close()
        paint.color = 0xFF28183E.toInt(); canvas.drawPath(path, paint)
        val fy = h * 0.7f; val fs = h * 0.1f
        for (fx in floatArrayOf(w * 0.4f, w * 0.48f)) {
            canvas.drawCircle(fx, fy - fs * 1.4f, fs * 0.35f, paint)
            canvas.drawRoundRect(fx - fs * 0.35f, fy - fs * 1.05f, fx + fs * 0.35f, fy + fs * 0.2f, fs * 0.3f, fs * 0.3f, paint)
        }
        canvas.restore()
        stroke.color = Palette.GOLD_SOFT; stroke.strokeWidth = context.dpf(1.5f)
        canvas.drawRoundRect(rect, r, r, stroke)
    }

    companion object {
        val titles = listOf(
            "Senja Pertama", "Janji di Bukit", "Lampu Kota", "Hujan Bulan Juni",
            "Jalan Pulang", "Surat Lama", "Festival Lentera", "Pagi yang Sepi",
            "Stasiun Kecil", "Bulan Penuh", "Kembang Api", "Akhir Cerita",
        )
    }
}
