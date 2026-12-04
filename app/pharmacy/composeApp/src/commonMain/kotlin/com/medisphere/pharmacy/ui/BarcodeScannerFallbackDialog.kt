package com.medisphere.pharmacy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.medisphere.pharmacy.ui.components.PrimaryActionButton
import com.medisphere.pharmacy.ui.components.SecondaryActionButton

private data class SampleBarcode(
    val medicine: String,
    val code: String,
)

private val sampleBangladeshMedicines = listOf(
    SampleBarcode("Napa Extend 665 mg", "DEMO-BD-NAPA-665"),
    SampleBarcode("Ace 500 mg", "DEMO-BD-ACE-500"),
    SampleBarcode("Seclo 20 mg", "DEMO-BD-SECLO-20"),
)

@Composable
internal fun BarcodeScannerFallbackDialog(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit,
    continuousMode: Boolean,
) {
    var barcodeInput by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var batchScanEnabled by remember { mutableStateOf(continuousMode) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
    val submitBarcode = {
        if (!submitted) {
            barcodeInput.trim().takeIf(String::isNotEmpty)?.let { barcode ->
                submitted = !batchScanEnabled
                onBarcodeScanned(barcode)
                if (batchScanEnabled) {
                    barcodeInput = ""
                } else {
                    onDismiss()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scan medicine barcode") },
        text = {
            Column(
                modifier = Modifier.widthIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Enter a barcode or choose a sample Bangladesh medicine for testing.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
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
                OutlinedTextField(
                    value = barcodeInput,
                    onValueChange = { barcodeInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onPreviewKeyEvent { event ->
                            if (event.key == Key.Enter && event.type == KeyEventType.KeyUp) {
                                submitBarcode()
                                true
                            } else {
                                false
                            }
                        },
                    label = { Text("Barcode value") },
                    placeholder = { Text("Type or scan a barcode") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Ascii,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitBarcode() }),
                )
                Text(
                    text = "Sample identifiers are for UI testing only; they are not product barcodes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sampleBangladeshMedicines.forEach { sample ->
                        SecondaryActionButton(
                            text = "${sample.medicine} · demo scan",
                            onClick = {
                                submitted = !batchScanEnabled
                                onBarcodeScanned(sample.code)
                                if (batchScanEnabled) {
                                    barcodeInput = ""
                                } else {
                                    onDismiss()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = {
            PrimaryActionButton(
                text = "Use barcode",
                onClick = { submitBarcode() },
                enabled = barcodeInput.isNotBlank(),
            )
        },
        dismissButton = {
            SecondaryActionButton(text = "Cancel", onClick = onDismiss)
        },
    )
}
