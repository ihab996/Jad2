package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumUnitsData
import com.example.domain.model.CefrLevel
import com.example.domain.model.FlashcardRecord
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.LanguageProgress
import com.example.domain.model.LanguageSkill
import com.example.domain.model.MistakeRecord
import com.example.domain.model.TutorId
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class MemoryZone(
    val titleAr: String,
    val shortAr: String,
    val subtitleAr: String,
    val color: Color,
) {
    LONG_TERM(
        titleAr = "الذاكرة طويلة المدى",
        shortAr = "طويلة المدى",
        subtitleAr = "كلمات وجمل راسخة (مستوى الإتقان 4–5)",
        color = JadEmerald,
    ),
    ACTIVE(
        titleAr = "الذاكرة النشطة (قيد التثبيت)",
        shortAr = "قيد التثبيت",
        subtitleAr = "تتكرر حالياً لتنتقل للذاكرة الدائمة (2–3)",
        color = JadGold,
    ),
    SHORT_TERM(
        titleAr = "الذاكرة قصيرة المدى",
        shortAr = "قصيرة المدى",
        subtitleAr = "مفردات جديدة من دروسك الأخيرة (0–1)",
        color = Color(0xFF2E86C1),
    ),
    NEEDS_REVIEW(
        titleAr = "منطقة تحتاج مراجعة",
        shortAr = "تحتاج مراجعة",
        subtitleAr = "نقاط وأخطاء مسجّلة تستحق جولة تثبيت سريعة",
        color = WeamRose,
    ),
}

private enum class MemoryContentFilter(val labelAr: String) {
    ALL("الكل"),
    WORDS("الكلمات"),
    SENTENCES("الجمل"),
}

