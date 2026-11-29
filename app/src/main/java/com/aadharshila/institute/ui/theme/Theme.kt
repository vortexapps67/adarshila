package com.aadharshila.institute.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = AadharshilaOrange,
    onPrimary = NeutralWhite,
    primaryContainer = AadharshilaLightOrange.copy(alpha = 0.22f),
    onPrimaryContainer = AadharshilaNavy,
    secondary = AadharshilaNavy,
    onSecondary = NeutralWhite,
    secondaryContainer = AadharshilaNavy.copy(alpha = 0.08f),
    onSecondaryContainer = AadharshilaNavy,
    tertiary = AadharshilaTeal,
    onTertiary = NeutralWhite,
    tertiaryContainer = AadharshilaTeal.copy(alpha = 0.12f),
    onTertiaryContainer = AadharshilaNavy,
    background = AadharshilaOffWhite,
    onBackground = AadharshilaNavy,
    surface = NeutralWhite,
    onSurface = AadharshilaNavy,
    surfaceVariant = NeutralGrey100,
    onSurfaceVariant = NeutralGrey700,
    surfaceTint = AadharshilaOrange,
    inverseSurface = AadharshilaNavy,
    inverseOnSurface = NeutralWhite,
    error = StatusAbsent,
    onError = NeutralWhite,
    outline = NeutralGrey300,
    outlineVariant = NeutralGrey200
)

private val DarkColorScheme = darkColorScheme(
    primary = AadharshilaLightOrange,
    onPrimary = AadharshilaDarkNavy,
    primaryContainer = AadharshilaDeepOrange.copy(alpha = 0.35f),
    onPrimaryContainer = AadharshilaLightOrange,
    secondary = AadharshilaLightOrange,
    onSecondary = AadharshilaDarkNavy,
    secondaryContainer = AadharshilaNavy.copy(alpha = 0.6f),
    onSecondaryContainer = NeutralWhite,
    tertiary = AadharshilaTeal,
    onTertiary = AadharshilaDarkNavy,
    tertiaryContainer = AadharshilaTeal.copy(alpha = 0.25f),
    onTertiaryContainer = NeutralWhite,
    background = AadharshilaDarkNavy,
    onBackground = NeutralWhite,
    surface = AadharshilaNavy,
    onSurface = NeutralWhite,
    surfaceVariant = AadharshilaNavy.copy(alpha = 0.75f),
    onSurfaceVariant = NeutralGrey300,
    surfaceTint = AadharshilaLightOrange,
    inverseSurface = NeutralWhite,
    inverseOnSurface = AadharshilaDarkNavy,
    error = Color(0xFFF87171),
    onError = AadharshilaDarkNavy,
    outline = NeutralGrey700,
    outlineVariant = NeutralGrey800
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
            window.navigationBarColor = (if (darkTheme) AadharshilaDarkNavy else NeutralWhite).toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}