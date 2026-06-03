package com.flowpilot.flowpilotmobile.data

import com.flowpilot.flowpilotmobile.api.MarketApiService

enum class AssetType { CRYPTO, FOREX, COMMODITY, INDEX }

data class MarketItem(
    val symbol: String,
    val name: String,
    val price: Double,
    val change24h: Double,
    val type: AssetType,
    val isLive: Boolean = true
)

object MarketRepository {

    private val api: MarketApiService by lazy { MarketApiService.create() }

    private val staticItems = listOf(
        MarketItem("GOLD", "Gold (XAU/USD)", 2_340.50,  0.42, AssetType.COMMODITY, isLive = false),
        MarketItem("SPY",  "S&P 500",        5_421.03,  0.18, AssetType.INDEX,     isLive = false)
    )

    suspend fun fetchMarketData(): Result<List<MarketItem>> {
        return try {
            val response = api.getCryptoPrices(
                ids               = "bitcoin,ethereum",
                vsCurrencies      = "usd,eur",
                include24hrChange = true
            )

            val btcData = response["bitcoin"]
            val ethData = response["ethereum"]
            val btcUsd  = btcData?.usd ?: 0.0
            val btcEur  = btcData?.eur ?: 0.0

            val liveItems = buildList {
                if (btcData != null) {
                    add(MarketItem("BTC",     "Bitcoin",         btcUsd,          btcData.usdChange, AssetType.CRYPTO))
                }
                if (ethData != null) {
                    add(MarketItem("ETH",     "Ethereum",        ethData.usd,     ethData.usdChange, AssetType.CRYPTO))
                }
                if (btcUsd > 0.0 && btcEur > 0.0) {
                    val eurUsd       = btcUsd / btcEur
                    // Approximate EUR/USD 24h change from BTC cross-rates
                    val eurUsdChange = (btcData?.usdChange ?: 0.0) - (btcData?.eurChange ?: 0.0)
                    add(MarketItem("EUR/USD", "Euro / US Dollar", eurUsd, eurUsdChange, AssetType.FOREX))
                }
            }

            Result.success(liveItems + staticItems)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
