package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DailyStudyMetrics
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.WeamRose

@Composable
fun WeeklyMomentumCard(
    last7Days: List<DailyStudyMetrics>,
    dailyXpGoal: Int,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val today = last7Days.lastOrNull()
    val todayXp = today?.xpEarned ?: 0
    val goalSafe = dailyXpGoal.coerceAtLeast(30)
    val goalRatio = (todayXp.toFloat() / goalSafe).coerceIn(0f, 1f)
    val goalReached = todayXp >= goalSafe
    val maxDayXp = (last7Days.maxOfOrNull { it.xpEarned } ?: 0).coerceAtLeast(goalSafe)
    val weeklyXp = last7Days.sumOf { it.xpEarned }
    val weeklyLessons = last7Days.sumOf { it.lessonsCompleted }
    val weeklyCards = last7Days.sumOf { it.cardsReviewed }
    val totalCorrect = last7Days.sumOf { it.quizCorrect }
    val totalQuestions = last7Days.sumOf { it.quizTotal }
    val weeklyAccuracy = if (totalQuestions > 0) ((totalCorrect * 100f) / totalQuestions).toInt() else null

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (goalReached) JadEmerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_momentum_card"),
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 14.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (goalReached) Icons.Rounded.LocalFireDepartment else Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = if (goalReached) StreakOrange else JadEmerald,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (compact) "هدفك ونشاط الأسبوع" else "إحصائيات التعلّم الأسبوعية",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = (if (goalReached) JadEmerald else MaterialTheme.colorScheme.primary).copy(alpha = 0.14f),
                ) {
                    Text(
                        text = "$todayXp / $goalSafe XP اليوم",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (goalReached) JadEmerald else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { goalRatio.coerceAtLeast(0.03f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = if (goalReached) JadEmerald else StreakOrange,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
            )

            // 7-day bar chart
            val barMaxHeight = if (compact) 46.dp else 68.dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                last7Days.forEach { day ->
                    val ratio = if (maxDayXp > 0) (day.xpEarned.toFloat() / maxDayXp).coerceIn(0f, 1f) else 0f
                    val barHeight = (barMaxHeight * ratio).coerceAtLeast(if (day.xpEarned > 0) 8.dp else 4.dp)
                    val barColor = when {
                        day.xpEarned >= goalSafe -> JadEmerald
                        day.isToday && day.xpEarned > 0 -> StreakOrange
                        day.xpEarned > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        if (!compact && day.xpEarned > 0) {
                            Text(
                                text = "${day.xpEarned}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (day.isToday) barColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Box(
                            modifier = Modifier
                                .height(barMaxHeight)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (compact) 16.dp else 20.dp)
                                    .height(barHeight)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                    .background(barColor),
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = day.dayShortAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (day.isToday) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Summary pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricMiniPill(
                    label = if (compact) "الأسبوع" else "XP الأسبوع",
                    value = "$weeklyXp",
                    accent = JadEmerald,
                    modifier = Modifier.weight(1f),
                )
                MetricMiniPill(
                    label = "دروس",
                    value = "$weeklyLessons",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricMiniPill(
                    label = "مراجعات",
                    value = "$weeklyCards",
                    accent = WeamRose,
                    modifier = Modifier.weight(1f),
                )
                MetricMiniPill(
                    label = "الدقة",
                    value = weeklyAccuracy?.let { "$it%" } ?: "—",
                    accent = JadGold,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MetricMiniPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.1f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (accent == JadGold) MaterialTheme.colorScheme.onSurface else accent,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
