package pl.edu.agh.lab4

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoProductsTest {
    @Test
    fun findsTheProductDisplayedOnTheCard() {
        val product = requireNotNull(DemoProducts.find(DemoProducts.PRODUCT_ID))

        assertEquals("Słuchawki Nova", product.name)
        assertEquals("149,99 zł", product.price)
        assertTrue(product.available)
    }

    @Test
    fun unknownIdDoesNotReturnTheDemoProduct() {
        assertNull(DemoProducts.find(404))
    }
}
