package com.example.data.lexicon

import com.example.data.lexicon.LifeTopicsData.s
import com.example.data.lexicon.LifeTopicsData.w

/**
 * Specialized Architecture, Steelwork, Blueprint Reading, Consultation, and
 * Engineer-Worker Communication vocabulary pack for EL, DE, and ES.
 */
internal object LifeTopicsArchSteelB {

    private const val G_STEEL = "المعمار وأعمال الحديد والتسليح"
    private const val G_BLUEPRINT = "قراءة المخططات والرسومات الهندسية"
    private const val G_CONSULT = "الاستشارة المعمارية والاجتماعات"
    private const val G_COMM = "التواصل بين المهندس والعامل"
    private const val G_SAFETY = "الأدوات والسلامة في الموقع"

    val el = listOf(
        // Steelwork & Rebar
        w(G_STEEL, "Οπλισμός / Σίδερα σκυροδέματος", "حديد التسليح", "أوبليسموس"),
        w(G_STEEL, "Δομικός χάλυβας", "الحديد الإنشائي", "ذوميكوس خاليفاس"),
        w(G_STEEL, "Συνδετήρας (τσέρκι)", "كانة / حديد الكانات", "سينذيتيراس (تسيركي)"),
        w(G_STEEL, "Κλωβός οπλισμού", "قفص التسليح الحديدي", "كلوفوس أوبليسمو"),
        w(G_STEEL, "Δομικό πλέγμα", "شبكة حديد ملحومة", "ذوميكو بليغما"),
        w(G_STEEL, "Σύρμα δεσίματος", "سلك تربيط الحديد", "سيرما ذيسيماتوس"),
        w(G_STEEL, "Κούρμπα / Κάμψη", "ثني / تكسيح الحديد", "كوربا / كامبسي"),
        w(G_STEEL, "Υπερκάλυψη", "وصلة تراكب الأسياخ", "إبيركاليبسي"),
        w(G_STEEL, "Επικάλυψη σκυροδέματος", "الغطاء الخرساني", "إبيكاليبسي سكيروذيماتوس"),
        w(G_STEEL, "Αποστάτης", "بسكوت خرساني / فاصل", "أبوستاتيس"),
        w(G_STEEL, "Διάμετρος ράβδου", "قطر السيخ", "ذياميتروس رافذو"),
        w(G_STEEL, "Απόσταση ράβδων", "المسافة بين الأسياخ", "أبوستانسي رافذون"),
        w(G_STEEL, "Υποστύλωμα / Κολώνα", "عمود خرساني / حديدي", "إبوستيلوما / كولونا"),
        w(G_STEEL, "Δοκός / Δοκάρι", "كمرة / جسر إنشائي", "ذوكوس / ذوكاري"),
        w(G_STEEL, "Πλάκα", "بلاطة / سقف خرساني", "بلاكا"),
        w(G_STEEL, "Θεμελίωση", "أساسات / قواعد", "ثيميليوسي"),
        w(G_STEEL, "Αγκύριο", "مسمار تثبيت (أنكور)", "أنغيريو"),
        w(G_STEEL, "Ξυλότυπος / Καλούπι", "الشدّة الخشبية / القالب", "كسيلوتيبوس / كالوبي"),
        w(G_STEEL, "Σκυροδέτηση", "صبّ الخرسانة", "سكيروذيتيسي"),
        w(G_STEEL, "Συγκόλληση", "لحام الحديد", "سينغوليسي"),
        w(G_STEEL, "Σιδεράς", "حدّاد مسلح", "سيذيراس"),

        // Blueprints
        w(G_BLUEPRINT, "Σχέδιο / Κάτοψη", "مخطط هندسي / مسقط أفقي", "سخيذيو / كاتوبسي"),
        w(G_BLUEPRINT, "Στατικό σχέδιο", "مخطط إنشائي", "ستاتيكو سخيذيو"),
        w(G_BLUEPRINT, "Όψη", "واجهة معمارية", "أوبسي"),
        w(G_BLUEPRINT, "Τομή", "مقطع عرضي / قطاع", "تومي"),
        w(G_BLUEPRINT, "Κλίμακα", "مقياس الرسم", "كليماكا"),
        w(G_BLUEPRINT, "Γραμμή διάστασης", "خط الأبعاد", "غرامي ذياستاسيس"),
        w(G_BLUEPRINT, "Άξονας", "محور إنشائي", "أكسوناس"),
        w(G_BLUEPRINT, "Αριθμός αναθεώρησης", "رقم التعديل / الإصدار", "أريثموس أناثيوريسيس"),
        w(G_BLUEPRINT, "Υπόμνημα", "مفتاح الرموز", "إبومنيما"),
        w(G_BLUEPRINT, "Πίνακας οπλισμού", "جدول تفريد الحديد", "بيناكας أوبليسمو"),
        w(G_BLUEPRINT, "Ανοχή", "حدّ السماحية", "أنوخي"),
        w(G_BLUEPRINT, "Φέρων τοίχος", "جدار حامل", "فيرون تيخوس"),
        s(G_BLUEPRINT, "Ελέγξτε πάντα την τελευταία αναθεώρηση πριν κόψετε σίδερα.", "تحقق دائماً من أحدث نسخة قبل قصّ الحديد."),
        s(G_BLUEPRINT, "Η κλίμακα αυτού του σχεδίου είναι ένα προς πενήντα.", "مقياس الرسم في هذا المخطط هو واحد إلى خمسين."),

        // Consultation
        w(G_CONSULT, "Αρχιτεκτονική συμβουλή", "استشارة معمارية", "أرخيتيكتونيكي سيمفولي"),
        w(G_CONSULT, "Στατική επάρκεια", "السلامة الإنشائية", "ستاتيكي إباركيا"),
        w(G_CONSULT, "Υπολογισμός φορτίων", "حساب الأحمال", "إبولوغيزموس فورتيون"),
        w(G_CONSULT, "Τροποποίηση μελέτης", "تعديل التصميم", "تروبوبئيسي ميليتيس"),
        w(G_CONSULT, "Οικοδομική άδεια", "رخصة بناء", "إيكوذوميكي أذيا"),
        w(G_CONSULT, "Επιθεώρηση / Έλεγχος", "فحص / استلام هندسي", "إبيثيوريسي / إلينخوس"),
        w(G_CONSULT, "Εκτίμηση κόστους", "تقدير التكلفة", "إكتيميسي كوستوس"),
        s(G_CONSULT, "Προτείνουμε να αυξήσουμε το ύψος της δοκού.", "نوصي بزيادة ارتفاع الكمرة."),
        s(G_CONSULT, "Χρειαζόμαστε έγκριση του πελάτη πριν προχωρήσουμε.", "نحتاج موافقة العميل قبل المتابعة."),

        // Engineer <-> Worker Communication
        s(G_COMM, "Παρακαλώ ελέγξτε το σχέδιο πριν κόψετε τις ράβδους.", "من فضلك راجع المخطط قبل قصّ الأسياخ."),
        s(G_COMM, "Κρατήστε τέσσερα εκατοστά επικάλυψη από όλες τις πλευρές.", "حافظ على غطاء خرساني 4 سم من جميع الجهات."),
        s(G_COMM, "Η υπερκάλυψη εδώ είναι πολύ μικρή, μεγαλώστε την.", "التراكب هنا قصير جداً، قم بزيادته."),
        s(G_COMM, "Δέστε καλά κάθε διασταύρωση με σύρμα.", "اربط كل تقاطع جيداً بالسلك."),
        s(G_COMM, "Βάλτε τους συνδετήρες κάθε δεκαπέντε εκατοστά.", "ضع الكانات كل 15 سنتيمتراً."),
        s(G_COMM, "Σταματήστε το μπετόν μέχρι να ελέγξω τον οπλισμό.", "أوقف صب الخرسانة حتى أفحص التسليح."),
        s(G_COMM, "Είναι η κολώνα απόλυτα κατακόρυφη;", "هل العمود رأسي وموزون تماماً؟"),
        s(G_COMM, "Μετακινήστε τον κλωβό πέντε εκατοστά αριστερά.", "أزح القفص 5 سم إلى اليسار."),
        s(G_COMM, "Μπορείτε να επαναλάβετε τη μέτρηση, παρακαλώ;", "هل يمكنك إعادة القياس من فضلك؟"),
        s(G_COMM, "Εξαιρετική δουλειά στην πλάκα, όλα συμφωνούν με το σχέδιο.", "عمل رائع في البلاطة، كل شيء مطابق للمخطط."),

        // Tools & Safety
        w(G_SAFETY, "Κράνος ασφαλείας", "خوذة السلامة", "كرانوس أسفالياس"),
        w(G_SAFETY, "Γιλέκο ασφαλείας", "سترة السلامة العاكسة", "غيليكو أسفالياس"),
        w(G_SAFETY, "Μέτρο", "شريط قياس (متر)", "ميترو"),
        w(G_SAFETY, "Αλφάδι λέιζερ", "ميزان ليزر", "ألفاذي ليزر"),
        w(G_SAFETY, "Σκαλωσιά", "سقالة بناء", "سكالوسيا"),
        w(G_SAFETY, "Γερανός", "رافعة برجية (ونش)", "غيرانوس"),
        s(G_SAFETY, "Φοράτε πάντα το κράνος και τα γάντια σας στο εργοτάξιο.", "ارتدِ دائماً خوذتك وقفازاتك في الموقع."),
    )

