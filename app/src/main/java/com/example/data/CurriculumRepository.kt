package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.domain.model.CefrLevel
import com.example.domain.model.CurriculumLanguageDoc
import com.example.domain.model.CurriculumUnit
import com.example.domain.model.DailyScenario
import com.example.domain.model.LanguageDefinition
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Clean interface separating curriculum sourcing from UI so future Web Admin Dashboard
 * updates pushed to Firestore `/curriculumLanguages` appear without restructuring the app.
 */
interface CurriculumSource {
    fun observeLanguages(): Flow<List<LanguageDefinition>>
    fun getUnits(languageCode: String, level: CefrLevel): List<CurriculumUnit>
    fun getDailyScenarios(): List<DailyScenario>
    fun getUpcomingLanguages(): List<LanguageDefinition>
}

class HybridCurriculumRepository(
    private val db: FirebaseFirestore,
) : CurriculumSource {

    override fun observeLanguages(): Flow<List<LanguageDefinition>> =
        db.collection("curriculumLanguages")
            .snapshots()
            .map { snapshot ->
                val remoteDocs = snapshot.toObjects(CurriculumLanguageDoc::class.java)
                    .filter { it.code.isNotBlank() && it.enabled }
                    .map { doc ->
                        LanguageDefinition(
                            code = doc.code,
                            nameAr = doc.nameAr.ifBlank { doc.code },
                            nativeName = doc.nativeName.ifBlank { doc.code },
                            flagEmoji = doc.flagEmoji.ifBlank { "🌍" },
                            localeTag = doc.localeTag.ifBlank { "${doc.code}-${doc.code.uppercase()}" },
                            accentHex = doc.accentHex.ifBlank { "#0D7A47" },
                            enabled = doc.enabled,
                            sortOrder = doc.sortOrder,
                            isRemoteExtension = true,
                        )
                    }
                val merged = LinkedHashMap<String, LanguageDefinition>()
                CurriculumRegistry.activeLanguages.forEach { merged[it.code] = it }
                remoteDocs.forEach { merged[it.code] = it }
                merged.values.sortedBy { it.sortOrder }
            }
            .catch { error ->
                if (error is CancellationException && error.cause == null) throw error
                handleFirestoreError(error, OperationType.LIST, "curriculumLanguages")
                emit(CurriculumRegistry.activeLanguages)
            }

    override fun getUnits(languageCode: String, level: CefrLevel): List<CurriculumUnit> =
        CurriculumUnitsData.unitsFor(languageCode, level)

    override fun getDailyScenarios(): List<DailyScenario> =
        CurriculumRegistry.dailyScenarios

    override fun getUpcomingLanguages(): List<LanguageDefinition> =
        CurriculumRegistry.upcomingLanguages
}

class LocalCurriculumSource : CurriculumSource {
    override fun observeLanguages(): Flow<List<LanguageDefinition>> =
        kotlinx.coroutines.flow.flowOf(CurriculumRegistry.activeLanguages)

    override fun getUnits(languageCode: String, level: CefrLevel): List<CurriculumUnit> =
        CurriculumUnitsData.unitsFor(languageCode, level)

    override fun getDailyScenarios(): List<DailyScenario> =
        CurriculumRegistry.dailyScenarios

    override fun getUpcomingLanguages(): List<LanguageDefinition> =
        CurriculumRegistry.upcomingLanguages
}
