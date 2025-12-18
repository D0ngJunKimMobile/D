package com.daangn.app.imagelist.presentation.service.datasource

import androidx.paging.PagingState
import com.daangn.app.abcmm.presentation.ui.LazyItem
import com.daangn.app.imagelist.data.entity.ImageListDto
import com.daangn.app.imagelist.data.request.ImageListLoadParams
import com.daangn.app.imagelist.data.request.ReqImageList
import com.daangn.app.imagelist.presentation.service.presenter.ImageListPresenter
import com.daangn.network.datasource.BasePagingDataSource
import okhttp3.Headers

class ImageListDataSource(private val presenter: ImageListPresenter) :
    BasePagingDataSource<ImageListLoadParams, List<ImageListDto>, LazyItem<Any>>() {
    override val request = ReqImageList()

    override fun getRefreshKey(state: PagingState<ImageListLoadParams, LazyItem<Any>>): ImageListLoadParams {
        return ImageListLoadParams(1)
    }

    override fun hasNextPage(headers: Headers, body: List<ImageListDto>?): Boolean {
        val link = headers["link"]
        return if (link.isNullOrEmpty()) false else link.contains("next")
    }

    override fun onParse(
        params: ImageListLoadParams?,
        body: List<ImageListDto>?
    ): List<LazyItem<Any>> {
        return presenter.mapToUiItem(body)
    }
}
