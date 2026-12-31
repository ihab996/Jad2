package com.example.data.lexicon

import com.example.data.lexicon.LifeTopicsData.s
import com.example.data.lexicon.LifeTopicsData.w

/**
 * Specialized Work & Construction vocabulary pack focusing on:
 * - Architectural & structural steelwork / rebar reinforcement
 * - Reading engineering drawings & blueprints
 * - Architectural consultation & project meetings
 * - Practical communication between engineer and site worker
 * - Site tools & safety
 *
 * Covers EN, NL, FR here; EL, DE, ES live in [LifeTopicsArchSteelB].
 */
internal object LifeTopicsArchSteelPack {

    fun forLang(langCode: String): List<LifeTopicItem> = when (langCode) {
        "en" -> en
        "nl" -> nl
        "fr" -> fr
        "el" -> LifeTopicsArchSteelB.el
        "de" -> LifeTopicsArchSteelB.de
        "es" -> LifeTopicsArchSteelB.es
        else -> en
    }

    private const val G_STEEL = "المعمار وأعمال الحديد والتسليح"
    private const val G_BLUEPRINT = "قراءة المخططات والرسومات الهندسية"
    private const val G_CONSULT = "الاستشارة المعمارية والاجتماعات"
    private const val G_COMM = "التواصل بين المهندس والعامل"
    private const val G_SAFETY = "الأدوات والسلامة في الموقع"