private data class MemoryNodeItem(
    val id: String,
    val primaryText: String,
    val secondaryAr: String,
    val isSentence: Boolean,
    val zone: MemoryZone,
    val masteryBox: Int = 0,
    val phoneticHint: String? = null,
    val missCount: Int = 0,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemoryMapProgressScreen(
    language: LanguageDefinition,
    progress: LanguageProgress?,
    flashcards: List<FlashcardRecord>,
    mistakes: List<MistakeRecord>,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticeWithWeam: (String) -> Unit,
    onOpenWeaknessesWithIhab: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var selectedZone by remember { mutableStateOf(MemoryZone.LONG_TERM) }
    var contentFilter by remember { mutableStateOf(MemoryContentFilter.ALL) }

    val langCards = remember(flashcards, language.code) {
        flashcards.filter { it.languageCode == language.code }
    }
    val langMistakes = remember(mistakes, language.code) {
        mistakes.filter { it.languageCode == language.code && !it.resolved }
    }

    // Build real memory nodes from spaced-repetition flashcards (words + sentences) and unresolved mistakes
    val allNodes = remember(langCards, langMistakes) {
        buildList {
            langCards.forEach { card ->
                val zone = when {
                    card.masteryBox >= 4 -> MemoryZone.LONG_TERM
                    card.masteryBox >= 2 -> MemoryZone.ACTIVE
                    else -> MemoryZone.SHORT_TERM
                }
                add(
                    MemoryNodeItem(
                        id = "w_${card.id}",
                        primaryText = card.frontText,
                        secondaryAr = card.backArabic,
                        isSentence = false,
                        zone = zone,
                        masteryBox = card.masteryBox,
                        phoneticHint = card.phoneticHint,
                    ),
                )
                val example = card.exampleSentence?.trim().orEmpty()
                if (example.isNotBlank()) {
                    add(
                        MemoryNodeItem(
                            id = "s_${card.id}",
                            primaryText = example,
                            secondaryAr = "مثال مرتبط بـ «${card.frontText}» — ${card.backArabic}",
                            isSentence = true,
                            zone = zone,
                            masteryBox = card.masteryBox,
                        ),
                    )
                }
            }
            langMistakes.forEach { m ->
                val target = m.correctAnswer.ifBlank { m.promptText }
                add(
                    MemoryNodeItem(
                        id = "m_${m.id}",
                        primaryText = target,
                        secondaryAr = m.explanationAr.ifBlank { "إجابتك السابقة: ${m.userAnswer}" },
                        isSentence = target.split(Regex("\\s+")).size >= 3,
                        zone = MemoryZone.NEEDS_REVIEW,
                        missCount = m.missCount,
                    ),
                )
            }
        }
    }

    val filteredNodes = remember(allNodes, contentFilter) {
        when (contentFilter) {
            MemoryContentFilter.ALL -> allNodes
            MemoryContentFilter.WORDS -> allNodes.filter { !it.isSentence }
            MemoryContentFilter.SENTENCES -> allNodes.filter { it.isSentence }
        }
    }

    val countsByZone = remember(filteredNodes) {
        MemoryZone.entries.associateWith { z -> filteredNodes.count { it.zone == z } }
    }
    val selectedItems = remember(filteredNodes, selectedZone) {
        filteredNodes.filter { it.zone == selectedZone }
    }

    val totalWords = remember(allNodes) { allNodes.count { !it.isSentence && it.zone != MemoryZone.NEEDS_REVIEW } }
    val totalSentences = remember(allNodes) { allNodes.count { it.isSentence && it.zone != MemoryZone.NEEDS_REVIEW } }
    val totalTracked = countsByZone.values.sum()
    val retentionPct = remember(langCards) {
        if (langCards.isEmpty()) 0
        else {
            val scoreSum = langCards.sumOf { it.masteryBox.coerceIn(0, 5) }
            ((scoreSum.toFloat() / (langCards.size * 5f)) * 100f).toInt().coerceIn(0, 100)
        }
    }

    // Real CEFR A1-C2 completion breakdown
    val completedLessonIds = progress?.completedLessonIds.orEmpty().toSet()
    val levelStats = remember(language.code, completedLessonIds) {
        CefrLevel.entries.map { lvl ->
            val units = CurriculumUnitsData.unitsFor(language.code, lvl)
            val total = units.sumOf { it.lessons.size }
            val done = units.sumOf { u -> u.lessons.count { completedLessonIds.contains(it.id) } }
            Triple(lvl, done, total)
        }
    }
    val totalLessonsDone = levelStats.sumOf { it.second }
    val totalLessonsAll = levelStats.sumOf { it.third }.coerceAtLeast(1)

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("memory_map_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("خريطة العقل والتقدّم", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • أين تُخزَّن كلماتك وجملك في ذاكرتك",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Overall Cognitive Retention Stats
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            StatPill("كلمات متعلّمة", "$totalWords", JadEmerald, Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            StatPill("جمل محفوظة", "$totalSentences", Color(0xFF2E86C1), Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            StatPill("رسوخ الذاكرة", "$retentionPct%", JadGold, Modifier.weight(1f))
                        }

                        // Stacked Memory Retention Bar
                        if (totalTracked > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            ) {
                                MemoryZone.entries.forEach { z ->
                                    val c = countsByZone[z] ?: 0
                                    if (c > 0) {
                                        Box(
                                            modifier = Modifier
                                                .weight(c.toFloat())
                                                .fillMaxSize()
                                                .background(z.color),
                                        )
                                    }
                                }
                            }
                        } else {
                            LinearProgressIndicator(
                                progress = { 0.04f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = JadEmerald,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            )
                        }

                        Text(
                            text = "الدروس المكتملة: $totalLessonsDone من $totalLessonsAll عبر مستويات A1–C2",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Content filter (All / Words / Sentences)
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MemoryContentFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = contentFilter == filter,
                            onClick = { contentFilter = filter },
                            label = { Text(filter.labelAr) },
                            modifier = Modifier.testTag("memory_filter_${filter.name.lowercase()}"),
                        )
                    }
                }
            }

            // Interactive Neural Mind Map Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Psychology, null, tint = JadEmerald)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("خريطة الذاكرة التفاعلية", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "كل نقطة تمثّل كلمة أو جملة من تعلّمك الفعلي. اضغط على أي منطقة أدناه لاستكشاف محتواها.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        MemoryMindMapCanvas(
                            countsByZone = countsByZone,
                            selectedZone = selectedZone,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp),
                        )

                        // Accessible 2x2 interactive zone selector grid (>=48dp touch target)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MemoryZone.entries.chunked(2).forEach { rowZones ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowZones.forEach { zone ->
                                        val isSelected = selectedZone == zone
                                        val count = countsByZone[zone] ?: 0
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isSelected) zone.color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            border = BorderStroke(
                                                if (isSelected) 2.dp else 1.dp,
                                                if (isSelected) zone.color else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 52.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { selectedZone = zone }
                                                .testTag("memory_zone_${zone.name.lowercase()}"),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(10.dp)
                                                            .clip(CircleShape)
                                                            .background(zone.color),
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = zone.shortAr,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                }
                                                Text(
                                                    text = "$count",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = zone.color,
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

            // Selected Zone Detail Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(selectedZone.titleAr, style = MaterialTheme.typography.titleMedium, color = selectedZone.color)
                        Text(
                            text = selectedZone.subtitleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (selectedZone == MemoryZone.NEEDS_REVIEW && selectedItems.isNotEmpty()) {
                        TextButton(onClick = onOpenWeaknessesWithIhab) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = WeamRose, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("عالجها مع إيهاب", color = WeamRose)
                        }
                    }
                }
            }

            if (selectedItems.isEmpty()) {
                item {
                    EmptyHintCard(
                        title = "لا توجد عناصر هنا بعد",
                        subtitle = if (selectedZone == MemoryZone.NEEDS_REVIEW) {
                            "رائع! لا توجد أخطاء مسجّلة تحتاج مراجعة حالياً."
                        } else {
                            "أكمل درساً أو راجع بطاقاتك لتمتلئ هذه المنطقة من خريطتك الذهنية تلقائياً."
                        },
                        icon = Icons.Rounded.Psychology,
                    )
                }
            } else {
                items(selectedItems, key = { it.id }) { node ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, selectedZone.color.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = selectedZone.color.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = if (node.isSentence) "جملة" else "كلمة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = selectedZone.color,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (node.zone != MemoryZone.NEEDS_REVIEW) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        repeat(5) { d ->
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (d < node.masteryBox) node.zone.color
                                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                                    ),
                                            )
                                        }
                                    }
                                } else if (node.missCount > 1) {
                                    Text(
                                        text = "تكرّر ${node.missCount} مرات",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(onClick = { onSpeak(node.primaryText, TutorId.WEAM, node.isSentence) }) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "استمع", tint = selectedZone.color)
                                }
                            }

                            LtrText(node.primaryText, style = MaterialTheme.typography.bodyLarge)
                            if (!node.phoneticHint.isNullOrBlank()) {
                                LtrText(node.phoneticHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(node.secondaryAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { onPracticeWithWeam(node.primaryText) }) {
                                    Icon(Icons.Rounded.Mic, null, tint = WeamRose, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("درّب نطقها مع وئام", style = MaterialTheme.typography.labelSmall, color = WeamRose)
                                }
                            }
                        }
                    }
                }
            }

            // CEFR A1-C2 Progress Breakdown
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Timeline, null, tint = JadEmerald)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تقدّمك عبر مستويات A1 إلى C2", style = MaterialTheme.typography.titleMedium)
                        }
                        levelStats.forEach { (lvl, done, total) ->
                            val ratio = if (total > 0) (done / total.toFloat()).coerceIn(0f, 1f) else 0f
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("${lvl.code} • ${lvl.titleAr}", style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        text = "$done / $total درس",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (done > 0) JadEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio.coerceAtLeast(0.03f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = if (ratio >= 1f) JadGold else JadEmerald,
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                )
                            }
                        }
                    }
                }
            }

            // 8 Skills Cognitive Strength Summary
            item {
                val scores = progress?.skillScores.orEmpty()
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("توازن المسارات الذهنية (المهارات الـ8)", style = MaterialTheme.typography.titleMedium)
                        LanguageSkill.entries.forEach { skill ->
                            val pct = (scores[skill.key] ?: 10).coerceIn(0, 100)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = skill.titleAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.width(96.dp),
                                )
                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = when (skill) {
                                        LanguageSkill.LISTENING, LanguageSkill.SPEAKING -> WeamRose
                                        LanguageSkill.VOCABULARY, LanguageSkill.TRANSLATION -> JadGold
                                        else -> JadEmerald
                                    },
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.width(34.dp),
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.11f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun MemoryMindMapCanvas(
    countsByZone: Map<MemoryZone, Int>,
    selectedZone: MemoryZone,
    modifier: Modifier = Modifier,
) {
    val pulseTransition = rememberInfiniteTransition(label = "mindMapPulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseFactor",
    )

    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rx = size.width * 0.31f
            val ry = size.height * 0.30f

            // Subtle concentric neural guide rings
            drawCircle(color = outlineColor, radius = minOf(size.width, size.height) * 0.22f, center = Offset(cx, cy), style = Stroke(width = 1.5f))
            drawCircle(color = outlineColor, radius = minOf(size.width, size.height) * 0.42f, center = Offset(cx, cy), style = Stroke(width = 1.2f))

            val zoneAnchors = listOf(
                MemoryZone.LONG_TERM to Offset(cx + rx, cy - ry),
                MemoryZone.ACTIVE to Offset(cx - rx, cy - ry),
                MemoryZone.SHORT_TERM to Offset(cx + rx, cy + ry),
                MemoryZone.NEEDS_REVIEW to Offset(cx - rx, cy + ry),
            )

            // Draw smooth Bézier neural pathways + zone lobes + orbiting word/sentence dots
            zoneAnchors.forEach { (zone, anchor) ->
                val isSelected = zone == selectedZone
                val count = countsByZone[zone] ?: 0
                val ctrlX = cx + (anchor.x - cx) * 0.45f
                val ctrlY = cy + (anchor.y - cy) * 0.12f

                val path = Path().apply {
                    moveTo(cx, cy)
                    quadraticTo(ctrlX, ctrlY, anchor.x, anchor.y)
                }
                drawPath(
                    path = path,
                    color = zone.color.copy(alpha = if (isSelected) 0.85f else 0.35f),
                    style = Stroke(width = if (isSelected) 6f else 3f, cap = StrokeCap.Round),
                )

                // Lobe aura glow
                val baseRadius = if (isSelected) 32f * pulse else 24f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            zone.color.copy(alpha = if (isSelected) 0.42f else 0.22f),
                            zone.color.copy(alpha = 0f),
                        ),
                        center = anchor,
                        radius = baseRadius * 2.1f,
                    ),
                    radius = baseRadius * 2.1f,
                    center = anchor,
                )

                // Core lobe node
                drawCircle(
                    color = zone.color,
                    radius = if (isSelected) 22f else 17f,
                    center = anchor,
                )
                drawCircle(
                    color = surfaceColor,
                    radius = if (isSelected) 9f else 7f,
                    center = anchor,
                )

                // Orbiting real word/sentence satellite nodes (capped at 12 dots per lobe for clean clarity)
                val dotsToDraw = count.coerceAtMost(12)
                for (i in 0 until dotsToDraw) {
                    val angle = (2.0 * PI * i / dotsToDraw.coerceAtLeast(1)) + (if (isSelected) 0.2 else 0.0)
                    val orbitDist = 36f + (i % 2) * 14f
                    val dx = anchor.x + (cos(angle) * orbitDist).toFloat()
                    val dy = anchor.y + (sin(angle) * orbitDist).toFloat()
                    drawLine(
                        color = zone.color.copy(alpha = 0.32f),
                        start = anchor,
                        end = Offset(dx, dy),
                        strokeWidth = 1.5f,
                    )
                    drawCircle(
                        color = zone.color.copy(alpha = 0.9f),
                        radius = if (isSelected) 6f else 4.5f,
                        center = Offset(dx, dy),
                    )
                }
            }

            // Glowing central brain core ("عقلك اللغوي")
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(JadEmerald.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = 56f * pulse,
                ),
                radius = 56f * pulse,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = JadEmerald,
                radius = 30f,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = surfaceColor,
                radius = 23f,
                center = Offset(cx, cy),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.Psychology,
                contentDescription = "عقلك اللغوي",
                tint = JadEmerald,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}
