package com.debloatmyphone.app.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Upload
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.debloatmyphone.app.model.BloatCategory
import com.debloatmyphone.app.model.InstalledAppItem
import com.debloatmyphone.app.model.RiskLevel
import com.debloatmyphone.app.ui.MainViewModel
import com.debloatmyphone.app.ui.theme.CautionAmber
import com.debloatmyphone.app.ui.theme.DangerRed
import com.debloatmyphone.app.ui.theme.SafeGreen

private enum class BloatFilter {
    DETECTED_BLOAT,
    DISABLED_OR_REMOVED,
    ALL_SYSTEM_AND_USER,
    CAT_ADS,
    CAT_TELEMETRY,
    CAT_OEM_STORE,
    CAT_HYBRID,
    CAT_BUG_REPORT,
    CAT_FACEBOOK,
    CAT_PARTNER
}

@Composable
fun BloatwareScreen(
    lang: AppLanguage,
    installedApps: List<InstalledAppItem>,
    onFreeze: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onRestore: (String) -> Unit,
    onBatchAction: (List<String>, MainViewModel.BloatAction) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(BloatFilter.DETECTED_BLOAT) }
    var selectedPackages by remember { mutableStateOf(setOf<String>()) }
    var pendingConfirm by remember { mutableStateOf<Pair<InstalledAppItem, MainViewModel.BloatAction>?>(null) }
    var pendingBatchConfirm by remember { mutableStateOf<MainViewModel.BloatAction?>(null) }

    val filteredApps = remember(installedApps, searchQuery, filter) {
        installedApps.filter { app ->
            val matchesFilter = when (filter) {
                BloatFilter.DETECTED_BLOAT -> app.catalogEntry != null || app.heuristicReasonTh != null
                BloatFilter.DISABLED_OR_REMOVED -> !app.isEnabled || !app.isInstalledForUser
                BloatFilter.ALL_SYSTEM_AND_USER -> true
                BloatFilter.CAT_ADS -> app.catalogEntry?.category == BloatCategory.ADS
                BloatFilter.CAT_TELEMETRY -> app.catalogEntry?.category == BloatCategory.TELEMETRY
                BloatFilter.CAT_OEM_STORE -> app.catalogEntry?.category == BloatCategory.OEM_STORE
                BloatFilter.CAT_HYBRID -> app.catalogEntry?.category == BloatCategory.BACKGROUND_HYBRID
                BloatFilter.CAT_BUG_REPORT -> app.catalogEntry?.category == BloatCategory.BUG_REPORT
                BloatFilter.CAT_FACEBOOK -> app.catalogEntry?.category == BloatCategory.FACEBOOK
                BloatFilter.CAT_PARTNER -> app.catalogEntry?.category == BloatCategory.PARTNER_GAMES
            }
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                app.appName.lowercase().contains(q) ||
                app.packageName.lowercase().contains(q)
            matchesFilter && matchesSearch
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search + Backup/Import bar
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(S.t(lang, "ค้นหาชื่อแอป หรือ package name...", "Search app name or package...")) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onExportJson, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Upload, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "ส่งออก JSON", "Export JSON"))
                }
                OutlinedButton(onClick = onImportJson, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(S.t(lang, "นำเข้า JSON", "Import JSON"))
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChipItem(filter == BloatFilter.DETECTED_BLOAT, S.t(lang, "Bloatware ที่พบ", "Detected Bloat")) { filter = BloatFilter.DETECTED_BLOAT }
                FilterChipItem(filter == BloatFilter.DISABLED_OR_REMOVED, S.t(lang, "ที่ปิด/ถอนไว้", "Frozen/Removed")) { filter = BloatFilter.DISABLED_OR_REMOVED }
                FilterChipItem(filter == BloatFilter.CAT_ADS, S.t(lang, "โฆษณา", "Ads")) { filter = BloatFilter.CAT_ADS }
                FilterChipItem(filter == BloatFilter.CAT_TELEMETRY, S.t(lang, "แทร็กเกอร์", "Telemetry")) { filter = BloatFilter.CAT_TELEMETRY }
                FilterChipItem(filter == BloatFilter.CAT_OEM_STORE, S.t(lang, "สโตร์ยี่ห้อ", "OEM Stores")) { filter = BloatFilter.CAT_OEM_STORE }
                FilterChipItem(filter == BloatFilter.CAT_HYBRID, "Quick/Hybrid") { filter = BloatFilter.CAT_HYBRID }
                FilterChipItem(filter == BloatFilter.CAT_BUG_REPORT, "BugReport") { filter = BloatFilter.CAT_BUG_REPORT }
                FilterChipItem(filter == BloatFilter.CAT_FACEBOOK, "Facebook") { filter = BloatFilter.CAT_FACEBOOK }
                FilterChipItem(filter == BloatFilter.CAT_PARTNER, S.t(lang, "เกม/พาร์ทเนอร์", "Partner/Games")) { filter = BloatFilter.CAT_PARTNER }
                FilterChipItem(filter == BloatFilter.ALL_SYSTEM_AND_USER, S.t(lang, "ทุกแอปในเครื่อง", "All Apps")) { filter = BloatFilter.ALL_SYSTEM_AND_USER }
            }
        }

        // Batch bar
        if (selectedPackages.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = S.t(lang, "เลือก ${selectedPackages.size} รายการ", "${selectedPackages.size} selected"),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { pendingBatchConfirm = MainViewModel.BloatAction.FREEZE }) {
                        Text("Freeze")
                    }
                    TextButton(onClick = { pendingBatchConfirm = MainViewModel.BloatAction.UNINSTALL }) {
                        Text(S.t(lang, "ถอน", "Uninstall"))
                    }
                    TextButton(onClick = { selectedPackages = emptySet() }) {
                        Text(S.t(lang, "ล้าง", "Clear"))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredApps.isEmpty()) {
                item {
                    Text(
                        text = S.t(lang, "ไม่พบรายการที่ตรงกับตัวกรอง", "No matching packages found."),
                        modifier = Modifier.padding(vertical = 24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(filteredApps, key = { it.packageName }) { app ->
                BloatAppCard(
                    lang = lang,
                    app = app,
                    checked = app.packageName in selectedPackages,
                    onToggleSelect = {
                        selectedPackages = if (app.packageName in selectedPackages) {
                            selectedPackages - app.packageName
                        } else {
                            selectedPackages + app.packageName
                        }
                    },
                    onFreeze = {
                        val risk = app.catalogEntry?.riskLevel ?: RiskLevel.CAUTION
                        if (risk == RiskLevel.SAFE) onFreeze(app.packageName)
                        else pendingConfirm = app to MainViewModel.BloatAction.FREEZE
                    },
                    onUninstall = {
                        pendingConfirm = app to MainViewModel.BloatAction.UNINSTALL
                    },
                    onRestore = { onRestore(app.packageName) }
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    pendingConfirm?.let { (app, action) ->
        val risk = app.catalogEntry?.riskLevel ?: RiskLevel.CAUTION
        val warningBody = app.catalogEntry?.let {
            if (lang == AppLanguage.TH) it.impactTh else it.impactEn
        } ?: S.t(
            lang,
            "แอปนี้ไม่ได้อยู่ในรายชื่อยืนยันความปลอดภัย กรุณาตรวจสอบให้แน่ใจก่อนดำเนินการ (แนะนำ Freeze ก่อนถอนการติดตั้ง)",
            "This package is not in the verified safe catalog. Freezing first is recommended."
        )
        AlertDialog(
            onDismissRequest = { pendingConfirm = null },
            title = {
                Text(
                    text = S.t(lang, "คำเตือน: ${risk.labelTh}", "Warning: ${risk.labelEn}"),
                    color = if (risk == RiskLevel.DANGER) DangerRed else CautionAmber
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${app.appName} (${app.packageName})", fontWeight = FontWeight.Bold)
                    Text(warningBody)
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (risk == RiskLevel.DANGER) DangerRed else MaterialTheme.colorScheme.primary
                    ),
                    onClick = {
                        pendingConfirm = null
                        if (action == MainViewModel.BloatAction.FREEZE) onFreeze(app.packageName)
                        else onUninstall(app.packageName)
                    }
                ) {
                    Text(S.t(lang, "ยืนยันดำเนินการ", "Proceed"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingConfirm = null }) {
                    Text(S.t(lang, "ยกเลิก", "Cancel"))
                }
            }
        )
    }

    pendingBatchConfirm?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingBatchConfirm = null },
            title = { Text(S.t(lang, "ยืนยันการทำรายการแบบกลุ่ม", "Confirm Batch Action")) },
            text = {
                Text(
                    S.t(
                        lang,
                        "ต้องการ ${if (action == MainViewModel.BloatAction.FREEZE) "Freeze" else "ถอนการติดตั้ง (User 0)"} ทั้งหมด ${selectedPackages.size} รายการหรือไม่?",
                        "Apply ${action.name} to ${selectedPackages.size} selected package(s)?"
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    val list = selectedPackages.toList()
                    selectedPackages = emptySet()
                    pendingBatchConfirm = null
                    onBatchAction(list, action)
                }) {
                    Text(S.t(lang, "ยืนยัน", "Confirm"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingBatchConfirm = null }) {
                    Text(S.t(lang, "ยกเลิก", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun FilterChipItem(selected: Boolean, label: String, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

@Composable
private fun BloatAppCard(
    lang: AppLanguage,
    app: InstalledAppItem,
    checked: Boolean,
    onToggleSelect: () -> Unit,
    onFreeze: () -> Unit,
    onUninstall: () -> Unit,
    onRestore: () -> Unit
) {
    val catalog = app.catalogEntry
    val risk = catalog?.riskLevel
    val riskColor = when (risk) {
        RiskLevel.SAFE -> SafeGreen
        RiskLevel.CAUTION -> CautionAmber
        RiskLevel.DANGER -> DangerRed
        null -> CautionAmber
    }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = checked, onCheckedChange = { onToggleSelect() })
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.appName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (risk != null) {
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                text = if (lang == AppLanguage.TH) risk.labelTh else risk.labelEn,
                                color = riskColor,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }

            if (catalog != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "[${if (lang == AppLanguage.TH) catalog.category.titleTh else catalog.category.titleEn}] " +
                        if (lang == AppLanguage.TH) catalog.descriptionTh else catalog.descriptionEn,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = if (lang == AppLanguage.TH) catalog.impactTh else catalog.impactEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = riskColor
                )
            } else if (app.heuristicReasonTh != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = S.t(
                        lang,
                        "ตรวจพบอัตโนมัติ: ${app.heuristicReasonTh}",
                        "Heuristic: ${app.heuristicReasonEn}"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = CautionAmber
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val statusLabel = when {
                    !app.isInstalledForUser -> S.t(lang, "ถอนแล้ว (User 0)", "Uninstalled")
                    !app.isEnabled -> S.t(lang, "แช่แข็งอยู่ (Frozen)", "Frozen")
                    else -> S.t(lang, "ทำงานอยู่", "Active")
                }
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (app.isEnabled) MaterialTheme.colorScheme.primary else SafeGreen,
                    modifier = Modifier.weight(1f)
                )

                if (!app.isEnabled || !app.isInstalledForUser) {
                    FilledRestoreButton(lang, onRestore)
                } else {
                    OutlinedButton(onClick = onFreeze) {
                        Icon(Icons.Default.AcUnit, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Freeze")
                    }
                    Button(
                        onClick = onUninstall,
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(S.t(lang, "ถอน", "Remove"))
                    }
                }
            }
        }
    }
}

@Composable
private fun FilledRestoreButton(lang: AppLanguage, onRestore: () -> Unit) {
    Button(onClick = onRestore) {
        Icon(Icons.Default.Restore, contentDescription = null)
        Spacer(Modifier.width(4.dp))
        Text(S.t(lang, "กู้คืน (Restore)", "Restore"))
    }
}
