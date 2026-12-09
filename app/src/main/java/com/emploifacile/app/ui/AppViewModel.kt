package com.emploifacile.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.emploifacile.app.data.FavoritesStore
import com.emploifacile.app.data.Job
import com.emploifacile.app.data.JobRepository
import com.emploifacile.app.data.Place
import com.emploifacile.app.data.PlaceSearch
import com.emploifacile.app.data.Apply
import com.emploifacile.app.data.Profile
import com.emploifacile.app.data.ProfileStore
import com.emploifacile.app.data.JobSuggest
import com.emploifacile.app.data.UpdateInfo
import com.emploifacile.app.data.Updater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job as CoroutineJob
import kotlinx.coroutines.launch

enum class Tab { Search, Favorites, Profile, Sites }

/** Page web ouverte dans l'appli (avec l'offre concernée, si c'est une candidature). */
data class WebPage(val url: String, val job: Job?)

/** Filtres rapides, en un toucher. */
enum class QuickFilter(val label: String, val isContract: Boolean = false) {
    BEGINNER("👋 Débutant accepté"),
    NO_DIPLOMA("🎓 Sans diplôme"),
    RECENT("🆕 Moins de 3 jours"),
    SALARY("💶 Salaire indiqué"),
    CDI("CDI", true),
    CDD("CDD", true),
    INTERIM("Intérim", true),
    ALTERNANCE("Alternance", true),
    PART_TIME("Temps partiel"),
    ;

