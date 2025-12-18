package com.daangn.dilo.cache

import androidx.annotation.FloatRange
import androidx.collection.lruCache
import com.daangn.dilo.decode.BitmapImage

class BitmapCache(
    maxSize: Int,
    sizeOf: (CacheKey, BitmapImage) -> Int
) {
    private val cache = lruCache(
        maxSize = maxSize,
        sizeOf = sizeOf,
        onEntryRemoved = { evicted, _, oldValue, _ ->
            if (evicted) {
                oldValue.dispose()
            }
        }
    )

    fun get(key: CacheKey): BitmapImage? = cache[key]

    fun put(key: CacheKey, value: BitmapImage) = cache.put(key, value)

    fun clear() {
        cache.evictAll()
    }

    fun trim(@FloatRange(from = 0.0, to = 1.0) ratio: Float) {
        if (ratio <= 0f) return
        if (ratio >= 1f) {
            clear()
            return
        }

        val currentSize = cache.size()
        val targetSize = currentSize * (1 - ratio).toInt()

        if (targetSize < currentSize) {
            cache.trimToSize(targetSize)
        }
    }
}