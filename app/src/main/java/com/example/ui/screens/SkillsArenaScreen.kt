package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.WeamRose
import kotlinx.coroutines.delay

private enum class ArenaTab(val titleAr: String) {
    SKILLS("المهارات الـ8"),
    FLASHCARDS("البطاقات"),
    MISTAKES("أخطائي"),
    CHALLENGE("السرعة والذاكرة"),
    SENTENCE("تركيب الجمل"),
    MATCHING("مطابقة الأزواج"),
    DICTATION("إملاء صوتي"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsArenaScreen(
    activeLanguage: LanguageDefinition,
    progress: LanguageProgress?,
    flashcards: List<FlashcardRecord>,
    mistakes: List<MistakeRecord>,
    onSpeak: (String, TutorId) -> Unit,
    onSpeakSlow: (String, TutorId, Boolean) -> Unit = { txt, tutor, _ -> onSpeak(txt, tutor) },
    onReviewFlashcard: (FlashcardRecord, Boolean) -> Unit,
    onResolveMistake: (String) -> Unit,
    onPracticeWeaknessesWithIhab: () -> Unit,
    onGenerateSkillLesson: (LanguageSkill) -> Unit,
    onChallengeWin: (LanguageSkill, Int, Int) -> Unit,
    favoritesCount: Int = 0,
    dueFavoritesCount: Int = 0,
    onOpenFavorites: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(ArenaTab.SKILLS) }
    val langCards = flashcards.filter { it.languageCode == activeLanguage.code }
    val langMistakes = mistakes.filter { it.languageCode == activeLanguage.code && !it.resolved }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ساحة المهارات والتحديات",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "طوّر مهاراتك الثماني، راجع البطاقات المتباعدة، عالج أخطاءك، وتحدّ سرعتك.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ArenaTab.entries.forEach { tab ->
                        val countHint = when (tab) {
                            ArenaTab.FLASHCARDS -> if (langCards.isNotEmpty()) " (${langCards.size})" else ""
                            ArenaTab.MISTAKES -> if (langMistakes.isNotEmpty()) " (${langMistakes.size})" else ""
                            else -> ""
                        }
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text("${tab.titleAr}$countHint") },
                            modifier = Modifier.testTag("arena_tab_${tab.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        when (activeTab) {
            ArenaTab.SKILLS -> {
                val scores = progress?.skillScores.orEmpty()
                val avgScore = if (LanguageSkill.entries.isNotEmpty()) {
                    LanguageSkill.entries.map { (scores[it.key] ?: 10).coerceIn(0, 100) }.average().toInt()
                } else 0

                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = JadEmerald.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("معدّل الإتقان العام", style = MaterialTheme.typography.titleSmall, color = JadEmerald)
                                Text(
                                    text = "اضغط على أي مهارة ليولّد لك إيهاب ووئام درساً مخصّصاً لها فوراً.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = JadEmerald,
                                modifier = Modifier.size(52.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$avgScore%",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                }
                            }
                        }
                    }
                }

                items(LanguageSkill.entries, key = { it.key }) { skill ->
                    val score = (scores[skill.key] ?: 10).coerceIn(0, 100)
                    val accent = when (skill) {
                        LanguageSkill.LISTENING, LanguageSkill.SPEAKING -> WeamRose
                        LanguageSkill.VOCABULARY, LanguageSkill.TRANSLATION -> JadGold
                        else -> JadEmerald
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onGenerateSkillLesson(skill) }
                            .testTag("skill_card_${skill.key}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = accent.copy(alpha = 0.14f),
                            ) {
                                Icon(
                                    imageVector = skillIcon(skill),
                                    contentDescription = skill.titleAr,
                                    tint = accent,
                                    modifier = Modifier.padding(10.dp).size(22.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(skill.titleAr, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "$score%",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                    )
                                }
                                Text(
                                    text = skill.descriptionAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { score / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = accent,
                                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
                                )
                            }
                        }
                    }
                }
            }

