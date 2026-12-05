package pl.edu.agh.lab4

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProductSharing(private val context: Context) {
    fun shareText(product: Product): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, textFor(product))
    }

    suspend fun shareFile(product: Product): Intent = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "card-exports/${UUID.randomUUID()}")
        if (!directory.mkdirs()) throw IOException("Could not create the card export directory.")

        val file = File(directory, "karta-produktu.txt")
        try {
            file.writeText("${textFor(product)}\n\n${product.description}\n", Charsets.UTF_8)
            val uri = ProductFileProvider.uriFor(context, file)
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri(context.getString(R.string.app_name), uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (error: IOException) {
            file.delete()
            directory.delete()
            throw error
        }
    }

    fun copyToClipboard(product: Product) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        val clip = ClipData.newPlainText(context.getString(R.string.app_name), textFor(product))
        clipboard.setPrimaryClip(clip)
    }

    fun pickContactPhone(): Intent = Intent(Intent.ACTION_PICK).setType(Phone.CONTENT_TYPE)

    suspend fun readSelectedPhone(uri: Uri): String? = withContext(Dispatchers.IO) {
        if (uri.scheme != ContentResolver.SCHEME_CONTENT) return@withContext null

        val columns = arrayOf(Phone.NUMBER)
        context.contentResolver.query(uri, columns, null, null, null)?.use { cursor ->
            val numberColumn = cursor.getColumnIndex(Phone.NUMBER)
            if (numberColumn >= 0 && cursor.moveToFirst()) {
                cursor.getString(numberColumn)
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            } else {
                null
            }
        }
    }

    fun smsDraft(phoneNumber: String, product: Product): Intent =
        Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", phoneNumber, null))
            .putExtra("sms_body", textFor(product))

    private fun textFor(product: Product): String =
        context.getString(R.string.product_share_text, product.name, product.price)
}
