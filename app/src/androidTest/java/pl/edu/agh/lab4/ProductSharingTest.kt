package pl.edu.agh.lab4

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.OpenableColumns
import androidx.core.content.IntentCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductSharingTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val sharing = ProductSharing(context)
    private val product = requireNotNull(DemoProducts.find(DemoProducts.PRODUCT_ID))

    @Test
    fun textSharingAndClipboardContainTheProductNameAndPrice() {
        val share = sharing.shareText(product)
        val expected = "Słuchawki Nova, cena 149,99 zł"

        assertEquals(Intent.ACTION_SEND, share.action)
        assertEquals("text/plain", share.type)
        assertEquals(expected, share.getStringExtra(Intent.EXTRA_TEXT))
        ActivityScenario.launch(ProductActivity::class.java).use { screen ->
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            screen.onActivity { clipboard.setPrimaryClip(ClipData.newPlainText("Test", "Test")) }

            onView(withId(R.id.copy_product_button)).perform(scrollTo(), click())

            screen.onActivity {
                assertEquals(expected, clipboard.primaryClip?.getItemAt(0)?.text?.toString())
            }
        }
    }

    @Test
    fun fileSharingExposesAnIndependentReadableUtf8File() = runBlocking {
        val share = sharing.shareFile(product)
        val nextShare = sharing.shareFile(product)
        val uri = requireNotNull(share.clipData).getItemAt(0).uri
        val nextUri = requireNotNull(nextShare.clipData).getItemAt(0).uri
        val resolver = context.contentResolver

        try {
            assertEquals(Intent.ACTION_SEND, share.action)
            assertEquals(ContentResolver.SCHEME_CONTENT, uri.scheme)
            assertEquals("${context.packageName}.files", uri.authority)
            assertNotEquals(uri, nextUri)
            assertTrue(share.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
            assertEquals(0, share.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            requireNotNull(resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null))
                .use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("karta-produktu.txt", cursor.getString(0))
                }
            val text = requireNotNull(resolver.openInputStream(uri)).bufferedReader().use { it.readText() }
            assertEquals("Słuchawki Nova, cena 149,99 zł\n\n${product.description}\n", text)
        } finally {
            resolver.delete(uri, null, null)
            resolver.delete(nextUri, null, null)
        }
    }

    @Test
    fun imageSharingExposesAReadablePngFromThePhotoOrTheCardGraphic() = runBlocking {
        val photo = Bitmap.createBitmap(40, 30, Bitmap.Config.ARGB_8888)
        val withPhoto = sharing.shareImage(product, photo)
        val withoutPhoto = sharing.shareImage(product, null)
        val uri = requireNotNull(withPhoto.clipData).getItemAt(0).uri
        val fallbackUri = requireNotNull(withoutPhoto.clipData).getItemAt(0).uri
        val resolver = context.contentResolver

        try {
            assertEquals(Intent.ACTION_SEND, withPhoto.action)
            assertEquals("image/png", withPhoto.type)
            assertEquals(uri, IntentCompat.getParcelableExtra(withPhoto, Intent.EXTRA_STREAM, Uri::class.java))
            assertEquals("${context.packageName}.files", uri.authority)
            assertTrue(withPhoto.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
            assertNotEquals(uri, fallbackUri)
            requireNotNull(resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null))
                .use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("zdjecie-produktu.png", cursor.getString(0))
                }
            val shared = requireNotNull(resolver.openInputStream(uri)).use { BitmapFactory.decodeStream(it) }
            assertEquals(40, shared.width)
            assertEquals(30, shared.height)
            val fallback = requireNotNull(resolver.openInputStream(fallbackUri)).use { BitmapFactory.decodeStream(it) }
            assertTrue(fallback.width > 0 && fallback.height > 0)
        } finally {
            resolver.delete(uri, null, null)
            resolver.delete(fallbackUri, null, null)
        }
    }

    @Test
    fun recommendationUsesASinglePhoneSelectionAndAnSmsDraft() {
        val pick = sharing.pickContactPhone()
        val draft = sharing.smsDraft("+12025550123", product)

        assertEquals(Intent.ACTION_PICK, pick.action)
        assertEquals(Phone.CONTENT_TYPE, pick.type)
        assertEquals(Intent.ACTION_SENDTO, draft.action)
        assertEquals("smsto", draft.data?.scheme)
        assertEquals("+12025550123", draft.data?.schemeSpecificPart)
        assertEquals("Słuchawki Nova, cena 149,99 zł", draft.getStringExtra("sms_body"))
    }
}
