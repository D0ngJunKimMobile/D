package com.daangn.dilo.decode

sealed interface IImageResult {
    val image: BitmapImage?
}

class SuccessImageResult(
    override val image: BitmapImage?,
    val dataSource: DataSource,
) : IImageResult

class ErrorImageResult(
    override val image: BitmapImage?,
    val throwable: Throwable
) : IImageResult