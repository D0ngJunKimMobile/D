package com.daangn.dilo.core

import android.app.ActivityManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.StatFs
import androidx.compose.ui.graphics.Color
import com.daangn.dilo.decode.DataSource
import java.nio.file.Path

// 수치 및 사이즈 계산법 Coil 참고.
internal const val MAX_BITMAP_SIZE = 256
private const val STANDARD_MEMORY_CACHE_SIZE_MULTIPLIER = 0.1
private const val LOW_MEMORY_CACHE_SIZE_MULTIPLIER = 0.05
private const val DEFAULT_MEMORY_CLASS_MEGABYTES = 256

private const val STANDARD_DISK_CACHE_SIZE_MULTIPLIER = 0.2
private const val MIN_MAX_SIZE_BYTES = 10L * 1024L * 1024L  // 10MB
private const val MAX_MAX_SIZE_BYTES = 250L * 1024L * 1024L // 250MB

internal fun Context.defaultMemoryCacheSizePercent(): Double {
    return try {
        val am = getSystemService(ActivityManager::class.java)
        if (am.isLowRamDevice) LOW_MEMORY_CACHE_SIZE_MULTIPLIER else STANDARD_MEMORY_CACHE_SIZE_MULTIPLIER
    } catch (_: Exception) {
        STANDARD_MEMORY_CACHE_SIZE_MULTIPLIER
    }
}

internal fun Context.totalAvailableMemoryBytes(): Long {
    val memoryClassMegabytes = try {
        val am = getSystemService(ActivityManager::class.java)
        val isLargeHeap = (applicationInfo.flags and ApplicationInfo.FLAG_LARGE_HEAP) != 0
        if (isLargeHeap) am.largeMemoryClass else am.memoryClass
    } catch (_: Exception) {
        DEFAULT_MEMORY_CLASS_MEGABYTES
    }
    return memoryClassMegabytes * 1024L * 1024L
}

internal fun Path.totalAvailableDiskBytes(): Long {
    return try {
        val stats = StatFs(toFile().apply { mkdir() }.absolutePath)
        val freeSpace = (stats.blockCountLong * stats.blockSizeLong) * STANDARD_DISK_CACHE_SIZE_MULTIPLIER

        freeSpace.toLong().coerceIn(MIN_MAX_SIZE_BYTES, MAX_MAX_SIZE_BYTES)
    } catch (_: Exception) {
        MIN_MAX_SIZE_BYTES
    }
}

internal fun DataSource?.toStateColor(): Color = when (this) {
    DataSource.BITMAP_CACHE -> Color.Green
    DataSource.DISK_CACHE -> Color.Magenta
    DataSource.NETWORK -> Color.Red
    null -> Color.Transparent
}
