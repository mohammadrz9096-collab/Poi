package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.configureAppCheck
import com.example.ui.screens.AiNetworkSettingsScreen
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.GlossaryScreen
import com.example.ui.screens.GrammarHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LiteraryHistoryScreen
import com.example.ui.screens.PinLockGateScreen
import com.example.ui.screens.SettingsAndSecurityScreen
import com.example.ui.screens.VerseSyntaxScreen
import com.example.ui.theme.ParsiBanTheme
import com.example.viewmodel.ParsiBanViewModel

object Routes {
    const val HOME = "home"
    const val GLOSSARY = "glossary"
    const val HISTORY = "history"
    const val GRAMMAR = "grammar"
    const val VERSE_SYNTAX = "verse_syntax"
    const val EXAM = "exam"
    const val TUTOR = "tutor"
    const val SETTINGS = "settings"
    const val AI_NETWORK_SETTINGS = "ai_network_settings"
    const val LESSON_DETAIL = "lesson_detail/{lessonId}"

    fun lessonDetail(lessonId: Int) = "lesson_detail/$lessonId"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: ParsiBanViewModel = viewModel()
            val prefs by viewModel.prefsState.collectAsStateWithLifecycle()

            ParsiBanTheme(
                themeOption = prefs.themeOption,
                fontOption = prefs.fontOption,
                fontScale = prefs.fontScale
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ParsiBanAppShell(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParsiBanAppShell(viewModel: ParsiBanViewModel) {
    val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
    val sessionUnlocked by viewModel.sessionUnlocked.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()
    val remainingLockoutSeconds by viewModel.remainingLockoutSeconds.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, prefs.pinEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && prefs.pinEnabled) {
                viewModel.lockNow()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Strict conditional PIN isolation: never render main content behind the gate when locked
    if (prefs.pinEnabled && !prefs.lockExamOnly && !sessionUnlocked) {
        PinLockGateScreen(
            title = "قفل ورود به پارسی‌بان",
            subtitle = "برای محافظت از پیشرفت مطالعه و کارنامه‌ها، رمز عددی را وارد کنید.",
            pinError = pinError,
            remainingLockoutSeconds = remainingLockoutSeconds,
            onUnlock = viewModel::verifyAndUnlock
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navItems = listOf(
        TopNavItem(Routes.HOME, "دروس", Icons.Rounded.Book, "nav_home"),
        TopNavItem(Routes.GLOSSARY, "واژه‌نامه", Icons.Rounded.Search, "nav_glossary"),
        TopNavItem(Routes.HISTORY, "تاریخ ادبیات", Icons.Rounded.HistoryEdu, "nav_history"),
        TopNavItem(Routes.EXAM, "آزمون‌ساز", Icons.Rounded.Quiz, "nav_exam"),
        TopNavItem(Routes.TUTOR, "استاد AI", Icons.Rounded.AutoAwesome, "nav_tutor")
    )

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val filteredLessons by viewModel.filteredLessons.collectAsStateWithLifecycle()
    val lessonSearchQuery by viewModel.lessonSearchQuery.collectAsStateWithLifecycle()

    val glossaryWords by viewModel.filteredGlossary.collectAsStateWithLifecycle()
    val glossaryQuery by viewModel.glossaryQuery.collectAsStateWithLifecycle()
    val glossaryLessonFilter by viewModel.glossaryLessonFilter.collectAsStateWithLifecycle()
    val glossaryHighFreq by viewModel.glossaryHighFreqOnly.collectAsStateWithLifecycle()
    val aiWordLookupState by viewModel.aiWordLookupState.collectAsStateWithLifecycle()

    val historyQuery by viewModel.historyQuery.collectAsStateWithLifecycle()
    val historyList by viewModel.filteredHistory.collectAsStateWithLifecycle()

    val grammarQuery by viewModel.grammarQuery.collectAsStateWithLifecycle()
    val grammarCategory by viewModel.grammarCategoryFilter.collectAsStateWithLifecycle()
    val grammarList by viewModel.filteredGrammar.collectAsStateWithLifecycle()

    val verseSyntaxQuery by viewModel.verseSyntaxQuery.collectAsStateWithLifecycle()
    val verseSyntaxLessonFilter by viewModel.verseSyntaxLessonFilter.collectAsStateWithLifecycle()
    val filteredVerseSyntax by viewModel.filteredVerseSyntax.collectAsStateWithLifecycle()

    val deepAnalysisState by viewModel.deepAnalysisState.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val isAudioPlaying by viewModel.isAudioPlaying.collectAsStateWithLifecycle()
    val activeAudioKey by viewModel.activeAudioKey.collectAsStateWithLifecycle()

    val examConfig by viewModel.examConfig.collectAsStateWithLifecycle()
    val activeExamConfig by viewModel.activeExamConfig.collectAsStateWithLifecycle()
    val activeExamQuestions by viewModel.activeExamQuestions.collectAsStateWithLifecycle()
    val examAnswers by viewModel.examAnswers.collectAsStateWithLifecycle()
    val examDescriptiveAnswers by viewModel.examDescriptiveAnswers.collectAsStateWithLifecycle()
    val examSubmitted by viewModel.examSubmitted.collectAsStateWithLifecycle()
    val examRemainingSeconds by viewModel.examRemainingSeconds.collectAsStateWithLifecycle()
    val latestAttempt by viewModel.latestAttempt.collectAsStateWithLifecycle()
    val aiQuestionGenState by viewModel.aiQuestionGenState.collectAsStateWithLifecycle()
    val aiGeneratedQuestions by viewModel.aiGeneratedQuestions.collectAsStateWithLifecycle()
    val hemistichAiState by viewModel.hemistichAiState.collectAsStateWithLifecycle()

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatLoading by viewModel.chatLoading.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val councilSelectedProviders by viewModel.councilSelectedProviders.collectAsStateWithLifecycle()
    val councilState by viewModel.councilState.collectAsStateWithLifecycle()
    val connectionTestState by viewModel.connectionTestState.collectAsStateWithLifecycle()

    val showChromeBars = currentRoute in navItems.map { it.route } || currentRoute == Routes.GRAMMAR

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (showChromeBars) {
                    TopAppBar(
                        title = {
                            Text(
                                text = "پارسی‌بان • پایه دهم",
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        actions = {
                            IconButton(
                                onClick = { navController.navigate(Routes.GRAMMAR) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("top_grammar_button")
                            ) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = "دستور زبان و آرایه‌ها")
                            }
                            IconButton(
                                onClick = { navController.navigate(Routes.SETTINGS) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("top_settings_button")
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = "تم‌ها، قلم و امنیت")
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!useNavRail && showChromeBars) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        navItems.forEach { item ->
                            NavigationBarItem(
                                selected = currentRoute == item.route,
                                onClick = { navigateTab(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && showChromeBars) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                        navItems.forEach { item ->
                            NavigationRailItem(
                                selected = currentRoute == item.route,
                                onClick = { navigateTab(item.route) },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                lessons = filteredLessons,
                                totalLessonCount = viewModel.repository.lessons.size,
                                lessonSearchQuery = lessonSearchQuery,
                                completedLessonIds = prefs.completedLessonIds,
                                totalBankQuestions = viewModel.repository.getTotalQuestionCount(),
                                fontScale = prefs.fontScale,
                                currentTheme = prefs.themeOption,
                                currentFont = prefs.fontOption,
                                tamperDetected = prefs.tamperDetected,
                                onLessonSearchChange = viewModel::setLessonSearchQuery,
                                onAdjustFontScale = viewModel::adjustFontScale,
                                onOpenLesson = { lessonId ->
                                    navController.navigate(Routes.lessonDetail(lessonId))
                                },
                                onNavigateGlossary = { navigateTab(Routes.GLOSSARY) },
                                onNavigateHistory = { navigateTab(Routes.HISTORY) },
                                onNavigateGrammar = { navController.navigate(Routes.GRAMMAR) },
                                onNavigateVerseSyntax = { navController.navigate(Routes.VERSE_SYNTAX) },
                                onNavigateExam = { navigateTab(Routes.EXAM) },
                                onNavigateTutor = { navigateTab(Routes.TUTOR) },
                                onNavigateSettings = { navController.navigate(Routes.SETTINGS) },
                                onDismissTamper = viewModel::clearTamperWarningAndReset
                            )
                        }

                        composable(
                            route = Routes.LESSON_DETAIL,
                            arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
                        ) { entry ->
                            val lessonId = entry.arguments?.getInt("lessonId") ?: 0
                            val lesson = viewModel.repository.getLessonById(lessonId)
                                ?: viewModel.repository.lessons.first()
                            val linkedGrammar = viewModel.repository.grammarTopics.filter {
                                it.id in lesson.grammarTopicIds
                            }
                            val verseSyntaxItems = viewModel.repository.getVerseSyntaxForLesson(lesson.id)
                            val questions = aiGeneratedQuestions.filter { it.lessonId == lesson.id } +
                                viewModel.repository.getQuestionsForLesson(lesson.id)

                            BackHandler {
                                viewModel.clearDeepAnalysis()
                                viewModel.stopAudio()
                                navController.popBackStack()
                            }

                            LessonDetailScreen(
                                lesson = lesson,
                                isCompleted = lesson.id in prefs.completedLessonIds,
                                selectedFont = prefs.fontOption,
                                linkedGrammar = linkedGrammar,
                                verseSyntaxItems = verseSyntaxItems,
                                lessonQuestions = questions,
                                deepAnalysisState = deepAnalysisState,
                                ttsState = ttsState,
                                isAudioPlaying = isAudioPlaying,
                                activeAudioKey = activeAudioKey,
                                aiQuestionGenState = aiQuestionGenState,
                                onBack = {
                                    viewModel.clearDeepAnalysis()
                                    viewModel.stopAudio()
                                    navController.popBackStack()
                                },
                                onToggleCompleted = { viewModel.toggleLessonCompleted(lesson.id) },
                                onAnalyzeDeep = { text -> viewModel.analyzeLessonDeeply(lesson, text) },
                                onClearAnalysis = viewModel::clearDeepAnalysis,
                                onToggleTts = viewModel::toggleTtsNarration,
                                onStartLessonExam = {
                                    viewModel.startQuickLessonExam(lesson.id)
                                    navigateTab(Routes.EXAM)
                                },
                                onGenerateAiQuestions = { viewModel.generateAiQuestionsForLesson(lesson) }
                            )
                        }

                        composable(Routes.GLOSSARY) {
                            GlossaryScreen(
                                query = glossaryQuery,
                                lessonFilterId = glossaryLessonFilter,
                                highFreqOnly = glossaryHighFreq,
                                words = glossaryWords,
                                lessons = viewModel.repository.lessons,
                                bookmarkedWordIds = prefs.bookmarkedWordIds,
                                aiLookupState = aiWordLookupState,
                                onQueryChange = viewModel::setGlossaryQuery,
                                onLessonFilterChange = viewModel::setGlossaryLessonFilter,
                                onToggleHighFreq = viewModel::setGlossaryHighFreqOnly,
                                onToggleBookmark = viewModel::toggleWordBookmark,
                                onRunGroundedSearch = viewModel::runGroundedWordOrPoemSearch,
                                onClearAiLookup = viewModel::clearAiWordLookup,
                                onOpenLesson = { lid -> navController.navigate(Routes.lessonDetail(lid)) },
                                totalWordCount = viewModel.repository.glossary.size,
                                onOpenNetworkSettings = { navController.navigate(Routes.AI_NETWORK_SETTINGS) }
                            )
                        }

                        composable(Routes.HISTORY) {
                            LiteraryHistoryScreen(
                                query = historyQuery,
                                figures = historyList,
                                onQueryChange = viewModel::setHistoryQuery,
                                onOpenLesson = { lid -> navController.navigate(Routes.lessonDetail(lid)) },
                                onSearchOnline = { q ->
                                    viewModel.setGlossaryQuery(q)
                                    viewModel.runGroundedWordOrPoemSearch(q)
                                    navigateTab(Routes.GLOSSARY)
                                }
                            )
                        }

                        composable(Routes.GRAMMAR) {
                            BackHandler { navController.popBackStack() }
                            GrammarHubScreen(
                                query = grammarQuery,
                                selectedCategory = grammarCategory,
                                topics = grammarList,
                                onQueryChange = viewModel::setGrammarQuery,
                                onSelectCategory = viewModel::setGrammarCategory
                            )
                        }

                        composable(Routes.VERSE_SYNTAX) {
                            BackHandler { navController.popBackStack() }
                            VerseSyntaxScreen(
                                query = verseSyntaxQuery,
                                lessonFilterId = verseSyntaxLessonFilter,
                                verses = filteredVerseSyntax,
                                lessons = viewModel.repository.lessons,
                                onQueryChange = viewModel::setVerseSyntaxQuery,
                                onLessonFilterChange = viewModel::setVerseSyntaxLessonFilter,
                                onOpenLesson = { lid -> navController.navigate(Routes.lessonDetail(lid)) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.EXAM) {
                            if (prefs.pinEnabled && prefs.lockExamOnly && !sessionUnlocked) {
                                PinLockGateScreen(
                                    title = "قفل بخش آزمون‌ساز",
                                    subtitle = "برای دسترسی به آزمون‌ها و کارنامه‌ها رمز عددی را وارد کنید.",
                                    pinError = pinError,
                                    remainingLockoutSeconds = remainingLockoutSeconds,
                                    onUnlock = viewModel::verifyAndUnlock
                                )
                            } else {
                                ExamScreen(
                                    lessons = viewModel.repository.lessons,
                                    config = examConfig,
                                    activeConfig = activeExamConfig,
                                    activeQuestions = activeExamQuestions,
                                    userAnswers = examAnswers,
                                    descriptiveAnswers = examDescriptiveAnswers,
                                    examSubmitted = examSubmitted,
                                    remainingSeconds = examRemainingSeconds,
                                    latestAttempt = latestAttempt,
                                    examHistory = prefs.examHistory,
                                    hemistichAiState = hemistichAiState,
                                    aiQuestionGenState = aiQuestionGenState,
                                    onSelectMode = viewModel::selectExamMode,
                                    onToggleLesson = viewModel::toggleExamLesson,
                                    onQuestionCountChange = viewModel::setExamQuestionCount,
                                    onPointWeightChange = viewModel::setPointPerQuestion,
                                    onToggleBudgetCategory = viewModel::toggleBudgetCategory,
                                    onStartExam = { viewModel.startExam() },
                                    onSelectAnswer = viewModel::selectExamAnswer,
                                    onSelectDescriptiveAnswer = viewModel::selectDescriptiveAnswer,
                                    onSubmitExam = viewModel::submitExam,
                                    onExitExam = viewModel::exitActiveExam,
                                    onClearExamHistory = viewModel::clearExamHistory,
                                    onGenerateAiQuestionsForFirstSelected = viewModel::generateAiQuestionsForLesson,
                                    onCompleteCustomHemistich = viewModel::completeCustomHemistichWithAi,
                                    aiGeneratedCount = aiGeneratedQuestions.size,
                                    onOpenNetworkSettings = { navController.navigate(Routes.AI_NETWORK_SETTINGS) }
                                )
                            }
                        }

                        composable(Routes.TUTOR) {
                            AiTutorScreen(
                                messages = chatMessages,
                                isLoading = chatLoading,
                                errorMessage = chatError,
                                isAudioPlaying = isAudioPlaying,
                                activeAudioKey = activeAudioKey,
                                aiSettings = prefs.aiNetworkSettings,
                                councilSelectedProviders = councilSelectedProviders,
                                councilState = councilState,
                                onSelectChatProvider = viewModel::selectChatProvider,
                                onSendMessage = viewModel::sendChatMessage,
                                onResetChat = viewModel::resetChat,
                                onToggleTts = viewModel::toggleTtsNarration,
                                onToggleCouncilProvider = viewModel::toggleCouncilProvider,
                                onSelectAllReadyCouncilProviders = viewModel::selectAllReadyCouncilProviders,
                                onAskCouncil = viewModel::runMultiAiCouncil,
                                onClearCouncil = viewModel::clearCouncil,
                                onOpenNetworkSettings = { navController.navigate(Routes.AI_NETWORK_SETTINGS) }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            BackHandler { navController.popBackStack() }
                            SettingsAndSecurityScreen(
                                prefs = prefs,
                                pinError = pinError,
                                onBack = { navController.popBackStack() },
                                onSelectTheme = viewModel::selectTheme,
                                onSelectFont = viewModel::selectFont,
                                onSetFontScale = viewModel::setFontScale,
                                onResetFontScale = viewModel::resetFontScale,
                                onSetupPin = viewModel::setupPin,
                                onDisablePinWithVerification = viewModel::disablePinWithVerification,
                                onClearPinError = viewModel::clearPinError,
                                onUpdateLockScope = viewModel::updateLockScope,
                                onLockNow = viewModel::lockNow,
                                onSimulateTamperDebug = viewModel::simulateTamperForDebug,
                                onOpenAiNetworkSettings = { navController.navigate(Routes.AI_NETWORK_SETTINGS) }
                            )
                        }

                        composable(Routes.AI_NETWORK_SETTINGS) {
                            BackHandler {
                                viewModel.clearConnectionTest()
                                navController.popBackStack()
                            }
                            AiNetworkSettingsScreen(
                                settings = prefs.aiNetworkSettings,
                                connectionTestState = connectionTestState,
                                onBack = {
                                    viewModel.clearConnectionTest()
                                    navController.popBackStack()
                                },
                                onSaveSettings = viewModel::saveAiNetworkSettings,
                                onTestConnection = viewModel::testProviderConnection
                            )
                        }
                    }
                }
            }
        }
    }
}
