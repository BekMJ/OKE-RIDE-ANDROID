# OKE Ride — Android

Rider-facing Android app for **OKE Ride**, a shared electric scooter platform built at
NexLuSense. Handles the full rental loop: find a scooter on the map, scan its QR code to
unlock, ride within permitted zones, and pay — with live vehicle telemetry over MQTT.

Feature parity with the iOS client.

## Features

- **Real-time scooter tracking** — vehicle positions and status arrive over **MQTT**
  (Eclipse Paho), so the map reflects the fleet live rather than polling a REST endpoint.
- **QR unlock** — CameraX + ML Kit barcode scanning, shipped as an **on-demand dynamic
  feature module** (`:scanner`) via Play Feature Delivery, so the camera and ML Kit
  dependencies aren't in the base install.
- **Interactive map** — Maps Compose with clustering and custom markers.
- **Geofencing** — riding restrictions enforced against campus zone polygons
  (`res/raw/restriction_zones.json`, `res/raw/golf_course_border.json`), with foreground
  location updates during an active ride.
- **Payments** — Google Pay via the Wallet API.
- **Accounts and ride history** — Firebase Auth + Firestore.

## Architecture

```
:app                 UI, navigation, viewmodels, services
:scanner             on-demand dynamic feature module (QR scanning)
:feature-scanner     scanner UI
```

Inside `:app`:

```
services/            MQTT client, location, payment, config
viewmodel/           ScooterViewModel — fleet state and ride lifecycle
ui/                  Compose screens, navigation graph, theme
```

**Stack:** Kotlin · Jetpack Compose (Material 3) · Coroutines/Flow · Navigation Compose ·
Eclipse Paho MQTT · Google Maps Compose + maps-utils · Play Services Location ·
Google Pay Wallet API · Firebase Auth + Firestore · Play Feature Delivery · Accompanist
Permissions.

| | |
|---|---|
| min SDK | 24 |
| JDK | 17 |
| AGP | 8.5+ |

## Getting started

1. Open the project in Android Studio (Hedgehog or newer) and sync Gradle.
2. **Firebase:** enable Auth and Firestore in the Firebase Console, then place
   `google-services.json` at `app/google-services.json`. It is gitignored.
3. **Google Maps:** add your key to `local.properties` (also gitignored):
   ```properties
   MAPS_API_KEY=your_key_here
   ```
   Restrict the key to the Maps SDK for Android and to this app's package plus signing
   SHA-1 before using it.
4. **MQTT:** set your broker host and credentials in
   `app/src/main/java/com/okeride/android/services/Config.kt`. Keep real credentials out of
   version control.
5. Run on a device — QR scanning and BLE-adjacent features need real hardware.

## Production notes

- MQTT TLS trust is permissive in the development configuration. Supply proper CA certs
  and enable hostname verification before any real deployment.
- Google Pay requires a verified merchant account in production; the checked-in gateway
  values are placeholders.
- Offline Firestore caching is scaffolded but not yet enabled.

## Related publication

The perception and navigation research behind the autonomous variant of this platform:

L. Mijiddorj, Y. Yan, T. Beringer, **B. Mijiddorj**, A. N. Ho, B. Xu, B. Weng. "Lightweight
Machine Learning-Driven Monocular Sidewalk Path Extraction for Embedded Micromobility
Navigation." arXiv:2608.25178, 2026. https://arxiv.org/abs/2608.25178
