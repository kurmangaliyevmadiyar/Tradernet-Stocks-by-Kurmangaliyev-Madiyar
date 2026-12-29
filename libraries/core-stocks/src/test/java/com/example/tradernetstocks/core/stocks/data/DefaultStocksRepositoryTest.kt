package com.example.tradernetstocks.core.stocks.data

import com.example.tradernetstocks.core.domain.Response
import com.example.tradernetstocks.core.error.ApiError
import com.example.tradernetstocks.core.error.NetworkError
import com.example.tradernetstocks.core.stocks.data.socket.StocksSocketDataSource
import com.example.tradernetstocks.core.stocks.data.socket.StocksSocketMessageParser
import com.example.tradernetstocks.core.stocks.data.top.TopSecuritiesApi
import com.example.tradernetstocks.core.stocks.data.top.TopSecuritiesRequestApi
import com.example.tradernetstocks.core.stocks.data.top.TopSecuritiesRequestApiMapper
import com.example.tradernetstocks.core.stocks.domain.Stock
import com.example.tradernetstocks.core.stocks.domain.TopSecuritiesRequest
import com.google.gson.Gson
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.EmptyCoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultStocksRepositoryTest {

    private val gson = mockk<Gson>()
    private val socketDataSource = mockk<StocksSocketDataSource>()
    private val networkDataSource = mockk<StocksNetworkDataSource>()
    private val messageParser = mockk<StocksSocketMessageParser>()
    private val stockApiMerger = mockk<StockApiMerger>()
    private val stockApiMapper = mockk<StockApiMapper>()
    private val topSecuritiesRequestApiMapper = mockk<TopSecuritiesRequestApiMapper>()

    private val firstUpdate = mockk<StockApi>()
    private val secondUpdate = mockk<StockApi>()
    private val firstMerged = mockk<StockApi>()
    private val secondMerged = mockk<StockApi>()
    private val firstStock = mockk<Stock>()
    private val secondStock = mockk<Stock>()

    private val request = mockk<TopSecuritiesRequest>()
    private val networkResponse = mockk<retrofit2.Response<TopSecuritiesApi>>()

    private val repository = DefaultStocksRepository(
        gson = gson,
        stocksSocketDataSource = socketDataSource,
        stocksNetworkDataSource = networkDataSource,
        stocksSocketMessageParser = messageParser,
        stockApiMerger = stockApiMerger,
        stockApiMapper = stockApiMapper,
        topSecuritiesRequestApiMapper = topSecuritiesRequestApiMapper,
        ioContext = EmptyCoroutineContext,
    )

    @Before
    fun setUp() {
        every { messageParser.createSubscription(listOf("SBER")) } returns "subscription"
        every { messageParser.parse("first") } returns listOf(firstUpdate)
        every { messageParser.parse("second") } returns listOf(secondUpdate)
        every { messageParser.parse("empty") } returns emptyList()
        every { firstUpdate.ticker } returns "SBER"
        every { secondUpdate.ticker } returns "SBER"
        every { stockApiMerger.merge(null, firstUpdate) } returns firstMerged
        every { stockApiMerger.merge(firstMerged, secondUpdate) } returns secondMerged
        every { stockApiMapper.map(firstMerged) } returns firstStock
        every { stockApiMapper.map(secondMerged) } returns secondStock

        val requestApi = mockk<TopSecuritiesRequestApi>()
        every { topSecuritiesRequestApiMapper.map(request) } returns requestApi
        every { gson.toJson(requestApi) } returns "query"
    }

    @Test
    fun `Emits merged stocks`() = runTest {
        every { socketDataSource.connect("subscription") } returns flowOf(
            "first",
            "empty",
            "second",
        )

        assertEquals(
            listOf(Response.Success(listOf(firstStock)), Response.Success(listOf(secondStock))),
            repository.observeStocks(listOf("SBER")).toList(),
        )
    }

    @Test
    fun `Reconnects after failure and keeps loaded data`() = runTest {
        var connections = 0
        every { socketDataSource.connect("subscription") } returns flow {
            connections++
            if (connections == 1) {
                emit("first")
                throw IOException()
            }
            emit("second")
        }

        assertEquals(
            listOf(
                Response.Success(listOf(firstStock)),
                Response.Failure(NetworkError),
                Response.Success(listOf(secondStock)),
            ),
            repository.observeStocks(listOf("SBER")).toList(),
        )
        assertEquals(DefaultStocksRepository.RECONNECT_DELAY_MS, currentTime)
    }

    @Test
    fun `Top securities are loaded`() = runTest {
        val topSecuritiesApi = mockk<TopSecuritiesApi>()
        every { networkResponse.isSuccessful } returns true
        every { networkResponse.body() } returns topSecuritiesApi
        every { topSecuritiesApi.tickers } returns listOf("SBER", "GAZP")
        coEvery { networkDataSource.getTopSecurities("query") } returns networkResponse

        assertEquals(Response.Success(listOf("SBER", "GAZP")), repository.getTopSecurities(request))
    }

    @Test
    fun `Top securities error is mapped`() = runTest {
        every { networkResponse.isSuccessful } returns false
        every { networkResponse.body() } returns null
        every { networkResponse.code() } returns 500
        every { networkResponse.message() } returns "Error"
        coEvery { networkDataSource.getTopSecurities("query") } returns networkResponse

        assertEquals(
            Response.Failure<List<String>>(ApiError(code = 500, message = "Error")),
            repository.getTopSecurities(request),
        )
    }
}
