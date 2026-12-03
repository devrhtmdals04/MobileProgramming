package com.mope.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val GrooColors = lightColorScheme(
    primary = GrooBlue,
    onPrimary = GrooWhite,
    background = GrooBackground,
    onBackground = GrooInk,
    surface = GrooWhite,
    onSurface = GrooInk,
    surfaceVariant = GrooField,
    outline = GrooLine,
    error = GrooError,
)

@Composable
fun MopeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GrooColors, typography = MopeTypography, content = content)
}
