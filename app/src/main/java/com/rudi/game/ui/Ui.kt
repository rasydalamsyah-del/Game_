package com.rudi.game.ui

import android.animation.ObjectAnimator
import android.app.Activity
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import com.rudi.game.data.GameSettings

/** Colours shared by every screen. */
object Palette {
    val GOLD = 0xFFFFD696.toInt()
    val GOLD_SOFT = 0xB4FFD696.toInt()
    val GOLD_FAINT = 0x50FFD696.toInt()
    val TEXT = 0xFFFFF8EC.toInt()
    val TEXT_DIM = 0x99FFFFFF.toInt()
    val TEXT_FAINT = 0x85FFFFFF.toInt()  // about 5.5:1 on the night purple, readable as small print
    val PANEL = 0xFF181030.toInt()   // solid: the menu behind must not show through
    val CARD = 0x1EFFFFFF.toInt()
    val CARD_EMPTY = 0x0EFFFFFF.toInt()
    val BUTTON_FILL = 0x96140C28.toInt()
    val BUTTON_PRESSED = 0x6EFFBE78.toInt()
    val SCRIM = 0xB30A0618.toInt()
    val ACCENT = 0xFFFFAA6E.toInt()
    val TRACK = 0x3CFFFFFF.toInt()
}

object Fonts {
    val title: Typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    val body: Typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    val medium: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
}

/**
 * The player's reading choices for the whole game (Pengaturan game > Teks): one text size for
 * every screen, the "Huruf mudah dibaca" typeface, and "Teks kontras tinggi".
 */
/** "Versi 0.1.212 · build 212 · a1b2c3d": which APK this is, for bug reports (title screen, Pengaturan). */
fun versionText(): String = "Versi ${com.rudi.game.BuildConfig.VERSION_NAME} · build ${com.rudi.game.BuildConfig.BUILD} · ${com.rudi.game.BuildConfig.COMMIT}"

object TextLook {
    /** Kecil, Sedang, Besar. */
    val SCALES = floatArrayOf(0.9f, 1f, 1.2f)
    val SIZE_NAMES = listOf("Kecil", "Sedang", "Besar")

    var scale = 1f; private set
    var readable = false; private set
    var contrast = false; private set
    private var regular: Typeface? = null
    private var bold: Typeface? = null

    fun load(c: Context) {
        val s = GameSettings(c)
        scale = SCALES[s.textScale.coerceIn(0, 2)]
        readable = s.readableFont
        contrast = s.highContrast
        if (readable && regular == null) runCatching {
            regular = Typeface.createFromAsset(c.assets, "fonts/AtkinsonHyperlegible-Regular.ttf")
            bold = Typeface.createFromAsset(c.assets, "fonts/AtkinsonHyperlegible-Bold.ttf")
        }
    }

    /** [face] as the player wants it: the readable typeface when chosen (bold for any bold or medium face). */
    fun face(face: Typeface, strong: Boolean = face.isBold || face == Fonts.medium || face == Fonts.title): Typeface {
        if (!readable) return face
        return (if (strong) bold else regular) ?: face
    }
}

fun Context.dp(v: Number): Int = (v.toFloat() * resources.displayMetrics.density + 0.5f).toInt()
fun Context.dpf(v: Number): Float = v.toFloat() * resources.displayMetrics.density
fun Context.spf(v: Number): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v.toFloat(), resources.displayMetrics)

fun Context.label(
    str: String,
    sizeSp: Float,
    color: Int = Palette.TEXT,
    typeface: Typeface = Fonts.body,
    gravity: Int = Gravity.START,
): TextView = TextView(this).apply {
    // Story words (names, {nama}) fitted to the player; unchanged for menu text.
    text = com.rudi.game.story.Persona.text(str)
    setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp * TextLook.scale)
    setTextColor(if (TextLook.contrast && android.graphics.Color.alpha(color) < 0xF0) (color or 0xFF000000.toInt()) else color)
    this.typeface = TextLook.face(typeface)
    this.gravity = gravity
}

