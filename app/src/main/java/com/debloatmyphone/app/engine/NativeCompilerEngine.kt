package com.debloatmyphone.app.engine

import com.debloatmyphone.app.core.PrivilegeManager
import com.debloatmyphone.app.model.CompileMode
import com.debloatmyphone.app.model.CompileProgress
import com.debloatmyphone.app.model.CompileScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class NativeCompilerEngine(
    private val privilegeManager: PrivilegeManager
) {

    suspend fun readCompileFilters(): Map<String, String> = withContext(Dispatchers.IO) {
        val res = privilegeManager.execute("dumpsys package dexopt", recordLog = false)
        if (!res.isSuccess || res.stdout.isBlank()) return@withContext emptyMap()

        val result = mutableMapOf<String, String>()
        var currentPkg: String? = null
        val pkgRegex = Regex("^Package \\[([^\\]]+)]")
        val statusRegex = Regex("status=([a-zA-Z0-9_-]+)")

        for (line in res.stdout.lineSequence()) {
            val trimmed = line.trim()
            val pkgMatch = pkgRegex.find(trimmed)
            if (pkgMatch != null) {
                currentPkg = pkgMatch.groupValues[1]
                continue
            }
            if (currentPkg != null && trimmed.contains("status=")) {
                val statusMatch = statusRegex.find(trimmed)
                if (statusMatch != null) {
                    result[currentPkg!!] = statusMatch.groupValues[1]
                    currentPkg = null
                }
            }
        }
        result
    }

    suspend fun resolveTargetPackages(
        scope: CompileScope,
        singlePackage: String?
    ): List<String> = withContext(Dispatchers.IO) {
        when (scope) {
            CompileScope.SINGLE_APP -> listOfNotNull(singlePackage?.takeIf { it.isNotBlank() })
            CompileScope.USER_APPS -> {
                val res = privilegeManager.execute("pm list packages -3", recordLog = false)
                res.stdout.lines()
                    .mapNotNull { it.removePrefix("package:").trim().takeIf { p -> p.isNotEmpty() } }
                    .sorted()
            }
            CompileScope.ALL_APPS -> {
                val res = privilegeManager.execute("pm list packages", recordLog = false)
                res.stdout.lines()
                    .mapNotNull { it.removePrefix("package:").trim().takeIf { p -> p.isNotEmpty() } }
                    .sorted()
            }
        }
    }

    suspend fun compilePackages(
        packages: List<String>,
        mode: CompileMode,
        runBgDexoptAfter: Boolean,
        onProgress: (CompileProgress) -> Unit
    ): CompileProgress = withContext(Dispatchers.IO) {
        val startMs = System.currentTimeMillis()
        var success = 0
        var failed = 0
        var skipped = 0
        val total = packages.size

        for ((idx, pkg) in packages.withIndex()) {
            currentCoroutineContext().ensureActive()

            onProgress(
                CompileProgress(
                    isRunning = true,
                    currentIndex = idx + 1,
                    totalCount = total,
                    currentPackage = pkg,
                    successCount = success,
                    failedCount = failed,
                    skippedCount = skipped,
                    lastMessage = "Compiling $pkg (${mode.flagValue})...",
                    elapsedMs = System.currentTimeMillis() - startMs
                )
            )

            val res = privilegeManager.execute(
                command = "cmd package compile -m ${mode.flagValue} -f $pkg",
                recordLog = (total <= 15 || idx == 0 || idx == total - 1)
            )
            val combined = res.combinedOutput.lowercase()
            when {
                res.isSuccess && combined.contains("success") -> success++
                res.isSuccess -> skipped++
                else -> failed++
            }
        }

        if (runBgDexoptAfter && packages.size > 1) {
            currentCoroutineContext().ensureActive()
            privilegeManager.execute("cmd package bg-dexopt-job")
        }

        val finalProgress = CompileProgress(
            isRunning = false,
            currentIndex = total,
            totalCount = total,
            currentPackage = "",
            successCount = success,
            failedCount = failed,
            skippedCount = skipped,
            lastMessage = "Done: $success compiled, $skipped skipped, $failed failed",
            isFinished = true,
            elapsedMs = System.currentTimeMillis() - startMs
        )
        onProgress(finalProgress)
        finalProgress
    }
}
