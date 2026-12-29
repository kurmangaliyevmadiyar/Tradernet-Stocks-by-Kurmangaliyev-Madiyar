package com.example.tradernetstocks.core.network.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import org.koin.dsl.module
import java.util.concurrent.TimeUnit

private const val PING_INTERVAL_SEC = 20L

val coreNetworkModule = module {
    single<Gson> {
        GsonBuilder().create()
    }

    single {
        OkHttpClient.Builder()
            .pingInterval(PING_INTERVAL_SEC, TimeUnit.SECONDS)
            .build()
    }
}
