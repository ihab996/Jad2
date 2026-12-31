package com.example.data.lexicon

import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_BBS
import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_DIALOGUE
import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_QUALITY
import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_UNITS
import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_WELD
import com.example.data.lexicon.LifeTopicsData.s
import com.example.data.lexicon.LifeTopicsData.w

/**
 * Deep specialized expansion for [LifeTopicId.ARCHITECTURE_STEELWORK] for FR and EL.
 */
internal object LifeTopicsArchSteelDeepFrEl {

    val fr = listOf(
        // Connections, welding & profiles
        w(G_WELD, "Gousset", "صفيحة توصيل معدنية", "غوسيه"),
        w(G_WELD, "Éclisse / Plaque de jonction", "صفيحة وصل الكمرات/الأعمدة", "إيكليس"),
        w(G_WELD, "Platine de pied", "صفيحة قاعدة العمود", "بلاتين دو بييه"),
        w(G_WELD, "Raidisseur", "صفيحة تقوية", "ريديسور"),
        w(G_WELD, "Soudure d'angle", "لحام زاوية", "سودور دانغل"),
        w(G_WELD, "Soudure bout à bout", "لحام تناكبي", "سودور بو آ بو"),
        w(G_WELD, "Cordon de soudure", "خط اللحام", "كوردون دو سودور"),
        w(G_WELD, "Boulon haute résistance", "مسمار عالي المقاومة", "بولون أوت ريزيستانس"),
        w(G_WELD, "Clé dynamométrique", "مفتاح عزم الشد", "كليه ديناموميتريك"),
        w(G_WELD, "Rondelle / Écrou", "وردة / صامولة", "روندال / إيكرو"),
        w(G_WELD, "Profilé en U", "قطاع حديد حرف U", "بروفيليه آن أو"),
        w(G_WELD, "Cornière (en L)", "زاوية حديد حرف L", "كورنيير"),
        w(G_WELD, "Tube carré / rectangulaire", "قطاع مربع / مستطيل مفرّغ", "توب كاريه"),
        w(G_WELD, "Contreventement", "رباط تقوية / شكّال", "كونترفونتومون"),
        w(G_WELD, "Ferme / Treillis métallique", "جمالون حديدي", "فيرم / تريي"),
        s(G_WELD, "Serrez ces boulons avec une clé dynamométrique calibrée.", "شدّ المسامير بمفتاح عزم معاير."),
        s(G_WELD, "Nettoyez le laitier du cordon de soudure avant le contrôle.", "نظّف خبث اللحام قبل الفحص."),

        // BBS
        w(G_BBS, "Armature principale", "السيخ الرئيسي", "أرماتور برانسيبال"),
        w(G_BBS, "Armature de répartition", "حديد التوزيع", "أرماتور دو ريبارتيسيون"),
        w(G_BBS, "Chapeau supplémentaire", "حديد إضافي علوي", "شابو سوبليمونتير"),
        w(G_BBS, "Barre relevée / Crossée", "سيخ مكسّح", "بار رولوفيه"),
        w(G_BBS, "Acier de retrait", "حديد الانكماش", "آسييه دو روتريه"),
        w(G_BBS, "Repère de barre", "رمز / رقم السيخ في الجدول", "روبير دو بار"),
        w(G_BBS, "Longueur de coupe", "طول القص للسيخ", "لونغور دو كوب"),
        w(G_BBS, "Rayon de cintrage", "نصف قطر الثني", "ريون دو سانتراج"),
        w(G_BBS, "Développement du crochet", "زيادة العكفة / الخطّاف", "ديفلوبمون دو كروشيه"),
        w(G_BBS, "Poids linéaire (kg/m)", "الوزن للمتر الطولي", "بوا لينير"),
        w(G_BBS, "Tonnage total", "الوزن الإجمالي بالطن", "توناج توتال"),
        w(G_BBS, "Coupleur mécanique", "وصلة ميكانيكية للأسياخ", "كوبلور ميكانيك"),
        w(G_BBS, "Étiquette du paquet", "بطاقة تعريف حزمة الحديد", "إتيكيت دو باكيه"),
        s(G_BBS, "Vérifiez la barre B12 sur la nomenclature des aciers.", "راجع السيخ B12 في جدول التفريد."),
        s(G_BBS, "Ne regroupez pas tous les recouvrements au même endroit.", "لا تضع جميع وصلات التراكب في نفس المقطع."),

        // Units & surveying
        w(G_UNITS, "Millimètre (mm)", "مليمتر", "ميليمتر"),
        w(G_UNITS, "Centimètre (cm)", "سنتيمتر", "سونتيمتر"),
        w(G_UNITS, "Mètre carré (m²)", "متر مربع", "متر كاريه"),
        w(G_UNITS, "Mètre cube (m³)", "متر مكعب", "متر كوب"),
        w(G_UNITS, "Pente / Inclinaison", "الميل / الانحدار", "بانت"),
        w(G_UNITS, "Repère altimétrique", "نقطة مرجعية للمناسيب", "روبير ألتيميتريك"),
        w(G_UNITS, "Niveau de référence", "منسوب الصفر المرجعي", "نيفو دو ريفيرانس"),
        w(G_UNITS, "Flèche de coupe", "سهم اتجاه القطاع", "فليش دو كوب"),
        w(G_UNITS, "Hachures", "التهشير في المخطط", "أشور"),
        w(G_UNITS, "Ligne pointillée", "خط متقطع / مخفي", "ليني بوانتييه"),
        w(G_UNITS, "Flèche du Nord", "سهم الشمال", "فليش دو نور"),
        w(G_UNITS, "Quantitatif estimatif (DQE)", "جدول الكميات والمواصفات", "كوانتيتاتيف"),
        w(G_UNITS, "Plan de masse", "مخطط الموقع العام", "بلان دو ماس"),
        w(G_UNITS, "Angle droit (90°)", "زاوية قائمة", "آنغل دروا"),
        w(G_UNITS, "Diagonale", "القطر / الضلع المائل", "دياغونال"),
        w(G_UNITS, "Périmètre", "المحيط", "بيريمتر"),
        w(G_UNITS, "Station totale", "جهاز المحطة الشاملة", "ستاسيون توتال"),
        s(G_UNITS, "Mesurez la diagonale pour vérifier l'équerrage.", "قِس القطر للتأكد من استقامة الزاوية."),
        s(G_UNITS, "Vérifiez l'épaisseur de la dalle et le niveau fini.", "تحقق من سماكة البلاطة ومنسوب التشطيب."),

        // Dialogue
        s(G_DIALOGUE, "Attendez le signal du grutier avant de lever la cage.", "انتظر إشارة عامل الونش قبل رفع القفص."),
        s(G_DIALOGUE, "Avons-nous un permis de feu pour souder ici ?", "هل لدينا تصريح عمل ساخن للحام هنا؟"),
        s(G_DIALOGUE, "C'est un point d'arrêt ; ne fermez pas encore.", "هذه نقطة استلام إلزامية؛ لا تغلق الآن."),
        s(G_DIALOGUE, "Vérifiez l'étiquette du paquet avant de monter les barres.", "تحقق من بطاقة الحزمة قبل رفع الأسياخ."),
        s(G_DIALOGUE, "Décalez le coffrage de deux centimètres pour l'aligner.", "عدّل استقامة الشدّة الخشبية سنتيمترين."),
        s(G_DIALOGUE, "Commençons le briefing sécurité du matin.", "لنبدأ إيجاز السلامة الصباحي."),
        s(G_DIALOGUE, "Tracez clairement l'axe C au cordeau.", "حدّد المحور C بوضوح بخيط الطباشير."),
        s(G_DIALOGUE, "Ne marchez jamais sous une charge suspendue.", "لا تمشِ أبداً تحت حمل معلّق."),
        s(G_DIALOGUE, "Merci d'avoir repéré cette erreur sur le plan.", "شكراً لاكتشافك هذا التعارض في المخطط."),
        s(G_DIALOGUE, "Combien de mètres de fer seize reste-t-il au parc ?", "كم متراً من حديد 16 ملم تبقى في الساحة؟"),

        // Quality
        w(G_QUALITY, "Éprouvette en béton", "عينة مكعب/أسطوانة خرسانية", "إبروفات آن بيتون"),
        w(G_QUALITY, "Cône d'Abrams", "مخروط اختبار الهبوط", "كون دابرامز"),
        w(G_QUALITY, "Résistance à la compression", "مقاومة الضغط للخرسانة", "ريزيستانس آ لا كومبريسيون"),
        w(G_QUALITY, "Film polyane / Pare-vapeur", "عازل رطوبة أسفل الصبة", "فيلم بوليآن"),
        w(G_QUALITY, "Joint de dilatation", "فاصل تمدّد", "جوان دو ديلاتاسيون"),
        w(G_QUALITY, "Reprise de bétonnage", "فاصل صبّ", "روبريز دو بيتوناج"),
        w(G_QUALITY, "Nid de cailloux", "تعشيش الخرسانة", "ني دو كايو"),
        w(G_QUALITY, "Ségrégation", "انفصال حبيبي للخرسانة", "سيغريغاسيون"),
        w(G_QUALITY, "Compactage", "دمك الخرسانة", "كومباكتاج"),
        w(G_QUALITY, "Ordre de coulage", "ترتيب خطوات الصبّ", "أوردر دو كولاج"),
        w(G_QUALITY, "Certificat d'essai", "شهادة اختبار ومطابقة", "سيرتيفيكا ديسيه"),
        w(G_QUALITY, "Fiche de contrôle avant coulage", "قائمة فحص ما قبل الصبّ", "فيش دو كونترول"),
        s(G_QUALITY, "Prélevez trois éprouvettes par toupie de béton.", "خذ ثلاث عينات من كل خلاطة."),
        s(G_QUALITY, "Vérifiez s'il y a des nids de cailloux après décoffrage.", "افحص للتأكد من عدم وجود تعشيش بعد فك الشدّة."),
    )

