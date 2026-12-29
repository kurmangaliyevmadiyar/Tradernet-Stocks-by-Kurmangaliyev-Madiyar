package com.example.tradernetstocks.core.stocks.data.top

import com.google.gson.annotations.SerializedName

class TopSecuritiesApi {
    @SerializedName("tickers")
    var tickers: List<String>? = null
}
