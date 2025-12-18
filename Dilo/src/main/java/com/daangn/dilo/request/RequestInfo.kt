package com.daangn.dilo.request

import com.daangn.dilo.cache.CacheKey

class RequestInfo(
    val url: String
) {
    val cacheKey = CacheKey(url)
}