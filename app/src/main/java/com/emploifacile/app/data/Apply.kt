package com.emploifacile.app.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

/** Candidature par e-mail, déjà rédigée, avec le CV en pièce jointe. */
object Apply {

    fun emailBody(job: Job, profile: Profile): String {
        val greeting = if (job.contactName.isNotBlank()) "Bonjour ${job.contactName}," else "Bonjour,"
        val where = if (job.location.isNotBlank()) " à ${job.location}" else ""
        val pitch = profile.pitch.ifBlank {
            "Motivé(e) et disponible rapidement, je serais heureux(se) d'échanger avec vous de vive voix."
        }
        val name = profile.fullName.ifBlank { "[Votre prénom et nom]" }
        val phone = profile.phone.ifBlank { "[votre numéro]" }
        return buildString {
            appendLine(greeting)
            appendLine()
            appendLine("Je vous propose ma candidature pour le poste « ${job.title} »$where.")
            appendLine()
            appendLine(pitch)
            appendLine()
            if (profile.hasCv) appendLine("Vous trouverez mon CV en pièce jointe.")
            append("Je reste joignable au $phone")
            if (profile.email.isNotBlank()) append(" ou par e-mail à ${profile.email}")
            appendLine(".")
            appendLine()
            appendLine("Bien cordialement,")
            append(name)
        }
    }

    /** Ouvre la messagerie avec l'e-mail prêt à envoyer. Renvoie vrai si une appli d'e-mail s'est ouverte. */
    fun sendEmail(context: Context, job: Job, profile: Profile, cv: File?): Boolean {
        val subject = "Candidature : ${job.title}" + if (profile.fullName.isNotBlank()) " — ${profile.fullName}" else ""
        val intent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(job.contactEmail))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, emailBody(job, profile))
            if (cv != null && cv.exists()) {
                val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cv)
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri("CV", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
            // Ne proposer que les applis d'e-mail
            selector = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
        }
        return try {
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Toast.makeText(context, "Aucune application d'e-mail trouvée", Toast.LENGTH_LONG).show()
            false
        }
    }

    /** Ouvre le CV pour le relire. */
    fun viewCv(context: Context, cv: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cv)
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/pdf")
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            )
        } catch (e: Exception) {
            Toast.makeText(context, "Aucune application pour lire les PDF", Toast.LENGTH_LONG).show()
        }
    }
}
