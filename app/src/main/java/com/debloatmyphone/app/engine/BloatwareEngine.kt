package com.debloatmyphone.app.engine

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.debloatmyphone.app.core.PrivilegeManager
import com.debloatmyphone.app.data.BloatwareCatalog
import com.debloatmyphone.app.data.HeuristicScanner
import com.debloatmyphone.app.model.BackupPackageState
import com.debloatmyphone.app.model.BloatBackupProfile
import com.debloatmyphone.app.model.InstalledAppItem
import com.debloatmyphone.app.model.ShellResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class BloatwareEngine(
    private val context: Context,
    private val privilegeManager: PrivilegeManager
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun scanInstalledPackages(
        compileFilterMap: Map<String, String> = emptyMap()
    ): List<InstalledAppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val flags = PackageManager.MATCH_UNINSTALLED_PACKAGES or PackageManager.MATCH_DISABLED_COMPONENTS
        val allApps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(flags)
        }

        // Track currently installed packages for user 0
        val activeFlags = PackageManager.MATCH_DISABLED_COMPONENTS
        val userInstalledSet = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(activeFlags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledApplications(activeFlags)
        }.map { it.packageName }.toSet()

        allApps.map { appInfo ->
            val pkg = appInfo.packageName
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            val label = runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(pkg)
            val catalog = BloatwareCatalog.find(pkg)
            val heuristic = if (catalog == null) HeuristicScanner.inspect(pkg, isSystem) else null
            val installedForUser = pkg in userInstalledSet
            val isSuspended = (appInfo.flags and ApplicationInfo.FLAG_SUSPENDED) != 0
            val enabled = installedForUser && appInfo.enabled && !isSuspended

            InstalledAppItem(
                packageName = pkg,
                appName = label,
                isSystemApp = isSystem,
                isEnabled = enabled,
                isInstalledForUser = installedForUser,
                catalogEntry = catalog,
                heuristicReasonTh = heuristic?.reasonTh,
                heuristicReasonEn = heuristic?.reasonEn,
                compileFilter = compileFilterMap[pkg] ?: "unknown"
            )
        }.sortedWith(
            compareByDescending<InstalledAppItem> { it.catalogEntry != null }
                .thenByDescending { it.heuristicReasonTh != null }
                .thenBy { it.appName.lowercase() }
        )
    }

    suspend fun freezePackage(packageName: String): ShellResult {
        val disableRes = privilegeManager.execute("pm disable-user --user 0 $packageName")
        if (disableRes.isSuccess) return disableRes
        // Xiaomi HyperOS / OEM ROMs block `pm disable-user` on system packages from shell UID;
        // fall back to `pm suspend` which is permitted for shell/Shizuku.
        val suspendRes = privilegeManager.execute("pm suspend --user 0 $packageName")
        return if (suspendRes.isSuccess) suspendRes else disableRes
    }

    suspend fun uninstallForUser(packageName: String): ShellResult {
        return privilegeManager.execute("pm uninstall -k --user 0 $packageName")
    }

    suspend fun restorePackage(packageName: String): ShellResult {
        val reinstall = privilegeManager.execute("cmd package install-existing $packageName")
        val unsuspend = privilegeManager.execute("pm unsuspend --user 0 $packageName")
        val enable = privilegeManager.execute("pm enable $packageName")
        return when {
            enable.isSuccess -> enable
            unsuspend.isSuccess -> unsuspend
            else -> reinstall
        }
    }

    fun exportProfileJson(
        apps: List<InstalledAppItem>,
        deviceModel: String,
        romInfo: String
    ): String {
        val disabledOrRemoved = apps.filter { !it.isEnabled || !it.isInstalledForUser }
        val profile = BloatBackupProfile(
            exportedAt = System.currentTimeMillis(),
            deviceModel = deviceModel,
            romInfo = romInfo,
            entries = disabledOrRemoved.map {
                BackupPackageState(
                    packageName = it.packageName,
                    wasEnabled = it.isEnabled,
                    wasInstalledForUser = it.isInstalledForUser,
                    category = it.catalogEntry?.category?.name ?: "MANUAL"
                )
            }
        )
        return json.encodeToString(profile)
    }

    suspend fun importAndApplyProfileJson(rawJson: String): Pair<Int, Int> = withContext(Dispatchers.IO) {
        val profile = json.decodeFromString<BloatBackupProfile>(rawJson)
        var success = 0
        var failed = 0
        for (entry in profile.entries) {
            val res = when {
                !entry.wasInstalledForUser -> uninstallForUser(entry.packageName)
                !entry.wasEnabled -> freezePackage(entry.packageName)
                else -> restorePackage(entry.packageName)
            }
            if (res.isSuccess) success++ else failed++
        }
        success to failed
    }
}
