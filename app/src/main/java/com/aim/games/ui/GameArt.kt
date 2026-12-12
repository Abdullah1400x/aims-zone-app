package com.aim.games.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.aim.games.data.Game

/**
 * Custom lightweight Compose Canvas motifs tailored to each game's identity
 * so cards look distinct and purposefully illustrated rather than bare emojis.
 */
@Composable
fun GameArtworkMotif(
    game: Game,
    modifier: Modifier = Modifier,
    alpha: Float = 0.28f
) {
    Canvas(modifier = modifier) {
        when (game.id) {
            "ludo" -> drawLudoMotif(alpha)
            "tictactoe" -> drawTicTacToeMotif(alpha)
            "connect4" -> drawConnect4Motif(alpha)
            "battleship" -> drawBattleshipMotif(alpha)
            "rps" -> drawRpsMotif(alpha)
            "dots" -> drawDotsMotif(alpha)
            "quizduel", "quiz" -> drawQuizMotif(alpha)
            "snake" -> drawSnakeMotif(alpha)
            "2048" -> draw2048Motif(alpha)
            "memory" -> drawMemoryMotif(alpha)
            "hangman" -> drawHangmanMotif(alpha)
            else -> drawGenericMotif(alpha)
        }
    }
}

private fun DrawScope.drawLudoMotif(alpha: Float) {
    val s = minOf(size.width, size.height) * 0.72f
    val left = size.width - s - size.width * 0.06f
    val top = (size.height - s) * 0.5f
    val quad = s * 0.4f
    val r = CornerRadius(s * 0.08f, s * 0.08f)

    drawRoundRect(Color(0xFF22C55E).copy(alpha = alpha), Offset(left, top), Size(quad, quad), r)
    drawRoundRect(Color(0xFFEF4444).copy(alpha = alpha), Offset(left + s - quad, top), Size(quad, quad), r)
    drawRoundRect(Color(0xFFEAB308).copy(alpha = alpha), Offset(left, top + s - quad), Size(quad, quad), r)
    drawRoundRect(Color(0xFF3B82F6).copy(alpha = alpha), Offset(left + s - quad, top + s - quad), Size(quad, quad), r)

    val center = Offset(left + s / 2f, top + s / 2f)
    drawCircle(Color.White.copy(alpha = alpha * 0.9f), s * 0.11f, center)
    drawCircle(Color.White.copy(alpha = alpha * 0.8f), s * 0.06f, Offset(left + quad * 0.5f, top + quad * 0.5f))
    drawCircle(Color.White.copy(alpha = alpha * 0.8f), s * 0.06f, Offset(left + s - quad * 0.5f, top + quad * 0.5f))
}

private fun DrawScope.drawTicTacToeMotif(alpha: Float) {
    val s = minOf(size.width, size.height) * 0.68f
    val left = size.width - s - size.width * 0.08f
    val top = (size.height - s) * 0.5f
    val stroke = Stroke(width = s * 0.055f, cap = StrokeCap.Round)
    val lineC = Color.White.copy(alpha = alpha * 0.65f)

    for (i in 1..2) {
        val x = left + s * (i / 3f)
        val y = top + s * (i / 3f)
        drawLine(lineC, Offset(x, top), Offset(x, top + s), strokeWidth = s * 0.03f)
        drawLine(lineC, Offset(left, y), Offset(left + s, y), strokeWidth = s * 0.03f)
    }

    val pad = s * 0.07f
    val cell = s / 3f
    // X in top-left
    drawLine(Color(0xFF38BDF8).copy(alpha = alpha * 1.3f), Offset(left + pad, top + pad), Offset(left + cell - pad, top + cell - pad), s * 0.05f, StrokeCap.Round)
    drawLine(Color(0xFF38BDF8).copy(alpha = alpha * 1.3f), Offset(left + cell - pad, top + pad), Offset(left + pad, top + cell - pad), s * 0.05f, StrokeCap.Round)
    // O in center
    drawCircle(Color(0xFFA78BFA).copy(alpha = alpha * 1.3f), cell * 0.3f, Offset(left + s / 2f, top + s / 2f), style = stroke)
    // X in bottom-right
    val bx = left + cell * 2f
    val by = top + cell * 2f
    drawLine(Color(0xFF38BDF8).copy(alpha = alpha * 1.3f), Offset(bx + pad, by + pad), Offset(bx + cell - pad, by + cell - pad), s * 0.05f, StrokeCap.Round)
    drawLine(Color(0xFF38BDF8).copy(alpha = alpha * 1.3f), Offset(bx + cell - pad, by + pad), Offset(bx + pad, by + cell - pad), s * 0.05f, StrokeCap.Round)
}

