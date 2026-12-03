
package com.hazer.assistant

import android.app.Activity
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.content.Intent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var speech: SpeechRecognizer
    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)
        layout.setBackgroundColor(Color.rgb(15, 20, 35))

        val title = TextView(this)
        title.text = "HAZER"
        title.textSize = 38f
        title.setTextColor(Color.WHITE)
        title.gravity = Gravity.CENTER

        status = TextView(this)
        status.text = "Asistan hazır"
        status.textSize = 20f
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER

        val button = Button(this)
        button.text = "HAZER'İ KONUŞTUR"

        button.setOnClickListener {
            startListening()
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(button)

        setContentView(layout)

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speech = SpeechRecognizer.createSpeechRecognizer(this)
        }
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts.language = Locale("tr", "TR")
        }
    }

    private fun startListening() {
        if (!::speech.isInitialized) return

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "tr-TR")

        speech.setRecognitionListener(object :
            android.speech.RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
                status.text = "Seni dinliyorum..."
            }

            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )
                val command = words?.firstOrNull() ?: ""
                status.text = command
                answer(command)
            }

            override fun onError(error: Int) {
                status.text = "Tekrar deneyebilirsin."
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        speech.startListening(intent)
    }

    private fun answer(command: String) {
        val response = when {
            command.contains("merhaba", true) ->
                "Merhaba, ben Hazer."

            command.contains("nasılsın", true) ->
                "İyiyim, teşekkür ederim."

            command.contains("adın ne", true) ->
                "Benim adım Hazer."

            command.contains("saat", true) ->
                "Şu an saat " +
                java.text.SimpleDateFormat(
                    "HH:mm", Locale.getDefault()
                ).format(java.util.Date())

            else ->
                "Seni dinledim. Bu komutu henüz öğrenmedim."
        }

        status.text = response
        tts.speak(response, TextToSpeech.QUEUE_FLUSH, null, "hazer")
    }

    override fun onDestroy() {
        if (::speech.isInitialized) speech.destroy()
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }
}
