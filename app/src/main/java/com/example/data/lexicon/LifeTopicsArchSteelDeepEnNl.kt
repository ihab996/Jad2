package com.example.data.lexicon

import com.example.data.lexicon.LifeTopicsData.s
import com.example.data.lexicon.LifeTopicsData.w

/**
 * Deep specialized expansion for [LifeTopicId.ARCHITECTURE_STEELWORK] across all 6 languages:
 * 1. Steelwork connections, welding & profiles
 * 2. Rebar detailing & Bar Bending Schedule (BBS)
 * 3. Blueprint symbols, surveying & measurement units
 * 4. Advanced engineer <-> worker site dialogue
 * 5. Site quality, testing & concrete inspection
 *
 * Contains EN & NL plus the dispatcher for FR/EL and DE/ES.
 */
internal object LifeTopicsArchSteelDeep {

    fun forLang(langCode: String): List<LifeTopicItem> = when (langCode) {
        "en" -> en
        "nl" -> nl
        "fr" -> LifeTopicsArchSteelDeepFrEl.fr
        "el" -> LifeTopicsArchSteelDeepFrEl.el
        "de" -> LifeTopicsArchSteelDeepDeEs.de
        "es" -> LifeTopicsArchSteelDeepDeEs.es
        else -> en
    }

    internal const val G_WELD = "الوصلات المعدنية واللحام والقطاعات"
    internal const val G_BBS = "تفريد الحديد وجداول الكميات"
    internal const val G_UNITS = "رموز المخططات والمساحة والقياسات"
    internal const val G_DIALOGUE = "حوارات الموقع المتقدّمة (مهندس ↔ عامل)"
    internal const val G_QUALITY = "الجودة والفحص والخرسانة بالموقع"

