# Hazri Pro — Free & Fast Edition (by STARBOYZIND)

**Hazri Pro (Free & Fast)** is a 100% offline, zero-ads, privacy-first Android Attendance & Salary Tracker built with **Kotlin, Jetpack Compose, Material 3, Room DB, and Android Keystore (AES-256-GCM)**.

All Pro features—including **Branded A4 PDF Export** and **AES-256-GCM Encrypted Backup & Restore**—are unlocked for free out of the box.

---

## Key Features

1. **Layered ("UI Inside UI") Design & 3 Live Themes**
   - Nested dashboard container holding a Live Salary & Hours tile, Interactive Calendar module, and spring-animated Quick-Action dock.
   - Live 3-mode Theme Switcher: **Pitch Black** (AMOLED `#000000` / `#111111`), **Crisp White** (`#FFFFFF` / `#F4F5F7`), and **Dynamic Color** (Android 12+ Material You).

2. **Shift Timing, Daily In/Out Logging & Automatic Calculation Engine**
   - Configure default **In-Time (Aane ka time)**, **Out-Time (Jaane / Chhutti ka time)**, **Lunch Time**, lunch duration, and Full/Half Day hour thresholds.
   - Log daily In-Time & Out-Time via Time Picker or direct typing (supports overnight shifts).
   - Direct numeric/decimal rate inputs for **Daily**, **Monthly**, or **Hourly** modes, custom Half-Day rate (or auto 50%), and custom OT hourly rate (or multiplier).
   - Itemized calculation: **Full Day Pay**, **Half Day Pay**, **Overtime (OT) Pay**, and **Advance / Udhaar** deductions → **Net Payable Salary**.

3. **Smart Color-Coded Calendar with Automatic Color Blending**
   - Base colors: Full Day (`#22C55E` Green), Half Day (`#F59E0B` Amber), Overtime (`#3B82F6` Blue), Leave (`#EF4444` Red).
   - Automatic `lerp` color mixing for combined statuses (**Full + OT** → Teal, **Half + OT** → Slate-Teal).
   - **Single Tap** for Quick Entry; **Long Press** for nested Date Detail & Note Editor.

4. **Smart Reminder Notifications**
   - Daily **Lunch Time**, **Chhutti / Shift End**, and optional **Duty Start** reminders in the active app language (Hindi / English), automatically rescheduled on `BOOT_COMPLETED`.

5. **Branded A4 PDF Export & Encrypted Backup (100% Free)**
   - Native `android.graphics.pdf.PdfDocument` A4 export with `Hazri Pro` & `STARBOYZIND` branding, itemized summary, and day-by-day table.
   - Export via Storage Access Framework (`ACTION_CREATE_DOCUMENT`) and share via `FileProvider`.
   - AES-256-GCM encrypted backup & restore (`.hazri`).

6. **Bilingual (Hindi + English) & Terms**
   - Live in-app language switching via `AppCompatDelegate.setApplicationLocales`.
   - First-launch Terms & Privacy Policy screen in Hindi and English.

---

## Security & Encryption Highlights

- **Android Keystore (AES-256-GCM):** Hardware-backed master key (`hazri_pro_master_key_v1`) encrypts PIN hashes, Terms consent, and `.hazri` backup files (`SecureStorage.kt` & `BackupManager.kt`).
- **Permanent Anti-Screenshot Protection:** `WindowManager.LayoutParams.FLAG_SECURE` is permanently enforced on `MainActivity` and all sheets/dialogs.
- **Biometric + PIN App Lock & Hide Salary Mode (`••••`).**
- **R8 / ProGuard Obfuscation:** `isMinifyEnabled = true` and `isShrinkResources = true` enabled on release builds.
- **100% Offline & Play Protect Safe:** Zero `INTERNET` permission, zero ads, zero tracking, `usesCleartextTraffic="false"`. Only `USE_BIOMETRIC`, `POST_NOTIFICATIONS`, and `RECEIVE_BOOT_COMPLETED`.

---

## Build Instructions

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build R8-optimized Release APK
./gradlew assembleRelease
```

> **Note:** Before publishing to Google Play Store, configure your own release `.jks` keystore in `app/build.gradle.kts` (never commit `.jks` files to Git).
