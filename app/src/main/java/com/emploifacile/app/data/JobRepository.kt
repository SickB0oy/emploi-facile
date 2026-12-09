package com.emploifacile.app.data

import com.emploifacile.app.data.sources.AdzunaSource
import com.emploifacile.app.data.sources.FranceTravailSource
import com.emploifacile.app.data.sources.JobSource
import com.emploifacile.app.data.sources.JoobleSource
import com.emploifacile.app.data.sources.RemotiveSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

data class SearchResult(
    val jobs: List<Job>,
    val sourcesOk: List<String>,
    val sourcesFailed: List<String>,
)

/** Interroge toutes les sources en même temps et rassemble les résultats. */
class JobRepository {

    /** ➜ Ajoutez ici vos nouvelles sources. */
    val sources: List<JobSource> = listOf(
        FranceTravailSource(),
        AdzunaSource(),
        JoobleSource(),
        RemotiveSource(),
    )

    val activeSources get() = sources.filter { it.isConfigured }

    suspend fun search(query: String, location: String): SearchResult = coroutineScope {
        val answers = activeSources.map { source ->
            async(Dispatchers.IO) {
                source.name to runCatching { source.search(query, location) }
            }
        }.awaitAll()

        val ok = answers.filter { it.second.isSuccess }.map { it.first }
        val failed = answers.filter { it.second.isFailure }.map { it.first }
        answers.forEach { (n, r) -> r.exceptionOrNull()?.let { android.util.Log.w("EmploiFacile", "$n : ${it.message}") } }

        val all = answers.flatMap { it.second.getOrDefault(emptyList()) }
        SearchResult(
            jobs = removeDuplicates(all).sortedByDescending { it.date.take(10) },
            sourcesOk = ok,
            sourcesFailed = failed,
        )
    }

    /** La même offre publiée sur plusieurs sites n'est affichée qu'une fois. */
    private fun removeDuplicates(jobs: List<Job>): List<Job> {
        fun norm(s: String) = s.lowercase().replace(Regex("[^a-z0-9àâäéèêëîïôöùûüç]"), "")
        return jobs.distinctBy { it.key }.distinctBy { "${norm(it.title)}|${norm(it.company)}|${norm(it.location.substringBefore(" "))}" }
    }
}
