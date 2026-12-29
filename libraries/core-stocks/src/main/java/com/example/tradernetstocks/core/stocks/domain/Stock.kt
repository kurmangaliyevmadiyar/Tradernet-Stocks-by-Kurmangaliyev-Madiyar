package com.example.tradernetstocks.core.stocks.domain

import java.math.BigDecimal

data class Stock(
    val ticker: String,
    val name: String,
    val exchange: String,
    val lastPrice: BigDecimal?,
    val change: BigDecimal?,
    val changePercent: BigDecimal?,
    val minStep: BigDecimal?,
    val logoUrl: String,
)
