package com.daangn.network.util

import android.webkit.CookieManager
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class CookieHandler : CookieJar {
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val cookies = arrayListOf<Cookie>()
        val hostCookies = CookieManager.getInstance().getCookie(url.host).orEmpty()

        hostCookies.split(";").mapNotNullTo(cookies) { cookie ->
            Cookie.parse(url, cookie)
        }

        return cookies
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        with(CookieManager.getInstance()) {
            for (cookie in cookies) {
                setCookie(url.host, cookie.toString())
            }
            flush()
        }
    }
}