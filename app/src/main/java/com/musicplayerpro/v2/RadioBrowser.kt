package com.musicplayerpro.v2

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

object RadioBrowser {

    suspend fun searchStations(
        query: String = "",
        countryCode: String = "",
        limit: Int = 100
    ): List<RadioStation> = withContext(Dispatchers.IO) {

        var connection: HttpURLConnection? = null

        try {
            val parameters = buildString {
                append("?hidebroken=true")
                append("&order=clickcount")
                append("&reverse=true")
                append("&limit=${limit.coerceIn(1, 200)}")

                if (query.isNotBlank()) {
                    append("&name=${java.net.URLEncoder.encode(query, "UTF-8")}")
                }

                if (countryCode.isNotBlank()) {
                    append("&countrycode=${java.net.URLEncoder.encode(countryCode, "UTF-8")}")
                }
            }

            val url = URL(
                "https://de1.api.radio-browser.info/json/stations/search$parameters"
            )

            connection = url.openConnection() as HttpURLConnection

            connection.connectTimeout = 10000
            connection.readTimeout = 15000
            connection.requestMethod = "GET"
            connection.setRequestProperty(
                "User-Agent",
                "MusicPlayerProV2/1.0"
            )

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext emptyList()
            }

            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val json = JSONArray(response)
            val stations = mutableListOf<RadioStation>()

            for (i in 0 until json.length()) {
                val item = json.getJSONObject(i)

                val streamUrl = item.optString("url_resolved")
                    .ifBlank { item.optString("url") }

                if (streamUrl.isBlank()) continue

                stations.add(
                    RadioStation(
                        id = item.optString("stationuuid"),
                        name = item.optString("name"),
                        country = item.optString("country"),
                        countryCode = item.optString("countrycode"),
                        genre = item.optString("tags"),
                        streamUrl = streamUrl,
                        logoUrl = item.optString("favicon"),
                        homepage = item.optString("homepage")
                    )
                )
            }

            stations

        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        } finally {
            connection?.disconnect()
        }
    }
}
