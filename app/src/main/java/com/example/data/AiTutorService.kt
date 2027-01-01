package com.example.data

import android.content.Context
import android.util.Log
import com.example.core.ensureFirebaseInitialized
import com.example.core.friendlyFirebaseAiError
import com.example.core.hasGoogleServicesResources
import com.example.data.lexicon.LexiconEntry
import com.example.data.lexicon.LexiconEntryType
import com.example.domain.model.CefrLevel
import com.example.domain.model.DailyScenario
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.LanguageSkill
import com.example.domain.model.Lesson
import com.example.domain.model.MistakeRecord
import com.example.domain.model.QuizQuestion
import com.example.domain.model.TutorId
import com.example.domain.model.TutorMode
import com.example.domain.model.VocabItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiTutorService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class TutorStructuredReply(
    val spokenTargetText: String,
    val arabicExplanation: String,
    val correctedUserText: String?,
    val errorReasonAr: String?,
    val pronunciationScore: Int?,
    val nextPromptSuggestion: String?,
)

data class StoryParagraph(
    val targetText: String,
    val arabicTranslation: String,
)

data class AiGradedStory(
    val titleTarget: String,
    val titleAr: String,
    val paragraphs: List<StoryParagraph>,
    val keyVocab: List<VocabItem>,
    val quiz: List<QuizQuestion>,
)

data class WritingHighlight(
    val original: String,
    val improved: String,
    val reasonAr: String,
)

data class AiWritingFeedback(
    val overallScore: Int,
    val estimatedCefr: String,
    val correctedText: String,
    val arabicFeedback: String,
    val highlights: List<WritingHighlight>,
)

