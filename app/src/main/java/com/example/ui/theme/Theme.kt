package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val GlassDarkColorScheme = darkColorScheme(
    primary = GlacierBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A2954),
    onPrimaryContainer = Color(0xFFD8E4FF),
    secondary = LiquidCyan,
    onSecondary = Color(0xFF002420),
    secondaryContainer = Color(0xFF10373A),
    onSecondaryContainer = Color(0xFFB7F7EC),
    tertiary = AuroraViolet,
    onTertiary = Color.White,
    background = MidnightObsidian,
    onBackground = Color.White,
    surface = DeepSapphire,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1B2440),
    onSurfaceVariant = Color(0xFFC7D0E8),
    outline = GlassBorderSoft
)

@Composable
fun GlassOSTheme(
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicDarkColorScheme(LocalContext.current)
    } else {
        GlassDarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
