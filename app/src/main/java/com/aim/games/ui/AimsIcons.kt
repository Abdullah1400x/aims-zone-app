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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Custom crafted vector iconography for bottom navigation tabs and utility actions.
 * Consistent stroke weights, Deep Navy + Electric Blue + Violet styling, zero emojis.
 */
@Composable
fun AimsNavIcon(
    tabIndex: Int,
    selected: Boolean,
    tint: Color,
    contentDescriptionText: String,
    modifier: Modifier = Modifier
) {
    val accent = if (selected) Brand.AccentVioletLight else tint.copy(alpha = 0.72f)
    Canvas(
        modifier = modifier.semantics { contentDescription = contentDescriptionText }
    ) {
        val w = size.width
        val h = size.height
        val sw = w * 0.085f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (tabIndex) {
            // 0: Home — sleek faceted arena shelter + portal door
            0 -> {
                val house = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.44f)
                    lineTo(w * 0.86f, h * 0.82f)
                    quadraticBezierTo(w * 0.86f, h * 0.88f, w * 0.80f, h * 0.88f)
                    lineTo(w * 0.20f, h * 0.88f)
                    quadraticBezierTo(w * 0.14f, h * 0.88f, w * 0.14f, h * 0.82f)
                    lineTo(w * 0.14f, h * 0.44f)
                    close()
                }
                if (selected) {
                    drawPath(house, color = tint.copy(alpha = 0.22f), style = Fill)
                }
                drawPath(house, color = tint, style = stroke)
                drawRoundRect(
                    color = if (selected) accent else tint,
                    topLeft = Offset(w * 0.41f, h * 0.58f),
                    size = Size(w * 0.18f, h * 0.29f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                    style = if (selected) Fill else stroke
                )
            }

            // 1: Games — modern compact controller with D-pad + dual buttons
            1 -> {
                val bodyTop = h * 0.28f
                val bodyH = h * 0.46f
                if (selected) {
                    drawRoundRect(
                        color = tint.copy(alpha = 0.22f),
                        topLeft = Offset(w * 0.10f, bodyTop),
                        size = Size(w * 0.80f, bodyH),
                        cornerRadius = CornerRadius(h * 0.22f, h * 0.22f)
                    )
                }
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.10f, bodyTop),
                    size = Size(w * 0.80f, bodyH),
                    cornerRadius = CornerRadius(h * 0.22f, h * 0.22f),
                    style = stroke
                )
                // Left D-pad cross
                drawLine(
                    color = tint,
                    start = Offset(w * 0.30f, h * 0.43f),
                    end = Offset(w * 0.30f, h * 0.59f),
                    strokeWidth = sw,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.22f, h * 0.51f),
                    end = Offset(w * 0.38f, h * 0.51f),
                    strokeWidth = sw,
                    cap = StrokeCap.Round
                )
                // Right action buttons
                drawCircle(
                    color = if (selected) Brand.AccentSky else tint,
                    radius = w * 0.055f,
                    center = Offset(w * 0.65f, h * 0.56f)
                )
                drawCircle(
                    color = accent,
                    radius = w * 0.055f,
                    center = Offset(w * 0.76f, h * 0.45f)
                )
            }

            // 2: Multiplayer — dual arena nodes linked by live bridge
            2 -> {
                val leftCx = w * 0.31f
                val rightCx = w * 0.69f
                val headY = h * 0.34f
                if (selected) {
                    drawCircle(tint.copy(alpha = 0.24f), w * 0.13f, Offset(leftCx, headY))
                    drawCircle(accent.copy(alpha = 0.24f), w * 0.13f, Offset(rightCx, headY))
                }
                drawCircle(tint, w * 0.12f, Offset(leftCx, headY), style = stroke)
                drawCircle(if (selected) accent else tint, w * 0.12f, Offset(rightCx, headY), style = stroke)

                val leftArc = Path().apply {
                    moveTo(w * 0.12f, h * 0.82f)
                    quadraticBezierTo(leftCx, h * 0.54f, w * 0.50f, h * 0.82f)
                }
                val rightArc = Path().apply {
                    moveTo(w * 0.50f, h * 0.82f)
                    quadraticBezierTo(rightCx, h * 0.54f, w * 0.88f, h * 0.82f)
                }
                drawPath(leftArc, color = tint, style = stroke)
                drawPath(rightArc, color = if (selected) accent else tint, style = stroke)
                // Center sync pulse dot
                drawCircle(
                    color = if (selected) Brand.AccentSky else tint,
                    radius = w * 0.055f,
                    center = Offset(w * 0.50f, h * 0.22f)
                )
            }

            // 3: Profile — clean framed user emblem
            else -> {
                if (selected) {
                    drawCircle(tint.copy(alpha = 0.22f), w * 0.38f, Offset(w * 0.50f, h * 0.50f))
                }
                drawCircle(tint, w * 0.38f, Offset(w * 0.50f, h * 0.50f), style = stroke)
                drawCircle(
                    color = if (selected) Brand.AccentSky else tint,
                    radius = w * 0.12f,
                    center = Offset(w * 0.50f, h * 0.38f),
                    style = if (selected) Fill else stroke
                )
                val shoulders = Path().apply {
                    moveTo(w * 0.27f, h * 0.76f)
                    quadraticBezierTo(w * 0.50f, h * 0.56f, w * 0.73f, h * 0.76f)
                }
                drawPath(shoulders, color = tint, style = stroke)
            }
        }
    }
}

