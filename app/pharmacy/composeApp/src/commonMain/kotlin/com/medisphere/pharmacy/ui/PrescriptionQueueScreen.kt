package com.medisphere.pharmacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medisphere.pharmacy.data.InventoryMedicine
import com.medisphere.pharmacy.data.samplePrescriptionRequests
import com.medisphere.pharmacy.ui.components.PortalCard
import com.medisphere.pharmacy.ui.components.PrimaryActionButton
import com.medisphere.pharmacy.ui.components.SectionHeading
import com.medisphere.pharmacy.ui.components.StatusPill
import com.medisphere.pharmacy.ui.theme.PharmacyColors

@Composable
fun PrescriptionQueueScreen(
    inventory: List<InventoryMedicine>,
    onPrepareQuote: (String) -> Unit,
) {
    var selectedId by remember { mutableStateOf(samplePrescriptionRequests.firstOrNull()?.id) }
    val selectedRequest = samplePrescriptionRequests.firstOrNull { it.id == selectedId }
        ?: samplePrescriptionRequests.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PortalCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    SectionHeading("Prescription Queue", "Illustrative requests · live broadcast is not connected")
                }
                StatusPill("${samplePrescriptionRequests.size} samples")
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 900.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    QueueRequestList(
                        selectedId = selectedRequest?.id,
                        onSelect = { selectedId = it },
                        onPrepareQuote = onPrepareQuote,
                        modifier = Modifier.weight(1.1f),
                    )
                    selectedRequest?.let { request ->
                        QueueInspector(
                            request = request,
                            inventory = inventory,
                            onPrepareQuote = onPrepareQuote,
                            modifier = Modifier.weight(0.9f),
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    QueueRequestList(
                        selectedId = selectedRequest?.id,
                        onSelect = { selectedId = it },
                        onPrepareQuote = onPrepareQuote,
                    )
                    selectedRequest?.let { request ->
                        QueueInspector(
                            request = request,
                            inventory = inventory,
                            onPrepareQuote = onPrepareQuote,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueRequestList(
    selectedId: String?,
    onSelect: (String) -> Unit,
    onPrepareQuote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        samplePrescriptionRequests.forEach { request ->
            PortalCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(request.id) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (request.id == selectedId) PharmacyColors.SpotlightStart else PharmacyColors.Subtle,
                    ) {
                        Text(
                            request.id,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            color = PharmacyColors.Primary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        request.receivedAt,
                        color = PharmacyColors.MutedText,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        request.area,
                        color = PharmacyColors.MutedText,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(request.medicineSummary, fontWeight = FontWeight.SemiBold)
                Text(request.quantitySummary, color = PharmacyColors.MutedText, style = MaterialTheme.typography.bodySmall)
                PrimaryActionButton(
                    text = "Prepare Quote",
                    onClick = { onPrepareQuote(request.medicineSummary) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun QueueInspector(
    request: com.medisphere.pharmacy.data.PrescriptionRequest,
    inventory: List<InventoryMedicine>,
    onPrepareQuote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val matchingMedicine = inventory.firstOrNull {
        request.medicineSummary.contains(it.brandName, ignoreCase = true) ||
            request.medicineSummary.contains(it.genericName, ignoreCase = true)
    }

    PortalCard(modifier = modifier.widthIn(min = 260.dp)) {
        SectionHeading("Prescription Inspector", "Request ${request.id}")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Area", modifier = Modifier.weight(1f), color = PharmacyColors.MutedText)
            Text(request.area, fontWeight = FontWeight.SemiBold)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Medicine", modifier = Modifier.weight(1f), color = PharmacyColors.MutedText)
            Text(
                request.medicineSummary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Requested", modifier = Modifier.weight(1f), color = PharmacyColors.MutedText)
            Text(request.quantitySummary, fontWeight = FontWeight.SemiBold)
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PharmacyColors.Subtle,
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Quick quote preview", fontWeight = FontWeight.SemiBold)
                if (matchingMedicine == null) {
                    Text(
                        "No matching medicine in local inventory. Verify the product and price manually.",
                        color = PharmacyColors.MutedText,
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Text(
                        "${matchingMedicine.brandName} · ৳${formatPrice(matchingMedicine.unitPriceBdt)}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    StatusPill(
                        "${matchingMedicine.stockQuantity} units · ${matchingMedicine.status.label}",
                        matchingMedicine.status,
                    )
                }
            }
        }
        PrimaryActionButton(
            text = "Prepare Quote",
            onClick = { onPrepareQuote(request.medicineSummary) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun formatPrice(price: Double): String {
    val cents = (price * 100).toLong().coerceAtLeast(0)
    return "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}
