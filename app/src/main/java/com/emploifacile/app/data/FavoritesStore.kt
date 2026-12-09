package com.emploifacile.app.data

import android.content.Context
import org.json.JSONArray

/** Garde les offres favorites sur le téléphone (même sans internet). */
class FavoritesStore(context: Context) {
    private val prefs = context.getSharedPreferences("favoris", Context.MODE_PRIVATE)

    fun load(): List<Job> {
        val raw = prefs.getString("jobs", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { Job.fromJson(arr.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    fun save(jobs: List<Job>) {
        val arr = JSONArray()
        jobs.forEach { arr.put(it.toJson()) }
        prefs.edit().putString("jobs", arr.toString()).apply()
    }

    fun loadLastQuery(): String = prefs.getString("q", "") ?: ""

    fun loadLastPlace(): Place? = prefs.getString("place", null)?.let {
        runCatching { Place.fromJson(org.json.JSONObject(it)) }.getOrNull()
    }

    fun saveLastSearch(query: String, place: Place?) {
        prefs.edit()
            .putString("q", query)
            .putString("place", place?.toJson()?.toString())
            .apply()
    }
}
