package com.example.tradernetstocks.core.stocks.data.top

import com.example.tradernetstocks.core.stocks.domain.TopSecuritiesRequest
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class TopSecuritiesRequestApiMapperTest {

    private val request = mockk<TopSecuritiesRequest>()

    @Test
    fun `Request is mapped to api command`() {
        every { request.type } returns "stocks"
        every { request.exchange } returns "russia"
        every { request.gainers } returns 0
        every { request.limit } returns 30

        assertEquals(
            TopSecuritiesRequestApi(
                cmd = "getTopSecurities",
                params = TopSecuritiesRequestApi.ParamsApi(
                    type = "stocks",
                    exchange = "russia",
                    gainers = 0,
                    limit = 30,
                ),
            ),
            TopSecuritiesRequestApiMapper().map(request),
        )
    }
}
