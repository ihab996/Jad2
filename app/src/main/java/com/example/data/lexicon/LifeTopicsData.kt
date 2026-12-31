package com.example.data.lexicon

enum class LifeTopicId(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val aiTopicPromptAr: String,
    val linkedScenarioKey: String?,
) {
    DOCTOR_BODY(
        id = "doctor_body",
        titleAr = "عند الطبيب وأعضاء الجسم",
        subtitleAr = "أعضاء الجسم، الأعراض، وجمل العيادة والصيدلية",
        aiTopicPromptAr = "عند الطبيب وأسماء أعضاء الجسم والأعراض والأدوية",
        linkedScenarioKey = "doctor_pharmacy",
    ),
    MARRIAGE_FAMILY(
        id = "marriage_family",
        titleAr = "الحياة الزوجية والأسرة",
        subtitleAr = "أفراد الأسرة، التواصل اليومي، وعبارات المودّة",
        aiTopicPromptAr = "الحياة الزوجية والأسرة والتفاهم اليومي وتربية الأبناء",
        linkedScenarioKey = "marriage_family",
    ),
    NUMBERS_TIME(
        id = "numbers_time",
        titleAr = "الأرقام والوقت والتاريخ",
        subtitleAr = "الأعداد، الساعة، أيام الأسبوع، والمواعيد",
        aiTopicPromptAr = "الأرقام والحساب والوقت والتاريخ والمواعيد",
        linkedScenarioKey = null,
    ),
    COLORS_ADJECTIVES(
        id = "colors_adjectives",
        titleAr = "الألوان والأشكال والصفات",
        subtitleAr = "الألوان الأساسية، الأشكال، وأهم صفات الوصف اليومي",
        aiTopicPromptAr = "الألوان والأشكال الهندسية والصفات اليومية وأضدادها",
        linkedScenarioKey = null,
    ),
    DAILY_VERBS(
        id = "daily_verbs",
        titleAr = "الأفعال اليومية الأساسية",
        subtitleAr = "أكثر الأفعال استخداماً في المحادثة والكتابة اليومية",
        aiTopicPromptAr = "الأفعال اليومية الشائعة مع أمثلة عملية",
        linkedScenarioKey = null,
    ),
    FEELINGS_PERSONALITY(
        id = "feelings_personality",
        titleAr = "المشاعر والطباع الشخصية",
        subtitleAr = "أحاسيسك اليومية وصفات الأشخاص وأسلوب التعامل",
        aiTopicPromptAr = "المشاعر والانفعالات وصفات الشخصية باللغة اليومية",
        linkedScenarioKey = "social_networking",
    ),
    SCHOOL_EDUCATION(
        id = "school_education",
        titleAr = "الدراسة والمدرسة والجامعة",
        subtitleAr = "الفصل، الاختبارات، الكتب، والمصطلحات الجامعية",
        aiTopicPromptAr = "المدرسة والجامعة والدراسة والامتحانات والأبحاث",
        linkedScenarioKey = "study_university",
    ),
    CITY_PLACES(
        id = "city_places",
        titleAr = "المدينة والأماكن والخدمات",
        subtitleAr = "البنك، المستشفى، الحديقة، الشارع، والخدمات اليومية",
        aiTopicPromptAr = "الأماكن العامة والمدينة والمواصلات والخدمات الحكومية",
        linkedScenarioKey = "government_services",
    ),
    JOBS_EMERGENCY(
        id = "jobs_emergency",
        titleAr = "المهن والوظائف والطوارئ",
        subtitleAr = "أسماء المهن الأساسية وعبارات طلب النجدة والطوارئ",
        aiTopicPromptAr = "المهن والوظائف وحالات الطوارئ والسلامة",
        linkedScenarioKey = null,
    ),
    GAMES_HOBBIES(
        id = "games_hobbies",
        titleAr = "الألعاب والهوايات والرياضة",
        subtitleAr = "الألعاب، كرة القدم، الهوايات، وعبارات التحدّي",
        aiTopicPromptAr = "الألعاب الإلكترونية والشعبية والرياضة والهوايات",
        linkedScenarioKey = "games_hobbies",
    ),
    SHOPPING(
        id = "shopping",
        titleAr = "التسوّق والملابس والأسعار",
        subtitleAr = "المقاسات، الألوان، الدفع، والتفاوض في المتجر",
        aiTopicPromptAr = "التسوق والملابس والمقاسات والأسعار والتخفيضات",
        linkedScenarioKey = "shopping_transport",
    ),
    INTERVIEWS_WORK(
        id = "interviews_work",
        titleAr = "المقابلات والعمل",
        subtitleAr = "أسئلة المقابلة، الخبرات، السيرة، والرسائل الرسمية",
        aiTopicPromptAr = "المقابلات الوظيفية والعمل والمصطلحات المهنية",
        linkedScenarioKey = "work_interviews",
    ),
    ARCHITECTURE_STEELWORK(
        id = "architecture_steelwork",
        titleAr = "المعمار والحديد والهندسة",
        subtitleAr = "الحديد والتسليح، قراءة المخططات، الاستشارة، والتواصل بين المهندس والعامل",
        aiTopicPromptAr = "العمل الهندسي والمعماري، تسليح الحديد والخرسانة، قراءة المخططات الهندسية، الاستشارة المعمارية، وأوامر وتواصل المهندس مع العامل في موقع البناء",
        linkedScenarioKey = "architecture_site",
    ),
    NATURE_WEATHER(
        id = "nature_weather",
        titleAr = "الطبيعة والطقس والحيوانات",
        subtitleAr = "حالة الجو، التضاريس، النباتات، وأسماء الحيوانات",
        aiTopicPromptAr = "الطقس والفصول والطبيعة وأسماء الحيوانات",
        linkedScenarioKey = null,
    ),
    HOME_TECH(
        id = "home_tech",
        titleAr = "المنزل والتقنية والإنترنت",
        subtitleAr = "الغرف والأثاث، الهاتف، الحاسوب، ومصطلحات الإنترنت",
        aiTopicPromptAr = "المنزل والأثاث والتقنية والهواتف الذكية والإنترنت",
        linkedScenarioKey = null,
    ),
    TRAVEL_TRANSPORT(
        id = "travel_transport",
        titleAr = "السفر والمطار والمواصلات",
        subtitleAr = "الجواز، البوابة، التذاكر، والفندق والاتجاهات",
        aiTopicPromptAr = "السفر والمطار والفنادق والمواصلات والاتجاهات",
        linkedScenarioKey = "travel_airport",
    ),
    DINING_FOOD(
        id = "dining_food",
        titleAr = "الطعام والمطعم والمطبخ",
        subtitleAr = "الطلبات، الحساسية الغذائية، المذاق، ودفع الحساب",
        aiTopicPromptAr = "الطعام والمطاعم والوصفات وطلب الوجبات",
        linkedScenarioKey = "restaurant_hotel",
    ),
}

