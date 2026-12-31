package com.example.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.domain.model.TutorId
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "SpeechController"

class SpeechController(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRecognizer: SpeechRecognizer? = null

    private val _speaking = MutableStateFlow(false)
    val speaking: StateFlow<Boolean> = _speaking.asStateFlow()

    private val _listening = MutableStateFlow(false)
    val listening: StateFlow<Boolean> = _listening.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    @Volatile
    var speedMultiplier: Float = 1.0f

    private var pendingSpeakRequest: PendingSpeak? = null

    private data class PendingSpeak(
        val text: String,
        val localeTag: String,
        val tutorId: TutorId,
        val slowMode: Boolean,
    )

    fun ensureInitialized() {
        if (tts != null) return
        try {
            tts = TextToSpeech(appContext) { status ->
                ttsReady = (status == TextToSpeech.SUCCESS)
                if (ttsReady) {
                    val queued = pendingSpeakRequest
                    pendingSpeakRequest = null
                    if (queued != null) {
                        speak(queued.text, queued.localeTag, queued.tutorId, queued.slowMode)
                    }
                } else {
                    Log.w(TAG, "TextToSpeech init failed with status=$status")
                }
            }.apply {
                setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _speaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _speaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _speaking.value = false
                    }
                })
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create TextToSpeech", e)
        }
    }

    fun speak(
        text: String,
        localeTag: String,
        tutorId: TutorId = TutorId.IHAB,
        slowMode: Boolean = false,
    ) {
        if (text.isBlank()) return
        if (tts == null || !ttsReady) {
            pendingSpeakRequest = PendingSpeak(text, localeTag, tutorId, slowMode)
            ensureInitialized()
            return
        }
        val engine = tts ?: return
        try {
            val locale = Locale.forLanguageTag(localeTag)
            val availability = engine.isLanguageAvailable(locale)
            if (availability == TextToSpeech.LANG_MISSING_DATA || availability == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.US
                _statusMessage.value = "حزمة صوت اللغة غير مثبتة؛ يمكنك تثبيتها من إعدادات النطق."
            } else {
                engine.language = locale
                _statusMessage.value = null
            }

            // Distinct voice profile per virtual tutor
            val basePitch = if (tutorId == TutorId.WEAM) 1.12f else 0.88f
            val baseRate = (if (tutorId == TutorId.WEAM) 0.90f else 0.95f) * speedMultiplier.coerceIn(0.65f, 1.35f)
            engine.setPitch(basePitch)
            engine.setSpeechRate(if (slowMode) baseRate * 0.72f else baseRate)

            engine.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                UUID.randomUUID().toString(),
            )
        } catch (e: Exception) {
            Log.e(TAG, "TTS speak failed", e)
            _speaking.value = false
            _statusMessage.value = "تعذّر تشغيل الصوت."
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _speaking.value = false
    }

    fun startListening(
        localeTag: String,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onError("خدمة التعرف على الصوت غير متاحة على هذا الجهاز.")
            return
        }
        try {
            stopSpeaking()
            speechRecognizer?.destroy()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _listening.value = true
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _listening.value = false
                }

                override fun onError(error: Int) {
                    _listening.value = false
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "تعذّر التقاط الصوت، تأكد من المايكروفون."
                        SpeechRecognizer.ERROR_NO_MATCH -> "لم يتم سماع عبارة واضحة، حاول التحدث مجدداً."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "انتهت مهلة الانتظار دون صوت."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "يرجى منح صلاحية المايكروفون."
                        else -> "تعذّر التعرف على الصوت حالياً."
                    }
                    onError(msg)
                }

                override fun onResults(results: Bundle?) {
                    _listening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty().trim()
                    if (best.isNotEmpty()) {
                        onResult(best)
                    } else {
                        onError("لم يتم التقاط كلام واضح.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
        } catch (e: Exception) {
            _listening.value = false
            Log.e(TAG, "Speech recognition start failed", e)
            onError("تعذّر بدء الاستماع الصوتي.")
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
        }
        _listening.value = false
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        tts = null
        speechRecognizer = null
    }
}
