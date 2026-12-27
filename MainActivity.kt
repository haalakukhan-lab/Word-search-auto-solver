package com.example.wordsearchsolver

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.text.method.ScrollingMovementMethod
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val captureRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val title = TextView(this).apply {
            text = "Word Search Auto Solver"
            textSize = 25f
        }
        status = TextView(this).apply {
            text = "Ready. Open your Word Search level before starting."
            textSize = 16f
            movementMethod = ScrollingMovementMethod()
            setPadding(0, 24, 0, 24)
        }
        val accessibility = Button(this).apply {
            text = "1. Enable Accessibility"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val start = Button(this).apply {
            text = "2. START AUTO PLAY"
            setOnClickListener { requestCapture() }
        }
        val note = TextView(this).apply {
            text = "First prototype: screen capture + on-device text recognition + word-path solver. Keep the game visible during scanning. Recognition can need calibration for different game layouts."
            textSize = 14f
            setPadding(0, 24, 0, 0)
        }
        root.addView(title)
        root.addView(status)
        root.addView(accessibility)
        root.addView(start)
        root.addView(note)
        setContentView(root)
    }

    private fun requestCapture() {
        val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        startActivityForResult(mgr.createScreenCaptureIntent(), captureRequest)
    }

    @Deprecated("Deprecated by Android API; retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == captureRequest && resultCode == RESULT_OK && data != null) {
            CaptureSession.resultCode = resultCode
            CaptureSession.data = data
            status.text = "Screen capture permission granted. Scanning the visible game screen…"
            ScreenScanner(this).scan { result ->
                runOnUiThread {
                    status.text = result.message
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
