package com.rudi.game.phone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.rudi.game.story.Persona
import com.rudi.game.ui.Fonts

/**
 * A contact's round picture: their artwork if there is one, else a coloured circle with the initial.
 * [name] is the contact's name as Content has it ("Aira"); it is shown fitted to the player.
 */
class Avatar(context: Context, private val name: String, givenColor: Int) : View(context) {
    private val contact = com.rudi.game.story.Content.contacts.firstOrNull { it.name == name }
    private val color: Int = contact?.let { Persona.colorOf(it.id, givenColor) } ?: givenColor
    // For a perempuan player the lead is Arya: Aira's artwork is not used, the drawn bust is.
    private val art: android.graphics.Bitmap? = contact?.let { com.rudi.game.art.Art.bitmap(context, "avatar_${Persona.artId(it.id)}.png") }
    /** The face to show where artwork was made for it (senyum, sedih, kaget); BIASA is the usual picture. */
    var mood: com.rudi.game.story.Mood = com.rudi.game.story.Mood.BIASA
        set(v) { if (field != v) { field = v; invalidate() } }
    private val clip = android.graphics.Path()
    // Story characters without artwork get the drawn bust from the scenes, framed on the face.
    private val bust: Portrait? = if (art == null && contact != null) Portrait(context, color, short = Persona.genderOf(contact.id) == Persona.MALE) else null
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val t = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Fonts.medium; color = 0xFFFFFFFF.toInt(); textAlign = Paint.Align.CENTER
    }

    private fun moodArt(): android.graphics.Bitmap? {
        if (art == null || contact == null || mood == com.rudi.game.story.Mood.BIASA || mood == com.rudi.game.story.Mood.AUTO) return null
        return com.rudi.game.art.Art.bitmap(context, "avatar_${Persona.artId(contact.id)}_${mood.name.lowercase()}.png")
    }

    override fun onDraw(canvas: Canvas) {
        val r = minOf(width, height) / 2f
        val art = moodArt() ?: art
        if (art != null) {
            clip.reset(); clip.addCircle(width / 2f, height / 2f, r, android.graphics.Path.Direction.CW)
            canvas.save(); canvas.clipPath(clip)
            p.color = color; canvas.drawCircle(width / 2f, height / 2f, r, p)
            canvas.drawBitmap(art, null, android.graphics.RectF(width / 2f - r, height / 2f - r, width / 2f + r, height / 2f + r), p)
            canvas.restore()
            return
        }
        if (bust != null) {
            clip.reset(); clip.addCircle(width / 2f, height / 2f, r, android.graphics.Path.Direction.CW)
            canvas.save(); canvas.clipPath(clip)
            p.color = com.rudi.game.ui.MenuButton.blend(color, 0xFFFFFFFF.toInt(), 0.55f)
            canvas.drawCircle(width / 2f, height / 2f, r, p)
            val size = (r * 2.6f).toInt()
            if (bust.width != size) bust.layout(0, 0, size, size)
            canvas.translate(width / 2f - size / 2f, height / 2f - size * 0.40f)
            bust.draw(canvas)
            canvas.restore()
            return
        }
        p.color = color
        canvas.drawCircle(width / 2f, height / 2f, r, p)
        t.textSize = r * 0.95f
        canvas.drawText(Persona.text(name).take(1), width / 2f, height / 2f - (t.descent() + t.ascent()) / 2, t)
    }
}

/**
 * The player's own round picture: the painted portrait chosen on Tokohmu (art/create_male or
 * create_female), framed on the face. Used where you appear: your Jendela posts, the phone's
 * settings and the save slots.
 */
class PlayerAvatar(context: Context, female: Boolean = Persona.female) : View(context) {
    private val art = com.rudi.game.art.Art.bitmap(context, if (female) "create_female.png" else "create_male.png")
    private val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val clip = android.graphics.Path()
    private val src = android.graphics.Rect()
    private val dst = android.graphics.RectF()

    override fun onDraw(canvas: Canvas) {
        val r = minOf(width, height) / 2f
        clip.reset(); clip.addCircle(width / 2f, height / 2f, r, android.graphics.Path.Direction.CW)
        canvas.save(); canvas.clipPath(clip)
        p.color = 0xFF3A2A5A.toInt(); canvas.drawCircle(width / 2f, height / 2f, r, p)
        val a = art
        if (a != null) {
            // The face sits in the upper middle of the portrait: a square around it.
            val side = (a.width * 0.62f).toInt()
            val left = (a.width - side) / 2
            val top = (a.height * 0.06f).toInt()
            src.set(left, top, left + side, top + side)
            dst.set(width / 2f - r, height / 2f - r, width / 2f + r, height / 2f + r)
            canvas.drawBitmap(a, src, dst, p)
        }
        canvas.restore()
        p.style = Paint.Style.STROKE; p.strokeWidth = r * 0.06f; p.color = 0xCCFFE0A8.toInt()
        canvas.drawCircle(width / 2f, height / 2f, r - p.strokeWidth / 2, p); p.style = Paint.Style.FILL
    }
}