private fun DrawScope.drawConnect4Motif(alpha: Float) {
    val w = minOf(size.width, size.height) * 0.78f
    val h = w * 0.78f
    val left = size.width - w - size.width * 0.06f
    val top = (size.height - h) * 0.5f
    drawRoundRect(Color(0xFF1D4ED8).copy(alpha = alpha * 0.85f), Offset(left, top), Size(w, h), CornerRadius(w * 0.1f, w * 0.1f))
    val cols = 5
    val rows = 4
    val rad = w / (cols * 2.7f)
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val cx = left + w * ((c + 0.7f) / (cols + 0.4f))
            val cy = top + h * ((r + 0.7f) / (rows + 0.4f))
            val discColor = when {
                r == 3 && c in 1..4 -> Color(0xFFEF4444).copy(alpha = alpha * 1.4f)
                (r + c) % 2 == 0 && r >= 2 -> Color(0xFFFACC15).copy(alpha = alpha * 1.3f)
                else -> Color(0xFF070B14).copy(alpha = alpha * 0.9f)
            }
            drawCircle(discColor, rad, Offset(cx, cy))
        }
    }
}

private fun DrawScope.drawBattleshipMotif(alpha: Float) {
    val r = minOf(size.width, size.height) * 0.36f
    val cx = size.width - r - size.width * 0.12f
    val cy = size.height * 0.5f
    val ringC = Color(0xFF38BDF8).copy(alpha = alpha * 0.9f)
    drawCircle(ringC, r, Offset(cx, cy), style = Stroke(width = 2.5f))
    drawCircle(ringC, r * 0.65f, Offset(cx, cy), style = Stroke(width = 2f))
    drawCircle(ringC, r * 0.3f, Offset(cx, cy), style = Stroke(width = 2f))
    drawLine(ringC, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 1.5f)
    drawLine(ringC, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 1.5f)
    drawCircle(Color(0xFFEF4444).copy(alpha = alpha * 1.4f), r * 0.11f, Offset(cx + r * 0.42f, cy - r * 0.35f))
    drawCircle(Color(0xFF38BDF8).copy(alpha = alpha * 1.4f), r * 0.08f, Offset(cx - r * 0.45f, cy + r * 0.25f))
}

private fun DrawScope.drawRpsMotif(alpha: Float) {
    val r = minOf(size.width, size.height) * 0.16f
    val cx = size.width - r * 2.5f
    val cy = size.height * 0.5f
    drawCircle(Color(0xFF3B82F6).copy(alpha = alpha), r, Offset(cx - r * 1.2f, cy + r * 0.5f))
    drawCircle(Color(0xFF8B5CF6).copy(alpha = alpha * 1.1f), r, Offset(cx, cy - r * 0.8f))
    drawCircle(Color(0xFFEC4899).copy(alpha = alpha), r, Offset(cx + r * 1.2f, cy + r * 0.5f))
}

