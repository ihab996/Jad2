package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.OperationType
import com.example.core.configureAppCheck
import com.example.core.ensureFirebaseInitialized
import com.example.core.friendlyFirebaseAiError
import com.example.core.handleFirestoreError
import com.example.core.hasGoogleServicesResources
import com.example.core.safeCurrentUser
import com.example.core.safeFirebaseAuth
import com.example.core.safeFirestore
import com.example.data.AiTutorService
import com.example.data.CurriculumRegistry
import com.example.data.GuestLearningStore
import com.example.domain.model.CefrLevel
import com.example.viewmodel.TutorUiState
import com.example.viewmodel.TutorViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FirebaseStartupTest {

    @Test
    fun `safe Firebase helpers do not crash regardless of runtime availability`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Must never throw even in JVM / Robolectric environment without Play Services.
        ensureFirebaseInitialized(context)
        configureAppCheck(context, null)
        safeFirebaseAuth(context)
        safeCurrentUser(context)

        // Blank database ID must always safely return null so caller falls back to local storage.
        assertNull(safeFirestore(context, ""))

        // Error handler must never crash when reporting an error without an initialized FirebaseApp.
        val errorJson = handleFirestoreError(
            exception = IllegalStateException("Simulated Firebase outage"),
            operationType = OperationType.GET,
            path = "users/test",
        )
        assertTrue(errorJson.contains("Simulated Firebase outage"))
    }

    @Test
    fun `MainActivity launches cleanly without crashing`() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        assertNotNull(activity)
        assertFalse(activity.isFinishing)
        controller.pause().stop().destroy()
    }

    @Test
    fun `google-services json matches JAD package name`() {
        val candidatePaths = listOf(
            File("google-services.json"),
            File("app/google-services.json"),
            File("../app/google-services.json"),
        )
        val configFile = candidatePaths.firstOrNull { it.exists() }
        assertNotNull("Expected google-services.json in app module", configFile)

        val content = configFile!!.readText()
        assertTrue(
            "google-services.json must match com.aistudio.jadlang.qktvrm",
            content.contains("\"package_name\": \"com.aistudio.jadlang.qktvrm\""),
        )
        assertTrue(
            "google-services.json must not use a placeholder project_id",
            !content.contains("remixed-project-id"),
        )
    }

    @Test
    fun `generated Google Services resources are bundled in app context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(
            "Expected google_app_id, google_api_key, and project_id resources to be generated",
            hasGoogleServicesResources(context),
        )
    }

    @Test
    fun `friendlyFirebaseAiError translates uninitialized FirebaseApp message to Arabic`() {
        val raw = IllegalStateException(
            "Default FirebaseApp is not initialized in this process com.aistudio.jadlang.qktvrm. Make sure to call FirebaseApp.initializeApp(Context) first.",
        )
        val friendly = friendlyFirebaseAiError(raw, "fallback")
        assertTrue("Expected Arabic message mentioning google-services.json", friendly.contains("google-services.json"))
        assertFalse("Must not leak raw English exception", friendly.contains("Default FirebaseApp is not initialized"))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `retryLastMessage does not duplicate user message bubble`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val vm = TutorViewModel(
                aiTutorService = AiTutorService(context),
                learningRepo = GuestLearningStore(context),
            )
            val greek = CurriculumRegistry.activeLanguages.first { it.code == "el" }

            vm.sendMessage(
                userText = "أنهيت درس «أهلاً بك باليونانية» بنتيجة 100%.",
                language = greek,
                level = CefrLevel.A1,
            )
            advanceUntilIdle()
            val userBubblesAfterFirstSend = vm.messages.value.count { it.sender == "user" }
            assertEquals(1, userBubblesAfterFirstSend)

            if (vm.uiState.value is TutorUiState.Error) {
                vm.retryLastMessage(
                    language = greek,
                    level = CefrLevel.A1,
                    weaknessContext = emptyList(),
                )
                advanceUntilIdle()
                val userBubblesAfterRetry = vm.messages.value.count { it.sender == "user" }
                assertEquals(1, userBubblesAfterRetry)
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `friendlyFirebaseAiError distinguishes App Check and SHA-1 API key failures`() {
        val appCheckErr = IllegalStateException("App Check token is invalid (403)")
        val appCheckMsg = friendlyFirebaseAiError(appCheckErr, "fallback")
        assertTrue("Expected App Check diagnostic", appCheckMsg.contains("App Check"))

        val keyErr = IllegalStateException("Requests from this Android client application com.aistudio.jadlang.qktvrm are blocked.")
        val keyMsg = friendlyFirebaseAiError(keyErr, "fallback")
        assertTrue("Expected SHA-1/API key diagnostic", keyMsg.contains("SHA-1"))
    }
}
