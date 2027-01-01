package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.friendlyFirebaseAiError
import com.example.data.AiTutorService
import com.example.data.FavoritesStore
import com.example.data.LexiconCacheStore
import com.example.data.lexicon.LifeTopicId
import com.example.data.lexicon.LifeTopicItem
import com.example.data.lexicon.LifeTopicsCurriculumMatcher
import com.example.data.lexicon.LifeTopicsData
import com.example.domain.model.CefrLevel
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.TutorId
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.LifeTopicQuickQuiz
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose
import kotlinx.coroutines.launch

@Composable
fun LifeTopicsScreen(
    language: LanguageDefinition,
    activeLevel: CefrLevel,
    aiTutorService: AiTutorService,
    lexiconCacheStore: LexiconCacheStore,
    favoritesStore: FavoritesStore,
    initialTopic: LifeTopicId? = null,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticeWithWeam: (String) -> Unit,
    onStartLinkedScenario: (String) -> Unit,
    onBack: () -> Unit,
) {
    var selectedTopic by remember(initialTopic) { mutableStateOf<LifeTopicId?>(initialTopic) }
    val cachedMap by lexiconCacheStore.entriesByLang.collectAsStateWithLifecycle()
    val favoritesMap by favoritesStore.itemsByLang.collectAsStateWithLifecycle()
    val favoriteKeys = remember(favoritesMap, language.code) {
        favoritesMap[language.code].orEmpty().map { it.normalizedKey }.toSet()
    }
    val allAiEntries = remember(cachedMap, language.code) {
        cachedMap[language.code].orEmpty()
    }

    BackHandler {
        if (selectedTopic != null) {
            selectedTopic = null
        } else {
            onBack()
        }
    }

    val currentTopic = selectedTopic
    if (currentTopic == null) {
        LifeTopicsGrid(
            language = language,
            aiEntriesCountByTopic = remember(allAiEntries) {
                LifeTopicId.entries.associateWith { topic ->
                    allAiEntries.count { it.categoryAr == topic.titleAr }
                }
            },
            onSelectTopic = { selectedTopic = it },
            onBack = onBack,
        )
    } else {
        LifeTopicDetailView(
            topic = currentTopic,
            language = language,
            activeLevel = activeLevel,
            aiTutorService = aiTutorService,
            lexiconCacheStore = lexiconCacheStore,
            savedAiItems = remember(allAiEntries, currentTopic) {
                allAiEntries
                    .filter { it.categoryAr == currentTopic.titleAr }
                    .map {
                        LifeTopicItem(
                            groupAr = "مضاف بالذكاء الاصطناعي • محفوظ",
                            term = it.term,
                            arabicMeaning = it.arabicMeaning,
                            phoneticHint = it.phoneticHint,
                            isSentence = it.term.split(Regex("\\s+")).size >= 4,
                        )
                    }
            },
            onSpeak = onSpeak,
            onPracticeWithWeam = onPracticeWithWeam,
            favoriteKeys = favoriteKeys,
            onToggleFavorite = { item ->
                favoritesStore.toggleFavorite(
                    langCode = language.code,
                    term = item.term,
                    arabicMeaning = item.arabicMeaning,
                    phoneticHint = item.phoneticHint,
                    sourceAr = currentTopic.titleAr,
                )
            },
            onStartScenario = currentTopic.linkedScenarioKey?.let { key ->
                { onStartLinkedScenario(key) }
            },
            onBack = { selectedTopic = null },
        )
    }
}

