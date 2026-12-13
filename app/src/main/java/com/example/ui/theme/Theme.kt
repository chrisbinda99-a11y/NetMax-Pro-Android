// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class NetMaxSemanticColors(
    val statusGreen: Color = AccentGreen,
    val statusGreenBg: Color = AccentGreenContainer,
    val actionBlue: Color = AccentBlue,
    val actionBlueStrong: Color = AccentBlueAction,
    val actionBlueBg: Color = AccentBlueContainer,
    val warningAmber: Color = AccentAmber,
    val warningAmberBg: Color = AccentAmberContainer,
    val dangerRed: Color = AccentRed,
    val dangerRedBg: Color = AccentRedContainer,
    val borderSubtle: Color = SlateBorder,
    val cardElevated: Color = SlateElevated,
    val consoleBg: Color = ConsoleBackground,
    val textMuted: Color = TextMuted
)

val LocalNetMaxColors = staticCompositionLocalOf { NetMaxSemanticColors() }

private val NetMaxDarkColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = NavyCanvas,
    primaryContainer = AccentBlueContainer,
    onPrimaryContainer = TextPrimary,
    secondary = AccentGreen,
    onSecondary = NavyCanvas,
    secondaryContainer = AccentGreenContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentAmber,
    onTertiary = NavyCanvas,
    tertiaryContainer = AccentAmberContainer,
    onTertiaryContainer = TextPrimary,
    background = NavyCanvas,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = SlateElevated,
    error = AccentRed,
    onError = TextPrimary,
    errorContainer = AccentRedContainer,
    onErrorContainer = TextPrimary
)

private val NetMaxShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun NetMaxProTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalNetMaxColors provides NetMaxSemanticColors()) {
        MaterialTheme(
            colorScheme = NetMaxDarkColorScheme,
            typography = NetMaxTypography,
            shapes = NetMaxShapes,
            content = content
        )
    }
}
