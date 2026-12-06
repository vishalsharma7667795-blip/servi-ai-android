package com.servi.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.animation.AlphaAnimation
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 48, 28, 32)
            setBackgroundColor(0xFF081426.toInt())
        }
        val logo = TextView(this).apply {
            text = "◉  SERVI AI"
            textSize = 34f
            setTextColor(0xFF68D9FF.toInt())
            gravity = Gravity.CENTER
            startAnimation(AlphaAnimation(0.55f, 1f).apply {
                duration = 1100; repeatMode = AlphaAnimation.REVERSE; repeatCount = AlphaAnimation.INFINITE
            })
        }
        status = TextView(this).apply {
            text = "Your personal voice assistant"
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
            text = label
            setOnClickListener { action() }
        }
        layout.addView(logo); layout.addView(status)
        layout.addView(actionButton("Start voice assistant") { startAssistant() })
        layout.addView(actionButton("Enable floating SERVI bubble") { enableOverlay() })
        layout.addView(actionButton("Try a voice command") { listenOnce() })
        setContentView(layout)
    }

    private fun startAssistant() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition is unavailable on this device."; return
        }
        val needed = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(needed.toTypedArray(), 10); return
        }
        startForegroundService(Intent(this, AssistantService::class.java))
        status.text = "Voice service started. Try saying: Hey Servi, open YouTube."
    }

    private fun enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivityForResult(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")), 20)
        } else {
            startService(Intent(this, OverlayService::class.java))
            status.text = "Floating SERVI bubble enabled."
        }
    }

    private fun listenOnce() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 11); return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a command")
        }
        try { startActivityForResult(intent, 30) } catch (_: Exception) {
            status.text = "No speech recognition app is available."
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 20 && Settings.canDrawOverlays(this)) enableOverlay()
        if (requestCode == 30 && resultCode == RESULT_OK) {
            val phrase = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            status.text = "Heard: $phrase"
            CommandRouter.run(this, phrase, tts)
        }
    }

    override fun onInit(code: Int) { if (code == TextToSpeech.SUCCESS) tts.language = Locale.getDefault() }
    override fun onDestroy() { if (::tts.isInitialized) tts.shutdown(); super.onDestroy() }
}
