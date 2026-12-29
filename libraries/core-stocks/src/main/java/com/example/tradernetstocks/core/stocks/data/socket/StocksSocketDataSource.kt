package com.example.tradernetstocks.core.stocks.data.socket

import kotlinx.coroutines.flow.Flow

interface StocksSocketDataSource {

    fun connect(subscription: String): Flow<String>
}
