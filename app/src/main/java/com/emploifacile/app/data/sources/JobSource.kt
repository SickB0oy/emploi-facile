package com.emploifacile.app.data.sources

import com.emploifacile.app.data.Job

/**
 * Un site d'offres d'emploi interrogé directement par l'application.
 * Pour ajouter un nouveau site : créez une classe qui implémente cette interface,
 * puis ajoutez-la dans la liste de JobRepository.
 */
interface JobSource {
    /** Nom affiché à l'utilisateur (ex : « France Travail »). */
    val name: String

    /** Courte description de la source. */
    val description: String

    /** Faux si la clé d'API n'a pas été renseignée : la source est alors ignorée. */
    val isConfigured: Boolean

    /**
     * Cherche des offres. Appelée en arrière-plan (jamais sur l'écran principal).
     * @param query métier ou mots-clés (ex : « vendeur »)
     * @param location ville ou numéro de département, peut être vide
     */
    fun search(query: String, location: String): List<Job>
}
