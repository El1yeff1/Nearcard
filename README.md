<div align="center">

<img src="docs/assets/logo.png" width="128" alt="Nearcard logo">

# Nearcard

**Your business card, one tap away.**
Turn an Android phone into an NFC business card that opens your LinkedIn or any social profile on another phone with a single tap.

[![Download APK](https://img.shields.io/badge/Download-APK-C9A96A?style=for-the-badge&logo=android&logoColor=white)](https://github.com/El1yeff1/Nearcard/releases/latest)

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Min SDK](https://img.shields.io/badge/min%20SDK-26-blue)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Category](https://img.shields.io/badge/category-Business-0F1830)
[![License: MIT](https://img.shields.io/badge/license-MIT-green)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/El1yeff1/Nearcard?color=C9A96A)](https://github.com/El1yeff1/Nearcard/releases/latest)

</div>

---

Nearcard is a **business and productivity app** for professionals who meet people in person: at conferences, interviews, meetups or client visits. Add your name, title, company and the links you care about, pick the one to share, and hold your phone against someone else's. Their phone opens your LinkedIn (or Instagram, GitHub, Telegram, WhatsApp, website, Linktree and more) straight away. **The other person doesn't need to install anything**, and there are no accounts, no servers and no tracking.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01_home_dark.png" width="200" alt="Home, dark"><br><sub>Home, dark</sub></td>
    <td align="center"><img src="docs/screenshots/02_home_light.png" width="200" alt="Home, light"><br><sub>Home, light</sub></td>
    <td align="center"><img src="docs/screenshots/08_card_shared.png" width="200" alt="Card shared"><br><sub>Card shared</sub></td>
    <td align="center"><img src="docs/screenshots/07_qr_code.png" width="200" alt="QR code"><br><sub>QR code fallback</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/05_edit_profile.png" width="200" alt="Profile"><br><sub>Profile and links</sub></td>
    <td align="center"><img src="docs/screenshots/06_edit_link.png" width="200" alt="Edit link"><br><sub>Link editor</sub></td>
    <td align="center"><img src="docs/screenshots/03_nfc_off.png" width="200" alt="NFC off"><br><sub>NFC is off</sub></td>
    <td align="center"><img src="docs/screenshots/04_first_run.png" width="200" alt="First run, light"><br><sub>First run, light</sub></td>
  </tr>
</table>

## Features

- **Tap to share.** The phone behaves like an NFC tag that holds your link. No pairing, no app on the other side.
- **Works with iPhone and Android readers.** iPhone XS and newer show a banner that opens the link. Android opens it directly.
- **Several links, one active.** LinkedIn, Instagram, X, GitHub, Telegram, WhatsApp, Facebook, TikTok, YouTube, a website or Linktree, and custom links. Tap a link to make it the one the card shares.
- **Smart input.** Type a username (`@nuran`), a phone number for WhatsApp, or paste a full link. Input is validated and normalised to a clean `https://` link.
- **Digital business card.** Name, title, company and an optional photo, with the active link shown on the card.
- **Clear status.** An animated "ready to tap" state, a calm explanation with a shortcut to NFC settings when NFC is off, and a haptic and animated confirmation when your card is read.
- **QR code fallback** for phones without NFC.
- **Private by design.** No internet permission, no accounts, no analytics. Everything stays on the phone.
- **Azerbaijani and English** UI (follows the system language), light and dark themes, and an adaptive icon with a themed variant.

## How it works

Android's Host Card Emulation (HCE) lets an app answer NFC reader commands. Nearcard uses it to present a read-only **NFC Forum Type 4 Tag** that contains one NDEF URI record.

```mermaid
sequenceDiagram
    participant R as Reader phone (iPhone / Android)
    participant N as Nearcard (HostApduService)
    R->>N: SELECT NDEF application (AID D2760000850101)
    N-->>R: 9000
    R->>N: SELECT Capability Container (E103)
    R->>N: READ BINARY (15 bytes)
    N-->>R: CC file + 9000
    R->>N: SELECT NDEF file (E104)
    R->>N: READ BINARY (NLEN, then message)
    N-->>R: NDEF URI record + 9000
    Note over R: Banner or direct open of the link
    N->>N: Vibrate and show confirmation
```

| Item | Value |
|---|---|
| Application ID (AID) | `D2760000850101` (NDEF Tag Application, mapping version 2.0), category `other` |
| Capability Container | file `E103`: `000F 20 003B 0034 04 06 E104 0800 00 FF` |
| NDEF file | `E104`: 2-byte NLEN followed by the NDEF message |
| NDEF message | One well-known URI record (`TNF=1`, type `U`) with standard prefix compression (`0x04` = `https://`, `0x02` = `https://www.`) |
| Errors | Unknown AID or file: `6A82`. Unknown instruction: `6D00`. Writes are refused: `6982`. |

- **iPhone:** background tag reading (XS and newer) reads the tag, shows a banner, and opens the link when tapped.
- **Android:** the reader handles the NDEF URI record and opens the link directly.

The APDU logic (`Type4Tag`) is plain Kotlin with no Android dependencies, and is unit-tested against the command sequences that iPhone and Android readers send.

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose, Material 3 (customised theme, light and dark) |
| NFC | Android Host Card Emulation (`HostApduService`), NFC Forum Type 4 Tag, NDEF |
| QR code | ZXing core (custom Compose rendering) |
| Storage | `SharedPreferences` with JSON, local only |
| Concurrency | Kotlin coroutines and `Flow` |
| Typography | Inter and Newsreader (SIL Open Font License) |
| Build | Gradle Kotlin DSL, Android Gradle Plugin 8.7, minSdk 26, targetSdk 35, R8 minification |
| Tests | JUnit 4, Robolectric, Roborazzi (screenshot rendering) |

## Getting started

Requirements: JDK 17 or newer and the Android SDK (platform 35, build-tools 35).

```bash
git clone https://github.com/El1yeff1/Nearcard.git
cd Nearcard
echo "sdk.dir=/path/to/android-sdk" > local.properties

./gradlew :app:testDebugUnitTest      # APDU, NDEF and link tests
./gradlew :app:assembleDebug          # debug APK
./gradlew :app:assembleRelease        # release APK (needs signing, see below)
./gradlew :app:recordRoborazziDebug   # regenerate docs/screenshots
```

Release signing reads `signing/keystore.properties`, which is not part of this repository:

```properties
storeFile=your-release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

## Install

1. Download `Nearcard-1.0.0.apk` from the [latest release](https://github.com/El1yeff1/Nearcard/releases/latest).
2. Send the file to your Android phone (Telegram, Drive, a cable and so on).
3. Open it. When Android asks, allow **Install unknown apps** for the app you opened it with.
4. Open Nearcard, add your name and a link, and make sure NFC is on.

> **Windows tip:** a downloaded `.apk` may show as a zip file in Explorer. Don't unzip it. Send the `.apk` file as it is to your phone.

## Usage

- Unlock your phone and keep the screen on. Hold its back against the back of the other phone, near the top where the NFC antenna usually is.
- **iPhone:** a banner appears at the top of the screen. Tapping it opens your link.
- **Android:** the link opens directly. NFC must be on.
- For phones without NFC, tap **QR code** and let them scan it.

## Privacy

Nearcard has no internet permission. It requests only `NFC` and `VIBRATE`. Your profile, links and photo are stored on the phone and never leave it. There are no accounts, analytics or ads.

## Limitations

- **The sending phone must be Android** with NFC and Host Card Emulation. iPhones can't act as an NFC tag for regular apps.
- iPhone readers need an iPhone XS or newer, and the person taps the banner to open the link.
- Some phones only emulate cards while the screen is on or unlocked.
- If another app on the phone uses the same NFC application ID, Android may ask which app to use. Nearcard asks to be the preferred service while it is open.

## Project structure

```
Nearcard
├── app/src/main/java/az/nuran/nearcard
│   ├── nfc/        HostApduService, Type 4 Tag logic, NDEF encoding
│   ├── data/       Profile model, link normalisation, local storage
│   ├── ui/         Compose screens, theme and components
│   └── MainActivity.kt
├── app/src/main/res/   strings (az, en), fonts, adaptive icon, apduservice.xml
├── app/src/test/       APDU, NDEF, link and screenshot tests
├── docs/               screenshots and logo
├── licenses/           bundled font licenses
├── CHANGELOG.md
└── LICENSE
```

## License

[MIT](LICENSE) © 2026 Nuran Eliyev. Bundled fonts: Inter and Newsreader, under the SIL Open Font License 1.1 (see [`licenses/`](licenses)).

## Author

**Nuran Eliyev** ([@El1yeff1](https://github.com/El1yeff1))

