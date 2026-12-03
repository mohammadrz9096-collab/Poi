package com.example.ai

import com.example.model.AiNetworkSettings
import com.example.model.AiProviderId
import com.example.model.BudgetCategory
import com.example.model.ChatMessage
import com.example.model.CouncilItemStatus
import com.example.model.ExamQuestion
import com.example.model.Lesson
import com.example.model.MultiAiCouncilState
import com.example.model.ProviderCouncilResponse
import com.example.model.QuestionDifficulty
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Coordinates Gemini (Firebase AI Logic), Iran-compatible relays/proxies,
 * third-party LLMs (ChatGPT, Claude, DeepSeek, Grok, OpenRouter), and
 * the parallel Multi-AI Council with synthesized final summary.
 */
class MultiAiOrchestrator(
    private val geminiRepo: GeminiRepository,
    private val multiAiClient: MultiAiClient
) {

    suspend fun askSingleProvider(
        providerId: AiProviderId,
        settings: AiNetworkSettings,
        historyMessages: List<ChatMessage>,
        userPrompt: String
    ): String {
        if (providerId == AiProviderId.GEMINI_NATIVE) {
            return try {
                geminiRepo.generateChatOnce(historyMessages, userPrompt)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val relayCfg = settings.effectiveConfig(AiProviderId.GEMINI_IRAN_RELAY)
                if (settings.iranBypassMode && relayCfg.isReady) {
                    multiAiClient.generateCompletion(relayCfg, historyMessages, userPrompt)
                } else {
                    throw IllegalStateException(geminiRepo.translateErrorToPersian(e), e)
                }
            }
        }

        val cfg = settings.effectiveConfig(providerId)
        return multiAiClient.generateCompletion(cfg, historyMessages, userPrompt)
    }

    suspend fun analyzeDeeplyWithIranRouting(
        lessonTitle: String,
        content: String,
        settings: AiNetworkSettings
    ): String {
        val preferred = settings.selectedChatProvider
        val prompt = "درباره «$lessonTitle» و این متن/بخش، تحلیل عمیق و پیشرفته در چهار بخش بنویس: " +
            "۱) قلمرو زبانی و دستوری، ۲) قلمرو ادبی و آرایه‌ها، ۳) قلمرو فکری و پیام، ۴) دام تستی احتمالی:\n\n$content"

        if (preferred != AiProviderId.GEMINI_NATIVE && settings.effectiveConfig(preferred).isReady) {
            return multiAiClient.generateCompletion(settings.effectiveConfig(preferred), emptyList(), prompt)
        }

        return try {
            var collected = ""
            geminiRepo.streamDeepAnalysis(lessonTitle, content).collect { collected = it }
            collected
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val fallbackProvider = pickIranFallbackProvider(settings)
            if (settings.iranBypassMode && fallbackProvider != null) {
                multiAiClient.generateCompletion(settings.effectiveConfig(fallbackProvider), emptyList(), prompt)
            } else {
                throw IllegalStateException(geminiRepo.translateErrorToPersian(e), e)
            }
        }
    }

    suspend fun searchWordOrPoemWithIranRouting(
        query: String,
        settings: AiNetworkSettings
    ): String {
        val prompt = "با استناد دقیق به منابع معتبر ادبیات فارسی و فرهنگ لغت، درباره عبارت زیر اطلاعات مستند بده: «$query». " +
            "اگر کلمه است: ۱) جایگاه در فارسی دهم، ۲) حداقل ۳ معنی دقیق، ۳) هم‌خانواده‌ها با ریشه عربی/فارسی؛ " +
            "و اگر مصرع یا بیت یا شاعر است: متن کامل و دقیق شعر/شاعر و آثار را ذکر کن."

        val preferred = settings.selectedChatProvider
        if (preferred != AiProviderId.GEMINI_NATIVE && settings.effectiveConfig(preferred).isReady) {
            return multiAiClient.generateCompletion(settings.effectiveConfig(preferred), emptyList(), prompt)
        }

        return try {
            geminiRepo.searchGroundedWordOrPoem(query)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val fallbackProvider = pickIranFallbackProvider(settings)
            if (settings.iranBypassMode && fallbackProvider != null) {
                multiAiClient.generateCompletion(settings.effectiveConfig(fallbackProvider), emptyList(), prompt)
            } else {
                throw IllegalStateException(geminiRepo.translateErrorToPersian(e), e)
            }
        }
    }

    suspend fun completeHemistichWithIranRouting(
        givenHemistich: String,
        lessonTitle: String,
        settings: AiNetworkSettings
    ): ExamQuestion {
        val preferred = settings.selectedChatProvider
        if (preferred == AiProviderId.GEMINI_NATIVE) {
            try {
                return geminiRepo.completeHemistich(givenHemistich, lessonTitle)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val fallback = pickIranFallbackProvider(settings)
                if (!settings.iranBypassMode || fallback == null) {
                    throw IllegalStateException(geminiRepo.translateErrorToPersian(e), e)
                }
                return completeHemistichViaRest(fallback, settings, givenHemistich, lessonTitle)
            }
        }
        return completeHemistichViaRest(preferred, settings, givenHemistich, lessonTitle)
    }

    private suspend fun completeHemistichViaRest(
        providerId: AiProviderId,
        settings: AiNetworkSettings,
        givenHemistich: String,
        lessonTitle: String
    ): ExamQuestion {
        val prompt = """
            فقط یک JSON معتبر (بدون توضیح اضافه) با ساختار زیر برگردان.
            مصرع اول داده‌شده از «$lessonTitle»: «$givenHemistich»
            ساختار دقیق JSON:
            {
              "givenHemistich": "$givenHemistich",
              "options": ["مصرع دوم گزینه ۱", "گزینه ۲", "گزینه ۳", "گزینه ۴"],
              "correctIndex": 0,
              "explanation": "توضیح معنی و آرایه بیت"
            }
        """.trimIndent()
        val raw = multiAiClient.generateCompletion(settings.effectiveConfig(providerId), emptyList(), prompt)
        val json = JSONObject(extractJsonBlock(raw))
        val arr = json.getJSONArray("options")
        val options = (0 until arr.length()).map { arr.getString(it) }.take(4)
        val idx = json.optInt("correctIndex", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0))
        return ExamQuestion(
            id = "ai_hem_${System.currentTimeMillis()}",
            lessonId = 0,
            lessonTitle = lessonTitle,
            budgetCategory = BudgetCategory.VERSE_COMPLETION,
            difficulty = QuestionDifficulty.OLYMPIAD,
            stem = "با توجه به مصرع داده‌شده، مصرع دومِ صحیح را انتخاب کنید:",
            givenHemistich = json.optString("givenHemistich", givenHemistich),
            options = options,
            correctIndex = idx,
            explanation = json.optString("explanation", ""),
            isAiGenerated = true
        )
    }

    suspend fun generateQuestionsWithIranRouting(
        lesson: Lesson,
        settings: AiNetworkSettings,
        count: Int = 5
    ): List<ExamQuestion> {
        val preferred = settings.selectedChatProvider
        if (preferred == AiProviderId.GEMINI_NATIVE) {
            try {
                return geminiRepo.generateAdvancedQuestionsForLesson(lesson, count)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val fallback = pickIranFallbackProvider(settings)
                if (!settings.iranBypassMode || fallback == null) {
                    throw IllegalStateException(geminiRepo.translateErrorToPersian(e), e)
                }
                return generateQuestionsViaRest(fallback, settings, lesson, count)
            }
        }
        return generateQuestionsViaRest(preferred, settings, lesson, count)
    }

    private suspend fun generateQuestionsViaRest(
        providerId: AiProviderId,
        settings: AiNetworkSettings,
        lesson: Lesson,
        count: Int
    ): List<ExamQuestion> {
        val prompt = """
            فقط یک JSON معتبر (بدون متن اضافه) شامل آرایه "questions" با دقیقاً $count سوال تستی ۴ گزینه‌ای سطح پیشرفته برای «${lesson.numberLabel}: ${lesson.title}» بساز.
            مقادیر مجاز category فقط: TRUE_FALSE, WORD_MEANING, VERSE_MEANING, RHETORIC_FINDER, GRAMMAR_SYNTAX, VERSE_COMPLETION, HISTORY_VOCAB
            ساختار:
            {"questions":[{"stem":"...","givenHemistich":"","options":["...","...","...","..."],"correctIndex":0,"category":"GRAMMAR_SYNTAX","explanation":"..."}]}
        """.trimIndent()
        val raw = multiAiClient.generateCompletion(settings.effectiveConfig(providerId), emptyList(), prompt)
        val root = JSONObject(extractJsonBlock(raw))
        val arr = root.getJSONArray("questions")
        return (0 until arr.length()).mapNotNull { i ->
            val item = arr.optJSONObject(i) ?: return@mapNotNull null
            val optsArr = item.optJSONArray("options") ?: return@mapNotNull null
            val options = (0 until optsArr.length()).map { optsArr.getString(it) }.take(4)
            if (options.size < 2) return@mapNotNull null
            val cat = runCatching {
                BudgetCategory.valueOf(item.optString("category", "VERSE_MEANING"))
            }.getOrDefault(BudgetCategory.VERSE_MEANING)
            val hem = item.optString("givenHemistich", "").takeIf { it.isNotBlank() }
            ExamQuestion(
                id = "ai_q_${lesson.id}_${System.currentTimeMillis()}_$i",
                lessonId = lesson.id,
                lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                budgetCategory = cat,
                difficulty = QuestionDifficulty.OLYMPIAD,
                stem = item.getString("stem"),
                givenHemistich = hem,
                options = options,
                correctIndex = item.optInt("correctIndex", 0).coerceIn(0, (options.size - 1).coerceAtLeast(0)),
                explanation = item.optString("explanation", ""),
                isAiGenerated = true
            )
        }
    }

    /**
     * Queries all selected AI models in parallel, streaming per-model completion updates via [onProgress],
     * and then synthesizes one unified, comprehensive & concise Persian answer from all successful replies.
     */
    suspend fun runMultiAiCouncil(
        question: String,
        selectedProviders: List<AiProviderId>,
        settings: AiNetworkSettings,
        onProgress: (MultiAiCouncilState) -> Unit
    ) {
        val participants = selectedProviders.distinct()
        val stateMap = ConcurrentHashMap<AiProviderId, ProviderCouncilResponse>()

        participants.forEach { pid ->
            val cfg = settings.effectiveConfig(pid)
            stateMap[pid] = ProviderCouncilResponse(
                providerId = pid,
                providerTitle = pid.shortNameFa,
                modelUsed = cfg.modelName,
                status = CouncilItemStatus.LOADING
            )
        }

        fun snapshot(
            isRunning: Boolean,
            isSynthesizing: Boolean = false,
            summary: String? = null,
            synthName: String? = null,
            synthErr: String? = null
        ): MultiAiCouncilState {
            val ordered = participants.mapNotNull { stateMap[it] }
            return MultiAiCouncilState(
                question = question,
                isRunning = isRunning,
                isSynthesizing = isSynthesizing,
                responses = ordered,
                synthesizedSummary = summary,
                synthesizerName = synthName,
                synthesisError = synthErr
            )
        }

        onProgress(snapshot(isRunning = true))

        coroutineScope {
            participants.map { pid ->
                launch {
                    val started = System.currentTimeMillis()
                    val cfg = settings.effectiveConfig(pid)
                    val updated = try {
                        if (pid != AiProviderId.GEMINI_NATIVE && !cfg.isReady) {
                            ProviderCouncilResponse(
                                providerId = pid,
                                providerTitle = pid.shortNameFa,
                                modelUsed = cfg.modelName,
                                status = CouncilItemStatus.ERROR,
                                errorMessage = "کلید API یا درگاه برای ${pid.shortNameFa} تنظیم نشده است (از بخش «تنظیم اینترنت ایران و کلیدها» وارد کنید).",
                                durationMs = System.currentTimeMillis() - started
                            )
                        } else {
                            val reply = askSingleProvider(
                                providerId = pid,
                                settings = settings,
                                historyMessages = emptyList(),
                                userPrompt = question
                            )
                            ProviderCouncilResponse(
                                providerId = pid,
                                providerTitle = pid.shortNameFa,
                                modelUsed = cfg.modelName,
                                status = CouncilItemStatus.SUCCESS,
                                answerText = reply,
                                durationMs = System.currentTimeMillis() - started
                            )
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        ProviderCouncilResponse(
                            providerId = pid,
                            providerTitle = pid.shortNameFa,
                            modelUsed = cfg.modelName,
                            status = CouncilItemStatus.ERROR,
                            errorMessage = geminiRepo.translateErrorToPersian(e),
                            durationMs = System.currentTimeMillis() - started
                        )
                    }
                    stateMap[pid] = updated
                    onProgress(snapshot(isRunning = true))
                }
            }.forEach { it.join() }
        }

        val successes = participants.mapNotNull { stateMap[it] }.filter { it.status == CouncilItemStatus.SUCCESS }
        if (successes.isEmpty()) {
            onProgress(
                snapshot(
                    isRunning = false,
                    isSynthesizing = false,
                    synthErr = "هیچ‌یک از مدل‌های انتخاب‌شده پاسخ موفق برنگرداند. اتصال اینترنت یا تنظیمات درگاه ایران را بررسی کنید."
                )
            )
            return
        }

        if (successes.size == 1) {
            val single = successes.first()
            onProgress(
                snapshot(
                    isRunning = false,
                    isSynthesizing = false,
                    summary = "تنها پاسخ موفق از «${single.providerTitle}» دریافت شد؛ خلاصه مستقیم:\n\n${single.answerText}",
                    synthName = single.providerTitle
                )
            )
            return
        }

        onProgress(snapshot(isRunning = true, isSynthesizing = true))

        val synthesisPrompt = buildString {
            append("کاربر این سوال را همزمان از چند هوش مصنوعی پرسیده است:\n«$question»\n\n")
            append("پاسخ‌های دریافت‌شده:\n")
            successes.forEachIndexed { idx, resp ->
                append("--- پاسخ ${idx + 1}: ${resp.providerTitle} (${resp.modelUsed}) ---\n")
                append(resp.answerText.take(2800))
                append("\n\n")
            }
            append(
                "اکنون به عنوان داور ارشد ادبیات فارسی و فناوری، تمام این پاسخ‌ها را ترکیب کن و یک «جواب کلّی، جامع و خلاصه» در ۴ بخش کوتاه و بسیار دقیق به فارسی بنویس:\n" +
                    "۱) جمع‌بندی نهایی و پاسخ قطعی (جامع ولی خلاصه)\n" +
                    "۲) نقاط اشتراک تمام مدل‌ها\n" +
                    "۳) تفاوت‌ها و نکات دقیق‌تر هر مدل\n" +
                    "۴) نکته طلایی و خلاصه ۳ خطی برای مرور سریع"
            )
        }

        val synthProvider = chooseSynthesizer(successes, settings)
        try {
            val synthesized = askSingleProvider(
                providerId = synthProvider,
                settings = settings,
                historyMessages = emptyList(),
                userPrompt = synthesisPrompt
            )
            onProgress(
                snapshot(
                    isRunning = false,
                    isSynthesizing = false,
                    summary = synthesized,
                    synthName = synthProvider.shortNameFa
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Fallback to deterministic merged summary if synthesizer network call fails
            val localSummary = buildString {
                append("جمع‌بندی ترکیبی از ${successes.size} مدل موفق:\n\n")
                successes.forEach { r ->
                    append("• ${r.providerTitle}: ${r.answerText.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()}\n")
                }
            }
            onProgress(
                snapshot(
                    isRunning = false,
                    isSynthesizing = false,
                    summary = localSummary,
                    synthName = "ترکیب خودکار",
                    synthErr = "تلفیق هوشمند با خطا مواجه شد: ${geminiRepo.translateErrorToPersian(e)}"
                )
            )
        }
    }

    private fun chooseSynthesizer(
        successes: List<ProviderCouncilResponse>,
        settings: AiNetworkSettings
    ): AiProviderId {
        if (successes.any { it.providerId == AiProviderId.GEMINI_NATIVE }) return AiProviderId.GEMINI_NATIVE
        if (settings.effectiveConfig(AiProviderId.GEMINI_IRAN_RELAY).isReady) return AiProviderId.GEMINI_IRAN_RELAY
        return successes.first().providerId
    }

    private fun pickIranFallbackProvider(settings: AiNetworkSettings): AiProviderId? {
        val priority = listOf(
            AiProviderId.GEMINI_IRAN_RELAY,
            AiProviderId.OPENAI_CHATGPT,
            AiProviderId.ANTHROPIC_CLAUDE,
            AiProviderId.DEEPSEEK,
            AiProviderId.XAI_GROK,
            AiProviderId.OPENROUTER_CUSTOM
        )
        return priority.firstOrNull { settings.effectiveConfig(it).isReady }
    }

    companion object {
        fun extractJsonBlock(raw: String): String {
            val trimmed = raw.trim()
            val start = trimmed.indexOf('{')
            val end = trimmed.lastIndexOf('}')
            return if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
        }
    }
}
