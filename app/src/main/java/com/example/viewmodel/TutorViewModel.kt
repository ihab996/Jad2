package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.friendlyFirebaseAiError
import com.example.data.AiTutorService
import com.example.data.LearningStore
import com.example.domain.model.CefrLevel
import com.example.domain.model.DailyScenario
import com.example.domain.model.LanguageDefinition
import com.example.domain.model.MistakeRecord
import com.example.domain.model.TutorId
import com.example.domain.model.TutorMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "TutorViewModel"

data class TutorChatBubble(
    val id: String,
    val sender: String, // "user" | "tutor"
    val tutorId: TutorId,
    val text: String,
    val arabicExplanation: String? = null,
    val correctedText: String? = null,
    val errorReasonAr: String? = null,
    val pronunciationScore: Int? = null,
    val suggestion: String? = null,
    val originalUserText: String? = null,
    val savedToMistakes: Boolean = false,
)

sealed interface TutorUiState {
    data object Idle : TutorUiState
    data object Loading : TutorUiState
    data class Streaming(val partialText: String) : TutorUiState
    data class Error(val message: String) : TutorUiState
}

class TutorViewModel(
    private val aiTutorService: AiTutorService,
    private val learningRepo: LearningStore,
) : ViewModel() {

    private val _selectedTutor = MutableStateFlow(TutorId.IHAB)
    val selectedTutor: StateFlow<TutorId> = _selectedTutor.asStateFlow()

    private val _selectedMode = MutableStateFlow(TutorMode.TUTOR_CHAT)
    val selectedMode: StateFlow<TutorMode> = _selectedMode.asStateFlow()

    private val _activeScenario = MutableStateFlow<DailyScenario?>(null)
    val activeScenario: StateFlow<DailyScenario?> = _activeScenario.asStateFlow()

    private val _pronunciationTarget = MutableStateFlow<String?>(null)
    val pronunciationTarget: StateFlow<String?> = _pronunciationTarget.asStateFlow()

    private val _messages = MutableStateFlow<List<TutorChatBubble>>(emptyList())
    val messages: StateFlow<List<TutorChatBubble>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<TutorUiState>(TutorUiState.Idle)
    val uiState: StateFlow<TutorUiState> = _uiState.asStateFlow()

    private var currentSessionId: String? = null
    private var lastUserText: String? = null
    private var lastWasPronunciation: Boolean = false

    fun selectTutor(tutorId: TutorId) {
        _selectedTutor.value = tutorId
        _uiState.value = TutorUiState.Idle
        currentSessionId = null
        val greeting = when (tutorId) {
            TutorId.IHAB -> TutorChatBubble(
                id = "welcome_ihab",
                sender = "tutor",
                tutorId = TutorId.IHAB,
                text = "أهلاً بك! أنا إيهاب (IHAB).",
                arabicExplanation = "أساعدك في شرح القواعد والمفردات بالعربية، وتصحيح الأخطاء النحوية والإملائية مع سبب الخطأ. اكتب جملتك أو اسألني أي قاعدة!",
            )
            TutorId.WEAM -> TutorChatBubble(
                id = "welcome_weam",
                sender = "tutor",
                tutorId = TutorId.WEAM,
                text = "مرحباً! أنا وئام (WEAM).",
                arabicExplanation = "هيا نتدرّب معاً على النطق الصحيح والاستماع والمحادثات اليومية! اضغط زر المايكروفون وتحدّث لأقيّم نطقك فوراً.",
            )
        }
        _messages.value = listOf(greeting)
    }

    fun selectMode(mode: TutorMode) {
        _selectedMode.value = mode
        if (mode == TutorMode.GRAMMAR || mode == TutorMode.WEAKNESS_DRILL) {
            _selectedTutor.value = TutorId.IHAB
        } else if (mode == TutorMode.PRONUNCIATION || mode == TutorMode.LISTENING) {
            _selectedTutor.value = TutorId.WEAM
        }
        if (mode != TutorMode.SCENARIO) {
            _activeScenario.value = null
        }
        currentSessionId = null
    }

    fun startScenarioSession(scenario: DailyScenario, language: LanguageDefinition) {
        _activeScenario.value = scenario
        _selectedMode.value = TutorMode.SCENARIO
        _selectedTutor.value = scenario.suggestedTutor
        currentSessionId = null
        val starter = scenario.starterPhrasesByLang[language.code]
            ?: scenario.starterPhrasesByLang["en"]
            ?: "Hello!"
        _pronunciationTarget.value = starter
        _messages.value = listOf(
            TutorChatBubble(
                id = "scenario_${scenario.key}",
                sender = "tutor",
                tutorId = scenario.suggestedTutor,
                text = starter,
                arabicExplanation = "سيناريو «${scenario.titleAr}»: ${scenario.rolePlayGoalAr} يمكنك الرد كتابةً أو بالصوت.",
                suggestion = starter,
            ),
        )
    }

    fun setPronunciationTarget(phrase: String?) {
        _pronunciationTarget.value = phrase
    }

    fun sendMessage(
        userText: String,
        language: LanguageDefinition,
        level: CefrLevel,
        weaknessContext: List<MistakeRecord> = emptyList(),
        isPronunciationAttempt: Boolean = false,
        onSpeakReply: ((String, TutorId) -> Unit)? = null,
        appendUserBubble: Boolean = true,
    ) {
        val cleaned = userText.trim()
        if (cleaned.isEmpty()) return
        if (_uiState.value is TutorUiState.Loading || _uiState.value is TutorUiState.Streaming) return

        val tutor = _selectedTutor.value
        val mode = if (isPronunciationAttempt) TutorMode.PRONUNCIATION else _selectedMode.value
        val scenario = _activeScenario.value
        val baseMessages = if (!appendUserBubble) {
            _messages.value.dropLastWhile { it.sender == "user" && it.text == cleaned }
        } else {
            _messages.value
        }
        val historySnapshot = baseMessages
            .filter { !it.id.startsWith("welcome_") }
            .takeLast(6)
            .map { it.sender to it.text }

        lastUserText = cleaned
        lastWasPronunciation = isPronunciationAttempt

        if (appendUserBubble) {
            _messages.value = _messages.value + TutorChatBubble(
                id = "u_${System.currentTimeMillis()}",
                sender = "user",
                tutorId = tutor,
                text = cleaned,
            )
        }
        _uiState.value = TutorUiState.Loading

        viewModelScope.launch {
            try {
                val sessionId = currentSessionId ?: learningRepo.createTutorSession(
                    tutorId = tutor,
                    languageCode = language.code,
                    level = level,
                    mode = mode,
                    topicTitleAr = scenario?.titleAr ?: mode.titleAr,
                    scenarioKey = scenario?.key,
                ).getOrNull()?.also { currentSessionId = it }

                if (appendUserBubble && sessionId != null) {
                    learningRepo.saveTutorMessage(
                        sessionId = sessionId,
                        sender = "user",
                        tutorId = tutor,
                        text = cleaned,
                    )
                }

                val structured = aiTutorService.sendStructuredTutorTurn(
                    tutor = tutor,
                    language = language,
                    level = level,
                    mode = mode,
                    scenario = scenario,
                    userText = cleaned,
                    targetPhraseForPronunciation = if (isPronunciationAttempt) _pronunciationTarget.value else null,
                    weaknessContext = weaknessContext.filter { it.languageCode == language.code && !it.resolved },
                    conversationHistory = historySnapshot,
                    onStreamingIndicator = { _uiState.value = TutorUiState.Streaming("...") },
                )

                val bubble = TutorChatBubble(
                    id = "t_${System.currentTimeMillis()}",
                    sender = "tutor",
                    tutorId = tutor,
                    text = structured.spokenTargetText,
                    arabicExplanation = structured.arabicExplanation,
                    correctedText = structured.correctedUserText,
                    errorReasonAr = structured.errorReasonAr,
                    pronunciationScore = structured.pronunciationScore,
                    suggestion = structured.nextPromptSuggestion,
                    originalUserText = cleaned,
                )
                _messages.value = _messages.value + bubble
                _uiState.value = TutorUiState.Idle

                if (sessionId != null) {
                    learningRepo.saveTutorMessage(
                        sessionId = sessionId,
                        sender = "tutor",
                        tutorId = tutor,
                        text = structured.spokenTargetText,
                        correctedText = structured.correctedUserText,
                        arabicExplanation = listOfNotNull(
                            structured.arabicExplanation,
                            structured.errorReasonAr?.let { "سبب التصحيح: $it" },
                        ).joinToString("\n"),
                        pronunciationScore = structured.pronunciationScore,
                    )
                }

                onSpeakReply?.invoke(structured.spokenTargetText, tutor)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor AI timed out", e)
                _uiState.value = TutorUiState.Error("استغرق الرد وقتاً أطول من المعتاد. يرجى المحاولة مرة أخرى.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor AI call failed", e)
                _uiState.value = TutorUiState.Error(
                    friendlyFirebaseAiError(e, "تعذّر الاتصال بالمعلم الذكي حالياً."),
                )
            }
        }
    }

    fun retryLastMessage(
        language: LanguageDefinition,
        level: CefrLevel,
        weaknessContext: List<MistakeRecord>,
        onSpeakReply: ((String, TutorId) -> Unit)? = null,
    ) {
        val last = lastUserText ?: return
        _uiState.value = TutorUiState.Idle
        sendMessage(
            userText = last,
            language = language,
            level = level,
            weaknessContext = weaknessContext,
            isPronunciationAttempt = lastWasPronunciation,
            onSpeakReply = onSpeakReply,
            appendUserBubble = false,
        )
    }

    fun markCorrectionSaved(bubbleId: String) {
        _messages.value = _messages.value.map { bubble ->
            if (bubble.id == bubbleId) bubble.copy(savedToMistakes = true) else bubble
        }
    }

    fun resetChat() {
        selectTutor(_selectedTutor.value)
    }

    fun dismissError() {
        if (_uiState.value is TutorUiState.Error) {
            _uiState.value = TutorUiState.Idle
        }
    }
}
