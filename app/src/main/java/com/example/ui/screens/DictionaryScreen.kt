package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.friendlyFirebaseAiError
import com.example.data.AiTutorService
import com.example.data.FavoritesStore
import com.example.data.LexiconCacheStore
import com.example.data.lexicon.LexiconEntry
import com.example.data.lexicon.LexiconEntryType
import com.example.data.lexicon.MegaLexiconData
import com.example.domain.model.CefrLevel
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.TutorId
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose
import kotlinx.coroutines.launch

private enum class LexiconFilterTab(val labelAr: String) {
    ALL("الكل"),
    WORDS("كلمات"),
    SENTENCES("جمل"),
    EXPRESSIONS("تعبيرات"),
    AI_SAVED("محفوظاتي الذكية"),
}

@Composable
fun DictionaryScreen(
    language: LanguageDefinition,
    defaultLevel: CefrLevel = CefrLevel.A1,
    aiTutorService: AiTutorService,
    lexiconCacheStore: LexiconCacheStore,
    favoritesStore: FavoritesStore,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticeWithWeam: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    val cachedMap by lexiconCacheStore.entriesByLang.collectAsStateWithLifecycle()
    val favoritesMap by favoritesStore.itemsByLang.collectAsStateWithLifecycle()
    val favoriteKeys = remember(favoritesMap, language.code) {
        favoritesMap[language.code].orEmpty().map { it.normalizedKey }.toSet()
    }
    val aiEntries = remember(cachedMap, language.code) {
        cachedMap[language.code].orEmpty()
    }
    val builtInEntries = remember(language.code) {
        MegaLexiconData.allBuiltInFor(language.code)
    }
    val allEntries = remember(aiEntries, builtInEntries) {
        // AI-saved newest entries appear first so generated packs are immediately visible
        aiEntries + builtInEntries
    }

    var query by remember { mutableStateOf("") }
    var levelFilter by remember { mutableStateOf<CefrLevel?>(null) }
    var typeTab by remember { mutableStateOf(LexiconFilterTab.ALL) }

    var showGenerator by remember { mutableStateOf(false) }
    var selectedTopic by remember { mutableStateOf(MegaLexiconData.lexiconTopicsAr.first()) }
    var genLevel by remember(defaultLevel) { mutableStateOf(defaultLevel) }
    var genType by remember { mutableStateOf<LexiconEntryType?>(null) }
    var isGenerating by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val filtered = remember(allEntries, query, levelFilter, typeTab) {
        val q = query.trim().lowercase()
        allEntries.filter { entry ->
            val matchTab = when (typeTab) {
                LexiconFilterTab.ALL -> true
                LexiconFilterTab.WORDS -> entry.type == LexiconEntryType.WORD
                LexiconFilterTab.SENTENCES -> entry.type == LexiconEntryType.SENTENCE
                LexiconFilterTab.EXPRESSIONS -> entry.type == LexiconEntryType.EXPRESSION
                LexiconFilterTab.AI_SAVED -> entry.isAiGenerated
            }
            val matchLevel = levelFilter == null || entry.level == levelFilter
            val matchQuery = q.isEmpty() ||
                entry.term.lowercase().contains(q) ||
                entry.arabicMeaning.lowercase().contains(q) ||
                entry.exampleSentence.lowercase().contains(q) ||
                entry.exampleArabic.lowercase().contains(q) ||
                entry.categoryAr.lowercase().contains(q)
            matchTab && matchLevel && matchQuery
        }
    }

    val wordCount = remember(allEntries) { allEntries.count { it.type == LexiconEntryType.WORD } }
    val sentenceCount = remember(allEntries) { allEntries.count { it.type == LexiconEntryType.SENTENCE } }
    val exprCount = remember(allEntries) { allEntries.count { it.type == LexiconEntryType.EXPRESSION } }

    fun triggerGeneration(customQuery: String? = null) {
        if (isGenerating) return
        isGenerating = true
        statusMessage = null
        isError = false
        scope.launch {
            runCatching {
                val existing = allEntries.map { it.term }.toSet()
                aiTutorService.generateLexiconPack(
                    language = language,
                    level = genLevel,
                    topicAr = selectedTopic,
                    requestedType = if (customQuery.isNullOrBlank()) genType else null,
                    count = 12,
                    searchQuery = customQuery,
                    existingTerms = existing,
                )
            }.onSuccess { generated ->
                val added = lexiconCacheStore.addEntries(language.code, generated)
                isError = false
                statusMessage = if (added > 0) {
                    "تمت إضافة $added مدخل جديد وحُفظت محلياً للاستخدام دون إنترنت!"
                } else {
                    "العناصر المولّدة موجودة مسبقاً؛ جرّب مجالاً أو مستوى آخر."
                }
                if (customQuery.isNullOrBlank() && added > 0) {
                    typeTab = LexiconFilterTab.AI_SAVED
                }
            }.onFailure { err ->
                isError = true
                statusMessage = friendlyFirebaseAiError(err, "تعذّر التوليد الآن، تحقّق من الاتصال وحاول مجدداً.")
            }
            isGenerating = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("dictionary_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("الموسوعة اللغوية اللامحدودة", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • $wordCount كلمة • $sentenceCount جملة • $exprCount تعبير",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Search bar
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        "ابحث عن أي كلمة أو جملة أو تعبير بالعربية أو بـ ${language.nameAr}…",
                        style = MaterialTheme.typography.bodySmall,
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dictionary_search_input"),
            )

            // Expandable Unlimited AI Generator Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "توسيع لا محدود بالذكاء الاصطناعي",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Text(
                                text = "ولّد آلاف الكلمات والجمل والتعبيرات حسب المجال واحفظها محلياً",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                            )
                        }
                        IconButton(
                            onClick = { showGenerator = !showGenerator },
                            modifier = Modifier.testTag("toggle_ai_lexicon_generator"),
                        ) {
                            Icon(
                                imageVector = if (showGenerator) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (showGenerator) "إخفاء المولّد" else "إظهار المولّد",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }

                    AnimatedVisibility(visible = showGenerator) {
                        Column(
                            modifier = Modifier.padding(top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "اختر المجال:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(MegaLexiconData.lexiconTopicsAr) { topic ->
                                    FilterChip(
                                        selected = selectedTopic == topic,
                                        onClick = { selectedTopic = topic },
                                        label = { Text(topic, style = MaterialTheme.typography.labelSmall) },
                                    )
                                }
                            }

                            Text(
                                text = "النوع والمستوى:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = genType == null,
                                        onClick = { genType = null },
                                        label = { Text("متنوّع") },
                                    )
                                }
                                items(LexiconEntryType.entries) { t ->
                                    FilterChip(
                                        selected = genType == t,
                                        onClick = { genType = t },
                                        label = { Text(t.pluralAr) },
                                    )
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(CefrLevel.entries) { lvl ->
                                    FilterChip(
                                        selected = genLevel == lvl,
                                        onClick = { genLevel = lvl },
                                        label = { Text(lvl.code) },
                                    )
                                }
                            }

                            Button(
                                onClick = { triggerGeneration(null) },
                                enabled = !isGenerating,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("generate_lexicon_pack_button"),
                            ) {
                                if (isGenerating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onTertiary,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("جارٍ توليد 12 عنصراً وحفظها…")
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("ولّد +12 عنصر جديد الآن")
                                }
                            }
                        }
                    }

                    if (!statusMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = statusMessage.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isError) MaterialTheme.colorScheme.error else JadEmerald,
                        )
                    }
                }
            }

            // Type Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(LexiconFilterTab.entries) { tab ->
                    val count = when (tab) {
                        LexiconFilterTab.ALL -> allEntries.size
                        LexiconFilterTab.WORDS -> wordCount
                        LexiconFilterTab.SENTENCES -> sentenceCount
                        LexiconFilterTab.EXPRESSIONS -> exprCount
                        LexiconFilterTab.AI_SAVED -> aiEntries.size
                    }
                    FilterChip(
                        selected = typeTab == tab,
                        onClick = { typeTab = tab },
                        label = { Text("${tab.labelAr} ($count)") },
                        modifier = Modifier.testTag("lexicon_tab_${tab.name.lowercase()}"),
                    )
                }
            }

            // CEFR Level Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = levelFilter == null,
                        onClick = { levelFilter = null },
                        label = { Text("كل المستويات") },
                    )
                }
                items(CefrLevel.entries) { lvl ->
                    FilterChip(
                        selected = levelFilter == lvl,
                        onClick = { levelFilter = lvl },
                        label = { Text(lvl.code) },
                    )
                }
            }

            // Quick AI lookup CTA when user types a query
            if (query.trim().length >= 2) {
                OutlinedButton(
                    onClick = { triggerGeneration(query.trim()) },
                    enabled = !isGenerating,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ai_lookup_query_button"),
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("جارٍ البحث والتوليد…")
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("وسّع «${query.trim()}» بجمل وتعبيرات بالذكاء الاصطناعي")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (filtered.isEmpty()) {
            Column(modifier = Modifier.padding(16.dp)) {
                EmptyHintCard(
                    title = if (typeTab == LexiconFilterTab.AI_SAVED) {
                        "لا توجد مدخلات مولّدة محفوظة بعد"
                    } else {
                        "لا توجد نتائج محلية مطابقة"
                    },
                    subtitle = if (typeTab == LexiconFilterTab.AI_SAVED) {
                        "افتح بطاقة «توسيع لا محدود بالذكاء الاصطناعي» بالأعلى لتوليد كلمات وجمل وتعبيرات وحفظها دون إنترنت."
                    } else {
                        "اضغط زر «وسّع بالذكاء الاصطناعي» بالأعلى للحصول على الترجمة والجمل والتعبيرات المرتبطة فوراً."
                    },
                    icon = Icons.Rounded.Search,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.id }) { entry ->
                    val isFav = favoriteKeys.contains(entry.term.trim().lowercase())
                    LexiconEntryCard(
                        entry = entry,
                        isFavorite = isFav,
                        onToggleFavorite = {
                            favoritesStore.toggleFavorite(
                                langCode = language.code,
                                term = entry.term,
                                arabicMeaning = entry.arabicMeaning,
                                phoneticHint = entry.phoneticHint,
                                exampleSentence = entry.exampleSentence,
                                exampleArabic = entry.exampleArabic,
                                sourceAr = "القاموس • ${entry.categoryAr}",
                            )
                        },
                        onSpeak = onSpeak,
                        onPracticeWithWeam = onPracticeWithWeam,
                        onDeleteAi = if (entry.isAiGenerated) {
                            { lexiconCacheStore.removeEntry(language.code, entry.id) }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LexiconEntryCard(
    entry: LexiconEntry,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticeWithWeam: (String) -> Unit,
    onDeleteAi: (() -> Unit)?,
) {
    val typeColor = when (entry.type) {
        LexiconEntryType.WORD -> MaterialTheme.colorScheme.primary
        LexiconEntryType.SENTENCE -> JadEmerald
        LexiconEntryType.EXPRESSION -> JadGold
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = entry.level.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = typeColor.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = entry.type.titleAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entry.type == LexiconEntryType.EXPRESSION) MaterialTheme.colorScheme.onSurface else typeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                if (entry.isAiGenerated) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Text(
                            text = "ذكاء • محفوظ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = entry.categoryAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                if (onDeleteAi != null) {
                    IconButton(onClick = onDeleteAi) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف المدخل المحفوظ",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    LtrText(
                        text = entry.term,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = entry.arabicMeaning,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (entry.phoneticHint.isNotBlank()) {
                        Text(
                            text = entry.phoneticHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("lexicon_fav_${entry.id}"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "إزالة من المفضلة" else "حفظ في المفضلة",
                        tint = if (isFavorite) WeamRose else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = { onSpeak(entry.term, TutorId.IHAB, false) }) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع", tint = JadEmerald)
                }
                IconButton(onClick = { onPracticeWithWeam(entry.term) }) {
                    Icon(Icons.Rounded.Mic, contentDescription = "درّب نطقي مع وئام", tint = WeamRose)
                }
            }

            if (entry.exampleSentence.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        LtrText(entry.exampleSentence, style = MaterialTheme.typography.bodySmall)
                        if (entry.exampleArabic.isNotBlank()) {
                            Text(
                                text = entry.exampleArabic,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    TextButton(onClick = { onSpeak(entry.exampleSentence, TutorId.WEAM, true) }) {
                        Text("ببطء", style = MaterialTheme.typography.labelSmall, color = WeamRose)
                    }
                }
            }
        }
    }
}
