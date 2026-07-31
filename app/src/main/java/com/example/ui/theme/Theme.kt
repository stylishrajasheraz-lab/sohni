package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val DarkColorScheme = darkColorScheme(
    primary = SohniTeal,
    onPrimary = PureWhite,
    primaryContainer = SohniTealDark,
    onPrimaryContainer = CloudWhite,
    secondary = SunburstOrange,
    onSecondary = PureWhite,
    tertiary = SkyCyan,
    onTertiary = MidnightSlate,
    error = CoralAccent,
    onError = PureWhite,
    background = DarkBackground,
    onBackground = CloudWhite,
    surface = DarkCard,
    onSurface = CloudWhite,
    surfaceVariant = DarkIncomingBubble,
    onSurfaceVariant = MutedSlate,
    outline = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = SohniTeal,
    onPrimary = PureWhite,
    primaryContainer = SohniTealLight,
    onPrimaryContainer = MidnightSlate,
    secondary = SunburstOrange,
    onSecondary = PureWhite,
    tertiary = SkyCyan,
    onTertiary = MidnightSlate,
    error = CoralAccent,
    onError = PureWhite,
    background = LightBackground,
    onBackground = MidnightSlate,
    surface = LightCard,
    onSurface = MidnightSlate,
    surfaceVariant = LightIncomingBubble,
    onSurfaceVariant = MutedSlate,
    outline = LightBorder
)

@Composable
fun SohniTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
