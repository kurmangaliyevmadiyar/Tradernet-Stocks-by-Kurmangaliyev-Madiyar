package com.example.tradernetstocks.core.stocks.data

import com.example.tradernetstocks.core.stocks.data.top.TopSecuritiesApi
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface StocksNetworkDataSource {

    @GET("api/")
    suspend fun getTopSecurities(
        @Query("q") query: String,
    ): Response<TopSecuritiesApi>
}
