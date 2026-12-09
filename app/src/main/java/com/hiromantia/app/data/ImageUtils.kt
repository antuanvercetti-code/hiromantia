package com.hiromantia.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import java.io.File
import java.io.FileOutputStream

/** Штрих, нарисованный пальцем; точки нормированы в диапазон 0..1 относительно размера фото. */
data class DrawnStroke(
    val color: Color,
    val featureId: String,
    val points: List<Offset>
)

/** Загружает фото с уменьшением и учётом поворота из EXIF. Возвращает null при ошибке. */
fun loadBitmap(context: Context, uri: Uri, maxSide: Int = 1600): Bitmap? {
    return try {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / sample > maxSide * 2 || bounds.outHeight / sample > maxSide * 2) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null

        val degrees: Float = try {
            resolver.openInputStream(uri)?.use { stream ->
                val orientation = ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
                when (orientation) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (e: Exception) {
            0f
        }

        val scale = minOf(1f, maxSide.toFloat() / maxOf(decoded.width, decoded.height))
        if (degrees == 0f && scale == 1f) {
            decoded
        } else {
            val matrix = Matrix().apply {
                postRotate(degrees)
                postScale(scale, scale)
            }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        }
    } catch (e: Exception) {
        null
    } catch (e: OutOfMemoryError) {
        null
    }
}

/** Накладывает штрихи на копию фото. */
fun renderAnnotated(source: Bitmap, strokes: List<DrawnStroke>): Bitmap {
    val out = source.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(out)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = maxOf(out.width, out.height) * 0.007f
    }
    for (stroke in strokes) {
        if (stroke.points.size < 2) continue
        paint.color = stroke.color.toArgb()
        val path = Path()
        stroke.points.forEachIndexed { i, p ->
            val x = p.x * out.width
            val y = p.y * out.height
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, paint)
    }
    return out
}

/** Сохраняет изображение во внутреннее хранилище приложения. Возвращает путь или null. */
fun saveReadingImage(context: Context, bitmap: Bitmap, id: Long): String? {
    return try {
        val dir = File(context.filesDir, "readings").apply { mkdirs() }
        val file = File(dir, "reading_$id.jpg")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        file.absolutePath
    } catch (e: Exception) {
        null
    }
}
