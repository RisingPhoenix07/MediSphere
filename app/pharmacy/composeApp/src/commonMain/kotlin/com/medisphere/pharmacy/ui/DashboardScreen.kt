package com.medisphere.pharmacy.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medisphere.pharmacy.data.InventoryMedicine
import com.medisphere.pharmacy.data.FulfillmentMode
import com.medisphere.pharmacy.data.samplePrescriptionRequests
import com.medisphere.pharmacy.ui.components.LegendDot
import com.medisphere.pharmacy.ui.components.PortalCard
import com.medisphere.pharmacy.ui.components.PrimaryActionButton
import com.medisphere.pharmacy.ui.components.SectionHeading
import com.medisphere.pharmacy.ui.components.StatusPill
import com.medisphere.pharmacy.ui.theme.PharmacyColors

@Composable
fun DashboardScreen(
    inventory: List<InventoryMedicine>,
    isOnline: Boolean,
    fulfillmentMode: FulfillmentMode,
    onOnlineChange: (Boolean) -> Unit,
    onFulfillmentModeChange: (FulfillmentMode) -> Unit,
    onOpenQueue: () -> Unit,
) {
    val availableUnits = inventory.sumOf { it.stockQuantity }
    val stockedMedicines = inventory.count { it.stockQuantity > 0 }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 980.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    LiveBroadcastSpotlight(
                        isOnline = isOnline,
                        fulfillmentMode = fulfillmentMode,
                        onOnlineChange = onOnlineChange,
                        onFulfillmentModeChange = onFulfillmentModeChange,
                        onOpenQueue = onOpenQueue,
                        modifier = Modifier.width(310.dp),
                    )
                    KpiGrid(
                        modifier = Modifier.weight(1f),
                        stockedMedicines = stockedMedicines,
                        availableUnits = availableUnits,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    LiveBroadcastSpotlight(
                        isOnline = isOnline,
                        fulfillmentMode = fulfillmentMode,
                        onOnlineChange = onOnlineChange,
                        onFulfillmentModeChange = onFulfillmentModeChange,
                        onOpenQueue = onOpenQueue,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    KpiGrid(
                        modifier = Modifier.fillMaxWidth(),
                        stockedMedicines = stockedMedicines,
                        availableUnits = availableUnits,
                    )
                }
            }
        }

        ActivityAnalyticsCard()

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 900.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    TopMedicinesCard(
                        inventory = inventory,
                        modifier = Modifier.weight(1.15f),
                    )
                    FulfillmentFunnelCard(modifier = Modifier.weight(0.85f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    TopMedicinesCard(inventory = inventory)
                    FulfillmentFunnelCard()
                }
            }
        }
    }
}

