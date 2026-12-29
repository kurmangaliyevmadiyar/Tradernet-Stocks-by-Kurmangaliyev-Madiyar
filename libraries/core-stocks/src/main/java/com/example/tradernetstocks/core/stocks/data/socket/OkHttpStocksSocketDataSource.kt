package com.example.tradernetstocks.core.stocks.data.socket

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.OkHttpClient
import okhttp3.Request

class OkHttpStocksSocketDataSource(
    private val okHttpClient: OkHttpClient,
    private val url: String,
) : StocksSocketDataSource {

    override fun connect(subscription: String): Flow<String> = callbackFlow {
        val listener = StocksWebSocketListener(
            subscription = subscription,
            onMessage = ::trySend,
            onTerminated = ::close,
        )
        val webSocket = okHttpClient.newWebSocket(
            Request.Builder().url(url).build(),
            listener,
        )

        awaitClose { webSocket.close(NORMAL_CLOSURE_CODE, null) }
    }.buffer(Channel.UNLIMITED)

    private companion object {
        const val NORMAL_CLOSURE_CODE = 1000
    }
}
