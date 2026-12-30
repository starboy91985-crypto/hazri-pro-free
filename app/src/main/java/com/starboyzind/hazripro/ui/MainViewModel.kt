package com.starboyzind.hazripro.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.starboyzind.hazripro.data.BackupManager
import com.starboyzind.hazripro.data.db.AdvanceEntity
import com.starboyzind.hazripro.data.db.AttendanceEntity
import com.starboyzind.hazripro.data.db.HazriDatabase
import com.starboyzind.hazripro.data.db.UserSettingsEntity
import com.starboyzind.hazripro.data.model.AttendanceStatus
import com.starboyzind.hazripro.data.model.ThemeMode
import com.starboyzind.hazripro.domain.MonthlySummary
import com.starboyzind.hazripro.domain.SalaryCalculator
import com.starboyzind.hazripro.notifications.ReminderScheduler
import com.starboyzind.hazripro.pdf.PdfExporter
import com.starboyzind.hazripro.security.SecureStorage
import com.starboyzind.hazripro.update.AppUpdateInfo
import com.starboyzind.hazripro.update.UpdateManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.OutputStream
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = HazriDatabase.getInstance(application)
    val secureStorage = SecureStorage(application)

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    val settings: StateFlow<UserSettingsEntity> = db.settingsDao().observeSettings()
        .map { it ?: UserSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettingsEntity())

    val monthRecords: StateFlow<Map<Long, AttendanceEntity>> = _currentMonth
        .flatMapLatest { ym ->
            val start = ym.atDay(1).toEpochDay()
            val end = ym.atEndOfMonth().toEpochDay()
            db.attendanceDao().observeRange(start, end)
        }
        .map { list -> list.associateBy { it.dateEpochDay } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val monthAdvances: StateFlow<List<AdvanceEntity>> = _currentMonth
        .flatMapLatest { ym ->
            val start = ym.atDay(1).toEpochDay()
            val end = ym.atEndOfMonth().toEpochDay()
            db.advanceDao().observeRange(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlySummary: StateFlow<MonthlySummary> = combine(monthRecords, monthAdvances) { recs, advs ->
        SalaryCalculator.summarizeMonth(recs.values.toList(), advs)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MonthlySummary())

    private val _welcomeSeen = MutableStateFlow(secureStorage.isWelcomeSeen())
    val welcomeSeen: StateFlow<Boolean> = _welcomeSeen.asStateFlow()

    private val _termsAccepted = MutableStateFlow(secureStorage.isTermsAccepted())
    val termsAccepted: StateFlow<Boolean> = _termsAccepted.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
    val availableUpdate: StateFlow<AppUpdateInfo?> = _availableUpdate.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = db.settingsDao().getSettings()
            if (existing == null) {
                val defaults = UserSettingsEntity()
                db.settingsDao().upsert(defaults)
                ReminderScheduler.scheduleAll(getApplication(), defaults)
            } else if (existing.appLockEnabled) {
                _isLocked.value = true
            }
        }
        checkForUpdates()
    }

    fun markWelcomeSeen() {
        secureStorage.setWelcomeSeen(true)
        _welcomeSeen.value = true
    }

    fun checkForUpdates(onResult: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val info = UpdateManager.checkForUpdate()
            _availableUpdate.value = info
            _isCheckingUpdate.value = false
            onResult?.invoke(info != null)
        }
    }

    fun dismissUpdate() {
        _availableUpdate.value = null
    }

    fun acceptTerms() {
        secureStorage.setTermsAccepted(true)
        _termsAccepted.value = true
    }

    fun unlockApp() {
        _isLocked.value = false
    }

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun setThemeMode(mode: ThemeMode) {
        updateSettings { it.copy(themeMode = mode.key) }
    }

    fun toggleHideSalary() {
        updateSettings { it.copy(hideSalaryMode = !it.hideSalaryMode) }
    }

    fun updateSettings(transform: (UserSettingsEntity) -> UserSettingsEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = db.settingsDao().getSettings() ?: UserSettingsEntity()
            val updated = transform(current)
            db.settingsDao().upsert(updated)
            ReminderScheduler.scheduleAll(getApplication(), updated)
        }
    }

    fun saveAttendance(
        epochDay: Long,
        inMinutes: Int,
        outMinutes: Int,
        lunchDeducted: Boolean,
        manualStatus: AttendanceStatus?,
        note: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentSettings = db.settingsDao().getSettings() ?: UserSettingsEntity()
            val calc = SalaryCalculator.calculateDay(
                epochDay = epochDay,
                inMinutes = inMinutes,
                outMinutes = outMinutes,
                lunchDeducted = lunchDeducted,
                lunchDurationMinutes = currentSettings.lunchDurationMinutes,
                manualStatus = manualStatus,
                settings = currentSettings
            )
            val entity = AttendanceEntity(
                dateEpochDay = epochDay,
                inTimeMinutes = if (calc.status == AttendanceStatus.LEAVE) -1 else inMinutes,
                outTimeMinutes = if (calc.status == AttendanceStatus.LEAVE) -1 else outMinutes,
                lunchDeducted = lunchDeducted,
                lunchMinutes = if (lunchDeducted) currentSettings.lunchDurationMinutes else 0,
                workedMinutes = calc.workedMinutes,
                otMinutes = calc.otMinutes,
                status = calc.status.key,
                isManualStatus = manualStatus != null,
                basePay = calc.basePay,
                otPay = calc.otPay,
                totalPay = calc.totalPay,
                note = note.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
            db.attendanceDao().upsert(entity)
        }
    }

    fun deleteAttendance(epochDay: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            db.attendanceDao().deleteByDate(epochDay)
        }
    }

    fun addAdvance(epochDay: Long, amount: Double, note: String) {
        if (amount <= 0.0) return
        viewModelScope.launch(Dispatchers.IO) {
            db.advanceDao().insert(
                AdvanceEntity(
                    dateEpochDay = epochDay,
                    amount = amount,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteAdvance(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            db.advanceDao().deleteById(id)
        }
    }

    suspend fun exportPdfToStream(outputStream: OutputStream) = withContext(Dispatchers.IO) {
        val ym = _currentMonth.value
        val recs = monthRecords.value.values.sortedBy { it.dateEpochDay }
        val summary = monthlySummary.value
        val name = settings.value.workerName.ifBlank { "Worker" }
        PdfExporter.exportToStream(outputStream, ym, name, recs, summary)
    }

    suspend fun exportPdfToCache(context: Context): File = withContext(Dispatchers.IO) {
        val ym = _currentMonth.value
        val recs = monthRecords.value.values.sortedBy { it.dateEpochDay }
        val summary = monthlySummary.value
        val name = settings.value.workerName.ifBlank { "Worker" }
        PdfExporter.exportToCacheFile(context, ym, name, recs, summary)
    }

    suspend fun exportEncryptedBackup(): String = withContext(Dispatchers.IO) {
        BackupManager.exportEncryptedBackup(db, secureStorage)
    }

    suspend fun restoreEncryptedBackup(payload: String): Boolean = withContext(Dispatchers.IO) {
        BackupManager.restoreEncryptedBackup(payload, db, secureStorage)
    }
}
