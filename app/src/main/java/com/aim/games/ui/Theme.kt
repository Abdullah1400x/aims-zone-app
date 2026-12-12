package com.aim.games.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aim.games.R

val AimsDisplayFont = FontFamily(
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
    Font(R.font.space_grotesk, FontWeight.ExtraBold)
)

val AimsBodyFont = FontFamily(
    Font(R.font.manrope, FontWeight.Normal),
    Font(R.font.manrope, FontWeight.Medium),
    Font(R.font.manrope, FontWeight.SemiBold),
    Font(R.font.manrope, FontWeight.Bold)
)

val AimsMonoFont = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

val AimsBengaliFont = FontFamily(
    Font(R.font.noto_sans_bengali, FontWeight.Normal),
    Font(R.font.noto_sans_bengali, FontWeight.Bold)
)

/**
 * Unified Deep Navy / Charcoal + Electric Blue & Violet design tokens.
 */
object Brand {
    val BgVoid = Color(0xFF070B14)
    val Bg = Color(0xFF0B1120)
    val Surface = Color(0xFF121A2E)
    val SurfaceHigh = Color(0xFF1A2540)
    val SurfaceElevated = Color(0xFF233154)
    val Border = Color(0x1FFFFFFF)
    val BorderSubtle = Color(0x14FFFFFF)

    val AccentBlue = Color(0xFF3B82F6)
    val AccentSky = Color(0xFF38BDF8)
    val AccentViolet = Color(0xFF7C3AED)
    val AccentVioletLight = Color(0xFF8B5CF6)

    val Gold = AccentSky

    val TextPrimary = Color(0xFFF8FAFC)
    val TextMuted = Color(0xFF94A3B8)
    val TextSubtle = Color(0xFF64748B)

    val Success = Color(0xFF22C55E)
    val Warning = Color(0xFFF59E0B)
    val Danger = Color(0xFF2A1218)
    val DangerBorder = Color(0x4DEF4444)
    val DangerText = Color(0xFFFCA5A5)
}

private val AimsColors = darkColorScheme(
    primary = Brand.AccentBlue,
    onPrimary = Color.White,
    primaryContainer = Brand.AccentViolet,
    onPrimaryContainer = Color.White,
    secondary = Brand.AccentVioletLight,
    onSecondary = Color.White,
    tertiary = Brand.AccentSky,
    onTertiary = Brand.Bg,
    background = Brand.Bg,
    onBackground = Brand.TextPrimary,
    surface = Brand.Surface,
    onSurface = Brand.TextPrimary,
    surfaceVariant = Brand.SurfaceHigh,
    onSurfaceVariant = Brand.TextMuted,
    outline = Brand.SurfaceElevated,
    outlineVariant = Brand.BorderSubtle,
    error = Brand.DangerText,
    errorContainer = Brand.Danger,
    onErrorContainer = Brand.DangerText
)

private val AimsTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = AimsDisplayFont,
        fontSize = 26.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
        lineHeight = 32.sp,
        color = Brand.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = AimsDisplayFont,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        lineHeight = 24.sp,
        color = Brand.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = AimsBodyFont,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 20.sp,
        color = Brand.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = AimsBodyFont,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 18.sp,
        color = Brand.TextMuted
    ),
    labelMedium = TextStyle(
        fontFamily = AimsBodyFont,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp,
        color = Brand.TextMuted
    ),
    labelSmall = TextStyle(
        fontFamily = AimsBodyFont,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        color = Brand.TextPrimary
    )
)

private val AimsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun AimsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AimsColors,
        typography = AimsTypography,
        shapes = AimsShapes,
        content = content
    )
}
