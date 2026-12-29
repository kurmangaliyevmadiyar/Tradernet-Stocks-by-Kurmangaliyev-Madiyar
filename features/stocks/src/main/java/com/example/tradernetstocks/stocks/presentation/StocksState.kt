package com.example.tradernetstocks.stocks.presentation

import com.example.tradernetstocks.core.stocks.domain.Stock

data class StocksState(
    val items: List<StockItem>,
)

data class StockItem(
    val stock: Stock,
    val highlight: StockHighlight? = null,
)

data class StockHighlight(
    val direction: Direction,
    val startedAtMs: Long,
) {
    enum class Direction {
        Up,
        Down,
    }
}
