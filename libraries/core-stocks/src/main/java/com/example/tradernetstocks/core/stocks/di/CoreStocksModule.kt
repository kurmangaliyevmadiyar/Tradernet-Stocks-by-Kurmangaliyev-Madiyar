package com.example.tradernetstocks.core.stocks.di

import com.example.tradernetstocks.core.network.extensions.createWebService
import com.example.tradernetstocks.core.stocks.data.DefaultStocksRepository
import com.example.tradernetstocks.core.stocks.data.StockApiMapper
import com.example.tradernetstocks.core.stocks.data.StockApiMerger
import com.example.tradernetstocks.core.stocks.data.StocksNetworkDataSource
import com.example.tradernetstocks.core.stocks.data.socket.OkHttpStocksSocketDataSource
import com.example.tradernetstocks.core.stocks.data.socket.StocksSocketDataSource
import com.example.tradernetstocks.core.stocks.data.socket.StocksSocketMessageParser
import com.example.tradernetstocks.core.stocks.data.top.TopSecuritiesRequestApiMapper
import com.example.tradernetstocks.core.stocks.domain.StocksRepository
import org.koin.dsl.bind
import org.koin.dsl.module

private const val TRADERNET_BASE_URL = "https://tradernet.com/"
private const val TRADERNET_SOCKET_URL = "wss://wss.tradernet.com/"

val coreStocksModule = module {
    single {
        createWebService<StocksNetworkDataSource>(
            baseUrl = TRADERNET_BASE_URL,
            okHttpClient = get(),
            gson = get(),
        )
    }

    single {
        OkHttpStocksSocketDataSource(
            okHttpClient = get(),
            url = TRADERNET_SOCKET_URL,
        )
    } bind StocksSocketDataSource::class

    factory {
        StocksSocketMessageParser(
            gson = get(),
        )
    }

    factory {
        StockApiMerger()
    }

    factory {
        StockApiMapper()
    }

    factory {
        TopSecuritiesRequestApiMapper()
    }

    factory {
        DefaultStocksRepository(
            gson = get(),
            stocksSocketDataSource = get(),
            stocksNetworkDataSource = get(),
            stocksSocketMessageParser = get(),
            stockApiMerger = get(),
            stockApiMapper = get(),
            topSecuritiesRequestApiMapper = get(),
        )
    } bind StocksRepository::class
}
