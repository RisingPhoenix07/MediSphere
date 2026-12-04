package com.medisphere.pharmacy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object PharmacyColors {
    val Canvas = Color(0xFFF8FAFC)
    val Card = Color(0xFFFFFFFF)
    val Border = Color(0xFFE2E8F0)
    val Subtle = Color(0xFFF1F5F9)
    val Primary = Color(0xFF1E40AF)
    val Interactive = Color(0xFF2563EB)
    val SpotlightStart = Color(0xFFEEF2FF)
    val SpotlightEnd = Color(0xFFE0E7FF)
    val ChartStart = Color(0xFF60A5FA)
    val ChartEnd = Color(0xFFDBEAFE)
    val EmeraldBackground = Color(0xFFECFDF5)
    val Emerald = Color(0xFF059669)
    val AmberBackground = Color(0xFFFFFBEB)
    val Amber = Color(0xFFD97706)
    val CrimsonBackground = Color(0xFFFEF2F2)
    val Crimson = Color(0xFFDC2626)
    val Text = Color(0xFF0F172A)
    val MutedText = Color(0xFF64748B)
}

private val PharmacyColorScheme = lightColorScheme(
    primary = PharmacyColors.Primary,
    onPrimary = Color.White,
    primaryContainer = PharmacyColors.SpotlightEnd,
    onPrimaryContainer = PharmacyColors.Primary,
    secondary = PharmacyColors.MutedText,
    tertiary = PharmacyColors.Amber,
    background = PharmacyColors.Canvas,
    surface = PharmacyColors.Card,
    onSurface = PharmacyColors.Text,
    surfaceVariant = PharmacyColors.Subtle,
    error = PharmacyColors.Crimson,
    errorContainer = PharmacyColors.CrimsonBackground,
    outline = PharmacyColors.Border,
)

@Composable
fun PharmacyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PharmacyColorScheme,
        content = content,
    )
}
