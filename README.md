<p align="center">
  <img src="assets/calculator_icon.png" width="112" height="112" alt="Calculator Icon" />
</p>

<h1 align="center">Calculator</h1>

<p align="center">
  A clean, minimal <strong>Red &amp; Black</strong> Android calculator built with Kotlin &amp; Jetpack Compose — featuring Basic &amp; Scientific modes, 10 unit converters, 11 offline fonts, custom Hex accent colors, and in-app updates.
</p>

<p align="center">
  <a href="https://github.com/rachitsharma029/Calculator/releases/latest">
    <img src="https://img.shields.io/github/v/release/rachitsharma029/Calculator?style=flat-square&color=E52521&label=Release" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-1A1A1F?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-2.0-1A1A1F?style=flat-square&logo=kotlin&logoColor=E52521" alt="Kotlin" />
  <img src="https://img.shields.io/badge/License-MIT-1A1A1F?style=flat-square" alt="MIT License" />
</p>

<p align="center">
  <a href="https://github.com/rachitsharma029/Calculator/releases/latest"><strong>Download Latest APK</strong></a> ·
  <a href="https://github.com/rachitsharma029/Calculator/issues"><strong>Report Issue</strong></a> ·
  <a href="https://instagram.com/rachitsharma029"><strong>Instagram</strong></a>
</p>

<p align="center">
  <a href="https://buymeachai.ezee.li/rachitsharma029">
    <img src="https://buymeachai.ezee.li/assets/images/buymeachai-button.png" alt="Buy Me A Chai" height="48" />
  </a>
</p>

---

## Highlights

- **Red & Black Default Theme**: Pure **AMOLED** black (`#000000`) with bold Crimson Red (`#E52521`) accents out of the box — switch anytime between **System, Light, Dark, and AMOLED** in **Settings**.
- **Custom Hex Accent Color**: Pick from 10 curated accent swatches or dial in any exact `#RRGGBB` color using the built-in interactive HSV color picker.
- **11 Offline Fonts**: Switch typography instantly with live preview — *Inter, System Default, Space Grotesk, Outfit, Plus Jakarta Sans, Barlow, DM Sans, Poppins, Sora, JetBrains Mono,* and *Fira Code*. All bundled offline.
- **Basic Mode**: Clean 4×5 circular keypad with exact `BigDecimal` arithmetic (`0.1 + 0.2 = 0.3`), smart percentage (`100 + 10% = 110`), live result preview, tap-to-copy, and optically centered vector operator icons.
- **Scientific Mode**: Full 5×7 keypad supporting `sin`, `cos`, `tan`, inverse trig (`sin⁻¹`, `cos⁻¹`, `tan⁻¹`), `deg`/`rad` toggle, `log`, `ln`, `10^`, `e^`, `√`, `x²`, `x!`, `^`, `1/x`, `π`, `e`, and implicit multiplication.
- **10 Unit Converters**:
  - **Currency** — 36 currencies with live rate refresh, offline fallback cache, and searchable picker
  - **Length, Area, Volume, Weight, Temperature, Speed, Pressure, Power** — built-in arithmetic keypad right inside every converter
  - **Number System** — simultaneous live conversion across `BIN`, `OCT`, `DEC`, and `HEX` with a base-aware keypad
- **History & Formatting**: Persistent offline calculation history grouped by date, swipe-down access or quick top-bar button, **International / Indian / None** number grouping, and configurable decimal precision.
- **In-App Updates**: Check for new releases directly from **About → Check for Updates**, download with a live progress bar, and install right from inside the app.
- **Privacy First**: 100% offline math, no ads, no analytics, no trackers.

## Download & Installation

1. Open the [Latest Release](https://github.com/rachitsharma029/Calculator/releases/latest).
2. Download `Calculator-v1.0.0.apk` *(optional: verify integrity with `Calculator-v1.0.0.apk.sha256`)*.
3. Open the downloaded APK and install it on any device running **Android 8.0 (API 26)** or newer.

> **Note:** Since this app is distributed directly via GitHub Releases rather than Google Play, Android may display a standard unknown-app prompt on first install.

## Build From Source

Requires **JDK 17** and **Android SDK 35**.

```bash
git clone https://github.com/rachitsharma029/Calculator.git
cd Calculator
./gradlew testDebugUnitTest assembleDebug
```

To produce a signed release APK, export `CALC_KEYSTORE_PATH`, `CALC_KEYSTORE_PASSWORD`, `CALC_KEY_ALIAS`, and `CALC_KEY_PASSWORD` before running `./gradlew assembleRelease`.

## Support

If you find **Calculator** useful, consider supporting development:

[![Buy Me A Chai](https://buymeachai.ezee.li/assets/images/buymeachai-button.png)](https://buymeachai.ezee.li/rachitsharma029)

## Developer

- **Name:** Rachit Sharma
- **GitHub:** [@rachitsharma029](https://github.com/rachitsharma029)
- **Instagram:** [@rachitsharma029](https://instagram.com/rachitsharma029)

## License

Released under the [MIT License](LICENSE).
