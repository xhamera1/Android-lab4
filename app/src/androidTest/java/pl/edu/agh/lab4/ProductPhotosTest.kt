package pl.edu.agh.lab4

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductPhotosTest {
    @Test
    fun packagedDemoPhotosCanBeSelectedAndRestored() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Context>()
        val files = File(app.cacheDir, "demo-photos-test-" + UUID.randomUUID())
        check(files.mkdir())
        val testContext = object : ContextWrapper(app) {
            override fun getFilesDir(): File = files
        }

        try {
            val photos = ProductPhotos(testContext)
            val expectedNames = listOf("krakow.jpg", "lewy-1.jpg", "lewy-2.jpg", "lewy-3.jpg")
            assertTrue(photos.demoPhotoNames().containsAll(expectedNames))

            for (name in expectedNames) {
                val selected = photos.saveDemoPhoto(name)
                val restored = requireNotNull(ProductPhotos(testContext).load())
                assertTrue("The preview should contain the selected asset: $name", restored.sameAs(selected))
            }
        } finally {
            files.deleteRecursively()
        }
    }

    @Test
    fun photoPersistsAndAnInvalidReplacementLeavesItIntact() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Context>()
        val files = File(app.cacheDir, "product-photos-test-${UUID.randomUUID()}")
        check(files.mkdir())
        val testContext = object : ContextWrapper(app) {
            override fun getFilesDir(): File = files
        }
        val photos = ProductPhotos(testContext)
        val validPhoto = photos.createCameraOutput()
        val invalidPhoto = photos.createCameraOutput()

        try {
            assertNull(photos.load())
            val bitmap = Bitmap.createBitmap(1_600, 800, Bitmap.Config.ARGB_8888)
            validPhoto.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            bitmap.recycle()

            val saved = photos.save(ProductFileProvider.uriFor(app, validPhoto))
            val restored = requireNotNull(ProductPhotos(testContext).load())
            assertEquals(saved.width, restored.width)
            assertEquals(saved.height, restored.height)
            assertEquals(2, restored.width / restored.height)

            try {
                photos.save(ProductFileProvider.uriFor(app, invalidPhoto))
                fail("An empty camera file must be rejected.")
            } catch (_: IOException) {
                assertEquals(restored.width, photos.load()?.width)
            }
        } finally {
            validPhoto.delete()
            invalidPhoto.delete()
            files.deleteRecursively()
        }
    }
}
