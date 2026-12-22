package com.rudi.game.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View

/** A labelled on/off switch whose knob slides when tapped. */
class ToggleView(
    context: Context,
    private val name: String,
    initial: Boolean,
    private val onChange: (Boolean) -> Unit,
) : View(context) {

    var checked = initial
        private set
    private var pos = if (initial) 1f else 0f
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = TextLook.face(Fonts.medium); textSize = context.spf(16) * TextLook.scale; color = Palette.TEXT
    }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    init {
        isClickable = true
        contentDescription = "$name: ${if (initial) "aktif" else "mati"}"
        setOnClickListener { haptic(); set(!checked, notify = true) }
    }

    fun set(on: Boolean, notify: Boolean = false) {
        if (on == checked) return
        checked = on
        contentDescription = "$name: ${if (on) "aktif" else "mati"}"
        ValueAnimator.ofFloat(pos, if (on) 1f else 0f).apply {
            duration = 200
            addUpdateListener { pos = it.animatedValue as Float; invalidate() }
            start()
        }
        if (notify) onChange(on)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), (context.dp(52) * maxOf(1f, TextLook.scale)).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        val cy = height / 2f
        val baseline = cy - (labelPaint.descent() + labelPaint.ascent()) / 2f
        val trackW = context.dpf(50); val trackH = context.dpf(28)
        canvas.save()
        canvas.clipRect(0f, 0f, width - trackW - context.dpf(12), height.toFloat())
        canvas.drawText(name, 0f, baseline, labelPaint)
        canvas.restore()
        rect.set(width - trackW, cy - trackH / 2, width.toFloat(), cy + trackH / 2)
        paint.color = MenuButton.blend(Palette.TRACK, Palette.ACCENT, pos)
        canvas.drawRoundRect(rect, trackH / 2, trackH / 2, paint)
        val r = trackH / 2 - context.dpf(3)
        val kx = rect.left + trackH / 2 + (trackW - trackH) * pos
        paint.color = Palette.TEXT
        canvas.drawCircle(kx, cy, r, paint)
    }
}
