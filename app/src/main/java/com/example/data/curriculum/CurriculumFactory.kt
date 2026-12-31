package com.example.data.curriculum

import com.example.domain.model.CefrLevel
import com.example.domain.model.CurriculumUnit
import com.example.domain.model.LanguageSkill
import com.example.domain.model.Lesson
import com.example.domain.model.QuizQuestion
import com.example.domain.model.VocabItem

internal data class LevelPack(
    val level: CefrLevel,
    val unitTitleAr: String,
    val objectiveAr: String,
    val lessonTitleAr: String,
    val lessonSummaryAr: String,
    val skill: LanguageSkill,
    val xp: Int,
    val coins: Int,
    val grammarAr: String,
    val vocab: List<VocabItem>,
    val pronunciationTarget: String,
    val pronunciationTipAr: String,
    val listeningPhrase: String,
    val dialogue: List<Pair<String, String>>,
    val quiz: List<QuizQuestion>,
)

/**
 * Expands every unit pack across all 6 languages and A1–C2 into a rich 5-stage learning path:
 * 1. Grammar & Vocabulary (with Ihab)
 * 2. Listening & Pronunciation (with Weam)
 * 3. Applied Dialogue & Translation
 * 4. Writing & Cloze Sentence Mastery
 * 5. Comprehensive Unit Exam (isUnitExam = true)
 */
internal fun buildFullLevelUnits(langCode: String, packs: List<LevelPack>): Map<CefrLevel, List<CurriculumUnit>> =
    packs.groupBy { it.level }.mapValues { (level, levelPacks) ->
        levelPacks.mapIndexed { idx, p ->
            val order = idx + 1
            val unitId = "${langCode}_${level.code.lowercase()}_u$order"
            val noteAr = CurriculumNotes.tipFor(langCode, level, order)

            val lesson1 = Lesson(
                id = "${unitId}_l1",
                titleAr = p.lessonTitleAr,
                summaryAr = p.lessonSummaryAr,
                skill = p.skill,
                xpReward = p.xp,
                coinsReward = p.coins,
                grammarExplanationAr = p.grammarAr,
                vocabulary = p.vocab,
                pronunciationTarget = "",
                pronunciationTipAr = "",
                listeningPhrase = "",
                dialogueLines = emptyList(),
                quiz = p.quiz,
                aiGenerated = false,
                culturalTipAr = noteAr,
                isUnitExam = false,
            )

            val listeningQuiz = buildListeningQuiz(unitId, p)
            val lesson2 = Lesson(
                id = "${unitId}_l2",
                titleAr = "الاستماع والنطق: ${p.unitTitleAr}",
                summaryAr = "درّب أذنك على الفهم الصوتي مع وئام وأتقن مخارج الحروف في جمل الوحدة.",
                skill = LanguageSkill.LISTENING,
                xpReward = (p.xp - 5).coerceAtLeast(20),
                coinsReward = (p.coins - 2).coerceAtLeast(8),
                grammarExplanationAr = "استمع للجملة بالسرعة الطبيعية أولاً ثم البطيئة. حاول التمييز بين الكلمات الرئيسية دون قراءة النص، وبعدها كرّر الجملة بصوت مسموع لتختبر نطقك مع وئام.",
                vocabulary = p.vocab.take(2),
                pronunciationTarget = p.pronunciationTarget,
                pronunciationTipAr = p.pronunciationTipAr,
                listeningPhrase = p.listeningPhrase,
                dialogueLines = emptyList(),
                quiz = listeningQuiz,
                aiGenerated = false,
                culturalTipAr = noteAr,
                isUnitExam = false,
            )

            val dialogueQuiz = buildDialogueAndTranslationQuiz(unitId, p)
            val lesson3 = Lesson(
                id = "${unitId}_l3",
                titleAr = "حوار تطبيقي وترجمة: ${p.unitTitleAr}",
                summaryAr = "طبّق مفردات الوحدة في محادثة واقعية وتمارين ترجمة من العربية إلى اللغة الهدف.",
                skill = LanguageSkill.CONVERSATION,
                xpReward = p.xp,
                coinsReward = p.coins,
                grammarExplanationAr = "اقرأ كل سطر في الحوار واستمع له، ثم لاحظ كيف تُوظَّف الكلمات الجديدة داخل سياق حقيقي. استخدم أمثلة المفردات لبناء جملتك الخاصة عند التحدث مع إيهاب أو وئام.",
                vocabulary = p.vocab,
                pronunciationTarget = p.dialogue.firstOrNull()?.first ?: p.pronunciationTarget,
                pronunciationTipAr = "انتبه لنبرة السؤال والجواب في الحوار حتى يبدو حديثك طبيعياً وواثقاً.",
                listeningPhrase = "",
                dialogueLines = p.dialogue,
                quiz = dialogueQuiz,
                aiGenerated = false,
                culturalTipAr = noteAr,
                isUnitExam = false,
            )

            val writingQuiz = buildWritingAndClozeQuiz(unitId, p)
            val lesson4 = Lesson(
                id = "${unitId}_l4",
                titleAr = "الكتابة وإكمال الجمل: ${p.unitTitleAr}",
                summaryAr = "تدرّب على توظيف مفردات الوحدة في الفراغ الصحيح وصياغة جمل سليمة نحوياً.",
                skill = LanguageSkill.WRITING,
                xpReward = p.xp + 5,
                coinsReward = p.coins + 2,
                grammarExplanationAr = "مهمة كتابة تطبيقية مع إيهاب:\nاقرأ كل جملة ناقصة واختر الكلمة أو التركيب الأنسب للسياق. بعد إكمال الدرس، حاول كتابة جملتين من إنشائك في الدردشة مع إيهاب ليصححهما لك فوراً.",
                vocabulary = p.vocab.takeLast(2),
                pronunciationTarget = p.vocab.firstOrNull()?.exampleSentence ?: p.pronunciationTarget,
                pronunciationTipAr = "انتبه لعلامات الترقيم وتطابق الفاعل مع الفعل عند كتابة الجملة كاملةً.",
                listeningPhrase = "",
                dialogueLines = emptyList(),
                quiz = writingQuiz,
                aiGenerated = false,
                culturalTipAr = noteAr,
                isUnitExam = false,
            )

            val examQuestions = buildUnitExamQuestions(unitId, p.quiz, listeningQuiz, dialogueQuiz, writingQuiz)
            val unitExam = Lesson(
                id = "${unitId}_exam",
                titleAr = "اختبار الوحدة الشامل (${level.code})",
                summaryAr = "قيّم إتقانك لقواعد ومفردات واستماع وحوارات وكتابة «${p.unitTitleAr}» في اختبار واحد متكامل.",
                skill = LanguageSkill.TRANSLATION,
                xpReward = p.xp + 25,
                coinsReward = p.coins + 12,
                grammarExplanationAr = "يجمع هذا الاختبار الشامل أسئلة من القواعد والمفردات والاستماع والحوار والترجمة والكتابة للتأكد من جاهزيتك للانتقال إلى الوحدة التالية.",
                vocabulary = emptyList(),
                pronunciationTarget = p.pronunciationTarget,
                pronunciationTipAr = p.pronunciationTipAr,
                listeningPhrase = p.listeningPhrase,
                dialogueLines = emptyList(),
                quiz = examQuestions,
                aiGenerated = false,
                culturalTipAr = "",
                isUnitExam = true,
            )

            CurriculumUnit(
                id = unitId,
                languageCode = langCode,
                level = level,
                orderIndex = order,
                titleAr = p.unitTitleAr,
                objectiveAr = p.objectiveAr,
                lessons = listOf(lesson1, lesson2, lesson3, lesson4, unitExam),
                hasUnitQuiz = true,
            )
        }
    }

