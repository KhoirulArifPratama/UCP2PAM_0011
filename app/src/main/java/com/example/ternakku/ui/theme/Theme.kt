package com.example.ternakku.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = GreenOnPrimary,
    primaryContainer = GreenContainer,
    onPrimaryContainer = GreenOnContainer,
    secondary = BrownSecondary,
    onSecondary = BrownOnSecondary,
    secondaryContainer = BrownContainer,
    onSecondaryContainer = BrownOnContainer,
    tertiary = OrangeTertiary,
    onTertiary = OrangeOnTertiary,
    tertiaryContainer = OrangeContainer,
    onTertiaryContainer = OrangeOnContainer,
    background = AppBackground,
    onBackground = GreenOnContainer,
    surface = AppSurface,
    onSurface = GreenOnContainer,
    surfaceVariant = AppSurfaceVariant,
    onSurfaceVariant = Color(0xFF424940),
    surfaceContainerLowest = AppSurfaceContainerLowest,
    surfaceContainerLow = AppSurfaceContainerLow,
    surfaceContainer = AppSurfaceContainer,
    surfaceContainerHigh = AppSurfaceContainerHigh,
    surfaceContainerHighest = AppSurfaceContainerHighest,
    outline = AppOutline,
    error = AppError,
    onError = AppOnError
)

private val DarkColorScheme = darkColorScheme(
    primary = GreenPrimaryDark,
    onPrimary = Color(0xFF0B2E0F),
    primaryContainer = GreenContainerDark,
    onPrimaryContainer = GreenOnContainerDark,
    secondary = BrownSecondaryDark,
    onSecondary = Color(0xFF2A1710),
    secondaryContainer = BrownContainerDark,
    onSecondaryContainer = BrownContainer,
    tertiary = OrangeTertiaryDark,
    onTertiary = Color(0xFF3A1D00),
    tertiaryContainer = Color(0xFF6B3B00),
    onTertiaryContainer = OrangeContainer,
    background = DarkBackground,
    onBackground = Color(0xFFE2E8DD),
    surface = DarkSurface,
    onSurface = Color(0xFFE2E8DD),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC2CCBB),
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    error = DarkError,
    onError = Color(0xFF601410)
)

@Composable
fun TernakKuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Warna dinamis dimatikan supaya branding TernakKU tetap konsisten.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
