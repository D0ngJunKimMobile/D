package com.daangn.dilo

import android.content.ComponentCallbacks2
import android.content.Context
import com.daangn.dilo.core.DiloPipeline
import com.daangn.dilo.core.DiloPipelineConfig
import com.daangn.dilo.request.RequestInfo

object Dilo {
    internal const val DEBUG = false
    private lateinit var pipeline: DiloPipeline
    private var isInitialized = false
    fun initialize(context: Context, config: DiloPipelineConfig = DiloPipelineConfig()) {
        if (isInitialized) return
        isInitialized = true
        pipeline = DiloPipeline(context, config)
    }

    fun enqueue(requestInfo: RequestInfo) = pipeline.enqueue(requestInfo)

    fun clearMemoryCache() {
        pipeline.clearMemoryCache()
    }

    fun clearDiskCache() {
        pipeline.clearDiskCache()
    }

    fun trimMemory(level: Int) {
        val ratio = when (level) {
            ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE,
            ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> 0.5f

            ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL,
            ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN,
            ComponentCallbacks2.TRIM_MEMORY_BACKGROUND,
            ComponentCallbacks2.TRIM_MEMORY_MODERATE,
            ComponentCallbacks2.TRIM_MEMORY_COMPLETE -> 1f

            else -> 0f
        }
        pipeline.trimMemory(ratio)
    }
}