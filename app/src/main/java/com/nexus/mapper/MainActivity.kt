package com.nexus.mapper

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var logText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#050A18"))
            setPadding(36, 48, 36, 36)
        }

        val title = TextView(this).apply {
            text = "NEXUS MAPPER • MENU NEXUS PRO"
            textSize = 20f
            setTextColor(Color.parseColor("#00D9FF"))
            setPadding(0, 0, 0, 16)
        }

        statusText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 20)
        }

        val btnPermShizuku = Button(this).apply {
            text = "1. Solicitar Permissão Shizuku"
            setOnClickListener {
                ShizukuController.requestPermission()
                refreshStatus()
            }
        }

        val btnGrantOverlay = Button(this).apply {
            text = "2. Enviar Permissão Overlay via Shizuku"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + packageName)
                    )
                    startActivity(intent)
                }
                val cmdResult = ShizukuController.grantAppPermissionViaShizuku(
                    packageName,
                    "android.permission.SYSTEM_ALERT_WINDOW"
                )
                appendLog(cmdResult)
                refreshStatus()
            }
        }

        val btnStartNexus = Button(this).apply {
            text = "3. Iniciar Menu Nexus Pro (Overlay)"
            setOnClickListener {
                startService(Intent(this@MainActivity, NexusOverlayService::class.java))
                appendLog("Menu Nexus Pro iniciado.")
            }
        }

        logText = TextView(this).apply {
            textSize = 12f
            setTextColor(Color.parseColor("#7DD3FC"))
            setPadding(0, 24, 0, 0)
            text = "Log Shizuku pronto..."
        }

        root.addView(title)
        root.addView(statusText)
        root.addView(btnPermShizuku)
        root.addView(btnGrantOverlay)
        root.addView(btnStartNexus)
        root.addView(logText)
        setContentView(root)

        refreshStatus()
    }

    private fun refreshStatus() {
        val avail = ShizukuController.isShizukuAvailable()
        val perm = ShizukuController.hasPermission()
        val overlay = Settings.canDrawOverlays(this)
        statusText.text = "Shizuku: " + (if (avail) "Conectado" else "Desconectado") +
            " | Permissão: " + (if (perm) "OK" else "Pendente") +
            " | Overlay: " + (if (overlay) "Ativo" else "Pendente")
    }

    private fun appendLog(msg: String) {
        logText.text = logText.text.toString() + "\n" + msg
    }
}