    private val en = listOf(
        // Steelwork & Rebar
        w(G_STEEL, "Rebar / Reinforcing bar", "حديد التسليح (سيخ حديد)", "ريبار / ريينفورسنغ بار"),
        w(G_STEEL, "Structural steel", "الحديد الإنشائي", "ستراكتشرال ستيل"),
        w(G_STEEL, "Stirrup / Link", "كانة / حديد الكانات", "ستيرَب / لينك"),
        w(G_STEEL, "Rebar cage", "قفص التسليح الحديدي", "ريبار كيج"),
        w(G_STEEL, "Welded wire mesh", "شبكة حديد ملحومة", "ويلدد واير ميش"),
        w(G_STEEL, "Tie wire", "سلك تربيط الحديد", "تاي واير"),
        w(G_STEEL, "Bar bending", "ثني / تكسيح الحديد", "بار بيندينغ"),
        w(G_STEEL, "Lap splice / Overlap", "وصلة تراكب الأسياخ", "لاب سبلايس / أوفرلاب"),
        w(G_STEEL, "Concrete cover", "الغطاء الخرساني", "كونكريت كافر"),
        w(G_STEEL, "Spacer / Chair", "بسكوت خرساني / كرسي رفع الحديد", "سبيسر / تشير"),
        w(G_STEEL, "Bar diameter", "قطر السيخ", "بار داياميتر"),
        w(G_STEEL, "Spacing", "المسافة بين الأسياخ (التقسيط)", "سبيسينغ"),
        w(G_STEEL, "I-beam / Steel girder", "كمرة حديد على شكل I", "آي-بيم / ستيل غيردر"),
        w(G_STEEL, "Flange", "شفة الكمرة الحديدية", "فلانج"),
        w(G_STEEL, "Web", "عصب الكمرة الحديدية", "ويب"),
        w(G_STEEL, "Column", "عمود خرساني / حديدي", "كولَم"),
        w(G_STEEL, "Beam", "كمرة / جسر إنشائي", "بيم"),
        w(G_STEEL, "Slab", "بلاطة / سقف خرساني", "سلاب"),
        w(G_STEEL, "Foundation / Footing", "أساسات / قاعدة خرسانية", "فاونديشن / فوتينغ"),
        w(G_STEEL, "Shear wall", "جدار قصّ إنشائي", "شير وول"),
        w(G_STEEL, "Anchor bolt", "مسمار تثبيت (أنكور بولت)", "أنكور بولت"),
        w(G_STEEL, "Steel grade", "رتبة / نوع الحديد", "ستيل غريد"),
        w(G_STEEL, "Formwork / Shuttering", "الشدّة الخشبية / القالب", "فورم ورك / شاترينغ"),
        w(G_STEEL, "Concrete pour", "صبّ الخرسانة", "كونكريت بور"),
        w(G_STEEL, "Welding", "لحام الحديد", "ويلدينغ"),
        w(G_STEEL, "Steel fixer / Ironworker", "حدّاد مسلح", "ستيل فيكسر / آيرون ووركر"),
        w(G_STEEL, "Hook / Bend", "خطّاف / عكفة السيخ", "هوك / بيند"),
        w(G_STEEL, "Top and bottom bars", "حديد علوي وسفلي", "توب آند بوتوم بارز"),

        // Blueprints & Engineering Drawings
        w(G_BLUEPRINT, "Blueprint / Drawing", "مخطط هندسي / رسم تنفيذي", "بلوبرينت / درونغ"),
        w(G_BLUEPRINT, "Structural drawing", "مخطط إنشائي", "ستراكتشرال درونغ"),
        w(G_BLUEPRINT, "Floor plan", "مسقط أفقي / مخطط الطابق", "فلور بلان"),
        w(G_BLUEPRINT, "Elevation", "واجهة معمارية", "إليفيشن"),
        w(G_BLUEPRINT, "Cross-section", "مقطع عرضي / قطاع", "كروس-سيكشن"),
        w(G_BLUEPRINT, "Scale", "مقياس الرسم", "سكيل"),
        w(G_BLUEPRINT, "Dimension line", "خط الأبعاد / القياسات", "دايمنشن لاين"),
        w(G_BLUEPRINT, "Grid line / Axis", "محور إنشائي", "غريد لاين / أكسِس"),
        w(G_BLUEPRINT, "Centerline", "خط المنتصف", "سنتر لاين"),
        w(G_BLUEPRINT, "Title block", "بطاقة تعريف المخطط", "تايتل بلوك"),
        w(G_BLUEPRINT, "Revision number", "رقم التعديل / الإصدار", "ريفيجن نمبر"),
        w(G_BLUEPRINT, "Legend / Symbol", "مفتاح الرموز / رمز هندسي", "ليجند / سيمبول"),
        w(G_BLUEPRINT, "Bar bending schedule (BBS)", "جدول تفريد الحديد", "بار بيندينغ سكجول"),
        w(G_BLUEPRINT, "Tolerance", "حدّ السماحية المسموح به", "توليرانس"),
        w(G_BLUEPRINT, "Detail drawing", "رسم تفصيلي", "ديتيل درونغ"),
        w(G_BLUEPRINT, "As-built drawing", "مخطط الوضع المنفّذ فعلياً", "آز-بيلت درونغ"),
        w(G_BLUEPRINT, "Load-bearing wall", "جدار حامل للأحمال", "لود-بيرينغ وول"),
        w(G_BLUEPRINT, "Specification", "المواصفات الفنية", "سبيسيفيكيشن"),
        s(G_BLUEPRINT, "Always check the latest revision before cutting any rebar.", "تحقق دائماً من أحدث نسخة للمخطط قبل قصّ أي حديد."),
        s(G_BLUEPRINT, "The scale of this drawing is one to fifty.", "مقياس الرسم في هذا المخطط هو واحد إلى خمسين."),
        s(G_BLUEPRINT, "Look at section A-A for the column stirrup spacing.", "انظر إلى القطاع A-A لمعرفة توزيع كانات العمود."),

        // Architectural Consultation
        w(G_CONSULT, "Architectural consultation", "استشارة معمارية", "آركيتكتشرال كونسالتيشن"),
        w(G_CONSULT, "Structural integrity", "السلامة الإنشائية", "ستراكتشرال إنتيغريتي"),
        w(G_CONSULT, "Load calculation", "حساب الأحمال", "لود كالكوليشن"),
        w(G_CONSULT, "Design change", "تعديل على التصميم", "ديزاين تشينج"),
        w(G_CONSULT, "Feasibility study", "دراسة جدوى", "فيزابيليتي ستادي"),
        w(G_CONSULT, "Building permit", "رخصة بناء", "بيلدينغ بيرميت"),
        w(G_CONSULT, "Compliance / Building code", "الالتزام بكود البناء", "كومبلاينس / بيلدينغ كود"),
        w(G_CONSULT, "Inspection", "فحص / استلام هندسي", "إنسبكشن"),
        w(G_CONSULT, "Cost estimate", "تقدير التكلفة", "كوست إستيميت"),
        w(G_CONSULT, "Material approval", "اعتماد المواد", "ماتيريال أبروفال"),
        w(G_CONSULT, "Site visit", "زيارة ميدانية للموقع", "سايت فيزيت"),
        w(G_CONSULT, "Technical recommendation", "توصية فنية", "تيكنيكال ريكومنديشن"),
        s(G_CONSULT, "We recommend increasing the beam depth to handle the extra load.", "نوصي بزيادة عمق الكمرة لتحمّل الحمل الإضافي."),
        s(G_CONSULT, "Does this steel profile meet the project specifications?", "هل هذا القطاع الحديدي يطابق مواصفات المشروع؟"),
        s(G_CONSULT, "We need client approval before proceeding with this change.", "نحتاج إلى موافقة العميل قبل تنفيذ هذا التعديل."),
        s(G_CONSULT, "Can we schedule a joint inspection for tomorrow morning?", "هل يمكننا جدولة فحص مشترك صباح الغد؟"),
        s(G_CONSULT, "Let's review the architectural layout together with the structural team.", "لنراجع المخطط المعماري معاً بحضور الفريق الإنشائي."),

        // Engineer <-> Worker Communication
        s(G_COMM, "Please check the drawing before you cut the bars.", "من فضلك راجع المخطط قبل قصّ الأسياخ."),
        s(G_COMM, "Keep four centimeters of concrete cover on all sides.", "حافظ على غطاء خرساني قدره 4 سنتيمترات من جميع الجوانب."),
        s(G_COMM, "The overlap length here is too short; please extend it.", "طول التراكب هنا قصير جداً؛ من فضلك قُم بزيادته."),
        s(G_COMM, "Tie every intersection firmly with tie wire.", "اربط كل تقاطع بإحكام بسلك التربيط."),
        s(G_COMM, "Place the stirrups every fifteen centimeters in this zone.", "ضع الكانات كل 15 سنتيمتراً في هذه المنطقة."),
        s(G_COMM, "Stop the concrete pour until I finish checking the steel.", "أوقف صب الخرسانة حتى أنتهي من فحص الحديد."),
        s(G_COMM, "Is the column vertical and plumb?", "هل العمود رأسي وموزون بالشاقول؟"),
        s(G_COMM, "Shift this steel cage five centimeters to the left.", "أزِح قفص الحديد هذا خمسة سنتيمترات إلى اليسار."),
        s(G_COMM, "Could you repeat the measurement, please?", "هل يمكنك إعادة قراءة القياس من فضلك؟"),
        s(G_COMM, "We are missing sixteen-millimeter bars for the slab.", "ينقصنا حديد قطر 16 ملم للبلاطة."),
        s(G_COMM, "Great job on the slab reinforcement, everything matches the plan.", "عمل رائع في تسليح السقف، كل شيء مطابق للمخطط."),
        s(G_COMM, "Let me know immediately if you spot a conflict on the drawing.", "أبلغني فوراً إذا لاحظت أي تعارض في المخطط."),
        s(G_COMM, "Let's measure again from grid line B to be completely sure.", "لنقِس مجدداً من المحور B حتى نكون متأكدين تماماً."),
        s(G_COMM, "Wait for the inspector's sign-off before closing the formwork.", "انتظر اعتماد المهندس الفاحص قبل إغلاق الشدّة الخشبية."),

        // Tools & Safety
        w(G_SAFETY, "Hard hat / Safety helmet", "خوذة السلامة", "هارد هات / سيفتي هيلميت"),
        w(G_SAFETY, "Safety vest", "سترة عاكسة للسلامة", "سيفتي فيست"),
        w(G_SAFETY, "Steel-toe boots", "حذاء سلامة بمقدمة حديدية", "ستيل-تو بوتس"),
        w(G_SAFETY, "Safety harness", "حزام أمان للعمل على المرتفعات", "سيفتي هارنيس"),
        w(G_SAFETY, "Tape measure", "شريط قياس (متر)", "تيب ميجَر"),
        w(G_SAFETY, "Laser level", "ميزان ليزر", "ليزر ليفِل"),
        w(G_SAFETY, "Spirit level", "ميزان مياه", "سبيريت ليفِل"),
        w(G_SAFETY, "Plumb line", "خيط الشاقول", "بلام لاين"),
        w(G_SAFETY, "Rebar cutter", "قطّاعة حديد", "ريبار كاتر"),
        w(G_SAFETY, "Rebar bender", "ماكينة / أداة ثني الحديد", "ريبار بيندر"),
        w(G_SAFETY, "Scaffolding", "سقالة بناء", "سكافولدينغ"),
        w(G_SAFETY, "Tower crane", "رافعة برجية (ونش)", "تاور كرين"),
        s(G_SAFETY, "Please wear your helmet and gloves in the steel yard.", "يرجى ارتداء الخوذة والقفازات في ساحة الحديد."),
        s(G_SAFETY, "Keep the walkways clear and bend down any exposed wire ends.", "حافظ على الممرات خالية واثنِ أطراف الأسلاك البارزة."),
    )

