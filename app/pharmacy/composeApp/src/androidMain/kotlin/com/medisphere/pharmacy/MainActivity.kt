package com.medisphere.pharmacy

import androidx.activity.compose.setContent
import androidx.activity.ComponentActivity
import android.os.Bundle
import com.medisphere.pharmacy.ui.PharmacyApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PharmacyApp()
        }
    }
}
