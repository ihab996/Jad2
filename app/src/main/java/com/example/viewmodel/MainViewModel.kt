package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.friendlyFirebaseAiError
import com.example.data.AiTutorService
import com.example.data.CurriculumRegistry
import com.example.data.CurriculumSource
import com.example.data.LearningStore
import com.example.domain.model.BadgeRecord
import com.example.domain.model.CefrLevel
import com.example.domain.model.CurriculumUnit
import com.example.domain.model.DailyScenario
import com.example.domain.model.FlashcardRecord
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.LanguageProgress
import com.example.domain.model.LanguageSkill
import com.example.domain.model.LeaderboardEntry
import com.example.domain.model.Lesson
import com.example.domain.model.MistakeRecord
import com.example.domain.model.TutorId
import com.example.domain.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object NeedsOnboarding : ProfileUiState
    data class Ready(val profile: UserProfile) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

data class HomeSnapshot(
    val profileState: ProfileUiState = ProfileUiState.Loading,
    val languages: List<LanguageDefinition> = CurriculumRegistry.activeLanguages,
    val upcomingLanguages: List<LanguageDefinition> = CurriculumRegistry.upcomingLanguages,
    val progressList: List<LanguageProgress> = emptyList(),
    val mistakes: List<MistakeRecord> = emptyList(),
    val flashcards: List<FlashcardRecord> = emptyList(),
    val badges: List<BadgeRecord> = emptyList(),
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val selectedLevel: CefrLevel = CefrLevel.A1,
)

