package com.example.ternakku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ForestGreenLight,
    onPrimary = Color(0xFF0A2419),
    primaryContainer = ForestGreenDark,
    onPrimaryContainer = ForestGreenContainer,
    secondary = WarmAmber,
    onSecondary = CharcoalText,
    secondaryContainer = Color(0xFF4A2B0E),
    onSecondaryContainer = WarmAmberContainer,
    tertiary = WarmAmber,
    onTertiary = CharcoalText,
    background = SurfaceDark,
    onBackground = TextPrimaryDark,
    surface = CardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = Color(0xFF23323A),
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = ForestGreenDark,
    secondary = WarmAmber,
    onSecondary = CharcoalText,
    secondaryContainer = WarmAmberContainer,
    onSecondaryContainer = WarmAmberDark,
    tertiary = WarmAmber,
    onTertiary = CharcoalText,
    background = OffWhiteBg,
    onBackground = CharcoalText,
    surface = CardLight,
    onSurface = CharcoalText,
    surfaceVariant = Color(0xFFEDF2EE),
    onSurfaceVariant = CharcoalSecondary,
    outline = OutlineLight
)

@Composable
fun TernakKUTheme(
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
