package com.medisphere.pharmacy.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class FulfillmentMode(val label: String) {
    DELIVERY_AND_PICKUP("Delivery & Pickup"),
    PICKUP_ONLY("Pickup Only"),
}

data class ManufacturerCatalogMedicine(
    val id: String,
    val manufacturer: String,
    val brandName: String,
    val genericName: String,
    val strengthForm: String,
    val packSize: String,
    val unitsPerPack: Int,
    val directTradePriceBdt: Double,
    val mrpBdt: Double,
)

data class BrandOrderSelection(
    val catalogMedicineId: String,
    val quantityBoxes: Int,
)

data class DemoPurchaseOrderLine(
    val manufacturer: String,
    val brandName: String,
    val packSize: String,
    val quantityBoxes: Int,
    val totalUnits: Int,
    val directTradePriceBdt: Double,
    val mrpBdt: Double,
)

data class DemoPurchaseOrder(
    val orderId: String,
    val lines: List<DemoPurchaseOrderLine>,
    val wholesaleTotalBdt: Double,
    val addedToLocalInventory: Boolean,
)

class MockPharmacyRepository {
    private val _inventory = MutableStateFlow(
        listOf(
            InventoryMedicine(
                id = 1,
                barcode = "DEMO-BD-NAPA-665",
                brandName = "Napa Extend 665mg",
                genericName = "Paracetamol",
                strengthForm = "665 mg · Extended-release tablet",
                unitPriceBdt = 12.50,
                stockQuantity = 22,
                status = InventoryStatus.IN_STOCK,
            ),
            InventoryMedicine(
                id = 2,
                barcode = "DEMO-BD-ACE-500",
                brandName = "Ace 500mg",
                genericName = "Paracetamol",
                strengthForm = "500 mg · Tablet",
                unitPriceBdt = 2.50,
                stockQuantity = 3,
                status = InventoryStatus.LOW_STOCK,
            ),
            InventoryMedicine(
                id = 3,
                barcode = "DEMO-BD-SECLO-20",
                brandName = "Seclo 20mg",
                genericName = "Omeprazole",
                strengthForm = "20 mg · Capsule",
                unitPriceBdt = 8.00,
                stockQuantity = 0,
                status = InventoryStatus.OUT_OF_STOCK,
            ),
        ),
    )
    private var nextId = 4L

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _fulfillmentMode = MutableStateFlow(FulfillmentMode.DELIVERY_AND_PICKUP)
    val fulfillmentMode: StateFlow<FulfillmentMode> = _fulfillmentMode.asStateFlow()

    private val _purchaseOrders = MutableStateFlow<List<DemoPurchaseOrder>>(emptyList())
    val purchaseOrders: StateFlow<List<DemoPurchaseOrder>> = _purchaseOrders.asStateFlow()
    private var nextPurchaseOrderNumber = 1

