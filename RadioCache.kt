package com.musicplayerpro.v2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object RadioCache {

    private const val PREFS = "radio_cache"
    private const val KEY_STATIONS = "stations"

    fun save(context: Context, stations: List<RadioStation>) {
        val array = JSONArray()

        stations.forEach { station ->
            array.put(
                JSONObject().apply {
                    put("id", station.id)
                    put("name", station.name)
                    put("country", station.country)
                    put("countryCode", station.countryCode)
                    put("genre", station.genre)
                    put("streamUrl", station.streamUrl)
                    put("logoUrl", station.logoUrl)
                    put("homepage", station.homepage)
                }
            )
        }

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STATIONS, array.toString())
            .apply()
    }

    fun load(context: Context): List<RadioStation> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_STATIONS, "[]") ?: "[]"

        return try {
            val array = JSONArray(raw)

            (0 until array.length()).mapNotNull { index ->
                val item = array.getJSONObject(index)

                val streamUrl = item.optString("streamUrl")
                if (streamUrl.isBlank()) return@mapNotNull null

                RadioStation(
                    id = item.optString("id"),
                    name = item.optString("name"),
                    country = item.optString("country"),
                    countryCode = item.optString("countryCode"),
                    genre = item.optString("genre"),
                    streamUrl = streamUrl,
                    logoUrl = item.optString("logoUrl"),
                    homepage = item.optString("homepage")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_STATIONS)
            .apply()
    }
}
