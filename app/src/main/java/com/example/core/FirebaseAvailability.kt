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
            Log.w(FIREBASE_TAG, "FirebaseApp.initializeApp returned null; continuing without Firebase.")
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
