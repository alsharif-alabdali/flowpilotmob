package com.flowpilot.flowpilotmobile.api

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class CoinPriceData(
    val usd: Double = 0.0,
    @SerializedName("usd_24h_change") val usdChange: Double = 0.0,
    val eur: Double = 0.0,
    @SerializedName("eur_24h_change") val eurChange: Double = 0.0
)

interface MarketApiService {

    @GET("simple/price")
    suspend fun getCryptoPrices(
        @Query("ids")                ids: String,
        @Query("vs_currencies")      vsCurrencies: String,
        @Query("include_24hr_change") include24hrChange: Boolean
    ): Map<String, CoinPriceData>

    companion object {
        private const val BASE_URL = "https://api.coingecko.com/api/v3/"

        fun create(): MarketApiService = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MarketApiService::class.java)
    }
}
