package com.example.data.lexicon

import com.example.data.lexicon.LifeTopicsData.s
import com.example.data.lexicon.LifeTopicsData.w

/**
 * Wholesome marital affection, home calm, comfort, consent, love, and daily
 * couple communication phrases matching the Greek pack for DE and ES.
 */
internal object MarriageAffectionAllB {

    private const val G_HOME = "أجواء المنزل والهدوء"
    private const val G_AFFECTION = "الحنان والعناق والقرب"
    private const val G_COMFORT = "الاطمئنان والاحترام والموافقة"
    private const val G_LOVE = "مشاعر الحب والتقدير"
    private const val G_DAILY = "التفاهم اليومي بين الزوجين"

    val de = listOf(
        // أجواء المنزل والهدوء
        w(G_HOME, "Schlafzimmer", "غرفة النوم", "شلاف-تسمَر"),
        w(G_HOME, "Bettlaken", "ملاءات السرير", "بيت-لاكن"),
        w(G_HOME, "Zusammen", "معاً", "تسوزامن"),
        s(G_HOME, "Mach die Tür zu.", "أغلق الباب."),
        s(G_HOME, "Mach das Licht aus.", "أطفئ النور."),
        s(G_HOME, "Lass die kleine Lampe an.", "اترك الإضاءة الخافتة مفتوحة."),
        s(G_HOME, "Zieh die Vorhänge zu.", "اسدل الستائر."),
        s(G_HOME, "Zünde ein paar Kerzen an.", "أشعل بعض الشموع."),
        s(G_HOME, "Mach ruhige Musik an.", "شغّل موسيقى هادئة."),
        s(G_HOME, "Stellen wir unsere Handys auf lautlos.", "لنضع هواتفنا على الصامت."),
        s(G_HOME, "Wir sind allein zu Hause.", "نحن وحدنا في المنزل."),
        s(G_HOME, "Komm unter die Decke.", "تعال تحت الغطاء."),
        s(G_HOME, "Deine Hände sind kalt, ich wärme sie.", "يداك باردتان، سأدفئهما."),
        s(G_HOME, "Gib mir eine Rückenmassage.", "دلّك ظهري."),
        s(G_HOME, "Bring das Massageöl.", "أحضر زيت التدليك."),
        s(G_HOME, "Zieh deinen Bademantel an.", "ارتدِ رداء الاستحمام."),

        // الحنان والعناق والقرب
        s(G_AFFECTION, "Drück mich fester.", "عانقني بقوة أكبر."),
        s(G_AFFECTION, "Umarme mich von hinten.", "عانقني من الخلف."),
        s(G_AFFECTION, "Bleib nah bei mir.", "ابقَ قريباً مني."),
        s(G_AFFECTION, "Leg dich neben mich.", "استلقِ بجانبي."),
        s(G_AFFECTION, "Schau mir in die Augen.", "انظر في عينيّ."),
        s(G_AFFECTION, "Flüstere mir ins Ohr.", "اهمس في أذني."),
        s(G_AFFECTION, "Halt meine Hände.", "أمسك يديّ."),
        s(G_AFFECTION, "Küss meine Stirn.", "قبّل جبهتي."),
        s(G_AFFECTION, "Küss meine Wangen.", "قبّل خديّ."),
        s(G_AFFECTION, "Streichle mein Haar.", "داعب شعري."),
        s(G_AFFECTION, "Leg deinen Kopf auf meine Brust.", "أسند رأسك إلى صدري."),
        s(G_AFFECTION, "Ich höre deinen Herzschlag.", "أسمع دقات قلبك."),
        s(G_AFFECTION, "Wollen wir eng umschlungen schlafen?", "هل تريدين أن ننام متعانقين؟"),
        s(G_AFFECTION, "Guten Morgen, mein Schatz.", "صباح الخير يا حبيبتي."),
        s(G_AFFECTION, "Gute Nacht, mein Leben.", "تصبح على خير يا حياتي."),

        // الاطمئنان والاحترام والموافقة
        s(G_COMFORT, "Bist du bereit?", "هل أنتِ مستعدة؟"),
        s(G_COMFORT, "Fühlst du dich wohl?", "هل تشعرين بالارتياح؟"),
        s(G_COMFORT, "Atme tief durch und entspann dich.", "خذ نفساً عميقاً واسترخِ."),
        s(G_COMFORT, "Lass dir Zeit, es gibt keinen Druck.", "خذي وقتكِ، لا يوجد أي ضغط."),
        s(G_COMFORT, "Wie fühlst du dich jetzt?", "كيف تشعرين الآن؟"),
        s(G_COMFORT, "Machen wir eine Pause und trinken Wasser.", "لنأخذ استراحة ونشرب ماءً."),
        s(G_COMFORT, "Heute nicht, ich bin müde.", "ليس اليوم، أنا متعبة."),
        s(G_COMFORT, "Ich habe meine Tage.", "لديّ الدورة الشهرية."),
        s(G_COMFORT, "Das respektiere ich vollkommen.", "أحترم ذلك تماماً."),
        s(G_COMFORT, "Können wir einfach nur kuscheln?", "هل يمكننا الاكتفاء بالعناق؟"),
        s(G_COMFORT, "Natürlich, komm her.", "بالطبع، تعال إلى هنا."),
        s(G_COMFORT, "Bei dir fühle ich mich sicher.", "أشعر بالأمان معك."),

        // مشاعر الحب والتقدير
        s(G_LOVE, "Du riechst wunderbar.", "رائحتكِ رائعة."),
        s(G_LOVE, "Ich bin so glücklich mit dir.", "أنا سعيد جداً معكِ."),
        s(G_LOVE, "Danke, dass es dich gibt.", "شكراً لوجودكِ في حياتي."),
        s(G_LOVE, "Du bist so zärtlich und liebevoll.", "أنتِ حنونة جداً ولطيفة."),
        s(G_LOVE, "Du bist mein sicherer Hafen.", "أنتِ ملاذي الآمن."),
        s(G_LOVE, "Ich denke den ganzen Tag an dich.", "أفكر فيكِ طوال اليوم."),
        s(G_LOVE, "Ich vermisse dich schon jetzt.", "أشتاق إليكِ بالفعل."),
        s(G_LOVE, "Heute Abend gehört nur uns beiden.", "الليلة لنا وحدنا."),
        s(G_LOVE, "Jeder Moment mit dir ist ein Geschenk.", "كل لحظة معكِ هدية."),
        s(G_LOVE, "Ich tausche dich gegen nichts ein.", "لا أستبدلكِ بأي شيء."),

        // التفاهم اليومي بين الزوجين
        s(G_DAILY, "Wie war dein Tag heute?", "كيف كان يومك اليوم؟"),
        s(G_DAILY, "Lass die Sorgen draußen.", "اترك المشاكل في الخارج."),
        s(G_DAILY, "Darf ich dich etwas ehrlich fragen?", "هل يمكنني أن أسألكِ بصراحة؟"),
        s(G_DAILY, "Alles war perfekt.", "كل شيء كان مثالياً."),
        s(G_DAILY, "Das bleibt unter uns.", "هذا يبقى بيننا."),
        s(G_DAILY, "Planen wir ein Wochenende nur für uns.", "لنستمتع بعطلة نهاية أسبوع لنا فقط."),
        s(G_DAILY, "Ich habe Erdbeeren und Schokolade mitgebracht.", "أحضرت لكِ فراولة وشوكولاتة."),
        s(G_DAILY, "Machen wir zusammen Frühstück.", "لنحضّر الفطور معاً."),
    )

