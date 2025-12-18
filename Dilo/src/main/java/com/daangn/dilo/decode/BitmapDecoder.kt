package com.daangn.dilo.decode

import android.graphics.BitmapFactory
import com.daangn.dilo.core.MAX_BITMAP_SIZE
import java.io.InputStream

internal class BitmapDecoder() {

    fun decode(getInputStream: () -> InputStream?): BitmapImage? {
        val option = BitmapFactory.Options()

        getInputStream()?.use {
            option.inJustDecodeBounds = true
            BitmapFactory.decodeStream(it, null, option)
            option.inSampleSize = calculateInSampleSize(option)
        }

        val bitmap = getInputStream()?.use {
            option.inJustDecodeBounds = false
            BitmapFactory.decodeStream(it, null, option)
        }

        return if (bitmap != null) {
            BitmapImage(bitmap, option.inSampleSize > 1)
        } else {
            null
        }
    }

    private fun calculateInSampleSize(option: BitmapFactory.Options): Int {
        var inSampleSize = 1

        val srcWidth = option.outWidth
        val srcHeight = option.outHeight

        val maxSize = maxOf(srcWidth, srcHeight)

        if (maxSize > MAX_BITMAP_SIZE) {
            while (maxSize / (inSampleSize * 2) >= MAX_BITMAP_SIZE) {
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }
}