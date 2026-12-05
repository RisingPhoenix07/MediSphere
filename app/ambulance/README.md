# MediSphere Ambulance Provider App

Standalone Compose Multiplatform provider workspace for desktop and WebAssembly. This is a local interactive prototype; it has no backend, external API, phone dispatch, live GPS, or real provider verification.

## Run and build

From this directory:

```sh
./gradlew :composeApp:run
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
./gradlew :composeApp:compileKotlinWasmJs :composeApp:compileKotlinDesktop
```

## Screens and entry points

- `composeApp/src/commonMain/kotlin/com/medisphere/ambulance/ui/AmbulanceApp.kt` contains the responsive five-screen dispatch workspace and in-memory UI state.
- `composeApp/src/commonMain/kotlin/com/medisphere/ambulance/ui/components/PortalComponents.kt` contains `AmbulancePortalScaffold`, navigation, shared cards, status controls, and the ambulance logo variant.
- `composeApp/src/commonMain/kotlin/com/medisphere/ambulance/ui/theme/` defines the restrained crimson theme and clinical canvas background.
- `composeApp/src/commonMain/kotlin/com/medisphere/ambulance/data/AmbulanceModels.kt` contains typed local models and `MockAmbulanceRepository`.
- `composeApp/src/desktopMain/` and `composeApp/src/wasmJsMain/` provide platform entry points.

## Demo behavior and data

Dhaka and Narayanganj routes, request details, fares, trip ledger entries, equipment checklists, and provider credentials are fictional local samples. Accept/decline, trip milestones, provider mode, duty status, countdowns, chart selection, and verification state update only in memory. BDT values are shown in `৳`. The simulated route is illustrative, and its ETA is a countdown demo rather than a traffic estimate. “Quick call” never places a call.

The independent operator and hospital fleet modes expose different dispatch badges, verification checklists, and settlement labels. The rate card is illustrative, not a quoted real-world tariff. No personal patient data, credentials, or provider data are persisted.

## Accessibility and responsive layout

The shell uses a fixed 230 dp sidebar and 64 dp header at widths of at least 840 dp, and a compact header with Material 3 bottom navigation below that breakpoint. Content sections reflow to stacked layouts on narrow screens. All actions are Compose controls with text labels; no emergency workflow depends on animation or remote resources.
