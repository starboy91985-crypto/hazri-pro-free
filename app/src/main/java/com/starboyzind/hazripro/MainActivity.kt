package com.starboyzind.hazripro

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.starboyzind.hazripro.data.model.AttendanceStatus
import com.starboyzind.hazripro.data.model.ThemeMode
import com.starboyzind.hazripro.ui.MainViewModel
import com.starboyzind.hazripro.ui.screens.DashboardScreen
import com.starboyzind.hazripro.ui.screens.LoadingScreen
import com.starboyzind.hazripro.ui.screens.LockScreen
import com.starboyzind.hazripro.ui.screens.SettingsScreen
import com.starboyzind.hazripro.ui.screens.TermsScreen
import com.starboyzind.hazripro.ui.screens.WelcomeScreen
import com.starboyzind.hazripro.ui.sheets.AdvanceSheet
import com.starboyzind.hazripro.ui.sheets.DateDetailSheet
import com.starboyzind.hazripro.ui.sheets.ExportBackupSheet
import com.starboyzind.hazripro.ui.sheets.QuickEntrySheet
import com.starboyzind.hazripro.ui.sheets.UpdateDialog
import com.starboyzind.hazripro.ui.theme.HazriProTheme
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val createPdfLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            kotlinx.coroutines.MainScope().launch {
                contentResolver.openOutputStream(uri)?.use { out ->
                    viewModel.exportPdfToStream(out)
                }
                Toast.makeText(this@MainActivity, "PDF exported", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val createBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            kotlinx.coroutines.MainScope().launch {
                val payload = viewModel.exportEncryptedBackup()
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(this@MainActivity, "Encrypted backup saved", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val restoreBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            kotlinx.coroutines.MainScope().launch {
                val payload = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                val ok = if (payload != null) viewModel.restoreEncryptedBackup(payload) else false
                Toast.makeText(
                    this@MainActivity,
                    if (ok) "Backup restored" else "Invalid or corrupted backup",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Mandatory permanent FLAG_SECURE across MainActivity and all dialogs/sheets
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val currentMonth by viewModel.currentMonth.collectAsStateWithLifecycle()
            val monthRecords by viewModel.monthRecords.collectAsStateWithLifecycle()
            val monthAdvances by viewModel.monthAdvances.collectAsStateWithLifecycle()
            val summary by viewModel.monthlySummary.collectAsStateWithLifecycle()
            val welcomeSeen by viewModel.welcomeSeen.collectAsStateWithLifecycle()
            val termsAccepted by viewModel.termsAccepted.collectAsStateWithLifecycle()
            val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()
            val availableUpdate by viewModel.availableUpdate.collectAsStateWithLifecycle()
            val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsStateWithLifecycle()

            val scope = rememberCoroutineScope()

            var isSplashLoading by remember { mutableStateOf(true) }
            var showWelcomeFromSettings by remember { mutableStateOf(false) }
            var showSettings by remember { mutableStateOf(false) }
            var showTermsFromSettings by remember { mutableStateOf(false) }
            var quickEntryEpoch by remember { mutableStateOf<Long?>(null) }
            var detailEpoch by remember { mutableStateOf<Long?>(null) }
            var showAdvancesSheet by remember { mutableStateOf(false) }
            var showExportBackupSheet by remember { mutableStateOf(false) }
            var showUpdateDialog by remember { mutableStateOf(false) }

            HazriProTheme(themeMode = ThemeMode.fromKey(settings.themeMode)) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding()
                ) {
                    when {
                        isSplashLoading -> {
                            LoadingScreen(onFinished = { isSplashLoading = false })
                        }
                        !welcomeSeen || showWelcomeFromSettings -> {
                            WelcomeScreen(
                                onFinish = {
                                    viewModel.markWelcomeSeen()
                                    showWelcomeFromSettings = false
                                }
                            )
                        }
                        !termsAccepted -> {
                            TermsScreen(onAgree = { viewModel.acceptTerms() })
                        }
                        isLocked -> {
                            LockScreen(
                                secureStorage = viewModel.secureStorage,
                                onUnlocked = { viewModel.unlockApp() }
                            )
                        }
                        showTermsFromSettings -> {
                            TermsScreen(
                                onAgree = {},
                                isReadOnlyView = true,
                                onClose = { showTermsFromSettings = false }
                            )
                        }
                        showSettings -> {
                            SettingsScreen(
                                settings = settings,
                                secureStorage = viewModel.secureStorage,
                                isCheckingUpdate = isCheckingUpdate,
                                onUpdateSettings = viewModel::updateSettings,
                                onCheckUpdates = {
                                    viewModel.checkForUpdates { found ->
                                        if (found) {
                                            showUpdateDialog = true
                                        } else {
                                            Toast.makeText(
                                                this@MainActivity,
                                                getString(R.string.up_to_date),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                onOpenWelcome = { showWelcomeFromSettings = true },
                                onOpenTerms = { showTermsFromSettings = true },
                                onBack = { showSettings = false }
                            )
                        }
                        else -> {
                            DashboardScreen(
                                currentMonth = currentMonth,
                                settings = settings,
                                records = monthRecords,
                                summary = summary,
                                availableUpdate = availableUpdate,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onThemeChange = viewModel::setThemeMode,
                                onToggleHideSalary = viewModel::toggleHideSalary,
                                onOpenSettings = { showSettings = true },
                                onTapDate = { epoch -> quickEntryEpoch = epoch },
                                onLongPressDate = { epoch -> detailEpoch = epoch },
                                onOpenAdvances = { showAdvancesSheet = true },
                                onOpenExportBackup = { showExportBackupSheet = true },
                                onOpenUpdateDialog = { showUpdateDialog = true }
                            )
                        }
                    }

                    if (showUpdateDialog && availableUpdate != null) {
                        UpdateDialog(
                            updateInfo = availableUpdate!!,
                            onDismiss = { showUpdateDialog = false }
                        )
                    }

                    quickEntryEpoch?.let { epoch ->
                        QuickEntrySheet(
                            epochDay = epoch,
                            existing = monthRecords[epoch],
                            settings = settings,
                            onDismiss = { quickEntryEpoch = null },
                            onSave = { inMin, outMin, lunchDeducted, manualStatus, note ->
                                viewModel.saveAttendance(epoch, inMin, outMin, lunchDeducted, manualStatus, note)
                                quickEntryEpoch = null
                            },
                            onDelete = {
                                viewModel.deleteAttendance(epoch)
                                quickEntryEpoch = null
                            }
                        )
                    }

                    detailEpoch?.let { epoch ->
                        val rec = monthRecords[epoch]
                        DateDetailSheet(
                            epochDay = epoch,
                            record = rec,
                            onDismiss = { detailEpoch = null },
                            onEditFull = {
                                detailEpoch = null
                                quickEntryEpoch = epoch
                            },
                            onSaveNoteOnly = { newNote ->
                                if (rec != null) {
                                    viewModel.saveAttendance(
                                        epochDay = epoch,
                                        inMinutes = rec.inTimeMinutes,
                                        outMinutes = rec.outTimeMinutes,
                                        lunchDeducted = rec.lunchDeducted,
                                        manualStatus = if (rec.isManualStatus) {
                                            AttendanceStatus.fromKey(rec.status)
                                        } else null,
                                        note = newNote
                                    )
                                }
                            }
                        )
                    }

                    if (showAdvancesSheet) {
                        AdvanceSheet(
                            advances = monthAdvances,
                            onDismiss = { showAdvancesSheet = false },
                            onAdd = { amt, note ->
                                viewModel.addAdvance(LocalDate.now().toEpochDay(), amt, note)
                            },
                            onDelete = viewModel::deleteAdvance
                        )
                    }

                    if (showExportBackupSheet) {
                        ExportBackupSheet(
                            onDismiss = { showExportBackupSheet = false },
                            onSavePdfDevice = {
                                val fileName = "HazriPro_${currentMonth.year}_${"%02d".format(currentMonth.monthValue)}.pdf"
                                createPdfLauncher.launch(fileName)
                            },
                            onSharePdf = {
                                scope.launch {
                                    val file = viewModel.exportPdfToCache(this@MainActivity)
                                    val uri = FileProvider.getUriForFile(
                                        this@MainActivity,
                                        "${packageName}.fileprovider",
                                        file
                                    )
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    startActivity(Intent.createChooser(shareIntent, getString(R.string.share_pdf)))
                                }
                            },
                            onExportBackup = {
                                createBackupLauncher.launch("HazriPro_Backup.hazri")
                            },
                            onRestoreBackup = {
                                restoreBackupLauncher.launch(arrayOf("*/*"))
                            }
                        )
                    }
                }
            }
        }
    }
}
