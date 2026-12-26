package com.starboyzind.hazripro.ui.sheets

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.starboyzind.hazripro.AppConfig
import com.starboyzind.hazripro.R
import com.starboyzind.hazripro.data.db.AdvanceEntity
import com.starboyzind.hazripro.data.db.AttendanceEntity
import com.starboyzind.hazripro.data.db.UserSettingsEntity
import com.starboyzind.hazripro.data.model.AttendanceStatus
import com.starboyzind.hazripro.domain.SalaryCalculator
import com.starboyzind.hazripro.ui.components.LayeredContainer
import com.starboyzind.hazripro.ui.theme.LocalHazriColors
import com.starboyzind.hazripro.ui.theme.StatusColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickEntrySheet(
    epochDay: Long,
    existing: AttendanceEntity?,
    settings: UserSettingsEntity,
    onDismiss: () -> Unit,
    onSave: (inMin: Int, outMin: Int, lunchDeducted: Boolean, manualStatus: AttendanceStatus?, note: String) -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalHazriColors.current
    val date = LocalDate.ofEpochDay(epochDay)
    val dateLabel = date.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.getDefault()))

    var inText by remember {
        mutableStateOf(
            SalaryCalculator.formatTime(
                existing?.inTimeMinutes?.takeIf { it >= 0 } ?: settings.defaultInMinutes
            )
        )
    }
    var outText by remember {
        mutableStateOf(
            SalaryCalculator.formatTime(
                existing?.outTimeMinutes?.takeIf { it >= 0 } ?: settings.defaultOutMinutes
            )
        )
    }
    var lunchDeducted by remember {
        mutableStateOf(existing?.lunchDeducted ?: settings.deductLunchByDefault)
    }
    var manualStatus by remember {
        mutableStateOf(
            if (existing?.isManualStatus == true) AttendanceStatus.fromKey(existing.status) else null
        )
    }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    val parsedIn = SalaryCalculator.parseTime(inText) ?: settings.defaultInMinutes
    val parsedOut = SalaryCalculator.parseTime(outText) ?: settings.defaultOutMinutes

    val livePreview = SalaryCalculator.calculateDay(
        epochDay = epochDay,
        inMinutes = parsedIn,
        outMinutes = parsedOut,
        lunchDeducted = lunchDeducted,
        lunchDurationMinutes = settings.lunchDurationMinutes,
        manualStatus = manualStatus,
        settings = settings
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.dashboardContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                if (existing != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = StatusColors.Leave)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Nested Time Input Card
            LayeredContainer(backgroundColor = colors.nestedCard) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inText,
                        onValueChange = { inText = it },
                        label = { Text(stringResource(R.string.in_time)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        trailingIcon = {
                            IconButton(onClick = {
                                val h = parsedIn / 60
                                val m = parsedIn % 60
                                TimePickerDialog(context, { _, selH, selM ->
                                    inText = "%02d:%02d".format(selH, selM)
                                }, h, m, true).show()
                            }) {
                                Icon(Icons.Default.AccessTime, contentDescription = stringResource(R.string.pick_time))
                            }
                        }
                    )
                    OutlinedTextField(
                        value = outText,
                        onValueChange = { outText = it },
                        label = { Text(stringResource(R.string.out_time)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        trailingIcon = {
                            IconButton(onClick = {
                                val h = parsedOut / 60
                                val m = parsedOut % 60
                                TimePickerDialog(context, { _, selH, selM ->
                                    outText = "%02d:%02d".format(selH, selM)
                                }, h, m, true).show()
                            }) {
                                Icon(Icons.Default.AccessTime, contentDescription = stringResource(R.string.pick_time))
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.overnight_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.deduct_lunch)} (${settings.lunchDurationMinutes}m)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                    Switch(checked = lunchDeducted, onCheckedChange = { lunchDeducted = it })
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Nested Status Chips
            LayeredContainer(backgroundColor = colors.nestedCard) {
                Text(
                    text = stringResource(R.string.status_mode),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = manualStatus == null,
                        onClick = { manualStatus = null },
                        label = { Text(stringResource(R.string.status_auto)) }
                    )
                    val chipItems = listOf(
                        AttendanceStatus.FULL_DAY to R.string.legend_full,
                        AttendanceStatus.HALF_DAY to R.string.legend_half,
                        AttendanceStatus.OVERTIME_ONLY to R.string.legend_ot,
                        AttendanceStatus.FULL_DAY_OT to R.string.legend_full_ot,
                        AttendanceStatus.HALF_DAY_OT to R.string.legend_half_ot,
                        AttendanceStatus.LEAVE to R.string.legend_leave
                    )
                    for ((statusEnum, labelRes) in chipItems) {
                        FilterChip(
                            selected = manualStatus == statusEnum,
                            onClick = { manualStatus = statusEnum },
                            label = { Text(stringResource(labelRes)) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(StatusColors.colorFor(statusEnum))
                                )
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live Calculation Preview Tile
            LayeredContainer(backgroundColor = colors.innerTile) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${stringResource(R.string.worked_hours)}: ${SalaryCalculator.formatMinutesAsHours(livePreview.workedMinutes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${stringResource(R.string.ot_hours)}: ${SalaryCalculator.formatMinutesAsHours(livePreview.otMinutes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusColors.Overtime
                    )
                    Text(
                        text = "₹${"%.2f".format(livePreview.totalPay)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = StatusColors.FullDay
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.note_label)) },
                placeholder = { Text(stringResource(R.string.note_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    onSave(parsedIn, parsedOut, lunchDeducted, manualStatus, note)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.save))
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateDetailSheet(
    epochDay: Long,
    record: AttendanceEntity?,
    onDismiss: () -> Unit,
    onEditFull: () -> Unit,
    onSaveNoteOnly: (String) -> Unit
) {
    val colors = LocalHazriColors.current
    val date = LocalDate.ofEpochDay(epochDay)
    val dateLabel = date.format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.getDefault()))
    var isEditingNote by remember { mutableStateOf(false) }
    var noteDraft by remember(record) { mutableStateOf(record?.note ?: "") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.dashboardContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.date_details),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
                OutlinedButton(onClick = onEditFull) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.edit))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (record != null) {
                val status = AttendanceStatus.fromKey(record.status)
                LayeredContainer(backgroundColor = colors.nestedCard) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(StatusColors.colorFor(status))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${SalaryCalculator.formatTime(record.inTimeMinutes)} → ${SalaryCalculator.formatTime(record.outTimeMinutes)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                        Text(
                            text = "${SalaryCalculator.formatMinutesAsHours(record.workedMinutes)} (${SalaryCalculator.formatMinutesAsHours(record.otMinutes)} OT)",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LayeredContainer(backgroundColor = colors.innerTile, contentPadding = 10.dp) {
                        Text(
                            text = stringResource(R.string.day_pay_breakdown),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${stringResource(R.string.base_pay)}: ₹${"%.2f".format(record.basePay)}", style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                            Text("${stringResource(R.string.ot_pay)}: ₹${"%.2f".format(record.otPay)}", style = MaterialTheme.typography.bodySmall, color = StatusColors.Overtime)
                            Text("₹${"%.2f".format(record.totalPay)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = StatusColors.FullDay)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Nested Note Viewer & Instant Editor
            LayeredContainer(backgroundColor = colors.nestedCard) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.note_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    if (record != null && !isEditingNote) {
                        TextButton(onClick = { isEditingNote = true }) {
                            Text(stringResource(R.string.edit))
                        }
                    }
                }
                if (isEditingNote && record != null) {
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { isEditingNote = false }) {
                            Text(stringResource(R.string.cancel))
                        }
                        Button(onClick = {
                            onSaveNoteOnly(noteDraft)
                            isEditingNote = false
                        }) {
                            Text(stringResource(R.string.save))
                        }
                    }
                } else {
                    Text(
                        text = record?.note?.ifBlank { stringResource(R.string.no_note) }
                            ?: stringResource(R.string.no_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvanceSheet(
    advances: List<AdvanceEntity>,
    onDismiss: () -> Unit,
    onAdd: (Double, String) -> Unit,
    onDelete: (Long) -> Unit
) {
    val colors = LocalHazriColors.current
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.dashboardContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.advances_udhaar),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            LayeredContainer(backgroundColor = colors.nestedCard) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(stringResource(R.string.advance_amount)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(stringResource(R.string.advance_note)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull()
                        if (amt != null && amt > 0) {
                            onAdd(amt, noteText)
                            amountText = ""
                            noteText = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.add))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (advances.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_advances),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            } else {
                for (adv in advances) {
                    val d = LocalDate.ofEpochDay(adv.dateEpochDay)
                        .format(DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault()))
                    LayeredContainer(
                        backgroundColor = colors.nestedCard,
                        contentPadding = 10.dp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("₹${"%.2f".format(adv.amount)}", fontWeight = FontWeight.Bold, color = StatusColors.Leave)
                                Text("$d • ${adv.note.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                            IconButton(onClick = { onDelete(adv.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = colors.textSecondary)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportBackupSheet(
    onDismiss: () -> Unit,
    onSavePdfDevice: () -> Unit,
    onSharePdf: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit
) {
    val colors = LocalHazriColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.dashboardContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            LayeredContainer(backgroundColor = colors.nestedCard) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = StatusColors.FullDay
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.export_pdf),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSavePdfDevice,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.save_pdf_device), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSharePdf,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.share_pdf), maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportBackup,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.encrypted_backup), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRestoreBackup,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.restore_backup), maxLines = 1)
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
        }
    }
}
