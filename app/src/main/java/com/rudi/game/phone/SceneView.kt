package com.rudi.game.phone

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.rudi.game.data.GameSettings
import com.rudi.game.story.Content
import com.rudi.game.story.Effect
import com.rudi.game.story.Line
import com.rudi.game.story.Slot
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.Palette
import com.rudi.game.ui.Typewriter
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.label
import com.rudi.game.ui.roundRect

/** A stylised bust of a character, coloured per character, standing in for character art. */
class Portrait(context: Context, private val color: Int, private val art: android.graphics.Bitmap? = null) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val path = Path()
    override fun onDraw(c: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        if (art != null) {
            // Fit the artwork to the bottom of the view, keeping its proportions.
            val scale = minOf(w / art.width, h / art.height)
            val dw = art.width * scale; val dh = art.height * scale
            c.drawBitmap(art, null, android.graphics.RectF((w - dw) / 2, h - dh, (w + dw) / 2, h), p)
            return
        }
        val skin = 0xFFF2D2BE.toInt()
        val hair = com.rudi.game.ui.MenuButton.blend(color, 0xFF1A1020.toInt(), 0.55f)
        // Shoulders.
        p.shader = LinearGradient(0f, h * 0.6f, 0f, h, color, com.rudi.game.ui.MenuButton.blend(color, 0xFF000000.toInt(), 0.4f), Shader.TileMode.CLAMP)
        path.reset(); path.moveTo(w * 0.1f, h); path.quadTo(w * 0.12f, h * 0.68f, w * 0.5f, h * 0.64f); path.quadTo(w * 0.88f, h * 0.68f, w * 0.9f, h); path.close()
        c.drawPath(path, p); p.shader = null
        p.color = skin; c.drawRect(w * 0.44f, h * 0.52f, w * 0.56f, h * 0.66f, p)
        // Hair behind, face, hair fringe.
        p.color = hair; c.drawOval(w * 0.28f, h * 0.14f, w * 0.72f, h * 0.66f, p)
        p.color = skin; c.drawOval(w * 0.33f, h * 0.2f, w * 0.67f, h * 0.58f, p)
        p.color = hair
        path.reset(); path.moveTo(w * 0.31f, h * 0.36f); path.quadTo(w * 0.36f, h * 0.12f, w * 0.6f, h * 0.15f)
        path.quadTo(w * 0.72f, h * 0.22f, w * 0.69f, h * 0.38f); path.quadTo(w * 0.55f, h * 0.24f, w * 0.31f, h * 0.36f); c.drawPath(path, p)
        // Soft rim light.
        p.color = 0x33FFFFFF; c.drawOval(w * 0.33f, h * 0.2f, w * 0.45f, h * 0.5f, p)
    }
}

/**
 * Plays visual-novel lines over a drawn location: name tag, typewriter text,
 * tap to continue, and reply choices. Used for travel scenes and phone calls.
 */
