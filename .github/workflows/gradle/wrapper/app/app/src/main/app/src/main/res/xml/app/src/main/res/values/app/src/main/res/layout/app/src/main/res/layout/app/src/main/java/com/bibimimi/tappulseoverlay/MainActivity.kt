package com.bibimimi.tappulseoverlay

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val gameUrl = "https://tuyet-vuong-bay-quynh-coi.quietmaxim13.chatgpt.site/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnGrantOverlay).setOnClickListener {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnGrantAccessibility).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.btnStartOverlay).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Hãy cấp quyền Overlay trước", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            startService(Intent(this, OverlayService::class.java))
        }

        findViewById<Button>(R.id.btnOpenGame).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(gameUrl)))
        }
    }
}
