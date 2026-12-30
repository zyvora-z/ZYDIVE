package ir.zyvora.zydive

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var output: TextView
    private lateinit var state: TextView
    private var recognizer: SpeechRecognizer? = null
    private lateinit var tts: TextToSpeech

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        render()
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
        }
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 54, 28, 28)
            setBackgroundColor(0xFF081326.toInt())
        }
        val brand = TextView(this).apply {
            text = "ZYDIVE"
            textSize = 34f
            setTextColor(0xFF48C6FF.toInt())
        }
        state = TextView(this).apply {
            text = "OFFLINE AI ASSISTANT • v0.1.0"
            textSize = 13f
            setTextColor(0xFF9BB6D8.toInt())
        }
        output = TextView(this).apply {
            text = "سلام! من ZYDIVE هستم.\nبرای شروع، دکمه صحبت را بزن."
            textSize = 19f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 34, 0, 34)
        }
        val listen = Button(this).apply {
            text = "🎙 صحبت کن"
            setOnClickListener { listen() }
        }
        val openInstagram = Button(this).apply {
            text = "OPEN INSTAGRAM"
            setOnClickListener { command("اینستاگرام را باز کن") }
        }
        val say = Button(this).apply {
            text = "خواندن پاسخ"
            setOnClickListener { speak(output.text.toString()) }
        }
        root.addView(brand)
        root.addView(state)
        root.addView(output)
        root.addView(listen)
        root.addView(openInstagram)
        root.addView(say)
        setContentView(root)
    }

    private fun listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            state.text = "Speech recognition service unavailable"
            return
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { sr ->
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { state.text = "Listening..." }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { state.text = "Processing..." }
                override fun onError(error: Int) { state.text = "Speech error: $error" }
                override fun onResults(results: Bundle?) {
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    output.text = text.ifBlank { "صدایی تشخیص داده نشد." }
                    state.text = "Ready"
                    if (text.isNotBlank()) command(text)
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-IR")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            sr.startListening(intent)
        }
    }

    private fun command(raw: String) {
        val text = raw.lowercase(Locale.ROOT)
        if (text.contains("اینستاگرام") || text.contains("instagram")) {
            val launch = packageManager.getLaunchIntentForPackage("com.instagram.android")
            if (launch != null) {
                startActivity(launch)
                output.text = "در حال باز کردن اینستاگرام..."
            } else {
                output.text = "اینستاگرام نصب نیست."
            }
        } else {
            output.text = "متوجه شدم: $raw"
            speak("متوجه شدم. $raw")
        }
    }

    private fun speak(text: String) {
        if (::tts.isInitialized) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "zydive-utterance")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts.language = Locale("fa", "IR")
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
