package com.jarvis.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.jarvis.app.databinding.ActivityMainBinding
import com.jarvis.app.vision.VisionManager
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var voiceAssistant: VoiceAssistant
    private lateinit var chatManager: ChatManager
    private lateinit var automationManager: AutomationManager
    private lateinit var visionManager: VisionManager
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        voiceAssistant = VoiceAssistant(this)
        chatManager = ChatManager()
        automationManager = AutomationManager(this)
        visionManager = VisionManager(this)

        tts = TextToSpeech(this, this)

        binding.btnVoice.setOnClickListener {
            voiceAssistant.startListening { text ->
                if (text.isNotBlank()) {
                    handleCommand(text)
                }
            }
        }

        binding.btnCamera.setOnClickListener {
            visionManager.startCamera { result ->
                binding.tvResponse.text = result
                speak(result)
            }
        }
    }

    private fun handleCommand(command: String) {
        binding.tvStatus.text = "Processando: $command"

        val response = chatManager.process(command)

        if (response.contains("automação", ignoreCase = true)) {
            automationManager.execute(response)
        }

        binding.tvResponse.text = response
        speak(response)
        binding.tvStatus.text = "Jarvis - Aguardando comando"
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.getDefault()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        tts?.shutdown()
    }
}