private fun buildListeningQuiz(unitId: String, p: LevelPack): List<QuizQuestion> {
    val result = mutableListOf<QuizQuestion>()
    val vocab = p.vocab
    if (vocab.size >= 4) {
        val target0 = vocab[0]
        val opts0 = listOf(target0.arabicMeaning, vocab[1].arabicMeaning, vocab[2].arabicMeaning, vocab[3].arabicMeaning)
        val shifted0 = rotateOptionsWithCorrect(opts0, 0, 1)
        result += q(
            id = "${unitId}_l2_q1",
            skill = LanguageSkill.LISTENING,
            promptAr = "استمع للعبارة التالية ثم اختر معناها الصحيح بالعربية:",
            target = target0.term,
            options = shifted0.first,
            correctIdx = shifted0.second,
            explanationAr = "العبارة «${target0.term}» تعني «${target0.arabicMeaning}». مثال: ${target0.exampleSentence}",
        )

        val target2 = vocab[2]
        val opts2 = listOf(target2.arabicMeaning, vocab[0].arabicMeaning, vocab[1].arabicMeaning, vocab[3].arabicMeaning)
        val shifted2 = rotateOptionsWithCorrect(opts2, 0, 2)
        result += q(
            id = "${unitId}_l2_q2",
            skill = LanguageSkill.LISTENING,
            promptAr = "ما معنى الكلمة التي تسمعها الآن؟",
            target = target2.term,
            options = shifted2.first,
            correctIdx = shifted2.second,
            explanationAr = "«${target2.term}» تعني «${target2.arabicMeaning}» وتُنطق تقريباً: ${target2.phoneticHint.ifBlank { target2.term }}.",
        )
    }

    if (p.dialogue.size >= 2) {
        val promptLine = p.dialogue[0]
        val replyLine = p.dialogue[1]
        val distractors = p.vocab.map { it.exampleSentence }.filter { it.isNotBlank() && it != replyLine.first }.take(3)
        val rawOptions = (listOf(replyLine.first) + distractors).distinct().take(4)
        if (rawOptions.size >= 3) {
            val shifted = rotateOptionsWithCorrect(rawOptions, 0, rawOptions.size - 1)
            result += q(
                id = "${unitId}_l2_q3",
                skill = LanguageSkill.SPEAKING,
                promptAr = "استمع للجملة الأولى في الحوار؛ أي ردّ يناسبها؟",
                target = promptLine.first,
                options = shifted.first,
                correctIdx = shifted.second,
                explanationAr = "المعنى: «${promptLine.second}» والرد الطبيعي هو «${replyLine.first}» (${replyLine.second}).",
            )
        }
    }

    return result.ifEmpty { p.quiz.take(2) }
}

