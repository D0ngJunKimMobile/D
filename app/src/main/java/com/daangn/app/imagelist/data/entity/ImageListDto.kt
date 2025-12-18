package com.daangn.app.imagelist.data.entity

import com.google.gson.annotations.SerializedName

data class ImageListDto(
    val id: String?,
    val author: String?,
    val width: Int?,
    val height: Int?,
    val url: String?,
    @SerializedName("download_url")
    val downloadUrl: String?
)