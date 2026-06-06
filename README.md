# Sentry

Privacy-focused Android app that checks email addresses against known data breaches.

## What it does

- Looks up an email against the [XposedOrNot](https://xposedornot.com) breach database
- Caches results locally so repeat lookups are instant
- Shows a full history of past checks
- Shake the device on the detail screen to force a refresh from the API

## Screens

1. **Check** — enter an email, get a clean/breached verdict
2. **History** — every past check, persisted across launches
3. **Detail** — the list of breached services for a given email, with logos loaded on demand

## Stack

- Kotlin + Jetpack Compose (Material 3)
- MVVM with `StateFlow` and sealed `UiState` per screen
- Coroutines via `viewModelScope`
- Retrofit + Moshi for HTTP/JSON
- Room for local persistence
- Coil for image loading
- Navigation Compose
- `SensorManager` accelerometer for shake-to-refresh

## Build

Requirements:
- Android Studio (Koala or newer)
- JDK 21 (auto-provisioned by the Gradle toolchain)
- Android SDK 36

```bash
./gradlew :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

Install on a connected device:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## API

This app talks to the public XposedOrNot endpoint:

```
GET https://api.xposedornot.com/v1/check-email/{email}
```

No API key required. A 404 response means the email is clean — the repository maps that to a success state, not an error.

## License

MIT
