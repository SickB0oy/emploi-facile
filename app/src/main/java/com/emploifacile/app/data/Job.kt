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
) {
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
        )
    }
}
