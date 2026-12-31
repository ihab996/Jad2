package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FavoritesStore
import com.example.data.LexiconCacheStore
import com.example.data.curriculum.GrammarReferenceData
import com.example.data.lexicon.LifeTopicId
import com.example.data.lexicon.LifeTopicsData
import com.example.data.lexicon.MegaLexiconData
import com.example.domain.model.DailyScenario
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.TutorId
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose

private enum class GlobalSearchFilter(val labelAr: String) {
    ALL("الكل"),
    TOPICS("أقسام الحياة"),
    LEXICON("القاموس"),
    GRAMMAR("قواعد وأمثال"),
    SCENARIOS("سيناريوهات"),
}

private sealed class GlobalSearchHit(val uniqueKey: String) {
    data class WordHit(
        val key: String,
        val term: String,
        val arabicMeaning: String,
        val phoneticHint: String,
        val exampleSentence: String = "",
        val exampleArabic: String = "",
        val sourceAr: String,
        val isFromTopic: Boolean,
        val topicId: LifeTopicId? = null,
    ) : GlobalSearchHit(key)

    data class GrammarHit(
        val key: String,
        val titleAr: String,
        val term: String,
        val arabicMeaning: String,
        val levelCode: String,
        val isIdiom: Boolean,
    ) : GlobalSearchHit(key)

    data class ScenarioHit(
        val scenario: DailyScenario,
    ) : GlobalSearchHit("sc_${scenario.key}")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalSearchScreen(
    language: LanguageDefinition,
    scenarios: List<DailyScenario>,
    lexiconCacheStore: LexiconCacheStore,
    favoritesStore: FavoritesStore,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticeWithWeam: (String) -> Unit,
    onOpenLifeTopic: (LifeTopicId) -> Unit,
    onStartScenario: (DailyScenario) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val cachedMap by lexiconCacheStore.entriesByLang.collectAsStateWithLifecycle()
    val favoritesMap by favoritesStore.itemsByLang.collectAsStateWithLifecycle()
    val favoriteKeys = remember(favoritesMap, language.code) {
        favoritesMap[language.code].orEmpty().map { it.normalizedKey }.toSet()
    }

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(GlobalSearchFilter.ALL) }

    val suggestionChips = remember {
        listOf("المعمار", "الحديد", "welding", "الطبيب", "العمل", "الأسرة", "hello", "صباح", "السفر")
    }

    // Build searchable pool once per language & cache update
    val searchablePool = remember(language.code, cachedMap, scenarios) {
        val aiEntries = cachedMap[language.code].orEmpty()
        val topicHits = buildList {
            LifeTopicId.entries.forEach { topic ->
                LifeTopicsData.itemsFor(language.code, topic).forEachIndexed { idx, item ->
                    add(
                        GlobalSearchHit.WordHit(
                            key = "tp_${topic.id}_${idx}_${item.term}",
                            term = item.term,
                            arabicMeaning = item.arabicMeaning,
                            phoneticHint = item.phoneticHint,
                            sourceAr = topic.titleAr,
                            isFromTopic = true,
                            topicId = topic,
                        ),
                    )
                }
            }
            aiEntries.forEach { entry ->
                add(
                    GlobalSearchHit.WordHit(
                        key = "ai_${entry.id}",
                        term = entry.term,
                        arabicMeaning = entry.arabicMeaning,
                        phoneticHint = entry.phoneticHint,
                        exampleSentence = entry.exampleSentence,
                        exampleArabic = entry.exampleArabic,
                        sourceAr = entry.categoryAr.ifBlank { "ذكاء • محفوظ" },
                        isFromTopic = false,
                    ),
                )
            }
        }

        val lexiconHits = MegaLexiconData.allBuiltInFor(language.code).map { entry ->
            GlobalSearchHit.WordHit(
                key = "lx_${entry.id}",
                term = entry.term,
                arabicMeaning = entry.arabicMeaning,
                phoneticHint = entry.phoneticHint,
                exampleSentence = entry.exampleSentence,
                exampleArabic = entry.exampleArabic,
                sourceAr = "القاموس • ${entry.categoryAr}",
                isFromTopic = false,
            )
        }

        val grammarHits = buildList {
            GrammarReferenceData.rulesFor(language.code).forEach { r ->
                add(
                    GlobalSearchHit.GrammarHit(
                        key = "gr_${r.id}",
                        titleAr = r.titleAr,
                        term = r.exampleTarget,
                        arabicMeaning = r.summaryAr,
                        levelCode = r.level.code,
                        isIdiom = false,
                    ),
                )
            }
            GrammarReferenceData.idiomsFor(language.code).forEach { idm ->
                add(
                    GlobalSearchHit.GrammarHit(
                        key = "id_${idm.id}",
                        titleAr = idm.realMeaningAr,
                        term = idm.phrase,
                        arabicMeaning = idm.literalMeaningAr,
                        levelCode = idm.level.code,
                        isIdiom = true,
                    ),
                )
            }
        }

        val scenarioHits = scenarios.map { GlobalSearchHit.ScenarioHit(it) }
        Triple(topicHits + lexiconHits, grammarHits, scenarioHits)
    }

