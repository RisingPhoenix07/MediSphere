package com.medisphere.pharmacy.data

data class InventoryMedicine(
    val id: Long,
    val barcode: String?,
    val brandName: String,
    val genericName: String,
    val strengthForm: String,
    val unitPriceBdt: Double,
    val stockQuantity: Int,
    val status: InventoryStatus,
)

data class InventoryMedicineDraft(
    val barcode: String?,
    val brandName: String,
    val genericName: String,
    val strengthForm: String,
    val unitPriceBdt: Double,
    val stockQuantity: Int,
    val status: InventoryStatus,
)

enum class InventoryStatus(val label: String) {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    fun next(): InventoryStatus = when (this) {
        IN_STOCK -> LOW_STOCK
        LOW_STOCK -> OUT_OF_STOCK
        OUT_OF_STOCK -> IN_STOCK
    }
}
