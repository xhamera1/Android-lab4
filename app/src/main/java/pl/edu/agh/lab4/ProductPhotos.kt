package pl.edu.agh.lab4

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import androidx.annotation.RequiresApi
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

class ProductPhotos(private val context: Context) {
    private val savedPhoto = AtomicFile(File(context.filesDir, "product-photo.png"))
    private val cameraDirectory = File(context.cacheDir, "product-camera")

    fun createCameraOutput(): File {
        if (!cameraDirectory.exists() && !cameraDirectory.mkdirs()) {
            throw IOException("Could not create the camera output directory.")
        }
        return File.createTempFile("product-", ".jpg", cameraDirectory)
    }

    fun cameraOutput(name: String): File = File(cameraDirectory, name)

    suspend fun load(): Bitmap? = withContext(Dispatchers.IO) {
        photoLock.withLock {
            try {
                savedPhoto.openRead().use { BitmapFactory.decodeStream(it) }
            } catch (_: FileNotFoundException) {
                null
            }
        }
    }

    fun demoPhotoNames(): List<String> = context.assets.list(DEMO_PHOTO_DIRECTORY)
        .orEmpty()
        .filter { it.substringAfterLast('.').lowercase() in DEMO_PHOTO_EXTENSIONS }
        .sorted()

    suspend fun save(uri: Uri): Bitmap = savePhoto {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            decodePhoto(ImageDecoder.createSource(context.contentResolver, uri))
        } else {
            decodeLegacyPhoto { openPhoto(uri) }
        }
    }

    suspend fun saveDemoPhoto(name: String): Bitmap = savePhoto {
        val assetPath = "$DEMO_PHOTO_DIRECTORY/$name"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            decodePhoto(ImageDecoder.createSource(context.assets, assetPath))
        } else {
            decodeLegacyPhoto { context.assets.open(assetPath) }
        }
    }

    private suspend fun savePhoto(decode: () -> Bitmap): Bitmap = withContext(Dispatchers.IO) {
        photoLock.withLock {
            val bitmap = decode()
            val stream = savedPhoto.startWrite()
            try {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                    throw IOException("Could not save the selected photo.")
                }
                savedPhoto.finishWrite(stream)
            } catch (error: IOException) {
                savedPhoto.failWrite(stream)
                throw error
            }
            bitmap
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun decodePhoto(source: ImageDecoder.Source): Bitmap =
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val width = info.size.width
            val height = info.size.height
            val longestSide = maxOf(width, height)
            if (longestSide > MAX_PHOTO_SIDE) {
                val scale = MAX_PHOTO_SIDE.toFloat() / longestSide
                decoder.setTargetSize(
                    (width * scale).roundToInt().coerceAtLeast(1),
                    (height * scale).roundToInt().coerceAtLeast(1)
                )
            }
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }

    private fun openPhoto(uri: Uri): InputStream =
        context.contentResolver.openInputStream(uri) ?: throw IOException("Photo unavailable.")

    private fun decodeLegacyPhoto(openStream: () -> InputStream): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openStream().use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Unreadable photo.")

        val options = BitmapFactory.Options().apply { inSampleSize = 1 }
        val longestSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (longestSide / options.inSampleSize > MAX_PHOTO_SIDE) {
            options.inSampleSize *= 2
        }
        val bitmap = openStream().use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IOException("Unreadable photo.")

        val orientation = try {
            openStream().use {
                ExifInterface(it).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                )
            }
        } catch (_: IOException) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val transform = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> transform.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> transform.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> transform.setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                transform.setRotate(90f)
                transform.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> transform.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                transform.setRotate(-90f)
                transform.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> transform.setRotate(-90f)
        }
        return if (transform.isIdentity) {
            bitmap
        } else {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, transform, true)
        }
    }

    private companion object {
        const val DEMO_PHOTO_DIRECTORY = "demo-photos"
        const val MAX_PHOTO_SIDE = 1_200
        val DEMO_PHOTO_EXTENSIONS = setOf("jpg", "jpeg", "png")
        val photoLock = Mutex()
    }
}
