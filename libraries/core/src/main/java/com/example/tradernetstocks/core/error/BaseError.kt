package com.example.tradernetstocks.core.error

sealed class BaseError

data object NetworkError : BaseError()

data class ApiError(
    val code: Int,
    val message: String? = null,
) : BaseError()

data object UnexpectedError : BaseError()
