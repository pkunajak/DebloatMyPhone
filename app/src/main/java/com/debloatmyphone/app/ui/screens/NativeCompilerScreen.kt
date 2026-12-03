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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.debloatmyphone.app.core.S
import com.debloatmyphone.app.model.AppLanguage
import com.debloatmyphone.app.model.CompileMode
import com.debloatmyphone.app.model.CompileProgress
import com.debloatmyphone.app.model.CompileScope
import com.debloatmyphone.app.model.InstalledAppItem
import com.debloatmyphone.app.ui.theme.CautionAmber
import com.debloatmyphone.app.ui.theme.DangerRed
import com.debloatmyphone.app.ui.theme.SafeGreen

@Composable
fun NativeCompilerScreen(
    lang: AppLanguage,
    installedApps: List<InstalledAppItem>,
    compileProgress: CompileProgress,
    onStartCompile: (CompileMode, CompileScope, String?, Boolean) -> Unit,
    onCancelCompile: () -> Unit
) {
    var selectedMode by remember { mutableStateOf(CompileMode.SPEED) }
    var selectedScope by remember { mutableStateOf(CompileScope.ALL_APPS) }
    var singleAppPackage by remember { mutableStateOf("") }
    var runBgDexoptAfter by remember { mutableStateOf(true) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var filterSearch by remember { mutableStateOf("") }

    val activeApps = remember(installedApps, filterSearch) {
        val q = filterSearch.trim().lowercase()
        installedApps.filter { app ->
            app.isInstalledForUser && (q.isEmpty() || app.appName.lowercase().contains(q) || app.packageName.lowercase().contains(q))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Build, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = S.t(lang, "แปลงโค้ดเป็น Native Machine Code (ART)", "ART Native Machine Code Compiler"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = S.t(
                            lang,
                            "ใช้คำสั่ง cmd package compile (dex2oat) เพื่อแปลงโค้ดแอปและระบบจาก DEX Bytecode เป็น Native Machine Code ล่วงหน้า ช่วยให้เปิดแอปเร็วและลดการกระตุก",
                            "Pre-compiles Android DEX bytecode into native machine code via ART dex2oat for faster launch and smoother runtime."
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = S.t(lang, "1. เลือกระดับการ Compile (AOT Filter)", "1. Select Compilation Mode"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    CompileMode.entries.forEach { mode ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = selectedMode == mode,
                                onClick = { if (!compileProgress.isRunning) selectedMode = mode }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == AppLanguage.TH) mode.titleTh else mode.titleEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (lang == AppLanguage.TH) mode.descTh else mode.descEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Text(
                        text = S.t(lang, "2. เลือกขอบเขตเป้าหมาย", "2. Select Target Scope"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompileScope.entries.forEach { scope ->
                            FilterChip(
                                selected = selectedScope == scope,
                                onClick = { if (!compileProgress.isRunning) selectedScope = scope },
                                label = {
                                    Text(
                                        text = if (lang == AppLanguage.TH) scope.titleTh else scope.titleEn,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }

                    if (selectedScope == CompileScope.SINGLE_APP) {
                        OutlinedTextField(
                            value = singleAppPackage,
                            onValueChange = { singleAppPackage = it },
                            label = { Text("Package Name (e.g. com.whatsapp)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = runBgDexoptAfter,
                            onCheckedChange = { if (!compileProgress.isRunning) runBgDexoptAfter = it }
                        )
                        Text(
                            text = S.t(lang, "รัน bg-dexopt-job ปรับจูนระบบต่อท้ายอัตโนมัติ", "Run bg-dexopt-job system optimization afterwards"),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (compileProgress.isRunning) {
                        Button(
                            onClick = onCancelCompile,
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Cancel, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "ยกเลิกการทำงาน", "Cancel Compilation"))
                        }
                    } else {
                        Button(
                            onClick = { showConfirmDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "เริ่มแปลงเป็น Native Machine Code", "Start Native Compilation"))
                        }
                    }
                }
            }
        }

        // Live Progress Card
        if (compileProgress.isRunning || compileProgress.isFinished) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val ratio = if (compileProgress.totalCount > 0) {
                            compileProgress.currentIndex.toFloat() / compileProgress.totalCount.toFloat()
                        } else 0f
                        Text(
                            text = if (compileProgress.isRunning) {
                                S.t(lang, "กำลังแปลงโค้ด (${compileProgress.currentIndex}/${compileProgress.totalCount})", "Compiling (${compileProgress.currentIndex}/${compileProgress.totalCount})")
                            } else {
                                S.t(lang, "เสร็จสิ้นการแปลงโค้ด", "Compilation Complete")
                            },
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(progress = { ratio.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                        if (compileProgress.currentPackage.isNotBlank()) {
                            Text(compileProgress.currentPackage, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = S.t(
                                lang,
                                "สำเร็จ: ${compileProgress.successCount} | ข้าม: ${compileProgress.skippedCount} | ล้มเหลว: ${compileProgress.failedCount} | เวลา: ${compileProgress.elapsedMs / 1000}s",
                                "Success: ${compileProgress.successCount} | Skipped: ${compileProgress.skippedCount} | Failed: ${compileProgress.failedCount} | Time: ${compileProgress.elapsedMs / 1000}s"
                            ),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        // App Compile Status List
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = S.t(lang, "สถานะ Native Code รายแอป (dumpsys dexopt)", "Per-App ART Compilation Status"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = filterSearch,
                    onValueChange = { filterSearch = it },
                    placeholder = { Text(S.t(lang, "ค้นหาแอปเพื่อดูสถานะหรือแตะเพื่อเลือก...", "Search app status or tap to select...")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(activeApps.take(120), key = { it.packageName }) { app ->
            ElevatedCard(
                onClick = {
                    singleAppPackage = app.packageName
                    selectedScope = CompileScope.SINGLE_APP
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.appName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            text = app.packageName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val statusColor = when (app.compileFilter) {
                        "everything", "speed" -> SafeGreen
                        "speed-profile" -> MaterialTheme.colorScheme.primary
                        else -> CautionAmber
                    }
                    AssistChip(
                        onClick = {
                            singleAppPackage = app.packageName
                            selectedScope = CompileScope.SINGLE_APP
                        },
                        label = {
                            Text(
                                text = app.compileFilter,
                                color = statusColor,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = CautionAmber) },
            title = { Text(S.t(lang, "คำเตือนก่อนแปลงเป็น Native Code", "Storage & Time Warning")) },
            text = {
                Text(
                    S.t(
                        lang,
                        "การแปลงโค้ดโหมด '${selectedMode.flagValue}' (${if (selectedScope == CompileScope.ALL_APPS) "ทั้งระบบ" else selectedScope.titleTh}) อาจใช้พื้นที่ว่างเพิ่ม 500 MB – 3 GB+ และใช้เวลา 3–15 นาที ตัวเครื่องอาจอุ่นขึ้นชั่วคราว ควรเสียบชาร์จระหว่างทำ ต้องการเริ่มหรือไม่?",
                        "Compiling in '${selectedMode.flagValue}' mode may use 500 MB – 3 GB+ of storage and take 3–15 minutes. Keep your device cool/charged. Start now?"
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    showConfirmDialog = false
                    onStartCompile(selectedMode, selectedScope, singleAppPackage, runBgDexoptAfter)
                }) {
                    Text(S.t(lang, "เริ่มทำงาน", "Start"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text(S.t(lang, "ยกเลิก", "Cancel"))
                }
            }
        )
    }
}
