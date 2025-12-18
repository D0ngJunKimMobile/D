package com.daangn.app.abcmm.presentation.unit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.daangn.app.abcmm.presentation.ui.LazyItem

class FooterLoadingUiItem<Intent : Any> : LazyItem<Intent>() {
    @Composable
    override fun BuildItem(processIntent: (Intent) -> Unit) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
@Preview
private fun Preview() {
    FooterLoadingUiItem<Any>().BuildItem { }
}