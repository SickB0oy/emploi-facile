package com.emploifacile.app.data.sources

import com.emploifacile.app.data.Http
import com.emploifacile.app.data.Job
import com.emploifacile.app.data.str
import com.emploifacile.app.data.stripHtml
import org.json.JSONObject

/**
 * Remotive — offres en télétravail. Aucune clé nécessaire : fonctionne tout de suite.
 * Conditions : citer Remotive comme source et renvoyer vers leur page (c'est le cas).
 */
class RemotiveSource : JobSource {
    override val name = "Remotive"
    override val description = "Offres 100 % en télétravail (sans clé)"
    override val isConfigured = true

    override fun search(query: String, location: String): List<Job> {
        if (query.isBlank()) return emptyList()
        val url = "https://remotive.com/api/remote-jobs?limit=30&search=${Http.encode(query)}"
        val jobs = JSONObject(Http.get(url)).optJSONArray("jobs") ?: return emptyList()
        return (0 until jobs.length()).map { i ->
            val o = jobs.getJSONObject(i)
            val zone = o.str("candidate_required_location")
            Job(
                id = o.str("id"),
                title = o.str("title"),
                company = o.str("company_name"),
                location = if (zone.isBlank()) "Télétravail" else "Télétravail · $zone",
                description = o.str("description").stripHtml(),
                url = o.str("url"),
                source = name,
                date = o.str("publication_date"),
                contract = when (o.str("job_type")) {
                    "full_time" -> "Temps plein"
                    "part_time" -> "Temps partiel"
                    "contract" -> "Contrat / Freelance"
                    "internship" -> "Stage"
                    "freelance" -> "Freelance"
                    else -> ""
                },
                salary = o.str("salary"),
            )
        }
    }
}