    val manufacturerCatalog = listOf(
        ManufacturerCatalogMedicine(
            id = "square-seclo-20",
            manufacturer = "Square Pharmaceuticals",
            brandName = "Seclo 20mg",
            genericName = "Omeprazole",
            strengthForm = "20 mg capsule",
            packSize = "Box of 100",
            unitsPerPack = 100,
            directTradePriceBdt = 640.00,
            mrpBdt = 800.00,
        ),
        ManufacturerCatalogMedicine(
            id = "renata-maxpro-20",
            manufacturer = "Renata PLC",
            brandName = "Maxpro 20mg",
            genericName = "Esomeprazole",
            strengthForm = "20 mg capsule",
            packSize = "Box of 100",
            unitsPerPack = 100,
            directTradePriceBdt = 580.00,
            mrpBdt = 700.00,
        ),
        ManufacturerCatalogMedicine(
            id = "beximco-napa-extend-665",
            manufacturer = "Beximco Pharma",
            brandName = "Napa Extend 665mg",
            genericName = "Paracetamol",
            strengthForm = "665 mg extended-release tablet",
            packSize = "Box of 100",
            unitsPerPack = 100,
            directTradePriceBdt = 1_025.00,
            mrpBdt = 1_250.00,
        ),
        ManufacturerCatalogMedicine(
            id = "square-ace-500",
            manufacturer = "Square Pharmaceuticals",
            brandName = "Ace 500mg",
            genericName = "Paracetamol",
            strengthForm = "500 mg tablet",
            packSize = "Box of 100",
            unitsPerPack = 100,
            directTradePriceBdt = 195.00,
            mrpBdt = 250.00,
        ),
        ManufacturerCatalogMedicine(
            id = "incepta-demo-500",
            manufacturer = "Incepta",
            brandName = "DemoCal 500mg",
            genericName = "Calcium carbonate",
            strengthForm = "500 mg tablet",
            packSize = "Box of 100",
            unitsPerPack = 100,
            directTradePriceBdt = 420.00,
            mrpBdt = 500.00,
        ),
        ManufacturerCatalogMedicine(
            id = "aci-demo-500",
            manufacturer = "ACI",
            brandName = "DemoParacetamol 500mg",
            genericName = "Paracetamol",
            strengthForm = "500 mg tablet",
            packSize = "Box of 100",
            unitsPerPack = 100,
            directTradePriceBdt = 190.00,
            mrpBdt = 250.00,
        ),
        ManufacturerCatalogMedicine(
            id = "healthcare-sergel-20",
            manufacturer = "Healthcare Pharmaceuticals",
            brandName = "Sergel 20mg",
            genericName = "Esomeprazole",
            strengthForm = "20 mg capsule",
            packSize = "Box of 100",
            unitsPerPack = 100,
            directTradePriceBdt = 550.00,
            mrpBdt = 700.00,
        ),
    )

    val inventory: StateFlow<List<InventoryMedicine>> = _inventory.asStateFlow()

    fun setOnline(isOnline: Boolean) {
        _isOnline.value = isOnline
    }

    fun setFulfillmentMode(mode: FulfillmentMode) {
        _fulfillmentMode.value = mode
    }

    fun findByBarcode(barcode: String): InventoryMedicine? {
        val normalized = barcode.trim()
        if (normalized.isEmpty()) return null
        return _inventory.value.firstOrNull {
            it.barcode?.equals(normalized, ignoreCase = true) == true
        }
    }

    fun addMedicine(draft: InventoryMedicineDraft): InventoryMedicine {
        val medicine = draft.toMedicine(id = nextId++)
        _inventory.update { it + medicine }
        return medicine
    }

    fun updateMedicine(id: Long, draft: InventoryMedicineDraft): InventoryMedicine? {
        val updatedMedicine = draft.toMedicine(id)
        var found = false
        _inventory.update { medicines ->
            medicines.map { medicine ->
                if (medicine.id == id) {
                    found = true
                    updatedMedicine
                } else {
                    medicine
                }
            }
        }
        return updatedMedicine.takeIf { found }
    }

    fun adjustStock(id: Long, adjustment: Int) {
        _inventory.update { medicines ->
            medicines.map { medicine ->
                if (medicine.id != id) {
                    medicine
                } else {
                    val quantity = (medicine.stockQuantity + adjustment).coerceAtLeast(0)
                    val status = when {
                        quantity == 0 -> InventoryStatus.OUT_OF_STOCK
                        medicine.status == InventoryStatus.OUT_OF_STOCK -> InventoryStatus.LOW_STOCK
                        else -> medicine.status
                    }
                    medicine.copy(stockQuantity = quantity, status = status)
                }
            }
        }
    }

    fun updateStatus(id: Long, status: InventoryStatus) {
        _inventory.update { medicines ->
            medicines.map { medicine ->
                if (medicine.id != id) {
                    medicine
                } else {
                    val quantity = when (status) {
                        InventoryStatus.OUT_OF_STOCK -> 0
                        InventoryStatus.IN_STOCK -> medicine.stockQuantity.coerceAtLeast(1)
                        InventoryStatus.LOW_STOCK -> medicine.stockQuantity.coerceAtLeast(1)
                    }
                    medicine.copy(stockQuantity = quantity, status = status)
                }
            }
        }
    }

