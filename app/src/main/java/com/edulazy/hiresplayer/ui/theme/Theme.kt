package com.edulazy.hiresplayer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

@Composable
fun HiTheme(content: @Composable () -> Unit) {
    ProvideMotionPreferences {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = HiColors.Primary,
            onPrimary = HiColors.OnPrimary,
            secondary = HiColors.Accent,
            onSecondary = HiColors.OnPrimary,
            tertiary = HiColors.Accent,
            onTertiary = HiColors.OnPrimary,
            background = HiColors.Background,
            onBackground = HiColors.TextPrimary,
            surface = HiColors.Surface,
            onSurface = HiColors.TextPrimary,
            onSurfaceVariant = HiColors.TextSecondary,
            outline = HiColors.Line,
            error = HiColors.Error,
            onError = HiColors.TextPrimary
        ),
        typography = HiTypography,
        shapes = HiShapes,
        content = content
    )
    }
}