@Composable
private fun LifeTopicsGrid(
    language: LanguageDefinition,
    aiEntriesCountByTopic: Map<LifeTopicId, Int>,
    onSelectTopic: (LifeTopicId) -> Unit,
    onBack: () -> Unit,
) {
    val featuredTopic = LifeTopicId.ARCHITECTURE_STEELWORK
    val rows = remember { LifeTopicId.entries.filter { it != featuredTopic }.chunked(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("life_topics_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("أقسام الحياة والمفردات", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • 17 قسماً عملياً قابلاً للتوسيع بلا حدود",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                val featMatched = remember(language.code) {
                    LifeTopicsCurriculumMatcher.matchedItemsFor(language.code, featuredTopic).size
                }
                val featCount = LifeTopicsData.countFor(language.code, featuredTopic) + featMatched + (aiEntriesCountByTopic[featuredTopic] ?: 0)
                val goal = LifeTopicsCurriculumMatcher.TOPIC_WORD_GOAL
                val featRatio = (featCount.toFloat() / goal).coerceIn(0.03f, 1f)
                val featAccent = MaterialTheme.colorScheme.secondary
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, featAccent.copy(alpha = 0.45f)),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    featAccent.copy(alpha = 0.16f),
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                ),
                            ),
                        )
                        .clickable { onSelectTopic(featuredTopic) }
                        .testTag("life_topic_card_${featuredTopic.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = featAccent.copy(alpha = 0.2f),
                                modifier = Modifier.size(52.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = topicIcon(featuredTopic),
                                        contentDescription = featuredTopic.titleAr,
                                        tint = featAccent,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = featAccent.copy(alpha = 0.18f),
                                ) {
                                    Text(
                                        text = "قسم مميّز • تركيز عملي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = featAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                                Text(
                                    text = featuredTopic.titleAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (featCount >= goal) JadEmerald.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            ) {
                                Text(
                                    text = "$featCount / $goal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (featCount >= goal) JadEmerald else featAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                        Text(
                            text = featuredTopic.subtitleAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LinearProgressIndicator(
                            progress = { featRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = if (featCount >= goal) JadEmerald else featAccent,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
                        )
                    }
                }
            }

            items(rows) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { topic ->
                        val accent = topicAccent(topic)
                        val matchedCount = remember(language.code, topic) {
                            LifeTopicsCurriculumMatcher.matchedItemsFor(language.code, topic).size
                        }
                        val count = LifeTopicsData.countFor(language.code, topic) + matchedCount + (aiEntriesCountByTopic[topic] ?: 0)
                        val goal = LifeTopicsCurriculumMatcher.TOPIC_WORD_GOAL
                        val ratio = (count.toFloat() / goal).coerceIn(0.03f, 1f)
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onSelectTopic(topic) }
                                .testTag("life_topic_card_${topic.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = accent.copy(alpha = 0.16f),
                                    modifier = Modifier.size(46.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = topicIcon(topic),
                                            contentDescription = topic.titleAr,
                                            tint = accent,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = topic.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = topic.subtitleAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                )
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = if (count >= goal) JadEmerald else accent,
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accent.copy(alpha = 0.12f),
                                ) {
                                    Text(
                                        text = "$count / $goal عنصر",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (topic == LifeTopicId.SHOPPING) MaterialTheme.colorScheme.onSurface else accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun LifeTopicDetailView(
    topic: LifeTopicId,
    language: LanguageDefinition,
    activeLevel: CefrLevel,
    aiTutorService: AiTutorService,
    lexiconCacheStore: LexiconCacheStore,
    savedAiItems: List<LifeTopicItem>,
    favoriteKeys: Set<String>,
    onToggleFavorite: (LifeTopicItem) -> Unit,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticeWithWeam: (String) -> Unit,
    onStartScenario: (() -> Unit)?,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val accent = topicAccent(topic)
    val builtIn = remember(language.code, topic) { LifeTopicsData.itemsFor(language.code, topic) }
    val matchedCurriculum = remember(language.code, topic) {
        LifeTopicsCurriculumMatcher.matchedItemsFor(language.code, topic)
    }
    val totalCount = builtIn.size + matchedCurriculum.size + savedAiItems.size
    val goal = LifeTopicsCurriculumMatcher.TOPIC_WORD_GOAL
    val remaining = (goal - totalCount).coerceAtLeast(0)
    val allItems = remember(builtIn, matchedCurriculum, savedAiItems) {
        savedAiItems + builtIn + matchedCurriculum
    }
    val groupNames = remember(allItems) {
        allItems.map { it.groupAr }.distinct()
    }

    var searchQuery by remember(topic) { mutableStateOf("") }
    var selectedGroup by remember(topic) { mutableStateOf<String?>(null) }
    var showQuickQuiz by remember(topic) { mutableStateOf(false) }

    val filteredItems = remember(allItems, searchQuery, selectedGroup) {
        val q = searchQuery.trim().lowercase()
        allItems.filter { item ->
            val groupOk = selectedGroup == null || item.groupAr == selectedGroup
            val queryOk = q.isEmpty() ||
                item.term.lowercase().contains(q) ||
                item.arabicMeaning.lowercase().contains(q) ||
                item.phoneticHint.lowercase().contains(q)
            groupOk && queryOk
        }
    }
    val allGrouped = remember(filteredItems) {
        filteredItems.groupBy { it.groupAr }
    }

    var isGenerating by remember { mutableStateOf(false) }
    var batchProgressLabel by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    if (showQuickQuiz) {
        val quizPool = if (filteredItems.size >= 4) filteredItems else allItems
        LifeTopicQuickQuiz(
            topicTitleAr = if (selectedGroup != null && filteredItems.size >= 4) "${topic.titleAr} • $selectedGroup" else topic.titleAr,
            itemsPool = quizPool,
            onSpeak = onSpeak,
            onExit = { showQuickQuiz = false },
        )
        return
    }

    fun generateBatches(batches: Int) {
        if (isGenerating) return
        isGenerating = true
        statusText = null
        isError = false
        scope.launch {
            var totalAdded = 0
            val runningExisting = (builtIn + matchedCurriculum + savedAiItems).map { it.term }.toMutableSet()
            var encounteredError: String? = null
            for (b in 1..batches) {
                batchProgressLabel = if (batches > 1) "جارٍ التعبئة: دفعة $b من $batches…" else "جارٍ توليد 20 عنصراً جديداً…"
                val result = runCatching {
                    aiTutorService.generateLexiconPack(
                        language = language,
                        level = activeLevel,
                        topicAr = topic.aiTopicPromptAr,
                        requestedType = null,
                        count = 20,
                        existingTerms = runningExisting,
                    )
                }
                val generated = result.getOrElse { err ->
                    encounteredError = friendlyFirebaseAiError(err, "تعذّر إكمال التوليد الآن، حُفظت الدفعات السابقة.")
                    break
                }
                val tagged = generated.map { it.copy(categoryAr = topic.titleAr) }
                val added = lexiconCacheStore.addEntries(language.code, tagged)
                totalAdded += added
                generated.forEach { runningExisting.add(it.term) }
            }
            batchProgressLabel = null
            isGenerating = false
            if (encounteredError != null) {
                isError = totalAdded == 0
                statusText = if (totalAdded > 0) {
                    "حُفظت $totalAdded كلمة وجملة جديدة محلياً قبل توقّف الدفعة: $encounteredError"
                } else {
                    encounteredError
                }
            } else {
                isError = false
                statusText = if (totalAdded > 0) {
                    "تمت إضافة $totalAdded كلمة وجملة جديدة في قسم «${topic.titleAr}» وحُفظت دون إنترنت!"
                } else {
                    "العناصر المولّدة موجودة مسبقاً؛ اضغط مجدداً لدفعة جديدة."
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("life_topic_detail_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع للأقسام")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(topic.titleAr, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • $totalCount / $goal كلمة وجملة",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 300-word section goal progress card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("هدف القسم: $goal كلمة وجملة", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    text = if (remaining == 0) "اكتمل الهدف 🎉" else "متبقٍ $remaining",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (remaining == 0) JadEmerald else MaterialTheme.colorScheme.primary,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (totalCount.toFloat() / goal).coerceIn(0.03f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = if (remaining == 0) JadEmerald else accent,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { generateBatches(1) },
                            enabled = !isGenerating,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("life_topic_generate_more_button"),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+20 عنصراً", style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = { generateBatches(3) },
                            enabled = !isGenerating,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = JadEmerald,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("life_topic_batch_60_button"),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تعبئة +60", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (isGenerating && !batchProgressLabel.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(
                                text = batchProgressLabel.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    if (onStartScenario != null) {
                        OutlinedButton(
                            onClick = onStartScenario,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("life_topic_start_scenario_button"),
                        ) {
                            Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ابدأ محاكاة حوار واقعي لهذا القسم مع المعلم")
                        }
                    }

                    OutlinedButton(
                        onClick = { showQuickQuiz = true },
                        enabled = allItems.size >= 4,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("life_topic_quick_quiz_button"),
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("اختبر نفسك في هذا القسم (8 أسئلة)")
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = "بحث")
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        placeholder = { Text("ابحث بالعربية أو باللغة الهدف أو بالنطق...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("life_topic_search_input"),
                    )

                    if (groupNames.size > 1) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp),
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedGroup == null,
                                    onClick = { selectedGroup = null },
                                    label = { Text("الكل (${allItems.size})", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                            items(groupNames) { group ->
                                FilterChip(
                                    selected = selectedGroup == group,
                                    onClick = { selectedGroup = if (selectedGroup == group) null else group },
                                    label = { Text(group, style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                    }

                    if (!statusText.isNullOrBlank()) {
                        Text(
                            text = statusText.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isError) MaterialTheme.colorScheme.error else JadEmerald,
                        )
                    }
                }
            }

            if (allGrouped.isEmpty()) {
                item {
                    EmptyHintCard(
                        title = "لا توجد نتائج مطابقة",
                        subtitle = "جرّب كلمة بحث أخرى أو اختر شريحة «الكل» لإظهار جميع عناصر القسم.",
                    )
                }
            }

            allGrouped.forEach { (groupTitle, itemsInGroup) ->
                item(key = "header_$groupTitle") {
                    Text(
                        text = groupTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (topic == LifeTopicId.SHOPPING) MaterialTheme.colorScheme.onSurface else accent,
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                    )
                }
                itemsIndexed(
                    items = itemsInGroup,
                    key = { idx, it -> "${groupTitle}_${idx}_${it.term}" },
                ) { _, item ->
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
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                LtrText(
                                    text = item.term,
                                    style = if (item.isSentence) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = item.arabicMeaning,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                if (item.phoneticHint.isNotBlank()) {
                                    Text(
                                        text = item.phoneticHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (item.isSentence) {
                                    TextButton(
                                        onClick = { onSpeak(item.term, TutorId.WEAM, true) },
                                        contentPadding = PaddingValues(0.dp),
                                    ) {
                                        Text("استمع ببطء", style = MaterialTheme.typography.labelSmall, color = WeamRose)
                                    }
                                }
                            }
                            val isSaved = favoriteKeys.contains(item.term.trim().lowercase())
                            IconButton(
                                onClick = { onToggleFavorite(item) },
                                modifier = Modifier.testTag("life_topic_fav_${item.term.take(16)}"),
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (isSaved) "إزالة من المفضلة" else "حفظ في المفضلة",
                                    tint = if (isSaved) WeamRose else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onSpeak(item.term, TutorId.IHAB, false) }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع", tint = JadEmerald)
                            }
                            IconButton(onClick = { onPracticeWithWeam(item.term) }) {
                                Icon(Icons.Rounded.Mic, contentDescription = "درّب نطقي مع وئام", tint = WeamRose)
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

private fun topicIcon(topic: LifeTopicId): ImageVector = when (topic) {
    LifeTopicId.DOCTOR_BODY -> Icons.Rounded.MedicalServices
    LifeTopicId.MARRIAGE_FAMILY -> Icons.Rounded.Favorite
    LifeTopicId.NUMBERS_TIME -> Icons.Rounded.Numbers
    LifeTopicId.COLORS_ADJECTIVES -> Icons.Rounded.Palette
    LifeTopicId.DAILY_VERBS -> Icons.Rounded.Bolt
    LifeTopicId.FEELINGS_PERSONALITY -> Icons.Rounded.Mood
    LifeTopicId.SCHOOL_EDUCATION -> Icons.Rounded.School
    LifeTopicId.CITY_PLACES -> Icons.Rounded.LocationCity
    LifeTopicId.JOBS_EMERGENCY -> Icons.Rounded.Emergency
    LifeTopicId.GAMES_HOBBIES -> Icons.Rounded.SportsEsports
    LifeTopicId.SHOPPING -> Icons.Rounded.ShoppingBag
    LifeTopicId.INTERVIEWS_WORK -> Icons.Rounded.Work
    LifeTopicId.ARCHITECTURE_STEELWORK -> Icons.Rounded.Engineering
    LifeTopicId.NATURE_WEATHER -> Icons.Rounded.WbSunny
    LifeTopicId.HOME_TECH -> Icons.Rounded.Devices
    LifeTopicId.TRAVEL_TRANSPORT -> Icons.Rounded.FlightTakeoff
    LifeTopicId.DINING_FOOD -> Icons.Rounded.Restaurant
}

@Composable
private fun topicAccent(topic: LifeTopicId): Color = when (topic) {
    LifeTopicId.DOCTOR_BODY -> WeamRose
    LifeTopicId.MARRIAGE_FAMILY -> WeamRose
    LifeTopicId.NUMBERS_TIME -> MaterialTheme.colorScheme.primary
    LifeTopicId.COLORS_ADJECTIVES -> MaterialTheme.colorScheme.tertiary
    LifeTopicId.DAILY_VERBS -> JadEmerald
    LifeTopicId.FEELINGS_PERSONALITY -> WeamRose
    LifeTopicId.SCHOOL_EDUCATION -> MaterialTheme.colorScheme.primary
    LifeTopicId.CITY_PLACES -> MaterialTheme.colorScheme.secondary
    LifeTopicId.JOBS_EMERGENCY -> WeamRose
    LifeTopicId.GAMES_HOBBIES -> JadEmerald
    LifeTopicId.SHOPPING -> JadGold
    LifeTopicId.INTERVIEWS_WORK -> MaterialTheme.colorScheme.primary
    LifeTopicId.ARCHITECTURE_STEELWORK -> MaterialTheme.colorScheme.secondary
    LifeTopicId.NATURE_WEATHER -> JadGold
    LifeTopicId.HOME_TECH -> MaterialTheme.colorScheme.secondary
    LifeTopicId.TRAVEL_TRANSPORT -> MaterialTheme.colorScheme.secondary
    LifeTopicId.DINING_FOOD -> JadEmerald
}
