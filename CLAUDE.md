# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

BTTrack is an Android app (Kotlin) that monitors Bluetooth device connections and automatically saves GPS location when a monitored device disconnects. Primary use case: remember where you parked your car. Documentation is in Spanish.

**Package**: `com.example.bttrack`
**Min SDK**: 26 (Android 8.0) | **Target/Compile SDK**: 35 (Android 15)

## Build Commands

```bash
# Set JAVA_HOME to Android Studio's bundled JDK (system Java is 1.8, project needs 17+)
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"

./gradlew assembleDebug        # Build debug APK
./gradlew installDebug         # Install on connected device
./gradlew test                 # Run unit tests
./gradlew connectedAndroidTest # Run instrumented tests
./gradlew lint                 # Run Android lint
./gradlew testDebugUnitTest    # Run a single test variant
```

Requires a physical Android device — emulator lacks real Bluetooth hardware. Google Maps API key must be set in `AndroidManifest.xml` (replace `YOUR_GOOGLE_MAPS_API_KEY_HERE`).

## Target Architecture

Single `app` module. Core data flow:

1. **MainActivity** — lists paired Bluetooth devices, user selects one to monitor
2. **Foreground Service** — monitors Bluetooth connection state via BroadcastReceiver
3. **BroadcastReceiver** — detects disconnect events, fetches GPS, writes to local DB
4. **MapActivity** — reads saved locations, displays on Google Maps with markers

Key layers:
- **UI**: View Binding (not DataBinding), Material Design 3, RecyclerView for device list
- **Service**: Foreground service with persistent notification for background monitoring
- **Data**: Room (SQLite) for local storage of device disconnect locations
- **Preferences**: SharedPreferences for selected device info
- **Async**: Kotlin coroutines (`Dispatchers.IO` / `Dispatchers.Main`)

## Dependencies

- Gradle 8.11.1 with Kotlin DSL and version catalog (`gradle/libs.versions.toml`)
- AGP 8.7.3, Kotlin 2.0.21
- Google Play Services: Maps 19.0.0, Location 21.3.0
- Room 2.6.1 with KSP (not kapt)
- Material Design 3, AndroidX core libraries
- Java 17 source/target compatibility

## Conventions

- This is a fresh rewrite of a previous BluetoothTracker project — do not reference or import code from `../BluetoothTracker/`
- Use Spanish for user-facing strings and comments where natural
- Prefer KSP over kapt for annotation processing
