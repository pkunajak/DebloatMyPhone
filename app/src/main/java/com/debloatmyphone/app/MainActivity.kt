package com.debloatmyphone.app

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.debloatmyphone.app.core.S
import com.debloatmyphone.app.ui.MainViewModel
import com.debloatmyphone.app.ui.screens.BloatwareScreen
import com.debloatmyphone.app.ui.screens.CleanerTunerScreen
import com.debloatmyphone.app.ui.screens.DashboardScreen
import com.debloatmyphone.app.ui.screens.NativeCompilerScreen
import com.debloatmyphone.app.ui.screens.ReportsScreen
import com.debloatmyphone.app.ui.theme.DebloatMyPhoneTheme
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var pendingExportContent: String = ""

    private val binderListener = Shizuku.OnBinderReceivedListener {
        viewModel.refreshAll()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        viewModel.refreshAll()
    }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        if (grantResult == PackageManager.PERMISSION_GRANTED) {
            viewModel.privilegeManager.bindShizukuService()
        }
        viewModel.refreshAll()
    }

    private val exportDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { uri: Uri? ->
        if (uri != null && pendingExportContent.isNotEmpty()) {
            runCatching {
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(pendingExportContent.toByteArray(Charsets.UTF_8))
                }
            }
            pendingExportContent = ""
        }
    }

    private val importBloatJsonLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val content = runCatching {
                contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (!content.isNullOrBlank()) {
                viewModel.importBloatProfileJson(content)
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        Shizuku.addBinderReceivedListenerSticky(binderListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionListener)

        setContent {
            val lang by viewModel.language.collectAsState()
            val themeMode by viewModel.themeMode.collectAsState()
            val expertRootMode by viewModel.expertRootMode.collectAsState()
            val hasRoot by viewModel.privilegeManager.hasRoot.collectAsState()
            val shizukuRunning by viewModel.privilegeManager.shizukuRunning.collectAsState()
            val shizukuGranted by viewModel.privilegeManager.shizukuGranted.collectAsState()
            val privilegeMode by viewModel.privilegeManager.activeMode.collectAsState()
            val firmware by viewModel.firmware.collectAsState()
            val installedApps by viewModel.installedApps.collectAsState()
            val junkItems by viewModel.junkItems.collectAsState()
            val tunerState by viewModel.tunerState.collectAsState()
            val compileProgress by viewModel.compileProgress.collectAsState()
            val baseline by viewModel.baselineSnapshot.collectAsState()
            val logs by viewModel.privilegeManager.commandLogs.collectAsState()
            val isBusy by viewModel.isBusy.collectAsState()
            val statusBanner by viewModel.statusBanner.collectAsState()

            var selectedTab by rememberSaveable { mutableIntStateOf(0) }
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(statusBanner) {
                val msg = statusBanner
                if (msg != null) {
                    snackbarHostState.showSnackbar(msg)
                    viewModel.clearStatusBanner()
                }
            }

            DebloatMyPhoneTheme(themeMode = themeMode) {
                Scaffold(
                    topBar = {
                        Column {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "DebloatMyPhone",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            )
                            if (isBusy) {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                                label = { Text(S.t(lang, "หน้าหลัก", "Home"), maxLines = 1, softWrap = false) }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                                label = { Text("Bloat", maxLines = 1, softWrap = false) }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = { Icon(Icons.Default.CleaningServices, contentDescription = null) },
                                label = { Text("Tune", maxLines = 1, softWrap = false) }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 3,
                                onClick = { selectedTab = 3 },
                                icon = { Icon(Icons.Default.Build, contentDescription = null) },
                                label = { Text("Native", maxLines = 1, softWrap = false) }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 4,
                                onClick = { selectedTab = 4 },
                                icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                                label = { Text(S.t(lang, "รายงาน", "Report"), maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            0 -> DashboardScreen(
                                lang = lang,
                                firmware = firmware,
                                privilegeMode = privilegeMode,
                                shizukuRunning = shizukuRunning,
                                shizukuGranted = shizukuGranted,
                                installedApps = installedApps,
                                onRefresh = { viewModel.refreshAll() },
                                onRequestShizuku = { viewModel.requestShizukuPermission() },
                                onNavigateTab = { selectedTab = it }
                            )

                            1 -> BloatwareScreen(
                                lang = lang,
                                installedApps = installedApps,
                                onFreeze = { viewModel.freezeApp(it) },
                                onUninstall = { viewModel.uninstallApp(it) },
                                onRestore = { viewModel.restoreApp(it) },
                                onBatchAction = { pkgs, act -> viewModel.batchBloatAction(pkgs, act) },
                                onExportJson = {
                                    pendingExportContent = viewModel.exportBloatProfileJson()
                                    exportDocumentLauncher.launch("debloat-profile-${System.currentTimeMillis()}.json")
                                },
                                onImportJson = {
                                    importBloatJsonLauncher.launch(arrayOf("application/json", "*/*"))
                                }
                            )

                            2 -> CleanerTunerScreen(
                                lang = lang,
                                junkItems = junkItems,
                                hasStoragePermission = viewModel.hasAllFilesPermission(),
                                hasRoot = hasRoot,
                                expertRootMode = expertRootMode,
                                tunerState = tunerState,
                                onRequestStoragePermission = { openAllFilesAccessSettings() },
                                onRescanJunk = { viewModel.refreshCleanerAndTuner() },
                                onToggleJunk = { viewModel.toggleJunkSelection(it) },
                                onCleanJunk = { viewModel.cleanSelectedJunk() },
                                onApplyProfile = { viewModel.applyTuneProfile(it) },
                                onSetAnimScale = { viewModel.setAnimationScales(it) },
                                onSetRootSwappiness = { viewModel.setRootSwappiness(it) }
                            )

                            3 -> NativeCompilerScreen(
                                lang = lang,
                                installedApps = installedApps,
                                compileProgress = compileProgress,
                                onStartCompile = { mode, scope, single, bg ->
                                    viewModel.startNativeCompile(mode, scope, single, bg)
                                },
                                onCancelCompile = { viewModel.cancelNativeCompile() }
                            )

                            4 -> ReportsScreen(
                                lang = lang,
                                themeMode = themeMode,
                                hasRoot = hasRoot,
                                expertRootMode = expertRootMode,
                                baseline = baseline,
                                current = viewModel.currentSnapshot(),
                                logs = logs,
                                reportEngine = viewModel.reportEngine,
                                onCaptureBaseline = { viewModel.captureNewBaseline() },
                                onExportReport = { format ->
                                    pendingExportContent = viewModel.buildReport(format)
                                    val ext = when (format) {
                                        MainViewModel.ReportFormat.MARKDOWN -> "md"
                                        MainViewModel.ReportFormat.TEXT -> "txt"
                                        MainViewModel.ReportFormat.JSON -> "json"
                                    }
                                    exportDocumentLauncher.launch("debloat-report-${System.currentTimeMillis()}.$ext")
                                },
                                onClearLogs = { viewModel.privilegeManager.clearLogs() },
                                onChangeLanguage = { viewModel.setLanguage(it) },
                                onChangeTheme = { viewModel.setThemeMode(it) },
                                onToggleExpertRoot = { viewModel.setExpertRootMode(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun openAllFilesAccessSettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                data = Uri.parse("package:$packageName")
            }
            startActivity(intent)
        }.onFailure {
            startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshCleanerAndTuner()
    }

    override fun onDestroy() {
        super.onDestroy()
        Shizuku.removeBinderReceivedListener(binderListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        viewModel.privilegeManager.unbindShizukuService()
    }
}
