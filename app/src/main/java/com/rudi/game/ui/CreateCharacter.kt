package com.rudi.game.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.rudi.game.story.Persona

/**
 * "Tokohmu": the player character, made on Mulai Baru. A name and laki-laki or
 * perempuan; the childhood friend who moves away mirrors the choice (Aira or Arya).
 */
object CreateCharacter {

    /** Opens the panel; [onStart] gets the cleaned name and "L" or "P" once Mulai is pressed. */
    fun open(host: OverlayHost, c: Context, preset: String = Persona.MALE, onStart: (String, String) -> Unit) {
        var gender = Persona.cleanGender(preset)
        val body = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(0, 0, 0, c.dp(8)) }
        val full = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        body.addView(c.label("Siapa kamu di cerita ini?", 15f, Palette.TEXT_DIM, Fonts.body, Gravity.CENTER), full)

        body.addView(section(c, "Nama"))
        val field = EditText(c).apply {
            setText(Persona.defaultName(gender))
            hint = Persona.defaultName(gender)
            setTextColor(Palette.TEXT); setHintTextColor(Palette.TEXT_FAINT)
            textSize = 20f * TextLook.scale
            typeface = Fonts.title
            gravity = Gravity.CENTER
            isSingleLine = true
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PERSON_NAME or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            imeOptions = EditorInfo.IME_ACTION_DONE
            // Letters, spaces, ’ and - (Ma’ruf, Siti-Aisyah), at most Persona.MAX_NAME.
            filters = arrayOf(InputFilter { src, start, end, _, _, _ ->
                val part = src.subSequence(start, end)
                val keep = part.filter(Persona::nameChar)
                if (keep.length == part.length) null else keep
            }, InputFilter.LengthFilter(Persona.MAX_NAME))
            background = roundRect(0x33000000, c.dpf(16), Palette.GOLD_SOFT, c.dp(1.5f))
            setPadding(c.dp(16), c.dp(12), c.dp(16), c.dp(12))
            contentDescription = "Nama tokoh"
        }
        body.addView(field, full)
        body.addView(c.label("Huruf, spasi, ’ dan -, paling banyak ${Persona.MAX_NAME} huruf.", 12f, Palette.TEXT_FAINT, Fonts.body, Gravity.CENTER),
            LinearLayout.LayoutParams(full).apply { topMargin = c.dp(6) })

