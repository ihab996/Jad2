package com.example.data.lexicon

import com.example.data.CurriculumUnitsData
import com.example.data.curriculum.GrammarReferenceData
import com.example.domain.model.CefrLevel

enum class LexiconEntryType(val code: String, val titleAr: String, val pluralAr: String) {
    WORD("WORD", "كلمة", "كلمات"),
    SENTENCE("SENTENCE", "جملة", "جمل"),
    EXPRESSION("EXPRESSION", "تعبير", "تعبيرات"),
    ;

    companion object {
        fun fromCode(raw: String): LexiconEntryType = when (raw.uppercase().trim()) {
            "SENTENCE", "PHRASE_SENTENCE", "جملة" -> SENTENCE
            "EXPRESSION", "IDIOM", "PROVERB", "تعبير", "مثل" -> EXPRESSION
            else -> WORD
        }
    }
}

data class LexiconEntry(
    val id: String,
    val langCode: String,
    val level: CefrLevel,
    val type: LexiconEntryType,
    val categoryAr: String,
    val term: String,
    val arabicMeaning: String,
    val phoneticHint: String = "",
    val exampleSentence: String = "",
    val exampleArabic: String = "",
    val isAiGenerated: Boolean = false,
)

/**
 * Rich built-in lexicon aggregating:
 * - All vocabulary across all 5-stage curriculum units (A1–C2)
 * - All practical dialogue lines across all 72 units
 * - All grammar rule example sentences & native idioms/proverbs
 * - Curated high-frequency daily words, sentences, and expressions for all 6 languages
 *
 * Designed to pair seamlessly with [LexiconCacheStore] and Gemini AI on-demand expansion
 * so every language grows indefinitely with real, accurate, offline-cached entries.
 */
object MegaLexiconData {

    val lexiconTopicsAr: List<String> = listOf(
        "محادثة يومية",
        "العمل والمهنة",
        "المعمار والحديد وقراءة المخططات الهندسية",
        "السفر والمطارات",
        "الطب والصحة",
        "التكنولوجيا والبرمجة",
        "الاقتصاد والمال",
        "الأسرة والعلاقات",
        "الطعام والمطاعم",
        "الدراسة والجامعة",
        "التسوّق والمتاجر",
        "المشاعر والآراء",
        "القانون والمراسلات",
        "الرياضة واللياقة",
        "الطبيعة والطقس",
        "الثقافة والفن",
        "حالات الطوارئ",
    )

    private val cache = HashMap<String, List<LexiconEntry>>()

