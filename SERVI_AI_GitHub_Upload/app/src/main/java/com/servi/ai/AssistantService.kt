package com.servi.ai

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

class AssistantService : Service(), TextToSpeech.OnInitListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var running = false
    private val handler = Handler()

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this, this)
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26)
            nm.createNotificationChannel(NotificationChannel("servi_voice", "SERVI voice assistant", NotificationManager.IMPORTANCE_LOW))
        val notification = if (Build.VERSION.SDK_INT >= 26)
            Notification.Builder(this, "servi_voice").setContentTitle("SERVI AI active").setContentText("Voice assistant microphone service").setSmallIcon(android.R.drawable.ic_btn_speak_now).build()
        else Notification.Builder(this).setContentTitle("SERVI AI active").setSmallIcon(android.R.drawable.ic_btn_speak_now).build()
        startForeground(41, notification)
        running = true
        listen()
    }

    private fun listen() {
        if (!running || !SpeechRecognizer.isRecognitionAvailable(this)) return
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onResults(bundle: Bundle?) {
                val phrase = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (phrase.contains("hey servi", true)) {
                    tts?.speak("Yes, how can I help?", TextToSpeech.QUEUE_FLUSH, null, "wake")
                    val command = phrase.substringAfter("hey servi", "").trim()
                    if (command.isNotBlank()) CommandRouter.run(this@AssistantService, command, tts)
                }
                if (running) handler.postDelayed({ listen() }, 500)
            }
            override fun onError(error: Int) { if (running) handler.postDelayed({ listen() }, 1500) }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
        try { recognizer?.startListening(intent) } catch (_: Exception) { }
    }

    override fun onInit(status: Int) {}
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY
    override fun onDestroy() { running = false; handler.removeCallbacksAndMessages(null); recognizer?.destroy(); tts?.shutdown(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
