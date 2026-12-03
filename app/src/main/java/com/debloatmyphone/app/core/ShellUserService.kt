package com.debloatmyphone.app.core

import com.debloatmyphone.app.IShellService
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

class ShellUserService : IShellService.Stub() {

    override fun destroy() {
        exitProcess(0)
    }

    override fun exec(command: String): Array<String> {
        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(false)
                .start()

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

            val finished = process.waitFor(120, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
            }
            outThread.join(2000)
            errThread.join(2000)

            val code = if (finished) process.exitValue() else -1
            arrayOf(code.toString(), outBuilder.toString(), errBuilder.toString())
        } catch (e: Throwable) {
            arrayOf("-1", "", e.message ?: "ShellUserService execution failed")
        }
    }
}
