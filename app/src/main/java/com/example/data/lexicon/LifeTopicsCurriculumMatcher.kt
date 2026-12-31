package com.example.data.lexicon

import com.example.data.CurriculumUnitsData
import com.example.data.curriculum.GrammarReferenceData
import com.example.domain.model.CefrLevel

/**
 * Pulls genuinely matching vocabulary, dialogue sentences, and idioms from the built-in
 * A1–C2 curriculum (without touching MegaLexiconData to avoid any circular dependency)
 * so every Life Topic section starts with a richer offline count toward the 300-word goal.
 */
object LifeTopicsCurriculumMatcher {

    const val TOPIC_WORD_GOAL = 300

    private val cache = HashMap<String, List<LifeTopicItem>>()

    fun matchedItemsFor(langCode: String, topic: LifeTopicId): List<LifeTopicItem> {
        val key = "$langCode|${topic.id}"
        cache[key]?.let { return it }

        val keywords = keywordsFor(topic)
        val result = ArrayList<LifeTopicItem>()
        val seen = LifeTopicsData.itemsFor(langCode, topic).map { it.term.lowercase().trim() }.toMutableSet()

        fun addIfUnique(group: String, term: String, ar: String, phonetic: String, isSentence: Boolean) {
            val clean = term.trim()
            if (clean.isBlank() || ar.isBlank()) return
            if (seen.add(clean.lowercase())) {
                result += LifeTopicItem(group, clean, ar.trim(), phonetic.trim(), isSentence)
            }
        }

        if (keywords.isNotEmpty()) {
            CefrLevel.entries.forEach { level ->
                CurriculumUnitsData.unitsFor(langCode, level).forEach { unit ->
                    val haystack = "${unit.titleAr} ${unit.objectiveAr}"
                    if (keywords.any { kw -> haystack.contains(kw) }) {
                        unit.lessons.forEach { lesson ->
                            lesson.vocabulary.forEach { v ->
                                val isSent = v.term.split(Regex("\\s+")).size >= 4
                                addIfUnique(
                                    group = "من المنهج (${level.code}): ${unit.titleAr}",
                                    term = v.term,
                                    ar = v.arabicMeaning,
                                    phonetic = v.phoneticHint,
                                    isSentence = isSent,
                                )
                                if (v.exampleSentence.isNotBlank() && v.exampleArabic.isNotBlank()) {
                                    addIfUnique(
                                        group = "جمل من المنهج (${level.code})",
                                        term = v.exampleSentence,
                                        ar = v.exampleArabic,
                                        phonetic = "",
                                        isSentence = true,
                                    )
                                }
                            }
                            lesson.dialogueLines.forEach { (target, ar) ->
                                addIfUnique(
                                    group = "حوارات المنهج (${level.code})",
                                    term = target,
                                    ar = ar,
                                    phonetic = "",
                                    isSentence = true,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Also enrich Feelings/Personality & Daily Verbs with native idioms when appropriate
        if (topic == LifeTopicId.FEELINGS_PERSONALITY || topic == LifeTopicId.DAILY_VERBS) {
            GrammarReferenceData.idiomsFor(langCode).forEach { idiom ->
                addIfUnique(
                    group = "تعبيرات وأمثال أصيلة (${idiom.level.code})",
                    term = idiom.phrase,
                    ar = idiom.realMeaningAr,
                    phonetic = "حرفياً: ${idiom.literalMeaningAr}",
                    isSentence = true,
                )
            }
        }

        cache[key] = result
        return result
    }

    private fun keywordsFor(topic: LifeTopicId): List<String> = when (topic) {
        LifeTopicId.DOCTOR_BODY -> listOf("صحة", "طبيب", "مستشفى", "صيدل", "دواء", "جسم", "علاج")
        LifeTopicId.MARRIAGE_FAMILY -> listOf("أسرة", "عائلة", "زواج", "صداق", "تعارف", "مشاعر", "تواصل")
        LifeTopicId.NUMBERS_TIME -> listOf("رقم", "أرقام", "وقت", "ساعة", "موعد", "تاريخ", "يوم", "أسبوع")
        LifeTopicId.COLORS_ADJECTIVES -> listOf("وصف", "لون", "ألوان", "مقارن", "صفة", "صفات")
        LifeTopicId.DAILY_VERBS -> listOf("فعل", "أفعال", "روتين", "يومي", "عادات", "حياة")
        LifeTopicId.FEELINGS_PERSONALITY -> listOf("شعور", "مشاعر", "شخص", "رأي", "تعارف", "اجتماع", "تعبير")
        LifeTopicId.SCHOOL_EDUCATION -> listOf("دراس", "جامع", "مدرس", "تعليم", "أكاديم", "بحث", "قراء")
        LifeTopicId.CITY_PLACES -> listOf("مدين", "مكان", "أماكن", "اتجاه", "حكوم", "خدم", "سكن", "بنك")
        LifeTopicId.JOBS_EMERGENCY -> listOf("عمل", "وظيف", "مهن", "طوارئ", "مقابلة", "مراسلات")
        LifeTopicId.GAMES_HOBBIES -> listOf("هواي", "رياض", "لعب", "فراغ", "ثقاف", "فن")
        LifeTopicId.SHOPPING -> listOf("تسوق", "تسوّق", "سوق", "متجر", "سعر", "شراء", "ملابس", "مال")
        LifeTopicId.INTERVIEWS_WORK -> listOf("عمل", "مقابل", "وظيف", "مراسلات", "مهن", "شركة", "فاوض", "اقتصاد")
        LifeTopicId.ARCHITECTURE_STEELWORK -> listOf("هندس", "معمار", "حديد", "بناء", "مخطط", "مشروع", "عمل", "تخطيط", "مهن", "شركة")
        LifeTopicId.NATURE_WEATHER -> listOf("طقس", "بيئة", "طبيع", "مناخ", "حيوان", "فصل")
        LifeTopicId.HOME_TECH -> listOf("بيت", "منزل", "سكن", "تقني", "تكنولوج", "إنترنت", "حاسوب", "رقمي")
        LifeTopicId.TRAVEL_TRANSPORT -> listOf("سفر", "مطار", "رحلة", "مواصلات", "قطار", "فندق", "اتجاه")
        LifeTopicId.DINING_FOOD -> listOf("طعام", "مطعم", "قهوة", "مقهى", "طبخ", "وجبة", "مشروب")
    }
}
