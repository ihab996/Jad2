package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

data class LearnerRank(
    val titleAr: String,
    val minXp: Int,
    val leagueAr: String,
)

data class RankProgress(
    val current: LearnerRank,
    val next: LearnerRank?,
    val ratio: Float,
    val xpRemaining: Int,
)

data class ShopItem(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val costCoins: Int,
    val category: ShopCategory,
    val valueKey: String = "",
)

enum class ShopCategory {
    FREEZE,
    DOUBLE_XP,
    FRAME,
    TITLE,
}

data class RewardsState(
    val streakFreezeCount: Int = 0,
    val doubleXpUntilMs: Long = 0L,
    val unlockedFrames: Set<String> = setOf("emerald"),
    val equippedFrame: String = "emerald",
    val unlockedTitles: Set<String> = emptySet(),
    val equippedTitle: String = "",
    val dailyChestClaimedToday: Boolean = false,
) {
    fun isDoubleXpActive(nowMs: Long = System.currentTimeMillis()): Boolean = doubleXpUntilMs > nowMs
    fun doubleXpMinutesLeft(nowMs: Long = System.currentTimeMillis()): Int =
        if (doubleXpUntilMs > nowMs) (((doubleXpUntilMs - nowMs) / 60_000L).toInt() + 1) else 0
}

/**
 * Manages learner ranks, weekly league tiers, daily reward chest,
 * persistent coin shop inventory, power-ups (2x XP, Streak Freeze),
 * and equippable cosmetic avatar frames & profile titles.
 */
