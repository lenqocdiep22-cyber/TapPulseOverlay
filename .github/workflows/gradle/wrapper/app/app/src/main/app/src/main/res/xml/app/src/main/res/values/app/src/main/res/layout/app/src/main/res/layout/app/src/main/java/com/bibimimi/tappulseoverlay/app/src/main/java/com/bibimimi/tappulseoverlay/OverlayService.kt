package com.bibimimi.tappulseoverlay

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageButton

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private var isAutoRunning = false

    private val handler = Handler(Looper.getMainLooper())
    private val tapIntervalMs = 450L

    private val tapRunnable = object : Runnable {
        override fun run() {
            if (isAutoRunning) {
                val metrics = resources.displayMetrics
                val x = metrics.widthPixels * 0.35f
                val y = metrics.heightPixels * 0.55f
                PulseAccessibilityService.instance?.tapAt(x, y)
                handler.postDelayed(this, tapIntervalMs)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val view = LayoutInflater.from(this).inflate(R.layout.overlay_bubble, null)
        overlayView = view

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
            x = 40
            y = 140
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(view, params)
                    true
                }
                else -> false
            }
        }

        val dot = view.findViewById<View>(R.id.statusDot)
        val btnToggle = view.findViewById<Button>(R.id.btnToggleAuto)
        val btnClose = view.findViewById<ImageButton>(R.id.btnCloseOverlay)

        btnToggle.setOnClickListener {
            isAutoRunning = !isAutoRunning
            if (isAutoRunning) {
                btnToggle.text = "TẮT"
                dot.setBackgroundColor(Color.parseColor("#00E676"))
                handler.post(tapRunnable)
            } else {
                btnToggle.text = "BẬT"
                dot.setBackgroundColor(Color.parseColor("#FF5252"))
                handler.removeCallbacks(tapRunnable)
            }
        }

        btnClose.setOnClickListener {
            stopSelf()
        }

        windowManager.addView(view, params)
    }

    override fun onDestroy() {
        isAutoRunning = false
        handler.removeCallbacks(tapRunnable)
        overlayView?.let { windowManager.removeView(it) }
        super.onDestroy()
    }
}
Đã gửi
Soạn
Viết cho Ph Khoi


