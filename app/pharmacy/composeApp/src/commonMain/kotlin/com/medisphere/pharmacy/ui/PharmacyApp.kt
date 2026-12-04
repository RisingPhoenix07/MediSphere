package com.medisphere.pharmacy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PharmacyApp() {
    val pharmacyViewModel: PharmacyViewModel = viewModel { PharmacyViewModel() }
    val state by pharmacyViewModel.uiState.collectAsState()

    PharmacyTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            if (state.demoSessionActive) {
                PharmacyWorkspace(
                    state = state,
                    onSelectSection = pharmacyViewModel::selectSection,
                    onUpdateMedicineName = pharmacyViewModel::updateMedicineName,
                    onUpdateUnitPrice = pharmacyViewModel::updateUnitPrice,
                    onUpdateQuantity = pharmacyViewModel::updateQuantity,
                    quote = pharmacyViewModel.quote(),
                )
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
private fun PartnerAccessScreen(
    state: PharmacyUiState,
    onEmailChange: (String) -> Unit,
    onLicenseChange: (String) -> Unit,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(max = 520.dp),
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BrandHeader()
                Text(
                    text = "Partner sign in",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Enter your pharmacy details to preview the partner workspace.",
                    color = MaterialTheme.colorScheme.secondary,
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
                InfoBanner(
                    title = "Verification is not connected",
                    text = "This demo does not authenticate accounts or verify drug licenses. No details are sent or stored.",
                )
                PrimaryButton(
                    text = "Continue to demo workspace",
                    onClick = onContinue,
                )
                Text(
                    text = "Demo only • Not a license verification or account sign-in service",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
private fun PharmacyWorkspace(
    state: PharmacyUiState,
    onSelectSection: (PharmacySection) -> Unit,
    onUpdateMedicineName: (String) -> Unit,
    onUpdateUnitPrice: (String) -> Unit,
    onUpdateQuantity: (String) -> Unit,
    quote: com.medisphere.pharmacy.data.MedicineQuote?,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandHeader()
            Spacer(Modifier.weight(1f))
            DemoBadge()
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Good day, pharmacy partner",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Manage incoming prescription requests and prepare medicine quotes.",
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = 4.dp),
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionButton(
                text = "Live prescription queue",
                selected = state.activeSection == PharmacySection.PRESCRIPTION_QUEUE,
                onClick = { onSelectSection(PharmacySection.PRESCRIPTION_QUEUE) },
                modifier = Modifier.weight(1f),
            )
            SectionButton(
                text = "Quote calculator",
                selected = state.activeSection == PharmacySection.QUOTE_CALCULATOR,
                onClick = { onSelectSection(PharmacySection.QUOTE_CALCULATOR) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(20.dp))
        when (state.activeSection) {
            PharmacySection.PRESCRIPTION_QUEUE -> PrescriptionQueueScreen()
            PharmacySection.QUOTE_CALCULATOR -> QuoteCalculatorScreen(
                state = state,
                onMedicineNameChange = onUpdateMedicineName,
                onUnitPriceChange = onUpdateUnitPrice,
                onQuantityChange = onUpdateQuantity,
                quote = quote,
            )
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary, CircleShape)
                .padding(horizontal = 11.dp, vertical = 7.dp),
        ) {
            Text("M", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                "MediSphere",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text("PHARMACY PARTNER", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun DemoBadge() {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Text(
            text = "DEMO DATA",
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
    }
}
