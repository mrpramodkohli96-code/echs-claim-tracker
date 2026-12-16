<p align="center">
  <img src="app/src/main/res/drawable-nodpi/echs_logo.png" alt="ECHS Emblem" width="110" />
</p>

<h1 align="center">ECHS Claim Tracker</h1>

<p align="center">
  Native Android application built with Kotlin, Jetpack Compose & Material 3 Expressive for tracking <strong>Ex-Servicemen Contributory Health Scheme (ECHS)</strong> reimbursement claims on <code>echsbpa.utiitsl.com</code>.
</p>

<p align="center">
  <a href="https://github.com/mrpramodkohli96-code/echs-claim-tracker/releases/latest">
    <img src="https://img.shields.io/badge/Download-APK%20v1.1.4-10B981?style=for-the-badge&logo=android" alt="Download APK" />
  </a>
  <img src="https://img.shields.io/badge/Kotlin-Compose-4C4ECD?style=for-the-badge&logo=kotlin" alt="Kotlin Compose" />
  <img src="https://img.shields.io/badge/Material%203-Expressive-FF8C24?style=for-the-badge" alt="Material 3 Expressive" />
</p>

---

## Download APK

- **Latest Release (`v1.1.4`):** [Download ECHS-v1.1.4-debug.apk](https://github.com/mrpramodkohli96-code/echs-claim-tracker/releases/latest/download/ECHS-v1.1.4-debug.apk)
- **All Releases:** [GitHub Releases](https://github.com/mrpramodkohli96-code/echs-claim-tracker/releases)

Created by **Pramod Kumar Kohli (Ronnie)**.

---

## Features

- **Claim-ID-First Tracking (`Service No: 2477015` default):** Save Claim IDs locally and check live status without navigating a manual WebView.
- **Automated UTIITSL Status Sync (with Manual CAPTCHA):** Connects to `echsbpa.utiitsl.com/ECHS/GuestLogin.jsp`, displays the official CAPTCHA image, and automatically submits, parses, and stores live status, beneficiary details, claimed/approved ₹ amounts, remarks, and processed dates.
- **6-Stage ECHS Process & Timeline View:** Tap **Process & Update** on any claim card to inspect the full 6-step ECHS BPA pipeline (*Submitted at Polyclinic → Pending OIC Polyclinic → Under UTIITSL BPA Scrutiny → Query / Clarification → Approved for Payment → Settled / Paid to Bank*), captured portal snapshot, and chronological update history.
- **Material 3 Expressive & 14 Multicolour Palettes:** Supports `Light`, `Dusk`, `Dark`, and pure `OLED` surface modes, 14 curated multicolor palettes, Material You dynamic color (Android 12+), circular reveal theme transitions, wavy progress indicators, and `Orion Pill` / `Short Bar` navigation dock options.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose (Single-Activity, Edge-to-Edge), Material 3 Expressive (`material3:1.5.0`, `MotionScheme.expressive()`)
- **Architecture:** MVVM (`MainViewModel`, `EchsRepository`, `EchsPortalClient`)
- **Min / Target SDK:** Android 8.0 (API 26) / Android 16 (API 36)

---

## Build From Source

```bash
./gradlew assembleDebug testDebugUnitTest
```