/**
 * Custom vector artwork for Profile -> Invite Friends card:
 * dual connected player emblems linked by an Electric Blue / Violet arc.
 */
@Composable
fun AimsInviteArt(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.semantics { contentDescription = "Invite friends artwork" }
    ) {
        val w = size.width
        val h = size.height
        val sw = w * 0.065f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        val arc = Path().apply {
            moveTo(w * 0.30f, h * 0.30f)
            quadraticBezierTo(w * 0.50f, h * 0.12f, w * 0.70f, h * 0.30f)
        }
        drawPath(arc, color = Brand.AccentSky, style = stroke)

        drawCircle(Brand.AccentBlue.copy(alpha = 0.22f), w * 0.12f, Offset(w * 0.30f, h * 0.42f))
        drawCircle(Brand.AccentBlue, w * 0.12f, Offset(w * 0.30f, h * 0.42f), style = stroke)

        drawCircle(Brand.AccentViolet.copy(alpha = 0.24f), w * 0.12f, Offset(w * 0.70f, h * 0.42f))
        drawCircle(Brand.AccentVioletLight, w * 0.12f, Offset(w * 0.70f, h * 0.42f), style = stroke)

        val leftShoulder = Path().apply {
            moveTo(w * 0.13f, h * 0.80f)
            quadraticBezierTo(w * 0.30f, h * 0.60f, w * 0.47f, h * 0.80f)
        }
        val rightShoulder = Path().apply {
            moveTo(w * 0.53f, h * 0.80f)
            quadraticBezierTo(w * 0.70f, h * 0.60f, w * 0.87f, h * 0.80f)
        }
        drawPath(leftShoulder, color = Brand.AccentSky, style = stroke)
        drawPath(rightShoulder, color = Brand.AccentVioletLight, style = stroke)

        drawCircle(color = Color.White, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.21f))
    }
}

@Composable
fun AimsShareIcon(
    tint: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.10f
        drawLine(tint, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.24f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.76f), strokeWidth = sw, cap = StrokeCap.Round)
        drawCircle(tint, w * 0.12f, Offset(w * 0.24f, h * 0.50f))
        drawCircle(tint, w * 0.12f, Offset(w * 0.74f, h * 0.22f))
        drawCircle(tint, w * 0.12f, Offset(w * 0.74f, h * 0.78f))
    }
}

@Composable
fun AimsCopyIcon(
    tint: Color = Brand.TextPrimary,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.34f, h * 0.30f),
            size = Size(w * 0.50f, h * 0.56f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = stroke
        )
        val backSheet = Path().apply {
            moveTo(w * 0.24f, h * 0.66f)
            lineTo(w * 0.18f, h * 0.66f)
            lineTo(w * 0.18f, h * 0.16f)
            lineTo(w * 0.62f, h * 0.16f)
            lineTo(w * 0.62f, h * 0.22f)
        }
        drawPath(backSheet, color = tint, style = stroke)
    }
}