class RewardsStore(context: Context, userKey: String) {
    private val prefs = context.getSharedPreferences("jad_rewards_$userKey", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<RewardsState> = _state.asStateFlow()

    private fun todayKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    private fun load(): RewardsState {
        val today = todayKey()
        val frames = prefs.getStringSet(KEY_FRAMES, null)?.toSet() ?: setOf("emerald")
        val titles = prefs.getStringSet(KEY_TITLES, null)?.toSet() ?: emptySet()
        return RewardsState(
            streakFreezeCount = prefs.getInt(KEY_FREEZE, 0),
            doubleXpUntilMs = prefs.getLong(KEY_DOUBLE_XP, 0L),
            unlockedFrames = frames + "emerald",
            equippedFrame = prefs.getString(KEY_EQUIPPED_FRAME, "emerald") ?: "emerald",
            unlockedTitles = titles,
            equippedTitle = prefs.getString(KEY_EQUIPPED_TITLE, "") ?: "",
            dailyChestClaimedToday = prefs.getString(KEY_CHEST_DATE, null) == today,
        )
    }

    fun applyShopPurchase(item: ShopItem) {
        val current = load()
        val editor = prefs.edit()
        when (item.category) {
            ShopCategory.FREEZE -> {
                editor.putInt(KEY_FREEZE, current.streakFreezeCount + 1)
            }
            ShopCategory.DOUBLE_XP -> {
                val base = maxOf(System.currentTimeMillis(), current.doubleXpUntilMs)
                editor.putLong(KEY_DOUBLE_XP, base + 60L * 60L * 1000L)
            }
            ShopCategory.FRAME -> {
                val updated = current.unlockedFrames + item.valueKey
                editor.putStringSet(KEY_FRAMES, updated)
                editor.putString(KEY_EQUIPPED_FRAME, item.valueKey)
            }
            ShopCategory.TITLE -> {
                val updated = current.unlockedTitles + item.valueKey
                editor.putStringSet(KEY_TITLES, updated)
                editor.putString(KEY_EQUIPPED_TITLE, item.valueKey)
            }
        }
        editor.apply()
        _state.value = load()
    }

    fun equipFrame(frameKey: String) {
        val current = load()
        if (current.unlockedFrames.contains(frameKey)) {
            prefs.edit().putString(KEY_EQUIPPED_FRAME, frameKey).apply()
            _state.value = load()
        }
    }

    fun equipTitle(titleText: String) {
        val current = load()
        if (titleText.isEmpty() || current.unlockedTitles.contains(titleText)) {
            prefs.edit().putString(KEY_EQUIPPED_TITLE, titleText).apply()
            _state.value = load()
        }
    }

    fun claimDailyChest(streakDays: Int): Pair<Int, Int>? {
        val today = todayKey()
        if (prefs.getString(KEY_CHEST_DATE, null) == today) return null
        val bonusFactor = streakDays.coerceIn(0, 10)
        val xpBonus = 20 + bonusFactor * 5
        val coinsBonus = 15 + bonusFactor * 3
        prefs.edit().putString(KEY_CHEST_DATE, today).apply()
        _state.value = load()
        return xpBonus to coinsBonus
    }

    fun currentXpMultiplier(): Int = if (load().isDoubleXpActive()) 2 else 1

    companion object {
        private const val KEY_FREEZE = "streak_freeze_count"
        private const val KEY_DOUBLE_XP = "double_xp_until_ms"
        private const val KEY_FRAMES = "unlocked_frames"
        private const val KEY_EQUIPPED_FRAME = "equipped_frame"
        private const val KEY_TITLES = "unlocked_titles"
        private const val KEY_EQUIPPED_TITLE = "equipped_title"
        private const val KEY_CHEST_DATE = "daily_chest_date"

        val ranks: List<LearnerRank> = listOf(
            LearnerRank("مستكشف جاد", 0, "الدوري البرونزي"),
            LearnerRank("متعلّم مثابر", 150, "الدوري الفضي"),
            LearnerRank("متحدّث واثق", 400, "الدوري الذهبي"),
            LearnerRank("سفير اللغات", 800, "الدوري الزمردي"),
            LearnerRank("خبير الإتقان", 1500, "الدوري الماسي"),
            LearnerRank("أسطورة جاد", 2500, "دوري الأبطال"),
        )

        val shopItems: List<ShopItem> = listOf(
            ShopItem(
                id = "streak_freeze",
                titleAr = "حماية سلسلة الإنجاز",
                descriptionAr = "يحفظ سلسلتك ليوم واحد إذا فاتك التعلّم.",
                costCoins = 30,
                category = ShopCategory.FREEZE,
            ),
            ShopItem(
                id = "double_xp",
                titleAr = "مضاعف الخبرة 2× (ساعة)",
                descriptionAr = "يضاعف جميع نقاط XP من الدروس والتحديات لمدة 60 دقيقة.",
                costCoins = 45,
                category = ShopCategory.DOUBLE_XP,
            ),
            ShopItem(
                id = "frame_gold",
                titleAr = "الإطار الذهبي الملكي",
                descriptionAr = "يمنح صورة حسابك إطاراً ذهبياً فاخراً ومميزاً.",
                costCoins = 60,
                category = ShopCategory.FRAME,
                valueKey = "gold",
            ),
            ShopItem(
                id = "frame_rose",
                titleAr = "إطار وئام الوردي",
                descriptionAr = "إطار أنيق مستوحى من ألوان المعلمة وئام.",
                costCoins = 50,
                category = ShopCategory.FRAME,
                valueKey = "rose",
            ),
            ShopItem(
                id = "title_ambassador",
                titleAr = "لقب «سفير اللغات»",
                descriptionAr = "يظهر هذا اللقب الرفيع أسفل اسمك في ملفك الشخصي.",
                costCoins = 75,
                category = ShopCategory.TITLE,
                valueKey = "سفير اللغات",
            ),
            ShopItem(
                id = "title_champion",
                titleAr = "لقب «بطل التحديات»",
                descriptionAr = "لقب حصري لعشاق السرعة والذكاء والترتيب.",
                costCoins = 90,
                category = ShopCategory.TITLE,
                valueKey = "بطل التحديات",
            ),
        )

        fun rankProgressFor(xp: Int): RankProgress {
            val safeXp = xp.coerceAtLeast(0)
            var currentIdx = 0
            for (i in ranks.indices) {
                if (safeXp >= ranks[i].minXp) currentIdx = i
            }
            val current = ranks[currentIdx]
            val next = ranks.getOrNull(currentIdx + 1)
            val ratio = if (next == null) {
                1f
            } else {
                val span = (next.minXp - current.minXp).coerceAtLeast(1)
                ((safeXp - current.minXp) / span.toFloat()).coerceIn(0f, 1f)
            }
            val remaining = if (next == null) 0 else (next.minXp - safeXp).coerceAtLeast(0)
            return RankProgress(current, next, ratio, remaining)
        }
    }
}
