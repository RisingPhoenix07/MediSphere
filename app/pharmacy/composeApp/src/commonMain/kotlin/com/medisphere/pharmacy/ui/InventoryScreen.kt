package com.medisphere.pharmacy.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medisphere.pharmacy.data.InventoryMedicine
import com.medisphere.pharmacy.data.InventoryMedicineDraft
import com.medisphere.pharmacy.data.InventoryStatus
import com.medisphere.pharmacy.data.BrandOrderSelection
import com.medisphere.pharmacy.data.DemoPurchaseOrder
import com.medisphere.pharmacy.data.ManufacturerCatalogMedicine
import com.medisphere.pharmacy.ui.components.PortalCard
import com.medisphere.pharmacy.ui.components.PharmacyTextField
import com.medisphere.pharmacy.ui.components.PrimaryActionButton
import com.medisphere.pharmacy.ui.components.SecondaryActionButton
import com.medisphere.pharmacy.ui.components.SectionHeading
import com.medisphere.pharmacy.ui.components.StatusPill
import com.medisphere.pharmacy.ui.theme.PharmacyColors

@Composable
fun InventoryScreen(
    inventory: List<InventoryMedicine>,
    manufacturerCatalog: List<ManufacturerCatalogMedicine>,
    onAddMedicine: (InventoryMedicineDraft) -> Unit,
    onUpdateMedicine: (Long, InventoryMedicineDraft) -> Unit,
    onScannedInventoryUnit: (String) -> Boolean,
    onAdjustStock: (Long, Int) -> Unit,
    onUpdatePrice: (Long, Double) -> Unit,
    onCycleStatus: (Long) -> Unit,
    onDeleteMedicine: (Long) -> Unit,
    onSubmitBrandOrder: (List<BrandOrderSelection>, Boolean) -> DemoPurchaseOrder,
) {
    var scannerVisible by remember { mutableStateOf(false) }
    var showAddForm by remember { mutableStateOf(false) }
    var initialBarcode by remember { mutableStateOf<String?>(null) }
    var editingMedicine by remember { mutableStateOf<InventoryMedicine?>(null) }
    var deletingMedicine by remember { mutableStateOf<InventoryMedicine?>(null) }
    var showBrandOrder by remember { mutableStateOf(false) }
    var brandOrderManufacturer by remember { mutableStateOf<String?>(null) }
    var brandOrderSearch by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredInventory = inventory.filter { medicine ->
        searchQuery.isBlank() ||
            medicine.brandName.contains(searchQuery, ignoreCase = true) ||
            medicine.genericName.contains(searchQuery, ignoreCase = true) ||
            medicine.barcode.orEmpty().contains(searchQuery, ignoreCase = true)
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PortalCard {
            SectionHeading("Inventory", "Manage demo stock on this device · no backend connection")
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 840.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PharmacyTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = "Search medicines",
                            placeholder = "Brand, generic or barcode",
                            modifier = Modifier.weight(1f),
                        )
                        SecondaryActionButton(
                            text = "Scan Barcode (Camera / USB)",
                            onClick = { scannerVisible = true },
                        )
                        PrimaryActionButton(
                            text = "+ Add Medicine",
                            onClick = {
                                initialBarcode = null
                                showAddForm = true
                            },
                        )
                        PrimaryActionButton(
                            text = "Order from Brands",
                            onClick = {
                                brandOrderManufacturer = null
                                brandOrderSearch = null
                                showBrandOrder = true
                            },
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PharmacyTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = "Search medicines",
                            placeholder = "Brand, generic or barcode",
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryActionButton(
                                text = "Scan Barcode",
                                onClick = { scannerVisible = true },
                                modifier = Modifier.weight(1f),
                            )
                            PrimaryActionButton(
                                text = "+ Add Medicine",
                                onClick = {
                                    initialBarcode = null
                                    showAddForm = true
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        PrimaryActionButton(
                            text = "Order from Brands",
                            onClick = {
                                brandOrderManufacturer = null
                                brandOrderSearch = null
                                showBrandOrder = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    "${filteredInventory.size} medicines",
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    "${inventory.sumOf { it.stockQuantity }} total units · local sample inventory",
                    color = PharmacyColors.MutedText,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            StatusPill("${inventory.count { it.status != InventoryStatus.IN_STOCK }} need attention")
        }

        if (filteredInventory.isEmpty()) {
            PortalCard {
                Text(
                    if (inventory.isEmpty()) {
                        "No medicines yet. Add one manually or scan a barcode."
                    } else {
                        "No medicines match this search."
                    },
                    color = PharmacyColors.MutedText,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredInventory.forEach { medicine ->
                    InventoryMedicineRow(
                        medicine = medicine,
                        onEdit = { editingMedicine = medicine },
                        onDelete = { deletingMedicine = medicine },
                        onAdjustStock = { adjustment -> onAdjustStock(medicine.id, adjustment) },
                        onUpdatePrice = { price -> onUpdatePrice(medicine.id, price) },
                        onCycleStatus = { onCycleStatus(medicine.id) },
                        onDirectRestock = {
                            val catalogMatch = manufacturerCatalog.firstOrNull {
                                it.brandName.equals(medicine.brandName, ignoreCase = true)
                            }
                            brandOrderManufacturer = catalogMatch?.manufacturer
                            brandOrderSearch = catalogMatch?.brandName ?: medicine.brandName
                            showBrandOrder = true
                        },
                    )
                }
            }
        }
    }

    if (scannerVisible) {
        PlatformBarcodeScanner(
            onBarcodeScanned = { barcode ->
                val found = onScannedInventoryUnit(barcode)
                if (!found) {
                    scannerVisible = false
                    initialBarcode = barcode
                    showAddForm = true
                }
            },
            onDismiss = { scannerVisible = false },
            continuousMode = true,
        )
    }

    if (showAddForm || editingMedicine != null) {
        val target = editingMedicine
        InventoryMedicineEditor(
            inventory = inventory,
            initialMedicine = target,
            initialBarcode = if (target == null) initialBarcode else null,
            onDismiss = {
                showAddForm = false
                editingMedicine = null
                initialBarcode = null
            },
            onSave = { draft ->
                if (target == null) onAddMedicine(draft) else onUpdateMedicine(target.id, draft)
                showAddForm = false
                editingMedicine = null
                initialBarcode = null
            },
        )
    }

    deletingMedicine?.let { medicine ->
        AlertDialog(
            onDismissRequest = { deletingMedicine = null },
            title = { Text("Delete medicine?") },
            text = { Text("Remove ${medicine.brandName} from this device's mock inventory?") },
            confirmButton = {
                PrimaryActionButton(
                    text = "Delete",
                    onClick = {
                        onDeleteMedicine(medicine.id)
                        deletingMedicine = null
                    },
                )
            },
            dismissButton = {
                SecondaryActionButton(text = "Cancel", onClick = { deletingMedicine = null })
            },
        )
    }

    if (showBrandOrder) {
        BrandOrderDialog(
            catalog = manufacturerCatalog,
            initialManufacturer = brandOrderManufacturer,
            initialSearch = brandOrderSearch,
            onDismiss = { showBrandOrder = false },
            onSubmit = onSubmitBrandOrder,
        )
    }
}

@Composable
private fun InventoryMedicineRow(
    medicine: InventoryMedicine,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAdjustStock: (Int) -> Unit,
    onUpdatePrice: (Double) -> Unit,
    onCycleStatus: () -> Unit,
    onDirectRestock: () -> Unit,
) {
    var priceInput by remember(medicine.id) { mutableStateOf(formatBdtInput(medicine.unitPriceBdt)) }
    LaunchedEffect(medicine.unitPriceBdt) {
        val parsed = priceInput.toDoubleOrNull()
        if (parsed == null || parsed != medicine.unitPriceBdt) {
            priceInput = formatBdtInput(medicine.unitPriceBdt)
        }
    }

    PortalCard {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 1_000.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    MedicineDetails(medicine, Modifier.weight(1f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StockQuantityControls(medicine.stockQuantity, onAdjustStock)
                        ClickableStatus(medicine.status, onCycleStatus)
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            InventoryPriceField(
                                priceInput = priceInput,
                                onInputChange = { priceInput = it },
                                onCommit = onUpdatePrice,
                                modifier = Modifier.width(128.dp),
                            )
                            SecondaryActionButton(text = "Edit", onClick = onEdit)
                            SecondaryActionButton(text = "Delete", onClick = onDelete)
                        }
                        if (medicine.status != InventoryStatus.IN_STOCK) {
                            AssistChip(onClick = onDirectRestock, label = { Text("Direct Restock") })
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    MedicineDetails(medicine, Modifier.fillMaxWidth())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StockQuantityControls(medicine.stockQuantity, onAdjustStock)
                        Spacer(Modifier.weight(1f))
                        ClickableStatus(medicine.status, onCycleStatus)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        InventoryPriceField(
                            priceInput = priceInput,
                            onInputChange = { priceInput = it },
                            onCommit = onUpdatePrice,
                            modifier = Modifier.weight(1f),
                        )
                        SecondaryActionButton(text = "Edit", onClick = onEdit)
                        SecondaryActionButton(text = "Delete", onClick = onDelete)
                    }
                    if (medicine.status != InventoryStatus.IN_STOCK) {
                        AssistChip(onClick = onDirectRestock, label = { Text("Direct Restock") })
                    }
                }
            }
        }
    }
}

@Composable
private fun MedicineDetails(medicine: InventoryMedicine, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            medicine.brandName,
            style = MaterialTheme.typography.titleSmall,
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
        medicine.barcode?.let { barcode ->
            Text(
                barcode,
                color = PharmacyColors.MutedText,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun InventoryPriceField(
    priceInput: String,
    onInputChange: (String) -> Unit,
    onCommit: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = priceInput,
        onValueChange = { value ->
            onInputChange(value)
            value.toDoubleOrNull()
                ?.takeIf { it.isFinite() && it >= 0.0 && it <= MAX_BDT_PRICE }
                ?.let(onCommit)
        },
        modifier = modifier,
        label = { Text("Price (৳)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(9.dp),
    )
}

@Composable
private fun StockQuantityControls(quantity: Int, onAdjust: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        SecondaryActionButton(
            text = "−",
            onClick = { onAdjust(-1) },
            enabled = quantity > 0,
            modifier = Modifier.width(40.dp),
        )
        Text("$quantity", fontWeight = FontWeight.SemiBold)
        SecondaryActionButton(
            text = "+",
            onClick = { onAdjust(1) },
            modifier = Modifier.width(40.dp),
        )
    }
}

@Composable
private fun ClickableStatus(status: InventoryStatus, onClick: () -> Unit) {
    val (background, foreground) = when (status) {
        InventoryStatus.IN_STOCK -> PharmacyColors.EmeraldBackground to PharmacyColors.Emerald
        InventoryStatus.LOW_STOCK -> PharmacyColors.AmberBackground to PharmacyColors.Amber
        InventoryStatus.OUT_OF_STOCK -> PharmacyColors.CrimsonBackground to PharmacyColors.Crimson
    }
    Surface(
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(50),
        color = background,
    ) {
        Text(
            status.label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            color = foreground,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun InventoryMedicineEditor(
    inventory: List<InventoryMedicine>,
    initialMedicine: InventoryMedicine?,
    initialBarcode: String?,
    onDismiss: () -> Unit,
    onSave: (InventoryMedicineDraft) -> Unit,
) {
    var barcode by remember(initialMedicine?.id) {
        mutableStateOf(initialMedicine?.barcode.orEmpty().ifEmpty { initialBarcode.orEmpty() })
    }
    var brandName by remember(initialMedicine?.id) { mutableStateOf(initialMedicine?.brandName.orEmpty()) }
    var genericName by remember(initialMedicine?.id) { mutableStateOf(initialMedicine?.genericName.orEmpty()) }
    var strengthForm by remember(initialMedicine?.id) { mutableStateOf(initialMedicine?.strengthForm.orEmpty()) }
    var unitPriceInput by remember(initialMedicine?.id) {
        mutableStateOf(initialMedicine?.unitPriceBdt?.let(::formatBdtInput).orEmpty())
    }
    var quantityInput by remember(initialMedicine?.id) {
        mutableStateOf(initialMedicine?.stockQuantity?.toString() ?: "1")
    }
    var status by remember(initialMedicine?.id) {
        mutableStateOf(initialMedicine?.status ?: InventoryStatus.IN_STOCK)
    }
    val parsedPrice = unitPriceInput.toDoubleOrNull()
        ?.takeIf { it.isFinite() && it >= 0.0 && it <= MAX_BDT_PRICE }
    val parsedQuantity = quantityInput.toIntOrNull()?.takeIf { it >= 0 }
    val normalizedBarcode = barcode.trim()
    val barcodeAlreadyInUse = normalizedBarcode.isNotEmpty() && inventory.any {
        it.id != initialMedicine?.id && it.barcode?.equals(normalizedBarcode, ignoreCase = true) == true
    }
    val canSave = brandName.isNotBlank() && genericName.isNotBlank() && strengthForm.isNotBlank() &&
        parsedPrice != null && parsedQuantity != null && !barcodeAlreadyInUse
    val draftToSave = if (canSave) {
        parsedPrice?.let { price ->
            parsedQuantity?.let { quantity ->
                val finalQuantity = if (status == InventoryStatus.OUT_OF_STOCK) 0 else quantity
                InventoryMedicineDraft(
                    barcode = barcode.trim().takeIf(String::isNotEmpty),
                    brandName = brandName.trim(),
                    genericName = genericName.trim(),
                    strengthForm = strengthForm.trim(),
                    unitPriceBdt = price,
                    stockQuantity = finalQuantity,
                    status = if (finalQuantity == 0) InventoryStatus.OUT_OF_STOCK else status,
                )
            }
        }
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialMedicine == null) "Add Medicine" else "Edit Medicine") },
        text = {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                InventoryFormField(barcode, { barcode = it }, "Barcode (optional)")
                InventoryFormField(brandName, { brandName = it }, "Brand Name", "e.g., Napa Extend 665mg")
                InventoryFormField(genericName, { genericName = it }, "Generic Name", "e.g., Paracetamol")
                InventoryFormField(strengthForm, { strengthForm = it }, "Strength/Form")
                InventoryFormField(
                    unitPriceInput,
                    { unitPriceInput = it },
                    "Unit Price (BDT ৳)",
                    keyboardType = KeyboardType.Decimal,
                )
                InventoryFormField(
                    quantityInput,
                    { value ->
                        quantityInput = value.filter(Char::isDigit).take(7)
                        if (quantityInput.toIntOrNull() == 0) {
                            status = InventoryStatus.OUT_OF_STOCK
                        } else if (status == InventoryStatus.OUT_OF_STOCK) {
                            status = InventoryStatus.LOW_STOCK
                        }
                    },
                    "Stock Quantity",
                    keyboardType = KeyboardType.Number,
                )
                Text("Status", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    InventoryStatus.entries.forEach { option ->
                        FilterChip(
                            selected = status == option,
                            onClick = {
                                status = option
                                if (option == InventoryStatus.OUT_OF_STOCK) {
                                    quantityInput = "0"
                                } else if (quantityInput.toIntOrNull() == 0) {
                                    quantityInput = "1"
                                }
                            },
                            label = { Text(option.label) },
                        )
                    }
                }
                if (barcodeAlreadyInUse) {
                    Text(
                        "That barcode is already in this inventory. Edit its existing medicine row instead.",
                        color = PharmacyColors.Crimson,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            PrimaryActionButton(
                text = "Save medicine",
                onClick = { draftToSave?.let(onSave) },
                enabled = canSave,
            )
        },
        dismissButton = { SecondaryActionButton("Cancel", onDismiss) },
    )
}

@Composable
private fun InventoryFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = placeholder.takeIf(String::isNotEmpty)?.let { hint -> { Text(hint) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next),
        singleLine = true,
    )
}

private fun formatBdtInput(amount: Double): String {
    val rounded = (amount * 100).toLong().coerceIn(0, Long.MAX_VALUE)
    return "${rounded / 100}.${(rounded % 100).toString().padStart(2, '0')}"
}

private const val MAX_BDT_PRICE = Long.MAX_VALUE.toDouble() / 100
