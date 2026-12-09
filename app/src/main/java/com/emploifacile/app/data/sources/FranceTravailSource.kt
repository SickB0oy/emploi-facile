package com.emploifacile.app.data.sources

import com.emploifacile.app.BuildConfig
import com.emploifacile.app.data.Http
import com.emploifacile.app.data.Job
import com.emploifacile.app.data.Place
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
        fun request(scope: String) = JSONObject(
            Http.post(
                "https://entreprise.francetravail.fr/connexion/oauth2/access_token?realm=%2Fpartenaire",
                "grant_type=client_credentials" +
                    "&client_id=${Http.encode(clientId)}" +
                    "&client_secret=${Http.encode(clientSecret)}" +
                    "&scope=${Http.encode(scope)}",
                "application/x-www-form-urlencoded",
            )
        )
        // Certains comptes exigent encore l'ancien scope « application_<identifiant> ».
        val json = runCatching { request("api_offresdemploiv2 o2dsoffre") }
            .getOrElse { request("application_$clientId api_offresdemploiv2 o2dsoffre") }
        val t = json.getString("access_token")
        token = t
        tokenExpiresAt = now + (json.optLong("expires_in", 1400) - 60) * 1000
        return t
    }

    override fun search(query: String, place: Place?): List<Job> {
        val base = "https://api.francetravail.io/partenaire/offresdemploi/v2/offres/search" +
            "?range=0-99&sort=1" +
            (if (query.isNotBlank()) "&motsCles=${Http.encode(query)}" else "")

        return when {
            // Toute la France (métropole + Outre-mer)
            place == null -> fetch(base)

            place.kind == Place.Kind.DEPARTMENT -> fetch("$base&departement=${place.code}")

            // Paris, Lyon, Marseille ont des arrondissements : on cherche dans le
            // département puis on garde les offres de la ville.
            place.code in setOf("75056", "69123", "13055") -> byDepartment(base, place)

            // Commune : offres dans un rayon de 10 km.
            else -> runCatching { fetch("$base&commune=${place.code}&distance=10") }
                .getOrElse { byDepartment(base, place) }
        }
    }

    private fun byDepartment(base: String, place: Place): List<Job> =
        fetch("$base&departement=${place.deptCode}")
            .filter { it.location.contains(place.name, ignoreCase = true) }

    private fun fetch(url: String): List<Job> {
        val text = Http.get(url, mapOf("Authorization" to "Bearer ${accessToken()}"))
        if (text.isBlank()) return emptyList()
        val results = JSONObject(text).optJSONArray("resultats") ?: return emptyList()
        return (0 until results.length()).map { i ->
            val o = results.getJSONObject(i)
            val id = o.str("id")
            val originUrl = o.optJSONObject("origineOffre").str("urlOrigine")
            val contact = o.optJSONObject("contact")
            // Le champ « courriel » contient parfois une phrase avec un lien au lieu d'une adresse.
            val mailField = contact.str("courriel")
            val email = Regex("[\\w.+-]+@[\\w-]+\\.[\\w.-]+").find(mailField)?.value.orEmpty()
            val linkInContact = Regex("https?://\\S+").find(mailField + " " + contact.str("coordonnees1"))?.value.orEmpty()
            val formations = o.optJSONArray("formations")
            val diplomaRequired = formations != null && (0 until formations.length()).any {
                formations.optJSONObject(it).str("exigence") == "E"
            }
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
                beginnerOk = when (o.str("experienceExige")) {
                    "D" -> true
                    "E" -> false
                    else -> null
                },
                noDiploma = !diplomaRequired,
                experience = o.str("experienceLibelle"),
                workTime = o.str("dureeTravailLibelleConverti").ifBlank { o.str("dureeTravailLibelle") },
                contactName = contact.str("nom"),
                contactPhone = contact.str("telephone"),
                contactEmail = email,
                applyUrl = contact.str("urlPostulation").ifBlank { linkInContact },
            )
        }
    }
}
