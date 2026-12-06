package com.razym.lunar

import android.content.Context
import android.graphics.*
import android.view.View
import android.os.Handler
import android.os.Looper
import kotlin.math.*

class LunarView(context: Context) : View(context) {
    private val handler = Handler(Looper.getMainLooper())
    private var startAt = System.currentTimeMillis()
    private var active = true
    private val bg = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val fingerprint = Path()
    private val frame = object : Runnable {
        override fun run() { if (active) { invalidate(); handler.postDelayed(this, 32) } }
    }

    fun start() { active = true; handler.removeCallbacks(frame); handler.post(frame) }
    fun stop() { active = false; handler.removeCallbacks(frame) }
    fun restartAnimation() { startAt = System.currentTimeMillis(); start() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h * 0.49f
        val unit = min(w, h) * 0.34f
        canvas.drawColor(Color.rgb(5, 7, 13))
        // faint lunar haze
        glow.style = Paint.Style.FILL
        glow.color = 0x332D83B8
        glow.maskFilter = BlurMaskFilter(unit * .9f, BlurMaskFilter.Blur.NORMAL)
        canvas.drawCircle(cx, cy, unit * .55f, glow)
        glow.maskFilter = null
        // moon crescent
        line.color = 0x667CB8E8
        line.strokeWidth = 2.2f
        val moon = RectF(cx-unit*.95f, cy-unit*.95f, cx+unit*.95f, cy+unit*.95f)
        canvas.drawArc(moon, 205f, 115f, false, line)
        // orbital rings
        val t = ((System.currentTimeMillis() - startAt) % 3200L) / 3200f
        for (i in 0..2) {
            val p = (t + i / 3f) % 1f
            val radius = unit * (.60f + .30f * p)
            line.color = (0x167DCBFF + (0x45 shl 24)).toInt()
            line.strokeWidth = 1.4f
            val oval = RectF(cx-radius, cy-radius*.58f, cx+radius, cy+radius*.58f)
            canvas.save(); canvas.rotate(-24f + i*24f, cx, cy)
            canvas.drawArc(oval, 18f, 290f, false, line)
            canvas.restore()
        }
        // fingerprint ridges, stylized as nested arcs
        val pulse = .78f + .22f * (0.5f + 0.5f * sin(t * Math.PI * 2)).toFloat()
        val fpW = unit * .78f; val fpH = unit * 1.02f
        glow.color = 0xFF8FD8FF.toInt(); glow.alpha = (170 * pulse).toInt()
        glow.style = Paint.Style.STROKE; glow.strokeWidth = 3.5f
        glow.maskFilter = BlurMaskFilter(13f, BlurMaskFilter.Blur.NORMAL)
        drawFingerprint(canvas, cx, cy, fpW, fpH, glow)
        glow.maskFilter = null
        line.color = 0xFFE0F5FF.toInt(); line.strokeWidth = 2.1f
        drawFingerprint(canvas, cx, cy, fpW, fpH, line)
        // scanner sweep
        val sweepY = cy - fpH*.62f + (t * 1.24f) * fpH
        line.color = 0xAA8EDCFF.toInt(); line.strokeWidth = 1.5f
        canvas.drawLine(cx-fpW*.65f, sweepY, cx+fpW*.65f, sweepY, line)
        // tiny orbit spark
        val a = t * Math.PI * 2
        val sx = cx + cos(a).toFloat() * unit * .93f
        val sy = cy + sin(a).toFloat() * unit * .55f
        glow.style = Paint.Style.FILL; glow.color = 0xFFBCEAFF.toInt(); glow.maskFilter = BlurMaskFilter(10f, BlurMaskFilter.Blur.NORMAL)
        canvas.drawCircle(sx, sy, 4f, glow); glow.maskFilter = null
    }

    private fun drawFingerprint(c: Canvas, cx: Float, cy: Float, fw: Float, fh: Float, p: Paint) {
        for (i in 0..6) {
            val inset = i * fw * .095f
            val r = RectF(cx-fw/2+inset, cy-fh/2+inset*.65f, cx+fw/2-inset, cy+fh/2-inset*.35f)
            c.drawArc(r, 205f, 270f, false, p)
        }
        val center = RectF(cx-fw*.22f, cy-fh*.34f, cx+fw*.22f, cy+fh*.38f)
        c.drawArc(center, 185f, 170f, false, p)
        c.drawArc(RectF(cx-fw*.12f, cy-fh*.05f, cx+fw*.12f, cy+fh*.43f), 5f, 155f, false, p)
    }
}
