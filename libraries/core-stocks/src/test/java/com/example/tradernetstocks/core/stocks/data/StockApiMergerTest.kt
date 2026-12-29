package com.example.tradernetstocks.core.stocks.data

import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

class StockApiMergerTest {

    private val current = mockk<StockApi>()
    private val update = mockk<StockApi>()
    private val merger = StockApiMerger()

    @Before
    fun setUp() {
        every { current.ticker } returns "SBER"
        every { current.name } returns "Сбербанк"
        every { current.lastTradeExchange } returns "MCX"
        every { current.lastTradePrice } returns BigDecimal("274.67")
        every { current.previousClosePrice } returns BigDecimal("274.06")
        every { current.change } returns BigDecimal("0.61")
        every { current.changePercent } returns BigDecimal("0.22")
        every { current.minStep } returns BigDecimal("0.01")

        every { update.ticker } returns "SBER"
        every { update.name } returns null
        every { update.lastTradeExchange } returns null
        every { update.lastTradePrice } returns null
        every { update.previousClosePrice } returns null
        every { update.change } returns null
        every { update.changePercent } returns null
        every { update.minStep } returns null
    }

    @Test
    fun `First update is taken as is`() {
        assertSameFields(current, merger.merge(current = null, update = current))
    }

    @Test
    fun `Empty update keeps known fields`() {
        assertSameFields(current, merger.merge(current = current, update = update))
    }

    @Test
    fun `Update overrides known fields`() {
        assertSameFields(current, merger.merge(current = update, update = current))
    }

    @Test
    fun `Change is calculated from close price`() {
        every { update.lastTradePrice } returns BigDecimal("275.01")

        val merged = merger.merge(current = current, update = update)

        assertEquals(BigDecimal("275.01"), merged.lastTradePrice)
        assertEquals(BigDecimal("0.95"), merged.change)
        assertEquals(BigDecimal("0.35"), merged.changePercent)
    }

    @Test
    fun `Calculated change is preferred over server change`() {
        every { update.lastTradePrice } returns BigDecimal("275.01")
        every { update.change } returns BigDecimal("0.62")
        every { update.changePercent } returns BigDecimal("0.23")

        val merged = merger.merge(current = current, update = update)

        assertEquals(BigDecimal("0.95"), merged.change)
        assertEquals(BigDecimal("0.35"), merged.changePercent)
    }

    @Test
    fun `Server change is used without close price`() {
        every { current.previousClosePrice } returns null
        every { update.change } returns BigDecimal("0.95")
        every { update.changePercent } returns BigDecimal("0.35")

        val merged = merger.merge(current = current, update = update)

        assertEquals(BigDecimal("0.95"), merged.change)
        assertEquals(BigDecimal("0.35"), merged.changePercent)
    }

    @Test
    fun `Zero close price is ignored`() {
        every { current.previousClosePrice } returns BigDecimal.ZERO
        every { update.lastTradePrice } returns BigDecimal("275.01")

        val merged = merger.merge(current = current, update = update)

        assertEquals(BigDecimal("0.61"), merged.change)
        assertEquals(BigDecimal("0.22"), merged.changePercent)
    }

    private fun assertSameFields(expected: StockApi, actual: StockApi) {
        assertEquals(expected.ticker, actual.ticker)
        assertEquals(expected.name, actual.name)
        assertEquals(expected.lastTradeExchange, actual.lastTradeExchange)
        assertEquals(expected.lastTradePrice, actual.lastTradePrice)
        assertEquals(expected.previousClosePrice, actual.previousClosePrice)
        assertEquals(expected.change, actual.change)
        assertEquals(expected.changePercent, actual.changePercent)
        assertEquals(expected.minStep, actual.minStep)
    }
}
