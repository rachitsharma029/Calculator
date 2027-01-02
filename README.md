<p align="center">
  <img src="assets/calqora_icon.png" width="112" height="112" alt="Calqora Icon" />
</p>

<h1 align="center">Calqora</h1>

<p align="center">
  A clean, minimal <strong>Android calculator</strong> built with Kotlin &amp; Jetpack Compose — featuring <strong>8 OS-inspired themes</strong>, <strong>18 offline fonts</strong>, smooth <strong>120Hz animations</strong>, Basic &amp; Scientific modes, 10 unit converters, custom Hex accent colors, and in-app updates.
</p>

<p align="center">
  <a href="https://github.com/rachitsharma029/Calqora/releases/latest">
    <img src="https://img.shields.io/github/v/release/rachitsharma029/Calqora?style=flat-square&color=E52521&label=Release" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-1A1A1F?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-2.0-1A1A1F?style=flat-square&logo=kotlin&logoColor=E52521" alt="Kotlin" />
  <img src="https://img.shields.io/badge/License-MIT-1A1A1F?style=flat-square" alt="MIT License" />
</p>

<p align="center">
  <a href="https://github.com/rachitsharma029/Calqora/releases/latest"><strong>Download Latest APK</strong></a> ·
  <a href="https://github.com/rachitsharma029/Calqora/issues"><strong>Report Issue</strong></a> ·
  <a href="https://instagram.com/rachitsharma029"><strong>Instagram</strong></a>
</p>

<p align="center">
  <a href="https://buymeachai.ezee.li/rachitsharma029">
    <img src="https://buymeachai.ezee.li/assets/images/buymeachai-button.png" alt="Buy Me A Chai" height="48" />
  </a>
</p>

---

## Screenshots

<p align="center">
  <img src="assets/screenshots/theme_calqora.jpg" width="21%" alt="Calqora Red & Black" />
  <img src="assets/screenshots/theme_liquid_glass.jpg" width="21%" alt="iOS Liquid Glass" />
  <img src="assets/screenshots/theme_ios_classic.jpg" width="21%" alt="iOS Classic" />
  <img src="assets/screenshots/theme_nothing_os.jpg" width="21%" alt="Nothing OS" />
</p>
<p align="center">
  <sub><strong>Calqora</strong> · <strong>iOS Liquid Glass</strong> · <strong>iOS Classic</strong> · <strong>Nothing OS</strong></sub>
</p>

<p align="center">
  <img src="assets/screenshots/theme_galaxy_os.jpg" width="21%" alt="Galaxy OS" />
  <img src="assets/screenshots/theme_pixel_material.jpg" width="21%" alt="Pixel Material" />
  <img src="assets/screenshots/theme_cyber_neon.jpg" width="21%" alt="Cyber Neon" />
  <img src="assets/screenshots/theme_retro_casio.jpg" width="21%" alt="Retro Casio" />
</p>
<p align="center">
  <sub><strong>Galaxy OS (One UI)</strong> · <strong>Pixel Material</strong> · <strong>Cyber Neon</strong> · <strong>Retro Casio LCD</strong></sub>
</p>

<p align="center">
  <img src="assets/screenshots/settings_themes.jpg" width="24%" alt="Theme Style Gallery in Settings" />
</p>
<p align="center">
  <sub><strong>Settings → Theme Style Gallery</strong></sub>
</p>

---

## Highlights

- **8 Complete Design Styles**: Live visual gallery in **Settings → Theme Style** — **Calqora**, **iOS Liquid Glass**, **iOS Classic**, **Nothing OS**, **Galaxy OS (One UI)**, **Pixel Material**, **Cyber Neon**, and **Retro Casio LCD**. Each pairs its own key geometry, backdrop, palette, and signature OS font automatically.
- **4 Color Modes & Custom Hex Accent**: Combine any theme style with **System, Light, Dark, or AMOLED** and customize any `#RRGGBB` accent color via the interactive HSV color picker.
- **18 Offline Fonts**: Bundled locally with zero network dependency — *Inter, Manrope, Doto (Dot Matrix), Rubik, Albert Sans, Chakra Petch, Share Tech Mono, Space Mono, System Default, Space Grotesk, Outfit, Plus Jakarta Sans, Barlow, DM Sans, Poppins, Sora, JetBrains Mono,* and *Fira Code*.
- **120Hz Smooth Display & Fluid Animations**: Automatically requests the highest supported display refresh rate (90/120/144Hz), with bouncy spring key presses, result pop animation, vertical preview slide, directional tab transitions, and smooth theme color morphing (all toggleable in **Settings**).
- **Basic Mode**: Crisp 4×5 keypad with exact `BigDecimal` arithmetic (`0.1 + 0.2 = 0.3`), smart percentage (`100 + 10% = 110`), live result preview, tap-to-copy, and optically centered vector operator icons.
- **Scientific Mode**: Complete 5×7 keypad supporting `sin`, `cos`, `tan`, inverse trig (`sin⁻¹`, `cos⁻¹`, `tan⁻¹`), `deg`/`rad` toggle, `log`, `ln`, `10^`, `e^`, `√`, `x²`, `x!`, `^`, `1/x`, `π`, `e`, and implicit multiplication.
- **10 Unit Converters**:
  - **Currency** — 36 currencies with live rate refresh, offline fallback cache, and searchable picker
  - **Length, Area, Volume, Weight, Temperature, Speed, Pressure, Power** — built-in arithmetic keypad inside every converter
  - **Number System** — simultaneous live conversion across `BIN`, `OCT`, `DEC`, and `HEX` with a base-aware keypad
- **History & Formatting**: Persistent offline calculation history grouped by date, swipe-down access or quick top-bar button, **International / Indian / None** number grouping, and configurable decimal precision (`Auto` or `1–10`).
- **In-App Updates**: Check for new releases directly from **About → Check for Updates**, download with a throttled smooth progress bar, and install right from inside the app.
- **Privacy First**: 100% offline math, no ads, no analytics, no trackers.

## Download & Installation

1. Open the [Latest Release](https://github.com/rachitsharma029/Calqora/releases/latest).
2. Download `Calqora-v1.0.0.apk` *(optional: verify integrity with `Calqora-v1.0.0.apk.sha256`)*.
3. Open the downloaded APK and install it on any device running **Android 8.0 (API 26)** or newer.

> **Note:** Since **Calqora** is distributed directly via GitHub Releases rather than Google Play, Android may display a standard unknown-app prompt on first install.

## Build From Source

Requires **JDK 17** and **Android SDK 35**.

```bash
git clone https://github.com/rachitsharma029/Calqora.git
cd Calqora
./gradlew testDebugUnitTest assembleDebug
```

To produce a signed release APK, export `CALC_KEYSTORE_PATH`, `CALC_KEYSTORE_PASSWORD`, `CALC_KEY_ALIAS`, and `CALC_KEY_PASSWORD` before running `./gradlew assembleRelease`.

## Support

If you find **Calqora** useful, consider supporting development:

[![Buy Me A Chai](https://buymeachai.ezee.li/assets/images/buymeachai-button.png)](https://buymeachai.ezee.li/rachitsharma029)

## Developer

- **Name:** Rachit Sharma
- **GitHub:** [@rachitsharma029](https://github.com/rachitsharma029)
- **Instagram:** [@rachitsharma029](https://instagram.com/rachitsharma029)

## License

Released under the [MIT License](LICENSE).
