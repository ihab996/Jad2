package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class FavoritesReviewRating(val labelAr: String) {
    HARD("صعبة"),
    GOOD("جيّدة"),
    EASY("سهلة"),
}

data class FavoriteWordItem(
    val id: String,
    val langCode: String,
    val term: String,
    val arabicMeaning: String,
    val phoneticHint: String = "",
    val exampleSentence: String = "",
    val exampleArabic: String = "",
    val sourceAr: String = "محفوظة",
    val boxLevel: Int = 1,
    val reviewCount: Int = 0,
    val savedAtMs: Long = System.currentTimeMillis(),
    val nextReviewAtMs: Long = System.currentTimeMillis(),
) {
    val normalizedKey: String get() = term.trim().lowercase()
    val isMastered: Boolean get() = boxLevel >= 4

    fun isDue(nowMs: Long = System.currentTimeMillis()): Boolean = nextReviewAtMs <= nowMs
}

/**
 * Offline persistent store for favorite words/phrases and smart SM-2-style spaced repetition.
 * Scoped per user and language inside SharedPreferences so reviews work reliably without internet.
 */
class FavoritesStore(context: Context, userKey: String) {
    private val prefs = context.getSharedPreferences("jad_favorites_$userKey", Context.MODE_PRIVATE)
    private val _itemsByLang = MutableStateFlow(loadAll())
    val itemsByLang: StateFlow<Map<String, List<FavoriteWordItem>>> = _itemsByLang.asStateFlow()

    fun favoritesFor(langCode: String): List<FavoriteWordItem> =
        _itemsByLang.value[langCode].orEmpty()

    fun dueFor(langCode: String, nowMs: Long = System.currentTimeMillis()): List<FavoriteWordItem> =
        favoritesFor(langCode).filter { it.isDue(nowMs) }.sortedBy { it.nextReviewAtMs }

    fun masteredCount(langCode: String): Int =
        favoritesFor(langCode).count { it.isMastered }

    fun isFavorite(langCode: String, term: String): Boolean {
        val key = term.trim().lowercase()
        if (key.isEmpty()) return false
        return favoritesFor(langCode).any { it.normalizedKey == key }
    }

    /**
     * Toggles a word in favorites. Returns true if the word is now saved, false if removed.
     */
    fun toggleFavorite(
        langCode: String,
        term: String,
        arabicMeaning: String,
        phoneticHint: String = "",
        exampleSentence: String = "",
        exampleArabic: String = "",
        sourceAr: String = "محفوظة",
    ): Boolean {
        val cleanTerm = term.trim()
        if (cleanTerm.isEmpty()) return false
        val key = cleanTerm.lowercase()
        val current = _itemsByLang.value[langCode].orEmpty().toMutableList()
        val existingIdx = current.indexOfFirst { it.normalizedKey == key }
        return if (existingIdx >= 0) {
            current.removeAt(existingIdx)
            commitLanguage(langCode, current)
            false
        } else {
            val now = System.currentTimeMillis()
            current.add(
                0,
                FavoriteWordItem(
                    id = "fav_${langCode}_${UUID.randomUUID().toString().take(8)}",
                    langCode = langCode,
                    term = cleanTerm,
                    arabicMeaning = arabicMeaning.trim(),
                    phoneticHint = phoneticHint.trim(),
                    exampleSentence = exampleSentence.trim(),
                    exampleArabic = exampleArabic.trim(),
                    sourceAr = sourceAr.trim().ifBlank { "محفوظة" },
                    boxLevel = 1,
                    reviewCount = 0,
                    savedAtMs = now,
                    nextReviewAtMs = now,
                ),
            )
            commitLanguage(langCode, current.take(MAX_FAVORITES_PER_LANGUAGE))
            true
        }
    }

    fun removeFavorite(langCode: String, itemId: String) {
        val updated = _itemsByLang.value[langCode].orEmpty().filterNot { it.id == itemId }
        commitLanguage(langCode, updated)
    }

    fun recordReview(
        langCode: String,
        itemId: String,
        rating: FavoritesReviewRating,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        val current = _itemsByLang.value[langCode].orEmpty()
        val updated = current.map { item ->
            if (item.id != itemId) {
                item
            } else {
                val (nextBox, delayMs) = nextSchedule(item.boxLevel, rating)
                item.copy(
                    boxLevel = nextBox,
                    reviewCount = item.reviewCount + 1,
                    nextReviewAtMs = nowMs + delayMs,
                )
            }
        }
        commitLanguage(langCode, updated)
    }

