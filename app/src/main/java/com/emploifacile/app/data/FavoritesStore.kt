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

    fun loadLastSearch(): Pair<String, String> =
        (prefs.getString("q", "") ?: "") to (prefs.getString("l", "") ?: "")

    fun saveLastSearch(query: String, location: String) {
        prefs.edit().putString("q", query).putString("l", location).apply()
    }
}
