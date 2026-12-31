package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.DailyScenario
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.TutorId
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.LtrText
import com.example.ui.components.tutorAccent
import com.example.ui.components.tutorAvatarRes

private enum class ScenarioTutorFilter(val labelAr: String) {
    ALL("الكل"),
    IHAB("مع إيهاب"),
    WEAM("مع وئام"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScenariosScreen(
    activeLanguage: LanguageDefinition,
    scenarios: List<DailyScenario>,
    onStartScenario: (DailyScenario) -> Unit,
    onOpenLifeTopics: () -> Unit = {},
    onOpenArchitectureSection: () -> Unit = onOpenLifeTopics,
    modifier: Modifier = Modifier,
) {
    var tutorFilter by remember { mutableStateOf(ScenarioTutorFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(scenarios, tutorFilter, searchQuery, activeLanguage.code) {
        val q = searchQuery.trim().lowercase()
        scenarios.filter { s ->
            val matchTutor = when (tutorFilter) {
                ScenarioTutorFilter.ALL -> true
                ScenarioTutorFilter.IHAB -> s.suggestedTutor == TutorId.IHAB
                ScenarioTutorFilter.WEAM -> s.suggestedTutor == TutorId.WEAM
            }
            val preview = s.starterPhrasesByLang[activeLanguage.code].orEmpty().lowercase()
            val matchQuery = q.isEmpty() ||
                s.titleAr.lowercase().contains(q) ||
                s.subtitleAr.lowercase().contains(q) ||
                preview.contains(q)
            matchTutor && matchQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "الحياة اليومية باللغة ${activeLanguage.nameAr}",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = "اختر موقفاً حقيقياً لمحاكاة تفاعلية بالصوت أو الكتابة مع تصحيح فوري.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    placeholder = { Text("ابحث في المواقف والسيناريوهات...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scenarios_search_input"),
                )
                Spacer(modifier = Modifier.height(2.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ScenarioTutorFilter.entries.forEach { f ->
                        FilterChip(
                            selected = tutorFilter == f,
                            onClick = { tutorFilter = f },
                            label = { Text(f.labelAr) },
                            modifier = Modifier.testTag("scenario_filter_${f.name.lowercase()}"),
                        )
                    }
                    FilterChip(
                        selected = false,
                        onClick = onOpenArchitectureSection,
                        label = { Text("قسم المعمار والحديد") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Engineering, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("scenarios_arch_quick_chip"),
                    )
                }
            }
        }

        // Visual Life Vocabulary & Phrases Hub banner
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenLifeTopics() }
                    .testTag("scenarios_open_life_topics_card"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Category,
                                contentDescription = "أقسام الحياة والمفردات",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "أقسام الحياة والمفردات (17 قسماً)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "المعمار والحديد • الطبيب • الأسرة • الأرقام • الألوان • الأفعال • الدراسة • المهن • الطوارئ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyHintCard(
                    title = "لا توجد سيناريوهات مطابقة",
                    subtitle = "غيّر عامل التصفية لاستعراض جميع المواقف اليومية.",
                )
            }
        } else {
            items(filtered, key = { it.key }) { scenario ->
                val accent = tutorAccent(scenario.suggestedTutor)
                val preview = scenario.starterPhrasesByLang[activeLanguage.code]
                    ?: scenario.starterPhrasesByLang["en"].orEmpty()

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onStartScenario(scenario) }
                        .testTag("scenario_card_${scenario.key}"),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = accent.copy(alpha = 0.14f),
                            ) {
                                Icon(
                                    imageVector = scenarioIcon(scenario.key),
                                    contentDescription = scenario.titleAr,
                                    tint = accent,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(scenario.titleAr, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = scenario.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            CharacterAvatar(
                                drawableRes = tutorAvatarRes(scenario.suggestedTutor),
                                contentDescription = scenario.suggestedTutor.nameAr,
                                size = 40.dp,
                                borderColor = accent,
                            )
                        }

                        if (preview.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                LtrText(
                                    text = preview,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            ) {
                                Text(
                                    text = "المستوى ${scenario.difficultyRange}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "ابدأ مع ${scenario.suggestedTutor.nameAr}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

private fun scenarioIcon(key: String): ImageVector = when (key) {
    "restaurant_hotel" -> Icons.Rounded.Restaurant
    "shopping_transport" -> Icons.Rounded.ShoppingBag
    "work_interviews" -> Icons.Rounded.Work
    "study_university" -> Icons.Rounded.School
    "travel_airport" -> Icons.Rounded.FlightTakeoff
    "doctor_pharmacy" -> Icons.Rounded.LocalHospital
    "government_services" -> Icons.Rounded.Badge
    "marriage_family" -> Icons.Rounded.Favorite
    "games_hobbies" -> Icons.Rounded.SportsEsports
    "architecture_site" -> Icons.Rounded.Engineering
    else -> Icons.Rounded.Groups
}
