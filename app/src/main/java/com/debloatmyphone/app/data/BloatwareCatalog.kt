package com.debloatmyphone.app.data

import com.debloatmyphone.app.model.BloatCategory
import com.debloatmyphone.app.model.BloatPackageEntry
import com.debloatmyphone.app.model.RiskLevel

object BloatwareCatalog {

    val entries: List<BloatPackageEntry> = listOf(
        // ==================== 1. ADS (บริการโฆษณา) ====================
        BloatPackageEntry(
            packageName = "com.miui.msa.global",
            displayName = "MIUI System Ads (MSA)",
            brandTag = "Xiaomi",
            category = BloatCategory.ADS,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ระบบโฆษณาแฝงในหน้าจอระบบของ MIUI / HyperOS",
            descriptionEn = "Core system ad-serving daemon for MIUI / HyperOS apps.",
            impactTh = "ปลอดภัยในการปิด — ช่วยลดโฆษณาในแอประบบและประหยัดเน็ตเบื้องหลัง",
            impactEn = "Safe to disable — removes system-level ads and background ad fetching."
        ),
        BloatPackageEntry(
            packageName = "com.miui.systemAdSolution",
            displayName = "MIUI System Ad Solution",
            brandTag = "Xiaomi",
            category = BloatCategory.ADS,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ตัวให้บริการโฆษณาของระบบ Xiaomi (รุ่น ROM จีน/บางภูมิภาค)",
            descriptionEn = "Xiaomi system ad solution service (common in CN/regional ROMs).",
            impactTh = "ปลอดภัยในการปิด — ไม่กระทบการใช้งานพื้นฐานของเครื่อง",
            impactEn = "Safe to disable — no impact on core phone functionality."
        ),
        BloatPackageEntry(
            packageName = "com.xiaomi.joyose",
            displayName = "Xiaomi Joyose",
            brandTag = "Xiaomi",
            category = BloatCategory.ADS,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "บริการเบื้องหลังสำหรับโฆษณา เกม และการปรับจูนบางส่วนของ Xiaomi",
            descriptionEn = "Xiaomi service tied to ads, cloud configs, and Game Turbo telemetry.",
            impactTh = "ควรระวัง — อาจกระทบระบบ Game Turbo หรือการซิงค์บางฟีเจอร์ในเกม แนะนำให้ Freeze แทนถอน",
            impactEn = "Caution — may affect Game Turbo cloud profiles; freezing is recommended."
        ),
        BloatPackageEntry(
            packageName = "com.heytap.pictorial",
            displayName = "Lock Screen Magazine (HeyTap)",
            brandTag = "OPPO/Realme",
            category = BloatCategory.ADS,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ภาพหน้าจอล็อกพร้อมโฆษณาและคอนเทนต์อัปเดตอัตโนมัติของ OPPO/Realme",
            descriptionEn = "Rotating lock-screen ad & magazine wallpaper service on ColorOS/RealmeUI.",
            impactTh = "ปลอดภัยในการปิด — หน้าจอล็อกจะใช้ภาพพื้นหลังปกติโดยไม่โหลดโฆษณา",
            impactEn = "Safe to disable — keeps your normal lock screen wallpaper without ads."
        ),
        BloatPackageEntry(
            packageName = "com.samsung.android.app.spage",
            displayName = "Samsung Free / Daily",
            brandTag = "Samsung",
            category = BloatCategory.ADS,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "หน้าฟีดข่าวและโฆษณาด้านซ้ายของหน้าจอหลัก Samsung",
            descriptionEn = "Samsung Free news/ads feed page on OneUI launcher.",
            impactTh = "ปลอดภัยในการปิด — หน้าจอหลักยังคงใช้งานได้ตามปกติ",
            impactEn = "Safe to disable — launcher works normally without the feed."
        ),

        // ==================== 2. TELEMETRY (แทร็กเกอร์ดูดข้อมูล) ====================
        BloatPackageEntry(
            packageName = "com.miui.analytics",
            displayName = "Xiaomi MIUI Analytics",
            brandTag = "Xiaomi",
            category = BloatCategory.TELEMETRY,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "บริการเก็บข้อมูลพฤติกรรมการใช้งานและส่ง Telemetry เบื้องหลัง",
            descriptionEn = "Xiaomi background analytics & user behavior telemetry collector.",
            impactTh = "ปลอดภัยในการปิด — ลดการส่งข้อมูลและประหยัดแบต/RAM เบื้องหลัง",
            impactEn = "Safe to disable — stops background telemetry and saves battery/RAM."
        ),
        BloatPackageEntry(
            packageName = "com.miui.daemon",
            displayName = "MIUI Daemon",
            brandTag = "Xiaomi",
            category = BloatCategory.TELEMETRY,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "เซอร์วิสเบื้องหลังที่คอยเก็บสถิติระบบของ Xiaomi",
            descriptionEn = "Xiaomi background statistics & diagnostic daemon.",
            impactTh = "ปลอดภัยในการปิด — ลดการใช้ CPU/RAM ในพื้นหลัง",
            impactEn = "Safe to disable — reduces background CPU and RAM usage."
        ),
        BloatPackageEntry(
            packageName = "com.xiaomi.xmsf",
            displayName = "Xiaomi Service Framework",
            brandTag = "Xiaomi",
            category = BloatCategory.TELEMETRY,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "เฟรมเวิร์ก Push Notification และบริการเบื้องหลังของบัญชี Xiaomi",
            descriptionEn = "Xiaomi push messaging & account service framework.",
            impactTh = "ควรระวัง — หากใช้ Mi Account, Find Device หรือ Xiaomi Cloud การปิดจะทำให้ Push แจ้งเตือนไม่ทำงาน",
            impactEn = "Caution — disabling breaks Xiaomi Push, Mi Cloud sync, and Find Device."
        ),
        BloatPackageEntry(
            packageName = "com.xiaomi.mi_connect_service",
            displayName = "Xiaomi Mi Connect Service",
            brandTag = "Xiaomi",
            category = BloatCategory.TELEMETRY,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "บริการสแกนอุปกรณ์ใกล้เคียงและเชื่อมต่อข้ามอุปกรณ์ของ Xiaomi",
            descriptionEn = "Xiaomi cross-device discovery and continuity background service.",
            impactTh = "ควรระวัง — หากใช้ Mi Share / เชื่อมต่อแท็บเล็ตหรือหูฟัง Xiaomi อัตโนมัติ ไม่ควรปิด",
            impactEn = "Caution — required for Mi Share and seamless Xiaomi ecosystem pairing."
        ),
        BloatPackageEntry(
            packageName = "com.samsung.android.rubin.app",
            displayName = "Samsung Customization Service",
            brandTag = "Samsung",
            category = BloatCategory.TELEMETRY,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "บริการวิเคราะห์พฤติกรรมผู้ใช้เพื่อปรับแต่งโฆษณา/คำแนะนำของ Samsung",
            descriptionEn = "Samsung behavioral profiling and personalization telemetry service.",
            impactTh = "ปลอดภัยในการปิด — ลดการติดตามพฤติกรรมเบื้องหลัง",
            impactEn = "Safe to disable — disables behavioral tracking without hurting core apps."
        ),
        BloatPackageEntry(
            packageName = "com.coloros.ocs.opencapabilityservice",
            displayName = "ColorOS Open Capability Service",
            brandTag = "OPPO/Realme",
            category = BloatCategory.TELEMETRY,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "บริการเชื่อมต่อ API ภายในและ Telemetry ของ ColorOS",
            descriptionEn = "ColorOS internal capability & telemetry service.",
            impactTh = "ควรระวัง — แนะนำให้ทดสอบ Freeze ก่อนถอนการติดตั้ง",
            impactEn = "Caution — test by freezing before considering removal."
        ),
        BloatPackageEntry(
            packageName = "com.vivo.abe",
            displayName = "Vivo Behavior Engine",
            brandTag = "Vivo",
            category = BloatCategory.TELEMETRY,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ตัววิเคราะห์พฤติกรรมและจัดการเบื้องหลังของ Vivo",
            descriptionEn = "Vivo background behavior engine / telemetry service.",
            impactTh = "ปลอดภัยในการปิด — ไม่กระทบการใช้งานหลัก",
            impactEn = "Safe to disable — does not impact core OS functionality."
        ),

        // ==================== 3. OEM STORE (แอปสโตร์ของยี่ห้อ) ====================
        BloatPackageEntry(
            packageName = "com.xiaomi.mipicks",
            displayName = "Xiaomi GetApps",
            brandTag = "Xiaomi",
            category = BloatCategory.OEM_STORE,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ร้านค้าแอป GetApps ของ Xiaomi ที่มักแจ้งเตือนโฆษณาและอัปเดตแอปซ้ำซ้อน",
            descriptionEn = "Xiaomi GetApps store often pushing app recommendations and ads.",
            impactTh = "ปลอดภัยในการปิด — ใช้ Google Play Store แทนได้ 100% (ยกเว้นเครื่อง ROM จีนที่ต้องพึ่ง GetApps)",
            impactEn = "Safe to disable on Global ROMs — use Google Play Store instead."
        ),
        BloatPackageEntry(
            packageName = "com.sec.android.app.samsungapps",
            displayName = "Samsung Galaxy Store",
            brandTag = "Samsung",
            category = BloatCategory.OEM_STORE,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "ร้านค้าแอป Galaxy Store ของ Samsung",
            descriptionEn = "Samsung Galaxy Store for OneUI system app updates and themes.",
            impactTh = "ควรระวัง — หากปิดจะไม่สามารถอัปเดตแอปเฉพาะของ Samsung (เช่น Good Lock / Camera plugin) แนะนำให้ Freeze ไว้เปิดใช้เฉพาะตอนอัปเดต",
            impactEn = "Caution — needed to update Samsung system apps/Good Lock; freeze instead of uninstalling."
        ),
        BloatPackageEntry(
            packageName = "com.heytap.market",
            displayName = "OPPO / Realme App Market",
            brandTag = "OPPO/Realme",
            category = BloatCategory.OEM_STORE,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "แอปสโตร์ของ OPPO / Realme ที่มักมีแจ้งเตือนแนะนำแอป",
            descriptionEn = "OEM App Market on OPPO/Realme devices.",
            impactTh = "ปลอดภัยในการปิด — ใช้ Google Play Store แทนได้",
            impactEn = "Safe to disable — Google Play handles all regular app updates."
        ),
        BloatPackageEntry(
            packageName = "com.vivo.appstore",
            displayName = "Vivo V-Appstore",
            brandTag = "Vivo",
            category = BloatCategory.OEM_STORE,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ร้านค้าแอป V-Appstore ของ Vivo",
            descriptionEn = "Vivo V-Appstore preinstalled application store.",
            impactTh = "ปลอดภัยในการปิด — ใช้ Google Play Store แทนได้",
            impactEn = "Safe to disable — use Google Play Store instead."
        ),

        // ==================== 4. BACKGROUND & HYBRID (แอปเบื้องหลัง / Quick Apps) ====================
        BloatPackageEntry(
            packageName = "com.miui.hybrid",
            displayName = "MIUI Quick Apps",
            brandTag = "Xiaomi",
            category = BloatCategory.BACKGROUND_HYBRID,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "แพลตฟอร์ม Quick Apps ที่รันเว็บแอปเบื้องหลังและแทรกโฆษณา/ลิงก์ในระบบ",
            descriptionEn = "Xiaomi Quick Apps instant-app runtime often running in background.",
            impactTh = "ปลอดภัยในการปิด — ลดบริการแฝงเบื้องหลังและประหยัด RAM",
            impactEn = "Safe to disable — removes Quick Apps runtime and saves RAM."
        ),
        BloatPackageEntry(
            packageName = "com.miui.hybrid.accessory",
            displayName = "Quick Apps Service Framework",
            brandTag = "Xiaomi",
            category = BloatCategory.BACKGROUND_HYBRID,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ตัวเสริมการทำงานเบื้องหลังของ MIUI Quick Apps",
            descriptionEn = "Accessory helper package for MIUI Quick Apps.",
            impactTh = "ปลอดภัยในการปิด — ควรปิดคู่กับ com.miui.hybrid",
            impactEn = "Safe to disable alongside com.miui.hybrid."
        ),
        BloatPackageEntry(
            packageName = "com.xiaomi.midrop",
            displayName = "ShareMe (Mi Drop)",
            brandTag = "Xiaomi",
            category = BloatCategory.BACKGROUND_HYBRID,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "แอปส่งไฟล์ ShareMe ของ Xiaomi",
            descriptionEn = "Xiaomi ShareMe file transfer utility.",
            impactTh = "ปลอดภัยในการปิดหากใช้ Quick Share ของ Android แทน",
            impactEn = "Safe to disable if you use Android Quick Share instead."
        ),
        BloatPackageEntry(
            packageName = "com.miui.cloudservice",
            displayName = "Xiaomi Cloud Service",
            brandTag = "Xiaomi",
            category = BloatCategory.BACKGROUND_HYBRID,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "บริการซิงค์ Xiaomi Cloud เบื้องหลัง",
            descriptionEn = "Xiaomi Cloud sync and backup service.",
            impactTh = "ควรระวัง — หากใช้สำรองรูป/รายชื่อบน Xiaomi Cloud หรือ Find Device ห้ามปิด",
            impactEn = "Caution — breaks Xiaomi Cloud backup and Find Device if disabled."
        ),
        BloatPackageEntry(
            packageName = "com.samsung.android.bixby.agent",
            displayName = "Bixby Voice",
            brandTag = "Samsung",
            category = BloatCategory.BACKGROUND_HYBRID,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ผู้ช่วยเสียง Bixby ที่ทำงานคอยฟังคำสั่งเบื้องหลัง",
            descriptionEn = "Samsung Bixby voice assistant background agent.",
            impactTh = "ปลอดภัยในการปิดหากไม่ได้ใช้งาน Bixby",
            impactEn = "Safe to disable if you don't use Bixby."
        ),

        // ==================== 5. BUG REPORT (บริการเก็บ Log ข้อผิดพลาด) ====================
        BloatPackageEntry(
            packageName = "com.miui.bugreport",
            displayName = "MIUI Bug Report",
            brandTag = "Xiaomi",
            category = BloatCategory.BUG_REPORT,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "บริการรวบรวม Log ข้อผิดพลาดและส่งรายงานระบบของ Xiaomi",
            descriptionEn = "Xiaomi bug report & crash log collector.",
            impactTh = "ปลอดภัยในการปิด — ลดการสร้างไฟล์ Log และการใช้พื้นที่/แบตเบื้องหลัง",
            impactEn = "Safe to disable — prevents background crash log collection."
        ),
        BloatPackageEntry(
            packageName = "com.miui.miservice",
            displayName = "Xiaomi Services & Feedback",
            brandTag = "Xiaomi",
            category = BloatCategory.BUG_REPORT,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "แอปแจ้งปัญหาและส่ง Feedback/Diagnostic ของ Xiaomi",
            descriptionEn = "Xiaomi Services & Feedback diagnostic reporting app.",
            impactTh = "ปลอดภัยในการปิด — ไม่กระทบการทำงานของระบบ",
            impactEn = "Safe to disable — no impact on normal device usage."
        ),
        BloatPackageEntry(
            packageName = "com.android.traceur",
            displayName = "System Tracing",
            brandTag = "Android",
            category = BloatCategory.BUG_REPORT,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "เครื่องมือเก็บ System Trace ของ Android (Developer options)",
            descriptionEn = "Android built-in system trace logging utility.",
            impactTh = "ควรระวัง — ไม่ได้ทำงานตลอดเวลา แต่ปิดได้หากไม่ได้ใช้ดีบักระบบ",
            impactEn = "Caution — idle unless debugging; safe to leave or freeze."
        ),
        BloatPackageEntry(
            packageName = "com.oplus.logkit",
            displayName = "Oplus / ColorOS LogKit",
            brandTag = "OPPO/Realme",
            category = BloatCategory.BUG_REPORT,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "เครื่องมือเก็บ Log ระบบของ OPPO / Realme / OnePlus",
            descriptionEn = "Oplus/ColorOS diagnostic logkit.",
            impactTh = "ปลอดภัยในการปิด — ลดการทำงานเก็บ Log เบื้องหลัง",
            impactEn = "Safe to disable — stops background diagnostic logging."
        ),

        // ==================== 6. FACEBOOK (บริการเบื้องหลังของ Facebook) ====================
        BloatPackageEntry(
            packageName = "com.facebook.services",
            displayName = "Facebook Services",
            brandTag = "Meta/Facebook",
            category = BloatCategory.FACEBOOK,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "บริการเบื้องหลังของ Meta/Facebook ที่ฝังมากับเฟิร์มแวร์",
            descriptionEn = "Preinstalled Meta background service daemon.",
            impactTh = "ปลอดภัยในการปิด — แอป Facebook หลักยังใช้งานได้ปกติ และช่วยประหยัด RAM/แบต",
            impactEn = "Safe to disable — main Facebook app still works normally while saving RAM/battery."
        ),
        BloatPackageEntry(
            packageName = "com.facebook.system",
            displayName = "Facebook App Installer",
            brandTag = "Meta/Facebook",
            category = BloatCategory.FACEBOOK,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ตัวติดตั้งและอัปเดตแอปเครือ Meta เบื้องหลังแบบเงียบ",
            descriptionEn = "Silent background installer for Meta apps.",
            impactTh = "ปลอดภัยในการปิด — ป้องกันการอัปเดตหรือติดตั้งบริการ Meta เบื้องหลังนอก Play Store",
            impactEn = "Safe to disable — prevents silent Meta updates outside Google Play."
        ),
        BloatPackageEntry(
            packageName = "com.facebook.appmanager",
            displayName = "Facebook App Manager",
            brandTag = "Meta/Facebook",
            category = BloatCategory.FACEBOOK,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ตัวจัดการและกระตุ้นบริการเบื้องหลังของแอป Facebook/Instagram",
            descriptionEn = "Preinstalled Meta background app manager.",
            impactTh = "ปลอดภัยในการปิด — ประหยัดแบตและลดการปลุกเครื่องเบื้องหลัง",
            impactEn = "Safe to disable — reduces background wakelocks."
        ),
        BloatPackageEntry(
            packageName = "com.facebook.katana",
            displayName = "Facebook (Preinstalled Stub)",
            brandTag = "Meta/Facebook",
            category = BloatCategory.FACEBOOK,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "ตัวแอป Facebook ที่ติดตั้งมากับระบบ",
            descriptionEn = "Preinstalled Facebook application.",
            impactTh = "ควรระวัง — ปิดเฉพาะกรณีที่คุณไม่ได้ใช้แอป Facebook",
            impactEn = "Caution — only disable/uninstall if you do not use Facebook."
        ),

        // ==================== 7. PARTNER & GAMES (เกม / สมุดโทรศัพท์ / พาร์ทเนอร์) ====================
        BloatPackageEntry(
            packageName = "com.xiaomi.glgm",
            displayName = "Xiaomi Games (GLGM)",
            brandTag = "Xiaomi",
            category = BloatCategory.PARTNER_GAMES,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "ศูนย์รวมเกมและโฆษณาเกมที่ติดมากับเครื่อง Xiaomi",
            descriptionEn = "Xiaomi preinstalled Game Center / game promotions.",
            impactTh = "ปลอดภัยในการปิด — ไม่กระทบเกมที่ผู้ใช้ติดตั้งเอง",
            impactEn = "Safe to disable — does not affect user-installed games."
        ),
        BloatPackageEntry(
            packageName = "com.miui.yellowpage",
            displayName = "MIUI Yellow Pages",
            brandTag = "Xiaomi",
            category = BloatCategory.PARTNER_GAMES,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "บริการสมุดหน้าเหลืองและค้นหาเบอร์ร้านค้าในตัวโทรของ Xiaomi",
            descriptionEn = "Xiaomi Yellow Pages caller/business directory service.",
            impactTh = "ปลอดภัยในการปิด — แอปโทรศัพท์และรายชื่อยังใช้งานได้ปกติ",
            impactEn = "Safe to disable — Phone dialer and Contacts continue working normally."
        ),
        BloatPackageEntry(
            packageName = "com.booking",
            displayName = "Booking.com (Partner Bloatware)",
            brandTag = "Partner",
            category = BloatCategory.PARTNER_GAMES,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "แอปพาร์ทเนอร์ Booking.com ที่ติดตั้งมาล่วงหน้าในรอม",
            descriptionEn = "Preinstalled Booking.com partner bloatware.",
            impactTh = "ปลอดภัยในการถอน/ปิด — โหลดใหม่จาก Play Store ได้ทุกเมื่อ",
            impactEn = "Safe to remove — can be reinstalled from Google Play anytime."
        ),
        BloatPackageEntry(
            packageName = "com.google.android.videos",
            displayName = "Google TV / Play Movies",
            brandTag = "Google",
            category = BloatCategory.PARTNER_GAMES,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "แอปดูหนัง Google TV / Play Movies ที่ติดมากับเครื่อง",
            descriptionEn = "Preinstalled Google TV / Play Movies & TV app.",
            impactTh = "ปลอดภัยในการปิดหากไม่ได้ใช้ดูหนังผ่าน Google TV",
            impactEn = "Safe to disable if you do not use Google TV."
        ),
        BloatPackageEntry(
            packageName = "com.google.android.apps.tachyon",
            displayName = "Google Meet (Legacy Duo / Tachyon)",
            brandTag = "Google",
            category = BloatCategory.PARTNER_GAMES,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "แอปวิดีโอคอล Google Meet (ชื่อแพ็กเกจเดิม Tachyon/Duo)",
            descriptionEn = "Google Meet (formerly Duo / Tachyon) video calling app.",
            impactTh = "ควรระวัง — ปิดเฉพาะกรณีที่ไม่ได้ใช้ Google Meet โทรวิดีโอ",
            impactEn = "Caution — disable only if you do not use Google Meet."
        ),
        BloatPackageEntry(
            packageName = "com.netflix.partner.activation",
            displayName = "Netflix Partner Activation",
            brandTag = "Partner",
            category = BloatCategory.PARTNER_GAMES,
            riskLevel = RiskLevel.SAFE,
            descriptionTh = "บริการพาร์ทเนอร์แฝงของ Netflix สำหรับการติดตั้งล่วงหน้า",
            descriptionEn = "Preinstalled Netflix partner activation stub.",
            impactTh = "ปลอดภัยในการปิด — แอป Netflix ปกติจาก Play Store ใช้งานได้ตามเดิม",
            impactEn = "Safe to disable — regular Netflix app works normally."
        ),
        BloatPackageEntry(
            packageName = "com.microsoft.appmanager",
            displayName = "Your Phone Companion / Link to Windows",
            brandTag = "Partner",
            category = BloatCategory.PARTNER_GAMES,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "บริการเชื่อมต่อ Windows ของ Microsoft ที่ติดมากับเครื่อง",
            descriptionEn = "Microsoft Link to Windows background service.",
            impactTh = "ควรระวัง — ปิดได้หากไม่ได้เชื่อมมือถือกับ Windows PC",
            impactEn = "Caution — safe to disable if you don't use Link to Windows."
        ),
        BloatPackageEntry(
            packageName = "com.google.android.apps.youtube.music",
            displayName = "YouTube Music (Preload)",
            brandTag = "Google",
            category = BloatCategory.PARTNER_GAMES,
            riskLevel = RiskLevel.CAUTION,
            descriptionTh = "แอปฟังเพลง YouTube Music ที่ฝังมากับชุด GApps",
            descriptionEn = "Preinstalled YouTube Music client.",
            impactTh = "ควรระวัง — ปิดเฉพาะกรณีใช้แอปฟังเพลงอื่นแทน",
            impactEn = "Caution — disable only if you use another music player."
        ),

        // ==================== PROTECTED SYSTEM PACKAGES (คำเตือน DANGER) ====================
        BloatPackageEntry(
            packageName = "com.miui.securitycenter",
            displayName = "MIUI Security Center",
            brandTag = "Xiaomi",
            category = BloatCategory.BACKGROUND_HYBRID,
            riskLevel = RiskLevel.DANGER,
            descriptionTh = "ศูนย์ควบคุมสิทธิ์ แบตเตอรี่ และความปลอดภัยหลักของ MIUI / HyperOS",
            descriptionEn = "Core MIUI/HyperOS security, permissions, and battery manager.",
            impactTh = "อันตรายสูง! ห้ามถอนการติดตั้งเด็ดขาด บนเครื่อง Xiaomi อาจทำให้เครื่องค้าง/Bootloop ได้",
            impactEn = "HIGH DANGER! Removing this on Xiaomi devices can cause bootloops!"
        ),
        BloatPackageEntry(
            packageName = "com.android.systemui",
            displayName = "Android System UI",
            brandTag = "Android",
            category = BloatCategory.BACKGROUND_HYBRID,
            riskLevel = RiskLevel.DANGER,
            descriptionTh = "ส่วนติดต่อผู้ใช้หลักของระบบ (แถบสถานะ, หน้าจอล็อก, ปุ่มนำทาง)",
            descriptionEn = "Core Android System UI.",
            impactTh = "อันตรายสูงสุด! ห้ามปิดหรือถอนเด็ดขาด เครื่องจะใช้งานไม่ได้ทันที",
            impactEn = "CRITICAL SYSTEM APP! Disabling renders the phone unusable."
        ),
        BloatPackageEntry(
            packageName = "com.google.android.gms",
            displayName = "Google Play Services",
            brandTag = "Google",
            category = BloatCategory.BACKGROUND_HYBRID,
            riskLevel = RiskLevel.DANGER,
            descriptionTh = "บริการหลักของ Google สำหรับการล็อกอิน แจ้งเตือน และ Play Store",
            descriptionEn = "Core Google Play Services.",
            impactTh = "อันตรายสูง! การปิดจะทำให้ Play Store, YouTube, แอปธนาคาร และการแจ้งเตือนจำนวนมากพัง",
            impactEn = "HIGH DANGER! Disabling breaks Play Store, banking apps, and notifications."
        )
    )

    private val byPackage: Map<String, BloatPackageEntry> = entries.associateBy { it.packageName }

    fun find(packageName: String): BloatPackageEntry? = byPackage[packageName]
}
