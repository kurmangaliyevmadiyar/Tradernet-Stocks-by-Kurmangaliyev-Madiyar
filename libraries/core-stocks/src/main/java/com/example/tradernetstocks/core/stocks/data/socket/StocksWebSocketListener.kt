package com.example.tradernetstocks.core.stocks.data.socket

import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.io.IOException

internal class StocksWebSocketListener(
    private val subscription: String,
    private val onMessage: (String) -> Unit,
    private val onTerminated: (Throwable) -> Unit,
) : WebSocketListener() {

    override fun onOpen(webSocket: WebSocket, response: Response) {
        webSocket.send(subscription)
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        onMessage(text)
    }

    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
        webSocket.close(code, null)
    }

    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        onTerminated(IOException("Socket closed: $code $reason"))
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        onTerminated(t)
    }
}
