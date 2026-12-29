package com.example.tradernetstocks.core.stocks.data

import com.example.tradernetstocks.core.domain.Response
import com.example.tradernetstocks.core.network.extensions.mapFailure
import com.example.tradernetstocks.core.network.extensions.tryMapSuspended
import com.example.tradernetstocks.core.stocks.data.socket.StocksSocketDataSource
import com.example.tradernetstocks.core.stocks.data.socket.StocksSocketMessageParser
import com.example.tradernetstocks.core.stocks.data.top.TopSecuritiesRequestApiMapper
import com.example.tradernetstocks.core.stocks.domain.Stock
import com.example.tradernetstocks.core.stocks.domain.StocksRepository
import com.example.tradernetstocks.core.stocks.domain.TopSecuritiesRequest
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlin.coroutines.CoroutineContext
import kotlin.time.Duration.Companion.milliseconds

class DefaultStocksRepository(
    private val gson: Gson,
    private val stocksSocketDataSource: StocksSocketDataSource,
    private val stocksNetworkDataSource: StocksNetworkDataSource,
    private val stocksSocketMessageParser: StocksSocketMessageParser,
    private val stockApiMerger: StockApiMerger,
    private val stockApiMapper: StockApiMapper,
    private val topSecuritiesRequestApiMapper: TopSecuritiesRequestApiMapper,
    private val ioContext: CoroutineContext = Dispatchers.IO,
) : StocksRepository {

    override fun observeStocks(
        tickers: List<String>,
    ): Flow<Response<List<Stock>>> {
        val snapshots = mutableMapOf<String, StockApi>()

        return stocksSocketDataSource
            .connect(stocksSocketMessageParser.createSubscription(tickers))
            .map { message -> mergeStocks(snapshots, message) }
            .filter { stocks -> stocks.isNotEmpty() }
            .map<List<Stock>, Response<List<Stock>>> { stocks -> Response.Success(stocks) }
            .retryWhen { cause, _ ->
                emit(Response.Failure(cause.mapFailure()))
                delay(RECONNECT_DELAY_MS.milliseconds)
                true
            }
            .flowOn(ioContext)
    }

    override suspend fun getTopSecurities(
        request: TopSecuritiesRequest,
    ): Response<List<String>> = tryMapSuspended(
        request = {
            stocksNetworkDataSource.getTopSecurities(
                query = gson.toJson(topSecuritiesRequestApiMapper.map(request)),
            )
        },
        mapSuccess = { it.tickers.orEmpty() },
    )

    private fun mergeStocks(
        snapshots: MutableMap<String, StockApi>,
        message: String,
    ): List<Stock> {
        return stocksSocketMessageParser.parse(message).map { update ->
            val ticker = update.ticker.orEmpty()
            val stockApi = stockApiMerger.merge(current = snapshots[ticker], update = update)
            snapshots[ticker] = stockApi
            stockApiMapper.map(stockApi)
        }
    }

    companion object {
        const val RECONNECT_DELAY_MS = 3_000L
    }
}
