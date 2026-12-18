package com.ardy.arenglish.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ardy.arenglish.domain.model.AppThemeMode
import com.ardy.arenglish.domain.model.UserSettings

private fun buildColorScheme(settings: UserSettings): ColorScheme {
    val accent = Color(settings.customAccentArgb.toInt())
    val base = when (settings.themeMode) {
        AppThemeMode.LIGHT -> lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = Color(0xFF334155),
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFF1F5F9),
            onBackground = Color(0xFF0F172A),
            onSurface = Color(0xFF0F172A),
            outline = Color(0xFFE2E8F0)
        )
        AppThemeMode.DARK -> darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = Color(0xFF94A3B8),
            background = Color(0xFF0B1120),
            surface = Color(0xFF111827),
            surfaceVariant = Color(0xFF1E293B),
            onBackground = Color(0xFFF1F5F9),
            onSurface = Color(0xFFF1F5F9),
            outline = Color(0xFF334155)
        )
        AppThemeMode.SEPIA -> lightColorScheme(
            primary = Color(0xFF8B4513),
            onPrimary = Color(0xFFFFFBF2),
            secondary = Color(0xFF6B4F35),
            background = Color(0xFFFBF5E8),
            surface = Color(0xFFFFFAF0),
            surfaceVariant = Color(0xFFF3E8D2),
            onBackground = Color(0xFF2D2218),
            onSurface = Color(0xFF2D2218),
            outline = Color(0xFFE0D0B4)
        )
        AppThemeMode.OCEAN -> darkColorScheme(
            primary = Color(0xFF38BDF8),
            onPrimary = Color(0xFF082F49),
            secondary = Color(0xFF7DD3FC),
            background = Color(0xFF071928),
            surface = Color(0xFF0C2438),
            surfaceVariant = Color(0xFF12334D),
            onBackground = Color(0xFFE0F2FE),
            onSurface = Color(0xFFE0F2FE),
            outline = Color(0xFF1E496B)
        )
        AppThemeMode.FOREST -> darkColorScheme(
            primary = Color(0xFF34D399),
            onPrimary = Color(0xFF022C22),
            secondary = Color(0xFF6EE7B7),
            background = Color(0xFF061A14),
            surface = Color(0xFF0B261E),
            surfaceVariant = Color(0xFF12382D),
            onBackground = Color(0xFFECFDF5),
            onSurface = Color(0xFFECFDF5),
            outline = Color(0xFF1F4E40)
        )
    }

    return if (!settings.highContrast) {
        base
    } else if (settings.themeMode == AppThemeMode.LIGHT || settings.themeMode == AppThemeMode.SEPIA) {
        base.copy(
            background = Color.White,
            surface = Color.White,
            onBackground = Color.Black,
            onSurface = Color.Black,
            outline = Color.Black
        )
    } else {
        base.copy(
            background = Color.Black,
            surface = Color(0xFF0A0A0A),
            onBackground = Color.White,
            onSurface = Color.White,
            outline = Color.White
        )
    }
}

private fun scaledTypography(scale: Float): Typography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = (24 * scale).sp,
        lineHeight = (30 * scale).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = (20 * scale).sp,
        lineHeight = (26 * scale).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = (16 * scale).sp,
        lineHeight = (22 * scale).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = (16 * scale).sp,
        lineHeight = (24 * scale).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = (14 * scale).sp,
        lineHeight = (20 * scale).sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = (12 * scale).sp,
        lineHeight = (16 * scale).sp
    )
)

@Composable
fun ArEnglishTheme(
    settings: UserSettings,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = buildColorScheme(settings),
        typography = scaledTypography(settings.fontScale),
        content = content
    )
}
