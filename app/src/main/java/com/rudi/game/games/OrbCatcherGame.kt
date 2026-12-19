package com.rudi.game.games

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import com.rudi.game.engine.Game
import kotlin.random.Random

/**
 * Placeholder game: move the tray with your finger, catch the gold orbs,
 * dodge the red ones. Three misses of red and the round ends; tap to restart.
 *
 * Replace this whole file with the real game later.
 */
class OrbCatcherGame : Game {

    private enum class State { READY, PLAYING, OVER }

    private data class Orb(var x: Float, var y: Float, val r: Float, val speed: Float, val bad: Boolean)
    private data class Star(val x: Float, var y: Float, val speed: Float, val size: Float)

    private var width = 1f
    private var height = 1f

    private var state = State.READY
    private var score = 0
    private var best = 0
    private var lives = 3
    private var spawnTimer = 0f
    private var elapsed = 0f

    private var trayX = 0f
    private var trayW = 0f
    private var trayH = 0f
    private var trayY = 0f

    private val orbs = mutableListOf<Orb>()
    private val stars = mutableListOf<Star>()

    private val bgPaint = Paint().apply { color = Color.rgb(12, 14, 32) }
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(160, 255, 255, 255) }
    private val goodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 200, 40) }
    private val badPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(235, 60, 70) }
    private val trayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(80, 200, 255) }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }
    private val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val trayRect = RectF()

    override fun onSizeChanged(width: Int, height: Int) {
        this.width = width.toFloat()
        this.height = height.toFloat()
        trayW = this.width * 0.22f
        trayH = this.height * 0.02f
        trayY = this.height * 0.88f
        if (trayX == 0f) trayX = this.width / 2f
        textPaint.textSize = this.width * 0.07f
        hudPaint.textSize = this.width * 0.05f
        if (stars.isEmpty()) {
            repeat(60) {
                stars += Star(
                    Random.nextFloat() * this.width,
                    Random.nextFloat() * this.height,
                    20f + Random.nextFloat() * 60f,
                    1f + Random.nextFloat() * 3f
                )
            }
        }
    }

    private fun startRound() {
        state = State.PLAYING
        score = 0
        lives = 3
        elapsed = 0f
        spawnTimer = 0f
        orbs.clear()
    }

    override fun update(dt: Float) {
        for (s in stars) {
            s.y += s.speed * dt
            if (s.y > height) s.y -= height
        }
        if (state != State.PLAYING) return

        elapsed += dt
        // Difficulty ramps up with time.
        val difficulty = 1f + elapsed / 30f

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            spawnTimer = (0.9f / difficulty).coerceAtLeast(0.25f)
            val r = width * (0.03f + Random.nextFloat() * 0.02f)
            orbs += Orb(
                x = r + Random.nextFloat() * (width - 2 * r),
                y = -r,
                r = r,
                speed = height * (0.25f + Random.nextFloat() * 0.15f) * difficulty,
                bad = Random.nextFloat() < 0.3f
            )
        }

        val left = trayX - trayW / 2
        val right = trayX + trayW / 2
        val iter = orbs.iterator()
        while (iter.hasNext()) {
            val o = iter.next()
            o.y += o.speed * dt
            val caught = o.y + o.r >= trayY && o.y - o.r <= trayY + trayH &&
                o.x + o.r >= left && o.x - o.r <= right
            if (caught) {
                if (o.bad) loseLife() else score++
                iter.remove()
            } else if (o.y - o.r > height) {
                iter.remove()
            }
        }
    }

    private fun loseLife() {
        lives--
        if (lives <= 0) {
            state = State.OVER
            if (score > best) best = score
        }
    }

    override fun draw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width, height, bgPaint)
        for (s in stars) canvas.drawCircle(s.x, s.y, s.size, starPaint)

        for (o in orbs) canvas.drawCircle(o.x, o.y, o.r, if (o.bad) badPaint else goodPaint)

        trayRect.set(trayX - trayW / 2, trayY, trayX + trayW / 2, trayY + trayH)
        canvas.drawRoundRect(trayRect, trayH, trayH, trayPaint)

        val pad = width * 0.04f
        hudPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Skor: $score", pad, pad + hudPaint.textSize, hudPaint)
        hudPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Nyawa: $lives", width - pad, pad + hudPaint.textSize, hudPaint)

        val cy = height * 0.42f
        when (state) {
            State.READY -> {
                canvas.drawText("Tangkap bola emas", width / 2, cy, textPaint)
                canvas.drawText("Hindari bola merah", width / 2, cy + textPaint.textSize * 1.3f, textPaint)
                canvas.drawText("Sentuh untuk mulai", width / 2, cy + textPaint.textSize * 3f, textPaint)
            }
            State.OVER -> {
                canvas.drawText("Game Over", width / 2, cy, textPaint)
                canvas.drawText("Skor: $score   Terbaik: $best", width / 2, cy + textPaint.textSize * 1.3f, textPaint)
                canvas.drawText("Sentuh untuk main lagi", width / 2, cy + textPaint.textSize * 3f, textPaint)
            }
            State.PLAYING -> Unit
        }
    }

    override fun onTouch(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (state != State.PLAYING) {
                    startRound()
                    return true
                }
                trayX = event.x.coerceIn(trayW / 2, width - trayW / 2)
            }
            MotionEvent.ACTION_MOVE -> {
                trayX = event.x.coerceIn(trayW / 2, width - trayW / 2)
            }
        }
        return true
    }
}
