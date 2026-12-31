package com.example.domain.model

import androidx.compose.runtime.Immutable

enum class CefrLevel(
    val code: String,
    val titleAr: String,
    val subtitleAr: String,
    val requiredXpHint: Int,
) {
    A1("A1", "مبتدئ", "الأساسيات والتحيات والتعريف بالنفس", 0),
    A2("A2", "مبتدئ متقدم", "المواقف اليومية والروتين والمقارنات", 200),
    B1("B1", "متوسط", "السفر والعمل وسرد التجارب والآراء", 500),
    B2("B2", "فوق المتوسط", "النقاشات المتقدمة والحوار المهني", 900),
    C1("C1", "متقدم", "الطلاقة الأكاديمية والتعابير الدقيقة", 1400),
    C2("C2", "إتقان", "الفهم الكامل والإتقان بمستوى أهل اللغة", 2000);

    companion object {
        fun fromCode(raw: String): CefrLevel =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: A1
    }
}

enum class LanguageSkill(
    val key: String,
    val titleAr: String,
    val descriptionAr: String,
) {
    VOCABULARY("vocabulary", "المفردات", "بناء حصيلة كلمات يومية ومتقدمة"),
    GRAMMAR("grammar", "القواعد", "فهم التراكيب النحوية بشرح عربي مبسّط"),
    LISTENING("listening", "الاستماع", "تمييز الأصوات وفهم الحوارات بسرعة طبيعية"),
    SPEAKING("speaking", "التحدث والنطق", "تدريب النطق وتصحيح المخارج بالذكاء الاصطناعي"),
    WRITING("writing", "الكتابة", "صياغة الجمل والرسائل وتصحيح الأخطاء"),
    CONVERSATION("conversation", "المحادثة", "حوارات تفاعلية مع إيهاب ووئام"),
    READING("reading", "القراءة", "قراءة نصوص متدرجة واستيعاب المعنى"),
    TRANSLATION("translation", "الترجمة", "الربط الذكي بين العربية واللغة المستهدفة");

    companion object {
        fun fromKey(raw: String): LanguageSkill =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: VOCABULARY
    }
}

enum class TutorId(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val roleTitleAr: String,
    val roleDescriptionAr: String,
    val specialtyTagsAr: List<String>,
    val voicePitch: Float,
    val voiceRate: Float,
) {
    IHAB(
        id = "ihab",
        nameAr = "إيهاب",
        nameEn = "IHAB",
        roleTitleAr = "المعلم الذكي للقواعد والمفردات",
        roleDescriptionAr = "يشرح القواعد والمفردات بالعربية بدقة، ويصحح الأخطاء النحوية والإملائية مع ذكر السبب، ويدرّبك على المحادثة المنظمة.",
        specialtyTagsAr = listOf("القواعد", "المفردات", "تصحيح الأخطاء", "الكتابة"),
        voicePitch = 0.88f,
        voiceRate = 0.95f,
    ),
    WEAM(
        id = "weam",
        nameAr = "وئام",
        nameEn = "WEAM",
        roleTitleAr = "المعلمة الذكية للنطق والاستماع",
        roleDescriptionAr = "تساعدك في النطق الصحيح والاستماع الفعّال، وتقود المحادثات والتدريبات اليومية بلطف وطلاقة وتقييم صوتي فوري.",
        specialtyTagsAr = listOf("النطق", "الاستماع", "المحادثة اليومية", "التكرار الصوتي"),
        voicePitch = 1.12f,
        voiceRate = 0.90f,
    );

    companion object {
        fun fromId(raw: String): TutorId =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: IHAB
    }
}

enum class TutorMode(
    val key: String,
    val titleAr: String,
    val defaultTutor: TutorId,
) {
    TUTOR_CHAT("tutor_chat", "محادثة حرة", TutorId.IHAB),
    GRAMMAR("grammar", "شرح وتصحيح قواعد", TutorId.IHAB),
    PRONUNCIATION("pronunciation", "اختبار النطق", TutorId.WEAM),
    LISTENING("listening", "تدريب استماع", TutorId.WEAM),
    SCENARIO("scenario", "موقف واقعي", TutorId.WEAM),
    WEAKNESS_DRILL("weakness_drill", "تدريب نقاط الضعف", TutorId.IHAB);

    companion object {
        fun fromKey(raw: String): TutorMode =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: TUTOR_CHAT
    }
}

/**
 * Extensible language definition — new languages (e.g., it, tr, pt) can be registered
 * remotely from Firestore `curriculumLanguages` or added via data without refactoring UI.
 */
@Immutable
data class LanguageDefinition(
    val code: String,
    val nameAr: String,
    val nativeName: String,
    val flagEmoji: String,
    val localeTag: String,
    val accentHex: String = "#0D7A47",
    val enabled: Boolean = true,
    val sortOrder: Int = 0,
    val isRemoteExtension: Boolean = false,
)

@Immutable
data class VocabItem(
    val term: String,
    val arabicMeaning: String,
    val phoneticHint: String,
    val exampleSentence: String,
    val exampleArabic: String,
)

@Immutable
data class QuizQuestion(
    val id: String,
    val skill: LanguageSkill,
    val promptAr: String,
    val targetPhrase: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanationAr: String,
)

@Immutable
data class Lesson(
    val id: String,
    val titleAr: String,
    val summaryAr: String,
    val skill: LanguageSkill,
    val xpReward: Int = 25,
    val coinsReward: Int = 10,
    val grammarExplanationAr: String,
    val vocabulary: List<VocabItem>,
    val pronunciationTarget: String,
    val pronunciationTipAr: String,
    val listeningPhrase: String,
    val dialogueLines: List<Pair<String, String>>, // (target language line, Arabic translation)
    val quiz: List<QuizQuestion>,
    val aiGenerated: Boolean = false,
    val culturalTipAr: String = "",
    val isUnitExam: Boolean = false,
)

@Immutable
data class CurriculumUnit(
    val id: String,
    val languageCode: String,
    val level: CefrLevel,
    val orderIndex: Int,
    val titleAr: String,
    val objectiveAr: String,
    val lessons: List<Lesson>,
    val hasUnitQuiz: Boolean = true,
)

@Immutable
data class DailyScenario(
    val key: String,
    val titleAr: String,
    val subtitleAr: String,
    val suggestedTutor: TutorId,
    val difficultyRange: String,
    val rolePlayGoalAr: String,
    val starterPhrasesByLang: Map<String, String>,
)

@Immutable
data class BadgeDefinition(
    val key: String,
    val titleAr: String,
    val descriptionAr: String,
    val xpThreshold: Int = 0,
)
