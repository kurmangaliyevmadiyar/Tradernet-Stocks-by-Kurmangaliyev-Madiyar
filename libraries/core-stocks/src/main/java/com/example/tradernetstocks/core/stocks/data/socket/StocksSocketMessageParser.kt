package com.example.tradernetstocks.core.stocks.data.socket

import com.example.tradernetstocks.core.stocks.data.StockApi
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive

class StocksSocketMessageParser(
    private val gson: Gson,
) {

    fun createSubscription(tickers: List<String>): String =
        gson.toJson(listOf(SUBSCRIBE_EVENT, tickers))

    fun parse(message: String): List<StockApi> = try {
        val event = JsonParser.parseString(message)

        if (event is JsonArray && event.firstOrNull() == JsonPrimitive(STOCKS_EVENT)) {
            event
                .filter { it.isJsonObject }
                .map { gson.fromJson(it, StockApi::class.java) }
                .filterNot { it.ticker.isNullOrBlank() }
        } else {
            emptyList()
        }
    } catch (_: JsonParseException) {
        emptyList()
    }

    private companion object {
        const val SUBSCRIBE_EVENT = "quotes"
        const val STOCKS_EVENT = "q"
    }
}
