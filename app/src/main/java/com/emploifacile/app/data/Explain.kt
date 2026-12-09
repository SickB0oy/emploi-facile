package com.emploifacile.app.data

/** Explications en langage simple, affichées sur la fiche d'une offre. */
object Explain {

    fun contract(type: String): String? = when (type) {
        "CDI" -> "CDI : un contrat sans date de fin. C'est un emploi stable."
        "CDD" -> "CDD : un contrat avec une date de fin. À la fin, vous touchez en général une prime de 10 % de ce que vous avez gagné."
        "Intérim" -> "Intérim : vous êtes embauché par une agence d'intérim, pour des missions plus ou moins longues. En général, vous touchez aussi une prime de fin de mission de 10 %."
        "Alternance" -> "Alternance : vous travaillez dans l'entreprise et vous suivez une formation en même temps. La formation est gratuite et vous êtes payé."
        "Stage" -> "Stage : une période pour apprendre un métier pendant une formation. Ce n'est pas un vrai contrat de travail."
        "Freelance" -> "Indépendant : vous n'êtes pas salarié, vous facturez votre travail (par exemple en micro-entreprise)."
        else -> null
    }

    fun workTime(job: Job): String? = when {
        job.isPartTime -> "Temps partiel : moins de 35 heures par semaine. Le salaire est plus bas qu'à temps plein."
        "plein" in job.workTime.lowercase() -> "Temps plein : environ 35 heures par semaine."
        else -> null
    }

    fun beginner(job: Job): String? = when (job.beginnerOk) {
        true -> "Débutant accepté : pas besoin d'expérience dans ce métier."
        false -> "Expérience demandée" + (if (job.experience.isNotBlank()) " : ${job.experience}." else ".")
        null -> null
    }

    /** Conseils courts pour postuler vite et bien. */
    val applyTips = listOf(
        "Postulez vite : les offres récentes reçoivent moins de candidatures.",
        "Si un numéro est indiqué, appelez ! C'est souvent plus rapide qu'un e-mail.",
        "Dans votre message, citez le titre de l'offre et dites quand vous êtes disponible.",
        "Sans réponse après une semaine, relancez poliment par téléphone ou e-mail.",
    )
}
