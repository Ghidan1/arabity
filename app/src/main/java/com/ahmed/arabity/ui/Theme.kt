package com.ahmed.arabity.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * عربيتي theme — modern dark automotive: deep charcoal surfaces,
 * amber/orange accent, big readable numbers. One palette, offline.
 */
data class ThemePalette(
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val amber: Color,
    val amberLight: Color,
    val orange: Color,
    val green: Color,
    val red: Color,
    val blue: Color,
)

val ArabityPalette = ThemePalette(
    background = Color(0xFF0F1114), // near-black charcoal
    surface = Color(0xFF1A1D22),    // card charcoal
    surfaceAlt = Color(0xFF23272E), // raised charcoal
    border = Color(0xFF2E333B),
    text = Color(0xFFF2F4F7),
    muted = Color(0xFF9AA3AD),
    amber = Color(0xFFFFB020),      // headlight amber
    amberLight = Color(0xFFFFC95C),
    orange = Color(0xFFFF7A1A),
    green = Color(0xFF3ECF8E),
    red = Color(0xFFFF5C5C),
    blue = Color(0xFF5EB1FF),
)

val LocalPalette = staticCompositionLocalOf { ArabityPalette }

@Composable
fun ArabityTheme(content: @Composable () -> Unit) {
    val palette = ArabityPalette
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = palette.amber,
                secondary = palette.orange,
                background = palette.background,
                surface = palette.surface,
                onBackground = palette.text,
                onSurface = palette.text,
            ),
            content = content,
        )
    }
}
