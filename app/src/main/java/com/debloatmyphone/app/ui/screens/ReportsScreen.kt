package com.debloatmyphone.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.debloatmyphone.app.core.S
import com.debloatmyphone.app.engine.ReportEngine
import com.debloatmyphone.app.model.AppLanguage
import com.debloatmyphone.app.model.CommandLogEntry
import com.debloatmyphone.app.model.SnapshotMetrics
import com.debloatmyphone.app.model.ThemeMode
import com.debloatmyphone.app.ui.MainViewModel
import com.debloatmyphone.app.ui.theme.CautionAmber
import com.debloatmyphone.app.ui.theme.DangerRed
import com.debloatmyphone.app.ui.theme.RootPurple
import com.debloatmyphone.app.ui.theme.SafeGreen

@Composable
fun ReportsScreen(
    lang: AppLanguage,
    themeMode: ThemeMode,
    hasRoot: Boolean,
    expertRootMode: Boolean,
    baseline: SnapshotMetrics?,
    current: SnapshotMetrics,
    logs: List<CommandLogEntry>,
    reportEngine: ReportEngine,
    onCaptureBaseline: () -> Unit,
    onExportReport: (MainViewModel.ReportFormat) -> Unit,
    onClearLogs: () -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeTheme: (ThemeMode) -> Unit,
    onToggleExpertRoot: (Boolean) -> Unit
) {
    var showRootWarningDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // Before / After Comparison Card
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Assessment, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = S.t(lang, "รายงานผล Before / After", "Before / After Optimization Report"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (baseline != null) {
                        Text(
                            text = S.t(
                                lang,
                                "เทียบกับ Baseline เมื่อ: ${reportEngine.formatTimestamp(baseline.timestamp)}",
                                "Compared to baseline: ${reportEngine.formatTimestamp(baseline.timestamp)}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider()
                        MetricDeltaRow(
                            label = S.t(lang, "คะแนนสุขภาพ", "Health Score"),
                            before = "${baseline.healthScore}",
                            after = "${current.healthScore}",
                            deltaInt = current.healthScore - baseline.healthScore
                        )
                        MetricDeltaRowBytes(
                            label = S.t(lang, "พื้นที่ว่าง", "Free Storage"),
                            before = S.formatBytes(baseline.storageAvailBytes),
                            after = S.formatBytes(current.storageAvailBytes),
                            deltaBytes = current.storageAvailBytes - baseline.storageAvailBytes
                        )
                        MetricDeltaRowBytes(
                            label = S.t(lang, "RAM ว่าง", "Free RAM"),
                            before = S.formatBytes(baseline.ramAvailBytes),
                            after = S.formatBytes(current.ramAvailBytes),
                            deltaBytes = current.ramAvailBytes - baseline.ramAvailBytes
                        )
                        MetricDeltaRow(
                            label = S.t(lang, "แอปที่ปิด/ถอนแล้ว", "Frozen/Removed"),
                            before = "${baseline.disabledOrUninstalledCount}",
                            after = "${current.disabledOrUninstalledCount}",
                            deltaInt = current.disabledOrUninstalledCount - baseline.disabledOrUninstalledCount
                        )
                        MetricDeltaRow(
                            label = S.t(lang, "แอป Native AOT", "Native Compiled"),
                            before = "${baseline.nativeCompiledCount}",
                            after = "${current.nativeCompiledCount}",
                            deltaInt = current.nativeCompiledCount - baseline.nativeCompiledCount
                        )
                    } else {
                        Text(
                            text = S.t(lang, "ยังไม่มีข้อมูล Baseline", "No baseline captured yet."),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(onClick = onCaptureBaseline, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Bookmark, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(S.t(lang, "ตั้งค่าปัจจุบันเป็น Baseline ใหม่", "Capture Current as New Baseline"))
                    }

                    Text(
                        text = S.t(lang, "ส่งออกรายงานผล (Export Report)", "Export Report"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onExportReport(MainViewModel.ReportFormat.MARKDOWN) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.SaveAlt, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(".MD")
                        }
                        OutlinedButton(
                            onClick = { onExportReport(MainViewModel.ReportFormat.TEXT) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(".TXT")
                        }
                        OutlinedButton(
                            onClick = { onExportReport(MainViewModel.ReportFormat.JSON) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(".JSON")
                        }
                    }
                }
            }
        }

        // Settings Card (Language, Theme, Expert Root Toggle)
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = S.t(lang, "ตั้งค่าแอป (Settings)", "App Settings"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(S.t(lang, "ภาษา (Language)", "Language"), style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = lang == AppLanguage.TH,
                            onClick = { onChangeLanguage(AppLanguage.TH) },
                            label = { Text("ภาษาไทย") }
                        )
                        FilterChip(
                            selected = lang == AppLanguage.EN,
                            onClick = { onChangeLanguage(AppLanguage.EN) },
                            label = { Text("English") }
                        )
                    }

                    Text(S.t(lang, "ธีม (Theme)", "Theme"), style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = { onChangeTheme(mode) },
                                label = { Text(mode.name) }
                            )
                        }
                    }

                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = S.t(lang, "โหมดผู้เชี่ยวชาญ [ROOT]", "Expert Mode [ROOT]"),
                                fontWeight = FontWeight.Bold,
                                color = if (hasRoot) RootPurple else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (hasRoot) {
                                    S.t(lang, "ปลดล็อก ZRAM/Swappiness และลบ crash tombstones", "Unlocks ZRAM/Swappiness & root tombstone cleanup")
                                } else {
                                    S.t(lang, "เครื่องนี้ยังไม่พบสิทธิ์ Root (ปิดไว้อัตโนมัติ)", "Root not detected on this device")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = expertRootMode,
                            enabled = hasRoot,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable) showRootWarningDialog = true
                                else onToggleExpertRoot(false)
                            }
                        )
                    }
                }
            }
        }

        // Action / Command Logs Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = S.t(lang, "บันทึกการทำงานและคำสั่ง (${logs.size})", "Action & Shell Logs (${logs.size})"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onClearLogs) {
                    Icon(Icons.Default.ClearAll, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "ล้าง Log", "Clear"))
                }
            }
        }

        items(logs.take(80)) { entry ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (entry.success) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        DangerRed.copy(alpha = 0.1f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${reportEngine.formatTimestamp(entry.timestamp)} [${entry.modeUsed}]",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (entry.success) "OK (0)" else "ERR (${entry.exitCode})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.success) SafeGreen else DangerRed
                        )
                    }
                    Text(
                        text = entry.command,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = entry.outputPreview,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showRootWarningDialog) {
        AlertDialog(
            onDismissRequest = { showRootWarningDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = CautionAmber) },
            title = { Text(S.t(lang, "เปิดใช้งานโหมดผู้เชี่ยวชาญ [ROOT]?", "Enable Expert [ROOT] Mode?")) },
            text = {
                Text(
                    S.t(
                        lang,
                        "โหมดนี้จะเปิดให้ปรับค่า Kernel เช่น vm.swappiness และลบไฟล์ log ระดับระบบ การตั้งค่าผิดพลาดอาจทำให้ระบบหน่วงหรือรีสตาร์ทได้ ต้องการเปิดหรือไม่?",
                        "This unlocks kernel parameters such as vm.swappiness and root log cleanup. Incorrect settings may impact stability. Proceed?"
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    showRootWarningDialog = false
                    onToggleExpertRoot(true)
                }) {
                    Text(S.t(lang, "เปิดใช้งาน", "Enable"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRootWarningDialog = false }) {
                    Text(S.t(lang, "ยกเลิก", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun MetricDeltaRow(label: String, before: String, after: String, deltaInt: Int) {
    val deltaText = if (deltaInt >= 0) "+$deltaInt" else "$deltaInt"
    val color = if (deltaInt >= 0) SafeGreen else DangerRed
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f))
        Text("$before -> $after", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Text(deltaText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun MetricDeltaRowBytes(label: String, before: String, after: String, deltaBytes: Long) {
    val deltaText = if (deltaBytes >= 0) "+${S.formatBytes(deltaBytes)}" else "-${S.formatBytes(-deltaBytes)}"
    val color = if (deltaBytes >= 0) SafeGreen else CautionAmber
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.1f))
        Text("$before -> $after", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.2f))
        Text(deltaText, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = color)
    }
}
