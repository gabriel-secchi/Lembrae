package com.gma.lembrae.data.games

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.UUID

internal fun processSelectedImage(
    contentResolver: ContentResolver,
    uri: Uri,
    temporaryDirectory: File
): File {
    if (!temporaryDirectory.exists() && !temporaryDirectory.mkdirs()) {
        throw IOException("Could not create temporary image directory.")
    }

    val orientation = contentResolver.openInputStream(uri)?.use { input ->
        ExifInterface(input).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
    } ?: throw IOException("Could not read the selected image.")

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    val boundsInput = contentResolver.openInputStream(uri)
        ?: throw IOException("Could not read the selected image.")
    boundsInput.use { input ->
        BitmapFactory.decodeStream(input, null, bounds)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        throw IOException("The selected file is not a supported image.")
    }

    var sampleSize = 1
    while (maxOf(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > 2048) {
        sampleSize *= 2
    }
    val decoded = contentResolver.openInputStream(uri)?.use { input ->
        BitmapFactory.decodeStream(
            input,
            null,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        )
    } ?: throw IOException("Could not decode the selected image.")

    var oriented: Bitmap? = null
    var scaled: Bitmap? = null
    val temporaryFile = File(temporaryDirectory, ".${UUID.randomUUID()}.tmp")
    val resultFile = File(temporaryDirectory, "draft-${UUID.randomUUID()}.jpg")
    try {
        oriented = applyExifOrientation(decoded, orientation)
        val maxDimension = maxOf(oriented.width, oriented.height)
        scaled = if (maxDimension > MAX_IMAGE_SIDE) {
            val ratio = MAX_IMAGE_SIDE.toFloat() / maxDimension
            Bitmap.createScaledBitmap(
                oriented,
                (oriented.width * ratio).toInt().coerceAtLeast(1),
                (oriented.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            oriented
        }

        FileOutputStream(temporaryFile).use { output ->
            if (!scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)) {
                throw IOException("Could not compress the selected image.")
            }
            output.fd.sync()
        }
        if (!temporaryFile.renameTo(resultFile)) {
            throw IOException("Could not finalize the selected image.")
        }
        return resultFile
    } finally {
        if (scaled !== oriented) scaled?.recycle()
        if (oriented !== decoded) oriented?.recycle()
        decoded.recycle()
        if (temporaryFile.exists() && !temporaryFile.delete()) {
            Log.w(TAG, "Could not remove temporary image file: ${temporaryFile.name}")
        }
    }
}

private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    val width = bitmap.width.toFloat()
    val height = bitmap.height.toFloat()
    val transformed = when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> {
            matrix.setValues(floatArrayOf(-1f, 0f, width, 0f, 1f, 0f, 0f, 0f, 1f))
            true
        }

        ExifInterface.ORIENTATION_ROTATE_180 -> {
            matrix.setValues(floatArrayOf(-1f, 0f, width, 0f, -1f, height, 0f, 0f, 1f))
            true
        }

        ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
            matrix.setValues(floatArrayOf(1f, 0f, 0f, 0f, -1f, height, 0f, 0f, 1f))
            true
        }

        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.setValues(floatArrayOf(0f, 1f, 0f, 1f, 0f, 0f, 0f, 0f, 1f))
            true
        }

        ExifInterface.ORIENTATION_ROTATE_90 -> {
            matrix.setValues(floatArrayOf(0f, -1f, height, 1f, 0f, 0f, 0f, 0f, 1f))
            true
        }

        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.setValues(floatArrayOf(0f, -1f, height, -1f, 0f, width, 0f, 0f, 1f))
            true
        }

        ExifInterface.ORIENTATION_ROTATE_270 -> {
            matrix.setValues(floatArrayOf(0f, 1f, 0f, -1f, 0f, width, 0f, 0f, 1f))
            true
        }

        else -> false
    }
    return if (transformed) {
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } else {
        bitmap
    }
}

private const val MAX_IMAGE_SIDE = 1024
private const val JPEG_QUALITY = 85
private const val TAG = "SelectedImageProcessor"
