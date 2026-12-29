package com.example.tradernetstocks.core.network.extensions

import com.example.tradernetstocks.core.error.BaseError
import com.example.tradernetstocks.core.error.NetworkError
import com.example.tradernetstocks.core.error.UnexpectedError
import java.io.IOException

fun Throwable.mapFailure(): BaseError = when (this) {
    is IOException -> NetworkError
    else -> UnexpectedError
}
