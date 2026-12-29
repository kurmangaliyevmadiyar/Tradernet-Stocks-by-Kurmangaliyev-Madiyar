package com.example.tradernetstocks.core.stocks.data.socket

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import okhttp3.Response
import okhttp3.WebSocket
import org.junit.Test
import java.io.IOException

class StocksWebSocketListenerTest {

    private val webSocket = mockk<WebSocket>()
    private val response = mockk<Response>()
    private val onMessage = mockk<(String) -> Unit>(relaxed = true)
    private val onTerminated = mockk<(Throwable) -> Unit>(relaxed = true)

    private val listener = StocksWebSocketListener(
        subscription = "subscription",
        onMessage = onMessage,
        onTerminated = onTerminated,
    )

    @Test
    fun `Open sends subscription`() {
        every { webSocket.send("subscription") } returns true

        listener.onOpen(webSocket, response)

        verify { webSocket.send("subscription") }
    }

    @Test
    fun `Message is forwarded`() {
        listener.onMessage(webSocket, "hello")

        verify { onMessage("hello") }
    }

    @Test
    fun `Closing closes socket`() {
        every { webSocket.close(1001, null) } returns true

        listener.onClosing(webSocket, 1001, "going away")

        verify { webSocket.close(1001, null) }
        verify(exactly = 0) { onTerminated(any()) }
    }

    @Test
    fun `Closed socket terminates with exception`() {
        listener.onClosed(webSocket, 1000, "bye")

        verify { onTerminated(any<IOException>()) }
    }

    @Test
    fun `Failure is forwarded`() {
        val error = mockk<IOException>()

        listener.onFailure(webSocket, error, null)

        verify { onTerminated(error) }
    }
}
