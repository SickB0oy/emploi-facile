package com.emploifacile.app.ui.screens

import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place as PlaceIcon
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.emploifacile.app.data.Place
import com.emploifacile.app.ui.AppViewModel
import com.emploifacile.app.ui.QuickFilter
import com.emploifacile.app.ui.SearchState

private val suggestions = listOf(
    "Vendeur", "Aide à domicile", "Cariste", "Serveur", "Agent d'entretien",
    "Aide-soignant", "Chauffeur", "Comptable", "Développeur", "Alternance",
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(vm: AppViewModel, contentPadding: PaddingValues) {
    val focus = LocalFocusManager.current
    val context = LocalContext.current

    // Recherche à la voix : « serveur à Lyon »
    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()
        if (spoken.isNotEmpty()) vm.onVoiceResult(spoken)
    }
    val startVoice = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fr-FR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Dites le métier et la ville, ex : « serveur à Lyon »")
        }
        try {
            voiceLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "La recherche à la voix n'est pas disponible sur ce téléphone", Toast.LENGTH_LONG).show()
        }
    }
    val doSearch = {
        focus.clearFocus()
        vm.search()
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ---------- En-tête coloré avec le formulaire ----------
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF4F46E5), Color(0xFF6D28D9)))
                    )
                    .padding(top = contentPadding.calculateTopPadding())
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Text(
                    "Trouvez votre emploi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Toutes les offres de plusieurs sites, au même endroit.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(20.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                )

                OutlinedTextField(
                    value = vm.query,
                    onValueChange = { vm.onQueryChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Quel métier ?") },
                    placeholder = { Text("ex : vendeur, cuisinier…") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (vm.query.isNotEmpty()) {
                            IconButton(onClick = { vm.onQueryChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Effacer le métier")
                            }
                        } else {
                            IconButton(
                                onClick = startVoice,
                                modifier = Modifier.semantics { contentDescription = "Chercher à la voix" },
                            ) {
                                Text("🎤", style = MaterialTheme.typography.titleLarge)
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next,
                    ),
                )
                // ---------- Propositions de métiers ----------
                if (vm.querySuggestions.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            vm.querySuggestions.forEachIndexed { i, title ->
                                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { vm.selectQuery(title) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = vm.location,
                    onValueChange = { vm.onLocationChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Où ? (France et Outre-mer)") },
                    placeholder = { Text("Ville, code postal ou département") },
                    leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null) },
                    trailingIcon = {
                        if (vm.location.isNotEmpty()) {
                            IconButton(onClick = { vm.clearPlace() }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Effacer le lieu")
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Search,
                    ),
                    keyboardActions = KeyboardActions(onSearch = { doSearch() }),
                )

                if (vm.location.isEmpty()) {
                    Text(
                        "Laissez vide pour chercher dans toute la France",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                    )
                }

                // ---------- Propositions de lieux ----------
                if (vm.placeSuggestions.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            vm.placeSuggestions.forEachIndexed { i, p ->
                                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { vm.selectPlace(p) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        if (p.kind == Place.Kind.DEPARTMENT) Icons.Filled.PlaceIcon else Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            p.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            p.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (vm.query.isEmpty()) {
                    Text(
                        "🎤 Astuce : touchez le micro et dites « serveur à Lyon »",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
                    )
                }
                Button(
                    onClick = doSearch,
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFBBF24),
                        contentColor = Color(0xFF1F2937),
                    ),
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Rechercher", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // ---------- Contenu selon l'état ----------
        when (val s = vm.state) {
            SearchState.Idle -> item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text("Idées de recherche", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        suggestions.forEach { idea ->
                            SuggestionChip(
                                onClick = { vm.query = idea; doSearch() },
                                label = { Text(idea) },
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Sources consultées : " + vm.repository.activeSources.joinToString { it.name } +
                            ". Les autres sites (Indeed, LinkedIn…) sont dans l'onglet « Autres sites ».",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SearchState.Loading -> item {
                Column(
                    Modifier.fillMaxWidth().padding(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Recherche sur ${vm.repository.activeSources.size} sites…",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            is SearchState.Error -> item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    MessageBox("⚠️", "Oups", s.message)
                    OutlinedButton(onClick = doSearch) {
                        Icon(Icons.Filled.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Réessayer")
                    }
                }
            }

            is SearchState.Done -> {
                val sources = s.jobs.map { it.source }.distinct()
                val shown = vm.applyFilters(s.jobs)

                item {
                    Text(
                        when (shown.size) {
                            0 -> "Aucune offre trouvée"
                            1 -> "1 offre trouvée"
                            else -> "${shown.size} offres trouvées"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                // Filtres rapides
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(QuickFilter.entries) { f ->
                            FilterChip(
                                selected = f in vm.filters,
                                onClick = { vm.toggleFilter(f) },
                                label = { Text(f.label, style = MaterialTheme.typography.bodyMedium) },
                            )
                        }
                    }
                }
                if (sources.size > 1) {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item {
                                FilterChip(
                                    selected = vm.sourceFilter == null,
                                    onClick = { vm.sourceFilter = null },
                                    label = { Text("Tous (${s.jobs.size})") },
                                )
                            }
                            items(sources) { src ->
                                FilterChip(
                                    selected = vm.sourceFilter == src,
                                    onClick = { vm.sourceFilter = src },
                                    label = { Text("$src (${s.jobs.count { it.source == src }})") },
                                )
                            }
                        }
                    }
                }
                if (s.failed.isNotEmpty()) {
                    item {
                        Text(
                            "Momentanément indisponible : ${s.failed.joinToString()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 20.dp),
                        )
                    }
                }
                if (shown.isEmpty()) {
                    item {
                        MessageBox(
                            "🔍", "Aucun résultat",
                            if (vm.filters.isNotEmpty() || vm.sourceFilter != null)
                                "Aucune offre avec ces filtres. Touchez un filtre coché pour l'enlever."
                            else
                                "Essayez un autre mot (ex : « vente » au lieu de « vendeuse en boulangerie »), " +
                                    "une ville plus grande, ou regardez l'onglet « Autres sites ».",
                        )
                    }
                }
                items(shown, key = { it.key }) { job ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        JobCard(
                            job = job,
                            isFavorite = vm.isFavorite(job),
                            onClick = { vm.openedJob = job },
                            onToggleFavorite = { vm.toggleFavorite(job) },
                            appliedOn = vm.appliedOn(job),
                        )
                    }
                }
            }
        }
    }
}
