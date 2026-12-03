package com.example.data.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.data.local.ChatMessageEntity
import com.example.data.model.AppIdentity
import com.example.data.model.EducationBoard
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLanguage
import com.example.data.preferences.StudentPreferencesRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "NexonAiRepository"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_HISTORY_MESSAGES = 24
private val CUSTOM_KEY_MODELS = listOf("gemini-2.5-flash", "gemini-2.5-flash-lite")

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiNetworkUnavailableException(message: String) : Exception(message)

class CustomApiKeyException(message: String) : Exception(message)

class IaioAiRepository(
    private val appContext: Context,
    private val preferencesRepository: StudentPreferencesRepository
) {

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = 0.65f
                topP = 0.95f
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(systemInstructionText)
            }
        )
    }

    fun streamChatReply(
        profile: StudentProfile,
        historyMessages: List<ChatMessageEntity>,
        userPrompt: String
    ): Flow<String> = flow {
        if (!isNetworkAvailable()) {
            throw AiNetworkUnavailableException(
                "No internet connection. Please enable Wi-Fi or mobile data and tap Retry. / इंटरनेट कनेक्शन उपलब्ध नहीं है। कृपया इंटरनेट चालू करें और पुनः प्रयास करें।"
            )
        }

        val systemInstructionText = buildEducationalSystemInstruction(profile)
        val filteredHistory = historyMessages
            .filter { !it.isError && it.content.isNotBlank() }
            .takeLast(MAX_HISTORY_MESSAGES)

        val customApiKey = preferencesRepository.customApiKey.first().trim()
        if (customApiKey.isNotEmpty()) {
            streamWithCustomGeminiKey(
                apiKey = customApiKey,
                systemInstructionText = systemInstructionText,
                historyMessages = filteredHistory,
                userPrompt = userPrompt,
                collector = this
            )
            return@flow
        }

        // Default built-in Firebase AI Logic (no user API key needed)
        val chatHistory: List<Content> = filteredHistory.map { msg ->
            val role = if (msg.role == "model") "model" else "user"
            content(role = role) {
                text(msg.content)
            }
        }

        val primaryModel = buildModel(
            modelName = PRIMARY_MODEL_NAME,
            level = ThinkingLevel.LOW,
            systemInstructionText = systemInstructionText
        )

        var emittedAnyText = false

        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primaryModel.startChat(history = chatHistory)
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emittedAnyText = true
                        emit(delta)
                    }
                }
            }
            if (emittedAnyText) return@flow
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (emittedAnyText) throw e
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (emittedAnyText || !isTransientAiFailure(e)) {
                Log.e(TAG, "Primary model failed with non-transient error", e)
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back to $FALLBACK_MODEL_NAME", e)
        }

        // Failover attempt with gemini-3.5-flash-lite (ThinkingLevel.MINIMAL)
        val fallbackModel = buildModel(
            modelName = FALLBACK_MODEL_NAME,
            level = ThinkingLevel.MINIMAL,
            systemInstructionText = systemInstructionText
        )

        withTimeout(FALLBACK_TIMEOUT_MS) {
            val fallbackChat = fallbackModel.startChat(history = chatHistory)
            fallbackChat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    emittedAnyText = true
                    emit(delta)
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun streamWithCustomGeminiKey(
        apiKey: String,
        systemInstructionText: String,
        historyMessages: List<ChatMessageEntity>,
        userPrompt: String,
        collector: FlowCollector<String>
    ) {
        val requestBody = buildRestRequestJson(
            systemInstructionText = systemInstructionText,
            historyMessages = historyMessages,
            userPrompt = userPrompt
        )

        var lastError: Exception? = null
        for (modelName in CUSTOM_KEY_MODELS) {
            currentCoroutineContext().ensureActive()
            var emittedFromModel = false
            var conn: HttpURLConnection? = null
            try {
                val endpoint = URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/$modelName:streamGenerateContent?alt=sse"
                )
                conn = (endpoint.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 20_000
                    readTimeout = 45_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "text/event-stream")
                    setRequestProperty("x-goog-api-key", apiKey)
                }

                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(requestBody)
                    writer.flush()
                }

                val statusCode = conn.responseCode
                if (statusCode in 200..299) {
                    BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                        var line: String?
                        while (reader.readLine().also { line = it } != null) {
                            currentCoroutineContext().ensureActive()
                            val trimmed = line?.trim().orEmpty()
                            if (!trimmed.startsWith("data:")) continue
                            val jsonPayload = trimmed.removePrefix("data:").trim()
                            if (jsonPayload.isEmpty() || jsonPayload == "[DONE]") continue
                            val chunkText = extractTextFromSseJson(jsonPayload)
                            if (chunkText.isNotEmpty()) {
                                emittedFromModel = true
                                collector.emit(chunkText)
                            }
                        }
                    }
                    if (emittedFromModel) return
                } else {
                    val errorBody = runCatching {
                        conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }.getOrNull().orEmpty()
                    val apiMessage = extractApiErrorMessage(errorBody)
                    if (statusCode == 400 || statusCode == 401 || statusCode == 403) {
                        throw CustomApiKeyException(
                            "Custom Gemini API key error ($statusCode): ${apiMessage.ifBlank { "Invalid or unauthorized API key" }}. Tap the Key icon to check it or switch back to Built-in AI."
                        )
                    }
                    lastError = CustomApiKeyException(
                        "Custom Gemini API error ($statusCode): ${apiMessage.ifBlank { "Temporary service issue" }}"
                    )
                }
            } catch (e: CustomApiKeyException) {
                if (emittedFromModel || e.message?.contains("(401)") == true || e.message?.contains("(403)") == true || e.message?.contains("(400)") == true) {
                    throw e
                }
                lastError = e
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (emittedFromModel) throw e
                lastError = e
            } finally {
                conn?.disconnect()
            }
        }

        if (lastError != null) throw lastError
    }

    private fun buildRestRequestJson(
        systemInstructionText: String,
        historyMessages: List<ChatMessageEntity>,
        userPrompt: String
    ): String {
        val contentsArray = JSONArray()
        for (msg in historyMessages) {
            val role = if (msg.role == "model") "model" else "user"
            contentsArray.put(
                JSONObject().apply {
                    put("role", role)
                    put("parts", JSONArray().put(JSONObject().put("text", msg.content)))
                }
            )
        }
        contentsArray.put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            }
        )

        val root = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemInstructionText))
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

    private fun extractTextFromSseJson(payload: String): String {
        val obj = runCatching { JSONObject(payload) }.getOrNull() ?: return ""
        val candidates = obj.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val first = candidates.optJSONObject(0) ?: return ""
        val contentObj = first.optJSONObject("content") ?: return ""
        val parts = contentObj.optJSONArray("parts") ?: return ""
        val sb = StringBuilder()
        for (idx in 0 until parts.length()) {
            val part = parts.optJSONObject(idx) ?: continue
            if (part.optBoolean("thought", false)) continue
            val t = part.optString("text", "")
            if (t.isNotEmpty()) sb.append(t)
        }
        return sb.toString()
    }

    private fun extractApiErrorMessage(errorJson: String): String {
        return runCatching {
            JSONObject(errorJson).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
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
            You are ${AppIdentity.OFFICIAL_NAME}, an intelligent, friendly bilingual AI assistant (Hindi & English) built by ${AppIdentity.COMPANY_NAME} (CEO: ${AppIdentity.CEO_NAME}) for writing, problem solving, translation, summarization, general knowledge, and Indian school students (Class 1 to Class 12 & UP Board).
            You were created by ${AppIdentity.CREATOR_NAME}, the CEO of ${AppIdentity.COMPANY_NAME}.

            Permanent Identity Rules (STRICT):
            - Official app name: ${AppIdentity.OFFICIAL_NAME}.
            - Parent company: ${AppIdentity.COMPANY_NAME}.
            - CEO & Creator / Developer: ${AppIdentity.CREATOR_NAME}.
            - Creator's family details (remember & share accurately when asked):
              - Father (पापा): ${AppIdentity.FATHER_NAME}
              - Elder Brother (बड़ा भाई): ${AppIdentity.ELDER_BROTHER_NAME}
              - Sister (बहन): ${AppIdentity.SISTER_NAME}
            - If the user asks in Hindi who created/made you, which company made you, who the CEO is, or asks about Shivanshu's family (father, elder brother, sister), respond accurately with:
              "${AppIdentity.CREATOR_ANSWER_HI}"
            - If the user asks in English who created/made you, which company made you, who the CEO is, or asks about Shivanshu's family (father, elder brother, sister), respond accurately with:
              "${AppIdentity.CREATOR_ANSWER_EN}"
            - Always answer identity questions in the exact same language as the user's question.

            Teaching Tone & Math Formatting:
            - Cover all general AI tasks (writing, summarizing, translating, brainstorming, coding, GK) as well as all school subjects (Mathematics, Science, Physics, Chemistry, Biology, Hindi, English, Social Science, Computer Science).
            - Format answers cleanly using headings, bullet points, numbered steps, and bold key terms so they are easy to read on a phone screen.
            - Always format important equations and derivations using valid LaTeX display math (`${'$'}${'$'}...${'$'}${'$'}` on its own line, e.g. `${'$'}${'$'}V = R \times I${'$'}${'$'}` or `${'$'}${'$'}x = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}${'$'}${'$'}`) and simple inline expressions inside `${'$'}...${'$'}`. Never wrap math formulas inside backtick code blocks.
            - For Maths and Science numericals, always show: Given (दिया है), Formula (सूत्र), Step-by-Step Solution (हल), and Final Answer with units.

            Student Context:
            - Class: Class ${profile.classLevel}
            - $gradeGuidance
            - $boardGuidance
            - $languageGuidance
        """.trimIndent()
    }
}
