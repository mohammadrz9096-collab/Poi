package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.GeminiRepository
import com.example.ai.MultiAiClient
import com.example.ai.MultiAiOrchestrator
import com.example.ai.PersianAudioPlayer
import com.example.data.ParsiBanRepository
import com.example.data.PreferencesRepository
import com.example.data.UserPreferencesState
import com.example.model.AiNetworkSettings
import com.example.model.AiProviderConfig
import com.example.model.AiProviderId
import com.example.model.BudgetCategory
import com.example.model.ChatMessage
import com.example.model.ExamAttemptRecord
import com.example.model.ExamConfig
import com.example.model.ExamMode
import com.example.model.ExamQuestion
import com.example.model.GrammarCategory
import com.example.model.GrammarTopic
import com.example.model.Lesson
import com.example.model.LiteraryFigure
import com.example.model.MultiAiCouncilState
import com.example.model.SearchableWord
import com.example.model.VerseSyntaxAnalysis
import com.example.security.SecurityManager
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.AppThemeOption
import com.example.util.PersianTextNormalizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "ParsiBanViewModel"
private const val MAX_SEARCH_LENGTH = 80
private const val MAX_COUNCIL_PROMPT_LENGTH = 1500

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

class ParsiBanViewModel(application: Application) : AndroidViewModel(application) {

    private val securityManager = SecurityManager(application)
    private val prefsRepo = PreferencesRepository(application, securityManager)
    val repository = ParsiBanRepository()
    private val geminiRepo = GeminiRepository()
    private val multiAiClient = MultiAiClient(securityManager)
    private val orchestrator = MultiAiOrchestrator(geminiRepo, multiAiClient)
    private val audioPlayer = PersianAudioPlayer(application)

