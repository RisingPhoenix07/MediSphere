package com.medisphere.ambulance.data

enum class ProviderType(val label: String) {
    INDEPENDENT("Independent Operator"),
    HOSPITAL("Hospital Fleet Unit"),
}

enum class PortalSection(val label: String, val compactLabel: String, val glyph: String) {
    OVERVIEW("Overview", "Home", "O"),
    DISPATCH("Dispatch Queue", "Queue", "D"),
    TRIP("Active Trip", "Trip", "T"),
    FLEET("Fleet & Verification", "Fleet", "F"),
    EARNINGS("Earnings & Rates", "Earnings", "E"),
}

enum class TripStage(val label: String) {
    ACCEPTED("Accepted"),
    ARRIVED("Arrived at Pickup"),
    ONBOARD("Patient Onboard"),
    COMPLETED("Completed"),
}

data class EmergencyRequest(
    val id: String,
    val patientLabel: String,
    val pickup: String,
    val destination: String,
    val distanceKm: Double,
    val equipment: List<String>,
    val tier: String,
    val fareBdt: Int,
    val secondsRemaining: Int,
    val urgency: String,
)

data class AmbulanceTrip(
    val id: String,
    val pickup: String,
    val destination: String,
    val distanceKm: Double,
    val tier: String,
    val fareBdt: Int,
    val patientLabel: String,
    val contact: String,
)

data class TripLedgerEntry(
    val time: String,
    val route: String,
    val tier: String,
    val reference: String,
    val payoutBdt: Int,
    val settlement: String,
)

object MockAmbulanceRepository {
    fun emergencyRequests(): List<EmergencyRequest> = listOf(
        EmergencyRequest(
            id = "MS-ER-2408",
            patientLabel = "Adult patient · breathing difficulty",
            pickup = "Uttara Sector 7",
            destination = "Evercare Hospital, Bashundhara",
            distanceKm = 16.8,
            equipment = listOf("Oxygen", "Stretcher"),
            tier = "AC Life Support",
            fareBdt = 3_200,
            secondsRemaining = 30,
            urgency = "Urgent",
        ),
        EmergencyRequest(
            id = "MS-ER-2407",
            patientLabel = "Senior patient · cardiac evaluation",
            pickup = "Dhanmondi 27",
            destination = "Square Hospital ER, Panthapath",
            distanceKm = 6.4,
            equipment = listOf("Oxygen", "Stretcher", "Monitor"),
            tier = "ICU / Ventilator",
            fareBdt = 2_800,
            secondsRemaining = 30,
            urgency = "Priority",
        ),
        EmergencyRequest(
            id = "MS-ER-2406",
            patientLabel = "Child patient · fever assessment",
            pickup = "Chashara, Narayanganj",
            destination = "Narayanganj 300 Bed Hospital",
            distanceKm = 4.9,
            equipment = listOf("Oxygen", "Stretcher"),
            tier = "Non-AC Basic",
            fareBdt = 1_100,
            secondsRemaining = 30,
            urgency = "Urgent",
        ),
    )

    fun recentTrips(): List<TripLedgerEntry> = listOf(
        TripLedgerEntry("10:42 AM", "Gulshan 2 → United Hospital", "AC + O₂", "TR-1042", 2_450, "Paid"),
        TripLedgerEntry("09:18 AM", "Narayanganj → Dhaka Medical", "ICU", "TR-1038", 5_800, "Settled"),
        TripLedgerEntry("08:05 AM", "Banani → Square Hospital ER", "AC + O₂", "TR-1031", 1_850, "Paid"),
        TripLedgerEntry("Yesterday", "Uttara → Kurmitola General", "Non-AC", "TR-1019", 1_300, "Settled"),
    )

    fun payoutLedger(): List<TripLedgerEntry> = listOf(
        TripLedgerEntry("11:24 AM", "Gulshan 2 → United Hospital", "AC Life Support", "AMB-2842", 2_450, "Paid"),
        TripLedgerEntry("10:16 AM", "Narayanganj → Dhaka Medical", "ICU / Ventilator", "AMB-2839", 5_800, "Settled"),
        TripLedgerEntry("09:32 AM", "Banani → Square Hospital ER", "AC Life Support", "AMB-2835", 1_850, "Paid"),
        TripLedgerEntry("08:10 AM", "Uttara → Kurmitola General", "Non-AC Basic", "AMB-2828", 1_300, "Paid"),
        TripLedgerEntry("Yesterday", "Dhanmondi → Labaid Specialized", "AC Life Support", "AMB-2817", 1_950, "Settled"),
    )
}
