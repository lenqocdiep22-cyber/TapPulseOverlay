package com.tappulse.overlay

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private var isRunning = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 80
            y = 300
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 16, 24, 16)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#DD1E1E1E"))
                cornerRadius = 48f
            }
        }

        val statusText = TextView(this).apply {
            text = "Tắt"
            setTextColor(Color.WHITE)
            textSize = 14f
            setPadding(0, 0, 20, 0)
        }

        val toggleBtn = Button(this).apply {
            text = "Bật"
            textSize = 13f
            setOnClickListener {
                val service = AutoTapService.instance
                if (service == null) {
                    statusText.text = "Bật Trợ năng"
                    startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    )
                    return@setOnClickListener
                }

                isRunning = !isRunning
                if (isRunning) {
                    text = "Tắt"
                    statusText.text = "Đang chạy"
                    service.startAutoTap()
                } else {
                    text = "Bật"
                    statusText.text = "Tắt"
                    service.stopAutoTap()
                }
            }
        }

        val closeBtn = Button(this).apply {
            text = "X"
            textSize = 13f
            setOnClickListener {
                AutoTapService.instance?.stopAutoTap()
                stopSelf()
            }
        }

        container.addView(statusText)
        container.addView(toggleBtn)
        container.addView(closeBtn)

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(container, params)
                    true
                }
                else -> false
            }
        }

        overlayView = container
        windowManager.addView(overlayView, params)
    }

    override fun onDestroy() {
        AutoTapService.instance?.stopAutoTap()
        overlayView?.let {
            windowManager.removeView(it)
            overlayView = null
        }
        super.onDestroy()
    }
}
Đã gửi
Soạn
Viết cho Ph Khoi


