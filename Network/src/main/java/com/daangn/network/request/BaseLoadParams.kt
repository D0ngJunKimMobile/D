package com.daangn.network.request

abstract class BaseLoadParams<Params> {
    abstract val page: Int

    abstract fun increment(): Params
    abstract fun decrement(): Params
}