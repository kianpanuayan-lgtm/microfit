package com.macrofit.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class ProcessedImage(
    val jpegBytes: ByteArray,
    val base64Jpeg: String,
    val width: Int,
    val height: Int
)

sealed class ImageValidationError(message: String) : Exception(message) {
    class UnsupportedFormat(mime: String?) :
        ImageValidationError("Unsupported image format (${mime ?: "unknown"}). Please select a JPG, PNG, or WebP photo.")
    class InvalidImage(reason: String) :
        ImageValidationError("Could not read this image ($reason). Please capture or pick another photo.")
}

object ImageProcessor {

    private const val MAX_EDGE_PX = 1280
    private const val JPEG_QUALITY = 80
    private val SUPPORTED_MIME_TYPES = setOf(
        "image/jpeg",
        "image/jpg",
        "image/png",
        "image/webp",
        "image/heic",
        "image/heif"
    )

    suspend fun prepareForGemini(context: Context, uri: Uri): Result<ProcessedImage> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val mime = if (uri.scheme == "content") resolver.getType(uri) else guessMimeFromPath(uri.path)
                if (mime != null && mime.lowercase() !in SUPPORTED_MIME_TYPES) {
                    throw ImageValidationError.UnsupportedFormat(mime)
                }

                // Read image bounds first so we never OOM on 12MP+ camera photos.
                // Note: decodeStream returns null when inJustDecodeBounds = true, so check the stream itself.
                val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                val boundsStream = openStream(context, uri)
                    ?: throw ImageValidationError.InvalidImage("file unreadable")
                boundsStream.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOptions)
                }

                if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
                    throw ImageValidationError.InvalidImage("not a valid bitmap")
                }

                val sampleSize = calculateInSampleSize(
                    boundsOptions.outWidth,
                    boundsOptions.outHeight,
                    MAX_EDGE_PX
                )

                val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decodeStream = openStream(context, uri)
                    ?: throw ImageValidationError.InvalidImage("file unreadable")
                val decoded = decodeStream.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOptions)
                } ?: throw ImageValidationError.InvalidImage("decode failed")

                val orientation = openStream(context, uri)?.use { stream ->
                    runCatching {
                        ExifInterface(stream).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )
                    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
                } ?: ExifInterface.ORIENTATION_NORMAL

                val oriented = applyExifOrientation(decoded, orientation)
                if (oriented !== decoded) decoded.recycle()

                val resized = scaleDownToMaxEdge(oriented, MAX_EDGE_PX)
                if (resized !== oriented) oriented.recycle()

                val output = ByteArrayOutputStream()
                val compressed = resized.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
                val finalW = resized.width
                val finalH = resized.height
                resized.recycle()

                if (!compressed) {
                    throw ImageValidationError.InvalidImage("JPEG compression failed")
                }

                val bytes = output.toByteArray()
                ProcessedImage(
                    jpegBytes = bytes,
                    base64Jpeg = Base64.encodeToString(bytes, Base64.NO_WRAP),
                    width = finalW,
                    height = finalH
                )
            }
        }

    suspend fun savePersistentMealImage(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val processed = prepareForGemini(context, uri).getOrThrow()
                val dir = File(context.filesDir, "meal_images").apply { mkdirs() }
                val file = File(dir, "meal_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { it.write(processed.jpegBytes) }
                file.absolutePath
            }
        }

    fun createTempCaptureFile(context: Context): File {
        val dir = File(context.cacheDir, "temp_scans").apply { mkdirs() }
        return File(dir, "scan_${System.currentTimeMillis()}.jpg")
    }

    internal fun calculateInSampleSize(width: Int, height: Int, maxEdge: Int): Int {
        var sample = 1
        val longest = max(width, height)
        while (longest / (sample * 2) >= maxEdge) {
            sample *= 2
        }
        return sample
    }

    private fun scaleDownToMaxEdge(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= maxEdge) return bitmap
        val ratio = maxEdge.toFloat() / longest.toFloat()
        val newW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val newH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun openStream(context: Context, uri: Uri) =
        if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
            File(uri.path!!).takeIf { it.exists() }?.inputStream()
        } else {
            context.contentResolver.openInputStream(uri)
        }

    private fun guessMimeFromPath(path: String?): String? {
        val lower = path?.lowercase() ?: return null
        return when {
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
            lower.endsWith(".png") -> "image/png"
            lower.endsWith(".webp") -> "image/webp"
            lower.endsWith(".heic") -> "image/heic"
            lower.endsWith(".heif") -> "image/heif"
            lower.endsWith(".gif") -> "image/gif"
            lower.endsWith(".bmp") -> "image/bmp"
            lower.endsWith(".pdf") -> "application/pdf"
            else -> null
        }
    }
}
