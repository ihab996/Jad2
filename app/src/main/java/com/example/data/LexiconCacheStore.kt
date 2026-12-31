package com.example.data

import android.content.Context
import com.example.data.lexicon.LexiconEntry
import com.example.data.lexicon.LexiconEntryType
import com.example.domain.model.CefrLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Offline persistent cache for AI-generated words, sentences, and expressions per language.
 * Lets the learner continuously grow their personal lexicon across sessions without losing generated entries.
 */
class LexiconCacheStore(context: Context, userKey: String) {
    private val prefs = context.getSharedPreferences("jad_lexicon_cache_$userKey", Context.MODE_PRIVATE)
    private val _entriesByLang = MutableStateFlow(loadAll())
    val entriesByLang: StateFlow<Map<String, List<LexiconEntry>>> = _entriesByLang.asStateFlow()

    fun entriesFor(langCode: String): List<LexiconEntry> = _entriesByLang.value[langCode].orEmpty()

    fun addEntries(langCode: String, newEntries: List<LexiconEntry>): Int {
        if (newEntries.isEmpty()) return 0
        val current = _entriesByLang.value[langCode].orEmpty().toMutableList()
        val seen = current.map { "${it.type.code}|${it.term.lowercase().trim()}" }.toMutableSet()
        var added = 0
        newEntries.forEach { entry ->
            val key = "${entry.type.code}|${entry.term.lowercase().trim()}"
            if (entry.term.isNotBlank() && seen.add(key)) {
                current.add(0, entry)
                added++
            }
        }
        if (added > 0) {
            saveLanguage(langCode, current)
            _entriesByLang.value = _entriesByLang.value.toMutableMap().apply {
                put(langCode, current)
            }
        }
        return added
    }

    fun removeEntry(langCode: String, entryId: String) {
        val current = _entriesByLang.value[langCode].orEmpty().filterNot { it.id == entryId }
        saveLanguage(langCode, current)
        _entriesByLang.value = _entriesByLang.value.toMutableMap().apply {
            put(langCode, current)
        }
    }

    private fun loadAll(): Map<String, List<LexiconEntry>> {
        val result = mutableMapOf<String, List<LexiconEntry>>()
        prefs.all.forEach { (key, value) ->
            if (key.startsWith(PREFIX_LANG) && value is String) {
                val langCode = key.removePrefix(PREFIX_LANG)
                result[langCode] = parseJson(langCode, value)
            }
        }
        return result
    }

    private fun saveLanguage(langCode: String, entries: List<LexiconEntry>) {
        val arr = JSONArray()
        // Cap saved JSON cleanly at 2,000 entries per language to keep SharedPreferences snappy
        entries.take(MAX_PER_LANGUAGE).forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("level", e.level.code)
                    put("type", e.type.code)
                    put("categoryAr", e.categoryAr)
                    put("term", e.term)
                    put("arabicMeaning", e.arabicMeaning)
                    put("phoneticHint", e.phoneticHint)
                    put("exampleSentence", e.exampleSentence)
                    put("exampleArabic", e.exampleArabic)
                },
            )
        }
        prefs.edit().putString("$PREFIX_LANG$langCode", arr.toString()).apply()
    }

    private fun parseJson(langCode: String, raw: String): List<LexiconEntry> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val term = obj.optString("term")
                if (term.isBlank()) continue
                add(
                    LexiconEntry(
                        id = obj.optString("id").ifBlank { "ai_${langCode}_$i" },
                        langCode = langCode,
                        level = CefrLevel.fromCode(obj.optString("level", "A1")),
                        type = LexiconEntryType.fromCode(obj.optString("type", "WORD")),
                        categoryAr = obj.optString("categoryAr").ifBlank { "مولّد بالذكاء" },
                        term = term,
                        arabicMeaning = obj.optString("arabicMeaning"),
                        phoneticHint = obj.optString("phoneticHint"),
                        exampleSentence = obj.optString("exampleSentence"),
                        exampleArabic = obj.optString("exampleArabic"),
                        isAiGenerated = true,
                    ),
                )
            }
        }
    }.getOrDefault(emptyList())

    companion object {
        private const val PREFIX_LANG = "lang_"
        private const val MAX_PER_LANGUAGE = 5000
    }
}
