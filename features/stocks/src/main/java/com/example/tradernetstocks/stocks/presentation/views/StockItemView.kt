package com.example.tradernetstocks.stocks.presentation.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tradernetstocks.core.ui.compose.theme.TradernetTheme
import com.example.tradernetstocks.stocks.presentation.StockFormatter
import com.example.tradernetstocks.stocks.presentation.StockItem

@Composable
internal fun StockItemView(
    item: StockItem,
    stockFormatter: StockFormatter,
) {
    val stock = item.stock

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StockLogo(url = stock.logoUrl)
                    Text(
                        text = stock.ticker,
                        fontSize = 17.sp,
                        maxLines = 1,
                        color = TradernetTheme.colors.textPrimary,
                    )
                }
                Text(
                    text = stockFormatter.formatSubtitle(stock),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = TradernetTheme.colors.textSecondary,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                ChangePercentBadge(
                    text = stockFormatter.formatChangePercent(stock),
                    sign = stockFormatter.getChangeSign(stock),
                    highlight = item.highlight,
                )
                Text(
                    text = stockFormatter.formatPrice(stock),
                    fontSize = 11.sp,
                    maxLines = 1,
                    color = TradernetTheme.colors.textPrimary,
                )
            }

            Text(
                modifier = Modifier.padding(start = 6.dp),
                text = "›",
                fontSize = 22.sp,
                color = TradernetTheme.colors.chevron,
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 16.dp),
            color = TradernetTheme.colors.divider,
        )
    }
}
