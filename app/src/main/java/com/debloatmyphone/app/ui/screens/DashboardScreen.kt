package com.debloatmyphone.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.debloatmyphone.app.core.S
import com.debloatmyphone.app.model.AppLanguage
import com.debloatmyphone.app.model.FirmwareInfo
import com.debloatmyphone.app.model.InstalledAppItem
import com.debloatmyphone.app.model.PrivilegeMode
import com.debloatmyphone.app.model.RiskLevel
import com.debloatmyphone.app.ui.theme.CautionAmber
import com.debloatmyphone.app.ui.theme.DangerRed
import com.debloatmyphone.app.ui.theme.RootPurple
import com.debloatmyphone.app.ui.theme.SafeGreen
import com.debloatmyphone.app.ui.theme.ShizukuBlue

@Composable
fun DashboardScreen(
    lang: AppLanguage,
    firmware: FirmwareInfo,
    privilegeMode: PrivilegeMode,
    shizukuRunning: Boolean,
    shizukuGranted: Boolean,
    installedApps: List<InstalledAppItem>,
    onRefresh: () -> Unit,
    onRequestShizuku: () -> Unit,
    onNavigateTab: (Int) -> Unit
) {
    val activeBloatCount = installedApps.count {
        it.isEnabled && ((it.catalogEntry != null && it.catalogEntry.riskLevel != RiskLevel.DANGER) || it.heuristicReasonTh != null)
    }
    val nativeCount = installedApps.count {
        it.compileFilter == "speed" || it.compileFilter == "everything" || it.compileFilter == "speed-profile"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // Privilege Banner
        item {
            val (badgeColor, title, subtitle) = when (privilegeMode) {
                PrivilegeMode.ROOT -> Triple(
                    RootPurple,
                    S.t(lang, "โหมดสิทธิ์ระบบ: Root (su)", "Privilege Mode: Root (su)"),
                    S.t(lang, "พร้อมใช้งานครบทุกความสามารถ (Shizuku/Root)", "Full system capabilities unlocked.")
                )
                PrivilegeMode.SHIZUKU -> Triple(
                    ShizukuBlue,
                    S.t(lang, "โหมดสิทธิ์ระบบ: Shizuku (ไม่ต้อง Root)", "Privilege Mode: Shizuku (Non-Root)"),
                    S.t(lang, "พร้อม Freeze/ถอน Bloatware, ล้างแคช และแปลง Native Code", "Ready to debloat, trim caches, and AOT compile.")
                )
                PrivilegeMode.LIMITED -> Triple(
                    CautionAmber,
                    S.t(lang, "โหมดอ่านอย่างเดียว (ยังไม่ได้รับสิทธิ์ระบบ)", "Limited Mode (Unprivileged)"),
                    if (shizukuRunning && !shizukuGranted) {
                        S.t(lang, "พบ Shizuku กำลังทำงาน — กดปุ่มด้านล่างเพื่ออนุญาตสิทธิ์", "Shizuku is running — tap below to grant permission.")
                    } else {
                        S.t(lang, "เปิดแอป Shizuku ด้วย Wireless Debugging เพื่อใช้งาน Freeze/Compile", "Start Shizuku via Wireless Debugging to unlock system actions.")
                    }
                )
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = badgeColor.copy(alpha = 0.12f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (privilegeMode == PrivilegeMode.LIMITED) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = badgeColor
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
                    if (privilegeMode == PrivilegeMode.LIMITED) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = S.t(
                                lang,
                                "สำหรับ Xiaomi/HyperOS/MIUI: หาก Shizuku แจ้งว่า 'การอนุญาตของ adb นั้นจำกัด' ให้เข้าไปเปิด \"การแก้ไขข้อบกพร่อง USB (การตั้งค่าความปลอดภัย)\" ในเมนู ตัวเลือกนักพัฒนา แล้วรีสตาร์ท Shizuku",
                                "For Xiaomi/MIUI/HyperOS: If Shizuku says 'Permission of adb is limited', enable 'USB debugging (Security settings)' in Developer Options and restart Shizuku."
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (privilegeMode == PrivilegeMode.LIMITED && shizukuRunning && !shizukuGranted) {
                            Button(onClick = onRequestShizuku) {
                                Text(S.t(lang, "ขอสิทธิ์ Shizuku", "Grant Shizuku"))
                            }
                        }
                        FilledTonalButton(onClick = onRefresh) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(S.t(lang, "สแกนระบบใหม่", "Re-scan"))
                        }
                    }
                }
            }
        }

        // Health Score & Quick Summary
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = S.t(lang, "คะแนนสุขภาพเครื่อง", "Device Health Score"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${firmware.brand.uppercase()} ${firmware.model}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val scoreColor = when {
                            firmware.healthScore >= 80 -> SafeGreen
                            firmware.healthScore >= 60 -> CautionAmber
                            else -> DangerRed
                        }
                        Text(
                            text = "${firmware.healthScore}/100",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (firmware.healthScore / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onNavigateTab(1) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(S.t(lang, "Bloatware ($activeBloatCount)", "Bloat ($activeBloatCount)"))
                        }
                        FilledTonalButton(
                            onClick = { onNavigateTab(3) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(S.t(lang, "Native ($nativeCount)", "Native ($nativeCount)"))
                        }
                    }
                }
            }
        }

        // Hardware Status Card (RAM / Storage / Battery)
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = S.t(lang, "สุขภาพฮาร์ดแวร์และทรัพยากร", "Hardware & Resource Health"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    val ramUsed = (firmware.ramTotalBytes - firmware.ramAvailBytes).coerceAtLeast(0L)
                    val ramRatio = if (firmware.ramTotalBytes > 0) ramUsed.toFloat() / firmware.ramTotalBytes else 0f
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RAM: ${S.t(lang, "ว่าง", "Free")} ${S.formatBytes(firmware.ramAvailBytes)} / ${S.formatBytes(firmware.ramTotalBytes)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            LinearProgressIndicator(progress = { ramRatio.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                        }
                    }

                    val storUsed = (firmware.storageTotalBytes - firmware.storageAvailBytes).coerceAtLeast(0L)
                    val storRatio = if (firmware.storageTotalBytes > 0) storUsed.toFloat() / firmware.storageTotalBytes else 0f
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${S.t(lang, "พื้นที่ว่าง", "Free Storage")}: ${S.formatBytes(firmware.storageAvailBytes)} / ${S.formatBytes(firmware.storageTotalBytes)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            LinearProgressIndicator(progress = { storRatio.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${S.t(lang, "แบตเตอรี่", "Battery")}: ${firmware.batteryLevel}% | ${firmware.batteryTempC}°C | ${firmware.batteryHealthLabel}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Firmware Inspector Card
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = S.t(lang, "ผลการตรวจสอบเฟิร์มแวร์ (Firmware Inspector)", "Firmware Inspector"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (firmware.isSecurityPatchOutdated) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CautionAmber.copy(alpha = 0.14f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = CautionAmber)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = S.t(
                                        lang,
                                        "คำเตือน: แพตช์ความปลอดภัยเก่ากว่า ${firmware.securityPatchAgeDays ?: 180} วัน ควรอัปเดตเฟิร์มแวร์หากมีให้อัปเดต",
                                        "Warning: Security patch is ${firmware.securityPatchAgeDays ?: 180}+ days old."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CautionAmber
                                )
                            }
                        }
                    }

                    HorizontalDivider()
                    FirmwareRow(S.t(lang, "รอม / อินเทอร์เฟซ", "OEM ROM"), "${firmware.romName} ${firmware.romVersion}")
                    FirmwareRow("Android", "${firmware.androidVersion} (API ${firmware.sdkInt})")
                    FirmwareRow(
                        S.t(lang, "แพตช์ความปลอดภัย", "Security Patch"),
                        "${firmware.securityPatch}${firmware.securityPatchAgeDays?.let { " ($it d)" } ?: ""}"
                    )
                    FirmwareRow("Kernel", firmware.kernelVersion)
                    FirmwareRow("SELinux", firmware.selinuxMode)
                    FirmwareRow("Bootloader", "${firmware.bootloaderState} (${firmware.verifiedBootState})")
                    FirmwareRow("Project Treble / Slot", "${firmware.trebleSupported} / ${firmware.abSlot}")
                    FirmwareRow("Fingerprint", firmware.buildFingerprint)
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun FirmwareRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}