    private val nl = listOf(
        // Steelwork & Rebar
        w(G_STEEL, "Wapeningsstaal", "حديد التسليح", "فابينينغس-ستال"),
        w(G_STEEL, "Betonijzer", "أسياخ حديد الخرسانة", "بيتونايزر"),
        w(G_STEEL, "Constructiestaal", "الحديد الإنشائي", "كونستروكتسي-ستال"),
        w(G_STEEL, "Beugel", "كانة / حديد الكانات", "بُوخِل"),
        w(G_STEEL, "Wapeningskorf", "قفص التسليح الحديدي", "فابينينغس-كورف"),
        w(G_STEEL, "Wapeningsnet", "شبكة حديد ملحومة", "فابينينغس-نيت"),
        w(G_STEEL, "Binddraad", "سلك تربيط الحديد", "بيند-درات"),
        w(G_STEEL, "Buigen", "ثني / تكسيح الحديد", "باوخِن"),
        w(G_STEEL, "Overlap / Laslengte", "وصلة تراكب الأسياخ", "أوفرلاب / لاس-لينغتيه"),
        w(G_STEEL, "Betondekking", "الغطاء الخرساني", "بيتون-ديكينغ"),
        w(G_STEEL, "Afstandhouder", "بسكوت خرساني / فاصل", "أفستاند-هاودر"),
        w(G_STEEL, "Diameter", "قطر السيخ", "دياميتر"),
        w(G_STEEL, "Hart-op-hart afstand", "المسافة بين مراكز الأسياخ", "هارت-أوب-هارت أفستاند"),
        w(G_STEEL, "Stalen balk (H-profiel)", "كمرة حديدية", "ستالِن بالك"),
        w(G_STEEL, "Kolom", "عمود خرساني / حديدي", "كولوم"),
        w(G_STEEL, "Balk / Ligger", "كمرة / جسر إنشائي", "بالك / ليخر"),
        w(G_STEEL, "Vloerplaat", "بلاطة / سقف خرساني", "فلور-بلات"),
        w(G_STEEL, "Fundering", "أساسات / قواعد", "فونديرينغ"),
        w(G_STEEL, "Ankerbout", "مسمار تثبيت (أنكور)", "أنكر-باوت"),
        w(G_STEEL, "Bekisting", "الشدّة الخشبية / القالب", "بيكيستينغ"),
        w(G_STEEL, "Beton storten", "صبّ الخرسانة", "بيتون ستورتِن"),
        w(G_STEEL, "Lassen", "لحام الحديد", "لاسِن"),
        w(G_STEEL, "IJzervlechter", "حدّاد مسلح", "آيزر-فليختر"),
        w(G_STEEL, "Haak", "خطّاف / عكفة السيخ", "هاك"),

        // Blueprints
        w(G_BLUEPRINT, "Bouwtekening", "مخطط هندسي / رسم بناء", "باو-تيكينينغ"),
        w(G_BLUEPRINT, "Constructietekening", "مخطط إنشائي", "كونستروكتسي-تيكينينغ"),
        w(G_BLUEPRINT, "Plattegrond", "مسقط أفقي / مخطط الطابق", "بلاتيه-خروند"),
        w(G_BLUEPRINT, "Gevelaanzicht", "واجهة معمارية", "خيفِل-آنزيخت"),
        w(G_BLUEPRINT, "Doorsnede", "مقطع عرضي / قطاع", "دور-سنيديه"),
        w(G_BLUEPRINT, "Schaal", "مقياس الرسم", "سخال"),
        w(G_BLUEPRINT, "Maatlijn", "خط الأبعاد", "مات-لاين"),
        w(G_BLUEPRINT, "Stramienlijn", "محور إنشائي", "سترامين-لاين"),
        w(G_BLUEPRINT, "Revisienummer", "رقم التعديل / الإصدار", "ريفيزي-نومر"),
        w(G_BLUEPRINT, "Legenda", "مفتاح الرموز", "ليخيندا"),
        w(G_BLUEPRINT, "Buigstaat", "جدول تفريد الحديد", "باوخ-ستات"),
        w(G_BLUEPRINT, "Tolerantie", "حدّ السماحية", "توليرانتسي"),
        w(G_BLUEPRINT, "Detailtekening", "رسم تفصيلي", "ديتيل-تيكينينغ"),
        w(G_BLUEPRINT, "Draagmuur", "جدار حامل", "دراخ-مور"),
        s(G_BLUEPRINT, "Controleer altijd de laatste revisie voordat je ijzer knipt.", "تحقق دائماً من أحدث نسخة قبل قصّ أي حديد."),
        s(G_BLUEPRINT, "De schaal van deze tekening is één op vijftig.", "مقياس الرسم في هذا المخطط هو واحد إلى خمسين."),

        // Consultation
        w(G_CONSULT, "Architectonisch advies", "استشارة معمارية", "آرخيتكتونيش أدفئيس"),
        w(G_CONSULT, "Constructieve veiligheid", "السلامة الإنشائية", "كونستروكتيفه فايليخ-هايد"),
        w(G_CONSULT, "Belastingberekening", "حساب الأحمال", "بيلاستينغ-بيريكينينغ"),
        w(G_CONSULT, "Ontwerpwijziging", "تعديل على التصميم", "أونتفيرب-فايزيخينغ"),
        w(G_CONSULT, "Bouwvergunning", "رخصة بناء", "باو-فيرخونينغ"),
        w(G_CONSULT, "Keuring / Inspectie", "فحص / استلام هندسي", "كورينغ / إنسبكتسي"),
        w(G_CONSULT, "Kostenraming", "تقدير التكلفة", "كوستِن-رامينغ"),
        w(G_CONSULT, "Goedkeuring van materiaal", "اعتماد المواد", "خود-كورينغ فان ماتيريال"),
        s(G_CONSULT, "We adviseren een zwaardere balk voor de extra belasting.", "نوصي بكمرة أقوى لتحمّل الحمل الإضافي."),
        s(G_CONSULT, "Voldoet dit staalprofiel aan de specificaties?", "هل يطابق هذا القطاع الحديدي المواصفات؟"),
        s(G_CONSULT, "We hebben toestemming van de klant nodig voor deze wijziging.", "نحتاج موافقة العميل قبل تنفيذ هذا التعديل."),

        // Engineer <-> Worker Communication
        s(G_COMM, "Controleer de tekening eerst voordat je gaat knippen.", "راجع المخطط أولاً قبل أن تبدأ القصّ."),
        s(G_COMM, "Houd vier centimeter betondekking aan alle kanten.", "حافظ على غطاء خرساني 4 سم من جميع الجهات."),
        s(G_COMM, "De overlap is hier te kort, maak hem langer.", "التراكب هنا قصير جداً، قم بإطالته."),
        s(G_COMM, "Bind alle kruispunten stevig vast met binddraad.", "اربط كل التقاطعات بإحكام بسلك التربيط."),
        s(G_COMM, "Plaats de beugels elke vijftien centimeter.", "ضع الكانات كل 15 سنتيمتراً."),
        s(G_COMM, "Wacht met beton storten tot ik de wapening heb gecontroleerd.", "انتظر بصبّ الخرسانة حتى أفحص التسليح."),
        s(G_COMM, "Staat de kolom precies waterpas en loodrecht?", "هل العمود موزون تماماً وعمودي؟"),
        s(G_COMM, "Schuif deze korf vijf centimeter naar links.", "أزح هذا القفص 5 سم إلى اليسار."),
        s(G_COMM, "Kunt u die maat nog een keer herhalen?", "هل يمكنك إعادة هذا القياس مرة أخرى؟"),
        s(G_COMM, "Goed werk bij de vloerplaat, alles klopt met de tekening.", "عمل ممتاز في البلاطة، كل شيء مطابق للمخطط."),
        s(G_COMM, "Zeg het direct als je een fout op de tekening ziet.", "أبلغني فوراً إن لاحظت أي تعارض في المخطط."),

        // Tools & Safety
        w(G_SAFETY, "Veiligheidshelm", "خوذة السلامة", "فايليخ-هايدس-هيلم"),
        w(G_SAFETY, "Veiligheidsvest", "سترة السلامة العاكسة", "فايليخ-هايدس-فيست"),
        w(G_SAFETY, "Werkschoenen met stalen neus", "حذاء سلامة بمقدمة حديدية", "فيرك-سخونن"),
        w(G_SAFETY, "Rolmaat", "شريط قياس (متر)", "رول-مات"),
        w(G_SAFETY, "Laserwaterpas", "ميزان ليزر", "ليزر-فاتر-باس"),
        w(G_SAFETY, "Schietlood", "خيط الشاقول", "سخيت-لود"),
        w(G_SAFETY, "Betonschaar", "قطّاعة حديد", "بيتون-سخار"),
        w(G_SAFETY, "Steiger", "سقالة بناء", "ستايخر"),
        w(G_SAFETY, "Bouwkraan", "رافعة برجية (ونش)", "باو-كران"),
        s(G_SAFETY, "Draag altijd je helm en handschoenen op de bouwplaats.", "ارتدِ دائماً خوذتك وقفازاتك في موقع البناء."),
    )

