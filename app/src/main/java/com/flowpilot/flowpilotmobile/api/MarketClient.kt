package com.flowpilot.flowpilotmobile.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class CryptoAsset(
    val id: String,
    val symbol: String,
    val name: String,
    val price: Double,
    val change24h: Double
)

object MarketClient {

    private val http = OkHttpClient()

    suspend fun fetchCrypto(): List<CryptoAsset> {
        return withContext(Dispatchers.IO) {
            try {
                val url = "https://api.coingecko.com/api/v3/simple/price" +
                    "?ids=bitcoin,ethereum,solana" +
                    "&vs_currencies=usd" +
                    "&include_24hr_change=true"

                val req = Request.Builder()
                    .url(url)
                    .addHeader("accept", "application/json")
                    .build()

                val resp = http.newCall(req).execute()
                val body = resp.body?.string() ?: return@withContext emptyList()
                if (!resp.isSuccessful) return@withContext emptyList()

                val json = JSONObject(body)
                listOf(
                    Triple("bitcoin",  "BTC", "Bitcoin"),
                    Triple("ethereum", "ETH", "Ethereum"),
                    Triple("solana",   "SOL", "Solana")
                ).mapNotNull { (id, symbol, name) ->
                    if (!json.has(id)) return@mapNotNull null
                    val obj = json.getJSONObject(id)
                    CryptoAsset(
                        id        = id,
                        symbol    = symbol,
                        name      = name,
                        price     = obj.optDouble("usd", 0.0),
                        change24h = obj.optDouble("usd_24h_change", 0.0)
                    )
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}
