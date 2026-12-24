package com.tappulse.overlay

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusView = TextView(this).apply {
            text = "TapPulseOverlay Ready"
            textSize = 18f
            setPadding(0, 0, 0, 32)
        }

        val showBtn = Button(this).apply {
            text = "Hiện cửa sổ nổi"
            setOnClickListener {
                if (canDrawOverlays()) {
                    startService(Intent(this@MainActivity, OverlayService::class.java))
                } else {
                    requestOverlayPermission()
                }
            }
        }

        val hideBtn = Button(this).apply {
            text = "Ẩn cửa sổ nổi"
            setOnClickListener {
                stopService(Intent(this@MainActivity, OverlayService::class.java))
            }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            addView(statusView)
            addView(showBtn)
            addView(hideBtn)
        }

        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        statusView.text = if (canDrawOverlays()) {
            "Đã có quyền Overlay — bấm Hiện cửa sổ nổi"
        } else {
            "Cần bật quyền Hiển thị trên ứng dụng khác"
        }
    }

    private fun canDrawOverlays(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(this) else true

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            )
        }
    }
}
