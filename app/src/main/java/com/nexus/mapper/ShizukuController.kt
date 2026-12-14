package com.nexus.mapper

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShizukuController {

    fun isShizukuAvailable(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (_: Exception) {
            false
        }
    }

    fun hasPermission(): Boolean {
        return try {
            if (!Shizuku.pingBinder()) return false
            if (Shizuku.isPreV11()) return true
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) {
            false
        }
    }

    fun requestPermission(requestCode: Int = 1001) {
        try {
            if (Shizuku.pingBinder() && !Shizuku.isPreV11()) {
                Shizuku.requestPermission(requestCode)
            }
        } catch (_: Exception) {
        }
    }

    fun grantAppPermissionViaShizuku(packageName: String, permission: String): String {
        return runCommand("pm grant $packageName $permission")
    }

    fun injectTapViaShizuku(x: Int, y: Int, delayMs: Long = 0): String {
        val cmd = if (delayMs > 0) {
            "sleep ${delayMs / 1000.0} && input tap $x $y"
        } else {
            "input tap $x $y"
        }
        return runCommand(cmd)
    }

    fun runCommand(command: String): String {
        if (!isShizukuAvailable()) {
            return "ERRO: Shizuku nao esta rodando."
        }
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val process = method.invoke(
                null,
                arrayOf("sh", "-c", command),
                null,
                null
            ) as? Process ?: return "FALHA SHIZUKU: processo nulo"

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = reader.readText()
            process.waitFor()
            if (output.isBlank()) "OK: $command" else output.trim()
        } catch (e: Exception) {
            "FALHA SHIZUKU: ${e.message}"
        }
    }
}
