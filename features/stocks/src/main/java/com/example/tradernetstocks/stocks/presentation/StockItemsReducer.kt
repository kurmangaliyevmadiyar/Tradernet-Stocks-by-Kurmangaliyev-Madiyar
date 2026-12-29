package com.example.tradernetstocks.stocks.presentation

import com.example.tradernetstocks.core.stocks.domain.Stock
import com.example.tradernetstocks.stocks.presentation.StockHighlight.Direction

class StockItemsReducer(
    private val clock: () -> Long,
) {

    fun reduce(
        items: Map<String, StockItem>,
        stocks: List<Stock>,
    ): Map<String, StockItem> {
        return items + stocks.associate { stock ->
            stock.ticker to StockItem(
                stock = stock,
                highlight = getHighlight(items[stock.ticker], stock),
            )
        }
    }

    private fun getHighlight(item: StockItem?, stock: Stock): StockHighlight? {
        val oldPrice = item?.stock?.lastPrice ?: return null
        val newPrice = stock.lastPrice ?: return null

        return when {
            newPrice > oldPrice -> StockHighlight(direction = Direction.Up, startedAtMs = clock())
            newPrice < oldPrice -> StockHighlight(direction = Direction.Down, startedAtMs = clock())
            else -> item.highlight
        }
    }
}