    private val fr = listOf(
        // Steelwork & Rebar
        w(G_STEEL, "Armature / Fer à béton", "حديد التسليح", "أرماتور / فير آ بيتون"),
        w(G_STEEL, "Acier de construction", "الحديد الإنشائي", "آسييه دو كونستروكسيون"),
        w(G_STEEL, "Étrier / Cadre", "كانة / إطار تسليح", "إترييه / كادر"),
        w(G_STEEL, "Cage d'armature", "قفص التسليح الحديدي", "كاج دارماتور"),
        w(G_STEEL, "Treillis soudé", "شبكة حديد ملحومة", "تريي سوديه"),
        w(G_STEEL, "Fil à ligaturer", "سلك تربيط الحديد", "فيل آ ليغاتوريه"),
        w(G_STEEL, "Façonnage / Pliage", "ثني وتشكيل الحديد", "فاسوناج / بلياج"),
        w(G_STEEL, "Recouvrement", "وصلة تراكب الأسياخ", "روكوفرومون"),
        w(G_STEEL, "Enrobage", "الغطاء الخرساني", "أنروباج"),
        w(G_STEEL, "Cale à béton", "بسكوت خرساني / فاصل", "كال آ بيتون"),
        w(G_STEEL, "Diamètre de barre", "قطر السيخ", "ديامتر دو بار"),
        w(G_STEEL, "Espacement", "المسافة بين الأسياخ", "إسباسمون"),
        w(G_STEEL, "Poutrelle IPN / HEB", "كمرة حديدية", "بوترال"),
        w(G_STEEL, "Poteau", "عمود خرساني / حديدي", "بوتو"),
        w(G_STEEL, "Poutre", "كمرة / جسر إنشائي", "بوتر"),
        w(G_STEEL, "Dalle", "بلاطة / سقف خرساني", "دال"),
        w(G_STEEL, "Fondation / Semelle", "أساسات / قاعدة خرسانية", "فونداسيون / سومال"),
        w(G_STEEL, "Boulon d'ancrage", "مسمار تثبيت (أنكور)", "بولون دانكراج"),
        w(G_STEEL, "Coffrage", "الشدّة الخشبية / القالب", "كوفراج"),
        w(G_STEEL, "Coulage du béton", "صبّ الخرسانة", "كولاج دو بيتون"),
        w(G_STEEL, "Soudure", "لحام الحديد", "سودور"),
        w(G_STEEL, "Ferrailleur", "حدّاد مسلح", "فيرايور"),

        // Blueprints
        w(G_BLUEPRINT, "Plan d'exécution", "مخطط تنفيذي", "بلان ديكسيكوسيون"),
        w(G_BLUEPRINT, "Plan de structure", "مخطط إنشائي", "بلان دو ستروكتور"),
        w(G_BLUEPRINT, "Plan d'étage", "مسقط أفقي", "بلان ديتاج"),
        w(G_BLUEPRINT, "Façade / Élévation", "واجهة معمارية", "فاساد / إليفاسيون"),
        w(G_BLUEPRINT, "Coupe transversale", "مقطع عرضي / قطاع", "كوب ترانسفيرسال"),
        w(G_BLUEPRINT, "Échelle", "مقياس الرسم", "إيشيل"),
        w(G_BLUEPRINT, "Ligne de cote", "خط الأبعاد", "ليني دو كوت"),
        w(G_BLUEPRINT, "Axe / File", "محور إنشائي", "آكس / فيل"),
        w(G_BLUEPRINT, "Indice de révision", "رقم التعديل / الإصدار", "آنديس دو ريفيزيون"),
        w(G_BLUEPRINT, "Légende / Symbole", "مفتاح الرموز", "ليجاند / سيمبول"),
        w(G_BLUEPRINT, "Nomenclature des aciers", "جدول تفريد الحديد", "نومينكلاتور ديز آسييه"),
        w(G_BLUEPRINT, "Tolérance", "حدّ السماحية", "توليرانس"),
        w(G_BLUEPRINT, "Plan de détail", "رسم تفصيلي", "بلان دو ديتاي"),
        w(G_BLUEPRINT, "Mur porteur", "جدار حامل", "مور بورتور"),
        s(G_BLUEPRINT, "Vérifiez toujours la dernière révision avant de couper les barres.", "تحقق دائماً من أحدث نسخة قبل قصّ الأسياخ."),
        s(G_BLUEPRINT, "L'échelle de ce plan est au un cinquantième.", "مقياس الرسم في هذا المخطط هو واحد إلى خمسين."),

        // Consultation
        w(G_CONSULT, "Conseil architectural", "استشارة معمارية", "كونسي آركيتكتشورال"),
        w(G_CONSULT, "Stabilité structurelle", "السلامة الإنشائية", "ستابيليتيه ستروكتورال"),
        w(G_CONSULT, "Calcul de charges", "حساب الأحمال", "كالكول دو شارج"),
        w(G_CONSULT, "Modification de conception", "تعديل التصميم", "موديفيكاسيون"),
        w(G_CONSULT, "Permis de construire", "رخصة بناء", "بيرمي دو كونستروير"),
        w(G_CONSULT, "Réception / Inspection", "فحص / استلام هندسي", "ريسيبسيون / آنسبيكسيون"),
        w(G_CONSULT, "Devis / Estimation", "تقدير التكلفة", "دوفي / إستيماسيون"),
        w(G_CONSULT, "Validation des matériaux", "اعتماد المواد", "فاليداسيون دي ماتيريو"),
        s(G_CONSULT, "Nous recommandons d'augmenter la hauteur de la poutre.", "نوصي بزيادة ارتفاع الكمرة."),
        s(G_CONSULT, "Ce profilé métallique respecte-t-il le cahier des charges ?", "هل يطابق هذا القطاع الحديدي المواصفات؟"),
        s(G_CONSULT, "Il faut l'accord du client avant d'effectuer cette modification.", "نحتاج موافقة العميل قبل تنفيذ هذا التعديل."),

        // Engineer <-> Worker Communication
        s(G_COMM, "Veuillez vérifier le plan avant de couper le fer.", "يرجى مراجعة المخطط قبل قصّ الحديد."),
        s(G_COMM, "Gardez quatre centimètres d'enrobage de chaque côté.", "حافظ على غطاء خرساني 4 سم من كل جانب."),
        s(G_COMM, "Le recouvrement est trop court ici, il faut le prolonger.", "التراكب قصير جداً هنا، يجب إطالته."),
        s(G_COMM, "Attachez bien chaque croisement avec du fil à ligaturer.", "اربط كل تقاطع جيداً بسلك التربيط."),
        s(G_COMM, "Placez les étriers tous les quinze centimètres.", "ضع الكانات كل 15 سنتيمتراً."),
        s(G_COMM, "Arrêtez le coulage jusqu'à la fin du contrôle du ferraillage.", "أوقف الصبّ حتى أنتهي من فحص التسليح."),
        s(G_COMM, "Le poteau est-il bien d'aplomb ?", "هل العمود رأسي وموزون تماماً؟"),
        s(G_COMM, "Décalez cette cage de cinq centimètres vers la gauche.", "أزِح هذا القفص 5 سم إلى اليسار."),
        s(G_COMM, "Pouvez-vous répéter cette mesure, s'il vous plaît ?", "هل يمكنك إعادة هذا القياس من فضلك؟"),
        s(G_COMM, "Très bon travail sur le ferraillage de la dalle.", "عمل ممتاز في تسليح البلاطة."),
        s(G_COMM, "Prévenez-moi tout de suite s'il y a un doute sur le plan.", "أبلغني فوراً إن كان هناك أي لبس في المخطط."),

        // Tools & Safety
        w(G_SAFETY, "Casque de chantier", "خوذة السلامة", "كاسك دو شانتييه"),
        w(G_SAFETY, "Gilet haute visibilité", "سترة السلامة العاكسة", "جيليه أوت فيزيبيليتيه"),
        w(G_SAFETY, "Chaussures de sécurité", "حذاء سلامة بمقدمة حديدية", "شوسور دو سيكوريتيه"),
        w(G_SAFETY, "Mètre ruban", "شريط قياس (متر)", "متر روبان"),
        w(G_SAFETY, "Niveau laser", "ميزان ليزر", "نيفو ليزر"),
        w(G_SAFETY, "Fil à plomb", "خيط الشاقول", "فيل آ بلوم"),
        w(G_SAFETY, "Coupe-boulon / Cisaille", "قطّاعة حديد", "كوب-بولون / سيزاي"),
        w(G_SAFETY, "Échafaudage", "سقالة بناء", "إيشافوداج"),
        w(G_SAFETY, "Grue à tour", "رافعة برجية (ونش)", "غرو آ تور"),
        s(G_SAFETY, "Portez toujours votre casque et vos gants sur le chantier.", "ارتدِ دائماً خوذتك وقفازاتك في الموقع."),
    )
}
