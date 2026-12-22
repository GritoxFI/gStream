package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ColorBorderSubtle = androidx.compose.ui.graphics.Color(0xFF1A1E24)

private val GStreamDarkColorScheme = darkColorScheme(
    primary = KickGreen,
    onPrimary = OnKickGreen,
    primaryContainer = KickGreenContainer,
    onPrimaryContainer = KickGreen,
    secondary = ModAmber,
    onSecondary = OledBlack,
    secondaryContainer = ModAmberContainer,
    onSecondaryContainer = ModAmber,
    tertiary = MentionCyan,
    onTertiary = OledBlack,
    background = OledBlack,
    onBackground = TextPrimary,
    surface = OledBlack,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = OledBlack,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = SurfaceOutline,
    outline = SurfaceOutline,
    outlineVariant = ColorBorderSubtle,
    error = LiveCrimson,
    onError = TextPrimary,
    errorContainer = LiveCrimsonContainer,
    onErrorContainer = LiveCrimson
)

val GStreamShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun GStreamTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = GStreamDarkColorScheme,
        typography = GStreamTypography,
        shapes = GStreamShapes,
        content = content
    )
}
