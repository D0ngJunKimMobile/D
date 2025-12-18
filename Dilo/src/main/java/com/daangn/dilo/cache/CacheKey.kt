package com.daangn.dilo.cache

import android.net.Uri

data class CacheKey(
    private val url: String
) {
    val key = with(Uri.parse(url)) {
        "$host$path"
            .replace(".", "")
            .replace("/", "")
    }
}