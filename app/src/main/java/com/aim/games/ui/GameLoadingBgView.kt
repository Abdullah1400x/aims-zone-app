package com.aim.games.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View

/**
 * Lightweight subtle game-specific Canvas background for the Android loading overlay.
 * Preallocates paint objects so low-end devices incur zero per-frame allocations.
 */
class GameLoadingBgView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var gameId: String = ""
    private var colorStart: Int = Color.parseColor("#3B82F6")
    private var colorEnd: Int = Color.parseColor("#7C3AED")

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val rect = RectF()

    fun setGame(id: String, start: Int, end: Int) {
        gameId = id
        colorStart = start
        colorEnd = end
        updateShaders()
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateShaders()
    }

    private fun updateShaders() {
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        glowPaint.shader = RadialGradient(
            w * 0.8f, h * 0.2f,
            maxOf(w, h) * 0.65f,
            intArrayOf(withAlpha(colorStart, 42), withAlpha(colorEnd, 18), Color.TRANSPARENT),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.drawRect(0f, 0f, w, h, glowPaint)

        val size = minOf(w, h) * 0.64f
        val left = (w - size) * 0.5f
        val top = (h - size) * 0.5f
        val alpha = 34

        when (gameId) {
            "ludo" -> {
                val q = size * 0.42f
                val rad = size * 0.08f
                fillPaint.color = withAlpha(0xFF22C55E.toInt(), alpha)
                rect.set(left, top, left + q, top + q)
                canvas.drawRoundRect(rect, rad, rad, fillPaint)
                fillPaint.color = withAlpha(0xFFEF4444.toInt(), alpha)
                rect.set(left + size - q, top, left + size, top + q)
                canvas.drawRoundRect(rect, rad, rad, fillPaint)
                fillPaint.color = withAlpha(0xFFEAB308.toInt(), alpha)
                rect.set(left, top + size - q, left + q, top + size)
                canvas.drawRoundRect(rect, rad, rad, fillPaint)
                fillPaint.color = withAlpha(0xFF3B82F6.toInt(), alpha)
                rect.set(left + size - q, top + size - q, left + size, top + size)
                canvas.drawRoundRect(rect, rad, rad, fillPaint)
            }
            "tictactoe" -> {
                strokePaint.color = withAlpha(0xFF94A3B8.toInt(), alpha)
                strokePaint.strokeWidth = size * 0.03f
                for (i in 1..2) {
                    val x = left + size * (i / 3f)
                    val y = top + size * (i / 3f)
                    canvas.drawLine(x, top, x, top + size, strokePaint)
                    canvas.drawLine(left, y, left + size, y, strokePaint)
                }
                val cell = size / 3f
                val pad = size * 0.07f
                strokePaint.strokeWidth = size * 0.055f
                strokePaint.color = withAlpha(0xFF38BDF8.toInt(), alpha + 14)
                canvas.drawLine(left + pad, top + pad, left + cell - pad, top + cell - pad, strokePaint)
                canvas.drawLine(left + cell - pad, top + pad, left + pad, top + cell - pad, strokePaint)
                strokePaint.color = withAlpha(0xFFA78BFA.toInt(), alpha + 14)
                canvas.drawCircle(left + size * 0.5f, top + size * 0.5f, cell * 0.28f, strokePaint)
            }
            "battleship" -> {
                val cx = w * 0.5f
                val cy = h * 0.5f
                val r = size * 0.45f
                strokePaint.color = withAlpha(0xFF38BDF8.toInt(), alpha + 10)
                strokePaint.strokeWidth = 3f
                canvas.drawCircle(cx, cy, r, strokePaint)
                canvas.drawCircle(cx, cy, r * 0.66f, strokePaint)
                canvas.drawCircle(cx, cy, r * 0.33f, strokePaint)
                canvas.drawLine(cx - r, cy, cx + r, cy, strokePaint)
                canvas.drawLine(cx, cy - r, cx, cy + r, strokePaint)
            }
            "connect4" -> {
                fillPaint.color = withAlpha(0xFF1D4ED8.toInt(), alpha)
                rect.set(left, top + size * 0.1f, left + size, top + size * 0.9f)
                canvas.drawRoundRect(rect, size * 0.1f, size * 0.1f, fillPaint)
                val rad = size * 0.075f
                for (row in 0..2) {
                    for (col in 0..3) {
                        val cx = left + size * (0.18f + col * 0.21f)
                        val cy = top + size * (0.28f + row * 0.22f)
                        fillPaint.color = if ((row + col) % 2 == 0) {
                            withAlpha(0xFFEF4444.toInt(), alpha + 12)
                        } else {
                            withAlpha(0xFFFACC15.toInt(), alpha + 12)
                        }
                        canvas.drawCircle(cx, cy, rad, fillPaint)
                    }
                }
            }
            else -> {
                strokePaint.color = withAlpha(colorStart, alpha + 8)
                strokePaint.strokeWidth = size * 0.045f
                canvas.drawCircle(w * 0.5f, h * 0.5f, size * 0.42f, strokePaint)
                fillPaint.color = withAlpha(colorEnd, alpha)
                canvas.drawCircle(w * 0.5f + size * 0.18f, h * 0.5f - size * 0.18f, size * 0.16f, fillPaint)
            }
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