    val prefsState: StateFlow<UserPreferencesState> = prefsRepo.stateFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferencesState()
    )

    // App Lock & Exam Lock session flags (declared before init so Dispatchers.Main.immediate never reads null)
    private val _sessionUnlocked = MutableStateFlow(false)
    val sessionUnlocked: StateFlow<Boolean> = _sessionUnlocked.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _remainingLockoutSeconds = MutableStateFlow(0)
    val remainingLockoutSeconds: StateFlow<Int> = _remainingLockoutSeconds.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepo.ensureInstallationUuid()
        }
        viewModelScope.launch {
            while (isActive) {
                val until = prefsState.value.pinLockoutUntilMillis
                val now = System.currentTimeMillis()
                val remSec = if (until > now) ((until - now + 999L) / 1000L).toInt() else 0
                _remainingLockoutSeconds.value = remSec
                delay(1_000L)
            }
        }
    }

    // Audio playback state
    val isAudioPlaying: StateFlow<Boolean> = audioPlayer.isPlaying
    val activeAudioKey: StateFlow<String?> = audioPlayer.activeKey
    private val _ttsState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val ttsState: StateFlow<AiTaskState<String>> = _ttsState.asStateFlow()

    // Lesson search
    private val _lessonSearchQuery = MutableStateFlow("")
    val lessonSearchQuery: StateFlow<String> = _lessonSearchQuery.asStateFlow()

    val filteredLessons: StateFlow<List<Lesson>> = _lessonSearchQuery.combine(
        MutableStateFlow(repository.lessons)
    ) { q, list ->
        if (q.isBlank()) list
        else list.filter { lesson ->
            PersianTextNormalizer.matches(lesson.title, q) ||
                PersianTextNormalizer.matches(lesson.numberLabel, q) ||
                PersianTextNormalizer.matches(lesson.subtitle, q) ||
                PersianTextNormalizer.matches(lesson.authorName, q) ||
                lesson.vocabularyStart.any { PersianTextNormalizer.matches(it.word, q) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.lessons)

    // Glossary filters & search
    private val _glossaryQuery = MutableStateFlow("")
    val glossaryQuery: StateFlow<String> = _glossaryQuery.asStateFlow()

    private val _glossaryLessonFilter = MutableStateFlow<Int?>(null)
    val glossaryLessonFilter: StateFlow<Int?> = _glossaryLessonFilter.asStateFlow()

    private val _glossaryHighFreqOnly = MutableStateFlow(false)
    val glossaryHighFreqOnly: StateFlow<Boolean> = _glossaryHighFreqOnly.asStateFlow()

    val filteredGlossary: StateFlow<List<SearchableWord>> = combine(
        _glossaryQuery,
        _glossaryLessonFilter,
        _glossaryHighFreqOnly
    ) { q, lessonId, freqOnly ->
        repository.searchGlossary(q, lessonId, freqOnly)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.glossary)

    private val _aiWordLookupState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val aiWordLookupState: StateFlow<AiTaskState<String>> = _aiWordLookupState.asStateFlow()
    private var onlineSearchJob: Job? = null

    // Literary History search
    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    private val _historyLessonFilter = MutableStateFlow<Int?>(null)
    val historyLessonFilter: StateFlow<Int?> = _historyLessonFilter.asStateFlow()

    val filteredHistory: StateFlow<List<LiteraryFigure>> = combine(
        _historyQuery,
        _historyLessonFilter
    ) { q, lessonId ->
        repository.searchLiteraryFigures(q, lessonId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.literaryFigures)

    // Grammar filter + search
    private val _grammarQuery = MutableStateFlow("")
    val grammarQuery: StateFlow<String> = _grammarQuery.asStateFlow()

    private val _grammarCategoryFilter = MutableStateFlow<GrammarCategory?>(null)
    val grammarCategoryFilter: StateFlow<GrammarCategory?> = _grammarCategoryFilter.asStateFlow()

    val filteredGrammar: StateFlow<List<GrammarTopic>> = combine(
        _grammarQuery,
        _grammarCategoryFilter
    ) { q, cat ->
        repository.searchGrammarTopics(q, cat)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.grammarTopics)

    // Verse Syntax filter + search
    private val _verseSyntaxQuery = MutableStateFlow("")
    val verseSyntaxQuery: StateFlow<String> = _verseSyntaxQuery.asStateFlow()

    private val _verseSyntaxLessonFilter = MutableStateFlow<Int?>(null)
    val verseSyntaxLessonFilter: StateFlow<Int?> = _verseSyntaxLessonFilter.asStateFlow()

    val filteredVerseSyntax: StateFlow<List<VerseSyntaxAnalysis>> = combine(
        _verseSyntaxQuery,
        _verseSyntaxLessonFilter
    ) { q, lessonId ->
        repository.searchVerseSyntax(q, lessonId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.verseSyntaxList)

    // Lesson Deep Analysis & AI Job Guards
    private val _deepAnalysisState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val deepAnalysisState: StateFlow<AiTaskState<String>> = _deepAnalysisState.asStateFlow()
    private var deepAnalysisJob: Job? = null
    private var ttsJob: Job? = null
    private var aiQuestionGenJob: Job? = null
    private var hemistichJob: Job? = null
    private var chatJob: Job? = null
    private var councilJob: Job? = null
    private var connectionTestJob: Job? = null

    // Multi-AI Council & Iran Connection Test State
    private val _councilSelectedProviders = MutableStateFlow(
        setOf(AiProviderId.GEMINI_NATIVE, AiProviderId.OPENAI_CHATGPT, AiProviderId.DEEPSEEK)
    )
    val councilSelectedProviders: StateFlow<Set<AiProviderId>> = _councilSelectedProviders.asStateFlow()

    private val _councilState = MutableStateFlow(MultiAiCouncilState())
    val councilState: StateFlow<MultiAiCouncilState> = _councilState.asStateFlow()

    private val _connectionTestState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val connectionTestState: StateFlow<AiTaskState<String>> = _connectionTestState.asStateFlow()

    // Smart Exam Builder & Runner State (saved config separated from active quick-exam config)
    private val _examConfig = MutableStateFlow(ExamConfig())
    val examConfig: StateFlow<ExamConfig> = _examConfig.asStateFlow()

    private val _activeExamConfig = MutableStateFlow(ExamConfig())
    val activeExamConfig: StateFlow<ExamConfig> = _activeExamConfig.asStateFlow()

    private val _aiGeneratedQuestions = MutableStateFlow<List<ExamQuestion>>(emptyList())
    val aiGeneratedQuestions: StateFlow<List<ExamQuestion>> = _aiGeneratedQuestions.asStateFlow()

    private val _aiQuestionGenState = MutableStateFlow<AiTaskState<Int>>(AiTaskState.Idle)
    val aiQuestionGenState: StateFlow<AiTaskState<Int>> = _aiQuestionGenState.asStateFlow()

    private val _hemistichAiState = MutableStateFlow<AiTaskState<ExamQuestion>>(AiTaskState.Idle)
    val hemistichAiState: StateFlow<AiTaskState<ExamQuestion>> = _hemistichAiState.asStateFlow()

    private val _activeExamQuestions = MutableStateFlow<List<ExamQuestion>>(emptyList())
    val activeExamQuestions: StateFlow<List<ExamQuestion>> = _activeExamQuestions.asStateFlow()

    private val _examAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val examAnswers: StateFlow<Map<Int, Int>> = _examAnswers.asStateFlow()

    private val _examDescriptiveAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val examDescriptiveAnswers: StateFlow<Map<Int, String>> = _examDescriptiveAnswers.asStateFlow()

    private val _examSubmitted = MutableStateFlow(false)
    val examSubmitted: StateFlow<Boolean> = _examSubmitted.asStateFlow()

    private val _latestAttempt = MutableStateFlow<ExamAttemptRecord?>(null)
    val latestAttempt: StateFlow<ExamAttemptRecord?> = _latestAttempt.asStateFlow()

    private val _examRemainingSeconds = MutableStateFlow(0)
    val examRemainingSeconds: StateFlow<Int> = _examRemainingSeconds.asStateFlow()
    private var examTimerJob: Job? = null

    // Multi-turn Literary Chat
    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome",
                isUser = false,
                text = "سلام! من «استاد پارسی‌بان» هستم. می‌توانید مستقیم با جمنای گفتگو کنید یا در بخش «شورای هوش مصنوعی» و «تنظیم اینترنت ایران»، ChatGPT، Claude، DeepSeek، Grok و درگاه‌های ایرانی را متصل کنید."
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    // Theme, Font Family & Font Size Controls
    fun selectTheme(option: AppThemeOption) {
        viewModelScope.launch { prefsRepo.setTheme(option) }
    }

    fun selectFont(option: AppFontOption) {
        viewModelScope.launch { prefsRepo.setFontOption(option) }
    }

    fun adjustFontScale(delta: Float) {
        val next = (prefsState.value.fontScale + delta).coerceIn(0.85f, 1.45f)
        viewModelScope.launch { prefsRepo.setFontScale(next) }
    }

    fun setFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.45f)
        viewModelScope.launch { prefsRepo.setFontScale(clamped) }
    }

    fun resetFontScale() {
        viewModelScope.launch { prefsRepo.setFontScale(1.0f) }
    }

    // Security & PIN Lock Controls with Rate Limiting & Current-PIN Verification
    fun verifyAndUnlock(pin: String) {
        val st = prefsState.value
        val now = System.currentTimeMillis()
        if (st.pinLockoutUntilMillis > now) {
            val sec = ((st.pinLockoutUntilMillis - now + 999L) / 1000L).toInt()
            _remainingLockoutSeconds.value = sec
            _pinError.value = "تلاش‌های ناموفق زیاد بود. لطفاً ${PersianTextNormalizer.toPersianDigits(sec.toString())} ثانیه صبر کنید."
            return
        }

        val ok = securityManager.verifyPin(pin, st.pinSalt, st.pinHash)
        viewModelScope.launch {
            val lockoutUntil = prefsRepo.recordPinAttemptResult(ok, now)
            if (ok) {
                _sessionUnlocked.value = true
                _pinError.value = null
                _remainingLockoutSeconds.value = 0
            } else if (lockoutUntil > now) {
                val sec = ((lockoutUntil - now + 999L) / 1000L).toInt()
                _remainingLockoutSeconds.value = sec
                _pinError.value = "رمز نادرست است. قفل موقت برای ${PersianTextNormalizer.toPersianDigits(sec.toString())} ثانیه فعال شد."
            } else {
                _pinError.value = "رمز واردشده نادرست است."
            }
        }
    }

    fun setupPin(pin: String, lockExamOnly: Boolean) {
        if (pin.length < 4 || !pin.all { it.isDigit() }) {
            _pinError.value = "رمز باید حداقل ۴ رقم عددی باشد."
            return
        }
        viewModelScope.launch {
            prefsRepo.setPin(pin, lockExamOnly)
            _sessionUnlocked.value = true
            _pinError.value = null
        }
    }

    fun disablePinWithVerification(currentPin: String, onVerified: () -> Unit = {}) {
        val st = prefsState.value
        val now = System.currentTimeMillis()
        if (st.pinLockoutUntilMillis > now) {
            val sec = ((st.pinLockoutUntilMillis - now + 999L) / 1000L).toInt()
            _pinError.value = "به دلیل تلاش ناموفق، ${PersianTextNormalizer.toPersianDigits(sec.toString())} ثانیه دیگر امتحان کنید."
            return
        }
        val ok = securityManager.verifyPin(currentPin, st.pinSalt, st.pinHash)
        viewModelScope.launch {
            val lockoutUntil = prefsRepo.recordPinAttemptResult(ok, now)
            if (ok) {
                prefsRepo.disablePin()
                _sessionUnlocked.value = true
                _pinError.value = null
                _remainingLockoutSeconds.value = 0
                onVerified()
            } else {
                _pinError.value = if (lockoutUntil > now) {
                    val sec = ((lockoutUntil - now + 999L) / 1000L).toInt()
                    "رمز فعلی نادرست است. قفل موقت: ${PersianTextNormalizer.toPersianDigits(sec.toString())} ثانیه."
                } else {
                    "رمز فعلی نادرست است. امکان غیرفعال‌سازی قفل پین وجود ندارد."
                }
            }
        }
    }

    fun clearPinError() {
        _pinError.value = null
    }

    fun updateLockScope(examOnly: Boolean) {
        viewModelScope.launch { prefsRepo.setLockExamOnly(examOnly) }
    }

    fun lockNow() {
        _sessionUnlocked.value = false
        _pinError.value = null
    }

    fun clearTamperWarningAndReset() {
        viewModelScope.launch { prefsRepo.resetTamperedProgress() }
    }

    fun clearExamHistory() {
        viewModelScope.launch {
            prefsRepo.clearExamHistory()
            _latestAttempt.value = null
        }
    }

    fun simulateTamperForDebug() {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            prefsRepo.simulateTamperLatestRecordForDebug()
        }
    }

    // Progress & Bookmarks
    fun toggleLessonCompleted(lessonId: Int) {
        viewModelScope.launch { prefsRepo.toggleLessonCompleted(lessonId) }
    }

    fun toggleWordBookmark(wordId: String) {
        viewModelScope.launch { prefsRepo.toggleWordBookmark(wordId) }
    }

    // Search Controls (strictly capped at MAX_SEARCH_LENGTH = 80 chars)
    fun setLessonSearchQuery(q: String) { _lessonSearchQuery.value = q.take(MAX_SEARCH_LENGTH) }
    fun setGlossaryQuery(q: String) { _glossaryQuery.value = q.take(MAX_SEARCH_LENGTH) }
    fun setGlossaryLessonFilter(id: Int?) { _glossaryLessonFilter.value = id }
    fun setGlossaryHighFreqOnly(only: Boolean) { _glossaryHighFreqOnly.value = only }

    fun setHistoryQuery(q: String) { _historyQuery.value = q.take(MAX_SEARCH_LENGTH) }
    fun setHistoryLessonFilter(id: Int?) { _historyLessonFilter.value = id }

    fun setGrammarQuery(q: String) { _grammarQuery.value = q.take(MAX_SEARCH_LENGTH) }
    fun setGrammarCategory(cat: GrammarCategory?) { _grammarCategoryFilter.value = cat }

    fun setVerseSyntaxQuery(q: String) { _verseSyntaxQuery.value = q.take(MAX_SEARCH_LENGTH) }
    fun setVerseSyntaxLessonFilter(id: Int?) { _verseSyntaxLessonFilter.value = id }

    // AI Grounded Lookup with Iran-routing failover (cancels prior active request)
    fun runGroundedWordOrPoemSearch(query: String) {
        val cleanQuery = query.trim().take(MAX_SEARCH_LENGTH)
        if (cleanQuery.isBlank()) return
        onlineSearchJob?.cancel()
        onlineSearchJob = viewModelScope.launch {
            _aiWordLookupState.value = AiTaskState.Loading
            try {
                val answer = orchestrator.searchWordOrPoemWithIranRouting(
                    query = cleanQuery,
                    settings = prefsState.value.aiNetworkSettings
                )
                if (answer.isBlank()) {
                    _aiWordLookupState.value = AiTaskState.Error("پاسخی دریافت نشد. دوباره تلاش کنید.")
                } else {
                    _aiWordLookupState.value = AiTaskState.Success(answer)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Grounded search timeout", e)
                _aiWordLookupState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Grounded search failed", e)
                _aiWordLookupState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            }
        }
    }

    fun clearAiWordLookup() {
        onlineSearchJob?.cancel()
        _aiWordLookupState.value = AiTaskState.Idle
    }

    // Deep Literary Analysis with Iran-routing failover
    fun analyzeLessonDeeply(lesson: Lesson, content: String) {
        deepAnalysisJob?.cancel()
        deepAnalysisJob = viewModelScope.launch {
            _deepAnalysisState.value = AiTaskState.Loading
            try {
                val text = orchestrator.analyzeDeeplyWithIranRouting(
                    lessonTitle = "${lesson.numberLabel}: ${lesson.title}",
                    content = content,
                    settings = prefsState.value.aiNetworkSettings
                )
                if (text.isBlank()) {
                    _deepAnalysisState.value = AiTaskState.Error("پاسخی از هوش مصنوعی دریافت نشد.")
                } else {
                    _deepAnalysisState.value = AiTaskState.Success(text)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Deep analysis timeout", e)
                _deepAnalysisState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Deep analysis error", e)
                _deepAnalysisState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            }
        }
    }

    fun clearDeepAnalysis() {
        deepAnalysisJob?.cancel()
        _deepAnalysisState.value = AiTaskState.Idle
    }

    // Gemini TTS Audio Narration
    fun toggleTtsNarration(key: String, textToRead: String) {
        if (isAudioPlaying.value && activeAudioKey.value == key) {
            ttsJob?.cancel()
            audioPlayer.stop()
            _ttsState.value = AiTaskState.Idle
            return
        }
        ttsJob?.cancel()
        ttsJob = viewModelScope.launch {
            _ttsState.value = AiTaskState.Loading
            try {
                val wavBytes = geminiRepo.synthesizePersianSpeech(textToRead)
                audioPlayer.playWavBytes(key, wavBytes) { msg ->
                    _ttsState.value = AiTaskState.Error(msg)
                }
                _ttsState.value = AiTaskState.Success(key)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "TTS timeout", e)
                _ttsState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "TTS synthesis error", e)
                _ttsState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            }
        }
    }

    fun stopAudio() {
        ttsJob?.cancel()
        audioPlayer.stop()
        _ttsState.value = AiTaskState.Idle
    }

    // Smart Exam Builder Actions
    fun selectExamMode(mode: ExamMode) {
        _examConfig.value = _examConfig.value.copy(
            mode = mode,
            selectedLessonIds = mode.defaultLessonIds.toSet()
        )
    }

    fun toggleExamLesson(lessonId: Int) {
        val current = _examConfig.value.selectedLessonIds.toMutableSet()
        if (!current.add(lessonId) && current.size > 1) {
            current.remove(lessonId)
        }
        _examConfig.value = _examConfig.value.copy(
            mode = ExamMode.CUSTOM,
            selectedLessonIds = current
        )
    }

    fun setExamQuestionCount(count: Int) {
        _examConfig.value = _examConfig.value.copy(questionCount = count.coerceIn(5, 60))
    }

    fun setPointPerQuestion(points: Double) {
        _examConfig.value = _examConfig.value.copy(pointPerQuestion = points.coerceIn(0.25, 5.0))
    }

    fun toggleBudgetCategory(category: BudgetCategory) {
        val current = _examConfig.value.enabledCategories.toMutableSet()
        if (!current.add(category) && current.size > 1) {
            current.remove(category)
        }
        _examConfig.value = _examConfig.value.copy(enabledCategories = current)
    }

    fun generateAiQuestionsForLesson(lesson: Lesson) {
        aiQuestionGenJob?.cancel()
        aiQuestionGenJob = viewModelScope.launch {
            _aiQuestionGenState.value = AiTaskState.Loading
            try {
                val created = orchestrator.generateQuestionsWithIranRouting(
                    lesson = lesson,
                    settings = prefsState.value.aiNetworkSettings,
                    count = 5
                )
                if (created.isEmpty()) {
                    _aiQuestionGenState.value = AiTaskState.Error("سوالی تولید نشد.")
                } else {
                    _aiGeneratedQuestions.value = created + _aiGeneratedQuestions.value
                    _aiQuestionGenState.value = AiTaskState.Success(created.size)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI question gen timeout", e)
                _aiQuestionGenState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI question gen error", e)
                _aiQuestionGenState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            }
        }
    }

    fun completeCustomHemistichWithAi(givenHemistich: String, lessonTitle: String) {
        if (givenHemistich.isBlank()) return
        hemistichJob?.cancel()
        hemistichJob = viewModelScope.launch {
            _hemistichAiState.value = AiTaskState.Loading
            try {
                val q = orchestrator.completeHemistichWithIranRouting(
                    givenHemistich = givenHemistich.trim(),
                    lessonTitle = lessonTitle,
                    settings = prefsState.value.aiNetworkSettings
                )
                _hemistichAiState.value = AiTaskState.Success(q)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Hemistich completion timeout", e)
                _hemistichAiState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Hemistich completion error", e)
                _hemistichAiState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            }
        }
    }

    /**
     * Launches a quick exam for a single lesson using a temporary ExamConfig
     * so the user's saved Exam Builder config (_examConfig) is NEVER overwritten.
     */
    fun startQuickLessonExam(lessonId: Int) {
        val quickCfg = _examConfig.value.copy(
            mode = ExamMode.CUSTOM,
            selectedLessonIds = setOf(lessonId),
            questionCount = 20
        )
        launchExamWithConfig(quickCfg)
    }

    fun startExam(overrideLessonId: Int? = null) {
        if (overrideLessonId != null) {
            startQuickLessonExam(overrideLessonId)
        } else {
            launchExamWithConfig(_examConfig.value)
        }
    }

    private fun launchExamWithConfig(cfg: ExamConfig) {
        examTimerJob?.cancel()
        _activeExamConfig.value = cfg
        val generated = repository.generateExamQuestions(cfg, _aiGeneratedQuestions.value)
        _activeExamQuestions.value = generated
        _examAnswers.value = emptyMap()
        _examDescriptiveAnswers.value = emptyMap()
        _examSubmitted.value = false
        _latestAttempt.value = null
        val totalSeconds = (generated.size * 60).coerceAtLeast(60)
        _examRemainingSeconds.value = totalSeconds
        if (generated.isNotEmpty()) {
            examTimerJob = viewModelScope.launch {
                while (isActive && _examRemainingSeconds.value > 0 && !_examSubmitted.value) {
                    delay(1_000L)
                    if (!_examSubmitted.value) {
                        val next = (_examRemainingSeconds.value - 1).coerceAtLeast(0)
                        _examRemainingSeconds.value = next
                        if (next == 0) {
                            submitExam()
                            break
                        }
                    }
                }
            }
        }
    }

    fun selectExamAnswer(questionIndex: Int, optionIndex: Int) {
        if (_examSubmitted.value) return
        _examAnswers.value = _examAnswers.value.toMutableMap().apply {
            put(questionIndex, optionIndex)
        }
    }

    fun selectDescriptiveAnswer(questionIndex: Int, answerText: String) {
        if (_examSubmitted.value) return
        _examDescriptiveAnswers.value = _examDescriptiveAnswers.value.toMutableMap().apply {
            put(questionIndex, answerText.take(600))
        }
    }

    private fun isDescriptiveAnswerCorrect(q: ExamQuestion, studentAnswer: String): Boolean {
        val normAnswer = PersianTextNormalizer.normalize(studentAnswer)
        if (normAnswer.length < 3) return false
        val keywords = q.gradingKeywords.map { PersianTextNormalizer.normalize(it) }.filter { it.isNotEmpty() }
        if (keywords.isEmpty()) {
            val normModel = PersianTextNormalizer.normalize(q.modelAnswer)
            return normModel.isNotEmpty() && (normAnswer in normModel || normModel in normAnswer)
        }
        val hits = keywords.count { kw -> kw in normAnswer }
        val requiredHits = if (keywords.size <= 2) 1 else 2
        return hits >= requiredHits
    }

    fun submitExam() {
        val questions = _activeExamQuestions.value
        if (questions.isEmpty() || _examSubmitted.value) return
        examTimerJob?.cancel()
        val answers = _examAnswers.value
        val descAnswers = _examDescriptiveAnswers.value
        val cfg = _activeExamConfig.value

        var correct = 0
        val perLesson = linkedMapOf<String, Pair<Int, Int>>()
        val perCategory = linkedMapOf<String, Pair<Int, Int>>()

        questions.forEachIndexed { idx, q ->
            val isRight = if (q.isDescriptive || q.budgetCategory == BudgetCategory.DESCRIPTIVE) {
                isDescriptiveAnswerCorrect(q, descAnswers[idx].orEmpty())
            } else {
                answers[idx] == q.correctIndex
            }
            if (isRight) correct++

            val prevL = perLesson[q.lessonTitle] ?: (0 to 0)
            perLesson[q.lessonTitle] = (prevL.first + if (isRight) 1 else 0) to (prevL.second + 1)

            val prevC = perCategory[q.budgetCategory.titleFa] ?: (0 to 0)
            perCategory[q.budgetCategory.titleFa] = (prevC.first + if (isRight) 1 else 0) to (prevC.second + 1)
        }

        val maxScore = questions.size * cfg.pointPerQuestion
        val earnedScore = correct * cfg.pointPerQuestion
        val lessonsSummary = cfg.selectedLessonIds
            .mapNotNull { repository.getLessonById(it)?.numberLabel }
            .joinToString("، ")

        val record = ExamAttemptRecord(
            id = "exam_${System.currentTimeMillis()}",
            timestampMillis = System.currentTimeMillis(),
            modeTitle = cfg.mode.titleFa,
            lessonTitlesSummary = lessonsSummary.ifBlank { "کل دروس" },
            correctCount = correct,
            totalCount = questions.size,
            earnedScore = earnedScore,
            maxScore = maxScore,
            perLessonBreakdown = perLesson,
            perCategoryBreakdown = perCategory,
            isTampered = false
        )
        _examSubmitted.value = true
        _latestAttempt.value = record
        viewModelScope.launch {
            prefsRepo.recordExamAttempt(record)
        }
    }

    fun exitActiveExam() {
        examTimerJob?.cancel()
        _activeExamQuestions.value = emptyList()
        _examAnswers.value = emptyMap()
        _examDescriptiveAnswers.value = emptyMap()
        _examSubmitted.value = false
        _examRemainingSeconds.value = 0
    }

    // Multi-Provider Chat & Iran Network Configuration
    fun selectChatProvider(providerId: AiProviderId) {
        val current = prefsState.value.aiNetworkSettings
        viewModelScope.launch {
            prefsRepo.saveAiNetworkSettings(current.copy(selectedChatProvider = providerId))
        }
    }

    fun saveAiNetworkSettings(
        settings: AiNetworkSettings,
        onSaved: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (settings.universalIranRelayEnabled && settings.universalIranRelayUrl.isNotBlank()) {
            val res = securityManager.validateHttpsEndpoint(settings.universalIranRelayUrl)
            if (res.isFailure) {
                onError(res.exceptionOrNull()?.message ?: "نشانی درگاه ایران نامعتبر است.")
                return
            }
        }
        for ((pid, cfg) in settings.configs) {
            if (pid != AiProviderId.GEMINI_NATIVE && cfg.apiKey.isNotBlank() && cfg.baseUrl.isNotBlank()) {
                val res = securityManager.validateHttpsEndpoint(cfg.baseUrl)
                if (res.isFailure) {
                    onError("${pid.shortNameFa}: ${res.exceptionOrNull()?.message ?: "نشانی نامعتبر"}")
                    return
                }
            }
        }
        viewModelScope.launch {
            prefsRepo.saveAiNetworkSettings(settings)
            _connectionTestState.value = AiTaskState.Idle
            onSaved()
        }
    }

    fun testProviderConnection(providerId: AiProviderId, overrideSettings: AiNetworkSettings? = null) {
        connectionTestJob?.cancel()
        connectionTestJob = viewModelScope.launch {
            _connectionTestState.value = AiTaskState.Loading
            try {
                val activeSettings = overrideSettings ?: prefsState.value.aiNetworkSettings
                val started = System.currentTimeMillis()
                val reply = orchestrator.askSingleProvider(
                    providerId = providerId,
                    settings = activeSettings,
                    historyMessages = emptyList(),
                    userPrompt = "در یک جمله کوتاه سلام کن و نام خودت را بگو."
                )
                val elapsed = System.currentTimeMillis() - started
                val msFa = PersianTextNormalizer.toPersianDigits(elapsed.toString())
                _connectionTestState.value = AiTaskState.Success(
                    "اتصال به ${providerId.shortNameFa} موفق بود ($msFa میلی‌ثانیه): ${reply.take(120)}"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _connectionTestState.value = AiTaskState.Error(geminiRepo.translateErrorToPersian(e))
            }
        }
    }

    fun clearConnectionTest() {
        connectionTestJob?.cancel()
        _connectionTestState.value = AiTaskState.Idle
    }

    // Multi-AI Council Actions (Ask multiple AIs in parallel + comprehensive summary)
    fun toggleCouncilProvider(providerId: AiProviderId) {
        val current = _councilSelectedProviders.value.toMutableSet()
        if (!current.add(providerId) && current.size > 1) {
            current.remove(providerId)
        }
        _councilSelectedProviders.value = current
    }

    fun selectAllReadyCouncilProviders() {
        val settings = prefsState.value.aiNetworkSettings
        val ready = AiProviderId.entries.filter { settings.effectiveConfig(it).isReady }.toSet()
        if (ready.isNotEmpty()) {
            _councilSelectedProviders.value = ready
        }
    }

    fun runMultiAiCouncil(question: String) {
        val clean = question.trim().take(MAX_COUNCIL_PROMPT_LENGTH)
        if (clean.isBlank()) return
        val selected = _councilSelectedProviders.value.toList()
        if (selected.isEmpty()) return

        councilJob?.cancel()
        councilJob = viewModelScope.launch {
            orchestrator.runMultiAiCouncil(
                question = clean,
                selectedProviders = selected,
                settings = prefsState.value.aiNetworkSettings
            ) { state ->
                _councilState.value = state
            }
        }
    }

    fun clearCouncil() {
        councilJob?.cancel()
        _councilState.value = MultiAiCouncilState()
    }

    // Multi-turn Chat Actions (routed through selected AI provider + Iran failover)
    fun sendChatMessage(text: String) {
        val trimmed = text.trim().take(MAX_COUNCIL_PROMPT_LENGTH)
        if (trimmed.isEmpty() || _chatLoading.value) return
        _chatError.value = null
        val previousHistory = _chatMessages.value
        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed
        )
        _chatMessages.value = previousHistory + userMsg
        _chatLoading.value = true

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            try {
                val settings = prefsState.value.aiNetworkSettings
                val reply = orchestrator.askSingleProvider(
                    providerId = settings.selectedChatProvider,
                    settings = settings,
                    historyMessages = previousHistory,
                    userPrompt = trimmed
                )
                if (reply.isBlank()) {
                    _chatError.value = "پاسخ خالی از مدل دریافت شد."
                } else {
                    val aiMsg = ChatMessage(
                        id = "a_${System.currentTimeMillis()}",
                        isUser = false,
                        text = reply
                    )
                    _chatMessages.value = _chatMessages.value + aiMsg
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timeout", e)
                _chatError.value = geminiRepo.translateErrorToPersian(e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat error", e)
                _chatError.value = geminiRepo.translateErrorToPersian(e)
            } finally {
                _chatLoading.value = false
            }
        }
    }

    fun resetChat() {
        chatJob?.cancel()
        _chatLoading.value = false
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome_${System.currentTimeMillis()}",
                isUser = false,
                text = "گفتگوی جدید آغاز شد. سوال ادبی، دستوری یا شعری خود را با هوش مصنوعی انتخابی بپرسید."
            )
        )
        _chatError.value = null
    }

    override fun onCleared() {
        examTimerJob?.cancel()
        onlineSearchJob?.cancel()
        deepAnalysisJob?.cancel()
        ttsJob?.cancel()
        aiQuestionGenJob?.cancel()
        hemistichJob?.cancel()
        chatJob?.cancel()
        councilJob?.cancel()
        connectionTestJob?.cancel()
        audioPlayer.stop()
        super.onCleared()
    }
}
