package com.debloatmyphone.app.engine

import com.debloatmyphone.app.core.PrivilegeManager
import com.debloatmyphone.app.model.TuneProfile
import com.debloatmyphone.app.model.TunerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class PerformanceTunerEngine(
    private val privilegeManager: PrivilegeManager
) {

    suspend fun readCurrentState(hasRoot: Boolean, expertRootMode: Boolean): TunerState =
        withContext(Dispatchers.IO) {
            val res = privilegeManager.execute(
                "settings get global window_animation_scale; " +
                    "settings get global transition_animation_scale; " +
                    "settings get global animator_duration_scale",
                recordLog = false
            )
            val lines = res.stdout.lines().map { it.trim() }
            val w = lines.getOrNull(0)?.toFloatOrNull() ?: 1.0f
            val t = lines.getOrNull(1)?.toFloatOrNull() ?: 1.0f
            val a = lines.getOrNull(2)?.toFloatOrNull() ?: 1.0f

            val profile = when {
                w == 0f && t == 0f -> TuneProfile.PERFORMANCE
                w == 0.5f && t == 0.5f -> TuneProfile.BALANCED
                w == 1.0f && t == 1.0f && a == 1.0f -> TuneProfile.DEFAULT
                else -> TuneProfile.BALANCED
            }

            var swappiness: Int? = null
            var zramBytes: Long? = null
            if (hasRoot && expertRootMode) {
                val swapRes = privilegeManager.execute("cat /proc/sys/vm/swappiness", requireRoot = true, recordLog = false)
                swappiness = swapRes.stdout.trim().toIntOrNull()
                val zramStr = runCatching { File("/sys/block/zram0/disksize").readText().trim() }.getOrNull()
                    ?: privilegeManager.execute("cat /sys/block/zram0/disksize 2>/dev/null", requireRoot = true, recordLog = false).stdout.trim()
                zramBytes = zramStr.toLongOrNull()
            }

            TunerState(
                windowAnimScale = w,
                transitionAnimScale = t,
                animatorDurationScale = a,
                activeProfile = profile,
                rootSwappiness = swappiness,
                rootZramBytes = zramBytes
            )
        }

    suspend fun setAnimationScales(window: Float, transition: Float, animator: Float): Boolean {
        val cmd = "settings put global window_animation_scale $window && " +
            "settings put global transition_animation_scale $transition && " +
            "settings put global animator_duration_scale $animator"
        return privilegeManager.execute(cmd).isSuccess
    }

    suspend fun applyProfile(
        profile: TuneProfile,
        heavyOrBloatPackages: List<String>
    ): Boolean = withContext(Dispatchers.IO) {
        when (profile) {
            TuneProfile.PERFORMANCE -> {
                val animOk = setAnimationScales(0.0f, 0.0f, 0.0f)
                // Restrict background standby for known bloat/heavy targets & force-stop them
                heavyOrBloatPackages.take(30).forEach { pkg ->
                    privilegeManager.execute("am set-standby-bucket $pkg restricted", recordLog = false)
                    privilegeManager.execute("am force-stop $pkg", recordLog = false)
                }
                privilegeManager.execute("am kill-all")
                animOk
            }
            TuneProfile.BALANCED -> {
                val animOk = setAnimationScales(0.5f, 0.5f, 0.5f)
                heavyOrBloatPackages.take(20).forEach { pkg ->
                    privilegeManager.execute("am set-standby-bucket $pkg rare", recordLog = false)
                }
                animOk
            }
            TuneProfile.BATTERY -> {
                val animOk = setAnimationScales(0.5f, 0.5f, 0.5f)
                heavyOrBloatPackages.take(30).forEach { pkg ->
                    privilegeManager.execute("am set-standby-bucket $pkg restricted", recordLog = false)
                    privilegeManager.execute("am force-stop $pkg", recordLog = false)
                }
                privilegeManager.execute("cmd deviceidle force-idle")
                animOk
            }
            TuneProfile.DEFAULT -> {
                val animOk = setAnimationScales(1.0f, 1.0f, 1.0f)
                heavyOrBloatPackages.take(30).forEach { pkg ->
                    privilegeManager.execute("am set-standby-bucket $pkg active", recordLog = false)
                }
                privilegeManager.execute("cmd deviceidle unforce")
                animOk
            }
        }
    }

    suspend fun restrictBackgroundPackage(packageName: String): Boolean {
        val r1 = privilegeManager.execute("am set-standby-bucket $packageName restricted")
        val r2 = privilegeManager.execute("am force-stop $packageName")
        return r1.isSuccess || r2.isSuccess
    }

    suspend fun setRootSwappiness(value: Int): Boolean {
        val clamped = value.coerceIn(10, 100)
        return privilegeManager.execute("sysctl -w vm.swappiness=$clamped", requireRoot = true).isSuccess
    }
}
