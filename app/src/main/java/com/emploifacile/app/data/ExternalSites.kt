package com.emploifacile.app.data

/**
 * Sites qui n'offrent pas d'accès direct à leurs offres (Indeed, LinkedIn…).
 * L'application ouvre leur page de recherche, déjà remplie avec le métier et la ville.
 * Pour ajouter un site : ajoutez une ligne dans la liste ci-dessous.
 */
data class ExternalSite(
    val name: String,
    val description: String,
    /** {q} = métier, {l} = lieu */
    val urlTemplate: String,
) {
    fun url(query: String, location: String): String =
        urlTemplate
            .replace("{q}", Http.encode(query))
            .replace("{l}", Http.encode(location))
}

val externalSites = listOf(
    ExternalSite("Indeed", "Le site d'emploi le plus utilisé", "https://fr.indeed.com/jobs?q={q}&l={l}"),
    ExternalSite("LinkedIn", "Réseau professionnel", "https://www.linkedin.com/jobs/search/?keywords={q}&location={l}"),
    ExternalSite("France Travail", "Le site officiel", "https://candidat.francetravail.fr/offres/recherche?motsCles={q}&lieux={l}"),
    ExternalSite("HelloWork", "Offres partout en France", "https://www.hellowork.com/fr-fr/emploi/recherche.html?k={q}&l={l}"),
    ExternalSite("Welcome to the Jungle", "Startups et entreprises modernes", "https://www.welcometothejungle.com/fr/jobs?query={q}"),
    ExternalSite("Monster", "Offres tous secteurs", "https://www.monster.fr/emploi/recherche?q={q}&where={l}"),
    ExternalSite("Jobijoba", "Moteur de recherche d'emploi", "https://www.jobijoba.com/fr/query/?what={q}&where={l}"),
    ExternalSite("Meteojob", "Offres et alertes emploi", "https://www.meteojob.com/jobsearch/offers?what={q}&where={l}"),
    ExternalSite("APEC", "Pour les cadres", "https://www.apec.fr/candidat/recherche-emploi.html/emploi?motsCles={q}&lieux={l}"),
    ExternalSite("Cadremploi", "Pour les cadres", "https://www.cadremploi.fr/emploi/liste_offres?motscles={q}"),
    ExternalSite("1jeune1solution", "Pour les moins de 30 ans", "https://www.1jeune1solution.gouv.fr/emplois?motCle={q}"),
    ExternalSite("La bonne alternance", "Alternance et apprentissage", "https://labonnealternance.apprentissage.beta.gouv.fr/recherche?job_name={q}"),
    ExternalSite("Randstad","Missions d'intérim", "https://www.randstad.fr/offres/?q={q}"),
    ExternalSite("Jooble", "Agrégateur international", "https://fr.jooble.org/SearchResult?ukw={q}&rgns={l}"),
)
