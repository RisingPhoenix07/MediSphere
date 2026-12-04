package com.medisphere.pharmacy.ui

import androidx.lifecycle.ViewModel
import com.medisphere.pharmacy.data.MedicineQuote
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class PharmacySection {
    PRESCRIPTION_QUEUE,
    QUOTE_CALCULATOR,
}

data class PharmacyUiState(
    val email: String = "",
    val drugLicenseNumber: String = "",
    val demoSessionActive: Boolean = false,
    val activeSection: PharmacySection = PharmacySection.PRESCRIPTION_QUEUE,
    val medicineName: String = "",
    val unitPriceInput: String = "",
    val quantityInput: String = "1",
)

class PharmacyViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PharmacyUiState())
    val uiState: StateFlow<PharmacyUiState> = _uiState.asStateFlow()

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
        _uiState.update { it.copy(activeSection = section) }
    }

    fun updateMedicineName(value: String) {
        _uiState.update { it.copy(medicineName = value) }
    }

    fun updateUnitPrice(value: String) {
        _uiState.update { it.copy(unitPriceInput = value) }
    }

    fun updateQuantity(value: String) {
        _uiState.update { it.copy(quantityInput = value.filter(Char::isDigit).take(4)) }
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
}
