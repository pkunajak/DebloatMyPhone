package com.debloatmyphone.app.core

import android.content.Context
import com.debloatmyphone.app.model.AppLanguage
import com.debloatmyphone.app.model.CommandLogEntry
import com.debloatmyphone.app.model.SnapshotMetrics
import com.debloatmyphone.app.model.ThemeMode
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("debloat_prefs", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    var language: AppLanguage
        get() = runCatching {
            AppLanguage.valueOf(prefs.getString("language", AppLanguage.TH.name) ?: AppLanguage.TH.name)
        }.getOrDefault(AppLanguage.TH)
        set(value) = prefs.edit().putString("language", value.name).apply()

    var themeMode: ThemeMode
        get() = runCatching {
            ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
        set(value) = prefs.edit().putString("theme_mode", value.name).apply()

    var expertRootMode: Boolean
        get() = prefs.getBoolean("expert_root_mode", false)
        set(value) = prefs.edit().putBoolean("expert_root_mode", value).apply()

    fun loadBaseline(): SnapshotMetrics? {
        val raw = prefs.getString("baseline_snapshot", null) ?: return null
        return runCatching { json.decodeFromString<SnapshotMetrics>(raw) }.getOrNull()
    }

    fun saveBaseline(snapshot: SnapshotMetrics) {
        val raw = json.encodeToString(snapshot)
        prefs.edit().putString("baseline_snapshot", raw).apply()
    }

    fun loadLogs(): List<CommandLogEntry> {
        val raw = prefs.getString("command_logs", null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<CommandLogEntry>>(raw) }.getOrDefault(emptyList())
    }

    fun saveLogs(logs: List<CommandLogEntry>) {
        val raw = json.encodeToString(logs.take(200))
        prefs.edit().putString("command_logs", raw).apply()
    }
}