private fun DrawScope.drawDotsMotif(alpha: Float) {
    val s = minOf(size.width, size.height) * 0.66f
    val left = size.width - s - size.width * 0.08f
    val top = (size.height - s) * 0.5f
    val step = s / 2f
    drawRoundRect(Color(0xFF3B82F6).copy(alpha = alpha * 0.6f), Offset(left, top), Size(step, step), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFF8B5CF6).copy(alpha = alpha * 0.6f), Offset(left + step, top + step), Size(step, step), CornerRadius(6f, 6f))
    val lineC = Color(0xFF38BDF8).copy(alpha = alpha * 1.2f)
    drawLine(lineC, Offset(left, top), Offset(left + step, top), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(lineC, Offset(left, top), Offset(left, top + step), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(lineC, Offset(left + step, top), Offset(left + step, top + step), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(lineC, Offset(left, top + step), Offset(left + step, top + step), strokeWidth = 4f, cap = StrokeCap.Round)
    for (r in 0..2) for (c in 0..2) {
        drawCircle(Color.White.copy(alpha = alpha * 1.3f), s * 0.055f, Offset(left + c * step, top + r * step))
    }
}

private fun DrawScope.drawQuizMotif(alpha: Float) {
    val w = minOf(size.width, size.height) * 0.72f
    val left = size.width - w - size.width * 0.08f
    val top = size.height * 0.2f
    val barH = size.height * 0.12f
    val gap = size.height * 0.08f
    for (i in 0..2) {
        val c = if (i == 1) Color(0xFF22C55E) else Color.White
        drawRoundRect(
            color = c.copy(alpha = if (i == 1) alpha * 1.15f else alpha * 0.55f),
            topLeft = Offset(left, top + i * (barH + gap)),
            size = Size(w * (if (i == 1) 1f else 0.85f), barH),
            cornerRadius = CornerRadius(barH * 0.5f, barH * 0.5f)
        )
    }
}

private fun DrawScope.drawSnakeMotif(alpha: Float) {
    val s = minOf(size.width, size.height) * 0.72f
    val left = size.width - s - size.width * 0.08f
    val top = (size.height - s) * 0.5f
    val path = Path().apply {
        moveTo(left + s * 0.1f, top + s * 0.8f)
        lineTo(left + s * 0.5f, top + s * 0.8f)
        lineTo(left + s * 0.5f, top + s * 0.35f)
        lineTo(left + s * 0.85f, top + s * 0.35f)
    }
    drawPath(path, Color(0xFF22C55E).copy(alpha = alpha * 1.3f), style = Stroke(width = s * 0.14f, cap = StrokeCap.Round))
    drawCircle(Color(0xFFEF4444).copy(alpha = alpha * 1.4f), s * 0.09f, Offset(left + s * 0.88f, top + s * 0.75f))
}

private fun DrawScope.draw2048Motif(alpha: Float) {
    val s = minOf(size.width, size.height) * 0.68f
    val left = size.width - s - size.width * 0.08f
    val top = (size.height - s) * 0.5f
    val tile = s * 0.44f
    val gap = s * 0.12f
    val colors = listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6), Color(0xFFF59E0B), Color(0xFF38BDF8))
    var k = 0
    for (r in 0..1) for (c in 0..1) {
        drawRoundRect(
            color = colors[k++].copy(alpha = alpha * 1.15f),
            topLeft = Offset(left + c * (tile + gap), top + r * (tile + gap)),
            size = Size(tile, tile),
            cornerRadius = CornerRadius(tile * 0.22f, tile * 0.22f)
        )
    }
}

private fun DrawScope.drawMemoryMotif(alpha: Float) {
    val w = minOf(size.width, size.height) * 0.32f
    val h = w * 1.32f
    val cx = size.width - w * 1.85f
    val cy = size.height * 0.5f - h * 0.5f
    drawRoundRect(Color(0xFF8B5CF6).copy(alpha = alpha * 0.9f), Offset(cx, cy + h * 0.08f), Size(w, h), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF38BDF8).copy(alpha = alpha * 1.1f), Offset(cx + w * 0.58f, cy - h * 0.05f), Size(w, h), CornerRadius(12f, 12f))
}

private fun DrawScope.drawHangmanMotif(alpha: Float) {
    val s = minOf(size.width, size.height) * 0.66f
    val left = size.width - s - size.width * 0.1f
    val top = (size.height - s) * 0.5f
    val c = Color.White.copy(alpha = alpha * 0.9f)
    drawLine(c, Offset(left + s * 0.15f, top + s * 0.9f), Offset(left + s * 0.85f, top + s * 0.9f), 4f, StrokeCap.Round)
    drawLine(c, Offset(left + s * 0.3f, top + s * 0.9f), Offset(left + s * 0.3f, top + s * 0.1f), 4f, StrokeCap.Round)
    drawLine(c, Offset(left + s * 0.3f, top + s * 0.1f), Offset(left + s * 0.7f, top + s * 0.1f), 4f, StrokeCap.Round)
    drawCircle(Color(0xFFF43F5E).copy(alpha = alpha * 1.3f), s * 0.11f, Offset(left + s * 0.7f, top + s * 0.33f), style = Stroke(3.5f))
}

private fun DrawScope.drawGenericMotif(alpha: Float) {
    val r = minOf(size.width, size.height) * 0.3f
    drawCircle(Color.White.copy(alpha = alpha * 0.55f), r, Offset(size.width - r * 1.1f, size.height * 0.5f), style = Stroke(3f))
}
