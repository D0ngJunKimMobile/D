package com.daangn.app.imagelist.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.stopScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.daangn.app.R
import com.daangn.app.abcmm.presentation.ui.LazyStaggeredGrid
import com.daangn.app.imagelist.presentation.service.repository.ImageListRepository
import com.daangn.app.imagelist.presentation.vm.ImageListViewModel
import kotlinx.coroutines.launch

@Composable
fun ImageListScreen(
    viewModel: ImageListViewModel = hiltViewModel()
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val items = viewModel.items.collectAsLazyPagingItems()
    val loadState = items.loadState
    val gridState = rememberLazyStaggeredGridState()

    Box(modifier = Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = loadState.refresh is LoadState.Loading && items.itemCount != 0,
            onRefresh = {
                scope.launch {
                    items.refresh()
                }
            },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyStaggeredGrid(
                state = gridState,
                viewModel = viewModel,
                pagingItems = items
            )
        }

        AnimatedVisibility(
            visible = gridState.firstVisibleItemIndex != 0,
            modifier = Modifier
                .align(Alignment.BottomEnd),
            enter = slideInVertically(
                animationSpec = tween(300),
                initialOffsetY = { it }) +
                    fadeIn(tween(300)),
            exit = slideOutVertically(
                animationSpec = tween(300),
                targetOffsetY = { it }) +
                    fadeOut(tween(300))
        ) {
            Button(
                onClick = {
                    scope.launch {
                        gridState.stopScroll()
                        gridState.animateScrollToItem(0)
                    }
                },
                modifier = Modifier
                    .padding(bottom = 24.dp, end = 24.dp)
                    .size(40.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(painter = painterResource(R.drawable.arrow_upward), contentDescription = null)
            }

        }

        if (loadState.refresh is LoadState.Loading && items.itemCount == 0) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
@Preview
private fun Preview() {
    ImageListScreen(ImageListViewModel(ImageListRepository()))
}