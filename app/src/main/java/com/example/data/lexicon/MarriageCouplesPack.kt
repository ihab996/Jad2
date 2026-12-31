package com.example.data.lexicon

import com.example.data.lexicon.LifeTopicsData.s
import com.example.data.lexicon.LifeTopicsData.w

/**
 * Rich, warm, respectful couples communication phrases covering:
 * - Apology & peaceful conflict resolution
 * - Active listening & emotional support
 * - Thoughtful compliments & appreciation
 * - Daily closeness & quality time between spouses
 */
internal object MarriageCouplesPack {

    fun forLang(langCode: String): List<LifeTopicItem> = when (langCode) {
        "en" -> en
        "nl" -> nl
        "fr" -> fr
        "el" -> el
        "de" -> de
        "es" -> es
        else -> en
    }

    private val en = listOf(
        w("الاعتذار والمصالحة", "Forgive me", "سامحيني / اعذريني", "فورغيف مي"),
        w("الاعتذار والمصالحة", "I'm sorry", "أنا آسف", "آيم سوري"),
        w("الاعتذار والمصالحة", "Understanding", "تفهّم", "أندرستاندينغ"),
        w("الاعتذار والمصالحة", "Reconciliation", "مصالحة", "ريكونسيلييشن"),
        s("الاعتذار والمصالحة", "I'm truly sorry if I hurt your feelings.", "أنا آسف حقاً إن كنتُ قد جرحتُ مشاعركِ."),
        s("الاعتذار والمصالحة", "Let's start fresh and not go to bed angry.", "لنبدأ من جديد ولا ننم ونحن متخاصمان."),
        s("الاعتذار والمصالحة", "Your feelings matter more to me than being right.", "مشاعركِ أهم عندي من أن أكون على حق."),
        s("الدعم والإنصات", "Tell me how your day really went.", "أخبريني كيف سار يومكِ حقاً."),
        s("الدعم والإنصات", "I am always here to listen to you.", "أنا هنا دائماً للاستماع إليكِ."),
        s("الدعم والإنصات", "You don't have to carry this alone; we are a team.", "لستِ وحدكِ في هذا؛ نحن فريق واحد."),
        s("الدعم والإنصات", "Take your time, I believe in you.", "خذي وقتكِ، أنا أثق بكِ تماماً."),
        s("الإطراء والتقدير", "That dress looks amazing on you.", "هذا الفستان يبدو رائعاً عليكِ."),
        s("الإطراء والتقدير", "Dinner was delicious, thank you for making it.", "كان العشاء لذيذاً جداً، شكراً لإعداده."),
        s("الإطراء والتقدير", "I love the way you laugh.", "أحب طريقتكِ في الضحك."),
        s("الإطراء والتقدير", "I'm so lucky to share my life with you.", "أنا محظوظ جداً بمشاركة حياتي معكِ."),
        s("القرب والوقت الخاص", "Let's turn off our phones and spend time together.", "لنغلق هواتفنا ونقضِ وقتاً جميلاً معاً."),
        s("القرب والوقت الخاص", "Hold my hand while we walk.", "أمسكي بيدي بينما نمشي."),
        s("القرب والوقت الخاص", "Good night, sweetheart. Sweet dreams.", "تصبحين على خير يا حبيبتي. أحلاماً سعيدة."),
        s("القرب والوقت الخاص", "I love waking up next to you.", "أحب الاستيقاظ بجانبكِ كل صباح."),
    )

    private val nl = listOf(
        w("الاعتذار والمصالحة", "Het spijt me", "أنا آسف", "هيت سبايت مي"),
        w("الاعتذار والمصالحة", "Vergeef me", "سامحيني", "فير-خيف مي"),
        w("الاعتذار والمصالحة", "Begrip", "تفهّم", "بي-خريب"),
        s("الاعتذار والمصالحة", "Het spijt me oprecht als ik je gekwetst heb.", "أنا آسف بصدق إن كنتُ قد جرحتكِ."),
        s("الاعتذار والمصالحة", "Laten we het goedmaken voor we gaan slapen.", "لنتصالح قبل أن ننام."),
        s("الاعتذار والمصالحة", "Jouw gevoelens zijn belangrijker dan gelijk hebben.", "مشاعركِ أهم من إثبات الصواب."),
        s("الدعم والإنصات", "Vertel eens, hoe was je dag vandaag?", "أخبريني، كيف كان يومكِ اليوم؟"),
        s("الدعم والإنصات", "Ik luister altijd naar je.", "أنا أستمع إليكِ دائماً."),
        s("الدعم والإنصات", "We doen dit samen, als een team.", "نحن نفعل هذا معاً كفريق واحد."),
        s("الإطراء والتقدير", "Die jurk staat je geweldig.", "هذا الفستان رائع عليكِ."),
        s("الإطراء والتقدير", "Het eten was heerlijk, dank je wel.", "كان الطعام لذيذاً، شكراً لكِ."),
        s("الإطراء والتقدير", "Ik ben zo blij dat jij in mijn leven bent.", "أنا سعيد جداً بوجودكِ في حياتي."),
        s("القرب والوقت الخاص", "Laten we vanavond samen tijd doorbrengen.", "لنقضِ وقتاً معاً الليلة."),
        s("القرب والوقت الخاص", "Welterusten liefste, droom zacht.", "تصبحين على خير يا عزيزتي، أحلاماً سعيدة."),
        s("القرب والوقت الخاص", "Ik hou ervan om naast jou wakker te worden.", "أحب الاستيقاظ بجانبكِ."),
    )