class AiTutorService(
    private val appContext: Context? = null,
) {

    private val tutorReplySchema = Schema.obj(
        properties = mapOf(
            "spokenTargetText" to Schema.string(description = "Tutor response written strictly in the target language the student is learning, natural for the CEFR level."),
            "arabicExplanation" to Schema.string(description = "Clear Arabic explanation, coaching, translation, or phonetic guidance tailored to the tutor role (Ihab or Weam)."),
            "correctedUserText" to Schema.string(description = "Corrected version of the learner sentence in the target language if they made an error, otherwise empty string.", nullable = true),
            "errorReasonAr" to Schema.string(description = "Short Arabic explanation of WHY the learner made the grammar/spelling/pronunciation mistake, otherwise empty string.", nullable = true),
            "pronunciationScore" to Schema.integer(description = "Score from 0 to 100 evaluating pronunciation or accuracy when relevant, or 0 if not applicable.", nullable = true),
            "nextPromptSuggestion" to Schema.string(description = "One short suggested reply in the target language the student can say next.", nullable = true),
        ),
        optionalProperties = listOf("correctedUserText", "errorReasonAr", "pronunciationScore", "nextPromptSuggestion"),
    )

    private val adaptiveLessonSchema = Schema.obj(
        properties = mapOf(
            "titleAr" to Schema.string(description = "Concise Arabic lesson title."),
            "summaryAr" to Schema.string(description = "Short Arabic lesson summary."),
            "grammarExplanationAr" to Schema.string(description = "Detailed Arabic grammar explanation written in Ihab's clear teaching voice."),
            "pronunciationTarget" to Schema.string(description = "One target-language sentence for speaking/shadowing practice with Weam."),
            "pronunciationTipAr" to Schema.string(description = "Arabic pronunciation tip written in Weam's warm coaching voice."),
            "listeningPhrase" to Schema.string(description = "One natural target-language phrase for listening drill."),
            "vocabulary" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "term" to Schema.string(),
                        "arabicMeaning" to Schema.string(),
                        "phoneticHint" to Schema.string(),
                        "exampleSentence" to Schema.string(),
                        "exampleArabic" to Schema.string(),
                    ),
                ),
                description = "4 to 5 practical vocabulary items for this topic and CEFR level.",
            ),
            "dialogue" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "targetLine" to Schema.string(),
                        "arabicLine" to Schema.string(),
                    ),
                ),
                description = "4 short realistic dialogue lines.",
            ),
            "quiz" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "promptAr" to Schema.string(),
                        "targetPhrase" to Schema.string(),
                        "options" to Schema.array(items = Schema.string()),
                        "correctIndex" to Schema.integer(),
                        "explanationAr" to Schema.string(),
                    ),
                ),
                description = "3 multiple-choice questions with 4 options each and Arabic explanation.",
            ),
        ),
    )

    private val gradedStorySchema = Schema.obj(
        properties = mapOf(
            "titleTarget" to Schema.string(description = "Engaging story title in the target language."),
            "titleAr" to Schema.string(description = "Arabic translation of the title."),
            "paragraphs" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "targetText" to Schema.string(),
                        "arabicTranslation" to Schema.string(),
                    ),
                ),
                description = "4 short graded story paragraphs suitable for the CEFR level.",
            ),
            "keyVocab" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "term" to Schema.string(),
                        "arabicMeaning" to Schema.string(),
                        "phoneticHint" to Schema.string(),
                        "exampleSentence" to Schema.string(),
                        "exampleArabic" to Schema.string(),
                    ),
                ),
                description = "4 key vocabulary words appearing in the story.",
            ),
            "quiz" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "promptAr" to Schema.string(),
                        "targetPhrase" to Schema.string(),
                        "options" to Schema.array(items = Schema.string()),
                        "correctIndex" to Schema.integer(),
                        "explanationAr" to Schema.string(),
                    ),
                ),
                description = "2 reading comprehension questions in Arabic with 4 options each.",
            ),
        ),
    )

    private val writingFeedbackSchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer(description = "Writing score from 0 to 100."),
            "estimatedCefr" to Schema.string(description = "Estimated CEFR level: A1, A2, B1, B2, C1, or C2."),
            "correctedText" to Schema.string(description = "Natural polished version of the learner's text in the target language."),
            "arabicFeedback" to Schema.string(description = "Warm, clear Arabic critique from Ihab highlighting strengths and next improvement tips."),
            "highlights" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "original" to Schema.string(),
                        "improved" to Schema.string(),
                        "reasonAr" to Schema.string(),
                    ),
                ),
                description = "Up to 5 specific grammar/spelling/style corrections explained in Arabic.",
            ),
        ),
    )

    private val lexiconPackSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "term" to Schema.string(description = "Word, complete sentence, or idiomatic expression strictly in the target language."),
                        "arabicMeaning" to Schema.string(description = "Accurate, natural Arabic meaning or translation."),
                        "phoneticHint" to Schema.string(description = "Simple Arabic phonetic pronunciation guide, or literal meaning for idioms."),
                        "exampleSentence" to Schema.string(description = "Natural example sentence using the term (empty string if term is already a full sentence)."),
                        "exampleArabic" to Schema.string(description = "Arabic translation of exampleSentence (empty string if exampleSentence is empty)."),
                        "entryType" to Schema.string(description = "Exactly one of: WORD, SENTENCE, or EXPRESSION."),
                        "categoryAr" to Schema.string(description = "Short Arabic topic/domain label."),
                    ),
                ),
                description = "List of unique, accurate, practical dictionary entries.",
            ),
        ),
    )

    private fun buildSystemPrompt(
        tutor: TutorId,
        language: LanguageDefinition,
        level: CefrLevel,
        mode: TutorMode,
        scenario: DailyScenario? = null,
    ): String {
        val roleBlock = when (tutor) {
            TutorId.IHAB -> """
                أنت «إيهاب – IHAB»، المعلم الذكي في تطبيق «جاد – JAD».
                دورك الأساسي: شرح القواعد والمفردات بعمق وبساطة باللغة العربية، وتصحيح الأخطاء النحوية والإملائية مع شرح سبب الخطأ بدقة، وقيادة محادثات تعليمية منظّمة.
                أسلوبك: واثق، مشجّع، منظم، يربط القاعدة بأمثلة عملية من مستوى الطالب (${level.code}).
            """.trimIndent()

            TutorId.WEAM -> """
                أنتِ «وئام – WEAM»، المعلمة الذكية في تطبيق «جاد – JAD».
                دوركِ الأساسي: تدريب النطق الصحيح والاستماع والتنغيم والمحادثات اليومية الطبيعية.
                أسلوبكِ: دافئ، صبور، محفّز، تقدّمين إرشادات صوتية واضحة بالعربية (مخارج الحروف، الشدة، الوقفات) وتشجعين الطالب على إعادة الجملة بصوت مسموع.
            """.trimIndent()
        }

        val modeBlock = when (mode) {
            TutorMode.GRAMMAR -> "الوضع الحالي: شرح وتصحيح قواعد ومفردات. ركّز على تصحيح جملة الطالب وشرح السبب النحوي بالعربية."
            TutorMode.PRONUNCIATION -> "الوضع الحالي: اختبار وتقييم النطق. قيّم العبارة التي نطقها الطالب مقارنة بالعبارة المستهدفة وأعطِ درجة من 0 إلى 100 ونصيحة عملية بالعربية."
            TutorMode.LISTENING -> "الوضع الحالي: تدريب استماع. أعطِ الطالب جملة طبيعية واضحة باللغة المستهدفة ليسمعها ويجيب عليها أو يلخّصها."
            TutorMode.SCENARIO -> "الوضع الحالي: محاكاة موقف واقعي — ${scenario?.titleAr ?: "محادثة يومية"}. الهدف: ${scenario?.rolePlayGoalAr ?: "تواصل طبيعي"}."
            TutorMode.WEAKNESS_DRILL -> "الوضع الحالي: تدريب مخصص لمعالجة نقاط الضعف بناءً على أخطاء الطالب السابقة."
            TutorMode.TUTOR_CHAT -> "الوضع الحالي: محادثة تعليمية حرة ومتدرّجة حسب مستوى الطالب."
        }

        return """
            $roleBlock
            اللغة التي يتعلّمها الطالب: ${language.nameAr} (${language.nativeName} — ${language.localeTag}).
            مستوى الطالب وفق الإطار الأوروبي (CEFR): ${level.code} (${level.titleAr}).
            $modeBlock
            قاعدة صارمة: تحدّث دائماً باللغة المستهدفة (${language.nativeName}) في حقل spokenTargetText، واشرح وصحّح باللغة العربية الفصيحة السهلة في arabicExplanation و errorReasonAr.
            إذا كان لدى الطالب أي خطأ إملائي أو نحوي أو صياغي، ضع الجملة الصحيحة في correctedUserText واشرح السبب في errorReasonAr.
        """.trimIndent()
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun requireFirebaseAiReady() {
        val ctx = appContext
        if (ctx != null) {
            if (!ensureFirebaseInitialized(ctx)) {
                val msg = if (!hasGoogleServicesResources(ctx)) {
                    "خدمة الذكاء الاصطناعي (Firebase) غير مهيّأة في هذه النسخة من التطبيق. تأكد من تضمين ملف app/google-services.json عند البناء لتفعيل المعلم الذكي، بينما تعمل الدروس والقاموس والبطاقات محلياً كالمعتاد."
                } else {
                    "تعذّر تشغيل خدمة Firebase على هذا الجهاز حالياً. تحقّق من الاتصال وأعد المحاولة."
                }
                throw IllegalStateException(msg)
            }
        }
    }

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String,
        schema: Schema,
        maxTokens: Int = 4096,
    ): GenerativeModel {
        requireFirebaseAiReady()
        return try {
            Firebase.ai.generativeModel(
                modelName = modelName,
                systemInstruction = content { text(systemInstructionText) },
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = schema
                    maxOutputTokens = maxTokens
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = level
                    }
                },
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            throw IllegalStateException(
                friendlyFirebaseAiError(e, "تعذّر تهيئة المعلم الذكي حالياً."),
                e,
            )
        }
    }

    private fun createChatStreamModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String,
    ): GenerativeModel {
        requireFirebaseAiReady()
        return try {
            Firebase.ai.generativeModel(
                modelName = modelName,
                systemInstruction = content { text(systemInstructionText) },
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = level
                    }
                },
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            throw IllegalStateException(
                friendlyFirebaseAiError(e, "تعذّر تهيئة المعلم الذكي حالياً."),
                e,
            )
        }
    }

    /**
     * Multi-turn streaming tutor reply for natural conversation UX.
     */
    suspend fun streamTutorChat(
        tutor: TutorId,
        language: LanguageDefinition,
        level: CefrLevel,
        mode: TutorMode,
        scenario: DailyScenario?,
        history: List<Content>,
        userMessage: String,
        onPartialText: (String) -> Unit,
    ): String {
        val sys = buildSystemPrompt(tutor, language, level, mode, scenario)
        val primary = createChatStreamModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys)
        val fallback = createChatStreamModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys)

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    /**
     * Structured JSON turn returning spoken target-language reply + Arabic explanation + error correction + score.
     */
    suspend fun sendStructuredTutorTurn(
        tutor: TutorId,
        language: LanguageDefinition,
        level: CefrLevel,
        mode: TutorMode,
        scenario: DailyScenario?,
        userText: String,
        targetPhraseForPronunciation: String? = null,
        weaknessContext: List<MistakeRecord> = emptyList(),
        conversationHistory: List<Pair<String, String>> = emptyList(),
        onStreamingIndicator: () -> Unit = {},
    ): TutorStructuredReply {
        val sys = buildSystemPrompt(tutor, language, level, mode, scenario)
        val primary = createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys, tutorReplySchema, 4096)
        val fallback = createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys, tutorReplySchema, 4096)

        val prompt = buildString {
            if (conversationHistory.isNotEmpty()) {
                appendLine("سياق آخر رسائل المحادثة (تذكّرها لبناء رد متصل وطبيعي):")
                conversationHistory.takeLast(6).forEach { (sender, text) ->
                    val label = if (sender == "user") "الطالب" else tutor.nameAr
                    appendLine("- $label: $text")
                }
                appendLine()
            }
            if (!targetPhraseForPronunciation.isNullOrBlank()) {
                appendLine("العبارة المستهدفة للنطق: $targetPhraseForPronunciation")
                appendLine("ما التقطه المايكروفون من نطق الطالب: $userText")
                appendLine("قيّم التطابق والنطق وأعطِ درجة دقيقة من 0 إلى 100 مع نصيحة عربية عملية في errorReasonAr أو arabicExplanation.")
            } else {
                appendLine("رسالة الطالب الحالية: $userText")
            }
            if (weaknessContext.isNotEmpty()) {
                appendLine("أخطاء سابقة للطالب ركّز على علاجها:")
                weaknessContext.take(4).forEach { m ->
                    appendLine("- ${m.promptText} | إجابة الطالب: ${m.userAnswer} | الصواب: ${m.correctAnswer}")
                }
            }
            appendLine("أعد الرد وفق مخطط JSON المحدد بدقة.")
        }

        val rawJson = runWithFallback(primary, fallback) { model ->
            onStreamingIndicator()
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        check(rawJson.isNotBlank()) { "لم يصل رد من المعلم الذكي، حاول مجدداً." }
        val json = JSONObject(rawJson)
        val scoreVal = if (json.has("pronunciationScore") && !json.isNull("pronunciationScore")) {
            json.optInt("pronunciationScore", 0).takeIf { it > 0 }
        } else {
            null
        }
        return TutorStructuredReply(
            spokenTargetText = json.optString("spokenTargetText").ifBlank { rawJson.take(250) },
            arabicExplanation = json.optString("arabicExplanation").ifBlank { "أحسنت! واصل التدرّب معي." },
            correctedUserText = json.optString("correctedUserText").takeIf { it.isNotBlank() && it != "null" },
            errorReasonAr = json.optString("errorReasonAr").takeIf { it.isNotBlank() && it != "null" },
            pronunciationScore = scoreVal,
            nextPromptSuggestion = json.optString("nextPromptSuggestion").takeIf { it.isNotBlank() && it != "null" },
        )
    }

    /**
     * Generates a complete CEFR A1-C2 lesson + vocabulary + dialogue + quiz dynamically via Gemini.
     */
    suspend fun generateAdaptiveLesson(
        language: LanguageDefinition,
        level: CefrLevel,
        topicTitleAr: String,
        targetSkill: LanguageSkill,
        mistakes: List<MistakeRecord> = emptyList(),
    ): Lesson {
        val sys = """
            أنت فريق المعلمين في تطبيق «جاد – JAD»: إيهاب (خبير القواعد والمفردات) ووئام (خبيرة النطق والاستماع).
            أنشئ درساً عملياً منظماً لمستوى ${level.code} (${level.titleAr}) باللغة ${language.nameAr} (${language.nativeName}) مع شرح عربي واضح ومبسّط.
        """.trimIndent()

        val primary = createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys, adaptiveLessonSchema, 6144)
        val fallback = createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys, adaptiveLessonSchema, 6144)

        val prompt = buildString {
            appendLine("الموضوع: $topicTitleAr")
            appendLine("المهارة الرئيسية: ${targetSkill.titleAr}")
            if (mistakes.isNotEmpty()) {
                appendLine("راعِ هذه الأخطاء المتكررة للطالب:")
                mistakes.take(4).forEach {
                    appendLine("- ${it.promptText} -> الصواب: ${it.correctAnswer}")
                }
            }
            appendLine("أنشئ الدرس الكامل بالمفردات والحوار والاختبار (3 أسئلة كل منها 4 خيارات بالضبط).")
        }

        val rawJson = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        check(rawJson.isNotBlank()) { "تعذّر توليد الدرس الآن." }
        val json = JSONObject(rawJson)

        val vocabJson = json.optJSONArray("vocabulary")
        val vocabList = buildList {
            if (vocabJson != null) {
                for (i in 0 until vocabJson.length()) {
                    val item = vocabJson.optJSONObject(i) ?: continue
                    add(
                        VocabItem(
                            term = item.optString("term"),
                            arabicMeaning = item.optString("arabicMeaning"),
                            phoneticHint = item.optString("phoneticHint"),
                            exampleSentence = item.optString("exampleSentence"),
                            exampleArabic = item.optString("exampleArabic"),
                        ),
                    )
                }
            }
        }

        val dialogueJson = json.optJSONArray("dialogue")
        val dialogueList = buildList {
            if (dialogueJson != null) {
                for (i in 0 until dialogueJson.length()) {
                    val line = dialogueJson.optJSONObject(i) ?: continue
                    add(line.optString("targetLine") to line.optString("arabicLine"))
                }
            }
        }

        val quizJson = json.optJSONArray("quiz")
        val quizList = buildList {
            if (quizJson != null) {
                for (i in 0 until quizJson.length()) {
                    val q = quizJson.optJSONObject(i) ?: continue
                    val optsArr = q.optJSONArray("options")
                    val opts = buildList {
                        if (optsArr != null) {
                            for (j in 0 until optsArr.length()) add(optsArr.optString(j))
                        }
                    }.ifEmpty { listOf("خيار 1", "خيار 2", "خيار 3", "خيار 4") }
                    add(
                        QuizQuestion(
                            id = "ai_${System.currentTimeMillis()}_$i",
                            skill = targetSkill,
                            promptAr = q.optString("promptAr"),
                            targetPhrase = q.optString("targetPhrase").takeIf { it.isNotBlank() },
                            options = opts,
                            correctIndex = q.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                            explanationAr = q.optString("explanationAr"),
                        ),
                    )
                }
            }
        }

        return Lesson(
            id = "ai_${language.code}_${level.code.lowercase()}_${System.currentTimeMillis()}",
            titleAr = json.optString("titleAr").ifBlank { topicTitleAr },
            summaryAr = json.optString("summaryAr").ifBlank { "درس مولّد بالذكاء الاصطناعي خصيصاً لك." },
            skill = targetSkill,
            xpReward = 45,
            coinsReward = 20,
            grammarExplanationAr = json.optString("grammarExplanationAr"),
            vocabulary = vocabList,
            pronunciationTarget = json.optString("pronunciationTarget"),
            pronunciationTipAr = json.optString("pronunciationTipAr"),
            listeningPhrase = json.optString("listeningPhrase"),
            dialogueLines = dialogueList,
            quiz = quizList,
            aiGenerated = true,
        )
    }

    /**
     * Generates a CEFR-graded bilingual mini story with key vocabulary and comprehension quiz via Gemini.
     */
    suspend fun generateMiniStory(
        language: LanguageDefinition,
        level: CefrLevel,
        themeAr: String,
    ): AiGradedStory {
        val sys = """
            أنت راوي قصص تعليمية في تطبيق «جاد – JAD» بالتعاون مع المعلمَين إيهاب ووئام.
            اكتب قصة قصيرة جذابة ومناسبة لمستوى ${level.code} (${level.titleAr}) باللغة ${language.nameAr} (${language.nativeName}) مع ترجمة عربية دقيقة لكل فقرة.
        """.trimIndent()

        val primary = createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys, gradedStorySchema, 6144)
        val fallback = createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys, gradedStorySchema, 6144)

        val prompt = """
            موضوع القصة: $themeAr
            المطلوب:
            - عنوان جذاب باللغة المستهدفة والعربية.
            - 4 فقرات قصيرة مترابطة مناسبة لمستوى ${level.code}.
            - 4 مفردات مهمة من القصة مع النطق التقريبي بالعربية ومثال وترجمة.
            - سؤالان للفهم القرائي بالعربية (4 خيارات لكل سؤال مع شرح عربي).
        """.trimIndent()

        val rawJson = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        check(rawJson.isNotBlank()) { "تعذّر تأليف القصة الآن، يرجى المحاولة مجدداً." }
        val json = JSONObject(rawJson)

        val pArr = json.optJSONArray("paragraphs")
        val paragraphs = buildList {
            if (pArr != null) {
                for (i in 0 until pArr.length()) {
                    val obj = pArr.optJSONObject(i) ?: continue
                    val target = obj.optString("targetText")
                    if (target.isNotBlank()) {
                        add(StoryParagraph(target, obj.optString("arabicTranslation")))
                    }
                }
            }
        }

        val vArr = json.optJSONArray("keyVocab")
        val vocab = buildList {
            if (vArr != null) {
                for (i in 0 until vArr.length()) {
                    val obj = vArr.optJSONObject(i) ?: continue
                    add(
                        VocabItem(
                            term = obj.optString("term"),
                            arabicMeaning = obj.optString("arabicMeaning"),
                            phoneticHint = obj.optString("phoneticHint"),
                            exampleSentence = obj.optString("exampleSentence"),
                            exampleArabic = obj.optString("exampleArabic"),
                        ),
                    )
                }
            }
        }

        val qArr = json.optJSONArray("quiz")
        val quiz = buildList {
            if (qArr != null) {
                for (i in 0 until qArr.length()) {
                    val qObj = qArr.optJSONObject(i) ?: continue
                    val optsArr = qObj.optJSONArray("options")
                    val opts = buildList {
                        if (optsArr != null) {
                            for (j in 0 until optsArr.length()) add(optsArr.optString(j))
                        }
                    }.ifEmpty { listOf("خيار 1", "خيار 2", "خيار 3", "خيار 4") }
                    add(
                        QuizQuestion(
                            id = "story_q_${System.currentTimeMillis()}_$i",
                            skill = LanguageSkill.READING,
                            promptAr = qObj.optString("promptAr"),
                            targetPhrase = qObj.optString("targetPhrase").takeIf { it.isNotBlank() },
                            options = opts,
                            correctIndex = qObj.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                            explanationAr = qObj.optString("explanationAr"),
                        ),
                    )
                }
            }
        }

        return AiGradedStory(
            titleTarget = json.optString("titleTarget").ifBlank { themeAr },
            titleAr = json.optString("titleAr").ifBlank { themeAr },
            paragraphs = paragraphs,
            keyVocab = vocab,
            quiz = quiz,
        )
    }

    /**
     * Reviews a learner's written paragraph with Ihab via Gemini structured JSON feedback.
     */
    suspend fun reviewWritingSubmission(
        language: LanguageDefinition,
        level: CefrLevel,
        promptTitleAr: String,
        learnerText: String,
    ): AiWritingFeedback {
        val sys = """
            أنت «إيهاب – IHAB»، مصحّح الكتابة الذكي في تطبيق «جاد – JAD».
            قيّم نص الطالب المكتوب باللغة ${language.nameAr} (${language.nativeName}) لمستوى ${level.code}، وقدّم نسخة محسّنة طبيعية مع شرح عربي واضح لكل تصحيح.
        """.trimIndent()

        val primary = createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys, writingFeedbackSchema, 4096)
        val fallback = createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys, writingFeedbackSchema, 4096)

        val prompt = """
            عنوان المهمة: $promptTitleAr
            نص الطالب:
            $learnerText

            أعد تقييماً دقيقاً يشمل الدرجة (0–100)، المستوى التقديري (A1–C2)، النص المصحّح بالكامل، تعليق إيهاب بالعربية، وقائمة التصحيحات التفصيلية (original, improved, reasonAr).
        """.trimIndent()

        val rawJson = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        check(rawJson.isNotBlank()) { "تعذّر تحليل الكتابة الآن، يرجى المحاولة مجدداً." }
        val json = JSONObject(rawJson)

        val hArr = json.optJSONArray("highlights")
        val highlights = buildList {
            if (hArr != null) {
                for (i in 0 until hArr.length()) {
                    val obj = hArr.optJSONObject(i) ?: continue
                    val orig = obj.optString("original")
                    val imp = obj.optString("improved")
                    if (orig.isNotBlank() || imp.isNotBlank()) {
                        add(
                            WritingHighlight(
                                original = orig,
                                improved = imp,
                                reasonAr = obj.optString("reasonAr"),
                            ),
                        )
                    }
                }
            }
        }

        return AiWritingFeedback(
            overallScore = json.optInt("overallScore", 70).coerceIn(0, 100),
            estimatedCefr = json.optString("estimatedCefr").ifBlank { level.code },
            correctedText = json.optString("correctedText").ifBlank { learnerText },
            arabicFeedback = json.optString("arabicFeedback").ifBlank { "كتابة جيدة! استمر في التمرّن على ربط الجمل." },
            highlights = highlights,
        )
    }

    /**
     * Unlimited on-demand lexicon expansion: generates real words, sentences, or native expressions
     * (or expands a specific search query) for any language and CEFR level via Firebase AI Logic.
     */
    suspend fun generateLexiconPack(
        language: LanguageDefinition,
        level: CefrLevel,
        topicAr: String,
        requestedType: LexiconEntryType?,
        count: Int = 12,
        searchQuery: String? = null,
        existingTerms: Set<String> = emptySet(),
    ): List<LexiconEntry> {
        val sys = """
            أنت محرّر معجم لغوي خبير في تطبيق «جاد – JAD».
            مهمتك توليد مدخلات لغوية أصلية ودقيقة ومتنوّعة باللغة ${language.nameAr} (${language.nativeName} — ${language.localeTag}) مع ترجمة عربية فصيحة وسلسة ونطق تقريبي بالعربية.
            تجنّب التكرار تماماً وأعطِ أمثلة طبيعية يستخدمها الناطقون الأصليون.
        """.trimIndent()

        val primary = createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, sys, lexiconPackSchema, 8192)
        val fallback = createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sys, lexiconPackSchema, 8192)

        val typeInstruction = when (requestedType) {
            LexiconEntryType.WORD -> "جميع العناصر من نوع WORD (مفردات عالية الاستخدام مع مثال وترجمة)."
            LexiconEntryType.SENTENCE -> "جميع العناصر من نوع SENTENCE (جمل كاملة يومية وطبيعية)."
            LexiconEntryType.EXPRESSION -> "جميع العناصر من نوع EXPRESSION (تعبيرات اصطلاحية وأمثال وتراكيب شائعة مع المعنى الحرفي أو النطق)."
            null -> "نوّع العناصر بالتساوي بين WORD (كلمات)، وSENTENCE (جمل يومية)، وEXPRESSION (تعبيرات أصيلة)."
        }

        val avoidSnippet = existingTerms.take(25).joinToString("، ")
        val prompt = buildString {
            if (!searchQuery.isNullOrBlank()) {
                appendLine("يبحث المتعلّم عن: «$searchQuery» (قد يكون بالعربية أو بـ ${language.nameAr}).")
                appendLine("أولاً: قدّم الترجمة الدقيقة أو الكلمة نفسها مع شرحها ونطقها ومثال عملي.")
                appendLine("ثانياً: أضف $count عناصر مرتبطة (مرادفات، جمل استخدام واقعية، وتعبيرات شائعة حول هذا المعنى).")
            } else {
                appendLine("ولّد $count عناصر جديدة وأصلية لمستوى ${level.code} (${level.titleAr}) في مجال: «$topicAr».")
            }
            appendLine(typeInstruction)
            if (avoidSnippet.isNotBlank()) {
                appendLine("تجنّب تكرار هذه الكلمات/العبارات الموجودة مسبقاً: $avoidSnippet")
            }
            appendLine("أعد النتيجة وفق مخطط JSON المحدد بدقة.")
        }

        val rawJson = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        check(rawJson.isNotBlank()) { "تعذّر توليد العناصر الآن، حاول مجدداً." }
        val json = JSONObject(rawJson)
        val arr = json.optJSONArray("items")
        val stamp = System.currentTimeMillis()
        return buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val term = obj.optString("term").trim()
                    val ar = obj.optString("arabicMeaning").trim()
                    if (term.isBlank() || ar.isBlank()) continue
                    val entryType = requestedType ?: LexiconEntryType.fromCode(obj.optString("entryType", "WORD"))
                    add(
                        LexiconEntry(
                            id = "ai_${language.code}_${stamp}_$i",
                            langCode = language.code,
                            level = level,
                            type = entryType,
                            categoryAr = obj.optString("categoryAr").ifBlank { searchQuery?.take(24) ?: topicAr },
                            term = term,
                            arabicMeaning = ar,
                            phoneticHint = obj.optString("phoneticHint").trim(),
                            exampleSentence = obj.optString("exampleSentence").trim(),
                            exampleArabic = obj.optString("exampleArabic").trim(),
                            isAiGenerated = true,
                        ),
                    )
                }
            }
        }
    }
}
