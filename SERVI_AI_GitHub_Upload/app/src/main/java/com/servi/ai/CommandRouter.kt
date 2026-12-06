package com.servi.ai

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech

object CommandRouter {
    fun run(context: Context, raw: String, tts: TextToSpeech? = null) {
        val q = raw.lowercase().trim()
        fun say(message: String) { tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "servi") }
        when {
            q.contains("youtube") || q.startsWith("play ") -> {
                val term = q.removePrefix("hey servi").replace("on youtube", "").replace("youtube", "").removePrefix("play").trim()
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(term)}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                say("Opening YouTube.")
            }
            q.contains("google") || q.startsWith("search ") -> {
                val term = q.removePrefix("hey servi").replace("on google", "").replace("google", "").removePrefix("search").trim()
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(term)}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                say("Searching Google.")
            }
            q.contains("open settings") -> {
                context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                say("Opening settings.")
            }
            q.contains("call ") -> {
                val number = raw.substringAfter("call ", "").trim()
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(number)}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                say("Please confirm the call in your dialer.")
            }
            q.contains("message") || q.contains("whatsapp") -> {
                say("Messaging apps require your confirmation before sending. Opening the SMS composer.")
                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            q.contains("time") -> say("The time is " + java.text.SimpleDateFormat("h:mm a", Locale.getDefault()).format(java.util.Date()))
            else -> say("I heard you, but that command is not in this starter build.")
        }
    }
}
