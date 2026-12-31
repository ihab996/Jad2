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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import com.example.R
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.LanguageSkill
import com.example.domain.model.Lesson
import com.example.domain.model.QuizQuestion
import com.example.domain.model.TutorId
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose

@Composable
fun LessonQuizScreen(
    lesson: Lesson,
    language: LanguageDefinition,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onPracticePronunciationWithWeam: (String) -> Unit,
    onMistake: (skill: LanguageSkill, prompt: String, wrong: String, right: String, reasonAr: String) -> Unit,
    onFinishLesson: (quizPassed: Boolean) -> Unit,
    onQuizCompleted: (correct: Int, total: Int) -> Unit = { _, _ -> },
    favoriteKeys: Set<String> = emptySet(),
    onToggleFavorite: (term: String, arabicMeaning: String, phoneticHint: String, exampleSentence: String, exampleArabic: String) -> Unit = { _, _, _, _, _ -> },
    onAskIhabAfterLesson: (String) -> Unit = {},
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var inQuiz by remember { mutableStateOf(lesson.isUnitExam) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var answered by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var showListeningTranscript by remember { mutableStateOf(false) }
    var bulkSavedMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "رجوع",
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (lesson.isUnitExam) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = JadGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = lesson.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • ${lesson.skill.titleAr} • +${lesson.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (inQuiz && !finished && lesson.quiz.isNotEmpty()) {
            LinearProgressIndicator(
                progress = { (currentIndex + 1f) / lesson.quiz.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = if (lesson.isUnitExam) JadGold else JadEmerald,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!inQuiz) {
                // Lesson Body
                Text(
                    text = lesson.summaryAr,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Ihab Grammar Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = JadEmerald.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CharacterAvatar(R.drawable.avatar_ihab, "إيهاب", size = 40.dp, borderColor = JadEmerald)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "شرح إيهاب وتوجيه الدرس",
                                style = MaterialTheme.typography.titleSmall,
                                color = JadEmerald,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(lesson.grammarExplanationAr, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // Cultural Tip / Common Mistake Card
                if (lesson.culturalTipAr.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = JadGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, JadGold.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = JadGold,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lesson.culturalTipAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                // Dedicated Listening Comprehension Card with Transcript Toggle
                if (lesson.listeningPhrase.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تدريب الاستماع مع وئام",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            Text(
                                text = "استمع للجملة أولاً وحاول فهم معناها قبل إظهار النص المكتوب:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (showListeningTranscript) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    LtrText(
                                        text = lesson.listeningPhrase,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onSpeak(lesson.listeningPhrase, TutorId.WEAM, false) },
                                    modifier = Modifier.testTag("play_listening_normal"),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("استمع")
                                }
                                OutlinedButton(
                                    onClick = { onSpeak(lesson.listeningPhrase, TutorId.WEAM, true) },
                                    modifier = Modifier.testTag("play_listening_slow"),
                                ) {
                                    Text("ببطء")
                                }
                                OutlinedButton(
                                    onClick = { showListeningTranscript = !showListeningTranscript },
                                    modifier = Modifier.testTag("toggle_listening_transcript"),
                                ) {
                                    Icon(
                                        imageVector = if (showListeningTranscript) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (showListeningTranscript) "إخفاء" else "النص")
                                }
                            }
                        }
                    }
                }

                // Vocabulary cards with audio + example sentences
                if (lesson.vocabulary.isNotEmpty()) {
                    Text("المفردات والأمثلة التطبيقية", style = MaterialTheme.typography.titleMedium)
                    lesson.vocabulary.forEach { vocab ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        LtrText(
                                            text = vocab.term,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(vocab.arabicMeaning, style = MaterialTheme.typography.bodyMedium)
                                        if (vocab.phoneticHint.isNotBlank()) {
                                            Text(
                                                text = "النطق التقريبي: ${vocab.phoneticHint}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    val isSaved = favoriteKeys.contains(vocab.term.trim().lowercase())
                                    IconButton(
                                        onClick = {
                                            onToggleFavorite(
                                                vocab.term,
                                                vocab.arabicMeaning,
                                                vocab.phoneticHint,
                                                vocab.exampleSentence,
                                                vocab.exampleArabic,
                                            )
                                        },
                                        modifier = Modifier.testTag("fav_vocab_${vocab.term.take(8)}"),
                                    ) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = if (isSaved) "إزالة من المفضلة" else "حفظ في المفضلة",
                                            tint = if (isSaved) WeamRose else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = { onSpeak(vocab.term, TutorId.IHAB, false) },
                                        modifier = Modifier.testTag("speak_vocab_${vocab.term.take(8)}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "استمع للكلمة",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                if (vocab.exampleSentence.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            LtrText(
                                                text = vocab.exampleSentence,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            if (vocab.exampleArabic.isNotBlank()) {
                                                Text(
                                                    text = vocab.exampleArabic,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { onSpeak(vocab.exampleSentence, TutorId.WEAM, false) },
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "استمع للمثال",
                                                tint = WeamRose,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Weam Pronunciation Coach Card
                if (lesson.pronunciationTarget.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = WeamRose.copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, WeamRose.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CharacterAvatar(R.drawable.avatar_weam, "وئام", size = 40.dp, borderColor = WeamRose)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("تدريب النطق مع وئام", style = MaterialTheme.typography.titleSmall, color = WeamRose)
                            }
                            LtrText(
                                text = lesson.pronunciationTarget,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(lesson.pronunciationTipAr, style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onSpeak(lesson.pronunciationTarget, TutorId.WEAM, true) },
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ببطء")
                                }
                                Button(
                                    onClick = { onPracticePronunciationWithWeam(lesson.pronunciationTarget) },
                                    colors = ButtonDefaults.buttonColors(containerColor = WeamRose),
                                ) {
                                    Icon(Icons.Rounded.Mic, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("اختبر نطقي")
                                }
                            }
                        }
                    }
                }

                // Dialogue lines
                if (lesson.dialogueLines.isNotEmpty()) {
                    Text("حوار تطبيقي", style = MaterialTheme.typography.titleMedium)
                    lesson.dialogueLines.forEachIndexed { idx, (target, ar) ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (idx % 2 == 0) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    LtrText(target, style = MaterialTheme.typography.bodyLarge)
                                    Text(ar, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                val isLineSaved = favoriteKeys.contains(target.trim().lowercase())
                                IconButton(
                                    onClick = { onToggleFavorite(target, ar, "", "", "") },
                                ) {
                                    Icon(
                                        imageVector = if (isLineSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = if (isLineSaved) "إزالة الجملة من المفضلة" else "حفظ الجملة في المفضلة",
                                        tint = if (isLineSaved) WeamRose else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(onClick = { onSpeak(target, if (idx % 2 == 0) TutorId.IHAB else TutorId.WEAM, false) }) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                        "استماع",
                                        tint = if (idx % 2 == 0) JadEmerald else WeamRose,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (lesson.quiz.isEmpty()) {
                            onFinishLesson(true)
                            onBack()
                        } else {
                            inQuiz = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("start_lesson_quiz_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        if (lesson.quiz.isEmpty()) {
                            "إتمام الدرس (+${lesson.xpReward} XP)"
                        } else {
                            "ابدأ اختبار الدرس (${lesson.quiz.size} أسئلة)"
                        },
                    )
                }
            } else if (!finished) {
                val question: QuizQuestion = lesson.quiz[currentIndex]
                Text(
                    text = if (lesson.isUnitExam) {
                        "اختبار الوحدة • سؤال ${currentIndex + 1} من ${lesson.quiz.size} • ${question.skill.titleAr}"
                    } else {
                        "سؤال ${currentIndex + 1} من ${lesson.quiz.size} • ${question.skill.titleAr}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (lesson.isUnitExam) JadGold else MaterialTheme.colorScheme.primary,
                )
                Text(question.promptAr, style = MaterialTheme.typography.titleLarge)
                if (!question.targetPhrase.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            LtrText(
                                text = question.targetPhrase,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { onSpeak(question.targetPhrase, TutorId.WEAM, false) }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, "استماع للسؤال")
                            }
                        }
                    }
                }

                question.options.forEachIndexed { idx, opt ->
                    val isSelected = selectedOption == idx
                    val isCorrect = idx == question.correctIndex
                    val borderColor = when {
                        !answered && isSelected -> MaterialTheme.colorScheme.primary
                        answered && isCorrect -> JadEmerald
                        answered && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    }
                    val bgColor = when {
                        answered && isCorrect -> JadEmerald.copy(alpha = 0.14f)
                        answered && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (isSelected || (answered && isCorrect)) 2.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !answered) { selectedOption = idx }
                            .testTag("quiz_option_$idx"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isTargetScript(opt)) {
                                LtrText(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                )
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
                        Text(
                            text = question.explanationAr,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!answered) {
                    Button(
                        onClick = {
                            val choice = selectedOption ?: return@Button
                            answered = true
                            if (choice == question.correctIndex) {
                                correctCount += 1
                            } else {
                                onMistake(
                                    question.skill,
                                    question.targetPhrase ?: question.promptAr,
                                    question.options.getOrNull(choice).orEmpty(),
                                    question.options.getOrNull(question.correctIndex).orEmpty(),
                                    question.explanationAr,
                                )
                            }
                        },
                        enabled = selectedOption != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("quiz_check_button"),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text("تحقّق من الإجابة")
                    }
                } else {
                    Button(
                        onClick = {
                            if (currentIndex + 1 < lesson.quiz.size) {
                                currentIndex += 1
                                selectedOption = null
                                answered = false
                            } else {
                                finished = true
                                val passed = correctCount >= (lesson.quiz.size + 1) / 2
                                onQuizCompleted(correctCount, lesson.quiz.size)
                                onFinishLesson(passed)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("quiz_next_button"),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(if (currentIndex + 1 < lesson.quiz.size) "السؤال التالي" else "عرض النتيجة")
                    }
                }
            } else {
                // Result Summary
                val passed = correctCount >= (lesson.quiz.size + 1) / 2
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (passed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CharacterAvatar(R.drawable.avatar_jad, "جاد", size = 84.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (passed) {
                                if (lesson.isUnitExam) "مبروك اجتياز اختبار الوحدة!" else "أحسنت يا بطل!"
                            } else {
                                "محاولة جيّدة — راجع وحاول مجدداً"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val pct = if (lesson.quiz.isNotEmpty()) (correctCount * 100) / lesson.quiz.size else 100
                        Text(
                            text = "نتيجتك: $correctCount من ${lesson.quiz.size} ($pct%)",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        )
                        Text(
                            text = "+${lesson.xpReward} XP • +${lesson.coinsReward} عملة",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        if (!passed) {
                            OutlinedButton(
                                onClick = {
                                    currentIndex = 0
                                    selectedOption = null
                                    answered = false
                                    correctCount = 0
                                    finished = false
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("retry_quiz_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إعادة الاختبار")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        if (lesson.vocabulary.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    var newlySaved = 0
                                    lesson.vocabulary.forEach { v ->
                                        if (!favoriteKeys.contains(v.term.trim().lowercase())) {
                                            onToggleFavorite(v.term, v.arabicMeaning, v.phoneticHint, v.exampleSentence, v.exampleArabic)
                                            newlySaved++
                                        }
                                    }
                                    bulkSavedMessage = if (newlySaved > 0) {
                                        "تم حفظ $newlySaved مفردة جديدة في المفضلة!"
                                    } else {
                                        "جميع مفردات الدرس محفوظة مسبقاً في المفضلة"
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("save_all_lesson_vocab_button"),
                            ) {
                                Icon(Icons.Rounded.Favorite, null, tint = WeamRose, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("احفظ كل مفردات الدرس في المفضلة", color = WeamRose)
                            }
                            if (bulkSavedMessage != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = bulkSavedMessage.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = JadEmerald,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        OutlinedButton(
                            onClick = {
                                onAskIhabAfterLesson("أنهيت درس «${lesson.titleAr}» بنتيجة $pct%. أعطني ملخصاً ذكياً وتمريناً إضافياً قصيراً لتثبيت ما تعلّمته.")
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("ask_ihab_after_lesson_button"),
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = JadEmerald, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ناقش الدرس مع إيهاب بالذكاء الاصطناعي", color = JadEmerald)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text("العودة إلى المسار التعليمي")
                        }
                    }
                }
            }
        }
    }
}

private fun isTargetScript(text: String): Boolean {
    val arabicCount = text.count { it in '\u0600'..'\u06FF' }
    val latinGreekCount = text.count { it in 'A'..'z' || it in '\u00C0'..'\u024F' || it in '\u0370'..'\u03FF' }
    return latinGreekCount > arabicCount && latinGreekCount >= 2
}
