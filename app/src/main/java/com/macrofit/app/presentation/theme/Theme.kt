package com.macrofit.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Exact MacroFit Figma design tokens (node 2:5)
object MacroFitColors {
    val NeonLime = Color(0xFFB9F52C)
    val SecondaryLime = Color(0xFFA6E51B)
    val SoftLimeTint = Color(0xFFE8F6D1)

    val LightBackground = Color(0xFFF5F6F2)
    val PureWhite = Color(0xFFFFFFFF)
    val PureBlack = Color(0xFF000000)

    val DarkCanvas = Color(0xFF12150F)
    val DarkSurface = Color(0xFF272D22)
    val DarkOutlineFill = Color(0xFF242424)
    val DarkOutlineBorder = Color(0xFF596151)

    val LightOutlineBorder = Color(0xFFDEE3D7)
    val ProgressTrack = Color(0xFFDFE4D8)

    val TextPrimary = Color(0xFF10120E)
    val TextMuted = Color(0xFF566050)
    val NavInactive = Color(0xFF596151)
    val TextOnDarkMuted = Color(0xFFC1C8B9)

    val DangerRed = Color(0xFFC62828)
    val DangerTint = Color(0xFFFDECEC)
}

private val MacroFitLightColorScheme = lightColorScheme(
    primary = MacroFitColors.NeonLime,
    onPrimary = MacroFitColors.PureBlack,
    primaryContainer = MacroFitColors.SoftLimeTint,
    onPrimaryContainer = MacroFitColors.TextPrimary,
    secondary = MacroFitColors.SecondaryLime,
    onSecondary = MacroFitColors.PureBlack,
    background = MacroFitColors.LightBackground,
    onBackground = MacroFitColors.TextPrimary,
    surface = MacroFitColors.PureWhite,
    onSurface = MacroFitColors.TextPrimary,
    surfaceVariant = MacroFitColors.LightBackground,
    onSurfaceVariant = MacroFitColors.TextMuted,
    outline = MacroFitColors.LightOutlineBorder,
    error = MacroFitColors.DangerRed,
    onError = MacroFitColors.PureWhite
)

private val MacroFitTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 43.sp,
        lineHeight = 52.sp,
        letterSpacing = (-1.2).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 46.sp,
        letterSpacing = (-1.06).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.9).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.7).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.6).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.8.sp
    )
)

@Composable
fun MacroFitTheme(content: @Composable () -> Unit) {
    // Light mode only for standard screens per MacroFit specification.
    MaterialTheme(
        colorScheme = MacroFitLightColorScheme,
        typography = MacroFitTypography,
        content = content
    )
}
