package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumUnitsData
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.LanguageSkill
import com.example.domain.model.TutorId
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceBuilderCard(
    language: LanguageDefinition,
    onSpeak: (String, TutorId) -> Unit,
    onWin: (LanguageSkill, Int, Int) -> Unit,
) {
    val challenges = remember(language.code) {
        CurriculumUnitsData.buildSentenceChallenges(language.code)
    }

    if (challenges.isEmpty()) {
        EmptyHintCard(
            title = "تركيب الجمل",
            subtitle = "لا تتوفر جمل كافية لهذه اللغة حالياً.",
            icon = Icons.Rounded.Extension,
        )
        return
    }

    var idx by remember(language.code) { mutableIntStateOf(0) }
    val current = challenges[idx % challenges.size]
    val shuffledWords = remember(idx, language.code) {
        current.words.mapIndexed { i, w -> i to w }.shuffled()
    }
    val chosenIndices = remember(idx, language.code) { mutableStateListOf<Int>() }
    var checked by remember(idx, language.code) { mutableStateOf(false) }
    var isCorrect by remember(idx, language.code) { mutableStateOf(false) }

    val builtSentence = chosenIndices.map { origIdx ->
        shuffledWords.first { it.first == origIdx }.second
    }.joinToString(" ")

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(
            width = 1.5.dp,
            color = when {
                checked && isCorrect -> JadEmerald
                checked && !isCorrect -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Extension, null, tint = JadEmerald)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("لعبة تركيب الجمل", style = MaterialTheme.typography.titleMedium)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = JadGold.copy(alpha = 0.2f),
                ) {
                    Text(
                        text = "${current.level.code} • ${(idx % challenges.size) + 1}/${challenges.size}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = "رتّب الكلمات لتكوين الجملة المطابقة لهذا المعنى:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = current.arabicTranslation,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { onSpeak(current.sentence, TutorId.WEAM) }) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, "تلميح صوتي", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Built sentence tray (LTR so word order reads naturally)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp),
            ) {
                if (chosenIndices.isEmpty()) {
                    Text(
                        text = "اضغط على الكلمات بالأسفل لبناء الجملة…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                } else {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        FlowRow(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            chosenIndices.forEach { origIdx ->
                                val word = shuffledWords.first { it.first == origIdx }.second
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = !checked) { chosenIndices.remove(origIdx) },
                                ) {
                                    Text(
                                        text = word,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Word bank
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    shuffledWords.forEach { (origIdx, word) ->
                        val used = chosenIndices.contains(origIdx)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (used) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (used) MaterialTheme.colorScheme.outline.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !used && !checked) { chosenIndices.add(origIdx) },
                        ) {
                            Text(
                                text = word,
                                color = if (used) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            if (checked) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCorrect) JadEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = if (isCorrect) JadEmerald else MaterialTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isCorrect) "ممتاز! ترتيب صحيح (+15 XP)" else "الترتيب الصحيح هو:",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isCorrect) JadEmerald else MaterialTheme.colorScheme.onErrorContainer,
                            )
                            LtrText(current.sentence, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (!checked) {
                    OutlinedButton(
                        onClick = { chosenIndices.clear() },
                        enabled = chosenIndices.isNotEmpty(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مسح")
                    }
                    Button(
                        onClick = {
                            val ok = builtSentence.trim() == current.sentence.trim()
                            isCorrect = ok
                            checked = true
                            if (ok) {
                                onWin(LanguageSkill.WRITING, 15, 6)
                                onSpeak(current.sentence, TutorId.IHAB)
                            }
                        },
                        enabled = chosenIndices.size == current.words.size,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("sentence_check_button"),
                    ) {
                        Text("تحقّق من الترتيب")
                    }
                } else {
                    Button(
                        onClick = { idx += 1 },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sentence_next_button"),
                    ) {
                        Text("الجملة التالية")
                    }
                }
            }
        }
    }
}
