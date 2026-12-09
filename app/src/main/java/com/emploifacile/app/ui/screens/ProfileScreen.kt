package com.emploifacile.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.emploifacile.app.data.Apply
import com.emploifacile.app.ui.AppViewModel

@Composable
fun ProfileScreen(vm: AppViewModel, contentPadding: PaddingValues) {
    val context = LocalContext.current
    val p = vm.profile
    val pickCv = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importCv(uri)
    }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 20.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 4.dp)) {
                Text("Mon profil", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Remplissez-le une seule fois : vos candidatures par e-mail seront écrites " +
                        "automatiquement, avec votre CV joint. Ces informations restent sur votre téléphone.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // ---------- CV ----------
        item {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("📄 Mon CV", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    if (p.hasCv) {
                        Text("✅ ${p.cvName}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { Apply.viewCv(context, vm.cvFile) }) { Text("Voir") }
                            OutlinedButton(onClick = { pickCv.launch(arrayOf("application/pdf")) }) { Text("Remplacer") }
                            TextButton(onClick = { vm.deleteCv() }) { Text("Supprimer") }
                        }
                    } else {
                        Text(
                            "Ajoutez votre CV au format PDF. Il sera joint à vos candidatures.",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { pickCv.launch(arrayOf("application/pdf")) },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                        ) { Text("Ajouter mon CV (PDF)", style = MaterialTheme.typography.labelLarge) }
                    }
                }
            }
        }

        // ---------- Coordonnées ----------
        item {
            Field("Prénom", p.firstName, KeyboardType.Text, KeyboardCapitalization.Words) {
                vm.updateProfile(p.copy(firstName = it))
            }
        }
        item {
            Field("Nom", p.lastName, KeyboardType.Text, KeyboardCapitalization.Words) {
                vm.updateProfile(p.copy(lastName = it))
            }
        }
        item {
            Field("Téléphone", p.phone, KeyboardType.Phone) { vm.updateProfile(p.copy(phone = it)) }
        }
        item {
            Field("E-mail", p.email, KeyboardType.Email) { vm.updateProfile(p.copy(email = it.trim())) }
        }
        item {
            Field("Ville", p.city, KeyboardType.Text, KeyboardCapitalization.Words) {
                vm.updateProfile(p.copy(city = it))
            }
        }
        item {
            OutlinedTextField(
                value = p.pitch,
                onValueChange = { vm.updateProfile(p.copy(pitch = it)) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Quelques mots sur vous (facultatif)") },
                placeholder = { Text("Ex : 5 ans d'expérience en vente, permis B, disponible tout de suite.") },
                minLines = 3,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
        }
        item {
            Row(Modifier.padding(horizontal = 4.dp)) {
                Text(
                    if (p.isComplete) "✅ Profil prêt : vous pouvez postuler en un toucher."
                    else "Prénom, nom et téléphone suffisent pour commencer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    type: KeyboardType,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(
            keyboardType = type,
            capitalization = capitalization,
            imeAction = ImeAction.Next,
        ),
    )
}
