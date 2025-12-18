package com.daangn.app.abcmm.presentation.ui

import androidx.compose.runtime.Composable
import java.util.UUID

abstract class LazyItem<Intent : Any>(val span: ListSpan = ListSpan.SINGLE) {
    val itemKey = UUID.randomUUID().toString()
    open val isStickyable = false

    @Composable
    abstract fun BuildItem(processIntent: (Intent) -> Unit)
}