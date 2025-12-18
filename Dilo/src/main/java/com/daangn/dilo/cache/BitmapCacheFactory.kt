package com.daangn.dilo.cache

import android.content.Context
import com.daangn.dilo.core.defaultMemoryCacheSizePercent
import com.daangn.dilo.core.totalAvailableMemoryBytes

interface IBitmapCacheFactory {
    fun create(context: Context): BitmapCache
}

class DefaultBitmapCacheFactory : IBitmapCacheFactory {
    override fun create(context: Context): BitmapCache {
        val maxSize =
            (context.defaultMemoryCacheSizePercent() * context.totalAvailableMemoryBytes()).toInt()

        return BitmapCache(maxSize = maxSize) { _, bitmap ->
            bitmap.byteCount / 1024
        }
    }

}