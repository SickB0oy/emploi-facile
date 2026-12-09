package com.emploifacile.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.unit.dp
import com.emploifacile.app.data.Updater
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emploifacile.app.ui.AppViewModel
import com.emploifacile.app.ui.Tab
import com.emploifacile.app.ui.screens.FavoritesScreen
import com.emploifacile.app.ui.screens.JobDetailScreen
import com.emploifacile.app.ui.screens.SearchScreen
import com.emploifacile.app.ui.screens.SitesScreen
import com.emploifacile.app.ui.theme.EmploiFacileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmploiFacileTheme {
                App()
            }
        }
    }
}

private data class TabItem(val tab: Tab, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Tab.Search, "Rechercher", Icons.Filled.Search),
    TabItem(Tab.Favorites, "Mes offres", Icons.Filled.Favorite),
    TabItem(Tab.Sites, "Autres sites", Icons.AutoMirrored.Filled.List),
)

@Composable
fun App(vm: AppViewModel = viewModel()) {
    UpdateDialogs(vm)
    val opened = vm.openedJob

    // Offre ouverte : on l'affiche en plein écran.
    if (opened != null) {
        BackHandler { vm.openedJob = null }
        JobDetailScreen(
            job = opened,
            isFavorite = vm.isFavorite(opened),
            onBack = { vm.openedJob = null },
            onToggleFavorite = { vm.toggleFavorite(opened) },
            appliedOn = vm.appliedOn(opened),
            onToggleApplied = { vm.toggleApplied(opened) },
        )
        return
    }

    // Le bouton « retour » ramène à l'onglet Rechercher avant de quitter.
    BackHandler(enabled = vm.tab != Tab.Search) { vm.tab = Tab.Search }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEach { item ->
                    NavigationBarItem(
                        selected = vm.tab == item.tab,
                        onClick = { vm.tab = item.tab },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { padding ->
        when (vm.tab) {
            Tab.Search -> SearchScreen(vm, padding)
            Tab.Favorites -> FavoritesScreen(vm, padding)
            Tab.Sites -> SitesScreen(vm, padding)
        }
    }
}

/** Fenêtres de mise à jour. */
@Composable
private fun UpdateDialogs(vm: AppViewModel) {
    val info = vm.update
    if (vm.showUpdateDialog && info != null) {
        val progress = vm.updateProgress
        AlertDialog(
            onDismissRequest = { if (progress == null) vm.showUpdateDialog = false },
            title = { Text("Nouvelle version disponible 🎉") },
            text = {
                Column {
                    Text(
                        "La version ${info.versionName} est prête (vous avez la ${Updater.currentVersion}).",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    if (progress != null) {
                        Spacer(Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Téléchargement… ${(progress * 100).toInt()} %")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { vm.startUpdate() }, enabled = progress == null) {
                    Text("Mettre à jour")
                }
            },
            dismissButton = {
                if (progress == null) {
                    TextButton(onClick = { vm.showUpdateDialog = false }) { Text("Plus tard") }
                }
            },
        )
    }
    vm.updateMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { vm.updateMessage = null },
            text = { Text(msg, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = { TextButton(onClick = { vm.updateMessage = null }) { Text("OK") } },
        )
    }
}