    fun allBuiltInFor(langCode: String): List<LexiconEntry> {
        cache[langCode]?.let { return it }
        val result = ArrayList<LexiconEntry>()
        val seen = HashSet<String>()

        fun addUnique(entry: LexiconEntry) {
            val cleanTerm = entry.term.trim()
            if (cleanTerm.isBlank()) return
            val key = "${entry.type.code}|${cleanTerm.lowercase()}"
            if (seen.add(key)) {
                result += entry
            }
        }

        // 1. All curriculum vocab + example sentences + dialogue lines across A1–C2
        CefrLevel.entries.forEach { level ->
            CurriculumUnitsData.unitsFor(langCode, level).forEach { unit ->
                unit.lessons.forEach { lesson ->
                    lesson.vocabulary.forEachIndexed { idx, vocab ->
                        val term = vocab.term.trim()
                        val wordCount = term.split(Regex("\\s+")).count { it.isNotBlank() }
                        val inferredType = when {
                            wordCount >= 4 -> LexiconEntryType.SENTENCE
                            wordCount >= 2 -> LexiconEntryType.EXPRESSION
                            else -> LexiconEntryType.WORD
                        }
                        addUnique(
                            LexiconEntry(
                                id = "cur_v_${langCode}_${lesson.id}_$idx",
                                langCode = langCode,
                                level = level,
                                type = inferredType,
                                categoryAr = unit.titleAr,
                                term = term,
                                arabicMeaning = vocab.arabicMeaning,
                                phoneticHint = vocab.phoneticHint,
                                exampleSentence = vocab.exampleSentence,
                                exampleArabic = vocab.exampleArabic,
                            ),
                        )
                        if (vocab.exampleSentence.isNotBlank() && vocab.exampleArabic.isNotBlank()) {
                            addUnique(
                                LexiconEntry(
                                    id = "cur_s_${langCode}_${lesson.id}_$idx",
                                    langCode = langCode,
                                    level = level,
                                    type = LexiconEntryType.SENTENCE,
                                    categoryAr = unit.titleAr,
                                    term = vocab.exampleSentence.trim(),
                                    arabicMeaning = vocab.exampleArabic.trim(),
                                ),
                            )
                        }
                    }

                    lesson.dialogueLines.forEachIndexed { idx, (target, arabic) ->
                        if (target.isNotBlank() && arabic.isNotBlank()) {
                            addUnique(
                                LexiconEntry(
                                    id = "cur_d_${langCode}_${lesson.id}_$idx",
                                    langCode = langCode,
                                    level = level,
                                    type = LexiconEntryType.SENTENCE,
                                    categoryAr = "حوار: ${unit.titleAr}",
                                    term = target.trim(),
                                    arabicMeaning = arabic.trim(),
                                ),
                            )
                        }
                    }
                }
            }
        }

        // 2. Native idioms & proverbs from GrammarReferenceData
        GrammarReferenceData.idiomsFor(langCode).forEach { idiom ->
            addUnique(
                LexiconEntry(
                    id = "idiom_${idiom.id}",
                    langCode = langCode,
                    level = idiom.level,
                    type = LexiconEntryType.EXPRESSION,
                    categoryAr = "تعبير ومثل أصيل",
                    term = idiom.phrase,
                    arabicMeaning = idiom.realMeaningAr,
                    phoneticHint = "المعنى الحرفي: ${idiom.literalMeaningAr}",
                    exampleSentence = idiom.exampleTarget,
                    exampleArabic = idiom.exampleArabic,
                ),
            )
        }

        // 3. Grammar rule example sentences
        GrammarReferenceData.rulesFor(langCode).forEach { rule ->
            if (rule.exampleTarget.isNotBlank() && rule.exampleArabic.isNotBlank()) {
                addUnique(
                    LexiconEntry(
                        id = "gram_${rule.id}",
                        langCode = langCode,
                        level = rule.level,
                        type = LexiconEntryType.SENTENCE,
                        categoryAr = "مثال نحوي: ${rule.titleAr}",
                        term = rule.exampleTarget,
                        arabicMeaning = rule.exampleArabic,
                    ),
                )
            }
        }

        // 4. All individual words & sentences across the 8 Life Topics sections
        LifeTopicsData.allItemsFor(langCode).forEachIndexed { idx, (topic, item) ->
            addUnique(
                LexiconEntry(
                    id = "life_${langCode}_${topic.id}_$idx",
                    langCode = langCode,
                    level = CefrLevel.A2,
                    type = if (item.isSentence) LexiconEntryType.SENTENCE else LexiconEntryType.WORD,
                    categoryAr = topic.titleAr,
                    term = item.term,
                    arabicMeaning = item.arabicMeaning,
                    phoneticHint = item.phoneticHint,
                ),
            )
        }

        // 5. Extra curated high-frequency everyday words, sentences & expressions
        curatedExtras(langCode).forEach(::addUnique)

        cache[langCode] = result
        return result
    }

    private fun e(
        lang: String,
        idSuffix: String,
        level: CefrLevel,
        type: LexiconEntryType,
        cat: String,
        term: String,
        ar: String,
        phonetic: String = "",
        ex: String = "",
        exAr: String = "",
    ) = LexiconEntry(
        id = "core_${lang}_$idSuffix",
        langCode = lang,
        level = level,
        type = type,
        categoryAr = cat,
        term = term,
        arabicMeaning = ar,
        phoneticHint = phonetic,
        exampleSentence = ex,
        exampleArabic = exAr,
    )

