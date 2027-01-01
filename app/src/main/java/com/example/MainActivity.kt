package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.SpeechController
import com.example.core.attemptAutoSignIn
import com.example.core.configureAppCheck
import com.example.core.ensureFirebaseInitialized
import com.example.core.safeCurrentUser
import com.example.core.safeFirebaseAuth
import com.example.core.safeFirestore
import com.example.core.signOut
import com.example.data.AiTutorService
import com.example.data.AppPreferencesStore
import com.example.data.AppThemeMode
import com.example.data.CurriculumRegistry
import com.example.data.CurriculumSource
import com.example.data.CurriculumUnitsData
import com.example.data.DailyQuestType
import com.example.data.DailyQuestsStore
import com.example.data.FavoritesStore
import com.example.data.GuestLearningStore
import com.example.data.HybridCurriculumRepository
import com.example.data.LearningRepository
import com.example.data.LearningStore
import com.example.data.LexiconCacheStore
import com.example.data.LocalCurriculumSource
import com.example.data.RewardsStore
import com.example.data.StudyAnalyticsStore
import com.example.data.lexicon.LifeTopicId
import com.example.domain.model.CefrLevel
import com.example.domain.model.LanguageSkill
import com.example.domain.model.TutorId
import com.example.domain.model.TutorMode
import com.example.ui.components.TopLearningHeader
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.FavoritesReviewScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.GrammarGuideScreen
import com.example.ui.screens.HomePathScreen
import com.example.ui.screens.LeaderboardProfileScreen
import com.example.ui.screens.LessonQuizScreen
import com.example.ui.screens.LifeTopicsScreen
import com.example.ui.screens.MemoryMapProgressScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlacementTestScreen
import com.example.ui.screens.ScenariosScreen
import com.example.ui.screens.SkillsArenaScreen
import com.example.ui.screens.TutorScreen
import com.example.ui.theme.JadTheme
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.ProfileUiState
import com.example.viewmodel.TutorViewModel
import com.google.firebase.auth.FirebaseAuth

private enum class AppTab(
    val route: String,
    val titleAr: String,
    val icon: ImageVector,
) {
    HOME("home", "المسار", Icons.Rounded.Explore),
    SKILLS("skills", "المهارات", Icons.Rounded.FitnessCenter),
    TUTOR("tutor", "المعلم", Icons.Rounded.AutoAwesome),
    SCENARIOS("scenarios", "الحياة", Icons.Rounded.Forum),
    PROFILE("profile", "الترتيب", Icons.Rounded.EmojiEvents),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Step 1: Safely initialize Firebase & App Check before Compose UI; never crash if unavailable
        val firebaseReady = ensureFirebaseInitialized(this)
        if (firebaseReady) {
            configureAppCheck(this, intent)
        }

        enableEdgeToEdge()
        setContent {
            val prefs = remember { getSharedPreferences(SESSION_PREFS, Context.MODE_PRIVATE) }
            var themeMode by remember {
                mutableStateOf(AppThemeMode.fromCode(prefs.getString(KEY_GLOBAL_THEME, null)))
            }
            val darkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            JadTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        JadAppRoot(
                            firebaseReady = firebaseReady,
                            themeMode = themeMode,
                            onChangeThemeMode = { mode ->
                                themeMode = mode
                                prefs.edit().putString(KEY_GLOBAL_THEME, mode.code).apply()
                            },
                        )
                    }
                }
            }
        }
    }
}

private const val SESSION_PREFS = "jad_session_prefs"
private const val KEY_GUEST_MODE = "guest_mode"
private const val KEY_GLOBAL_THEME = "global_theme_mode"

