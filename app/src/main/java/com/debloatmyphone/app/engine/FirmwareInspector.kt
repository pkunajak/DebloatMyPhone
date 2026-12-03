package com.debloatmyphone.app.engine

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.debloatmyphone.app.core.PrivilegeManager
import com.debloatmyphone.app.model.FirmwareInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class FirmwareInspector(
    private val context: Context,
    private val privilegeManager: PrivilegeManager
) {

    suspend fun inspect(
        activeBloatCount: Int = 0,
        nativeCompiledRatio: Float = 0f
    ): FirmwareInfo = withContext(Dispatchers.IO) {
        val props = readKeyProperties()
        val (romName, romVersion) = detectOemRom(props)
        val patch = Build.VERSION.SECURITY_PATCH.orEmpty()
        val patchAge = computeSecurityPatchAgeDays(patch)
        val outdated = (patchAge ?: 0L) > 180L

        val kernel = readKernelVersion()
        val selinux = readSelinuxMode()
        val bootloaderLocked = props["ro.boot.flash.locked"]
        val bootloaderState = when (bootloaderLocked) {
            "1" -> "Locked"
            "0" -> "Unlocked"
            else -> props["ro.boot.bootloader"] ?: "Unknown"
        }
        val verifiedBoot = props["ro.boot.verifiedbootstate"] ?: "Unknown"
        val treble = props["ro.treble.enabled"] ?: "Unknown"
        val abSlot = props["ro.boot.slot_suffix"]?.takeIf { it.isNotBlank() } ?: "A-only / N/A"

        // RAM
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        // Internal Storage
        val statFs = StatFs(Environment.getDataDirectory().path)
        val storageTotal = statFs.totalBytes
        val storageAvail = statFs.availableBytes

        // Battery
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else -1
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = tempTenths / 10f
        val healthInt = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val healthLabel = when (healthInt) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }

        val score = calculateHealthScore(
            storageTotal = storageTotal,
            storageAvail = storageAvail,
            ramTotal = memInfo.totalMem,
            ramAvail = memInfo.availMem,
            isPatchOutdated = outdated,
            activeBloatCount = activeBloatCount,
            nativeCompiledRatio = nativeCompiledRatio
        )

        FirmwareInfo(
            brand = Build.BRAND,
            manufacturer = Build.MANUFACTURER,
            model = Build.MODEL,
            device = Build.DEVICE,
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            sdkInt = Build.VERSION.SDK_INT,
            romName = romName,
            romVersion = romVersion,
            securityPatch = patch,
            securityPatchAgeDays = patchAge,
            isSecurityPatchOutdated = outdated,
            kernelVersion = kernel,
            buildFingerprint = Build.FINGERPRINT,
            selinuxMode = selinux,
            bootloaderState = bootloaderState,
            verifiedBootState = verifiedBoot,
            trebleSupported = treble,
            abSlot = abSlot,
            ramTotalBytes = memInfo.totalMem,
            ramAvailBytes = memInfo.availMem,
            storageTotalBytes = storageTotal,
            storageAvailBytes = storageAvail,
            batteryLevel = pct,
            batteryTempC = tempC,
            batteryHealthLabel = healthLabel,
            healthScore = score
        )
    }

    private suspend fun readKeyProperties(): Map<String, String> {
        val keys = listOf(
            "ro.mi.os.version.name",
            "ro.miui.ui.version.name",
            "ro.build.version.incremental",
            "ro.build.version.oneui",
            "ro.build.version.oplusrom",
            "ro.build.version.opporom",
            "ro.vivo.os.version",
            "ro.boot.flash.locked",
            "ro.boot.bootloader",
            "ro.boot.verifiedbootstate",
            "ro.treble.enabled",
            "ro.boot.slot_suffix"
        )
        val cmd = keys.joinToString("; ") { k -> "echo \"$k=\$(getprop $k)\"" }
        val res = privilegeManager.execute(cmd, recordLog = false)
        val map = mutableMapOf<String, String>()
        res.stdout.lines().forEach { line ->
            val idx = line.indexOf('=')
            if (idx > 0) {
                val k = line.substring(0, idx).trim()
                val v = line.substring(idx + 1).trim()
                if (v.isNotEmpty()) map[k] = v
            }
        }
        return map
    }

    private fun detectOemRom(props: Map<String, String>): Pair<String, String> {
        props["ro.mi.os.version.name"]?.let { return "Xiaomi HyperOS" to it }
        props["ro.miui.ui.version.name"]?.let {
            val inc = props["ro.build.version.incremental"].orEmpty()
            return "Xiaomi MIUI" to "$it ($inc)".trim()
        }
        props["ro.build.version.oneui"]?.let { raw ->
            val major = raw.toIntOrNull()?.div(10000)
            val minor = raw.toIntOrNull()?.rem(10000)?.div(100)
            val ver = if (major != null && minor != null) "$major.$minor" else raw
            return "Samsung One UI" to ver
        }
        props["ro.build.version.oplusrom"]?.let { return "ColorOS / Realme UI" to it }
        props["ro.build.version.opporom"]?.let { return "ColorOS" to it }
        props["ro.vivo.os.version"]?.let { return "Vivo Funtouch / OriginOS" to it }
        return "${Build.MANUFACTURER} Stock / AOSP" to Build.DISPLAY
    }

    private suspend fun readKernelVersion(): String {
        val proc = runCatching { File("/proc/version").readText().trim() }.getOrNull()
        if (!proc.isNullOrBlank()) {
            return proc.substringBefore(" (").take(64)
        }
        val res = privilegeManager.execute("uname -r", recordLog = false)
        return res.stdout.trim().ifBlank { System.getProperty("os.version") ?: "Unknown" }
    }

    private suspend fun readSelinuxMode(): String {
        val enforceFile = runCatching { File("/sys/fs/selinux/enforce").readText().trim() }.getOrNull()
        if (enforceFile == "1") return "Enforcing"
        if (enforceFile == "0") return "Permissive"
        val res = privilegeManager.execute("getenforce", recordLog = false)
        return res.stdout.trim().ifBlank { "Restricted / Unknown" }
    }

    private fun computeSecurityPatchAgeDays(patch: String): Long? {
        return runCatching {
            val patchDate = LocalDate.parse(patch)
            ChronoUnit.DAYS.between(patchDate, LocalDate.now()).coerceAtLeast(0L)
        }.getOrNull()
    }

    private fun calculateHealthScore(
        storageTotal: Long,
        storageAvail: Long,
        ramTotal: Long,
        ramAvail: Long,
        isPatchOutdated: Boolean,
        activeBloatCount: Int,
        nativeCompiledRatio: Float
    ): Int {
        var score = 100
        if (storageTotal > 0L) {
            val freeRatio = storageAvail.toDouble() / storageTotal.toDouble()
            if (freeRatio < 0.10) score -= 18 else if (freeRatio < 0.20) score -= 8
        }
        if (ramTotal > 0L) {
            val ramRatio = ramAvail.toDouble() / ramTotal.toDouble()
            if (ramRatio < 0.15) score -= 12 else if (ramRatio < 0.25) score -= 5
        }
        if (isPatchOutdated) score -= 10
        score -= (activeBloatCount * 2).coerceAtMost(25)
        if (nativeCompiledRatio < 0.3f) score -= 10 else if (nativeCompiledRatio < 0.7f) score -= 4
        return score.coerceIn(15, 100)
    }
}
