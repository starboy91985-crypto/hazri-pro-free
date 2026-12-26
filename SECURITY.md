# Security & Encryption Architecture — Hazri Pro (Free & Fast)

## 1. Encryption at Rest (Android Keystore AES-256-GCM)
- **Key Generation:** `SecureStorage.kt` generates a 256-bit AES key (`hazri_pro_master_key_v1`) inside `AndroidKeyStore` with `BLOCK_MODE_GCM` and `ENCRYPTION_PADDING_NONE`.
- **Encrypted Data:**
  - 4-digit fallback PIN is salted and hashed with **SHA-256**, then encrypted with **AES-256-GCM** before storage.
  - Terms & Privacy consent state is encrypted with **AES-256-GCM**.
  - Exported `.hazri` backup files (`BackupManager.kt`) are serialized to JSON and encrypted end-to-end with **AES-256-GCM** (random 12-byte IV per encryption + 128-bit authentication tag).

## 2. Screen Capture & Privacy Protection
- `WindowManager.LayoutParams.FLAG_SECURE` is permanently applied in `MainActivity.onCreate()` and cannot be disabled by the user.
- Biometric authentication (`androidx.biometric.BiometricPrompt`) with encrypted PIN fallback protects app launch when enabled.
- One-tap **Hide Salary Mode** masks all monetary figures (`••••`) on the dashboard.

## 3. Minimal Permissions (100% Offline)
- `USE_BIOMETRIC` — Fingerprint / Face unlock
- `POST_NOTIFICATIONS` — Local Lunch / Chhutti / Check-in reminders (Android 13+)
- `RECEIVE_BOOT_COMPLETED` — Reschedule local alarms after device reboot
- **No `INTERNET` permission, no storage permissions, no third-party analytics or ad SDKs.**

## 4. Code Obfuscation & Shrinking
- Release builds enable R8 full mode (`isMinifyEnabled = true`, `isShrinkResources = true`) with `app/proguard-rules.pro`.
