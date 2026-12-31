package com.example.data.lexicon

import com.example.data.lexicon.LifeTopicsData.s
import com.example.data.lexicon.LifeTopicsData.w

/**
 * Wholesome marital affection, home calm, comfort, consent, love, and daily
 * couple communication phrases matching the Greek pack for EN, NL, and FR.
 * (DE and ES live in [MarriageAffectionAllB]; EL lives in [MarriageGreekAffectionPack].)
 */
internal object MarriageAffectionAllA {

    private const val G_HOME = "أجواء المنزل والهدوء"
    private const val G_AFFECTION = "الحنان والعناق والقرب"
    private const val G_COMFORT = "الاطمئنان والاحترام والموافقة"
    private const val G_LOVE = "مشاعر الحب والتقدير"
    private const val G_DAILY = "التفاهم اليومي بين الزوجين"

    fun forLang(langCode: String): List<LifeTopicItem> = when (langCode) {
        "en" -> en
        "nl" -> nl
        "fr" -> fr
        "de" -> MarriageAffectionAllB.de
        "es" -> MarriageAffectionAllB.es
        else -> emptyList()
    }

    private val en = listOf(
        // أجواء المنزل والهدوء
        w(G_HOME, "Bedroom", "غرفة النوم", "بيد-روم"),
        w(G_HOME, "Bed sheets", "ملاءات السرير", "بيد شيتس"),
        w(G_HOME, "Together", "معاً", "توغيذر"),
        s(G_HOME, "Close the door.", "أغلق الباب.", "كلوز ذا دور"),
        s(G_HOME, "Turn off the light.", "أطفئ النور.", "تيرن أوف ذا لايت"),
        s(G_HOME, "Keep the dim lamp on.", "اترك الإضاءة الخافتة مفتوحة.", "كيب ذا ديم لامب أون"),
        s(G_HOME, "Draw the curtains.", "اسدل الستائر.", "درو ذا كيرتنز"),
        s(G_HOME, "Light some candles.", "أشعل الشموع.", "لايت صم كاندلز"),
        s(G_HOME, "Play some relaxing music.", "شغّل موسيقى هادئة.", "بلاي صم ريلاكسينغ ميوزيك"),
        s(G_HOME, "Let's put our phones on silent.", "لنضع هواتفنا على الصامت."),
        s(G_HOME, "We are alone at home.", "نحن وحدنا في المنزل."),
        s(G_HOME, "Let's go to the bedroom.", "لنذهب إلى غرفة النوم."),
        s(G_HOME, "Come under the blanket.", "تعال تحت الغطاء."),
        s(G_HOME, "Your hands are cold, let me warm them.", "يداك باردتان، دعني أدفئهما."),
        s(G_HOME, "Give me a back massage.", "دلّك ظهري."),
        s(G_HOME, "Bring the massage oil.", "أحضر زيت التدليك."),
        s(G_HOME, "The water is too hot, make it cooler.", "الماء ساخن جداً، اجعله أبرد."),
        s(G_HOME, "Put on your bathrobe.", "ارتدِ رداء الاستحمام."),

        // الحنان والعناق والقرب
        s(G_AFFECTION, "Hold me tighter.", "عانقني بقوة أكبر."),
        s(G_AFFECTION, "Hug me from behind.", "عانقني من الخلف."),
        s(G_AFFECTION, "Keep me close to you.", "أبقني قريباً منك."),
        s(G_AFFECTION, "Lie down next to me.", "استلقِ بجانبي."),
        s(G_AFFECTION, "Look into my eyes.", "انظر في عينيّ."),
        s(G_AFFECTION, "Whisper in my ear.", "اهمس في أذني."),
        s(G_AFFECTION, "Hold my hands.", "أمسك يديّ."),
        s(G_AFFECTION, "Kiss my forehead.", "قبّل جبهتي."),
        s(G_AFFECTION, "Kiss my cheeks.", "قبّل خديّ."),
        s(G_AFFECTION, "Play with my hair.", "داعب شعري."),
        s(G_AFFECTION, "Rest your head on my chest.", "أسند رأسك إلى صدري."),
        s(G_AFFECTION, "I can hear your heartbeat.", "أسمع دقات قلبك."),
        s(G_AFFECTION, "I want to hold you all night.", "أريد أن أحتضنك طوال الليل."),
        s(G_AFFECTION, "Do you want to fall asleep hugging?", "هل تريدين أن ننام متعانقين؟"),
        s(G_AFFECTION, "Good morning, my love.", "صباح الخير يا حبيبتي."),
        s(G_AFFECTION, "Good night, my life. Sweet dreams.", "تصبح على خير يا حياتي. أحلاماً سعيدة."),

        // الاطمئنان والاحترام والموافقة
        s(G_COMFORT, "Are you ready?", "هل أنتِ مستعدة؟"),
        s(G_COMFORT, "Do you feel comfortable?", "هل تشعرين بالارتياح؟"),
        s(G_COMFORT, "Take a deep breath and relax.", "خذ نفساً عميقاً واسترخِ."),
        s(G_COMFORT, "Take your time, there is no pressure.", "خذي وقتكِ، لا يوجد أي ضغط."),
        s(G_COMFORT, "How are you feeling right now?", "كيف تشعرين الآن؟"),
        s(G_COMFORT, "Let's take a break and drink some water.", "لنأخذ استراحة ونشرب بعض الماء."),
        s(G_COMFORT, "Not tonight, I'm tired.", "ليس الليلة، أنا متعبة."),
        s(G_COMFORT, "I'm on my period.", "لديّ الدورة الشهرية."),
        s(G_COMFORT, "I completely respect that.", "أحترم ذلك تماماً."),
        s(G_COMFORT, "Can we just cuddle tonight?", "هل يمكننا الاكتفاء بالعناق الليلة؟"),
        s(G_COMFORT, "Of course, come here.", "بالطبع، تعال إلى هنا."),
        s(G_COMFORT, "I trust you completely and feel safe with you.", "أثق بك تماماً وأشعر بالأمان معك."),
        s(G_COMFORT, "I am here for you whenever you are ready.", "أنا هنا من أجلك متى ما كنتِ مستعدة."),

        // مشاعر الحب والتقدير
        s(G_LOVE, "You smell wonderful.", "رائحتكِ رائعة."),
        s(G_LOVE, "You are wearing my favorite perfume.", "تضعين عطري المفضل."),
        s(G_LOVE, "You make me feel special.", "تجعلينني أشعر أنني مميز."),
        s(G_LOVE, "I am so happy with you.", "أنا سعيد جداً معكِ."),
        s(G_LOVE, "Thank you for being you.", "شكراً لأنكِ أنتِ."),
        s(G_LOVE, "You are so gentle and tender.", "أنتِ حنونة جداً ولطيفة."),
        s(G_LOVE, "You are my safe haven.", "أنتِ ملاذي الآمن."),
        s(G_LOVE, "You calm me down.", "أنتِ تهدّئينني."),
        s(G_LOVE, "I think about you all day.", "أفكر فيكِ طوال اليوم."),
        s(G_LOVE, "I can't wait to come home to you.", "أتوق للعودة إلى المنزل إليكِ."),
        s(G_LOVE, "I already miss you.", "أشتاق إليكِ بالفعل."),
        s(G_LOVE, "Tonight belongs just to the two of us.", "الليلة لنا وحدنا."),
        s(G_LOVE, "You are one of a kind.", "أنتِ فريدة في العالم."),
        s(G_LOVE, "Every moment with you is a gift.", "كل لحظة معكِ هدية."),
        s(G_LOVE, "I wouldn't trade you for anything.", "لا أستبدلكِ بأي شيء."),

        // التفاهم اليومي بين الزوجين
        s(G_DAILY, "How was your day today?", "كيف كان يومك اليوم؟"),
        s(G_DAILY, "Leave all the worries outside.", "اترك المشاكل والهموم في الخارج."),
        s(G_DAILY, "Can I ask you something honestly?", "هل يمكنني أن أسألكِ سؤالاً بصراحة؟"),
        s(G_DAILY, "What would you like us to do next time?", "ماذا تحبين أن نفعل في المرة القادمة؟"),
        s(G_DAILY, "Was there anything you didn't like?", "هل كان هناك شيء لم يعجبكِ؟"),
        s(G_DAILY, "Everything was perfect.", "كل شيء كان مثالياً."),
        s(G_DAILY, "Keep our secret between us.", "احتفظ بسرّنا بيننا."),
        s(G_DAILY, "I booked a room just for the two of us.", "حجزت غرفة لنا وحدنا."),
        s(G_DAILY, "Let's plan a quiet weekend together.", "لنقضِ عطلة نهاية أسبوع هادئة معاً."),
        s(G_DAILY, "I brought you strawberries and chocolate.", "أحضرت لكِ فراولة وشوكولاتة."),
        s(G_DAILY, "Let's make breakfast together.", "لنحضّر الفطور معاً."),
        s(G_DAILY, "I love seeing you smile.", "أريد أن أراكِ تبتسمين دائماً."),
    )

