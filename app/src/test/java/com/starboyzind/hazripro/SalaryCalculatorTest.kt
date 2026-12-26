package com.starboyzind.hazripro

import com.starboyzind.hazripro.data.db.UserSettingsEntity
import com.starboyzind.hazripro.data.model.AttendanceStatus
import com.starboyzind.hazripro.domain.SalaryCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SalaryCalculatorTest {

    @Test
    fun testStandardFullDayWithLunchDeduction() {
        val settings = UserSettingsEntity(
            fullDayHours = 8.0,
            halfDayHours = 4.0,
            fullDayRate = 800.0,
            lunchDurationMinutes = 60
        )
        val epoch = LocalDate.of(2026, 12, 10).toEpochDay()
        // 09:00 to 18:00 = 9h raw - 1h lunch = 8h worked -> FULL_DAY
        val res = SalaryCalculator.calculateDay(
            epochDay = epoch,
            inMinutes = 9 * 60,
            outMinutes = 18 * 60,
            lunchDeducted = true,
            lunchDurationMinutes = 60,
            manualStatus = null,
            settings = settings
        )
        assertEquals(480, res.workedMinutes)
        assertEquals(0, res.otMinutes)
        assertEquals(AttendanceStatus.FULL_DAY, res.status)
        assertEquals(800.0, res.totalPay, 0.01)
    }

    @Test
    fun testOvernightShiftWithOvertime() {
        val settings = UserSettingsEntity(
            fullDayHours = 8.0,
            halfDayHours = 4.0,
            fullDayRate = 800.0,
            otMultiplier = 1.5,
            useOtMultiplier = true
        )
        val epoch = LocalDate.of(2026, 12, 11).toEpochDay()
        // 22:00 to 08:00 = 10h raw, no lunch -> 8h full + 2h OT
        val res = SalaryCalculator.calculateDay(
            epochDay = epoch,
            inMinutes = 22 * 60,
            outMinutes = 8 * 60,
            lunchDeducted = false,
            lunchDurationMinutes = 60,
            manualStatus = null,
            settings = settings
        )
        assertEquals(600, res.workedMinutes)
        assertEquals(120, res.otMinutes)
        assertEquals(AttendanceStatus.FULL_DAY_OT, res.status)
        // Base = 800, OT hourly = (800/8)*1.5 = 150, 2h OT = 300, total = 1100
        assertEquals(800.0, res.basePay, 0.01)
        assertEquals(300.0, res.otPay, 0.01)
        assertEquals(1100.0, res.totalPay, 0.01)
    }
}
