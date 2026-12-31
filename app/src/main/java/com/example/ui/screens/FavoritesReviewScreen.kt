package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FavoriteWordItem
import com.example.data.FavoritesReviewRating
import com.example.data.FavoritesStore
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.TutorId
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose

private enum class FavoritesFilterTab(val labelAr: String) {
    DUE("مستحقة الآن"),
    ALL("كل المحفوظات"),
    MASTERED("متقنة"),
}

@Composable
fun FavoritesReviewScreen(
    language: LanguageDefinition,
    favoritesStore: FavoritesStore,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticeWithWeam: (String) -> Unit,
    onOpenLifeTopics: () -> Unit,
    onCardReviewed: () -> Unit = {},
    onBack: () -> Unit,
) {
    val map by favoritesStore.itemsByLang.collectAsStateWithLifecycle()
    val allFavorites = remember(map, language.code) { map[language.code].orEmpty() }
    val nowMs = remember(allFavorites) { System.currentTimeMillis() }
    val dueFavorites = remember(allFavorites, nowMs) {
        allFavorites.filter { it.isDue(nowMs) }.sortedBy { it.nextReviewAtMs }
    }
    val masteredFavorites = remember(allFavorites) { allFavorites.filter { it.isMastered } }

    var activeTab by remember { mutableStateOf(FavoritesFilterTab.DUE) }
    var searchQuery by remember { mutableStateOf("") }
    var reverseCards by remember { mutableStateOf(false) }
    var sessionQueue by remember { mutableStateOf<List<FavoriteWordItem>?>(null) }

    val activeQueue = sessionQueue
    if (activeQueue != null) {
        FavoritesDeckSession(
            language = language,
            initialItems = activeQueue,
            reverseCards = reverseCards,
            onToggleReverse = { reverseCards = !reverseCards },
            onRateItem = { itemId, rating ->
                favoritesStore.recordReview(language.code, itemId, rating)
                onCardReviewed()
            },
            onSpeak = onSpeak,
            onPracticeWithWeam = { phrase ->
                sessionQueue = null
                onPracticeWithWeam(phrase)
            },
            onExit = { sessionQueue = null },
        )
        return
    }

    BackHandler { onBack() }

    val tabPool = when (activeTab) {
        FavoritesFilterTab.DUE -> dueFavorites
        FavoritesFilterTab.ALL -> allFavorites
        FavoritesFilterTab.MASTERED -> masteredFavorites
    }
    val displayed = remember(tabPool, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) tabPool else tabPool.filter {
            it.term.lowercase().contains(q) ||
                it.arabicMeaning.lowercase().contains(q) ||
                it.phoneticHint.lowercase().contains(q) ||
                it.sourceAr.lowercase().contains(q)
        }
    }

    val startDeckItems = when {
        displayed.isNotEmpty() -> displayed
        dueFavorites.isNotEmpty() -> dueFavorites
        else -> allFavorites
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
                modifier = Modifier.testTag("favorites_back_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("المفضلة والمراجعة الذكية", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • حفظ محلي ومراجعة دون إنترنت",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Stats Summary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FavoriteStatPill(
                label = "مستحقة الآن",
                value = "${dueFavorites.size}",
                accent = WeamRose,
                modifier = Modifier.weight(1f),
            )
            FavoriteStatPill(
                label = "كل المحفوظات",
                value = "${allFavorites.size}",
                accent = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            FavoriteStatPill(
                label = "متقنة",
                value = "${masteredFavorites.size}",
                accent = JadEmerald,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Start Review Session CTA + Direction Toggle
        if (startDeckItems.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { sessionQueue = startDeckItems.shuffled() },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (dueFavorites.isNotEmpty()) JadEmerald else MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("start_favorites_flashcards_button"),
                ) {
                    Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ابدأ البطاقات (${startDeckItems.size})",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                OutlinedButton(
                    onClick = { reverseCards = !reverseCards },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("favorites_direction_toggle"),
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (reverseCards) "ع←هدف" else "هدف←ع",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Quick Search Bar inside favorites
        if (allFavorites.isNotEmpty()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "مسح البحث")
                        }
                    }
                },
                placeholder = { Text("ابحث داخل كلماتك المفضلة...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("favorites_search_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FavoritesFilterTab.entries.forEach { tab ->
                val count = when (tab) {
                    FavoritesFilterTab.DUE -> dueFavorites.size
                    FavoritesFilterTab.ALL -> allFavorites.size
                    FavoritesFilterTab.MASTERED -> masteredFavorites.size
                }
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = {
                        Text(
                            text = "${tab.labelAr} ($count)",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("favorites_tab_${tab.name.lowercase()}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (allFavorites.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = WeamRose.copy(alpha = 0.14f),
                    modifier = Modifier.size(72.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = WeamRose,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "قائمة المفضلة فارغة بعد",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "اضغط على أيقونة القلب بجانب أي كلمة أو جملة في أقسام الحياة أو القاموس أو كلمة اليوم لتُحفظ هنا وتُراجع بالبطاقات الذكية دون إنترنت.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onOpenLifeTopics,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("favorites_empty_open_topics"),
                ) {
                    Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تصفّح أقسام الحياة (17 قسماً)")
                }
            }
        } else if (displayed.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = JadEmerald.copy(alpha = 0.15f),
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = JadEmerald,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (activeTab == FavoritesFilterTab.DUE) {
                        "أحسنت! لا توجد كلمات مستحقة الآن"
                    } else {
                        "لا توجد كلمات متقنة بعد"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (activeTab == FavoritesFilterTab.DUE) {
                        "يمكنك مراجعة جميع المحفوظات متى شئت أو إضافة كلمات جديدة من أقسام الحياة."
                    } else {
                        "راجع بطاقاتك واختر «جيّدة» أو «سهلة» لتصل الكلمات إلى مستوى الإتقان."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { activeTab = FavoritesFilterTab.ALL },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("عرض كل المحفوظات")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(displayed, key = { it.id }) { item ->
                    FavoriteWordRowCard(
                        item = item,
                        isDue = item.isDue(nowMs),
                        onSpeak = onSpeak,
                        onPracticeWithWeam = onPracticeWithWeam,
                        onRemove = { favoritesStore.removeFavorite(language.code, item.id) },
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun FavoriteStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FavoriteWordRowCard(
    item: FavoriteWordItem,
    isDue: Boolean,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticeWithWeam: (String) -> Unit,
    onRemove: () -> Unit,
) {
    val masteryLabel = when {
        item.isMastered -> "متقنة"
        item.boxLevel >= 2 -> "قيد التثبيت"
        else -> "جديدة"
    }
    val masteryColor = when {
        item.isMastered -> JadEmerald
        item.boxLevel >= 2 -> JadGold
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = masteryColor.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = "$masteryLabel • ${item.boxLevel}/5",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.boxLevel in 2..3) MaterialTheme.colorScheme.onSurface else masteryColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                if (isDue) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = WeamRose.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = "مستحقة",
                            style = MaterialTheme.typography.labelSmall,
                            color = WeamRose,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = item.sourceAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("favorite_remove_${item.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "إزالة من المفضلة",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    LtrText(
                        text = item.term,
                        style = MaterialTheme.typography.titleMedium,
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
                }
                IconButton(onClick = { onSpeak(item.term, TutorId.IHAB, false) }) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع", tint = JadEmerald)
                }
                IconButton(onClick = { onPracticeWithWeam(item.term) }) {
                    Icon(Icons.Rounded.Mic, contentDescription = "درّب نطقي مع وئام", tint = WeamRose)
                }
            }

            if (item.exampleSentence.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                LtrText(item.exampleSentence, style = MaterialTheme.typography.bodySmall)
                if (item.exampleArabic.isNotBlank()) {
                    Text(
                        text = item.exampleArabic,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritesDeckSession(
    language: LanguageDefinition,
    initialItems: List<FavoriteWordItem>,
    reverseCards: Boolean,
    onToggleReverse: () -> Unit,
    onRateItem: (String, FavoritesReviewRating) -> Unit,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticeWithWeam: (String) -> Unit,
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var hardCount by remember { mutableIntStateOf(0) }
    var goodCount by remember { mutableIntStateOf(0) }
    var easyCount by remember { mutableIntStateOf(0) }

    val total = initialItems.size
    val isDone = currentIndex >= total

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
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("favorites_deck_back"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "إنهاء الجلسة")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("جلسة البطاقات الذكية", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (isDone) "اكتملت الجلسة!" else "${language.flagEmoji} بطاقة ${currentIndex + 1} من $total • ${if (reverseCards) "عربي ← هدف" else "هدف ← عربي"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(
                onClick = {
                    isFlipped = false
                    onToggleReverse()
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("اعكس")
            }
        }

        LinearProgressIndicator(
            progress = { if (total > 0) (currentIndex.toFloat() / total).coerceIn(0f, 1f) else 1f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(8.dp)),
            color = JadEmerald,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
        )

        if (isDone) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = JadEmerald.copy(alpha = 0.16f),
                    modifier = Modifier.size(80.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = JadEmerald,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("أحسنت! أنهيت مراجعة $total بطاقة", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FavoriteStatPill("صعبة", "$hardCount", WeamRose, Modifier.weight(1f))
                    FavoriteStatPill("جيّدة", "$goodCount", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    FavoriteStatPill("سهلة", "$easyCount", JadEmerald, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = onExit,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("favorites_deck_done_button"),
                ) {
                    Text("العودة إلى قائمة المفضلة")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        currentIndex = 0
                        isFlipped = false
                        hardCount = 0
                        goodCount = 0
                        easyCount = 0
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("أعد الجلسة الآن")
                }
            }
        } else {
            val currentItem = initialItems[currentIndex]

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = isFlipped,
                        transitionSpec = {
                            (fadeIn() + scaleIn(initialScale = 0.94f)) togetherWith
                                (fadeOut() + scaleOut(targetScale = 0.94f))
                        },
                        label = "flashcard_flip",
                    ) { flipped ->
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = if (flipped) {
                                JadEmerald.copy(alpha = 0.08f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (flipped) JadEmerald.copy(alpha = 0.45f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            ),
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 300.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .clickable { isFlipped = !isFlipped }
                                .testTag("favorites_flashcard_surface"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                ) {
                                    Text(
                                        text = "${currentItem.sourceAr} • مستوى ${currentItem.boxLevel}/5",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(20.dp))
                                if (!reverseCards) {
                                    LtrText(
                                        text = currentItem.term,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    if (currentItem.phoneticHint.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = currentItem.phoneticHint,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                } else {
                                    Text(
                                        text = currentItem.arabicMeaning,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                    )
                                }

                                if (flipped) {
                                    Spacer(modifier = Modifier.height(18.dp))
                                    HorizontalDivider(color = JadEmerald.copy(alpha = 0.3f))
                                    Spacer(modifier = Modifier.height(18.dp))
                                    if (!reverseCards) {
                                        Text(
                                            text = currentItem.arabicMeaning,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = JadEmerald,
                                            textAlign = TextAlign.Center,
                                        )
                                    } else {
                                        LtrText(
                                            text = currentItem.term,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = JadEmerald,
                                        )
                                        if (currentItem.phoneticHint.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = currentItem.phoneticHint,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                    if (currentItem.exampleSentence.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        LtrText(
                                            text = currentItem.exampleSentence,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (currentItem.exampleArabic.isNotBlank()) {
                                            Text(
                                                text = currentItem.exampleArabic,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(28.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Flip,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "اضغط على البطاقة لإظهار المعنى",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedButton(
                                        onClick = { onSpeak(currentItem.term, TutorId.IHAB, false) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp), tint = JadEmerald)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("استمع")
                                    }
                                    TextButton(
                                        onClick = { onSpeak(currentItem.term, TutorId.WEAM, true) },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text("ببطء", color = WeamRose)
                                    }
                                    IconButton(
                                        onClick = { onPracticeWithWeam(currentItem.term) },
                                    ) {
                                        Icon(Icons.Rounded.Mic, contentDescription = "درّب نطقي مع وئام", tint = WeamRose)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isFlipped) {
                    Button(
                        onClick = { isFlipped = true },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("favorites_reveal_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("أظهر الإجابة")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FavoritesReviewRating.entries.forEach { rating ->
                            val bg = when (rating) {
                                FavoritesReviewRating.HARD -> WeamRose
                                FavoritesReviewRating.GOOD -> MaterialTheme.colorScheme.primary
                                FavoritesReviewRating.EASY -> JadEmerald
                            }
                            val nextLabel = FavoritesStore.intervalLabelAr(currentItem.boxLevel, rating)
                            Button(
                                onClick = {
                                    onRateItem(currentItem.id, rating)
                                    when (rating) {
                                        FavoritesReviewRating.HARD -> hardCount++
                                        FavoritesReviewRating.GOOD -> goodCount++
                                        FavoritesReviewRating.EASY -> easyCount++
                                    }
                                    isFlipped = false
                                    currentIndex++
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = bg,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 56.dp)
                                    .testTag("favorites_rate_${rating.name.lowercase()}"),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(rating.labelAr, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "بعد $nextLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
