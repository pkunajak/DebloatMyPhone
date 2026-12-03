package com.debloatmyphone.app.engine

import com.debloatmyphone.app.core.S
import com.debloatmyphone.app.model.AppLanguage
import com.debloatmyphone.app.model.CommandLogEntry
import com.debloatmyphone.app.model.FirmwareInfo
import com.debloatmyphone.app.model.SnapshotMetrics
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportEngine {

    private val json = Json { prettyPrint = true }

    @Serializable
    private data class ExportReportBundle(
        val generatedAt: String,
        val deviceModel: String,
        val rom: String,
        val androidVersion: String,
        val securityPatch: String,
        val baseline: SnapshotMetrics?,
        val current: SnapshotMetrics,
        val recentLogs: List<CommandLogEntry>
    )

    fun buildMarkdownReport(
        lang: AppLanguage,
        firmware: FirmwareInfo,
        baseline: SnapshotMetrics?,
        current: SnapshotMetrics,
        logs: List<CommandLogEntry>
    ): String {
        val dateStr = formatTimestamp(System.currentTimeMillis())
        val sb = StringBuilder()
        sb.appendLine("# DebloatMyPhone Report")
        sb.appendLine("- **Generated**: $dateStr")
        sb.appendLine("- **Device**: ${firmware.brand} ${firmware.model} (${firmware.device})")
        sb.appendLine("- **ROM**: ${firmware.romName} ${firmware.romVersion}")
        sb.appendLine("- **Android**: ${firmware.androidVersion} (SDK ${firmware.sdkInt}) | Security Patch: ${firmware.securityPatch}")
        sb.appendLine("- **Kernel**: ${firmware.kernelVersion}")
        sb.appendLine("- **SELinux / Bootloader**: ${firmware.selinuxMode} / ${firmware.bootloaderState}")
        sb.appendLine()
        sb.appendLine("## Before / After Summary")
        if (baseline != null) {
            val storageDelta = current.storageAvailBytes - baseline.storageAvailBytes
            val ramDelta = current.ramAvailBytes - baseline.ramAvailBytes
            sb.appendLine("| Metric | Before (Baseline) | After (Current) | Delta |")
            sb.appendLine("|---|---|---|---|")
            sb.appendLine("| Health Score | ${baseline.healthScore} | ${current.healthScore} | ${signed(current.healthScore - baseline.healthScore)} |")
            sb.appendLine("| Free Storage | ${S.formatBytes(baseline.storageAvailBytes)} | ${S.formatBytes(current.storageAvailBytes)} | ${signedBytes(storageDelta)} |")
            sb.appendLine("| Free RAM | ${S.formatBytes(baseline.ramAvailBytes)} | ${S.formatBytes(current.ramAvailBytes)} | ${signedBytes(ramDelta)} |")
            sb.appendLine("| Bloatware Disabled/Removed | ${baseline.disabledOrUninstalledCount} | ${current.disabledOrUninstalledCount} | ${signed(current.disabledOrUninstalledCount - baseline.disabledOrUninstalledCount)} |")
            sb.appendLine("| Native AOT Compiled Apps | ${baseline.nativeCompiledCount} | ${current.nativeCompiledCount} | ${signed(current.nativeCompiledCount - baseline.nativeCompiledCount)} |")
        } else {
            sb.appendLine("- Health Score: ${current.healthScore}/100")
            sb.appendLine("- Free Storage: ${S.formatBytes(current.storageAvailBytes)}")
            sb.appendLine("- Free RAM: ${S.formatBytes(current.ramAvailBytes)}")
            sb.appendLine("- Bloatware Disabled/Removed: ${current.disabledOrUninstalledCount}")
            sb.appendLine("- Native AOT Compiled Apps: ${current.nativeCompiledCount}")
        }
        sb.appendLine()
        sb.appendLine("## Recent Actions (${logs.size})")
        logs.take(50).forEach { entry ->
            val ts = formatTimestamp(entry.timestamp)
            val status = if (entry.success) "OK" else "FAIL(${entry.exitCode})"
            sb.appendLine("- [$ts] [${entry.modeUsed}] `$status` `${entry.command}` -> ${entry.outputPreview.replace("\n", " ")}")
        }
        return sb.toString()
    }

    fun buildTextReport(
        lang: AppLanguage,
        firmware: FirmwareInfo,
        baseline: SnapshotMetrics?,
        current: SnapshotMetrics,
        logs: List<CommandLogEntry>
    ): String {
        return buildMarkdownReport(lang, firmware, baseline, current, logs)
            .replace("# ", "")
            .replace("## ", "--- ")
            .replace("**", "")
            .replace("`", "")
    }

    fun buildJsonReport(
        firmware: FirmwareInfo,
        baseline: SnapshotMetrics?,
        current: SnapshotMetrics,
        logs: List<CommandLogEntry>
    ): String {
        val bundle = ExportReportBundle(
            generatedAt = formatTimestamp(System.currentTimeMillis()),
            deviceModel = "${firmware.brand} ${firmware.model}",
            rom = "${firmware.romName} ${firmware.romVersion}",
            androidVersion = "${firmware.androidVersion} (SDK ${firmware.sdkInt})",
            securityPatch = firmware.securityPatch,
            baseline = baseline,
            current = current,
            recentLogs = logs.take(100)
        )
        return json.encodeToString(bundle)
    }

    fun formatTimestamp(ms: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(ms))
    }

    private fun signed(delta: Int): String = if (delta >= 0) "+$delta" else "$delta"

    private fun signedBytes(delta: Long): String =
        if (delta >= 0) "+${S.formatBytes(delta)}" else "-${S.formatBytes(-delta)}"
}
