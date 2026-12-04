package com.medisphere.pharmacy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.medisphere.pharmacy.data.MedicineQuote
import kotlin.math.roundToLong

@Composable
fun QuoteCalculatorScreen(
    state: PharmacyUiState,
    onMedicineNameChange: (String) -> Unit,
    onUnitPriceChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    quote: MedicineQuote?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        InfoBanner(
            title = "Quote preview",
            text = "Enter your own unit price and quantity. This calculator does not fetch or confirm medicine pricing.",
        )
        ContentCard {
            Text("Medicine quote", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            PharmacyTextField(
                value = state.medicineName,
                onValueChange = onMedicineNameChange,
                label = "Medicine name",
                placeholder = "e.g. Paracetamol 500 mg",
            )
            Spacer(Modifier.height(12.dp))
            PharmacyTextField(
                value = state.unitPriceInput,
                onValueChange = onUnitPriceChange,
                label = "Unit price",
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
            )
            Spacer(Modifier.height(12.dp))
            PharmacyTextField(
                value = state.quantityInput,
                onValueChange = onQuantityChange,
                label = "Quantity",
                placeholder = "1",
                keyboardType = KeyboardType.Number,
            )
            Spacer(Modifier.height(20.dp))
            if (quote == null) {
                DataLabelValue("Estimated total", "—")
            } else {
                DataLabelValue("Estimated total for ${quote.quantity} units", formatAmount(quote.total))
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (quote == null) {
                    "Add a medicine name, valid unit price, and quantity to calculate a total."
                } else {
                    "Preview for ${quote.medicineName}. Confirm final price and availability with your pharmacy. No currency is configured."
                },
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

private fun formatAmount(amount: Double): String {
    val cents = (amount * 100).roundToLong()
    val whole = cents / 100
    val fraction = (cents % 100).toString().padStart(2, '0')
    return "$whole.$fraction"
}
