package com.example.tradernetstocks.core.stocks.domain

import com.example.tradernetstocks.core.domain.Response
import kotlinx.coroutines.flow.Flow

interface StocksRepository {

    fun observeStocks(
        tickers: List<String>,
    ): Flow<Response<List<Stock>>>

    suspend fun getTopSecurities(
        request: TopSecuritiesRequest,
    ): Response<List<String>>
}
