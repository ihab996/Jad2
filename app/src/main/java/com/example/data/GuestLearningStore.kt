package com.example.data

import android.content.Context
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private const val PREFS_NAME = "jad_guest_store_v1"
private const val KEY_PROFILE = "profile"
private const val KEY_PROGRESS = "progress"
private const val KEY_MISTAKES = "mistakes"
private const val KEY_FLASHCARDS = "flashcards"
private const val KEY_BADGES = "badges"
private const val KEY_GUEST_UID = "guest_local_user"

/**
 * Purely local on-device persistence for Guest Mode.
 * Never calls FirebaseAuth.signInAnonymously() or touches Firestore security rules.
 */
class GuestLearningStore(context: Context) : LearningStore {
    override val isGuest: Boolean = true

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    private val _progressList = MutableStateFlow(loadProgressList())
    private val _mistakes = MutableStateFlow(loadMistakes())
    private val _flashcards = MutableStateFlow(loadFlashcards())
    private val _badges = MutableStateFlow(loadBadges())
    private val _messagesBySession = MutableStateFlow<Map<String, List<TutorMessage>>>(emptyMap())

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    override fun observeUserProfile(): Flow<UserProfile?> = _profile.asStateFlow()

    override fun observeLanguageProgressList(): Flow<List<LanguageProgress>> = _progressList.asStateFlow()

    override fun observeMistakes(): Flow<List<MistakeRecord>> = _mistakes.asStateFlow()

    override fun observeFlashcards(): Flow<List<FlashcardRecord>> = _flashcards.asStateFlow()

    override fun observeBadges(): Flow<List<BadgeRecord>> = _badges.asStateFlow()

    override fun observeLeaderboard(): Flow<List<LeaderboardEntry>> =
        combineLeaderboardFlow()

    private fun combineLeaderboardFlow(): Flow<List<LeaderboardEntry>> =
        _profile.map { p ->
            val myEntry = p?.let {
                LeaderboardEntry(
                    id = it.userId,
                    userId = it.userId,
                    displayName = "${it.displayName} (ضيف)",
                    activeLanguage = it.activeLanguage,
                    weeklyXp = it.xp,
                    streakDays = it.streakDays,
                    badgeCount = _badges.value.size,
                )
            }
            listOfNotNull(myEntry)
        }

    override fun observeTutorMessages(sessionId: String): Flow<List<TutorMessage>> =
        _messagesBySession.map { it[sessionId].orEmpty() }

    override suspend fun createOrCompleteOnboarding(
        displayName: String,
        activeLanguage: String,
        startLevel: CefrLevel,
        preferredTutor: TutorId,
        dailyGoalMinutes: Int,
    ): Result<Unit> {
        val profile = UserProfile(
            id = KEY_GUEST_UID,
            userId = KEY_GUEST_UID,
            displayName = displayName.trim().take(80).ifBlank { "ضيف جاد" },
            activeLanguage = activeLanguage,
            enrolledLanguages = listOf(activeLanguage),
            preferredTutor = preferredTutor.id,
            dailyGoalMinutes = dailyGoalMinutes.coerceIn(5, 120),
            xp = 0,
            coins = 50,
            streakDays = 1,
            lastActiveDay = todayKey(),
        )
        _profile.value = profile
        saveProfile(profile)
        ensureLanguageProgress(activeLanguage, startLevel)
        seedStarterFlashcards(activeLanguage)
        return Result.success(Unit)
    }

    override suspend fun ensureLanguageProgress(
        langCode: String,
        initialLevel: CefrLevel,
    ): Result<Unit> {
        val current = _progressList.value
        if (current.none { it.languageCode == langCode }) {
            val added = LanguageProgress(
                id = langCode,
                languageCode = langCode,
                currentLevel = initialLevel.code,
                xp = 0,
                skillScores = LanguageSkill.entries.associate { it.key to 10 },
            )
            val updated = current + added
            _progressList.value = updated
            saveProgressList(updated)
            seedStarterFlashcards(langCode)
        }
        return Result.success(Unit)
    }

    override suspend fun switchActiveLanguage(
        langCode: String,
        enrolled: List<String>,
        currentProfile: UserProfile,
    ): Result<Unit> {
        val updatedEnrolled = (enrolled + langCode).distinct().take(20)
        val updated = currentProfile.copy(
            activeLanguage = langCode,
            enrolledLanguages = updatedEnrolled,
        )
        _profile.value = updated
        saveProfile(updated)
        ensureLanguageProgress(langCode)
        if (updatedEnrolled.size >= 2) {
            unlockBadge("polyglot_start", "متعدّد اللغات")
        }
        return Result.success(Unit)
    }

