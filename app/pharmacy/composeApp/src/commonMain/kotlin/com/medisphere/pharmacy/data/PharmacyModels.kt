package com.medisphere.pharmacy.data

import kotlinx.serialization.Serializable

@Serializable
data class PharmacyPartner(
    val pharmacyName: String,
    val contactEmail: String,
    val drugLicenseNumber: String,
    val licenseVerified: Boolean = false,
)

@Serializable
data class PrescriptionRequest(
    val id: String,
    val medicineSummary: String,
    val quantitySummary: String,
    val area: String,
    val receivedAt: String,
    val status: String = "Open",
)

@Serializable
data class MedicineQuote(
    val medicineName: String,
    val unitPrice: Double,
    val quantity: Int,
) {
    val total: Double
        get() = unitPrice * quantity
}

val samplePrescriptionRequests = listOf(
    PrescriptionRequest(
        id = "RX-2048",
        medicineSummary = "Amoxicillin 500 mg",
        quantitySummary = "20 capsules",
        area = "Central district",
        receivedAt = "Just now",
    ),
    PrescriptionRequest(
        id = "RX-2047",
        medicineSummary = "Metformin 500 mg",
        quantitySummary = "60 tablets",
        area = "North district",
        receivedAt = "3 min ago",
    ),
    PrescriptionRequest(
        id = "RX-2046",
        medicineSummary = "Salbutamol inhaler",
        quantitySummary = "1 inhaler",
        area = "West district",
        receivedAt = "8 min ago",
    ),
)