@Composable
private fun LiveBroadcastSpotlight(
    isOnline: Boolean,
    fulfillmentMode: FulfillmentMode,
    onOnlineChange: (Boolean) -> Unit,
    onFulfillmentModeChange: (FulfillmentMode) -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = PharmacyColors.SpotlightStart,
        border = androidx.compose.foundation.BorderStroke(1.dp, PharmacyColors.SpotlightEnd),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(PharmacyColors.SpotlightStart, PharmacyColors.SpotlightEnd),
                    ),
                )
                .padding(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                StatusPill("Live Rx Broadcasts · demo")
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Store Availability",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Set how patients see your store when broadcasts are available.",
                        color = PharmacyColors.MutedText,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            if (isOnline) "Online · accepting requests" else "Offline · requests paused",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            if (isOnline) "Visible as available" else "Not accepting prescription requests",
                            color = PharmacyColors.MutedText,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    Switch(checked = isOnline, onCheckedChange = onOnlineChange)
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Fulfillment Option",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    FulfillmentModeSelector(
                        mode = fulfillmentMode,
                        onModeChange = onFulfillmentModeChange,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MiniStat("Urgent Rx", "—", Modifier.weight(1f))
                    MiniStat("Pending", "${samplePrescriptionRequests.size}", Modifier.weight(1f))
                    MiniStat("Avg reply", "—", Modifier.weight(1f))
                }
                PrimaryActionButton(
                    text = "Open Live Queue",
                    onClick = onOpenQueue,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = PharmacyColors.MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FulfillmentModeSelector(
    mode: FulfillmentMode,
    onModeChange: (FulfillmentMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(PharmacyColors.Card)
            .border(1.dp, PharmacyColors.Border, RoundedCornerShape(10.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        FulfillmentMode.entries.forEach { option ->
            val selected = option == mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) PharmacyColors.SpotlightEnd else Color.Transparent)
                    .selectable(
                        selected = selected,
                        onClick = { onModeChange(option) },
                        role = Role.RadioButton,
                    )
                    .padding(horizontal = 5.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (option == FulfillmentMode.DELIVERY_AND_PICKUP) "🚚 Delivery & Pickup" else "🏪 Pickup Only",
                    color = if (selected) PharmacyColors.Primary else PharmacyColors.MutedText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun KpiGrid(
    modifier: Modifier = Modifier,
    stockedMedicines: Int,
    availableUnits: Int,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiCard("Demo Quotes Previewed", "0", "No quotes sent", Modifier.weight(1f))
            KpiCard("Sample Rx Queue", "${samplePrescriptionRequests.size}", "Illustrative data", Modifier.weight(1f), positive = false)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiCard("Stocked Medicines", "$stockedMedicines", "Local inventory", Modifier.weight(1f), positive = true)
            KpiCard("Available Units", "$availableUnits", "Local inventory", Modifier.weight(1f), positive = true)
        }
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    badge: String,
    modifier: Modifier = Modifier,
    positive: Boolean = true,
) {
    PortalCard(
        modifier = modifier.height(142.dp),
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium,
            color = PharmacyColors.MutedText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PharmacyColors.Text,
        )
        StatusPill(badge, positive = positive)
    }
}

@Composable
private fun ActivityAnalyticsCard() {
    PortalCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeading("Quote & Rx Activity", "Local demo activity trend")
            Spacer(Modifier.weight(1f))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LegendDot("Quote Volume", PharmacyColors.ChartStart)
                LegendDot("Fulfillment Rate", PharmacyColors.Interactive)
            }
        }
        ActivityChart()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                Text(it, color = PharmacyColors.MutedText, style = MaterialTheme.typography.labelSmall)
            }
        }
        Text(
            "Illustrative activity only · no live prescriptions or fulfillment events",
            color = PharmacyColors.MutedText,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun ActivityChart() {
    val quoteValues = listOf(0.36f, 0.58f, 0.43f, 0.76f, 0.62f, 0.87f, 0.68f)
    val fulfillmentValues = listOf(0.25f, 0.38f, 0.34f, 0.53f, 0.47f, 0.66f, 0.57f)
    var selectedIndex by remember { mutableIntStateOf(4) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(206.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { position ->
                        selectedIndex = (
                            position.x / size.width * quoteValues.size
                        ).toInt().coerceIn(0, quoteValues.lastIndex)
                    }
                }
        ) {
            val left = 14.dp.toPx()
            val right = size.width - 14.dp.toPx()
            val top = 14.dp.toPx()
            val bottom = size.height - 16.dp.toPx()
            val plotHeight = bottom - top
            val gap = (right - left) / quoteValues.size
            val barWidth = gap * 0.46f
            val centers = quoteValues.indices.map { left + gap * (it + 0.5f) }

            for (grid in 0..3) {
                val y = top + plotHeight * grid / 3f
                drawLine(
                    PharmacyColors.Border,
                    Offset(left, y),
                    Offset(right, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            quoteValues.forEachIndexed { index, value ->
                val barHeight = plotHeight * value
                val barTop = bottom - barHeight
                val selected = index == selectedIndex
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PharmacyColors.ChartStart,
                            PharmacyColors.ChartEnd.copy(alpha = 0.45f),
                        ),
                        startY = barTop,
                        endY = bottom,
                    ),
                    topLeft = Offset(centers[index] - barWidth / 2f, barTop),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(7.dp.toPx()),
                    alpha = if (selected) 1f else 0.76f,
                )
            }

            val points = fulfillmentValues.indices.map { index ->
                Offset(
                    centers[index],
                    bottom - plotHeight * fulfillmentValues[index],
                )
            }
            val curve = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (index in 0 until points.lastIndex) {
                    val start = points[index]
                    val end = points[index + 1]
                    val midX = (start.x + end.x) / 2f
                    cubicTo(midX, start.y, midX, end.y, end.x, end.y)
                }
            }
            drawPath(
                curve,
                PharmacyColors.Interactive,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )
            points.forEachIndexed { index, point ->
                drawCircle(Color.White, radius = 5.dp.toPx(), center = point)
                drawCircle(
                    PharmacyColors.Interactive,
                    radius = 3.dp.toPx(),
                    center = point,
                    style = Stroke(width = 2.dp.toPx()),
                )
                if (index == selectedIndex) {
                    drawLine(
                        PharmacyColors.Interactive.copy(alpha = 0.45f),
                        Offset(point.x, top),
                        Offset(point.x, bottom),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }
        }
        Surface(
            modifier = Modifier.align(Alignment.TopEnd),
            shape = RoundedCornerShape(6.dp),
            color = PharmacyColors.SpotlightStart,
        ) {
            Text(
                "${listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")[selectedIndex]} · sample",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                color = PharmacyColors.Primary,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun TopMedicinesCard(
    inventory: List<InventoryMedicine>,
    modifier: Modifier = Modifier,
) {
    PortalCard(modifier = modifier) {
        SectionHeading("Top Dispensed Medicines", "Sample inventory ranking · not sales data")
        if (inventory.isEmpty()) {
            Text("No medicines in local inventory.", color = PharmacyColors.MutedText)
        } else {
            inventory.sortedByDescending { it.stockQuantity }.take(4).forEachIndexed { index, medicine ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(PharmacyColors.SpotlightStart),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "${index + 1}",
                            color = PharmacyColors.Primary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            medicine.brandName,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            medicine.genericName,
                            color = PharmacyColors.MutedText,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(formatBdt(medicine.unitPriceBdt), fontWeight = FontWeight.SemiBold)
                        StatusPill(medicine.status.label, medicine.status)
                    }
                }
            }
        }
    }
}

@Composable
private fun FulfillmentFunnelCard(modifier: Modifier = Modifier) {
    val steps = listOf(
        Triple("Broadcasts Viewed", 3, 1f),
        Triple("Quotes Prepared", 2, 0.68f),
        Triple("Ready for Pickup/Delivery", 1, 0.36f),
    )
    PortalCard(modifier = modifier) {
        SectionHeading("Rx Fulfillment Funnel", "Illustrative sample counts")
        steps.forEach { (label, count, fraction) ->
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    Text("$count", fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(CircleShape)
                        .background(PharmacyColors.Subtle),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(9.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(PharmacyColors.Interactive, PharmacyColors.ChartStart),
                                ),
                                CircleShape,
                            ),
                    )
                }
            }
        }
    }
}

private fun formatBdt(value: Double): String {
    val cents = (value * 100).toLong().coerceAtLeast(0)
    return "৳${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}
