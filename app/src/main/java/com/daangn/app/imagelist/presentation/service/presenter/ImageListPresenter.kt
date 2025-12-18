package com.daangn.app.imagelist.presentation.service.presenter

import com.daangn.app.abcmm.presentation.ui.LazyItem
import com.daangn.app.imagelist.data.entity.ImageListDto
import com.daangn.app.imagelist.presentation.unit.ImageListUiItem

class ImageListPresenter {

    fun mapToUiItem(dataList: List<ImageListDto>?): List<LazyItem<Any>> {
        if (dataList.isNullOrEmpty()) return emptyList()

        return dataList.mapNotNull { data ->
            val width = data.width ?: return@mapNotNull null
            val height = data.height ?: return@mapNotNull null
            if (width == 0 || height == 0) return@mapNotNull null
            if (data.downloadUrl.isNullOrEmpty()) return@mapNotNull null

            ImageListUiItem(data.downloadUrl, width.toFloat() / height.toFloat())
        }
    }
}