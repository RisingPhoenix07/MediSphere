package com.medisphere.pharmacy.ui

import androidx.lifecycle.ViewModel
import com.medisphere.pharmacy.data.BrandOrderSelection
import com.medisphere.pharmacy.data.DemoPurchaseOrder
import com.medisphere.pharmacy.data.FulfillmentMode
import com.medisphere.pharmacy.data.InventoryMedicine
import com.medisphere.pharmacy.data.InventoryMedicineDraft
import com.medisphere.pharmacy.data.InventoryStatus
import com.medisphere.pharmacy.data.MedicineQuote
import com.medisphere.pharmacy.data.MockPharmacyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class PharmacySection {
    DASHBOARD,
    PRESCRIPTION_QUEUE,
    QUOTE_CALCULATOR,
    INVENTORY,
    EARNINGS,
}

data class PharmacyUiState(
    val email: String = "",
    val drugLicenseNumber: String = "",
    val demoSessionActive: Boolean = false,
    val activeSection: PharmacySection = PharmacySection.DASHBOARD,
    val medicineName: String = "",
    val unitPriceInput: String = "",
    val quantityInput: String = "1",
    val selectedInventoryMedicineId: Long? = null,
    val quotePriceManuallyEdited: Boolean = false,
    val isOnline: Boolean = true,
    val fulfillmentMode: FulfillmentMode = FulfillmentMode.DELIVERY_AND_PICKUP,
)

