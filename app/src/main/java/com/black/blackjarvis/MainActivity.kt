package com.black.blackjarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.view.Gravity
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.concurrent.thread

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var output: TextView
    private lateinit var input: EditText
    private lateinit var tts: TextToSpeech
    private val prefs by lazy { getSharedPreferences("black_jarvis", MODE_PRIVATE) }
    private val history = mutableListOf<Pair<String, String>>()
    private val requestCodeAudio = 77

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildUi()
        requestAudioPermission()
    }

    private fun buildUi() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(0xFF050A12.toInt())
        }
        val title = TextView(this).apply {
            text = "BLACK JARVIS"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(0xFF00E5FF.toInt())
        }
        val subtitle = TextView(this).apply {
            text = "YOUR PERSONAL AI • TAMIL + ENGLISH"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(0xFF9AB4C8.toInt())
        }
        output = TextView(this).apply {
            text = "Vanakkam! I am BLACK JARVIS.\nAPI key add pannitu chat start pannunga."
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(12, 20, 12, 20)
        }
        val scroll = ScrollView(this).apply { addView(output) }
        input = EditText(this).apply {
            hint = "Type in Tamil or English..."
            setHintTextColor(0xFF78909C.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            setSingleLine(false)
        }
        val ask = Button(this).apply { text = "ASK JARVIS"; setOnClickListener { ask(input.text.toString()) } }
        val voice = Button(this).apply { text = "TALK"; setOnClickListener { startSpeechInput() } }
        val api = Button(this).apply { text = "SET OPENAI API KEY"; setOnClickListener { setApiKey() } }
        val wake = Button(this).apply { text = "START / STOP JARVIS WAKE WORD"; setOnClickListener { toggleWake() } }
        val apps = Button(this).apply { text = "OPEN YOUTUBE / WHATSAPP / CHROME"; setOnClickListener { appMenu() } }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(input)
        layout.addView(ask)
        layout.addView(voice)
        layout.addView(api)
        layout.addView(wake)
        layout.addView(apps)
        setContentView(layout)
    }

    private fun requestAudioPermission() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestCodeAudio)
        }
    }

    private fun setApiKey() {
        val field = EditText(this).apply {
            hint = "OpenAI API key (stored on this phone)"
            setText(prefs.getString("openai_key", ""))
        }
        android.app.AlertDialog.Builder(this)
            .setTitle("OpenAI API key")
            .setView(field)
            .setPositiveButton("SAVE") { _, _ ->
                prefs.edit().putString("openai_key", field.text.toString().trim()).apply()
                speak("API key saved")
            }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun ask(text: String) {
        if (text.isBlank()) return
        output.append("\n\nYOU: $text\nJARVIS: Thinking...")
        input.setText("")
        history.add("user" to text)
        val key = prefs.getString("openai_key", "").orEmpty()
        if (key.isBlank()) {
            output.append("\nOpen SET OPENAI API KEY first.")
            return
        }
        thread {
            try {
                val messages = JSONArray()
                messages.put(JSONObject().put("role", "system").put("content",
                    "You are BLACK JARVIS, a helpful personal assistant. Reply naturally in the language the user uses, including Tamil or English."))
                history.takeLast(12).forEach { (role, content) ->
                    messages.put(JSONObject().put("role", role).put("content", content))
                }
                val body = JSONObject()
                    .put("model", BuildConfig.OPENAI_MODEL)
                    .put("messages", messages)
                    .put("temperature", 0.7)
                val conn = (URL("https://api.openai.com/v1/chat/completions").openConnection() as HttpURLConnection)
                conn.requestMethod = "POST"
                conn.setRequestProperty("Authorization", "Bearer $key")
                conn.setRequestProperty("Content-Type", "application/json")
                conn.connectTimeout = 20000
                conn.readTimeout = 30000
                conn.doOutput = true
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val response = stream.bufferedReader().use { it.readText() }
                if (conn.responseCode !in 200..299) throw Exception(response)
                val answer = JSONObject(response).getJSONArray("choices")
                    .getJSONObject(0).getJSONObject("message").getString("content")
                history.add("assistant" to answer)
                runOnUiThread {
                    output.append("\n$answer")
                    speak(answer)
                }
                conn.disconnect()
            } catch (e: Exception) {
                runOnUiThread { output.append("\nError: ${e.message ?: "Network/API error"}") }
            }
        }
    }

    private fun startSpeechInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            output.append("\nSpeech recognition is not available on this phone.")
            return
        }
        val recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle) {
                val spoken = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                input.setText(spoken)
                recognizer.destroy()
                if (spoken.isNotBlank()) ask(spoken)
            }
            override fun onError(error: Int) { recognizer.destroy(); output.append("\nVoice error: $error") }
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
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        recognizer.startListening(intent)
    }

    private fun toggleWake() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestAudioPermission()
            return
        }
        if (WakeState.running) {
            stopService(Intent(this, WakeWordService::class.java))
            WakeState.running = false
            output.append("\nWake word stopped.")
        } else {
            startForegroundService(Intent(this, WakeWordService::class.java))
            WakeState.running = true
            output.append("\nWake word service requested. Keep its notification visible.")
        }
    }

    private fun appMenu() {
        val names = arrayOf("YouTube", "WhatsApp", "Chrome", "Google Search")
        android.app.AlertDialog.Builder(this).setTitle("Open app")
            .setItems(names) { _, which ->
                when (which) {
                    0 -> launch("com.google.android.youtube")
                    1 -> launch("com.whatsapp")
                    2 -> launch("com.android.chrome")
                    3 -> startActivity(Intent(Intent.ACTION_WEB_SEARCH).putExtra("query", ""))
                }
            }.show()
    }

    private fun launch(pkg: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) startActivity(intent) else output.append("\nApp not installed: $pkg")
    }

    // JARVIS-inspired delivery: calm, lower-pitched and measured.
    // The exact available sound depends on voices installed on the Android phone.
    private fun speak(text: String) {
        if (!::tts.isInitialized) return
        val isTamil = text.any { it in '\\u0B80'..'\\u0BFF' }
        if (isTamil) {
            val result = tts.setLanguage(Locale("ta", "IN"))
            tts.setPitch(0.88f)
            tts.setSpeechRate(0.92f)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.language = Locale("en", "IN")
            }
        } else {
            tts.setLanguage(Locale("en", "US"))
            val englishVoice = tts.voices
                ?.filter { it.locale.language == "en" && !it.isNetworkConnectionRequired }
                ?.sortedWith(compareBy<Voice>(
                    { if (it.name.contains("male", ignoreCase = true)) 0 else 1 },
                    { if (it.locale.country == "US") 0 else 1 }
                ))
                ?.firstOrNull()
            if (englishVoice != null) tts.voice = englishVoice
            tts.setPitch(0.78f)
            tts.setSpeechRate(0.90f)
        }
        tts.speak(text.take(3500), TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale("en", "US"))
            tts.setPitch(0.78f)
            tts.setSpeechRate(0.90f)
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}

object WakeState { var running = false }