    override suspend fun updatePreferredTutor(tutorId: TutorId): Result<Unit> {
        val p = _profile.value ?: return Result.failure(IllegalStateException("لا يوجد ملف ضيف."))
        val updated = p.copy(preferredTutor = tutorId.id)
        _profile.value = updated
        saveProfile(updated)
        return Result.success(Unit)
    }

    override suspend fun updateActiveLevel(langCode: String, level: CefrLevel): Result<Unit> {
        ensureLanguageProgress(langCode, level)
        val updated = _progressList.value.map { prog ->
            if (prog.languageCode == langCode) prog.copy(currentLevel = level.code) else prog
        }
        _progressList.value = updated
        saveProgressList(updated)
        return Result.success(Unit)
    }

    override suspend fun recordLessonOrQuizCompletion(
        profile: UserProfile,
        langCode: String,
        lessonId: String?,
        unitId: String?,
        quizId: String?,
        skill: LanguageSkill,
        xpEarned: Int,
        coinsEarned: Int,
        currentBadgeCount: Int,
    ): Result<Unit> {
        ensureLanguageProgress(langCode)
        val today = todayKey()
        val newStreak = if (profile.lastActiveDay == today) profile.streakDays else profile.streakDays + 1
        val newXp = (profile.xp + xpEarned).coerceAtLeast(0)
        val updatedProfile = profile.copy(
            xp = newXp,
            coins = (profile.coins + coinsEarned).coerceAtLeast(0),
            streakDays = newStreak,
            lastActiveDay = today,
        )
        _profile.value = updatedProfile
        saveProfile(updatedProfile)

        val updatedProgress = _progressList.value.map { prog ->
            if (prog.languageCode != langCode) prog
            else {
                val lessons = if (!lessonId.isNullOrBlank()) (prog.completedLessonIds + lessonId).distinct() else prog.completedLessonIds
                val units = if (!unitId.isNullOrBlank()) (prog.completedUnitIds + unitId).distinct() else prog.completedUnitIds
                val quizzes = if (!quizId.isNullOrBlank()) (prog.passedQuizIds + quizId).distinct() else prog.passedQuizIds
                val scores = prog.skillScores.toMutableMap()
                scores[skill.key] = ((scores[skill.key] ?: 10) + 8).coerceIn(0, 100)
                prog.copy(
                    xp = prog.xp + xpEarned,
                    completedLessonIds = lessons,
                    completedUnitIds = units,
                    passedQuizIds = quizzes,
                    skillScores = scores,
                )
            }
        }
        _progressList.value = updatedProgress
        saveProgressList(updatedProgress)

        if (!lessonId.isNullOrBlank()) unlockBadge("first_lesson", "الخطوة الأولى")
        if (newXp >= 100) unlockBadge("xp_100", "نجم المبتدئين")
        if (newXp >= 500) unlockBadge("xp_500", "متحدّث واثق")
        if (newStreak >= 3) unlockBadge("streak_3", "شرارة الاستمرار")
        if (newStreak >= 7) unlockBadge("streak_7", "بطل الأسبوع")

        return Result.success(Unit)
    }

    override suspend fun spendCoins(amount: Int): Result<Unit> {
        val p = _profile.value ?: return Result.failure(IllegalStateException("لا يوجد ملف ضيف."))
        if (p.coins < amount) {
            return Result.failure(IllegalStateException("رصيد العملات غير كافٍ حالياً."))
        }
        val updated = p.copy(coins = p.coins - amount)
        _profile.value = updated
        saveProfile(updated)
        return Result.success(Unit)
    }

    override suspend fun recordMistake(
        languageCode: String,
        skill: LanguageSkill,
        promptText: String,
        userAnswer: String,
        correctAnswer: String,
        explanationAr: String,
    ): Result<Unit> {
        val rec = MistakeRecord(
            id = "m_${System.currentTimeMillis()}",
            languageCode = languageCode,
            skill = skill.key,
            promptText = promptText.take(300),
            userAnswer = userAnswer.take(300),
            correctAnswer = correctAnswer.take(300),
            explanationAr = explanationAr.take(600),
            missCount = 1,
            resolved = false,
        )
        val updated = listOf(rec) + _mistakes.value
        _mistakes.value = updated.take(100)
        saveMistakes(_mistakes.value)
        return Result.success(Unit)
    }

    override suspend fun resolveMistake(mistakeId: String): Result<Unit> {
        val updated = _mistakes.value.map { if (it.id == mistakeId) it.copy(resolved = true) else it }
        _mistakes.value = updated
        saveMistakes(updated)
        return Result.success(Unit)
    }