private fun buildDialogueAndTranslationQuiz(unitId: String, p: LevelPack): List<QuizQuestion> {
    val result = mutableListOf<QuizQuestion>()
    val vocab = p.vocab
    if (vocab.size >= 4) {
        val v1 = vocab[1]
        val opts1 = listOf(v1.term, vocab[0].term, vocab[2].term, vocab[3].term)
        val shifted1 = rotateOptionsWithCorrect(opts1, 0, 2)
        result += q(
            id = "${unitId}_l3_q1",
            skill = LanguageSkill.TRANSLATION,
            promptAr = "كيف تقول «${v1.arabicMeaning}» باللغة المستهدفة؟",
            target = null,
            options = shifted1.first,
            correctIdx = shifted1.second,
            explanationAr = "الترجمة الدقيقة هي «${v1.term}». مثال: ${v1.exampleSentence}",
        )

        val v3 = vocab[3]
        val opts3 = listOf(v3.term, vocab[0].term, vocab[1].term, vocab[2].term)
        val shifted3 = rotateOptionsWithCorrect(opts3, 0, 1)
        result += q(
            id = "${unitId}_l3_q2",
            skill = LanguageSkill.TRANSLATION,
            promptAr = "اختر التعبير المقابل لـ «${v3.arabicMeaning}»:",
            target = null,
            options = shifted3.first,
            correctIdx = shifted3.second,
            explanationAr = "التعبير الصحيح هو «${v3.term}» (${v3.exampleArabic}).",
        )
    }

    if (p.dialogue.size >= 2) {
        val lastLine = p.dialogue.last()
        val otherAr = p.dialogue.dropLast(1).map { it.second }.distinct()
        val rawOptions = (listOf(lastLine.second) + otherAr).take(4)
        if (rawOptions.size >= 3) {
            val shifted = rotateOptionsWithCorrect(rawOptions, 0, 0)
            result += q(
                id = "${unitId}_l3_q3",
                skill = LanguageSkill.READING,
                promptAr = "ماذا تعني الجملة التالية من الحوار التطبيقي؟",
                target = lastLine.first,
                options = shifted.first,
                correctIdx = shifted.second,
                explanationAr = "ترجمة «${lastLine.first}» هي: ${lastLine.second}.",
            )
        }
    }

    return result.ifEmpty { p.quiz.take(2) }
}

