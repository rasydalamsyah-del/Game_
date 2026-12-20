package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.rudi.game.ui.Fonts

/** A contact's round picture: their artwork if there is one, else a coloured circle with the initial. */
class Avatar(context: Context, private val name: String, private val color: Int) : View(context) {
    private val art: android.graphics.Bitmap? = com.rudi.game.story.Content.contacts.firstOrNull { it.name == name }
        ?.let { com.rudi.game.art.Art.bitmap(context, "avatar_${it.id}.png") }
    private val clip = android.graphics.Path()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val t = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Fonts.medium; color = 0xFFFFFFFF.toInt(); textAlign = Paint.Align.CENTER
    }

    override fun onDraw(canvas: Canvas) {
        val r = minOf(width, height) / 2f
        if (art != null) {
            clip.reset(); clip.addCircle(width / 2f, height / 2f, r, android.graphics.Path.Direction.CW)
            canvas.save(); canvas.clipPath(clip)
            p.color = color; canvas.drawCircle(width / 2f, height / 2f, r, p)
            canvas.drawBitmap(art, null, android.graphics.RectF(width / 2f - r, height / 2f - r, width / 2f + r, height / 2f + r), p)
            canvas.restore()
            return
        }
        p.color = color
        canvas.drawCircle(width / 2f, height / 2f, r, p)
        t.textSize = r * 0.95f
        canvas.drawText(name.take(1), width / 2f, height / 2f - (t.descent() + t.ascent()) / 2, t)
    }
}
