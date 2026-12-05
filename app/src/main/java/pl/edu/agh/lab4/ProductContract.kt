package pl.edu.agh.lab4

import android.content.ContentResolver
import android.net.Uri
import android.provider.BaseColumns

object ProductContract {
    const val PATH_PRODUCTS = "products"
    const val COLUMN_ID = BaseColumns._ID
    const val COLUMN_NAME = "name"
    const val COLUMN_PRICE = "price"
    const val COLUMN_DESCRIPTION = "description"
    val columns = listOf(COLUMN_ID, COLUMN_NAME, COLUMN_PRICE, COLUMN_DESCRIPTION)

    fun authority(packageName: String): String = "$packageName.products"

    fun productUri(packageName: String, productId: Int): Uri =
        Uri.Builder()
            .scheme(ContentResolver.SCHEME_CONTENT)
            .authority(authority(packageName))
            .appendPath(PATH_PRODUCTS)
            .appendPath(productId.toString())
            .build()
}
