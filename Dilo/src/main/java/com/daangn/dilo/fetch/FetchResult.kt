package com.daangn.dilo.fetch

import com.daangn.dilo.decode.BitmapImage
import com.daangn.dilo.decode.DataSource

internal class FetchResult(
    val bitmap: BitmapImage?,
    val dataSource: DataSource
)