package com.example.ui.screens

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AiGradedStory
import com.example.core.friendlyFirebaseAiError
import com.example.data.AiTutorService
import com.example.data.AiWritingFeedback
import com.example.domain.model.CefrLevel
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.LanguageSkill
import com.example.domain.model.TutorId
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.LtrText
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.WeamRose
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch

private const val STUDIO_TAG = "AiStudioScreen"

private enum class StudioTab(val titleAr: String) {
    STORY("قصص القراءة الذكية"),
    WRITING("مصحّح الكتابة"),
}

private val storyThemes = listOf(
    "رحلة ومغامرة في مدينة جديدة",
    "يوم عمل ناجح ومقابلة مشوّقة",
    "مقهى دافئ ولقاء مع صديق قديم",
    "اكتشاف ثقافي وتاريخي ممتع",
    "تحقيق حلم شخصي وتحدٍ جديد",
)

private fun writingPromptsFor(level: CefrLevel): List<String> = when (level) {
    CefrLevel.A1 -> listOf(
        "عرّف بنفسك ومدينتك وهوايتك المفضلة",
        "اكتب عمّا تتناوله في الإفطار والغداء",
        "صف يومك من الصباح إلى المساء",
    )
    CefrLevel.A2 -> listOf(
        "احكِ عن رحلة قصيرة أو نهاية أسبوع جميلة",
        "اكتب رسالة لصديق تدعوه لزيارة مدينتك",
        "صف خطتك لتعلّم اللغة خلال الأشهر القادمة",
    )
    CefrLevel.B1 -> listOf(
        "ما رأيك في العمل عن بُعد مقارنة بالمكتب؟",
        "احكِ موقفاً تعلّمت منه درساً مهماً في حياتك",
        "اكتب بريداً إلكترونياً للتقديم على دورة أو وظيفة",
    )
    else -> listOf(
        "ناقش أثر الذكاء الاصطناعي على التعليم وسوق العمل",
        "اكتب مقالاً قصيراً عن التوازن بين التكنولوجيا والحياة",
        "اعرض خطة مهنية مقنعة لمشروع جديد أمام فريقك",
    )
}

