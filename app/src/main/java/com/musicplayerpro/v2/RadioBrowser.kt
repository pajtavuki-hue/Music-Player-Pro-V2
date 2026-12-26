package com.musicplayerpro.v2

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object RadioBrowser {

    private const val API =
        "https://de1.api.radio-browser.info/json"

    suspend fun searchStations(
        query: String = "",
        countryCode: String = "",
        limit: Int = 100
    ): List<RadioStation> = withContext(Dispatchers.IO) {

        val params = mutableListOf<String>()

        if (query.isNotBlank()) {
            params.add(
                "name=${URLEncoder.encode(query, "UTF-8")}"
            )
        }

        if (countryCode.isNotBlank()) {
            params.add(
                "countrycode=${URLEncoder.encode(countryCode, "UTF-8")}"
            )
        }

        params.add("hidebroken=true")
        params.add("order=clickcount")
        params.add("reverse=true")
        params.add("limit=$limit")

        val endpoint =
            "$API/stations/search?${params.joinToString("&")}"

        val connection =
            URL(endpoint).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 15000
            connection.setRequestProperty(
                "User-Agent",
                "MusicPlayerProV2/1.0"
            )

            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val json = JSONArray(response)

            buildList {
                for (i in 0 until json.length()) {
                    val item = json.getJSONObject(i)

                    val streamUrl =
                        item.optString("url_resolved")
                            .ifBlank {
                                item.optString("url")
                            }

                    if (streamUrl.isBlank()) continue

                    add(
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
            }

        } finally {
            connection.disconnect()
        }
    }
}
