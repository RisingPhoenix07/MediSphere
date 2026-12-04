package com.medisphere.pharmacy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medisphere.pharmacy.data.InventoryMedicine
import com.medisphere.pharmacy.ui.components.DataLabelValue
import com.medisphere.pharmacy.ui.components.PortalCard
import com.medisphere.pharmacy.ui.components.PrimaryActionButton
import com.medisphere.pharmacy.ui.components.SectionHeading
import com.medisphere.pharmacy.ui.components.StatusPill
import com.medisphere.pharmacy.ui.theme.PharmacyColors

private data class QuoteLineDraft(
    val quantity: Int,
    val unitPriceInput: String,
)

@Composable
fun QuoteCalculatorScreen(
    state: PharmacyUiState,
    inventory: List<InventoryMedicine>,
    onUnitPriceChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onSelectMedicine: (InventoryMedicine) -> Unit,
) {
    var fulfillmentMode by remember { mutableStateOf("Store Pickup") }
    var previewed by remember { mutableStateOf(false) }
    val quoteLines = remember { mutableStateMapOf<Long, QuoteLineDraft>() }
    val selectedMedicine = inventory.firstOrNull { it.id == state.selectedInventoryMedicineId }

    LaunchedEffect(state.selectedInventoryMedicineId, inventory) {
        val validIds = inventory.map { it.id }.toSet()
        quoteLines.keys.filterNot { it in validIds }.forEach(quoteLines::remove)
        selectedMedicine?.let { medicine ->
            if (medicine.id !in quoteLines) {
                quoteLines[medicine.id] = QuoteLineDraft(
                    quantity = state.quantityInput.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                    unitPriceInput = state.unitPriceInput.ifBlank { medicine.unitPriceBdt.toString() },
                )
            }
        }
    }

    val subtotal = quoteLines.entries.sumOf { (id, line) ->
        val price = line.unitPriceInput.toDoubleOrNull()
        if (inventory.any { it.id == id } && price != null && price.isFinite() && price >= 0.0) {
            price * line.quantity
        } else {
            0.0
        }
    }
    val canPreview = quoteLines.isNotEmpty() && quoteLines.all { (id, line) ->
        inventory.any { it.id == id } &&
            line.quantity > 0 &&
            line.unitPriceInput.toDoubleOrNull()?.let { it.isFinite() && it >= 0.0 } == true
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wideLayout = maxWidth >= 980.dp
        if (wideLayout) {
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                InventoryChecklist(
                    inventory = inventory,
                    quoteLines = quoteLines,
                    currentMedicineId = state.selectedInventoryMedicineId,
                    onSelectMedicine = onSelectMedicine,
                    onUnitPriceChange = onUnitPriceChange,
                    onQuantityChange = onQuantityChange,
                    onClearPreview = { previewed = false },
                    modifier = Modifier.weight(1.15f),
                )
                QuoteReceipt(
                    state = state,
                    inventory = inventory,
                    quoteLines = quoteLines,
                    subtotal = subtotal,
                    canPreview = canPreview,
                    fulfillmentMode = fulfillmentMode,
                    onFulfillmentModeChange = { fulfillmentMode = it },
                    previewed = previewed,
                    onPreview = { previewed = true },
                    onClearPreview = { previewed = false },
                    modifier = Modifier.weight(0.85f),
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                InventoryChecklist(
                    inventory = inventory,
                    quoteLines = quoteLines,
                    currentMedicineId = state.selectedInventoryMedicineId,
                    onSelectMedicine = onSelectMedicine,
                    onUnitPriceChange = onUnitPriceChange,
                    onQuantityChange = onQuantityChange,
                    onClearPreview = { previewed = false },
                )
                QuoteReceipt(
                    state = state,
                    inventory = inventory,
                    quoteLines = quoteLines,
                    subtotal = subtotal,
                    canPreview = canPreview,
                    fulfillmentMode = fulfillmentMode,
                    onFulfillmentModeChange = { fulfillmentMode = it },
                    previewed = previewed,
                    onPreview = { previewed = true },
                    onClearPreview = { previewed = false },
                )
            }
        }
    }
}