    private val fr = listOf(
        w("الاعتذار والمصالحة", "Pardonne-moi", "سامحيني", "باردون-موا"),
        w("الاعتذار والمصالحة", "Je suis désolé", "أنا آسف", "جو سوي ديزوليه"),
        w("الاعتذار والمصالحة", "Compréhension", "تفهّم", "كومبريونسيون"),
        s("الاعتذار والمصالحة", "Je suis vraiment désolé si je t'ai blessée.", "أنا آسف حقاً إن كنتُ قد جرحتكِ."),
        s("الاعتذار والمصالحة", "Ne restons pas fâchés avant de dormir.", "لا نبقَ غاضبَين قبل النوم."),
        s("الاعتذار والمصالحة", "Tes sentiments comptent plus que d'avoir raison.", "مشاعركِ أهم من أن أكون على حق."),
        s("الدعم والإنصات", "Raconte-moi comment s'est passée ta journée.", "أخبريني كيف مرّ يومكِ."),
        s("الدعم والإنصات", "Je suis toujours là pour t'écouter.", "أنا هنا دائماً لأستمع إليكِ."),
        s("الدعم والإنصات", "On forme une vraie équipe tous les deux.", "نحن نشكّل فريقاً حقيقياً معاً."),
        s("الإطراء والتقدير", "Cette robe te va à merveille.", "هذا الفستان يليق بكِ تماماً."),
        s("الإطراء والتقدير", "Le dîner était délicieux, merci.", "كان العشاء لذيذاً، شكراً لكِ."),
        s("الإطراء والتقدير", "J'ai tellement de chance de t'avoir dans ma vie.", "أنا محظوظ جداً بوجودكِ في حياتي."),
        s("القرب والوقت الخاص", "Passons la soirée ensemble sans téléphones.", "لنقضِ السهرة معاً دون هواتف."),
        s("القرب والوقت الخاص", "Bonne nuit, mon cœur. Fais de beaux rêves.", "تصبحين على خير يا قلبي. أحلاماً جميلة."),
        s("القرب والوقت الخاص", "J'adore me réveiller à côté de toi.", "أعشق الاستيقاظ بجانبكِ."),
    )

    private val el = listOf(
        w("الاعتذار والمصالحة", "Συγχώρεσέ με", "سامحيني", "سينخوريسيه مي"),
        w("الاعتذار والمصالحة", "Συγγνώμη", "أنا آسف", "سيغنومي"),
        s("الاعتذار والمصالحة", "Λυπάμαι ειλικρινά αν σε στεναχώρησα.", "آسف بصدق إن كنتُ قد أحزنتكِ."),
        s("الاعتذار والمصالحة", "Ας τα βρούμε πριν κοιμηθούμε.", "لنتصالح قبل أن ننام."),
        s("الدعم والإنصات", "Πες μου πώς πέρασε η μέρα σου.", "أخبريني كيف مرّ يومكِ."),
        s("الدعم والإنصات", "Είμαι πάντα εδώ για να σε ακούσω.", "أنا هنا دائماً للاستماع إليكِ."),
        s("الإطراء والتقدير", "Αυτό το φόρεμα σου πηγαίνει υπέροχα.", "هذا الفستان رائع عليكِ."),
        s("الإطراء والتقدير", "Το φαγητό ήταν πεντανόστιμο, ευχαριστώ.", "كان الطعام لذيذاً جداً، شكراً لكِ."),
        s("الإطراء والتقدير", "Είμαι τόσο τυχερός που σε έχω στη ζωή μου.", "أنا محظوظ جداً بوجودكِ في حياتي."),
        s("القرب والوقت الخاص", "Ας περάσουμε χρόνο μαζί απόψε.", "لنقضِ وقتاً معاً الليلة."),
        s("القرب والوقت الخاص", "Καληνύχτα, αγάπη μου. Όνειρα γλυκά.", "تصبحين على خير يا حبيبتي. أحلاماً سعيدة."),
    )

