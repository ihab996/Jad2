package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val code: String, val labelAr: String) {
    SYSTEM("system", "تلقائي"),
    LIGHT("light", "فاتح"),
    DARK("dark", "داكن");

    companion object {
        fun fromCode(code: String?): AppThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

enum class SpeechSpeedPreset(val code: String, val labelAr: String, val multiplier: Float) {
    SLOW("slow", "بطيء 0.78×", 0.78f),
    NORMAL("normal", "طبيعي 1.0×", 1.0f),
    FAST("fast", "سريع 1.15×", 1.15f);

    companion object {
        fun fromCode(code: String?): SpeechSpeedPreset =
            entries.firstOrNull { it.code == code } ?: NORMAL
    }
}

data class AppPreferencesState(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val speechSpeed: SpeechSpeedPreset = SpeechSpeedPreset.NORMAL,
    val dailyXpGoal: Int = 80,
)

/**
 * Offline user preferences for theme appearance, TTS listening speed, and daily XP target.
 */
class AppPreferencesStore(context: Context, userKey: String) {
    private val prefs = context.getSharedPreferences("jad_prefs_$userKey", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppPreferencesState> = _state.asStateFlow()

    private fun load(): AppPreferencesState = AppPreferencesState(
        themeMode = AppThemeMode.fromCode(prefs.getString(KEY_THEME_MODE, null)),
        speechSpeed = SpeechSpeedPreset.fromCode(prefs.getString(KEY_SPEECH_SPEED, null)),
        dailyXpGoal = prefs.getInt(KEY_DAILY_XP_GOAL, 80).coerceIn(30, 500),
    )

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.code).apply()
        _state.value = _state.value.copy(themeMode = mode)
    }

    fun setSpeechSpeed(preset: SpeechSpeedPreset) {
        prefs.edit().putString(KEY_SPEECH_SPEED, preset.code).apply()
        _state.value = _state.value.copy(speechSpeed = preset)
    }

    fun setDailyXpGoal(xpGoal: Int) {
        val safe = xpGoal.coerceIn(30, 500)
        prefs.edit().putInt(KEY_DAILY_XP_GOAL, safe).apply()
        _state.value = _state.value.copy(dailyXpGoal = safe)
    }

    companion object {
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_SPEECH_SPEED = "speech_speed"
        private const val KEY_DAILY_XP_GOAL = "daily_xp_goal"
    }
}