class MainViewModel(
    private val learningRepo: LearningStore,
    private val curriculumSource: CurriculumSource,
    private val aiTutorService: AiTutorService,
) : ViewModel() {

    val isGuest: Boolean
        get() = learningRepo.isGuest

    private val _selectedLevel = MutableStateFlow(CefrLevel.A1)
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _activeLesson = MutableStateFlow<Lesson?>(null)
    val activeLesson: StateFlow<Lesson?> = _activeLesson.asStateFlow()

    private val _activeLessonUnitId = MutableStateFlow<String?>(null)
    val activeLessonUnitId: StateFlow<String?> = _activeLessonUnitId.asStateFlow()

    private val _generatingLesson = MutableStateFlow(false)
    val generatingLesson: StateFlow<Boolean> = _generatingLesson.asStateFlow()

    private fun unwrapErrorMessage(error: Throwable, fallback: String): String {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return (firestoreError ?: error).localizedMessage ?: fallback
    }

    val profileState: StateFlow<ProfileUiState> = learningRepo.observeUserProfile()
        .combine(MutableStateFlow(Unit)) { profile, _ ->
            if (profile == null) {
                ProfileUiState.NeedsOnboarding
            } else {
                ProfileUiState.Ready(profile)
            }
        }
        .catch { error ->
            val msg = unwrapErrorMessage(error, "تعذّر تحميل ملفك الشخصي.")
            Log.e(TAG, "Profile stream error: $msg", error)
            emit(ProfileUiState.Error(msg))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = ProfileUiState.Loading,
        )

    val languages: StateFlow<List<LanguageDefinition>> = curriculumSource.observeLanguages()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CurriculumRegistry.activeLanguages,
        )

    val progressList: StateFlow<List<LanguageProgress>> = learningRepo.observeLanguageProgressList()
        .catch { error ->
            unwrapErrorMessage(error, "تعذّر تحميل التقدّم.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val mistakes: StateFlow<List<MistakeRecord>> = learningRepo.observeMistakes()
        .catch { error ->
            unwrapErrorMessage(error, "تعذّر تحميل الأخطاء.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val flashcards: StateFlow<List<FlashcardRecord>> = learningRepo.observeFlashcards()
        .catch { error ->
            unwrapErrorMessage(error, "تعذّر تحميل البطاقات.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val badges: StateFlow<List<BadgeRecord>> = learningRepo.observeBadges()
        .catch { error ->
            unwrapErrorMessage(error, "تعذّر تحميل الشارات.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val leaderboard: StateFlow<List<LeaderboardEntry>> = learningRepo.observeLeaderboard()
        .catch { error ->
            unwrapErrorMessage(error, "تعذّر تحميل الترتيب.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val selectedLevel: StateFlow<CefrLevel> = _selectedLevel.asStateFlow()

    val scenarios: List<DailyScenario> = curriculumSource.getDailyScenarios()
    val upcomingLanguages: List<LanguageDefinition> = curriculumSource.getUpcomingLanguages()

    fun unitsFor(langCode: String, level: CefrLevel): List<CurriculumUnit> =
        curriculumSource.getUnits(langCode, level)

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun selectLevel(langCode: String, level: CefrLevel) {
        _selectedLevel.value = level
        viewModelScope.launch {
            learningRepo.updateActiveLevel(langCode, level)
        }
    }

    fun completeOnboarding(
        displayName: String,
        languageCode: String,
        startLevel: CefrLevel,
        preferredTutor: TutorId,
        dailyGoalMinutes: Int,
    ) {
        _selectedLevel.value = startLevel
        viewModelScope.launch {
            val result = learningRepo.createOrCompleteOnboarding(
                displayName = displayName,
                activeLanguage = languageCode,
                startLevel = startLevel,
                preferredTutor = preferredTutor,
                dailyGoalMinutes = dailyGoalMinutes,
            )
            result.onFailure { e ->
                _feedbackMessage.value = e.localizedMessage ?: "تعذّر حفظ الإعدادات الأولية."
            }
        }
    }

    fun switchLanguage(langCode: String, profile: UserProfile) {
        viewModelScope.launch {
            val res = learningRepo.switchActiveLanguage(langCode, profile.enrolledLanguages, profile)
            res.onSuccess {
                _feedbackMessage.value = "تم التبديل إلى اللغة الجديدة وحفظ تقدمك!"
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "تعذّر تغيير اللغة."
            }
        }
    }

    fun setPreferredTutor(tutorId: TutorId) {
        viewModelScope.launch {
            learningRepo.updatePreferredTutor(tutorId)
                .onSuccess { _feedbackMessage.value = "المعلم النشط الآن: ${tutorId.nameAr}" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "تعذّر تحديث المعلم." }
        }
    }

    fun openLesson(lesson: Lesson, unitId: String?) {
        _activeLesson.value = lesson
        _activeLessonUnitId.value = unitId
    }

    fun closeLesson() {
        _activeLesson.value = null
        _activeLessonUnitId.value = null
    }

    fun generateAiLessonAndOpen(
        language: LanguageDefinition,
        level: CefrLevel,
        topicTitleAr: String,
        skill: LanguageSkill,
        unitId: String?,
        recentMistakes: List<MistakeRecord>,
    ) {
        viewModelScope.launch {
            _generatingLesson.value = true
            try {
                val lesson = aiTutorService.generateAdaptiveLesson(
                    language = language,
                    level = level,
                    topicTitleAr = topicTitleAr,
                    targetSkill = skill,
                    mistakes = recentMistakes.filter { it.languageCode == language.code && !it.resolved },
                )
                _activeLesson.value = lesson
                _activeLessonUnitId.value = unitId
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI lesson generation failed", e)
                _feedbackMessage.value = friendlyFirebaseAiError(e, "تعذّر توليد الدرس بالذكاء الاصطناعي.")
            } finally {
                _generatingLesson.value = false
            }
        }
    }

    fun completeLesson(
        profile: UserProfile,
        langCode: String,
        lesson: Lesson,
        unitId: String?,
        quizPassed: Boolean,
        badgeCount: Int,
        xpMultiplier: Int = 1,
    ) {
        val totalXp = lesson.xpReward * xpMultiplier.coerceAtLeast(1)
        viewModelScope.launch {
            val res = learningRepo.recordLessonOrQuizCompletion(
                profile = profile,
                langCode = langCode,
                lessonId = lesson.id,
                unitId = if (quizPassed) unitId else null,
                quizId = if (quizPassed) "${lesson.id}_quiz" else null,
                skill = lesson.skill,
                xpEarned = totalXp,
                coinsEarned = lesson.coinsReward,
                currentBadgeCount = badgeCount,
            )
            res.onSuccess {
                val boostHint = if (xpMultiplier > 1) " (مضاعف 2×!)" else ""
                _feedbackMessage.value = "أحسنت! ربحت +$totalXp XP$boostHint و+${lesson.coinsReward} عملة 🎉"
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "تعذّر حفظ التقدم."
            }
        }
    }

    fun awardChallengeXp(
        profile: UserProfile,
        langCode: String,
        skill: LanguageSkill,
        xp: Int,
        coins: Int,
        badgeCount: Int,
        xpMultiplier: Int = 1,
        sourceLabelAr: String = "التحدي",
    ) {
        val totalXp = xp * xpMultiplier.coerceAtLeast(1)
        viewModelScope.launch {
            learningRepo.recordLessonOrQuizCompletion(
                profile = profile,
                langCode = langCode,
                lessonId = null,
                unitId = null,
                quizId = "challenge_${System.currentTimeMillis()}",
                skill = skill,
                xpEarned = totalXp,
                coinsEarned = coins,
                currentBadgeCount = badgeCount,
            ).onSuccess {
                val boostHint = if (xpMultiplier > 1) " (2×)" else ""
                _feedbackMessage.value = "رائع! +$totalXp XP$boostHint و+$coins عملة من $sourceLabelAr 🎉"
            }
        }
    }

    fun saveMistake(
        languageCode: String,
        skill: LanguageSkill,
        promptText: String,
        userAnswer: String,
        correctAnswer: String,
        explanationAr: String,
    ) {
        viewModelScope.launch {
            learningRepo.recordMistake(
                languageCode = languageCode,
                skill = skill,
                promptText = promptText,
                userAnswer = userAnswer,
                correctAnswer = correctAnswer,
                explanationAr = explanationAr,
            )
        }
    }

    fun markMistakeResolved(mistakeId: String) {
        viewModelScope.launch {
            learningRepo.resolveMistake(mistakeId)
                .onSuccess { _feedbackMessage.value = "تم تعليم الخطأ كمُتقَن!" }
        }
    }

    fun reviewFlashcard(card: FlashcardRecord, knewIt: Boolean) {
        viewModelScope.launch {
            learningRepo.reviewFlashcard(card.id, knewIt, card.masteryBox)
                .onSuccess {
                    _feedbackMessage.value = if (knewIt) "ممتاز! انتقلت البطاقة للمستوى التالي." else "سنعيد مراجعتها قريباً."
                }
        }
    }

    fun buyCoinReward(cost: Int, rewardNameAr: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            learningRepo.spendCoins(cost)
                .onSuccess {
                    onSuccess()
                    _feedbackMessage.value = "تم تفعيل «$rewardNameAr» بنجاح! ✨"
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "رصيدك غير كافٍ لشراء هذه المكافأة." }
        }
    }
}
