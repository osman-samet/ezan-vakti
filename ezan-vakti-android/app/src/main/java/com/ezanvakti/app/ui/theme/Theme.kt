package com.ezanvakti.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val EmeraldDeep = Color(0xFF06231B)
val EmeraldSurface = Color(0xFF0C3529)
val EmeraldCard = Color(0xFF124637)
val EmeraldBorder = Color(0xFF216651)
val GoldRich = Color(0xFFD4AF37)
val GoldSoft = Color(0xFFF3E5AB)
val IvoryWhite = Color(0xFFFAF8F3)
val MutedSage = Color(0xFFB7CFC6)
val AlertRed = Color(0xFFB91C1C)
val AlertRedLight = Color(0xFFFEE2E2)
val SuccessGreen = Color(0xFF16A34A)

private val EzanColorScheme = darkColorScheme(
    primary = GoldRich,
    onPrimary = EmeraldDeep,
    secondary = EmeraldCard,
    onSecondary = IvoryWhite,
    background = EmeraldDeep,
    onBackground = IvoryWhite,
    surface = EmeraldSurface,
    onSurface = IvoryWhite,
    surfaceVariant = EmeraldCard,
    onSurfaceVariant = MutedSage,
    outline = EmeraldBorder,
    error = AlertRed,
    onError = IvoryWhite
)

private val EzanTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 46.sp,
        lineHeight = 52.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 25.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    )
)

@Composable
fun EzanVaktiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EzanColorScheme,
        typography = EzanTypography,
        content = content
    )
}
