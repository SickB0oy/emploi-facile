# Emploi Facile 📱

Application Android gratuite qui **regroupe les offres d'emploi de plusieurs sites** dans une seule appli, avec un design simple et lisible, pensé pour tout le monde.

## Ce que fait l'application

- **Rechercher** : on écrit un métier et un lieu, et l'appli cherche **en même temps** sur plusieurs sites, **uniquement en France (métropole et Outre-mer)**.
- **Propositions de villes** pendant la frappe : nom de ville, **code postal** (ex : 97200) ou **département** (ex : 69, Guadeloupe). Données officielles de geo.api.gouv.fr.
- **Toutes les offres dans une seule liste** : chaque offre porte une étiquette colorée qui indique son site d'origine. Les doublons sont retirés.
- **Filtrer par site** d'un simple toucher.
- **Fiche claire** : lieu, contrat, salaire, date, description, et un gros bouton « Voir l'offre et postuler ».
- **Favoris ♡** : ils restent enregistrés sur le téléphone, même sans internet.
- **Partager** une offre par SMS, WhatsApp ou e-mail.
- **Autres sites** : Indeed, LinkedIn, HelloWork, Welcome to the Jungle, APEC, Monster, 1jeune1solution, La bonne alternance… s'ouvrent avec la recherche **déjà remplie**.
- Grands textes, contrastes forts, mode sombre automatique, compatible avec TalkBack.

### Sites intégrés

| Site | Ce qu'il apporte | Clé nécessaire ? |
|---|---|---|
| **France Travail** | Les offres officielles du service public | Oui, gratuite |
| **Adzuna** | Regroupe les offres de milliers de sites | Oui, gratuite |
| **Jooble** | Agrégateur international | Oui, gratuite |
| **Remotive** | Télétravail ouvert aux résidents en France | **Non** (fonctionne tout de suite) |

> **Pourquoi Indeed et LinkedIn ne sont pas intégrés directement ?** Ils n'autorisent pas les autres applications à lire leurs offres. L'appli ouvre donc leur site avec votre recherche déjà prête : c'est la méthode autorisée. Adzuna et Jooble reprennent de toute façon une grande partie de ces offres.

---

## 🚀 Obtenir l'application sur votre téléphone (sans rien installer sur l'ordinateur)

GitHub construit l'application tout seul à chaque modification.

1. Sur la page du dépôt GitHub, ouvrez l'onglet **Actions** et attendez que la ligne « Construire l'application » ait une **coche verte ✅** (environ 5 minutes).
2. Revenez sur la page d'accueil du dépôt et cliquez sur **Releases** (colonne de droite).
3. **Depuis votre téléphone Android**, téléchargez le fichier **EmploiFacile.apk**.
4. Ouvrez le fichier. Si Android demande l'autorisation d'« installer des applications inconnues », acceptez pour votre navigateur.
5. C'est installé ! 🎉

Sans aucune clé, l'appli fonctionne déjà avec Remotive et l'onglet « Autres sites ». Ajoutez les clés gratuites ci-dessous pour avoir **beaucoup plus d'offres**.

---

## 🔄 Mises à jour depuis l'application

À chaque ouverture, l'appli regarde s'il existe une version plus récente dans **Releases** et propose de l'installer (bouton aussi dans « Autres sites » → « Rechercher une mise à jour »).

Pour que les mises à jour s'installent par-dessus l'ancienne version, l'appli doit toujours être signée avec **la même clé**. Ajoutez une fois pour toutes ces deux secrets (Settings → Secrets and variables → Actions) :

| Nom du secret | Valeur |
|---|---|
| `KEYSTORE_BASE64` | le contenu du fichier `KEYSTORE_BASE64.txt` fourni |
| `KEYSTORE_PASSWORD` | le mot de passe fourni |

⚠️ Gardez une copie de ces deux valeurs en lieu sûr : sans elles, il faudra désinstaller l'appli pour passer à une nouvelle clé.

---

## 🔑 Ajouter les clés gratuites (recommandé)

