package com.catering.asparagus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = GreenAccent,
    secondary = GreenMid,
    tertiary = GreenPrimary
)

private val LightColors = lightColorScheme(
    primary = GreenPrimary,
    secondary = GreenAccent,
    tertiary = GreenDark
)

@Composable
fun AsparagusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