    private val de = listOf(
        w("الاعتذار والمصالحة", "Verzeih mir", "سامحيني", "فير-تساي مير"),
        w("الاعتذار والمصالحة", "Es tut mir leid", "أنا آسف", "إس توت مير لايت"),
        w("الاعتذار والمصالحة", "Verständnis", "تفهّم", "فير-شتينتنيس"),
        s("الاعتذار والمصالحة", "Es tut mir ehrlich leid, wenn ich dich verletzt habe.", "أنا آسف بصدق إن كنتُ قد جرحتكِ."),
        s("الاعتذار والمصالحة", "Lass uns nicht im Streit schlafen gehen.", "لا نذهب للنوم ونحن متخاصمان."),
        s("الاعتذار والمصالحة", "Deine Gefühle sind mir wichtiger als Recht zu haben.", "مشاعركِ أهم عندي من أن أكون على حق."),
        s("الدعم والإنصات", "Erzähl mir, wie dein Tag wirklich war.", "أخبريني كيف كان يومكِ حقاً."),
        s("الدعم والإنصات", "Ich bin immer da, um dir zuzuhören.", "أنا هنا دائماً لأستمع إليكِ."),
        s("الدعم والإنصات", "Wir schaffen das zusammen als Team.", "سنتجاوز هذا معاً كفريق واحد."),
        s("الإطراء والتقدير", "Dieses Kleid steht dir wunderschön.", "هذا الفستان يبدو رائعاً عليكِ."),
        s("الإطراء والتقدير", "Das Essen war köstlich, danke dir.", "كان الطعام لذيذاً، شكراً لكِ."),
        s("الإطراء والتقدير", "Ich bin so dankbar, dich an meiner Seite zu haben.", "أنا ممتن جداً لوجودكِ بجانبي."),
        s("القرب والوقت الخاص", "Lass uns heute Abend ohne Handys zusammen sein.", "لنقضِ المساء معاً دون هواتف."),
        s("القرب والوقت الخاص", "Gute Nacht, mein Schatz. Schlaf gut.", "تصبحين على خير يا حبيبتي. نوماً هنيئاً."),
        s("القرب والوقت الخاص", "Ich liebe es, neben dir aufzuwachen.", "أحب الاستيقاظ بجانبكِ."),
    )

    private val es = listOf(
        w("الاعتذار والمصالحة", "Perdóname", "سامحيني", "بير-دونا-مي"),
        w("الاعتذار والمصالحة", "Lo siento", "أنا آسف", "لو سيينتو"),
        w("الاعتذار والمصالحة", "Comprensión", "تفهّم", "كومبرين-سيون"),
        s("الاعتذار والمصالحة", "Lo siento de verdad si herí tus sentimientos.", "أنا آسف حقاً إن كنتُ قد جرحتُ مشاعركِ."),
        s("الاعتذار والمصالحة", "No nos vayamos a dormir enojados.", "لا نذهب للنوم ونحن غاضبان."),
        s("الاعتذار والمصالحة", "Tus sentimientos importan más que tener la razón.", "مشاعركِ أهم من أن أكون على حق."),
        s("الدعم والإنصات", "Cuéntame cómo fue tu día hoy.", "أخبريني كيف كان يومكِ اليوم."),
        s("الدعم والإنصات", "Siempre estoy aquí para escucharte.", "أنا هنا دائماً لأستمع إليكِ."),
        s("الدعم والإنصات", "Somos un equipo y lo superaremos juntos.", "نحن فريق واحد وسنتجاوز الأمر معاً."),
        s("الإطراء والتقدير", "Ese vestido te queda hermoso.", "هذا الفستان يبدو جميلاً جداً عليكِ."),
        s("الإطراء والتقدير", "La cena estuvo deliciosa, gracias.", "كان العشاء لذيذاً، شكراً لكِ."),
        s("الإطراء والتقدير", "Tengo mucha suerte de compartir mi vida contigo.", "أنا محظوظ جداً بمشاركة حياتي معكِ."),
        s("القرب والوقت الخاص", "Pasemos tiempo juntos sin mirar el teléfono.", "لنقضِ وقتاً معاً دون النظر للهاتف."),
        s("القرب والوقت الخاص", "Buenas noches, mi amor. Dulces sueños.", "تصبحين على خير يا حبيبتي. أحلاماً سعيدة."),
        s("القرب والوقت الخاص", "Me encanta despertar a tu lado.", "أحب الاستيقاظ بجانبكِ."),
    )
}
