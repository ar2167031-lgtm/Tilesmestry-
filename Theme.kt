package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = CraftTealDeep,
    primaryContainer = CraftTealDark,
    onPrimaryContainer = CraftTealLight,
    secondary = Color(0xFFFBBF24),
    onSecondary = WarmAmberDark,
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = WarmAmberLight,
    tertiary = Color(0xFFFB923C),
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFF334155),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF475569),
    error = Color(0xFFF87171)
)

private val LightColorScheme = lightColorScheme(
    primary = CraftTeal,
    onPrimary = Color.White,
    primaryContainer = CraftTealLight,
    onPrimaryContainer = CraftTealDeep,
    secondary = WarmAmber,
    onSecondary = Color.White,
    secondaryContainer = WarmAmberLight,
    onSecondaryContainer = WarmAmberDark,
    tertiary = Terracotta,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaLight,
    background = CeramicBackground,
    surface = CeramicSurface,
    surfaceVariant = CeramicSurfaceVariant,
    onBackground = InkDark,
    onSurface = InkDark,
    onSurfaceVariant = SlateMuted,
    outline = OutlineLight,
    error = DangerRed,
    errorContainer = DangerRedBg
)

@Composable
fun TileMistriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
