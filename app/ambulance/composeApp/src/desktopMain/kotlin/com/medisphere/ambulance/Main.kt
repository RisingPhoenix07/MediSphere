package com.medisphere.ambulance

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.medisphere.ambulance.ui.AmbulanceApp

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "MediSphere Ambulance · Dispatch",
    ) {
        AmbulanceApp()
    }
}
