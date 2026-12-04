package com.example.crypto

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class CryptoApiClient {

    private val apiKey = "ВАШ_API_КЛЮЧ"

    suspend fun getRate(crypto: String, fiat: String): Double = withContext(Dispatchers.IO) {
        val urlString =
            "https://min-api.cryptocompare.com/data/price?fsym=$crypto&tsyms=$fiat&api_key=$apiKey"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000

            val responseText = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(responseText)
            json.getDouble(fiat)
        } finally {
            connection.disconnect()
        }
    }
}