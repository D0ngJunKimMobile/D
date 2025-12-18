package com.daangn.app.imagelist.presentation.vm

import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.daangn.app.abcmm.presentation.vm.BaseViewModel
import com.daangn.app.imagelist.presentation.service.repository.ImageListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ImageListViewModel @Inject constructor(
    repository: ImageListRepository
) : BaseViewModel<Any, Any>() {
    val items = repository.getImageList()
        .cachedIn(viewModelScope)

    override fun processIntent(intent: Any) {
        // No Op.
    }
}