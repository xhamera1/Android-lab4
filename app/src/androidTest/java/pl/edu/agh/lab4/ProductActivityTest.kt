package pl.edu.agh.lab4

import android.os.SystemClock
import android.view.View
import android.widget.TextView
import androidx.annotation.IdRes
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductActivityTest {
    @Test
    fun checkingAvailabilityAfterReturningUpdatesTheCardViaBroadcast() {
        ActivityScenario.launch(ProductActivity::class.java).use { screen ->
            screen.moveToState(Lifecycle.State.CREATED)
            screen.moveToState(Lifecycle.State.RESUMED)
            onView(withId(R.id.availability_text)).check(matches(withText(R.string.availability_initial)))

            // ActivityScenario resumes the lifecycle before the window receives touch focus.
            screen.onActivity { activity ->
                activity.findViewById<View>(R.id.check_availability_button).performClick()
            }

            assertUpdatedText(screen, R.id.availability_text, "Produkt dostępny")
        }
    }

    @Test
    fun loadingDescriptionUpdatesTheCardAndPersistsAcrossRecreation() {
        ActivityScenario.launch(ProductActivity::class.java).use { screen ->
            onView(withId(R.id.description_text)).check(matches(withText(R.string.description_initial)))
            onView(withId(R.id.load_description_button)).perform(scrollTo(), click())
            val description = "Bezprzewodowe słuchawki z etui ładującym."
            assertUpdatedText(screen, R.id.description_text, description)

            screen.recreate()

            onView(withId(R.id.description_text)).check(matches(withText(description)))
        }
    }

    // Broadcast delivery and ContentResolver queries complete outside the click callback.
    private fun assertUpdatedText(
        screen: ActivityScenario<ProductActivity>,
        @IdRes viewId: Int,
        expected: String
    ) {
        val deadline = SystemClock.elapsedRealtime() + 5_000
        var text = ""
        do {
            screen.onActivity { activity ->
                text = activity.findViewById<TextView>(viewId).text.toString()
            }
            if (text == expected) return
            SystemClock.sleep(50)
        } while (SystemClock.elapsedRealtime() < deadline)

        assertEquals(expected, text)
    }
}
