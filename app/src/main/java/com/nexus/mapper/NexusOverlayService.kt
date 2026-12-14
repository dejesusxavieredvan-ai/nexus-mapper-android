package com.nexus.mapper

import android.app.AlertDialog
import android.app.Service
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class NexusOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingLogo: ImageView
    private lateinit var logoParams: WindowManager.LayoutParams
    private val mainHandler = Handler(Looper.getMainLooper())
    private val keyViews = mutableListOf<Pair<TextView, WindowManager.LayoutParams>>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        setupOverlay()
    }

    private fun setupOverlay() {
        floatingLogo = ImageView(this).apply {
            setImageResource(R.drawable.ic_nexus_logo)
            setPadding(16, 16, 16, 16)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#0B193D"))
                setStroke(4, Color.parseColor("#00D9FF"))
            }
        }

        logoParams = WindowManager.LayoutParams(
            148,
            148,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        positionLogoByOrientation()

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        floatingLogo.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = logoParams.x
                    initialY = logoParams.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (Math.abs(dx) > 8 || Math.abs(dy) > 8) moved = true
                    logoParams.gravity = Gravity.TOP or Gravity.START
                    logoParams.x = initialX + dx
                    logoParams.y = initialY + dy
                    windowManager.updateViewLayout(floatingLogo, logoParams)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        openMenuNexusPro()
                    }
                    true
                }
                else -> false
            }
        }

        windowManager.addView(floatingLogo, logoParams)
        addMappedKeyWithGear(label = "M", x = 320, y = 260, initialDelayMs = 0L)
        addMappedKeyWithGear(label = "W", x = 260, y = 620, initialDelayMs = 0L)
    }

    private fun positionLogoByOrientation() {
        val orientation = resources.configuration.orientation
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            logoParams.gravity = Gravity.CENTER
            logoParams.x = 0
            logoParams.y = 0
        } else {
            logoParams.gravity = Gravity.TOP or Gravity.START
            logoParams.x = 36
            logoParams.y = 140
        }
        if (floatingLogo.windowToken != null) {
            windowManager.updateViewLayout(floatingLogo, logoParams)
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        positionLogoByOrientation()
    }

    private fun addMappedKeyWithGear(label: String, x: Int, y: Int, initialDelayMs: Long) {
        var currentLabel = label
        var currentDelay = initialDelayMs

        val keyBadge = TextView(this).apply {
            text = currentLabel + "\n⚙️ " + currentDelay + "ms"
            setTextColor(Color.WHITE)
            textSize = 11f
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#0C1736"))
                setStroke(3, Color.parseColor("#00D9FF"))
            }
            setOnClickListener {
                mainHandler.postDelayed({
                    ShizukuController.injectTapViaShizuku(x, y, currentDelay)
                }, currentDelay)
                Toast.makeText(context, "Tecla " + currentLabel + " (" + currentDelay + "ms)", Toast.LENGTH_SHORT).show()
            }
            setOnLongClickListener {
                openKeyGearDialog(currentLabel, currentDelay) { newLbl, newDly ->
                    currentLabel = newLbl
                    currentDelay = newDly
                    text = currentLabel + "\n⚙️ " + currentDelay + "ms"
                }
                true
            }
        }

        val params = WindowManager.LayoutParams(
            144,
            144,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            this.x = x
            this.y = y
        }

        windowManager.addView(keyBadge, params)
        keyViews.add(keyBadge to params)
    }

    private fun openKeyGearDialog(
        currentLabel: String,
        currentDelay: Long,
        onSave: (String, Long) -> Unit
    ) {
        val themedCtx = ContextThemeWrapper(this, androidx.appcompat.R.style.Theme_AppCompat_Dialog_Alert)
        val layout = LinearLayout(themedCtx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 24, 36, 12)
        }

        val labelInput = EditText(themedCtx).apply {
            setText(currentLabel)
            hint = "Tecla (ex: M, W, Q)"
            setTextColor(Color.WHITE)
        }
        val delayInput = EditText(themedCtx).apply {
            setText(currentDelay.toString())
            hint = "Delay em ms (0 ou mais)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setTextColor(Color.parseColor("#00D9FF"))
        }

        layout.addView(labelInput)
        layout.addView(delayInput)

        val dialog = AlertDialog.Builder(themedCtx)
            .setTitle("⚙️ Configurar Delay da Tecla")
            .setView(layout)
            .setPositiveButton("Salvar") { _, _ ->
                val newLbl = labelInput.text.toString().trim().ifEmpty { currentLabel }.uppercase()
                val newDly = delayInput.text.toString().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
                onSave(newLbl, newDly)
                Toast.makeText(this, "Salvo: " + newLbl + " com delay " + newDly + "ms", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("0ms (Zero)") { _, _ ->
                val newLbl = labelInput.text.toString().trim().ifEmpty { currentLabel }.uppercase()
                onSave(newLbl, 0L)
            }
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.window?.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY)
        dialog.show()
    }

    private fun openMenuNexusPro() {
        val themedCtx = ContextThemeWrapper(this, androidx.appcompat.R.style.Theme_AppCompat_Dialog_Alert)
        val options = arrayOf(
            "➕ Adicionar Tecla com Engrenagem (0ms)",
            "🎯 Centralizar Ícone Nexus (Paisagem)",
            "🛡️ Enviar Comando / Permissão Shizuku",
            "✕ Fechar Overlay Nexus Pro"
        )

        val dialog = AlertDialog.Builder(themedCtx)
            .setTitle("MENU NEXUS PRO")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> addMappedKeyWithGear(label = "Q", x = 480, y = 420, initialDelayMs = 0L)
                    1 -> positionLogoByOrientation()
                    2 -> {
                        val res = ShizukuController.grantAppPermissionViaShizuku(
                            packageName,
                            "android.permission.SYSTEM_ALERT_WINDOW"
                        )
                        Toast.makeText(this, res, Toast.LENGTH_SHORT).show()
                    }
                    3 -> stopSelf()
                }
            }
            .create()

        dialog.window?.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY)
        dialog.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (floatingLogo.windowToken != null) {
            windowManager.removeView(floatingLogo)
        }
        keyViews.forEach { (view, _) ->
            if (view.windowToken != null) {
                windowManager.removeView(view)
            }
        }
        keyViews.clear()
    }
}
