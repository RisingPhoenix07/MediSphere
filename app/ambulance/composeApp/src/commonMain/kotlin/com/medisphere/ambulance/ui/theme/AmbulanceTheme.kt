package com.medisphere.ambulance.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AmbulanceColors {
    val Canvas = Color(0xFFF4F7FB)
    val Card = Color(0xFFFFFFFF)
    val Border = Color(0xFFE2E8F0)
    val Inner = Color(0xFFF8FAFC)
    val Subtle = Color(0xFFF1F5F9)
    val Crimson = Color(0xFFDC2626)
    val CrimsonPressed = Color(0xFFB91C1C)
    val Rose = Color(0xFFFEF2F2)
    val RoseBorder = Color(0xFFFECACA)
    val SpotlightStart = Color(0xFFFFF5F5)
    val SpotlightEnd = Color(0xFFFEF2F2)
    val Text = Color(0xFF0F172A)
    val Muted = Color(0xFF64748B)
    val EmeraldBg = Color(0xFFECFDF5)
    val Emerald = Color(0xFF059669)
    val AmberBg = Color(0xFFFFFBEB)
    val Amber = Color(0xFFD97706)
    val Chart = Color(0xFFFCA5A5)
}

private val AmbulanceColorScheme = lightColorScheme(
    primary = AmbulanceColors.Crimson,
    onPrimary = Color.White,
    primaryContainer = AmbulanceColors.Rose,
    onPrimaryContainer = AmbulanceColors.CrimsonPressed,
    secondary = AmbulanceColors.Muted,
    tertiary = AmbulanceColors.Amber,
    background = AmbulanceColors.Canvas,
    surface = AmbulanceColors.Card,
    onSurface = AmbulanceColors.Text,
    surfaceVariant = AmbulanceColors.Subtle,
    error = AmbulanceColors.CrimsonPressed,
    outline = AmbulanceColors.Border,
)

@Composable
fun AmbulanceTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AmbulanceColorScheme, content = content)
}