    private fun curatedExtras(lang: String): List<LexiconEntry> = when (lang) {
        "en" -> listOf(
            e(lang, "w1", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "appointment", "موعد", "أبوينت-منت", "I have a doctor's appointment.", "لدي موعد مع الطبيب."),
            e(lang, "w2", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "neighbor", "جار", "ني-بر", "My neighbor is very kind.", "جاري لطيف جداً."),
            e(lang, "w3", CefrLevel.A2, LexiconEntryType.WORD, "العمل", "deadline", "موعد نهائي", "ديد-لاين", "The deadline is Friday morning.", "الموعد النهائي صباح الجمعة."),
            e(lang, "w4", CefrLevel.A2, LexiconEntryType.WORD, "السفر", "luggage", "أمتعة السفر", "لا-غيدج", "Where can I pick up my luggage?", "أين أستلم أمتعتي؟"),
            e(lang, "w5", CefrLevel.B1, LexiconEntryType.WORD, "الصحة", "prescription", "وصفة طبية", "بري-سكريب-شن", "The pharmacy needs a prescription.", "تحتاج الصيدلية إلى وصفة طبية."),
            e(lang, "w6", CefrLevel.B1, LexiconEntryType.WORD, "المال", "budget", "ميزانية", "با-دجت", "We should stick to our monthly budget.", "علينا الالتزام بميزانيتنا الشهرية."),
            e(lang, "w7", CefrLevel.B2, LexiconEntryType.WORD, "التقنية", "reliable", "موثوق", "ري-لاي-أبل", "This service is fast and reliable.", "هذه الخدمة سريعة وموثوقة."),
            e(lang, "w8", CefrLevel.B2, LexiconEntryType.WORD, "القانون", "agreement", "اتفاقية", "أغري-منت", "Both parties signed the agreement.", "وقّع الطرفان الاتفاقية."),
            e(lang, "w9", CefrLevel.C1, LexiconEntryType.WORD, "الأعمال", "negotiate", "يفاوض", "ني-غو-شي-يت", "We need to negotiate better terms.", "نحتاج إلى التفاوض على شروط أفضل."),
            e(lang, "w10", CefrLevel.C2, LexiconEntryType.WORD, "الفكر", "nuance", "فارق دقيق", "نيو-آنس", "Every language has subtle nuances.", "لكل لغة فروق دقيقة في المعنى."),
            e(lang, "s1", CefrLevel.A1, LexiconEntryType.SENTENCE, "محادثة يومية", "Could you speak a little slower, please?", "هل يمكنك التحدث ببطء أكثر من فضلك؟"),
            e(lang, "s2", CefrLevel.A1, LexiconEntryType.SENTENCE, "الطعام", "Can I have the bill, please?", "هل أستطيع الحصول على الحساب من فضلك؟"),
            e(lang, "s3", CefrLevel.A2, LexiconEntryType.SENTENCE, "السفر", "Which platform does the train leave from?", "من أي رصيف يغادر القطار؟"),
            e(lang, "s4", CefrLevel.B1, LexiconEntryType.SENTENCE, "العمل", "I will get back to you as soon as possible.", "سأعود إليك بالرد في أقرب وقت ممكن."),
            e(lang, "s5", CefrLevel.B2, LexiconEntryType.SENTENCE, "المشاعر", "I genuinely appreciate your patience and support.", "أقدّر حقاً صبرك ودعمك."),
            e(lang, "s6", CefrLevel.C1, LexiconEntryType.SENTENCE, "الآراء", "To put it simply, we need a sustainable strategy.", "ببساطة، نحتاج إلى استراتيجية مستدامة."),
            e(lang, "x1", CefrLevel.A2, LexiconEntryType.EXPRESSION, "تعبير يومي", "No worries at all", "لا تقلق أبداً / على الرحب", "نو وريز آت أول"),
            e(lang, "x2", CefrLevel.B1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Call it a day", "ننهي العمل لهذا اليوم", "كول إت أ دي", "Let's call it a day and continue tomorrow.", "لنكتفِ بهذا اليوم ونكمل غداً."),
            e(lang, "x3", CefrLevel.B1, LexiconEntryType.EXPRESSION, "تعبير يومي", "By the way", "بالمناسبة", "باي ذا واي"),
            e(lang, "x4", CefrLevel.B2, LexiconEntryType.EXPRESSION, "تعبير عملي", "On the same page", "متفقان على نفس الرؤية", "أون ذا سيم بيج"),
            e(lang, "x5", CefrLevel.C1, LexiconEntryType.EXPRESSION, "تعبير بليغ", "Cut to the chase", "ادخل في صلب الموضوع", "كات تو ذا تشيس"),
            e(lang, "x6", CefrLevel.C1, LexiconEntryType.EXPRESSION, "تعبير بليغ", "Keep me posted", "أبقني على اطّلاع", "كيب مي بوستد"),
        )

        "nl" -> listOf(
            e(lang, "w1", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "afspraak", "موعد", "أف-سبراك", "Ik heb een afspraak bij de huisarts.", "لدي موعد عند الطبيب العام."),
            e(lang, "w2", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "fiets", "دراجة هوائية", "فيتس", "Ik ga op de fiets naar werk.", "أذهب إلى العمل بالدراجة."),
            e(lang, "w3", CefrLevel.A2, LexiconEntryType.WORD, "السفر", "station", "محطة قطار", "ستا-شون", "Het station is dichtbij.", "المحطة قريبة."),
            e(lang, "w4", CefrLevel.A2, LexiconEntryType.WORD, "العمل", "vergadering", "اجتماع", "فير-خا-ديرينغ", "De vergadering begint om tien uur.", "يبدأ الاجتماع الساعة العاشرة."),
            e(lang, "w5", CefrLevel.B1, LexiconEntryType.WORD, "الصحة", "recept", "وصفة طبية / وصفة طعام", "ري-سيبت", "De apotheek vraagt om een recept.", "تطلب الصيدلية وصفة طبية."),
            e(lang, "w6", CefrLevel.B2, LexiconEntryType.WORD, "المال", "begroting", "ميزانية", "بي-خرو-تينغ", "De begroting is goedgekeurd.", "تمت الموافقة على الميزانية."),
            e(lang, "s1", CefrLevel.A1, LexiconEntryType.SENTENCE, "محادثة يومية", "Kunt u iets langzamer praten, alstublieft?", "هل يمكنك التحدث ببطء أكثر من فضلك؟"),
            e(lang, "s2", CefrLevel.A1, LexiconEntryType.SENTENCE, "الطعام", "Mag ik de rekening, alstublieft?", "هل يمكنني الحصول على الحساب من فضلك؟"),
            e(lang, "s3", CefrLevel.A2, LexiconEntryType.SENTENCE, "السفر", "Van welk spoor vertrekt de trein?", "من أي رصيف يغادر القطار؟"),
            e(lang, "s4", CefrLevel.B1, LexiconEntryType.SENTENCE, "العمل", "Ik kom zo snel mogelijk bij u terug.", "سأعود إليك بالرد في أقرب وقت ممكن."),
            e(lang, "s5", CefrLevel.B2, LexiconEntryType.SENTENCE, "المشاعر", "Ik waardeer uw geduld en hulp enorm.", "أقدّر صبرك ومساعدتك كثيراً."),
            e(lang, "x1", CefrLevel.A1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Geen probleem!", "لا مشكلة على الإطلاق!", "خين برو-بليم"),
            e(lang, "x2", CefrLevel.A2, LexiconEntryType.EXPRESSION, "تعبير يومي", "Eet smakelijk!", "بالهناء والشفاء!", "إيت سما-كيليك"),
            e(lang, "x3", CefrLevel.B1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Trouwens", "بالمناسبة", "تراو-ينس"),
            e(lang, "x4", CefrLevel.B2, LexiconEntryType.EXPRESSION, "تعبير عملي", "Op dezelfde lijn zitten", "متفقان في الرأي والمنهج"),
            e(lang, "x5", CefrLevel.C1, LexiconEntryType.EXPRESSION, "تعبير أصيل", "Ter zake komen", "ادخل في صلب الموضوع"),
        )

        "fr" -> listOf(
            e(lang, "w1", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "rendez-vous", "موعد", "رون-دي-فو", "J'ai un rendez-vous à midi.", "لدي موعد عند الظهر."),
            e(lang, "w2", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "voisin", "جار", "فوا-زان", "Mon voisin est très gentil.", "جاري لطيف جداً."),
            e(lang, "w3", CefrLevel.A2, LexiconEntryType.WORD, "السفر", "valise", "حقيبة سفر", "فا-ليز", "Où est ma valise ?", "أين حقيبة سفري؟"),
            e(lang, "w4", CefrLevel.A2, LexiconEntryType.WORD, "العمل", "réunion", "اجتماع", "ري-يو-نيون", "La réunion commence bientôt.", "الاجتماع يبدأ قريباً."),
            e(lang, "w5", CefrLevel.B1, LexiconEntryType.WORD, "الصحة", "ordonnance", "وصفة طبية", "أور-دو-نونس", "Voici mon ordonnance.", "هذه وصفتي الطبية."),
            e(lang, "w6", CefrLevel.B2, LexiconEntryType.WORD, "المال", "budget", "ميزانية", "بود-جيه", "Respectons le budget mensuel.", "لنحترم الميزانية الشهرية."),
            e(lang, "s1", CefrLevel.A1, LexiconEntryType.SENTENCE, "محادثة يومية", "Pouvez-vous parler plus lentement, s'il vous plaît ?", "هل يمكنك التحدث ببطء أكثر من فضلك؟"),
            e(lang, "s2", CefrLevel.A1, LexiconEntryType.SENTENCE, "الطعام", "L'addition, s'il vous plaît.", "الحساب من فضلك."),
            e(lang, "s3", CefrLevel.A2, LexiconEntryType.SENTENCE, "السفر", "De quel quai part le train ?", "من أي رصيف يغادر القطار؟"),
            e(lang, "s4", CefrLevel.B1, LexiconEntryType.SENTENCE, "العمل", "Je reviens vers vous dès que possible.", "سأعود إليك في أقرب وقت ممكن."),
            e(lang, "s5", CefrLevel.B2, LexiconEntryType.SENTENCE, "المشاعر", "J'apprécie vraiment votre patience.", "أقدّر صبرك حقاً."),
            e(lang, "x1", CefrLevel.A1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Pas de souci !", "لا تقلق / لا مشكلة!", "با دو سو-سي"),
            e(lang, "x2", CefrLevel.A2, LexiconEntryType.EXPRESSION, "تعبير يومي", "Bon appétit !", "شهية طيبة!", "بون أ-بي-تي"),
            e(lang, "x3", CefrLevel.B1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Au fait", "بالمناسبة", "أو في"),
            e(lang, "x4", CefrLevel.B2, LexiconEntryType.EXPRESSION, "تعبير عملي", "Être sur la même longueur d'onde", "التوافق التام في الفهم"),
            e(lang, "x5", CefrLevel.C1, LexiconEntryType.EXPRESSION, "تعبير أصيل", "Aller droit au but", "الدخول مباشرة في صلب الموضوع"),
        )

        "el" -> listOf(
            e(lang, "w1", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "ραντεβού", "موعد", "ران-دي-فو", "Έχω ένα ραντεβού σήμερα.", "لدي موعد اليوم."),
            e(lang, "w2", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "γείτονας", "جار", "يي-تو-ناس", "Ο γείτονάς μου είναι ευγενικός.", "جاري مهذّب."),
            e(lang, "w3", CefrLevel.A2, LexiconEntryType.WORD, "السفر", "βαλίτσα", "حقيبة سفر", "فا-لي-تسا", "Πού είναι η βαλίτσα μου;", "أين حقيبتي؟"),
            e(lang, "w4", CefrLevel.A2, LexiconEntryType.WORD, "العمل", "συνάντηση", "اجتماع / لقاء", "سي-نان-دي-سي", "Η συνάντηση αρχίζει στις δέκα.", "يبدأ الاجتماع الساعة العاشرة."),
            e(lang, "w5", CefrLevel.B1, LexiconEntryType.WORD, "الصحة", "συνταγή", "وصفة طبية", "سين-تا-يي", "Χρειάζομαι συνταγή γιατρού.", "أحتاج وصفة طبيب."),
            e(lang, "s1", CefrLevel.A1, LexiconEntryType.SENTENCE, "محادثة يومية", "Μπορείτε να μιλάτε πιο αργά, παρακαλώ;", "هل يمكنك التحدث ببطء أكثر من فضلك؟"),
            e(lang, "s2", CefrLevel.A1, LexiconEntryType.SENTENCE, "الطعام", "Τον λογαριασμό, παρακαλώ.", "الحساب من فضلك."),
            e(lang, "s3", CefrLevel.A2, LexiconEntryType.SENTENCE, "السفر", "Από ποια πλατφόρμα φεύγει το τρένο;", "من أي رصيف يغادر القطار؟"),
            e(lang, "s4", CefrLevel.B1, LexiconEntryType.SENTENCE, "العمل", "Θα σας απαντήσω το συντομότερο δυνατό.", "سأرد عليك في أقرب وقت ممكن."),
            e(lang, "x1", CefrLevel.A1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Κανένα πρόβλημα!", "لا توجد مشكلة!", "كا-ني-نا برو-فلي-ما"),
            e(lang, "x2", CefrLevel.A2, LexiconEntryType.EXPRESSION, "تعبير يومي", "Καλή όρεξη!", "شهية طيبة!", "كا-لي أو-ريك-سي"),
            e(lang, "x3", CefrLevel.B1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Παρεμπιπτόντως", "بالمناسبة", "با-ريم-بيب-تون-دوس"),
            e(lang, "x4", CefrLevel.B2, LexiconEntryType.EXPRESSION, "تعبير أصيل", "Μπαίνω κατευθείαν στο θέμα", "أدخل مباشرة في صلب الموضوع"),
        )

        "de" -> listOf(
            e(lang, "w1", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "Termin", "موعد", "تير-مين", "Ich habe morgen einen Termin.", "لدي موعد غداً."),
            e(lang, "w2", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "Nachbar", "جار", "ناخ-بار", "Mein Nachbar ist sehr freundlich.", "جاري ودود جداً."),
            e(lang, "w3", CefrLevel.A2, LexiconEntryType.WORD, "السفر", "Gepäck", "أمتعة السفر", "غي-بيك", "Wo kann ich mein Gepäck abholen?", "أين أستلم أمتعتي؟"),
            e(lang, "w4", CefrLevel.A2, LexiconEntryType.WORD, "العمل", "Besprechung", "اجتماع", "بي-شبري-خونغ", "Die Besprechung beginnt um neun Uhr.", "يبدأ الاجتماع الساعة التاسعة."),
            e(lang, "w5", CefrLevel.B1, LexiconEntryType.WORD, "الصحة", "Rezept", "وصفة طبية", "ري-تسيبت", "Haben Sie ein Rezept vom Arzt?", "هل معك وصفة من الطبيب؟"),
            e(lang, "w6", CefrLevel.B2, LexiconEntryType.WORD, "المال", "Haushalt", "ميزانية", "هاوس-هالت", "Wir müssen den Haushalt planen.", "علينا تخطيط الميزانية."),
            e(lang, "s1", CefrLevel.A1, LexiconEntryType.SENTENCE, "محادثة يومية", "Könnten Sie bitte etwas langsamer sprechen?", "هل يمكنك التحدث ببطء أكثر من فضلك؟"),
            e(lang, "s2", CefrLevel.A1, LexiconEntryType.SENTENCE, "الطعام", "Die Rechnung, bitte.", "الحساب من فضلك."),
            e(lang, "s3", CefrLevel.A2, LexiconEntryType.SENTENCE, "السفر", "Von welchem Gleis fährt der Zug ab?", "من أي رصيف يغادر القطار؟"),
            e(lang, "s4", CefrLevel.B1, LexiconEntryType.SENTENCE, "العمل", "Ich melde mich so schnell wie möglich bei Ihnen.", "سأتواصل معك في أقرب وقت ممكن."),
            e(lang, "s5", CefrLevel.B2, LexiconEntryType.SENTENCE, "المشاعر", "Ich schätze Ihre Geduld und Unterstützung sehr.", "أقدّر صبرك ودعمك كثيراً."),
            e(lang, "x1", CefrLevel.A1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Kein Problem!", "لا مشكلة!", "كاين برو-بليم"),
            e(lang, "x2", CefrLevel.A2, LexiconEntryType.EXPRESSION, "تعبير يومي", "Guten Appetit!", "بالهناء والشفاء!", "غو-تن أ-بي-تيت"),
            e(lang, "x3", CefrLevel.B1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Übrigens", "بالمناسبة", "أو-بري-غنس"),
            e(lang, "x4", CefrLevel.B2, LexiconEntryType.EXPRESSION, "تعبير عملي", "Auf derselben Wellenlänge sein", "على نفس الموجة / متفقان في الفهم"),
            e(lang, "x5", CefrLevel.C1, LexiconEntryType.EXPRESSION, "تعبير أصيل", "Auf den Punkt kommen", "الوصول مباشرة إلى لبّ الموضوع"),
        )

        "es" -> listOf(
            e(lang, "w1", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "cita", "موعد", "سي-تا", "Tengo una cita con el médico.", "لدي موعد مع الطبيب."),
            e(lang, "w2", CefrLevel.A1, LexiconEntryType.WORD, "أساسيات", "vecino", "جار", "بي-سي-نو", "Mi vecino es muy amable.", "جاري لطيف جداً."),
            e(lang, "w3", CefrLevel.A2, LexiconEntryType.WORD, "السفر", "equipaje", "أمتعة السفر", "إي-كي-با-خي", "¿Dónde recojo mi equipaje?", "أين أستلم أمتعتي؟"),
            e(lang, "w4", CefrLevel.A2, LexiconEntryType.WORD, "العمل", "reunión", "اجتماع", "ري-أو-نيون", "La reunión empieza a las diez.", "يبدأ الاجتماع الساعة العاشرة."),
            e(lang, "w5", CefrLevel.B1, LexiconEntryType.WORD, "الصحة", "receta", "وصفة طبية", "ري-سي-تا", "La farmacia pide una receta.", "تطلب الصيدلية وصفة طبية."),
            e(lang, "w6", CefrLevel.B2, LexiconEntryType.WORD, "المال", "presupuesto", "ميزانية", "بري-سو-بويستو", "Debemos seguir el presupuesto.", "يجب أن نلتزم بالميزانية."),
            e(lang, "s1", CefrLevel.A1, LexiconEntryType.SENTENCE, "محادثة يومية", "¿Puede hablar un poco más despacio, por favor?", "هل يمكنك التحدث ببطء أكثر من فضلك؟"),
            e(lang, "s2", CefrLevel.A1, LexiconEntryType.SENTENCE, "الطعام", "La cuenta, por favor.", "الحساب من فضلك."),
            e(lang, "s3", CefrLevel.A2, LexiconEntryType.SENTENCE, "السفر", "¿De qué andén sale el tren?", "من أي رصيف يغادر القطار؟"),
            e(lang, "s4", CefrLevel.B1, LexiconEntryType.SENTENCE, "العمل", "Me pondré en contacto con usted lo antes posible.", "سأتواصل معك في أقرب وقت ممكن."),
            e(lang, "s5", CefrLevel.B2, LexiconEntryType.SENTENCE, "المشاعر", "Agradezco sinceramente tu paciencia y apoyo.", "أقدّر صبرك ودعمك بصدق."),
            e(lang, "x1", CefrLevel.A1, LexiconEntryType.EXPRESSION, "تعبير يومي", "¡No hay problema!", "لا مشكلة على الإطلاق!", "نو آي برو-بلي-ما"),
            e(lang, "x2", CefrLevel.A2, LexiconEntryType.EXPRESSION, "تعبير يومي", "¡Buen provecho!", "بالهناء والشفاء!", "بوين برو-بي-تشو"),
            e(lang, "x3", CefrLevel.B1, LexiconEntryType.EXPRESSION, "تعبير يومي", "Por cierto", "بالمناسبة", "بور سيير-تو"),
            e(lang, "x4", CefrLevel.B2, LexiconEntryType.EXPRESSION, "تعبير عملي", "Estar en la misma sintonía", "متفقان على نفس الرؤية"),
            e(lang, "x5", CefrLevel.C1, LexiconEntryType.EXPRESSION, "تعبير أصيل", "Ir al grano", "الدخول مباشرة في صلب الموضوع"),
        )

        else -> emptyList()
    }
}
