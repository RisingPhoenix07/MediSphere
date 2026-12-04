package com.medisphere.pharmacy.ui

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformBarcodeScanner(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit,
    continuousMode: Boolean,
) {
    BarcodeScannerFallbackDialog(
        onBarcodeScanned = onBarcodeScanned,
        onDismiss = onDismiss,
        continuousMode = continuousMode,
    )
}