data class LifeTopicItem(
    val groupAr: String,
    val term: String,
    val arabicMeaning: String,
    val phoneticHint: String = "",
    val isSentence: Boolean = false,
)

object LifeTopicsData {

    fun itemsFor(langCode: String, topic: LifeTopicId): List<LifeTopicItem> {
        val base = when (langCode) {
            "en" -> LifeTopicsEn.topics[topic].orEmpty()
            "nl" -> LifeTopicsNl.topics[topic].orEmpty()
            "fr" -> LifeTopicsFr.topics[topic].orEmpty()
            "el" -> LifeTopicsEl.topics[topic].orEmpty()
            "de" -> LifeTopicsDe.topics[topic].orEmpty()
            "es" -> LifeTopicsEs.topics[topic].orEmpty()
            else -> LifeTopicsEn.topics[topic].orEmpty()
        }
        val extra = when (langCode) {
            "en" -> LifeTopicsExtraEn.topics[topic].orEmpty()
            "nl" -> LifeTopicsExtraNl.topics[topic].orEmpty()
            "fr" -> LifeTopicsExtraFr.topics[topic].orEmpty()
            "el" -> LifeTopicsExtraEl.topics[topic].orEmpty()
            "de" -> LifeTopicsExtraDe.topics[topic].orEmpty()
            "es" -> LifeTopicsExtraEs.topics[topic].orEmpty()
            else -> LifeTopicsExtraEn.topics[topic].orEmpty()
        }
        val extra2 = when (langCode) {
            "en" -> LifeTopicsExtra2En.topics[topic].orEmpty()
            "nl" -> LifeTopicsExtra2Nl.topics[topic].orEmpty()
            "fr" -> LifeTopicsExtra2Fr.topics[topic].orEmpty()
            "el" -> LifeTopicsExtra2El.topics[topic].orEmpty()
            "de" -> LifeTopicsExtra2De.topics[topic].orEmpty()
            "es" -> LifeTopicsExtra2Es.topics[topic].orEmpty()
            else -> LifeTopicsExtra2En.topics[topic].orEmpty()
        }
        val couplesExtra = if (topic == LifeTopicId.MARRIAGE_FAMILY) {
            MarriageCouplesPack.forLang(langCode)
        } else {
            emptyList()
        }
        val archSteelExtra = if (topic == LifeTopicId.ARCHITECTURE_STEELWORK) {
            LifeTopicsArchSteelPack.forLang(langCode) + LifeTopicsArchSteelDeep.forLang(langCode)
        } else {
            emptyList()
        }
        val affectionExtra = if (topic == LifeTopicId.MARRIAGE_FAMILY) {
            if (langCode == "el") MarriageGreekAffectionPack.items else MarriageAffectionAllA.forLang(langCode)
        } else {
            emptyList()
        }
        val boostExtra = LifeTopicsBoostEnNl.forLang(langCode, topic)
        val combined = base + extra + extra2 + couplesExtra + archSteelExtra + affectionExtra + boostExtra
        val seen = HashSet<String>(combined.size)
        return combined.filter { seen.add(it.term.trim().lowercase()) }
    }

    fun allItemsFor(langCode: String): List<Pair<LifeTopicId, LifeTopicItem>> =
        LifeTopicId.entries.flatMap { topic ->
            itemsFor(langCode, topic).map { topic to it }
        }

    fun countFor(langCode: String, topic: LifeTopicId): Int = itemsFor(langCode, topic).size

    internal fun w(group: String, term: String, ar: String, ph: String = "") =
        LifeTopicItem(group, term, ar, ph, isSentence = false)

    internal fun s(group: String, term: String, ar: String, ph: String = "") =
        LifeTopicItem(group, term, ar, ph, isSentence = true)
}
