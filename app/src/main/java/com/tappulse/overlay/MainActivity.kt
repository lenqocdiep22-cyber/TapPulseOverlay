package com.tappulse.overlay

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val view = TextView(this).apply {
            text = "TapPulseOverlay Ready"
            textSize = 20f
            setPadding(48, 48, 48, 48)
        }
        setContentView(view)
    }
}