private fun buildWritingAndClozeQuiz(unitId: String, p: LevelPack): List<QuizQuestion> {
    val result = mutableListOf<QuizQuestion>()
    val vocab = p.vocab
    if (vocab.size >= 4) {
        vocab.forEachIndexed { idx, item ->
            if (result.size >= 3) return@forEachIndexed
            val blanked = maskTermInSentence(item.exampleSentence, item.term)
            if (blanked != null) {
                val distractors = vocab.filter { it.term != item.term }.map { it.term }.take(3)
                val rawOptions = (listOf(item.term) + distractors).distinct().take(4)
                if (rawOptions.size >= 3) {
                    val shifted = rotateOptionsWithCorrect(rawOptions, 0, (idx + 1) % rawOptions.size)
                    result += q(
                        id = "${unitId}_l4_q${result.size + 1}",
                        skill = LanguageSkill.WRITING,
                        promptAr = "أكمل الفراغ بالعبارة الصحيحة (المعنى: «${item.exampleArabic}»):",
                        target = blanked,
                        options = shifted.first,
                        correctIdx = shifted.second,
                        explanationAr = "الجملة الكاملة الصحيحة: «${item.exampleSentence}».",
                    )
                }
            }
        }
        // Guarantee at least 2 contextual writing questions even when terms inflect inside examples
        if (result.size < 2) {
            val v0 = vocab[0]
            val opts0 = listOf(v0.exampleSentence, vocab[1].exampleSentence, vocab[2].exampleSentence, vocab[3].exampleSentence)
                .filter { it.isNotBlank() }
                .distinct()
            if (opts0.size >= 3) {
                val shifted = rotateOptionsWithCorrect(opts0, 0, 2.coerceAtMost(opts0.lastIndex))
                result += q(
                    id = "${unitId}_l4_ctx1",
                    skill = LanguageSkill.WRITING,
                    promptAr = "أي جملة مكتوبة تُعبّر بدقة عن: «${v0.exampleArabic}»؟",
                    target = null,
                    options = shifted.first,
                    correctIdx = shifted.second,
                    explanationAr = "الصياغة الصحيحة: «${v0.exampleSentence}».",
                )
            }
        }
        if (result.size < 2) {
            val v2 = vocab[2]
            val opts2 = listOf(v2.exampleSentence, vocab[0].exampleSentence, vocab[1].exampleSentence, vocab[3].exampleSentence)
                .filter { it.isNotBlank() }
                .distinct()
            if (opts2.size >= 3) {
                val shifted = rotateOptionsWithCorrect(opts2, 0, 1.coerceAtMost(opts2.lastIndex))
                result += q(
                    id = "${unitId}_l4_ctx2",
                    skill = LanguageSkill.WRITING,
                    promptAr = "اختر الجملة السليمة للتعبير عن: «${v2.exampleArabic}»:",
                    target = null,
                    options = shifted.first,
                    correctIdx = shifted.second,
                    explanationAr = "الصياغة السليمة هي: «${v2.exampleSentence}».",
                )
            }
        }
    }
    return result.ifEmpty { p.quiz.take(2) }
}

private fun maskTermInSentence(sentence: String, term: String): String? {
    val cleanTerm = term.trim().trimEnd('!', '?', '.', ';', '…').removeSuffix("...")
    if (cleanTerm.length < 2 || sentence.isBlank()) return null
    val idx = sentence.indexOf(cleanTerm, ignoreCase = true)
    if (idx < 0) return null
    val replaced = sentence.substring(0, idx) + "______" + sentence.substring(idx + cleanTerm.length)
    return if (replaced.contains("______") && replaced.trim() != "______") replaced else null
}

private fun buildUnitExamQuestions(
    unitId: String,
    grammarQuiz: List<QuizQuestion>,
    listeningQuiz: List<QuizQuestion>,
    dialogueQuiz: List<QuizQuestion>,
    writingQuiz: List<QuizQuestion>,
): List<QuizQuestion> {
    val combined = listOfNotNull(
        grammarQuiz.getOrNull(0),
        listeningQuiz.getOrNull(0),
        writingQuiz.getOrNull(0),
        grammarQuiz.getOrNull(1),
        dialogueQuiz.getOrNull(0),
        listeningQuiz.getOrNull(2),
        writingQuiz.getOrNull(1),
        grammarQuiz.getOrNull(2),
        dialogueQuiz.getOrNull(1),
    ).distinctBy { it.promptAr + (it.targetPhrase ?: "") }

    return combined.mapIndexed { idx, qq ->
        qq.copy(id = "${unitId}_exam_q${idx + 1}")
    }
}

private fun rotateOptionsWithCorrect(
    options: List<String>,
    originalCorrect: Int,
    targetCorrect: Int,
): Pair<List<String>, Int> {
    if (options.isEmpty()) return emptyList<String>() to 0
    val safeTarget = targetCorrect.coerceIn(0, options.lastIndex)
    val correctItem = options[originalCorrect.coerceIn(0, options.lastIndex)]
    val others = options.filterIndexed { i, _ -> i != originalCorrect }.toMutableList()
    val result = mutableListOf<String>()
    var otherIdx = 0
    for (i in 0 until options.size) {
        if (i == safeTarget) {
            result.add(correctItem)
        } else {
            result.add(others[otherIdx++])
        }
    }
    return result to safeTarget
}

internal fun q(
    id: String,
    skill: LanguageSkill,
    promptAr: String,
    target: String?,
    options: List<String>,
    correctIdx: Int,
    explanationAr: String,
): QuizQuestion = QuizQuestion(
    id = id,
    skill = skill,
    promptAr = promptAr,
    targetPhrase = target,
    options = options,
    correctIndex = correctIdx,
    explanationAr = explanationAr,
)

internal fun v(
    term: String,
    ar: String,
    phonetic: String,
    example: String,
    exampleAr: String,
): VocabItem = VocabItem(term, ar, phonetic, example, exampleAr)
