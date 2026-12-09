package com.emploifacile.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emploifacile.app.data.Updater
import com.emploifacile.app.data.externalSites
import com.emploifacile.app.ui.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SitesScreen(vm: AppViewModel, contentPadding: PaddingValues) {
    val context = LocalContext.current
    val q = vm.query.trim()
    val l = vm.place?.name ?: ""

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 20.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("Autres sites", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (q.isNotEmpty() || l.isNotEmpty())
                        "Touchez un site pour y chercher « ${listOf(q, l).filter { it.isNotEmpty() }.joinToString(" à ")} »."
                    else
                        "Touchez un site pour l'ouvrir. Astuce : faites d'abord une recherche, elle sera reprise automatiquement.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
            }
        }

        items(externalSites, key = { it.name }) { site ->
            Card(
                onClick = { openUrl(context, site.url(q, l)) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Pastille avec l'initiale du site
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                site.name.take(1),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(site.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            site.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Ouvrir ${site.name}",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // ---------- État des sources intégrées ----------
        item {
            Column(Modifier.padding(start = 4.dp, end = 4.dp, top = 20.dp)) {
                Text("Sites intégrés à l'application", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Leurs offres s'affichent directement dans l'onglet Rechercher.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(vm.repository.sources, key = { "src-" + it.name }) { source ->
            val status = vm.sourceStatus[source.name]
            val (icon, color, text) = when {
                !source.isConfigured -> Triple(
                    Icons.Filled.Info, MaterialTheme.colorScheme.onSurfaceVariant,
                    "Inactif : clé d'API à ajouter (voir le guide README)",
                )
                status == false -> Triple(
                    Icons.Filled.Warning, MaterialTheme.colorScheme.error,
                    "Ne répond pas : clé refusée ou site indisponible",
                )
                status == true -> Triple(
                    Icons.Filled.CheckCircle, MaterialTheme.colorScheme.secondary,
                    "Fonctionne ✓ (" + source.description + ")",
                )
                else -> Triple(
                    Icons.Filled.Info, MaterialTheme.colorScheme.primary,
                    "Clé ajoutée — faites une recherche pour vérifier",
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, tint = color)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(source.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (status == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // ---------- Version et mise à jour ----------
        item {
            Column(Modifier.fillMaxWidth().padding(top = 28.dp, start = 4.dp, end = 4.dp)) {
                Text("Application", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Version ${Updater.currentVersion}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { vm.checkForUpdate(manual = true) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                ) { Text("🔄  Rechercher une mise à jour") }
            }
        }
    }
}
