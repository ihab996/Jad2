package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.SpeechController
import com.example.domain.model.CefrLevel
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.MistakeRecord
import com.example.domain.model.TutorId
import com.example.domain.model.TutorMode
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.LtrText
import com.example.ui.components.tutorAccent
import com.example.ui.components.tutorAvatarRes
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.viewmodel.TutorChatBubble
import com.example.viewmodel.TutorUiState

@Composable
fun TutorScreen(
    activeLanguage: LanguageDefinition,
    activeLevel: CefrLevel,
    selectedTutor: TutorId,
    selectedMode: TutorMode,
    pronunciationTarget: String?,
    messages: List<TutorChatBubble>,
    uiState: TutorUiState,
    listening: Boolean,
    speechController: SpeechController,
    weaknesses: List<MistakeRecord>,
    onSelectTutor: (TutorId) -> Unit,
    onSelectMode: (TutorMode) -> Unit,
    onSendMessage: (String, Boolean) -> Unit,
    onDismissError: () -> Unit,
    onSaveCorrection: (TutorChatBubble) -> Unit = {},
    onRetryLast: () -> Unit = {},
    onResetChat: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var voiceNotice by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val startListeningSafe = {
        speechController.startListening(
            localeTag = activeLanguage.localeTag,
            onResult = { spoken ->
                voiceNotice = null
                inputText = spoken
                onSendMessage(spoken, selectedMode == TutorMode.PRONUNCIATION || !pronunciationTarget.isNullOrBlank())
            },
            onError = { msg -> voiceNotice = msg },
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startListeningSafe()
        } else {
            voiceNotice = "يلزم منح صلاحية المايكروفون لتقييم النطق والمحادثة الصوتية."
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val accent = tutorAccent(selectedTutor)
    val quickPrompts = remember(selectedTutor, selectedMode, activeLanguage.code, activeLevel.code) {
        when (selectedMode) {
            TutorMode.GRAMMAR -> listOf(
                "صحّح لي هذه الجملة واشرح السبب",
                "اشرح لي أهم قاعدة لمستوى ${activeLevel.code}",
                "اختبرني بسؤال قواعد قصير",
            )
            TutorMode.PRONUNCIATION -> listOf(
                "اقترح جملة ${activeLevel.code} أتدرّب على نطقها",
                "ما أصعب صوت في ${activeLanguage.nameAr}؟",
                "أعطني تدريباً لتكرار الصوت",
            )
            TutorMode.LISTENING -> listOf(
                "اقرأ لي جملة طبيعية لمستوى ${activeLevel.code} لأفهمها",
                "اختبر فهمي السمعي بسؤال قصير",
                "أعطني عبارة يومية جديدة",
            )
            TutorMode.WEAKNESS_DRILL -> listOf(
                "ولّد تمريناً سريعاً يعالج أخطائي السابقة",
                "ذكّرني بأكثر خطأ أتكرر فيه",
                "اسألني سؤالاً تطبيقياً لتثبيت الصواب",
            )
            else -> if (selectedTutor == TutorId.IHAB) {
                listOf(
                    "اشرح لي أهم قاعدة لمستوى ${activeLevel.code} بالعربية",
                    "أعطني 5 مفردات عملية في ${activeLanguage.nameAr}",
                    "اختبرني بسؤال قواعد قصير",
                )
            } else {
                listOf(
                    "ابدأ معي حواراً يومياً قصيراً",
                    "اقترح جملة ${activeLevel.code} أتدرّب على نطقها",
                    "كيف أحسّن مخارج الحروف في ${activeLanguage.nameAr}؟",
                )
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Tutor Switcher & Role Banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = accent.copy(alpha = 0.08f),
            tonalElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TutorId.entries.forEach { tutor ->
                        val active = tutor == selectedTutor
                        val tAccent = tutorAccent(tutor)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectTutor(tutor) }
                                .testTag("tutor_switch_${tutor.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) tAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                if (active) 2.dp else 1.dp,
                                if (active) tAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CharacterAvatar(
                                    drawableRes = tutorAvatarRes(tutor),
                                    contentDescription = tutor.nameAr,
                                    size = 42.dp,
                                    borderColor = tAccent,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "${tutor.nameAr} (${tutor.nameEn})",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = if (tutor == TutorId.IHAB) "قواعد وتصحيح" else "نطق واستماع",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tAccent,
                                    )
                                }
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TutorMode.entries) { mode ->
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { onSelectMode(mode) },
                            label = { Text(mode.titleAr) },
                            modifier = Modifier.testTag("tutor_mode_${mode.key}"),
                        )
                    }
                }

                if (!pronunciationTarget.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("العبارة المستهدفة للنطق:", style = MaterialTheme.typography.labelSmall, color = accent)
                                LtrText(pronunciationTarget, style = MaterialTheme.typography.titleSmall)
                            }
                            IconButton(
                                onClick = { speechController.speak(pronunciationTarget, activeLanguage.localeTag, selectedTutor, true) },
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, "استماع بطيء", tint = accent)
                            }
                        }
                    }
                }

                // Multi-turn AI context memory indicator & reset action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ذاكرة محادثة ذكية (${activeLevel.code})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (messages.size > 1) {
                        TextButton(
                            onClick = onResetChat,
                            modifier = Modifier.testTag("tutor_reset_chat_button"),
                        ) {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("جلسة جديدة", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Conversation List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { bubble ->
                ChatBubbleItem(
                    bubble = bubble,
                    onSpeak = { txt -> speechController.speak(txt, activeLanguage.localeTag, bubble.tutorId, false) },
                    onUseSuggestion = { sug -> inputText = sug },
                    onSaveCorrection = { onSaveCorrection(bubble) },
                )
            }

            if (uiState is TutorUiState.Loading || uiState is TutorUiState.Streaming) {
                item {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${selectedTutor.nameAr} يجهّز الرد والشرح…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (uiState is TutorUiState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = uiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                TextButton(
                                    onClick = onRetryLast,
                                    modifier = Modifier.testTag("tutor_retry_button"),
                                ) {
                                    Text("إعادة المحاولة")
                                }
                                TextButton(onClick = onDismissError) {
                                    Text("إغلاق")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick-start prompt chips tailored to the active tutor & CEFR level
        if (uiState !is TutorUiState.Loading) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(quickPrompts) { prompt ->
                    AssistChip(
                        onClick = { onSendMessage(prompt, false) },
                        label = { Text(prompt, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }
        }

        if (!voiceNotice.isNullOrBlank()) {
            Text(
                text = voiceNotice.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
        }

        // Composer Row with Mic STT + Send
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (listening) MaterialTheme.colorScheme.error else accent.copy(alpha = 0.14f),
                    modifier = Modifier.testTag("tutor_mic_button"),
                ) {
                    IconButton(
                        onClick = {
                            if (listening) {
                                speechController.stopListening()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) startListeningSafe()
                                else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                    ) {
                        Icon(
                            imageVector = if (listening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (listening) "إيقاف الاستماع" else "تحدّث بالمايكروفون",
                            tint = if (listening) MaterialTheme.colorScheme.onError else accent,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = if (selectedTutor == TutorId.IHAB) {
                                "اكتب جملة للتصحيح أو اسأل عن قاعدة…"
                            } else {
                                "تحدّث أو اكتب ردك باللغة ${activeLanguage.nameAr}…"
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tutor_input_field"),
                )

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    shape = CircleShape,
                    color = accent,
                    modifier = Modifier.testTag("tutor_send_button"),
                ) {
                    IconButton(
                        enabled = inputText.isNotBlank() && uiState !is TutorUiState.Loading,
                        onClick = {
                            val toSend = inputText
                            inputText = ""
                            onSendMessage(toSend, false)
                        },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "إرسال",
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    bubble: TutorChatBubble,
    onSpeak: (String) -> Unit,
    onUseSuggestion: (String) -> Unit,
    onSaveCorrection: () -> Unit,
) {
    val isUser = bubble.sender == "user"
    val accent = tutorAccent(bubble.tutorId)
    val bubbleShape = if (isUser) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
    } else {
        RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.Start else Arrangement.End,
        verticalAlignment = Alignment.Top,
    ) {
        if (!isUser) {
            CharacterAvatar(
                drawableRes = tutorAvatarRes(bubble.tutorId),
                contentDescription = bubble.tutorId.nameAr,
                size = 36.dp,
                borderColor = accent,
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (!isUser) {
                Text(
                    text = "${bubble.tutorId.nameAr} • ${bubble.tutorId.nameEn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            Surface(
                shape = bubbleShape,
                color = if (isUser) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                tonalElevation = if (isUser) 0.dp else 1.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else accent.copy(alpha = 0.35f),
                ),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isMostlyTargetText(bubble.text)) {
                            LtrText(
                                text = bubble.text,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        } else {
                            Text(
                                text = bubble.text,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                        if (!isUser) {
                            IconButton(onClick = { onSpeak(bubble.text) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "استماع بصوت ${bubble.tutorId.nameAr}",
                                    tint = accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    if (!bubble.arabicExplanation.isNullOrBlank()) {
                        Text(
                            text = bubble.arabicExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (bubble.pronunciationScore != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = JadGold.copy(alpha = 0.18f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.GraphicEq, null, tint = JadEmerald, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "تقييم النطق: ${bubble.pronunciationScore}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    if (!bubble.correctedText.isNullOrBlank() || !bubble.errorReasonAr.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = JadEmerald.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.3f)),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.AutoFixHigh, null, tint = JadEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("التصحيح", style = MaterialTheme.typography.labelLarge, color = JadEmerald)
                                }
                                if (!bubble.correctedText.isNullOrBlank()) {
                                    LtrText(bubble.correctedText, style = MaterialTheme.typography.bodyMedium, color = JadEmerald)
                                }
                                if (!bubble.errorReasonAr.isNullOrBlank()) {
                                    Text(bubble.errorReasonAr, style = MaterialTheme.typography.bodySmall)
                                }
                                if (!bubble.correctedText.isNullOrBlank()) {
                                    TextButton(
                                        onClick = onSaveCorrection,
                                        enabled = !bubble.savedToMistakes,
                                        modifier = Modifier.testTag("save_correction_${bubble.id}"),
                                    ) {
                                        Icon(
                                            imageVector = if (bubble.savedToMistakes) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkAdd,
                                            contentDescription = null,
                                            tint = JadEmerald,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (bubble.savedToMistakes) "تم الحفظ في أخطائي" else "حفظ في بنك الأخطاء",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = JadEmerald,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!bubble.suggestion.isNullOrBlank()) {
                        TextButton(onClick = { onUseSuggestion(bubble.suggestion) }) {
                            LtrText("جرّب: ${bubble.suggestion}", style = MaterialTheme.typography.labelSmall, color = accent)
                        }
                    }
                }
            }
        }
    }
}

private fun isMostlyTargetText(text: String): Boolean {
    val arabicCount = text.count { it in '\u0600'..'\u06FF' }
    val targetCount = text.count { it in 'A'..'z' || it in '\u00C0'..'\u024F' || it in '\u0370'..'\u03FF' }
    return targetCount > arabicCount && targetCount >= 2
}