            ArenaTab.FLASHCARDS -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = WeamRose.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, WeamRose.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenFavorites() }
                            .testTag("arena_open_favorites_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = WeamRose, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("بطاقات المفضلة دون إنترنت", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (dueFavoritesCount > 0) {
                                        "$dueFavoritesCount بطاقة مستحقة الآن من $favoritesCount محفوظة"
                                    } else {
                                        "$favoritesCount كلمة محفوظة للمراجعة الذكية"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "راجع",
                                style = MaterialTheme.typography.labelLarge,
                                color = WeamRose,
                            )
                        }
                    }
                }
                item {
                    if (langCards.isEmpty()) {
                        EmptyHintCard(
                            title = "لا توجد بطاقات بعد لهذه اللغة",
                            subtitle = "ابدأ أي درس ليضيف جاد كلماتك الجديدة تلقائياً هنا للمراجعة المتباعدة.",
                            icon = Icons.Rounded.Style,
                        )
                    } else {
                        var cardIdx by remember(activeLanguage.code) { mutableIntStateOf(0) }
                        var revealed by remember(cardIdx, activeLanguage.code) { mutableStateOf(false) }
                        val currentCard = langCards[cardIdx % langCards.size]
                        val cardBg by animateColorAsState(
                            targetValue = if (revealed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            label = "flashcardBg",
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "بطاقة ${(cardIdx % langCards.size) + 1} من ${langCards.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "الإتقان",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    repeat(5) { dot ->
                                        Surface(
                                            shape = CircleShape,
                                            color = if (dot < currentCard.masteryBox) JadEmerald else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            modifier = Modifier.size(9.dp),
                                        ) {}
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = cardBg,
                                tonalElevation = 2.dp,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 230.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable { revealed = !revealed }
                                    .testTag("flashcard_flip_surface"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(20.dp),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        if (!revealed) {
                                            LtrText(
                                                text = currentCard.frontText,
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            IconButton(onClick = { onSpeak(currentCard.frontText, TutorId.WEAM) }) {
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = "استماع",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                            Text(
                                                text = "اضغط لقلب البطاقة وإظهار المعنى والمثال",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        } else {
                                            Text(
                                                text = currentCard.backArabic,
                                                style = MaterialTheme.typography.headlineMedium,
                                                textAlign = TextAlign.Center,
                                            )
                                            if (!currentCard.phoneticHint.isNullOrBlank()) {
                                                Text(
                                                    text = "النطق التقريبي: ${currentCard.phoneticHint}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                )
                                            }
                                            if (!currentCard.exampleSentence.isNullOrBlank()) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(vertical = 4.dp),
                                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    LtrText(
                                                        text = currentCard.exampleSentence,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        modifier = Modifier.weight(1f, fill = false),
                                                    )
                                                    IconButton(onClick = { onSpeak(currentCard.exampleSentence, TutorId.IHAB) }) {
                                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, "استماع للمثال")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onReviewFlashcard(currentCard, false)
                                        revealed = false
                                        cardIdx += 1
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("flashcard_again_button"),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text("أعدها لاحقاً")
                                }
                                Button(
                                    onClick = {
                                        onReviewFlashcard(currentCard, true)
                                        revealed = false
                                        cardIdx += 1
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("flashcard_knew_button"),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text("أعرفها جيداً")
                                }
                            }
                        }
                    }
                }
            }

            ArenaTab.MISTAKES -> {
                item {
                    Button(
                        onClick = onPracticeWeaknessesWithIhab,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("practice_weaknesses_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ولّد تدريباً مع إيهاب لعلاج نقاط الضعف")
                    }
                }

                if (langMistakes.isEmpty()) {
                    item {
                        EmptyHintCard(
                            title = "سجل الأخطاء نظيف حالياً!",
                            subtitle = "أي خطأ تقع فيه أثناء الاختبارات سيُحفظ هنا تلقائياً لتراجعه بسهولة.",
                            icon = Icons.Rounded.HistoryEdu,
                        )
                    }
                } else {
                    items(langMistakes, key = { it.id }) { m ->
                        val skillLabel = LanguageSkill.fromKey(m.skill).titleAr
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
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
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                    ) {
                                        Text(
                                            text = skillLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                    if (m.missCount > 1) {
                                        Text(
                                            text = "تكرّر ${m.missCount} مرات",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                                if (hasMostlyLatinOrGreek(m.promptText)) {
                                    LtrText(m.promptText, style = MaterialTheme.typography.titleSmall)
                                } else {
                                    Text(m.promptText, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = "إجابتك السابقة: ${m.userAnswer}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                Text(
                                    text = "الصواب: ${m.correctAnswer}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = JadEmerald,
                                )
                                Text(
                                    text = m.explanationAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedButton(
                                    onClick = { onResolveMistake(m.id) },
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("أتقنتها")
                                }
                            }
                        }
                    }
                }
            }

            ArenaTab.CHALLENGE -> {
                item {
                    SpeedChallengeCard(
                        flashcards = langCards,
                        onSpeak = { txt -> onSpeak(txt, TutorId.WEAM) },
                        onWin = { xp, coins ->
                            onChallengeWin(LanguageSkill.VOCABULARY, xp, coins)
                        },
                    )
                }
            }

            ArenaTab.SENTENCE -> {
                item {
                    SentenceBuilderCard(
                        language = activeLanguage,
                        onSpeak = onSpeak,
                        onWin = onChallengeWin,
                    )
                }
            }

            ArenaTab.MATCHING -> {
                item {
                    MatchingGameCard(
                        language = activeLanguage,
                        onSpeak = onSpeak,
                        onWin = onChallengeWin,
                    )
                }
            }

            ArenaTab.DICTATION -> {
                item {
                    AudioDictationCard(
                        language = activeLanguage,
                        onSpeakSlow = onSpeakSlow,
                        onWin = onChallengeWin,
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeedChallengeCard(
    flashcards: List<FlashcardRecord>,
    onSpeak: (String) -> Unit,
    onWin: (Int, Int) -> Unit,
) {
    if (flashcards.size < 2) {
        EmptyHintCard(
            title = "تحدي السرعة والذاكرة",
            subtitle = "أكمل الدرس الأول لفتح تحدي السرعة بالوقت الحقيقي.",
            icon = Icons.Rounded.Bolt,
        )
        return
    }

    var running by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }
    var roundIdx by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var lastHitCorrect by remember { mutableStateOf<Boolean?>(null) }

    LaunchedEffect(running) {
        if (running) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft -= 1
            }
            running = false
            finished = true
            if (score > bestScore) bestScore = score
            if (score > 0) {
                onWin(score * 10, score * 4)
            }
        }
    }

    LaunchedEffect(lastHitCorrect) {
        if (lastHitCorrect != null) {
            delay(320L)
            lastHitCorrect = null
        }
    }

    val target = flashcards[roundIdx % flashcards.size]
    // Stable per round so the 1-second timer tick never reshuffles answer buttons under the user's finger
    val stableOptions = remember(roundIdx, flashcards.size) {
        val distractors = flashcards.filter { it.id != target.id }.shuffled().take(2)
        (listOf(target) + distractors).shuffled()
    }

    val feedbackBorder by animateColorAsState(
        targetValue = when (lastHitCorrect) {
            true -> JadEmerald
            false -> MaterialTheme.colorScheme.error
            null -> StreakOrange.copy(alpha = 0.45f)
        },
        label = "challengeBorder",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(2.dp, feedbackBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bolt, null, tint = StreakOrange)
                Spacer(modifier = Modifier.width(6.dp))
                Text("تحدي السرعة (30 ثانية)", style = MaterialTheme.typography.titleLarge)
            }

            if (!running && !finished) {
                Text(
                    text = "طابق أكبر عدد من الكلمات قبل انتهاء الوقت لتربح XP وعملات مضاعفة! كل إجابة صحيحة متتالية ترفع سلسلتك.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = {
                        timeLeft = 30
                        score = 0
                        streak = 0
                        roundIdx = 0
                        lastHitCorrect = null
                        finished = false
                        running = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("start_speed_challenge_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("ابدأ التحدي الآن")
                }
            } else if (running) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("⏱ $timeLeft ث", style = MaterialTheme.typography.titleMedium, color = if (timeLeft <= 7) MaterialTheme.colorScheme.error else StreakOrange)
                    if (streak >= 2) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = JadGold.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = "سلسلة ×$streak 🔥",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Text("النقاط: $score", style = MaterialTheme.typography.titleMedium, color = JadEmerald)
                }

                LinearProgressIndicator(
                    progress = { timeLeft / 30f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = if (timeLeft <= 7) MaterialTheme.colorScheme.error else StreakOrange,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    LtrText(
                        target.frontText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    IconButton(onClick = { onSpeak(target.frontText) }) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, "استماع", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                stableOptions.forEachIndexed { idx, opt ->
                    OutlinedButton(
                        onClick = {
                            if (opt.id == target.id) {
                                score += 1
                                streak += 1
                                lastHitCorrect = true
                            } else {
                                streak = 0
                                lastHitCorrect = false
                            }
                            roundIdx += 1
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("speed_option_$idx"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(opt.backArabic, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            } else {
                Text(
                    text = "انتهى الوقت! أصبت في $score إجابة",
                    style = MaterialTheme.typography.titleLarge,
                    color = JadGold,
                )
                Text(
                    text = if (score > 0) "ربحت +${score * 10} XP و+${score * 4} عملة • أفضل نتيجة: $bestScore" else "حاول مجدداً لكسر حاجز الصفر!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = {
                        timeLeft = 30
                        score = 0
                        streak = 0
                        roundIdx = 0
                        lastHitCorrect = null
                        finished = false
                        running = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("العب جولة أخرى")
                }
            }
        }
    }
}

private fun skillIcon(skill: LanguageSkill): ImageVector = when (skill) {
    LanguageSkill.VOCABULARY -> Icons.Rounded.MenuBook
    LanguageSkill.GRAMMAR -> Icons.Rounded.School
    LanguageSkill.LISTENING -> Icons.Rounded.Headphones
    LanguageSkill.SPEAKING -> Icons.Rounded.RecordVoiceOver
    LanguageSkill.WRITING -> Icons.Rounded.EditNote
    LanguageSkill.CONVERSATION -> Icons.Rounded.Forum
    LanguageSkill.READING -> Icons.Rounded.Mic
    LanguageSkill.TRANSLATION -> Icons.Rounded.Translate
}

private fun hasMostlyLatinOrGreek(text: String): Boolean {
    val arabicCount = text.count { it in '\u0600'..'\u06FF' }
    val targetCount = text.count { it in 'A'..'z' || it in '\u00C0'..'\u024F' || it in '\u0370'..'\u03FF' }
    return targetCount > arabicCount && targetCount >= 2
}
