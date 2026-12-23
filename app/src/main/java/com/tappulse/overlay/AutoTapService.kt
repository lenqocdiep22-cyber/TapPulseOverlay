package com.tappulse.overlay

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class AutoTapService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var isRunning = false

    var tapX: Float = 540f
    var tapY: Float = 1200f
    var intervalMs: Long = 320L

    private val tapRunnable = object : Runnable {
        override fun run() {
            if (!isRunning) return
            tapAt(tapX, tapY)
            handler.postDelayed(this, intervalMs)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        stopAutoTap()
    }

    override fun onDestroy() {
        stopAutoTap()
        instance = null
        super.onDestroy()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        stopAutoTap()
        instance = null
        return super.onUnbind(intent)
    }

    fun startAutoTap() {
        if (isRunning) return
        isRunning = true
        handler.post(tapRunnable)
    }

    fun stopAutoTap() {
        isRunning = false
        handler.removeCallbacks(tapRunnable)
    }

    private fun tapAt(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 40L))
            .build()
        dispatchGesture(gesture, null, null)
    }

    companion object {
        @Volatile
        var instance: AutoTapService? = null
    }
}
