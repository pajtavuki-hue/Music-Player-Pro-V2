package com.musicplayerpro.v2

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object RadioStreamChecker {

    suspend fun isAvailable(streamUrl: String): Boolean =
        withContext(Dispatchers.IO) {

            if (streamUrl.isBlank()) return@withContext false

            var connection: HttpURLConnection? = null

            try {
                connection = URL(streamUrl).openConnection()
                    as HttpURLConnection

                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.requestMethod = "GET"
                connection.setRequestProperty(
                    "Icy-MetaData",
                    "1"
                )
                connection.setRequestProperty(
                    "User-Agent",
                    "MusicPlayerProV2/1.0"
                )

                connection.connect()

                val code = connection.responseCode

                code in 200..399

            } catch (_: Exception) {
                false
            } finally {
                connection?.disconnect()
            }
        }
}
