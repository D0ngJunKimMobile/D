package com.daangn.network.datasource

import androidx.paging.PagingSource
import com.daangn.network.request.BaseLoadParams
import com.daangn.network.request.BaseRequest
import okhttp3.Headers
import retrofit2.awaitResponse

abstract class BasePagingDataSource<Params, Response, UiModel> :
    PagingSource<Params, UiModel>() where Params : BaseLoadParams<Params>, Response : Any, UiModel : Any {
    protected abstract val request: BaseRequest<Params, Response>

    abstract fun hasNextPage(headers: Headers, body: Response?): Boolean

    abstract fun onParse(params: Params?, body: Response?): List<UiModel>

    override suspend fun load(params: LoadParams<Params>): LoadResult<Params, UiModel> {
        try {
            val requestParam = params.key
            val page = requestParam?.page ?: 1
            val response = request.createCall(requestParam, params.loadSize).awaitResponse()

            if (response.isSuccessful) {
                val headers = response.headers()
                val body = response.body()
                val hasNext = hasNextPage(headers, body)

                return LoadResult.Page(
                    data = onParse(requestParam, body),
                    prevKey = if (page == 1) null else requestParam?.decrement(),
                    nextKey = if (hasNext) requestParam?.increment() else null
                )
            } else {
                throw Exception("Error ${response.code()}")
            }
        } catch (e: Exception) {
            return LoadResult.Error(e)
        }
    }
}