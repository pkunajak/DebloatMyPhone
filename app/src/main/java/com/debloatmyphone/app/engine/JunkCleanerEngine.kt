package com.debloatmyphone.app.engine

import android.os.Environment
import com.debloatmyphone.app.core.PrivilegeManager
import com.debloatmyphone.app.model.JunkCategory
import com.debloatmyphone.app.model.JunkScanItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class JunkCleanerEngine(
    private val privilegeManager: PrivilegeManager
) {

    suspend fun scanJunk(
        hasStoragePermission: Boolean,
        hasRoot: Boolean,
        expertRootMode: Boolean
    ): List<JunkScanItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<JunkScanItem>()

        // 1. All-app system cache trim (via Shizuku / Root)
        items += JunkScanItem(
            category = JunkCategory.APP_CACHES,
            titleTh = "แคชของทุกแอปในระบบ (App Caches)",
            titleEn = "System-wide App Caches",
            descriptionTh = "สั่ง Android ล้างไฟล์ Cache ชั่วคราวของทุกแอปด้วย pm trim-caches (ต้องใช้ Shizuku หรือ Root)",
            descriptionEn = "Clears temporary app caches across the device via pm trim-caches (Shizuku/Root).",
            totalBytes = 0L,
            itemCount = 1,
            requiresRoot = false,
            requiresStoragePermission = false,
            selected = true
        )

        val logFiles = mutableListOf<File>()
        val tmpFiles = mutableListOf<File>()
        val emptyDirs = mutableListOf<File>()
        val apkFiles = mutableListOf<File>()
        val thumbFiles = mutableListOf<File>()

        if (hasStoragePermission) {
            val root = Environment.getExternalStorageDirectory()
            walkSafe(root, depth = 0, maxDepth = 5) { file ->
                if (file.isDirectory) {
                    val children = file.listFiles()
                    if (children != null && children.isEmpty() && !isProtectedDir(file)) {
                        emptyDirs += file
                    }
                    if (file.name.equals(".thumbnails", ignoreCase = true)) {
                        file.listFiles()?.filter { it.isFile }?.let { thumbFiles.addAll(it) }
                    }
                } else {
                    val name = file.name.lowercase()
                    when {
                        name.endsWith(".log") || name.endsWith(".xlog") -> logFiles += file
                        name.endsWith(".tmp") || name.endsWith(".temp") || name.endsWith(".bak") -> tmpFiles += file
                        name.endsWith(".apk") && file.absolutePath.contains("Download", ignoreCase = true) -> apkFiles += file
                    }
                }
            }
        }

        items += JunkScanItem(
            category = JunkCategory.LOG_FILES,
            titleTh = "ไฟล์บันทึกข้อผิดพลาด (.log / .xlog)",
            titleEn = "Log Files (.log / .xlog)",
            descriptionTh = "ไฟล์ Log เก่าที่แอปสร้างทิ้งไว้ในพื้นที่เก็บข้อมูล",
            descriptionEn = "Old diagnostic log files left in shared storage.",
            filePaths = logFiles.map { it.absolutePath },
            totalBytes = logFiles.sumOf { it.length() },
            itemCount = logFiles.size,
            requiresStoragePermission = true,
            selected = logFiles.isNotEmpty()
        )

        items += JunkScanItem(
            category = JunkCategory.TEMP_FILES,
            titleTh = "ไฟล์ชั่วคราว (.tmp / .temp / .bak)",
            titleEn = "Temporary Files (.tmp / .temp / .bak)",
            descriptionTh = "ไฟล์ตกค้างชั่วคราวที่ไม่ได้ใช้งานแล้ว",
            descriptionEn = "Leftover temporary and backup files.",
            filePaths = tmpFiles.map { it.absolutePath },
            totalBytes = tmpFiles.sumOf { it.length() },
            itemCount = tmpFiles.size,
            requiresStoragePermission = true,
            selected = tmpFiles.isNotEmpty()
        )

        items += JunkScanItem(
            category = JunkCategory.THUMBNAILS,
            titleTh = "แคชภาพขนาดย่อ (.thumbnails)",
            titleEn = "Thumbnail Caches (.thumbnails)",
            descriptionTh = "ภาพย่อของรูปภาพ/วิดีโอในคลัง (ระบบจะสร้างใหม่เฉพาะรูปที่มีอยู่)",
            descriptionEn = "Cached media thumbnails (regenerated automatically as needed).",
            filePaths = thumbFiles.map { it.absolutePath },
            totalBytes = thumbFiles.sumOf { it.length() },
            itemCount = thumbFiles.size,
            requiresStoragePermission = true,
            selected = thumbFiles.isNotEmpty()
        )

        items += JunkScanItem(
            category = JunkCategory.APK_LEFTOVERS,
            titleTh = "ไฟล์ติดตั้ง APK ตกค้างใน Download",
            titleEn = "Leftover APK Installers in Downloads",
            descriptionTh = "ไฟล์ .apk เก่าในโฟลเดอร์ Download (ติ๊กเลือกเฉพาะเมื่อไม่ต้องการเก็บตัวติดตั้งไว้)",
            descriptionEn = "APK installer packages inside Download folder (unchecked by default).",
            filePaths = apkFiles.map { it.absolutePath },
            totalBytes = apkFiles.sumOf { it.length() },
            itemCount = apkFiles.size,
            requiresStoragePermission = true,
            selected = false
        )

        items += JunkScanItem(
            category = JunkCategory.EMPTY_DIRS,
            titleTh = "โฟลเดอร์ว่างเปล่า",
            titleEn = "Empty Folders",
            descriptionTh = "โฟลเดอร์ว่างที่แอปเก่าลบทิ้งไว้",
            descriptionEn = "Empty directories left behind by uninstalled apps.",
            filePaths = emptyDirs.map { it.absolutePath },
            totalBytes = 0L,
            itemCount = emptyDirs.size,
            requiresStoragePermission = true,
            selected = emptyDirs.isNotEmpty()
        )

        if (hasRoot && expertRootMode) {
            val dalvikRes = privilegeManager.execute("du -sk /data/dalvik-cache 2>/dev/null || echo 0", requireRoot = true, recordLog = false)
            val kb = dalvikRes.stdout.trim().split(Regex("\\s+")).firstOrNull()?.toLongOrNull() ?: 0L
            items += JunkScanItem(
                category = JunkCategory.DALVIK_ROOT_CACHE,
                titleTh = "[ROOT] ล้างไฟล์ชั่วคราวใน /data/cache และ tombstone logs",
                titleEn = "[ROOT] Clean /data/tombstones & /data/anr Logs",
                descriptionTh = "ลบไฟล์ Crash Tombstones และ ANR Trace เก่า (ไม่แตะต้องไฟล์ระบบที่กำลังทำงาน)",
                descriptionEn = "Clears old crash tombstones and ANR traces without disrupting active ART caches.",
                totalBytes = kb * 1024L,
                itemCount = 1,
                requiresRoot = true,
                selected = false
            )
        }

        items
    }

    suspend fun cleanSelected(items: List<JunkScanItem>): CleanOutcome = withContext(Dispatchers.IO) {
        var deletedFiles = 0
        var freedBytes = 0L
        var cacheTrimmed = false

        for (item in items.filter { it.selected }) {
            when (item.category) {
                JunkCategory.APP_CACHES -> {
                    val res = privilegeManager.execute("pm trim-caches 999999999999")
                    if (res.isSuccess) cacheTrimmed = true
                }
                JunkCategory.DALVIK_ROOT_CACHE -> {
                    val res = privilegeManager.execute(
                        "rm -f /data/tombstones/* /data/anr/* 2>/dev/null; true",
                        requireRoot = true
                    )
                    if (res.isSuccess) deletedFiles++
                }
                else -> {
                    for (path in item.filePaths) {
                        val f = File(path)
                        if (f.exists()) {
                            val size = if (f.isFile) f.length() else 0L
                            if (f.delete()) {
                                deletedFiles++
                                freedBytes += size
                            }
                        }
                    }
                }
            }
        }
        CleanOutcome(deletedFiles, freedBytes, cacheTrimmed)
    }

    private fun walkSafe(dir: File, depth: Int, maxDepth: Int, onVisit: (File) -> Unit) {
        if (depth > maxDepth) return
        val name = dir.name
        if (depth >= 1 && (name == "Android" || name.startsWith(".") && !name.equals(".thumbnails", true))) {
            if (name == "Android") return
        }
        val children = dir.listFiles() ?: return
        for (child in children) {
            onVisit(child)
            if (child.isDirectory) {
                walkSafe(child, depth + 1, maxDepth, onVisit)
            }
        }
    }

    private fun isProtectedDir(dir: File): Boolean {
        val protected = setOf("DCIM", "Pictures", "Download", "Downloads", "Documents", "Music", "Movies", "Android")
        return dir.name in protected
    }

    data class CleanOutcome(
        val deletedCount: Int,
        val freedStorageBytes: Long,
        val cacheTrimExecuted: Boolean
    )
}
