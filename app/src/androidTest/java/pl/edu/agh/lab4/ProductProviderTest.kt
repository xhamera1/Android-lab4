package pl.edu.agh.lab4

import android.content.ContentValues
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductProviderTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val uri = ProductContract.productUri(context.packageName, DemoProducts.PRODUCT_ID)

    @Test
    fun queryReturnsOnlyTheRequestedColumnsInTheirOriginalOrder() {
        val projection = arrayOf(ProductContract.COLUMN_PRICE, ProductContract.COLUMN_NAME)
        val cursor = requireNotNull(
            context.contentResolver.query(uri, projection, null, null, null)
        )

        cursor.use {
            assertArrayEquals(projection, it.columnNames)
            assertEquals(1, it.count)
            assertTrue(it.moveToFirst())
            assertEquals("149,99 zł", it.getString(0))
            assertEquals("Słuchawki Nova", it.getString(1))
        }
    }

    @Test
    fun readerReturnsDescriptionAndHandlesMissingProduct() = runBlocking {
        val reader = ProductReader(context)

        assertEquals(
            "Bezprzewodowe słuchawki z etui ładującym.",
            reader.findDescription(DemoProducts.PRODUCT_ID)
        )
        assertNull(reader.findDescription(404))
    }

    @Test
    fun providerRejectsWrites() {
        assertThrows(UnsupportedOperationException::class.java) {
            context.contentResolver.insert(uri, ContentValues())
        }
    }
}
