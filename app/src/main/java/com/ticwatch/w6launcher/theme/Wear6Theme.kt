package com.ticwatch.w6launcher.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

/**
 * Paleta oscura AMOLED inspirada en Material 3 Expressive de Wear OS 6.
 */
object W6Palette {
    val Background = Color(0xFF000000)
    val SurfaceContainer = Color(0xFF1A1D24)
    val SurfaceContainerHigh = Color(0xFF252A34)
    val SurfaceOutline = Color(0xFF343B49)
    val Primary = Color(0xFFA8C7FA)
    val OnPrimary = Color(0xFF062E6F)
    val PrimaryContainer = Color(0xFF1B3C73)
    val Secondary = Color(0xFFC2E7FF)
    val OnSecondary = Color(0xFF003355)
    val GeminiBlue = Color(0xFF4C8DF6)
    val GeminiViolet = Color(0xFF9B72CB)
    val GeminiRose = Color(0xFFD96570)
    val Error = Color(0xFFFFB4AB)
    val TextPrimary = Color(0xFFF1F3F4)
    val TextSecondary = Color(0xFF9AA0A6)
}

private val Wear6Colors = Colors(
    primary = W6Palette.Primary,
    primaryVariant = W6Palette.PrimaryContainer,
    secondary = W6Palette.Secondary,
    secondaryVariant = W6Palette.GeminiViolet,
    background = W6Palette.Background,
    surface = W6Palette.SurfaceContainer,
    error = W6Palette.Error,
    onPrimary = W6Palette.OnPrimary,
    onSecondary = W6Palette.OnSecondary,
    onBackground = W6Palette.TextPrimary,
    onSurface = W6Palette.TextPrimary,
    onSurfaceVariant = W6Palette.TextSecondary,
    onError = Color(0xFF690005),
)

@Composable
fun Wear6Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = Wear6Colors,
        content = content,
    )
}
