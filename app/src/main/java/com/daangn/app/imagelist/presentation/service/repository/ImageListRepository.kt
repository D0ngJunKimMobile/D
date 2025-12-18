package com.daangn.app.imagelist.presentation.service.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.daangn.app.imagelist.data.request.ImageListLoadParams
import com.daangn.app.imagelist.presentation.service.datasource.ImageListDataSource
import com.daangn.app.imagelist.presentation.service.presenter.ImageListPresenter

class ImageListRepository {
    fun getImageList() = Pager(
        config = PagingConfig(
            pageSize = 40,
            prefetchDistance = 20,
            enablePlaceholders = false,
            initialLoadSize = 40
        ),
        initialKey = ImageListLoadParams(page = 1),
        pagingSourceFactory = { ImageListDataSource(ImageListPresenter()) })
        .flow
}