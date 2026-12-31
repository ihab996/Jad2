package com.example.data.lexicon

import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_BBS
import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_DIALOGUE
import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_QUALITY
import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_UNITS
import com.example.data.lexicon.LifeTopicsArchSteelDeep.G_WELD
import com.example.data.lexicon.LifeTopicsData.s
import com.example.data.lexicon.LifeTopicsData.w

/**
 * Deep specialized expansion for [LifeTopicId.ARCHITECTURE_STEELWORK] for DE and ES.
 */
internal object LifeTopicsArchSteelDeepDeEs {

    val de = listOf(
        // Connections, welding & profiles
        w(G_WELD, "Knotenblech", "صفيحة توصيل معدنية", "كنوتن-بليخ"),
        w(G_WELD, "Laschenblech", "صفيحة وصل الكمرات/الأعمدة", "لاشن-بليخ"),
        w(G_WELD, "Fußplatte", "صفيحة قاعدة العمود", "فوس-بلاتيه"),
        w(G_WELD, "Aussteifungsrippe", "صفيحة تقوية", "أوس-شتايفونغس-ريبيه"),
        w(G_WELD, "Kehlnaht", "لحام زاوية", "كيل-نات"),
        w(G_WELD, "Stumpfnaht", "لحام تناكبي", "شتومبف-نات"),
        w(G_WELD, "Schweißnaht", "خط اللحام", "شفايس-نات"),
        w(G_WELD, "Hochfeste Schraube", "مسمار عالي المقاومة", "هوخ-فيستيه شراوبيه"),
        w(G_WELD, "Drehmomentschlüssel", "مفتاح عزم الشد", "دريه-مومنت-شلوسل"),
        w(G_WELD, "Unterlegscheibe / Mutter", "وردة / صامولة", "أونترليغ-شايبيه / موتر"),
        w(G_WELD, "U-Profil", "قطاع حديد حرف U", "أو-بروفيل"),
        w(G_WELD, "Winkelstahl (L-Profil)", "زاوية حديد حرف L", "فينكل-شتال"),
        w(G_WELD, "Hohlprofil", "قطاع مربع / مستطيل مفرّغ", "هول-بروفيل"),
        w(G_WELD, "Aussteifung / Verband", "رباط تقوية / شكّال", "أوس-شتايفونغ"),
        w(G_WELD, "Fachwerkträger", "جمالون حديدي", "فاخ-فيرك-تريغر"),
        s(G_WELD, "Ziehen Sie die Schrauben mit dem Drehmomentschlüssel fest.", "شدّ المسامير بمفتاح العزم."),
        s(G_WELD, "Entfernen Sie die Schlacke vor der Schweißprüfung.", "نظّف خبث اللحام قبل الفحص."),

        // BBS
        w(G_BBS, "Hauptbewehrung", "السيخ الرئيسي", "هاوبت-بيفيرونغ"),
        w(G_BBS, "Verteilereisen", "حديد التوزيع", "فيرتايلر-آيزن"),
        w(G_BBS, "Zusätzliches Obeneisen", "حديد إضافي علوي", "تسو-زيتس-ليخيس أوبن-آيزن"),
        w(G_BBS, "Aufgebogener Stab", "سيخ مكسّح", "أوف-غيبوغنر شتاب"),
        w(G_BBS, "Schwindbewehrung", "حديد الانكماش", "شفيند-بيفيرونغ"),
        w(G_BBS, "Positionsnummer", "رمز / رقم السيخ في الجدول", "بوزيتسيونز-نومر"),
        w(G_BBS, "Schnittlänge", "طول القص للسيخ", "شنيت-لينغيه"),
        w(G_BBS, "Biegeradius", "نصف قطر الثني", "بيغيه-راديوس"),
        w(G_BBS, "Hakenlänge", "زيادة العكفة / الخطّاف", "هاكن-لينغيه"),
        w(G_BBS, "Metergewicht (kg/m)", "الوزن للمتر الطولي", "ميتر-غيفيخت"),
        w(G_BBS, "Gesamttonnage", "الوزن الإجمالي بالطن", "غيزامت-توناج"),
        w(G_BBS, "Schraubmuffe", "وصلة ميكانيكية للأسياخ", "شراوب-موفيه"),
        w(G_BBS, "Bundetikett", "بطاقة تعريف حزمة الحديد", "بوند-إتيكيت"),
        s(G_BBS, "Prüfen Sie Position B12 in der Stahlliste.", "راجع السيخ B12 في جدول التفريد."),
        s(G_BBS, "Setzen Sie nicht alle Stöße in denselben Schnitt.", "لا تضع جميع وصلات التراكب في نفس المقطع."),

        // Units & surveying
        w(G_UNITS, "Millimeter (mm)", "مليمتر", "ميليميتر"),
        w(G_UNITS, "Zentimeter (cm)", "سنتيمتر", "تسنتيميتر"),
        w(G_UNITS, "Quadratmeter (m²)", "متر مربع", "كفادرات-ميتر"),
        w(G_UNITS, "Kubikmeter (m³)", "متر مكعب", "كوبيك-ميتر"),
        w(G_UNITS, "Gefälle / Neigung", "الميل / الانحدار", "غيفيلِه / نايغونغ"),
        w(G_UNITS, "Höhenfestpunkt (BM)", "نقطة مرجعية للمناسيب", "هوهن-فيست-بونكت"),
        w(G_UNITS, "Bezugshöhe", "منسوب الصفر المرجعي", "بيتسوغس-هوهيه"),
        w(G_UNITS, "Schnittpfeil", "سهم اتجاه القطاع", "شنيت-بفايل"),
        w(G_UNITS, "Schraffur", "التهشير في المخطط", "شرافور"),
        w(G_UNITS, "Gestrichelte Linie", "خط متقطع / مخفي", "غيشتريخلتيه لينييه"),
        w(G_UNITS, "Nordpfeil", "سهم الشمال", "نورد-بفايل"),
        w(G_UNITS, "Leistungsverzeichnis (LV)", "جدول الكميات والمواصفات", "لايستونغس-فيرتسايخنيس"),
        w(G_UNITS, "Lageplan", "مخطط الموقع العام", "لاغه-بلان"),
        w(G_UNITS, "Rechter Winkel (90°)", "زاوية قائمة", "ريختر فينكل"),
        w(G_UNITS, "Diagonale", "القطر / الضلع المائل", "دياغوناليه"),
        w(G_UNITS, "Umfang", "المحيط", "أومفانغ"),
        w(G_UNITS, "Tachymeter / Totalstation", "جهاز المحطة الشاملة", "تاخيميتر"),
        s(G_UNITS, "Messen Sie die Diagonale für den rechten Winkel.", "قِس القطر للتأكد من الزاوية القائمة."),
        s(G_UNITS, "Prüfen Sie die Deckenstärke und die Endhöhe.", "تحقق من سماكة البلاطة والمنسوب النهائي."),

        // Dialogue
        s(G_DIALOGUE, "Warten Sie auf das Signal des Kranführers.", "انتظر إشارة عامل الونش قبل الرفع."),
        s(G_DIALOGUE, "Haben wir heute eine Heißarbeitsgenehmigung?", "هل لدينا تصريح عمل ساخن للحام اليوم؟"),
        s(G_DIALOGUE, "Das ist ein Haltepunkt; bitte noch nicht schließen.", "هذه نقطة استلام إلزامية؛ لا تغلق الآن."),
        s(G_DIALOGUE, "Prüfen Sie das Etikett am Stahlbund vor dem Transport.", "تحقق من بطاقة حزمة الحديد قبل النقل."),
        s(G_DIALOGUE, "Richten Sie die Schalung zwei Zentimeter gerader aus.", "عدّل استقامة الشدّة الخشبية سنتيمترين."),
        s(G_DIALOGUE, "Beginnen wir mit der morgendlichen Sicherheitsunterweisung.", "لنبدأ إيجاز السلامة الصباحي."),
        s(G_DIALOGUE, "Markieren Sie Achse C deutlich mit der Schlagschnur.", "حدّد المحور C بوضوح بخيط الطباشير."),
        s(G_DIALOGUE, "Niemand darf unter der schwebenden Last gehen.", "لا يمشي أحد تحت الحمل المرفوع."),
        s(G_DIALOGUE, "Danke, dass Sie die Abweichung im Plan bemerkt haben.", "شكراً لملاحظتك هذا التعارض في المخطط."),
        s(G_DIALOGUE, "Wie viele Meter sechzehner Eisen sind noch auf Lager?", "كم متراً من حديد 16 ملم متبقٍ بالمخزن؟"),

        // Quality
        w(G_QUALITY, "Betonwürfel / Probekörper", "عينة مكعب خرساني للفحص", "بيتون-فورفل"),
        w(G_QUALITY, "Setztrichter", "مخروط اختبار الهبوط", "زيتس-تريختر"),
        w(G_QUALITY, "Druckfestigkeit", "مقاومة الضغط للخرسانة", "دروك-فيستيغكايت"),
        w(G_QUALITY, "Feuchtigkeitssperre", "عازل رطوبة أسفل الصبة", "فويختيغكايتس-شبيرة"),
        w(G_QUALITY, "Dehnfuge", "فاصل تمدّد", "دين-فوغيه"),
        w(G_QUALITY, "Arbeitsfuge", "فاصل صبّ", "أربايتس-فوغيه"),
        w(G_QUALITY, "Kiesnest", "تعشيش الخرسانة", "كيس-نيست"),
        w(G_QUALITY, "Entmischung", "انفصال حبيبي للخرسانة", "إنت-ميشونغ"),
        w(G_QUALITY, "Verdichtung", "دمك الخرسانة", "فيرديختونغ"),
        w(G_QUALITY, "Betonierreihenfolge", "ترتيب خطوات الصبّ", "بيتونير-رايهن-فولغيه"),
        w(G_QUALITY, "Prüfzeugnis", "شهادة اختبار ومطابقة", "بروف-تسويغنيس"),
        w(G_QUALITY, "Checkliste vor dem Betonieren", "قائمة فحص ما قبل الصبّ", "تشيك-ليستيه"),
        s(G_QUALITY, "Nehmen Sie drei Würfelproben von jedem Fahrmischer.", "خذ ثلاث عينات مكعبات من كل خلاطة."),
        s(G_QUALITY, "Prüfen Sie nach dem Ausschalen auf Kiesnester.", "افحص للتأكد من عدم وجود تعشيش بعد فك الشدّة."),
    )