    val de = listOf(
        // Steelwork & Rebar
        w(G_STEEL, "Bewehrungsstahl", "حديد التسليح", "بيفيرونغس-شتال"),
        w(G_STEEL, "Baustahl", "الحديد الإنشائي", "باو-شتال"),
        w(G_STEEL, "Bügel", "كانة / حديد الكانات", "بُوغل"),
        w(G_STEEL, "Bewehrungskorb", "قفص التسليح الحديدي", "بيفيرونغس-كورب"),
        w(G_STEEL, "Baustahlmatte", "شبكة حديد ملحومة", "باو-شتال-ماتيه"),
        w(G_STEEL, "Bindedraht / Rödeldraht", "سلك تربيط الحديد", "بينديه-درات"),
        w(G_STEEL, "Biegen", "ثني / تكسيح الحديد", "بيغن"),
        w(G_STEEL, "Übergreifungsstoß", "وصلة تراكب الأسياخ", "أوبَرغرايفونغس-شتوس"),
        w(G_STEEL, "Betondeckung", "الغطاء الخرساني", "بيتون-ديكونغ"),
        w(G_STEEL, "Abstandhalter", "بسكوت خرساني / فاصل", "أبشتاند-هالتر"),
        w(G_STEEL, "Stabdurchmesser", "قطر السيخ", "شتاب-دورخ-ميسَر"),
        w(G_STEEL, "Stababstand", "المسافة بين الأسياخ", "شتاب-أبشتاند"),
        w(G_STEEL, "Stahlträger (I-Träger)", "كمرة حديدية على شكل I", "شتال-تريغر"),
        w(G_STEEL, "Stütze / Säule", "عمود خرساني / حديدي", "شتُتسيه / زويله"),
        w(G_STEEL, "Unterzug / Balken", "كمرة / جسر إنشائي", "أونتر-تسوغ / بالكن"),
        w(G_STEEL, "Deckenplatte", "بلاطة / سقف خرساني", "ديكن-بلاتيه"),
        w(G_STEEL, "Fundament", "أساسات / قاعدة خرسانية", "فوندامنت"),
        w(G_STEEL, "Ankerbolzen", "مسمار تثبيت (أنكور)", "أنكر-بولتسن"),
        w(G_STEEL, "Schalung", "الشدّة الخشبية / القالب", "شالونغ"),
        w(G_STEEL, "Betonieren", "صبّ الخرسانة", "بيتونييرن"),
        w(G_STEEL, "Schweißen", "لحام الحديد", "شفايسن"),
        w(G_STEEL, "Eisenflechter", "حدّاد مسلح", "آيزن-فليختر"),

        // Blueprints
        w(G_BLUEPRINT, "Bauzeichnung / Plan", "مخطط هندسي / رسم بناء", "باو-تسايخنونغ"),
        w(G_BLUEPRINT, "Statikplan / Bewehrungsplan", "مخطط إنشائي / تسليح", "شتاتيك-بلان"),
        w(G_BLUEPRINT, "Grundriss", "مسقط أفقي / مخطط الطابق", "غروند-ريس"),
        w(G_BLUEPRINT, "Ansicht", "واجهة معمارية", "آنزيخت"),
        w(G_BLUEPRINT, "Schnitt", "مقطع عرضي / قطاع", "شنيت"),
        w(G_BLUEPRINT, "Maßstab", "مقياس الرسم", "ماس-شتاب"),
        w(G_BLUEPRINT, "Maßlinie", "خط الأبعاد", "ماس-لينييه"),
        w(G_BLUEPRINT, "Achse", "محور إنشائي", "أكسيه"),
        w(G_BLUEPRINT, "Revisionsnummer", "رقم التعديل / الإصدار", "ريفيزيونز-نومر"),
        w(G_BLUEPRINT, "Legende", "مفتاح الرموز", "ليغينديه"),
        w(G_BLUEPRINT, "Stahlliste", "جدول تفريد الحديد", "شتال-ليستيه"),
        w(G_BLUEPRINT, "Toleranz", "حدّ السماحية", "توليرانتس"),
        w(G_BLUEPRINT, "Detailzeichnung", "رسم تفصيلي", "ديتيل-تسايخنونغ"),
        w(G_BLUEPRINT, "Tragende Wand", "جدار حامل", "تراغنديه فاند"),
        s(G_BLUEPRINT, "Prüfen Sie immer die neueste Revision vor dem Schneiden.", "تحقق دائماً من أحدث نسخة قبل القصّ."),
        s(G_BLUEPRINT, "Der Maßstab dieses Plans ist eins zu fünfzig.", "مقياس الرسم في هذا المخطط هو واحد إلى خمسين."),

        // Consultation
        w(G_CONSULT, "Architekturberatung", "استشارة معمارية", "آرخيتيكتور-بيراتونغ"),
        w(G_CONSULT, "Standsicherheit", "السلامة الإنشائية", "شتاند-زيخرهايت"),
        w(G_CONSULT, "Lastberechnung", "حساب الأحمال", "لاست-بيريخنونغ"),
        w(G_CONSULT, "Planungsänderung", "تعديل على التصميم", "بلانونغس-إندرونغ"),
        w(G_CONSULT, "Baugenehmigung", "رخصة بناء", "باو-غينيميغونغ"),
        w(G_CONSULT, "Abnahme / Prüfung", "فحص / استلام هندسي", "أبناميه / بروفونغ"),
        w(G_CONSULT, "Kostenschätzung", "تقدير التكلفة", "كوستن-شيتسونغ"),
        w(G_CONSULT, "Materialfreigabe", "اعتماد المواد", "ماتيريال-فرايغابه"),
        s(G_CONSULT, "Wir empfehlen, die Höhe des Unterzugs zu vergrößern.", "نوصي بزيادة ارتفاع الكمرة."),
        s(G_CONSULT, "Entspricht dieses Stahlprofil den Vorgaben?", "هل يطابق هذا القطاع الحديدي المواصفات؟"),
        s(G_CONSULT, "Wir brauchen die Freigabe des Bauherrn vor der Änderung.", "نحتاج موافقة المالك قبل التعديل."),

        // Engineer <-> Worker Communication
        s(G_COMM, "Bitte prüfen Sie den Plan, bevor Sie den Stahl schneiden.", "يرجى مراجعة المخطط قبل قصّ الحديد."),
        s(G_COMM, "Halten Sie vier Zentimeter Betondeckung auf allen Seiten.", "حافظ على غطاء خرساني 4 سم من جميع الجهات."),
        s(G_COMM, "Die Überlappung ist hier zu kurz, bitte verlängern.", "التراكب هنا قصير جداً، يرجى إطالته."),
        s(G_COMM, "Rödeln Sie jede Kreuzung fest zusammen.", "اربط كل تقاطع بإحكام بسلك التربيط."),
        s(G_COMM, "Setzen Sie die Bügel alle fünfzehn Zentimeter.", "ضع الكانات كل 15 سنتيمتراً."),
        s(G_COMM, "Stoppen Sie das Betonieren, bis ich die Bewehrung geprüft habe.", "أوقف صب الخرسانة حتى أفحص التسليح."),
        s(G_COMM, "Steht die Stütze genau im Lot?", "هل العمود موزون تماماً بالشاقول؟"),
        s(G_COMM, "Schieben Sie diesen Korb fünf Zentimeter nach links.", "أزح هذا القفص 5 سم إلى اليسار."),
        s(G_COMM, "Können Sie das Maß bitte wiederholen?", "هل يمكنك إعادة القياس من فضلك؟"),
        s(G_COMM, "Sehr gute Arbeit an der Decke, alles stimmt mit dem Plan.", "عمل رائع في السقف، كل شيء مطابق للمخطط."),
        s(G_COMM, "Melden Sie sich sofort, wenn etwas im Plan unklar ist.", "أبلغني فوراً إن كان هناك شيء غير واضح في المخطط."),

        // Tools & Safety
        w(G_SAFETY, "Schutzhelm", "خوذة السلامة", "شوتس-هيلم"),
        w(G_SAFETY, "Warnweste", "سترة السلامة العاكسة", "فارن-فيستيه"),
        w(G_SAFETY, "Sicherheitsschuhe", "حذاء سلامة بمقدمة حديدية", "زيخرهايتس-شوهيه"),
        w(G_SAFETY, "Maßband", "شريط قياس (متر)", "ماس-باند"),
        w(G_SAFETY, "Laserwasserwaage", "ميزان ليزر", "ليزر-فاسَر-فاغه"),
        w(G_SAFETY, "Senklot", "خيط الشاقول", "زينك-لوت"),
        w(G_SAFETY, "Bolzenschneider", "قطّاعة حديد", "بولتسن-شنايدر"),
        w(G_SAFETY, "Gerüst", "سقالة بناء", "غيرُست"),
        w(G_SAFETY, "Baukran", "رافعة برجية (ونش)", "باو-كران"),
        s(G_SAFETY, "Tragen Sie auf der Baustelle immer Helm und Handschuhe.", "ارتدِ دائماً الخوذة والقفازات في موقع البناء."),
    )

