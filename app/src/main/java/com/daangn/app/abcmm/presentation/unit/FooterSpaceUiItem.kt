package com.daangn.app.abcmm.presentation.unit

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.daangn.app.abcmm.presentation.ui.LazyItem

class FooterSpaceUiItem<Intent : Any> : LazyItem<Intent>() {

    @Composable
    override fun BuildItem(processIntent: (Intent) -> Unit) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        )
    }
}

@Composable
@Preview
private fun Preview() {
    FooterSpaceUiItem<Any>().BuildItem { }
}