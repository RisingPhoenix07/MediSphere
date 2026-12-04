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
- `composeApp/src/commonMain/.../ui/PharmacyViewModel.kt` owns shared screen state using ViewModel and StateFlow.
- `composeApp/src/commonMain/.../ui/PharmacyApp.kt` provides the partner access form and shared workspace navigation.
- `composeApp/src/commonMain/.../ui/PrescriptionQueueScreen.kt` and `QuoteCalculatorScreen.kt` implement the initial feature screens.
- `composeApp/src/androidMain`, `desktopMain`, and `wasmJsMain` provide platform entry points.

## Integrations and limitations

The catalog includes Ktor HTTP, JSON content negotiation, WebSockets, and platform-specific client engines for Android, Desktop, and Web. No backend URL, API contract, authentication, license-verification provider, or WebSocket endpoint has been supplied, so network requests are intentionally not made.

The access form is a demo entry point, not authentication or drug-license verification. Queue content is illustrative rather than live prescription data. Quote totals use only the values entered by the user and do not establish price or stock availability.

All screens are shared Compose UI with Material 3. Controls use standard Compose text fields and buttons; the starter has no motion dependency or decorative animation.
