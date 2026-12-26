package com.starboyzind.hazripro.data.model

enum class ThemeMode(val key: String) {
    PITCH_BLACK("pitch_black"),
    CRISP_WHITE("crisp_white"),
    DYNAMIC_COLOR("dynamic_color");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: PITCH_BLACK
    }
}

enum class AttendanceStatus(val key: String) {
    FULL_DAY("full_day"),
    HALF_DAY("half_day"),
    OVERTIME_ONLY("overtime_only"),
    FULL_DAY_OT("full_day_ot"),
    HALF_DAY_OT("half_day_ot"),
    LEAVE("leave");

    companion object {
        fun fromKey(key: String?): AttendanceStatus =
            entries.firstOrNull { it.key == key } ?: FULL_DAY
    }
}

enum class SalaryInputMode(val key: String) {
    DAILY("daily"),
    MONTHLY("monthly"),
    HOURLY("hourly");

    companion object {
        fun fromKey(key: String?): SalaryInputMode =
            entries.firstOrNull { it.key == key } ?: DAILY
    }
}
