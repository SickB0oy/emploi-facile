package com.emploifacile.app.data

import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Une offre d'emploi, quel que soit le site d'où elle vient. */
data class Job(
    val id: String,
    val title: String,
    val company: String,
    val location: String,
    val description: String,
    val url: String,
    val source: String,
    /** Date au format ISO (ex : 2026-12-08T10:00:00Z), ou vide. */
    val date: String = "",
    val contract: String = "",
    val salary: String = "",
    /** true = débutant accepté, false = expérience exigée, null = inconnu */
    val beginnerOk: Boolean? = null,
    /** true = aucun diplôme exigé, null = inconnu */
    val noDiploma: Boolean? = null,
    val experience: String = "",
    val workTime: String = "",
    val contactName: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val applyUrl: String = "",
) {
    /** Type de contrat simplifié : CDI, CDD, Intérim, Alternance, Stage, Freelance ou vide. */
    val contractType: String
        get() {
            val c = contract.lowercase()
            val t = "$c ${title.lowercase()}"
            return when {
                "alternance" in t || "apprenti" in t || "professionnalisation" in t -> "Alternance"
                "intérim" in t || "interim" in t || "mission" in c -> "Intérim"
                "cdi" in t || "indéterminée" in c -> "CDI"
                "cdd" in t || "déterminée" in c || "saisonnier" in c -> "CDD"
                "stage" in c || "stagiaire" in t -> "Stage"
                "freelance" in c || "libéral" in c || "indépendant" in c -> "Freelance"
                else -> ""
            }
        }

    val isPartTime: Boolean
        get() = "partiel" in "$workTime $contract".lowercase()

    /** Débutant accepté : info officielle si connue, sinon indices dans le texte. */
    val isBeginnerFriendly: Boolean
        get() = beginnerOk ?: Regex("débutant|sans expérience|aucune expérience|première expérience|formation assurée", RegexOption.IGNORE_CASE)
            .containsMatchIn("$title $description")

    val isNoDiploma: Boolean
        get() = noDiploma ?: Regex("sans diplôme|aucun diplôme|pas de diplôme", RegexOption.IGNORE_CASE)
            .containsMatchIn("$title $description")

    val ageDays: Long
        get() = runCatching {
            ChronoUnit.DAYS.between(LocalDate.parse(date.take(10)), LocalDate.now())
        }.getOrDefault(999L)

    /** Salaire estimé en net puis brut (null si l'offre n'indique pas de montant). */
    val salaryInfo: Salary? get() = Salary.parse(salary)

    /** Identifiant unique toutes sources confondues. */
    val key: String get() = "$source:$id"

    /** « Aujourd'hui », « Hier », « Il y a 3 jours »… */
    val ageLabel: String
        get() {
            val day = runCatching { LocalDate.parse(date.take(10)) }.getOrNull() ?: return ""
            return when (val days = ChronoUnit.DAYS.between(day, LocalDate.now())) {
                in Long.MIN_VALUE..0L -> "Aujourd'hui"
                1L -> "Hier"
                in 2L..30L -> "Il y a $days jours"
                else -> "Il y a plus d'un mois"
            }
        }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id).put("title", title).put("company", company)
        .put("location", location).put("description", description)
        .put("url", url).put("source", source).put("date", date)
        .put("contract", contract).put("salary", salary)
        .put("beginnerOk", beginnerOk?.toString() ?: "").put("noDiploma", noDiploma?.toString() ?: "")
        .put("experience", experience).put("workTime", workTime)
        .put("contactName", contactName).put("contactPhone", contactPhone)
        .put("contactEmail", contactEmail).put("applyUrl", applyUrl)

    companion object {
        fun fromJson(o: JSONObject) = Job(
            id = o.optString("id"),
            title = o.optString("title"),
            company = o.optString("company"),
            location = o.optString("location"),
            description = o.optString("description"),
            url = o.optString("url"),
            source = o.optString("source"),
            date = o.optString("date"),
            contract = o.optString("contract"),
            salary = o.optString("salary"),
            beginnerOk = o.optString("beginnerOk").toBooleanStrictOrNull(),
            noDiploma = o.optString("noDiploma").toBooleanStrictOrNull(),
            experience = o.optString("experience"),
            workTime = o.optString("workTime"),
            contactName = o.optString("contactName"),
            contactPhone = o.optString("contactPhone"),
            contactEmail = o.optString("contactEmail"),
            applyUrl = o.optString("applyUrl"),
        )
    }
}