class PharmacyViewModel(
    private val pharmacyRepository: MockPharmacyRepository = MockPharmacyRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(PharmacyUiState())
    val uiState: StateFlow<PharmacyUiState> = _uiState.asStateFlow()
    val inventory: StateFlow<List<InventoryMedicine>> = pharmacyRepository.inventory
    val manufacturerCatalog = pharmacyRepository.manufacturerCatalog
    val purchaseOrders: StateFlow<List<DemoPurchaseOrder>> = pharmacyRepository.purchaseOrders

    fun setOnline(isOnline: Boolean) {
        pharmacyRepository.setOnline(isOnline)
        _uiState.update { it.copy(isOnline = isOnline) }
    }

    fun setFulfillmentMode(mode: FulfillmentMode) {
        pharmacyRepository.setFulfillmentMode(mode)
        _uiState.update { it.copy(fulfillmentMode = mode) }
    }

    fun submitDemoBrandOrder(
        selections: List<BrandOrderSelection>,
        addAsReceivedToInventory: Boolean,
    ): DemoPurchaseOrder = pharmacyRepository.submitDemoBrandOrder(
        selections = selections,
        addAsReceivedToInventory = addAsReceivedToInventory,
    )

    fun updateEmail(value: String) {
        _uiState.update { it.copy(email = value) }
    }

    fun updateDrugLicenseNumber(value: String) {
        _uiState.update { it.copy(drugLicenseNumber = value) }
    }

    fun enterDemoWorkspace() {
        _uiState.update { it.copy(demoSessionActive = true) }
    }

    fun selectSection(section: PharmacySection) {
        _uiState.update { state ->
            if (
                section == PharmacySection.QUOTE_CALCULATOR &&
                state.selectedInventoryMedicineId == null &&
                state.medicineName.isBlank()
            ) {
                pharmacyRepository.inventory.value.firstOrNull()?.let { medicine ->
                    state.withSelectedMedicine(medicine, section)
                } ?: state.copy(activeSection = section)
            } else {
                state.copy(activeSection = section)
            }
        }
    }

    fun prepareQuoteFor(medicineName: String) {
        val normalizedName = medicineName.normalizedMedicineName()
        val match = pharmacyRepository.inventory.value.firstOrNull { medicine ->
            val brand = medicine.brandName.normalizedMedicineName()
            val generic = medicine.genericName.normalizedMedicineName()
            brand.isNotEmpty() && normalizedName.contains(brand) ||
                generic.isNotEmpty() && normalizedName.contains(generic)
        }
        _uiState.update { state ->
            state.copy(
                activeSection = PharmacySection.QUOTE_CALCULATOR,
                medicineName = match?.brandName ?: medicineName,
                unitPriceInput = match?.unitPriceBdt?.toString().orEmpty(),
                selectedInventoryMedicineId = match?.id,
                quotePriceManuallyEdited = false,
            )
        }
    }

    fun updateMedicineName(value: String) {
        val match = pharmacyRepository.inventory.value.firstOrNull {
            it.brandName.equals(value.trim(), ignoreCase = true) ||
                it.genericName.equals(value.trim(), ignoreCase = true)
        }
        _uiState.update { state ->
            if (match != null) {
                state.copy(
                    medicineName = value,
                    unitPriceInput = match.unitPriceBdt.toString(),
                    selectedInventoryMedicineId = match.id,
                    quotePriceManuallyEdited = false,
                )
            } else {
                state.copy(
                    medicineName = value,
                    unitPriceInput = if (
                        state.selectedInventoryMedicineId != null &&
                        !state.quotePriceManuallyEdited
                    ) {
                        ""
                    } else {
                        state.unitPriceInput
                    },
                    selectedInventoryMedicineId = null,
                )
            }
        }
    }

    fun selectInventoryMedicine(medicine: InventoryMedicine) {
        _uiState.update { it.withSelectedMedicine(medicine) }
    }

    fun updateUnitPrice(value: String) {
        _uiState.update { state ->
            state.copy(unitPriceInput = value, quotePriceManuallyEdited = true)
        }
    }

    fun updateQuantity(value: String) {
        _uiState.update { it.copy(quantityInput = value.filter(Char::isDigit).take(4)) }
    }

    fun addInventoryMedicine(draft: InventoryMedicineDraft) {
        pharmacyRepository.addMedicine(draft)
    }

    fun addScannedInventoryUnit(barcode: String): Boolean {
        val medicine = pharmacyRepository.findByBarcode(barcode) ?: return false
        pharmacyRepository.adjustStock(medicine.id, 1)
        return true
    }

    fun updateInventoryMedicine(id: Long, draft: InventoryMedicineDraft) {
        val updated = pharmacyRepository.updateMedicine(id, draft) ?: return
        _uiState.update { state ->
            if (state.selectedInventoryMedicineId != id) {
                state
            } else {
                state.copy(
                    medicineName = updated.brandName,
                    unitPriceInput = if (state.quotePriceManuallyEdited) {
                        state.unitPriceInput
                    } else {
                        updated.unitPriceBdt.toString()
                    },
                )
            }
        }
    }

    fun adjustInventoryStock(id: Long, adjustment: Int) {
        pharmacyRepository.adjustStock(id, adjustment)
    }

    fun cycleInventoryStatus(id: Long) {
        val current = pharmacyRepository.inventory.value.firstOrNull { it.id == id } ?: return
        pharmacyRepository.updateStatus(id, current.status.next())
    }

    fun updateInventoryPrice(id: Long, unitPriceBdt: Double) {
        pharmacyRepository.updatePrice(id, unitPriceBdt)
        _uiState.update { state ->
            if (state.selectedInventoryMedicineId == id && !state.quotePriceManuallyEdited) {
                state.copy(unitPriceInput = unitPriceBdt.toString())
            } else {
                state
            }
        }
    }

    fun deleteInventoryMedicine(id: Long) {
        pharmacyRepository.deleteMedicine(id)
        _uiState.update { state ->
            if (state.selectedInventoryMedicineId == id) {
                state.copy(
                    medicineName = "",
                    unitPriceInput = "",
                    selectedInventoryMedicineId = null,
                    quotePriceManuallyEdited = false,
                )
            } else {
                state
            }
        }
    }

    fun quote(): MedicineQuote? {
        val state = _uiState.value
        val price = state.unitPriceInput.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it >= 0.0 }
            ?: return null
        val quantity = state.quantityInput.toIntOrNull()
            ?.takeIf { it > 0 }
            ?: return null
        if (state.medicineName.isBlank()) return null
        val total = price * quantity
        if (!total.isFinite() || total > Long.MAX_VALUE.toDouble() / 100) return null

        return MedicineQuote(
            medicineName = state.medicineName.trim(),
            unitPrice = price,
            quantity = quantity,
        )
    }

    private fun PharmacyUiState.withSelectedMedicine(
        medicine: InventoryMedicine,
        section: PharmacySection = this.activeSection,
    ) = copy(
        activeSection = section,
        medicineName = medicine.brandName,
        unitPriceInput = medicine.unitPriceBdt.toString(),
        selectedInventoryMedicineId = medicine.id,
        quotePriceManuallyEdited = false,
    )

    private fun String.normalizedMedicineName(): String =
        filter(Char::isLetterOrDigit).lowercase()
}
