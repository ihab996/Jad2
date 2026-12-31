package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.GoogleSignInButton
import com.example.data.AppPreferencesState
import com.example.data.AppThemeMode
import com.example.data.CurriculumRegistry
import com.example.data.DailyStudyMetrics
import com.example.data.RewardsState
import com.example.data.RewardsStore
import com.example.data.ShopCategory
import com.example.data.ShopItem
import com.example.data.SpeechSpeedPreset
import com.example.domain.model.BadgeDefinition
import com.example.domain.model.BadgeRecord
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.LeaderboardEntry
import com.example.domain.model.TutorId
import com.example.domain.model.UserProfile
import com.example.ui.components.CharacterAvatar
import com.example.ui.components.EmptyHintCard
import com.example.ui.components.WeeklyMomentumCard
import com.example.ui.theme.JadEmerald
import com.example.ui.theme.JadGold
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.WeamRose

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeaderboardProfileScreen(
    profile: UserProfile,
    allLanguages: List<LanguageDefinition>,
    upcomingLanguages: List<LanguageDefinition>,
    badges: List<BadgeRecord>,
    leaderboard: List<LeaderboardEntry>,
    isGuest: Boolean = false,
    rewardsState: RewardsState = RewardsState(),
    onLinkGoogleSuccess: () -> Unit = {},
    onSwitchLanguage: (String) -> Unit,
    onSetPreferredTutor: (TutorId) -> Unit,
    onBuyReward: (Int, String) -> Unit = { _, _ -> },
    onBuyShopItem: (ShopItem) -> Unit = { onBuyReward(it.costCoins, it.titleAr) },
    onClaimDailyChest: () -> Unit = {},
    onEquipFrame: (String) -> Unit = {},
    onEquipTitle: (String) -> Unit = {},
    preferences: AppPreferencesState = AppPreferencesState(),
    last7Days: List<DailyStudyMetrics> = emptyList(),
    onSetThemeMode: (AppThemeMode) -> Unit = {},
    onSetSpeechSpeed: (SpeechSpeedPreset) -> Unit = {},
    onSetDailyXpGoal: (Int) -> Unit = {},
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlockedKeys = badges.map { it.badgeKey }.toSet()
    val rankProgress = remember(profile.xp) { RewardsStore.rankProgressFor(profile.xp) }
    var linkError by remember { mutableStateOf<String?>(null) }
    var selectedBadge by remember { mutableStateOf<BadgeDefinition?>(null) }

    val frameColor = when (rewardsState.equippedFrame) {
        "gold" -> JadGold
        "rose" -> WeamRose
        else -> JadEmerald
    }
    val frameWidth = if (rewardsState.equippedFrame == "emerald") 2.dp else 3.5.dp
    val doubleXpActive = rewardsState.isDoubleXpActive()
    val doubleXpMins = rewardsState.doubleXpMinutesLeft()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Profile summary card with Rank, League, Equipped Frame & Title
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                border = BorderStroke(1.dp, frameColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CharacterAvatar(
                            drawableRes = R.drawable.avatar_jad,
                            contentDescription = "صورة حساب جاد",
                            size = 66.dp,
                            borderColor = frameColor,
                            borderWidth = frameWidth,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(profile.displayName, style = MaterialTheme.typography.titleLarge)
                            if (rewardsState.equippedTitle.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = JadGold.copy(alpha = 0.2f),
                                ) {
                                    Text(
                                        text = "★ ${rewardsState.equippedTitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = "${profile.xp} XP • ${profile.coins} عملة • سلسلة ${profile.streakDays} يوم",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Rank & League progress bar
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${rankProgress.current.titleAr} • ${rankProgress.current.leagueAr}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = JadEmerald,
                                )
                                Text(
                                    text = if (rankProgress.next != null) {
                                        "باقي ${rankProgress.xpRemaining} XP للرتبة التالية"
                                    } else {
                                        "أعلى رتبة!"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { rankProgress.ratio.coerceIn(0.05f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = frameColor,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
                            )
                        }
                    }

                    // Active power-ups strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = JadEmerald.copy(alpha = 0.1f),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Shield, null, tint = JadGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "حماية السلسلة: ×${rewardsState.streakFreezeCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (doubleXpActive) StreakOrange.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.Bolt,
                                    null,
                                    tint = if (doubleXpActive) StreakOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (doubleXpActive) "مضاعف 2× ($doubleXpMins د)" else "مضاعف 2×: غير مفعّل",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Reward Chest
        item {
            val claimed = rewardsState.dailyChestClaimedToday
            val previewBonusXp = 20 + profile.streakDays.coerceIn(0, 10) * 5
            val previewBonusCoins = 15 + profile.streakDays.coerceIn(0, 10) * 3
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (claimed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else JadGold.copy(alpha = 0.16f),
                border = BorderStroke(if (claimed) 1.dp else 1.5.dp, if (claimed) MaterialTheme.colorScheme.outline.copy(alpha = 0.3f) else JadGold),
                modifier = Modifier.fillMaxWidth().testTag("daily_reward_chest_card"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (claimed) MaterialTheme.colorScheme.outline.copy(alpha = 0.18f) else JadGold.copy(alpha = 0.28f),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = "صندوق المكافأة اليومي",
                                tint = if (claimed) MaterialTheme.colorScheme.onSurfaceVariant else JadEmerald,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("صندوق المكافأة اليومي", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (claimed) {
                                "تم استلام هديتك اليوم! عد غداً لمكافأة أكبر."
                            } else {
                                "مكافأتك جاهزة: +$previewBonusXp XP و+$previewBonusCoins عملة"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onClaimDailyChest,
                        enabled = !claimed,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("claim_daily_chest_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = JadEmerald),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(if (claimed) "تم الفتح" else "افتح")
                    }
                }
            }
        }

        if (isGuest) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = JadGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, JadGold.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CloudDone, null, tint = JadEmerald)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("أنت تتعلّم الآن كضيف (محلياً)", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "تقدّمك وبطاقاتك وأخطاؤك محفوظة على هذا الجهاز فقط. يمكنك ربط حساب Google في أي وقت للمزامنة السحابية والانضمام لقائمة الترتيب الأسبوعية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        GoogleSignInButton(
                            label = "ربط بحساب Google للمزامنة السحابية",
                            onAuthSuccess = {
                                linkError = null
                                onLinkGoogleSuccess()
                            },
                            onAuthError = { msg -> linkError = msg },
                        )
                        if (!linkError.isNullOrBlank()) {
                            Text(
                                text = linkError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }

        // Virtual Coin Shop (6 real functional items!)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, JadEmerald.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MonetizationOn, null, tint = JadGold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("متجر المكافآت والمزايا", style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = JadGold.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = "${profile.coins} عملة",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    RewardsStore.shopItems.forEach { item ->
                        val owned = when (item.category) {
                            ShopCategory.FRAME -> rewardsState.unlockedFrames.contains(item.valueKey)
                            ShopCategory.TITLE -> rewardsState.unlockedTitles.contains(item.valueKey)
                            else -> false
                        }
                        val equipped = when (item.category) {
                            ShopCategory.FRAME -> rewardsState.equippedFrame == item.valueKey
                            ShopCategory.TITLE -> rewardsState.equippedTitle == item.valueKey
                            else -> false
                        }
                        val icon = when (item.category) {
                            ShopCategory.FREEZE -> Icons.Rounded.Shield
                            ShopCategory.DOUBLE_XP -> Icons.Rounded.Bolt
                            ShopCategory.FRAME -> Icons.Rounded.Palette
                            ShopCategory.TITLE -> Icons.Rounded.AutoAwesome
                        }
                        val iconTint = when (item.category) {
                            ShopCategory.FREEZE -> JadGold
                            ShopCategory.DOUBLE_XP -> StreakOrange
                            ShopCategory.FRAME -> if (item.valueKey == "rose") WeamRose else JadGold
                            ShopCategory.TITLE -> JadEmerald
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(icon, null, tint = iconTint, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.titleAr, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = item.descriptionAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                if (owned) {
                                    OutlinedButton(
                                        onClick = {
                                            when (item.category) {
                                                ShopCategory.FRAME -> onEquipFrame(item.valueKey)
                                                ShopCategory.TITLE -> onEquipTitle(if (equipped) "" else item.valueKey)
                                                else -> {}
                                            }
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text(if (equipped) "مفعّل" else "استخدم", style = MaterialTheme.typography.labelSmall)
                                    }
                                } else {
                                    Button(
                                        onClick = { onBuyShopItem(item) },
                                        enabled = profile.coins >= item.costCoins,
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("buy_item_${item.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text("${item.costCoins}", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Badges showcase (14 badges)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WorkspacePremium, null, tint = JadGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("الشارات والإنجازات (${badges.size}/${CurriculumRegistry.badges.size})", style = MaterialTheme.typography.titleMedium)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurriculumRegistry.badges.forEach { badge ->
                        val earned = unlockedKeys.contains(badge.key)
                        val isSelected = selectedBadge?.key == badge.key
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (earned) JadGold.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected || earned) JadGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedBadge = if (isSelected) null else badge }
                                .testTag("badge_${badge.key}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = badge.titleAr,
                                    tint = if (earned) JadGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(badge.titleAr, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                selectedBadge?.let { b ->
                    val earned = unlockedKeys.contains(b.key)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (earned) JadEmerald.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, if (earned) JadEmerald.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${b.titleAr} • ${if (earned) "مفتوحة ✓" else "مقفلة"}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (earned) JadEmerald else MaterialTheme.colorScheme.onSurface,
                            )
                            Text(b.descriptionAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Preferred tutor toggle
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("المعلم المفضّل", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TutorId.entries.forEach { tutor ->
                        FilterChip(
                            selected = profile.preferredTutor == tutor.id,
                            onClick = { onSetPreferredTutor(tutor) },
                            label = { Text("${tutor.nameAr} (${tutor.nameEn})") },
                        )
                    }
                }
            }
        }

        // Full Weekly Study Analytics Dashboard
        if (last7Days.isNotEmpty()) {
            item {
                WeeklyMomentumCard(
                    last7Days = last7Days,
                    dailyXpGoal = preferences.dailyXpGoal,
                    compact = false,
                )
            }
        }

        // Max-level Comfort & Learning Preferences (Theme, TTS Speed, Daily XP Goal)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.32f)),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Text("إعدادات التعلّم المتقدّمة", style = MaterialTheme.typography.titleMedium)
                    }

                    Text("مظهر التطبيق", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                label = { Text(mode.labelAr) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("theme_mode_${mode.code}"),
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = WeamRose, modifier = Modifier.size(18.dp))
                        Text("سرعة النطق الصوتي", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SpeechSpeedPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = preferences.speechSpeed == preset,
                                onClick = { onSetSpeechSpeed(preset) },
                                label = { Text(preset.labelAr) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("speech_speed_${preset.code}"),
                            )
                        }
                    }

                    Text("هدف نقاط الخبرة اليومي (XP)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(50, 80, 120, 200).forEach { goal ->
                            FilterChip(
                                selected = preferences.dailyXpGoal == goal,
                                onClick = { onSetDailyXpGoal(goal) },
                                label = { Text("$goal XP") },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }
            }
        }

        // Multi-language switcher & extensible CMS languages
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("لغاتي النشطة في نفس الحساب", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    allLanguages.forEach { lang ->
                        FilterChip(
                            selected = profile.activeLanguage == lang.code,
                            onClick = { onSwitchLanguage(lang.code) },
                            label = { Text("${lang.flagEmoji} ${lang.nameAr}") },
                        )
                    }
                }
                Text(
                    text = "لغات قابلة للتفعيل سحابياً دون إعادة بناء التطبيق: ${upcomingLanguages.joinToString(" • ") { "${it.flagEmoji} ${it.nameAr}" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Leaderboard with podium styling
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EmojiEvents, null, tint = JadGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text("ترتيب المتعلمين والمسابقة الأسبوعية", style = MaterialTheme.typography.titleMedium)
            }
        }

        if (leaderboard.isEmpty()) {
            item {
                EmptyHintCard(
                    title = "لا يوجد متنافسون بعد",
                    subtitle = "أكمل أول درس لتظهر في صدارة لوحة الترتيب الأسبوعية!",
                    icon = Icons.Rounded.EmojiEvents,
                )
            }
        } else {
            itemsIndexed(leaderboard, key = { _, e -> e.id.ifBlank { e.userId } }) { idx, entry ->
                val isMe = entry.userId == profile.userId
                val medalColor: Color = when (idx) {
                    0 -> JadGold
                    1 -> Color(0xFF9AA3AD)
                    2 -> Color(0xFFC5824A)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isMe) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (idx == 0 || isMe) 1.5.dp else 1.dp,
                        if (idx == 0) JadGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (idx < 3) medalColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = medalColor,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.displayName + if (isMe) " (أنت)" else "", style = MaterialTheme.typography.titleSmall)
                            Text("سلسلة ${entry.streakDays} يوم • ${entry.activeLanguage.uppercase()}", style = MaterialTheme.typography.labelSmall)
                        }
                        Text("${entry.weeklyXp} XP", style = MaterialTheme.typography.titleSmall, color = JadEmerald)
                    }
                }
            }
        }

        // Firebase Console guidance note
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Icon(Icons.Rounded.Info, null, tint = JadEmerald, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "لتفعيل تسجيل الدخول بالبريد الإلكتروني أو إشعارات الدفع (FCM) مستقبلاً، افتح لوحة Firebase Console لمشروعك وفعّل موفّر Email/Password وCloud Messaging.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isGuest) "الخروج من وضع الضيف" else "تسجيل الخروج")
            }
        }
    }
}