@SuppressLint("ViewConstructor")
class SceneView(
    context: Context,
    place: String,
    slot: Slot,
    rain: Boolean,
    festival: Boolean,
    title: String,
    lines: List<Line>,
    private val onEffects: (List<Effect>) -> Unit,
    private val onDone: () -> Unit,
) : FrameLayout(context) {

    private val queue = ArrayDeque(lines)
    private val nameTag: TextView
    private val body: TextView
    private val choices: LinearLayout
    private val portraitHolder: FrameLayout
    private val typer: Typewriter
    private var portraitFor = ""
    private var waitingChoice = false
    private var finished = false

    init {
        isClickable = true
        setBackgroundColor(0xFF000000.toInt())
        addView(PlaceView(context).also { it.place = place; it.slot = slot; it.rain = rain; it.festival = festival },
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        portraitHolder = FrameLayout(context)
        addView(portraitHolder, LayoutParams(context.dp(300), context.dp(380), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = context.dp(150) })

        val chip = context.label(title, 13f, Palette.TEXT, Fonts.medium).apply {
            background = roundRect(0x99140C28.toInt(), context.dpf(16)); setPadding(context.dp(14), context.dp(6), context.dp(14), context.dp(6))
        }
        addView(chip, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START).apply { setMargins(context.dp(16), context.dp(44), 0, 0) })

        val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        nameTag = context.label("", 15f, 0xFF1E1230.toInt(), Fonts.medium).apply {
            background = roundRect(Palette.GOLD, context.dpf(14)); setPadding(context.dp(16), context.dp(6), context.dp(16), context.dp(6)); elevation = 2f
        }
        box.addView(nameTag, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = context.dp(14); bottomMargin = -context.dp(10) })
        val panel = FrameLayout(context).apply {
            background = roundRect(0xEB181030.toInt(), context.dpf(20), Palette.GOLD_SOFT, context.dp(1.5f))
            setPadding(context.dp(20), context.dp(24), context.dp(20), context.dp(20))
            minimumHeight = context.dp(150)
        }
        body = context.label("", 17f, Palette.TEXT, Fonts.body).apply { setLineSpacing(0f, 1.3f) }
        panel.addView(body)
        box.addView(panel, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        choices = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        box.addView(choices, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = context.dp(8) })
        addView(box, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM).apply { setMargins(context.dp(12), 0, context.dp(12), context.dp(36)) })

        typer = Typewriter(body)
        setOnClickListener { tap() }
        alpha = 0f
        animate().alpha(1f).setDuration(500).withEndAction { next() }.start()
    }

    private fun tap() {
        if (waitingChoice || finished) return
        if (typer.isTyping) typer.finish() else next()
    }

    private fun next() {
        while (true) {
            val l = queue.removeFirstOrNull() ?: return end()
            when (l) {
                is Line.Do -> onEffects(l.effects)
                is Line.Say -> { say(l); return }
                is Line.Choose -> { choose(l); return }
            }
        }
    }

    private fun say(l: Line.Say) {
        nameTag.visibility = if (l.who.isEmpty()) View.INVISIBLE else View.VISIBLE
        nameTag.text = l.who
        showPortrait(l.who)
        typer.type(l.text, GameSettings.charsPerSecond(GameSettings(context).textSpeed))
    }

    private fun showPortrait(who: String) {
        if (who == portraitFor) return
        portraitFor = who
        val old = if (portraitHolder.childCount > 0) portraitHolder.getChildAt(0) else null
        old?.animate()?.alpha(0f)?.setDuration(200)?.withEndAction { portraitHolder.removeView(old) }?.start()
        val contact = Content.contacts.firstOrNull { it.name == who } ?: return
        val pv = Portrait(context, contact.color, com.rudi.game.art.Art.bitmap(context, "portrait_${contact.id}.png")).apply { alpha = 0f; translationY = context.dpf(20) }
        portraitHolder.addView(pv, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        pv.animate().alpha(1f).translationY(0f).setDuration(350).setInterpolator(DecelerateInterpolator()).start()
    }

    private fun choose(l: Line.Choose) {
        waitingChoice = true
        l.options.forEachIndexed { i, o ->
            val b = context.label(o.text, 15f, Palette.TEXT, Fonts.medium, Gravity.CENTER).apply {
                background = roundRect(0xE6281A40.toInt(), context.dpf(22), Palette.GOLD, context.dp(1.5f))
                setPadding(context.dp(16), context.dp(12), context.dp(16), context.dp(12))
                isClickable = true
                bounceOnPress()
                setOnClickListener {
                    haptic()
                    choices.removeAllViews()
                    waitingChoice = false
                    onEffects(o.effects)
                    o.then.asReversed().forEach { queue.addFirst(it) }
                    next()
                }
            }
            choices.addView(b, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = context.dp(8) })
            b.alpha = 0f; b.translationY = context.dpf(14)
            b.animate().alpha(1f).translationY(0f).setStartDelay(80L * i).setDuration(250).start()
        }
    }

    private fun end() {
        if (finished) return
        finished = true
        typer.stop()
        animate().alpha(0f).setDuration(450).withEndAction {
            (parent as? ViewGroup)?.removeView(this)
            onDone()
        }.start()
    }
}
