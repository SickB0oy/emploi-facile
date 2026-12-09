package com.emploifacile.app.data.sources

import com.emploifacile.app.BuildConfig
import com.emploifacile.app.data.Http
import com.emploifacile.app.data.Job
import com.emploifacile.app.data.Place
import com.emploifacile.app.data.str
import com.emploifacile.app.data.stripHtml
import org.json.JSONObject

/**
 * Adzuna — moteur qui regroupe déjà des milliers de sites d'emploi (dont beaucoup
 * d'offres reprises d'Indeed, HelloWork, sites d'entreprises…).
 * Clé gratuite : https://developer.adzuna.com
 */
class AdzunaSource(private val country: String = "fr") : JobSource {
    override val name = "Adzuna"
    override val description = "Regroupe les offres de milliers de sites"

    private val appId = BuildConfig.ADZUNA_APP_ID
    private val appKey = BuildConfig.ADZUNA_APP_KEY
    override val isConfigured get() = appId.isNotBlank() && appKey.isNotBlank()

    override fun search(query: String, place: Place?): List<Job> {
        var url = "https://api.adzuna.com/v1/api/jobs/$country/search/1" +
            "?app_id=${Http.encode(appId)}&app_key=${Http.encode(appKey)}" +
            "&results_per_page=50&sort_by=date&content-type=application/json"
        if (query.isNotBlank()) url += "&what=${Http.encode(query)}"
        if (place != null) url += "&where=${Http.encode(place.name)}"

        val results = JSONObject(Http.get(url)).optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).map { i ->
            val o = results.getJSONObject(i)
            val min = o.optDouble("salary_min", Double.NaN)
            val max = o.optDouble("salary_max", Double.NaN)
            val salary = when {
                !min.isNaN() && !max.isNaN() && min != max ->
                    "Annuel de ${min.toInt()} € à ${max.toInt()} € brut"
                !min.isNaN() -> "Annuel de ${min.toInt()} € brut"
                else -> ""
            }
            val contract = when (o.str("contract_type")) {
                "permanent" -> "CDI"
                "contract" -> "CDD"
                else -> when (o.str("contract_time")) {
                    "full_time" -> "Temps plein"
                    "part_time" -> "Temps partiel"
                    else -> ""
                }
            }
            Job(
                id = o.str("id"),
                title = o.str("title").stripHtml(),
                company = o.optJSONObject("company").str("display_name"),
                location = o.optJSONObject("location").str("display_name"),
                description = o.str("description").stripHtml(),
                url = o.str("redirect_url"),
                source = name,
                date = o.str("created"),
                contract = contract,
                salary = salary,
            )
        }
    }
}
