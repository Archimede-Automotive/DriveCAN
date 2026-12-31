package com.archimede.drivecan

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
internal fun DriveCanTheme(content: @Composable () -> Unit) {
    val ink = Color(GtPalette.TEXT)
    val muted = Color(GtPalette.SECONDARY)
    val night = Color(GtPalette.NIGHT)
    val panel = Color(GtPalette.PANEL_TOP)
    val alert = Color(GtPalette.ALERT)
    val scheme = darkColorScheme(
        primary = alert, onPrimary = night,
        primaryContainer = panel, onPrimaryContainer = ink,
        secondary = muted, onSecondary = night,
        secondaryContainer = panel, onSecondaryContainer = ink,
        tertiary = Color(GtPalette.AMBER), onTertiary = night,
        tertiaryContainer = panel, onTertiaryContainer = ink,
        background = night, onBackground = ink,
        surface = panel, onSurface = ink,
        surfaceVariant = panel, onSurfaceVariant = muted,
        error = alert, onError = night,
        errorContainer = panel, onErrorContainer = ink,
        outline = muted, outlineVariant = muted
    )
    val typography = Typography(
        bodyLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp),
        bodySmall = TextStyle(fontSize = 14.sp, lineHeight = 19.sp),
        labelLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
        titleLarge = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold)
    )
    MaterialTheme(colorScheme = scheme, typography = typography) {
        // Custom gradient backgrounds do not supply a Material content color.
        CompositionLocalProvider(LocalContentColor provides ink) {
            ProvideTextStyle(typography.bodyLarge, content = content)
        }
    }
}
