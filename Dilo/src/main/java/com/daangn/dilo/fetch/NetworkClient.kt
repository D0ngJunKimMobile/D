package com.daangn.dilo.fetch

import com.daangn.dilo.cache.CacheKey
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.CompletionHandler
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Headers
import okhttp3.Request
import okhttp3.Response
import okio.BufferedSource
import okio.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal class NetworkClient(val callFactory: Call.Factory) {

    suspend fun <T> execute(
        request: NetworkRequest,
        block: suspend (NetworkResponse) -> T,
    ): T {
        return callFactory.newCall(request.toRequest()).await().use { response ->
            block(response.toNetworkResponse())
        }
    }

    private fun NetworkRequest.toRequest(): Request {
        return Request.Builder()
            .url(url)
            .method(method, null)
            .headers(headers.toHeaders())
            .build()
    }

    private fun Map<String, List<String>>.toHeaders(): Headers {
        val headers = Headers.Builder()
        for ((key, values) in this) {
            for (value in values) {
                headers.add(key, value)
            }
        }
        return headers.build()
    }

    private fun Response.toNetworkResponse(): NetworkResponse {
        return NetworkResponse(
            code = code,
            source = body.source(),
        )
    }

    private suspend fun Call.await(): Response {
        return suspendCancellableCoroutine { continuation ->
            val callback = ContinuationCallback(this, continuation)
            enqueue(callback)
            continuation.invokeOnCancellation(callback)
        }
    }

    private class ContinuationCallback(
        private val call: Call,
        private val continuation: CancellableContinuation<Response>
    ) : Callback, CompletionHandler {

        override fun onResponse(call: Call, response: Response) {
            continuation.resume(response)
        }

        override fun onFailure(call: Call, e: IOException) {
            if (!call.isCanceled()) {
                continuation.resumeWithException(e)
            }
        }

        override fun invoke(cause: Throwable?) {
            try {
                call.cancel()
            } catch (_: Throwable) {
            }
        }
    }
}

class NetworkRequest(
    val url: String,
    val cacheKey: CacheKey,
    val method: String = "GET",
    val headers: Map<String, List<String>> = emptyMap()
)

class NetworkResponse(
    val code: Int,
    val source: BufferedSource
)
