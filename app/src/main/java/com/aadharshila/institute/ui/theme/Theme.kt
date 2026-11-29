package com.aadharshila.institute.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = AadharshilaOrange,
    onPrimary = NeutralWhite,
    primaryContainer = AadharshilaLightOrange.copy(alpha = 0.2f),
    onPrimaryContainer = AadharshilaNavy,
    secondary = AadharshilaNavy,
    onSecondary = NeutralWhite,
    background = AadharshilaOffWhite,
    onBackground = AadharshilaNavy,
    surface = NeutralWhite,
    onSurface = AadharshilaNavy,
    surfaceVariant = NeutralGrey100,
    onSurfaceVariant = NeutralGrey700,
    outline = NeutralGrey300
)

private val DarkColorScheme = darkColorScheme(
    primary = AadharshilaOrange,
    onPrimary = AadharshilaDarkNavy,
    primaryContainer = AadharshilaDeepOrange.copy(alpha = 0.3f),
    onPrimaryContainer = AadharshilaLightOrange,
    secondary = AadharshilaLightOrange,
    onSecondary = AadharshilaDarkNavy,
    background = AadharshilaDarkNavy,
    onBackground = NeutralWhite,
    surface = AadharshilaNavy,
    onSurface = NeutralWhite,
    surfaceVariant = AadharshilaNavy.copy(alpha = 0.7f),
    onSurfaceVariant = NeutralGrey300,
    outline = NeutralGrey700
)

@Composable
fun AadharshilaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = (if (darkTheme) AadharshilaDarkNavy else AadharshilaNavy).toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