    val el = listOf(
        // Connections, welding & profiles
        w(G_WELD, "Κόμβος / Λαπάτσα", "صفيحة توصيل معدنية", "كومفوس / لاباتسا"),
        w(G_WELD, "Πλάκα σύνδεσης", "صفيحة وصل الكمرات/الأعمدة", "بلاكا سينذيسيس"),
        w(G_WELD, "Πλάκα έδρασης", "صفيحة قاعدة العمود", "بلاكا إذراسيس"),
        w(G_WELD, "Ενισχυτική νεύρωση", "صفيحة تقوية", "إنيسخيتيكي نيفروسي"),
        w(G_WELD, "Γωνιακή συγκόλληση", "لحام زاوية", "غونياكي سينغوليسي"),
        w(G_WELD, "Μετωπική συγκόλληση", "لحام تناكبي", "ميتوبيكي سينغوليسي"),
        w(G_WELD, "Ραφή συγκόλλησης", "خط اللحام", "رافي سينغوليسيس"),
        w(G_WELD, "Κοχλίας υψηλής αντοχής", "مسمار عالي المقاومة", "كوخلياس إبسيلس أندوخيس"),
        w(G_WELD, "Ροπόκλειδο", "مفتاح عزم الشد", "روبو-كليذو"),
        w(G_WELD, "Ροδέλα / Παξιμάδι", "وردة / صامولة", "روذيلا / باكسماذي"),
        w(G_WELD, "Διατομή U", "قطاع حديد حرف U", "ذياتومي أو"),
        w(G_WELD, "Γωνιακός σίδηρος (L)", "زاوية حديد حرف L", "غونياكوس سيذيروس"),
        w(G_WELD, "Κοιλοδοκός", "قطاع مربع / مستطيل مفرّغ", "كيلوذوكوس"),
        w(G_WELD, "Αντιανέμια / Χιαστί", "رباط تقوية / شكّال", "أندي-أنيميا / خياستي"),
        w(G_WELD, "Χαλύβδινο ζευκτό", "جمالون حديدي", "خاليفذينو زيفكتو"),
        s(G_WELD, "Σφίξτε τις βίδες με ρυθμισμένο ροπόκλειδο.", "شدّ المسامير بمفتاح عزم معاير."),
        s(G_WELD, "Καθαρίστε τη σκωρία από τη ραφή πριν τον έλεγχο.", "نظّف خبث اللحام قبل الفحص."),

        // BBS
        w(G_BBS, "Κύριος οπλισμός", "السيخ الرئيسي", "كيريوس أوبليسموس"),
        w(G_BBS, "Οπλισμός διανομής", "حديد التوزيع", "أوبليسموس ذيانوميس"),
        w(G_BBS, "Επιπλέον άνω οπλισμός", "حديد إضافي علوي", "إبيبليون أنو أوبليسموس"),
        w(G_BBS, "Σπασμένη ράβδος", "سيخ مكسّح", "سباسميني رافذوس"),
        w(G_BBS, "Οπλισμός συστολής", "حديد الانكماش", "أوبليسموس سيستوليس"),
        w(G_BBS, "Κωδικός ράβδου", "رمز / رقم السيخ في الجدول", "كوذيكوس رافذو"),
        w(G_BBS, "Μήκος κοπής", "طول القص للسيخ", "ميكوس كوبيس"),
        w(G_BBS, "Ακτίνα κάμψης", "نصف قطر الثني", "أكتينا كامبسيس"),
        w(G_BBS, "Μήκος γάντζου", "زيادة العكفة / الخطّاف", "ميكوس غاندزو"),
        w(G_BBS, "Βάρος ανά μέτρο (kg/m)", "الوزن للمتر الطولي", "فاروس أنا ميترو"),
        w(G_BBS, "Συνολικό βάρος (τόνοι)", "الوزن الإجمالي بالطن", "سينوليكو فاروس"),
        w(G_BBS, "Μηχανικός σύνδεσμος (coupler)", "وصلة ميكانيكية للأسياخ", "ميخانيكوس سينذيسموس"),
        w(G_BBS, "Ετικέτα δέσμης", "بطاقة تعريف حزمة الحديد", "إتيكيتا ذيزميس"),
        s(G_BBS, "Ελέγξτε τη ράβδο B12 στον πίνακα οπλισμού.", "راجع السيخ B12 في جدول التفريد."),
        s(G_BBS, "Μην βάζετε όλες τις υπερκαλύψεις στην ίδια τομή.", "لا تضع جميع وصلات التراكب في نفس المقطع."),

        // Units & surveying
        w(G_UNITS, "Χιλιοστό (mm)", "مليمتر", "خيليوستو"),
        w(G_UNITS, "Εκατοστό (cm)", "سنتيمتر", "إكاتوستو"),
        w(G_UNITS, "Τετραγωνικό μέτρο (m²)", "متر مربع", "تيتراغونيكو ميترو"),
        w(G_UNITS, "Κυβικό μέτρο (m³)", "متر مكعب", "كيفيكو ميترو"),
        w(G_UNITS, "Κλίση", "الميل / الانحدار", "كليسي"),
        w(G_UNITS, "Σημείο αναφοράς (BM)", "نقطة مرجعية للمناسيب", "سيميو أنافوراس"),
        w(G_UNITS, "Στάθμη αναφοράς", "منسوب الصفر المرجعي", "ستاثمي أنافوراس"),
        w(G_UNITS, "Βέλος τομής", "سهم اتجاه القطاع", "فيلوس توميس"),
        w(G_UNITS, "Διαγράμμιση", "التهشير في المخطط", "ذياغراميسي"),
        w(G_UNITS, "Διακεκομμένη γραμμή", "خط متقطع / مخفي", "ذياكيكوميني غرامي"),
        w(G_UNITS, "Βέλος Βορρά", "سهم الشمال", "فيلوس فورا"),
        w(G_UNITS, "Προμέτρηση / Πίνακας ποσοτήτων", "جدول الكميات والمواصفات", "بروميتريسي"),
        w(G_UNITS, "Τοπογραφικό διάγραμμα", "مخطط الموقع العام", "توبوغرافيكو ذياغراما"),
        w(G_UNITS, "Ορθή γωνία (90°)", "زاوية قائمة", "أورثي غونيا"),
        w(G_UNITS, "Διαγώνιος", "القطر / الضلع المائل", "ذياغونيوس"),
        w(G_UNITS, "Περίμετρος", "المحيط", "بيريميتروس"),
        w(G_UNITS, "Γεωδαιτικός σταθμός", "جهاز المحطة الشاملة", "غيوذيتيكوس ستاثموس"),
        s(G_UNITS, "Μετρήστε τη διαγώνιο για να ελέγξετε την ορθή γωνία.", "قِس القطر للتأكد من الزاوية القائمة."),
        s(G_UNITS, "Ελέγξτε το πάχος της πλάκας και την τελική στάθμη.", "تحقق من سماكة البلاطة والمنسوب النهائي."),

        // Dialogue
        s(G_DIALOGUE, "Περιμένετε το σήμα του χειριστή γερανού.", "انتظر إشارة عامل الونش قبل الرفع."),
        s(G_DIALOGUE, "Έχουμε άδεια θερμών εργασιών για συγκόλληση;", "هل لدينا تصريح عمل ساخن للحام؟"),
        s(G_DIALOGUE, "Είναι σημείο ελέγχου· μην το κλείσετε ακόμα.", "هذه نقطة استلام إلزامية؛ لا تغلق الآن."),
        s(G_DIALOGUE, "Ελέγξτε την ετικέτα της δέσμης πριν τη μεταφορά.", "تحقق من بطاقة الحزمة قبل النقل."),
        s(G_DIALOGUE, "Ρυθμίστε το καλούπι δύο εκατοστά πιο ίσια.", "عدّل استقامة الشدّة الخشبية سنتيمترين."),
        s(G_DIALOGUE, "Ας κάνουμε την πρωινή ενημέρωση ασφαλείας.", "لنبدأ إيجاز السلامة الصباحي."),
        s(G_DIALOGUE, "Σημαδέψτε καθαρά τον άξονα C με σπάγκο.", "حدّد المحور C بوضوح بخيط الطباشير."),
        s(G_DIALOGUE, "Μην περνάτε ποτέ κάτω από το φορτίο.", "لا تمرّ أبداً تحت الحمل المرفوع."),
        s(G_DIALOGUE, "Ευχαριστώ που εντοπίσατε τη διαφορά στο σχέδιο.", "شكراً لاكتشافك التعارض في المخطط."),
        s(G_DIALOGUE, "Πόσα μέτρα σίδερο δεκαέξι έμειναν στην αποθήκη;", "كم متراً من حديد 16 ملم تبقى في المخزن؟"),

        // Quality
        w(G_QUALITY, "Δοκίμιο σκυροδέματος", "عينة مكعب خرساني للفحص", "ذوكيميو سكيروذيماتوس"),
        w(G_QUALITY, "Κώνος κάθισης", "مخروط اختبار الهبوط", "كونوس كاثيسيس"),
        w(G_QUALITY, "Θλιπτική αντοχή", "مقاومة الضغط للخرسانة", "ثليبتيكي أندوخي"),
        w(G_QUALITY, "Μεμβράνη υγρασίας", "عازل رطوبة أسفل الصبة", "ميمفراني إيغراسياس"),
        w(G_QUALITY, "Αρμός διαστολής", "فاصل تمدّد", "أرموس ذياستوليس"),
        w(G_QUALITY, "Αρμός σκυροδέτησης", "فاصل صبّ", "أرموس سكيروذيتيسيس"),
        w(G_QUALITY, "Φωλιά / Κενό μπετού", "تعشيش الخرسانة", "فوليا مبيتو"),
        w(G_QUALITY, "Απόμιξη", "انفصال حبيبي للخرسانة", "أبوميكسي"),
        w(G_QUALITY, "Συμπύκνωση", "دمك الخرسانة", "سيمبيكنوسي"),
        w(G_QUALITY, "Σειρά σκυροδέτησης", "ترتيب خطوات الصبّ", "سيرا سكيروذيتيسيس"),
        w(G_QUALITY, "Πιστοποιητικό δοκιμών", "شهادة اختبار ومطابقة", "بيستوبييتيكو ذوكيمون"),
        w(G_QUALITY, "Λίστα ελέγχου πριν το μπετόν", "قائمة فحص ما قبل الصبّ", "ليستا إلينخو"),
        s(G_QUALITY, "Πάρτε τρία δοκίμια από κάθε βαρέλα μπετού.", "خذ ثلاث عينات من كل خلاطة."),
        s(G_QUALITY, "Ελέγξτε για κενά μετά το ξεκαλούπωμα.", "افحص للتأكد من عدم وجود تعشيش بعد فك الشدّة."),
    )
}
