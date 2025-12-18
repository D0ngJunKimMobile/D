package com.daangn.dilo.fetch

import com.daangn.dilo.cache.CacheKey
import com.daangn.dilo.cache.DiskCache
import com.daangn.dilo.core.DiloPipelineComponents
import com.daangn.dilo.decode.BitmapDecoder
import com.daangn.dilo.decode.BitmapImage
import com.daangn.dilo.decode.DataSource
import com.daangn.dilo.request.RequestInfo
import com.jakewharton.disklrucache.DiskLruCache
import okio.BufferedSource
import okio.buffer
import okio.sink

internal class NetworkFetcher(
    private val requestInfo: RequestInfo,
    private val decoder: BitmapDecoder,
    config: DiloPipelineComponents
) {
    companion object {
        private const val IO_INDEX_IMAGE_BYTES = 0
    }

    private val networkClient: NetworkClient = config.networkClient
    private val diskCache: DiskCache = config.diskCache
    private val diskCacheKey: CacheKey = requestInfo.cacheKey

    suspend fun fetch(): FetchResult {
        val snapshot = diskCache.openSnapshot(diskCacheKey)

        // 1. Disk Cache 접근 시도
        if (snapshot != null) {
            return FetchResult(
                bitmap = readFromDiskCache(),
                dataSource = DataSource.DISK_CACHE
            )
        }

        // 2. Network 접근
        val networkRequest = requestInfo.toNetworkRequest()
        return networkClient.execute(networkRequest) {
            writeToDiskCache(snapshot, it.source)

            FetchResult(
                bitmap = readFromDiskCache(),
                dataSource = DataSource.NETWORK
            )
        }
    }

    private fun readFromDiskCache(): BitmapImage? {
        return try {
            decoder.decode {
                diskCache.openSnapshot(diskCacheKey)?.getInputStream(IO_INDEX_IMAGE_BYTES)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun writeToDiskCache(
        snapshot: DiskLruCache.Snapshot?,
        source: BufferedSource
    ) {
        val editor = if (snapshot != null) {
            snapshot.close()
            snapshot.edit()
        } else {
            diskCache.openEditor(diskCacheKey)
        } ?: return

        try {
            source.use { src ->
                editor.newOutputStream(IO_INDEX_IMAGE_BYTES).use { out ->
                    out.sink().buffer().use { sink ->
                        sink.writeAll(src)
                    }
                }
            }
            editor.commit()
        } catch (_: Exception) {
            editor.abortUnlessCommitted()
        }
    }

    private fun RequestInfo.toNetworkRequest(): NetworkRequest {
        return NetworkRequest(url, cacheKey)
    }
}