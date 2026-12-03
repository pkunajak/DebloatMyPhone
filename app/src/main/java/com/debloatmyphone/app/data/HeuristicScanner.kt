package com.debloatmyphone.app.data

object HeuristicScanner {

    data class HeuristicMatch(
        val reasonTh: String,
        val reasonEn: String
    )

    private val criticalPrefixes = listOf(
        "com.android.systemui",
        "com.android.settings",
        "com.android.phone",
        "com.android.providers.",
        "com.android.server.",
        "android",
        "com.google.android.gms",
        "com.google.android.gsf",
        "com.android.vending",
        "com.debloatmyphone.app"
    )

    private val rules: List<Pair<Regex, HeuristicMatch>> = listOf(
        Regex("(.*\\.|^)(msa|adservice|adsolution|ads|admanager)(\\..*|$)", RegexOption.IGNORE_CASE) to
            HeuristicMatch("ชื่อแพ็กเกจเกี่ยวข้องกับระบบโฆษณา", "Package name matches advertising service pattern"),
        Regex("(.*\\.|^)(analytics|telemetry|tracker|tracking|metrics|stat|daemon)(\\..*|$)", RegexOption.IGNORE_CASE) to
            HeuristicMatch("ชื่อแพ็กเกจมีรูปแบบเก็บสถิติ/Telemetry", "Package name matches telemetry/analytics pattern"),
        Regex("(.*\\.|^)(bugreport|feedback|logkit|crashreport|miservice)(\\..*|$)", RegexOption.IGNORE_CASE) to
            HeuristicMatch("ชื่อแพ็กเกจเกี่ยวข้องกับการเก็บ Log ข้อผิดพลาด", "Package name matches error/log reporting pattern"),
        Regex("(.*\\.|^)(hybrid|quickapp)(\\..*|$)", RegexOption.IGNORE_CASE) to
            HeuristicMatch("บริการ Quick Apps / Hybrid เบื้องหลัง", "Package name matches background Quick/Hybrid app pattern"),
        Regex("(.*\\.|^)(facebook|fb)(\\..*|$)", RegexOption.IGNORE_CASE) to
            HeuristicMatch("บริการเบื้องหลังในเครือ Meta / Facebook", "Package name matches Meta/Facebook component"),
        Regex("(.*\\.|^)(mipicks|appstore|appmarket|samsungapps|galaxystore)(\\..*|$)", RegexOption.IGNORE_CASE) to
            HeuristicMatch("แอปสโตร์เสริมของยี่ห้อโทรศัพท์", "Package name matches OEM app store pattern"),
        Regex("(.*\\.|^)(partner|preload|promo|yellowpage|glgm|gamecenter)(\\..*|$)", RegexOption.IGNORE_CASE) to
            HeuristicMatch("แอปพาร์ทเนอร์ เกม หรือบริการเสริมจากโรงงาน", "Package name matches partner/preload/directory pattern")
    )

    fun inspect(packageName: String, isSystemApp: Boolean): HeuristicMatch? {
        if (criticalPrefixes.any { packageName == it || packageName.startsWith(it) }) {
            return null
        }
        // Check rules primarily for system/preinstalled or suspicious third-party stubs
        for ((regex, match) in rules) {
            if (regex.containsMatchIn(packageName)) {
                return if (isSystemApp) {
                    match
                } else {
                    HeuristicMatch(
                        reasonTh = "${match.reasonTh} (แอปติดตั้งทั่วไป)",
                        reasonEn = "${match.reasonEn} (User-installed)"
                    )
                }
            }
        }
        return null
    }
}
