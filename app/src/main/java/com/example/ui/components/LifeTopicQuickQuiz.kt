package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.lexicon.LifeTopicItem
import com.example.domain.model.TutorId
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose

private data class QuickQuizQuestion(
    val item: LifeTopicItem,
    val askInArabic: Boolean,
    val options: List<LifeTopicItem>,
)

private fun buildQuizQuestions(pool: List<LifeTopicItem>, maxCount: Int = 8): List<QuickQuizQuestion> {
    val uniquePool = pool
        .distinctBy { it.term.trim().lowercase() }
        .filter { it.term.isNotBlank() && it.arabicMeaning.isNotBlank() }
    if (uniquePool.size < 4) return emptyList()
    val picked = uniquePool.shuffled().take(maxCount.coerceAtMost(uniquePool.size))
    return picked.mapIndexed { idx, target ->
        val distractors = uniquePool
            .filter { it.term.trim().lowercase() != target.term.trim().lowercase() }
            .shuffled()
            .take(3)
        QuickQuizQuestion(
            item = target,
            askInArabic = idx % 2 == 1,
            options = (distractors + target).shuffled(),
        )
    }
}

@Composable
fun LifeTopicQuickQuiz(
    topicTitleAr: String,
    itemsPool: List<LifeTopicItem>,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    var roundSeed by remember { mutableIntStateOf(0) }
    val questions = remember(itemsPool, roundSeed) { buildQuizQuestions(itemsPool, maxCount = 8) }
    var currentIndex by remember(roundSeed) { mutableIntStateOf(0) }
    var selectedTerm by remember(roundSeed, currentIndex) { mutableStateOf<String?>(null) }
    var score by remember(roundSeed) { mutableIntStateOf(0) }
    var finished by remember(roundSeed) { mutableStateOf(false) }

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
            IconButton(onClick = onExit, modifier = Modifier.testTag("life_topic_quiz_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "العودة للقسم")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("اختبار سريع", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = topicTitleAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (questions.isNotEmpty() && !finished) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = JadEmerald.copy(alpha = 0.14f),
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    Text(
                        text = "النقاط: $score",
                        style = MaterialTheme.typography.labelMedium,
                        color = JadEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        if (questions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EmptyHintCard(
                    title = "لا توجد عناصر كافية للاختبار",
                    subtitle = "تحتاج إلى 4 كلمات على الأقل في القائمة الحالية لتشغيل الاختبار السريع.",
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onExit, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("العودة")
                }
            }
            return@Column
        }

        if (finished) {
            val total = questions.size
            val pct = (score * 100) / total
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = CircleShape,
                    color = JadGold.copy(alpha = 0.18f),
                    modifier = Modifier.size(84.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "النتيجة النهائية",
                            tint = JadGold,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (pct >= 75) "أداء ممتاز!" else "بداية رائعة، واصل التدريب!",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "أجبتَ بشكل صحيح على $score من $total ($pct%)",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { roundSeed += 1 },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("life_topic_quiz_retry"),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("جولة جديدة (8 أسئلة)")
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onExit,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text("العودة إلى كلمات القسم")
                }
            }
            return@Column
        }

        val q = questions[currentIndex]
        val answered = selectedTerm != null
        val isCorrect = selectedTerm == q.item.term

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "السؤال ${currentIndex + 1} من ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (q.askInArabic) "اختر الترجمة المناسبة" else "اختر المعنى بالعربية",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            )

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (q.askInArabic) {
                        Text(
                            text = q.item.arabicMeaning,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    } else {
                        LtrText(
                            text = q.item.term,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        if (q.item.phoneticHint.isNotBlank()) {
                            Text(
                                text = q.item.phoneticHint,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                        }
                        IconButton(onClick = { onSpeak(q.item.term, TutorId.IHAB, false) }) {
                            Icon(
                                Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "استمع للنطق",
                                tint = JadEmerald,
                            )
                        }
                    }
                }
            }

            q.options.forEach { option ->
                val isThisSelected = selectedTerm == option.term
                val isThisCorrect = option.term == q.item.term
                val borderColor = when {
                    answered && isThisCorrect -> JadEmerald
                    answered && isThisSelected && !isThisCorrect -> WeamRose
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                }
                val bgColor = when {
                    answered && isThisCorrect -> JadEmerald.copy(alpha = 0.14f)
                    answered && isThisSelected && !isThisCorrect -> WeamRose.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surface
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = BorderStroke(if (answered && (isThisCorrect || isThisSelected)) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !answered) {
                            selectedTerm = option.term
                            if (option.term == q.item.term) score += 1
                            onSpeak(q.item.term, TutorId.IHAB, false)
                        }
                        .testTag("life_topic_quiz_option"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        if (q.askInArabic) {
                            LtrText(
                                text = option.term,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Text(
                                text = option.arabicMeaning,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (answered && isThisCorrect) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "إجابة صحيحة", tint = JadEmerald)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = answered) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isCorrect) JadEmerald.copy(alpha = 0.12f) else WeamRose.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isCorrect) "إجابة صحيحة! أحسنت" else "الإجابة الصحيحة:",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isCorrect) JadEmerald else WeamRose,
                            )
                            LtrText(text = q.item.term, style = MaterialTheme.typography.bodyMedium)
                            Text(text = q.item.arabicMeaning, style = MaterialTheme.typography.bodySmall)
                            if (q.item.phoneticHint.isNotBlank()) {
                                Text(
                                    text = q.item.phoneticHint,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(onClick = { onSpeak(q.item.term, TutorId.WEAM, true) }) {
                            Icon(Icons.Rounded.Replay, contentDescription = "استمع ببطء", tint = WeamRose)
                        }
                    }
                }
            }

            if (answered) {
                Button(
                    onClick = {
                        if (currentIndex + 1 >= questions.size) {
                            finished = true
                        } else {
                            currentIndex += 1
                            selectedTerm = null
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("life_topic_quiz_next"),
                ) {
                    Text(if (currentIndex + 1 >= questions.size) "عرض النتيجة" else "السؤال التالي")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
