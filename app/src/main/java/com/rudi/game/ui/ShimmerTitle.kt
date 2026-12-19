package com.rudi.game.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.os.SystemClock
import android.view.View

/** The game title in warm gold with a soft glow and a slow light sweep across the letters. */
class ShimmerTitle(context: Context, private val text: String) : View(context) {
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Fonts.title; textAlign = Paint.Align.CENTER; color = 0xFFFFF4E4.toInt()
        textSize = context.spf(44)
        setShadowLayer(context.dpf(18), 0f, 0f, 0xD2FFAA78.toInt())
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fonts.title; textAlign = Paint.Align.CENTER; textSize = context.spf(44) }
    private val sweep = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Fonts.title; textAlign = Paint.Align.CENTER; textSize = context.spf(44) }
    private val m = Matrix()
    var animating = true

    init { contentDescription = text }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        // Shrink the text if the screen is narrow.
        val avail = w - context.dpf(16)
        var size = context.spf(44)
        paint.textSize = size
        while (paint.measureText(text) > avail && size > context.spf(24)) { size -= 2f; paint.textSize = size }
        glow.textSize = size; sweep.textSize = size
        setMeasuredDimension(w, (size * 1.45f).toInt())
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        paint.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(0xFFFFF8EC.toInt(), 0xFFFFE2B0.toInt(), 0xFFF4B27A.toInt()), floatArrayOf(0.2f, 0.6f, 1f), Shader.TileMode.CLAMP)
        sweep.shader = LinearGradient(-w * 0.25f, 0f, 0f, 0f, intArrayOf(0x00FFFFFF, 0xCCFFFFFF.toInt(), 0x00FFFFFF), null, Shader.TileMode.CLAMP)
    }

    override fun onDraw(c: Canvas) {
        val x = width / 2f
        val y = height / 2f - (paint.descent() + paint.ascent()) / 2f
        c.drawText(text, x, y, glow)
        c.drawText(text, x, y, paint)
        // The sweep crosses the title once every 5 seconds.
        val tt = (SystemClock.uptimeMillis() % 5000) / 5000f
        if (tt < 0.35f) {
            m.setTranslate(-width * 0.2f + width * 1.6f * (tt / 0.35f), 0f)
            sweep.shader?.setLocalMatrix(m)
            c.drawText(text, x, y, sweep)
        }
        if (animating) postInvalidateOnAnimation()
    }
}