    private val nl = listOf(
        // أجواء المنزل والهدوء
        w(G_HOME, "Slaapkamer", "غرفة النوم", "سلاب-كامر"),
        w(G_HOME, "Lakens", "ملاءات السرير", "لاكِنز"),
        w(G_HOME, "Samen", "معاً", "سامِن"),
        s(G_HOME, "Doe de deur dicht.", "أغلق الباب."),
        s(G_HOME, "Doe het licht uit.", "أطفئ النور."),
        s(G_HOME, "Laat het kleine lampje aan.", "اترك الإضاءة الخافتة مفتوحة."),
        s(G_HOME, "Doe de gordijnen dicht.", "اسدل الستائر."),
        s(G_HOME, "Steek wat kaarsen aan.", "أشعل بعض الشموع."),
        s(G_HOME, "Zet rustige muziek op.", "شغّل موسيقى هادئة."),
        s(G_HOME, "Laten we onze telefoons op stil zetten.", "لنضع هواتفنا على الصامت."),
        s(G_HOME, "We zijn alleen thuis.", "نحن وحدنا في المنزل."),
        s(G_HOME, "Kom onder de deken.", "تعال تحت الغطاء."),
        s(G_HOME, "Je handen zijn koud, ik warm ze op.", "يداك باردتان، سأدفئهما."),
        s(G_HOME, "Geef me een rugmassage.", "دلّك ظهري."),
        s(G_HOME, "Breng de massageolie.", "أحضر زيت التدليك."),
        s(G_HOME, "Trek je badjas aan.", "ارتدِ رداء الاستحمام."),

        // الحنان والعناق والقرب
        s(G_AFFECTION, "Hou me steviger vast.", "عانقني بقوة أكبر."),
        s(G_AFFECTION, "Omhels me van achteren.", "عانقني من الخلف."),
        s(G_AFFECTION, "Blijf dicht bij me.", "ابقَ قريباً مني."),
        s(G_AFFECTION, "Ga naast me liggen.", "استلقِ بجانبي."),
        s(G_AFFECTION, "Kijk me in de ogen.", "انظر في عينيّ."),
        s(G_AFFECTION, "Fluister in mijn oor.", "اهمس في أذني."),
        s(G_AFFECTION, "Hou mijn handen vast.", "أمسك يديّ."),
        s(G_AFFECTION, "Kus mijn voorhoofd.", "قبّل جبهتي."),
        s(G_AFFECTION, "Kus mijn wangen.", "قبّل خديّ."),
        s(G_AFFECTION, "Streel mijn haar.", "داعب شعري."),
        s(G_AFFECTION, "Leg je hoofd op mijn borst.", "أسند رأسك إلى صدري."),
        s(G_AFFECTION, "Ik hoor je hartslag.", "أسمع دقات قلبك."),
        s(G_AFFECTION, "Zullen we knuffelend slapen?", "هل تريدين أن ننام متعانقين؟"),
        s(G_AFFECTION, "Goedemorgen, lieverd.", "صباح الخير يا حبيبتي."),
        s(G_AFFECTION, "Welterusten, mijn schat.", "تصبح على خير يا حياتي."),

        // الاطمئنان والاحترام والموافقة
        s(G_COMFORT, "Ben je er klaar voor?", "هل أنتِ مستعدة؟"),
        s(G_COMFORT, "Voel je je op je gemak?", "هل تشعرين بالارتياح؟"),
        s(G_COMFORT, "Haal diep adem en ontspan.", "خذ نفساً عميقاً واسترخِ."),
        s(G_COMFORT, "Neem je tijd, er is geen druk.", "خذي وقتكِ، لا يوجد أي ضغط."),
        s(G_COMFORT, "Hoe voel je je nu?", "كيف تشعرين الآن؟"),
        s(G_COMFORT, "Laten we even pauze nemen en water drinken.", "لنأخذ استراحة ونشرب ماءً."),
        s(G_COMFORT, "Niet vanavond, ik ben moe.", "ليس الليلة، أنا متعبة."),
        s(G_COMFORT, "Ik ben ongesteld.", "لديّ الدورة الشهرية."),
        s(G_COMFORT, "Dat respecteer ik volledig.", "أحترم ذلك تماماً."),
        s(G_COMFORT, "Kunnen we gewoon knuffelen?", "هل يمكننا الاكتفاء بالعناق؟"),
        s(G_COMFORT, "Natuurlijk, kom hier.", "بالطبع، تعال إلى هنا."),
        s(G_COMFORT, "Ik voel me veilig bij jou.", "أشعر بالأمان معك."),

        // مشاعر الحب والتقدير
        s(G_LOVE, "Je ruikt heerlijk.", "رائحتكِ رائعة."),
        s(G_LOVE, "Je maakt me heel gelukkig.", "تجعلينني سعيداً جداً."),
        s(G_LOVE, "Dank je wel dat je er bent.", "شكراً لأنكِ بجانبي."),
        s(G_LOVE, "Je bent zo lief en teder.", "أنتِ حنونة جداً ولطيفة."),
        s(G_LOVE, "Jij bent mijn veilige haven.", "أنتِ ملاذي الآمن."),
        s(G_LOVE, "Ik denk de hele dag aan jou.", "أفكر فيكِ طوال اليوم."),
        s(G_LOVE, "Ik mis je nu al.", "أشتاق إليكِ بالفعل."),
        s(G_LOVE, "Vanavond is alleen voor ons tweeën.", "الليلة لنا وحدنا."),
        s(G_LOVE, "Elk moment met jou is een cadeau.", "كل لحظة معكِ هدية."),
        s(G_LOVE, "Ik zou je voor niets willen ruilen.", "لا أستبدلكِ بأي شيء."),

        // التفاهم اليومي بين الزوجين
        s(G_DAILY, "Hoe was je dag vandaag?", "كيف كان يومك اليوم؟"),
        s(G_DAILY, "Laat alle zorgen buiten de deur.", "اترك المشاكل خارجاً."),
        s(G_DAILY, "Mag ik je iets eerlijk vragen?", "هل يمكنني أن أسألكِ بصراحة؟"),
        s(G_DAILY, "Alles was perfect.", "كل شيء كان مثالياً."),
        s(G_DAILY, "Dit blijft tussen ons.", "هذا يبقى بيننا."),
        s(G_DAILY, "Laten we samen een rustig weekend plannen.", "لنقضِ عطلة نهاية أسبوع هادئة معاً."),
        s(G_DAILY, "Ik heb aardbeien en chocolade meegebracht.", "أحضرت لكِ فراولة وشوكولاتة."),
        s(G_DAILY, "Laten we samen ontbijt maken.", "لنحضّر الفطور معاً."),
    )

