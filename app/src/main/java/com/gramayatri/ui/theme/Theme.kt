package com.gramayatri.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Light scheme — hero sections override with explicit dark/orange backgrounds in composables
private val LightColors = lightColorScheme(
    primary             = Orange,
    onPrimary           = CardWhite,
    primaryContainer    = OrangeLight,
    onPrimaryContainer  = TextPrimary,
    secondary           = BlackHero,
    onSecondary         = CardWhite,
    background          = AppSurface,
    onBackground        = TextPrimary,
    surface             = CardWhite,
    onSurface           = TextPrimary,
    surfaceVariant      = AppSurface,
    onSurfaceVariant    = TextSecondary,
    outline             = BorderLight,
    error               = Color(0xFFEF4444),
    onError             = CardWhite,
)

@Composable
fun GramaYatriTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography  = GramaYatriTypography,
        content     = content
    )
}
