package pl.edu.agh.lab4

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductNotificationTest {
    @Test
    fun buttonPublishesAProductNotificationWithAnAction() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(
                context.packageName,
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
        val notifications = context.getSystemService(NotificationManager::class.java)
        notifications.cancel(ProductNotification.NOTIFICATION_ID)

        try {
            ActivityScenario.launch(ProductActivity::class.java).use {
                onView(withId(R.id.show_notification_button)).perform(scrollTo(), click())
                onView(withId(R.id.notification_status_text)).check(matches(withText(R.string.notification_posted)))

                val published = notifications.activeNotifications.single { entry ->
                    entry.id == ProductNotification.NOTIFICATION_ID
                }.notification
                assertEquals("Słuchawki Nova", published.extras.getCharSequence(Notification.EXTRA_TITLE))
                assertEquals(context.packageName, published.contentIntent.creatorPackage)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    assertEquals(ProductNotification.CHANNEL_ID, published.channelId)
                }
            }
        } finally {
            notifications.cancel(ProductNotification.NOTIFICATION_ID)
        }
    }
}
