package com.example.tradernetstocks.stocks.presentation

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.tradernetstocks.core.domain.Response
import com.example.tradernetstocks.core.error.BaseError
import com.example.tradernetstocks.core.presentation.ViewState
import com.example.tradernetstocks.core.stocks.domain.DefaultStockTickers
import com.example.tradernetstocks.core.stocks.domain.Stock
import com.example.tradernetstocks.core.stocks.domain.StocksRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StocksVMTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val stocksRepository = mockk<StocksRepository>()
    private val stocksSettings = mockk<StocksSettings>()
    private val stockItemsReducer = mockk<StockItemsReducer>()
    private val stocks = listOf(mockk<Stock>())
    private val sber = mockk<StockItem>()
    private val gazp = mockk<StockItem>()
    private val error = mockk<BaseError>()
    private val responses = MutableSharedFlow<Response<List<Stock>>>()

    private val viewModel = StocksVM(
        stocksRepository = stocksRepository,
        stocksSettings = stocksSettings,
        stockItemsReducer = stockItemsReducer,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { stocksSettings.useTopSecurities } returns false
        every { stocksRepository.observeStocks(any()) } returns responses
        every { stockItemsReducer.reduce(any(), stocks) } returns mapOf("SBER" to sber)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `Initial state is loading`() {
        assertEquals(ViewState.Loading, viewModel.state.value)
        verify(exactly = 0) { stocksRepository.observeStocks(any()) }
    }

    @Test
    fun `Start observes default tickers once`() = runTest {
        viewModel.onStart()
        viewModel.onStart()

        verify(exactly = 1) { stocksRepository.observeStocks(DefaultStockTickers.tickers) }
        coVerify(exactly = 0) { stocksRepository.getTopSecurities(any()) }
    }

    @Test
    fun `Loaded stocks are shown`() = runTest {
        viewModel.onStart()
        responses.emit(Response.Success(stocks))

        assertEquals(ViewState.Data(StocksState(listOf(sber))), viewModel.state.value)
        verify { stockItemsReducer.reduce(emptyMap(), stocks) }
    }

    @Test
    fun `Next update uses previous items`() = runTest {
        viewModel.onStart()
        responses.emit(Response.Success(stocks))
        responses.emit(Response.Success(stocks))

        verify { stockItemsReducer.reduce(mapOf("SBER" to sber), stocks) }
    }

    @Test
    fun `Failure without items shows error`() = runTest {
        viewModel.onStart()
        responses.emit(Response.Failure(error))

        assertEquals(ViewState.Error(error), viewModel.state.value)
    }

    @Test
    fun `Failure keeps shown items`() = runTest {
        viewModel.onStart()
        responses.emit(Response.Success(stocks))
        responses.emit(Response.Failure(error))

        assertEquals(ViewState.Data(StocksState(listOf(sber))), viewModel.state.value)
    }

    @Test
    fun `Items replace error after reconnect`() = runTest {
        viewModel.onStart()
        responses.emit(Response.Failure(error))
        responses.emit(Response.Success(stocks))

        assertEquals(ViewState.Data(StocksState(listOf(sber))), viewModel.state.value)
    }

    @Test
    fun `Retry shows loading and reconnects`() = runTest {
        viewModel.onStart()
        responses.emit(Response.Failure(error))
        viewModel.onRetryClick()

        assertEquals(ViewState.Loading, viewModel.state.value)
        assertEquals(1, responses.subscriptionCount.value)
        verify(exactly = 2) { stocksRepository.observeStocks(any()) }
    }

    @Test
    fun `Stop closes connection after delay`() = runTest {
        viewModel.onStart()
        viewModel.onStop()

        advanceTimeBy(StocksVM.STOP_DELAY_MS - 1)
        assertEquals(1, responses.subscriptionCount.value)

        advanceTimeBy(2)
        assertEquals(0, responses.subscriptionCount.value)
    }

    @Test
    fun `Start right after stop keeps connection`() = runTest {
        viewModel.onStart()
        viewModel.onStop()
        viewModel.onStart()
        advanceTimeBy(StocksVM.STOP_DELAY_MS + 1)

        assertEquals(1, responses.subscriptionCount.value)
        verify(exactly = 1) { stocksRepository.observeStocks(any()) }
    }

    @Test
    fun `Top securities are loaded once and keep order`() = runTest {
        every { stocksSettings.useTopSecurities } returns true
        every { stockItemsReducer.reduce(any(), stocks) } returns mapOf(
            "SBER" to sber,
            "GAZP" to gazp
        )
        coEvery { stocksRepository.getTopSecurities(any()) } returns Response.Success(
            listOf(
                "GAZP",
                "SBER"
            )
        )

        viewModel.onStart()
        responses.emit(Response.Success(stocks))
        viewModel.onStop()
        advanceTimeBy(StocksVM.STOP_DELAY_MS + 1)
        viewModel.onStart()

        assertEquals(ViewState.Data(StocksState(listOf(gazp, sber))), viewModel.state.value)
        coVerify(exactly = 1) { stocksRepository.getTopSecurities(any()) }
        verify(exactly = 2) { stocksRepository.observeStocks(listOf("GAZP", "SBER")) }
    }

    @Test
    fun `Default tickers are used when top securities fail`() = runTest {
        every { stocksSettings.useTopSecurities } returns true
        coEvery { stocksRepository.getTopSecurities(any()) } returns Response.Failure(error)

        viewModel.onStart()

        verify { stocksRepository.observeStocks(DefaultStockTickers.tickers) }
    }

    @Test
    fun `Default tickers are used when top securities are empty`() = runTest {
        every { stocksSettings.useTopSecurities } returns true
        coEvery { stocksRepository.getTopSecurities(any()) } returns Response.Success(emptyList())

        viewModel.onStart()

        verify { stocksRepository.observeStocks(DefaultStockTickers.tickers) }
    }
}
