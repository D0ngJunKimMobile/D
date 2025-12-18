package com.daangn.dilo.request

import com.daangn.dilo.decode.IImageResult
import kotlinx.coroutines.Deferred

class Disposable(
    val job: Deferred<IImageResult>
) {
    fun dispose() {
        if (!job.isActive) return
        job.cancel()
    }
}