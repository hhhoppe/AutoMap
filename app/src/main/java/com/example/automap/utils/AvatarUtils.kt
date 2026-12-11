package com.example.automap.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt

object AvatarUtils {
    fun createAvatarBitmap(name: String): Bitmap {
        val size = 120
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            isAntiAlias = true
            val colors = listOf("#FF5722", "#2196F3", "#4CAF50", "#9C27B0", "#FFC107")
            val index = if (name.isNotEmpty()) name.first().code % colors.size else 0
            color = colors[index].toColorInt()
        }

        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

        paint.color = Color.WHITE
        paint.textSize = 60f
        paint.textAlign = Paint.Align.CENTER
        val firstLetter = if (name.isNotEmpty()) name.substring(0, 1).uppercase() else "U"

        val yPos = (size / 2f) - ((paint.descent() + paint.ascent()) / 2f)
        canvas.drawText(firstLetter, size / 2f, yPos, paint)

        return bitmap
    }
}