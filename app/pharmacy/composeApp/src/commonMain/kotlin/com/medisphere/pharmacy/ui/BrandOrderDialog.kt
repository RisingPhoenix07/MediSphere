package com.medisphere.pharmacy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.medisphere.pharmacy.data.BrandOrderSelection
import com.medisphere.pharmacy.data.DemoPurchaseOrder
import com.medisphere.pharmacy.data.ManufacturerCatalogMedicine
import com.medisphere.pharmacy.ui.components.PortalCard
import com.medisphere.pharmacy.ui.components.PharmacyTextField
import com.medisphere.pharmacy.ui.components.PrimaryActionButton
import com.medisphere.pharmacy.ui.components.SectionHeading
import com.medisphere.pharmacy.ui.theme.PharmacyColors

private val manufacturerFilters = listOf("All Brands", "Square", "Renata", "Beximco", "Incepta", "ACI")

@Composable
internal fun BrandOrderDialog(
    catalog: List<ManufacturerCatalogMedicine>,
    initialManufacturer: String?,
    initialSearch: String?,
    onDismiss: () -> Unit,
    onSubmit: (List<BrandOrderSelection>, Boolean) -> DemoPurchaseOrder,
) {
    val initialFilter = manufacturerFilters.firstOrNull { filter ->
        filter != "All Brands" && initialManufacturer?.contains(filter, ignoreCase = true) == true
    } ?: "All Brands"
    var selectedManufacturer by remember(initialManufacturer) { mutableStateOf(initialFilter) }
    var searchQuery by remember(initialSearch) { mutableStateOf(initialSearch.orEmpty()) }
    var addAsReceived by remember { mutableStateOf(false) }
    var submittedOrder by remember { mutableStateOf<DemoPurchaseOrder?>(null) }
    val quantities = remember { mutableStateMapOf<String, Int>() }

    val visibleCatalog = catalog.filter { medicine ->
        val matchesManufacturer = selectedManufacturer == "All Brands" ||
            medicine.manufacturer.contains(selectedManufacturer, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
            medicine.brandName.contains(searchQuery, ignoreCase = true) ||
            medicine.genericName.contains(searchQuery, ignoreCase = true) ||
            medicine.manufacturer.contains(searchQuery, ignoreCase = true)
        matchesManufacturer && matchesSearch
    }
    val totalBoxes = quantities.values.sum()
    val totalBdt = catalog.sumOf { medicine ->
        medicine.directTradePriceBdt * (quantities[medicine.id] ?: 0)
    }
    val selectedLines = quantities.mapNotNull { (id, boxes) ->
        if (boxes <= 0) null else BrandOrderSelection(id, boxes)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .heightIn(max = 760.dp),
            shape = RoundedCornerShape(18.dp),
            color = PharmacyColors.Canvas,
            border = BorderStroke(1.dp, PharmacyColors.Border),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SectionHeading("Direct Manufacturer Ordering", "Illustrative catalog · not a verified supplier connection")
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Close") }
                }
                Text(
                    "Sample products and prices only. Direct orders from verified pharma depots are not connected, and no supplier will be contacted.",
                    color = PharmacyColors.MutedText,
                    style = MaterialTheme.typography.bodySmall,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    manufacturerFilters.forEach { filter ->
                        FilterChip(
                            selected = selectedManufacturer == filter,
                            onClick = {
                                selectedManufacturer = filter
                                submittedOrder = null
                            },
                            label = { Text(filter) },
                        )
                    }
                }
                PharmacyTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        submittedOrder = null
                    },
                    label = "Search medicines or manufacturers",
                    placeholder = "Brand, generic or manufacturer",
                )
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 330.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (visibleCatalog.isEmpty()) {
                        PortalCard {
                            Text("No sample catalog items match this filter.", color = PharmacyColors.MutedText)
                        }
                    }
                    visibleCatalog.forEach { medicine ->
                        ManufacturerCatalogRow(
                            medicine = medicine,
                            quantity = quantities[medicine.id] ?: 0,
                            onQuantityChange = { quantity ->
                                if (quantity <= 0) quantities.remove(medicine.id)
                                else quantities[medicine.id] = quantity.coerceAtMost(999)
                                submittedOrder = null
                            },
                        )
                    }
                }
                submittedOrder?.let { order ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PharmacyColors.EmeraldBackground,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                "${order.orderId} recorded locally",
                                color = PharmacyColors.Emerald,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                if (order.addedToLocalInventory) {
                                    "Demo receipt simulated; stock was added to this device's inventory. No supplier was contacted."
                                } else {
                                    "Saved in this session only. No supplier was contacted and inventory was not changed."
                                },
                                color = PharmacyColors.Emerald,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PharmacyColors.Card,
                    border = BorderStroke(1.dp, PharmacyColors.Border),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("$totalBoxes boxes", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            Text("Wholesale total  ৳${formatBdt(totalBdt)}", fontWeight = FontWeight.Bold)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = addAsReceived,
                                onCheckedChange = { addAsReceived = it },
                            )
                            Text(
                                "Simulate receipt into local inventory now",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        PrimaryActionButton(
                            text = if (submittedOrder == null) "Submit Direct Brand Order" else "Done",
                            onClick = {
                                if (submittedOrder == null && selectedLines.isNotEmpty()) {
                                    submittedOrder = onSubmit(selectedLines, addAsReceived)
                                } else if (submittedOrder != null) {
                                    onDismiss()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = submittedOrder != null || selectedLines.isNotEmpty(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManufacturerCatalogRow(
    medicine: ManufacturerCatalogMedicine,
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
) {
    PortalCard {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 540.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ManufacturerMedicineDetails(medicine, Modifier.weight(1f))
                    WholesalePrices(medicine)
                    BoxStepper(quantity, onQuantityChange)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ManufacturerMedicineDetails(medicine, Modifier.fillMaxWidth())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WholesalePrices(medicine, Modifier.weight(1f))
                        BoxStepper(quantity, onQuantityChange)
                    }
                }
            }
        }
    }
}

@Composable
private fun ManufacturerMedicineDetails(
    medicine: ManufacturerCatalogMedicine,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            medicine.brandName,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            "${medicine.genericName} · ${medicine.strengthForm}",
            color = PharmacyColors.MutedText,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            "${medicine.manufacturer} · ${medicine.packSize}",
            color = PharmacyColors.MutedText,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WholesalePrices(
    medicine: ManufacturerCatalogMedicine,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Text("Trade ৳${formatBdt(medicine.directTradePriceBdt)}", fontWeight = FontWeight.SemiBold)
        Text(
            "MRP ৳${formatBdt(medicine.mrpBdt)}",
            color = PharmacyColors.MutedText,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun BoxStepper(quantity: Int, onQuantityChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("Boxes", color = PharmacyColors.MutedText, style = MaterialTheme.typography.labelSmall)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            OutlinedButton(
                onClick = { onQuantityChange(quantity - 1) },
                enabled = quantity > 0,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            ) {
                Text("−")
            }
            Text("$quantity", fontWeight = FontWeight.SemiBold)
            OutlinedButton(
                onClick = { onQuantityChange(quantity + 1) },
                enabled = quantity < 999,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            ) {
                Text("+")
            }
        }
    }
}

private fun formatBdt(value: Double): String {
    val cents = (value * 100).toLong().coerceAtLeast(0)
    return "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}
