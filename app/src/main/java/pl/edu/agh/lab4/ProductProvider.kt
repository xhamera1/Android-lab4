package pl.edu.agh.lab4

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

class ProductProvider : ContentProvider() {
    private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH)

    override fun onCreate(): Boolean {
        val app = checkNotNull(context)
        uriMatcher.addURI(
            ProductContract.authority(app.packageName),
            "${ProductContract.PATH_PRODUCTS}/#",
            PRODUCT_ITEM
        )
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val productId = productIdFrom(uri)
        require(selection == null && selectionArgs == null && sortOrder == null) {
            "The product URI already identifies a single row."
        }
        val columns = projection?.toList() ?: ProductContract.columns
        require(columns.all { it in ProductContract.columns }) { "Unknown product column." }

        val cursor = MatrixCursor(columns.toTypedArray(), 1)
        val product = DemoProducts.find(productId) ?: return cursor
        val row = columns.map { column ->
            when (column) {
                ProductContract.COLUMN_ID -> product.id
                ProductContract.COLUMN_NAME -> product.name
                ProductContract.COLUMN_PRICE -> product.price
                ProductContract.COLUMN_DESCRIPTION -> product.description
                else -> error("Unexpected column: $column")
            }
        }
        cursor.addRow(row)
        return cursor
    }

    override fun getType(uri: Uri): String {
        productIdFrom(uri)
        val authority = ProductContract.authority(checkNotNull(context).packageName)
        return "vnd.android.cursor.item/vnd.$authority.product"
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw UnsupportedOperationException("The product provider is read-only.")

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = throw UnsupportedOperationException("The product provider is read-only.")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("The product provider is read-only.")

    private fun productIdFrom(uri: Uri): Int {
        require(uriMatcher.match(uri) == PRODUCT_ITEM) { "Unsupported product URI: $uri" }
        return requireNotNull(uri.lastPathSegment?.toIntOrNull()) { "Invalid product ID: $uri" }
    }

    private companion object {
        const val PRODUCT_ITEM = 1
    }
}
