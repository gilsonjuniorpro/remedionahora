package com.remdionahora.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PharmacyTealDark,
    secondary = SoftCoralDark,
    tertiary = SoftCoralDark,
    background = MistSurfaceDark,
    surface = MistSurfaceDark,
)

private val LightColorScheme = lightColorScheme(
    primary = PharmacyTeal,
    secondary = SoftCoral,
    tertiary = SoftCoral,
    background = MistSurface,
    surface = MistSurface,
    onBackground = Ink,
    onSurface = Ink,
)

@Composable
fun RemedioNaHoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
