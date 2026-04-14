package com.example.exchangerate.data

import retrofit2.http.GET
import retrofit2.http.Path

interface ExchangeRateApi {
    @GET("v6/{apiKey}/pair/{base}/{target}")
    suspend fun getPairRate(
        @Path("apiKey") apiKey: String,
        @Path("base") baseCurrency: String,
        @Path("target") targetCurrency: String
    ): ExchangeRateResponse
}

data class ExchangeRateResponse(
    val result: String,
    val base_code: String,
    val target_code: String,
    val conversion_rate: Double,
)