    private val en = listOf(
        // Connections, welding & profiles
        w(G_WELD, "Gusset plate", "صفيحة توصيل معدنية (غَسِت)", "غاسيت بليت"),
        w(G_WELD, "Splice plate", "صفيحة وصل الكمرات/الأعمدة", "سبلايس بليت"),
        w(G_WELD, "Base plate", "صفيحة قاعدة العمود", "بيس بليت"),
        w(G_WELD, "Stiffener plate", "صفيحة تقوية", "ستيفنر بليت"),
        w(G_WELD, "Fillet weld", "لحام زاوية", "فيليت ويلد"),
        w(G_WELD, "Butt weld", "لحام تناكبي (وجه لوجه)", "بات ويلد"),
        w(G_WELD, "Weld seam", "خط اللحام", "ويلد سيم"),
        w(G_WELD, "High-strength bolt", "مسمار عالي المقاومة", "هاي-سترينغث بولت"),
        w(G_WELD, "Torque wrench", "مفتاح عزم الشد", "تورك رينش"),
        w(G_WELD, "Washer / Nut", "وردة / صامولة", "واشر / نات"),
        w(G_WELD, "Channel section (U-channel)", "قطاع حديد حرف U", "تشانل سيكشن"),
        w(G_WELD, "Angle iron (L-section)", "زاوية حديد حرف L", "آنغل آيرون"),
        w(G_WELD, "Hollow section (SHS / RHS)", "قطاع مربع / مستطيل مفرّغ", "هولو سيكشن"),
        w(G_WELD, "Bracing / Cross bracing", "رباط تقوية / شكّال", "بريسِنغ"),
        w(G_WELD, "Steel truss", "جمالون حديدي", "ستيل تراس"),
        w(G_WELD, "Bolt grade (8.8 / 10.9)", "رتبة المسمار الإنشائي", "بولت غريد"),
        s(G_WELD, "Tighten these bolts with a calibrated torque wrench.", "شدّ هذه المسامير بمفتاح عزم معاير."),
        s(G_WELD, "Clean the slag off the weld seam before inspection.", "نظّف خبث اللحام عن خط اللحام قبل الفحص."),

        // Rebar detailing & BBS
        w(G_BBS, "Main bar", "السيخ الرئيسي", "مين بار"),
        w(G_BBS, "Distribution bar", "حديد التوزيع", "ديستريبيوشن بار"),
        w(G_BBS, "Extra top bar", "حديد إضافي علوي", "إكسترا توب بار"),
        w(G_BBS, "Bent-up bar / Crank", "سيخ مكسّح", "بِنت-أب بار / كرانك"),
        w(G_BBS, "Shrinkage steel", "حديد الانكماش", "شرينكج ستيل"),
        w(G_BBS, "Bar mark", "رمز / رقم السيخ في الجدول", "بار مارك"),
        w(G_BBS, "Cut length", "طول القص للسيخ", "كات لينغث"),
        w(G_BBS, "Bend radius", "نصف قطر الثني", "بيند ريديوس"),
        w(G_BBS, "Hook allowance", "زيادة العكفة / الخطّاف", "هوك ألاونس"),
        w(G_BBS, "Unit weight (kg/m)", "الوزن النوعي للمتر الطولي", "يونيت ويت"),
        w(G_BBS, "Total tonnage", "الوزن الإجمالي بالطن", "توتال تونيج"),
        w(G_BBS, "Mechanical coupler", "وصلة ميكانيكية للأسياخ (كابلر)", "كابلر"),
        w(G_BBS, "Rebar tag / Bundle label", "بطاقة تعريف حزمة الحديد", "ريبار تاغ"),
        w(G_BBS, "Staggered splice", "تراكب متبادل (غير متجاور)", "ستاغرد سبلايس"),
        s(G_BBS, "Check bar mark B12 against the bending schedule.", "راجع السيخ رقم B12 في جدول تفريد الحديد."),
        s(G_BBS, "Do not place all lap splices at the same section.", "لا تضع جميع وصلات التراكب في نفس المقطع."),

        // Blueprint symbols, surveying & measurement units
        w(G_UNITS, "Millimeter (mm)", "مليمتر", "ميليميتر"),
        w(G_UNITS, "Centimeter (cm)", "سنتيمتر", "سنتيميتر"),
        w(G_UNITS, "Square meter (m²)", "متر مربع", "سكوير ميتر"),
        w(G_UNITS, "Cubic meter (m³)", "متر مكعب", "كيوبيك ميتر"),
        w(G_UNITS, "Slope / Gradient", "الميل / الانحدار", "سلوب / غريدينت"),
        w(G_UNITS, "Benchmark (BM)", "نقطة مرجعية للمناسيب", "بنش مارك"),
        w(G_UNITS, "Datum level", "منسوب الصفر المرجعي", "داتوم ليفل"),
        w(G_UNITS, "Section arrow", "سهم اتجاه القطاع", "سيكشن آرو"),
        w(G_UNITS, "Hatching", "التهشير في المخطط", "هاتشينغ"),
        w(G_UNITS, "Dashed line / Hidden line", "خط متقطع / مخفي", "داشت لاين"),
        w(G_UNITS, "North arrow", "سهم الشمال", "نورث آرو"),
        w(G_UNITS, "Bill of Quantities (BOQ)", "جدول الكميات والمواصفات", "بيل أوف كوانتيتيز"),
        w(G_UNITS, "Site plan", "مخطط الموقع العام", "سايت بلان"),
        w(G_UNITS, "Right angle (90°)", "زاوية قائمة", "رايت آنغل"),
        w(G_UNITS, "Diagonal", "القطر / الضلع المائل", "داياغونال"),
        w(G_UNITS, "Perimeter", "المحيط", "بيريميتر"),
        w(G_UNITS, "Total station", "جهاز المحطة الشاملة (توتال ستيشن)", "توتال ستيشن"),
        w(G_UNITS, "Theodolite", "جهاز الثيودوليت المساحي", "ثيودولايت"),
        s(G_UNITS, "Measure the diagonal to make sure the formwork is square.", "قِس القطر للتأكد من أن القالب الخشبي قائم الزاوية."),
        s(G_UNITS, "Verify the slab thickness and finish elevation.", "تحقق من سماكة البلاطة ومنسوب التشطيب."),

        // Advanced engineer <-> worker dialogue
        s(G_DIALOGUE, "Hold on, wait for the crane signal before lifting the cage.", "توقف وانتظر إشارة عامل الونش قبل رفع القفص."),
        s(G_DIALOGUE, "Do we have a hot work permit for welding here today?", "هل لدينا تصريح عمل ساخن للحام هنا اليوم؟"),
        s(G_DIALOGUE, "This zone is an inspection hold point; do not cover it yet.", "هذه المنطقة نقطة استلام إلزامية؛ لا تغطّها الآن."),
        s(G_DIALOGUE, "Verify the bundle tag before bringing the bars to the slab.", "تحقق من بطاقة حزمة الحديد قبل نقل الأسياخ للبلاطة."),
        s(G_DIALOGUE, "Please adjust the formwork alignment by two centimeters.", "من فضلك عدّل استقامة الشدّة الخشبية بمقدار سنتيمترين."),
        s(G_DIALOGUE, "Let's start the morning safety briefing before work begins.", "لنبدأ إيجاز السلامة الصباحي قبل بدء العمل."),
        s(G_DIALOGUE, "Please mark grid line C clearly with a chalk line.", "يرجى تحديد المحور C بوضوح بخيط الطباشير."),
        s(G_DIALOGUE, "We need to redo this stirrup spacing politely and safely.", "نحتاج إلى إعادة ضبط مسافة هذه الكانات بدقة وأمان."),
        s(G_DIALOGUE, "Keep this lift path clear; nobody walks under the load.", "أبقِ مسار الرفع خالياً؛ لا أحد يمشي تحت الحمل."),
        s(G_DIALOGUE, "Thank you for catching that mismatch on the drawing.", "شكراً لاكتشافك هذا التعارض في المخطط."),
        s(G_DIALOGUE, "Let's double-check the column rebar count together.", "لنراجع معاً عدد أسياخ العمود للتأكد."),
        s(G_DIALOGUE, "How many meters of sixteen-millimeter bar are left in the yard?", "كم متراً من حديد قطر 16 ملم تبقى في الساحة؟"),

        // Site quality, testing & concrete inspection
        w(G_QUALITY, "Concrete cube sample", "عينة مكعب خرساني للفحص", "كونكريت كيوب سامبل"),
        w(G_QUALITY, "Slump cone", "مخروط اختبار الهبوط", "سلامب كون"),
        w(G_QUALITY, "Compressive strength", "مقاومة الضغط للخرسانة", "كومبريسيف سترينغث"),
        w(G_QUALITY, "Moisture barrier / Plastic sheet", "عازل رطوبة / مشمع أسفل الصبة", "مويستشر بارير"),
        w(G_QUALITY, "Expansion joint", "فاصل تمدّد", "إكسبانشن جوينت"),
        w(G_QUALITY, "Construction joint", "فاصل صبّ", "كونستراكشن جوينت"),
        w(G_QUALITY, "Honeycombing", "تعشيش الخرسانة", "هاني-كومبينغ"),
        w(G_QUALITY, "Segregation", "انفصال حبيبي للخرسانة", "سيغريغيشن"),
        w(G_QUALITY, "Compaction", "دمك الخرسانة", "كومباكشن"),
        w(G_QUALITY, "Pour sequence", "ترتيب خطوات الصبّ", "بور سيكوينس"),
        w(G_QUALITY, "Test certificate", "شهادة اختبار ومطابقة", "تيست سيرتيفيكيت"),
        w(G_QUALITY, "Pre-pour checklist", "قائمة فحص ما قبل الصبّ", "بري-بور تشيكليست"),
        w(G_QUALITY, "Curing blanket", "غطاء ترطيب ومعالجة الخرسانة", "كيورينغ بلانكيت"),
        s(G_QUALITY, "Take three concrete cube samples from each mixer truck.", "خذ ثلاث عينات مكعبات خرسانية من كل خلاطة."),
        s(G_QUALITY, "Check the slab bottom for honeycombing after stripping.", "افحص أسفل البلاطة للتأكد من عدم وجود تعشيش بعد فك الشدّة."),
    )

