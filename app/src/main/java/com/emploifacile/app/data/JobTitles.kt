package com.emploifacile.app.data

import java.text.Normalizer

/**
 * Propositions de métiers pendant la saisie (fonctionne sans internet).
 * Format : « Nom affiché;autres mots qui doivent le trouver ».
 * ➜ Pour ajouter un métier, ajoutez simplement une ligne.
 */
private val jobTitles = listOf(
    // Vente, commerce
    "Vendeur;vendeuse;commerce;magasin",
    "Employé de libre-service;employée;rayon;mise en rayon",
    "Hôte de caisse;caissier;caissière;hôtesse",
    "Employé commercial;employée;grande surface",
    "Conseiller de vente;conseillère",
    "Responsable de magasin;directeur;gérant",
    "Commercial;commerciale;vendeur terrain",
    "Téléconseiller;téléconseillère;centre d'appel;téléopérateur",
    "Conseiller clientèle;conseillère;service client",
    "Boulanger;boulangère;boulangerie",
    "Vendeur en boulangerie;vendeuse;boulangerie",
    "Boucher;bouchère;boucherie",
    "Poissonnier;poissonnière",
    "Fleuriste",
    "Préparateur de commandes;préparatrice;drive",
    "Employé de station-service;pompiste",
    // Logistique, transport
    "Cariste;chariot élévateur;caces",
    "Magasinier;magasinière",
    "Agent logistique;logistique",
    "Manutentionnaire;manutention",
    "Préparateur de commandes en entrepôt;préparatrice;logistique",
    "Chauffeur livreur;chauffeuse;livreur;livraison",
    "Chauffeur poids lourd;conducteur;routier;pl;spl",
    "Chauffeur VTC;taxi",
    "Chauffeur de bus;conducteur de bus;autocar",
    "Livreur à vélo;coursier",
    "Déménageur",
    "Agent de quai",
    "Conducteur d'engins;btp",
    "Ambulancier;ambulancière",
    // Hôtellerie, restauration
    "Serveur;serveuse;restaurant;salle",
    "Commis de cuisine;cuisine",
    "Cuisinier;cuisinière;chef",
    "Plongeur;plongeuse;restaurant",
    "Barman;barmaid;bar",
    "Employé polyvalent de restauration;équipier;fast food",
    "Équipier polyvalent;fast food;restauration rapide",
    "Pizzaïolo;pizza",
    "Pâtissier;pâtissière",
    "Réceptionniste;hôtel;accueil",
    "Femme de chambre;valet de chambre;hôtel;gouvernante",
    "Agent de restauration collective;cantine",
    "Chef de rang;restaurant",
    "Maître d'hôtel",
    // Services à la personne, santé, social
    "Aide à domicile;auxiliaire de vie;domicile",
    "Auxiliaire de vie;aide à domicile;avs",
    "Aide-soignant;aide-soignante;as;ehpad",
    "Infirmier;infirmière;ide",
    "Agent de service hospitalier;ash;hôpital;ehpad",
    "Assistant maternel;assistante maternelle;nounou",
    "Garde d'enfants;baby-sitter;nounou",
    "Auxiliaire de puériculture",
    "Éducateur spécialisé;éducatrice",
    "Moniteur éducateur;monitrice",
    "Accompagnant éducatif et social;aes",
    "Animateur;animatrice;bafa;centre de loisirs",
    "AESH;accompagnant élèves en situation de handicap;avs scolaire",
    "Agent de crèche;crèche",
    "Brancardier;hôpital",
    "Secrétaire médical;secrétaire médicale",
    "Préparateur en pharmacie;préparatrice;pharmacie",
    "Pharmacien;pharmacienne",
    "Kinésithérapeute;kiné",
    "Médecin;docteur",
    "Sage-femme",
    "Aide médico-psychologique;amp",
    "Assistant dentaire;assistante dentaire",
    "Ostéopathe",
    "Psychologue",
    "Coiffeur;coiffeuse;coiffure",
    "Esthéticienne;esthéticien;beauté",
    "Agent funéraire",
    // Nettoyage, sécurité
    "Agent d'entretien;ménage;nettoyage",
    "Agent de propreté;ménage;nettoyage",
    "Femme de ménage;homme de ménage;ménage",
    "Laveur de vitres",
    "Gardien d'immeuble;concierge",
    "Agent de sécurité;vigile;sécurité;ssiap",
    "Agent de sûreté aéroportuaire;aéroport",
    "Maître-chien",
    "Agent de prévention",
    // Bâtiment, industrie
    "Maçon;btp;bâtiment",
    "Manœuvre;btp;bâtiment",
    "Peintre en bâtiment;peinture",
    "Plaquiste;placo",
    "Électricien;électricienne",
    "Plombier;chauffagiste",
    "Chauffagiste;plombier",
    "Menuisier;menuiserie",
    "Charpentier;charpente",
    "Couvreur;toiture",
    "Carreleur;carrelage",
    "Façadier",
    "Chef de chantier;btp",
    "Conducteur de travaux;btp",
    "Grutier;grue",
    "Soudeur;soudure",
    "Chaudronnier",
    "Mécanicien automobile;mécanicienne;garage;mécanique",
    "Carrossier;carrosserie;peintre auto",
    "Technicien de maintenance;maintenance",
    "Agent de production;opérateur;usine",
    "Opérateur de production;opératrice;usine",
    "Conducteur de ligne;usine",
    "Agent de fabrication;usine",
    "Ouvrier;ouvrière;usine",
    "Câbleur",
    "Frigoriste;climatisation",
    "Technicien en climatisation",
    "Ébéniste",
    "Serrurier",
    "Vitrier",
    "Paysagiste;espaces verts;jardinier",
    "Jardinier;espaces verts",
    "Agent d'espaces verts;jardinier",
    "Agent agricole;agriculture;ferme",
    "Ouvrier agricole;vendanges;récolte",
    "Saisonnier agricole;vendanges;cueillette",
    "Vendangeur;vendanges",
    "Éleveur;élevage",
    "Agent d'abattoir",
    // Bureau, administratif
    "Assistant administratif;assistante;secrétaire",
    "Secrétaire;assistante",
    "Agent d'accueil;hôtesse d'accueil;accueil",
    "Hôte d'accueil;hôtesse;accueil",
    "Comptable;comptabilité",
    "Aide-comptable;comptabilité",
    "Gestionnaire de paie;paie",
    "Assistant RH;ressources humaines",
    "Chargé de recrutement;recruteur;rh",
    "Responsable ressources humaines;drh;rh",
    "Office manager",
    "Gestionnaire administratif",
    "Agent administratif;fonction publique",
    "Juriste;droit",
    "Avocat;droit",
    "Assistant juridique",
    "Conseiller bancaire;banque",
    "Chargé de clientèle;banque;assurance",
    "Agent immobilier;immobilier",
    "Négociateur immobilier;immobilier",
    "Gestionnaire locatif;immobilier",
    "Acheteur;achats",
    "Contrôleur de gestion",
    "Chef de projet",
    "Assistant de direction",
    // Informatique, numérique
    "Développeur;développeuse;programmeur;informatique;web",
    "Développeur web;site;informatique",
    "Développeur mobile;android;ios",
    "Technicien informatique;support;helpdesk",
    "Technicien support;helpdesk;informatique",
    "Administrateur système;réseau;informatique",
    "Data analyst;données",
    "Data scientist;données",
    "Chef de projet informatique",
    "Testeur;qa",
    "Webdesigner;graphiste",
    "Graphiste;design",
    "Community manager;réseaux sociaux",
    "Chargé de communication;communication",
    "Chargé de marketing;marketing",
    "Rédacteur web;rédaction",
    "Monteur vidéo;vidéo",
    "Photographe",
    // Enseignement, formation
    "Professeur;enseignant;prof",
    "Professeur des écoles;instituteur",
    "Formateur;formatrice;formation",
    "Surveillant;assistant d'éducation;aed",
    "Animateur périscolaire;périscolaire",
    "Moniteur d'auto-école",
    "Éducateur sportif;coach sportif;sport",
    "Coach sportif;éducateur sportif",
    "Maître-nageur;piscine",
    // Tourisme, loisirs, culture
    "Agent de voyage;tourisme",
    "Guide touristique",
    "Animateur touristique;camping",
    "Steward;hôtesse de l'air;personnel navigant",
    "Agent d'escale;aéroport",
    "Employé de parc de loisirs",
    "Technicien du spectacle;régisseur",
    // Public, défense
    "Agent de la fonction publique;fonctionnaire",
    "Policier;police",
    "Gendarme;gendarmerie",
    "Militaire;armée",
    "Pompier;sapeur-pompier",
    "Agent de police municipale",
    "Facteur;la poste;courrier",
    "Agent de tri;tri postal",
    // Autres
    "Agent de propreté urbaine;voirie",
    "Agent de déchetterie",
    "Couturier;couture;retouches",
    "Cordonnier",
    "Bijoutier",
    "Toiletteur;animaux",
    "Vétérinaire;animaux",
    "Assistant vétérinaire;animaux",
    "Ingénieur",
    "Architecte",
    "Dessinateur projeteur",
    "Technicien de laboratoire;laboratoire",
    "Alternance",
    "Stage",
    "Job étudiant;étudiant",
    "Intérim",
    "Télétravail",
)

