package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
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
import com.example.ui.theme.WeamRose
import kotlinx.coroutines.delay

private data class MatchPair(
    val id: String,
    val target: String,
    val arabic: String,
)

@Composable
fun MatchingGameCard(
    language: LanguageDefinition,
    onSpeak: (String, TutorId) -> Unit,
    onWin: (LanguageSkill, Int, Int) -> Unit,
) {
    val pool = remember(language.code) {
        CurriculumUnitsData.allDictionaryEntries(language.code)
            .map { MatchPair(it.vocab.term, it.vocab.term, it.vocab.arabicMeaning) }
            .distinctBy { it.target.lowercase() }
    }

    if (pool.size < 4) {
        EmptyHintCard(
            title = "لعبة مطابقة الأزواج",
            subtitle = "لا توجد مفردات كافية لهذه اللغة حالياً.",
            icon = Icons.Rounded.GridView,
        )
        return
    }

    var roundSeed by remember(language.code) { mutableIntStateOf(0) }
    val pairs = remember(language.code, roundSeed) {
        pool.shuffled().take(5)
    }
    val shuffledRight = remember(pairs) { pairs.shuffled() }

    var selectedLeft by remember(pairs) { mutableStateOf<String?>(null) }
    var selectedRight by remember(pairs) { mutableStateOf<String?>(null) }
    var matchedIds by remember(pairs) { mutableStateOf(emptySet<String>()) }
    var wrongFlash by remember(pairs) { mutableStateOf(false) }
    var attempts by remember(pairs) { mutableIntStateOf(0) }
    var awarded by remember(pairs) { mutableStateOf(false) }

    LaunchedEffect(selectedLeft, selectedRight) {
        val left = selectedLeft
        val right = selectedRight
        if (left != null && right != null) {
            attempts += 1
            if (left == right) {
                matchedIds = matchedIds + left
                selectedLeft = null
                selectedRight = null
                if (matchedIds.size == pairs.size && !awarded) {
                    awarded = true
                    val bonus = (pairs.size * 6 + if (attempts <= pairs.size + 1) 15 else 0)
                    onWin(LanguageSkill.VOCABULARY, bonus, bonus / 2)
                }
            } else {
                wrongFlash = true
                delay(420L)
                wrongFlash = false
                selectedLeft = null
                selectedRight = null
            }
        }
    }

    val allMatched = matchedIds.size == pairs.size

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.35f)),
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
                    Icon(Icons.Rounded.GridView, contentDescription = null, tint = JadEmerald)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مطابقة الأزواج", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    text = "${matchedIds.size}/${pairs.size} • محاولات: $attempts",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LinearProgressIndicator(
                progress = { matchedIds.size / pairs.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = JadEmerald,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            )

            Text(
                text = "اختر كل عبارة من ${language.nameAr} ثم اضغط معناها الصحيح بالعربية:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pairs.forEach { item ->
                        val isMatched = matchedIds.contains(item.id)
                        val isSelected = selectedLeft == item.id
                        val bg by animateColorAsState(
                            targetValue = when {
                                isMatched -> JadEmerald.copy(alpha = 0.14f)
                                wrongFlash && isSelected -> MaterialTheme.colorScheme.errorContainer
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            label = "matchLeftBg",
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .alpha(if (isMatched) 0.55f else 1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isMatched && !wrongFlash) {
                                    onSpeak(item.target, TutorId.WEAM)
                                    selectedLeft = if (isSelected) null else item.id
                                }
                                .testTag("match_left_${item.id.take(8)}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                LtrText(
                                    text = item.target,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isMatched) JadEmerald else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    shuffledRight.forEach { item ->
                        val isMatched = matchedIds.contains(item.id)
                        val isSelected = selectedRight == item.id
                        val bg by animateColorAsState(
                            targetValue = when {
                                isMatched -> JadEmerald.copy(alpha = 0.14f)
                                wrongFlash && isSelected -> MaterialTheme.colorScheme.errorContainer
                                isSelected -> JadGold.copy(alpha = 0.25f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            label = "matchRightBg",
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = if (isSelected) BorderStroke(2.dp, JadGold) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .alpha(if (isMatched) 0.55f else 1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isMatched && !wrongFlash) {
                                    selectedRight = if (isSelected) null else item.id
                                }
                                .testTag("match_right_${item.id.take(8)}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = item.arabic,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = if (isMatched) JadEmerald else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            if (allMatched) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = JadEmerald.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = JadEmerald)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ممتاز! طابقتَ جميع الأزواج في $attempts محاولات",
                                style = MaterialTheme.typography.titleSmall,
                                color = JadEmerald,
                            )
                        }
                        Button(
                            onClick = { roundSeed += 1 },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مجموعة كلمات جديدة")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioDictationCard(
    language: LanguageDefinition,
    onSpeakSlow: (String, TutorId, Boolean) -> Unit,
    onWin: (LanguageSkill, Int, Int) -> Unit,
) {
    val challenges = remember(language.code) {
        CurriculumUnitsData.buildSentenceChallenges(language.code)
    }

    if (challenges.isEmpty()) {
        EmptyHintCard(
            title = "تدريب الإملاء الصوتي",
            subtitle = "لا توجد جمل صوتية جاهزة لهذه اللغة بعد.",
            icon = Icons.Rounded.Headphones,
        )
        return
    }

    var idx by remember(language.code) { mutableIntStateOf(0) }
    val current = challenges[idx % challenges.size]
    var typed by remember(idx, language.code) { mutableStateOf("") }
    var checked by remember(idx, language.code) { mutableStateOf(false) }
    var accuracy by remember(idx, language.code) { mutableIntStateOf(0) }
    var showHint by remember(idx, language.code) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, WeamRose.copy(alpha = 0.35f)),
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
                    Icon(Icons.Rounded.Spellcheck, contentDescription = null, tint = WeamRose)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("الإملاء الصوتي مع وئام", style = MaterialTheme.typography.titleLarge)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = current.level.code,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = "استمع للجملة جيّداً ثم اكتب ما سمعته بـ ${language.nameAr} لتختبر استماعك وإملاءك معاً.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onSpeakSlow(current.sentence, TutorId.WEAM, false) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dictation_play_normal"),
                    colors = ButtonDefaults.buttonColors(containerColor = WeamRose),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("استمع")
                }
                OutlinedButton(
                    onClick = { onSpeakSlow(current.sentence, TutorId.WEAM, true) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dictation_play_slow"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("ببطء")
                }
            }

            if (showHint) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = JadGold.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "تلميح المعنى: ${current.arabicTranslation}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = typed,
                    onValueChange = { if (!checked) typed = it },
                    label = { Text("اكتب الجملة التي سمعتها") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("dictation_input"),
                    shape = RoundedCornerShape(14.dp),
                )
            }

            if (!checked) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showHint = !showHint },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(if (showHint) "إخفاء المعنى" else "أظهر المعنى")
                    }
                    Button(
                        onClick = {
                            val score = computeDictationAccuracy(current.sentence, typed)
                            accuracy = score
                            checked = true
                            if (score >= 70) {
                                val xp = if (score >= 95) 25 else 15
                                onWin(LanguageSkill.LISTENING, xp, xp / 2)
                            }
                        },
                        enabled = typed.isNotBlank(),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("dictation_check_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("تحقّق من الإملاء")
                    }
                }
            } else {
                val passed = accuracy >= 70
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (passed) JadEmerald.copy(alpha = 0.12f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, if (passed) JadEmerald else MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (passed) "رائع! دقة إملائك $accuracy% 🎉" else "محاولة طيبة! دقة إملائك $accuracy%",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (passed) JadEmerald else MaterialTheme.colorScheme.error,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        Text("الجملة الصحيحة:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        LtrText(current.sentence, style = MaterialTheme.typography.bodyLarge, color = JadEmerald)
                        Text(current.arabicTranslation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Button(
                    onClick = { idx += 1 },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("dictation_next_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("الجملة التالية")
                }
            }
        }
    }
}

private fun normalizeWords(text: String): List<String> =
    text.lowercase()
        .replace(Regex("[.,!?;:¿¡\"'()—\\-]+"), " ")
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }

private fun computeDictationAccuracy(expected: String, actual: String): Int {
    val exp = normalizeWords(expected)
    val act = normalizeWords(actual)
    if (exp.isEmpty()) return 0
    val remaining = act.toMutableList()
    var matched = 0
    exp.forEach { w ->
        val pos = remaining.indexOf(w)
        if (pos >= 0) {
            matched += 1
            remaining.removeAt(pos)
        }
    }
    return ((matched.toFloat() / exp.size.toFloat()) * 100f).toInt().coerceIn(0, 100)
}
