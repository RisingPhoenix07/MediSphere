package com.medisphere.pharmacy.ui

import androidx.compose.runtime.Composable

@Composable
expect fun PlatformBarcodeScanner(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit,
    continuousMode: Boolean,
)
