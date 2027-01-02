# Privacy Policy — நாட்காட்டி (வேராணி / Verani)

**Effective Date:** January 1, 2027

**நாட்காட்டி** (`app.verani.naatkaatti`, part of the **வேராணி / Verani** app ecosystem) is a free, open-source (GNU GPLv3), **100% offline (இணைப்பற்ற)** Android application. Your privacy is guaranteed by design.

## 1. Zero Data Collection
- This app does **not** collect, store externally, sell, or share any personal information.
- There are **no user accounts**, **no sign-in flows**, **no tracking**, **no analytics**, and **no advertisements**.

## 2. Zero Network Access & Zero Permissions
- The Android manifest declares **zero permissions**—it does **not** request `INTERNET`, `ACCESS_NETWORK_STATE`, location, camera, contacts, microphone, or storage permissions.
- All 2027 calendar data and Tamil fonts are bundled directly inside the app package.
- Tapping the optional source code link (`https://github.com/vaideesh-narayanan/tamil-calendar-foss`) in the About section simply asks Android to open that address in your default browser; the app itself never connects to the internet.

## 3. On-Device Storage Only
- The only preference saved by the app is your chosen **Light / Dark mode** toggle, stored locally on your device using Android Jetpack DataStore Preferences.
- Android cloud auto-backup and device transfer are explicitly disabled (`android:allowBackup="false"`), so even your theme preference stays exclusively on your device.

## 4. Open Source Transparency
Because this project is licensed under the **GNU General Public License v3.0**, anyone can inspect, audit, and build the source code at https://github.com/vaideesh-narayanan/tamil-calendar-foss to verify these privacy guarantees.
