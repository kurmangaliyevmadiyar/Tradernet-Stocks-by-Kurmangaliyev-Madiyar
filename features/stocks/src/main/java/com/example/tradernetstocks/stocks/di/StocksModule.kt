package com.example.tradernetstocks.stocks.di

import android.os.SystemClock
import com.example.tradernetstocks.stocks.presentation.StockFormatter
import com.example.tradernetstocks.stocks.presentation.StockItemsReducer
import com.example.tradernetstocks.stocks.presentation.StocksVM
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val stocksModule = module {
    factory {
        StockFormatter()
    }

    factory {
        StockItemsReducer(clock = SystemClock::elapsedRealtime)
    }

    viewModel {
        StocksVM(
            stocksRepository = get(),
            stocksSettings = get(),
            stockItemsReducer = get(),
        )
    }
}
