package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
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
import com.example.domain.model.TutorSession
import com.example.domain.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LearningRepository(
    private val db: FirebaseFirestore,
) : LearningStore {
    override val isGuest: Boolean = false
    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول عبر Google للوصول إلى بياناتك.")

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun handleStreamError(error: Throwable, uid: String, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    override fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.GET, path)
                    throw error
                },
        )
    }

    override fun observeLanguageProgressList(): Flow<List<LanguageProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/languageProgress"
        emitAll(
            db.collection("users").document(uid).collection("languageProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LanguageProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                },
        )
    }

    override fun observeMistakes(): Flow<List<MistakeRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/mistakes"
        emitAll(
            db.collection("users").document(uid).collection("mistakes")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snap ->
                    snap.toObjects(MistakeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                },
        )
    }

    override fun observeFlashcards(): Flow<List<FlashcardRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/flashcards"
        emitAll(
            db.collection("users").document(uid).collection("flashcards")
                .limit(200)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FlashcardRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                },
        )
    }

    override fun observeBadges(): Flow<List<BadgeRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/badges"
        emitAll(
            db.collection("users").document(uid).collection("badges")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BadgeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                },
        )
    }

    override fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .orderBy("weeklyXp", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                },
        )
    }

    override fun observeTutorMessages(sessionId: String): Flow<List<TutorMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/tutorSessions/$sessionId/messages"
        emitAll(
            db.collection("users").document(uid)
                .collection("tutorSessions").document(sessionId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(120)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TutorMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, uid, OperationType.LIST, path)
                    throw error
                },
        )
    }

    override suspend fun createOrCompleteOnboarding(
        displayName: String,
        activeLanguage: String,
        startLevel: CefrLevel,
        preferredTutor: TutorId,
        dailyGoalMinutes: Int,
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val safeName = displayName.trim().take(80).ifBlank {
                auth.currentUser?.displayName?.take(80) ?: "متعلّم جاد"
            }
            val photoUrl = auth.currentUser?.photoUrl?.toString()?.take(500)
            val profile = UserProfile(
                userId = uid,
                displayName = safeName,
                activeLanguage = activeLanguage,
                enrolledLanguages = listOf(activeLanguage),
                preferredTutor = preferredTutor.id,
                dailyGoalMinutes = dailyGoalMinutes.coerceIn(5, 120),
                xp = 0,
                coins = 50,
                streakDays = 1,
                lastActiveDay = todayKey(),
                photoUrl = photoUrl,
            )
            userRef.set(profile.toCreateMap()).await()
            ensureLanguageProgress(activeLanguage, startLevel)
            syncLeaderboard(safeName, activeLanguage, 0, 1, 0)
            seedStarterFlashcards(activeLanguage)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun ensureLanguageProgress(
        langCode: String,
        initialLevel: CefrLevel,
    ): Result<Unit> {
        var path = "users/languageProgress/$langCode"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("languageProgress").document(langCode)
            path = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val init = LanguageProgress(
                    languageCode = langCode,
                    currentLevel = initialLevel.code,
                    xp = 0,
                    skillScores = LanguageSkill.entries.associate { it.key to 10 },
                )
                docRef.set(init.toCreateMap()).await()
                seedStarterFlashcards(langCode)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun switchActiveLanguage(
        langCode: String,
        enrolled: List<String>,
        currentProfile: UserProfile,
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val updatedEnrolled = (enrolled + langCode).distinct().take(20)
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "activeLanguage" to langCode,
                    "enrolledLanguages" to updatedEnrolled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            ensureLanguageProgress(langCode)
            if (updatedEnrolled.size >= 2) {
                unlockBadge("polyglot_start", "متعدّد اللغات")
            }
            syncLeaderboard(
                currentProfile.displayName,
                langCode,
                currentProfile.xp,
                currentProfile.streakDays,
                updatedEnrolled.size,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updatePreferredTutor(tutorId: TutorId): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "preferredTutor" to tutorId.id,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateActiveLevel(langCode: String, level: CefrLevel): Result<Unit> {
        var path = "users/languageProgress/$langCode"
        return try {
            val uid = requireUserId()
            ensureLanguageProgress(langCode, level)
            val ref = db.collection("users").document(uid)
                .collection("languageProgress").document(langCode)
            path = ref.path
            ref.update(
                mapOf(
                    "currentLevel" to level.code,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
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
        var path = "users"
        return try {
            val uid = requireUserId()
            ensureLanguageProgress(langCode)
            val userRef = db.collection("users").document(uid)
            val progRef = userRef.collection("languageProgress").document(langCode)
            path = progRef.path

            val today = todayKey()
            val newStreak = if (profile.lastActiveDay == today) profile.streakDays else profile.streakDays + 1
            val newTotalXp = (profile.xp + xpEarned).coerceAtLeast(0)

            userRef.update(
                mapOf(
                    "xp" to FieldValue.increment(xpEarned.toLong()),
                    "coins" to FieldValue.increment(coinsEarned.toLong()),
                    "streakDays" to newStreak,
                    "lastActiveDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()

            val updates = mutableMapOf<String, Any>(
                "xp" to FieldValue.increment(xpEarned.toLong()),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (!lessonId.isNullOrBlank()) {
                updates["completedLessonIds"] = FieldValue.arrayUnion(lessonId)
            }
            if (!unitId.isNullOrBlank()) {
                updates["completedUnitIds"] = FieldValue.arrayUnion(unitId)
            }
            if (!quizId.isNullOrBlank()) {
                updates["passedQuizIds"] = FieldValue.arrayUnion(quizId)
            }
            val currentSnap = progRef.get().await()
            val existingScores = (currentSnap.get("skillScores") as? Map<*, *>)
                ?.entries
                ?.associate { (k, v) -> k.toString() to ((v as? Number)?.toInt() ?: 10) }
                ?.toMutableMap()
                ?: mutableMapOf()
            val boosted = ((existingScores[skill.key] ?: 10) + 8).coerceIn(0, 100)
            existingScores[skill.key] = boosted
            updates["skillScores"] = existingScores

            progRef.update(updates).await()

            if (!lessonId.isNullOrBlank()) unlockBadge("first_lesson", "الخطوة الأولى")
            if (newTotalXp >= 100) unlockBadge("xp_100", "نجم المبتدئين")
            if (newTotalXp >= 500) unlockBadge("xp_500", "متحدّث واثق")
            if (newStreak >= 3) unlockBadge("streak_3", "شرارة الاستمرار")
            if (newStreak >= 7) unlockBadge("streak_7", "بطل الأسبوع")

            syncLeaderboard(profile.displayName, langCode, newTotalXp, newStreak, currentBadgeCount)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun spendCoins(amount: Int): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val snap = userRef.get().await()
            val currentCoins = (snap.get("coins") as? Number)?.toInt() ?: 0
            if (currentCoins < amount) {
                return Result.failure(IllegalStateException("رصيد العملات غير كافٍ حالياً."))
            }
            userRef.update(
                mapOf(
                    "coins" to FieldValue.increment(-amount.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun recordMistake(
        languageCode: String,
        skill: LanguageSkill,
        promptText: String,
        userAnswer: String,
        correctAnswer: String,
        explanationAr: String,
    ): Result<Unit> {
        var path = "users/mistakes"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("mistakes").document()
            path = docRef.path
            val record = MistakeRecord(
                languageCode = languageCode,
                skill = skill.key,
                promptText = promptText,
                userAnswer = userAnswer,
                correctAnswer = correctAnswer,
                explanationAr = explanationAr,
                missCount = 1,
                resolved = false,
            )
            docRef.set(record.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun resolveMistake(mistakeId: String): Result<Unit> {
        var path = "users/mistakes/$mistakeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("mistakes").document(mistakeId)
            path = ref.path
            ref.update(
                mapOf(
                    "resolved" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun reviewFlashcard(cardId: String, knewIt: Boolean, currentBox: Int): Result<Unit> {
        var path = "users/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            val newBox = if (knewIt) (currentBox + 1).coerceAtMost(5) else 0
            val delayHours = when (newBox) {
                0 -> 0L
                1 -> 6L
                2 -> 24L
                3 -> 72L
                4 -> 168L
                else -> 336L
            }
            val nextReview = System.currentTimeMillis() + delayHours * 3_600_000L
            val ref = db.collection("users").document(uid).collection("flashcards").document(cardId)
            path = ref.path
            ref.update(
                mapOf(
                    "masteryBox" to newBox,
                    "nextReviewAtMs" to nextReview,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun createTutorSession(
        tutorId: TutorId,
        languageCode: String,
        level: CefrLevel,
        mode: TutorMode,
        topicTitleAr: String,
        scenarioKey: String?,
    ): Result<String> {
        var path = "users/tutorSessions"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("tutorSessions").document()
            path = docRef.path
            val session = TutorSession(
                tutorId = tutorId.id,
                languageCode = languageCode,
                level = level.code,
                mode = mode.key,
                topicTitleAr = topicTitleAr,
                scenarioKey = scenarioKey,
                lastMessagePreview = topicTitleAr,
                messageCount = 0,
            )
            docRef.set(session.toCreateMap()).await()
            unlockBadge("tutor_chat", "صديق المعلم الذكي")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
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
        var path = "users/tutorSessions/$sessionId/messages"
        return try {
            val uid = requireUserId()
            val sessionRef = db.collection("users").document(uid)
                .collection("tutorSessions").document(sessionId)
            val msgRef = sessionRef.collection("messages").document()
            path = msgRef.path
            val msg = TutorMessage(
                sender = sender,
                tutorId = tutorId.id,
                text = text,
                correctedText = correctedText,
                arabicExplanation = arabicExplanation,
                pronunciationScore = pronunciationScore,
            )
            msgRef.set(msg.toCreateMap()).await()
            sessionRef.update(
                mapOf(
                    "lastMessagePreview" to text.take(200),
                    "messageCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            if (pronunciationScore != null && pronunciationScore >= 85) {
                unlockBadge("pronunciation_star", "نطق متقن")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun unlockBadge(badgeKey: String, titleAr: String): Result<Unit> {
        var path = "users/badges/$badgeKey"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("badges").document(badgeKey)
            path = ref.path
            if (!ref.get().await().exists()) {
                ref.set(BadgeRecord(badgeKey = badgeKey, titleAr = titleAr).toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncLeaderboard(
        displayName: String,
        activeLanguage: String,
        weeklyXp: Int,
        streakDays: Int,
        badgeCount: Int,
    ) {
        val uid = auth.currentUser?.uid ?: return
        val ref = db.collection("leaderboard").document(uid)
        val entry = LeaderboardEntry(
            userId = uid,
            displayName = displayName,
            activeLanguage = activeLanguage,
            weeklyXp = weeklyXp,
            streakDays = streakDays,
            badgeCount = badgeCount,
        )
        try {
            ref.set(entry.toCreateMap()).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
        }
    }

    private suspend fun seedStarterFlashcards(langCode: String) {
        val uid = auth.currentUser?.uid ?: return
        val existing = db.collection("users").document(uid)
            .collection("flashcards")
            .whereEqualTo("languageCode", langCode)
            .limit(1)
            .get()
            .await()
        if (!existing.isEmpty) return

        val units = CurriculumUnitsData.unitsFor(langCode, CefrLevel.A1)
        val vocabList = units.flatMap { it.lessons }.flatMap { it.vocabulary }.take(6)
        vocabList.forEachIndexed { idx, vocab ->
            val ref = db.collection("users").document(uid)
                .collection("flashcards").document("${langCode}_seed_$idx")
            val record = FlashcardRecord(
                languageCode = langCode,
                frontText = vocab.term,
                backArabic = vocab.arabicMeaning,
                phoneticHint = vocab.phoneticHint.ifBlank { null },
                exampleSentence = vocab.exampleSentence.ifBlank { null },
                masteryBox = 0,
                nextReviewAtMs = 0L,
            )
            ref.set(record.toCreateMap()).await()
        }
    }
}