    private val fr = listOf(
        // أجواء المنزل والهدوء
        w(G_HOME, "Chambre à coucher", "غرفة النوم", "شامبر آ كوشيه"),
        w(G_HOME, "Draps", "ملاءات السرير", "درا"),
        w(G_HOME, "Ensemble", "معاً", "أنسومبل"),
        s(G_HOME, "Ferme la porte.", "أغلق الباب."),
        s(G_HOME, "Éteins la lumière.", "أطفئ النور."),
        s(G_HOME, "Laisse la lampe douce allumée.", "اترك الإضاءة الخافتة مفتوحة."),
        s(G_HOME, "Tire les rideaux.", "اسدل الستائر."),
        s(G_HOME, "Allume des bougies.", "أشعل الشموع."),
        s(G_HOME, "Mets de la musique douce.", "شغّل موسيقى هادئة."),
        s(G_HOME, "Mettons nos téléphones en silencieux.", "لنضع هواتفنا على الصامت."),
        s(G_HOME, "Nous sommes seuls à la maison.", "نحن وحدنا في المنزل."),
        s(G_HOME, "Viens sous la couverture.", "تعال تحت الغطاء."),
        s(G_HOME, "Tu as les mains froides, je vais les réchauffer.", "يداك باردتان، سأدفئهما."),
        s(G_HOME, "Fais-moi un massage du dos.", "دلّك ظهري."),
        s(G_HOME, "Apporte l'huile de massage.", "أحضر زيت التدليك."),
        s(G_HOME, "Mets ton peignoir.", "ارتدِ رداء الاستحمام."),

        // الحنان والعناق والقرب
        s(G_AFFECTION, "Serre-moi plus fort.", "عانقني بقوة أكبر."),
        s(G_AFFECTION, "Prends-moi dans tes bras par derrière.", "عانقني من الخلف."),
        s(G_AFFECTION, "Reste près de moi.", "ابقَ قريباً مني."),
        s(G_AFFECTION, "Allonge-toi à côté de moi.", "استلقِ بجانبي."),
        s(G_AFFECTION, "Regarde-moi dans les yeux.", "انظر في عينيّ."),
        s(G_AFFECTION, "Chuchote à mon oreille.", "اهمس في أذني."),
        s(G_AFFECTION, "Tiens-moi la main.", "أمسك يدي."),
        s(G_AFFECTION, "Embrasse mon front.", "قبّل جبهتي."),
        s(G_AFFECTION, "Embrasse mes joues.", "قبّل خديّ."),
        s(G_AFFECTION, "Caresse mes cheveux.", "داعب شعري."),
        s(G_AFFECTION, "Pose ta tête sur ma poitrine.", "أسند رأسك إلى صدري."),
        s(G_AFFECTION, "J'entends battre ton cœur.", "أسمع دقات قلبك."),
        s(G_AFFECTION, "Tu veux qu'on s'endorme enlacés ?", "هل تريدين أن ننام متعانقين؟"),
        s(G_AFFECTION, "Bonjour, mon amour.", "صباح الخير يا حبيبتي."),
        s(G_AFFECTION, "Bonne nuit, ma vie.", "تصبح على خير يا حياتي."),

        // الاطمئنان والاحترام والموافقة
        s(G_COMFORT, "Tu es prête ?", "هل أنتِ مستعدة؟"),
        s(G_COMFORT, "Tu te sens bien ?", "هل تشعرين بالارتياح؟"),
        s(G_COMFORT, "Respire profondément et détends-toi.", "خذ نفساً عميقاً واسترخِ."),
        s(G_COMFORT, "Prends ton temps, il n'y a aucune pression.", "خذي وقتكِ، لا يوجد أي ضغط."),
        s(G_COMFORT, "Comment te sens-tu maintenant ?", "كيف تشعرين الآن؟"),
        s(G_COMFORT, "Faisons une pause et buvons de l'eau.", "لنأخذ استراحة ونشرب ماءً."),
        s(G_COMFORT, "Pas ce soir, je suis fatiguée.", "ليس الليلة، أنا متعبة."),
        s(G_COMFORT, "J'ai mes règles.", "لديّ الدورة الشهرية."),
        s(G_COMFORT, "Je respecte totalement cela.", "أحترم ذلك تماماً."),
        s(G_COMFORT, "On peut juste se faire des câlins ?", "هل يمكننا الاكتفاء بالعناق؟"),
        s(G_COMFORT, "Bien sûr, viens ici.", "بالطبع، تعال إلى هنا."),
        s(G_COMFORT, "Je me sens en sécurité avec toi.", "أشعر بالأمان معك."),

        // مشاعر الحب والتقدير
        s(G_LOVE, "Tu sens merveilleusement bon.", "رائحتكِ رائعة."),
        s(G_LOVE, "Je suis si heureux avec toi.", "أنا سعيد جداً معكِ."),
        s(G_LOVE, "Merci d'être toi.", "شكراً لأنكِ أنتِ."),
        s(G_LOVE, "Tu es tellement douce et tendre.", "أنتِ حنونة جداً ولطيفة."),
        s(G_LOVE, "Tu es mon refuge.", "أنتِ ملاذي."),
        s(G_LOVE, "Je pense à toi toute la journée.", "أفكر فيكِ طوال اليوم."),
        s(G_LOVE, "Tu me manques déjà.", "أشتاق إليكِ بالفعل."),
        s(G_LOVE, "Ce soir, c'est juste nous deux.", "الليلة لنا وحدنا."),
        s(G_LOVE, "Chaque instant avec toi est un cadeau.", "كل لحظة معكِ هدية."),
        s(G_LOVE, "Je ne t'échangerais contre rien.", "لا أستبدلكِ بأي شيء."),

        // التفاهم اليومي بين الزوجين
        s(G_DAILY, "Comment s'est passée ta journée ?", "كيف كان يومك اليوم؟"),
        s(G_DAILY, "Laisse les problèmes dehors.", "اترك المشاكل في الخارج."),
        s(G_DAILY, "Puis-je te poser une question ?", "هل يمكنني أن أسألكِ سؤالاً؟"),
        s(G_DAILY, "Tout était parfait.", "كل شيء كان مثالياً."),
        s(G_DAILY, "Cela reste entre nous.", "هذا يبقى بيننا."),
        s(G_DAILY, "Planifions un week-end juste à deux.", "لنستمتع بعطلة نهاية أسبوع لنا فقط."),
        s(G_DAILY, "Je t'ai apporté des fraises et du chocolat.", "أحضرت لكِ فراولة وشوكولاتة."),
        s(G_DAILY, "Préparons le petit-déjeuner ensemble.", "لنحضّر الفطور معاً."),
    )
}
