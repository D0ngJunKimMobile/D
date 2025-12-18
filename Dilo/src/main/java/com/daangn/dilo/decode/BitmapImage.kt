package com.daangn.dilo.decode

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap

class BitmapImage(
    private val bitmap: Bitmap,
    val isSampled: Boolean
) {
    val byteCount: Int = bitmap.allocationByteCount
    val intrinsicSize: Size = Size(bitmap.width.toFloat(), bitmap.height.toFloat())

    fun asImageBitmap() = bitmap.asImageBitmap().apply {
        prepareToDraw()
    }

    fun dispose() = bitmap.recycle()
}