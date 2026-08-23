package com.dylanvallejo.spendstracker.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface RatesApiService {

    @GET("v6/latest/{baseCurrency}")
    suspend fun getLatestRates(@Path("baseCurrency") baseCurrency: String): RatesResponseDto
}
