package com.daangn.dilo.cache

import com.jakewharton.disklrucache.DiskLruCache
import java.io.File

class DiskCache(
    val directory: File,
    val maxSize: Long
) {
    private val cache = DiskLruCache.open(
        directory,
        1,
        1,
        maxSize,
    )

    fun openSnapshot(key: CacheKey): DiskLruCache.Snapshot? = try {
        cache.get(key.key)
    } catch (_: Exception) {
        null
    }

    fun openEditor(key: CacheKey): DiskLruCache.Editor? = try {
        cache.edit(key.key)
    } catch (_: Exception) {
        null
    }

    fun clear() {
        cache.directory.listFiles()?.forEach { it.delete() }
    }
}

