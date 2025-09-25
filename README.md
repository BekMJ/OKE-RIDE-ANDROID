# OKE Ride - Android Scooter Rental App

Android implementation of OKE Ride using Kotlin, Jetpack Compose, Firebase, MQTT, Google Maps, and Google Pay.

## Requirements
- Android Studio Hedgehog+ (AGP 8.5+)
- JDK 17
- Android SDK 24+

## Getting Started
1. Open this folder in Android Studio and let it create the Gradle wrapper.
2. Sync Gradle. If prompted, install required SDKs.
3. Add Firebase config:
   - Enable Auth and Firestore in Firebase Console
   - Download `google-services.json` and place it at `app/google-services.json`
4. Add Google Maps API key:
   - Replace `YOUR_GOOGLE_MAPS_API_KEY` in `app/src/main/AndroidManifest.xml`
5. Configure MQTT in `app/src/main/java/com/okeride/android/services/Config.kt`
6. Run the app on an emulator or device.

## Features (parity with iOS)
- Real-time scooter tracking (MQTT)
- QR code scanning (CameraX + ML Kit)
- Interactive map (Maps Compose)
- Firebase Auth + Firestore
- Google Pay (Wallet API)
- Geofencing & location updates
- Offline-friendly Firestore caching (to be enabled)

## Project Structure
- `services/` MQTT, Location, Payment, Config
- `viewmodel/` ScooterViewModel
- `ui/` Compose screens, navigation, theme

## Notes
- MQTT TLS trust is permissive for development. Provide proper certs for production.
- Replace payment gateway values in `Config.kt` with your processor settings.
- Google Pay requires a verified merchant for production.