        body.addView(section(c, "Kamu"))
        val row = LinearLayout(c).apply { orientation = LinearLayout.HORIZONTAL }
        val cards = HashMap<String, Pair<LinearLayout, Figure>>()
        val lead = c.label("", 14.5f, Palette.TEXT, Fonts.medium, Gravity.CENTER).apply {
            background = roundRect(0x22FFD696, c.dpf(14), Palette.GOLD_FAINT, c.dp(1))
            setPadding(c.dp(14), c.dp(12), c.dp(14), c.dp(12)); setLineSpacing(0f, 1.2f)
        }
        fun pick(g: String) {
            val old = gender
            gender = g
            // A name still at the other default follows the choice.
            val now = field.text.toString().trim()
            if (now.isEmpty() || now == Persona.defaultName(old)) { field.setText(Persona.defaultName(g)); field.setSelection(field.text.length) }
            field.hint = Persona.defaultName(g)
            for ((k, v) in cards) {
                val on = k == g
                v.first.background = roundRect(if (on) 0x3DFFD696 else Palette.CARD, c.dpf(20), if (on) Palette.GOLD else Palette.GOLD_FAINT, c.dp(if (on) 2f else 1f))
                v.second.on = on
                v.first.isSelected = on
                (v.first.getChildAt(1) as TextView).setTextColor(if (on) Palette.GOLD else Palette.TEXT)
            }
            // Set directly: label() would fit the line to the last game's player.
            lead.text = "Teman masa kecilmu yang akan pindah adalah " + (if (g == Persona.FEMALE) Persona.LEAD_MALE else Persona.LEAD_FEMALE) + "."
        }
        for ((g, name) in listOf(Persona.MALE to "Laki-laki", Persona.FEMALE to "Perempuan")) {
            val card = LinearLayout(c).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL
                setPadding(c.dp(10), c.dp(14), c.dp(10), c.dp(14))
                isClickable = true; bounceOnPress()
                setOnClickListener { haptic(); pick(g) }
                contentDescription = name
            }
            val fig = Figure(c, female = g == Persona.FEMALE)
            card.addView(fig, LinearLayout.LayoutParams(c.dp(116), c.dp(164)))
            card.addView(c.label(name, 17f, Palette.TEXT, Fonts.medium, Gravity.CENTER),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = c.dp(8) })
            cards[g] = card to fig
            row.addView(card, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (g == Persona.MALE) marginEnd = c.dp(6) else marginStart = c.dp(6)
            })
        }
        body.addView(row, full)
        body.addView(lead, LinearLayout.LayoutParams(full).apply { topMargin = c.dp(14) })
        body.addView(c.label("Nama dan pilihan ini dipakai sepanjang cerita.", 12f, Palette.TEXT_FAINT, Fonts.body, Gravity.CENTER),
            LinearLayout.LayoutParams(full).apply { topMargin = c.dp(8) })

        fun start() {
            val name = Persona.cleanName(field.text.toString(), gender)
            (c.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.hideSoftInputFromWindow(field.windowToken, 0)
            host.pop()
            onStart(name, gender)
        }
        field.setOnEditorActionListener { _, action, _ -> if (action == EditorInfo.IME_ACTION_DONE) { field.clearFocus(); (c.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.hideSoftInputFromWindow(field.windowToken, 0); true } else false }
        body.addView(c.pillButton("Mulai", filled = true) { start() },
            LinearLayout.LayoutParams(c.dp(200), ViewGroup.LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = c.dp(20) })

        pick(gender)
        host.push(host.panel("Tokohmu", body))
    }

    private fun section(c: Context, title: String) =
        c.label(title.uppercase(), 12f, Palette.GOLD, Fonts.medium).apply {
            letterSpacing = 0.15f
            setPadding(0, c.dp(16), 0, c.dp(8))
        }

    /**
     * The painted portrait (art/create_male, art/create_female) in a rounded frame, dimmed when not chosen;
     * without the file, a standing figure seen from the front: short hair and trousers, or a bob and a skirt.
     */
    @SuppressLint("ViewConstructor")
    private class Figure(context: Context, private val female: Boolean) : View(context) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
        private val path = Path()
        private val r = RectF()
        private val art = com.rudi.game.art.Art.bitmap(context, if (female) "create_female.png" else "create_male.png")
        private val artPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val src = android.graphics.Rect()
        private val clip = Path()

        var on = false
            set(v) { field = v; invalidate() }

        override fun onDraw(c: Canvas) {
            val w = width.toFloat(); val h = height.toFloat()
            if (art != null) { drawArt(c, art, w, h); return }
            val cx = w / 2f; val s = minOf(w / 1.1f, h / 1.5f)
            val base = h * 0.98f
            // A soft halo behind the chosen one.
            if (on) {
                glow.shader = android.graphics.RadialGradient(cx, h * 0.45f, w * 0.6f, 0x55FFD696, 0x00FFD696, android.graphics.Shader.TileMode.CLAMP)
                c.drawCircle(cx, h * 0.45f, w * 0.6f, glow)
            }
            p.color = if (on) Palette.GOLD else 0xB4FFF8EC.toInt()
            val sh = base - s * 1.02f            // shoulders
            val waist = base - s * 0.55f
            val hip = base - s * 0.42f
            path.reset()
            path.moveTo(cx - s * 0.3f, sh + s * 0.05f)
            path.quadTo(cx - s * 0.32f, sh - s * 0.04f, cx - s * 0.17f, sh - s * 0.05f)
            path.lineTo(cx + s * 0.17f, sh - s * 0.05f)
            path.quadTo(cx + s * 0.32f, sh - s * 0.04f, cx + s * 0.3f, sh + s * 0.05f)
            path.lineTo(cx + s * 0.21f, waist)
            if (female) { path.lineTo(cx + s * 0.33f, hip + s * 0.12f); path.lineTo(cx - s * 0.33f, hip + s * 0.12f) }
            else { path.lineTo(cx + s * 0.23f, hip); path.lineTo(cx - s * 0.23f, hip) }
            path.lineTo(cx - s * 0.21f, waist); path.close()
            // Legs: apart, trousers to the feet or legs under the skirt.
            val legTop = if (female) hip + s * 0.08f else hip - s * 0.02f
            val legW = if (female) s * 0.1f else s * 0.14f
            r.set(cx - s * 0.03f - legW, legTop, cx - s * 0.03f, base); path.addRoundRect(r, s * 0.05f, s * 0.05f, Path.Direction.CW)
            r.set(cx + s * 0.03f, legTop, cx + s * 0.03f + legW, base); path.addRoundRect(r, s * 0.05f, s * 0.05f, Path.Direction.CW)
            // Arms.
            r.set(cx - s * 0.4f, sh, cx - s * 0.28f, waist + s * 0.12f); path.addRoundRect(r, s * 0.06f, s * 0.06f, Path.Direction.CW)
            r.set(cx + s * 0.28f, sh, cx + s * 0.4f, waist + s * 0.12f); path.addRoundRect(r, s * 0.06f, s * 0.06f, Path.Direction.CW)
            // Neck and head.
            path.addRect(cx - s * 0.07f, sh - s * 0.15f, cx + s * 0.07f, sh, Path.Direction.CW)
            path.addCircle(cx, sh - s * 0.32f, s * 0.21f, Path.Direction.CW)
            c.drawPath(path, p)
            // Hair, a shade darker: a bob framing the face, or a short cut on top.
            p.color = if (on) 0xFFB98A4E.toInt() else 0x8CFFF8EC.toInt()
            path.reset()
            if (female) {
                r.set(cx - s * 0.27f, sh - s * 0.58f, cx + s * 0.27f, sh - s * 0.06f)
                path.addRoundRect(r, s * 0.25f, s * 0.2f, Path.Direction.CW)
                // Leave the face open.
                val face = Path().apply { addOval(RectF(cx - s * 0.16f, sh - s * 0.42f, cx + s * 0.16f, sh - s * 0.12f), Path.Direction.CW) }
                path.op(face, Path.Op.DIFFERENCE)
            } else {
                path.moveTo(cx - s * 0.22f, sh - s * 0.3f)
                path.quadTo(cx - s * 0.24f, sh - s * 0.58f, cx, sh - s * 0.56f)
                path.quadTo(cx + s * 0.24f, sh - s * 0.58f, cx + s * 0.22f, sh - s * 0.3f)
                path.quadTo(cx + s * 0.1f, sh - s * 0.44f, cx - s * 0.22f, sh - s * 0.3f)
            }
            c.drawPath(path, p)
        }

        /** Cover-crop from the top (the face stays in view), rounded corners, a dark veil when not chosen. */
        private fun drawArt(c: Canvas, b: android.graphics.Bitmap, w: Float, h: Float) {
            val scale = maxOf(w / b.width, h / b.height)
            val sw = (w / scale).toInt(); val sh = (h / scale).toInt()
            val left = (b.width - sw) / 2
            src.set(left, 0, left + sw, sh)
            val rad = w * 0.12f
            r.set(0f, 0f, w, h)
            clip.reset(); clip.addRoundRect(r, rad, rad, Path.Direction.CW)
            c.save(); c.clipPath(clip)
            artPaint.colorFilter = if (on) null else android.graphics.ColorMatrixColorFilter(
                android.graphics.ColorMatrix().apply { setSaturation(0.35f); postConcat(android.graphics.ColorMatrix().apply { setScale(0.6f, 0.6f, 0.65f, 1f) }) })
            c.drawBitmap(b, src, r, artPaint)
            c.restore()
            // A gold frame on the chosen one.
            p.style = Paint.Style.STROKE; p.strokeWidth = if (on) w * 0.025f else w * 0.01f
            p.color = if (on) Palette.GOLD else 0x40FFF8EC
            r.inset(p.strokeWidth / 2, p.strokeWidth / 2)
            c.drawRoundRect(r, rad, rad, p)
            p.style = Paint.Style.FILL
        }
    }
}
