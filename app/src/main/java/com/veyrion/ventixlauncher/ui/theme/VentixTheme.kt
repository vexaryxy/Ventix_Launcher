package com.veyrion.ventixlauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.veyrion.ventixlauncher.model.LauncherSettings

@Immutable
data class VentixExtendedColors(
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val surfaceTint: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val scrimAlpha: Float
)

val LocalVentixColors = staticCompositionLocalOf {
    VentixExtendedColors(
        primaryAccent = Color(0xFF38BDF8),
        secondaryAccent = Color(0xFF6366F1),
        surfaceTint = Color(0xFF0A1424),
        glassSurface = Color(0xB80B101B),
        glassBorder = Color(0x2EFFFFFF),
        scrimAlpha = 0.36f
    )
}

private val VentixTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
)

@Composable
fun VentixTheme(
    settings: LauncherSettings,
    content: @Composable () -> Unit
) {
    val preset = settings.themePreset
    val primaryAccent = Color(settings.customAccentHex ?: preset.primaryHex)
    val secondaryAccent = Color(preset.secondaryHex)
    val surfaceTint = Color(preset.surfaceTintHex)
    val glassSurface = surfaceTint.copy(alpha = settings.glassOpacity)
    val glassBorder = Color.White.copy(alpha = 0.16f)

    val extendedColors = VentixExtendedColors(
        primaryAccent = primaryAccent,
        secondaryAccent = secondaryAccent,
        surfaceTint = surfaceTint,
        glassSurface = glassSurface,
        glassBorder = glassBorder,
        scrimAlpha = settings.backgroundScrimAlpha
    )

    val colorScheme = darkColorScheme(
        primary = primaryAccent,
        onPrimary = Color(0xFF04101A),
        secondary = secondaryAccent,
        onSecondary = Color.White,
        background = Color(0xFF070A11),
        onBackground = Color(0xFFF8FAFC),
        surface = surfaceTint,
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = Color(0xFF151E30),
        onSurfaceVariant = Color(0xFF94A3B8),
        outline = Color(0x33FFFFFF),
        error = Color(0xFFF43F5E),
        onError = Color.White
    )

    CompositionLocalProvider(LocalVentixColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VentixTypography,
            content = content
        )
    }
}
