package com.example.tradernetstocks.core.stocks.data.top

import com.google.gson.annotations.SerializedName

data class TopSecuritiesRequestApi(
    @SerializedName("cmd")
    val cmd: String,

    @SerializedName("params")
    val params: ParamsApi,
) {
    data class ParamsApi(
        @SerializedName("type")
        val type: String,

        @SerializedName("exchange")
        val exchange: String,

        @SerializedName("gainers")
        val gainers: Int,

        @SerializedName("limit")
        val limit: Int,
    )
}
