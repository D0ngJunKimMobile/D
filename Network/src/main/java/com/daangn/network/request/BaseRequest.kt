package com.daangn.network.request

import android.webkit.URLUtil
import androidx.annotation.CallSuper
import com.daangn.network.cache.RetrofitCache
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Retrofit

abstract class BaseRequest<Params, Response> where Params : BaseLoadParams<Params>, Response : Any {

    fun createCall(params: Params?, pageSize: Int): Call<Response> {
        var baseUrl = domain.trim()
        if (!URLUtil.isNetworkUrl(baseUrl)) {
            baseUrl = "https://$baseUrl"
        }
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/"
        }

        val retrofit = RetrofitCache.get(baseUrl, path, ::setupGson, ::setupOkHttp)

        return createCall(retrofit, params, pageSize)
    }

    protected abstract val domain: String
    protected abstract val path: String
    protected abstract fun createCall(retrofit: Retrofit, params: Params?, pageSize: Int): Call<Response>

    protected open fun setupGson(builder: GsonBuilder): GsonBuilder {
        return builder
    }

    @CallSuper
    protected open fun setupOkHttp(builder: OkHttpClient.Builder): OkHttpClient.Builder {
        return builder
    }
}