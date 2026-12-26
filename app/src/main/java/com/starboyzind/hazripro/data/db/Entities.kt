package com.starboyzind.hazripro.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.starboyzind.hazripro.AppConfig
import com.starboyzind.hazripro.data.model.AttendanceStatus
import com.starboyzind.hazripro.data.model.SalaryInputMode
import com.starboyzind.hazripro.data.model.ThemeMode

@Entity(tableName = "attendance_records")
data class AttendanceEntity(
    @PrimaryKey
    val dateEpochDay: Long,
    val inTimeMinutes: Int, // 0..1439, -1 if leave/not applicable
    val outTimeMinutes: Int, // 0..1439, -1 if leave/not applicable
    val lunchDeducted: Boolean,
    val lunchMinutes: Int,
    val workedMinutes: Int,
    val otMinutes: Int,
    val status: String = AttendanceStatus.FULL_DAY.key,
    val isManualStatus: Boolean = false,
    val basePay: Double = 0.0,
    val otPay: Double = 0.0,
    val totalPay: Double = 0.0,
    val note: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "advances")
data class AdvanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateEpochDay: Long,
    val amount: Double,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val workerName: String = "Worker",
    val defaultInMinutes: Int = 9 * 60, // 09:00
    val defaultOutMinutes: Int = 18 * 60, // 18:00
    val lunchTimeMinutes: Int = 13 * 60, // 13:00
    val lunchDurationMinutes: Int = AppConfig.DEFAULT_LUNCH_MINUTES,
    val deductLunchByDefault: Boolean = true,
    val fullDayHours: Double = AppConfig.DEFAULT_FULL_DAY_HOURS,
    val halfDayHours: Double = AppConfig.DEFAULT_HALF_DAY_HOURS,
    val salaryInputMode: String = SalaryInputMode.DAILY.key,
    val monthlySalary: Double = 18000.0,
    val fullDayRate: Double = AppConfig.DEFAULT_FULL_DAY_RATE,
    val halfDayRate: Double = AppConfig.DEFAULT_FULL_DAY_RATE / 2.0,
    val autoHalfDay50Percent: Boolean = true,
    val otHourlyRate: Double = (AppConfig.DEFAULT_FULL_DAY_RATE / AppConfig.DEFAULT_FULL_DAY_HOURS) * AppConfig.DEFAULT_OT_MULTIPLIER,
    val otMultiplier: Double = AppConfig.DEFAULT_OT_MULTIPLIER,
    val useOtMultiplier: Boolean = true,
    val lunchReminderEnabled: Boolean = true,
    val chhuttiReminderEnabled: Boolean = true,
    val checkInReminderEnabled: Boolean = false,
    val themeMode: String = ThemeMode.PITCH_BLACK.key,
    val appLockEnabled: Boolean = false,
    val hideSalaryMode: Boolean = false
)
