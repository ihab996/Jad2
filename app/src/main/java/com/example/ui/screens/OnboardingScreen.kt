package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.domain.model.CefrLevel
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.TutorId
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.tutorAccent
import com.example.ui.components.tutorAvatarRes
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    languages: List<LanguageDefinition>,
    onComplete: (
        displayName: String,
        languageCode: String,
        startLevel: CefrLevel,
        preferredTutor: TutorId,
        dailyGoalMinutes: Int,
    ) -> Unit,
) {
    val defaultName = remember { Firebase.auth.currentUser?.displayName.orEmpty().ifBlank { "صديق جاد" } }
    var displayName by remember { mutableStateOf(defaultName) }
    var selectedLang by remember { mutableStateOf(languages.firstOrNull()?.code ?: "en") }
    var selectedLevel by remember { mutableStateOf(CefrLevel.A1) }
    var selectedTutor by remember { mutableStateOf(TutorId.IHAB) }
    var dailyGoal by remember { mutableIntStateOf(15) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CharacterAvatar(
                    drawableRes = R.drawable.avatar_jad,
                    contentDescription = "الطفل جاد",
                    size = 64.dp,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "أهلاً بك في عالم جاد!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "جهّز خطتك الشخصية في ثوانٍ ويمكنك التغيير في أي وقت.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(60) },
                label = { Text("اسمك في التطبيق") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input"),
                shape = RoundedCornerShape(16.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("١. اختر لغتك الأولى", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    languages.forEach { lang ->
                        val active = lang.code == selectedLang
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (active) 2.dp else 1.dp,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedLang = lang.code }
                                .testTag("onboard_lang_${lang.code}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(lang.flagEmoji, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(lang.nameAr, style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        lang.nativeName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("٢. مستواك الحالي (CEFR)", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CefrLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = lvl },
                            label = { Text("${lvl.code} • ${lvl.titleAr}") },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("٣. اختر معلمك المفضّل", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TutorId.entries.forEach { tutor ->
                        val active = selectedTutor == tutor
                        val accent = tutorAccent(tutor)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedTutor = tutor }
                                .testTag("onboard_tutor_${tutor.id}"),
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (active) 2.dp else 1.dp,
                                color = if (active) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                CharacterAvatar(
                                    drawableRes = tutorAvatarRes(tutor),
                                    contentDescription = tutor.nameAr,
                                    size = 64.dp,
                                    borderColor = accent,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${tutor.nameAr} (${tutor.nameEn})",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = if (tutor == TutorId.IHAB) "القواعد والمفردات" else "النطق والاستماع",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("٤. هدفك اليومي", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 15, 30, 45).forEach { mins ->
                        FilterChip(
                            selected = dailyGoal == mins,
                            onClick = { dailyGoal = mins },
                            label = { Text("$mins د") },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    onComplete(
                        displayName.trim().ifBlank { "صديق جاد" },
                        selectedLang,
                        selectedLevel,
                        selectedTutor,
                        dailyGoal,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("start_learning_button"),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(
                    text = "ابدأ رحلة التعلّم الآن",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
