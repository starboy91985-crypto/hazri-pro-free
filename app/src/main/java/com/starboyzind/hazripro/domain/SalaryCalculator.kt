package com.starboyzind.hazripro.domain

import com.starboyzind.hazripro.data.db.AdvanceEntity
import com.starboyzind.hazripro.data.db.AttendanceEntity
import com.starboyzind.hazripro.data.db.UserSettingsEntity
import com.starboyzind.hazripro.data.model.AttendanceStatus
import com.starboyzind.hazripro.data.model.SalaryInputMode
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

data class DailyCalculationResult(
    val workedMinutes: Int,
    val otMinutes: Int,
    val status: AttendanceStatus,
    val basePay: Double,
    val otPay: Double,
    val totalPay: Double
)

data class MonthlySummary(
    val fullDayCount: Int = 0,
    val halfDayCount: Int = 0,
    val otDayCount: Int = 0,
    val leaveCount: Int = 0,
    val totalWorkedMinutes: Int = 0,
    val totalOtMinutes: Int = 0,
    val fullDayPayTotal: Double = 0.0,
    val halfDayPayTotal: Double = 0.0,
    val otPayTotal: Double = 0.0,
    val grossPay: Double = 0.0,
    val totalAdvances: Double = 0.0,
    val netPayable: Double = 0.0
)

object SalaryCalculator {

    fun calculateRawMinutes(inMinutes: Int, outMinutes: Int): Int {
        if (inMinutes < 0 || outMinutes < 0) return 0
        return if (outMinutes >= inMinutes) {
            outMinutes - inMinutes
        } else {
            // Overnight shift support (e.g., 22:00 to 06:00)
            (1440 - inMinutes) + outMinutes
        }
    }

    fun effectiveFullDayRate(settings: UserSettingsEntity, yearMonth: YearMonth): Double {
        return when (SalaryInputMode.fromKey(settings.salaryInputMode)) {
            SalaryInputMode.MONTHLY -> {
                val days = yearMonth.lengthOfMonth().coerceAtLeast(1)
                settings.monthlySalary / days
            }
            SalaryInputMode.DAILY -> settings.fullDayRate
            SalaryInputMode.HOURLY -> {
                val baseHourly = if (settings.fullDayHours > 0) {
                    settings.fullDayRate / settings.fullDayHours
                } else settings.fullDayRate
                baseHourly * settings.fullDayHours
            }
        }
    }

    fun effectiveHalfDayRate(settings: UserSettingsEntity, fullDayRate: Double): Double {
        return if (settings.autoHalfDay50Percent) {
            fullDayRate * 0.5
        } else {
            settings.halfDayRate
        }
    }

    fun effectiveOtHourlyRate(settings: UserSettingsEntity, fullDayRate: Double): Double {
        return if (settings.useOtMultiplier) {
            val hourly = if (settings.fullDayHours > 0.0) {
                fullDayRate / settings.fullDayHours
            } else 0.0
            hourly * settings.otMultiplier
        } else {
            settings.otHourlyRate
        }
    }

