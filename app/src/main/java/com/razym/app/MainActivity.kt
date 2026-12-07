package com.razym.app

import android.app.Activity
import android.app.WallpaperManager
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

class MainActivity : Activity() {
    private val bg = Color.rgb(5, 6, 12)
    private val panel = Color.rgb(15, 17, 28)
    private val panel2 = Color.rgb(22, 23, 38)
    private val violet = Color.rgb(173, 145, 255)
    private val muted = Color.rgb(151, 154, 177)
    private lateinit var body: LinearLayout
    private lateinit var nav: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(26))
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(body)
        }
        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(7), dp(8), dp(9))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(13, 14, 23), Color.rgb(8, 9, 15)))
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(nav, LinearLayout.LayoutParams(-1, dp(68)))
        setContentView(root)
        showHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun dp(v: Float) = (v * resources.displayMetrics.density)
    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(Typeface.create("sans-serif", Typeface.BOLD))
            setLineSpacing(dp(2).toFloat(), 1f)
        }

    private fun rounded(color: Int, radius: Int, stroke: Int = Color.TRANSPARENT): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != Color.TRANSPARENT) setStroke(dp(1), stroke)
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(17), dp(17), dp(17))
        background = rounded(panel, 22, Color.rgb(39, 39, 58))
    }

    private fun gap(parent: LinearLayout, h: Int = 12) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(h)))
    }

    private fun action(label: String, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label
        textSize = 13f
        gravity = Gravity.CENTER
        setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        setTextColor(Color.WHITE)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.rgb(91, 67, 151), Color.rgb(55, 43, 91))).apply {
            cornerRadius = dp(15).toFloat()
            setStroke(dp(1), Color.rgb(119, 96, 178))
        }
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

    private fun eyebrow(value: String) = text(value.uppercase(Locale.getDefault()), 10f, violet, true)
    private fun section(value: String) = text(value.uppercase(Locale.getDefault()), 10f, muted, true)

    private fun startPage(title: String, subtitle: String) {
        body.removeAllViews()
        nav.removeAllViews()
        val brand = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val mark = TextView(this).apply {
            text = "R"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(Typeface.DEFAULT_BOLD)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(145, 111, 226), Color.rgb(52, 39, 88))).apply { cornerRadius = dp(13).toFloat() }
        }
        brand.addView(mark, LinearLayout.LayoutParams(dp(38), dp(38)))
        val name = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
        name.addView(text("RAZYM", 14f, Color.WHITE, true))
        name.addView(text("PERSONAL OS  /  LUNAR", 9f, muted, true))
        brand.addView(name, LinearLayout.LayoutParams(0, -2, 1f))
        brand.addView(text("●  ONLINE", 9f, Color.rgb(126, 222, 174), true))
        body.addView(brand)
        gap(body, 27)
        body.addView(text(title, 29f, Color.WHITE, true))
        gap(body, 5)
        body.addView(text(subtitle, 11f, muted, true))
        gap(body, 22)

        val tabs = listOf("HOME" to ::showHome, "SCAN" to ::showFingerprint, "MUSIC" to ::showMusic, "WALLS" to ::showWallpapers, "TOOLS" to ::showTools)
        tabs.forEach { (nameTab, callback) ->
            val selected = when (title) {
                "RAZYM" -> nameTab == "HOME"
                "FINGERPRINT" -> nameTab == "SCAN"
                "MUSIC" -> nameTab == "MUSIC"
                "WALLPAPERS" -> nameTab == "WALLS"
                else -> nameTab == "TOOLS"
            }
            val b = TextView(this).apply {
                text = nameTab
                textSize = 9f
                gravity = Gravity.CENTER
                setTypeface(Typeface.DEFAULT, Typeface.BOLD)
                setTextColor(if (selected) Color.WHITE else muted)
                background = if (selected) rounded(Color.rgb(52, 42, 78), 13) else rounded(Color.TRANSPARENT, 13)
                setPadding(dp(5), dp(12), dp(5), dp(12))
                setOnClickListener { callback() }
            }
            nav.addView(b, LinearLayout.LayoutParams(0, -1, 1f))
        }
    }

    private fun showHome() {
        startPage("RAZYM", "YOUR DEVICE. YOUR RULES. YOUR SPACE.")
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(21), dp(20), dp(20))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(39, 29, 66), Color.rgb(17, 18, 31), Color.rgb(12, 14, 23))).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), Color.rgb(79, 63, 117))
            }
        }
        hero.addView(eyebrow("PERSONAL SYSTEM  /  001"))
        gap(hero, 13)
        hero.addView(text("Less noise.\nMore control.", 30f, Color.WHITE, true))
        gap(hero, 9)
        hero.addView(text("A focused control space for your everyday Android experience.", 12f, Color.rgb(197, 192, 215)))
        gap(hero, 19)
        val info = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        info.addView(text("LUNAR EDITION", 9f, violet, true), LinearLayout.LayoutParams(0, -2, 1f))
        info.addView(text(SimpleDateFormat("EEE  •  dd MMM", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault()), 9f, muted, true))
        hero.addView(info)
        body.addView(hero)
        gap(body, 22)

        val battery = (getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
        body.addView(section("AT A GLANCE"))
        gap(body, 10)
        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        stats.addView(statCard("BATTERY", "$battery%", "DEVICE POWER"), LinearLayout.LayoutParams(0, dp(92), 1f))
        stats.addView(View(this), LinearLayout.LayoutParams(dp(9), 1))
        stats.addView(statCard("EDITION", "01", "RAZYM LUNAR"), LinearLayout.LayoutParams(0, dp(92), 1f))
        body.addView(stats)
        gap(body, 22)
        body.addView(section("YOUR MODULES"))
        gap(body, 10)
        module("01", "Fingerprint Studio", "Animated biometric-inspired visual", "EXPLORE") { showFingerprint() }
        gap(body, 9)
        module("02", "Music Space", "A clean shortcut to your sound", "OPEN") { showMusic() }
        gap(body, 9)
        module("03", "Wallpaper Lab", "Deep-space AMOLED backgrounds", "CREATE") { showWallpapers() }
        gap(body, 9)
        module("04", "Device Tools", "Battery and system settings", "MANAGE") { showTools() }
        gap(body, 17)
        body.addView(text("RAZYM 1.1  •  BUILT FOR YOUR DEVICE", 9f, muted, true).apply { gravity = Gravity.CENTER })
    }

    private fun statCard(label: String, value: String, foot: String): LinearLayout {
        val c = card()
        c.setPadding(dp(14), dp(12), dp(14), dp(12))
        c.addView(text(label, 9f, muted, true))
        gap(c, 4)
        c.addView(text(value, 23f, Color.WHITE, true))
        c.addView(text(foot, 8f, violet, true))
        return c
    }

    private fun module(number: String, title: String, description: String, tag: String, click: () -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(14), dp(12), dp(14))
            background = rounded(panel, 18, Color.rgb(37, 38, 55))
            setOnClickListener { click() }
            isClickable = true
            isFocusable = true
        }
        row.addView(text(number, 11f, violet, true), LinearLayout.LayoutParams(dp(28), -2))
        val labels = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        labels.addView(text(title, 14f, Color.WHITE, true))
        gap(labels, 3)
        labels.addView(text(description, 10f, muted))
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(text(tag + "  ›", 9f, violet, true))
        body.addView(row)
    }

    private fun showFingerprint() {
        startPage("FINGERPRINT", "LUNAR SCANNER  /  VISUAL EXPERIENCE")
        val c = card()
        c.gravity = Gravity.CENTER
        c.addView(FingerprintView(), LinearLayout.LayoutParams(-1, dp(300)))
        gap(c, 5)
        c.addView(text("LUNAR IDENT", 13f, violet, true).apply { gravity = Gravity.CENTER })
        gap(c, 7)
        c.addView(text("A living visual inspired by biometric technology. It does not unlock the phone; Android and ColorOS handle real authentication.", 11f, muted).apply { gravity = Gravity.CENTER })
        body.addView(c)
        gap(body, 13)
        body.addView(action("RESTART VISUAL") { showFingerprint() })
        gap(body, 9)
        body.addView(action("OPEN SECURITY SETTINGS") { safeSettings(Settings.ACTION_SECURITY_SETTINGS) })
    }

    private fun showMusic() {
        startPage("MUSIC", "YOUR SOUND  /  ONE TAP AWAY")
        val c = card()
        val orb = TextView(this).apply {
            text = "♫"
            textSize = 34f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(139, 94, 210), Color.rgb(48, 34, 79))).apply { cornerRadius = dp(19).toFloat() }
        }
        c.addView(orb, LinearLayout.LayoutParams(dp(58), dp(58)))
        gap(c, 17)
        c.addView(eyebrow("CONNECTED APP"))
        gap(c, 7)
        c.addView(text("SoundCloud", 24f, Color.WHITE, true))
        gap(c, 7)
        c.addView(text("Your music lives in its own space. Launch SoundCloud instantly from here.", 12f, muted))
        gap(c, 17)
        c.addView(action("LAUNCH SOUNDCLOUD  ↗") { launchSoundCloud() })
        body.addView(c)
        gap(body, 12)
        val note = card()
        note.addView(section("CURRENT CAPABILITY"))
        gap(note, 7)
        note.addView(text("This version opens the SoundCloud app or website. Live track details and playback controls are not yet integrated.", 11f, muted))
        body.addView(note)
        gap(body, 10)
        body.addView(action("ANDROID SOUND SETTINGS") { safeSettings(Settings.ACTION_SOUND_SETTINGS) })
    }

    private fun launchSoundCloud() {
        val launch = packageManager.getLaunchIntentForPackage("com.soundcloud.android")
        if (launch != null) {
            try { startActivity(launch) } catch (_: Exception) { openUrl("https://soundcloud.com") }
        } else openUrl("https://soundcloud.com")
    }

    private fun showWallpapers() {
        startPage("WALLPAPERS", "AMOLED LAB  /  DARK BY DESIGN")
        body.addView(text("Three original RAZYM atmospheres. Choose one to apply it to your home screen.", 12f, muted))
        gap(body, 15)
        val presets = listOf(
            Triple("LUNAR VIOLET", "Soft violet nebula", intArrayOf(Color.rgb(4,5,12), Color.rgb(64,39,103), Color.rgb(5,6,13))),
            Triple("DEEP ORBIT", "Cold blue horizon", intArrayOf(Color.rgb(2,5,12), Color.rgb(16,43,72), Color.rgb(3,5,11))),
            Triple("OBSIDIAN", "Graphite and shadow", intArrayOf(Color.rgb(2,2,5), Color.rgb(37,31,49), Color.rgb(2,2,5)))
        )
        presets.forEachIndexed { index, item ->
            val c = card()
            val preview = WallpaperPreview(item.third, index)
            c.addView(preview, LinearLayout.LayoutParams(-1, dp(142)))
            gap(c, 12)
            c.addView(text(item.first, 13f, Color.WHITE, true))
            gap(c, 3)
            c.addView(text(item.second, 10f, muted))
            gap(c, 10)
            c.addView(action("APPLY WALLPAPER") { applyWallpaper(index) })
            body.addView(c)
            gap(body, 12)
        }
    }

    private fun wallpaperColors(index: Int) = when (index) {
        1 -> intArrayOf(Color.rgb(2,5,12), Color.rgb(16,43,72), Color.rgb(3,5,11))
        2 -> intArrayOf(Color.rgb(2,2,5), Color.rgb(37,31,49), Color.rgb(2,2,5))
        else -> intArrayOf(Color.rgb(4,5,12), Color.rgb(64,39,103), Color.rgb(5,6,13))
    }

    private fun applyWallpaper(index: Int) {
        try {
            val w = 1080
            val h = 2400
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), wallpaperColors(index), null, Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
            p.shader = null
            p.color = 0x448F70D8
            p.maskFilter = BlurMaskFilter(180f, BlurMaskFilter.Blur.NORMAL)
            canvas.drawCircle(w * .52f, h * .39f, w * .23f, p)
            p.maskFilter = null
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = 0x55D4C5FF
            canvas.drawCircle(w * .52f, h * .39f, w * .28f, p)
            p.style = Paint.Style.FILL
            p.color = 0x99FFFFFF.toInt()
            val stars = arrayOf(0.13f to 0.19f, 0.82f to 0.24f, 0.24f to 0.48f, 0.76f to 0.57f, 0.18f to 0.72f, 0.88f to 0.78f)
            stars.forEach { (x, y) -> canvas.drawCircle(w*x, h*y, 3.5f, p) }
            p.color = Color.WHITE
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.create("sans-serif", Typeface.BOLD)
            p.textSize = 70f
            canvas.drawText("RAZYM", w / 2f, h * .83f, p)
            p.textSize = 22f
            p.color = 0x99D4C5FF.toInt()
            canvas.drawText("PERSONAL SYSTEM", w / 2f, h * .85f, p)
            WallpaperManager.getInstance(this).setBitmap(bitmap)
            bitmap.recycle()
            Toast.makeText(this, "RAZYM wallpaper applied", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Could not apply wallpaper", Toast.LENGTH_LONG).show()
        }
    }

    private inner class WallpaperPreview(private val colors: IntArray, private val variant: Int) : View(this@MainActivity) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            paint.shader = LinearGradient(0f, 0f, w, h, colors, null, Shader.TileMode.CLAMP)
            canvas.drawRoundRect(0f, 0f, w, h, dp(15).toFloat(), dp(15).toFloat(), paint)
            paint.shader = null
            paint.color = 0x448F70D8
            paint.maskFilter = BlurMaskFilter(dp(25).toFloat(), BlurMaskFilter.Blur.NORMAL)
            canvas.drawCircle(w*.53f, h*.43f, min(w,h)*.22f, paint)
            paint.maskFilter = null
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(1).toFloat()
            paint.color = 0x66D9CCFF
            canvas.drawCircle(w*.53f, h*.43f, min(w,h)*.29f, paint)
            paint.style = Paint.Style.FILL
            paint.color = 0xAAFFFFFF.toInt()
            val points = arrayOf(.12f to .2f, .84f to .22f, .22f to .7f, .78f to .76f)
            points.forEach { (x,y) -> canvas.drawCircle(w*x,h*y,dp(1.5f),paint) }
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = dp(13).toFloat()
            canvas.drawText("RAZYM", w/2f, h*.88f, paint)
        }
    }

    private fun showTools() {
        startPage("DEVICE TOOLS", "SYSTEM OVERVIEW  /  QUICK ACCESS")
        val bm = getSystemService(BATTERY_SERVICE) as BatteryManager
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0,100)
        val c = card()
        c.addView(eyebrow("DEVICE STATUS"))
        gap(c, 9)
        val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        line.addView(text("$level%", 31f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        line.addView(text("BATTERY", 9f, violet, true))
        c.addView(line)
        gap(c, 9)
        val progress = FrameLayout(this)
        val track = View(this).apply { background = rounded(Color.rgb(42, 40, 58), 8) }
        progress.addView(track, FrameLayout.LayoutParams(-1, dp(7)))
        val fill = View(this).apply { background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(Color.rgb(135,102,211), Color.rgb(191,164,255))).apply { cornerRadius = dp(8).toFloat() } }
        progress.addView(fill, FrameLayout.LayoutParams((resources.displayMetrics.widthPixels - dp(80)) * level / 100, dp(7), Gravity.START))
        c.addView(progress)
        gap(c, 10)
        c.addView(text("Battery level reported by Android. RAZYM runs without root access.", 10f, muted))
        body.addView(c)
        gap(body, 20)
        body.addView(section("SYSTEM SHORTCUTS"))
        gap(body, 10)
        listOf("WI-FI & NETWORK" to Settings.ACTION_WIFI_SETTINGS,
            "DISPLAY & REFRESH RATE" to Settings.ACTION_DISPLAY_SETTINGS,
            "BATTERY & POWER" to Settings.ACTION_BATTERY_SAVER_SETTINGS,
            "SECURITY & BIOMETRICS" to Settings.ACTION_SECURITY_SETTINGS).forEach { (label, action) ->
            body.addView(action(label + "  ↗") { safeSettings(action) })
            gap(body, 9)
        }
        body.addView(action("RAZYM APP INFORMATION") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })
    }

    private fun safeSettings(action: String) {
        try { startActivity(Intent(action)) }
        catch (_: Exception) { Toast.makeText(this, "Settings page unavailable", Toast.LENGTH_SHORT).show() }
    }

    private fun openUrl(url: String) {
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: Exception) { Toast.makeText(this, "No browser found", Toast.LENGTH_SHORT).show() }
    }

    private inner class FingerprintView : View(this@MainActivity) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val started = System.currentTimeMillis()
        private val runner = object : Runnable {
            override fun run() { invalidate(); postDelayed(this, 32) }
        }
        init { post(runner) }
        override fun onDetachedFromWindow() { removeCallbacks(runner); super.onDetachedFromWindow() }
        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val r = min(width, height) * .29f
            val t = ((System.currentTimeMillis() - started) % 3000L) / 3000f
            paint.style = Paint.Style.STROKE
            paint.strokeCap = Paint.Cap.ROUND
            for (i in 0..7) {
                val inset = i * r * .105f
                paint.color = Color.argb(175 - i * 10, 184, 158, 255)
                paint.strokeWidth = dp(1.5f)
                val rect = RectF(cx-r+inset, cy-r*1.12f+inset, cx+r-inset, cy+r*1.12f-inset)
                canvas.drawArc(rect, 205f, 270f, false, paint)
            }
            paint.color = 0x557E62C9
            paint.strokeWidth = dp(1f)
            canvas.drawCircle(cx, cy, r*1.42f, paint)
            paint.color = 0x77B99BFF
            canvas.drawCircle(cx, cy, r*1.55f, paint)
            val y = cy - r*1.05f + (t * 2f * r * 1.05f)
            paint.color = 0xCCB99BFF.toInt()
            paint.strokeWidth = dp(1.5f)
            canvas.drawLine(cx-r*.82f, y, cx+r*.82f, y, paint)
            paint.style = Paint.Style.FILL
            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = dp(10).toFloat()
            paint.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("SCANNING VISUAL", cx, cy+r*1.72f, paint)
        }
    }
}
