package com.medisphere.pharmacy

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.medisphere.pharmacy.ui.PharmacyApp

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "MediSphere Pharmacy Partner",
    ) {
        PharmacyApp()
    }
}
