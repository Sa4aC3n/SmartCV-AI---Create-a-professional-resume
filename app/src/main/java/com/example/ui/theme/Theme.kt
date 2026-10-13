package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = Slate900,
    primaryContainer = IndigoDark,
    onPrimaryContainer = Color.White,
    secondary = EmeraldLight,
    onSecondary = Slate900,
    secondaryContainer = EmeraldDark,
    onSecondaryContainer = Color.White,
    tertiary = AmberLight,
    onTertiary = Slate900,
    background = DarkBackground,
    onBackground = Slate50,
    surface = DarkSurface,
    onSurface = Slate50,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Slate200,
    outline = Slate600
)

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoSoftBg,
    onPrimaryContainer = IndigoDark,
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = EmeraldSoftBg,
    onSecondaryContainer = EmeraldDark,
    tertiary = AmberWarning,
    onTertiary = Color.White,
    tertiaryContainer = AmberSoftBg,
    onTertiaryContainer = AmberDark,
    background = LightBackground,
    onBackground = Slate900,
    surface = LightSurface,
    onSurface = Slate900,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Slate600,
    outline = Slate300,
    outlineVariant = BorderSubtle,
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseSoftBg,
    onErrorContainer = RoseDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

