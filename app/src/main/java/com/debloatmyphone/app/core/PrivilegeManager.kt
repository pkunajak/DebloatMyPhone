package com.debloatmyphone.app.core

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import com.debloatmyphone.app.BuildConfig
import com.debloatmyphone.app.IShellService
import com.debloatmyphone.app.model.CommandLogEntry
import com.debloatmyphone.app.model.PrivilegeMode
import com.debloatmyphone.app.model.ShellResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class PrivilegeManager(private val context: Context) {

    private val _hasRoot = MutableStateFlow(false)
    val hasRoot: StateFlow<Boolean> = _hasRoot.asStateFlow()

    private val _shizukuRunning = MutableStateFlow(false)
    val shizukuRunning: StateFlow<Boolean> = _shizukuRunning.asStateFlow()

    private val _shizukuGranted = MutableStateFlow(false)
    val shizukuGranted: StateFlow<Boolean> = _shizukuGranted.asStateFlow()

    private val _activeMode = MutableStateFlow(PrivilegeMode.LIMITED)
    val activeMode: StateFlow<PrivilegeMode> = _activeMode.asStateFlow()

    private val _commandLogs = MutableStateFlow<List<CommandLogEntry>>(emptyList())
    val commandLogs: StateFlow<List<CommandLogEntry>> = _commandLogs.asStateFlow()

    @Volatile
    private var shellService: IShellService? = null

    @Volatile
    private var isBound = false

    private val serviceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(context.packageName, ShellUserService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("shell")
            .debuggable(false)
            .version(BuildConfig.VERSION_CODE)
    }

    private val userServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            shellService = IShellService.Stub.asInterface(service)
            isBound = true
            updateActiveMode()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            shellService = null
            isBound = false
            updateActiveMode()
        }
    }

    suspend fun refreshCapabilities() = withContext(Dispatchers.IO) {
        val rootOk = probeRoot()
        _hasRoot.value = rootOk

        val shizukuAlive = try {
            Shizuku.pingBinder()
        } catch (_: Throwable) {
            false
        }
        _shizukuRunning.value = shizukuAlive

        val shizukuPerm = if (shizukuAlive) {
            try {
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            } catch (_: Throwable) {
                false
            }
        } else {
            false
        }
        _shizukuGranted.value = shizukuPerm

        if (shizukuAlive && shizukuPerm && shellService == null) {
            bindShizukuService()
        }
        updateActiveMode()
    }

    fun bindShizukuService() {
        try {
            if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                Shizuku.bindUserService(serviceArgs, userServiceConnection)
            }
        } catch (_: Throwable) {
        }
    }

    fun unbindShizukuService() {
        try {
            if (isBound) {
                Shizuku.unbindUserService(serviceArgs, userServiceConnection, true)
            }
        } catch (_: Throwable) {
        } finally {
            shellService = null
            isBound = false
            updateActiveMode()
        }
    }

    fun requestShizukuPermission(requestCode: Int = 1001) {
        try {
            if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(requestCode)
            }
        } catch (_: Throwable) {
        }
    }

    private fun updateActiveMode() {
        _activeMode.value = when {
            _hasRoot.value -> PrivilegeMode.ROOT
            _shizukuRunning.value && _shizukuGranted.value -> PrivilegeMode.SHIZUKU
            else -> PrivilegeMode.LIMITED
        }
    }

    private fun probeRoot(): Boolean {
        return try {
            val process = ProcessBuilder("su", "-c", "id").start()
            val out = BufferedReader(InputStreamReader(process.inputStream)).readText()
            val finished = process.waitFor(4, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                false
            } else {
                process.exitValue() == 0 && out.contains("uid=0")
            }
        } catch (_: Throwable) {
            false
        }
    }

    suspend fun execute(
        command: String,
        requireRoot: Boolean = false,
        recordLog: Boolean = true
    ): ShellResult = withContext(Dispatchers.IO) {
        val result = when {
            requireRoot -> {
                if (_hasRoot.value) {
                    runLocalProcess(listOf("su", "-c", command), PrivilegeMode.ROOT)
                } else {
                    ShellResult(-1, "", "Root access required for this command", PrivilegeMode.LIMITED)
                }
            }

            _hasRoot.value -> {
                runLocalProcess(listOf("su", "-c", command), PrivilegeMode.ROOT)
            }

            _shizukuRunning.value && _shizukuGranted.value -> {
                val svc = shellService
                if (svc != null) {
                    try {
                        val arr = svc.exec(command)
                        val code = arr.getOrNull(0)?.toIntOrNull() ?: -1
                        val out = arr.getOrNull(1).orEmpty()
                        val err = arr.getOrNull(2).orEmpty()
                        ShellResult(code, out, err, PrivilegeMode.SHIZUKU)
                    } catch (_: Throwable) {
                        runShizukuProcess(command)
                    }
                } else {
                    bindShizukuService()
                    runShizukuProcess(command)
                }
            }

            else -> {
                runLocalProcess(listOf("sh", "-c", command), PrivilegeMode.LIMITED)
            }
        }

        if (recordLog) {
            val preview = result.combinedOutput.take(240).ifBlank { "(no output)" }
            val entry = CommandLogEntry(
                timestamp = System.currentTimeMillis(),
                command = command,
                modeUsed = result.modeUsed.name,
                exitCode = result.exitCode,
                outputPreview = preview,
                success = result.isSuccess
            )
            _commandLogs.value = (listOf(entry) + _commandLogs.value).take(250)
        }

        result
    }

    fun clearLogs() {
        _commandLogs.value = emptyList()
    }

    fun restoreLogs(logs: List<CommandLogEntry>) {
        if (_commandLogs.value.isEmpty() && logs.isNotEmpty()) {
            _commandLogs.value = logs.take(250)
        }
    }

    private fun runShizukuProcess(command: String): ShellResult {
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            ).apply { isAccessible = true }
            val process = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
            awaitProcess(process, PrivilegeMode.SHIZUKU, useUnboundedWaitFor = true)
        } catch (e: Throwable) {
            val cause = e.cause?.message ?: e.message ?: "Shizuku process execution failed"
            ShellResult(-1, "", cause, PrivilegeMode.SHIZUKU)
        }
    }

    private fun runLocalProcess(cmd: List<String>, mode: PrivilegeMode): ShellResult {
        return try {
            val process = ProcessBuilder(cmd).start()
            awaitProcess(process, mode)
        } catch (e: Throwable) {
            ShellResult(-1, "", e.message ?: "Process execution failed", mode)
        }
    }

    private fun awaitProcess(
        process: Process,
        mode: PrivilegeMode,
        useUnboundedWaitFor: Boolean = false
    ): ShellResult {
        val outBuilder = StringBuilder()
        val errBuilder = StringBuilder()

        val outThread = Thread {
            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    outBuilder.append(line).append('\n')
                }
            }
        }
        val errThread = Thread {
            BufferedReader(InputStreamReader(process.errorStream)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    errBuilder.append(line).append('\n')
                }
            }
        }

        outThread.start()
        errThread.start()

        val exitCodeRef = AtomicInteger(-1)
        val finished = if (useUnboundedWaitFor) {
            // ShizukuRemoteProcess.waitFor(timeout, unit) can return early before exitCode is ready;
            // blocking on waitFor() in a bounded watchdog thread avoids IllegalThreadStateException.
            val waitThread = Thread {
                runCatching { exitCodeRef.set(process.waitFor()) }
            }
            waitThread.start()
            waitThread.join(120_000)
            if (waitThread.isAlive) {
                process.destroyForcibly()
                waitThread.interrupt()
                false
            } else {
                true
            }
        } else {
            val ok = process.waitFor(120, TimeUnit.SECONDS)
            if (!ok) {
                process.destroyForcibly()
            } else {
                exitCodeRef.set(process.exitValue())
            }
            ok
        }
        outThread.join(2000)
        errThread.join(2000)

        val code = if (finished) exitCodeRef.get() else -1
        return ShellResult(code, outBuilder.toString(), errBuilder.toString(), mode)
    }
}