object JobSuggest {

    private data class Entry(val label: String, val words: List<String>)

    private val entries = jobTitles.map { line ->
        val parts = line.split(';')
        Entry(parts[0], parts.map { normalize(it) })
    }

    /** Minuscules, sans accents ni tirets : « Aide-soignante » → « aide soignante ». */
    fun normalize(s: String): String =
        Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()

    /**
     * Propose jusqu'à [max] métiers qui commencent comme le texte tapé.
     * Les recherches récentes de la personne passent en premier.
     */
    fun suggest(input: String, history: List<String>, max: Int = 6): List<String> {
        val q = normalize(input)
        if (q.isEmpty()) return emptyList()

        fun startsWith(text: String) = text.startsWith(q) || text.split(' ').any { it.startsWith(q) }

        val fromHistory = history.filter { startsWith(normalize(it)) }

        // 1) le nom commence par le texte, 2) un mot du nom, 3) un mot-clé (ex : « caces »)
        val first = entries.filter { it.words[0].startsWith(q) }
        val second = entries.filter { e -> e !in first && e.words[0].split(' ').any { it.startsWith(q) } }
        val third = entries.filter { e -> e !in first && e !in second && e.words.drop(1).any { startsWith(it) } }

        return (fromHistory + (first + second + third).map { it.label })
            .distinctBy { normalize(it) }
            .filter { normalize(it) != q } // déjà tapé en entier : inutile de le proposer
            .take(max)
    }
}
