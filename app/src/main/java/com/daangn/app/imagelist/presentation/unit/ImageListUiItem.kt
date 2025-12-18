package com.daangn.app.imagelist.presentation.unit

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.daangn.app.R
import com.daangn.app.abcmm.presentation.ui.LazyItem
import com.daangn.dilo.ui.rememberDiloPainter

class ImageListUiItem(
    val imageUrl: String,
    val aspectRatio: Float
) : LazyItem<Any>() {
    @Composable
    override fun BuildItem(processIntent: (Any) -> Unit) {
        Image(
            painter = rememberDiloPainter(
                url = imageUrl,
                placeholder = ColorPainter(colorResource(R.color.gray_200))
            ),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
@Preview
private fun Preview() {
    ImageListUiItem("", 0.85f).BuildItem { }
}