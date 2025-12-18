package com.daangn.dilo.cache

import android.content.Context
import com.daangn.dilo.core.totalAvailableDiskBytes
import java.io.File

interface IDiskCacheFactory {
    suspend fun create(context: Context): DiskCache
}

class DefaultDiskCacheFactory : IDiskCacheFactory {
    companion object Companion {
        const val CACHE_DIR_NAME = "dilo_disk_cache"
    }

    override suspend fun create(context: Context): DiskCache {
        val file = File(context.cacheDir.path + File.separator + CACHE_DIR_NAME)
        val maxSize = file.toPath().totalAvailableDiskBytes()

        return DiskCache(
            directory = file,
            maxSize = maxSize
        )
    }
}