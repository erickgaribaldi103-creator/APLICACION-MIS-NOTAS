package com.egame.misnotas

import android.util.Log
import org.json.JSONObject
import org.json.JSONException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object QuoteService {

    private const val TAG = "QuoteService"

    private const val API_URL =
        "https://dummyjson.com/quotes/random"

    // Retrieve a random motivational quote
    fun getRandomQuote(): String? {

        return try {

            Log.d(TAG, "Connecting to API")

            val connection = URL(API_URL)
                .openConnection() as HttpURLConnection

            try {

                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.setRequestProperty(
                    "Accept",
                    "application/json"
                )

                val responseCode = connection.responseCode

                Log.d(TAG, "HTTP response: $responseCode")

                if (responseCode != 200) {
                    return null
                }

                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                // Deserialize the JSON response
                val json = JSONObject(response)

                val quote = json.getString("quote")
                val author = json.optString("author")

                Log.d(TAG, "Quote received successfully")

                if (quote.isBlank()) {
                    null
                } else {
                    "$quote\n— $author\n(DummyJSON)"
                }

            } finally {

                connection.disconnect()
            }

        } catch (exception: IOException) {

            Log.w(TAG, "Network request failed", exception)
            null

        } catch (exception: JSONException) {

            Log.w(TAG, "Invalid JSON response", exception)
            null
        }
    }
}