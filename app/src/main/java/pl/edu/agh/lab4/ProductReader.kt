package pl.edu.agh.lab4

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductReader(private val context: Context) {
    suspend fun findDescription(productId: Int): String? = withContext(Dispatchers.IO) {
        val uri = ProductContract.productUri(context.packageName, productId)
        val projection = arrayOf(ProductContract.COLUMN_DESCRIPTION)

        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(cursor.getColumnIndexOrThrow(ProductContract.COLUMN_DESCRIPTION))
            } else {
                null
            }
        }
    }
}
