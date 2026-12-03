package com.example.ai

import android.util.Log
import com.example.model.BudgetCategory
import com.example.model.ChatMessage
import com.example.model.ExamQuestion
import com.example.model.Lesson
import com.example.model.QuestionDifficulty
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.SpeechMetadata
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val DEEP_THINKING_TIMEOUT_MS = 45_000L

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
    "deadline exceeded"
)

class GeminiRepository {

    private val systemTeacherInstruction = content {
        text(
            "تو «استاد پارسی‌بان»، دبیر مجرب، ادیب و متخصص طراحی آزمون فارسی پایه دهم هستی. " +
                "همیشه به زبان فارسی روان، دقیق، علمی و محترمانه پاسخ بده. " +
                "تحلیل‌ها را در سه قلمرو زبانی، ادبی و فکری دسته‌بندی کن، ریشه واژگان هم‌خانواده را دقیق بگو و از آوردن مطالب نامطمئن خودداری کن."
        )
    }

    private fun createTextModel(
        modelName: String,
        level: ThinkingLevel,
        useSearch: Boolean = false
    ): GenerativeModel = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemTeacherInstruction,
        tools = if (useSearch) listOf(Tool.googleSearch()) else null
    )

    private val primaryChatModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val deepThinkingModel by lazy {
        // High thinking without maxOutputTokens for thorough literary analysis
        createTextModel("gemini-4-hydrogen", ThinkingLevel.HIGH)
    }

    private val groundedSearchModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, useSearch = true)
    }

    private val hemistichSchema = Schema.obj(
        properties = mapOf(
            "givenHemistich" to Schema.string("مصرع اول داده‌شده"),
            "options" to Schema.array(Schema.string(), "چهار گزینه مصرع دوم به فارسی"),
            "correctIndex" to Schema.integer("شماره گزینه صحیح از ۰ تا ۳"),
            "explanation" to Schema.string("توضیح کامل معنی، آرایه‌ها و نکات دستوری بیت")
        )
    )

    private fun hemistichConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = hemistichSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryHemistichModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = hemistichConfig(ThinkingLevel.LOW),
            systemInstruction = systemTeacherInstruction
        )
    }

    private val fallbackHemistichModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = hemistichConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemTeacherInstruction
        )
    }

    private val hardQuestionsSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "stem" to Schema.string("متن سوال تستی پیشرفته فارسی دهم"),
                        "givenHemistich" to Schema.string("در صورت تکمیل مصرع، مصرع اول؛ در غیر این صورت رشته خالی", nullable = true),
                        "options" to Schema.array(Schema.string(), "چهار گزینه تستی"),
                        "correctIndex" to Schema.integer("اندیس پاسخ درست از ۰ تا ۳"),
                        "category" to Schema.enumeration(
                            listOf(
                                "TRUE_FALSE",
                                "WORD_MEANING",
                                "VERSE_MEANING",
                                "RHETORIC_FINDER",
                                "GRAMMAR_SYNTAX",
                                "VERSE_COMPLETION",
                                "HISTORY_VOCAB"
                            ),
                            "دسته‌بندی بودجه‌بندی"
                        ),
                        "explanation" to Schema.string("پاسخنامه تشریحی کامل")
                    ),
                    optionalProperties = listOf("givenHemistich")
                ),
                description = "آرایه ۵ سوال سطح پیشرفته"
            )
        )
    )

    private fun hardQuestionsConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = hardQuestionsSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryQuestionsModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = hardQuestionsConfig(ThinkingLevel.LOW),
            systemInstruction = systemTeacherInstruction
        )
    }

    private val fallbackQuestionsModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = hardQuestionsConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemTeacherInstruction
        )
    }

    @OptIn(PublicPreviewAPI::class)
    private fun createTtsModel(modelName: String): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(voice = Voice("Kore"))
            }
        )

    private val primaryTtsModel by lazy { createTtsModel("gemini-3.8-flash-tts") }
    private val fallbackTtsModel by lazy { createTtsModel("gemini-3.8-flash-lite-tts") }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        primaryTimeoutMs: Long = PRIMARY_TIMEOUT_MS,
        fallbackTimeoutMs: Long = FALLBACK_TIMEOUT_MS,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${primaryTimeoutMs}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(fallbackTimeoutMs) { block(fallback) }
    }

    fun streamDeepAnalysis(lessonTitle: String, promptContent: String): Flow<String> = flow {
        val fullPrompt = "درباره «$lessonTitle» و این متن/بخش، تحلیل عمیق و پیشرفته در چهار بخش بنویس: " +
            "۱) قلمرو زبانی و دستوری، ۲) قلمرو ادبی و آرایه‌ها، ۳) قلمرو فکری و پیام، ۴) دام تستی احتمالی:\n\n$promptContent"

        val result = runWithFallback(
            primary = deepThinkingModel,
            fallback = fallbackChatModel,
            primaryTimeoutMs = DEEP_THINKING_TIMEOUT_MS,
            fallbackTimeoutMs = 20_000L
        ) { model ->
            val sb = StringBuilder()
            model.generateContentStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                }
            }
            sb.toString()
        }
        emit(result)
    }

    suspend fun searchGroundedWordOrPoem(query: String): String {
        val prompt = "با جستجوی دقیق در منابع معتبر ادبیات فارسی و فرهنگ لغت، درباره عبارت زیر اطلاعات مستند بده: «$query». " +
            "اگر کلمه است: ۱) جایگاه در فارسی دهم، ۲) حداقل ۳ معنی دقیق، ۳) هم‌خانواده‌ها با ریشه عربی/فارسی؛ " +
            "و اگر مصرع یا بیت یا شاعر است: متن کامل و دقیق شعر/شاعر و آثار را ذکر کن."
        return runWithFallback(
            primary = groundedSearchModel,
            fallback = fallbackChatModel
        ) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) sb.append(delta)
            }
            sb.toString()
        }
    }

    suspend fun completeHemistich(givenHemistich: String, lessonTitle: String): ExamQuestion {
        val prompt = "مصرع زیر مربوط به «$lessonTitle» یا اشعار هم‌تراز فارسی دهم است:\n«$givenHemistich»\n" +
            "مصرع دومِ دقیق (با جستجو در دانش ادبی معتبر) را به همراه ۳ گزینه انحرافی بسیار نزدیک از نظر وزن و مضمون تولید کن تا دانش‌آموز گزینه صحیح را تشخیص دهد."
        val jsonText = runWithFallback(primaryHemistichModel, fallbackHemistichModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        val obj = JSONObject(jsonText)
        val arr = obj.getJSONArray("options")
        val options = (0 until arr.length()).map { arr.getString(it) }.take(4)
        val idx = obj.optInt("correctIndex", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0))
        return ExamQuestion(
            id = "ai_hem_${System.currentTimeMillis()}",
            lessonId = 0,
            lessonTitle = lessonTitle,
            budgetCategory = BudgetCategory.VERSE_COMPLETION,
            difficulty = QuestionDifficulty.OLYMPIAD,
            stem = "با توجه به مصرع داده‌شده، مصرع دومِ صحیح را انتخاب کنید:",
            givenHemistich = obj.optString("givenHemistich", givenHemistich),
            options = options,
            correctIndex = idx,
            explanation = obj.optString("explanation", ""),
            isAiGenerated = true
        )
    }

    suspend fun generateAdvancedQuestionsForLesson(lesson: Lesson, count: Int = 5): List<ExamQuestion> {
        val prompt = "برای «${lesson.numberLabel}: ${lesson.title}» (${lesson.sourceBook}) دقیقاً $count سوال تستی ۴ گزینه‌ای سطح پیشرفته و مفهومی بساز. " +
            "واژگان درس: ${lesson.vocabularyStart.joinToString("، ") { it.word }}. " +
            "دام‌های تستی درس: ${lesson.nightExamSheet.examTraps.joinToString(" | ")}."
        val jsonText = runWithFallback(primaryQuestionsModel, fallbackQuestionsModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        val root = JSONObject(jsonText)
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).mapNotNull { i ->
            val item = arr.optJSONObject(i) ?: return@mapNotNull null
            val optsArr = item.optJSONArray("options") ?: return@mapNotNull null
            val options = (0 until optsArr.length()).map { optsArr.getString(it) }
            if (options.size < 2) return@mapNotNull null
            val cat = runCatching {
                BudgetCategory.valueOf(item.optString("category", "VERSE_MEANING"))
            }.getOrDefault(BudgetCategory.VERSE_MEANING)
            val hem = item.optString("givenHemistich", "").takeIf { it.isNotBlank() }
            val trimmedOpts = options.take(4)
            ExamQuestion(
                id = "ai_q_${lesson.id}_${System.currentTimeMillis()}_$i",
                lessonId = lesson.id,
                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                budgetCategory = cat,
                difficulty = QuestionDifficulty.OLYMPIAD,
                stem = item.getString("stem"),
                givenHemistich = hem,
                options = trimmedOpts,
                correctIndex = item.optInt("correctIndex", 0).coerceIn(0, (trimmedOpts.size - 1).coerceAtLeast(0)),
                explanation = item.optString("explanation", ""),
                isAiGenerated = true
            )
        }
    }

    fun streamChatMessage(
        historyMessages: List<ChatMessage>,
        userMessage: String
    ): Flow<String> = flow {
        val reply = generateChatOnce(historyMessages, userMessage)
        emit(reply)
    }

    suspend fun generateChatOnce(
        historyMessages: List<ChatMessage>,
        userMessage: String
    ): String {
        val historyContent: List<Content> = historyMessages
            .filter { !it.isStreaming && !it.id.startsWith("welcome") }
            .takeLast(12)
            .map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = historyContent)
            val sb = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                }
            }
            sb.toString().trim()
        }
    }

    suspend fun generateSynthesisOnce(prompt: String): String {
        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                }
            }
            sb.toString().trim()
        }
    }

    @OptIn(PublicPreviewAPI::class)
    suspend fun synthesizePersianSpeech(textToRead: String): ByteArray {
        val prompt = content {
            text(
                text = textToRead.take(3500),
                speechMetadata = SpeechMetadata(style = "آرام، فصیح، ادیبانه و شمرده به فارسی")
            )
        }
        return runWithFallback(primaryTtsModel, fallbackTtsModel) { model ->
            val response = model.generateContent(prompt)
            val part = response.candidates.firstOrNull()?.content?.parts?.firstOrNull()
            if (part is InlineDataPart) {
                part.inlineData
            } else {
                throw IllegalStateException("پاسخ صوتی معتبری از مدل TTS دریافت نشد.")
            }
        }
    }

    fun translateErrorToPersian(e: Throwable): String {
        val msg = e.message.orEmpty()
        val lower = msg.lowercase()
        return when {
            msg.any { it in '\u0600'..'\u06FF' } -> msg
            e is TimeoutCancellationException || e is RequestTimeoutException ->
                "اتصال مستقیم به جمنای با تاخیر یا محدودیت شبکه مواجه شد. در اینترنت ایران می‌توانید از بخش «تنظیم اینترنت ایران و هوش مصنوعی» درگاه واسط یا پروکسی را فعال کنید."
            "unknownhost" in lower || "connect" in lower || "network" in lower || "ssl" in lower || "failed to connect" in lower ->
                "اتصال اینترنت به سرور مستقیم هوش مصنوعی برقرار نشد (احتمال محدودیت اینترنت ایران؛ از درگاه سازگار با ایران استفاده کنید)."
            "location" in lower || "region" in lower || "country" in lower || "not available" in lower ->
                "دسترسی مستقیم در موقعیت شبکه فعلی محدود است؛ لطفاً درگاه سازگار با ایران (AvalAI / GapGPT یا پروکسی) را در تنظیمات هوش مصنوعی فعال کنید."
            "app check" in lower ->
                "تاییدیه امنیتی App Check برای این درخواست صادر نشد؛ از نسخه معتبر برنامه و اتصال پایدار استفاده کنید."
            e is QuotaExceededException || "429" in lower || "quota" in lower ->
                "سهمیه موقت مدل پر شده است؛ لطفاً چند لحظه بعد دوباره تلاش کنید."
            else -> msg.ifBlank { "خطای ارتباط با هوش مصنوعی رخ داد." }
        }
    }
}
