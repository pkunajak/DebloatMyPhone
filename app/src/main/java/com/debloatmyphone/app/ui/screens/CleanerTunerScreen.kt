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
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.debloatmyphone.app.core.S
import com.debloatmyphone.app.model.AppLanguage
import com.debloatmyphone.app.model.JunkCategory
import com.debloatmyphone.app.model.JunkScanItem
import com.debloatmyphone.app.model.TuneProfile
import com.debloatmyphone.app.model.TunerState
import com.debloatmyphone.app.ui.theme.RootPurple
import kotlin.math.roundToInt

@Composable
fun CleanerTunerScreen(
    lang: AppLanguage,
    junkItems: List<JunkScanItem>,
    hasStoragePermission: Boolean,
    hasRoot: Boolean,
    expertRootMode: Boolean,
    tunerState: TunerState,
    onRequestStoragePermission: () -> Unit,
    onRescanJunk: () -> Unit,
    onToggleJunk: (JunkCategory) -> Unit,
    onCleanJunk: () -> Unit,
    onApplyProfile: (TuneProfile) -> Unit,
    onSetAnimScale: (Float) -> Unit,
    onSetRootSwappiness: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(Modifier.height(4.dp)) }

        // Junk Cleaner Section Header
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CleaningServices, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = S.t(lang, "ล้างไฟล์ขยะและแคชระบบ", "Junk & Cache Cleaner"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    if (!hasStoragePermission) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = S.t(
                                        lang,
                                        "อนุญาตสิทธิ์เข้าถึงไฟล์ทั้งหมด (All Files Access) เพื่อสแกน .log, .tmp, .apk และโฟลเดอร์ว่างในพื้นที่เก็บข้อมูล",
                                        "Grant All Files Access to scan .log, .tmp, leftover APKs, and empty folders."
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(Modifier.height(6.dp))
                                OutlinedButton(onClick = onRequestStoragePermission) {
                                    Text(S.t(lang, "เปิดหน้าอนุญาตสิทธิ์ไฟล์", "Grant Storage Permission"))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onRescanJunk, modifier = Modifier.weight(1f)) {
                            Text(S.t(lang, "สแกนขยะใหม่", "Re-scan Junk"))
                        }
                        Button(
                            onClick = onCleanJunk,
                            enabled = junkItems.any { it.selected },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(S.t(lang, "ล้างรายการที่เลือก", "Clean Selected"))
                        }
                    }
                }
            }
        }

        items(junkItems, key = { it.category.name }) { item ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.selected,
                        onCheckedChange = { onToggleJunk(item.category) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.TH) item.titleTh else item.titleEn,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (item.requiresRoot) RootPurple else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (lang == AppLanguage.TH) item.descriptionTh else item.descriptionEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val infoText = if (item.category == JunkCategory.APP_CACHES) {
                            S.t(lang, "ล้าง Cache ของทุกแอปด้วยระบบ Android", "System-wide app cache trim")
                        } else {
                            "${item.itemCount} ${S.t(lang, "รายการ", "items")} • ${S.formatBytes(item.totalBytes)}"
                        }
                        Text(
                            text = infoText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Performance Tuner Section
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = S.t(lang, "Tune ประสิทธิภาพเครื่อง", "Performance Tuner"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = S.t(lang, "โปรไฟล์สำเร็จรูป (กดใช้หรือคืนค่าเดิมได้ในคลิกเดียว)", "One-Tap Tuning Presets"),
                        style = MaterialTheme.typography.labelMedium
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        TuneProfile.entries.forEach { profile ->
                            val selected = tunerState.activeProfile == profile
                            FilterChip(
                                selected = selected,
                                onClick = { onApplyProfile(profile) },
                                label = {
                                    Text(if (lang == AppLanguage.TH) profile.labelTh else profile.labelEn)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Text(
                        text = S.t(
                            lang,
                            "ความเร็ว Animation ปัจจุบัน: ${tunerState.windowAnimScale}x",
                            "Current Animation Scale: ${tunerState.windowAnimScale}x"
                        ),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0f, 0.5f, 1.0f).forEach { scale ->
                            OutlinedButton(
                                onClick = { onSetAnimScale(scale) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (scale == 0f) S.t(lang, "ปิด (0x)", "Off") else "${scale}x")
                            }
                        }
                    }
                }
            }
        }

        // Expert Root Mode Panel (Hidden unless Root is detected AND user turned Expert Root Mode ON)
        if (hasRoot && expertRootMode) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RootPurple.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    var swapSlider by remember(tunerState.rootSwappiness) {
                        mutableFloatStateOf((tunerState.rootSwappiness ?: 60).toFloat())
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = S.t(lang, "[ROOT] โหมดผู้เชี่ยวชาญ (Kernel / ZRAM)", "[ROOT] Expert Kernel & Memory Tuning"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = RootPurple
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "ZRAM: ${S.formatBytes(tunerState.rootZramBytes ?: 0L)} | vm.swappiness=${swapSlider.roundToInt()}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Slider(
                            value = swapSlider,
                            onValueChange = { swapSlider = it },
                            valueRange = 10f..100f
                        )
                        Button(onClick = { onSetRootSwappiness(swapSlider.roundToInt()) }) {
                            Text(S.t(lang, "บันทึกค่า Swappiness", "Apply Swappiness"))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
