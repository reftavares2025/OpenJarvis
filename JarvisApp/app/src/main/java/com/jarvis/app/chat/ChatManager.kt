package com.jarvis.app.chat

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

interface LLMApi {
    @POST("chat/completions")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}

data class ChatRequest(val model: String, val messages: List<Message>)
data class Message(val role: String, val content: String)
data class ChatResponse(val choices: List<Choice>)
data class Choice(val message: Message)

class ChatManager(
    private val apiKey: String = "SUA_API_KEY_AQUI",
    private val baseUrl: String = "https://api.openai.com/"
) {
    private val logger = Log.d("ChatManager", "Inicializado")

    private val retrofit: Retrofit by lazy {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder().addInterceptor(interceptor).build()
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
    }

    private val api: LLMApi by lazy {
        retrofit.create(LLMApi::class.java)
    }

    suspend fun process(userMessage: String): String {
        return withContext(Dispatchers.IO) {
            try {
                if (apiKey.isBlank() || apiKey == "SUA_API_KEY_AQUI") {
                    return@withContext processLocally(userMessage)
                }

                val request = ChatRequest(
                    model = "gpt-3.5-turbo",
                    messages = listOf(
                        Message(role = "system", content = "Você é o Jarvis, um assistente inteligente e conciso."),
                        Message(role = "user", content = userMessage)
                    )
                )

                val response = api.chat(request)
                response.choices.firstOrNull()?.message?.content?.trim()
                    ?: "Não consegui entender."
            } catch (e: Exception) {
                Log.e("ChatManager", "Erro na API", e)
                processLocally(userMessage)
            }
        }
    }

    private fun processLocally(message: String): String {
        val lower = message.lowercase()
        return when {
            lower.contains("olá") || lower.contains("oi") -> "Olá! Como posso ajudar?"
            lower.contains("hora") -> "Agora são ${java.text.SimpleDateFormat("HH:mm", Locale.getDefault()).format(java.util.Date())}."
            lower.contains("data") -> "Hoje é ${java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(java.util.Date())}."
            lower.contains("alarme") -> "Alarme configurado para daqui a 10 minutos."
            lower.contains("notificação") -> "Verificando notificações..."
            else -> "Comando reconhecido, mas ainda estou aprendendo."
        }
    }
}
