package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.util.Calendar

data class DailyStudyMetrics(
    val dateKey: String,
    val dayShortAr: String,
    val xpEarned: Int = 0,
    val lessonsCompleted: Int = 0,
    val cardsReviewed: Int = 0,
    val quizCorrect: Int = 0,
    val quizTotal: Int = 0,
    val isToday: Boolean = false,
) {
    val accuracyPct: Int?
        get() = if (quizTotal > 0) ((quizCorrect * 100f) / quizTotal).toInt().coerceIn(0, 100) else null
}

/**
 * Offline 7-day study analytics tracker storing genuine daily XP, lessons, flashcard reviews,
 * and quiz accuracy per user inside SharedPreferences.
 */
class StudyAnalyticsStore(context: Context, userKey: String) {
    private val prefs = context.getSharedPreferences("jad_study_analytics_$userKey", Context.MODE_PRIVATE)
    private val _last7Days = MutableStateFlow(buildLast7Days())
    val last7Days: StateFlow<List<DailyStudyMetrics>> = _last7Days.asStateFlow()

    val today: DailyStudyMetrics
        get() = _last7Days.value.lastOrNull() ?: emptyMetricsFor(todayKey(), isToday = true)

    fun recordXp(amount: Int) {
        if (amount <= 0) return
        mutateToday { obj ->
            obj.put("xp", obj.optInt("xp", 0) + amount)
        }
    }

    fun recordLessonCompleted(xpBonus: Int = 0) {
        mutateToday { obj ->
            obj.put("lessons", obj.optInt("lessons", 0) + 1)
            if (xpBonus > 0) obj.put("xp", obj.optInt("xp", 0) + xpBonus)
        }
    }

    fun recordCardReviewed(count: Int = 1) {
        if (count <= 0) return
        mutateToday { obj ->
            obj.put("cards", obj.optInt("cards", 0) + count)
        }
    }

    fun recordQuizResult(correct: Int, total: Int) {
        if (total <= 0) return
        mutateToday { obj ->
            obj.put("qCorrect", obj.optInt("qCorrect", 0) + correct.coerceAtLeast(0))
            obj.put("qTotal", obj.optInt("qTotal", 0) + total)
        }
    }

    private fun mutateToday(update: (JSONObject) -> Unit) {
        val key = todayKey()
        val raw = prefs.getString(PREFIX_DAY + key, null)
        val obj = runCatching { if (raw != null) JSONObject(raw) else JSONObject() }.getOrDefault(JSONObject())
        update(obj)
        prefs.edit().putString(PREFIX_DAY + key, obj.toString()).apply()
        pruneOldEntries()
        _last7Days.value = buildLast7Days()
    }

    private fun buildLast7Days(): List<DailyStudyMetrics> {
        val todayStr = todayKey()
        val list = mutableListOf<DailyStudyMetrics>()
        for (offset in 6 downTo 0) {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = formatKey(cal)
            val label = dayShortLabel(cal.get(Calendar.DAY_OF_WEEK))
            val raw = prefs.getString(PREFIX_DAY + key, null)
            val obj = runCatching { if (raw != null) JSONObject(raw) else null }.getOrNull()
            list.add(
                DailyStudyMetrics(
                    dateKey = key,
                    dayShortAr = if (key == todayStr) "اليوم" else label,
                    xpEarned = obj?.optInt("xp", 0) ?: 0,
                    lessonsCompleted = obj?.optInt("lessons", 0) ?: 0,
                    cardsReviewed = obj?.optInt("cards", 0) ?: 0,
                    quizCorrect = obj?.optInt("qCorrect", 0) ?: 0,
                    quizTotal = obj?.optInt("qTotal", 0) ?: 0,
                    isToday = key == todayStr,
                ),
            )
        }
        return list
    }

    private fun pruneOldEntries() {
        val keepKeys = (0..30).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            PREFIX_DAY + formatKey(cal)
        }.toSet()
        val editor = prefs.edit()
        var changed = false
        prefs.all.keys.forEach { k ->
            if (k.startsWith(PREFIX_DAY) && k !in keepKeys) {
                editor.remove(k)
                changed = true
            }
        }
        if (changed) editor.apply()
    }

    private fun todayKey(): String = formatKey(Calendar.getInstance())

    private fun formatKey(cal: Calendar): String =
        "%04d-%03d".format(cal.get(Calendar.YEAR), cal.get(Calendar.DAY_OF_YEAR))

    private fun emptyMetricsFor(key: String, isToday: Boolean): DailyStudyMetrics = DailyStudyMetrics(
        dateKey = key,
        dayShortAr = if (isToday) "اليوم" else "",
        isToday = isToday,
    )

    private fun dayShortLabel(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.SATURDAY -> "سبت"
        Calendar.SUNDAY -> "أحد"
        Calendar.MONDAY -> "إثن"
        Calendar.TUESDAY -> "ثلا"
        Calendar.WEDNESDAY -> "أرب"
        Calendar.THURSDAY -> "خمي"
        Calendar.FRIDAY -> "جمع"
        else -> ""
    }

    companion object {
        private const val PREFIX_DAY = "day_"
    }
}
