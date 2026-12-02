package com.example.practice21

import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isClickable
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.example.practice21.data.TokenStorage
import kotlinx.coroutines.runBlocking
import org.hamcrest.Matchers.allOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginActivityTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val tokenStorage = TokenStorage(instrumentation.targetContext)
    private var previousToken: String? = null
    private var previousIdentity: String? = null

    @Before
    fun clearSession() {
        runBlocking {
            previousToken = tokenStorage.getToken()
            previousIdentity = tokenStorage.getEmail()
            tokenStorage.clear()
        }
    }

    @After
    fun restoreSession() {
        instrumentation.runOnMainSync {
            ActivityLifecycleMonitorRegistry.getInstance()
                .getActivitiesInStage(Stage.RESUMED)
                .filterIsInstance<QuotesActivity>()
                .forEach { it.finish() }
        }
        instrumentation.waitForIdleSync()
        runBlocking {
            val token = previousToken
            val identity = previousIdentity
            if (token != null && identity != null) {
                tokenStorage.saveSession(token, identity)
            } else {
                tokenStorage.clear()
            }
        }
    }

    @Test
    fun loginButtonIsAvailable() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            awaitUi("Log in should be visible, enabled and clickable") {
                onView(withId(R.id.loginButton)).check(
                    matches(allOf(isDisplayed(), isEnabled(), isClickable(), withText(R.string.login_button)))
                )
            }
        }
    }

    @Test
    fun rejectedLoginStaysOnAuthorizationScreen() {
        ActivityScenario.launch(LoginActivity::class.java).use { scenario ->
            submitCredentials("$testPassword-invalid")

            awaitUi("The login form should be available again after a rejected login") {
                onView(withId(R.id.loginButton)).check(matches(allOf(isDisplayed(), isEnabled())))
            }
            assertEquals(Lifecycle.State.RESUMED, scenario.state)
            onView(withId(R.id.emailEditText)).check(matches(isDisplayed()))
            onView(withId(R.id.quotesRecyclerView)).check(doesNotExist())
            assertNull(runBlocking { tokenStorage.getToken() })
        }
    }

    @Test
    fun successfulLoginOpensQuotes() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            submitCredentials(testPassword)

            awaitUi("The quotes list should be visible after signing in") {
                onView(withId(R.id.quotesRecyclerView)).check(matches(isDisplayed()))
            }
            onView(withId(R.id.loginButton)).check(doesNotExist())
            assertFalse(runBlocking { tokenStorage.getToken().isNullOrEmpty() })
        }
    }

    private fun submitCredentials(password: String) {
        awaitUi("The login form should be visible") {
            onView(withId(R.id.emailEditText)).check(matches(isDisplayed()))
        }
        onView(withId(R.id.emailEditText)).perform(replaceText(testIdentity))
        onView(withId(R.id.passwordEditText)).perform(replaceText(password), closeSoftKeyboard())
        onView(withId(R.id.loginButton)).perform(click())
    }

    private fun awaitUi(message: String, assertion: () -> Unit) {
        val deadline = SystemClock.uptimeMillis() + 15_000
        while (true) {
            val failure = try {
                assertion()
                return
            } catch (error: NoMatchingViewException) {
                error
            } catch (error: AssertionError) {
                error
            }
            if (SystemClock.uptimeMillis() >= deadline) throw AssertionError(message, failure)
            SystemClock.sleep(50)
        }
    }

    private val testIdentity: String
        get() = InstrumentationRegistry.getArguments().getString("loginIdentity") ?: "sokolov"

    private val testPassword: String
        get() = InstrumentationRegistry.getArguments().getString("loginPassword") ?: "12345678"
}
