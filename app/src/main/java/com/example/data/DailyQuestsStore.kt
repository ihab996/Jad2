package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

enum class DailyQuestType(
    val key: String,
    val titleAr: String,
    val xpReward: Int,
    val coinsReward: Int,
) {
    LESSON("lesson", "أكمل درساً أو اختبار وحدة اليوم", 30, 15),
    FAVORITES_REVIEW("favorites_review", "راجع كلماتك المفضلة بالبطاقات الذكية", 25, 12),
    ARENA("arena", "أنهِ جولة في ألعاب المهارات (سرعة، مطابقة، تركيب، إملاء)", 25, 12),
    EXPLORE("explore", "استكشف القاموس أو مرجع القواعد أو تحدّث مع معلمك", 20, 10),
}

data class DailyQuestItem(
    val type: DailyQuestType,
    val completed: Boolean,
    val claimed: Boolean,
)

/**
 * Date-keyed local tracker for Daily Quests (works seamlessly in both Guest Mode and signed-in accounts).
 */
class DailyQuestsStore(context: Context, userKey: String) {
    private val prefs = context.getSharedPreferences("jad_daily_quests_$userKey", Context.MODE_PRIVATE)
    private val _quests = MutableStateFlow(loadToday())
    val quests: StateFlow<List<DailyQuestItem>> = _quests.asStateFlow()

    private fun todayKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    private fun ensureDateReset() {
        val today = todayKey()
        if (prefs.getString(KEY_DATE, null) != today) {
            prefs.edit().clear().putString(KEY_DATE, today).apply()
        }
    }

    private fun loadToday(): List<DailyQuestItem> {
        ensureDateReset()
        return DailyQuestType.entries.map { type ->
            DailyQuestItem(
                type = type,
                completed = prefs.getBoolean("done_${type.key}", false),
                claimed = prefs.getBoolean("claimed_${type.key}", false),
            )
        }
    }

    fun markCompleted(type: DailyQuestType) {
        ensureDateReset()
        if (!prefs.getBoolean("done_${type.key}", false)) {
            prefs.edit().putBoolean("done_${type.key}", true).apply()
            _quests.value = loadToday()
        }
    }

    fun claimReward(type: DailyQuestType): Boolean {
        ensureDateReset()
        val done = prefs.getBoolean("done_${type.key}", false)
        val claimed = prefs.getBoolean("claimed_${type.key}", false)
        if (!done || claimed) return false
        prefs.edit().putBoolean("claimed_${type.key}", true).apply()
        _quests.value = loadToday()
        return true
    }

    companion object {
        private const val KEY_DATE = "quest_date"
    }
}
