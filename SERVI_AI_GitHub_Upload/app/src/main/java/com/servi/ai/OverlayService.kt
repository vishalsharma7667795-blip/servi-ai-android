package com.servi.ai

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import android.widget.TextView

class OverlayService : Service() {
    private var wm: WindowManager? = null
    private var bubble: TextView? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        if (bubble != null) return START_STICKY
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        bubble = TextView(this).apply {
            text = "S"; textSize = 24f; gravity = Gravity.CENTER
            setTextColor(0xFF061522.toInt()); setBackgroundColor(0xFF66D9FF.toInt())
            startAnimation(ScaleAnimation(.88f, 1.08f, .88f, 1.08f, 1, .5f, 1, .5f).apply {
                duration = 900; repeatMode = Animation.REVERSE; repeatCount = Animation.INFINITE
            })
            setOnClickListener { startActivity(Intent(this@OverlayService, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(58, 58, type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.END; x = 24; y = 180
        }
        wm?.addView(bubble, params)
        return START_STICKY
    }
    override fun onDestroy() { bubble?.let { wm?.removeView(it) }; bubble = null; super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
