package com.medisphere.pharmacy.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medisphere.pharmacy.ui.components.DataLabelValue
import com.medisphere.pharmacy.ui.components.PortalCard
import com.medisphere.pharmacy.ui.components.SectionHeading
import com.medisphere.pharmacy.ui.theme.PharmacyColors

@Composable
fun EarningsScreen() {
    var showSampleAnalytics by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        PortalCard {
            SectionHeading("Earnings are not connected", "Financial data is unavailable")
            Text(
                "No sales, commission, or payout figures are connected to this frontend demo. Live financial data will only appear after an approved integration is configured.",
                color = PharmacyColors.MutedText,
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text("Preview Sample Analytics", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Clearly labeled illustrative BDT values; not actual earnings.",
                        color = PharmacyColors.MutedText,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(
                    checked = showSampleAnalytics,
                    onCheckedChange = { showSampleAnalytics = it },
                )
            }
        }

        if (showSampleAnalytics) {
            SamplePayoutChart()
            CommissionBreakdown()
        }
    }
}

@Composable
private fun SamplePayoutChart() {
    val values = listOf(0.35f, 0.53f, 0.44f, 0.73f, 0.62f, 0.88f)
    PortalCard {
        SectionHeading("Sample payout trend", "Illustrative data · not linked to transactions")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(PharmacyColors.ChartStart, CircleShape),
            )
            Text("Sample payout (BDT)", color = PharmacyColors.MutedText, style = MaterialTheme.typography.labelSmall)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val left = 10.dp.toPx()
                val bottom = size.height - 8.dp.toPx()
                val chartHeight = size.height - 22.dp.toPx()
                val gap = (size.width - 2 * left) / values.size
                val barWidth = gap * 0.48f
                for (line in 0..3) {
                    val y = 8.dp.toPx() + chartHeight * line / 3f
                    drawLine(
                        PharmacyColors.Border,
                        Offset(left, y),
                        Offset(size.width - left, y),
                        1.dp.toPx(),
                    )
                }
                values.forEachIndexed { index, value ->
                    val height = chartHeight * value
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(PharmacyColors.ChartStart, PharmacyColors.ChartEnd),
                            startY = bottom - height,
                            endY = bottom,
                        ),
                        topLeft = Offset(left + gap * index + (gap - barWidth) / 2f, bottom - height),
                        size = Size(barWidth, height),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun").forEach {
                Text(it, color = PharmacyColors.MutedText, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun CommissionBreakdown() {
    PortalCard {
        SectionHeading("Sample commission breakdown", "Illustrative amounts · no real payout")
        DataLabelValue("Sample gross sales", "৳18,400.00")
        DataLabelValue("Sample platform commission (5%)", "− ৳920.00")
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = PharmacyColors.SpotlightStart,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Sample estimated payout", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text("৳17,480.00", fontWeight = FontWeight.Bold, color = PharmacyColors.Primary)
            }
        }
        Text(
            "The commission rate and amounts above are fictitious examples for layout preview only.",
            color = PharmacyColors.MutedText,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