    val es = listOf(
        // Steelwork & Rebar
        w(G_STEEL, "Acero de refuerzo / Varilla", "حديد التسليح (سيخ)", "أثيرو دي ريفويرثو / فارييا"),
        w(G_STEEL, "Acero estructural", "الحديد الإنشائي", "أثيرو إستروكتورال"),
        w(G_STEEL, "Estribo", "كانة / حديد الكانات", "إستريبو"),
        w(G_STEEL, "Armadura / Jaula de acero", "قفص التسليح الحديدي", "أرمادورا / خاولا"),
        w(G_STEEL, "Malla electrosoldada", "شبكة حديد ملحومة", "مايا إليكتروسولدادا"),
        w(G_STEEL, "Alambre de amarre", "سلك تربيط الحديد", "ألامبريه دي أمارّيه"),
        w(G_STEEL, "Doblado de acero", "ثني / تكسيح الحديد", "دوبلادو دي أثيرو"),
        w(G_STEEL, "Traslape / Solape", "وصلة تراكب الأسياخ", "تراسلابيه / سولابيه"),
        w(G_STEEL, "Recubrimiento de hormigón", "الغطاء الخرساني", "ريكوبريمينتو"),
        w(G_STEEL, "Separador", "بسكوت خرساني / فاصل", "سيبارادور"),
        w(G_STEEL, "Diámetro de la barra", "قطر السيخ", "دياميترو دي لا بارا"),
        w(G_STEEL, "Espaciamiento", "المسافة بين الأسياخ", "إسباثيامينتو"),
        w(G_STEEL, "Viga I / Perfil metálico", "كمرة حديدية", "فيغا آي"),
        w(G_STEEL, "Columna / Pilar", "عمود خرساني / حديدي", "كولومنا / بيلار"),
        w(G_STEEL, "Viga", "كمرة / جسر إنشائي", "فيغا"),
        w(G_STEEL, "Losa", "بلاطة / سقف خرساني", "لوسا"),
        w(G_STEEL, "Cimentación / Zapata", "أساسات / قاعدة خرسانية", "ثيمينتاثيون / ثاباتا"),
        w(G_STEEL, "Perno de anclaje", "مسمار تثبيت (أنكور)", "بيرنو دي أنكلاخيه"),
        w(G_STEEL, "Encofrado", "الشدّة الخشبية / القالب", "إنكوفرادو"),
        w(G_STEEL, "Vaciado de hormigón", "صبّ الخرسانة", "باثيادو دي أورميغون"),
        w(G_STEEL, "Soldadura", "لحام الحديد", "سولدادورا"),
        w(G_STEEL, "Ferrallista / Fierrero", "حدّاد مسلح", "فيراييستا / فييريرو"),

        // Blueprints
        w(G_BLUEPRINT, "Plano de obra", "مخطط هندسي / تنفيذي", "بلانو دي أوبرا"),
        w(G_BLUEPRINT, "Plano estructural", "مخطط إنشائي", "بلانو إستروكتورال"),
        w(G_BLUEPRINT, "Planta", "مسقط أفقي / مخطط الطابق", "بلانتا"),
        w(G_BLUEPRINT, "Alzado / Fachada", "واجهة معمارية", "ألثادو / فاتشادا"),
        w(G_BLUEPRINT, "Corte / Sección", "مقطع عرضي / قطاع", "كورتيه / سيكثيون"),
        w(G_BLUEPRINT, "Escala", "مقياس الرسم", "إسكالا"),
        w(G_BLUEPRINT, "Línea de cota", "خط الأبعاد", "لينيا دي كوتا"),
        w(G_BLUEPRINT, "Eje estructural", "محور إنشائي", "إيخيه إستروكتورال"),
        w(G_BLUEPRINT, "Número de revisión", "رقم التعديل / الإصدار", "نوميرو دي ريفيزيون"),
        w(G_BLUEPRINT, "Leyenda / Símbolo", "مفتاح الرموز", "لييندا / سيمبولو"),
        w(G_BLUEPRINT, "Planilla de hierros", "جدول تفريد الحديد", "بلانييا دي ييروس"),
        w(G_BLUEPRINT, "Tolerancia", "حدّ السماحية", "توليرانثيا"),
        w(G_BLUEPRINT, "Plano de detalle", "رسم تفصيلي", "بلانو دي ديتاييه"),
        w(G_BLUEPRINT, "Muro de carga", "جدار حامل", "مورو دي كارغا"),
        s(G_BLUEPRINT, "Revisa siempre la última revisión antes de cortar las varillas.", "تحقق دائماً من أحدث نسخة قبل قصّ الأسياخ."),
        s(G_BLUEPRINT, "La escala de este plano es uno en cincuenta.", "مقياس الرسم في هذا المخطط هو واحد إلى خمسين."),

        // Consultation
        w(G_CONSULT, "Asesoría arquitectónica", "استشارة معمارية", "أسيسوريا أركيتيكتونيكا"),
        w(G_CONSULT, "Seguridad estructural", "السلامة الإنشائية", "سيغوريداد إستروكتورال"),
        w(G_CONSULT, "Cálculo de cargas", "حساب الأحمال", "كالكولو دي كارغاس"),
        w(G_CONSULT, "Cambio de diseño", "تعديل على التصميم", "كامبيو دي ديسينيو"),
        w(G_CONSULT, "Licencia de obra", "رخصة بناء", "ليثينثيا دي أوبرا"),
        w(G_CONSULT, "Inspección / Supervisión", "فحص / استلام هندسي", "إنسبكثيون"),
        w(G_CONSULT, "Presupuesto", "تقدير التكلفة", "بريسوبويستو"),
        w(G_CONSULT, "Aprobación de material", "اعتماد المواد", "أبروباثيون دي ماتيريال"),
        s(G_CONSULT, "Recomendamos aumentar el peralte de la viga.", "نوصي بزيادة ارتفاع الكمرة."),
        s(G_CONSULT, "¿Este perfil de acero cumple con las especificaciones?", "هل يطابق هذا القطاع الحديدي المواصفات؟"),
        s(G_CONSULT, "Necesitamos la aprobación del cliente antes de hacer el cambio.", "نحتاج موافقة العميل قبل تنفيذ التعديل."),

        // Engineer <-> Worker Communication
        s(G_COMM, "Por favor, revisa el plano antes de cortar las varillas.", "من فضلك راجع المخطط قبل قصّ الأسياخ."),
        s(G_COMM, "Mantén cuatro centímetros de recubrimiento en todos los lados.", "حافظ على غطاء خرساني 4 سم من جميع الجوانب."),
        s(G_COMM, "El traslape aquí está muy corto; por favor alárgalo.", "التراكب هنا قصير جداً؛ من فضلك قم بإطالته."),
        s(G_COMM, "Amarra bien cada cruce con alambre.", "اربط كل تقاطع بإحكام بالسلك."),
        s(G_COMM, "Coloca los estribos cada quince centímetros.", "ضع الكانات كل 15 سنتيمتراً."),
        s(G_COMM, "Detén el vaciado hasta que revise el acero.", "أوقف الصبّ حتى أفحص الحديد."),
        s(G_COMM, "¿Está la columna completamente a plomo?", "هل العمود رأسي وموزون تماماً؟"),
        s(G_COMM, "Mueve esta jaula cinco centímetros hacia la izquierda.", "أزح هذا القفص 5 سم إلى اليسار."),
        s(G_COMM, "¿Puedes repetir la medida, por favor?", "هل يمكنك إعادة القياس من فضلك؟"),
        s(G_COMM, "Buen trabajo en la losa, todo coincide con el plano.", "عمل ممتاز في البلاطة، كل شيء مطابق للمخطط."),
        s(G_COMM, "Avísame enseguida si ves alguna duda en el plano.", "أبلغني فوراً إن لاحظت أي تعارض في المخطط."),

        // Tools & Safety
        w(G_SAFETY, "Casco de seguridad", "خوذة السلامة", "كاسكو دي سيغوريداد"),
        w(G_SAFETY, "Chaleco reflectante", "سترة السلامة العاكسة", "تشاليكو ريفليكتانتيه"),
        w(G_SAFETY, "Botas de punta de acero", "حذاء سلامة بمقدمة حديدية", "بوتاس دي بونتا دي أثيرو"),
        w(G_SAFETY, "Cinta métrica", "شريط قياس (متر)", "ثينتا ميتريكا"),
        w(G_SAFETY, "Nivel láser", "ميزان ليزر", "نيفيل لاسر"),
        w(G_SAFETY, "Plomada", "خيط الشاقول", "بلومادا"),
        w(G_SAFETY, "Cortadora de varillas", "قطّاعة حديد", "كورتادورا دي فاريياس"),
        w(G_SAFETY, "Andamio", "سقالة بناء", "أنداميو"),
        w(G_SAFETY, "Grúa torre", "رافعة برجية (ونش)", "غروا تورّيه"),
        s(G_SAFETY, "Usa siempre tu casco y guantes en la obra.", "ارتدِ دائماً خوذتك وقفازاتك في الموقع."),
    )
}
