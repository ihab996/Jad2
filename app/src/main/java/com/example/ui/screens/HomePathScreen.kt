package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumUnitsData
import com.example.data.DailyQuestItem
import com.example.data.DailyQuestType
import com.example.data.DailyStudyMetrics
import com.example.domain.model.CefrLevel
import com.example.domain.model.CurriculumUnit
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.LanguageProgress
import com.example.domain.model.LanguageSkill
import com.example.domain.model.Lesson
import com.example.domain.model.TutorId
import com.example.domain.model.UserProfile
import com.example.domain.model.VocabItem
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.LtrText
import com.example.ui.components.WeeklyMomentumCard
import com.example.ui.components.tutorAccent
import com.example.ui.components.tutorAvatarRes
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose

@Composable
fun HomePathScreen(
    profile: UserProfile,
    activeLanguage: LanguageDefinition,
    progress: LanguageProgress?,
    selectedLevel: CefrLevel,
    units: List<CurriculumUnit>,
    generatingLesson: Boolean,
    onSelectLevel: (CefrLevel) -> Unit,
    onOpenLesson: (Lesson, String) -> Unit,
    onGenerateAiLesson: (CurriculumUnit) -> Unit,
    onOpenTutor: (TutorId) -> Unit,
    onOpenDictionary: () -> Unit = {},
    onOpenPlacementTest: () -> Unit = {},
    onOpenGrammarGuide: () -> Unit = {},
    onOpenAiStudio: () -> Unit = {},
    onOpenMemoryMap: () -> Unit = {},
    onOpenLifeTopics: () -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onOpenArchitectureSection: () -> Unit = {},
    favoritesCount: Int = 0,
    dueFavoritesCount: Int = 0,
    isDailyWordFavorite: Boolean = false,
    onToggleDailyWordFavorite: (VocabItem) -> Unit = {},
    last7Days: List<DailyStudyMetrics> = emptyList(),
    dailyXpGoal: Int = 80,
    dailyQuests: List<DailyQuestItem> = emptyList(),
    onClaimQuest: (DailyQuestType) -> Unit = {},
    onSpeakPhrase: (String, TutorId) -> Unit = { _, _ -> },
    onPracticeWordWithWeam: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val completedLessons = progress?.completedLessonIds.orEmpty().toSet()
    val activeTutor = TutorId.fromId(profile.preferredTutor)
    val totalLevelItems = units.sumOf { it.lessons.size }
    val completedLevelItems = units.sumOf { u -> u.lessons.count { completedLessons.contains(it.id) } }
    val nextLessonPair = remember(units, completedLessons) {
        units.firstNotNullOfOrNull { unit ->
            val next = unit.lessons.firstOrNull { !completedLessons.contains(it.id) }
            if (next != null) unit to next else null
        }
    }
    val dailyWord = remember(activeLanguage.code, selectedLevel) {
        CurriculumUnitsData.wordOfTheDay(activeLanguage.code, selectedLevel)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Next-Lesson Resume Hero Card
        item {
            NextLessonResumeHero(
                displayName = profile.displayName,
                dailyGoalMinutes = profile.dailyGoalMinutes,
                activeLanguage = activeLanguage,
                selectedLevel = selectedLevel,
                activeTutor = activeTutor,
                completedCount = completedLevelItems,
                totalCount = totalLevelItems,
                nextLessonPair = nextLessonPair,
                onResumeLesson = { unit, lesson -> onOpenLesson(lesson, unit.id) },
                onOpenTutor = { onOpenTutor(activeTutor) },
            )
        }

        // 2. Smart Offline Review Banner
        item {
            SmartOfflineReviewBanner(
                favoritesCount = favoritesCount,
                dueFavoritesCount = dueFavoritesCount,
                onOpenFavorites = onOpenFavorites,
            )
        }

        // 2b. Compact 7-Day XP & Study Momentum Card
        if (last7Days.isNotEmpty()) {
            item {
                WeeklyMomentumCard(
                    last7Days = last7Days,
                    dailyXpGoal = dailyXpGoal,
                    compact = true,
                )
            }
        }

        // 3. Compact 2×2 Quick-Access Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickHubTile(
                        title = "أقسام الحياة",
                        subtitle = "17 قسماً عملياً",
                        icon = Icons.Rounded.Category,
                        accent = WeamRose,
                        onClick = onOpenLifeTopics,
                        testTag = "open_life_topics_card",
                        modifier = Modifier.weight(1f),
                    )
                    QuickHubTile(
                        title = "المفضلة والبطاقات",
                        subtitle = if (favoritesCount == 0) "احفظ وراجع محلياً" else "$favoritesCount كلمة محفوظة",
                        badgeText = if (dueFavoritesCount > 0) "$dueFavoritesCount" else null,
                        icon = Icons.Rounded.Favorite,
                        accent = JadEmerald,
                        onClick = onOpenFavorites,
                        testTag = "open_favorites_card",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickHubTile(
                        title = "المعمار والحديد",
                        subtitle = "مباشر • هندسة وموقع",
                        icon = Icons.Rounded.Engineering,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenArchitectureSection,
                        testTag = "open_architecture_shortcut_card",
                        modifier = Modifier.weight(1f),
                    )
                    QuickHubTile(
                        title = "الموسوعة والقاموس",
                        subtitle = "كلمات وجمل بلا حدود",
                        icon = Icons.Rounded.Search,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = onOpenDictionary,
                        testTag = "open_dictionary_card",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 4. Compact Horizontal Secondary Tools Strip
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                item {
                    SecondaryToolChip(
                        label = "إيهاب • قواعد",
                        icon = Icons.Rounded.MenuBook,
                        accent = JadEmerald,
                        onClick = { onOpenTutor(TutorId.IHAB) },
                        testTag = "quick_open_ihab",
                    )
                }
                item {
                    SecondaryToolChip(
                        label = "وئام • نطق",
                        icon = Icons.Rounded.Mic,
                        accent = WeamRose,
                        onClick = { onOpenTutor(TutorId.WEAM) },
                        testTag = "quick_open_weam",
                    )
                }
                item {
                    SecondaryToolChip(
                        label = "القواعد والأمثال",
                        icon = Icons.Rounded.AutoStories,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenGrammarGuide,
                        testTag = "open_grammar_guide_card",
                    )
                }
                item {
                    SecondaryToolChip(
                        label = "تحديد المستوى",
                        icon = Icons.Rounded.Verified,
                        accent = JadGold,
                        onClick = onOpenPlacementTest,
                        testTag = "open_placement_test_card",
                    )
                }
                item {
                    SecondaryToolChip(
                        label = "استوديو الذكاء",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = onOpenAiStudio,
                        testTag = "open_ai_studio_card",
                    )
                }
                item {
                    SecondaryToolChip(
                        label = "خريطة العقل",
                        icon = Icons.Rounded.Psychology,
                        accent = JadEmerald,
                        onClick = onOpenMemoryMap,
                        testTag = "open_memory_map_card",
                    )
                }
            }
        }

        // 5. CEFR A1-C2 Level Rail & Learning Path Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "خريطة التعلّم (A1 إلى C2)",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${progress?.xp ?: 0} XP بهذه اللغة",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CefrLevel.entries) { lvl ->
                        FilterChip(
                            selected = lvl == selectedLevel,
                            onClick = { onSelectLevel(lvl) },
                            label = { Text("${lvl.code} • ${lvl.titleAr}") },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("level_chip_${lvl.code}"),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "المستوى ${selectedLevel.code} — ${selectedLevel.titleAr}",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "$completedLevelItems / $totalLevelItems مكتمل",
                                style = MaterialTheme.typography.labelMedium,
                                color = JadEmerald,
                            )
                        }
                        Text(
                            text = selectedLevel.subtitleAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val levelRatio = if (totalLevelItems > 0) {
                            (completedLevelItems / totalLevelItems.toFloat()).coerceIn(0.04f, 1f)
                        } else {
                            0.04f
                        }
                        LinearProgressIndicator(
                            progress = { levelRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = JadEmerald,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                        )
                    }
                }
            }
        }

        // Generating indicator
        if (generatingLesson) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "يقوم إيهاب ووئام الآن بإعداد درس واختبار مخصّص لمستوى ${selectedLevel.code}…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }
        }

        // 6. Visual Learning Path Timeline Spine + Curriculum Units
        itemsIndexed(units, key = { _, unit -> unit.id }) { index, unit ->
            val unitDone = unit.lessons.isNotEmpty() && unit.lessons.all { completedLessons.contains(it.id) }
            val isActiveUnit = nextLessonPair?.first?.id == unit.id
            val isFirst = index == 0
            val isLast = index == units.lastIndex

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Vertical timeline spine with milestone node
                Column(
                    modifier = Modifier
                        .width(30.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(22.dp)
                            .background(
                                if (isFirst) {
                                    Color.Transparent
                                } else if (unitDone || isActiveUnit) {
                                    JadEmerald.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                },
                            ),
                    )
                    val nodeBg = when {
                        unitDone -> JadEmerald
                        isActiveUnit -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val nodeBorder = when {
                        unitDone -> JadEmerald
                        isActiveUnit -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    }
                    Surface(
                        shape = CircleShape,
                        color = nodeBg,
                        border = BorderStroke(if (isActiveUnit) 4.dp else 1.5.dp, nodeBorder),
                        modifier = Modifier.size(if (isActiveUnit) 30.dp else 26.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (unitDone) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "وحدة مكتملة",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Text(
                                    text = "${unit.orderIndex}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isActiveUnit) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .weight(1f)
                            .background(
                                if (isLast) {
                                    Color.Transparent
                                } else if (unitDone) {
                                    JadEmerald.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                },
                            ),
                    )
                }

                UnitCard(
                    unit = unit,
                    isActiveUnit = isActiveUnit,
                    nextLessonId = nextLessonPair?.second?.id,
                    completedLessons = completedLessons,
                    generating = generatingLesson,
                    onOpenLesson = { lesson -> onOpenLesson(lesson, unit.id) },
                    onGenerateAiLesson = { onGenerateAiLesson(unit) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 7. Word of the Day Card (with 1-tap Favorite heart toggle!)
        if (dailyWord != null) {
            item {
                WordOfTheDayCard(
                    vocab = dailyWord,
                    level = selectedLevel,
                    language = activeLanguage,
                    isFavorite = isDailyWordFavorite,
                    onToggleFavorite = { onToggleDailyWordFavorite(dailyWord) },
                    onListen = { onSpeakPhrase(dailyWord.term, TutorId.WEAM) },
                    onListenExample = { onSpeakPhrase(dailyWord.exampleSentence, TutorId.IHAB) },
                    onPracticePronunciation = { onPracticeWordWithWeam(dailyWord.term) },
                )
            }
        }

        // 8. Daily Quests Card
        if (dailyQuests.isNotEmpty()) {
            item {
                DailyQuestsCard(
                    quests = dailyQuests,
                    onClaimQuest = onClaimQuest,
                )
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun NextLessonResumeHero(
    displayName: String,
    dailyGoalMinutes: Int,
    activeLanguage: LanguageDefinition,
    selectedLevel: CefrLevel,
    activeTutor: TutorId,
    completedCount: Int,
    totalCount: Int,
    nextLessonPair: Pair<CurriculumUnit, Lesson>?,
    onResumeLesson: (CurriculumUnit, Lesson) -> Unit,
    onOpenTutor: () -> Unit,
) {
    val accent = tutorAccent(activeTutor)
    val ratio = if (totalCount > 0) (completedCount.toFloat() / totalCount).coerceIn(0.04f, 1f) else 0.04f

    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.38f)),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        accent.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    ),
                ),
            )
            .testTag("home_tutor_hero_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CharacterAvatar(
                    drawableRes = tutorAvatarRes(activeTutor),
                    contentDescription = activeTutor.nameAr,
                    size = 54.dp,
                    borderColor = accent,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مرحباً $displayName!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${activeLanguage.flagEmoji} ${activeLanguage.nameAr} • المستوى ${selectedLevel.code} • معك ${activeTutor.nameAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                ) {
                    Text(
                        text = "$dailyGoalMinutes د/يوم",
                        style = MaterialTheme.typography.labelSmall,
                        color = JadEmerald,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    )
                }
            }

            if (nextLessonPair != null) {
                val (nextUnit, nextLesson) = nextLessonPair
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "درسك التالي • و${nextUnit.orderIndex}: ${nextUnit.titleAr}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                        )
                        Text(
                            text = "$completedCount / $totalCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = JadEmerald,
                        )
                    }
                    Text(
                        text = nextLesson.titleAr,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = JadEmerald,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    )
                }
                Button(
                    onClick = { onResumeLesson(nextUnit, nextLesson) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("home_resume_lesson_button"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تابع التعلّم", style = MaterialTheme.typography.titleSmall)
                }
            } else {
                Text(
                    text = "أحسنت! أكملت جميع دروس المستوى ${selectedLevel.code}. تدرّب بحرية مع ${activeTutor.nameAr} أو انتقل للمستوى التالي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onOpenTutor,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("home_open_tutor_button"),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ابدأ جلسة مع ${activeTutor.nameAr}")
                }
            }
        }
    }
}

