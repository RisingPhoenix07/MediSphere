package com.medisphere.pharmacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medisphere.pharmacy.data.InventoryMedicine
import com.medisphere.pharmacy.data.InventoryMedicineDraft
import com.medisphere.pharmacy.data.FulfillmentMode
import com.medisphere.pharmacy.ui.components.MediSphereLogo
import com.medisphere.pharmacy.ui.components.PortalCard
import com.medisphere.pharmacy.ui.components.PharmacyTextField
import com.medisphere.pharmacy.ui.components.PrimaryActionButton
import com.medisphere.pharmacy.ui.components.StatusPill
import com.medisphere.pharmacy.ui.theme.PharmacyColors
import com.medisphere.pharmacy.ui.theme.PharmacyTheme

@Composable
fun PharmacyApp() {
    val pharmacyViewModel: PharmacyViewModel = viewModel { PharmacyViewModel() }
    val state by pharmacyViewModel.uiState.collectAsState()
    val inventory by pharmacyViewModel.inventory.collectAsState()

    PharmacyTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PharmacyColors.Canvas,
        ) {
            if (state.demoSessionActive) {
                PharmacyPortalScaffold(
                    section = state.activeSection,
                    onSectionSelected = pharmacyViewModel::selectSection,
                    isOnline = state.isOnline,
                    fulfillmentMode = state.fulfillmentMode,
                    onOnlineChange = pharmacyViewModel::setOnline,
                    onFulfillmentModeChange = pharmacyViewModel::setFulfillmentMode,
                ) {
                    when (state.activeSection) {
                        PharmacySection.DASHBOARD -> DashboardScreen(
                            inventory = inventory,
                            isOnline = state.isOnline,
                            fulfillmentMode = state.fulfillmentMode,
                            onOnlineChange = pharmacyViewModel::setOnline,
                            onFulfillmentModeChange = pharmacyViewModel::setFulfillmentMode,
                            onOpenQueue = {
                                pharmacyViewModel.selectSection(PharmacySection.PRESCRIPTION_QUEUE)
                            },
                        )
                        PharmacySection.PRESCRIPTION_QUEUE -> PrescriptionQueueScreen(
                            inventory = inventory,
                            onPrepareQuote = { medicineName ->
                                pharmacyViewModel.prepareQuoteFor(medicineName)
                            },
                        )
                        PharmacySection.QUOTE_CALCULATOR -> QuoteCalculatorScreen(
                            state = state,
                            inventory = inventory,
                            onUnitPriceChange = pharmacyViewModel::updateUnitPrice,
                            onQuantityChange = pharmacyViewModel::updateQuantity,
                            onSelectMedicine = pharmacyViewModel::selectInventoryMedicine,
                        )
                        PharmacySection.INVENTORY -> InventoryScreen(
                            inventory = inventory,
                            manufacturerCatalog = pharmacyViewModel.manufacturerCatalog,
                            onAddMedicine = pharmacyViewModel::addInventoryMedicine,
                            onUpdateMedicine = pharmacyViewModel::updateInventoryMedicine,
                            onScannedInventoryUnit = pharmacyViewModel::addScannedInventoryUnit,
                            onAdjustStock = pharmacyViewModel::adjustInventoryStock,
                            onUpdatePrice = pharmacyViewModel::updateInventoryPrice,
                            onCycleStatus = pharmacyViewModel::cycleInventoryStatus,
                            onDeleteMedicine = pharmacyViewModel::deleteInventoryMedicine,
                            onSubmitBrandOrder = pharmacyViewModel::submitDemoBrandOrder,
                        )
                        PharmacySection.EARNINGS -> EarningsScreen()
                    }
                }
            } else {
                PartnerAccessScreen(
                    state = state,
                    onEmailChange = pharmacyViewModel::updateEmail,
                    onLicenseChange = pharmacyViewModel::updateDrugLicenseNumber,
                    onContinue = pharmacyViewModel::enterDemoWorkspace,
                )
            }
        }
    }
}

