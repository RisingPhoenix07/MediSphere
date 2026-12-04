package com.medisphere.pharmacy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medisphere.pharmacy.data.samplePrescriptionRequests

@Composable
fun PrescriptionQueueScreen() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoBanner(
            title = "Sample queue",
            text = "These illustrative requests are local demo content. Live prescription broadcasts are not connected.",
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Incoming requests", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("${samplePrescriptionRequests.size} examples", color = MaterialTheme.colorScheme.secondary)
        }
        samplePrescriptionRequests.forEach { request ->
            ContentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(request.medicineSummary, fontWeight = FontWeight.Bold)
                        Text(request.quantitySummary, color = MaterialTheme.colorScheme.secondary)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            request.status,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                DataLabelValue("Request", request.id)
                Spacer(Modifier.height(6.dp))
                DataLabelValue("Delivery area", request.area)
                Spacer(Modifier.height(6.dp))
                DataLabelValue("Received", request.receivedAt)
            }
        }
    }
}
