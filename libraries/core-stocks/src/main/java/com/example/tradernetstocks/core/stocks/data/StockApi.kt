package com.example.tradernetstocks.core.stocks.data

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

class StockApi {
    @SerializedName("c")
    var ticker: String? = null

    @SerializedName("name")
    var name: String? = null

    @SerializedName("ltr")
    var lastTradeExchange: String? = null

    @SerializedName("ltp")
    var lastTradePrice: BigDecimal? = null

    @SerializedName("pp")
    var previousClosePrice: BigDecimal? = null

    @SerializedName("chg")
    var change: BigDecimal? = null

    @SerializedName("pcp")
    var changePercent: BigDecimal? = null

    @SerializedName("min_step")
    var minStep: BigDecimal? = null
}
