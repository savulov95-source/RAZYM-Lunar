package com.razym.lunar

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var lunarView: LunarView
    private var running = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(0xFF05070D.toInt())
            setPadding(24, 24, 24, 24)
        }
        val title = TextView(this).apply {
            text = "RAZYM"
            textSize = 25f
            letterSpacing = 0.32f
            setTextColor(0xFFEAF6FF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "LUNAR FINGERPRINT  •  CONCEPT PREVIEW"
            textSize = 10f
            letterSpacing = 0.18f
            setTextColor(0xFF7899B5.toInt())
            gravity = Gravity.CENTER
        }
        lunarView = LunarView(this)
        val button = Button(this).apply {
            text = "ПОВТОРИТЬ СКАНИРОВАНИЕ"
            setTextColor(0xFFEAF6FF.toInt())
            setBackgroundColor(0xFF17283A.toInt())
            setOnClickListener { lunarView.restartAnimation() }
        }
        val note = TextView(this).apply {
            text = "Демонстрационная анимация. Не заменяет системную разблокировку и не добавляет стиль в меню ColorOS."
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(0xFF718096.toInt())
        }
        root.addView(title, LinearLayout.LayoutParams(-1, -2))
        root.addView(subtitle, LinearLayout.LayoutParams(-1, -2))
        root.addView(lunarView, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(button, LinearLayout.LayoutParams(-1, -2))
        root.addView(note, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 14 })
        setContentView(root)
    }

    override fun onResume() { super.onResume(); if (::lunarView.isInitialized) lunarView.start() }
    override fun onPause() { if (::lunarView.isInitialized) lunarView.stop(); super.onPause() }
}
