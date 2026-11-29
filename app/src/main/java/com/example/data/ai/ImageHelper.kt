package com.example.data.ai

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
import java.io.InputStream

object ImageHelper {

    private const val MAX_DIMENSION = 1280
    private const val JPEG_QUALITY = 85

    /**
     * Safely extracts the EXIF orientation tag from an image Uri using ExifInterface.
     * Gracefully falls back to ORIENTATION_NORMAL if metadata is missing, corrupted,
     * or unsupported (e.g. non-JPEG formats).
     */
    fun getExifOrientation(context: Context, uri: Uri): Int {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                getExifOrientation(inputStream)
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
    }

    /**
     * Extracts EXIF orientation tag from an input stream.
     * Normalizes missing or undefined tags to ORIENTATION_NORMAL.
     */
    fun getExifOrientation(inputStream: InputStream): Int {
        return try {
            val exif = ExifInterface(inputStream)
            val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            if (orientation == ExifInterface.ORIENTATION_UNDEFINED) {
                ExifInterface.ORIENTATION_NORMAL
            } else {
                orientation
            }
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
    }

    /**
     * Checks if the EXIF orientation swaps width and height dimensions
     * (rotations by 90/270 degrees or transpose/transverse).
     */
    fun isDimensionSwapped(orientation: Int): Boolean {
        return orientation == ExifInterface.ORIENTATION_ROTATE_90 ||
                orientation == ExifInterface.ORIENTATION_ROTATE_270 ||
                orientation == ExifInterface.ORIENTATION_TRANSPOSE ||
                orientation == ExifInterface.ORIENTATION_TRANSVERSE
    }

    /**
     * Computes the normalization transformation Matrix for all 8 standard EXIF orientations,
     * including rotation and mirroring.
     * Returns null if the orientation is NORMAL or UNDEFINED (no-op).
     */
    fun getExifTransformationMatrix(orientation: Int): Matrix? {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_NORMAL,
            ExifInterface.ORIENTATION_UNDEFINED -> return null

            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> {
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_180 -> {
                matrix.postRotate(180f)
            }
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.postScale(1f, -1f)
            }
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                // Transpose: rotate 90 degrees clockwise and flip horizontal
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> {
                matrix.postRotate(90f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                // Transverse: rotate 270 degrees clockwise and flip horizontal
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> {
                matrix.postRotate(270f)
            }
            else -> return null
        }
        return matrix
    }

    /**
     * Applies EXIF orientation to a Bitmap exactly once.
     * If the bitmap is already in normal orientation, it is returned as-is.
     */
    fun orientBitmap(bitmap: Bitmap, orientation: Int, recycleOriginal: Boolean = true): Bitmap {
        val matrix = getExifTransformationMatrix(orientation) ?: return bitmap
        return try {
            val transformed = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
            )
            if (recycleOriginal && transformed != bitmap && !bitmap.isRecycled) {
                bitmap.recycle()
            }
            transformed
        } catch (e: OutOfMemoryError) {
            bitmap
        } catch (e: Exception) {
            bitmap
        }
    }

    /**
     * Reads an image Uri, inspects its EXIF orientation, applies normalization exactly once,
     * downsamples/resizes preserving aspect ratio without distortion, and compresses to high-quality
     * JPEG Base64 for the Gemini multimodal API payload.
     */
    suspend fun prepareGeminiImagePart(context: Context, uri: Uri): GeminiPart? = withContext(Dispatchers.IO) {
        try {
            // 1. Read EXIF orientation metadata gracefully
            val orientation = getExifOrientation(context, uri)

            // 2. Decode raw bounds to determine required downsampling
            var inputStream: InputStream? = context.contentResolver.openInputStream(uri) ?: return@withContext null
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(inputStream, null, options)
            inputStream?.close()

            val rawWidth = options.outWidth
            val rawHeight = options.outHeight
            if (rawWidth <= 0 || rawHeight <= 0) {
                return@withContext null
            }

            // Account for swapped dimensions after EXIF rotation
            val isSwapped = isDimensionSwapped(orientation)
            val orientedWidth = if (isSwapped) rawHeight else rawWidth
            val orientedHeight = if (isSwapped) rawWidth else rawHeight

            // 3. Compute power-of-two sample size to prevent large heap allocations
            var sampleSize = 1
            while (orientedWidth / (sampleSize * 2) >= MAX_DIMENSION ||
                orientedHeight / (sampleSize * 2) >= MAX_DIMENSION
            ) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            inputStream = context.contentResolver.openInputStream(uri)
            val decodedBitmap = BitmapFactory.decodeStream(inputStream, null, decodeOptions)
            inputStream?.close()

            if (decodedBitmap == null) return@withContext null

            // 4. Normalize EXIF orientation on decoded pixels
            val orientedBitmap = orientBitmap(decodedBitmap, orientation, recycleOriginal = true)

            // 5. Final scale while strictly preserving aspect ratio
            val curW = orientedBitmap.width
            val curH = orientedBitmap.height
            val finalBitmap = if (curW > MAX_DIMENSION || curH > MAX_DIMENSION) {
                val scale = minOf(MAX_DIMENSION.toFloat() / curW, MAX_DIMENSION.toFloat() / curH)
                val targetW = (curW * scale).toInt().coerceAtLeast(1)
                val targetH = (curH * scale).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(orientedBitmap, targetW, targetH, true).also {
                    if (it != orientedBitmap && !orientedBitmap.isRecycled) {
                        orientedBitmap.recycle()
                    }
                }
            } else {
                orientedBitmap
            }

            // 6. Compress normalized upright pixels to JPEG
            val outputStream = ByteArrayOutputStream()
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
            if (!finalBitmap.isRecycled) {
                finalBitmap.recycle()
            }

            val bytes = outputStream.toByteArray()
            val base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP)

            GeminiPart(
                inlineData = GeminiBlob(
                    mimeType = "image/jpeg",
                    data = base64Data
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

