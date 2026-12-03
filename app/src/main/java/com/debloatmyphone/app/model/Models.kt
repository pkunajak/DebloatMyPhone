package com.debloatmyphone.app.model

import kotlinx.serialization.Serializable

enum class PrivilegeMode {
    ROOT,
    SHIZUKU,
    LIMITED
}

enum class AppLanguage {
    TH,
    EN
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class BloatCategory(
    val titleTh: String,
    val titleEn: String
) {
    ADS("บริการโฆษณา", "System Ads"),
    TELEMETRY("แทร็กเกอร์ดูดข้อมูล", "Telemetry & Trackers"),
    OEM_STORE("แอปสโตร์ของยี่ห้อ", "OEM App Stores"),
    BACKGROUND_HYBRID("แอปเบื้องหลัง / Quick Apps", "Background & Hybrid"),
    BUG_REPORT("บริการเก็บ Log ข้อผิดพลาด", "Error & Bug Reporting"),
    FACEBOOK("บริการเบื้องหลัง Facebook", "Facebook Services"),
    PARTNER_GAMES("เกม / สมุดโทรศัพท์ / พาร์ทเนอร์", "Games / Directory / Partners"),
    HEURISTIC_SUSPECT("ตรวจพบแฝงอัตโนมัติ (Heuristic)", "Heuristic Suspects")
}

enum class RiskLevel(
    val labelTh: String,
    val labelEn: String
) {
    SAFE("ปลอดภัย", "Safe"),
    CAUTION("ควรระวัง", "Caution"),
    DANGER("อันตรายต่อระบบ", "System Danger")
}

data class BloatPackageEntry(
    val packageName: String,
    val displayName: String,
    val brandTag: String,
    val category: BloatCategory,
    val riskLevel: RiskLevel,
    val descriptionTh: String,
    val descriptionEn: String,
    val impactTh: String,
    val impactEn: String
)

data class InstalledAppItem(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val isEnabled: Boolean,
    val isInstalledForUser: Boolean,
    val catalogEntry: BloatPackageEntry? = null,
    val heuristicReasonTh: String? = null,
    val heuristicReasonEn: String? = null,
    val compileFilter: String = "unknown"
)

data class FirmwareInfo(
    val brand: String = "",
    val manufacturer: String = "",
    val model: String = "",
    val device: String = "",
    val androidVersion: String = "",
    val sdkInt: Int = 0,
    val romName: String = "",
    val romVersion: String = "",
    val securityPatch: String = "",
    val securityPatchAgeDays: Long? = null,
    val isSecurityPatchOutdated: Boolean = false,
    val kernelVersion: String = "",
    val buildFingerprint: String = "",
    val selinuxMode: String = "Unknown",
    val bootloaderState: String = "Unknown",
    val verifiedBootState: String = "Unknown",
    val trebleSupported: String = "Unknown",
    val abSlot: String = "A-only / N/A",
    val ramTotalBytes: Long = 0L,
    val ramAvailBytes: Long = 0L,
    val storageTotalBytes: Long = 0L,
    val storageAvailBytes: Long = 0L,
    val batteryLevel: Int = -1,
    val batteryTempC: Float = 0f,
    val batteryHealthLabel: String = "Unknown",
    val healthScore: Int = 0
)

enum class JunkCategory {
    APP_CACHES,
    LOG_FILES,
    TEMP_FILES,
    EMPTY_DIRS,
    APK_LEFTOVERS,
    THUMBNAILS,
    DALVIK_ROOT_CACHE
}

data class JunkScanItem(
    val category: JunkCategory,
    val titleTh: String,
    val titleEn: String,
    val descriptionTh: String,
    val descriptionEn: String,
    val filePaths: List<String> = emptyList(),
    val totalBytes: Long = 0L,
    val itemCount: Int = 0,
    val requiresRoot: Boolean = false,
    val requiresStoragePermission: Boolean = false,
    val selected: Boolean = true
)

enum class TuneProfile(
    val labelTh: String,
    val labelEn: String
) {
    BALANCED("สมดุล (Balanced)", "Balanced"),
    PERFORMANCE("เร็วแรง / เกม (Performance)", "High Performance"),
    BATTERY("ประหยัดแบต (Battery Saver)", "Battery Saver"),
    DEFAULT("ค่าเริ่มต้นโรงงาน (Default)", "Factory Default")
}

data class TunerState(
    val windowAnimScale: Float = 1.0f,
    val transitionAnimScale: Float = 1.0f,
    val animatorDurationScale: Float = 1.0f,
    val activeProfile: TuneProfile = TuneProfile.DEFAULT,
    val rootSwappiness: Int? = null,
    val rootZramBytes: Long? = null
)

enum class CompileMode(
    val flagValue: String,
    val titleTh: String,
    val titleEn: String,
    val descTh: String,
    val descEn: String
) {
    SPEED_PROFILE(
        flagValue = "speed-profile",
        titleTh = "Speed-Profile (สมดุล)",
        titleEn = "Speed-Profile (Balanced)",
        descTh = "แปลงเฉพาะโค้ดที่ใช้บ่อยเป็น Native Code ประหยัดพื้นที่และเวลา",
        descEn = "Compiles hot code paths to native code; saves storage and time."
    ),
    SPEED(
        flagValue = "speed",
        titleTh = "Speed (แนะนำ — เร็วและลื่น)",
        titleEn = "Speed (Recommended)",
        descTh = "แปลงโค้ดแอปเป็น Native Machine Code เต็มรูปแบบ เปิดแอปและสลับหน้าจอไวขึ้นมาก",
        descEn = "Full AOT native machine code compilation for fast app launch and execution."
    ),
    EVERYTHING(
        flagValue = "everything",
        titleTh = "Everything (สูงสุดทั้งระบบ)",
        titleEn = "Everything (Maximum)",
        descTh = "แปลงทุกเมธอดเป็น Native Machine Code ใช้พื้นที่เก็บข้อมูลและเวลานานที่สุด",
        descEn = "Compiles every method to native code; uses most storage and longest time."
    )
}

enum class CompileScope(
    val titleTh: String,
    val titleEn: String
) {
    USER_APPS("เฉพาะแอปที่ติดตั้งเพิ่ม", "User Apps Only"),
    ALL_APPS("แอปทั้งหมด + แอประบบ (-a)", "All Apps + System (-a)"),
    SINGLE_APP("เลือกรายแอปเฉพาะตัว", "Single Selected App")
}

data class CompileProgress(
    val isRunning: Boolean = false,
    val currentIndex: Int = 0,
    val totalCount: Int = 0,
    val currentPackage: String = "",
    val successCount: Int = 0,
    val failedCount: Int = 0,
    val skippedCount: Int = 0,
    val lastMessage: String = "",
    val isFinished: Boolean = false,
    val elapsedMs: Long = 0L
)

data class ShellResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String,
    val modeUsed: PrivilegeMode
) {
    val isSuccess: Boolean get() = exitCode == 0
    val combinedOutput: String
        get() = listOf(stdout.trim(), stderr.trim()).filter { it.isNotEmpty() }.joinToString("\n")
}

@Serializable
data class CommandLogEntry(
    val timestamp: Long,
    val command: String,
    val modeUsed: String,
    val exitCode: Int,
    val outputPreview: String,
    val success: Boolean
)

@Serializable
data class SnapshotMetrics(
    val timestamp: Long = 0L,
    val storageAvailBytes: Long = 0L,
    val ramAvailBytes: Long = 0L,
    val disabledOrUninstalledCount: Int = 0,
    val nativeCompiledCount: Int = 0,
    val healthScore: Int = 0,
    val activeProfile: String = TuneProfile.DEFAULT.name
)

@Serializable
data class BackupPackageState(
    val packageName: String,
    val wasEnabled: Boolean,
    val wasInstalledForUser: Boolean,
    val category: String = ""
)

@Serializable
data class BloatBackupProfile(
    val exportedAt: Long,
    val deviceModel: String,
    val romInfo: String,
    val entries: List<BackupPackageState>
)
