package com.openclaw.assistant.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.openclaw.assistant.R
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Own build: the colours of the Marco design, used by every screen.
private val Orange = Color(0xFFFF6B3D)
private val Night = Color(0xFF101012)
private val Ink = Color(0xFFF2F2F3)
private val Muted = Color(0xFFA6A6AE)
private val Card = Color(0xFF1D1D21)

private val OpenClawColorScheme = darkColorScheme(
    primary = Orange,
    onPrimary = Color(0xFF1B0B05),
    primaryContainer = Color(0xFF3A1F15),
    onPrimaryContainer = Color(0xFFFFD9CC),
    secondary = Color(0xFF3DD68C),
    onSecondary = Color(0xFF062016),
    secondaryContainer = Color(0xFF2A2A30),
    onSecondaryContainer = Ink,
    tertiary = Color(0xFF7AA2FF),
    onTertiary = Color(0xFF0A1330),
    tertiaryContainer = Color(0xFF1C2540),
    onTertiaryContainer = Color(0xFFDCE4FF),
    background = Night,
    onBackground = Ink,
    surface = Night,
    onSurface = Ink,
    surfaceVariant = Card,
    onSurfaceVariant = Muted,
    surfaceTint = Color(0xFF2A2A30),
    surfaceContainerLowest = Color(0xFF0C0C0E),
    surfaceContainerLow = Color(0xFF19191C),
    surfaceContainer = Color(0xFF141416),
    surfaceContainerHigh = Card,
    surfaceContainerHighest = Color(0xFF25252A),
    outline = Color(0xFF4A4A53),
    outlineVariant = Color(0xFF2E2E33),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2B0A0A),
    errorContainer = Color(0xFF3A1A1A),
    onErrorContainer = Color(0xFFFFD5D5),
)

// Manrope TTF not bundled — use system sans-serif to avoid FontNotFoundException
val Manrope = FontFamily.SansSerif

private val AppTypography = Typography(
    headlineLarge = Typography().headlineLarge.copy(fontFamily = Manrope),
    headlineMedium = Typography().headlineMedium.copy(fontFamily = Manrope),
    headlineSmall = Typography().headlineSmall.copy(fontFamily = Manrope),
    titleLarge = Typography().titleLarge.copy(fontFamily = Manrope),
    titleMedium = Typography().titleMedium.copy(fontFamily = Manrope),
    titleSmall = Typography().titleSmall.copy(fontFamily = Manrope),
    bodyLarge = Typography().bodyLarge.copy(fontFamily = Manrope),
    bodyMedium = Typography().bodyMedium.copy(fontFamily = Manrope),
    bodySmall = Typography().bodySmall.copy(fontFamily = Manrope),
    labelLarge = Typography().labelLarge.copy(fontFamily = Manrope),
    labelMedium = Typography().labelMedium.copy(fontFamily = Manrope),
    labelSmall = Typography().labelSmall.copy(fontFamily = Manrope)
)

@Composable
fun OpenClawAssistantTheme(
    content: @Composable () -> Unit
) {
    // Always use the OpenClaw dark scheme
    val colorScheme = OpenClawColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val context = view.context
            if (context is Activity) {
                val window = context.window
                window.statusBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
