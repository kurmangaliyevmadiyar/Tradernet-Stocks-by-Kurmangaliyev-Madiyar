package com.example.tradernetstocks.stocks.presentation

import com.example.tradernetstocks.core.stocks.domain.Stock
import com.example.tradernetstocks.stocks.presentation.StockHighlight.Direction
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

class StockItemsReducerTest {

    private val clock = mockk<() -> Long>()
    private val oldStock = mockk<Stock>()
    private val newStock = mockk<Stock>()
    private val oldHighlight = mockk<StockHighlight>()
    private val oldItem = mockk<StockItem>()
    private val items = mapOf("SBER" to oldItem)

    private val reducer = StockItemsReducer(clock)

    @Before
    fun setUp() {
        every { clock() } returns 5_000L
        every { oldItem.stock } returns oldStock
        every { oldItem.highlight } returns oldHighlight
        every { oldStock.lastPrice } returns BigDecimal("100")
        every { newStock.ticker } returns "SBER"
        every { newStock.lastPrice } returns BigDecimal("100")
    }

    @Test
    fun `New stock has no highlight`() {
        val result = reducer.reduce(emptyMap(), listOf(newStock))

        assertEquals(mapOf("SBER" to StockItem(newStock)), result)
    }

    @Test
    fun `Price growth gives up highlight`() {
        every { newStock.lastPrice } returns BigDecimal("101")

        assertEquals(StockHighlight(Direction.Up, startedAtMs = 5_000L), getHighlight())
    }

    @Test
    fun `Price decline gives down highlight`() {
        every { newStock.lastPrice } returns BigDecimal("99")

        assertEquals(StockHighlight(Direction.Down, startedAtMs = 5_000L), getHighlight())
    }

    @Test
    fun `Same price keeps old highlight`() {
        every { newStock.lastPrice } returns BigDecimal("100.00")

        assertSame(oldHighlight, getHighlight())
    }

    @Test
    fun `Other items are not changed`() {
        every { newStock.ticker } returns "GAZP"

        val result = reducer.reduce(items, listOf(newStock))

        assertEquals(mapOf("SBER" to oldItem, "GAZP" to StockItem(newStock)), result)
    }

    private fun getHighlight(): StockHighlight? =
        reducer.reduce(items, listOf(newStock)).getValue("SBER").highlight
}
