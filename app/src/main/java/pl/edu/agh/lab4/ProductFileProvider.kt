package pl.edu.agh.lab4

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

class ProductFileProvider : FileProvider() {
    companion object {
        fun uriFor(context: Context, file: File): Uri =
            FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    }
}