    private val nl = listOf(
        // Connections, welding & profiles
        w(G_WELD, "Knoopplaat", "صفيحة توصيل معدنية", "كنوب-بلات"),
        w(G_WELD, "Lasplaat", "صفيحة وصل الكمرات/الأعمدة", "لاس-بلات"),
        w(G_WELD, "Voetplaat", "صفيحة قاعدة العمود", "فوت-بلات"),
        w(G_WELD, "Verstijvingsrib", "صفيحة تقوية", "فير-ستايفينغس-ريب"),
        w(G_WELD, "Hoeklas", "لحام زاوية", "هوك-لاس"),
        w(G_WELD, "Stompe las", "لحام تناكبي", "ستومبيه لاس"),
        w(G_WELD, "Lasnaad", "خط اللحام", "لاس-ناد"),
        w(G_WELD, "Hoge-sterktebout", "مسمار عالي المقاومة", "هوخه-ستيركتيه-باوت"),
        w(G_WELD, "Momentsleutel", "مفتاح عزم الشد", "مومينت-سلوتل"),
        w(G_WELD, "Sluitring / Moer", "وردة / صامولة", "سلاوت-رينغ / مور"),
        w(G_WELD, "U-profiel", "قطاع حديد حرف U", "أو-بروفيل"),
        w(G_WELD, "Hoekstaal (L-profiel)", "زاوية حديد حرف L", "هوك-ستال"),
        w(G_WELD, "Kokerprofiel", "قطاع مربع / مستطيل مفرّغ", "كوكر-بروفيل"),
        w(G_WELD, "Windverband / Schoor", "رباط تقوية / شكّال", "فيند-فيرباند"),
        w(G_WELD, "Vakwerkspant", "جمالون حديدي", "فاك-فيرك-سبانت"),
        s(G_WELD, "Draai de bouten aan met een gekalibreerde momentsleutel.", "شدّ المسامير بمفتاح عزم معاير."),
        s(G_WELD, "Verwijder de slak van de lasnaad vóór de inspectie.", "نظّف خبث اللحام قبل الفحص."),

        // Rebar detailing & BBS
        w(G_BBS, "Hoofdwapening", "السيخ الرئيسي", "هوفد-فابينينغ"),
        w(G_BBS, "Verdeelewapening", "حديد التوزيع", "فيرديل-فابينينغ"),
        w(G_BBS, "Bijlegwapening boven", "حديد إضافي علوي", "باي-ليخ-فابينينغ"),
        w(G_BBS, "Opgebogen staaf", "سيخ مكسّح", "أوب-خيبوخن ستاف"),
        w(G_BBS, "Krimpwapening", "حديد الانكماش", "كريمب-فابينينغ"),
        w(G_BBS, "Merknummer", "رمز / رقم السيخ في الجدول", "ميرك-نومر"),
        w(G_BBS, "Kniplengte", "طول القص للسيخ", "كنيب-لينغتيه"),
        w(G_BBS, "Buigstraal", "نصف قطر الثني", "باوخ-سترال"),
        w(G_BBS, "Haaklengte", "زيادة العكفة / الخطّاف", "هاك-لينغتيه"),
        w(G_BBS, "Gewicht per meter (kg/m)", "الوزن للمتر الطولي", "خيفيخت بير ميتر"),
        w(G_BBS, "Totaal tonnage", "الوزن الإجمالي بالطن", "توتال توناج"),
        w(G_BBS, "Koppelmof", "وصلة ميكانيكية للأسياخ", "كوبِل-موف"),
        w(G_BBS, "Bundellabel", "بطاقة تعريف حزمة الحديد", "بوندل-ليبل"),
        s(G_BBS, "Controleer merknummer B12 op de buigstaat.", "راجع السيخ رقم B12 في جدول تفريد الحديد."),
        s(G_BBS, "Leg niet alle laslengten in dezelfde doorsnede.", "لا تضع جميع وصلات التراكب في نفس المقطع."),

        // Units & surveying
        w(G_UNITS, "Millimeter (mm)", "مليمتر", "ميليميتر"),
        w(G_UNITS, "Centimeter (cm)", "سنتيمتر", "سنتيميتر"),
        w(G_UNITS, "Vierkante meter (m²)", "متر مربع", "فيركانتيه ميتر"),
        w(G_UNITS, "Kubieke meter (m³)", "متر مكعب", "كوبيكيه ميتر"),
        w(G_UNITS, "Helling / Afschot", "الميل / الانحدار", "هيلينغ / أف-سخوت"),
        w(G_UNITS, "Peilmerk", "نقطة مرجعية للمناسيب", "بايل-ميرك"),
        w(G_UNITS, "Nulpeil", "منسوب الصفر المرجعي", "نول-بايل"),
        w(G_UNITS, "Snedepijl", "سهم اتجاه القطاع", "سنيديه-بايل"),
        w(G_UNITS, "Arcering", "التهشير في المخطط", "أرسيرينغ"),
        w(G_UNITS, "Stippellijn", "خط متقطع / مخفي", "ستيبل-لاين"),
        w(G_UNITS, "Noordpijl", "سهم الشمال", "نورد-بايل"),
        w(G_UNITS, "Bestek / Hoeveelhedenlijst", "جدول الكميات والمواصفات", "بيستيك"),
        w(G_UNITS, "Situatietekening", "مخطط الموقع العام", "سيتواتسي-تيكينينغ"),
        w(G_UNITS, "Rechte hoek (90°)", "زاوية قائمة", "ريختيه هوك"),
        w(G_UNITS, "Diagonaal", "القطر / الضلع المائل", "دياخونال"),
        w(G_UNITS, "Omtrek", "المحيط", "أومتريك"),
        w(G_UNITS, "Total station", "جهاز المحطة الشاملة", "توتال ستيشن"),
        s(G_UNITS, "Meet de diagonaal zodat de bekisting haaks staat.", "قِس القطر للتأكد من استقامة الزاوية."),
        s(G_UNITS, "Controleer de vloerdikte en het eindpeil.", "تحقق من سماكة البلاطة والمنسوب النهائي."),

        // Dialogue
        s(G_DIALOGUE, "Wacht even op het signaal van de kraanmachinist.", "انتظر إشارة عامل الونش قبل الرفع."),
        s(G_DIALOGUE, "Hebben we vandaag een lasvergunning voor dit werk?", "هل لدينا تصريح لحام اليوم هنا؟"),
        s(G_DIALOGUE, "Dit is een verplichte keuring; nog niet dichtmaken.", "هذه نقطة استلام إلزامية؛ لا تغطّها الآن."),
        s(G_DIALOGUE, "Controleer eerst het label op de ijzerbundel.", "تحقق أولاً من بطاقة حزمة الحديد."),
        s(G_DIALOGUE, "Stel de bekisting twee centimeter rechter af.", "عدّل استقامة الشدّة الخشبية سنتيمترين."),
        s(G_DIALOGUE, "Laten we beginnen met de veiligheidsbespreking.", "لنبدأ إيجاز السلامة الصباحي."),
        s(G_DIALOGUE, "Zet stramienlijn C duidelijk uit met een smetlijn.", "حدّد المحور C بوضوح بخيط الطباشير."),
        s(G_DIALOGUE, "Blijf weg onder de hijslast.", "ابتعد عن المسار تحت الحمل المرفوع."),
        s(G_DIALOGUE, "Bedankt dat je dat verschil op de tekening opmerkte.", "شكراً لملاحظتك هذا التعارض في المخطط."),
        s(G_DIALOGUE, "Hoeveel meter zestien-millimeter staven hebben we nog?", "كم متراً من حديد 16 ملم متبقٍ؟"),

        // Quality
        w(G_QUALITY, "Betonkubus", "عينة مكعب خرساني للفحص", "بيتون-كوبوس"),
        w(G_QUALITY, "Zetmaatkegel", "مخروط اختبار الهبوط", "زيت-مات-كيخل"),
        w(G_QUALITY, "Druksterkte", "مقاومة الضغط للخرسانة", "دروك-ستيركتيه"),
        w(G_QUALITY, "Vochtwerende folie", "عازل رطوبة أسفل الصبة", "فوخت-فيرنديه فولي"),
        w(G_QUALITY, "Dilatatievoeg", "فاصل تمدّد", "ديلاتاتسي-فوخ"),
        w(G_QUALITY, "Stortnaad", "فاصل صبّ", "ستورت-ناد"),
        w(G_QUALITY, "Grindnest", "تعشيش الخرسانة", "خريند-نيست"),
        w(G_QUALITY, "Ontmenging", "انفصال حبيبي للخرسانة", "أونت-مينغينغ"),
        w(G_QUALITY, "Verdichting", "دمك الخرسانة", "فيرديختينغ"),
        w(G_QUALITY, "Stortvolgorde", "ترتيب خطوات الصبّ", "ستورت-فولخورديه"),
        w(G_QUALITY, "Testcertificaat", "شهادة اختبار ومطابقة", "تيست-سيرتيفيكات"),
        w(G_QUALITY, "Controlelijst vóór het storten", "قائمة فحص ما قبل الصبّ", "كونترول-لايست"),
        s(G_QUALITY, "Neem drie betonkubussen uit elke betonmixer.", "خذ ثلاث عينات مكعبات من كل خلاطة."),
        s(G_QUALITY, "Controleer na het ontkisten op grindnesten.", "افحص بعد فك الشدّة للتأكد من عدم وجود تعشيش."),
    )
}