@Composable
private fun JadAppRoot(
    firebaseReady: Boolean,
    themeMode: AppThemeMode,
    onChangeThemeMode: (AppThemeMode) -> Unit,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val sessionPrefs = remember(appContext) {
        appContext.getSharedPreferences(SESSION_PREFS, Context.MODE_PRIVATE)
    }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        try {
            CredentialManager.create(context)
        } catch (_: Exception) {
            null
        }
    }

    var currentUser by remember(firebaseReady) {
        mutableStateOf(if (firebaseReady) safeCurrentUser(appContext) else null)
    }
    // If Firebase is unavailable at runtime, launch smoothly into local guest mode without crashing.
    var isGuestMode by remember(firebaseReady) {
        mutableStateOf(sessionPrefs.getBoolean(KEY_GUEST_MODE, false) || !firebaseReady)
    }
    var checkedAutoSignIn by remember { mutableStateOf(false) }

    fun setGuestFlag(enabled: Boolean) {
        isGuestMode = enabled
        sessionPrefs.edit().putBoolean(KEY_GUEST_MODE, enabled).apply()
    }

    DisposableEffect(firebaseReady) {
        val auth = if (firebaseReady) safeFirebaseAuth(appContext) else null
        if (auth == null) {
            onDispose {}
        } else {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                val firebaseUser = firebaseAuth.currentUser
                currentUser = firebaseUser
                if (firebaseUser != null && isGuestMode) {
                    setGuestFlag(false)
                }
            }
            auth.addAuthStateListener(listener)
            onDispose {
                try {
                    auth.removeAuthStateListener(listener)
                } catch (_: Exception) {
                }
            }
        }
    }

    LaunchedEffect(isGuestMode, firebaseReady) {
        if (firebaseReady && credentialManager != null && !checkedAutoSignIn && currentUser == null && !isGuestMode) {
            checkedAutoSignIn = true
            // Let the initial frame finish SurfaceSyncGroup before triggering Play Services IPC
            withFrameNanos {}
            delay(300L)
            if (currentUser == null && !isGuestMode) {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        setGuestFlag(false)
                        currentUser = safeCurrentUser(appContext)
                    },
                    onUnauthenticated = {},
                    scope = scope,
                )
            }
        }
    }

    val user = currentUser
    if (user == null && !isGuestMode) {
        AuthScreen(
            onAuthSuccess = {
                setGuestFlag(false)
                currentUser = safeCurrentUser(appContext)
            },
            onContinueAsGuest = {
                setGuestFlag(true)
            },
        )
    } else {
        val isGuestSession = user == null && isGuestMode
        val sessionKey = user?.uid ?: "guest_local"
        key(sessionKey) {
            AuthenticatedJadApp(
                currentUserId = sessionKey,
                isGuestSession = isGuestSession,
                currentThemeMode = themeMode,
                onChangeThemeMode = onChangeThemeMode,
                onLinkGoogleSuccess = {
                    setGuestFlag(false)
                    currentUser = safeCurrentUser(appContext)
                },
                onSignOut = {
                    if (isGuestSession) {
                        setGuestFlag(false)
                    } else {
                        signOut(
                            credentialManager = credentialManager,
                            scope = scope,
                            context = appContext,
                            onSignOutComplete = {
                                setGuestFlag(false)
                                currentUser = null
                            },
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun AuthenticatedJadApp(
    currentUserId: String,
    isGuestSession: Boolean,
    currentThemeMode: AppThemeMode,
    onChangeThemeMode: (AppThemeMode) -> Unit,
    onLinkGoogleSuccess: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext

    val firestoreDb = remember(appContext, isGuestSession) {
        if (isGuestSession) {
            null
        } else {
            val dbId = try {
                appContext.getString(R.string.firestore_database_id)
            } catch (_: Exception) {
                ""
            }
            safeFirestore(appContext, dbId)
        }
    }
    val learningRepo: LearningStore = remember(appContext, firestoreDb) {
        if (firestoreDb == null) {
            GuestLearningStore(appContext)
        } else {
            LearningRepository(firestoreDb)
        }
    }
    val curriculumRepo: CurriculumSource = remember(firestoreDb) {
        if (firestoreDb == null) {
            LocalCurriculumSource()
        } else {
            HybridCurriculumRepository(firestoreDb)
        }
    }
    val aiTutorService = remember(appContext) { AiTutorService(appContext) }
    val speechController = remember(appContext) { SpeechController(appContext) }
    val dailyQuestsStore = remember(appContext, currentUserId) { DailyQuestsStore(appContext, currentUserId) }
    val dailyQuests by dailyQuestsStore.quests.collectAsStateWithLifecycle()
    val rewardsStore = remember(appContext, currentUserId) { RewardsStore(appContext, currentUserId) }
    val rewardsState by rewardsStore.state.collectAsStateWithLifecycle()
    val lexiconCacheStore = remember(appContext, currentUserId) { LexiconCacheStore(appContext, currentUserId) }
    val favoritesStore = remember(appContext, currentUserId) { FavoritesStore(appContext, currentUserId) }
    val favoritesByLang by favoritesStore.itemsByLang.collectAsStateWithLifecycle()
    val analyticsStore = remember(appContext, currentUserId) { StudyAnalyticsStore(appContext, currentUserId) }
    val last7Days by analyticsStore.last7Days.collectAsStateWithLifecycle()
    val appPrefsStore = remember(appContext, currentUserId) { AppPreferencesStore(appContext, currentUserId) }
    val appPrefs by appPrefsStore.state.collectAsStateWithLifecycle()

    LaunchedEffect(appPrefs.speechSpeed, speechController) {
        speechController.speedMultiplier = appPrefs.speechSpeed.multiplier
    }

    LaunchedEffect(speechController) {
        withFrameNanos {}
        delay(350L)
        speechController.ensureInitialized()
    }

    DisposableEffect(speechController) {
        onDispose { speechController.release() }
    }

    val mainViewModel: MainViewModel = viewModel(
        key = "main_$currentUserId",
        factory = viewModelFactory {
            initializer { MainViewModel(learningRepo, curriculumRepo, aiTutorService) }
        },
    )
    val tutorViewModel: TutorViewModel = viewModel(
        key = "tutor_$currentUserId",
        factory = viewModelFactory {
            initializer { TutorViewModel(aiTutorService, learningRepo) }
        },
    )

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val languages by mainViewModel.languages.collectAsStateWithLifecycle()
    val progressList by mainViewModel.progressList.collectAsStateWithLifecycle()
    val mistakes by mainViewModel.mistakes.collectAsStateWithLifecycle()
    val flashcards by mainViewModel.flashcards.collectAsStateWithLifecycle()
    val badges by mainViewModel.badges.collectAsStateWithLifecycle()
    val leaderboard by mainViewModel.leaderboard.collectAsStateWithLifecycle()
    val selectedLevel by mainViewModel.selectedLevel.collectAsStateWithLifecycle()
    val activeLesson by mainViewModel.activeLesson.collectAsStateWithLifecycle()
    val activeLessonUnitId by mainViewModel.activeLessonUnitId.collectAsStateWithLifecycle()
    val generatingLesson by mainViewModel.generatingLesson.collectAsStateWithLifecycle()
    val feedbackMessage by mainViewModel.feedbackMessage.collectAsStateWithLifecycle()

    val selectedTutor by tutorViewModel.selectedTutor.collectAsStateWithLifecycle()
    val selectedMode by tutorViewModel.selectedMode.collectAsStateWithLifecycle()
    val pronunciationTarget by tutorViewModel.pronunciationTarget.collectAsStateWithLifecycle()
    val tutorMessages by tutorViewModel.messages.collectAsStateWithLifecycle()
    val tutorUiState by tutorViewModel.uiState.collectAsStateWithLifecycle()
    val listening by speechController.listening.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var showDictionary by remember { mutableStateOf(false) }
    var showPlacementTest by remember { mutableStateOf(false) }
    var showGrammarGuide by remember { mutableStateOf(false) }
    var showAiStudio by remember { mutableStateOf(false) }
    var showMemoryMap by remember { mutableStateOf(false) }
    var showLifeTopics by remember { mutableStateOf(false) }
    var initialLifeTopic by remember { mutableStateOf<LifeTopicId?>(null) }
    var showFavorites by remember { mutableStateOf(false) }
    var showGlobalSearch by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearFeedback()
        }
    }

    LaunchedEffect(profileState) {
        val ready = profileState as? ProfileUiState.Ready
        if (ready != null && tutorMessages.isEmpty()) {
            tutorViewModel.selectTutor(TutorId.fromId(ready.profile.preferredTutor))
        }
    }

    when (val state = profileState) {
        ProfileUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("جارٍ تجهيز حسابك في جاد…")
                }
            }
        }

        is ProfileUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }

        ProfileUiState.NeedsOnboarding -> {
            OnboardingScreen(
                languages = languages,
                onComplete = { name, lang, lvl, tutor, goal ->
                    mainViewModel.completeOnboarding(name, lang, lvl, tutor, goal)
                    tutorViewModel.selectTutor(tutor)
                },
            )
        }

        is ProfileUiState.Ready -> {
            val profile = state.profile
            val activeLanguage = languages.firstOrNull { it.code == profile.activeLanguage }
                ?: CurriculumRegistry.activeLanguages.first()
            val langProgress = progressList.firstOrNull { it.languageCode == activeLanguage.code }
            val currentLevel = langProgress?.currentLevel?.let { CefrLevel.fromCode(it) } ?: selectedLevel

            // Full-screen active lesson / quiz overlay
            val openedLesson = activeLesson
            if (openedLesson != null) {
                val lessonFavKeys = remember(favoritesByLang, activeLanguage.code) {
                    favoritesByLang[activeLanguage.code].orEmpty().map { it.normalizedKey }.toSet()
                }
                LessonQuizScreen(
                    lesson = openedLesson,
                    language = activeLanguage,
                    onSpeak = { txt, tutor, slow ->
                        speechController.speak(txt, activeLanguage.localeTag, tutor, slow)
                    },
                    onPracticePronunciationWithWeam = { phrase ->
                        mainViewModel.closeLesson()
                        tutorViewModel.selectTutor(TutorId.WEAM)
                        tutorViewModel.selectMode(TutorMode.PRONUNCIATION)
                        tutorViewModel.setPronunciationTarget(phrase)
                        currentTab = AppTab.TUTOR
                    },
                    onMistake = { skill, prompt, wrong, right, reason ->
                        mainViewModel.saveMistake(activeLanguage.code, skill, prompt, wrong, right, reason)
                    },
                    onQuizCompleted = { correct, total ->
                        analyticsStore.recordQuizResult(correct, total)
                    },
                    favoriteKeys = lessonFavKeys,
                    onToggleFavorite = { term, ar, hint, ex, exAr ->
                        favoritesStore.toggleFavorite(
                            langCode = activeLanguage.code,
                            term = term,
                            arabicMeaning = ar,
                            phoneticHint = hint,
                            exampleSentence = ex,
                            exampleArabic = exAr,
                            sourceAr = openedLesson.titleAr,
                        )
                    },
                    onFinishLesson = { passed ->
                        dailyQuestsStore.markCompleted(DailyQuestType.LESSON)
                        analyticsStore.recordLessonCompleted(xpBonus = openedLesson.xpReward)
                        mainViewModel.completeLesson(
                            profile = profile,
                            langCode = activeLanguage.code,
                            lesson = openedLesson,
                            unitId = activeLessonUnitId,
                            quizPassed = passed,
                            badgeCount = badges.size,
                            xpMultiplier = rewardsStore.currentXpMultiplier(),
                        )
                    },
                    onAskIhabAfterLesson = { prompt ->
                        mainViewModel.closeLesson()
                        dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                        tutorViewModel.selectTutor(TutorId.IHAB)
                        tutorViewModel.selectMode(TutorMode.GRAMMAR)
                        currentTab = AppTab.TUTOR
                        tutorViewModel.sendMessage(
                            userText = prompt,
                            language = activeLanguage,
                            level = currentLevel,
                            weaknessContext = mistakes,
                            isPronunciationAttempt = false,
                            onSpeakReply = { reply, tId ->
                                speechController.speak(reply, activeLanguage.localeTag, tId, false)
                            },
                        )
                    },
                    onBack = { mainViewModel.closeLesson() },
                )
                return
            }

            // Full-screen AI Studio overlay (Graded Story Reader + Writing Coach)
            if (showAiStudio) {
                AiStudioScreen(
                    language = activeLanguage,
                    level = currentLevel,
                    aiTutorService = aiTutorService,
                    onSpeak = { txt, tutor, slow ->
                        speechController.speak(txt, activeLanguage.localeTag, tutor, slow)
                    },
                    onEarnXp = { skill, xp, coins ->
                        dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                        analyticsStore.recordXp(xp)
                        mainViewModel.awardChallengeXp(
                            profile = profile,
                            langCode = activeLanguage.code,
                            skill = skill,
                            xp = xp,
                            coins = coins,
                            badgeCount = badges.size,
                            xpMultiplier = rewardsStore.currentXpMultiplier(),
                            sourceLabelAr = "استوديو الذكاء",
                        )
                    },
                    onBack = { showAiStudio = false },
                )
                return
            }

            // Full-screen Progress & Interactive Memory Mind Map overlay
            if (showMemoryMap) {
                MemoryMapProgressScreen(
                    language = activeLanguage,
                    progress = langProgress,
                    flashcards = flashcards,
                    mistakes = mistakes,
                    onSpeak = { txt, tutor, slow ->
                        speechController.speak(txt, activeLanguage.localeTag, tutor, slow)
                    },
                    onPracticeWithWeam = { phrase ->
                        showMemoryMap = false
                        tutorViewModel.selectTutor(TutorId.WEAM)
                        tutorViewModel.selectMode(TutorMode.PRONUNCIATION)
                        tutorViewModel.setPronunciationTarget(phrase)
                        currentTab = AppTab.TUTOR
                    },
                    onOpenWeaknessesWithIhab = {
                        showMemoryMap = false
                        tutorViewModel.selectTutor(TutorId.IHAB)
                        tutorViewModel.selectMode(TutorMode.WEAKNESS_DRILL)
                        currentTab = AppTab.TUTOR
                    },
                    onBack = { showMemoryMap = false },
                )
                return
            }

            // Full-screen Global Instant Search Hub overlay
            if (showGlobalSearch) {
                GlobalSearchScreen(
                    language = activeLanguage,
                    scenarios = mainViewModel.scenarios,
                    lexiconCacheStore = lexiconCacheStore,
                    favoritesStore = favoritesStore,
                    onSpeak = { txt, tutor, slow ->
                        speechController.speak(txt, activeLanguage.localeTag, tutor, slow)
                    },
                    onPracticeWithWeam = { phrase ->
                        showGlobalSearch = false
                        dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                        tutorViewModel.selectTutor(TutorId.WEAM)
                        tutorViewModel.selectMode(TutorMode.PRONUNCIATION)
                        tutorViewModel.setPronunciationTarget(phrase)
                        currentTab = AppTab.TUTOR
                    },
                    onOpenLifeTopic = { topicId ->
                        showGlobalSearch = false
                        initialLifeTopic = topicId
                        showLifeTopics = true
                    },
                    onStartScenario = { scenario ->
                        showGlobalSearch = false
                        tutorViewModel.startScenarioSession(scenario, activeLanguage)
                        currentTab = AppTab.TUTOR
                    },
                    onBack = { showGlobalSearch = false },
                )
                return
            }

            // Full-screen Offline Favorites & Smart Flashcard Review overlay
            if (showFavorites) {
                FavoritesReviewScreen(
                    language = activeLanguage,
                    favoritesStore = favoritesStore,
                    onSpeak = { txt, tutor, slow ->
                        speechController.speak(txt, activeLanguage.localeTag, tutor, slow)
                    },
                    onPracticeWithWeam = { phrase ->
                        showFavorites = false
                        dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                        tutorViewModel.selectTutor(TutorId.WEAM)
                        tutorViewModel.selectMode(TutorMode.PRONUNCIATION)
                        tutorViewModel.setPronunciationTarget(phrase)
                        currentTab = AppTab.TUTOR
                    },
                    onOpenLifeTopics = {
                        showFavorites = false
                        initialLifeTopic = null
                        showLifeTopics = true
                    },
                    onCardReviewed = {
                        analyticsStore.recordCardReviewed(1)
                        analyticsStore.recordXp(3)
                        dailyQuestsStore.markCompleted(DailyQuestType.FAVORITES_REVIEW)
                    },
                    onBack = { showFavorites = false },
                )
                return
            }

            // Full-screen Real-Life Vocabulary & Phrases Topics overlay
            if (showLifeTopics) {
                LifeTopicsScreen(
                    language = activeLanguage,
                    activeLevel = currentLevel,
                    aiTutorService = aiTutorService,
                    lexiconCacheStore = lexiconCacheStore,
                    favoritesStore = favoritesStore,
                    initialTopic = initialLifeTopic,
                    onSpeak = { txt, tutor, slow ->
                        speechController.speak(txt, activeLanguage.localeTag, tutor, slow)
                    },
                    onPracticeWithWeam = { phrase ->
                        showLifeTopics = false
                        initialLifeTopic = null
                        dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                        tutorViewModel.selectTutor(TutorId.WEAM)
                        tutorViewModel.selectMode(TutorMode.PRONUNCIATION)
                        tutorViewModel.setPronunciationTarget(phrase)
                        currentTab = AppTab.TUTOR
                    },
                    onStartLinkedScenario = { key ->
                        val scenario = mainViewModel.scenarios.firstOrNull { it.key == key }
                        if (scenario != null) {
                            showLifeTopics = false
                            initialLifeTopic = null
                            tutorViewModel.startScenarioSession(scenario, activeLanguage)
                            currentTab = AppTab.TUTOR
                        }
                    },
                    onBack = {
                        showLifeTopics = false
                        initialLifeTopic = null
                    },
                )
                return
            }

            // Full-screen smart voice dictionary / unlimited AI lexicon overlay
            if (showDictionary) {
                DictionaryScreen(
                    language = activeLanguage,
                    defaultLevel = currentLevel,
                    aiTutorService = aiTutorService,
                    lexiconCacheStore = lexiconCacheStore,
                    favoritesStore = favoritesStore,
                    onSpeak = { txt, tutor, slow ->
                        speechController.speak(txt, activeLanguage.localeTag, tutor, slow)
                    },
                    onPracticeWithWeam = { phrase ->
                        showDictionary = false
                        dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                        tutorViewModel.selectTutor(TutorId.WEAM)
                        tutorViewModel.selectMode(TutorMode.PRONUNCIATION)
                        tutorViewModel.setPronunciationTarget(phrase)
                        currentTab = AppTab.TUTOR
                    },
                    onBack = { showDictionary = false },
                )
                return
            }

            // Full-screen interactive grammar rules & native idioms handbook overlay
            if (showGrammarGuide) {
                GrammarGuideScreen(
                    language = activeLanguage,
                    favoritesStore = favoritesStore,
                    onSpeak = { txt, tutor, slow ->
                        speechController.speak(txt, activeLanguage.localeTag, tutor, slow)
                    },
                    onAskIhab = { prompt ->
                        showGrammarGuide = false
                        dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                        tutorViewModel.selectTutor(TutorId.IHAB)
                        tutorViewModel.selectMode(TutorMode.GRAMMAR)
                        currentTab = AppTab.TUTOR
                        tutorViewModel.sendMessage(
                            userText = prompt,
                            language = activeLanguage,
                            level = currentLevel,
                            weaknessContext = mistakes,
                            isPronunciationAttempt = false,
                            onSpeakReply = { reply, tId ->
                                speechController.speak(reply, activeLanguage.localeTag, tId, false)
                            },
                        )
                    },
                    onBack = { showGrammarGuide = false },
                )
                return
            }

            // Full-screen CEFR placement test overlay
            if (showPlacementTest) {
                PlacementTestScreen(
                    language = activeLanguage,
                    onSpeak = { txt, tutor ->
                        speechController.speak(txt, activeLanguage.localeTag, tutor, false)
                    },
                    onApplyLevel = { recommended ->
                        dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                        mainViewModel.selectLevel(activeLanguage.code, recommended)
                        mainViewModel.awardChallengeXp(
                            profile = profile,
                            langCode = activeLanguage.code,
                            skill = LanguageSkill.GRAMMAR,
                            xp = 30,
                            coins = 15,
                            badgeCount = badges.size,
                        )
                        showPlacementTest = false
                    },
                    onBack = { showPlacementTest = false },
                )
                return
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 700.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                modifier = Modifier.navigationBarsPadding(),
                                containerColor = MaterialTheme.colorScheme.surface,
                            ) {
                                AppTab.entries.forEach { tab ->
                                    NavigationBarItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(tab.icon, contentDescription = tab.titleAr) },
                                        label = { Text(tab.titleAr, style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .statusBarsPadding(),
                    ) {
                        if (useRail) {
                            NavigationRail(
                                modifier = Modifier.fillMaxHeight(),
                                containerColor = MaterialTheme.colorScheme.surface,
                            ) {
                                AppTab.entries.forEach { tab ->
                                    NavigationRailItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(tab.icon, contentDescription = tab.titleAr) },
                                        label = { Text(tab.titleAr) },
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            TopLearningHeader(
                                activeLanguage = activeLanguage,
                                allLanguages = languages,
                                streakDays = profile.streakDays,
                                xp = profile.xp,
                                coins = profile.coins,
                                onSelectLanguage = { code ->
                                    mainViewModel.switchLanguage(code, profile)
                                },
                                onOpenGlobalSearch = {
                                    dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                    showGlobalSearch = true
                                },
                            )

                            when (currentTab) {
                                AppTab.HOME -> {
                                    val units = remember(activeLanguage.code, currentLevel) {
                                        mainViewModel.unitsFor(activeLanguage.code, currentLevel)
                                    }
                                    val langFavorites = remember(favoritesByLang, activeLanguage.code) {
                                        favoritesByLang[activeLanguage.code].orEmpty()
                                    }
                                    val dueCount = remember(langFavorites) {
                                        val now = System.currentTimeMillis()
                                        langFavorites.count { it.isDue(now) }
                                    }
                                    val dailyWord = remember(activeLanguage.code, currentLevel) {
                                        CurriculumUnitsData.wordOfTheDay(activeLanguage.code, currentLevel)
                                    }
                                    val isDailyWordFav = remember(langFavorites, dailyWord) {
                                        dailyWord != null && langFavorites.any {
                                            it.normalizedKey == dailyWord.term.trim().lowercase()
                                        }
                                    }
                                    HomePathScreen(
                                        profile = profile,
                                        activeLanguage = activeLanguage,
                                        progress = langProgress,
                                        selectedLevel = currentLevel,
                                        units = units,
                                        generatingLesson = generatingLesson,
                                        onSelectLevel = { lvl ->
                                            mainViewModel.selectLevel(activeLanguage.code, lvl)
                                        },
                                        onOpenLesson = { lesson, unitId ->
                                            mainViewModel.openLesson(lesson, unitId)
                                        },
                                        onGenerateAiLesson = { unit ->
                                            mainViewModel.generateAiLessonAndOpen(
                                                language = activeLanguage,
                                                level = unit.level,
                                                topicTitleAr = unit.titleAr,
                                                skill = unit.lessons.firstOrNull()?.skill
                                                    ?: com.example.domain.model.LanguageSkill.GRAMMAR,
                                                unitId = unit.id,
                                                recentMistakes = mistakes,
                                            )
                                        },
                                        onOpenTutor = { tutorId ->
                                            tutorViewModel.selectTutor(tutorId)
                                            currentTab = AppTab.TUTOR
                                        },
                                        onOpenDictionary = {
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            showDictionary = true
                                        },
                                        onOpenPlacementTest = { showPlacementTest = true },
                                        onOpenGrammarGuide = {
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            showGrammarGuide = true
                                        },
                                        onOpenAiStudio = {
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            showAiStudio = true
                                        },
                                        onOpenMemoryMap = {
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            showMemoryMap = true
                                        },
                                        onOpenLifeTopics = {
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            initialLifeTopic = null
                                            showLifeTopics = true
                                        },
                                        onOpenFavorites = {
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            showFavorites = true
                                        },
                                        onOpenArchitectureSection = {
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            initialLifeTopic = LifeTopicId.ARCHITECTURE_STEELWORK
                                            showLifeTopics = true
                                        },
                                        favoritesCount = langFavorites.size,
                                        dueFavoritesCount = dueCount,
                                        isDailyWordFavorite = isDailyWordFav,
                                        onToggleDailyWordFavorite = { vocab ->
                                            favoritesStore.toggleFavorite(
                                                langCode = activeLanguage.code,
                                                term = vocab.term,
                                                arabicMeaning = vocab.arabicMeaning,
                                                phoneticHint = vocab.phoneticHint,
                                                exampleSentence = vocab.exampleSentence,
                                                exampleArabic = vocab.exampleArabic,
                                                sourceAr = "كلمة اليوم • ${currentLevel.code}",
                                            )
                                        },
                                        last7Days = last7Days,
                                        dailyXpGoal = appPrefs.dailyXpGoal,
                                        dailyQuests = dailyQuests,
                                        onClaimQuest = { questType ->
                                            if (dailyQuestsStore.claimReward(questType)) {
                                                analyticsStore.recordXp(questType.xpReward)
                                                mainViewModel.awardChallengeXp(
                                                    profile = profile,
                                                    langCode = activeLanguage.code,
                                                    skill = LanguageSkill.VOCABULARY,
                                                    xp = questType.xpReward,
                                                    coins = questType.coinsReward,
                                                    badgeCount = badges.size,
                                                    xpMultiplier = rewardsStore.currentXpMultiplier(),
                                                    sourceLabelAr = "مهام اليوم",
                                                )
                                            }
                                        },
                                        onSpeakPhrase = { txt, tutor ->
                                            speechController.speak(txt, activeLanguage.localeTag, tutor, false)
                                        },
                                        onPracticeWordWithWeam = { word ->
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            tutorViewModel.selectTutor(TutorId.WEAM)
                                            tutorViewModel.selectMode(TutorMode.PRONUNCIATION)
                                            tutorViewModel.setPronunciationTarget(word)
                                            currentTab = AppTab.TUTOR
                                        },
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                    )
                                }

                                AppTab.SKILLS -> {
                                    val arenaFavorites = remember(favoritesByLang, activeLanguage.code) {
                                        favoritesByLang[activeLanguage.code].orEmpty()
                                    }
                                    val arenaDueCount = remember(arenaFavorites) {
                                        val now = System.currentTimeMillis()
                                        arenaFavorites.count { it.isDue(now) }
                                    }
                                    SkillsArenaScreen(
                                        activeLanguage = activeLanguage,
                                        progress = langProgress,
                                        flashcards = flashcards,
                                        mistakes = mistakes,
                                        onSpeak = { txt, tutor ->
                                            speechController.speak(txt, activeLanguage.localeTag, tutor, false)
                                        },
                                        onSpeakSlow = { txt, tutor, slow ->
                                            speechController.speak(txt, activeLanguage.localeTag, tutor, slow)
                                        },
                                        onReviewFlashcard = { card, knew ->
                                            analyticsStore.recordCardReviewed(1)
                                            mainViewModel.reviewFlashcard(card, knew)
                                        },
                                        onResolveMistake = { id ->
                                            mainViewModel.markMistakeResolved(id)
                                        },
                                        onPracticeWeaknessesWithIhab = {
                                            tutorViewModel.selectTutor(TutorId.IHAB)
                                            tutorViewModel.selectMode(TutorMode.WEAKNESS_DRILL)
                                            currentTab = AppTab.TUTOR
                                        },
                                        onGenerateSkillLesson = { skill ->
                                            mainViewModel.generateAiLessonAndOpen(
                                                language = activeLanguage,
                                                level = currentLevel,
                                                topicTitleAr = "تدريب مركّز: ${skill.titleAr}",
                                                skill = skill,
                                                unitId = null,
                                                recentMistakes = mistakes,
                                            )
                                        },
                                        onChallengeWin = { skill, xp, coins ->
                                            dailyQuestsStore.markCompleted(DailyQuestType.ARENA)
                                            analyticsStore.recordXp(xp)
                                            mainViewModel.awardChallengeXp(
                                                profile = profile,
                                                langCode = activeLanguage.code,
                                                skill = skill,
                                                xp = xp,
                                                coins = coins,
                                                badgeCount = badges.size,
                                                xpMultiplier = rewardsStore.currentXpMultiplier(),
                                                sourceLabelAr = "ساحة المهارات",
                                            )
                                        },
                                        favoritesCount = arenaFavorites.size,
                                        dueFavoritesCount = arenaDueCount,
                                        onOpenFavorites = { showFavorites = true },
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                    )
                                }

                                AppTab.TUTOR -> {
                                    TutorScreen(
                                        activeLanguage = activeLanguage,
                                        activeLevel = currentLevel,
                                        selectedTutor = selectedTutor,
                                        selectedMode = selectedMode,
                                        pronunciationTarget = pronunciationTarget,
                                        messages = tutorMessages,
                                        uiState = tutorUiState,
                                        listening = listening,
                                        speechController = speechController,
                                        weaknesses = mistakes,
                                        onSelectTutor = { tutorViewModel.selectTutor(it) },
                                        onSelectMode = { tutorViewModel.selectMode(it) },
                                        onSendMessage = { txt, isPron ->
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            tutorViewModel.sendMessage(
                                                userText = txt,
                                                language = activeLanguage,
                                                level = currentLevel,
                                                weaknessContext = mistakes,
                                                isPronunciationAttempt = isPron,
                                                onSpeakReply = { reply, tId ->
                                                    speechController.speak(reply, activeLanguage.localeTag, tId, false)
                                                },
                                            )
                                        },
                                        onDismissError = { tutorViewModel.dismissError() },
                                        onSaveCorrection = { bubble ->
                                            val corrected = bubble.correctedText
                                            if (!corrected.isNullOrBlank()) {
                                                mainViewModel.saveMistake(
                                                    languageCode = activeLanguage.code,
                                                    skill = if (bubble.tutorId == TutorId.WEAM) LanguageSkill.SPEAKING else LanguageSkill.GRAMMAR,
                                                    promptText = "تصحيح من ${bubble.tutorId.nameAr}",
                                                    userAnswer = bubble.originalUserText.orEmpty(),
                                                    correctAnswer = corrected,
                                                    explanationAr = bubble.errorReasonAr ?: bubble.arabicExplanation.orEmpty(),
                                                )
                                                tutorViewModel.markCorrectionSaved(bubble.id)
                                            }
                                        },
                                        onRetryLast = {
                                            tutorViewModel.retryLastMessage(
                                                language = activeLanguage,
                                                level = currentLevel,
                                                weaknessContext = mistakes,
                                                onSpeakReply = { reply, tId ->
                                                    speechController.speak(reply, activeLanguage.localeTag, tId, false)
                                                },
                                            )
                                        },
                                        onResetChat = { tutorViewModel.resetChat() },
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                    )
                                }

                                AppTab.SCENARIOS -> {
                                    ScenariosScreen(
                                        activeLanguage = activeLanguage,
                                        scenarios = mainViewModel.scenarios,
                                        onStartScenario = { scenario ->
                                            tutorViewModel.startScenarioSession(scenario, activeLanguage)
                                            currentTab = AppTab.TUTOR
                                        },
                                        onOpenLifeTopics = {
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            initialLifeTopic = null
                                            showLifeTopics = true
                                        },
                                        onOpenArchitectureSection = {
                                            dailyQuestsStore.markCompleted(DailyQuestType.EXPLORE)
                                            initialLifeTopic = LifeTopicId.ARCHITECTURE_STEELWORK
                                            showLifeTopics = true
                                        },
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                    )
                                }

                                AppTab.PROFILE -> {
                                    LeaderboardProfileScreen(
                                        profile = profile,
                                        allLanguages = languages,
                                        upcomingLanguages = mainViewModel.upcomingLanguages,
                                        badges = badges,
                                        leaderboard = leaderboard,
                                        isGuest = isGuestSession,
                                        rewardsState = rewardsState,
                                        onLinkGoogleSuccess = onLinkGoogleSuccess,
                                        onSwitchLanguage = { code ->
                                            mainViewModel.switchLanguage(code, profile)
                                        },
                                        onSetPreferredTutor = { tutorId ->
                                            mainViewModel.setPreferredTutor(tutorId)
                                            tutorViewModel.selectTutor(tutorId)
                                        },
                                        onBuyReward = { cost, title ->
                                            mainViewModel.buyCoinReward(cost, title)
                                        },
                                        onBuyShopItem = { item ->
                                            mainViewModel.buyCoinReward(item.costCoins, item.titleAr) {
                                                rewardsStore.applyShopPurchase(item)
                                            }
                                        },
                                        onClaimDailyChest = {
                                            val bonus = rewardsStore.claimDailyChest(profile.streakDays)
                                            if (bonus != null) {
                                                analyticsStore.recordXp(bonus.first)
                                                mainViewModel.awardChallengeXp(
                                                    profile = profile,
                                                    langCode = activeLanguage.code,
                                                    skill = LanguageSkill.VOCABULARY,
                                                    xp = bonus.first,
                                                    coins = bonus.second,
                                                    badgeCount = badges.size,
                                                    xpMultiplier = rewardsStore.currentXpMultiplier(),
                                                    sourceLabelAr = "صندوق المكافأة اليومي",
                                                )
                                            }
                                        },
                                        onEquipFrame = { frameKey -> rewardsStore.equipFrame(frameKey) },
                                        onEquipTitle = { titleText -> rewardsStore.equipTitle(titleText) },
                                        preferences = appPrefs.copy(themeMode = currentThemeMode),
                                        last7Days = last7Days,
                                        onSetThemeMode = { mode ->
                                            appPrefsStore.setThemeMode(mode)
                                            onChangeThemeMode(mode)
                                        },
                                        onSetSpeechSpeed = { preset ->
                                            appPrefsStore.setSpeechSpeed(preset)
                                            speechController.speedMultiplier = preset.multiplier
                                        },
                                        onSetDailyXpGoal = { goal ->
                                            appPrefsStore.setDailyXpGoal(goal)
                                        },
                                        onSignOut = onSignOut,
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