    fun updatePrice(id: Long, unitPriceBdt: Double) {
        _inventory.update { medicines ->
            medicines.map { medicine ->
                if (medicine.id == id) medicine.copy(unitPriceBdt = unitPriceBdt) else medicine
            }
        }
    }

    fun deleteMedicine(id: Long) {
        _inventory.update { medicines -> medicines.filterNot { it.id == id } }
    }

    fun submitDemoBrandOrder(
        selections: List<BrandOrderSelection>,
        addAsReceivedToInventory: Boolean,
    ): DemoPurchaseOrder {
        require(selections.isNotEmpty()) { "Select at least one catalog item to create a demo order." }
        require(selections.all { it.quantityBoxes in 1..999 }) { "Order quantities must be between 1 and 999 boxes." }

        val selectedCatalogItems = selections.map { selection ->
            val catalogItem = manufacturerCatalog.firstOrNull { it.id == selection.catalogMedicineId }
                ?: error("Unknown manufacturer catalog item: ${selection.catalogMedicineId}")
            require(selection.quantityBoxes <= Int.MAX_VALUE / catalogItem.unitsPerPack) {
                "The requested quantity is too large to add to inventory."
            }
            catalogItem to selection.quantityBoxes
        }
        val total = selectedCatalogItems.sumOf { (item, boxes) -> item.directTradePriceBdt * boxes }
        require(total.isFinite()) { "The demo order total is outside the supported range." }

        val order = DemoPurchaseOrder(
            orderId = "DEMO-PO-${nextPurchaseOrderNumber.toString().padStart(4, '0')}",
            lines = selectedCatalogItems.map { (item, boxes) ->
                DemoPurchaseOrderLine(
                    manufacturer = item.manufacturer,
                    brandName = item.brandName,
                    packSize = item.packSize,
                    quantityBoxes = boxes,
                    totalUnits = item.unitsPerPack * boxes,
                    directTradePriceBdt = item.directTradePriceBdt,
                    mrpBdt = item.mrpBdt,
                )
            },
            wholesaleTotalBdt = total,
            addedToLocalInventory = addAsReceivedToInventory,
        )
        nextPurchaseOrderNumber += 1
        if (addAsReceivedToInventory) {
            selectedCatalogItems.forEach { (item, boxes) ->
                addReceivedCatalogStock(item, item.unitsPerPack * boxes)
            }
        }
        _purchaseOrders.update { it + order }
        return order
    }

    private fun addReceivedCatalogStock(item: ManufacturerCatalogMedicine, units: Int) {
        val existing = _inventory.value.firstOrNull {
            it.brandName.equals(item.brandName, ignoreCase = true)
        }
        if (existing != null) {
            adjustStock(existing.id, units)
            updateStatus(existing.id, InventoryStatus.IN_STOCK)
        } else {
            addMedicine(
                InventoryMedicineDraft(
                    barcode = null,
                    brandName = item.brandName,
                    genericName = item.genericName,
                    strengthForm = item.strengthForm,
                    unitPriceBdt = item.mrpBdt,
                    stockQuantity = units,
                    status = InventoryStatus.IN_STOCK,
                ),
            )
        }
    }

    private fun InventoryMedicineDraft.toMedicine(id: Long): InventoryMedicine {
        val quantity = if (status == InventoryStatus.OUT_OF_STOCK) 0 else stockQuantity
        val normalizedStatus = if (quantity == 0) InventoryStatus.OUT_OF_STOCK else status
        return InventoryMedicine(
            id = id,
            barcode = barcode?.trim()?.takeIf(String::isNotEmpty),
            brandName = brandName.trim(),
            genericName = genericName.trim(),
            strengthForm = strengthForm.trim(),
            unitPriceBdt = unitPriceBdt,
            stockQuantity = quantity,
            status = normalizedStatus,
        )
    }
}
