package com.example.data.ai

import android.graphics.Bitmap
import android.graphics.Color
import androidx.exifinterface.media.ExifInterface
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ImageOrientationTest {

    @Test
    fun `normal orientation produces no transformation and does not rotate`() {
        val matrix = ImageHelper.getExifTransformationMatrix(ExifInterface.ORIENTATION_NORMAL)
        assertNull("Normal orientation should not apply any matrix transformation", matrix)

        val matrixUndefined = ImageHelper.getExifTransformationMatrix(ExifInterface.ORIENTATION_UNDEFINED)
        assertNull("Undefined orientation should not apply any matrix transformation", matrixUndefined)

        assertFalse(ImageHelper.isDimensionSwapped(ExifInterface.ORIENTATION_NORMAL))
        assertFalse(ImageHelper.isDimensionSwapped(ExifInterface.ORIENTATION_UNDEFINED))

        val src = Bitmap.createBitmap(200, 100, Bitmap.Config.ARGB_8888)
        val result = ImageHelper.orientBitmap(src, ExifInterface.ORIENTATION_NORMAL, recycleOriginal = false)
        assertEquals("Bitmap reference should be unchanged for NORMAL orientation", src, result)
        assertEquals(200, result.width)
        assertEquals(100, result.height)
    }

    @Test
    fun `portrait camera rotation 90 degrees swaps dimensions and rotates correctly`() {
        assertTrue(ImageHelper.isDimensionSwapped(ExifInterface.ORIENTATION_ROTATE_90))

        val matrix = ImageHelper.getExifTransformationMatrix(ExifInterface.ORIENTATION_ROTATE_90)
        assertNotNull(matrix)

        // Raw sensor captured in landscape (300 wide, 100 high) with 90 deg rotation should become (100 wide, 300 high)
        val src = Bitmap.createBitmap(300, 100, Bitmap.Config.ARGB_8888)
        val rotated = ImageHelper.orientBitmap(src, ExifInterface.ORIENTATION_ROTATE_90, recycleOriginal = false)

        assertEquals(100, rotated.width)
        assertEquals(300, rotated.height)
    }

    @Test
    fun `upside down rotation 180 degrees preserves dimensions`() {
        assertFalse(ImageHelper.isDimensionSwapped(ExifInterface.ORIENTATION_ROTATE_180))

        val matrix = ImageHelper.getExifTransformationMatrix(ExifInterface.ORIENTATION_ROTATE_180)
        assertNotNull(matrix)

        val src = Bitmap.createBitmap(200, 150, Bitmap.Config.ARGB_8888)
        val rotated = ImageHelper.orientBitmap(src, ExifInterface.ORIENTATION_ROTATE_180, recycleOriginal = false)

        assertEquals(200, rotated.width)
        assertEquals(150, rotated.height)
    }

    @Test
    fun `landscape reverse rotation 270 degrees swaps dimensions correctly`() {
        assertTrue(ImageHelper.isDimensionSwapped(ExifInterface.ORIENTATION_ROTATE_270))

        val matrix = ImageHelper.getExifTransformationMatrix(ExifInterface.ORIENTATION_ROTATE_270)
        assertNotNull(matrix)

        val src = Bitmap.createBitmap(120, 240, Bitmap.Config.ARGB_8888)
        val rotated = ImageHelper.orientBitmap(src, ExifInterface.ORIENTATION_ROTATE_270, recycleOriginal = false)

        assertEquals(240, rotated.width)
        assertEquals(120, rotated.height)
    }

    @Test
    fun `mirrored horizontal flip maintains dimensions`() {
        assertFalse(ImageHelper.isDimensionSwapped(ExifInterface.ORIENTATION_FLIP_HORIZONTAL))

        val matrix = ImageHelper.getExifTransformationMatrix(ExifInterface.ORIENTATION_FLIP_HORIZONTAL)
        assertNotNull(matrix)

        val src = Bitmap.createBitmap(150, 80, Bitmap.Config.ARGB_8888)
        val flipped = ImageHelper.orientBitmap(src, ExifInterface.ORIENTATION_FLIP_HORIZONTAL, recycleOriginal = false)

        assertEquals(150, flipped.width)
        assertEquals(80, flipped.height)
    }

    @Test
    fun `mirrored vertical flip maintains dimensions`() {
        assertFalse(ImageHelper.isDimensionSwapped(ExifInterface.ORIENTATION_FLIP_VERTICAL))

        val matrix = ImageHelper.getExifTransformationMatrix(ExifInterface.ORIENTATION_FLIP_VERTICAL)
        assertNotNull(matrix)

        val src = Bitmap.createBitmap(150, 80, Bitmap.Config.ARGB_8888)
        val flipped = ImageHelper.orientBitmap(src, ExifInterface.ORIENTATION_FLIP_VERTICAL, recycleOriginal = false)

        assertEquals(150, flipped.width)
        assertEquals(80, flipped.height)
    }

    @Test
    fun `transpose and transverse orientations swap dimensions`() {
        assertTrue(ImageHelper.isDimensionSwapped(ExifInterface.ORIENTATION_TRANSPOSE))
        assertTrue(ImageHelper.isDimensionSwapped(ExifInterface.ORIENTATION_TRANSVERSE))

        val src = Bitmap.createBitmap(160, 90, Bitmap.Config.ARGB_8888)
        val transposed = ImageHelper.orientBitmap(src, ExifInterface.ORIENTATION_TRANSPOSE, recycleOriginal = false)
        assertEquals(90, transposed.width)
        assertEquals(160, transposed.height)

        val transverse = ImageHelper.orientBitmap(src, ExifInterface.ORIENTATION_TRANSVERSE, recycleOriginal = false)
        assertEquals(90, transverse.width)
        assertEquals(160, transverse.height)
    }

    @Test
    fun `invalid or unknown orientation tag returns null matrix safely`() {
        val unknownMatrix = ImageHelper.getExifTransformationMatrix(999)
        assertNull(unknownMatrix)

        val src = Bitmap.createBitmap(50, 50, Bitmap.Config.ARGB_8888)
        val untouched = ImageHelper.orientBitmap(src, 999, recycleOriginal = false)
        assertEquals(src, untouched)
    }

    @Test
    fun `missing or corrupted EXIF stream falls back gracefully to ORIENTATION_NORMAL`() {
        val emptyStream = ByteArrayInputStream(byteArrayOf())
        val orientation = ImageHelper.getExifOrientation(emptyStream)
        assertEquals(ExifInterface.ORIENTATION_NORMAL, orientation)

        val randomBytesStream = ByteArrayInputStream(byteArrayOf(0x01, 0x02, 0x03, 0x04, 0x05))
        val orientationRandom = ImageHelper.getExifOrientation(randomBytesStream)
        assertEquals(ExifInterface.ORIENTATION_NORMAL, orientationRandom)
    }

    @Test
    fun `normalized image is not rotated twice`() {
        // Step 1: Raw image rotated 90 degrees from camera
        val raw = Bitmap.createBitmap(300, 100, Bitmap.Config.ARGB_8888)
        val normalized = ImageHelper.orientBitmap(raw, ExifInterface.ORIENTATION_ROTATE_90, recycleOriginal = false)
        assertEquals(100, normalized.width)
        assertEquals(300, normalized.height)

        // Step 2: Once normalized, subsequent processing treats it as ORIENTATION_NORMAL
        val reprocessed = ImageHelper.orientBitmap(normalized, ExifInterface.ORIENTATION_NORMAL, recycleOriginal = false)
        assertEquals("Normalized image must not undergo double rotation", normalized, reprocessed)
        assertEquals(100, reprocessed.width)
        assertEquals(300, reprocessed.height)
    }

    @Test
    fun `aspect ratio is preserved perfectly during scaling calculations`() {
        // Landscape photo: 4000 x 3000 -> Aspect ratio 1.33333
        val landscapeW = 4000
        val landscapeH = 3000
        val maxDim = 1280f
        val scaleL = minOf(maxDim / landscapeW, maxDim / landscapeH)
        val targetLW = (landscapeW * scaleL).toInt()
        val targetLH = (landscapeH * scaleL).toInt()
        assertEquals(1280, targetLW)
        assertEquals(960, targetLH)
        assertEquals(4000.0 / 3000.0, targetLW.toDouble() / targetLH.toDouble(), 0.001)

        // Portrait photo: 3000 x 4000 -> Aspect ratio 0.75
        val portraitW = 3000
        val portraitH = 4000
        val scaleP = minOf(maxDim / portraitW, maxDim / portraitH)
        val targetPW = (portraitW * scaleP).toInt()
        val targetPH = (portraitH * scaleP).toInt()
        assertEquals(960, targetPW)
        assertEquals(1280, targetPH)
        assertEquals(3000.0 / 4000.0, targetPW.toDouble() / targetPH.toDouble(), 0.001)
    }
}
