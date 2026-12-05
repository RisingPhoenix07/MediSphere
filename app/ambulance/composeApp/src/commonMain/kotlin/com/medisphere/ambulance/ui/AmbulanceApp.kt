package com.medisphere.ambulance.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medisphere.ambulance.data.AmbulanceTrip
import com.medisphere.ambulance.data.EmergencyRequest
import com.medisphere.ambulance.data.MockAmbulanceRepository
import com.medisphere.ambulance.data.PortalSection
import com.medisphere.ambulance.data.ProviderType
import com.medisphere.ambulance.data.TripLedgerEntry
import com.medisphere.ambulance.data.TripStage
import com.medisphere.ambulance.ui.components.AmbulancePortalScaffold
import com.medisphere.ambulance.ui.components.DarkActionButton
import com.medisphere.ambulance.ui.components.PortalCard
import com.medisphere.ambulance.ui.components.PrimaryActionButton
import com.medisphere.ambulance.ui.components.SectionHeading
import com.medisphere.ambulance.ui.components.StatusPill
import com.medisphere.ambulance.ui.theme.AmbulanceColors
import com.medisphere.ambulance.ui.theme.AmbulanceTheme
import kotlinx.coroutines.delay

@Composable
fun AmbulanceApp() {
    var section by remember { mutableStateOf(PortalSection.OVERVIEW) }
    var isOnDuty by remember { mutableStateOf(true) }
    var providerType by remember { mutableStateOf(ProviderType.INDEPENDENT) }
    var verified by remember { mutableStateOf(false) }
    var selectedRequestId by remember { mutableStateOf<String?>(null) }
    var activeTrip by remember { mutableStateOf<AmbulanceTrip?>(null) }
    var tripStage by remember { mutableStateOf(TripStage.ACCEPTED) }
    var etaSeconds by remember { mutableStateOf(8 * 60) }
    var selectedActivity by remember { mutableStateOf(4) }
    var notice by remember { mutableStateOf<String?>(null) }
    val requests = remember { mutableStateListOf<EmergencyRequest>().apply { addAll(MockAmbulanceRepository.emergencyRequests()) } }

    LaunchedEffect(section) {
        while (section == PortalSection.DISPATCH) {
            delay(1_000)
            for (index in requests.indices) {
                if (requests[index].secondsRemaining > 0) {
                    requests[index] = requests[index].copy(secondsRemaining = requests[index].secondsRemaining - 1)
                }
            }
        }
    }

    LaunchedEffect(activeTrip?.id, tripStage) {
        while (activeTrip != null && tripStage != TripStage.COMPLETED && etaSeconds > 0) {
            delay(1_000)
            etaSeconds -= 1
        }
    }

    AmbulanceTheme {
        AmbulancePortalScaffold(
            section = section,
            onSectionSelected = { section = it },
            isOnDuty = isOnDuty,
            onDutyChange = { isOnDuty = it },
            verificationActive = verified,
        ) {
            notice?.let { message -> NoticeBanner(message) { notice = null } }
            when (section) {
                PortalSection.OVERVIEW -> OverviewScreen(
                    isOnDuty = isOnDuty,
                    onDutyChange = { isOnDuty = it },
                    providerType = providerType,
                    onProviderTypeChange = { providerType = it },
                    onSimulateDispatch = {
                        val next = MockAmbulanceRepository.emergencyRequests().first().copy(
                            id = "MS-ER-LIVE",
                            pickup = "Banani Road 11",
                            destination = "Square Hospital ER, Panthapath",
                            secondsRemaining = 30,
                        )
                        if (requests.none { it.id == next.id }) requests.add(0, next)
                        selectedRequestId = next.id
                        section = PortalSection.DISPATCH
                        notice = "Local demo dispatch added to the queue."
                    },
                    onOpenQueue = { section = PortalSection.DISPATCH },
                    selectedActivity = selectedActivity,
                    onActivitySelected = { selectedActivity = it },
                )
                PortalSection.DISPATCH -> DispatchQueueScreen(
                    requests = requests,
                    selectedRequestId = selectedRequestId,
                    providerType = providerType,
                    isOnDuty = isOnDuty,
                    onDutyChange = { isOnDuty = it },
                    onSelect = { selectedRequestId = it },
                    onAccept = { request ->
                        activeTrip = AmbulanceTrip(
                            id = request.id,
                            pickup = request.pickup,
                            destination = request.destination,
                            distanceKm = request.distanceKm,
                            tier = request.tier,
                            fareBdt = request.fareBdt,
                            patientLabel = request.patientLabel,
                            contact = "017••• 4832",
                        )
                        tripStage = TripStage.ACCEPTED
                        etaSeconds = 8 * 60
                        requests.removeAll { it.id == request.id }
                        selectedRequestId = null
                        notice = "Dispatch accepted. This local demo does not contact a patient or hospital."
                        section = PortalSection.TRIP
                    },
                    onDecline = { request ->
                        requests.removeAll { it.id == request.id }
                        if (selectedRequestId == request.id) selectedRequestId = requests.firstOrNull()?.id
                        notice = "Request declined in the local demo queue."
                    },
                    onShowNotice = { notice = it },
                )
                PortalSection.TRIP -> ActiveTripScreen(
                    trip = activeTrip,
                    stage = tripStage,
                    etaSeconds = etaSeconds,
                    onAdvance = {
                        tripStage = when (tripStage) {
                            TripStage.ACCEPTED -> TripStage.ARRIVED
                            TripStage.ARRIVED -> TripStage.ONBOARD
                            TripStage.ONBOARD -> TripStage.COMPLETED
                            TripStage.COMPLETED -> TripStage.COMPLETED
                        }
                        if (tripStage == TripStage.COMPLETED) notice = "Trip completed. No dispatch or payment was sent."
                    },
                    onReturn = { section = PortalSection.OVERVIEW },
                    onOpenQueue = { section = PortalSection.DISPATCH },
                    onShowNotice = { notice = it },
                )
                PortalSection.FLEET -> FleetVerificationScreen(
                    providerType = providerType,
                    onProviderTypeChange = { providerType = it },
                    verified = verified,
                    onVerificationChange = {
                        verified = it
                        notice = if (it) "Demo profile marked verified active." else "Demo profile returned to pending approval."
                    },
                )
                PortalSection.EARNINGS -> EarningsScreen(providerType)
            }
        }
    }
}