fun roundRect(fill: Int, radius: Float, stroke: Int = 0, strokePx: Int = 0): GradientDrawable =
    GradientDrawable().apply {
        setColor(fill)
        cornerRadius = radius
        if (strokePx > 0) setStroke(strokePx, stroke)
    }

/** Shrinks a view slightly while it is held down: the press feedback used everywhere. */
@SuppressLint("ClickableViewAccessibility")
fun View.bounceOnPress() {
    setOnTouchListener { v, e ->
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN ->
                v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(90).start()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                v.animate().scaleX(1f).scaleY(1f).setDuration(180).start()
        }
        false
    }
}

/** A short vibration on tap, if the player left "Getar saat ketuk" on. */
fun View.haptic() {
    if (GameSettings(context).vibrate) {
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }
}

/** A firmer one when a choice that shapes the story is made (a reply, a scene choice). */
fun View.hapticChoice() {
    if (GameSettings(context).vibrate) {
        performHapticFeedback(if (android.os.Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS)
    }
}

/** Side-to-side wiggle, used for "not available" taps; also felt, as a refusal. */
fun View.shake() {
    if (GameSettings(context).vibrate && android.os.Build.VERSION.SDK_INT >= 30) performHapticFeedback(HapticFeedbackConstants.REJECT)
    val d = context.dpf(10)
    ObjectAnimator.ofFloat(this, "translationX", 0f, -d, d, -d * 0.7f, d * 0.7f, -d * 0.3f, d * 0.3f, 0f)
        .setDuration(380)
        .start()
}

/** A small outlined pill button used in dialogs and panels. */
fun Context.pillButton(text: String, filled: Boolean = false, onClick: () -> Unit): TextView =
    label(text, 16f, if (filled) 0xFF1E1230.toInt() else Palette.TEXT, Fonts.medium, Gravity.CENTER).apply {
        background = roundRect(
            if (filled) Palette.GOLD else 0x22FFFFFF,
            dpf(24), Palette.GOLD_SOFT, dp(1.5f),
        )
        setPadding(dp(22), dp(12), dp(22), dp(12))
        isClickable = true
        bounceOnPress()
        setOnClickListener { haptic(); onClick() }
    }

/** Hide the status and navigation bars for a full-screen game look. */
@Suppress("DEPRECATION")
fun Activity.goImmersive() {
    window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        or View.SYSTEM_UI_FLAG_FULLSCREEN
        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
}

/** Switches a pill button between its outlined and filled look. */
fun TextView.setActivePill(active: Boolean) {
    background = roundRect(if (active) Palette.GOLD else 0x22FFFFFF, context.dpf(24), Palette.GOLD_SOFT, context.dp(1.5f))
    setTextColor(if (active) 0xFF1E1230.toInt() else Palette.TEXT)
}

/**
 * Android 15 and later draw every app edge to edge. The game hides the system bars,
 * but a camera cutout, or bars that come back for a moment after a swipe, must not
 * cover its buttons: pad the screen by whatever the system still occupies.
 */
fun Activity.keepClearOfSystemBars(root: View) {
    root.setOnApplyWindowInsetsListener { v, ins ->
        val top: Int; val bottom: Int; val left: Int; val right: Int
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            val t = android.view.WindowInsets.Type.navigationBars() or android.view.WindowInsets.Type.displayCutout()
            val i = ins.getInsets(t)
            // The keyboard too: a form's button (Simpan in Memo, Kirim in Pay) stays above it.
            val ime = ins.getInsets(android.view.WindowInsets.Type.ime())
            top = i.top; bottom = maxOf(i.bottom, ime.bottom); left = i.left; right = i.right
        } else {
            @Suppress("DEPRECATION")
            val cut = if (android.os.Build.VERSION.SDK_INT >= 28) ins.displayCutout else null
            @Suppress("DEPRECATION")
            bottom = ins.systemWindowInsetBottom
            top = cut?.safeInsetTop ?: 0; left = cut?.safeInsetLeft ?: 0; right = cut?.safeInsetRight ?: 0
        }
        v.setPadding(left, top, right, bottom)
        ins
    }
    root.setBackgroundColor(0xFF000000.toInt())
}
