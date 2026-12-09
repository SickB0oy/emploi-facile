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
import com.emploifacile.app.data.Place
import com.emploifacile.app.data.PlaceSearch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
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
    /** Texte tapé dans le champ « Où ? ». */
    var location by mutableStateOf("")
        private set

    /** Lieu choisi dans les propositions (null = toute la France). */
    var place by mutableStateOf<Place?>(null)
        private set

    /** Propositions affichées sous le champ « Où ? ». */
    var placeSuggestions by mutableStateOf<List<Place>>(emptyList())
        private set
    var state by mutableStateOf<SearchState>(SearchState.Idle)
        private set

    /** Filtre par site (null = tous les sites). */
    var sourceFilter by mutableStateOf<String?>(null)

    /** Offre ouverte en plein écran (null = aucune). */
    var openedJob by mutableStateOf<Job?>(null)

    val favorites = mutableStateListOf<Job>()

    private var searchJob: CoroutineJob? = null
    private var suggestJob: CoroutineJob? = null

    init {
        favorites.addAll(store.load())
        query = store.loadLastQuery()
        place = store.loadLastPlace()
        location = place?.label ?: ""
    }

    /** Appelé à chaque lettre tapée dans « Où ? » : cherche des propositions. */
    fun onLocationChange(text: String) {
        location = text
        place = null
        suggestJob?.cancel()
        if (text.isBlank()) {
            placeSuggestions = emptyList()
            return
        }
        suggestJob = viewModelScope.launch {
            delay(250) // on attend que la personne finisse de taper
            placeSuggestions = withContext(Dispatchers.IO) {
                runCatching { PlaceSearch.suggest(text) }.getOrDefault(emptyList())
            }
        }
    }

    fun selectPlace(p: Place) {
        suggestJob?.cancel()
        place = p
        location = p.label
        placeSuggestions = emptyList()
    }

    fun clearPlace() {
        suggestJob?.cancel()
        place = null
        location = ""
        placeSuggestions = emptyList()
    }

    fun search() {
        val q = query.trim()
        suggestJob?.cancel()
        placeSuggestions = emptyList()
        searchJob?.cancel()
        state = SearchState.Loading
        sourceFilter = null
        searchJob = viewModelScope.launch {
            // Texte tapé sans choisir de proposition : on prend la meilleure.
            if (place == null && location.isNotBlank()) {
                val found = withContext(Dispatchers.IO) {
                    runCatching { PlaceSearch.suggest(location) }.getOrDefault(emptyList())
                }.firstOrNull()
                if (found == null) {
                    state = SearchState.Error(
                        "Lieu introuvable en France. Tapez une ville, un code postal ou un numéro de département, puis choisissez dans la liste."
                    )
                    return@launch
                }
                selectPlace(found)
            }
            if (q.isEmpty() && place == null) {
                state = SearchState.Error("Écrivez un métier ou une ville pour lancer la recherche.")
                return@launch
            }
            store.saveLastSearch(q, place)
            state = try {
                val result = repository.search(q, place)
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
