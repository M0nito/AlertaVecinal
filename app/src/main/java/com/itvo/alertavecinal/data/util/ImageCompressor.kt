package com.itvo.alertavecinal.data.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import javax.inject.Inject

/**
 * Reduce la foto (cámara o galería) a máx. 1280 px y JPEG calidad 75,
 * corrige la rotación y la guarda en el almacenamiento interno de la app.
 * Devuelve la ruta del archivo comprimido.
 */
class ImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /** [source] puede ser un content:// Uri (cámara/galería) o una ruta absoluta. */
    suspend fun compress(source: String, fileName: String): String = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openStream(source).use { BitmapFactory.decodeStream(it, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "No se pudo leer la imagen: $source" }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight)
        }
        val decoded = openStream(source).use { BitmapFactory.decodeStream(it, null, options) }
            ?: error("No se pudo decodificar la imagen: $source")

        val finalBitmap = decoded
            .scaledToMax(MAX_DIMENSION_PX)
            .rotated(readRotationDegrees(source))

        val directory = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
        val output = File(directory, "$fileName.jpg")
        FileOutputStream(output).use { finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }

        output.absolutePath
    }

    private fun openStream(source: String): InputStream? =
        if (source.startsWith("/")) FileInputStream(source)
        else context.contentResolver.openInputStream(Uri.parse(source))

    private fun sampleSizeFor(width: Int, height: Int): Int {
        var sample = 1
        while (width / (sample * 2) >= MAX_DIMENSION_PX && height / (sample * 2) >= MAX_DIMENSION_PX) {
            sample *= 2
        }
        return sample
    }

    private fun Bitmap.scaledToMax(maxPx: Int): Bitmap {
        val largest = maxOf(width, height)
        if (largest <= maxPx) return this
        val scale = maxPx.toFloat() / largest
        return Bitmap.createScaledBitmap(this, (width * scale).toInt(), (height * scale).toInt(), true)
    }

    private fun readRotationDegrees(source: String): Int = runCatching {
        openStream(source).use { input ->
            val exif = ExifInterface(requireNotNull(input))
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        }
    }.getOrDefault(0)

    private fun Bitmap.rotated(degrees: Int): Bitmap {
        if (degrees == 0) return this
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
    }

    companion object {
        private const val MAX_DIMENSION_PX = 1280
        private const val JPEG_QUALITY = 75
        private const val PHOTOS_DIR = "report_photos"
    }
}