    fun matches(job: Job): Boolean = when (this) {
        BEGINNER -> job.isBeginnerFriendly
        NO_DIPLOMA -> job.isNoDiploma
        RECENT -> job.ageDays <= 3
        SALARY -> job.salaryInfo != null
        CDI -> job.contractType == "CDI"
        CDD -> job.contractType == "CDD"
        INTERIM -> job.contractType == "Intérim"
        ALTERNANCE -> job.contractType == "Alternance"
        PART_TIME -> job.isPartTime
    }
}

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

    /** Propositions de métiers sous le champ « Quel métier ? ». */
    var querySuggestions by mutableStateOf<List<String>>(emptyList())
        private set

    private val history = mutableListOf<String>()

    /** Appelé à chaque lettre tapée dans « Quel métier ? ». */
    fun onQueryChange(text: String) {
        query = text
        placeSuggestions = emptyList()
        querySuggestions = JobSuggest.suggest(text, history)
    }

    fun selectQuery(text: String) {
        query = text
        querySuggestions = emptyList()
    }

    private fun rememberQuery(q: String) {
        if (q.isBlank()) return
        history.removeAll { JobSuggest.normalize(it) == JobSuggest.normalize(q) }
        history.add(0, q)
        while (history.size > 8) history.removeAt(history.lastIndex)
        store.saveHistory(history)
    }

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

    /** État réel de chaque site lors de la dernière recherche : true = a répondu, false = erreur. */
    val sourceStatus = mutableStateMapOf<String, Boolean>()

    /** Candidatures envoyées : clé de l'offre → date. */
    val applied = mutableStateMapOf<String, String>()

    val filters = mutableStateListOf<QuickFilter>()

    fun toggleFilter(f: QuickFilter) {
        if (f in filters) filters.remove(f) else filters.add(f)
    }

    /** Applique les filtres rapides (les types de contrat se combinent avec « ou »). */
    fun applyFilters(jobs: List<Job>): List<Job> {
        val contracts = filters.filter { it.isContract }
        val others = filters.filter { !it.isContract }
        return jobs.filter { job ->
            (sourceFilter == null || job.source == sourceFilter) &&
                others.all { it.matches(job) } &&
                (contracts.isEmpty() || contracts.any { it.matches(job) })
        }
    }

    fun appliedOn(job: Job): String? = applied[job.key]

    fun toggleApplied(job: Job) {
        if (applied.containsKey(job.key)) {
            applied.remove(job.key)
        } else {
            applied[job.key] = java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            if (!isFavorite(job)) toggleFavorite(job)
        }
        store.saveApplied(applied.toMap())
    }

    private var searchJob: CoroutineJob? = null
    private var suggestJob: CoroutineJob? = null

    init {
        favorites.addAll(store.load())
        applied.putAll(store.loadApplied())
        history.addAll(store.loadHistory())
        checkForUpdate(manual = false)
        query = store.loadLastQuery()
        place = store.loadLastPlace()
        location = place?.label ?: ""
    }

    /** Appelé à chaque lettre tapée dans « Où ? » : cherche des propositions. */
    fun onLocationChange(text: String) {
        location = text
        querySuggestions = emptyList()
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

    /**
     * Phrase dictée, ex : « aide à domicile à Lyon ».
     * On cherche, en partant de la fin, un « à / sur / dans » suivi d'un vrai lieu.
     */
    fun onVoiceResult(spoken: String) {
        query = spoken.replaceFirstChar { it.uppercase() }
        viewModelScope.launch {
            val seps = Regex("\\s+(à|a|sur|vers|dans le|dans la|dans|en)\\s+", RegexOption.IGNORE_CASE)
                .findAll(spoken).toList().reversed()
            for (m in seps) {
                val before = spoken.substring(0, m.range.first).trim()
                val after = spoken.substring(m.range.last + 1).trim()
                if (before.isEmpty() || after.isEmpty()) continue
                val found = withContext(Dispatchers.IO) {
                    runCatching { PlaceSearch.suggest(after) }.getOrDefault(emptyList())
                }.firstOrNull { it.name.equals(after, ignoreCase = true) || after.contains(it.name, ignoreCase = true) }
                if (found != null) {
                    query = before.replaceFirstChar { it.uppercase() }
                    selectPlace(found)
                    break
                }
            }
            search()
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
        querySuggestions = emptyList()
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
            rememberQuery(q)
            state = try {
                val result = repository.search(q, place)
                result.sourcesOk.forEach { sourceStatus[it] = true }
                result.sourcesFailed.forEach { sourceStatus[it] = false }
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

    // ---------- Mises à jour ----------

    /** Nouvelle version trouvée (null = aucune). */
    var update by mutableStateOf<UpdateInfo?>(null)
        private set
    var showUpdateDialog by mutableStateOf(false)

    /** Progression du téléchargement (null = pas de téléchargement en cours). */
    var updateProgress by mutableStateOf<Float?>(null)
        private set

    /** Petit message à afficher (ex : « Vous avez déjà la dernière version »). */
    var updateMessage by mutableStateOf<String?>(null)

    fun checkForUpdate(manual: Boolean) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { Updater.check() } }
            result.onSuccess { found ->
                update = found
                if (found != null) showUpdateDialog = true
                else if (manual) updateMessage = "Vous avez déjà la dernière version (${Updater.currentVersion})."
            }.onFailure {
                if (manual) updateMessage = "Impossible de vérifier les mises à jour. Vérifiez votre connexion internet."
            }
        }
    }

    fun startUpdate() {
        val info = update ?: return
        val context = getApplication<Application>()
        if (!Updater.canInstall(context)) {
            updateMessage = "Android doit d'abord autoriser Emploi Facile à installer sa mise à jour. " +
                "Activez l'option, revenez ici, puis touchez à nouveau « Mettre à jour »."
            Updater.openInstallPermissionSettings(context)
            return
        }
        if (updateProgress != null) return
        viewModelScope.launch {
            updateProgress = 0f
            try {
                val file = withContext(Dispatchers.IO) {
                    Updater.download(context, info.apkUrl) { p -> updateProgress = p }
                }
                updateProgress = null
                showUpdateDialog = false
                Updater.install(context, file)
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                updateProgress = null
                updateMessage = "Le téléchargement a échoué. Vérifiez votre connexion et réessayez."
            }
        }
    }

    // ---------- Profil et candidatures ----------

    private val profileStore = ProfileStore(app)
    var profile by mutableStateOf(profileStore.load())
        private set
    val cvFile get() = profileStore.cvFile

    fun updateProfile(p: Profile) {
        profile = p
        profileStore.save(p)
    }

    fun importCv(uri: android.net.Uri) {
        viewModelScope.launch {
            val name = withContext(Dispatchers.IO) { runCatching { profileStore.importCv(uri) }.getOrNull() }
            if (name != null) updateProfile(profile.copy(cvName = name))
            else updateMessage = "Impossible de lire ce fichier. Choisissez un CV au format PDF."
        }
    }

    fun deleteCv() {
        profileStore.deleteCv()
        updateProfile(profile.copy(cvName = ""))
    }

    /** Page web ouverte dans l'appli (null = aucune). */
    var webPage by mutableStateOf<WebPage?>(null)
        private set

    /** Offre pour laquelle on demande « Avez-vous postulé ? » au retour du site. */
    var askApplied by mutableStateOf<Job?>(null)

    /** Offre pour laquelle on propose de compléter le profil avant l'e-mail. */
    var profilePrompt by mutableStateOf<Job?>(null)

    fun openApplyPage(job: Job) {
        webPage = WebPage(job.applyUrl.ifBlank { job.url }, job)
    }

    fun closeWeb() {
        val job = webPage?.job
        webPage = null
        if (job != null && appliedOn(job) == null) askApplied = job
    }

    fun markApplied(job: Job) {
        if (appliedOn(job) == null) toggleApplied(job)
    }

    /** Candidature par e-mail : propose d'abord de compléter le profil si besoin. */
    fun applyByEmail(context: android.content.Context, job: Job, force: Boolean = false) {
        if (!force && (!profile.isComplete || !profile.hasCv)) {
            profilePrompt = job
            return
        }
        profilePrompt = null
        val cv = if (profile.hasCv) cvFile else null
        if (Apply.sendEmail(context, job, profile, cv)) markApplied(job)
    }

    fun goToProfile() {
        profilePrompt = null
        openedJob = null
        tab = Tab.Profile
    }

    fun isFavorite(job: Job) = favorites.any { it.key == job.key }

    fun toggleFavorite(job: Job) {
        val existing = favorites.firstOrNull { it.key == job.key }
        if (existing != null) favorites.remove(existing) else favorites.add(0, job)
        store.save(favorites.toList())
    }
}
