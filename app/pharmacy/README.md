# MediSphere Pharmacy Partner

Kotlin Multiplatform + Compose Multiplatform starter for Android, Desktop (JVM), and Web (wasmJs). The package namespace is `com.medisphere.pharmacy`.

## Build and run

Run Gradle from this directory:

- `gradle :composeApp:assembleDebug` builds the Android debug app.
- `gradle :composeApp:run` runs the Desktop app.
- `gradle :composeApp:wasmJsBrowserDevelopmentRun` runs the Web app.

The project expects a locally installed Gradle version compatible with Android Gradle Plugin 8.7.3, or a Gradle wrapper generated for the repository.

## Structure

- `composeApp/src/commonMain/.../data/PharmacyModels.kt` contains serializable partner, prescription, and quote models plus clearly labeled illustrative queue examples.
- `composeApp/src/commonMain/.../data/InventoryMedicine.kt` and `MockPharmacyRepository.kt` define the local inventory model and in-memory demo repository.
- `composeApp/src/commonMain/.../ui/PharmacyViewModel.kt` owns shared screen state using ViewModel and StateFlow.
- `composeApp/src/commonMain/.../ui/PharmacyApp.kt` provides the partner access form and responsive clinical workspace shell, with desktop navigation rail and mobile bottom navigation.
- `composeApp/src/commonMain/.../ui/DashboardScreen.kt`, `PrescriptionQueueScreen.kt`, `QuoteCalculatorScreen.kt`, `InventoryScreen.kt`, and `EarningsScreen.kt` implement the shared portal screens.
- `composeApp/src/commonMain/.../ui/theme/PharmacyTheme.kt` defines the light slate, white-card, royal-blue palette. `ui/components/PartnerComponents.kt` provides the shared cards, controls, semantic status pills, and Canvas MediSphere emblem.
- `composeApp/src/commonMain/.../ui/InventoryScreen.kt` supports manual add/edit, stock adjustments, status changes, price edits, and deletion. It uses the common `PlatformBarcodeScanner` expect declaration; Android scans through CameraX and ML Kit, while desktop and wasm use a manual/USB-keyboard entry and demo-sample modal.
- `composeApp/src/androidMain`, `desktopMain`, and `wasmJsMain` provide platform entry points.

## Integrations and limitations

The catalog includes Ktor HTTP, JSON content negotiation, WebSockets, and platform-specific client engines for Android, Desktop, and Web. No backend URL, API contract, authentication, license-verification provider, or WebSocket endpoint has been supplied, so network requests are intentionally not made.

The access form is a demo entry point, not authentication or drug-license verification. Queue content is illustrative rather than live prescription data. Quote totals use entered or locally managed mock prices and do not establish real-world price or stock availability.

Inventory changes use `MockPharmacyRepository` and stay in memory on the device; there are no inventory backend calls before December 11 (or in this starter). The seeded Bangladesh medicine rows and test barcode identifiers are demonstration data and reset when the app process restarts. A scanned barcode increments stock when it matches a listed item; otherwise, the add form opens with the barcode prefilled. The quote calculator can select inventory items to prefill the local unit price and show current quantity/status.

Android scanning uses runtime camera permission and CameraX/ML Kit. Continuous batch mode keeps the camera open and suppresses repeated detections of a barcode that remains in view; remove a package from view before scanning another with the same barcode. Desktop and wasm support focused manual/USB-keyboard barcode entry (Enter submits) and one-tap demo scans.

All screens are shared Compose UI with Material 3. The responsive portal uses a slate canvas, bordered white cards, semantic stock pills, and royal-blue accents. The overview includes a tappable Canvas activity chart and clearly identified sample funnel/ranking data. Earnings remain disconnected; optional sample chart and commission figures are prominently labeled illustrative and are not connected to transactions. Controls retain keyboard-accessible text entry, and inventory and quote calculations remain in-memory demo behavior.
