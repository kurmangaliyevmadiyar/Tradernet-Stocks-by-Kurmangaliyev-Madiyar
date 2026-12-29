package com.example.tradernetstocks.stocks.presentation

import com.example.tradernetstocks.core.stocks.domain.Stock
import java.math.BigDecimal
import java.math.RoundingMode

class StockFormatter {

    enum class Sign {
        Positive,
        Negative,
        Zero,
    }

    fun formatPrice(stock: Stock): String {
        val lastPrice = stock.lastPrice ?: return PLACEHOLDER
        val price = roundToStep(lastPrice, stock.minStep).toPlainString().groupDecimals()
        val change = stock.change ?: return price

        return "$price ( ${roundToStep(change, stock.minStep).withSign().groupDecimals()} )"
    }

    fun formatChangePercent(stock: Stock): String {
        val changePercent = stock.changePercent ?: return PLACEHOLDER
        val percent = changePercent.setScale(PERCENT_SCALE, RoundingMode.HALF_UP)

        return "${percent.withSign()}%"
    }

    fun formatSubtitle(stock: Stock): String =
        listOf(stock.exchange, stock.name)
            .filter { it.isNotBlank() }
            .joinToString(" | ")

    fun getChangeSign(stock: Stock): Sign = when (stock.changePercent?.signum()) {
        1 -> Sign.Positive
        -1 -> Sign.Negative
        else -> Sign.Zero
    }

    fun roundToStep(value: BigDecimal, step: BigDecimal?): BigDecimal {
        if (step == null || step.signum() <= 0) return value

        return value
            .divide(step, 0, RoundingMode.HALF_UP)
            .multiply(step)
    }

    private fun String.groupDecimals(): String {
        val integer = substringBefore(DECIMAL_SEPARATOR)
        val decimals = substringAfter(DECIMAL_SEPARATOR, missingDelimiterValue = "")
        if (decimals.isEmpty()) return integer

        val groups = decimals.chunked(DECIMALS_GROUP_SIZE)
        return integer + DECIMAL_SEPARATOR + groups.joinToString(DECIMALS_GROUP_SEPARATOR)
    }

    private fun BigDecimal.withSign(): String =
        if (signum() > 0) "+${toPlainString()}" else toPlainString()

    companion object {
        const val PLACEHOLDER = "—"
        private const val DECIMAL_SEPARATOR = '.'
        private const val DECIMALS_GROUP_SIZE = 3
        private const val DECIMALS_GROUP_SEPARATOR = "\u00A0"
        private const val PERCENT_SCALE = 2
    }
}
