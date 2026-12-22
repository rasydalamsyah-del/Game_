package com.rudi.game.ui

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View

/** A labelled slider: name on the left, value text on the right, gold track below. */
class SliderView(
    context: Context,
    private val name: String,
    private val min: Int,
    private val max: Int,
    initial: Int,
    private val format: (Int) -> String,
    private val onChange: (Int) -> Unit,
) : View(context) {

    var value = initial.coerceIn(min, max)
        private set

    private var grow = 0f
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = TextLook.face(Fonts.medium); textSize = context.spf(16) * TextLook.scale; color = Palette.TEXT
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = TextLook.face(Fonts.body); textSize = context.spf(14) * TextLook.scale; color = Palette.GOLD; textAlign = Paint.Align.RIGHT
    }
    private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; strokeWidth = context.dpf(5) }
    private val knob = Paint(Paint.ANTI_ALIAS_FLAG)

    init { contentDescription = "$name: ${format(value)}" }

    fun setValue(v: Int) { value = v.coerceIn(min, max); invalidate() }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), (context.dp(70) * maxOf(1f, TextLook.scale)).toInt())
    }

    private val pad get() = context.dpf(12)
    private val trackY get() = context.dpf(50)

    override fun onDraw(canvas: Canvas) {
        canvas.drawText(name, 0f, context.dpf(20), labelPaint)
        canvas.drawText(format(value), width.toFloat(), context.dpf(20), valuePaint)
        val x0 = pad; val x1 = width - pad
        val frac = (value - min).toFloat() / (max - min)
        val xv = x0 + (x1 - x0) * frac
        track.color = Palette.TRACK
        canvas.drawLine(x0, trackY, x1, trackY, track)
        track.color = Palette.ACCENT
        canvas.drawLine(x0, trackY, xv, trackY, track)
        knob.color = 0x40FFD696
        canvas.drawCircle(xv, trackY, context.dpf(10 + 8 * grow), knob)
        knob.color = Palette.TEXT
        canvas.drawCircle(xv, trackY, context.dpf(9 + 2 * grow), knob)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                animateGrow(1f); update(event.x)
            }
            MotionEvent.ACTION_MOVE -> update(event.x)
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                animateGrow(0f)
            }
        }
        return true
    }

    private fun update(x: Float) {
        val frac = ((x - pad) / (width - 2 * pad)).coerceIn(0f, 1f)
        val v = min + Math.round(frac * (max - min))
        if (v != value) {
            value = v
            contentDescription = "$name: ${format(v)}"
            invalidate()
            onChange(v)
        }
    }

    private fun animateGrow(to: Float) {
        ValueAnimator.ofFloat(grow, to).apply {
            duration = 150
            addUpdateListener { grow = it.animatedValue as Float; invalidate() }
            start()
        }
    }
}
