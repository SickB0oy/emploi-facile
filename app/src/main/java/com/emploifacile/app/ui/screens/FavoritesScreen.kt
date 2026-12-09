package com.emploifacile.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.emploifacile.app.ui.AppViewModel

@Composable
fun FavoritesScreen(vm: AppViewModel, contentPadding: PaddingValues) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 20.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "Mes favoris",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        if (vm.favorites.isEmpty()) {
            item {
                MessageBox(
                    "♡", "Aucun favori pour l'instant",
                    "Touchez le cœur sur une offre pour la garder ici. " +
                        "Vos favoris restent sur votre téléphone, même sans internet.",
                )
            }
        }
        items(vm.favorites.toList(), key = { it.key }) { job ->
            JobCard(
                job = job,
                isFavorite = true,
                onClick = { vm.openedJob = job },
                onToggleFavorite = { vm.toggleFavorite(job) },
            )
        }
    }
}
