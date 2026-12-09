package com.emploifacile.app.data.sources

import com.emploifacile.app.BuildConfig
import com.emploifacile.app.data.Http
import com.emploifacile.app.data.Job
import com.emploifacile.app.data.Place
import com.emploifacile.app.data.str
import com.emploifacile.app.data.stripHtml
import org.json.JSONObject

/**
 * Jooble — agrégateur international d'offres d'emploi.
 * Clé gratuite : https://jooble.org/api/about
 */
class JoobleSource : JobSource {
    override val name = "Jooble"
    override val description = "Agrégateur d'offres (France uniquement)"

    private val key = BuildConfig.JOOBLE_KEY
    override val isConfigured get() = key.isNotBlank()

    override fun search(query: String, place: Place?): List<Job> {
        val body = JSONObject()
            .put("keywords", query.trim())
            .put("location", place?.name ?: "France")
            .toString()
        val text = Http.post("https://fr.jooble.org/api/$key", body, "application/json")
        val jobs = JSONObject(text).optJSONArray("jobs") ?: return emptyList()
        return (0 until jobs.length()).map { i ->
            val o = jobs.getJSONObject(i)
            val origin = o.str("source")
            Job(
                id = o.str("id"),
                title = o.str("title").stripHtml(),
                company = o.str("company").ifBlank { origin },
                location = o.str("location"),
                description = o.str("snippet").stripHtml(),
                url = o.str("link"),
                source = name,
                date = o.str("updated"),
                contract = o.str("type"),
                salary = o.str("salary"),
            )
        }
    }
}
