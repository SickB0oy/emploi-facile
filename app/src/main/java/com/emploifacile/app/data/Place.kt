package com.emploifacile.app.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Un lieu de recherche en France (métropole + Outre-mer) :
 * une commune ou un département entier.
 */
data class Place(
    val kind: Kind,
    /** Nom de la commune ou du département (ex : « Lyon », « Guadeloupe »). */
    val name: String,
    /** Code INSEE de la commune, ou numéro du département. */
    val code: String,
    /** Texte affiché entre parenthèses : code postal ou numéro de département. */
    val postalLabel: String = "",
    val deptCode: String = "",
    val deptName: String = "",
) {
    enum class Kind { CITY, DEPARTMENT }

    /** Ce qui s'affiche dans le champ « Où ? ». */
    val label: String get() = "$name ($postalLabel)"

    /** Deuxième ligne des propositions. */
    val subtitle: String
        get() = when (kind) {
            Kind.CITY -> if (deptName.isNotBlank()) "$deptName ($deptCode)" else "Commune"
            Kind.DEPARTMENT -> "Tout le département"
        }

    fun toJson(): JSONObject = JSONObject()
        .put("kind", kind.name).put("name", name).put("code", code)
        .put("postalLabel", postalLabel).put("deptCode", deptCode).put("deptName", deptName)

    companion object {
        fun fromJson(o: JSONObject) = Place(
            kind = runCatching { Kind.valueOf(o.optString("kind")) }.getOrDefault(Kind.CITY),
            name = o.optString("name"),
            code = o.optString("code"),
            postalLabel = o.optString("postalLabel"),
            deptCode = o.optString("deptCode"),
            deptName = o.optString("deptName"),
        )
    }
}

/**
 * Propositions de lieux pendant la saisie, grâce à l'API officielle et gratuite
 * geo.api.gouv.fr (toutes les communes de France, DOM-TOM compris, sans clé).
 * Accepte : un nom de ville, un code postal (5 chiffres), un numéro ou un nom de département.
 */
object PlaceSearch {
    private const val API = "https://geo.api.gouv.fr"
    private const val FIELDS = "nom,code,codesPostaux,codeDepartement,departement,population"

    fun suggest(input: String): List<Place> {
        val t = input.trim()
        if (t.isEmpty()) return emptyList()
        val results = when {
            // Code postal complet : 69003, 97200…
            t.matches(Regex("^\\d{5}$")) ->
                communes("$API/communes?codePostal=$t&fields=$FIELDS", postalCode = t)

            // Numéro de département : 69, 2A, 971…
            t.matches(Regex("^(\\d{2,3}|2[AaBb])$")) -> {
                val dep = department(t.uppercase())
                if (dep == null) emptyList()
                else listOf(dep) + communes(
                    "$API/departements/${dep.code}/communes?fields=$FIELDS",
                    sortByPopulation = true,
                ).take(6)
            }

            // Début de code postal (4 chiffres) : on attend la suite.
            t.matches(Regex("^\\d+$")) -> emptyList()

            // Nom de ville ou de département
            else -> {
                if (t.length < 2) return emptyList()
                val q = Http.encode(t)
                departmentsByName(q) +
                    communes("$API/communes?nom=$q&boost=population&limit=8&fields=$FIELDS")
            }
        }
        return results.distinctBy { "${it.kind}:${it.code}" }
    }

    private fun communes(
        url: String,
        postalCode: String? = null,
        sortByPopulation: Boolean = false,
    ): List<Place> {
        val arr = runCatching { JSONArray(Http.get(url)) }.getOrNull() ?: return emptyList()
        val list = (0 until arr.length()).map { arr.getJSONObject(it) }
        val sorted = if (sortByPopulation) list.sortedByDescending { it.optInt("population") } else list
        return sorted.map { o ->
            val postals = o.optJSONArray("codesPostaux")
            val deptCode = o.str("codeDepartement")
            val postalLabel = when {
                postalCode != null -> postalCode
                postals != null && postals.length() == 1 -> postals.optString(0)
                else -> deptCode // grandes villes avec plusieurs codes postaux
            }
            Place(
                kind = Place.Kind.CITY,
                name = o.str("nom"),
                code = o.str("code"),
                postalLabel = postalLabel,
                deptCode = deptCode,
                deptName = o.optJSONObject("departement").str("nom"),
            )
        }
    }

    private fun department(code: String): Place? = runCatching {
        deptFromJson(JSONObject(Http.get("$API/departements/$code")))
    }.getOrNull()

    private fun departmentsByName(encodedName: String): List<Place> = runCatching {
        val arr = JSONArray(Http.get("$API/departements?nom=$encodedName&limit=2"))
        (0 until arr.length()).map { deptFromJson(arr.getJSONObject(it)) }.take(2)
    }.getOrDefault(emptyList())

    private fun deptFromJson(o: JSONObject): Place {
        val code = o.str("code")
        val name = o.str("nom")
        return Place(Place.Kind.DEPARTMENT, name, code, code, code, name)
    }
}
