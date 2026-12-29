package com.example.tradernetstocks.stocks.presentation

import com.example.tradernetstocks.core.stocks.domain.Stock
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class StockFormatterTest {

    private val stock = mockk<Stock>()
    private val formatter = StockFormatter()

    @Test
    fun `Price is rounded to min step`() {
        assertEquals(BigDecimal("201.73"), formatter.roundToStep(BigDecimal("201.734"), BigDecimal("0.01")))
        assertEquals(BigDecimal("201.74"), formatter.roundToStep(BigDecimal("201.735"), BigDecimal("0.01")))
        assertEquals(BigDecimal("10.5"), formatter.roundToStep(BigDecimal("10.3"), BigDecimal("0.5")))
        assertEquals(BigDecimal("1230"), formatter.roundToStep(BigDecimal("1234"), BigDecimal("10")))
        assertEquals(BigDecimal("0.05430"), formatter.roundToStep(BigDecimal("0.0543"), BigDecimal("0.00001")))
    }

    @Test
    fun `Price without valid step is not rounded`() {
        assertEquals(BigDecimal("0.21076"), formatter.roundToStep(BigDecimal("0.21076"), null))
        assertEquals(BigDecimal("201.7"), formatter.roundToStep(BigDecimal("201.7"), BigDecimal.ZERO))
    }

    @Test
    fun `Price has signed change`() {
        every { stock.lastPrice } returns BigDecimal("201.73")
        every { stock.minStep } returns BigDecimal("0.01")

        every { stock.change } returns BigDecimal("1.73")
        assertEquals("201.73 ( +1.73 )", formatter.formatPrice(stock))

        every { stock.change } returns BigDecimal("-1.73")
        assertEquals("201.73 ( -1.73 )", formatter.formatPrice(stock))

        every { stock.change } returns BigDecimal("-0.001")
        assertEquals("201.73 ( 0.00 )", formatter.formatPrice(stock))
    }

    @Test
    fun `Long decimals are grouped`() {
        every { stock.lastPrice } returns BigDecimal("0.21076")
        every { stock.minStep } returns BigDecimal("0.00001")
        every { stock.change } returns BigDecimal("0.00688")

        assertEquals("0.210\u00A076 ( +0.006\u00A088 )", formatter.formatPrice(stock))
    }

    @Test
    fun `Price without change`() {
        every { stock.lastPrice } returns BigDecimal("201.73")
        every { stock.minStep } returns BigDecimal("0.01")
        every { stock.change } returns null

        assertEquals("201.73", formatter.formatPrice(stock))
    }

    @Test
    fun `Missing price shows placeholder`() {
        every { stock.lastPrice } returns null

        assertEquals(StockFormatter.PLACEHOLDER, formatter.formatPrice(stock))
    }

    @Test
    fun `Change percent has sign and two decimals`() {
        every { stock.changePercent } returnsMany listOf(
            BigDecimal("3.369"),
            BigDecimal("-0.22"),
            BigDecimal("0"),
            null,
        )

        assertEquals("+3.37%", formatter.formatChangePercent(stock))
        assertEquals("-0.22%", formatter.formatChangePercent(stock))
        assertEquals("0.00%", formatter.formatChangePercent(stock))
        assertEquals(StockFormatter.PLACEHOLDER, formatter.formatChangePercent(stock))
    }

    @Test
    fun `Subtitle joins exchange and name`() {
        every { stock.exchange } returns "MCX"
        every { stock.name } returns "ФСК ЕЭС ао"
        assertEquals("MCX | ФСК ЕЭС ао", formatter.formatSubtitle(stock))

        every { stock.exchange } returns ""
        assertEquals("ФСК ЕЭС ао", formatter.formatSubtitle(stock))
    }

    @Test
    fun `Sign follows change percent`() {
        every { stock.changePercent } returns BigDecimal("0.01")
        assertEquals(StockFormatter.Sign.Positive, formatter.getChangeSign(stock))

        every { stock.changePercent } returns BigDecimal("-0.01")
        assertEquals(StockFormatter.Sign.Negative, formatter.getChangeSign(stock))

        every { stock.changePercent } returns BigDecimal("0.00")
        assertEquals(StockFormatter.Sign.Zero, formatter.getChangeSign(stock))

        every { stock.changePercent } returns null
        assertEquals(StockFormatter.Sign.Zero, formatter.getChangeSign(stock))
    }
}
