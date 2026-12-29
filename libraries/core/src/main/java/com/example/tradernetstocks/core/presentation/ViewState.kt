package com.example.tradernetstocks.core.presentation

import com.example.tradernetstocks.core.error.BaseError

sealed class ViewState<out T : Any> {
    data object Loading : ViewState<Nothing>()
    data class Data<T : Any>(val data: T) : ViewState<T>()
    data class Error(val error: BaseError) : ViewState<Nothing>()
}
