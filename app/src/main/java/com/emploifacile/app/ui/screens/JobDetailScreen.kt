package com.emploifacile.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emploifacile.app.data.Explain
import com.emploifacile.app.data.Job
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(
    job: Job,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    appliedOn: String?,
    onToggleApplied: () -> Unit,
) {
    val context = LocalContext.current

    // ---------- Lecture à voix haute ----------
    var speaking by remember { mutableStateOf(false) }
    val tts = remember { arrayOfNulls<TextToSpeech>(1) }
    DisposableEffect(Unit) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) tts[0]?.language = Locale.FRANCE
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                if (utteranceId == "fin") speaking = false
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                speaking = false
            }
        })
        tts[0] = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }
    fun toggleSpeak() {
        val engine = tts[0] ?: return
        if (speaking) {
            engine.stop()
            speaking = false
            return
        }
        val text = buildString {
            append(job.title).append(". ")
            if (job.company.isNotBlank()) append("Entreprise : ").append(job.company).append(". ")
            if (job.location.isNotBlank()) append("Lieu : ").append(job.location).append(". ")
            job.salaryInfo?.let {
                append("Salaire : environ ").append(it.netText.removePrefix("≈ ").replace("/", "par"))
                    .append(". ")
            }
            Explain.contract(job.contractType)?.let { append(it).append(" ") }
            Explain.workTime(job)?.let { append(it).append(" ") }
            Explain.beginner(job)?.let { append(it).append(" ") }
            append("Description du poste. ").append(job.description)
        }
        // Les moteurs de voix limitent la longueur : on découpe en morceaux.
        val chunks = text.chunked(3000)
        chunks.forEachIndexed { i, part ->
            engine.speak(
                part,
                if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                if (i == chunks.lastIndex) "fin" else "partie$i",
            )
        }
        speaking = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("L'offre") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(onClick = { shareJob(context, job) }) {
                        Icon(Icons.Filled.Share, contentDescription = "Partager l'offre")
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isFavorite) "Retirer de mes offres" else "Garder dans mes offres",
                            tint = if (isFavorite) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { openUrl(context, job.applyUrl.ifBlank { job.url }) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text("Postuler", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                    OutlinedButton(
                        onClick = onToggleApplied,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text(
                            if (appliedOn != null) "✅ Postulé le $appliedOn (toucher pour annuler)"
                            else "J'ai postulé à cette offre",
                        )
                    }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            SourceBadge(job.source)
            Spacer(Modifier.height(12.dp))
            Text(job.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (job.company.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    job.company,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(14.dp))

            // Bouton d'écoute bien visible
            FilledTonalButton(
                onClick = { toggleSpeak() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    if (speaking) "⏹  Arrêter la lecture" else "🔊  Écouter l'offre",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Spacer(Modifier.height(14.dp))

            InfoLine("📍", "Lieu", job.location)
            InfoLine("📄", "Contrat", job.contractType.ifBlank { job.contract })
            InfoLine("⏱️", "Temps de travail", job.workTime)
            InfoLine("🕒", "Publiée", job.ageLabel)

            SalaryBlock(job)

            // ---------- En clair ----------
            val explanations = listOfNotNull(
                Explain.contract(job.contractType),
                Explain.workTime(job),
                Explain.beginner(job),
                if (job.noDiploma == true) "Aucun diplôme n'est exigé pour ce poste." else null,
            )
            if (explanations.isNotEmpty()) {
                Section("💡 En clair") {
                    explanations.forEach {
                        Text("• $it", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }

            // ---------- Contact direct ----------
            if (job.contactPhone.isNotBlank() || job.contactEmail.isNotBlank()) {
                Section("📞 Contacter l'employeur directement") {
                    if (job.contactName.isNotBlank()) {
                        Text(job.contactName, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(8.dp))
                    }
                    if (job.contactPhone.isNotBlank()) {
                        Button(
                            onClick = { dial(context, job.contactPhone) },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                            ),
                        ) { Text("📞  Appeler le ${job.contactPhone}", style = MaterialTheme.typography.labelLarge) }
                        Spacer(Modifier.height(8.dp))
                    }
                    if (job.contactEmail.isNotBlank()) {
                        OutlinedButton(
                            onClick = { email(context, job) },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = MaterialTheme.shapes.medium,
                        ) { Text("✉️  Envoyer un e-mail", style = MaterialTheme.typography.labelLarge) }
                    }
                }
            }

            // ---------- Description ----------
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            Text("Description du poste", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                job.description.ifBlank { "La description complète est disponible en touchant « Postuler »." },
                style = MaterialTheme.typography.bodyLarge,
            )

            // ---------- Conseils ----------
            Section("✅ Nos conseils pour décrocher le poste") {
                Explain.applyTips.forEach {
                    Text("• $it", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(6.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Spacer(Modifier.height(16.dp))
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { contentDescription = title },
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun InfoLine(emoji: String, label: String, value: String) {
    if (value.isBlank()) return
    Row(Modifier.padding(vertical = 4.dp)) {
        Text(emoji, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.width(10.dp))
        Text(
            "$label : ",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Salaire : le NET en gros d'abord, puis le BRUT. */
@Composable
private fun SalaryBlock(job: Job) {
    val sal = job.salaryInfo
    if (sal == null) {
        InfoLine("💶", "Salaire", job.salary.ifBlank { "non indiqué" })
        return
    }
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "💶 Salaire",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                sal.netText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                sal.grossText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                buildString {
                    append(
                        if (sal.netGiven) "Brut estimé à partir du net indiqué."
                        else "Net estimé (environ 22 % de cotisations), avant impôt sur le revenu."
                    )
                    if (sal.fromHourly) append(" Calculé sur un temps plein de 35 h par semaine.")
                    append(" Annonce : « ").append(job.salary).append(" »")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
            )
        }
    }
}

private fun dial(context: android.content.Context, phone: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.replace(" ", ""))))
    } catch (e: Exception) {
        Toast.makeText(context, "Impossible d'ouvrir le téléphone", Toast.LENGTH_SHORT).show()
    }
}

/** Ouvre la messagerie avec un e-mail de candidature déjà rédigé. */
private fun email(context: android.content.Context, job: Job) {
    val greeting = if (job.contactName.isNotBlank()) "Bonjour ${job.contactName}," else "Bonjour,"
    val where = if (job.location.isNotBlank()) " à ${job.location}" else ""
    val body = listOf(
        greeting,
        "",
        "Je souhaite vous proposer ma candidature pour le poste « ${job.title} »$where.",
        "",
        "Je suis motivé(e), disponible rapidement, et je serais heureux(se) d'échanger avec vous.",
        "Vous trouverez mon CV en pièce jointe.",
        "",
        "Je reste joignable au : [votre numéro]",
        "",
        "Bien cordialement,",
        "[Votre prénom et nom]",
    ).joinToString("\n")
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(job.contactEmail))
        putExtra(Intent.EXTRA_SUBJECT, "Candidature : ${job.title}")
        putExtra(Intent.EXTRA_TEXT, body)
    }
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Aucune application d'e-mail trouvée", Toast.LENGTH_SHORT).show()
    }
}