    private fun commitLanguage(langCode: String, list: List<FavoriteWordItem>) {
        saveLanguage(langCode, list)
        _itemsByLang.value = _itemsByLang.value.toMutableMap().apply {
            put(langCode, list)
        }
    }

    private fun loadAll(): Map<String, List<FavoriteWordItem>> {
        val result = mutableMapOf<String, List<FavoriteWordItem>>()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith(PREFIX_LANG) && value is String) {
                val langCode = key.removePrefix(PREFIX_LANG)
                result[langCode] = parseJson(langCode, value)
            }
        }
        return result
    }

    private fun saveLanguage(langCode: String, items: List<FavoriteWordItem>) {
        val arr = JSONArray()
        items.take(MAX_FAVORITES_PER_LANGUAGE).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("term", item.term)
                    put("arabicMeaning", item.arabicMeaning)
                    put("phoneticHint", item.phoneticHint)
                    put("exampleSentence", item.exampleSentence)
                    put("exampleArabic", item.exampleArabic)
                    put("sourceAr", item.sourceAr)
                    put("boxLevel", item.boxLevel)
                    put("reviewCount", item.reviewCount)
                    put("savedAtMs", item.savedAtMs)
                    put("nextReviewAtMs", item.nextReviewAtMs)
                },
            )
        }
        prefs.edit().putString("$PREFIX_LANG$langCode", arr.toString()).apply()
    }

    private fun parseJson(langCode: String, raw: String): List<FavoriteWordItem> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val term = obj.optString("term").trim()
                if (term.isEmpty()) continue
                val savedAt = obj.optLong("savedAtMs", System.currentTimeMillis())
                add(
                    FavoriteWordItem(
                        id = obj.optString("id").ifBlank { "fav_${langCode}_$i" },
                        langCode = langCode,
                        term = term,
                        arabicMeaning = obj.optString("arabicMeaning"),
                        phoneticHint = obj.optString("phoneticHint"),
                        exampleSentence = obj.optString("exampleSentence"),
                        exampleArabic = obj.optString("exampleArabic"),
                        sourceAr = obj.optString("sourceAr").ifBlank { "محفوظة" },
                        boxLevel = obj.optInt("boxLevel", 1).coerceIn(1, 5),
                        reviewCount = obj.optInt("reviewCount", 0).coerceAtLeast(0),
                        savedAtMs = savedAt,
                        nextReviewAtMs = obj.optLong("nextReviewAtMs", savedAt),
                    ),
                )
            }
        }
    }.getOrDefault(emptyList())

    companion object {
        private const val PREFIX_LANG = "fav_lang_"
        private const val MAX_FAVORITES_PER_LANGUAGE = 2000
        private const val MINUTE_MS = 60_000L
        private const val DAY_MS = 24 * 60 * MINUTE_MS

        fun nextSchedule(currentBox: Int, rating: FavoritesReviewRating): Pair<Int, Long> {
            val safeBox = currentBox.coerceIn(1, 5)
            return when (rating) {
                FavoritesReviewRating.HARD -> 1 to (10L * MINUTE_MS)
                FavoritesReviewRating.GOOD -> {
                    val nextBox = (safeBox + 1).coerceAtMost(5)
                    val days = when (nextBox) {
                        2 -> 1L
                        3 -> 3L
                        4 -> 7L
                        else -> 14L
                    }
                    nextBox to (days * DAY_MS)
                }
                FavoritesReviewRating.EASY -> {
                    val nextBox = (safeBox + 2).coerceAtMost(5)
                    val days = when (nextBox) {
                        3 -> 4L
                        4 -> 10L
                        else -> 30L
                    }
                    nextBox to (days * DAY_MS)
                }
            }
        }

        fun intervalLabelAr(currentBox: Int, rating: FavoritesReviewRating): String {
            val (_, delayMs) = nextSchedule(currentBox, rating)
            return when {
                delayMs < DAY_MS -> "${delayMs / MINUTE_MS} د"
                else -> {
                    val days = delayMs / DAY_MS
                    when (days) {
                        1L -> "يوم"
                        2L -> "يومان"
                        in 3L..10L -> "$days أيام"
                        else -> "$days يوماً"
                    }
                }
            }
        }
    }
}
