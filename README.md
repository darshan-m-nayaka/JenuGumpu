# JenuGumpu

Android application built with Kotlin for commodity price tracking, QR-based batch management, and Gemini-powered agricultural insights.

## Tech Stack

- **Language:** Kotlin
- **DI:** Hilt
- **Architecture:** MVVM + ViewBinding
- **Database:** Room
- **Networking:** Retrofit + OkHttp
- **Camera:** CameraX + ML Kit Barcode Scanning
- **Charts:** MPAndroidChart
- **Async:** Coroutines + Flow
- **Image Loading:** Glide
- **Background:** WorkManager
- **Splash:** SplashScreen API

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 11+
- Android SDK 34
- A physical device or emulator running Android 7.0 (API 24) or higher

## Setup

1. Open the project in Android Studio.

2. Sync Gradle when prompted.

3. **Configure Gemini API Key** — Open `app/build.gradle.kts` and replace `YOUR_GEMINI_API_KEY_HERE` with your actual Gemini API key:

   ```kotlin
   buildConfigField("String", "GEMINI_API_KEY", "\"your-actual-key\"")
   ```

   Get a key at https://aistudio.google.com/app/apikey.

4. Build the project:
   ```
   ./gradlew assembleDebug
   ```

## Run

1. Connect a device / start an emulator.

2. Run from Android Studio — select the `app` configuration and click **Run**, or use:
   ```
   ./gradlew installDebug
   ```

## Running Tests

```
./gradlew test                    # Unit tests
./gradlew connectedAndroidTest   # Instrumented tests
```

## Build Variants

| Variant | Description |
|---------|-------------|
| `debug`  | Unminified, debuggable |
| `release`| Minified + shrunk, signed with the provided keystore |
