package pl.edu.agh.lab4

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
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

    suspend fun shareImage(product: Product, photo: Bitmap?): Intent = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "card-exports/${UUID.randomUUID()}")
        if (!directory.mkdirs()) throw IOException("Could not create the card export directory.")

        val file = File(directory, "zdjecie-produktu.png")
        try {
            writePng(file, photo ?: cardGraphic(product))
            val uri = ProductFileProvider.uriFor(context, file)
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri(product.name, uri)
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

    private fun writePng(file: File, bitmap: Bitmap) {
        file.outputStream().use { stream ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                throw IOException("Could not write the product image.")
            }
        }
    }

    /** A small card graphic used when the card has no photo yet, e.g. on an emulator with an empty gallery. */
    private fun cardGraphic(product: Product): Bitmap {
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(CARD_BACKGROUND)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = CARD_TEXT
            textAlign = Paint.Align.CENTER
        }
        val centerX = CARD_WIDTH / 2f
        paint.textSize = 76f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText(product.name, centerX, 280f, paint)
        paint.textSize = 60f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText(product.price, centerX, 380f, paint)
        return bitmap
    }

    private companion object {
        const val CARD_WIDTH = 800
        const val CARD_HEIGHT = 600
        const val CARD_BACKGROUND = 0xFFE9DDFF.toInt()
        const val CARD_TEXT = 0xFF21005D.toInt()
    }
}
