package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.OperationType
import com.example.core.configureAppCheck
import com.example.core.ensureFirebaseInitialized
import com.example.core.handleFirestoreError
import com.example.core.safeCurrentUser
import com.example.core.safeFirebaseAuth
import com.example.core.safeFirestore
import java.io.File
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
}
