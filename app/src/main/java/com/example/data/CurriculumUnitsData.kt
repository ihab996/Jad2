package com.example.data

import com.example.data.curriculum.CurriculumDutch
import com.example.data.curriculum.CurriculumEnglish
import com.example.data.curriculum.CurriculumFrench
import com.example.data.curriculum.CurriculumGerman
import com.example.data.curriculum.CurriculumGreek
import com.example.data.curriculum.CurriculumSpanish
import com.example.domain.model.CefrLevel
import com.example.domain.model.CurriculumUnit
import com.example.domain.model.LanguageSkill
import com.example.domain.model.Lesson
import com.example.domain.model.QuizQuestion
import com.example.domain.model.VocabItem
import java.util.Calendar

data class DictionaryEntry(
    val level: CefrLevel,
    val unitTitleAr: String,
    val vocab: VocabItem,
)

data class PlacementQuestion(
    val level: CefrLevel,
    val question: QuizQuestion,
)

data class SentenceChallenge(
    val level: CefrLevel,
    val sentence: String,
    val arabicTranslation: String,
    val words: List<String>,
)

/**
 * Provides complete built-in A1-C2 curricula for all 6 active languages (72 full units, 288 lessons/exams).
 * Also powers the Voice Dictionary, Word of the Day, CEFR Placement Test, and Sentence Builder game.
 */
object CurriculumUnitsData {

    fun unitsFor(langCode: String, level: CefrLevel): List<CurriculumUnit> {
        val map = mapFor(langCode)
        return map?.get(level).orEmpty().ifEmpty {
            listOf(buildRemoteExtensionFallbackUnit(langCode, level))
        }
    }

    fun allDictionaryEntries(langCode: String): List<DictionaryEntry> {
        val map = mapFor(langCode) ?: return emptyList()
        val seen = HashSet<String>()
        val result = mutableListOf<DictionaryEntry>()
        CefrLevel.entries.forEach { level ->
            map[level].orEmpty().forEach { unit ->
                unit.lessons.firstOrNull()?.vocabulary.orEmpty().forEach { vocab ->
                    val key = vocab.term.lowercase().trim()
                    if (key.isNotBlank() && seen.add(key)) {
                        result += DictionaryEntry(level, unit.titleAr, vocab)
                    }
                }
            }
        }
        return result
    }

    fun wordOfTheDay(langCode: String, level: CefrLevel): VocabItem? {
        val entries = allDictionaryEntries(langCode)
        if (entries.isEmpty()) return null
        val levelEntries = entries.filter { it.level == level }.ifEmpty { entries }
        val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return levelEntries[daySeed % levelEntries.size].vocab
    }

    fun buildPlacementTest(langCode: String): List<PlacementQuestion> {
        val map = mapFor(langCode) ?: return emptyList()
        val result = mutableListOf<PlacementQuestion>()
        CefrLevel.entries.forEach { level ->
            val unit = map[level]?.firstOrNull() ?: return@forEach
            val firstQuestion = unit.lessons.firstOrNull()?.quiz?.firstOrNull() ?: return@forEach
            result += PlacementQuestion(
                level = level,
                question = firstQuestion.copy(id = "placement_${langCode}_${level.code}"),
            )
        }
        return result
    }

    fun buildSentenceChallenges(langCode: String): List<SentenceChallenge> {
        val entries = allDictionaryEntries(langCode)
        val result = mutableListOf<SentenceChallenge>()
        entries.forEach { entry ->
            val raw = entry.vocab.exampleSentence.trim()
            val ar = entry.vocab.exampleArabic.trim()
            if (raw.isBlank() || ar.isBlank()) return@forEach
            val cleanedTokens = raw.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (cleanedTokens.size in 3..8) {
                result += SentenceChallenge(
                    level = entry.level,
                    sentence = raw,
                    arabicTranslation = ar,
                    words = cleanedTokens,
                )
            }
        }
        return result.distinctBy { it.sentence }
    }

    private fun mapFor(langCode: String): Map<CefrLevel, List<CurriculumUnit>>? = when (langCode) {
        "en" -> CurriculumEnglish.unitsByLevel
        "nl" -> CurriculumDutch.unitsByLevel
        "fr" -> CurriculumFrench.unitsByLevel
        "el" -> CurriculumGreek.unitsByLevel
        "de" -> CurriculumGerman.unitsByLevel
        "es" -> CurriculumSpanish.unitsByLevel
        else -> null
    }

    private fun buildRemoteExtensionFallbackUnit(
        langCode: String,
        level: CefrLevel,
    ): CurriculumUnit = CurriculumUnit(
        id = "${langCode}_${level.code.lowercase()}_u1",
        languageCode = langCode,
        level = level,
        orderIndex = 1,
        titleAr = "وحدة تفاعلية (${level.code}): ${level.titleAr}",
        objectiveAr = "ولّد درساً مخصصاً لهذه اللغة عبر المعلم الذكي إيهاب ووئام.",
        lessons = listOf(
            Lesson(
                id = "${langCode}_${level.code.lowercase()}_u1_ai",
                titleAr = "درس ذكي مخصّص لمستوى ${level.code}",
                summaryAr = "هذه اللغة مضافة حديثاً؛ اضغط ليولّد لك إيهاب ووئام الدرس والتمارين الكاملة فوراً.",
                skill = LanguageSkill.CONVERSATION,
                xpReward = 45,
                coinsReward = 20,
                grammarExplanationAr = "اضغط زر «توليد درس ذكي» لإنشاء شرح قواعد ومفردات وأسئلة مخصصة لهذه اللغة.",
                vocabulary = listOf(
                    VocabItem(level.code, level.titleAr, "", level.code, level.titleAr),
                ),
                pronunciationTarget = "",
                pronunciationTipAr = "تدرّب مع وئام بعد توليد الدرس الذكي.",
                listeningPhrase = "",
                dialogueLines = emptyList(),
                quiz = emptyList(),
                aiGenerated = true,
            ),
        ),
    )
}
