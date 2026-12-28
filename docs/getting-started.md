# Getting Started

## Prerequisites
- **Android Studio** (2026.2 or newer recommended)
- **JDK 21+** (Android Studio's bundled JBR works out of the box)
- **Android SDK Platform 36** (minimum device API: 28 / Android 9)

## Build & Run

1. Clone the repository:
   ```bash
   git clone https://github.com/prateekthakur272/paper-lite-android.git
   cd paper-lite-android
   ```

2. Open the folder in Android Studio and let Gradle sync, or build from the command line:
   ```bash
   ./gradlew assembleDebug
   ```

3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```

4. Run Android Lint:
   ```bash
   ./gradlew lintDebug
   ```

## Tech Stack
- **Gradle**: `9.6.0`
- **AGP**: `9.5.3` (built-in Kotlin support)
- **Kotlin**: `2.2.21`
- **KSP**: `2.3.16`
- **Hilt**: `2.61`
- **Room**: `2.8.4`
- **Jetpack Compose BOM**: `2025.11.01`
- **Navigation Compose**: `2.9.6`
- **Coil**: `2.7.0`
- **Lottie**: `6.7.1`
- **Timber**: `5.0.1`
