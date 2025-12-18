package com.daangn.app.abcmm.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.daangn.app.abcmm.presentation.unit.FooterLoadingUiItem
import com.daangn.app.abcmm.presentation.unit.FooterSpaceUiItem
import com.daangn.app.abcmm.presentation.util.isTablet
import com.daangn.app.abcmm.presentation.vm.BaseViewModel

private const val COLUMN_COUNT_ON_TABLET = 4
private const val COLUMN_COUNT_ON_MOBILE = 2

enum class ListSpan(private val mobileSpanCount: Int, private val tabletSpanCount: Int) {
    FULL(COLUMN_COUNT_ON_MOBILE, COLUMN_COUNT_ON_TABLET),
    SINGLE(1, 1);

    companion object {
        fun getColumnCount(isTablet: Boolean) =
            if (isTablet) COLUMN_COUNT_ON_TABLET else COLUMN_COUNT_ON_MOBILE
    }

    fun getSpanCount(isTablet: Boolean) = if (isTablet) tabletSpanCount else mobileSpanCount
}

@Composable
fun <Intent : Any> LazyGrid(
    state: LazyGridState,
    viewModel: BaseViewModel<*, Intent>,
    pagingItems: LazyPagingItems<LazyItem<Intent>>,
    modifier: Modifier = Modifier,
    edgePadding: Dp = 16.dp,
    horizontalDividerPadding: Dp = 6.dp,
    verticalDividerPadding: Dp = 10.dp
) {
    val isTablet by rememberUpdatedState(isTablet())

    LazyVerticalGrid(
        columns = GridCells.Fixed(ListSpan.getColumnCount(isTablet = isTablet)),
        state = state,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = edgePadding),
        horizontalArrangement = Arrangement.spacedBy(horizontalDividerPadding),
        verticalArrangement = Arrangement.spacedBy(verticalDividerPadding),
        overscrollEffect = null
    ) {
        for (i in 0 until pagingItems.itemCount) {
            val item = pagingItems.peek(i) ?: continue

            if (item.isStickyable) {
                stickyHeader(
                    key = item.itemKey,
                    contentType = item::class
                ) {
                    ExpandLayout(edgePadding = edgePadding) {
                        pagingItems[i]?.BuildItem(processIntent = viewModel::processIntent)
                    }
                }
            } else {
                item(
                    key = item.itemKey,
                    contentType = item::class,
                    span = { GridItemSpan(item.span.getSpanCount(isTablet = isTablet)) }) {
                    pagingItems[i]?.BuildItem(processIntent = viewModel::processIntent)
                }
            }
        }
    }
}

@Composable
fun <Intent : Any> LazyStaggeredGrid(
    state: LazyStaggeredGridState,
    viewModel: BaseViewModel<*, Intent>,
    pagingItems: LazyPagingItems<LazyItem<Intent>>,
    modifier: Modifier = Modifier,
    edgePadding: Dp = 16.dp,
    horizontalDividerPadding: Dp = 6.dp,
    verticalDividerPadding: Dp = 10.dp,
    footerItem: LazyItem<Intent>? = null
) {
    val isTablet by rememberUpdatedState(isTablet())
    val isFooterLoading by rememberUpdatedState(pagingItems.loadState.append is LoadState.Loading)
    val defaultFooterItem: LazyItem<Intent> =
        if (isFooterLoading) {
            remember { FooterLoadingUiItem() }
        } else {
            remember { FooterSpaceUiItem() }
        }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(ListSpan.getColumnCount(isTablet = isTablet)),
        state = state,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = edgePadding),
        horizontalArrangement = Arrangement.spacedBy(horizontalDividerPadding),
        verticalItemSpacing = verticalDividerPadding,
        overscrollEffect = null
    ) {
        for (i in 0 until pagingItems.itemCount) {
            val item = pagingItems.peek(i) ?: continue

            item(
                key = item.itemKey,
                contentType = item::class,
                span = if (item.span == ListSpan.FULL) StaggeredGridItemSpan.FullLine else StaggeredGridItemSpan.SingleLane
            ) {
                pagingItems[i]?.BuildItem(processIntent = viewModel::processIntent)
            }
        }

        if (pagingItems.itemCount > 0) {
            (footerItem ?: defaultFooterItem).run {
                item(
                    key = itemKey,
                    contentType = this::class,
                    span = StaggeredGridItemSpan.FullLine
                ) {
                    BuildItem(viewModel::processIntent)
                }
            }
        }
    }
}

@Composable
private fun ExpandLayout(
    edgePadding: Dp,
    content: @Composable @UiComposable () -> Unit,
) {
    Layout(
        modifier = Modifier
            .fillMaxWidth(),
        content = content
    ) { measurables, constraints ->
        val placeable = measurables[0].measure(
            constraints.copy(
                minWidth = 0,
                minHeight = 0,
                maxWidth = constraints.maxWidth + (edgePadding * 2).roundToPx()
            )
        )
        layout(placeable.width, placeable.height) {
            placeable.placeRelative(0, 0)
        }
    }
}