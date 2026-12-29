package com.example.tradernetstocks.stocks.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.example.tradernetstocks.core.error.NetworkError
import com.example.tradernetstocks.core.presentation.ViewState
import com.example.tradernetstocks.core.stocks.domain.Stock
import com.example.tradernetstocks.core.ui.compose.theme.TradernetTheme
import com.example.tradernetstocks.core.ui.compose.views.DefaultErrorScreen
import com.example.tradernetstocks.core.ui.compose.views.DefaultLoadingScreen
import com.example.tradernetstocks.stocks.R
import com.example.tradernetstocks.stocks.presentation.views.StockItemView
import java.math.BigDecimal

@Composable
internal fun StocksScreen(
    state: State<ViewState<StocksState>?>,
    stockFormatter: StockFormatter,
    onRetryClick: () -> Unit,
) {
    StocksScreen(
        viewState = state.value,
        stockFormatter = stockFormatter,
        onRetryClick = onRetryClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StocksScreen(
    viewState: ViewState<StocksState>?,
    stockFormatter: StockFormatter,
    onRetryClick: () -> Unit,
) {
    Scaffold(
        containerColor = TradernetTheme.colors.mainBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(text = stringResource(R.string.stocks_title))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TradernetTheme.colors.mainBg,
                    titleContentColor = TradernetTheme.colors.textPrimary,
                ),
            )
        },
    ) { paddingValues ->
        StocksScreen(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            viewState = viewState,
            stockFormatter = stockFormatter,
            onRetryClick = onRetryClick
        )
    }
}

@Composable
private fun StocksScreen(
    modifier: Modifier = Modifier,
    viewState: ViewState<StocksState>?,
    stockFormatter: StockFormatter,
    onRetryClick: () -> Unit
) {
    when (viewState) {
        is ViewState.Data -> StocksList(
            modifier = modifier,
            items = viewState.data.items,
            stockFormatter = stockFormatter,
        )

        is ViewState.Error -> DefaultErrorScreen(
            modifier = modifier,
            title = stringResource(R.string.stocks_error_title),
            message = stringResource(R.string.stocks_error_network),
            buttonText = stringResource(R.string.stocks_error_retry),
            onButtonClick = onRetryClick,
        )

        is ViewState.Loading,
        null -> DefaultLoadingScreen(modifier = modifier)
    }
}

@Composable
private fun StocksList(
    modifier: Modifier = Modifier,
    items: List<StockItem>,
    stockFormatter: StockFormatter,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        items(items) { item ->
            StockItemView(
                item = item,
                stockFormatter = stockFormatter,
            )
        }
    }
}

private class StocksPreviewParameterProvider : PreviewParameterProvider<ViewState<StocksState>> {
    override val values = sequenceOf(
        ViewState.Loading,
        ViewState.Error(NetworkError),
        ViewState.Data(
            StocksState(
                items = listOf(
                    stockStub("FEES", "ФСК ЕЭС ао", "0.21076", "0.00688", "3.37", "0.00001"),
                    stockStub("GAZP", "ГАЗПРОМ ао", "201.73", "1.73", "0.86", "0.01"),
                    stockStub("MRKS", "МРСКСиб", "0.2275", "-0.0005", "-0.22", "0.0005"),
                )
            )
        ),
    )

    private fun stockStub(
        ticker: String,
        name: String,
        price: String,
        change: String,
        changePercent: String,
        minStep: String,
    ) = StockItem(
        stock = Stock(
            ticker = ticker,
            name = name,
            exchange = "MCX",
            lastPrice = BigDecimal(price),
            change = BigDecimal(change),
            changePercent = BigDecimal(changePercent),
            minStep = BigDecimal(minStep),
            logoUrl = "",
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun StocksScreenPreview(
    @PreviewParameter(StocksPreviewParameterProvider::class)
    viewState: ViewState<StocksState>,
) {
    TradernetTheme {
        StocksScreen(
            viewState = viewState,
            stockFormatter = StockFormatter(),
            onRetryClick = {},
        )
    }
}