    override suspend fun reviewFlashcard(cardId: String, knewIt: Boolean, currentBox: Int): Result<Unit> {
        val newBox = if (knewIt) (currentBox + 1).coerceAtMost(5) else 0
        val delayHours = when (newBox) {
            0 -> 0L; 1 -> 6L; 2 -> 24L; 3 -> 72L; 4 -> 168L; else -> 336L
        }
        val nextReview = System.currentTimeMillis() + delayHours * 3_600_000L
        val updated = _flashcards.value.map {
            if (it.id == cardId) it.copy(masteryBox = newBox, nextReviewAtMs = nextReview) else it
        }
        _flashcards.value = updated
        saveFlashcards(updated)
        return Result.success(Unit)
    }

    override suspend fun createTutorSession(
        tutorId: TutorId,
        languageCode: String,
        level: CefrLevel,
        mode: TutorMode,
        topicTitleAr: String,
        scenarioKey: String?,
    ): Result<String> {
        val id = "guest_sess_${System.currentTimeMillis()}"
        unlockBadge("tutor_chat", "صديق المعلم الذكي")
        return Result.success(id)
    }

    override suspend fun saveTutorMessage(
        sessionId: String,
        sender: String,
        tutorId: TutorId,
        text: String,
        correctedText: String?,
        arabicExplanation: String?,
        pronunciationScore: Int?,
    ): Result<Unit> {
        val msg = TutorMessage(
            id = "gm_${System.currentTimeMillis()}",
            sender = sender,
            tutorId = tutorId.id,
            text = text,
            correctedText = correctedText,
            arabicExplanation = arabicExplanation,
            pronunciationScore = pronunciationScore,
        )
        val map = _messagesBySession.value.toMutableMap()
        map[sessionId] = map[sessionId].orEmpty() + msg
        _messagesBySession.value = map
        if (pronunciationScore != null && pronunciationScore >= 85) {
            unlockBadge("pronunciation_star", "نطق متقن")
        }
        return Result.success(Unit)
    }

    override suspend fun unlockBadge(badgeKey: String, titleAr: String): Result<Unit> {
        if (_badges.value.any { it.badgeKey == badgeKey }) return Result.success(Unit)
        val updated = _badges.value + BadgeRecord(id = badgeKey, badgeKey = badgeKey, titleAr = titleAr)
        _badges.value = updated
        saveBadges(updated)
        return Result.success(Unit)
    }

    private fun seedStarterFlashcards(langCode: String) {
        if (_flashcards.value.any { it.languageCode == langCode }) return
        val units = CurriculumUnitsData.unitsFor(langCode, CefrLevel.A1)
        val vocabList = units.flatMap { it.lessons }.flatMap { it.vocabulary }.take(8)
        val seeded = vocabList.mapIndexed { idx, vocab ->
            FlashcardRecord(
                id = "${langCode}_gcard_$idx",
                languageCode = langCode,
                frontText = vocab.term,
                backArabic = vocab.arabicMeaning,
                phoneticHint = vocab.phoneticHint.ifBlank { null },
                exampleSentence = vocab.exampleSentence.ifBlank { null },
                masteryBox = 0,
                nextReviewAtMs = 0L,
            )
        }
        val updated = _flashcards.value + seeded
        _flashcards.value = updated
        saveFlashcards(updated)
    }

