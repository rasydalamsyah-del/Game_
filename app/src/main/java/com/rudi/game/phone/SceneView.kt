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
import com.rudi.game.story.Mood
import com.rudi.game.story.Effect
import com.rudi.game.story.Line
import com.rudi.game.story.Persona
import com.rudi.game.story.Slot
import com.rudi.game.ui.Fonts
import com.rudi.game.ui.Palette
import com.rudi.game.ui.Typewriter
import com.rudi.game.ui.bounceOnPress
import com.rudi.game.ui.dp
import com.rudi.game.ui.dpf
import com.rudi.game.ui.haptic
import com.rudi.game.ui.hapticChoice
import com.rudi.game.ui.label
import com.rudi.game.ui.roundRect
import com.rudi.game.ui.shake

/** What a choice changes, as one line for the player (see Content.consequence). */
fun remembers(effects: List<Effect>): String? = Content.consequence(effects)

/** A stylised bust of a character, coloured per character, standing in for character art. */
class Portrait(context: Context, private val color: Int, private val art: android.graphics.Bitmap? = null, private val short: Boolean = false,
               private val moodArt: Map<Mood, android.graphics.Bitmap> = emptyMap()) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val fade = Paint().apply { xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN) }
    private val shade = Paint().apply { xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_ATOP) }
    private val path = Path()

    /**
     * The face to show: the artwork painted for it when there is one, else the drawn face. A new face
     * fades in over the old one (about a fifth of a second), so the change reads as an expression, not a cut.
     */
    var mood: Mood = Mood.BIASA
        set(v) {
            if (field == v) return
            val before = moodArt[field] ?: art
            field = v
            val after = moodArt[v] ?: art
            fadeAnim?.cancel()
            if (before != null && after != null && before !== after && isAttachedToWindow) {
                from = before; blend = 0f
                fadeAnim = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
                    duration = 200
                    addUpdateListener { blend = it.animatedValue as Float; invalidate() }
                    addListener(object : android.animation.AnimatorListenerAdapter() {
                        override fun onAnimationEnd(a: android.animation.Animator) { from = null; invalidate() }
                    })
                    start()
                }
            } else from = null
            invalidate()
        }
    private var from: android.graphics.Bitmap? = null
    private var blend = 1f
    private var fadeAnim: android.animation.ValueAnimator? = null

    /** How much colour the figure keeps: 1 = all, lower on a grey rainy day so it sits in the same light. */
    var saturation = 1f
        set(v) {
            field = v
            p.colorFilter = if (v >= 1f) null else android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix().apply { setSaturation(v) })
            invalidate()
        }

    /** A colour wash for the time of day (night blue, evening warm); 0 for none. */
    var tint = 0
        set(v) { field = v; invalidate() }

    /** 0 = fully lit, 1 = darkened (the character is listening, not speaking). The figure stays solid. */
    var dim = 0f
        set(v) { field = v; invalidate() }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        @Suppress("DEPRECATION")
        val layer = c.saveLayer(0f, 0f, w, h, null, Canvas.ALL_SAVE_FLAG)
        val art = moodArt[mood] ?: art
        if (art != null) {
            // Fit the artwork to the bottom of the view, keeping its proportions.
            val scale = minOf(w / art.width, h / art.height)
            val dw = art.width * scale; val dh = art.height * scale
            val dst = android.graphics.RectF((w - dw) / 2, h - dh, (w + dw) / 2, h)
            // While a new face fades in, the old one stays under it at full strength, so nothing shows through.
            val old = from
            if (old != null && old !== art) {
                c.drawBitmap(old, null, dst, p)
                p.alpha = (blend * 255).toInt().coerceIn(0, 255)
            }
            c.drawBitmap(art, null, dst, p)
            p.alpha = 255
            // The artwork is cut at the waist: fade the cut so it melts behind the text box.
            fade.shader = LinearGradient(0f, h * 0.8f, 0f, h, 0xFF000000.toInt(), 0x00000000, Shader.TileMode.CLAMP)
            c.drawRect(0f, h * 0.8f, w, h, fade)
        } else bust(c, w, h)
        if (tint != 0) { shade.color = tint; c.drawRect(0f, 0f, w, h, shade) }
        if (dim > 0f) {
            shade.color = ((dim * 0.42f * 255).toInt() shl 24) or 0x0A0618
            c.drawRect(0f, 0f, w, h, shade)
        }
        c.restoreToCount(layer)
    }

    private fun bust(c: Canvas, w: Float, h: Float) {
        val skin = 0xFFF2D2BE.toInt()
        val hair = com.rudi.game.ui.MenuButton.blend(color, 0xFF1A1020.toInt(), 0.55f)
        // Shoulders.
        p.shader = LinearGradient(0f, h * 0.6f, 0f, h, color, com.rudi.game.ui.MenuButton.blend(color, 0xFF000000.toInt(), 0.4f), Shader.TileMode.CLAMP)
        path.reset(); path.moveTo(w * 0.1f, h); path.quadTo(w * 0.12f, h * 0.68f, w * 0.5f, h * 0.64f); path.quadTo(w * 0.88f, h * 0.68f, w * 0.9f, h); path.close()
        c.drawPath(path, p); p.shader = null
        p.color = skin; c.drawRect(w * 0.44f, h * 0.52f, w * 0.56f, h * 0.66f, p)
        // Hair behind, face, hair fringe. [short]: a short cut that ends above the ears.
        p.color = hair
        if (short) c.drawOval(w * 0.315f, h * 0.15f, w * 0.685f, h * 0.45f, p) else c.drawOval(w * 0.28f, h * 0.14f, w * 0.72f, h * 0.66f, p)
        p.color = skin; c.drawOval(w * 0.33f, h * 0.2f, w * 0.67f, h * 0.58f, p)
        face(c, w, h)
        p.color = hair
        path.reset()
        if (short) {
            path.moveTo(w * 0.325f, h * 0.34f); path.quadTo(w * 0.35f, h * 0.13f, w * 0.56f, h * 0.145f)
            path.quadTo(w * 0.7f, h * 0.18f, w * 0.68f, h * 0.33f); path.quadTo(w * 0.6f, h * 0.23f, w * 0.47f, h * 0.25f)
            path.quadTo(w * 0.38f, h * 0.26f, w * 0.325f, h * 0.34f)
        } else {
            path.moveTo(w * 0.31f, h * 0.36f); path.quadTo(w * 0.36f, h * 0.12f, w * 0.6f, h * 0.15f)
            path.quadTo(w * 0.72f, h * 0.22f, w * 0.69f, h * 0.38f); path.quadTo(w * 0.55f, h * 0.24f, w * 0.31f, h * 0.36f)
        }
        c.drawPath(path, p)
        // Soft rim light.
        p.color = 0x33FFFFFF; c.drawOval(w * 0.33f, h * 0.2f, w * 0.45f, h * 0.5f, p)
    }

    /** Eyes, brows and mouth for the four moods. */
    private fun face(c: Canvas, w: Float, h: Float) {
        val ink = 0xFF3A2430.toInt()
        val ex1 = w * 0.425f; val ex2 = w * 0.575f; val ey = h * 0.405f
        val er = w * 0.022f
        line.color = ink; line.strokeWidth = w * 0.012f
        p.color = ink
        when (mood) {
            Mood.SENYUM -> for (x in floatArrayOf(ex1, ex2)) {   // closed, happy arcs
                path.reset(); path.moveTo(x - er * 1.3f, ey + er * 0.3f); path.quadTo(x, ey - er * 1.4f, x + er * 1.3f, ey + er * 0.3f); c.drawPath(path, line)
            }
            Mood.KAGET -> for (x in floatArrayOf(ex1, ex2)) { p.color = 0xFFFFFFFF.toInt(); c.drawCircle(x, ey, er * 1.35f, p); p.color = ink; c.drawCircle(x, ey, er * 0.75f, p) }
            else -> for (x in floatArrayOf(ex1, ex2)) c.drawOval(x - er * 0.8f, ey - er * 1.15f, x + er * 0.8f, ey + er * 1.15f, p)
        }
        // Brows.
        line.strokeWidth = w * 0.01f
        val by = ey - h * 0.045f
        for ((i, x) in floatArrayOf(ex1, ex2).withIndex()) {
            val inner = if (i == 0) x + er * 1.4f else x - er * 1.4f
            val outer = if (i == 0) x - er * 1.4f else x + er * 1.4f
            val lift = when (mood) { Mood.SEDIH -> -h * 0.012f; Mood.KAGET -> h * 0.012f; else -> 0f }
            c.drawLine(outer, by + (if (mood == Mood.SEDIH) h * 0.006f else 0f), inner, by - lift - (if (mood == Mood.KAGET) h * 0.01f else 0f), line)
        }
        // Mouth.
        val mx = w * 0.5f; val my = h * 0.5f; val mw = w * 0.045f
        line.strokeWidth = w * 0.011f
        when (mood) {
            Mood.SENYUM -> { path.reset(); path.moveTo(mx - mw, my - h * 0.005f); path.quadTo(mx, my + h * 0.03f, mx + mw, my - h * 0.005f); c.drawPath(path, line) }
            Mood.SEDIH -> { path.reset(); path.moveTo(mx - mw * 0.8f, my + h * 0.012f); path.quadTo(mx, my - h * 0.012f, mx + mw * 0.8f, my + h * 0.012f); c.drawPath(path, line) }
            Mood.KAGET -> { p.color = 0xFF7A3A48.toInt(); c.drawOval(mx - mw * 0.45f, my - h * 0.012f, mx + mw * 0.45f, my + h * 0.022f, p) }
            else -> c.drawLine(mx - mw * 0.6f, my + h * 0.004f, mx + mw * 0.6f, my + h * 0.004f, line)
        }
        // Blush when happy, a tear when sad.
        if (mood == Mood.SENYUM) { p.color = 0x55FF7A8A; c.drawOval(ex1 - er * 2f, ey + h * 0.03f, ex1 + er * 1.2f, ey + h * 0.05f, p); c.drawOval(ex2 - er * 1.2f, ey + h * 0.03f, ex2 + er * 2f, ey + h * 0.05f, p) }
        if (mood == Mood.SEDIH) { p.color = 0xCC8AC8FF.toInt(); c.drawOval(ex2 + er * 0.2f, ey + er * 1.4f, ex2 + er * 1.1f, ey + er * 3.2f, p) }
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
    /** The text box with its choices, so a choice's note can sit just above it. */
    private var textBox: View? = null
    /** Whether the player has the money a choice spends; one that costs more shows dimmed, "Uangmu kurang". */
    var canAfford: (Long) -> Boolean = { true }
    /** Whether Tas holds an item; an option that gives one is only offered while it does. */
    var hasItem: (String) -> Boolean = { false }

    /** Set to offer "Simpan cepat" in the scene's menu; returns the toast to show. */
    var onQuickSave: (() -> String)? = null

    /**
     * The Log across scenes: earlier lines (World.dialog) and a place to keep each new one. Without it the
     * Log shows this scene only.
     */
    var history: (() -> List<com.rudi.game.story.Said>)? = null
    var onSaid: ((who: String, text: String) -> Unit)? = null

    /** Called once when the scene closes, before [onDone]. */
    var onEnd: (() -> Unit)? = null

    private val sceneSlot = slot
    private val scenePlace = place
    private val sceneRain = rain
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
    /** TalkBack is on: lines appear whole and TalkBack reads them; the game's own voice stays quiet so the two never overlap. */
    private val talkBack: Boolean get() = (context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? android.view.accessibility.AccessibilityManager)?.isTouchExplorationEnabled == true
    private lateinit var panel: FrameLayout
    /** The character a narration line names first, among those with a contact ("Ayah memakai batik baru" is Ayah). */
    private fun named(text: String): String = Content.namedIn(text) ?: ""

    init {
        isClickable = true
        setBackgroundColor(0xFF000000.toInt())
        post { keepOn() }
        addView(PlaceView(context).also { it.place = place; it.slot = slot; it.rain = rain; it.festival = festival; it.lift = 0.2f },
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        portraitHolder = FrameLayout(context)
        // Drawn busts are raised so the face sits clear of the text box; painted artwork
        // goes down behind the box, where its faded waist disappears.
        val hasArt = lines.any { it is Line.Say && it.who.isNotEmpty() && Content.contacts.firstOrNull { c -> c.name == it.who }?.let { c -> Persona.artId(c.id).let { a -> com.rudi.game.art.Art.has(context, "portrait_$a.webp") || com.rudi.game.art.Art.has(context, "portrait_$a.png") } } == true }
        val lift = if (hasArt) -context.dp(40) else (resources.displayMetrics.heightPixels * 0.11f).toInt()
        // On a tall screen (a tablet) the character grows with it, to about 45% of the height, instead of staying phone-sized.
        val grow = (resources.displayMetrics.heightPixels * 0.45f / context.dp(420)).coerceIn(1f, 1.8f)
        addView(portraitHolder, LayoutParams((context.dp(320) * grow).toInt(), (context.dp(420) * grow).toInt(), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = context.dp(150) + lift })

        val chip = context.label(title, 13f, Palette.TEXT, Fonts.medium).apply {
            background = roundRect(0x99140C28.toInt(), context.dpf(16)); setPadding(context.dp(14), context.dp(6), context.dp(14), context.dp(6))
        }
        addView(chip, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.START).apply { setMargins(context.dp(16), context.dp(90), 0, 0) })
        // Log, Auto and Skip, the usual visual-novel controls.
        val tools = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        // 48 dp to touch, the pill drawn 36 dp high inside it.
        fun tool(text: String, onClick: () -> Unit): TextView = context.label(text, 13f, Palette.TEXT, Fonts.medium, Gravity.CENTER).apply {
            background = toolBg(false)
            setPadding(context.dp(14), context.dp(14), context.dp(14), context.dp(14)); minHeight = context.dp(48); minWidth = context.dp(48)
            isClickable = true; bounceOnPress(); setOnClickListener { haptic(); onClick() }
        }
        tools.addView(tool("Simpan") { onQuickSave?.invoke()?.let { showNote(it) } })
        tools.getChildAt(0).contentDescription = "Simpan cepat"
        tools.addView(tool("Log") { showLog() }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = context.dp(6) })
        autoBtn = tool("Auto") { setAuto(!auto) }
        skipBtn = tool("Lewati") { setSkip(!skip) }
        tools.addView(autoBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = context.dp(6) })
        tools.addView(skipBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = context.dp(6) })
        addView(tools, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.END).apply { setMargins(0, context.dp(40), context.dp(14), 0) })

        val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        textBox = box
        nameTag = context.label("", 15f, 0xFF1E1230.toInt(), Fonts.medium).apply {
            background = roundRect(Palette.GOLD, context.dpf(14)); setPadding(context.dp(16), context.dp(6), context.dp(16), context.dp(6)); elevation = 2f
        }
        box.addView(nameTag, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = context.dp(14); bottomMargin = -context.dp(10) })
        panel = FrameLayout(context).apply {
            // "Teks kontras tinggi": a solid box, whatever the box setting says.
            val opacity = if (com.rudi.game.ui.TextLook.contrast) 100 else settings.boxOpacity
            background = roundRect(((opacity * 255 / 100) shl 24) or 0x181030, context.dpf(20), Palette.GOLD_SOFT, context.dp(1.5f))
            setPadding(context.dp(20), context.dp(24), context.dp(20), context.dp(20))
            minimumHeight = context.dp(150)
        }
        body = context.label("", 17f, Palette.TEXT, Fonts.body).apply {
            setLineSpacing(0f, 1.3f)
            // A thin dark outline keeps the story text sharp over any background.
            if (com.rudi.game.ui.TextLook.contrast) setShadowLayer(context.dpf(1.5f), 0f, 0f, 0xFF000000.toInt())
        }
        panel.addView(body)
        arrow = context.label("▼", 18f, Palette.GOLD).apply { alpha = 0f; importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO }
        // For TalkBack the text box is one button: it holds the line shown, "Lanjut" goes on, a long press hears it again.
        body.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        panel.isClickable = true; panel.isFocusable = true
        panel.setOnClickListener { tap() }
        panel.setOnLongClickListener { hearAgain(); true }
        panel.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        panel.accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: android.view.accessibility.AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.className = android.widget.Button::class.java.name
                info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, "Lanjut"))
                info.addAction(android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_LONG_CLICK, "Dengar ulang"))
            }
        }
        panel.setPadding(context.dp(20), context.dp(24), context.dp(20), context.dp(30))
        panel.addView(arrow, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.END).apply { setMargins(0, 0, context.dp(2), -context.dp(18)) })
        box.addView(panel, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        choices = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        box.addView(choices, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = context.dp(8) })
        // No wider than about 560 dp, so a line of story stays easy to read on a tablet.
        val boxW = if (resources.displayMetrics.widthPixels - context.dp(24) > context.dp(560)) context.dp(560) else LayoutParams.MATCH_PARENT
        addView(box, LayoutParams(boxW, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { setMargins(context.dp(12), 0, context.dp(12), context.dp(36)) })

        typer = Typewriter(body)
        contentDescription = "Adegan $title"
        setOnClickListener { tap() }
        // Long press: hear the line on screen again (also with "Bacakan teks cerita" off).
        setOnLongClickListener { hearAgain(); true }
        alpha = 0f
        animate().alpha(1f).setDuration(500).withEndAction { next() }.start()
    }

    private fun tap() {
        if (waitingChoice || finished) return
        if (skip) { setSkip(false); return }
        removeCallbacks(advance); autoToken++
        if (typer.isTyping) typer.finish() else next()
    }

    private fun toolBg(on: Boolean) = android.graphics.drawable.InsetDrawable(roundRect(if (on) Palette.GOLD else 0x99140C28.toInt(), context.dpf(16), Palette.GOLD_SOFT, context.dp(1)), 0, context.dp(6), 0, context.dp(6))

    private fun mark(btn: TextView, on: Boolean) {
        btn.background = toolBg(on)
        btn.setTextColor(if (on) 0xFF1E1230.toInt() else Palette.TEXT)
    }

    /** The screen stays on while Auto or Bacakan teks plays the scene by itself (not while a choice waits). */
    private fun keepOn() { keepScreenOn = (auto || settings.readAloud) && !waitingChoice && !finished }
    private var autoHeld = false

    /** In the background (or with the screen off) Auto waits, and goes on from the line on screen once back. */
    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility != View.VISIBLE) { if (auto) { removeCallbacks(advance); autoToken++; autoHeld = true }; return }
        if (autoHeld) {
            autoHeld = false
            if (auto && !finished && !waitingChoice && !typer.isTyping && !logOpen) lineDone()
        }
    }

    private fun setAuto(on: Boolean) {
        auto = on; if (on) skip = false
        mark(autoBtn, auto); mark(skipBtn, skip)
        keepOn()
        if (auto && !typer.isTyping && !waitingChoice) postDelayed(advance, settings.autoDelay * 1000L)
    }

    private fun setSkip(on: Boolean) {
        skip = on; if (on) auto = false
        mark(autoBtn, auto); mark(skipBtn, skip)
        if (skip && !waitingChoice) { removeCallbacks(advance); if (typer.isTyping) typer.finish() else post(advance) }
    }

    /** Riwayat dialog is open: Auto waits, so no new line or choice slips by behind it. */
    private var logOpen = false

    private fun showLog() {
        logOpen = true
        removeCallbacks(advance); autoToken++
        com.rudi.game.audio.Narrator.stop(); com.rudi.game.audio.Narrator.takeCutOff()
        val box = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(context.dp(20), context.dp(70), context.dp(20), context.dp(30)) }
        box.addView(context.label("Riwayat dialog", 20f, Palette.GOLD, Fonts.title))
        // Across scenes: each earlier scene under its title and date, this one last.
        val all = history?.invoke()
        val rows: List<Triple<String?, String, String>> = if (all == null) log.map { Triple(null, it.first, it.second) } else {
            var last = ""
            all.map { l -> val head = "${l.scene} · ${com.rudi.game.story.Tanggal.text(l.day)}"; Triple(if (head != last) head.also { last = it } else null, l.who, l.text) }
        }
        if (rows.isEmpty()) box.addView(context.label("Belum ada dialog.", 14f, Palette.TEXT_DIM))
        for ((head, who, text) in rows) {
            if (head != null) box.addView(context.label(head, 12.5f, Palette.TEXT_DIM, Fonts.medium).apply {
                setPadding(0, context.dp(20), 0, context.dp(2))
            })
            if (who.isNotEmpty()) box.addView(context.label(who, 13f, Palette.GOLD, Fonts.medium), LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = context.dp(12) })
            box.addView(context.label(text, 15f, Palette.TEXT, Fonts.body).apply {
                setLineSpacing(0f, 1.25f); if (who.isEmpty()) setPadding(0, context.dp(12), 0, 0)
                // Tap a line to hear it again, in its speaker's voice.
                isClickable = true
                setOnClickListener { haptic(); read(Line.Say(who, text), again = true) }
            })
        }
        val wrap = FrameLayout(context).apply { setBackgroundColor(0xEE0A0618.toInt()); isClickable = true }
        val scroll = android.widget.ScrollView(context).apply { addView(box) }
        wrap.addView(scroll)
        wrap.addView(context.label("Tutup", 15f, Palette.TEXT, Fonts.medium, Gravity.CENTER).apply {
            background = roundRect(0x99140C28.toInt(), context.dpf(18), Palette.GOLD, context.dp(1)); setPadding(context.dp(20), context.dp(10), context.dp(20), context.dp(10))
            isClickable = true; setOnClickListener {
                removeView(wrap); logOpen = false
                com.rudi.game.audio.Narrator.stop(); com.rudi.game.audio.Narrator.takeCutOff()
                // Auto carries on from the line on screen.
                if (auto && !typer.isTyping && !waitingChoice && !finished) lineDone()
            }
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
        val (shownWho, shownText) = com.rudi.game.story.SceneText.say(l)
        nameTag.text = shownWho
        // Narration keeps the last speaker on screen, dimmed; a speaker steps forward. Narration before anyone
        // has spoken shows the one it names (the wedding batik is Ayah's, not the coming speaker's), or no one.
        val who = l.who.ifEmpty { portraitFor.ifEmpty { named(l.text) } }
        showPortrait(who)
        // A listening character is darkened, never see-through. Narration about them can still change their face.
        (portraitHolder.getChildAt(portraitHolder.childCount - 1) as? Portrait)?.let { pv ->
            val mood = Mood.of(l)
            if (l.who.isNotEmpty() || mood != Mood.BIASA) pv.mood = mood
            android.animation.ValueAnimator.ofFloat(pv.dim, if (l.who.isEmpty()) 1f else 0f).apply {
                duration = 250; addUpdateListener { pv.dim = it.animatedValue as Float }; start()
            }
        }
        // The log keeps the line as it was shown: names and dates filled in for this player.
        log += shownWho to shownText
        onSaid?.invoke(shownWho, shownText)
        val key = "l" + (l.who + l.text).hashCode()
        val wasSeen = seen.getBoolean(key, false)
        seen.edit().putBoolean(key, true).apply()
        // "Lewati teks yang sudah dibaca": skipping stops at a line the player has never read.
        if (skip && settings.skipRead && !wasSeen) setSkip(false)
        arrow.animate().cancel(); arrow.alpha = 0f
        val cps = if (skip || talkBack) Float.POSITIVE_INFINITY else GameSettings.charsPerSecond(settings.textSpeed)
        panel.contentDescription = null
        typer.type(shownText, cps) { lineDone() }
        // "Bacakan teks cerita": the line read aloud, with who says it.
        current = l
        if (settings.readAloud && !skip && !talkBack) {
            read(l, again = false)
            if (!seen.getBoolean("hint_hear_again", false)) {
                seen.edit().putBoolean("hint_hear_again", true).apply()
                postDelayed({ if (!finished) showNote("Tekan lama kotak dialog untuk mendengar ulang") }, 600)
            }
        }
    }

    private fun lineDone() {
        // Once the line is whole, TalkBack reads who says it and the line, once (the box is a polite live region).
        current?.let { l -> val (w, t) = com.rudi.game.story.SceneText.say(l); panel.contentDescription = (if (w.isNotEmpty()) "$w: " else "") + t }
        arrow.alpha = 1f
        arrow.animate().alpha(0.2f).setDuration(600).withEndAction { if (!typer.isTyping && !finished) arrow.animate().alpha(1f).setDuration(600).start() }.start()
        removeCallbacks(advance)
        if (logOpen) return
        when {
            skip -> postDelayed(advance, 120)
            // With a line being read out (Bacakan teks, or a long-press replay), Auto waits for the voice, then its pause.
            auto && (settings.readAloud || com.rudi.game.audio.Narrator.speaking) -> {
                val token = ++autoToken
                com.rudi.game.audio.Narrator.whenDone { if (token == autoToken && auto && !finished && !logOpen) postDelayed(advance, settings.autoDelay * 1000L) }
            }
            auto -> postDelayed(advance, autoPause())
        }
    }

    /**
     * Auto without the voice: the base pause plus time to read the line, one second per 25 letters, so a
     * three-sentence line is not gone before it is read (most of all with Instan text).
     */
    private fun autoPause(): Long = autoPauseMs(settings.autoDelay, current?.let { Persona.text(it.text).length } ?: 0)

    private var autoToken = 0
    private var current: Line.Say? = null

    private fun read(l: Line.Say, again: Boolean) {
        val n = com.rudi.game.audio.Narrator
        if (n.hasIndonesian == false) { missingVoice(); return }
        if (again) n.forgetSpeaker()
        n.say(context, Persona.text(l.who), Persona.text(l.text), pitchOf(l.who))
        // The first time the voice loads on a phone without Indonesian, say so instead of going quiet.
        n.check(context) { ok -> if (!ok) missingVoice() }
    }

    private fun missingVoice() {
        if (com.rudi.game.audio.Narrator.toldMissing) return
        com.rudi.game.audio.Narrator.toldMissing = true
        showNote("Suara bahasa Indonesia belum terpasang di HP ini, jadi teks tidak dibacakan.")
    }

    private fun hearAgain() {
        val l = current ?: return
        if (finished || waitingChoice) return
        haptic()
        // With TalkBack, TalkBack reads it again (the game's voice would talk over it).
        if (talkBack) { val (w, t) = com.rudi.game.story.SceneText.say(l); @Suppress("DEPRECATION") panel.announceForAccessibility((if (w.isNotEmpty()) "$w: " else "") + t); return }
        if (com.rudi.game.audio.Narrator.hasIndonesian == false) {
            com.rudi.game.audio.Narrator.toldMissing = false; missingVoice(); return
        }
        removeCallbacks(advance); autoToken++
        read(l, again = true)
        if (auto && !typer.isTyping && !logOpen) lineDone()
    }

    /**
     * Back from a notification or another app (the voice was stopped on pause): Auto picks up where it was,
     * reading the line on screen again instead of standing still.
     */
    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (!hasWindowFocus || !auto || finished || waitingChoice || typer.isTyping || logOpen) return
        // The notification shade or a system dialog also takes focus, without a pause: the voice went on, so
        // nothing is read again. Only a line stopped by onPause is.
        if (!com.rudi.game.audio.Narrator.takeCutOff()) return
        val l = current ?: return
        removeCallbacks(advance)
        if (settings.readAloud) read(l, again = true)
        lineDone()
    }

    /** Each speaker's own voice when read aloud: women a little higher, men lower, the narrator plain. */
    private fun pitchOf(who: String): Float {
        if (who.isEmpty()) return 1f
        val ct = Content.contacts.firstOrNull { it.name == who } ?: return 1f
        val base = if (Persona.genderOf(ct.id) == Persona.FEMALE) 1.15f else 0.88f
        return base + when (ct.id) { "harun" -> -0.08f; "ibu" -> -0.07f; "dita" -> 0.05f; "bima" -> -0.03f; else -> 0f }
    }

    private fun showPortrait(who: String) {
        if (who == portraitFor) return
        portraitFor = who
        val old = if (portraitHolder.childCount > 0) portraitHolder.getChildAt(0) else null
        old?.animate()?.alpha(0f)?.setDuration(200)?.withEndAction { portraitHolder.removeView(old) }?.start()
        val contact = Content.contacts.firstOrNull { it.name == who } ?: return
        // Who matches the raw Content name (Say.who "Aira"); for a perempuan player the lead is Arya, drawn, never Aira's art.
        // Dressed for the day where a scene asks for it (Ayah's new batik at the graduation), else the usual painting.
        val art = Content.outfit(scenePlace, Persona.artId(contact.id))?.let { com.rudi.game.art.Art.bitmap(context, "portrait_$it.png") }
            ?: com.rudi.game.art.Art.bitmap(context, "portrait_${Persona.artId(contact.id)}.png")
        // The same painting with another face (senyum, sedih, kaget), where one was made.
        val faces = if (art == null) emptyMap() else listOf(Mood.SENYUM, Mood.SEDIH, Mood.KAGET)
            .mapNotNull { m -> com.rudi.game.art.Art.bitmap(context, "portrait_${Persona.artId(contact.id)}_${m.name.lowercase()}.png")?.let { m to it } }.toMap()
        val pv = Portrait(context, Persona.colorOf(contact.id, contact.color), art, short = Persona.genderOf(contact.id) == Persona.MALE, moodArt = faces).apply {
            alpha = 0f; translationY = context.dpf(20)
            // On a rainy day the figure is cooler and greyer, in the same light as the grey background.
            tint = if (sceneRain) 0x4A2C3446 else when (sceneSlot) { Slot.MALAM -> 0x40141E58; Slot.SORE -> 0x1AFF7A3A; else -> 0 }
            if (sceneRain) saturation = 0.6f
        }
        portraitHolder.addView(pv, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        pv.animate().alpha(1f).translationY(0f).setDuration(350).setInterpolator(DecelerateInterpolator()).start()
    }

    private fun choose(l: Line.Choose) {
        waitingChoice = true
        keepOn()
        if (skip) setSkip(false)
        arrow.alpha = 0f
        val store = com.rudi.game.data.SaveStore(context)
        val mark = com.rudi.game.data.GameSettings(context).markPicked
        l.options.filter { it.needs == null || hasItem(it.needs) }.forEachIndexed { i, o ->
            val cost = com.rudi.game.story.Engine.costOf(o.effects)
            val afford = canAfford(cost)
            // Taken in this or an earlier game: a small mark and a softer frame, never a lock.
            val before = mark && store.picked(o.text)
            val label = com.rudi.game.story.SceneText.option(o) + (if (afford) "" else "\nUangmu kurang (${com.rudi.game.data.SaveStore.money(cost)})") +
                if (before) "\n✓ pernah dipilih" else ""
            val b = context.label(label, 15f, if (afford) Palette.TEXT else Palette.TEXT_DIM, Fonts.medium, Gravity.CENTER).apply {
                background = roundRect(0xE6281A40.toInt(), context.dpf(22), if (afford && !before) Palette.GOLD else Palette.GOLD_SOFT, context.dp(1.5f))
                if (before) contentDescription = com.rudi.game.story.SceneText.option(o) + ", pernah dipilih"
                setPadding(context.dp(16), context.dp(12), context.dp(16), context.dp(12))
                isClickable = true
                bounceOnPress()
                setOnClickListener {
                    if (!afford) { shake(); return@setOnClickListener }
                    hapticChoice()
                    choices.removeAllViews()
                    waitingChoice = false
                    keepOn()
                    onPick?.invoke(o.text)
                    store.markPicked(o.text)
                    com.rudi.game.story.SceneText.option(o).let { log += "Kamu" to it; onSaid?.invoke("Kamu", it) }
                    onEffects(o.effects)
                    com.rudi.game.story.SceneText.note(o)?.let { note -> body.text = ""; showNote(note) }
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
        // Just above the text box, where the eye already is (not far up near the top).
        val above = (textBox?.height ?: 0) + context.dp(36 + 10)
        addView(n, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { bottomMargin = above })
        // Longer with large text, or when the player taps on by hand (no Auto).
        val stay = 1600L + (if (com.rudi.game.data.GameSettings(context).textScale >= 2) 1000L else 0L) + (if (!auto) 800L else 0L)
        n.animate().alpha(1f).setDuration(250).withEndAction { n.animate().alpha(0f).setStartDelay(stay).setDuration(400).withEndAction { removeView(n) }.start() }.start()
    }

    private fun end() {
        removeCallbacks(advance)
        if (finished) return
        finished = true
        keepScreenOn = false
        com.rudi.game.audio.Narrator.stop()
        typer.stop()
        onEnd?.invoke()
        animate().alpha(0f).setDuration(450).withEndAction {
            (parent as? ViewGroup)?.removeView(this)
            onDone()
        }.start()
    }
}

/** Auto's pause without the voice: [baseSeconds] plus one second per 25 letters of the line. */
fun autoPauseMs(baseSeconds: Int, letters: Int): Long = baseSeconds * 1000L + letters * 1000L / 25