    val results = remember(searchablePool, query, filter) {
        val q = query.trim().lowercase()
        if (q.length < 2) return@remember emptyList()
        val (wordPool, grammarPool, scenarioPool) = searchablePool
        val out = mutableListOf<GlobalSearchHit>()

        if (filter == GlobalSearchFilter.ALL || filter == GlobalSearchFilter.SCENARIOS) {
            out.addAll(
                scenarioPool.filter { hit ->
                    val s = hit.scenario
                    val preview = s.starterPhrasesByLang[language.code].orEmpty().lowercase()
                    s.titleAr.lowercase().contains(q) ||
                        s.subtitleAr.lowercase().contains(q) ||
                        preview.contains(q)
                }.take(10),
            )
        }

        if (filter == GlobalSearchFilter.ALL || filter == GlobalSearchFilter.GRAMMAR) {
            out.addAll(
                grammarPool.filter { g ->
                    g.titleAr.lowercase().contains(q) ||
                        g.term.lowercase().contains(q) ||
                        g.arabicMeaning.lowercase().contains(q)
                }.take(15),
            )
        }

        if (filter == GlobalSearchFilter.ALL || filter == GlobalSearchFilter.TOPICS || filter == GlobalSearchFilter.LEXICON) {
            val seenTerms = mutableSetOf<String>()
            for (hit in wordPool) {
                if (filter == GlobalSearchFilter.TOPICS && !hit.isFromTopic) continue
                if (filter == GlobalSearchFilter.LEXICON && hit.isFromTopic) continue
                val matches = hit.term.lowercase().contains(q) ||
                    hit.arabicMeaning.lowercase().contains(q) ||
                    hit.phoneticHint.lowercase().contains(q) ||
                    hit.sourceAr.lowercase().contains(q)
                if (matches && seenTerms.add(hit.term.trim().lowercase())) {
                    out.add(hit)
                    if (out.size >= 60) break
                }
            }
        }
        out
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("global_search_back"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("البحث الشامل الفوري", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • يبحث في 17 قسماً والقاموس والقواعد والسيناريوهات",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "مسح")
                        }
                    }
                },
                placeholder = { Text("ابحث بالعربية أو بـ ${language.nameAr} أو بالنطق...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input"),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(GlobalSearchFilter.entries) { tab ->
                    FilterChip(
                        selected = filter == tab,
                        onClick = { filter = tab },
                        label = { Text(tab.labelAr, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("global_search_filter_${tab.name.lowercase()}"),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (query.trim().length < 2) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "اقتراحات سريعة للبحث:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    suggestionChips.forEach { chip ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { query = chip },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                Text(chip, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "انتقال مباشر للأقسام المميّزة:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickTopicJumpCard(
                        title = "المعمار والحديد",
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = { onOpenLifeTopic(LifeTopicId.ARCHITECTURE_STEELWORK) },
                        modifier = Modifier.weight(1f),
                    )
                    QuickTopicJumpCard(
                        title = "الطبيب والجسم",
                        accent = WeamRose,
                        onClick = { onOpenLifeTopic(LifeTopicId.DOCTOR_BODY) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickTopicJumpCard(
                        title = "المقابلات والعمل",
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenLifeTopic(LifeTopicId.INTERVIEWS_WORK) },
                        modifier = Modifier.weight(1f),
                    )
                    QuickTopicJumpCard(
                        title = "الزواج والأسرة",
                        accent = JadEmerald,
                        onClick = { onOpenLifeTopic(LifeTopicId.MARRIAGE_FAMILY) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else if (results.isEmpty()) {
            Column(modifier = Modifier.padding(16.dp)) {
                EmptyHintCard(
                    title = "لا توجد نتائج لـ «${query.trim()}»",
                    subtitle = "جرّب كلمة أقصر أو غيّر التصنيف إلى «الكل».",
                    icon = Icons.Rounded.Search,
                )
            }
        } else {
            Text(
                text = "تم العثور على ${results.size} نتيجة",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(results, key = { it.uniqueKey }) { hit ->
                    when (hit) {
                        is GlobalSearchHit.WordHit -> {
                            val isSaved = favoriteKeys.contains(hit.term.trim().lowercase())
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = (if (hit.isFromTopic) WeamRose else MaterialTheme.colorScheme.primary).copy(alpha = 0.12f),
                                        ) {
                                            Text(
                                                text = hit.sourceAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (hit.isFromTopic) WeamRose else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                maxLines = 1,
                                            )
                                        }
                                        LtrText(hit.term, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                        Text(hit.arabicMeaning, style = MaterialTheme.typography.bodyMedium)
                                        if (hit.phoneticHint.isNotBlank()) {
                                            Text(
                                                text = hit.phoneticHint,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            favoritesStore.toggleFavorite(
                                                langCode = language.code,
                                                term = hit.term,
                                                arabicMeaning = hit.arabicMeaning,
                                                phoneticHint = hit.phoneticHint,
                                                exampleSentence = hit.exampleSentence,
                                                exampleArabic = hit.exampleArabic,
                                                sourceAr = hit.sourceAr,
                                            )
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = if (isSaved) "إزالة من المفضلة" else "حفظ في المفضلة",
                                            tint = if (isSaved) WeamRose else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onSpeak(hit.term, TutorId.IHAB, false) }) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع", tint = JadEmerald)
                                    }
                                    IconButton(onClick = { onPracticeWithWeam(hit.term) }) {
                                        Icon(Icons.Rounded.Mic, contentDescription = "درّب نطقي مع وئام", tint = WeamRose)
                                    }
                                }
                            }
                        }

                        is GlobalSearchHit.GrammarHit -> {
                            val isSaved = favoriteKeys.contains(hit.term.trim().lowercase())
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, (if (hit.isIdiom) JadGold else JadEmerald).copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = (if (hit.isIdiom) JadGold else JadEmerald).copy(alpha = 0.16f),
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoStories,
                                                contentDescription = null,
                                                tint = if (hit.isIdiom) MaterialTheme.colorScheme.onSurface else JadEmerald,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${if (hit.isIdiom) "تعبير أصيل" else "قاعدة"} • ${hit.levelCode}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (hit.isIdiom) MaterialTheme.colorScheme.onSurfaceVariant else JadEmerald,
                                        )
                                        LtrText(hit.term, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(hit.titleAr, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(
                                        onClick = {
                                            favoritesStore.toggleFavorite(
                                                langCode = language.code,
                                                term = hit.term,
                                                arabicMeaning = hit.titleAr,
                                                sourceAr = if (hit.isIdiom) "تعبيرات وأمثال" else "قواعد اللغة",
                                            )
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = if (isSaved) "إزالة من المفضلة" else "حفظ في المفضلة",
                                            tint = if (isSaved) WeamRose else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onSpeak(hit.term, TutorId.WEAM, true) }) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع", tint = JadEmerald)
                                    }
                                }
                            }
                        }

                        is GlobalSearchHit.ScenarioHit -> {
                            val s = hit.scenario
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onStartScenario(s) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.Forum, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("سيناريو محادثة • ${s.difficultyRange}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(s.titleAr, style = MaterialTheme.typography.titleSmall)
                                        Text(s.subtitleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "ابدأ المحادثة", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun QuickTopicJumpCard(
    title: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Category, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        }
    }
}
