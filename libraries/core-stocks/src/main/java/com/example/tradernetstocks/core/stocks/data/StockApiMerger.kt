package com.example.tradernetstocks.core.stocks.data

import java.math.BigDecimal
import java.math.RoundingMode

class StockApiMerger {

    fun merge(
        current: StockApi?,
        update: StockApi,
    ): StockApi = StockApi().apply {
        ticker = update.ticker ?: current?.ticker
        name = update.name ?: current?.name
        lastTradeExchange = update.lastTradeExchange ?: current?.lastTradeExchange
        lastTradePrice = update.lastTradePrice ?: current?.lastTradePrice
        previousClosePrice = update.previousClosePrice ?: current?.previousClosePrice
        change = getChange(price = lastTradePrice, closePrice = previousClosePrice)
            ?: update.change
            ?: current?.change
        changePercent = getChangePercent(change = change, closePrice = previousClosePrice)
            ?: update.changePercent
            ?: current?.changePercent
        minStep = update.minStep ?: current?.minStep
    }

    private fun getChange(price: BigDecimal?, closePrice: BigDecimal?): BigDecimal? {
        if (price == null || closePrice == null || closePrice.signum() <= 0) return null

        return price - closePrice
    }

    private fun getChangePercent(change: BigDecimal?, closePrice: BigDecimal?): BigDecimal? {
        if (change == null || closePrice == null || closePrice.signum() <= 0) return null

        return (change * HUNDRED).divide(closePrice, PERCENT_SCALE, RoundingMode.HALF_UP)
    }

    private companion object {
        val HUNDRED = BigDecimal(100)
        const val PERCENT_SCALE = 2
    }
}