    fun calculateDay(
        epochDay: Long,
        inMinutes: Int,
        outMinutes: Int,
        lunchDeducted: Boolean,
        lunchDurationMinutes: Int,
        manualStatus: AttendanceStatus?,
        settings: UserSettingsEntity
    ): DailyCalculationResult {
        val date = LocalDate.ofEpochDay(epochDay)
        val ym = YearMonth.from(date)

        if (manualStatus == AttendanceStatus.LEAVE) {
            return DailyCalculationResult(
                workedMinutes = 0,
                otMinutes = 0,
                status = AttendanceStatus.LEAVE,
                basePay = 0.0,
                otPay = 0.0,
                totalPay = 0.0
            )
        }

        val raw = calculateRawMinutes(inMinutes, outMinutes)
        val worked = if (lunchDeducted && raw > lunchDurationMinutes) {
            raw - lunchDurationMinutes
        } else {
            raw
        }.coerceAtLeast(0)

        val fullThreshold = (settings.fullDayHours * 60.0).roundToInt().coerceAtLeast(60)
        val halfThreshold = (settings.halfDayHours * 60.0).roundToInt().coerceAtLeast(30)

        val resolvedStatus: AttendanceStatus
        val otMinutes: Int

        if (manualStatus == null) {
            when {
                worked >= fullThreshold -> {
                    val extra = worked - fullThreshold
                    if (extra >= 15) {
                        resolvedStatus = AttendanceStatus.FULL_DAY_OT
                        otMinutes = extra
                    } else {
                        resolvedStatus = AttendanceStatus.FULL_DAY
                        otMinutes = 0
                    }
                }
                worked >= halfThreshold -> {
                    resolvedStatus = AttendanceStatus.HALF_DAY
                    otMinutes = 0
                }
                worked > 0 -> {
                    resolvedStatus = AttendanceStatus.OVERTIME_ONLY
                    otMinutes = worked
                }
                else -> {
                    resolvedStatus = AttendanceStatus.LEAVE
                    otMinutes = 0
                }
            }
        } else {
            resolvedStatus = manualStatus
            otMinutes = when (manualStatus) {
                AttendanceStatus.FULL_DAY -> 0
                AttendanceStatus.FULL_DAY_OT -> (worked - fullThreshold).coerceAtLeast(0)
                AttendanceStatus.HALF_DAY -> 0
                AttendanceStatus.HALF_DAY_OT -> (worked - halfThreshold).coerceAtLeast(0)
                AttendanceStatus.OVERTIME_ONLY -> worked
                AttendanceStatus.LEAVE -> 0
            }
        }

        val fullRate = effectiveFullDayRate(settings, ym)
        val halfRate = effectiveHalfDayRate(settings, fullRate)
        val otRate = effectiveOtHourlyRate(settings, fullRate)

        val basePay = when (resolvedStatus) {
            AttendanceStatus.FULL_DAY, AttendanceStatus.FULL_DAY_OT -> fullRate
            AttendanceStatus.HALF_DAY, AttendanceStatus.HALF_DAY_OT -> halfRate
            AttendanceStatus.OVERTIME_ONLY, AttendanceStatus.LEAVE -> 0.0
        }

        val otPay = (otMinutes / 60.0) * otRate
        val totalPay = basePay + otPay

        return DailyCalculationResult(
            workedMinutes = worked,
            otMinutes = otMinutes,
            status = resolvedStatus,
            basePay = round2(basePay),
            otPay = round2(otPay),
            totalPay = round2(totalPay)
        )
    }

    fun summarizeMonth(
        records: List<AttendanceEntity>,
        advances: List<AdvanceEntity>
    ): MonthlySummary {
        var fullCount = 0
        var halfCount = 0
        var otDayCount = 0
        var leaveCount = 0
        var totalWorked = 0
        var totalOt = 0
        var fullPay = 0.0
        var halfPay = 0.0
        var otPay = 0.0

        for (r in records) {
            val st = AttendanceStatus.fromKey(r.status)
            totalWorked += r.workedMinutes
            totalOt += r.otMinutes
            otPay += r.otPay

            when (st) {
                AttendanceStatus.FULL_DAY -> {
                    fullCount++
                    fullPay += r.basePay
                }
                AttendanceStatus.FULL_DAY_OT -> {
                    fullCount++
                    otDayCount++
                    fullPay += r.basePay
                }
                AttendanceStatus.HALF_DAY -> {
                    halfCount++
                    halfPay += r.basePay
                }
                AttendanceStatus.HALF_DAY_OT -> {
                    halfCount++
                    otDayCount++
                    halfPay += r.basePay
                }
                AttendanceStatus.OVERTIME_ONLY -> {
                    otDayCount++
                }
                AttendanceStatus.LEAVE -> {
                    leaveCount++
                }
            }
        }

        val gross = fullPay + halfPay + otPay
        val advTotal = advances.sumOf { it.amount }
        val net = gross - advTotal

        return MonthlySummary(
            fullDayCount = fullCount,
            halfDayCount = halfCount,
            otDayCount = otDayCount,
            leaveCount = leaveCount,
            totalWorkedMinutes = totalWorked,
            totalOtMinutes = totalOt,
            fullDayPayTotal = round2(fullPay),
            halfDayPayTotal = round2(halfPay),
            otPayTotal = round2(otPay),
            grossPay = round2(gross),
            totalAdvances = round2(advTotal),
            netPayable = round2(net)
        )
    }

    fun formatMinutesAsHours(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return if (m == 0) "${h}h" else "${h}h ${m}m"
    }

    fun formatTime(minutesOfDay: Int): String {
        if (minutesOfDay < 0) return "--:--"
        val norm = ((minutesOfDay % 1440) + 1440) % 1440
        val h = norm / 60
        val m = norm % 60
        return "%02d:%02d".format(h, m)
    }

    fun parseTime(text: String): Int? {
        val cleaned = text.trim()
        val parts = cleaned.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    private fun round2(value: Double): Double =
        Math.round(value * 100.0) / 100.0
}
