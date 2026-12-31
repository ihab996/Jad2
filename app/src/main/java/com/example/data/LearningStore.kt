package com.example.data

import com.example.domain.model.BadgeRecord
import com.example.domain.model.CefrLevel
import com.example.domain.model.FlashcardRecord
import com.example.domain.model.LanguageProgress
import com.example.domain.model.LanguageSkill
import com.example.domain.model.LeaderboardEntry
import com.example.domain.model.MistakeRecord
import com.example.domain.model.TutorId
import com.example.domain.model.TutorMessage
import com.example.domain.model.TutorMode
import com.example.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Unified storage contract implemented by both Firestore [LearningRepository] (signed-in Google users)
 * and local on-device [GuestLearningStore] (guest learners without calling signInAnonymously).
 */
interface LearningStore {
    val isGuest: Boolean

    fun observeUserProfile(): Flow<UserProfile?>
    fun observeLanguageProgressList(): Flow<List<LanguageProgress>>
    fun observeMistakes(): Flow<List<MistakeRecord>>
    fun observeFlashcards(): Flow<List<FlashcardRecord>>
    fun observeBadges(): Flow<List<BadgeRecord>>
    fun observeLeaderboard(): Flow<List<LeaderboardEntry>>
    fun observeTutorMessages(sessionId: String): Flow<List<TutorMessage>>

    suspend fun createOrCompleteOnboarding(
        displayName: String,
        activeLanguage: String,
        startLevel: CefrLevel,
        preferredTutor: TutorId,
        dailyGoalMinutes: Int,
    ): Result<Unit>

    suspend fun ensureLanguageProgress(
        langCode: String,
        initialLevel: CefrLevel = CefrLevel.A1,
    ): Result<Unit>

    suspend fun switchActiveLanguage(
        langCode: String,
        enrolled: List<String>,
        currentProfile: UserProfile,
    ): Result<Unit>

    suspend fun updatePreferredTutor(tutorId: TutorId): Result<Unit>

    suspend fun updateActiveLevel(langCode: String, level: CefrLevel): Result<Unit>

    suspend fun recordLessonOrQuizCompletion(
        profile: UserProfile,
        langCode: String,
        lessonId: String?,
        unitId: String?,
        quizId: String?,
        skill: LanguageSkill,
        xpEarned: Int,
        coinsEarned: Int,
        currentBadgeCount: Int,
    ): Result<Unit>

    suspend fun spendCoins(amount: Int): Result<Unit>

    suspend fun recordMistake(
        languageCode: String,
        skill: LanguageSkill,
        promptText: String,
        userAnswer: String,
        correctAnswer: String,
        explanationAr: String,
    ): Result<Unit>

    suspend fun resolveMistake(mistakeId: String): Result<Unit>

    suspend fun reviewFlashcard(cardId: String, knewIt: Boolean, currentBox: Int): Result<Unit>

    suspend fun createTutorSession(
        tutorId: TutorId,
        languageCode: String,
        level: CefrLevel,
        mode: TutorMode,
        topicTitleAr: String,
        scenarioKey: String? = null,
    ): Result<String>

    suspend fun saveTutorMessage(
        sessionId: String,
        sender: String,
        tutorId: TutorId,
        text: String,
        correctedText: String? = null,
        arabicExplanation: String? = null,
        pronunciationScore: Int? = null,
    ): Result<Unit>

    suspend fun unlockBadge(badgeKey: String, titleAr: String): Result<Unit>
}
