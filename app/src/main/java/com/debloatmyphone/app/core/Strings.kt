package com.debloatmyphone.app.core

import com.debloatmyphone.app.model.AppLanguage

object S {
    fun t(lang: AppLanguage, th: String, en: String): String =
        if (lang == AppLanguage.TH) th else en

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format("%.2f GB", bytes / gb)
            bytes >= mb -> String.format("%.1f MB", bytes / mb)
            bytes >= kb -> String.format("%.1f KB", bytes / kb)
            else -> "$bytes B"
        }
    }
}
