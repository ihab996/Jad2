package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FavoritesStore
import com.example.data.curriculum.GrammarReferenceData
import com.example.data.curriculum.GrammarRule
import com.example.data.curriculum.IdiomExpression
import com.example.domain.model.CefrLevel
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.TutorId
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose

private enum class GuideTab(val labelAr: String) {
    GRAMMAR("قواعد اللغة"),
    IDIOMS("التعبيرات والأمثال"),
}

@Composable
fun GrammarGuideScreen(
    language: LanguageDefinition,
    favoritesStore: FavoritesStore? = null,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onAskIhab: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val favoritesMapState = favoritesStore?.itemsByLang?.collectAsStateWithLifecycle()
    val favoriteKeys = remember(favoritesMapState?.value, language.code) {
        favoritesMapState?.value?.get(language.code).orEmpty().map { it.normalizedKey }.toSet()
    }

    var activeTab by remember { mutableStateOf(GuideTab.GRAMMAR) }
    var levelFilter by remember { mutableStateOf<CefrLevel?>(null) }

    val allRules = remember(language.code) { GrammarReferenceData.rulesFor(language.code) }
    val allIdioms = remember(language.code) { GrammarReferenceData.idiomsFor(language.code) }

    val filteredRules = remember(allRules, levelFilter) {
        if (levelFilter == null) allRules else allRules.filter { it.level == levelFilter }
    }
    val filteredIdioms = remember(allIdioms, levelFilter) {
        if (levelFilter == null) allIdioms else allIdioms.filter { it.level == levelFilter }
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
            IconButton(onClick = onBack, modifier = Modifier.testTag("grammar_guide_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("مرجع القواعد والأمثال", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • ${allRules.size} قاعدة • ${allIdioms.size} تعبير أصيل",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GuideTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.labelAr) },
                        modifier = Modifier.testTag("guide_tab_${tab.name.lowercase()}"),
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = levelFilter == null,
                        onClick = { levelFilter = null },
                        label = { Text("الكل") },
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
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (activeTab == GuideTab.GRAMMAR) {
                if (filteredRules.isEmpty()) {
                    item {
                        EmptyHintCard(
                            title = "لا توجد قواعد لهذا المستوى حالياً",
                            subtitle = "اختر «الكل» لاستعراض كامل ملخص قواعد ${language.nameAr}.",
                            icon = Icons.Rounded.MenuBook,
                        )
                    }
                } else {
                    items(filteredRules, key = { it.id }) { rule ->
                        val isSaved = favoriteKeys.contains(rule.exampleTarget.trim().lowercase())
                        GrammarRuleCard(
                            rule = rule,
                            isSaved = isSaved,
                            onToggleFavorite = favoritesStore?.let { store ->
                                {
                                    store.toggleFavorite(
                                        langCode = language.code,
                                        term = rule.exampleTarget,
                                        arabicMeaning = rule.exampleArabic.ifBlank { rule.titleAr },
                                        sourceAr = "قواعد اللغة • ${rule.level.code}",
                                    )
                                }
                            },
                            onSpeak = { onSpeak(rule.exampleTarget, TutorId.IHAB, false) },
                            onAskIhab = { onAskIhab("اشرح لي قاعدة «${rule.titleAr}» (${rule.level.code}) مع تمرين سريع وأمثلة إضافية.") },
                        )
                    }
                }
            } else {
                if (filteredIdioms.isEmpty()) {
                    item {
                        EmptyHintCard(
                            title = "لا توجد تعبيرات لهذا المستوى حالياً",
                            subtitle = "اختر «الكل» لاكتشاف الأمثال والتعبيرات اليومية في ${language.nameAr}.",
                            icon = Icons.Rounded.FormatQuote,
                        )
                    }
                } else {
                    items(filteredIdioms, key = { it.id }) { idiom ->
                        val isSaved = favoriteKeys.contains(idiom.phrase.trim().lowercase())
                        IdiomCard(
                            idiom = idiom,
                            isSaved = isSaved,
                            onToggleFavorite = favoritesStore?.let { store ->
                                {
                                    store.toggleFavorite(
                                        langCode = language.code,
                                        term = idiom.phrase,
                                        arabicMeaning = idiom.realMeaningAr,
                                        exampleSentence = idiom.exampleTarget,
                                        exampleArabic = idiom.exampleArabic,
                                        sourceAr = "تعبيرات وأمثال • ${idiom.level.code}",
                                    )
                                }
                            },
                            onSpeakPhrase = { onSpeak(idiom.phrase, TutorId.WEAM, true) },
                            onSpeakExample = { onSpeak(idiom.exampleTarget, TutorId.IHAB, false) },
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun GrammarRuleCard(
    rule: GrammarRule,
    isSaved: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onSpeak: () -> Unit,
    onAskIhab: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.28f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(rule.titleAr, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = rule.level.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = rule.summaryAr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        LtrText(rule.exampleTarget, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        Text(rule.exampleArabic, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (onToggleFavorite != null) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isSaved) "إزالة من المفضلة" else "حفظ في المفضلة",
                                tint = if (isSaved) WeamRose else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = onSpeak) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع للمثال", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Common mistake vs correct
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        LtrText(rule.wrongExample, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = JadEmerald, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        LtrText(rule.rightExample, style = MaterialTheme.typography.bodySmall, color = JadEmerald)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onAskIhab, modifier = Modifier.testTag("ask_ihab_${rule.id}")) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = JadEmerald, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("اسأل إيهاب تمريناً على القاعدة", color = JadEmerald)
                }
            }
        }
    }
}

@Composable
private fun IdiomCard(
    idiom: IdiomExpression,
    isSaved: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
    onSpeakPhrase: () -> Unit,
    onSpeakExample: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, JadGold.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = JadGold.copy(alpha = 0.2f),
                ) {
                    Text(
                        text = "تعبير أصيل • ${idiom.level.code}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onToggleFavorite != null) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isSaved) "إزالة التعبير من المفضلة" else "حفظ التعبير في المفضلة",
                                tint = if (isSaved) WeamRose else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = onSpeakPhrase) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع للتعبير", tint = WeamRose)
                    }
                }
            }

            LtrText(idiom.phrase, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text("المعنى الحرفي: ${idiom.literalMeaningAr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("المعنى المقصود: ${idiom.realMeaningAr}", style = MaterialTheme.typography.titleSmall, color = JadEmerald)

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    LtrText(idiom.exampleTarget, style = MaterialTheme.typography.bodyMedium)
                    Text(idiom.exampleArabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onSpeakExample) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استماع للمثال", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
