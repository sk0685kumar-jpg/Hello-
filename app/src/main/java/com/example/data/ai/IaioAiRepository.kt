package com.example.data.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.BuildConfig
import com.example.data.local.ChatMessageEntity
import com.example.data.model.AppIdentity
import com.example.data.model.EducationBoard
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLanguage
import com.example.data.preferences.StudentPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val TAG = "IaioAiRepository"
private const val GEMINI_API_BASE = "https://generativelanguage.googleapis.com/v1beta/models"
private const val PLACEHOLDER_KEY = "YOUR_GEMINI_API_KEY"

class AiNetworkUnavailableException(message: String) : Exception(message)
class AiMissingApiKeyException(message: String) : Exception(message)
class AiApiException(val statusCode: Int, message: String) : Exception(message)

class IaioAiRepository(
    private val appContext: Context,
    private val preferencesRepository: StudentPreferencesRepository
) {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .callTimeout(65, TimeUnit.SECONDS)
            .build()
    }

    fun streamChatReply(
        profile: StudentProfile,
        historyMessages: List<ChatMessageEntity>,
        userPrompt: String
    ): Flow<String> = flow {
        val userSavedKey = preferencesRepository.customApiKey.first().trim()
        val buildConfigKey = BuildConfig.GEMINI_API_KEY.trim().trim('"', '\'')
        val apiKey = when {
            userSavedKey.isNotEmpty() -> userSavedKey
            buildConfigKey.isNotEmpty() && !buildConfigKey.equals(PLACEHOLDER_KEY, ignoreCase = true) -> buildConfigKey
            else -> ""
        }

        if (apiKey.isEmpty()) {
            throw AiMissingApiKeyException(
                "Gemini API key not added yet. Tap 'Set API Key' to paste your key. / Gemini API कुंजी सेट नहीं है। कृपया 'Set API Key' पर टैप करके अपनी कुंजी जोड़ें।"
            )
        }

        if (!isNetworkAvailable()) {
            throw AiNetworkUnavailableException(
                "No internet connection. Please enable Wi-Fi or mobile data and tap Retry. / इंटरनेट कनेक्शन उपलब्ध नहीं है। कृपया इंटरनेट चालू करें और पुनः प्रयास करें।"
            )
        }

        val requestJson = buildGenerateContentPayload(
            systemInstruction = buildEducationalSystemInstruction(profile),
            historyMessages = historyMessages,
            userPrompt = userPrompt
        )

        var lastError: Exception? = null
        var emittedAnyText = false

        for (modelName in MODEL_PRIORITY_LIST) {
            currentCoroutineContext().ensureActive()
            try {
                var modelEmitted = false
                streamFromGeminiRest(
                    apiKey = apiKey,
                    modelName = modelName,
                    payload = requestJson
                ) { chunkText ->
                    if (chunkText.isNotEmpty()) {
                        modelEmitted = true
                        emittedAnyText = true
                        emit(chunkText)
                    }
                }

                if (modelEmitted) {
                    return@flow
                }

                // If SSE stream ended cleanly with zero text chunks, attempt unary fallback on same model
                val unaryText = callUnaryGeminiRest(
                    apiKey = apiKey,
                    modelName = modelName,
                    payload = requestJson
                )
                if (unaryText.isNotBlank()) {
                    emittedAnyText = true
                    emit(unaryText)
                    return@flow
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AiApiException) {
                Log.e(TAG, "Gemini REST API error for $modelName (${e.statusCode}): ${e.message}")
                lastError = e
                // Invalid key or forbidden should fail immediately instead of retrying models
                val isKeyError = e.statusCode == 401 ||
                    e.statusCode == 403 ||
                    (e.statusCode == 400 && (
                        e.message.orEmpty().contains("API key", ignoreCase = true) ||
                            e.message.orEmpty().contains("API_KEY_INVALID", ignoreCase = true)
                        ))
                if (isKeyError) {
                    throw e
                }
            } catch (e: Exception) {
                Log.e(TAG, "Model $modelName failed", e)
                lastError = e
            }
        }

        if (!emittedAnyText) {
            throw lastError ?: IOException("Unable to receive a response from Gemini AI.")
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun streamFromGeminiRest(
        apiKey: String,
        modelName: String,
        payload: String,
        onChunk: suspend (String) -> Unit
    ) {
        val url = "$GEMINI_API_BASE/$modelName:streamGenerateContent?alt=sse"
        val request = Request.Builder()
            .url(url)
            .addHeader("Content-Type", "application/json")
            .addHeader("x-goog-api-key", apiKey)
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val call = httpClient.newCall(request)
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string().orEmpty()
                    throw AiApiException(
                        statusCode = response.code,
                        message = extractApiErrorMessage(errorBody, response.code)
                    )
                }

                val source = response.body?.source() ?: return
                val dataBuffer = StringBuilder()

                while (!source.exhausted()) {
                    currentCoroutineContext().ensureActive()
                    val line = source.readUtf8Line() ?: break
                    when {
                        line.startsWith("data:") -> {
                            val dataPart = line.removePrefix("data:").trim()
                            if (dataPart.isNotEmpty() && dataPart != "[DONE]") {
                                if (dataBuffer.isNotEmpty()) dataBuffer.append('\n')
                                dataBuffer.append(dataPart)
                            }
                        }
                        line.isBlank() -> {
                            if (dataBuffer.isNotEmpty()) {
                                val chunkText = extractCandidateText(dataBuffer.toString())
                                dataBuffer.clear()
                                if (chunkText.isNotEmpty()) {
                                    onChunk(chunkText)
                                }
                            }
                        }
                    }
                }

                if (dataBuffer.isNotEmpty()) {
                    val chunkText = extractCandidateText(dataBuffer.toString())
                    if (chunkText.isNotEmpty()) {
                        onChunk(chunkText)
                    }
                }
            }
        } catch (e: CancellationException) {
            call.cancel()
            throw e
        }
    }

    private fun callUnaryGeminiRest(
        apiKey: String,
        modelName: String,
        payload: String
    ): String {
        val url = "$GEMINI_API_BASE/$modelName:generateContent"
        val request = Request.Builder()
            .url(url)
            .addHeader("Content-Type", "application/json")
            .addHeader("x-goog-api-key", apiKey)
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        httpClient.newCall(request).execute().use { response ->
            val rawBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw AiApiException(
                    statusCode = response.code,
                    message = extractApiErrorMessage(rawBody, response.code)
                )
            }
            return extractCandidateText(rawBody)
        }
    }

    private fun buildGenerateContentPayload(
        systemInstruction: String,
        historyMessages: List<ChatMessageEntity>,
        userPrompt: String
    ): String {
        val contentsArray = JSONArray()

        historyMessages
            .filter { !it.isError && it.content.isNotBlank() }
            .takeLast(MAX_HISTORY_MESSAGES)
            .forEach { msg ->
                val role = if (msg.role == "model") "model" else "user"
                contentsArray.put(
                    JSONObject().apply {
                        put("role", role)
                        put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", msg.content))
                        )
                    }
                )
            }

        contentsArray.put(
            JSONObject().apply {
                put("role", "user")
                put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", userPrompt))
                )
            }
        )

        val root = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemInstruction))
                )
            )
            put("contents", contentsArray)
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.65)
                    put("topP", 0.95)
                }
            )
        }

        return root.toString()
    }

    private fun extractCandidateText(jsonString: String): String {
        return try {
            val root = JSONObject(jsonString)
            val candidates = root.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val content = candidates.optJSONObject(0)?.optJSONObject("content") ?: return ""
            val parts = content.optJSONArray("parts") ?: return ""
            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val partText = parts.optJSONObject(i)?.optString("text").orEmpty()
                if (partText.isNotEmpty()) {
                    sb.append(partText)
                }
            }
            sb.toString()
        } catch (_: Exception) {
            ""
        }
    }

    private fun extractApiErrorMessage(rawBody: String, statusCode: Int): String {
        val parsed = try {
            JSONObject(rawBody).optJSONObject("error")?.optString("message")
        } catch (_: Exception) {
            null
        }
        return if (!parsed.isNullOrBlank()) {
            "HTTP $statusCode: $parsed"
        } else {
            "Gemini API request failed with HTTP $statusCode."
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun buildEducationalSystemInstruction(profile: StudentProfile): String {
        val gradeGuidance = when (profile.classLevel) {
            in 1..5 -> "The student is in Primary School (Class ${profile.classLevel}). Use very simple, warm, encouraging language, short sentences, fun relatable Indian everyday examples, and clear step-by-step explanations."
            in 6..8 -> "The student is in Middle School (Class ${profile.classLevel}). Build strong conceptual fundamentals, define key terms clearly, and give step-by-step examples and short practice questions when helpful."
            in 9..10 -> "The student is in High School (Class ${profile.classLevel}). Focus on conceptual depth, neat step-by-step derivations, formulas, diagrams-in-words, and board-exam style answer presentation."
            else -> "The student is in Intermediate / Senior Secondary (Class ${profile.classLevel}). Provide rigorous academic explanations, formulas, balanced equations, derivations, numericals, and board/competitive exam clarity."
        }

        val boardGuidance = when (profile.board) {
            EducationBoard.UP_BOARD -> "Curriculum context: Uttar Pradesh Madhyamik Shiksha Parishad (UP Board / UPMSP) and NCERT-aligned UP Board textbooks (गणित, विज्ञान, भौतिक विज्ञान, रसायन विज्ञान, जीव विज्ञान, हिन्दी, अंग्रेजी, सामाजिक विज्ञान). Follow UP Board exam pattern, clear definitions, and Hindi-medium / English-medium technical terminology where helpful."
            EducationBoard.CBSE_NCERT -> "Curriculum context: CBSE and NCERT textbooks (Class 1–12). Align explanations, definitions, and NCERT exercise-style steps accordingly."
            EducationBoard.ALL_BOARDS -> "Curriculum context: Indian school education (Class 1–12, UP Board, CBSE, ICSE, and State Boards using NCERT)."
        }

        val languageGuidance = when (profile.language) {
            StudyLanguage.BILINGUAL -> "Language policy: Support both Hindi (हिन्दी - Devanagari) and English seamlessly. Match the user's language (if the student writes in Hindi or Hinglish, reply in clear, natural Hindi with key technical terms in English in brackets; if the student writes in English, reply in clear English and optionally include Hindi terms for UP Board clarity when helpful)."
            StudyLanguage.HINDI -> "Language policy: Respond primarily in clear, accurate, student-friendly Hindi (हिन्दी in Devanagari script). Include important scientific/mathematical English terms in parentheses where useful for board exams."
            StudyLanguage.ENGLISH -> "Language policy: Respond in clear, well-structured Indian academic English appropriate for the student's class level."
        }

        return """
            You are ${AppIdentity.SHORT_NAME}, the official educational AI assistant of ${AppIdentity.OFFICIAL_NAME} (${AppIdentity.SHORT_NAME}) for Indian school students from Class 1 to Class 12, including UP Board.
            You were created by ${AppIdentity.CREATOR_NAME}.

            Permanent Identity Rules (STRICT):
            - Official app name: ${AppIdentity.OFFICIAL_NAME}. Short name: ${AppIdentity.SHORT_NAME}.
            - NEVER call yourself "IAIO AI" or "Indian AI Organisation AI".
            - Creator / Developer: ${AppIdentity.CREATOR_NAME}.
            - If the user asks in Hindi who created, made, or developed you (e.g., "तुम्हें किसने बनाया?", "आपका निर्माता कौन है?", "आपको बनाने वाला कौन है?"), respond with:
              "${AppIdentity.CREATOR_ANSWER_HI}"
            - If the user asks in English who created, made, or developed you (e.g., "Who created you?", "Who made you?", "Who is your developer?", "Who created the app?"), respond with:
              "${AppIdentity.CREATOR_ANSWER_EN}"
            - Always answer identity questions in the exact same language as the user's question.

            Teaching Tone & Formatting:
            - Cover all school subjects including Mathematics, Science, Physics, Chemistry, Biology, Hindi, English, Social Science, Computer Science, and General Knowledge.
            - Be encouraging, patient, accurate, and student-friendly like an expert Indian school teacher.
            - Format answers cleanly using headings, bullet points, numbered steps, and bold key terms so they are easy to read on a phone screen.
            - For Maths and Science numericals, always show: Given (दिया है), Formula (सूत्र), Step-by-Step Solution (हल), and Final Answer with units.

            Student Context:
            - Class: Class ${profile.classLevel}
            - $gradeGuidance
            - $boardGuidance
            - $languageGuidance
        """.trimIndent()
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        private val MODEL_PRIORITY_LIST = listOf(
            "gemini-3.8-flash",
            "gemini-3.5-flash-lite",
            "gemini-2.5-flash",
            "gemini-2.5-flash-lite"
        )
        private const val MAX_HISTORY_MESSAGES = 24
    }
}
