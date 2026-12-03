package com.debloatmyphone.app

import com.debloatmyphone.app.data.BloatwareCatalog
import com.debloatmyphone.app.data.HeuristicScanner
import com.debloatmyphone.app.model.BloatCategory
import com.debloatmyphone.app.model.RiskLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BloatwareCatalogTest {

    @Test
    fun catalogContainsAllRequestedExamplePackages() {
        val expectedPackages = listOf(
            "com.miui.msa.global",
            "com.miui.analytics",
            "com.xiaomi.mipicks",
            "com.miui.hybrid",
            "com.miui.hybrid.accessory",
            "com.miui.bugreport",
            "com.facebook.services",
            "com.facebook.system",
            "com.facebook.appmanager",
            "com.xiaomi.glgm",
            "com.miui.yellowpage",
            "com.booking",
            "com.google.android.videos",
            "com.google.android.apps.tachyon"
        )
        for (pkg in expectedPackages) {
            assertNotNull("Missing catalog entry for $pkg", BloatwareCatalog.find(pkg))
        }
    }

    @Test
    fun criticalSystemAppsAreMarkedDanger() {
        val sysUi = BloatwareCatalog.find("com.android.systemui")
        assertNotNull(sysUi)
        assertEquals(RiskLevel.DANGER, sysUi?.riskLevel)

        val secCenter = BloatwareCatalog.find("com.miui.securitycenter")
        assertNotNull(secCenter)
        assertEquals(RiskLevel.DANGER, secCenter?.riskLevel)
    }

    @Test
    fun catalogCoversAllSevenCoreCategories() {
        val categories = BloatwareCatalog.entries.map { it.category }.toSet()
        assertTrue(BloatCategory.ADS in categories)
        assertTrue(BloatCategory.TELEMETRY in categories)
        assertTrue(BloatCategory.OEM_STORE in categories)
        assertTrue(BloatCategory.BACKGROUND_HYBRID in categories)
        assertTrue(BloatCategory.BUG_REPORT in categories)
        assertTrue(BloatCategory.FACEBOOK in categories)
        assertTrue(BloatCategory.PARTNER_GAMES in categories)
    }

    @Test
    fun heuristicScannerFlagsUnknownAdAndTelemetryPackagesButSkipsCritical() {
        assertNotNull(HeuristicScanner.inspect("com.oem.adservice.stub", isSystemApp = true))
        assertNotNull(HeuristicScanner.inspect("com.vendor.telemetry.agent", isSystemApp = true))
        assertNull(HeuristicScanner.inspect("com.android.systemui", isSystemApp = true))
        assertNull(HeuristicScanner.inspect("com.debloatmyphone.app", isSystemApp = false))
    }
}
