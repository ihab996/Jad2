package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumUnitsData
import com.example.domain.model.CefrLevel
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.TutorId
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold

@Composable
fun PlacementTestScreen(
    language: LanguageDefinition,
    onSpeak: (String, TutorId) -> Unit,
    onApplyLevel: (CefrLevel) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val items = remember(language.code) {
        CurriculumUnitsData.buildPlacementTest(language.code)
    }
    var currentIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableStateOf<Int?>(null) }
    var answered by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    val resultsByLevel = remember { mutableStateListOf<Pair<CefrLevel, Boolean>>() }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("placement_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("اختبار تحديد المستوى الذكي", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • A1 → C2",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (items.isEmpty()) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("هذا الاختبار غير متاح حالياً لهذه اللغة.", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) { Text("عودة") }
            }
            return
        }

        if (!finished) {
            LinearProgressIndicator(
                progress = { (currentIdx + 1f) / items.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = JadGold,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!finished) {
                val entry = items[currentIdx]
                val q = entry.question

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = JadGold.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = "مستوى السؤال: ${entry.level.code} • ${entry.level.titleAr} (${currentIdx + 1}/${items.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Text(q.promptAr, style = MaterialTheme.typography.titleLarge)

                if (!q.targetPhrase.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            LtrText(q.targetPhrase, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onSpeak(q.targetPhrase, TutorId.WEAM) }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, "استماع")
                            }
                        }
                    }
                }

                q.options.forEachIndexed { idx, opt ->
                    val isSelected = selectedOpt == idx
                    val isCorrect = idx == q.correctIndex
                    val borderColor = when {
                        !answered && isSelected -> MaterialTheme.colorScheme.primary
                        answered && isCorrect -> JadEmerald
                        answered && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    }
                    val bgColor = when {
                        answered && isCorrect -> JadEmerald.copy(alpha = 0.14f)
                        answered && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (isSelected || (answered && isCorrect)) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !answered) { selectedOpt = idx }
                            .testTag("placement_option_$idx"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (looksLatinOrGreek(opt)) {
                                LtrText(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            } else {
                                Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            }
                            if (answered && isCorrect) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = JadEmerald)
                            } else if (answered && isSelected && !isCorrect) {
                                Icon(Icons.Rounded.ErrorOutline, null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                if (answered) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(q.explanationAr, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (!answered) {
                    Button(
                        onClick = {
                            val choice = selectedOpt ?: return@Button
                            answered = true
                            resultsByLevel += entry.level to (choice == q.correctIndex)
                        },
                        enabled = selectedOpt != null,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("placement_check_button"),
                    ) {
                        Text("تحقّق من الإجابة")
                    }
                } else {
                    Button(
                        onClick = {
                            if (currentIdx + 1 < items.size) {
                                currentIdx += 1
                                selectedOpt = null
                                answered = false
                            } else {
                                finished = true
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("placement_next_button"),
                    ) {
                        Text(if (currentIdx + 1 < items.size) "المستوى التالي" else "اعرض مستواي المقترح")
                    }
                }
            } else {
                val correctLevels = resultsByLevel.filter { it.second }.map { it.first }
                val recommended = computeRecommendedLevel(resultsByLevel)

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CharacterAvatar(R.drawable.avatar_jad, "جاد", size = 78.dp)
                        Text("نتيجة تحديد المستوى", style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Verified, null, tint = JadEmerald)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${recommended.code} — ${recommended.titleAr}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Text(
                            text = "أجبت بشكل صحيح عن ${correctLevels.size} من ${resultsByLevel.size} مستويات.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                resultsByLevel.forEach { (lvl, ok) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (ok) JadEmerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("${lvl.code} • ${lvl.titleAr}", style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (ok) JadEmerald else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (ok) "متقَن" else "يحتاج مراجعة",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (ok) JadEmerald else MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { onApplyLevel(recommended) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("apply_recommended_level_button"),
                ) {
                    Text("اعتماد المستوى ${recommended.code} والانطلاق (+30 XP)")
                }
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text("العودة بدون تغيير")
                }
            }
        }
    }
}

private fun computeRecommendedLevel(results: List<Pair<CefrLevel, Boolean>>): CefrLevel {
    val map = results.toMap()
    val ordered = CefrLevel.entries
    // Highest level passed cleanly while keeping realistic progression
    val totalCorrect = results.count { it.second }
    if (totalCorrect == 0) return CefrLevel.A1
    if (totalCorrect == ordered.size) return CefrLevel.C2
    for (lvl in ordered) {
        if (map[lvl] == false) return lvl
    }
    return ordered[(totalCorrect - 1).coerceIn(0, ordered.lastIndex)]
}

private fun looksLatinOrGreek(text: String): Boolean {
    val arabicCount = text.count { it in '\u0600'..'\u06FF' }
    val targetCount = text.count { it in 'A'..'z' || it in '\u00C0'..'\u024F' || it in '\u0370'..'\u03FF' }
    return targetCount > arabicCount && targetCount >= 2
}