@Composable
private fun InventoryChecklist(
    inventory: List<InventoryMedicine>,
    quoteLines: SnapshotStateMap<Long, QuoteLineDraft>,
    currentMedicineId: Long?,
    onSelectMedicine: (InventoryMedicine) -> Unit,
    onUnitPriceChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onClearPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PortalCard(modifier = modifier) {
        SectionHeading("Choose inventory", "Local mock stock and prices")
        if (inventory.isEmpty()) {
            Text(
                "Add a medicine in Inventory to prefill pricing and availability.",
                color = PharmacyColors.MutedText,
            )
        } else {
            inventory.forEach { medicine ->
                val line = quoteLines[medicine.id]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Checkbox(
                        checked = line != null,
                        onCheckedChange = { checked ->
                            if (checked) {
                                if (line == null) {
                                    quoteLines[medicine.id] =
                                        QuoteLineDraft(1, medicine.unitPriceBdt.toString())
                                }
                                onSelectMedicine(medicine)
                            } else {
                                quoteLines.remove(medicine.id)
                            }
                            onClearPreview()
                        },
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            medicine.brandName,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "${medicine.genericName} · ${medicine.strengthForm}",
                            color = PharmacyColors.MutedText,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        StatusPill(
                            "${medicine.stockQuantity} units · ${medicine.status.label}",
                            medicine.status,
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedTextField(
                            value = line?.unitPriceInput ?: formatPrice(medicine.unitPriceBdt),
                            onValueChange = { value ->
                                val current = line ?: QuoteLineDraft(1, medicine.unitPriceBdt.toString())
                                quoteLines[medicine.id] = current.copy(unitPriceInput = value)
                                if (currentMedicineId != medicine.id) onSelectMedicine(medicine)
                                onUnitPriceChange(value)
                                onClearPreview()
                            },
                            modifier = Modifier.width(128.dp),
                            label = { Text("Price (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(9.dp),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            QuantityStepButton(
                                "−",
                                enabled = line != null && line.quantity > 1,
                                onClick = {
                                    line?.let {
                                        quoteLines[medicine.id] = it.copy(quantity = it.quantity - 1)
                                        if (currentMedicineId == medicine.id) {
                                            onQuantityChange("${it.quantity - 1}")
                                        }
                                        onClearPreview()
                                    }
                                },
                            )
                            Text("${line?.quantity ?: 0}", fontWeight = FontWeight.SemiBold)
                            QuantityStepButton(
                                "+",
                                onClick = {
                                    val current = line ?: QuoteLineDraft(0, medicine.unitPriceBdt.toString())
                                    val quantity = current.quantity + 1
                                    quoteLines[medicine.id] = current.copy(quantity = quantity)
                                    if (currentMedicineId != medicine.id) onSelectMedicine(medicine)
                                    onQuantityChange("$quantity")
                                    onClearPreview()
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuoteReceipt(
    state: PharmacyUiState,
    inventory: List<InventoryMedicine>,
    quoteLines: SnapshotStateMap<Long, QuoteLineDraft>,
    subtotal: Double,
    canPreview: Boolean,
    fulfillmentMode: String,
    onFulfillmentModeChange: (String) -> Unit,
    previewed: Boolean,
    onPreview: () -> Unit,
    onClearPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PortalCard(modifier = modifier) {
        SectionHeading("Quote summary", "Preview only · confirm before sharing")
        if (quoteLines.isEmpty()) {
            Text(
                state.medicineName.ifBlank { "Select medicines from the inventory list." },
                color = PharmacyColors.MutedText,
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            quoteLines.forEach { (id, line) ->
                inventory.firstOrNull { it.id == id }?.let { medicine ->
                    DataLabelValue(
                        "${line.quantity} × ${medicine.brandName}",
                        line.unitPriceInput.toDoubleOrNull()
                            ?.takeIf { it.isFinite() && it >= 0.0 }
                            ?.let { "৳${formatPrice(it * line.quantity)}" }
                            ?: "Invalid price",
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Delivery", "Store Pickup").forEach { mode ->
                FilterChip(
                    selected = fulfillmentMode == mode,
                    onClick = {
                        onFulfillmentModeChange(mode)
                        onClearPreview()
                    },
                    label = { Text(mode) },
                )
            }
        }
        DataLabelValue("Selected items", "${quoteLines.size}")
        DataLabelValue("Subtotal", if (quoteLines.isNotEmpty()) "৳${formatPrice(subtotal)}" else "—")
        Text(
            "Local availability and prices only. Delivery charges are unavailable and not included.",
            color = PharmacyColors.MutedText,
            style = MaterialTheme.typography.bodySmall,
        )
        PrimaryActionButton(
            text = "Preview Quote",
            onClick = onPreview,
            modifier = Modifier.fillMaxWidth(),
            enabled = canPreview,
        )
        if (previewed && canPreview) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PharmacyColors.EmeraldBackground,
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Local quote preview ready", color = PharmacyColors.Emerald, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${quoteLines.size} items · ${fulfillmentMode.lowercase()} · ৳${formatPrice(subtotal)}",
                        color = PharmacyColors.Emerald,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuantityStepButton(
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp),
    ) {
        Text(label)
    }
}

private fun formatPrice(value: Double): String {
    val cents = (value * 100).toLong().coerceAtLeast(0)
    return "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}