Une « clé d'API » est un code qui autorise l'appli à lire les offres d'un site. Elles sont **gratuites**.

### 1. France Travail (le plus important pour la France)
1. Allez sur **https://francetravail.io** et créez un compte.
2. Cliquez sur **« Créer une application »** (donnez-lui le nom « Emploi Facile »).
3. Ajoutez l'API **« Offres d'emploi »** à votre application.
4. Notez l'**identifiant client** et la **clé secrète**.

### 2. Adzuna
1. Allez sur **https://developer.adzuna.com** et inscrivez-vous.
2. Notez l'**Application ID** et l'**Application Key**.

### 3. Jooble
1. Allez sur **https://jooble.org/api/about** et remplissez le formulaire.
2. Vous recevez une **clé** par e-mail.

### Où mettre les clés ?
Dans votre dépôt GitHub : **Settings → Secrets and variables → Actions → New repository secret**. Créez un secret pour chaque clé, avec **exactement** ces noms :

| Nom du secret | Valeur |
|---|---|
| `FT_CLIENT_ID` | identifiant client France Travail |
| `FT_CLIENT_SECRET` | clé secrète France Travail |
| `ADZUNA_APP_ID` | Application ID Adzuna |
| `ADZUNA_APP_KEY` | Application Key Adzuna |
| `JOOBLE_KEY` | clé Jooble |

Ensuite : onglet **Actions → Construire l'application → Run workflow**. Une nouvelle version apparaît dans **Releases** quelques minutes plus tard. Installez-la par-dessus l'ancienne.

> ⚠️ Les clés sont intégrées dans l'application. C'est très bien pour un usage personnel ou un test. Avant de publier sur le Play Store pour des milliers de personnes, il faudra placer les clés sur un petit serveur intermédiaire (étape suivante du projet).

---

## 🛠️ Modifier l'application

Vous pouvez modifier les fichiers directement sur GitHub (icône ✏️ sur un fichier) : l'appli est reconstruite automatiquement.

| Je veux… | Fichier à modifier |
|---|---|
| Changer les couleurs, la taille des textes | `app/src/main/java/com/emploifacile/app/ui/theme/Theme.kt` |
| Changer les textes de l'écran de recherche, les idées de métiers | `.../ui/screens/SearchScreen.kt` |
| Ajouter un site dans « Autres sites » | `.../data/ExternalSites.kt` (une ligne par site) |
| Ajouter un site intégré (avec API) | créer un fichier dans `.../data/sources/` puis l'ajouter dans `.../data/JobRepository.kt` |
| Changer le nom de l'appli | `app/src/main/res/values/strings.xml` |

### Ouvrir le projet dans Android Studio (facultatif)
1. Installez **Android Studio** (gratuit) : https://developer.android.com/studio
2. **File → Open** et choisissez le dossier du projet.
3. Pour les clés, créez un fichier `local.properties` à la racine avec :
   ```
   FT_CLIENT_ID=...
   FT_CLIENT_SECRET=...
   ADZUNA_APP_ID=...
   ADZUNA_APP_KEY=...
   JOOBLE_KEY=...
   ```
   (Ce fichier n'est jamais envoyé sur GitHub.)
4. Branchez votre téléphone (ou lancez un émulateur) et cliquez sur ▶️.

---

## Organisation du code

```
app/src/main/java/com/emploifacile/app/
├── MainActivity.kt          → démarrage + barre d'onglets en bas
├── data/
│   ├── Job.kt               → ce qu'est une « offre »
│   ├── JobRepository.kt     → interroge tous les sites en même temps
│   ├── ExternalSites.kt     → liste des « Autres sites »
│   ├── FavoritesStore.kt    → sauvegarde des favoris
│   └── sources/             → un fichier par site intégré
└── ui/
    ├── AppViewModel.kt      → la logique (recherche, favoris…)
    ├── theme/Theme.kt       → couleurs et textes
    └── screens/             → les écrans
```

Technologies : Kotlin, Jetpack Compose, Material 3. Android 8.0 minimum.
