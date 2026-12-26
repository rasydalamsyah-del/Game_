package com.rudi.game.ui

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator

/**
 * A main-menu button: translucent pill with a gold outline, a dot, the label
 * and a chevron. Pressing it shrinks it slightly and warms it with a glow.
 */
class MenuButton(context: Context, private val text: String) : View(context) {

    private var press = 0f
    private var anim: ValueAnimator? = null
    private val rect = RectF()
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = context.dpf(1.5f)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = TextLook.face(Fonts.medium)
        textSize = context.spf(19) * TextLook.scale
    }
    private val chevron = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = context.dpf(2)
        strokeCap = Paint.Cap.ROUND
    }

    init {
        isClickable = true
        contentDescription = text
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), (context.dp(52) * maxOf(1f, TextLook.scale)).toInt())
    }

    /** A short line shown on the right while the button is disabled, e.g. "Belum ada simpanan". */
    var disabledNote: String = ""
        set(v) { field = v; invalidate() }
    /** A small line under the label while the button works (Lanjutkan: "Hari 23 · Kafe"). */
    var note: String = ""
        set(v) { field = v; contentDescription = if (v.isEmpty()) null else "$text, $v"; invalidate() }
    private val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.RIGHT; color = 0xCCFFECDC.toInt() }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        // Disabled buttons (e.g. Continue with no save yet) sit on a solid dark base, so the
        // city behind never shows through, and their content is drawn faded.
        val sw = stroke.strokeWidth
        rect.set(sw, sw, width - sw, height - sw)
        val r = rect.height() / 2f
        if (!isEnabled) { fill.color = 0xF0140C24.toInt(); canvas.drawRoundRect(rect, r, r, fill) }
        val layer = if (!isEnabled) canvas.saveLayerAlpha(0f, 0f, width.toFloat(), height.toFloat(), 105) else -1
        fill.color = blend(Palette.BUTTON_FILL, Palette.BUTTON_PRESSED, press)
        canvas.drawRoundRect(rect, r, r, fill)
        stroke.color = blend(Palette.GOLD_SOFT, Palette.GOLD, press)
        canvas.drawRoundRect(rect, r, r, stroke)

        val cy = height / 2f
        fill.color = Palette.GOLD
        canvas.drawCircle(context.dpf(22), cy, context.dpf(4f + 1.5f * press), fill)

        textPaint.color = Palette.TEXT
        var baseline = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        // On a narrow phone the note ("Belum ada simpanan") would run into the label: it goes under it.
        notePaint.textSize = textPaint.textSize * 0.62f
        val shownNote = if (isEnabled) note else disabledNote
        val noteBelow = shownNote.isNotEmpty() && (isEnabled ||
            width - context.dpf(44) - notePaint.measureText(disabledNote) < context.dpf(40) + textPaint.measureText(text) + context.dpf(12))
        if (noteBelow) baseline -= textPaint.textSize * 0.32f
        canvas.drawText(text, context.dpf(40), baseline, textPaint)

        chevron.color = blend(0xB4FFE2B4.toInt(), Palette.GOLD, press)
        val cx = width - context.dpf(26) + context.dpf(4) * press
        val s = context.dpf(5)
        canvas.drawLine(cx - s / 2, cy - s, cx + s / 2, cy, chevron)
        canvas.drawLine(cx + s / 2, cy, cx - s / 2, cy + s, chevron)
        if (layer >= 0) canvas.restoreToCount(layer)
        if (shownNote.isNotEmpty()) {
            if (noteBelow) {
                notePaint.textAlign = Paint.Align.LEFT
                canvas.drawText(shownNote, context.dpf(40), baseline + textPaint.textSize * 0.78f, notePaint)
                notePaint.textAlign = Paint.Align.RIGHT
            } else canvas.drawText(disabledNote, width - context.dpf(44), baseline, notePaint)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                animatePress(1f)
                animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start()
            }
            MotionEvent.ACTION_UP -> {
                release()
                if (event.x in 0f..width.toFloat() && event.y in 0f..height.toFloat()) {
                    haptic()
                    performClick()
                }
            }
            MotionEvent.ACTION_CANCEL -> release()
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    private fun release() {
        animatePress(0f)
        animate().scaleX(1f).scaleY(1f).setDuration(200).start()
    }

    private fun animatePress(to: Float) {
        anim?.cancel()
        anim = ValueAnimator.ofFloat(press, to).apply {
            duration = if (to > press) 90 else 320
            interpolator = DecelerateInterpolator()
            addUpdateListener { press = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    companion object {
        fun blend(a: Int, b: Int, t: Float): Int {
            fun ch(shift: Int): Int {
                val x = (a ushr shift) and 0xFF
                val y = (b ushr shift) and 0xFF
                return (x + (y - x) * t).toInt().coerceIn(0, 255)
            }
            return (ch(24) shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
        }
    }
}