    val es = listOf(
        // أجواء المنزل والهدوء
        w(G_HOME, "Dormitorio", "غرفة النوم", "دورميتوريو"),
        w(G_HOME, "Sábanas", "ملاءات السرير", "ساباناس"),
        w(G_HOME, "Juntos", "معاً", "خونتوس"),
        s(G_HOME, "Cierra la puerta.", "أغلق الباب."),
        s(G_HOME, "Apaga la luz.", "أطفئ النور."),
        s(G_HOME, "Deja la lámpara suave encendida.", "اترك الإضاءة الخافتة مفتوحة."),
        s(G_HOME, "Corre las cortinas.", "اسدل الستائر."),
        s(G_HOME, "Enciende unas velas.", "أشعل بعض الشموع."),
        s(G_HOME, "Pon música relajante.", "شغّل موسيقى هادئة."),
        s(G_HOME, "Pongamos los móviles en silencio.", "لنضع هواتفنا على الصامت."),
        s(G_HOME, "Estamos solos en casa.", "نحن وحدنا في المنزل."),
        s(G_HOME, "Ven bajo la manta.", "تعال تحت الغطاء."),
        s(G_HOME, "Tienes las manos frías, yo te las caliento.", "يداك باردتان، سأدفئهما."),
        s(G_HOME, "Hazme un masaje en la espalda.", "دلّك ظهري."),
        s(G_HOME, "Trae el aceite de masaje.", "أحضر زيت التدليك."),
        s(G_HOME, "Ponte tu bata de baño.", "ارتدِ رداء الاستحمام."),

        // الحنان والعناق والقرب
        s(G_AFFECTION, "Abrázame más fuerte.", "عانقني بقوة أكبر."),
        s(G_AFFECTION, "Abrázame por detrás.", "عانقني من الخلف."),
        s(G_AFFECTION, "Quédate cerca de mí.", "ابقَ قريباً مني."),
        s(G_AFFECTION, "Acuéstate a mi lado.", "استلقِ بجانبي."),
        s(G_AFFECTION, "Mírame a los ojos.", "انظر في عينيّ."),
        s(G_AFFECTION, "Susúrrame al oído.", "اهمس في أذني."),
        s(G_AFFECTION, "Toma mis manos.", "أمسك يديّ."),
        s(G_AFFECTION, "Besa mi frente.", "قبّل جبهتي."),
        s(G_AFFECTION, "Besa mis mejillas.", "قبّل خديّ."),
        s(G_AFFECTION, "Acaricia mi cabello.", "داعب شعري."),
        s(G_AFFECTION, "Apoya tu cabeza en mi pecho.", "أسند رأسك إلى صدري."),
        s(G_AFFECTION, "Escucho los latidos de tu corazón.", "أسمع دقات قلبك."),
        s(G_AFFECTION, "¿Quieres que durmamos abrazados?", "هل تريدين أن ننام متعانقين؟"),
        s(G_AFFECTION, "Buenos días, mi amor.", "صباح الخير يا حبيبتي."),
        s(G_AFFECTION, "Buenas noches, mi vida.", "تصبح على خير يا حياتي."),

        // الاطمئنان والاحترام والموافقة
        s(G_COMFORT, "¿Estás lista?", "هل أنتِ مستعدة؟"),
        s(G_COMFORT, "¿Te sientes cómoda?", "هل تشعرين بالارتياح؟"),
        s(G_COMFORT, "Respira profundo y relájate.", "خذ نفساً عميقاً واسترخِ."),
        s(G_COMFORT, "Tómate tu tiempo, no hay presión.", "خذي وقتكِ، لا يوجد أي ضغط."),
        s(G_COMFORT, "¿Cómo te sientes ahora?", "كيف تشعرين الآن؟"),
        s(G_COMFORT, "Tomemos un descanso y bebamos agua.", "لنأخذ استراحة ونشرب ماءً."),
        s(G_COMFORT, "Hoy no, estoy cansada.", "ليس اليوم، أنا متعبة."),
        s(G_COMFORT, "Tengo la regla.", "لديّ الدورة الشهرية."),
        s(G_COMFORT, "Lo respeto completamente.", "أحترم ذلك تماماً."),
        s(G_COMFORT, "¿Podemos solo abrazarnos?", "هل يمكننا الاكتفاء بالعناق؟"),
        s(G_COMFORT, "Claro que sí, ven aquí.", "بالطبع، تعال إلى هنا."),
        s(G_COMFORT, "Me siento segura contigo.", "أشعر بالأمان معك."),

        // مشاعر الحب والتقدير
        s(G_LOVE, "Hueles maravilloso.", "رائحتكِ رائعة."),
        s(G_LOVE, "Soy muy feliz contigo.", "أنا سعيد جداً معكِ."),
        s(G_LOVE, "Gracias por ser tú.", "شكراً لأنكِ أنتِ."),
        s(G_LOVE, "Eres muy tierna y cariñosa.", "أنتِ حنونة جداً ولطيفة."),
        s(G_LOVE, "Eres mi refugio.", "أنتِ ملاذي."),
        s(G_LOVE, "Pienso en ti todo el día.", "أفكر فيكِ طوال اليوم."),
        s(G_LOVE, "Ya te extraño.", "أشتاق إليكِ بالفعل."),
        s(G_LOVE, "Esta noche es solo para nosotros.", "الليلة لنا وحدنا."),
        s(G_LOVE, "Cada momento contigo es un regalo.", "كل لحظة معكِ هدية."),
        s(G_LOVE, "No te cambio por nada.", "لا أستبدلكِ بأي شيء."),

        // التفاهم اليومي بين الزوجين
        s(G_DAILY, "¿Cómo estuvo tu día hoy?", "كيف كان يومك اليوم؟"),
        s(G_DAILY, "Deja los problemas afuera.", "اترك المشاكل في الخارج."),
        s(G_DAILY, "¿Puedo hacerte una pregunta?", "هل يمكنني أن أسألكِ سؤالاً؟"),
        s(G_DAILY, "Todo fue perfecto.", "كل شيء كان مثالياً."),
        s(G_DAILY, "Esto queda entre nosotros.", "هذا يبقى بيننا."),
        s(G_DAILY, "Organicemos un fin de semana solo los dos.", "لنستمتع بعطلة نهاية أسبوع لنا فقط."),
        s(G_DAILY, "Te traje fresas y chocolate.", "أحضرت لكِ فراولة وشوكولاتة."),
        s(G_DAILY, "Preparemos el desayuno juntos.", "لنحضّر الفطور معاً."),
    )
}