    // --- JSON serialization helpers ---
    private fun loadProfile(): UserProfile? {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return null
        return try {
            val j = JSONObject(raw)
            val enrolledArr = j.optJSONArray("enrolledLanguages")
            val enrolled = buildList {
                if (enrolledArr != null) {
                    for (i in 0 until enrolledArr.length()) add(enrolledArr.optString(i))
                }
            }.ifEmpty { listOf(j.optString("activeLanguage", "en")) }
            UserProfile(
                id = KEY_GUEST_UID,
                userId = KEY_GUEST_UID,
                displayName = j.optString("displayName", "ضيف جاد"),
                activeLanguage = j.optString("activeLanguage", "en"),
                enrolledLanguages = enrolled,
                preferredTutor = j.optString("preferredTutor", TutorId.IHAB.id),
                dailyGoalMinutes = j.optInt("dailyGoalMinutes", 15),
                xp = j.optInt("xp", 0),
                coins = j.optInt("coins", 50),
                streakDays = j.optInt("streakDays", 1),
                lastActiveDay = j.optString("lastActiveDay").takeIf { it.isNotBlank() },
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun saveProfile(p: UserProfile) {
        val j = JSONObject().apply {
            put("displayName", p.displayName)
            put("activeLanguage", p.activeLanguage)
            put("enrolledLanguages", JSONArray(p.enrolledLanguages))
            put("preferredTutor", p.preferredTutor)
            put("dailyGoalMinutes", p.dailyGoalMinutes)
            put("xp", p.xp)
            put("coins", p.coins)
            put("streakDays", p.streakDays)
            put("lastActiveDay", p.lastActiveDay.orEmpty())
        }
        prefs.edit().putString(KEY_PROFILE, j.toString()).apply()
    }

    private fun loadProgressList(): List<LanguageProgress> {
        val raw = prefs.getString(KEY_PROGRESS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val j = arr.optJSONObject(i) ?: continue
                    val scoresObj = j.optJSONObject("skillScores")
                    val scores = mutableMapOf<String, Int>()
                    scoresObj?.keys()?.forEach { k -> scores[k] = scoresObj.optInt(k, 10) }
                    add(
                        LanguageProgress(
                            id = j.optString("languageCode"),
                            languageCode = j.optString("languageCode"),
                            currentLevel = j.optString("currentLevel", "A1"),
                            xp = j.optInt("xp", 0),
                            completedLessonIds = readStringList(j.optJSONArray("completedLessonIds")),
                            completedUnitIds = readStringList(j.optJSONArray("completedUnitIds")),
                            passedQuizIds = readStringList(j.optJSONArray("passedQuizIds")),
                            skillScores = scores,
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveProgressList(list: List<LanguageProgress>) {
        val arr = JSONArray()
        list.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("languageCode", p.languageCode)
                    put("currentLevel", p.currentLevel)
                    put("xp", p.xp)
                    put("completedLessonIds", JSONArray(p.completedLessonIds))
                    put("completedUnitIds", JSONArray(p.completedUnitIds))
                    put("passedQuizIds", JSONArray(p.passedQuizIds))
                    put("skillScores", JSONObject(p.skillScores))
                },
            )
        }
        prefs.edit().putString(KEY_PROGRESS, arr.toString()).apply()
    }

    private fun loadMistakes(): List<MistakeRecord> {
        val raw = prefs.getString(KEY_MISTAKES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val j = arr.optJSONObject(i) ?: continue
                    add(
                        MistakeRecord(
                            id = j.optString("id"),
                            languageCode = j.optString("languageCode"),
                            skill = j.optString("skill"),
                            promptText = j.optString("promptText"),
                            userAnswer = j.optString("userAnswer"),
                            correctAnswer = j.optString("correctAnswer"),
                            explanationAr = j.optString("explanationAr"),
                            missCount = j.optInt("missCount", 1),
                            resolved = j.optBoolean("resolved", false),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveMistakes(list: List<MistakeRecord>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("languageCode", m.languageCode)
                    put("skill", m.skill)
                    put("promptText", m.promptText)
                    put("userAnswer", m.userAnswer)
                    put("correctAnswer", m.correctAnswer)
                    put("explanationAr", m.explanationAr)
                    put("missCount", m.missCount)
                    put("resolved", m.resolved)
                },
            )
        }
        prefs.edit().putString(KEY_MISTAKES, arr.toString()).apply()
    }

    private fun loadFlashcards(): List<FlashcardRecord> {
        val raw = prefs.getString(KEY_FLASHCARDS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val j = arr.optJSONObject(i) ?: continue
                    add(
                        FlashcardRecord(
                            id = j.optString("id"),
                            languageCode = j.optString("languageCode"),
                            frontText = j.optString("frontText"),
                            backArabic = j.optString("backArabic"),
                            phoneticHint = j.optString("phoneticHint").takeIf { it.isNotBlank() },
                            exampleSentence = j.optString("exampleSentence").takeIf { it.isNotBlank() },
                            masteryBox = j.optInt("masteryBox", 0),
                            nextReviewAtMs = j.optLong("nextReviewAtMs", 0L),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveFlashcards(list: List<FlashcardRecord>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("languageCode", c.languageCode)
                    put("frontText", c.frontText)
                    put("backArabic", c.backArabic)
                    put("phoneticHint", c.phoneticHint.orEmpty())
                    put("exampleSentence", c.exampleSentence.orEmpty())
                    put("masteryBox", c.masteryBox)
                    put("nextReviewAtMs", c.nextReviewAtMs)
                },
            )
        }
        prefs.edit().putString(KEY_FLASHCARDS, arr.toString()).apply()
    }

    private fun loadBadges(): List<BadgeRecord> {
        val raw = prefs.getString(KEY_BADGES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val j = arr.optJSONObject(i) ?: continue
                    add(BadgeRecord(id = j.optString("badgeKey"), badgeKey = j.optString("badgeKey"), titleAr = j.optString("titleAr")))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveBadges(list: List<BadgeRecord>) {
        val arr = JSONArray()
        list.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("badgeKey", b.badgeKey)
                    put("titleAr", b.titleAr)
                },
            )
        }
        prefs.edit().putString(KEY_BADGES, arr.toString()).apply()
    }

    private fun readStringList(arr: JSONArray?): List<String> = buildList {
        if (arr != null) {
            for (i in 0 until arr.length()) add(arr.optString(i))
        }
    }
}
