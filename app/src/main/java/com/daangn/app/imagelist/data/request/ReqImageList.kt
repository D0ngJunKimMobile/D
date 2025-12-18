package com.daangn.app.imagelist.data.request

import com.daangn.app.imagelist.data.entity.ImageListDto
import com.daangn.network.request.BaseLoadParams
import com.daangn.network.request.BaseRequest
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

class ReqImageList : BaseRequest<ImageListLoadParams, List<ImageListDto>>() {
    override val domain: String = "https://picsum.photos/"
    override val path: String = Service.PATH

    override fun createCall(
        retrofit: Retrofit,
        params: ImageListLoadParams?,
        pageSize: Int
    ): Call<List<ImageListDto>> {
        return retrofit.create(Service::class.java).getCall((params?.page ?: 1).toString(), pageSize)
    }

    private interface Service {
        companion object {
            const val PATH = "v2/list"
        }

        @GET(PATH)
        fun getCall(
            @Query("page") page: String,
            @Query("limit") pageSize: Int
        ): Call<List<ImageListDto>>
    }
}

data class ImageListLoadParams(override val page: Int) : BaseLoadParams<ImageListLoadParams>() {

    override fun increment(): ImageListLoadParams = copy(page = page + 1)
    override fun decrement(): ImageListLoadParams = copy(page = page - 1)
}