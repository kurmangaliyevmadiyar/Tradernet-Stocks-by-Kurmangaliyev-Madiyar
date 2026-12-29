package com.example.tradernetstocks.stocks.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.livedata.observeAsState
import com.example.tradernetstocks.core.ui.compose.theme.TradernetTheme
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class StocksActivity : ComponentActivity() {

    private val stocksVM: StocksVM by viewModel()
    private val stockFormatter: StockFormatter by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TradernetTheme {
                StocksScreen(
                    state = stocksVM.state.observeAsState(),
                    stockFormatter = stockFormatter,
                    onRetryClick = stocksVM::onRetryClick,
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        stocksVM.onStart()
    }

    override fun onStop() {
        super.onStop()
        stocksVM.onStop()
    }
}
