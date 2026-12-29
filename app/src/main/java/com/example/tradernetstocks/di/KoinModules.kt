package com.example.tradernetstocks.di

import com.example.tradernetstocks.BuildConfig
import com.example.tradernetstocks.core.network.di.coreNetworkModule
import com.example.tradernetstocks.core.stocks.di.coreStocksModule
import com.example.tradernetstocks.stocks.di.stocksModule
import com.example.tradernetstocks.stocks.presentation.StocksSettings
import org.koin.dsl.module

object KoinModules {

    val appModule = module {
        single {
            StocksSettings(
                useTopSecurities = BuildConfig.USE_TOP_SECURITIES,
            )
        }
    }

    val all = listOf(
        appModule,
        coreNetworkModule,
        coreStocksModule,
        stocksModule,
    )
}
