package com.example.tradernetstocks.core.network.extensions

import com.example.tradernetstocks.core.domain.Response
import com.example.tradernetstocks.core.error.ApiError
import com.example.tradernetstocks.core.error.UnexpectedError
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

inline fun <reified T> createWebService(
    baseUrl: String,
    okHttpClient: OkHttpClient,
    gson: Gson,
): T = Retrofit.Builder()
    .baseUrl(baseUrl)
    .client(okHttpClient)
    .addConverterFactory(GsonConverterFactory.create(gson))
    .build()
    .create(T::class.java)

suspend fun <T : Any, R : Any> tryMapSuspended(
    request: suspend () -> retrofit2.Response<T>,
    mapSuccess: suspend (T) -> R,
): Response<R> = try {
    val response = request()
    val body = response.body()

    when {
        !response.isSuccessful -> Response.Failure(
            ApiError(code = response.code(), message = response.message())
        )
        body == null -> Response.Failure(UnexpectedError)
        else -> Response.Success(mapSuccess(body))
    }
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Response.Failure(e.mapFailure())
}
