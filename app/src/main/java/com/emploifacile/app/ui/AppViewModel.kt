package com.emploifacile.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.emploifacile.app.data.FavoritesStore
import com.emploifacile.app.data.Job
import com.emploifacile.app.data.JobRepository
import kotlinx.coroutines.Job as CoroutineJob
import kotlinx.coroutines.launch

enum class Tab { Search, Favorites, Sites }

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Done(val jobs: List<Job>, val failed: List<String>) : SearchState
    data class Error(val message: String) : SearchState
}

/** Toute la logique de l'application (les écrans ne font qu'afficher). */
class AppViewModel(app: Application) : AndroidViewModel(app) {

    val repository = JobRepository()
    private val store = FavoritesStore(app)

    var tab by mutableStateOf(Tab.Search)
    var query by mutableStateOf("")
    var location by mutableStateOf("")
    var state by mutableStateOf<SearchState>(SearchState.Idle)
        private set

    /** Filtre par site (null = tous les sites). */
    var sourceFilter by mutableStateOf<String?>(null)

    /** Offre ouverte en plein écran (null = aucune). */
    var openedJob by mutableStateOf<Job?>(null)

    val favorites = mutableStateListOf<Job>()

    private var searchJob: CoroutineJob? = null

    init {
        favorites.addAll(store.load())
        val (q, l) = store.loadLastSearch()
        query = q
        location = l
    }

    fun search() {
        val q = query.trim()
        if (q.isEmpty() && location.isBlank()) {
            state = SearchState.Error("Écrivez un métier ou une ville pour lancer la recherche.")
            return
        }
        store.saveLastSearch(q, location.trim())
        searchJob?.cancel()
        state = SearchState.Loading
        sourceFilter = null
        searchJob = viewModelScope.launch {
            state = try {
                val result = repository.search(q, location.trim())
                if (result.jobs.isEmpty() && result.sourcesOk.isEmpty()) {
                    SearchState.Error(
                        "Impossible de joindre les sites d'emploi. Vérifiez votre connexion internet puis réessayez."
                    )
                } else {
                    SearchState.Done(result.jobs, result.sourcesFailed)
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                SearchState.Error("Une erreur est survenue. Réessayez dans un instant.")
            }
        }
    }

    fun isFavorite(job: Job) = favorites.any { it.key == job.key }

    fun toggleFavorite(job: Job) {
        val existing = favorites.firstOrNull { it.key == job.key }
        if (existing != null) favorites.remove(existing) else favorites.add(0, job)
        store.save(favorites.toList())
    }
}
