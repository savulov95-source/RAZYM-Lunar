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
import kotlin.math.min

class MainActivity : Activity() {
    private val bg = Color.rgb(5, 6, 12)
    private val panel = Color.rgb(17, 19, 30)
    private val violet = Color.rgb(160, 122, 255)
    private lateinit var body: LinearLayout
    private lateinit var nav: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(22), dp(18), dp(22), dp(16)) }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(body) }
        nav = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(dp(8), dp(8), dp(8), dp(12)); setBackgroundColor(Color.rgb(10, 11, 18)) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(nav, LinearLayout.LayoutParams(-1, dp(68)))
        setContentView(root)
        showHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(value: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply { text = value; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, Typeface.BOLD) }
    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(17), dp(16), dp(17), dp(16))
        background = GradientDrawable().apply { setColor(panel); cornerRadius = dp(20).toFloat(); setStroke(dp(1), Color.rgb(35, 37, 54)) }
    }
    private fun gap(parent: LinearLayout, h: Int = 12) { parent.addView(View(this), LinearLayout.LayoutParams(1, dp(h))) }
    private fun action(label: String, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label; textSize = 14f; gravity = Gravity.CENTER; setTextColor(Color.WHITE); setPadding(dp(15), dp(13), dp(15), dp(13))
        background = GradientDrawable().apply { setColor(Color.rgb(42, 34, 65)); cornerRadius = dp(14).toFloat() }
        setOnClickListener { onClick() }
    }
    private fun startPage(title: String, subtitle: String) {
        body.removeAllViews(); nav.removeAllViews()
        body.addView(text("RAZYM  /  PERSONAL SYSTEM", 10f, violet, true)); gap(body, 10)
        body.addView(text(title, 30f, Color.WHITE, true)); gap(body, 4)
        body.addView(text(subtitle, 13f, Color.rgb(147, 149, 169))); gap(body, 22)
        val tabs = listOf("HOME" to ::showHome, "SCAN" to ::showFingerprint, "MUSIC" to ::showMusic, "WALLS" to ::showWallpapers, "TOOLS" to ::showTools)
        tabs.forEach { (name, callback) ->
            val b = TextView(this).apply { text=name; textSize=10f; gravity=Gravity.CENTER; setTextColor(if (title.uppercase().contains(name) || (name=="HOME" && title=="RAZYM")) violet else Color.LTGRAY); setPadding(dp(8),dp(12),dp(8),dp(12)); setOnClickListener { callback() } }
            nav.addView(b, LinearLayout.LayoutParams(0,-1,1f))
        }
    }
    private fun showHome() {
        startPage("RAZYM", "YOUR PERSONAL SPACE  •  BUILT FOR ANDROID")
        val hero=card(); hero.addView(text("SYSTEM ONLINE",10f,violet,true)); gap(hero,10)
        hero.addView(text("Make your phone\nfeel like yours.",25f,Color.WHITE,true)); gap(hero,8)
        hero.addView(text("A private collection of visual tools, music shortcuts and customization.",13f,Color.LTGRAY))
        body.addView(hero); gap(body,14); body.addView(text("YOUR MODULES",11f,Color.GRAY,true)); gap(body,10)
        listOf("01  Fingerprint Studio" to "Animated scanner concept and device authentication info","02  Music Space" to "Quick access to SoundCloud and your music apps","03  Wallpaper Lab" to "Create and apply RAZYM AMOLED wallpapers","04  Device Tools" to "Useful Android settings and device information").forEach { (a,b) ->
            val c=card(); c.addView(text(a,16f,Color.WHITE,true)); gap(c,5); c.addView(text(b,12f,Color.LTGRAY)); body.addView(c); gap(body,9)
        }
        body.addView(text("RAZYM 1.0  •  PERSONAL EDITION",10f,Color.GRAY))
    }
    private fun showFingerprint() {
        startPage("FINGERPRINT", "LUNAR SCANNER  •  VISUAL DEMO")
        val c=card(); c.gravity=Gravity.CENTER; c.addView(FingerprintView(), LinearLayout.LayoutParams(-1, dp(300))); gap(c,8)
        c.addView(text("LUNAR IDENT",12f,violet,true).apply { gravity=Gravity.CENTER }); gap(c,5)
        c.addView(text("Visual concept only. Android and ColorOS still handle real fingerprint unlock.",12f,Color.LTGRAY).apply { gravity=Gravity.CENTER })
        body.addView(c); gap(body,14); body.addView(action("RESTART ANIMATION") { showFingerprint() }); gap(body,10)
        body.addView(action("OPEN SECURITY SETTINGS") { safeSettings(Settings.ACTION_SECURITY_SETTINGS) })
    }
    private fun showMusic() {
        startPage("MUSIC", "YOUR SOUND  •  QUICK LAUNCH")
        val c=card(); c.addView(text("SOUNDCLOUD",11f,violet,true)); gap(c,10)
        c.addView(text("Keep your listening one tap away.",21f,Color.WHITE,true)); gap(c,8)
        c.addView(text("Open SoundCloud to play music. Track metadata and in-app transport controls are not connected in this first build.",12f,Color.LTGRAY))
        body.addView(c); gap(body,14)
        body.addView(action("OPEN SOUNDCLOUD") { val launch=packageManager.getLaunchIntentForPackage("com.soundcloud.android"); if (launch!=null) startActivity(launch) else openUrl("https://soundcloud.com") })
        gap(body,10); body.addView(action("OPEN SOUND SETTINGS") { safeSettings(Settings.ACTION_SOUND_SETTINGS) })
    }
    private fun showWallpapers() {
        startPage("WALLPAPERS", "AMOLED LAB  •  CREATE & APPLY")
        body.addView(text("Choose a RAZYM background and set it as your phone wallpaper.",13f,Color.LTGRAY)); gap(body,14)
        val presets=listOf("LUNAR VIOLET" to intArrayOf(Color.rgb(5,6,14),Color.rgb(48,26,83),Color.rgb(5,6,14)),"DEEP SPACE" to intArrayOf(Color.BLACK,Color.rgb(12,30,54),Color.BLACK),"OBSIDIAN" to intArrayOf(Color.BLACK,Color.rgb(29,25,40),Color.BLACK))
        presets.forEachIndexed { index,pair ->
            val c=card(); val preview=View(this).apply { background=GradientDrawable(GradientDrawable.Orientation.TL_BR,pair.second).apply { cornerRadius=dp(16).toFloat() } }
            c.addView(preview,LinearLayout.LayoutParams(-1,dp(105))); gap(c,10); c.addView(text(pair.first,14f,Color.WHITE,true)); gap(c,8)
            c.addView(action("SET AS WALLPAPER") { applyWallpaper(index) }); body.addView(c); gap(body,12)
        }
    }
    private fun applyWallpaper(index:Int) {
        try {
            val w=720; val h=1600
            val colors=when(index){1->intArrayOf(Color.BLACK,Color.rgb(12,30,54),Color.BLACK);2->intArrayOf(Color.BLACK,Color.rgb(29,25,40),Color.BLACK);else->intArrayOf(Color.rgb(5,6,14),Color.rgb(48,26,83),Color.rgb(5,6,14))}
            val bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888); val canvas=Canvas(bitmap); val p=Paint(Paint.ANTI_ALIAS_FLAG)
            p.shader=LinearGradient(0f,0f,w.toFloat(),h.toFloat(),colors,null,Shader.TileMode.CLAMP); canvas.drawRect(0f,0f,w.toFloat(),h.toFloat(),p); p.shader=null
            p.color=0x22B49AFF; p.maskFilter=BlurMaskFilter(95f,BlurMaskFilter.Blur.NORMAL); canvas.drawCircle(w*.5f,h*.43f,w*.24f,p); p.maskFilter=null
            p.color=Color.WHITE; p.textAlign=Paint.Align.CENTER; p.typeface=Typeface.create("sans-serif",Typeface.BOLD); p.textSize=54f; canvas.drawText("RAZYM",w/2f,h*.82f,p)
            WallpaperManager.getInstance(this).setBitmap(bitmap); Toast.makeText(this,"Wallpaper applied",Toast.LENGTH_SHORT).show()
        } catch (_:Exception) { Toast.makeText(this,"Could not apply wallpaper",Toast.LENGTH_LONG).show() }
    }
    private fun showTools() {
        startPage("DEVICE TOOLS","QUICK ACCESS  •  ANDROID SETTINGS")
        val level=(getSystemService(BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val c=card(); c.addView(text("DEVICE STATUS",11f,violet,true)); gap(c,9); c.addView(text("Battery level     $level%",18f,Color.WHITE,true)); gap(c,5)
        c.addView(text("RAZYM runs as a normal Android app. No root access required.",12f,Color.LTGRAY)); body.addView(c); gap(body,14)
        listOf("WI-FI SETTINGS" to Settings.ACTION_WIFI_SETTINGS,"DISPLAY SETTINGS" to Settings.ACTION_DISPLAY_SETTINGS,"BATTERY SETTINGS" to Settings.ACTION_BATTERY_SAVER_SETTINGS).forEach { (label,a) ->
            body.addView(action(label){ safeSettings(a) }); gap(body,9)
        }
        body.addView(action("RAZYM APP SETTINGS") { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:$packageName"))) })
    }
    private fun safeSettings(action:String) { try { startActivity(Intent(action)) } catch (_:Exception) { Toast.makeText(this,"Settings page unavailable",Toast.LENGTH_SHORT).show() } }
    private fun openUrl(url:String) { try { startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url))) } catch (_:Exception) { Toast.makeText(this,"No browser found",Toast.LENGTH_SHORT).show() } }

    private inner class FingerprintView:View(this@MainActivity) {
        private val paint=Paint(Paint.ANTI_ALIAS_FLAG); private val started=System.currentTimeMillis()
        private val runner=object:Runnable { override fun run(){ invalidate(); postDelayed(this,32) } }
        init { post(runner) }
        override fun onDetachedFromWindow(){ removeCallbacks(runner); super.onDetachedFromWindow() }
        override fun onDraw(canvas:Canvas) {
            super.onDraw(canvas); val cx=width/2f; val cy=height/2f; val r=min(width,height)*.32f; val t=((System.currentTimeMillis()-started)%2800L)/2800f
            paint.style=Paint.Style.STROKE; paint.strokeCap=Paint.Cap.ROUND
            for(i in 0..5){ val inset=i*r*.12f; paint.color=Color.argb(210,178,151,255); paint.strokeWidth=2.2f; canvas.drawArc(RectF(cx-r+inset,cy-r*1.1f+inset,cx+r-inset,cy+r*1.1f-inset),205f,270f,false,paint) }
            paint.color=Color.argb(90,169,132,255); paint.strokeWidth=1.5f; canvas.drawCircle(cx,cy,r*1.32f,paint)
            paint.color=Color.argb(210,174,144,255); val y=cy-r*1.1f+(t*2f*r*1.1f); canvas.drawLine(cx-r*.75f,y,cx+r*.75f,y,paint)
            paint.style=Paint.Style.FILL; paint.color=Color.WHITE; paint.textAlign=Paint.Align.CENTER; paint.textSize=dp(10).toFloat(); paint.typeface=Typeface.DEFAULT_BOLD
            canvas.drawText("SCANNING VISUAL",cx,cy+r*1.55f,paint)
        }
    }
}
