package com.example.core

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val FIREBASE_TAG = "FirebaseAvailability"

/**
 * Safely ensures the default [FirebaseApp] is initialized without crashing
 * when google-services.json, Play Services, or Firebase runtime services are unavailable.
 *
 * @return true if a default [FirebaseApp] instance is ready for use.
 */
fun ensureFirebaseInitialized(context: Context): Boolean {
    return try {
        val appContext = context.applicationContext ?: context
        if (FirebaseApp.getApps(appContext).isNotEmpty()) {
            return true
        }
        val initialized = FirebaseApp.initializeApp(appContext)
        val ready = initialized != null || FirebaseApp.getApps(appContext).isNotEmpty()
        if (!ready) {
            val missing = missingGoogleServicesResources(appContext)
            Log.w(
                FIREBASE_TAG,
                "FirebaseApp.initializeApp returned null (missing resources: $missing); continuing without Firebase.",
            )
        }
        ready
    } catch (e: Exception) {
        Log.e(FIREBASE_TAG, "Firebase initialization failed; continuing in offline mode.", e)
        false
    } catch (e: LinkageError) {
        Log.e(FIREBASE_TAG, "Firebase classes unavailable at runtime; continuing in offline mode.", e)
        false
    }
}

/**
 * Returns true when at least one [FirebaseApp] instance is currently initialized for [context].
 */
fun isFirebaseAvailable(context: Context): Boolean {
    return try {
        val appContext = context.applicationContext ?: context
        FirebaseApp.getApps(appContext).isNotEmpty()
    } catch (_: Exception) {
        false
    } catch (_: LinkageError) {
        false
    }
}

/**
 * Returns [FirebaseAuth] when Firebase is initialized, or null if unavailable.
 * When [context] is supplied, availability is checked before calling into Firebase
 * so no exception or log spam occurs when Firebase is absent.
 */
fun safeFirebaseAuth(context: Context? = null): FirebaseAuth? {
    if (context != null && !isFirebaseAvailable(context)) {
        return null
    }
    return try {
        Firebase.auth
    } catch (e: Exception) {
        Log.w(FIREBASE_TAG, "FirebaseAuth unavailable: ${e.message}")
        null
    } catch (e: LinkageError) {
        Log.w(FIREBASE_TAG, "FirebaseAuth linkage error: ${e.message}")
        null
    }
}

/**
 * Returns the currently signed-in [FirebaseUser], or null if signed out or Firebase is unavailable.
 */
fun safeCurrentUser(context: Context? = null): FirebaseUser? {
    return try {
        safeFirebaseAuth(context)?.currentUser
    } catch (e: Exception) {
        Log.w(FIREBASE_TAG, "Unable to read current Firebase user: ${e.message}")
        null
    }
}

/**
 * Returns the named [FirebaseFirestore] instance when Firebase is ready, or null on failure.
 */
fun safeFirestore(context: Context, databaseId: String): FirebaseFirestore? {
    if (databaseId.isBlank()) {
        Log.w(FIREBASE_TAG, "Firestore databaseId is blank; falling back to local store.")
        return null
    }
    if (!ensureFirebaseInitialized(context)) {
        return null
    }
    return try {
        FirebaseFirestore.getInstance(databaseId)
    } catch (e: Exception) {
        Log.e(FIREBASE_TAG, "Firestore unavailable for db '$databaseId'; falling back to local store.", e)
        null
    } catch (e: LinkageError) {
        Log.e(FIREBASE_TAG, "Firestore linkage error; falling back to local store.", e)
        null
    }
}

/**
 * Returns the list of required Google Services string resources missing from this APK.
 */
fun missingGoogleServicesResources(context: Context): List<String> {
    val requiredKeys = listOf("google_app_id", "google_api_key", "project_id")
    return try {
        val packagesToCheck = listOf(context.packageName, "com.example").distinct()
        requiredKeys.filter { key ->
            packagesToCheck.none { pkg ->
                val resId = context.resources.getIdentifier(key, "string", pkg)
                resId != 0 && try {
                    context.getString(resId).isNotBlank()
                } catch (_: Exception) {
                    false
                }
            }
        }
    } catch (_: Exception) {
        requiredKeys
    }
}

/**
 * Checks whether the Google Services Gradle plugin generated the core Firebase resources
 * (`google_app_id`, `google_api_key`, and `project_id`) into this APK.
 */
fun hasGoogleServicesResources(context: Context): Boolean =
    missingGoogleServicesResources(context).isEmpty()

/**
 * Converts low-level Firebase / network exceptions into clear Arabic user-facing messages
 * while preserving a concise diagnostic code when attestation or key checks fail.
 */
fun friendlyFirebaseAiError(error: Throwable, fallback: String): String {
    val rawChain = generateSequence(error) { it.cause }
        .mapNotNull { it.message?.trim()?.takeIf(String::isNotEmpty) }
        .toList()
    val combined = rawChain.joinToString(" | ").lowercase()
    Log.e(FIREBASE_TAG, "Firebase AI error details: ${rawChain.joinToString(" | ")}", error)

    val shortDetail = rawChain.lastOrNull()
        ?.replace(Regex("\\s+"), " ")
        ?.take(120)

    return when {
        "default firebaseapp is not initialized" in combined ||
            "firebaseapp.initializeapp" in combined ||
            "google_app_id" in combined ||
            "غير مهيّأة في هذه النسخة" in combined -> {
            "خدمة الذكاء الاصطناعي (Firebase) غير مهيّأة في هذه النسخة من التطبيق. تأكد من تضمين ملف app/google-services.json عند البناء لتفعيل المعلم الذكي، بينما تعمل الدروس والقاموس والبطاقات محلياً كالمعتاد."
        }
        "service_disabled" in combined ||
            "has not been used" in combined ||
            "api has not been used" in combined ||
            "vertex ai" in combined && "disabled" in combined -> {
            "خدمة Firebase AI Logic غير مفعّلة في مشروع Firebase (${shortDetail ?: "SERVICE_DISABLED"})."
        }
        "api_key_invalid" in combined ||
            "api key not valid" in combined ||
            "requests from this android client application" in combined ||
            "caller does not have permission" in combined && "blocked" in combined -> {
            "مفتاح Firebase API أو بصمة التوقيع (SHA-1) مرفوضة لهذه النسخة. (${shortDetail ?: "API_KEY"})"
        }
        "app check" in combined ||
            "attestation" in combined ||
            "appcheck" in combined ||
            "placeholder token" in combined -> {
            "فشل التحقق عبر Firebase App Check لهذه النسخة (${shortDetail ?: "403"}). تأكد من تثبيت آخر نسخة APK محدثة وأن الاتصال بالإنترنت مستقر."
        }
        "permission_denied" in combined ||
            "403" in combined ||
            "api key" in combined ||
            "api_key" in combined -> {
            "تعذّر التحقق من صلاحية Firebase AI (403). السبب التقني: ${shortDetail ?: "Access denied"}"
        }
        "429" in combined ||
            "quota" in combined ||
            "resource_exhausted" in combined ||
            "too many requests" in combined -> {
            "تم بلوغ الحد المؤقت لاستخدام الذكاء الاصطناعي. انتظر قليلاً ثم أعد المحاولة."
        }
        "unable to resolve host" in combined ||
            "failed to connect" in combined ||
            "timeout" in combined ||
            "network" in combined ||
            "connection" in combined -> {
            "لا يوجد اتصال مستقر بالإنترنت حالياً. تحقّق من الشبكة ثم أعد المحاولة."
        }
        else -> fallback
    }
}
