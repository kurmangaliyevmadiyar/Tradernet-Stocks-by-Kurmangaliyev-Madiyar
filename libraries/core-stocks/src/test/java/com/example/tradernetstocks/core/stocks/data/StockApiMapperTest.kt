package com.example.tradernetstocks.core.stocks.data

import com.example.tradernetstocks.core.stocks.domain.Stock
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

class StockApiMapperTest {

    private val stockApi = mockk<StockApi>()
    private val mapper = StockApiMapper()

    @Before
    fun setUp() {
        every { stockApi.ticker } returns "AAPL.US"
        every { stockApi.name } returns "Apple Inc."
        every { stockApi.lastTradeExchange } returns "FIX"
        every { stockApi.lastTradePrice } returns BigDecimal("344.8")
        every { stockApi.change } returns BigDecimal("0.03")
        every { stockApi.changePercent } returns BigDecimal("0.02")
        every { stockApi.minStep } returns BigDecimal("0.01")
    }

    @Test
    fun `Maps all fields`() {
        assertEquals(
            Stock(
                ticker = "AAPL.US",
                name = "Apple Inc.",
                exchange = "FIX",
                lastPrice = BigDecimal("344.8"),
                change = BigDecimal("0.03"),
                changePercent = BigDecimal("0.02"),
                minStep = BigDecimal("0.01"),
                logoUrl = "https://tradernet.com/logos/get-logo-by-ticker?ticker=aapl.us",
            ),
            mapper.map(stockApi),
        )
    }

    @Test
    fun `Missing texts become empty`() {
        every { stockApi.name } returns null
        every { stockApi.lastTradeExchange } returns null

        val stock = mapper.map(stockApi)

        assertEquals("", stock.name)
        assertEquals("", stock.exchange)
    }
}
