package com.starboyzind.hazripro.ui.screens

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.starboyzind.hazripro.AppConfig
import com.starboyzind.hazripro.BuildConfig
import com.starboyzind.hazripro.R
import com.starboyzind.hazripro.data.db.AttendanceEntity
import com.starboyzind.hazripro.data.db.UserSettingsEntity
import com.starboyzind.hazripro.data.model.AttendanceStatus
import com.starboyzind.hazripro.data.model.ThemeMode
import com.starboyzind.hazripro.domain.MonthlySummary
import com.starboyzind.hazripro.domain.SalaryCalculator
import com.starboyzind.hazripro.ui.components.LayeredContainer
import com.starboyzind.hazripro.ui.theme.LocalHazriColors
import com.starboyzind.hazripro.ui.theme.StatusColors
import com.starboyzind.hazripro.update.AppUpdateInfo
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    currentMonth: YearMonth,
    settings: UserSettingsEntity,
    records: Map<Long, AttendanceEntity>,
    summary: MonthlySummary,
    availableUpdate: AppUpdateInfo?,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onToggleHideSalary: () -> Unit,
    onOpenSettings: () -> Unit,
    onTapDate: (Long) -> Unit,
    onLongPressDate: (Long) -> Unit,
    onOpenAdvances: () -> Unit,
    onOpenExportBackup: () -> Unit,
    onOpenUpdateDialog: () -> Unit
) {
    val colors = LocalHazriColors.current
    val hideSalary = settings.hideSalaryMode
    val activeTheme = ThemeMode.fromKey(settings.themeMode)

    var salaryExpanded by remember { mutableStateOf(false) }
    var quickDockExpanded by remember { mutableStateOf(true) }

    val currentLocale = AppCompatDelegate.getApplicationLocales().toLanguageTags()
    val isHindi = currentLocale.startsWith("hi")

    fun mask(amount: Double): String = if (hideSalary) "••••" else "₹${"%.2f".format(amount)}"

    val presentDays = summary.fullDayCount + summary.halfDayCount
    val avgDaily = if (presentDays > 0) summary.grossPay / presentDays else 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.outerBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = AppConfig.APP_NAME,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = StatusColors.FullDay.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusColors.FullDay,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = settings.workerName,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.nestedCard,
                    modifier = Modifier.clickable {
                        val nextTag = if (isHindi) "en" else "hi"
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(nextTag))
                    }
                ) {
                    Text(
                        text = if (isHindi) "EN" else "हिं",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                IconButton(onClick = onToggleHideSalary) {
                    Icon(
                        imageVector = if (hideSalary) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = stringResource(if (hideSalary) R.string.show_salary else R.string.hide_salary),
                        tint = colors.textPrimary
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.settings),
                        tint = colors.textPrimary
                    )
                }
            }
        }

        // In-App Update Banner when newer version exists
        if (availableUpdate != null) {
            Spacer(modifier = Modifier.height(6.dp))
            LayeredContainer(
                backgroundColor = StatusColors.FullDay.copy(alpha = 0.14f),
                borderColor = StatusColors.FullDay,
                cornerRadius = 14.dp,
                contentPadding = 10.dp,
                modifier = Modifier.clickable(onClick = onOpenUpdateDialog)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = StatusColors.FullDay)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${stringResource(R.string.update_available_title)}: v${availableUpdate.versionName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = stringResource(R.string.update_banner_tap),
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusColors.FullDay
                            )
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = StatusColors.FullDay)
                }
            }
        }

        // Live 3-Mode Theme Switcher Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                ThemeMode.PITCH_BLACK to R.string.theme_pitch_black,
                ThemeMode.CRISP_WHITE to R.string.theme_crisp_white,
                ThemeMode.DYNAMIC_COLOR to R.string.theme_dynamic
            ).forEach { (mode, labelRes) ->
                FilterChip(
                    selected = activeTheme == mode,
                    onClick = { onThemeChange(mode) },
                    label = { Text(stringResource(labelRes), style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // MAIN LAYERED MONTHLY DASHBOARD CONTAINER ("UI Inside UI")
        LayeredContainer(
            backgroundColor = colors.dashboardContainer,
            cornerRadius = 24.dp,
            contentPadding = 12.dp
        ) {
            // 1. NESTED LIVE SALARY & HOURS TILE
            LayeredContainer(
                backgroundColor = colors.nestedCard,
                cornerRadius = 18.dp,
                contentPadding = 14.dp,
                modifier = Modifier.clickable { salaryExpanded = !salaryExpanded }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.net_payable),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary
                        )
                        Text(
                            text = mask(summary.netPayable),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = StatusColors.FullDay
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${stringResource(R.string.worked_hours)}: ${SalaryCalculator.formatMinutesAsHours(summary.totalWorkedMinutes)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "${stringResource(R.string.ot_hours)}: ${SalaryCalculator.formatMinutesAsHours(summary.totalOtMinutes)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusColors.Overtime
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Stats Strip (Present, OT, Avg/Day)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatChip(stringResource(R.string.present_days), "$presentDays", StatusColors.FullDay, Modifier.weight(1f))
                    StatChip(stringResource(R.string.leaves), "${summary.leaveCount}", StatusColors.Leave, Modifier.weight(1f))
                    StatChip(stringResource(R.string.avg_daily), if (hideSalary) "••••" else "₹${"%.0f".format(avgDaily)}", StatusColors.Overtime, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(if (salaryExpanded) R.string.tap_to_collapse else R.string.tap_to_expand),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Icon(
                        imageVector = if (salaryExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(
                    visible = salaryExpanded,
                    enter = expandVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)),
                    exit = shrinkVertically()
                ) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        LayeredContainer(backgroundColor = colors.innerTile, cornerRadius = 14.dp, contentPadding = 10.dp) {
                            BreakdownRow(stringResource(R.string.full_day_pay) + " (${summary.fullDayCount})", mask(summary.fullDayPayTotal), StatusColors.FullDay)
                            BreakdownRow(stringResource(R.string.half_day_pay) + " (${summary.halfDayCount})", mask(summary.halfDayPayTotal), StatusColors.HalfDay)
                            BreakdownRow(stringResource(R.string.ot_pay), mask(summary.otPayTotal), StatusColors.Overtime)
                            BreakdownRow(stringResource(R.string.leaves), "${summary.leaveCount}", StatusColors.Leave)
                            BreakdownRow(stringResource(R.string.advances_udhaar), "-${mask(summary.totalAdvances)}", StatusColors.Leave)

                            // Proportional Earnings Bar
                            val totalEarnings = (summary.fullDayPayTotal + summary.halfDayPayTotal + summary.otPayTotal).coerceAtLeast(1.0)
                            val fullRatio = (summary.fullDayPayTotal / totalEarnings).toFloat().coerceIn(0f, 1f)
                            val halfRatio = (summary.halfDayPayTotal / totalEarnings).toFloat().coerceIn(0f, 1f)
                            val otRatio = (summary.otPayTotal / totalEarnings).toFloat().coerceIn(0f, 1f)
                            if (summary.grossPay > 0.0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                ) {
                                    if (fullRatio > 0f) Box(Modifier.weight(fullRatio).height(8.dp).background(StatusColors.FullDay))
                                    if (halfRatio > 0f) Box(Modifier.weight(halfRatio).height(8.dp).background(StatusColors.HalfDay))
                                    if (otRatio > 0f) Box(Modifier.weight(otRatio).height(8.dp).background(StatusColors.Overtime))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. NESTED INTERACTIVE CALENDAR MODULE
            LayeredContainer(
                backgroundColor = colors.nestedCard,
                cornerRadius = 18.dp,
                contentPadding = 12.dp
            ) {
                // Month Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPreviousMonth) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = colors.textPrimary)
                    }
                    Text(
                        text = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    IconButton(onClick = onNextMonth) {
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = colors.textPrimary)
                    }
                }

                // Weekday headers
                val daysOfWeek = listOf("M", "T", "W", "T", "F", "S", "S")
                Row(modifier = Modifier.fillMaxWidth()) {
                    daysOfWeek.forEach { d ->
                        Text(
                            text = d,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))

                // Calendar Grid
                val firstDay = currentMonth.atDay(1)
                val leadingEmpty = (firstDay.dayOfWeek.value - 1) // Monday = 0
                val totalDays = currentMonth.lengthOfMonth()
                val totalCells = leadingEmpty + totalDays
                val rows = (totalCells + 6) / 7
                val todayEpoch = LocalDate.now().toEpochDay()

                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (c in 0 until 7) {
                            val idx = r * 7 + c
                            val dayNum = idx - leadingEmpty + 1
                            if (dayNum in 1..totalDays) {
                                val date = currentMonth.atDay(dayNum)
                                val epoch = date.toEpochDay()
                                val rec = records[epoch]
                                val status = rec?.let { AttendanceStatus.fromKey(it.status) }
                                val cellColor = status?.let { StatusColors.colorFor(it).copy(alpha = 0.25f) }
                                    ?: colors.innerTile
                                val borderCol = when {
                                    status != null -> StatusColors.colorFor(status)
                                    epoch == todayEpoch -> colors.accentPrimary
                                    else -> colors.borderSubtle
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cellColor)
                                        .border(
                                            width = if (epoch == todayEpoch || status != null) 1.5.dp else 0.7.dp,
                                            color = borderCol,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .combinedClickable(
                                            onClick = { onTapDate(epoch) },
                                            onLongClick = { onLongPressDate(epoch) }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$dayNum",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (epoch == todayEpoch) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = colors.textPrimary
                                    )
                                    if (!rec?.note.isNullOrBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(colors.textPrimary)
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Compact Single + Mixed Color Legend
                LayeredContainer(backgroundColor = colors.innerTile, cornerRadius = 12.dp, contentPadding = 8.dp) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LegendDot(StatusColors.FullDay, stringResource(R.string.legend_full))
                        LegendDot(StatusColors.HalfDay, stringResource(R.string.legend_half))
                        LegendDot(StatusColors.Overtime, stringResource(R.string.legend_ot))
                        LegendDot(StatusColors.FullDayPlusOt, stringResource(R.string.legend_full_ot))
                        LegendDot(StatusColors.HalfDayPlusOt, stringResource(R.string.legend_half_ot))
                        LegendDot(StatusColors.Leave, stringResource(R.string.legend_leave))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.calendar_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. NESTED QUICK-ACTION DOCK (Spring Expand/Collapse)
            LayeredContainer(
                backgroundColor = colors.nestedCard,
                cornerRadius = 18.dp,
                contentPadding = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { quickDockExpanded = !quickDockExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.quick_actions),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Icon(
                        imageVector = if (quickDockExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = colors.textSecondary
                    )
                }

                AnimatedVisibility(
                    visible = quickDockExpanded,
                    enter = expandVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)),
                    exit = shrinkVertically()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionTile(
                            icon = Icons.Default.Today,
                            label = stringResource(R.string.log_today),
                            tint = StatusColors.FullDay,
                            modifier = Modifier.weight(1f),
                            onClick = { onTapDate(LocalDate.now().toEpochDay()) }
                        )
                        QuickActionTile(
                            icon = Icons.Default.AddCircleOutline,
                            label = stringResource(R.string.add_advance),
                            tint = StatusColors.HalfDay,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenAdvances
                        )
                        QuickActionTile(
                            icon = Icons.Default.PictureAsPdf,
                            label = stringResource(R.string.export_pdf),
                            tint = StatusColors.Overtime,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenExportBackup
                        )
                        QuickActionTile(
                            icon = Icons.Default.AccountBalanceWallet,
                            label = stringResource(R.string.encrypted_backup),
                            tint = StatusColors.FullDayPlusOt,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenExportBackup
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = LocalHazriColors.current.textSecondary)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalHazriColors.current.textPrimary)
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalHazriColors.current
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = colors.innerTile
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textPrimary,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, tint: Color, modifier: Modifier = Modifier) {
    val colors = LocalHazriColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = colors.innerTile
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = tint, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, maxLines = 1)
        }
    }
}
