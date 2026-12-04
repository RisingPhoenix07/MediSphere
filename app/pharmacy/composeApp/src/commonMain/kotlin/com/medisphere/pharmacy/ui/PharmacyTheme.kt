package com.medisphere.pharmacy.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PharmacyLightColors = lightColorScheme(
    primary = Color(0xFF087F6A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4F3E9),
    secondary = Color(0xFF42665E),
    background = Color(0xFFF5F8F7),
    surface = Color.White,
    onSurface = Color(0xFF192A27),
    surfaceVariant = Color(0xFFEAF1EF),
)

@Composable
fun PharmacyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PharmacyLightColors,
        content = content,
    )
}
