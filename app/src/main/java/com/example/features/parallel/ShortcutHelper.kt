package com.example.features.parallel

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.core.database.ClonedAppEntity

object ShortcutHelper {
    const val EXTRA_LAUNCH_APP_ID = "com.example.onehub.EXTRA_LAUNCH_APP_ID"

    fun pinAppShortcut(context: Context, app: ClonedAppEntity): Boolean {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            return false
        }
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(EXTRA_LAUNCH_APP_ID, app.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val bitmap = CustomIconHelper.loadBitmap(app.customIconPath)
            ?: createBadgeBitmap(app.shortCode, app.brandColorHex.toInt())

        val shortcut = ShortcutInfoCompat.Builder(context, "onehub_${app.id}")
            .setShortLabel(app.name.take(20))
            .setLongLabel(app.name)
            .setIcon(IconCompat.createWithBitmap(bitmap))
            .setIntent(launchIntent)
            .build()

        return ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    }

    private fun createBadgeBitmap(shortCode: String, colorInt: Int): Bitmap {
        val size = 192
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorInt }
        canvas.drawRoundRect(RectF(8f, 8f, size - 8f, size - 8f), 46f, 46f, bgPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = if (shortCode.length > 2) 58f else 76f
        }
        val yPos = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(shortCode.take(3), size / 2f, yPos, textPaint)
        return bitmap
    }
}
