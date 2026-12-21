package com.example.features.parallel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object CustomIconHelper {
    private const val DIR_NAME = "custom_icons"
    private const val MAX_DIM = 256

    suspend fun saveCustomIcon(context: Context, appId: String, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
            val decoded = input.use { BitmapFactory.decodeStream(it) } ?: return@withContext null
            val scaled = scaleDown(decoded, MAX_DIM)
            val target = File(dir, "$appId.jpg")
            FileOutputStream(target).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            if (scaled != decoded) decoded.recycle()
            target.absolutePath
        }.getOrNull()
    }

    fun loadBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun deleteCustomIcon(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching { File(path).delete() }
    }

    private fun scaleDown(source: Bitmap, maxSize: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxSize && height <= maxSize) return source
        val ratio = width.toFloat() / height.toFloat()
        val (newW, newH) = if (ratio > 1f) {
            maxSize to (maxSize / ratio).toInt().coerceAtLeast(1)
        } else {
            (maxSize * ratio).toInt().coerceAtLeast(1) to maxSize
        }
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }

    val iconPaletteColors: List<Long> = listOf(
        0xFF1877F2,
        0xFFD62976,
        0xFF25D366,
        0xFFFF4500,
        0xFF7C3AED,
        0xFF0EA5E9,
        0xFFE11D48,
        0xFFF59E0B,
        0xFF10B981,
        0xFF475569
    )
}
