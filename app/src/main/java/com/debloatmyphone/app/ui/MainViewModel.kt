package com.debloatmyphone.app.ui

import android.app.Application
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.debloatmyphone.app.core.PrivilegeManager
import com.debloatmyphone.app.core.S
import com.debloatmyphone.app.core.SettingsStore
import com.debloatmyphone.app.engine.BloatwareEngine
import com.debloatmyphone.app.engine.FirmwareInspector
import com.debloatmyphone.app.engine.JunkCleanerEngine
import com.debloatmyphone.app.engine.NativeCompilerEngine
import com.debloatmyphone.app.engine.PerformanceTunerEngine
import com.debloatmyphone.app.engine.ReportEngine
import com.debloatmyphone.app.model.AppLanguage
import com.debloatmyphone.app.model.CompileMode
import com.debloatmyphone.app.model.CompileProgress
import com.debloatmyphone.app.model.CompileScope
import com.debloatmyphone.app.model.FirmwareInfo
import com.debloatmyphone.app.model.InstalledAppItem
import com.debloatmyphone.app.model.JunkCategory
import com.debloatmyphone.app.model.JunkScanItem
import com.debloatmyphone.app.model.PrivilegeMode
import com.debloatmyphone.app.model.SnapshotMetrics
import com.debloatmyphone.app.model.ThemeMode
import com.debloatmyphone.app.model.TuneProfile
import com.debloatmyphone.app.model.TunerState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val privilegeManager = PrivilegeManager(application)
    private val settingsStore = SettingsStore(application)
    private val firmwareInspector = FirmwareInspector(application, privilegeManager)
    private val bloatwareEngine = BloatwareEngine(application, privilegeManager)
    private val junkCleanerEngine = JunkCleanerEngine(privilegeManager)
    private val tunerEngine = PerformanceTunerEngine(privilegeManager)
    private val compilerEngine = NativeCompilerEngine(privilegeManager)
    val reportEngine = ReportEngine()

    private val _language = MutableStateFlow(settingsStore.language)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow(settingsStore.themeMode)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _expertRootMode = MutableStateFlow(settingsStore.expertRootMode)
    val expertRootMode: StateFlow<Boolean> = _expertRootMode.asStateFlow()

    private val _firmware = MutableStateFlow(FirmwareInfo())
    val firmware: StateFlow<FirmwareInfo> = _firmware.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    private val _junkItems = MutableStateFlow<List<JunkScanItem>>(emptyList())
    val junkItems: StateFlow<List<JunkScanItem>> = _junkItems.asStateFlow()

    private val _tunerState = MutableStateFlow(TunerState())
    val tunerState: StateFlow<TunerState> = _tunerState.asStateFlow()

    private val _compileProgress = MutableStateFlow(CompileProgress())
    val compileProgress: StateFlow<CompileProgress> = _compileProgress.asStateFlow()

    private val _baselineSnapshot = MutableStateFlow(settingsStore.loadBaseline())
    val baselineSnapshot: StateFlow<SnapshotMetrics?> = _baselineSnapshot.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private var compileJob: Job? = null

    init {
        privilegeManager.restoreLogs(settingsStore.loadLogs())
        viewModelScope.launch {
            privilegeManager.commandLogs.collectLatest { logs ->
                settingsStore.saveLogs(logs)
            }
        }
        refreshAll()
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        settingsStore.language = lang
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        settingsStore.themeMode = mode
    }

    fun setExpertRootMode(enabled: Boolean) {
        _expertRootMode.value = enabled
        settingsStore.expertRootMode = enabled
        refreshCleanerAndTuner()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _isBusy.value = true
            privilegeManager.refreshCapabilities()
            val filters = if (privilegeManager.activeMode.value != PrivilegeMode.LIMITED) {
                compilerEngine.readCompileFilters()
            } else {
                emptyMap()
            }
            val apps = bloatwareEngine.scanInstalledPackages(filters)
            _installedApps.value = apps

            val activeBloatCount = apps.count {
                (it.catalogEntry != null && it.catalogEntry.riskLevel != com.debloatmyphone.app.model.RiskLevel.DANGER && it.isEnabled) ||
                    (it.heuristicReasonTh != null && it.isEnabled)
            }
            val compiledRatio = if (apps.isNotEmpty() && filters.isNotEmpty()) {
                apps.count { it.compileFilter == "speed" || it.compileFilter == "everything" || it.compileFilter == "speed-profile" }
                    .toFloat() / apps.size.toFloat()
            } else {
                0.5f
            }

            val fw = firmwareInspector.inspect(activeBloatCount, compiledRatio)
            _firmware.value = fw

            if (_baselineSnapshot.value == null) {
                val initial = buildCurrentSnapshot(fw, apps, _tunerState.value.activeProfile)
                _baselineSnapshot.value = initial
                settingsStore.saveBaseline(initial)
            }

            _tunerState.value = tunerEngine.readCurrentState(
                hasRoot = privilegeManager.hasRoot.value,
                expertRootMode = _expertRootMode.value
            )
            _junkItems.value = junkCleanerEngine.scanJunk(
                hasStoragePermission = hasAllFilesPermission(),
                hasRoot = privilegeManager.hasRoot.value,
                expertRootMode = _expertRootMode.value
            )
            _isBusy.value = false
        }
    }

    fun refreshCleanerAndTuner() {
        viewModelScope.launch {
            _tunerState.value = tunerEngine.readCurrentState(
                hasRoot = privilegeManager.hasRoot.value,
                expertRootMode = _expertRootMode.value
            )
            _junkItems.value = junkCleanerEngine.scanJunk(
                hasStoragePermission = hasAllFilesPermission(),
                hasRoot = privilegeManager.hasRoot.value,
                expertRootMode = _expertRootMode.value
            )
        }
    }

    fun hasAllFilesPermission(): Boolean {
        return Environment.isExternalStorageManager()
    }

    fun requestShizukuPermission() {
        privilegeManager.requestShizukuPermission()
    }

    // ==================== BLOATWARE ACTIONS ====================
    fun freezeApp(packageName: String) {
        performBloatAction(listOf(packageName), BloatAction.FREEZE)
    }

    fun uninstallApp(packageName: String) {
        performBloatAction(listOf(packageName), BloatAction.UNINSTALL)
    }

    fun restoreApp(packageName: String) {
        performBloatAction(listOf(packageName), BloatAction.RESTORE)
    }

    fun batchBloatAction(packages: List<String>, action: BloatAction) {
        performBloatAction(packages, action)
    }

    private fun performBloatAction(packages: List<String>, action: BloatAction) {
        if (packages.isEmpty()) return
        viewModelScope.launch {
            _isBusy.value = true
            var ok = 0
            var fail = 0
            for (pkg in packages) {
                val res = when (action) {
                    BloatAction.FREEZE -> bloatwareEngine.freezePackage(pkg)
                    BloatAction.UNINSTALL -> bloatwareEngine.uninstallForUser(pkg)
                    BloatAction.RESTORE -> bloatwareEngine.restorePackage(pkg)
                }
                if (res.isSuccess) ok++ else fail++
            }
            val lang = _language.value
            _statusBanner.value = S.t(
                lang,
                "ดำเนินการสำเร็จ $ok รายการ${if (fail > 0) " (ล้มเหลว $fail รายการ)" else ""}",
                "Completed $ok item(s)${if (fail > 0) " ($fail failed)" else ""}"
            )
            refreshAll()
        }
    }

    fun exportBloatProfileJson(): String {
        val fw = _firmware.value
        return bloatwareEngine.exportProfileJson(
            apps = _installedApps.value,
            deviceModel = "${fw.brand} ${fw.model}",
            romInfo = "${fw.romName} ${fw.romVersion}"
        )
    }

    fun importBloatProfileJson(rawJson: String) {
        viewModelScope.launch {
            _isBusy.value = true
            runCatching {
                bloatwareEngine.importAndApplyProfileJson(rawJson)
            }.onSuccess { (ok, fail) ->
                _statusBanner.value = S.t(
                    _language.value,
                    "นำเข้าโปรไฟล์สำเร็จ: ดำเนินการแล้ว $ok รายการ (ล้มเหลว $fail)",
                    "Imported profile: $ok applied ($fail failed)"
                )
            }.onFailure { err ->
                _statusBanner.value = S.t(
                    _language.value,
                    "ไฟล์โปรไฟล์ไม่ถูกต้อง: ${err.message}",
                    "Invalid profile file: ${err.message}"
                )
            }
            refreshAll()
        }
    }

    // ==================== CLEANER & TUNER ====================
    fun toggleJunkSelection(category: JunkCategory) {
        _junkItems.value = _junkItems.value.map {
            if (it.category == category) it.copy(selected = !it.selected) else it
        }
    }

    fun cleanSelectedJunk() {
        viewModelScope.launch {
            _isBusy.value = true
            val outcome = junkCleanerEngine.cleanSelected(_junkItems.value)
            _statusBanner.value = S.t(
                _language.value,
                "ล้างขยะแล้ว ${outcome.deletedCount} รายการ (${S.formatBytes(outcome.freedStorageBytes)})${if (outcome.cacheTrimExecuted) " + ล้าง Cache ระบบ" else ""}",
                "Cleaned ${outcome.deletedCount} items (${S.formatBytes(outcome.freedStorageBytes)})${if (outcome.cacheTrimExecuted) " + System Cache trimmed" else ""}"
            )
            refreshAll()
        }
    }

    fun applyTuneProfile(profile: TuneProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            val targets = _installedApps.value
                .filter { it.isEnabled && (it.catalogEntry != null || it.heuristicReasonTh != null) }
                .map { it.packageName }
            val ok = tunerEngine.applyProfile(profile, targets)
            _tunerState.value = tunerEngine.readCurrentState(
                hasRoot = privilegeManager.hasRoot.value,
                expertRootMode = _expertRootMode.value
            ).copy(activeProfile = profile)

            val lang = _language.value
            _statusBanner.value = if (ok) {
                S.t(lang, "ปรับโปรไฟล์ ${profile.labelTh} สำเร็จ", "Applied ${profile.labelEn} profile")
            } else {
                S.t(lang, "ไม่สามารถปรับค่าได้ — ตรวจสอบสิทธิ์ Shizuku/Root", "Failed — check Shizuku/Root permissions")
            }
            refreshAll()
        }
    }

    fun setAnimationScales(scale: Float) {
        viewModelScope.launch {
            _isBusy.value = true
            val ok = tunerEngine.setAnimationScales(scale, scale, scale)
            _tunerState.value = tunerEngine.readCurrentState(
                hasRoot = privilegeManager.hasRoot.value,
                expertRootMode = _expertRootMode.value
            )
            _statusBanner.value = if (ok) {
                S.t(_language.value, "ตั้งค่า Animation เป็น ${scale}x แล้ว", "Animation scale set to ${scale}x")
            } else {
                S.t(_language.value, "ตั้งค่า Animation ไม่สำเร็จ", "Failed to set animation scale")
            }
            _isBusy.value = false
        }
    }

    fun restrictPackageBackground(packageName: String) {
        viewModelScope.launch {
            val ok = tunerEngine.restrictBackgroundPackage(packageName)
            _statusBanner.value = if (ok) {
                S.t(_language.value, "จำกัดการทำงานเบื้องหลังของ $packageName แล้ว", "Restricted background activity for $packageName")
            } else {
                S.t(_language.value, "จำกัดการทำงานไม่สำเร็จ", "Failed to restrict background activity")
            }
        }
    }

    fun setRootSwappiness(value: Int) {
        viewModelScope.launch {
            val ok = tunerEngine.setRootSwappiness(value)
            refreshCleanerAndTuner()
            _statusBanner.value = if (ok) {
                S.t(_language.value, "ตั้งค่า vm.swappiness=$value สำเร็จ", "Set vm.swappiness=$value")
            } else {
                S.t(_language.value, "ตั้งค่า swappiness ไม่สำเร็จ", "Failed to set swappiness")
            }
        }
    }

    // ==================== NATIVE COMPILER ====================
    fun startNativeCompile(
        mode: CompileMode,
        scope: CompileScope,
        singlePackage: String?,
        runBgDexoptAfter: Boolean
    ) {
        if (compileJob?.isActive == true) return
        compileJob = viewModelScope.launch {
            val targets = compilerEngine.resolveTargetPackages(scope, singlePackage)
            if (targets.isEmpty()) {
                _statusBanner.value = S.t(
                    _language.value,
                    "ไม่พบแอปเป้าหมาย หรือยังไม่ได้เชื่อมต่อ Shizuku/Root",
                    "No target packages found or Shizuku/Root not active"
                )
                return@launch
            }
            compilerEngine.compilePackages(
                packages = targets,
                mode = mode,
                runBgDexoptAfter = runBgDexoptAfter
            ) { progress ->
                _compileProgress.value = progress
            }
            refreshAll()
        }
    }

    fun cancelNativeCompile() {
        compileJob?.cancel()
        _compileProgress.value = _compileProgress.value.copy(
            isRunning = false,
            lastMessage = S.t(_language.value, "ยกเลิกการแปลงโค้ดแล้ว", "Compilation cancelled")
        )
    }

    // ==================== SNAPSHOTS & REPORTS ====================
    fun captureNewBaseline() {
        val snap = buildCurrentSnapshot(_firmware.value, _installedApps.value, _tunerState.value.activeProfile)
        _baselineSnapshot.value = snap
        settingsStore.saveBaseline(snap)
        _statusBanner.value = S.t(_language.value, "บันทึกค่า Baseline ใหม่แล้ว", "Saved new baseline snapshot")
    }

    fun currentSnapshot(): SnapshotMetrics {
        return buildCurrentSnapshot(_firmware.value, _installedApps.value, _tunerState.value.activeProfile)
    }

    fun buildReport(format: ReportFormat): String {
        val cur = currentSnapshot()
        val fw = _firmware.value
        val base = _baselineSnapshot.value
        val logs = privilegeManager.commandLogs.value
        val lang = _language.value
        return when (format) {
            ReportFormat.MARKDOWN -> reportEngine.buildMarkdownReport(lang, fw, base, cur, logs)
            ReportFormat.TEXT -> reportEngine.buildTextReport(lang, fw, base, cur, logs)
            ReportFormat.JSON -> reportEngine.buildJsonReport(fw, base, cur, logs)
        }
    }

    private fun buildCurrentSnapshot(
        fw: FirmwareInfo,
        apps: List<InstalledAppItem>,
        profile: TuneProfile
    ): SnapshotMetrics {
        val disabledCount = apps.count { !it.isEnabled || !it.isInstalledForUser }
        val nativeCount = apps.count {
            it.compileFilter == "speed" || it.compileFilter == "everything" || it.compileFilter == "speed-profile"
        }
        return SnapshotMetrics(
            timestamp = System.currentTimeMillis(),
            storageAvailBytes = fw.storageAvailBytes,
            ramAvailBytes = fw.ramAvailBytes,
            disabledOrUninstalledCount = disabledCount,
            nativeCompiledCount = nativeCount,
            healthScore = fw.healthScore,
            activeProfile = profile.name
        )
    }

    enum class BloatAction { FREEZE, UNINSTALL, RESTORE }
    enum class ReportFormat { MARKDOWN, TEXT, JSON }
}
