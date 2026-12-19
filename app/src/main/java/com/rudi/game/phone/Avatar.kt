package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.rudi.game.ui.Fonts

/** A coloured circle with the contact's initial, standing in for a portrait. */
class Avatar(context: Context, private val name: String, private val color: Int) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val t = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Fonts.medium; color = 0xFFFFFFFF.toInt(); textAlign = Paint.Align.CENTER
    }

    override fun onDraw(canvas: Canvas) {
        val r = minOf(width, height) / 2f
        p.color = color
        canvas.drawCircle(width / 2f, height / 2f, r, p)
        t.textSize = r * 0.95f
        canvas.drawText(name.take(1), width / 2f, height / 2f - (t.descent() + t.ascent()) / 2, t)
    }
}
