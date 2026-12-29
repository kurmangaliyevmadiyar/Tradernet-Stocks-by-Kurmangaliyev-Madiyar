package com.example.tradernetstocks.core.stocks.data

import com.example.tradernetstocks.core.domain.Mapper
import com.example.tradernetstocks.core.stocks.domain.Stock
import java.util.Locale

class StockApiMapper : Mapper<StockApi, Stock> {

    override fun map(from: StockApi): Stock {
        val ticker = from.ticker.orEmpty()

        return Stock(
            ticker = ticker,
            name = from.name.orEmpty(),
            exchange = from.lastTradeExchange.orEmpty(),
            lastPrice = from.lastTradePrice,
            change = from.change,
            changePercent = from.changePercent,
            minStep = from.minStep,
            logoUrl = LOGO_URL + ticker.lowercase(Locale.ROOT),
        )
    }

    companion object {
        private const val LOGO_URL = "https://tradernet.com/logos/get-logo-by-ticker?ticker="
    }
}
