package com.example.tradernetstocks.stocks.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tradernetstocks.core.domain.Response
import com.example.tradernetstocks.core.domain.extractValueOrNull
import com.example.tradernetstocks.core.error.BaseError
import com.example.tradernetstocks.core.presentation.ViewState
import com.example.tradernetstocks.core.stocks.domain.DefaultStockTickers
import com.example.tradernetstocks.core.stocks.domain.Stock
import com.example.tradernetstocks.core.stocks.domain.StocksRepository
import com.example.tradernetstocks.core.stocks.domain.TopSecuritiesRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class StocksVM(
    private val stocksRepository: StocksRepository,
    private val stocksSettings: StocksSettings,
    private val stockItemsReducer: StockItemsReducer,
) : ViewModel() {

    private val _state = MutableLiveData<ViewState<StocksState>>(ViewState.Loading)
    val state: LiveData<ViewState<StocksState>> = _state

    private var _tickers: List<String>? = null
    private var _items: Map<String, StockItem> = emptyMap()
    private var _observeStocksJob: Job? = null
    private var _stopJob: Job? = null

    fun onStart() {
        _stopJob?.cancel()
        if (_observeStocksJob?.isActive == true) return

        _observeStocksJob = observeStocks()
    }

    fun onStop() {
        _stopJob = viewModelScope.launch {
            delay(STOP_DELAY_MS.milliseconds)
            _observeStocksJob?.cancel()
        }
    }

    fun onRetryClick() {
        _observeStocksJob?.cancel()
        _state.value = ViewState.Loading
        _observeStocksJob = observeStocks()
    }

    private fun observeStocks() = viewModelScope.launch {
        val tickers = _tickers ?: loadTickers().also { _tickers = it }

        stocksRepository
            .observeStocks(tickers)
            .collect { response ->
                when (response) {
                    is Response.Success -> onStocksChanged(stocks = response.data, tickers = tickers)
                    is Response.Failure -> onStocksFailed(response.data)
                }
            }
    }

    private suspend fun loadTickers(): List<String> {
        if (!stocksSettings.useTopSecurities)
            return DefaultStockTickers.tickers

        return stocksRepository
            .getTopSecurities(TopSecuritiesRequest())
            .extractValueOrNull()
            .orEmpty()
            .ifEmpty { DefaultStockTickers.tickers }
    }

    private fun onStocksChanged(
        stocks: List<Stock>,
        tickers: List<String>,
    ) {
        _items = stockItemsReducer.reduce(items = _items, stocks = stocks)
        _state.value = ViewState.Data(StocksState(items = tickers.mapNotNull(_items::get)))
    }

    private fun onStocksFailed(error: BaseError) {
        if (_state.value is ViewState.Data) return

        _state.value = ViewState.Error(error)
    }

    companion object {
        const val STOP_DELAY_MS = 5_000L
    }
}