    val es = listOf(
        // Connections, welding & profiles
        w(G_WELD, "Cartela", "صفيحة توصيل معدنية", "كارتيلا"),
        w(G_WELD, "Placa de empalme", "صفيحة وصل الكمرات/الأعمدة", "بلاكا دي إمبالميه"),
        w(G_WELD, "Placa base", "صفيحة قاعدة العمود", "بلاكا باسيه"),
        w(G_WELD, "Atiesador / Rigidizador", "صفيحة تقوية", "أتييسادور"),
        w(G_WELD, "Soldadura de filete", "لحام زاوية", "سولدادورا دي فيليتيه"),
        w(G_WELD, "Soldadura a tope", "لحام تناكبي", "سولدادورا آ توبيه"),
        w(G_WELD, "Cordón de soldadura", "خط اللحام", "كوردون دي سولدادورا"),
        w(G_WELD, "Perno de alta resistencia", "مسمار عالي المقاومة", "بيرنو دي ألتا ريسيستينثيا"),
        w(G_WELD, "Llave dinamométrica", "مفتاح عزم الشد", "ياييه ديناموميتريكا"),
        w(G_WELD, "Arandela / Tuerca", "وردة / صامولة", "أرانديلا / تويركا"),
        w(G_WELD, "Perfil en U", "قطاع حديد حرف U", "بيرفيل إن أو"),
        w(G_WELD, "Ángulo metálico (L)", "زاوية حديد حرف L", "أنغولو ميتاليكو"),
        w(G_WELD, "Perfil tubular / Hueco", "قطاع مربع / مستطيل مفرّغ", "بيرفيل توبولار"),
        w(G_WELD, "Arriostramiento", "رباط تقوية / شكّال", "أريوسترامينتو"),
        w(G_WELD, "Cercha metálica", "جمالون حديدي", "ثيرتشا ميتاليكا"),
        s(G_WELD, "Aprieta los pernos con una llave dinamométrica calibrada.", "شدّ المسامير بمفتاح عزم معاير."),
        s(G_WELD, "Limpia la escoria del cordón antes de la inspección.", "نظّف خبث اللحام قبل الفحص."),

        // BBS
        w(G_BBS, "Acero principal", "السيخ الرئيسي", "أثيرو برينثيبال"),
        w(G_BBS, "Acero de repartición", "حديد التوزيع", "أثيرو دي ريبارتيثيون"),
        w(G_BBS, "Acero superior adicional", "حديد إضافي علوي", "أثيرو سوبيريور"),
        w(G_BBS, "Varilla doblada / Caballo", "سيخ مكسّح", "فارييا دوبلادا"),
        w(G_BBS, "Acero por retracción", "حديد الانكماش", "أثيرو بور ريتراكثيون"),
        w(G_BBS, "Marca de barra", "رمز / رقم السيخ في الجدول", "ماركا دي بارا"),
        w(G_BBS, "Longitud de corte", "طول القص للسيخ", "لونخيتود دي كورتيه"),
        w(G_BBS, "Radio de doblado", "نصف قطر الثني", "راديو دي دوبلادو"),
        w(G_BBS, "Longitud de gancho", "زيادة العكفة / الخطّاف", "لونخيتود دي غانتشو"),
        w(G_BBS, "Peso por metro (kg/m)", "الوزن للمتر الطولي", "بيسو بور ميترو"),
        w(G_BBS, "Tonelaje total", "الوزن الإجمالي بالطن", "تونيلاخيه توتال"),
        w(G_BBS, "Cople / Conector mecánico", "وصلة ميكانيكية للأسياخ", "كوبليه ميكانيكو"),
        w(G_BBS, "Etiqueta del paquete", "بطاقة تعريف حزمة الحديد", "إتيكيتا ديل باكيتيه"),
        s(G_BBS, "Verifica la marca B12 en la planilla de hierros.", "راجع السيخ B12 في جدول التفريد."),
        s(G_BBS, "No pongas todos los traslapes en la misma sección.", "لا تضع جميع وصلات التراكب في نفس المقطع."),

        // Units & surveying
        w(G_UNITS, "Milímetro (mm)", "مليمتر", "ميليميترو"),
        w(G_UNITS, "Centímetro (cm)", "سنتيمتر", "ثينتيميترو"),
        w(G_UNITS, "Metro cuadrado (m²)", "متر مربع", "ميترو كوادرادو"),
        w(G_UNITS, "Metro cúbico (m³)", "متر مكعب", "ميترو كوبيكو"),
        w(G_UNITS, "Pendiente", "الميل / الانحدار", "بينديينتيه"),
        w(G_UNITS, "Banco de nivel (BM)", "نقطة مرجعية للمناسيب", "بانكو دي نيفيل"),
        w(G_UNITS, "Cota de referencia", "منسوب الصفر المرجعي", "كوتا دي ريفيرينثيا"),
        w(G_UNITS, "Flecha de corte", "سهم اتجاه القطاع", "فليتشا دي كورتيه"),
        w(G_UNITS, "Achurado / Rayado", "التهشير في المخطط", "أتشودو / رايادو"),
        w(G_UNITS, "Línea punteada", "خط متقطع / مخفي", "لينيا بونتيادا"),
        w(G_UNITS, "Flecha de norte", "سهم الشمال", "فليتشا دي نورتيه"),
        w(G_UNITS, "Tabla de cantidades (BOQ)", "جدول الكميات والمواصفات", "تابلا دي كانتيداديس"),
        w(G_UNITS, "Plano de implantación", "مخطط الموقع العام", "بلانو دي إمبلانتاثيون"),
        w(G_UNITS, "Ángulo recto (90°)", "زاوية قائمة", "أنغولو ريكتو"),
        w(G_UNITS, "Diagonal", "القطر / الضلع المائل", "دياغونال"),
        w(G_UNITS, "Perímetro", "المحيط", "بيريميترو"),
        w(G_UNITS, "Estación total", "جهاز المحطة الشاملة", "إستاثيون توتال"),
        s(G_UNITS, "Mide la diagonal para asegurar la escuadra.", "قِس القطر للتأكد من الزاوية القائمة."),
        s(G_UNITS, "Verifica el espesor de la losa y el nivel terminado.", "تحقق من سماكة البلاطة والمنسوب النهائي."),

        // Dialogue
        s(G_DIALOGUE, "Espera la señal del operador de grúa antes de izar.", "انتظر إشارة عامل الونش قبل الرفع."),
        s(G_DIALOGUE, "¿Tenemos permiso de trabajo en caliente hoy?", "هل لدينا تصريح عمل ساخن للحام اليوم؟"),
        s(G_DIALOGUE, "Es un punto de inspección obligatorio; no cierres aún.", "هذه نقطة استلام إلزامية؛ لا تغلق الآن."),
        s(G_DIALOGUE, "Revisa la etiqueta del paquete antes de subir las varillas.", "تحقق من بطاقة الحزمة قبل رفع الأسياخ."),
        s(G_DIALOGUE, "Ajusta la alineación del encofrado dos centímetros.", "عدّل استقامة الشدّة الخشبية سنتيمترين."),
        s(G_DIALOGUE, "Empecemos la charla de seguridad de la mañana.", "لنبدأ إيجاز السلامة الصباحي."),
        s(G_DIALOGUE, "Marca claramente el eje C con el hilo de tiza.", "حدّد المحور C بوضوح بخيط الطباشير."),
        s(G_DIALOGUE, "Mantén libre el paso; nadie camine bajo la carga.", "أبقِ المسار خالياً؛ لا أحد يمشي تحت الحمل."),
        s(G_DIALOGUE, "Gracias por detectar esa diferencia en el plano.", "شكراً لاكتشافك هذا التعارض في المخطط."),
        s(G_DIALOGUE, "¿Cuántos metros de varilla de dieciséis quedan?", "كم متراً من حديد 16 ملم متبقٍ؟"),

        // Quality
        w(G_QUALITY, "Probeta / Cubo de hormigón", "عينة مكعب خرساني للفحص", "بروبيتا دي أورميغون"),
        w(G_QUALITY, "Cono de Abrams", "مخروط اختبار الهبوط", "كونو دي أبرامز"),
        w(G_QUALITY, "Resistencia a compresión", "مقاومة الضغط للخرسانة", "ريسيستينثيا آ كومبريسيون"),
        w(G_QUALITY, "Barrera de humedad", "عازل رطوبة أسفل الصبة", "باريرا دي أوميداد"),
        w(G_QUALITY, "Junta de dilatación", "فاصل تمدّد", "خونتا دي ديلاتاثيون"),
        w(G_QUALITY, "Junta de construcción", "فاصل صبّ", "خونتا دي كونستروكثيون"),
        w(G_QUALITY, "Cangrejera / Coquera", "تعشيش الخرسانة", "كانغريخيرا"),
        w(G_QUALITY, "Segregación", "انفصال حبيبي للخرسانة", "سيغريغاثيون"),
        w(G_QUALITY, "Compactación", "دمك الخرسانة", "كومباكتاثيون"),
        w(G_QUALITY, "Secuencia de vaciado", "ترتيب خطوات الصبّ", "سيكوينثيا دي باثيادو"),
        w(G_QUALITY, "Certificado de ensayo", "شهادة اختبار ومطابقة", "ثيرتيفيكادو دي إنسايو"),
        w(G_QUALITY, "Lista de chequeo previo", "قائمة فحص ما قبل الصبّ", "ليستا دي تشيكيو"),
        s(G_QUALITY, "Toma tres muestras de cada camión mezclador.", "خذ ثلاث عينات من كل خلاطة."),
        s(G_QUALITY, "Revisa si hay cangrejeras después de desencofrar.", "افحص للتأكد من عدم وجود تعشيش بعد فك الشدّة."),
    )
}
