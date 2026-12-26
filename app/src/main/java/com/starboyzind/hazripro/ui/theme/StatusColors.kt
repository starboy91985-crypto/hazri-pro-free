package com.starboyzind.hazripro.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.starboyzind.hazripro.data.model.AttendanceStatus

/**
 * Smart color-coding with programmatic color blending for combined statuses.
 */
object StatusColors {
    val FullDay = Color(0xFF22C55E)      // Green
    val HalfDay = Color(0xFFF59E0B)      // Amber
    val Overtime = Color(0xFF3B82F6)     // Blue
    val Leave = Color(0xFFEF4444)        // Red

    // Programmatically blended combined status colors
    val FullDayPlusOt: Color = lerp(FullDay, Overtime, 0.50f)   // Green + Blue -> Teal
    val HalfDayPlusOt: Color = lerp(HalfDay, Overtime, 0.50f)   // Amber + Blue -> Slate-Teal

    fun colorFor(status: AttendanceStatus): Color = when (status) {
        AttendanceStatus.FULL_DAY -> FullDay
        AttendanceStatus.HALF_DAY -> HalfDay
        AttendanceStatus.OVERTIME_ONLY -> Overtime
        AttendanceStatus.FULL_DAY_OT -> FullDayPlusOt
        AttendanceStatus.HALF_DAY_OT -> HalfDayPlusOt
        AttendanceStatus.LEAVE -> Leave
    }
}
