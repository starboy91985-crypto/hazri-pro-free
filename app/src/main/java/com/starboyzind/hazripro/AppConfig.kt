package com.starboyzind.hazripro

/**
 * Central branding, update manifest, and default shift configuration for Hazri Pro v2.0.0.
 */
object AppConfig {
    const val APP_NAME = "Hazri Pro"
    const val EDITION = "Free & Fast v2.0"
    const val DEVELOPER_NAME = "STARBOYZIND"
    const val ALL_FEATURES_FREE = true

    // Play-Protect-Safe HTTPS In-App Update Manifest
    const val UPDATE_MANIFEST_URL =
        "https://raw.githubusercontent.com/starboy91985-crypto/hazri-pro-free/main/version.json"

    // Notification Channels
    const val REMINDER_CHANNEL_ID = "hazri_reminders_channel"

    // Default Shift & Rate Settings
    const val DEFAULT_IN_TIME = "09:00"
    const val DEFAULT_OUT_TIME = "18:00"
    const val DEFAULT_LUNCH_TIME = "13:00"
    const val DEFAULT_LUNCH_MINUTES = 60
    const val DEFAULT_FULL_DAY_HOURS = 8.0
    const val DEFAULT_HALF_DAY_HOURS = 4.0
    const val DEFAULT_FULL_DAY_RATE = 600.0
    const val DEFAULT_OT_MULTIPLIER = 1.5
}
