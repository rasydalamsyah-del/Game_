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

/** If a choice changes how a character feels, returns their name (for "... akan mengingat ini"). */
fun remembers(effects: List<Effect>): String? {
    val v = effects.filterIsInstance<Effect.Var>().firstOrNull { it.add != 0 } ?: return null
    return Content.contact(v.name)?.name
}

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

    /** Told the text of each option the player picks. */
    var onPick: ((String) -> Unit)? = null

    private val queue = ArrayDeque(lines)
    private val nameTag: TextView
    private val body: TextView
    private val choices: LinearLayout
    private val portraitHolder: FrameLayout
    private val typer: Typewriter
    private var portraitFor = ""
    private var waitingChoice = false
    private var finished = false
    private val arrow: TextView
    private val log = ArrayList<Pair<String, String>>()
    private var auto = false
    private var skip = false
    private lateinit var autoBtn: TextView
    private lateinit var skipBtn: TextView
    private val settings = GameSettings(context)
    private val seen = context.getSharedPreferences("seen_lines", Context.MODE_PRIVATE)
    private val advance = Runnable { if (!waitingChoice && !finished) next() }
    private val firstSpeaker: String = lines.firstOrNull { it is Line.Say && it.who.isNotEmpty() }?.let { (it as Line.Say).who } ?: ""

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
        // Log, Auto and Skip, the usual visual-novel controls.
        val tools = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        fun tool(text: String, onClick: () -> Unit): TextView = context.label(text, 13f, Palette.TEXT, Fonts.medium, Gravity.CENTER).apply {
            background = roundRect(0x99140C28.toInt(), context.dpf(16), Palette.GOLD_SOFT, context.dp(1))
            setPadding(context.dp(14), context.dp(8), context.dp(14), context.dp(8)); minHeight = context.dp(36)
            isClickable = true; bounceOnPress(); setOnClickListener { haptic(); onClick() }
        }
        tools.addView(tool("Log") { showLog() })
        autoBtn = tool("Auto") { setAuto(!auto) }
        skipBtn = tool("Lewati") { setSkip(!skip) }
        tools.addView(autoBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = context.dp(6) })
        tools.addView(skipBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = context.dp(6) })
        addView(tools, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END).apply { setMargins(0, context.dp(40), context.dp(14), 0) })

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
        arrow = context.label("▼", 18f, Palette.GOLD).apply { alpha = 0f; contentDescription = "Ketuk untuk lanjut" }
        panel.setPadding(context.dp(20), context.dp(24), context.dp(20), context.dp(30))
        panel.addView(arrow, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.END).apply { setMargins(0, 0, context.dp(2), -context.dp(18)) })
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
        if (skip) { setSkip(false); return }
        removeCallbacks(advance)
        if (typer.isTyping) typer.finish() else next()
    }

    private fun mark(btn: TextView, on: Boolean) {
        btn.background = roundRect(if (on) Palette.GOLD else 0x99140C28.toInt(), context.dpf(16), Palette.GOLD_SOFT, context.dp(1))
        btn.setTextColor(if (on) 0xFF1E1230.toInt() else Palette.TEXT)
    }

    private fun setAuto(on: Boolean) {
        auto = on; if (on) skip = false
        mark(autoBtn, auto); mark(skipBtn, skip)
        if (auto && !typer.isTyping && !waitingChoice) postDelayed(advance, settings.autoDelay * 1000L)
    }

    private fun setSkip(on: Boolean) {
        skip = on; if (on) auto = false
        mark(autoBtn, auto); mark(skipBtn, skip)
        if (skip && !waitingChoice) { removeCallbacks(advance); if (typer.isTyping) typer.finish() else post(advance) }
    }

    private fun showLog() {
        val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(context.dp(20), context.dp(70), context.dp(20), context.dp(30)) }
        box.addView(context.label("Riwayat dialog", 20f, Palette.GOLD, Fonts.title))
        if (log.isEmpty()) box.addView(context.label("Belum ada dialog.", 14f, Palette.TEXT_DIM))
        for ((who, text) in log) {
            if (who.isNotEmpty()) box.addView(context.label(who, 13f, Palette.GOLD, Fonts.medium), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = context.dp(12) })
            box.addView(context.label(text, 15f, Palette.TEXT, Fonts.body).apply { setLineSpacing(0f, 1.25f); if (who.isEmpty()) setPadding(0, context.dp(12), 0, 0) })
        }
        val wrap = FrameLayout(context).apply { setBackgroundColor(0xEE0A0618.toInt()); isClickable = true }
        val scroll = android.widget.ScrollView(context).apply { addView(box) }
        wrap.addView(scroll)
        wrap.addView(context.label("Tutup", 15f, Palette.TEXT, Fonts.medium, Gravity.CENTER).apply {
            background = roundRect(0x99140C28.toInt(), context.dpf(18), Palette.GOLD, context.dp(1)); setPadding(context.dp(20), context.dp(10), context.dp(20), context.dp(10))
            isClickable = true; setOnClickListener { removeView(wrap) }
        }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END).apply { setMargins(0, context.dp(40), context.dp(14), 0) })
        addView(wrap, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        post { scroll.fullScroll(View.FOCUS_DOWN) }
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
        // Narration keeps the last (or the coming) speaker on screen, dimmed; a speaker steps forward.
        val who = l.who.ifEmpty { portraitFor.ifEmpty { firstSpeaker } }
        showPortrait(who)
        portraitHolder.animate().alpha(if (l.who.isEmpty()) 0.55f else 1f).setDuration(250).start()
        log += l.who to l.text
        val key = "l" + (l.who + l.text).hashCode()
        val wasSeen = seen.getBoolean(key, false)
        seen.edit().putBoolean(key, true).apply()
        // "Lewati teks yang sudah dibaca": skipping stops at a line the player has never read.
        if (skip && settings.skipRead && !wasSeen) setSkip(false)
        arrow.animate().cancel(); arrow.alpha = 0f
        val cps = if (skip) Float.POSITIVE_INFINITY else GameSettings.charsPerSecond(settings.textSpeed)
        typer.type(l.text, cps) { lineDone() }
    }

    private fun lineDone() {
        arrow.alpha = 1f
        arrow.animate().alpha(0.2f).setDuration(600).withEndAction { if (!typer.isTyping && !finished) arrow.animate().alpha(1f).setDuration(600).start() }.start()
        removeCallbacks(advance)
        when {
            skip -> postDelayed(advance, 120)
            auto -> postDelayed(advance, settings.autoDelay * 1000L)
        }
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
        if (skip) setSkip(false)
        arrow.alpha = 0f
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
                    onPick?.invoke(o.text)
                    onEffects(o.effects)
                    remembers(o.effects)?.let { who -> body.text = ""; showNote("$who akan mengingat ini") }
                    o.then.asReversed().forEach { queue.addFirst(it) }
                    next()
                }
            }
            choices.addView(b, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = context.dp(8) })
            b.alpha = 0f; b.translationY = context.dpf(14)
            b.animate().alpha(1f).translationY(0f).setStartDelay(80L * i).setDuration(250).start()
        }
    }

    private fun showNote(text: String) {
        val n = context.label(text, 13f, Palette.GOLD, Fonts.medium, Gravity.CENTER).apply {
            background = roundRect(0xCC140C28.toInt(), context.dpf(14)); setPadding(context.dp(14), context.dp(6), context.dp(14), context.dp(6)); alpha = 0f
        }
        addView(n, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply { topMargin = context.dp(96) })
        n.animate().alpha(1f).setDuration(250).withEndAction { n.animate().alpha(0f).setStartDelay(1600).setDuration(400).withEndAction { removeView(n) }.start() }.start()
    }

    private fun end() {
        removeCallbacks(advance)
        if (finished) return
        finished = true
        typer.stop()
        animate().alpha(0f).setDuration(450).withEndAction {
            (parent as? ViewGroup)?.removeView(this)
            onDone()
        }.start()
    }
}
