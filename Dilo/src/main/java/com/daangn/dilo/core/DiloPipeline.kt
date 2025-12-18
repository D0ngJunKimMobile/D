package com.daangn.dilo.core

import android.content.Context
import com.daangn.dilo.cache.BitmapCache
import com.daangn.dilo.cache.DefaultBitmapCacheFactory
import com.daangn.dilo.cache.DefaultDiskCacheFactory
import com.daangn.dilo.cache.DiskCache
import com.daangn.dilo.cache.IBitmapCacheFactory
import com.daangn.dilo.cache.IDiskCacheFactory
import com.daangn.dilo.decode.BitmapDecoder
import com.daangn.dilo.decode.DataSource
import com.daangn.dilo.decode.ErrorImageResult
import com.daangn.dilo.decode.IImageResult
import com.daangn.dilo.decode.SuccessImageResult
import com.daangn.dilo.fetch.NetworkClient
import com.daangn.dilo.fetch.NetworkFetcher
import com.daangn.dilo.request.Disposable
import com.daangn.dilo.request.RequestInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import kotlin.coroutines.CoroutineContext

internal class DiloPipeline(context: Context, config: DiloPipelineConfig) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val client = OkHttpClient()
    private val components: DiloPipelineComponents

    init {
        val diskCache = runBlocking(scope.coroutineContext + Dispatchers.IO) {
            config.diskCacheFactory.create(context)
        }

        components = DiloPipelineComponents(
            mainContext = scope.coroutineContext,
            bitmapCache = config.bitmapCacheFactory.create(context),
            diskCache = diskCache,
            networkClient = NetworkClient(client)
        )
    }

    fun clearMemoryCache() {
        components.bitmapCache.clear()
    }

    fun clearDiskCache() {
        components.diskCache.clear()
    }

    fun trimMemory(ratio: Float) {
        components.bitmapCache.trim(ratio)
    }

    fun enqueue(requestInfo: RequestInfo): Disposable {
        val job = scope.async {
            execute(requestInfo)
        }
        return Disposable(job)
    }

    private suspend fun execute(requestInfo: RequestInfo): IImageResult {
        try {
            // 1. Bitmap Cache 접근
            var bitmap = components.bitmapCache.get(requestInfo.cacheKey)
            if (bitmap != null) {
                return SuccessImageResult(bitmap, DataSource.BITMAP_CACHE)
            }

            // 2. Fetch 시도
            val fetcher = NetworkFetcher(requestInfo, BitmapDecoder(), components)
            val result = withContext(Dispatchers.IO) { fetcher.fetch() }

            bitmap = result.bitmap
            if (bitmap == null) throw Exception()
            // 3. Bitmap Cache 저장.
            components.bitmapCache.put(requestInfo.cacheKey, bitmap)

            return SuccessImageResult(bitmap, result.dataSource)
        } catch (e: Exception) {
            return ErrorImageResult(null, e)
        }
    }
}

class DiloPipelineConfig(
    val bitmapCacheFactory: IBitmapCacheFactory = DefaultBitmapCacheFactory(),
    val diskCacheFactory: IDiskCacheFactory = DefaultDiskCacheFactory()
)

internal data class DiloPipelineComponents(
    val mainContext: CoroutineContext,
    val bitmapCache: BitmapCache,
    val diskCache: DiskCache,
    val networkClient: NetworkClient
)