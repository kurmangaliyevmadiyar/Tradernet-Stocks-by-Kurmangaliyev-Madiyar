package com.example.tradernetstocks.core.stocks.domain

data class TopSecuritiesRequest(
    val type: String = "stocks",
    val exchange: String = "russia",
    val gainers: Int = 0,
    val limit: Int = 30,
)
