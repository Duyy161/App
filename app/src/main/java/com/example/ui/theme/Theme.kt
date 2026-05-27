package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PastelPink,
    secondary = PastelPeach,
    tertiary = PastelMint,
    background = AnimeBackground,
    surface = AnimeSurface,
    onPrimary = Color(0xFF4A252D),
    onSecondary = Color(0xFF5D3E28),
    onTertiary = Color(0xFF1D4A3E),
    onBackground = DarkText,
    onSurface = DarkText,
    outline = SoftPinkBorder
)

// A neat warm dark scheme for eye safety
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFA4B6),
    secondary = Color(0xFFFFB280),
    tertiary = Color(0xFF81C784),
    background = Color(0xFF231A1C),
    surface = Color(0xFF2C2224),
    onPrimary = Color(0xFF4A101C),
    onSecondary = Color(0xFF4F2305),
    onTertiary = Color(0xFF0F3819),
    onBackground = Color(0xFFFBE4E7),
    onSurface = Color(0xFFFFF0F2),
    outline = Color(0xFF4D393D)
)

@Composable
fun MyApplicationTheme(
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
