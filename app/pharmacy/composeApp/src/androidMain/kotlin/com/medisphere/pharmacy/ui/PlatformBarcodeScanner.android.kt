package com.medisphere.pharmacy.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

@Composable
actual fun PlatformBarcodeScanner(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit,
    continuousMode: Boolean,
) {
    val context = LocalContext.current
    var cameraPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }
    var batchScanEnabled by remember { mutableStateOf(continuousMode) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        cameraPermissionGranted = granted
        permissionDenied = !granted
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scan medicine barcode") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(
                        text = "Continuous Batch Scan",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Switch(
                        checked = batchScanEnabled,
                        onCheckedChange = { batchScanEnabled = it },
                    )
                }
                if (cameraPermissionGranted) {
                    LiveBarcodeCamera(
                        onBarcodeScanned = onBarcodeScanned,
                        onDismiss = onDismiss,
                        continuousMode = batchScanEnabled,
                    )
                } else {
                    Text(
                        text = "Camera access is needed to scan a medicine package. The camera is used for barcode recognition only.",
                    )
                    if (permissionDenied) {
                        Text(
                            text = "Camera permission was not granted. Allow it to continue scanning or cancel.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (permissionDenied) "Try camera permission again" else "Allow camera")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
private fun LiveBarcodeCamera(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit,
    continuousMode: Boolean,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnBarcodeScanned by rememberUpdatedState(onBarcodeScanned)
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentContinuousMode by rememberUpdatedState(continuousMode)
    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    var cameraError by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
        )
        Text(
            text = cameraError ?: "Point the camera at a medicine barcode.",
            color = if (cameraError == null) {
                MaterialTheme.colorScheme.secondary
            } else {
                MaterialTheme.colorScheme.error
            },
            style = MaterialTheme.typography.bodySmall,
        )
    }

    DisposableEffect(lifecycleOwner, previewView) {
        val cameraExecutor = Executors.newSingleThreadExecutor()
        val barcodeScanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                .build(),
        )
        val barcodeHandled = AtomicBoolean(false)
        val lastBarcode = AtomicReference<String?>(null)
        val lastBarcodeSeenAt = AtomicLong(0L)
        val disposed = AtomicBoolean(false)
        var cameraProvider: ProcessCameraProvider? = null
        var preview: Preview? = null
        var imageAnalysis: ImageAnalysis? = null
        val providerFuture = ProcessCameraProvider.getInstance(context)

        providerFuture.addListener(
            {
                if (!disposed.get()) {
                    try {
                        val provider = providerFuture.get()
                        val cameraPreview = Preview.Builder()
                            .build()
                            .also { it.surfaceProvider = previewView.surfaceProvider }
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                            val mediaImage = imageProxy.image
                            if (mediaImage == null || barcodeHandled.get()) {
                                imageProxy.close()
                            } else {
                                barcodeScanner.process(
                                    InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees,
                                    ),
                                )
                                    .addOnSuccessListener { barcodes ->
                                        val value = barcodes.firstNotNullOfOrNull { barcode ->
                                            barcode.rawValue?.takeIf { it.isNotBlank() }
                                        }
                                        val now = SystemClock.elapsedRealtime()
                                        if (value == null) {
                                            if (now - lastBarcodeSeenAt.get() >= 900L) {
                                                lastBarcode.set(null)
                                            }
                                        } else {
                                            lastBarcodeSeenAt.set(now)
                                            val previous = lastBarcode.getAndSet(value)
                                            if (!disposed.get() && currentContinuousMode && previous != value) {
                                                currentOnBarcodeScanned(value)
                                            } else if (
                                                !disposed.get() &&
                                                !currentContinuousMode &&
                                                barcodeHandled.compareAndSet(false, true)
                                            ) {
                                                currentOnBarcodeScanned(value)
                                                currentOnDismiss()
                                            }
                                        }
                                    }
                                    .addOnFailureListener {
                                        cameraError = "Could not read the barcode. Hold the package steady and try again."
                                    }
                                    .addOnCompleteListener {
                                        imageProxy.close()
                                    }
                            }
                        }

                        cameraProvider = provider
                        preview = cameraPreview
                        imageAnalysis = analysis
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            cameraPreview,
                            analysis,
                        )
                    } catch (exception: Exception) {
                        cameraError = "Could not start the camera. Check camera availability and try again."
                    }
                }
            },
            ContextCompat.getMainExecutor(context),
        )

        onDispose {
            disposed.set(true)
            val provider = cameraProvider
            val cameraPreview = preview
            val analysis = imageAnalysis
            if (provider != null && cameraPreview != null && analysis != null) {
                provider.unbind(cameraPreview, analysis)
            }
            barcodeScanner.close()
            cameraExecutor.shutdown()
        }
    }
}
