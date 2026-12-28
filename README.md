# SENSI MESH — Glass Android UI preview

A refreshed native Android / Jetpack Compose project with a premium iOS-inspired glass aesthetic: translucent panels, soft ambient gradients, rounded surfaces, emerald + aqua highlights, and a floating glass navigation bar.

## Important status

This package is **source code, not an APK**. The current build environment does not contain the Android SDK or Gradle, so an APK could not be compiled or device-tested here. The screen is a UI preview: local message bubbles are only held in memory; Bluetooth scanning, pairing, Bluetooth/Wi-Fi Direct transport, Supabase sync, persistence, media, voice notes, and mesh relaying are not implemented in this build. The working SENSI MESH website is unchanged.

## Build a debug APK

Open this project folder in Android Studio, let Gradle sync, then choose **Build → Build APK(s)**. The output should be at `app/build/outputs/apk/debug/app-debug.apk`.

## Cloud build option

A GitHub Actions workflow is included at `.github/workflows/android-apk.yml`. After putting this project in a GitHub repository, the workflow can build a debug APK and attach it as an Actions artifact. GitHub account/repository setup and the workflow run are still required.

## Product roadmap

1. Implement Bluetooth Classic or BLE device discovery and secure device-to-device messaging.
2. Add persistent local message storage and delivery acknowledgements.
3. Add Wi-Fi Direct for higher-throughput nearby transfer.
4. Add opportunistic relay with message IDs, TTL, deduplication, and encryption.
5. Integrate the existing Supabase online community and safe online/offline synchronization.

Do not advertise offline messaging as available until two physical Android phones have passed an internet-off test.