@Composable
fun AiStudioScreen(
    language: LanguageDefinition,
    level: CefrLevel,
    aiTutorService: AiTutorService,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onEarnXp: (LanguageSkill, Int, Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableStateOf(StudioTab.STORY) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("ai_studio_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("استوديو الذكاء الاصطناعي", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${language.flagEmoji} ${language.nameAr} • مستوى ${level.code} — ${level.titleAr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StudioTab.entries.forEach { tab ->
                FilterChip(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    label = { Text(tab.titleAr) },
                    modifier = Modifier.testTag("studio_tab_${tab.name.lowercase()}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (activeTab == StudioTab.STORY) {
            StoryStudioContent(
                language = language,
                level = level,
                aiTutorService = aiTutorService,
                onSpeak = onSpeak,
                onEarnXp = onEarnXp,
            )
        } else {
            WritingCoachContent(
                language = language,
                level = level,
                aiTutorService = aiTutorService,
                onSpeak = onSpeak,
                onEarnXp = onEarnXp,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryStudioContent(
    language: LanguageDefinition,
    level: CefrLevel,
    aiTutorService: AiTutorService,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onEarnXp: (LanguageSkill, Int, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var selectedTheme by remember { mutableStateOf(storyThemes.first()) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var story by remember { mutableStateOf<AiGradedStory?>(null) }
    var showTranslations by remember { mutableStateOf(true) }
    val selectedAnswers = remember(story) { mutableStateMapOf<Int, Int>() }
    var quizAwarded by remember(story) { mutableStateOf(false) }

    fun generate() {
        scope.launch {
            loading = true
            errorMsg = null
            try {
                story = aiTutorService.generateMiniStory(language, level, selectedTheme)
            } catch (e: TimeoutCancellationException) {
                Log.e(STUDIO_TAG, "Story generation timed out", e)
                errorMsg = "استغرق تأليف القصة وقتاً أطول من المعتاد. حاول مرة أخرى."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(STUDIO_TAG, "Story generation failed", e)
                errorMsg = friendlyFirebaseAiError(e, "تعذّر تأليف القصة الآن.")
            } finally {
                loading = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoStories, null, tint = JadEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("اختر موضوع القصة", style = MaterialTheme.typography.titleMedium)
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        storyThemes.forEach { theme ->
                            FilterChip(
                                selected = selectedTheme == theme,
                                onClick = { selectedTheme = theme },
                                label = { Text(theme, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    Button(
                        onClick = { generate() },
                        enabled = !loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("generate_story_button"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جارٍ تأليف قصتك بالذكاء الاصطناعي…")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ألّف قصة جديدة لمستوى ${level.code}")
                        }
                    }
                }
            }
        }

        if (!errorMsg.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        val currentStory = story
        if (currentStory != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = JadEmerald.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                LtrText(currentStory.titleTarget, style = MaterialTheme.typography.titleLarge, color = JadEmerald)
                                Text(currentStory.titleAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = { showTranslations = !showTranslations }) {
                                Icon(Icons.Rounded.Translate, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (showTranslations) "إخفاء الترجمة" else "الترجمة")
                            }
                        }

                        currentStory.paragraphs.forEachIndexed { idx, para ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        LtrText(
                                            text = para.targetText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(onClick = { onSpeak(para.targetText, TutorId.WEAM, false) }) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "استمع للفقرة ${idx + 1}",
                                                tint = WeamRose,
                                            )
                                        }
                                    }
                                    if (showTranslations && para.arabicTranslation.isNotBlank()) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
                                        Text(
                                            text = para.arabicTranslation,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (currentStory.keyVocab.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("مفردات القصة الرئيسية", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            currentStory.keyVocab.forEach { v ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column {
                                            LtrText(v.term, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                            Text(v.arabicMeaning, style = MaterialTheme.typography.labelSmall)
                                        }
                                        IconButton(onClick = { onSpeak(v.term, TutorId.IHAB, true) }) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, "نطق الكلمة", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (currentStory.quiz.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("اختبر فهمك للقصة", style = MaterialTheme.typography.titleMedium)
                        currentStory.quiz.forEachIndexed { qIdx, q ->
                            val picked = selectedAnswers[qIdx]
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(q.promptAr, style = MaterialTheme.typography.titleSmall)
                                    q.options.forEachIndexed { oIdx, opt ->
                                        val isPicked = picked == oIdx
                                        val isRight = oIdx == q.correctIndex
                                        val borderColor = when {
                                            picked == null -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                            isRight -> JadEmerald
                                            isPicked -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (picked == null) {
                                                    selectedAnswers[qIdx] = oIdx
                                                    if (selectedAnswers.size == currentStory.quiz.size && !quizAwarded) {
                                                        quizAwarded = true
                                                        val correct = currentStory.quiz.indices.count { i ->
                                                            selectedAnswers[i] == currentStory.quiz[i].correctIndex
                                                        }
                                                        val xp = 20 + correct * 15
                                                        onEarnXp(LanguageSkill.READING, xp, xp / 2)
                                                    }
                                                }
                                            },
                                            border = BorderStroke(if (isPicked || (picked != null && isRight)) 2.dp else 1.dp, borderColor),
                                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                            shape = RoundedCornerShape(12.dp),
                                        ) {
                                            Text(opt, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                    if (picked != null) {
                                        Text(
                                            text = q.explanationAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (picked == q.correctIndex) JadEmerald else MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WritingCoachContent(
    language: LanguageDefinition,
    level: CefrLevel,
    aiTutorService: AiTutorService,
    onSpeak: (String, TutorId, Boolean) -> Unit,
    onEarnXp: (LanguageSkill, Int, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val prompts = remember(level) { writingPromptsFor(level) }
    var selectedPrompt by remember(level) { mutableStateOf(prompts.first()) }
    var draft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<AiWritingFeedback?>(null) }
    var rewardedCount by remember { mutableIntStateOf(0) }

    val wordCount = draft.trim().split(Regex("\\s+")).count { it.isNotBlank() }

    fun submit() {
        if (draft.trim().length < 5) return
        scope.launch {
            loading = true
            errorMsg = null
            try {
                val res = aiTutorService.reviewWritingSubmission(language, level, selectedPrompt, draft.trim())
                feedback = res
                rewardedCount += 1
                val xp = if (res.overallScore >= 80) 40 else 25
                onEarnXp(LanguageSkill.WRITING, xp, xp / 2)
            } catch (e: TimeoutCancellationException) {
                Log.e(STUDIO_TAG, "Writing review timed out", e)
                errorMsg = "استغرق تحليل النص وقتاً أطول من المعتاد. حاول مرة أخرى."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(STUDIO_TAG, "Writing review failed", e)
                errorMsg = friendlyFirebaseAiError(e, "تعذّر تقييم الكتابة حالياً.")
            } finally {
                loading = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CharacterAvatar(R.drawable.avatar_ihab, "إيهاب", size = 38.dp, borderColor = JadEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("مصحّح الكتابة مع إيهاب", style = MaterialTheme.typography.titleMedium)
                            Text("اكتب فقرة قصيرة وسيصححها إيهاب ويشرح لك الأخطاء", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        prompts.forEach { p ->
                            FilterChip(
                                selected = selectedPrompt == p,
                                onClick = { selectedPrompt = p },
                                label = { Text(p, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Write a short paragraph in ${language.nativeName}…") },
                            minLines = 4,
                            maxLines = 8,
                            modifier = Modifier.fillMaxWidth().testTag("writing_studio_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "عدد الكلمات: $wordCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (draft.isNotEmpty()) {
                            TextButton(onClick = { draft = ""; feedback = null }) {
                                Text("مسح")
                            }
                        }
                    }

                    Button(
                        onClick = { submit() },
                        enabled = draft.trim().length >= 5 && !loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("submit_writing_review_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = JadEmerald),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إيهاب يراجع كتابتك…")
                        } else {
                            Icon(Icons.Rounded.EditNote, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("صحّح كتابتي الآن")
                        }
                    }
                }
            }
        }

        if (!errorMsg.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        val result = feedback
        if (result != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = JadEmerald.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (result.overallScore >= 75) JadEmerald else JadGold,
                                    modifier = Modifier.size(56.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${result.overallScore}%",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("تقييم إيهاب", style = MaterialTheme.typography.titleMedium)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = JadGold.copy(alpha = 0.22f),
                                    ) {
                                        Text(
                                            text = "المستوى التقديري: ${result.estimatedCefr}",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                            Icon(Icons.Rounded.CheckCircle, null, tint = JadEmerald)
                        }

                        Text(result.arabicFeedback, style = MaterialTheme.typography.bodyMedium)

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("النسخة المحسّنة:", style = MaterialTheme.typography.labelSmall, color = JadEmerald)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LtrText(result.correctedText, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                                }
                                IconButton(onClick = { onSpeak(result.correctedText, TutorId.IHAB, false) }) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, "استمع للنسخة المحسّنة", tint = JadEmerald)
                                }
                            }
                        }

                        if (result.highlights.isNotEmpty()) {
                            Text("أبرز التصحيحات:", style = MaterialTheme.typography.titleSmall)
                            result.highlights.forEach { h ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (h.original.isNotBlank()) {
                                            LtrText(h.original, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                        }
                                        if (h.improved.isNotBlank()) {
                                            LtrText(h.improved, style = MaterialTheme.typography.bodyMedium, color = JadEmerald)
                                        }
                                        if (h.reasonAr.isNotBlank()) {
                                            Text(h.reasonAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