@Composable
private fun NoticeBanner(message: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(AmbulanceColors.Inner).border(1.dp, AmbulanceColors.Border, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(message, modifier = Modifier.weight(1f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
        Text(
            "×",
            modifier = Modifier.clickable(
                role = Role.Button,
                onClickLabel = "Dismiss notification",
                onClick = onDismiss,
            ).padding(horizontal = 4.dp),
            color = AmbulanceColors.Muted,
        )
    }
}

@Composable
private fun OverviewScreen(
    isOnDuty: Boolean,
    onDutyChange: (Boolean) -> Unit,
    providerType: ProviderType,
    onProviderTypeChange: (ProviderType) -> Unit,
    onSimulateDispatch: () -> Unit,
    onOpenQueue: () -> Unit,
    selectedActivity: Int,
    onActivitySelected: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Dispatch overview", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("A clear view of today’s emergency response activity.", color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodyMedium)
            }
            StatusPill("DEMO DATA", neutral = true)
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 980.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    SpotlightCard(
                        modifier = Modifier.width(310.dp),
                        isOnDuty = isOnDuty,
                        onDutyChange = onDutyChange,
                        providerType = providerType,
                        onProviderTypeChange = onProviderTypeChange,
                        onSimulateDispatch = onSimulateDispatch,
                        onOpenQueue = onOpenQueue,
                    )
                    KpiGrid(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SpotlightCard(
                        modifier = Modifier.fillMaxWidth(),
                        isOnDuty = isOnDuty,
                        onDutyChange = onDutyChange,
                        providerType = providerType,
                        onProviderTypeChange = onProviderTypeChange,
                        onSimulateDispatch = onSimulateDispatch,
                        onOpenQueue = onOpenQueue,
                    )
                    KpiGrid(Modifier.fillMaxWidth())
                }
            }
        }
        AnalyticsCard(selectedActivity, onActivitySelected)
        BottomOverviewRow()
    }
}

@Composable
private fun SpotlightCard(
    modifier: Modifier,
    isOnDuty: Boolean,
    onDutyChange: (Boolean) -> Unit,
    providerType: ProviderType,
    onProviderTypeChange: (ProviderType) -> Unit,
    onSimulateDispatch: () -> Unit,
    onOpenQueue: () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, AmbulanceColors.RoseBorder),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.background(Brush.verticalGradient(listOf(AmbulanceColors.SpotlightStart, AmbulanceColors.SpotlightEnd)))
                .padding(19.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Provider status", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelMedium)
                    Text(if (isOnDuty) "On Duty" else "Off Duty", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                StatusPill(if (isOnDuty) "AVAILABLE" else "PAUSED", positive = isOnDuty)
            }
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { onDutyChange(!isOnDuty) },
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, AmbulanceColors.RoseBorder),
            ) {
                Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isOnDuty) "Accepting dispatches" else "Not accepting dispatches", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(if (isOnDuty) "ON" else "OFF", color = if (isOnDuty) AmbulanceColors.Emerald else AmbulanceColors.Muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("PROVIDER MODE", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProviderType.entries.forEach { type ->
                        ModeButton(type, selected = type == providerType, modifier = Modifier.weight(1f)) { onProviderTypeChange(type) }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (providerType == ProviderType.INDEPENDENT) "Toyota HiAce · AC + Oxygen" else "Toyota HiAce · ICU Ready",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    if (providerType == ProviderType.INDEPENDENT) "Dhaka Metro-Chha 11-4829 · 2 crew" else "Square Hospital Fleet · Unit H-04 · 2 crew",
                    color = AmbulanceColors.Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                SpotlightStat("Live Alerts", "03", Modifier.weight(1f))
                SpotlightStat("Trips Today", "08", Modifier.weight(1f))
                SpotlightStat("Avg ETA", "12m", Modifier.weight(1f))
            }
            DarkActionButton("Simulate Emergency Dispatch", onSimulateDispatch, Modifier.fillMaxWidth())
            TextButtonLike("View dispatch queue", onOpenQueue)
        }
    }
}

