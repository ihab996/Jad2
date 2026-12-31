package com.example.domain.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val activeLanguage: String = "en",
    val enrolledLanguages: List<String> = listOf("en"),
    val preferredTutor: String = TutorId.IHAB.id,
    val dailyGoalMinutes: Int = 15,
    val xp: Int = 0,
    val coins: Int = 50,
    val streakDays: Int = 1,
    val lastActiveDay: String? = null,
    val photoUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "displayName" to displayName.take(80).ifBlank { "متعلّم جاد" },
        "activeLanguage" to activeLanguage,
        "enrolledLanguages" to enrolledLanguages.take(20).ifEmpty { listOf(activeLanguage) },
        "preferredTutor" to TutorId.fromId(preferredTutor).id,
        "dailyGoalMinutes" to dailyGoalMinutes.coerceIn(5, 120),
        "xp" to xp.coerceAtLeast(0),
        "coins" to coins.coerceAtLeast(0),
        "streakDays" to streakDays.coerceAtLeast(0),
        "lastActiveDay" to lastActiveDay,
        "photoUrl" to photoUrl?.take(500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class LanguageProgress(
    @DocumentId val id: String = "",
    val languageCode: String = "en",
    val currentLevel: String = CefrLevel.A1.code,
    val xp: Int = 0,
    val completedLessonIds: List<String> = emptyList(),
    val completedUnitIds: List<String> = emptyList(),
    val passedQuizIds: List<String> = emptyList(),
    val skillScores: Map<String, Int> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "languageCode" to languageCode,
        "currentLevel" to CefrLevel.fromCode(currentLevel).code,
        "xp" to xp.coerceAtLeast(0),
        "completedLessonIds" to completedLessonIds.take(300),
        "completedUnitIds" to completedUnitIds.take(100),
        "passedQuizIds" to passedQuizIds.take(150),
        "skillScores" to skillScores.entries.take(12).associate { it.key to it.value.coerceIn(0, 100) },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class MistakeRecord(
    @DocumentId val id: String = "",
    val languageCode: String = "en",
    val skill: String = LanguageSkill.VOCABULARY.key,
    val promptText: String = "",
    val userAnswer: String = "",
    val correctAnswer: String = "",
    val explanationAr: String = "",
    val missCount: Int = 1,
    val resolved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "languageCode" to languageCode,
        "skill" to LanguageSkill.fromKey(skill).key,
        "promptText" to promptText.take(300).ifBlank { "سؤال تدريبي" },
        "userAnswer" to userAnswer.take(300),
        "correctAnswer" to correctAnswer.take(300).ifBlank { "-" },
        "explanationAr" to explanationAr.take(600).ifBlank { "راجع القاعدة وحاول مرة أخرى." },
        "missCount" to missCount.coerceIn(1, 1000),
        "resolved" to resolved,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class FlashcardRecord(
    @DocumentId val id: String = "",
    val languageCode: String = "en",
    val frontText: String = "",
    val backArabic: String = "",
    val phoneticHint: String? = null,
    val exampleSentence: String? = null,
    val masteryBox: Int = 0,
    val nextReviewAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "languageCode" to languageCode,
        "frontText" to frontText.take(200),
        "backArabic" to backArabic.take(200),
        "phoneticHint" to phoneticHint?.take(120),
        "exampleSentence" to exampleSentence?.take(300),
        "masteryBox" to masteryBox.coerceIn(0, 5),
        "nextReviewAtMs" to nextReviewAtMs.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class TutorSession(
    @DocumentId val id: String = "",
    val tutorId: String = TutorId.IHAB.id,
    val languageCode: String = "en",
    val level: String = CefrLevel.A1.code,
    val mode: String = TutorMode.TUTOR_CHAT.key,
    val topicTitleAr: String = "جلسة مع المعلم الذكي",
    val scenarioKey: String? = null,
    val lastMessagePreview: String? = null,
    val messageCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "tutorId" to TutorId.fromId(tutorId).id,
        "languageCode" to languageCode,
        "level" to CefrLevel.fromCode(level).code,
        "mode" to TutorMode.fromKey(mode).key,
        "topicTitleAr" to topicTitleAr.take(120).ifBlank { "جلسة تعليمية" },
        "scenarioKey" to scenarioKey?.take(60),
        "lastMessagePreview" to lastMessagePreview?.take(240),
        "messageCount" to messageCount.coerceIn(0, 10000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class TutorMessage(
    @DocumentId val id: String = "",
    val sender: String = "tutor",
    val tutorId: String = TutorId.IHAB.id,
    val text: String = "",
    val correctedText: String? = null,
    val arabicExplanation: String? = null,
    val pronunciationScore: Int? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "sender" to if (sender == "user") "user" else "tutor",
        "tutorId" to TutorId.fromId(tutorId).id,
        "text" to text.take(4000).ifBlank { "..." },
        "correctedText" to correctedText?.take(1000),
        "arabicExplanation" to arabicExplanation?.take(1500),
        "pronunciationScore" to pronunciationScore?.coerceIn(0, 100),
        "createdAt" to FieldValue.serverTimestamp(),
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class BadgeRecord(
    @DocumentId val id: String = "",
    val badgeKey: String = "",
    val titleAr: String = "",
    @ServerTimestamp val unlockedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "badgeKey" to badgeKey.take(60),
        "titleAr" to titleAr.take(80),
        "unlockedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val activeLanguage: String = "en",
    val weeklyXp: Int = 0,
    val streakDays: Int = 0,
    val badgeCount: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "displayName" to displayName.take(80).ifBlank { "متعلّم جاد" },
        "activeLanguage" to activeLanguage,
        "weeklyXp" to weeklyXp.coerceAtLeast(0),
        "streakDays" to streakDays.coerceAtLeast(0),
        "badgeCount" to badgeCount.coerceAtLeast(0),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class CurriculumLanguageDoc(
    @DocumentId val id: String = "",
    val code: String = "",
    val nameAr: String = "",
    val nativeName: String = "",
    val flagEmoji: String = "🌍",
    val localeTag: String = "en-US",
    val accentHex: String = "#0D7A47",
    val enabled: Boolean = true,
    val sortOrder: Int = 99,
)
