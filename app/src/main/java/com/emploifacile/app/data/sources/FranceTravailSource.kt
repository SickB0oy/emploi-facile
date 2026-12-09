package com.emploifacile.app.data.sources

import com.emploifacile.app.BuildConfig
import com.emploifacile.app.data.Http
import com.emploifacile.app.data.Job
import com.emploifacile.app.data.str
import org.json.JSONObject

/**
 * France Travail (ex-Pôle emploi) — API officielle et gratuite « Offres d'emploi v2 ».
 * Inscription : https://francetravail.io  → créer une application → API « Offres d'emploi ».
 */
class FranceTravailSource : JobSource {
    override val name = "France Travail"
    override val description = "Le service public de l'emploi (ex-Pôle emploi)"

    private val clientId = BuildConfig.FT_CLIENT_ID
    private val clientSecret = BuildConfig.FT_CLIENT_SECRET
    override val isConfigured get() = clientId.isNotBlank() && clientSecret.isNotBlank()

    private var token: String? = null
    private var tokenExpiresAt = 0L

    @Synchronized
    private fun accessToken(): String {
        val now = System.currentTimeMillis()
        token?.let { if (now < tokenExpiresAt) return it }
        val body = "grant_type=client_credentials" +
            "&client_id=${Http.encode(clientId)}" +
            "&client_secret=${Http.encode(clientSecret)}" +
            "&scope=${Http.encode("api_offresdemploiv2 o2dsoffre")}"
        val json = JSONObject(
            Http.post(
                "https://entreprise.francetravail.fr/connexion/oauth2/access_token?realm=%2Fpartenaire",
                body,
                "application/x-www-form-urlencoded",
            )
        )
        val t = json.getString("access_token")
        token = t
        tokenExpiresAt = now + (json.optLong("expires_in", 1400) - 60) * 1000
        return t
    }

    override fun search(query: String, location: String): List<Job> {
        val loc = location.trim()
        // Un numéro (ex : 75, 69, 2A) est traité comme un département.
        val isDepartment = loc.matches(Regex("^(\\d{2,3}|2[AaBb])$"))
        var url = "https://api.francetravail.io/partenaire/offresdemploi/v2/offres/search" +
            "?range=0-99&sort=1"
        if (query.isNotBlank()) url += "&motsCles=${Http.encode(query)}"
        if (isDepartment) url += "&departement=${Http.encode(loc.uppercase())}"

        val text = Http.get(url, mapOf("Authorization" to "Bearer ${accessToken()}"))
        if (text.isBlank()) return emptyList()
        val results = JSONObject(text).optJSONArray("resultats") ?: return emptyList()

        val jobs = (0 until results.length()).map { i ->
            val o = results.getJSONObject(i)
            val id = o.str("id")
            val originUrl = o.optJSONObject("origineOffre").str("urlOrigine")
            Job(
                id = id,
                title = o.str("intitule"),
                company = o.optJSONObject("entreprise").str("nom"),
                location = o.optJSONObject("lieuTravail").str("libelle"),
                description = o.str("description"),
                url = originUrl.ifBlank {
                    "https://candidat.francetravail.fr/offres/recherche/detail/$id"
                },
                source = name,
                date = o.str("dateCreation"),
                contract = o.str("typeContratLibelle"),
                salary = o.optJSONObject("salaire").str("libelle"),
            )
        }
        // Une ville : on garde les offres dont le lieu contient ce nom.
        return if (loc.isNotEmpty() && !isDepartment) {
            jobs.filter { it.location.contains(loc, ignoreCase = true) }
        } else jobs
    }
}