@Composable
private fun ModeButton(type: ProviderType, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) AmbulanceColors.Rose else Color.White.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, if (selected) AmbulanceColors.RoseBorder else AmbulanceColors.Border),
    ) {
        Text(
            if (type == ProviderType.INDEPENDENT) "Independent\nOperator" else "Hospital Fleet\nUnit",
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
            color = if (selected) AmbulanceColors.CrimsonPressed else AmbulanceColors.Muted,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 2,
        )
    }
}

@Composable
private fun SpotlightStat(label: String, value: String, modifier: Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.7f)).padding(8.dp)) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

@Composable
private fun KpiGrid(modifier: Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            MetricCard("Today’s Earnings", "৳ 24,850", "+12.4%", true, Modifier.weight(1f))
            MetricCard("Completed Trips", "08", "+2 trips", true, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            MetricCard("Avg Response Time", "09 min", "−1.2 min", true, Modifier.weight(1f))
            MetricCard("Fleet Readiness", "92%", "1 unit check", false, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, trend: String, positive: Boolean, modifier: Modifier) {
    PortalCard(modifier = modifier) {
        Text(title, color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelMedium)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val valueStyle = if (maxWidth < 165.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium
            Text(
                value,
                style = valueStyle.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        StatusPill(trend, positive = positive)
    }
}

private val chartValues = listOf(22f, 35f, 29f, 52f, 44f, 68f, 55f, 82f)
private val chartLabels = listOf("8 AM", "9 AM", "10 AM", "11 AM", "12 PM", "1 PM", "2 PM", "3 PM")
private val chartTrips = listOf(2, 4, 3, 5, 4, 7, 5, 8)
private val chartAmounts = listOf(4_200, 6_800, 5_100, 8_450, 7_200, 12_600, 9_400, 14_850)

@Composable
private fun AnalyticsCard(selected: Int, onSelected: (Int) -> Unit) {
    PortalCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionHeading("Emergency Dispatch & Response Activity", "Local demo activity · today")
            }
            StatusPill("LIVE DEMO", neutral = true)
        }
        Surface(shape = RoundedCornerShape(10.dp), color = AmbulanceColors.Inner) {
            Text(
                "৳ ${chartAmounts[selected]}  ·  ${chartTrips[selected]} trips  ·  ${chartLabels[selected]}",
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                color = AmbulanceColors.Text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Canvas(
            modifier = Modifier.fillMaxWidth().height(200.dp).pointerInput(Unit) {
                detectTapGestures { point ->
                    val slot = size.width.toFloat() / chartValues.size
                    onSelected((point.x / slot).toInt().coerceIn(chartValues.indices))
                }
            },
        ) {
            val bottom = size.height - 12.dp.toPx()
            val plotHeight = size.height - 28.dp.toPx()
            val slot = size.width / chartValues.size
            val barWidth = slot * 0.42f
            val points = mutableListOf<Offset>()
            chartValues.forEachIndexed { index, value ->
                val centerX = slot * (index + 0.5f)
                val barHeight = plotHeight * value / 100f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(AmbulanceColors.Chart.copy(alpha = 0.45f), AmbulanceColors.Chart.copy(alpha = 0.03f)),
                        startY = bottom - barHeight,
                        endY = bottom,
                    ),
                    topLeft = Offset(centerX - barWidth / 2f, bottom - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                )
                if (index == selected) {
                    drawRoundRect(
                        color = AmbulanceColors.Crimson.copy(alpha = 0.12f),
                        topLeft = Offset(centerX - barWidth / 2f - 3.dp.toPx(), bottom - barHeight - 3.dp.toPx()),
                        size = Size(barWidth + 6.dp.toPx(), barHeight + 3.dp.toPx()),
                        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx()),
                    )
                }
                points.add(Offset(centerX, bottom - plotHeight * value / 100f))
            }
            val curve = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.lastIndex) {
                    val start = points[i]
                    val end = points[i + 1]
                    val control = (end.x - start.x) * 0.42f
                    cubicTo(start.x + control, start.y, end.x - control, end.y, end.x, end.y)
                }
            }
            drawPath(curve, AmbulanceColors.Crimson, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            points.forEachIndexed { index, point ->
                drawCircle(Color.White, 5.dp.toPx(), point)
                drawCircle(AmbulanceColors.Crimson, 3.2.dp.toPx(), point)
                if (index == selected) drawCircle(AmbulanceColors.Crimson.copy(alpha = 0.16f), 9.dp.toPx(), point)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            chartLabels.forEachIndexed { index, label ->
                Text(
                    label,
                    modifier = Modifier.clickable { onSelected(index) },
                    color = if (index == selected) AmbulanceColors.CrimsonPressed else AmbulanceColors.Muted,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                )
            }
        }
        Text("Tap a bar to inspect local demo dispatch totals.", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun BottomOverviewRow() {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 980.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                RecentTripsCard(Modifier.weight(1.15f))
                FulfillmentCard(Modifier.weight(0.85f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                RecentTripsCard(Modifier.fillMaxWidth())
                FulfillmentCard(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun RecentTripsCard(modifier: Modifier) {
    PortalCard(modifier) {
        SectionHeading("Recent Hospital & ER Transfers", "Latest completed demo trips")
        MockAmbulanceRepository.recentTrips().forEachIndexed { index, trip ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("${index + 1}", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelMedium)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(trip.route, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${trip.time} · ${trip.reference}", style = MaterialTheme.typography.labelSmall, color = AmbulanceColors.Muted)
                }
                StatusPill(trip.tier, neutral = true)
                Text("৳ ${trip.payoutBdt}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
            if (index < MockAmbulanceRepository.recentTrips().lastIndex) DividerLine()
        }
    }
}

@Composable
private fun FulfillmentCard(modifier: Modifier) {
    PortalCard(modifier) {
        SectionHeading("Dispatch Fulfillment Funnel", "Today’s local sample conversion")
        FunnelRow("Alerts Received", 24, 30, Color(0xFF64748B))
        FunnelRow("Dispatches Accepted", 19, 30, AmbulanceColors.Amber)
        FunnelRow("Patients Delivered", 16, 30, AmbulanceColors.Emerald)
        Text("Sample metrics are illustrative and not live provider data.", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun FunnelRow(label: String, value: Int, maximum: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
            Text("$value", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
        }
        Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(AmbulanceColors.Subtle)) {
            Box(Modifier.fillMaxWidth(value.toFloat() / maximum).height(9.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.55f), color))))
        }
    }
}

@Composable
private fun DividerLine() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(AmbulanceColors.Border))
}

@Composable
private fun TextButtonLike(text: String, onClick: () -> Unit) {
    Text(
        text,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        color = AmbulanceColors.Text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
private fun DispatchQueueScreen(
    requests: List<EmergencyRequest>,
    selectedRequestId: String?,
    providerType: ProviderType,
    isOnDuty: Boolean,
    onDutyChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    onAccept: (EmergencyRequest) -> Unit,
    onDecline: (EmergencyRequest) -> Unit,
    onShowNotice: (String) -> Unit,
) {
    val selected = requests.firstOrNull { it.id == selectedRequestId } ?: requests.firstOrNull()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Live emergency dispatch", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Requests below are simulated locally. No real dispatch is sent.", color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodyMedium)
            }
            StatusPill(if (isOnDuty) "ON DUTY" else "OFF DUTY", positive = isOnDuty)
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth >= 980.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    QueueList(
                        requests,
                        selected?.id,
                        providerType,
                        isOnDuty,
                        onSelect,
                        onAccept,
                        onDecline,
                        Modifier.weight(0.95f),
                        onShowNotice,
                    )
                    RequestInspector(
                        selected,
                        providerType,
                        isOnDuty,
                        onDutyChange,
                        onAccept,
                        Modifier.weight(1.05f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    QueueList(
                        requests,
                        selected?.id,
                        providerType,
                        isOnDuty,
                        onSelect,
                        onAccept,
                        onDecline,
                        Modifier.fillMaxWidth(),
                        onShowNotice,
                    )
                    RequestInspector(selected, providerType, isOnDuty, onDutyChange, onAccept, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun QueueList(
    requests: List<EmergencyRequest>,
    selectedId: String?,
    providerType: ProviderType,
    isOnDuty: Boolean,
    onSelect: (String) -> Unit,
    onAccept: (EmergencyRequest) -> Unit,
    onDecline: (EmergencyRequest) -> Unit,
    modifier: Modifier,
    onShowNotice: (String) -> Unit,
) {
    PortalCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionHeading("Incoming requests", "${requests.size} local demo alerts")
            Spacer(Modifier.weight(1f))
            StatusPill("30 SEC WINDOW", urgent = true)
        }
        if (requests.isEmpty()) {
            EmptyState(
                title = "Queue is clear",
                description = "No local emergency requests are waiting. Use the overview to simulate a dispatch.",
                action = "Simulation only",
            )
        } else {
            requests.forEachIndexed { index, request ->
                QueueRequestCard(
                    request = request,
                    providerType = providerType,
                    selected = selectedId == request.id,
                    isOnDuty = isOnDuty,
                    onSelect = { onSelect(request.id) },
                    onAccept = { onAccept(request) },
                    onDecline = { onDecline(request) },
                    onExpired = { onShowNotice("Request ${request.id} expired in this local demo.") },
                )
                if (index < requests.lastIndex) DividerLine()
            }
        }
    }
}

@Composable
private fun QueueRequestCard(
    request: EmergencyRequest,
    providerType: ProviderType,
    selected: Boolean,
    isOnDuty: Boolean,
    onSelect: () -> Unit,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onExpired: () -> Unit,
) {
    val isExpired = request.secondsRemaining <= 0
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) AmbulanceColors.Rose.copy(alpha = 0.62f) else Color.Transparent)
            .border(1.dp, if (selected) AmbulanceColors.RoseBorder else Color.Transparent, RoundedCornerShape(11.dp))
            .clickable(onClick = onSelect)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(request.id, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
            StatusPill(providerRequestLabel(request, providerType), neutral = true)
            Spacer(Modifier.weight(1f))
            StatusPill(if (isExpired) "EXPIRED" else "${request.secondsRemaining}s", urgent = !isExpired)
        }
        Text("${request.pickup}  →  ${request.destination}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text("${request.distanceKm} km  ·  ${request.patientLabel}", color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
        EquipmentChips(request.equipment)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(request.tier, color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
                Text("৳ ${request.fareBdt}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onDecline,
                modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmbulanceColors.Subtle, contentColor = AmbulanceColors.Text),
                shape = RoundedCornerShape(9.dp),
            ) {
                Text("Decline")
            }
            Spacer(Modifier.width(7.dp))
            PrimaryActionButton(
                "Accept",
                onClick = onAccept,
                enabled = isOnDuty && !isExpired,
            )
        }
        if (isExpired) {
            Text("Response window elapsed. This request is retained only as a demo sample.", color = AmbulanceColors.Amber, style = MaterialTheme.typography.labelSmall)
            LaunchedEffect(request.id) { onExpired() }
        }
    }
}

private fun providerRequestLabel(request: EmergencyRequest, providerType: ProviderType): String {
    return if (providerType == ProviderType.INDEPENDENT) {
        if (request.distanceKm > 12) "Inter-District" else "General"
    } else {
        if (request.tier.contains("ICU")) "ICU Transfer" else "Hospital ER Admission"
    }
}

@Composable
private fun RequestInspector(
    request: EmergencyRequest?,
    providerType: ProviderType,
    isOnDuty: Boolean,
    onDutyChange: (Boolean) -> Unit,
    onAccept: (EmergencyRequest) -> Unit,
    modifier: Modifier,
) {
    PortalCard(modifier) {
        SectionHeading("Route & patient triage inspector", "Review request details before accepting")
        if (request == null) {
            EmptyState("No request selected", "Simulate a local dispatch to preview a route and triage information.", "Local demo")
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(request.id, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(providerRequestLabel(request, providerType), color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
                }
                StatusPill(request.urgency.uppercase(), urgent = true)
            }
            RoutePreviewCard(request.pickup, request.destination, request.distanceKm)
            SectionHeading("Patient & equipment", request.patientLabel)
            EquipmentChips(request.equipment)
            DataPair("Ambulance tier", request.tier)
            DataPair("Fixed upfront fare", "৳ ${request.fareBdt}")
            DataPair("Dispatch response", if (request.secondsRemaining <= 0) "Expired" else "${request.secondsRemaining} seconds remaining")
            Text(
                "Patient identifiers and route are fictional examples. Accepting changes only this screen’s local demo state.",
                color = AmbulanceColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
            PrimaryActionButton(
                "Accept & open active trip",
                onClick = { onAccept(request) },
                modifier = Modifier.fillMaxWidth(),
                enabled = isOnDuty && request.secondsRemaining > 0,
            )
            if (!isOnDuty) {
                TextButtonLike("Switch On Duty to accept", onClick = { onDutyChange(true) })
            }
        }
    }
}

@Composable
private fun EquipmentChips(items: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { item ->
            Surface(shape = RoundedCornerShape(7.dp), color = AmbulanceColors.Inner, border = BorderStroke(1.dp, AmbulanceColors.Border)) {
                Text(item, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun RoutePreviewCard(pickup: String, destination: String, distanceKm: Double) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(AmbulanceColors.Inner)
            .border(1.dp, AmbulanceColors.Border, RoundedCornerShape(11.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(AmbulanceColors.Text))
            Text(pickup, modifier = Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.padding(start = 4.dp).width(1.dp).height(18.dp).background(AmbulanceColors.Border))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(AmbulanceColors.Emerald))
            Text(destination, modifier = Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
        Text("$distanceKm km · illustrative route", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun DataPair(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ActiveTripScreen(
    trip: AmbulanceTrip?,
    stage: TripStage,
    etaSeconds: Int,
    onAdvance: () -> Unit,
    onReturn: () -> Unit,
    onOpenQueue: () -> Unit,
    onShowNotice: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Active trip execution", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Update progress using the local trip workflow.", color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodyMedium)
        }
        if (trip == null) {
            PortalCard(Modifier.fillMaxWidth()) {
                EmptyState(
                    title = "No active trip",
                    description = "Accept a request from the dispatch queue to open the trip execution workspace.",
                    action = "Go to Dispatch Queue",
                    onAction = onOpenQueue,
                    showAction = true,
                )
            }
        } else {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 980.dp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        TripProgressCard(trip, stage, onAdvance, onReturn, Modifier.weight(0.88f))
                        TripRouteCard(trip, stage, etaSeconds, onShowNotice, Modifier.weight(1.12f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        TripProgressCard(trip, stage, onAdvance, onReturn, Modifier.fillMaxWidth())
                        TripRouteCard(trip, stage, etaSeconds, onShowNotice, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun TripProgressCard(
    trip: AmbulanceTrip,
    stage: TripStage,
    onAdvance: () -> Unit,
    onReturn: () -> Unit,
    modifier: Modifier,
) {
    PortalCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionHeading("Trip progress", "Dispatch ${trip.id}")
            }
            StatusPill(if (stage == TripStage.COMPLETED) "COMPLETED" else stage.label.uppercase(), positive = stage == TripStage.COMPLETED)
        }
        TripStage.entries.forEachIndexed { index, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(
                            when {
                                index < stage.ordinal -> AmbulanceColors.Emerald
                                index == stage.ordinal -> AmbulanceColors.Text
                                else -> AmbulanceColors.Subtle
                            },
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (index < stage.ordinal) "✓" else "${index + 1}", color = if (index <= stage.ordinal) Color.White else AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    if (index < TripStage.entries.lastIndex) {
                        Box(Modifier.width(2.dp).height(26.dp).background(if (index < stage.ordinal) AmbulanceColors.Emerald else AmbulanceColors.Border))
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (index == stage.ordinal) FontWeight.Bold else FontWeight.Medium)
                    val stageDescription = when {
                        index < stage.ordinal -> "Recorded in local demo"
                        index == stage.ordinal && stage == TripStage.COMPLETED -> "Trip complete"
                        index == stage.ordinal -> "Current trip status"
                        else -> "Waiting for previous step"
                    }
                    Text(
                        stageDescription,
                        color = AmbulanceColors.Muted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
        DividerLine()
        DataPair("Patient", trip.patientLabel)
        DataPair("Ambulance tier", trip.tier)
        DataPair("Agreed fare", "৳ ${trip.fareBdt}")
        if (stage == TripStage.COMPLETED) {
            PrimaryActionButton("Return to Overview", onReturn, Modifier.fillMaxWidth())
        } else {
            PrimaryActionButton(
                when (stage) {
                    TripStage.ACCEPTED -> "Mark Arrived at Pickup"
                    TripStage.ARRIVED -> "Confirm Patient Onboard"
                    TripStage.ONBOARD -> "Complete Trip"
                    TripStage.COMPLETED -> "Completed"
                },
                onAdvance,
                Modifier.fillMaxWidth(),
            )
            Text("One tap records the next demo milestone. No external status is updated.", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun TripRouteCard(
    trip: AmbulanceTrip,
    stage: TripStage,
    etaSeconds: Int,
    onShowNotice: (String) -> Unit,
    modifier: Modifier,
) {
    PortalCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                SectionHeading("Simulated live route", "Illustrative GPS route · not connected to a device")
            }
            StatusPill("DEMO GPS", neutral = true)
        }
        RouteProgressCanvas(progress = tripRouteProgress(stage), modifier = Modifier.fillMaxWidth().height(238.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Estimated arrival", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelMedium)
                Text(if (stage == TripStage.COMPLETED) "Arrived" else "${etaSeconds / 60} min ${etaSeconds % 60}s", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            StatusPill(if (stage == TripStage.COMPLETED) "DELIVERED" else "EN ROUTE")
        }
        Surface(shape = RoundedCornerShape(10.dp), color = AmbulanceColors.Inner, border = BorderStroke(1.dp, AmbulanceColors.Border)) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Emergency contact", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text(trip.contact, color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = { onShowNotice("Demo only — no phone call was placed.") },
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmbulanceColors.Text, contentColor = Color.White),
                ) {
                    Text("Quick call")
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("Hospital ER drop-off", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            RoutePreviewCard(trip.pickup, trip.destination, trip.distanceKm)
        }
    }
}

private fun tripRouteProgress(stage: TripStage): Float = when (stage) {
    TripStage.ACCEPTED -> 0.16f
    TripStage.ARRIVED -> 0.42f
    TripStage.ONBOARD -> 0.72f
    TripStage.COMPLETED -> 1f
}

@Composable
private fun RouteProgressCanvas(progress: Float, modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(12.dp)).background(AmbulanceColors.Inner)) {
        Canvas(Modifier.fillMaxSize()) {
        val roadColor = Color(0xFFCBD5E1)
        val roads = listOf(
            listOf(Offset(0.06f, 0.25f), Offset(0.35f, 0.32f), Offset(0.62f, 0.2f), Offset(0.95f, 0.28f)),
            listOf(Offset(0.08f, 0.72f), Offset(0.38f, 0.65f), Offset(0.65f, 0.78f), Offset(0.93f, 0.68f)),
            listOf(Offset(0.27f, 0.08f), Offset(0.34f, 0.39f), Offset(0.29f, 0.65f), Offset(0.37f, 0.94f)),
            listOf(Offset(0.74f, 0.05f), Offset(0.66f, 0.36f), Offset(0.77f, 0.6f), Offset(0.68f, 0.95f)),
        )
        roads.forEach { road ->
            drawLine(roadColor.copy(alpha = 0.6f), Offset(road[0].x * size.width, road[0].y * size.height), Offset(road[3].x * size.width, road[3].y * size.height), 8.dp.toPx(), cap = StrokeCap.Round)
        }
        val route = Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.78f)
            cubicTo(size.width * 0.32f, size.height * 0.55f, size.width * 0.4f, size.height * 0.86f, size.width * 0.55f, size.height * 0.56f)
            cubicTo(size.width * 0.68f, size.height * 0.3f, size.width * 0.82f, size.height * 0.48f, size.width * 0.88f, size.height * 0.2f)
        }
        drawPath(route, Color.White, style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round))
        drawPath(
            route,
            Brush.horizontalGradient(listOf(AmbulanceColors.Text, Color(0xFF475569))),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 7.dp.toPx()))),
        )
        val start = Offset(size.width * 0.12f, size.height * 0.78f)
        val end = Offset(size.width * 0.88f, size.height * 0.2f)
        drawCircle(AmbulanceColors.Text, 7.dp.toPx(), start)
        drawCircle(AmbulanceColors.Emerald, 8.dp.toPx(), end)
        val vehiclePoint = Offset(
            start.x + (end.x - start.x) * progress,
            start.y + (end.y - start.y) * progress,
        )
        drawCircle(Color.White, 12.dp.toPx(), vehiclePoint)
        drawCircle(AmbulanceColors.Text, 8.dp.toPx(), vehiclePoint)
        drawCircle(Color.White, 2.dp.toPx(), vehiclePoint)
        drawRoundRect(AmbulanceColors.Card.copy(alpha = 0.9f), Offset(14.dp.toPx(), 14.dp.toPx()), Size(88.dp.toPx(), 28.dp.toPx()), CornerRadius(8.dp.toPx()))
        }
        Text(
            "LIVE DEMO ROUTE",
            modifier = Modifier.padding(start = 24.dp, top = 20.dp),
            color = AmbulanceColors.Muted,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "GPS sample",
            modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
            color = AmbulanceColors.Muted,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun FleetVerificationScreen(
    providerType: ProviderType,
    onProviderTypeChange: (ProviderType) -> Unit,
    verified: Boolean,
    onVerificationChange: (Boolean) -> Unit,
) {
    val independentItems = listOf(
        "Driver NID" to "DEMO •••• 2841",
        "Commercial driving license" to "DHK-C-209184 · sample",
        "Vehicle fitness / registration" to "Fitness valid · 2027 sample",
        "Equipment checklist" to "Oxygen · stretcher · first aid",
        "bKash / bank payout" to "01••• 5932 · demo payout profile",
    )
    val hospitalItems = listOf(
        "Affiliated hospital" to "Square Hospital Emergency Fleet",
        "Dispatch desk ID" to "SQ-ER-DESK-04 · sample",
        "ER paramedic / nurse license" to "BNMC-DM-4802 · sample",
        "ICU equipment audit" to "Ventilator · monitor · oxygen",
        "Settlement profile" to "Hospital dispatch settlement · demo",
    )
    val items = if (providerType == ProviderType.INDEPENDENT) independentItems else hospitalItems
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Fleet & provider verification", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Provider-specific credentials and equipment readiness. All values are fictional demo samples.", color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodyMedium)
        }
        PortalCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionHeading("Provider type", "The checklist changes with the selected provider model.")
                }
                StatusPill(if (verified) "VERIFIED ACTIVE" else "PENDING ADMIN APPROVAL", positive = verified)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                ProviderType.entries.forEach { type ->
                    ModeButton(type, type == providerType, Modifier.weight(1f)) { onProviderTypeChange(type) }
                }
            }
            DividerLine()
            Text(if (providerType == ProviderType.INDEPENDENT) "Independent operator documents" else "Hospital fleet documents", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            items.forEachIndexed { index, (label, value) ->
                CredentialRow(label, value, verified = verified, showDivider = index < items.lastIndex)
            }
        }
        PortalCard(Modifier.fillMaxWidth()) {
            SectionHeading("Demo verification control", "This changes the visible sample state only; no administrator is contacted.")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(if (verified) "Verified Active" else "Pending Admin Approval", fontWeight = FontWeight.SemiBold)
                    Text(
                        if (verified) "Demo credentials are displayed as approved." else "Provider documents have not been reviewed.",
                        color = AmbulanceColors.Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                PrimaryActionButton(
                    if (verified) "Set Pending" else "Mark Verified Active",
                    onClick = { onVerificationChange(!verified) },
                )
            }
            if (!verified) {
                Surface(shape = RoundedCornerShape(9.dp), color = AmbulanceColors.AmberBg) {
                    Text(
                        "Provider availability and credentials are not verified for real-world dispatch.",
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        color = AmbulanceColors.Amber,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun CredentialRow(label: String, value: String, verified: Boolean, showDivider: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Text(value, color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
            }
            StatusPill(if (verified) "Verified" else "Pending", positive = verified)
        }
        if (showDivider) DividerLine()
    }
}

@Composable
private fun EarningsScreen(providerType: ProviderType) {
    val ledger = MockAmbulanceRepository.payoutLedger()
    val rates = listOf(
        RateRow("Non-AC Basic", "৳ 900", "৳ 55 / km", "Local patient transport"),
        RateRow("AC Life Support", "৳ 1,500", "৳ 85 / km", "Oxygen & basic monitoring"),
        RateRow("ICU / Ventilator", "৳ 2,500", "৳ 120 / km", "Critical-care equipment"),
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Earnings & fixed rates", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Transparent local sample payouts in Bangladeshi Taka.", color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusPill(if (providerType == ProviderType.INDEPENDENT) "INDEPENDENT PAYOUTS" else "HOSPITAL SETTLEMENT", neutral = true)
            Text("Values are demonstration data only.", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
        }
        PortalCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionHeading(
                        if (providerType == ProviderType.INDEPENDENT) "Daily trip payout ledger" else "Hospital dispatch settlement log",
                        if (providerType == ProviderType.INDEPENDENT) "Direct per-trip operator payouts" else "Reconciled hospital fleet sample settlements",
                    )
                }
                Text("Today · 05 trips", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelMedium)
            }
            LedgerHeader()
            ledger.forEachIndexed { index, item ->
                LedgerEntryRow(item, providerType, showDivider = index < ledger.lastIndex)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Today's gross payout", modifier = Modifier.weight(1f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
                Text("৳ 13,350", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        PortalCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionHeading("Fixed rate card", "Published demo rates by ambulance tier")
                }
                StatusPill("BDT · ৳", neutral = true)
            }
            RateHeader()
            rates.forEachIndexed { index, rate ->
                RateTableRow(rate, index < rates.lastIndex)
            }
            Text(
                "Sample rates are illustrative; real provider tariffs, waiting charges and inter-district pricing are not connected.",
                color = AmbulanceColors.Muted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

private data class RateRow(val tier: String, val baseFare: String, val perKm: String, val includes: String)

@Composable
private fun LedgerHeader() {
    Surface(shape = RoundedCornerShape(8.dp), color = AmbulanceColors.Inner) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("TRIP / ROUTE", modifier = Modifier.weight(1.7f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            Text("TIER", modifier = Modifier.weight(0.9f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            Text("PAYOUT", modifier = Modifier.weight(0.75f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun LedgerEntryRow(entry: TripLedgerEntry, providerType: ProviderType, showDivider: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1.7f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(entry.route, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${entry.time} · ${entry.reference}", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
            }
            Column(Modifier.weight(0.9f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(entry.tier, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(if (providerType == ProviderType.INDEPENDENT) "Direct payout" else "Fleet settlement", color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            Column(Modifier.weight(0.75f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("৳ ${entry.payoutBdt}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1)
                StatusPill(entry.settlement, positive = true)
            }
        }
        if (showDivider) DividerLine()
    }
}

@Composable
private fun RateHeader() {
    Surface(shape = RoundedCornerShape(8.dp), color = AmbulanceColors.Inner) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text("AMBULANCE TIER", modifier = Modifier.weight(1.2f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            Text("BASE FARE", modifier = Modifier.weight(0.65f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            Text("PER KM", modifier = Modifier.weight(0.55f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RateTableRow(rate: RateRow, showDivider: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(rate.tier, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Text(rate.includes, color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(rate.baseFare, modifier = Modifier.weight(0.65f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text(rate.perKm, modifier = Modifier.weight(0.55f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
        if (showDivider) DividerLine()
    }
}

@Composable
private fun EmptyState(
    title: String,
    description: String,
    action: String,
    onAction: () -> Unit = {},
    showAction: Boolean = false,
) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(AmbulanceColors.Inner)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(description, color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
        if (showAction) {
            PrimaryActionButton(action, onAction)
        } else if (action.isNotEmpty()) {
            Text(action, color = AmbulanceColors.Text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
