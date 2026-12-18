package com.example.pcscreenmarker

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 38, 28, 28)
            setBackgroundColor(0xFFF4F5F8.toInt())
        }
        root.addView(TextView(this).apply {
            text = "PC Screen Marker"
            textSize = 27f
            setTextColor(0xFF20232A.toInt())
        })
        root.addView(TextView(this).apply {
            text = "PC-style floating toolbar for Android\n\nPen • Pencil • Line • Arrow • Rectangle • Circle\nMouse pointer • Eraser • Undo • Clear • Colours"
            textSize = 16f
            setTextColor(0xFF444A55.toInt())
            setPadding(0, 18, 0, 24)
        })
        root.addView(Button(this).apply {
            text = "1. Allow display over other apps"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")))
                } else Toast.makeText(this@MainActivity, "Overlay permission is already enabled", Toast.LENGTH_SHORT).show()
            }
        })
        root.addView(Button(this).apply {
            text = "2. Start floating marker"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(this@MainActivity, "আগে overlay permission দিন", Toast.LENGTH_LONG).show()
                } else {
                    startService(Intent(this@MainActivity, MarkerService::class.java))
                    Toast.makeText(this@MainActivity, "Toolbar চালু হয়েছে", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        })
        root.addView(Button(this).apply {
            text = "Stop floating marker"
            setOnClickListener { stopService(Intent(this@MainActivity, MarkerService::class.java)) }
        })
        root.addView(TextView(this).apply {
            text = "\nব্যবহার: Toolbar-এর MOVE দিয়ে সরান। PEN/LINE/ARROW/BOX/CIRCLE চাপলে আঁকার মোড চালু হবে। CURSOR চাপলে পয়েন্টার মোড হবে।"
            textSize = 14f
            setTextColor(0xFF626873.toInt())
        })
        setContentView(root)
    }
}
