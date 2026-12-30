package com.starboyzind.hazripro.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import com.starboyzind.hazripro.R
import com.starboyzind.hazripro.data.db.UserSettingsEntity
import com.starboyzind.hazripro.data.model.SalaryInputMode
import com.starboyzind.hazripro.domain.SalaryCalculator
import com.starboyzind.hazripro.security.SecureStorage
import com.starboyzind.hazripro.ui.components.LayeredContainer
import com.starboyzind.hazripro.ui.theme.LocalHazriColors

@Composable
fun SettingsScreen(
    settings: UserSettingsEntity,
    secureStorage: SecureStorage,
    isCheckingUpdate: Boolean,
    onUpdateSettings: ((UserSettingsEntity) -> UserSettingsEntity) -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenWelcome: () -> Unit,
    onOpenTerms: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalHazriColors.current

    var workerName by remember(settings.workerName) { mutableStateOf(settings.workerName) }
    var fullDayHoursText by remember(settings.fullDayHours) { mutableStateOf(settings.fullDayHours.toString()) }
    var halfDayHoursText by remember(settings.halfDayHours) { mutableStateOf(settings.halfDayHours.toString()) }
    var lunchDurText by remember(settings.lunchDurationMinutes) { mutableStateOf(settings.lunchDurationMinutes.toString()) }

    var monthlySalaryText by remember(settings.monthlySalary) { mutableStateOf(settings.monthlySalary.toString()) }
    var fullDayRateText by remember(settings.fullDayRate) { mutableStateOf(settings.fullDayRate.toString()) }
    var halfDayRateText by remember(settings.halfDayRate) { mutableStateOf(settings.halfDayRate.toString()) }
    var otHourlyRateText by remember(settings.otHourlyRate) { mutableStateOf(settings.otHourlyRate.toString()) }
    var otMultiplierText by remember(settings.otMultiplier) { mutableStateOf(settings.otMultiplier.toString()) }

    var showNotifRationale by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinDraft by remember { mutableStateOf("") }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun ensureNotifPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                showNotifRationale = true
            }
        }
    }

    val currentMode = SalaryInputMode.fromKey(settings.salaryInputMode)
    val currentLocale = AppCompatDelegate.getApplicationLocales().toLanguageTags()
    val isHindi = currentLocale.startsWith("hi")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.outerBackground)
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = colors.textPrimary)
            }
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Worker Profile
        LayeredContainer(backgroundColor = colors.nestedCard) {
            OutlinedTextField(
                value = workerName,
                onValueChange = {
                    workerName = it
                    onUpdateSettings { s -> s.copy(workerName = it) }
                },
                label = { Text(stringResource(R.string.worker_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Default Shift Timings
        LayeredContainer(backgroundColor = colors.nestedCard) {
            Text(
                text = stringResource(R.string.shift_timings),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            TimeRowButton(
                label = stringResource(R.string.in_time),
                minutes = settings.defaultInMinutes,
                onPick = { m -> onUpdateSettings { it.copy(defaultInMinutes = m) } }
            )
            TimeRowButton(
                label = stringResource(R.string.out_time),
                minutes = settings.defaultOutMinutes,
                onPick = { m -> onUpdateSettings { it.copy(defaultOutMinutes = m) } }
            )
            TimeRowButton(
                label = stringResource(R.string.lunch_time),
                minutes = settings.lunchTimeMinutes,
                onPick = { m -> onUpdateSettings { it.copy(lunchTimeMinutes = m) } }
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = lunchDurText,
                    onValueChange = {
                        lunchDurText = it
                        it.toIntOrNull()?.let { v -> onUpdateSettings { s -> s.copy(lunchDurationMinutes = v.coerceIn(0, 180)) } }
                    },
                    label = { Text(stringResource(R.string.lunch_duration)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = fullDayHoursText,
                    onValueChange = {
                        fullDayHoursText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateSettings { s -> s.copy(fullDayHours = v.coerceAtLeast(1.0)) } }
                    },
                    label = { Text(stringResource(R.string.full_day_hours)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = halfDayHoursText,
                    onValueChange = {
                        halfDayHoursText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateSettings { s -> s.copy(halfDayHours = v.coerceAtLeast(0.5)) } }
                    },
                    label = { Text(stringResource(R.string.half_day_hours)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Manual Typing System for Rates
        LayeredContainer(backgroundColor = colors.nestedCard) {
            Text(
                text = stringResource(R.string.salary_rates),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    SalaryInputMode.DAILY to R.string.mode_daily,
                    SalaryInputMode.MONTHLY to R.string.mode_monthly,
                    SalaryInputMode.HOURLY to R.string.mode_hourly
                ).forEach { (mode, res) ->
                    FilterChip(
                        selected = currentMode == mode,
                        onClick = { onUpdateSettings { it.copy(salaryInputMode = mode.key) } },
                        label = { Text(stringResource(res)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (currentMode == SalaryInputMode.MONTHLY) {
                OutlinedTextField(
                    value = monthlySalaryText,
                    onValueChange = {
                        monthlySalaryText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateSettings { s -> s.copy(monthlySalary = v.coerceAtLeast(0.0)) } }
                    },
                    label = { Text(stringResource(R.string.monthly_salary_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = fullDayRateText,
                    onValueChange = {
                        fullDayRateText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateSettings { s -> s.copy(fullDayRate = v.coerceAtLeast(0.0)) } }
                    },
                    label = { Text(stringResource(R.string.full_day_rate_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.auto_half_50), style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                Switch(
                    checked = settings.autoHalfDay50Percent,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(autoHalfDay50Percent = checked) } }
                )
            }

            if (!settings.autoHalfDay50Percent) {
                OutlinedTextField(
                    value = halfDayRateText,
                    onValueChange = {
                        halfDayRateText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateSettings { s -> s.copy(halfDayRate = v.coerceAtLeast(0.0)) } }
                    },
                    label = { Text(stringResource(R.string.half_day_rate_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.use_ot_multiplier), style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                Switch(
                    checked = settings.useOtMultiplier,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(useOtMultiplier = checked) } }
                )
            }

            if (settings.useOtMultiplier) {
                OutlinedTextField(
                    value = otMultiplierText,
                    onValueChange = {
                        otMultiplierText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateSettings { s -> s.copy(otMultiplier = v.coerceAtLeast(0.1)) } }
                    },
                    label = { Text(stringResource(R.string.ot_multiplier_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = otHourlyRateText,
                    onValueChange = {
                        otHourlyRateText = it
                        it.toDoubleOrNull()?.let { v -> onUpdateSettings { s -> s.copy(otHourlyRate = v.coerceAtLeast(0.0)) } }
                    },
                    label = { Text(stringResource(R.string.ot_hourly_rate_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Smart Reminders
        LayeredContainer(backgroundColor = colors.nestedCard) {
            Text(
                text = stringResource(R.string.reminders_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            ToggleRow(
                label = stringResource(R.string.lunch_reminder),
                checked = settings.lunchReminderEnabled,
                onCheckedChange = {
                    if (it) ensureNotifPermission()
                    onUpdateSettings { s -> s.copy(lunchReminderEnabled = it) }
                }
            )
            ToggleRow(
                label = stringResource(R.string.chhutti_reminder),
                checked = settings.chhuttiReminderEnabled,
                onCheckedChange = {
                    if (it) ensureNotifPermission()
                    onUpdateSettings { s -> s.copy(chhuttiReminderEnabled = it) }
                }
            )
            ToggleRow(
                label = stringResource(R.string.checkin_reminder),
                checked = settings.checkInReminderEnabled,
                onCheckedChange = {
                    if (it) ensureNotifPermission()
                    onUpdateSettings { s -> s.copy(checkInReminderEnabled = it) }
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Security & Language
        LayeredContainer(backgroundColor = colors.nestedCard) {
            Text(
                text = stringResource(R.string.security_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            ToggleRow(
                label = stringResource(R.string.app_lock_biometric),
                checked = settings.appLockEnabled,
                onCheckedChange = { enabled ->
                    onUpdateSettings { it.copy(appLockEnabled = enabled) }
                }
            )
            OutlinedButton(
                onClick = { showPinDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(stringResource(R.string.set_pin))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !isHindi,
                    onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en")) },
                    label = { Text("English") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = isHindi,
                    onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("hi")) },
                    label = { Text("हिन्दी") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = onCheckUpdates,
                enabled = !isCheckingUpdate,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isCheckingUpdate) {
                        stringResource(R.string.checking_updates)
                    } else {
                        "${stringResource(R.string.check_updates)} (v${com.starboyzind.hazripro.BuildConfig.VERSION_NAME})"
                    }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(onClick = onOpenWelcome, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.view_welcome))
            }
            TextButton(onClick = onOpenTerms, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.view_terms))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showNotifRationale) {
        AlertDialog(
            onDismissRequest = { showNotifRationale = false },
            title = { Text(stringResource(R.string.notif_rationale_title)) },
            text = { Text(stringResource(R.string.notif_rationale_body)) },
            confirmButton = {
                Button(onClick = {
                    showNotifRationale = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }) {
                    Text(stringResource(R.string.allow))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotifRationale = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(stringResource(R.string.set_pin)) },
            text = {
                OutlinedTextField(
                    value = pinDraft,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinDraft = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    enabled = pinDraft.length == 4,
                    onClick = {
                        secureStorage.setPin(pinDraft)
                        pinDraft = ""
                        showPinDialog = false
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun TimeRowButton(label: String, minutes: Int, onPick: (Int) -> Unit) {
    val context = LocalContext.current
    val colors = LocalHazriColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        OutlinedButton(onClick = {
            TimePickerDialog(context, { _, h, m ->
                onPick(h * 60 + m)
            }, minutes / 60, minutes % 60, true).show()
        }) {
            Icon(Icons.Default.AccessTime, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text(SalaryCalculator.formatTime(minutes))
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LocalHazriColors.current.textPrimary)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