@Composable
fun PharmacyPortalScaffold(
    section: PharmacySection,
    onSectionSelected: (PharmacySection) -> Unit,
    isOnline: Boolean,
    fulfillmentMode: FulfillmentMode,
    onOnlineChange: (Boolean) -> Unit,
    onFulfillmentModeChange: (FulfillmentMode) -> Unit,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth >= 840.dp) {
            Row(Modifier.fillMaxSize()) {
                PortalSidebar(
                    section = section,
                    onSectionSelected = onSectionSelected,
                )
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    DesktopPortalHeader(
                        section = section,
                        isOnline = isOnline,
                        fulfillmentMode = fulfillmentMode,
                        onOnlineChange = onOnlineChange,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 28.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        content()
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                MobilePortalHeader(
                    section = section,
                    isOnline = isOnline,
                    fulfillmentMode = fulfillmentMode,
                    onOnlineChange = onOnlineChange,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    content()
                }
                NavigationBar(
                    containerColor = PharmacyColors.Card,
                    tonalElevation = 0.dp,
                ) {
                    PharmacySection.entries.forEach { item ->
                        NavigationBarItem(
                            selected = item == section,
                            onClick = { onSectionSelected(item) },
                            icon = {
                                NavGlyph(
                                    section = item,
                                    selected = item == section,
                                )
                            },
                            label = {
                                Text(
                                    item.shortLabel,
                                    maxLines = 1,
                                    fontSize = 10.sp,
                                )
                            },
                            alwaysShowLabel = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortalSidebar(
    section: PharmacySection,
    onSectionSelected: (PharmacySection) -> Unit,
) {
    Column(
        modifier = Modifier
            .width(230.dp)
            .fillMaxHeight()
            .background(PharmacyColors.Card)
            .border(width = 1.dp, color = PharmacyColors.Border),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MediSphereLogo(Modifier.size(66.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("MediSphere", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("Pharmacy · Partner Portal", color = PharmacyColors.MutedText, style = MaterialTheme.typography.bodySmall)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = PharmacyColors.Subtle,
            ) {
                Text(
                    "WORKSPACE  /  DEMO",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    color = PharmacyColors.MutedText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "WORKSPACE",
                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 5.dp),
                color = PharmacyColors.MutedText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
            )
            PharmacySection.entries.forEach { item ->
                SidebarNavigationItem(
                    section = item,
                    selected = item == section,
                    onClick = { onSectionSelected(item) },
                )
            }
        }
        PortalCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            Text("Partner verification", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            StatusPill("Demo · not verified")
            Text(
                "License verification is not connected.",
                color = PharmacyColors.MutedText,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun SidebarNavigationItem(
    section: PharmacySection,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (selected) PharmacyColors.Primary else PharmacyColors.MutedText
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) PharmacyColors.SpotlightStart else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        NavGlyph(section, selected)
        Text(
            section.label,
            modifier = Modifier.weight(1f),
            color = tint,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun DesktopPortalHeader(
    section: PharmacySection,
    isOnline: Boolean,
    fulfillmentMode: FulfillmentMode,
    onOnlineChange: (Boolean) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 1_040.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .background(PharmacyColors.Card)
                    .border(width = 1.dp, color = PharmacyColors.Border)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WorkspaceBreadcrumb(section, Modifier.weight(1f))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.width(210.dp).height(50.dp),
                    placeholder = { Text("Search workspace", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = RoundedCornerShape(9.dp),
                )
                OnlineStatusPill(isOnline, { onOnlineChange(!isOnline) }, Modifier.width(168.dp))
                FulfillmentStatusPill(fulfillmentMode, Modifier.width(176.dp))
                StoreAvatar()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PharmacyColors.Card)
                    .border(width = 1.dp, color = PharmacyColors.Border)
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WorkspaceBreadcrumb(section, Modifier.widthIn(max = 155.dp))
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.weight(1f).height(50.dp),
                        placeholder = { Text("Search", style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(9.dp),
                    )
                    StoreAvatar()
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OnlineStatusPill(isOnline, { onOnlineChange(!isOnline) }, Modifier.weight(1f))
                    FulfillmentStatusPill(fulfillmentMode, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MobilePortalHeader(
    section: PharmacySection,
    isOnline: Boolean,
    fulfillmentMode: FulfillmentMode,
    onOnlineChange: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PharmacyColors.Card)
            .border(width = 1.dp, color = PharmacyColors.Border)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MediSphereLogo(Modifier.size(38.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("MediSphere Pharmacy", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                Text(section.label, color = PharmacyColors.MutedText, style = MaterialTheme.typography.labelSmall)
            }
            StoreAvatar()
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OnlineStatusPill(isOnline, { onOnlineChange(!isOnline) }, Modifier.weight(1f))
            FulfillmentStatusPill(fulfillmentMode, Modifier.weight(1f))
        }
    }
}

@Composable
private fun WorkspaceBreadcrumb(section: PharmacySection, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text("Workspace", color = PharmacyColors.MutedText, style = MaterialTheme.typography.bodySmall)
        Text("/", color = PharmacyColors.Border)
        Text(
            section.label,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun OnlineStatusPill(
    isOnline: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (isOnline) PharmacyColors.EmeraldBackground else PharmacyColors.CrimsonBackground
    val foregroundColor = if (isOnline) PharmacyColors.Emerald else PharmacyColors.Crimson
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Switch, onClick = onToggle),
        shape = RoundedCornerShape(10.dp),
        color = backgroundColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(if (isOnline) "●" else "○", color = foregroundColor, style = MaterialTheme.typography.labelMedium)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    if (isOnline) "Online" else "Offline",
                    color = foregroundColor,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    if (isOnline) "Accepting Rx" else "Paused",
                    color = foregroundColor,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FulfillmentStatusPill(
    mode: FulfillmentMode,
    modifier: Modifier = Modifier,
) {
    val isDeliveryEnabled = mode == FulfillmentMode.DELIVERY_AND_PICKUP
    val backgroundColor = if (isDeliveryEnabled) PharmacyColors.SpotlightStart else PharmacyColors.AmberBackground
    val foregroundColor = if (isDeliveryEnabled) PharmacyColors.Primary else PharmacyColors.Amber
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = backgroundColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(if (isDeliveryEnabled) "🚚" else "🏪", style = MaterialTheme.typography.labelMedium)
            Text(
                if (isDeliveryEnabled) "Delivery & Pickup" else "Pickup Only",
                modifier = Modifier.weight(1f),
                color = foregroundColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StoreAvatar() {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(PharmacyColors.SpotlightStart),
        contentAlignment = Alignment.Center,
    ) {
        Text("MP", color = PharmacyColors.Primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun NavGlyph(section: PharmacySection, selected: Boolean) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) PharmacyColors.Primary else PharmacyColors.Subtle),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            section.initial,
            color = if (selected) Color.White else PharmacyColors.MutedText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun PartnerAccessScreen(
    state: PharmacyUiState,
    onEmailChange: (String) -> Unit,
    onLicenseChange: (String) -> Unit,
    onContinue: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PharmacyColors.Canvas)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        PortalCard(Modifier.width(520.dp).widthIn(max = maxWidth)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                MediSphereLogo(Modifier.size(64.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text("MediSphere Pharmacy", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Partner Portal", color = PharmacyColors.MutedText)
                }
            }
            Text("Partner sign in", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Enter your pharmacy details to preview the local workspace.",
                color = PharmacyColors.MutedText,
            )
            PharmacyTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Work email",
                placeholder = "name@pharmacy.com",
            )
            PharmacyTextField(
                value = state.drugLicenseNumber,
                onValueChange = onLicenseChange,
                label = "Drug license number",
                placeholder = "Enter license number",
            )
            StatusPill("Demo · verification unavailable")
            Text(
                "This demo does not authenticate or verify licenses. No details are sent or stored.",
                color = PharmacyColors.MutedText,
                style = MaterialTheme.typography.bodySmall,
            )
            PrimaryActionButton(
                text = "Continue to demo workspace",
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private val PharmacySection.label: String
    get() = when (this) {
        PharmacySection.DASHBOARD -> "Overview"
        PharmacySection.PRESCRIPTION_QUEUE -> "Rx Queue"
        PharmacySection.QUOTE_CALCULATOR -> "Quote Calculator"
        PharmacySection.INVENTORY -> "Inventory"
        PharmacySection.EARNINGS -> "Earnings"
    }

private val PharmacySection.shortLabel: String
    get() = when (this) {
        PharmacySection.DASHBOARD -> "Overview"
        PharmacySection.PRESCRIPTION_QUEUE -> "Rx Queue"
        PharmacySection.QUOTE_CALCULATOR -> "Quote"
        PharmacySection.INVENTORY -> "Stock"
        PharmacySection.EARNINGS -> "Earnings"
    }

private val PharmacySection.initial: String
    get() = when (this) {
        PharmacySection.DASHBOARD -> "O"
        PharmacySection.PRESCRIPTION_QUEUE -> "R"
        PharmacySection.QUOTE_CALCULATOR -> "Q"
        PharmacySection.INVENTORY -> "I"
        PharmacySection.EARNINGS -> "E"
    }
