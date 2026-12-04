package com.medisphere.pharmacy

import androidx.compose.ui.window.CanvasBasedWindow
import com.medisphere.pharmacy.ui.PharmacyApp

fun main() {
    CanvasBasedWindow(canvasElementId = "ComposeTarget") {
        PharmacyApp()
    }
}