@Composable
private fun SmartOfflineReviewBanner(
    favoritesCount: Int,
    dueFavoritesCount: Int,
    onOpenFavorites: () -> Unit,
) {
    val accent = if (dueFavoritesCount > 0) WeamRose else JadEmerald
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpenFavorites() }
            .testTag("home_smart_review_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.18f),
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Style,
                        contentDescription = "المراجعة الذكية",
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (dueFavoritesCount > 0) {
                        "مراجعتك اليومية جاهزة"
                    } else if (favoritesCount > 0) {
                        "أنجزت مراجعة اليوم!"
                    } else {
                        "المراجعة الذكية دون إنترنت"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = when {
                        dueFavoritesCount > 0 -> "$dueFavoritesCount بطاقة مستحقة الآن من أصل $favoritesCount محفوظة"
                        favoritesCount > 0 -> "$favoritesCount كلمة محفوظة محلياً • جاهزة لمراجعة حرة"
                        else -> "احفظ كلماتك بالقلب لتظهر هنا في بطاقات تكرار متباعد"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent,
            ) {
                Text(
                    text = if (dueFavoritesCount > 0) "راجع ($dueFavoritesCount)" else "افتح",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun QuickHubTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    badgeText: String? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
        tonalElevation = 1.dp,
        modifier = modifier
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.16f),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                if (badgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = WeamRose,
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SecondaryToolChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accent == JadGold) MaterialTheme.colorScheme.onSurface else accent,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun UnitCard(
    unit: CurriculumUnit,
    isActiveUnit: Boolean,
    nextLessonId: String?,
    completedLessons: Set<String>,
    generating: Boolean,
    onOpenLesson: (Lesson) -> Unit,
    onGenerateAiLesson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val doneCount = unit.lessons.count { completedLessons.contains(it.id) }
    val totalCount = unit.lessons.size.coerceAtLeast(1)
    val unitRatio = (doneCount / totalCount.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isActiveUnit) 3.dp else 1.dp,
        border = BorderStroke(
            width = if (isActiveUnit) 1.5.dp else 1.dp,
            color = if (isActiveUnit) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            },
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isActiveUnit) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    ) {
                        Text(
                            text = "${unit.level.code} • و${unit.orderIndex}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActiveUnit) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = unit.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Text(
                    text = "$doneCount/$totalCount",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (doneCount == totalCount) JadEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = unit.objectiveAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            LinearProgressIndicator(
                progress = { unitRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = JadEmerald,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            )

            unit.lessons.forEach { lesson ->
                val isDone = completedLessons.contains(lesson.id)
                val isNext = lesson.id == nextLessonId
                val iconVec = when {
                    isDone -> Icons.Rounded.CheckCircle
                    lesson.aiGenerated -> Icons.Rounded.AutoAwesome
                    lesson.isUnitExam -> Icons.Rounded.EmojiEvents
                    lesson.skill == LanguageSkill.LISTENING || lesson.skill == LanguageSkill.SPEAKING -> Icons.Rounded.Headphones
                    lesson.skill == LanguageSkill.CONVERSATION -> Icons.Rounded.Forum
                    lesson.skill == LanguageSkill.WRITING -> Icons.Rounded.EditNote
                    else -> Icons.Rounded.MenuBook
                }
                val iconTint = when {
                    isDone -> JadEmerald
                    isNext -> MaterialTheme.colorScheme.primary
                    lesson.aiGenerated || lesson.isUnitExam -> JadGold
                    lesson.skill == LanguageSkill.LISTENING || lesson.skill == LanguageSkill.SPEAKING -> WeamRose
                    lesson.skill == LanguageSkill.CONVERSATION -> JadEmerald
                    lesson.skill == LanguageSkill.WRITING -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.primary
                }
                val cardBg = when {
                    isDone -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                    isNext -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    lesson.isUnitExam -> JadGold.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    border = when {
                        isNext -> BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        lesson.isUnitExam && !isDone -> BorderStroke(1.dp, JadGold.copy(alpha = 0.5f))
                        else -> null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (lesson.aiGenerated) onGenerateAiLesson() else onOpenLesson(lesson)
                        }
                        .testTag("lesson_card_${lesson.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = iconVec,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.titleAr,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "${lesson.skill.titleAr} • ${lesson.quiz.size} أسئلة • +${lesson.xpReward} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (isNext) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "التالي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onGenerateAiLesson,
                enabled = !generating,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("ai_expand_unit_${unit.id}"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                ),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("ولّد درساً إضافياً بالذكاء الاصطناعي")
            }
        }
    }
}

@Composable
private fun WordOfTheDayCard(
    vocab: VocabItem,
    level: CefrLevel,
    language: LanguageDefinition,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onListen: () -> Unit,
    onListenExample: () -> Unit,
    onPracticePronunciation: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("word_of_the_day_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = JadGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "كلمة اليوم • ${language.flagEmoji} ${level.code}",
                        style = MaterialTheme.typography.labelLarge,
                        color = JadEmerald,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("wotd_favorite_button"),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isFavorite) "إزالة كلمة اليوم من المفضلة" else "حفظ كلمة اليوم في المفضلة",
                            tint = if (isFavorite) WeamRose else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onListen,
                        modifier = Modifier.testTag("wotd_listen_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "استمع إلى كلمة اليوم",
                            tint = JadEmerald,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                LtrText(
                    text = vocab.term,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (vocab.phoneticHint.isNotBlank()) {
                    LtrText(
                        text = vocab.phoneticHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = vocab.arabicMeaning,
                    style = MaterialTheme.typography.titleMedium,
                    color = JadEmerald,
                )
            }

            if (vocab.exampleSentence.isNotBlank()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        LtrText(
                            text = vocab.exampleSentence,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (vocab.exampleArabic.isNotBlank()) {
                            Text(
                                text = vocab.exampleArabic,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = onListenExample,
                        modifier = Modifier.testTag("wotd_example_listen_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "استمع إلى المثال",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onPracticePronunciation,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("wotd_practice_weam_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = WeamRose,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "درّب نطقها مع وئام",
                        color = WeamRose,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyQuestsCard(
    quests: List<DailyQuestItem>,
    onClaimQuest: (DailyQuestType) -> Unit,
) {
    val completedCount = quests.count { it.completed }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_quests_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, JadGold.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TaskAlt,
                        contentDescription = null,
                        tint = JadGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Text("مهام اليوم", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = "$completedCount/${quests.size} منجزة",
                    style = MaterialTheme.typography.labelMedium,
                    color = JadEmerald,
                )
            }

            quests.forEach { q ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (q.completed) JadEmerald.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (q.completed) JadEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(q.type.titleAr, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "+${q.type.xpReward} XP • +${q.type.coinsReward} عملة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (q.completed && !q.claimed) {
                            TextButton(
                                onClick = { onClaimQuest(q.type) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("claim_quest_${q.type.key}"),
                            ) {
                                Text("استلم", color = JadEmerald)
                            }
                        } else if (q.claimed) {
                            Text(
                                text = "تم الاستلام",
                                style = MaterialTheme.typography.labelSmall,
                                color = JadEmerald,
                            )
                        }
                    }
                }
            }
        }
    }
}
