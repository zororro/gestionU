# Guide complet du projet gestionU

## 1. Résumé en 10 lignes

1. gestionU est une application de gestion universitaire pour consulter les filières et les étudiants.
2. Un utilisateur peut s’inscrire, se connecter, rechercher un étudiant et modifier ses informations.
3. Le site web permet les mêmes fonctions principales dans le navigateur.
4. L’application Android utilise Java et présente les données dans une interface moderne avec une barre en bas.
5. Laravel sert de back-end et fournit les pages web et une API au format JSON.
6. L’application Android appelle Laravel avec des requêtes HTTP envoyées par `HttpURLConnection`.
7. Sanctum protège les fonctions sensibles avec un jeton comme une clé temporaire.
8. Les étudiants appartiennent à une filière; les photos sont enregistrées sur le serveur.
9. Les utilisateurs sont enregistrés dans MySQL avec des mots de passe hachés.
10. Les trois parties sont reliées par les routes `/api/...`, les ressources JSON et l’adresse Android `10.0.2.2:8000`.

## 2. Technologies et versions

| Élément | Version ou détail |
|---|---|
| PHP | 8.3.37 |
| Laravel | 13.46.0 |
| Composer | disponible dans le système; dépendances Laravel dans `composer.json` |
| Node.js | v24.15.0 |
| npm | 11.12.1 |
| Vite | 8.0.0 |
| Tailwind CSS | 4.0.0 |
| Base de données | MySQL XAMPP, base `db_gestion`, port déclaré dans le projet : 3307 |
| Sanctum | 4.5.0 |
| PHPUnit | 12.5.48 |
| Laravel Pint | 1.32.3 |
| Android Gradle Plugin | 9.5.3 |
| Gradle wrapper | 9.6.0 |
| Android Java | Java 11 pour la compilation |
| SDK Android | compileSdk 37, targetSdk 36, minSdk 24 |
| AppCompat | 1.7.0 |
| Material Components | 1.12.0 dans la dépendance actuelle |
| Activity KTX | 1.13.0 |
| ConstraintLayout | 1.4.0 |
| Glide | 4.16.0 |
| Retrofit | absent |
| Appel réseau Android | `HttpURLConnection`, sans Retrofit |

Laravel Boost 2.11.1 est installé pour aider une autre IA à comprendre les conventions du projet.

## 3. Arborescence des fichiers

```text
C:\Projets\gestionU
├── app\
│   ├── Http\
│   │   ├── Controllers\
│   │   │   ├── AuthController.php              # inscription, connexion, déconnexion web
│   │   │   ├── HomeController.php              # compteurs et derniers étudiants
│   │   │   ├── FiliereController.php           # page web des filières
│   │   │   ├── EtudiantController.php          # liste, détails, création, modification, photo
│   │   │   └── Api\
│   │   │       ├── AuthApiController.php       # inscription, connexion, déconnexion API
│   │   │       ├── FiliereApiController.php    # CRUD JSON des filières
│   │   │       ├── EtudiantApiController.php   # CRUD JSON, recherche, suppression, photo
│   │   │       ├── EnseignantApiController.php # CRUD JSON des enseignants
│   │   │       ├── CoursApiController.php      # CRUD JSON et filtrage des cours
│   │   │       └── StatsApiController.php      # compteurs étudiants et filières
│   │   ├── Middleware\
│   │   │   └── ForceJsonResponse.php           # force Accept: application/json sur /api/*
│   │   ├── Requests\
│   │   │   ├── StoreFiliereRequest.php         # validation création filière
│   │   │   ├── UpdateFiliereRequest.php        # validation modification filière
│   │   │   ├── StoreEtudiantRequest.php        # validation création étudiant
│   │   │   ├── UpdateEtudiantRequest.php       # validation modification étudiant
│   │   │   ├── StoreEnseignantRequest.php      # validation création enseignant
│   │   │   ├── UpdateEnseignantRequest.php     # validation modification enseignant
│   │   │   ├── StoreCoursRequest.php           # validation création cours
│   │   │   └── UpdateCoursRequest.php          # validation modification cours
│   │   └── Resources\
│   │       ├── EtudiantResource.php            # format JSON d'un étudiant
│   │       ├── FiliereResource.php             # format JSON d'une filière
│   │       ├── EnseignantResource.php          # format JSON d'un enseignant
│   │       └── CoursResource.php               # format JSON d'un cours
│   └── Models\
│       ├── User.php                            # utilisateur connecté
│       ├── Filiere.php                         # filière, relations etudiants() et cours()
│       ├── Etudiant.php                        # étudiant, relation filiere()
│       ├── Enseignant.php                      # enseignant, relation cours()
│       └── Cours.php                           # cours, relations filiere() et enseignant()
├── routes\
│   ├── web.php                                 # pages visibles dans le navigateur
│   └── api.php                                 # routes JSON /api/...
├── database\
│   ├── migrations\                             # création et modification des tables
│   ├── factories\                              # générateurs de données de test
│   └── seeders\
│       ├── DatabaseSeeder.php                  # lance les autres seeders
│       ├── FiliereSeeder.php                   # INFO, GEST, DROI
│       ├── EtudiantSeeder.php                  # huit étudiants fictifs
│       ├── EnseignantSeeder.php                # quatre enseignants fictifs
│       └── CoursSeeder.php                     # quatre cours fictifs
├── resources\views\
│   ├── layouts\app.blade.php                   # menu, mises en page communes
│   ├── home.blade.php                          # page d'accueil
│   ├── auth\login.blade.php                    # formulaire de connexion
│   ├── auth\register.blade.php                 # formulaire d'inscription
│   ├── filieres\index.blade.php                # liste des filières
│   └── etudiants\
│       ├── index.blade.php                     # recherche et liste
│       ├── create.blade.php                    # création
│       ├── edit.blade.php                      # modification
│       ├── show.blade.php                      # détails et photo
│       └── partials\form.blade.php             # champs communs création/modification
├── public\
│   ├── css\style.css                           # couleurs, police, cartes, navigation
│   └── images\default-avatar.svg               # image par défaut
├── storage\app\public\photos\                  # photos réelles, ignorées par Git
├── tests\Feature\
│   ├── ApiTest.php                             # tests des routes API
│   └── GestionUTest.php                        # tests du site web
├── android\
│   ├── build.gradle.kts                        # configuration Gradle racine
│   ├── settings.gradle.kts                     # modules Android
│   ├── gradle\libs.versions.toml               # versions des bibliothèques
│   └── app\
│       ├── build.gradle.kts                    # SDK, dépendances, application Android
│       └── src\main\
│           ├── AndroidManifest.xml             # permissions, activités, FileProvider
│           ├── java\com\example\gestionu\
│           │   ├── MainActivity.java           # navigation basse, écrans principaux
│           │   └── DetailActivity.java         # détails, caméra, photo
│           └── res\
│               ├── layout\activity_main.xml    # structure écran principal
│               ├── layout\activity_detail.xml  # structure écran détails
│               ├── values\colors.xml           # couleurs Android
│               ├── values\strings.xml          # nom de l'application
│               ├── values\themes.xml           # thème Material
│               ├── drawable\                   # icônes et avatar par défaut
│               ├── color\nav_item_colors.xml   # couleur des onglets
│               └── xml\file_paths.xml          # dossiers visibles par FileProvider
├── .gitignore                                  # inclut storage/app/public/photos/*
└── GUIDE_PROJET.md                             # ce guide
```

## 4. Base de données

### Tables principales

| Table | Colonnes importantes | Relations |
|---|---|---|
| `users` | `id`, `name`, `email`, `email_verified_at`, `password`, `remember_token`, `created_at`, `updated_at` | peut posséder des jetons Sanctum |
| `password_reset_tokens` | `email`, `token`, `created_at` | liée à l'e-mail utilisateur, sans clé étrangère créée ici |
| `sessions` | `id`, `user_id`, `ip_address`, `user_agent`, `payload`, `last_activity` | `user_id` peut référencer un utilisateur |
| `cache` | `key`, `value`, `expiration` | aucune relation métier |
| `cache_locks` | `key`, `owner`, `expiration` | aucune relation métier |
| `jobs` | `id`, `queue`, `payload`, `attempts`, `reserved_at`, `available_at`, `created_at` | aucune relation métier |
| `job_batches` | `id`, `name`, `total_jobs`, `pending_jobs`, `failed_jobs`, `failed_job_ids`, `options`, `cancelled_at`, `created_at`, `finished_at` | aucune relation métier |
| `failed_jobs` | `id`, `uuid`, `connection`, `queue`, `payload`, `exception`, `failed_at` | aucune relation métier |
| `filieres` | `id`, `code`, `nom`, `description`, `created_at`, `updated_at` | une filière possède plusieurs étudiants et plusieurs cours |
| `etudiants` | `id`, `matricule`, `nom`, `prenom`, `email`, `telephone`, `date_naissance`, `filiere_id`, `photo`, `created_at`, `updated_at` | appartient à une filière |
| `enseignants` | `id`, `nom`, `prenom`, `email`, `specialite`, `telephone`, `created_at`, `updated_at` | un enseignant dispense plusieurs cours |
| `cours` | `id`, `code`, `intitule`, `description`, `volume_horaire`, `filiere_id`, `enseignant_id`, `created_at`, `updated_at` | appartient à une filière et à un enseignant |
| `personal_access_tokens` | `id`, `tokenable_type`, `tokenable_id`, `name`, `token`, `abilities`, `last_used_at`, `expires_at`, `created_at`, `updated_at` | jetons appartenant à un utilisateur |

Schéma simple :

```text
filieres 1  <----  N etudiants
    id                 filiere_id

filieres 1  <----  N cours  ---->  1 enseignants
    id               filiere_id / enseignant_id   id

users 1  <----  N personal_access_tokens
  id                 tokenable_id / tokenable_type
```

Dans `Etudiant`, `filiere()` utilise `belongsTo`. Dans `Filiere`, `etudiants()` et `cours()` utilisent `hasMany`.
Dans `Enseignant`, `cours()` utilise `hasMany`. Dans `Cours`, `filiere()` et `enseignant()` utilisent `belongsTo`.
La suppression d'une filière ou d'un enseignant ayant des enregistrements liés renvoie `409 Conflict` dans l'API au lieu de supprimer en cascade.
Le matricule et l'e-mail sont uniques dans `etudiants`; le code est unique dans `filieres` et `cours`; l'e-mail est unique dans `enseignants`.

### Recréer la base sur un autre ordinateur

Créer la base MySQL sans supprimer les données existantes, puis vérifier les variables locales suivantes dans `.env` : `DB_CONNECTION`, `DB_HOST`, `DB_PORT`, `DB_DATABASE`, `DB_USERNAME`, `DB_PASSWORD`, `APP_URL`.
Ne jamais copier les valeurs secrètes dans ce guide ou sur GitHub.

```powershell
cd C:\Projets\gestionU
composer install
npm install
copy .env.example .env
php artisan key:generate
php artisan migrate
php artisan db:seed
php artisan storage:link
```

La commande autorisée est `php artisan migrate`. Ne lance jamais `migrate:fresh` ou `db:wipe`.

## 5. Back-end Laravel

### Routes web

| Adresse | Méthode | Contrôleur | Rôle | Connexion |
|---|---|---|---|---|
| `/` | GET | `HomeController@index` | accueil, compteurs, derniers étudiants si connecté | non |
| `/filieres` | GET | `FiliereController@index` | liste des filières | non |
| `/filieres/{id}` | GET | fermeture dans `routes/web.php` | affiche seulement le nom de la filière | non |
| `/connexion` | GET | `AuthController@showLogin` | formulaire de connexion | invité |
| `/connexion` | POST | `AuthController@login` | vérifie les identifiants | invité |
| `/inscription` | GET | `AuthController@showRegister` | formulaire d'inscription | invité |
| `/inscription` | POST | `AuthController@register` | crée l'utilisateur web | invité |
| `/deconnexion` | POST | `AuthController@logout` | ferme la session web | oui |
| `/etudiants` | GET | `EtudiantController@index` | recherche et liste paginée | oui |
| `/etudiants/create` | GET | `EtudiantController@create` | formulaire de création | oui |
| `/etudiants` | POST | `EtudiantController@store` | ajoute un étudiant | oui |
| `/etudiants/{etudiant}` | GET | `EtudiantController@show` | détails et photo | oui |
| `/etudiants/{etudiant}/edit` | GET | `EtudiantController@edit` | formulaire de modification | oui |
| `/etudiants/{etudiant}` | PUT/PATCH | `EtudiantController@update` | modifie un étudiant | oui |
| `/etudiants/{etudiant}/photo` | POST | `EtudiantController@uploadPhoto` | ajoute ou remplace la photo | oui |

### Routes API

Toutes les routes sont sous `/api` et renvoient toujours du JSON (y compris les erreurs `401`, `404`, `409`, `422`), grâce à `ForceJsonResponse` et `shouldRenderJsonWhen`.
Codes HTTP utilisés : `200` (lecture/modification), `201` (création), `204` (suppression sans contenu), `401` (non authentifié), `404` (introuvable), `409` (conflit lors d'une suppression avec données liées), `422` (erreur de validation).

| Adresse | Méthode | Paramètres / Corps | Réponse JSON ou statut | Token |
|---|---|---|---|---|
| `/api` | GET | aucun | `{"message":"API GestionU disponible","endpoints":{...}}` | non |
| `/api/stats` | GET | aucun | `{"data":{"etudiants":8,"filieres":3}}` | non |
| `/api/register` | POST | `name`, `email`, `password`, `password_confirmation` | utilisateur, message et `token` (`201`) | non |
| `/api/login` | POST | `email`, `password` | utilisateur, message et `token` (`200`) | non |
| `/api/logout` | POST | aucun | `{"message":"Déconnexion réussie."}` (`200`) | oui |
| `/api/filieres` | GET | aucun | liste des filières sous `data` (`200`) | non |
| `/api/filieres/{id}` | GET | identifiant numérique | filière sous `data` (`200`), `404` si absente | non |
| `/api/filieres` | POST | `code`, `nom`, `description` | filière créée sous `data` (`201`) | oui |
| `/api/filieres/{id}` | PUT/PATCH | `code`, `nom`, `description` | filière modifiée sous `data` (`200`) | oui |
| `/api/filieres/{id}` | DELETE | aucun | `204` si supprimée, `409` si étudiants/cours liés | oui |
| `/api/etudiants?q=&page=&per_page=&sort=` | GET | `q` optionnel (nom, prénom, matricule, e-mail), `page`, `per_page`, `sort` | collection paginée sous `data` avec `meta` (`200`) | oui |
| `/api/etudiants/{id}` | GET | identifiant numérique | étudiant avec `filiere` sous `data` (`200`), `404` si absent | oui |
| `/api/etudiants` | POST | `matricule`, `nom`, `prenom`, `email`, `telephone`, `date_naissance`, `filiere_id` | nouvel étudiant sous `data` (`201`) | oui |
| `/api/etudiants/{id}` | PUT/PATCH | `matricule`, `nom`, `prenom`, `email`, `telephone`, `date_naissance`, `filiere_id` | étudiant modifié sous `data` (`200`) | oui |
| `/api/etudiants/{id}` | DELETE | aucun | `204` sans contenu (`404` si absent) | oui |
| `/api/etudiants/{id}/photo` | POST multipart | champ fichier `photo` | étudiant avec `photo_url` et message (`200`) | oui |
| `/api/enseignants` | GET | aucun | liste des enseignants sous `data` (`200`) | oui |
| `/api/enseignants/{id}` | GET | identifiant numérique | enseignant avec `cours` sous `data` (`200`), `404` si absent | oui |
| `/api/enseignants` | POST | `nom`, `prenom`, `email`, `specialite`, `telephone` | enseignant créé sous `data` (`201`) | oui |
| `/api/enseignants/{id}` | PUT/PATCH | `nom`, `prenom`, `email`, `specialite`, `telephone` | enseignant modifié sous `data` (`200`) | oui |
| `/api/enseignants/{id}` | DELETE | aucun | `204` si supprimé, `409` si cours liés | oui |
| `/api/cours?filiere_id=&enseignant_id=` | GET | filtres optionnels `filiere_id`, `enseignant_id` | liste des cours avec `filiere` et `enseignant` (`200`) | oui |
| `/api/cours/{id}` | GET | identifiant numérique | cours avec `filiere` et `enseignant` (`200`), `404` si absent | oui |
| `/api/cours` | POST | `code`, `intitule`, `description`, `volume_horaire`, `filiere_id`, `enseignant_id` | cours créé sous `data` (`201`) | oui |
| `/api/cours/{id}` | PUT/PATCH | `code`, `intitule`, `description`, `volume_horaire`, `filiere_id`, `enseignant_id` | cours modifié sous `data` (`200`) | oui |
| `/api/cours/{id}` | DELETE | aucun | `204` sans contenu (`404` si absent) | oui |

Exemple de liste paginée :

```json
{
  "data": [],
  "links": {},
  "meta": {
    "current_page": 1,
    "per_page": 15,
    "total": 0
  }
}
```

Exemple d'étudiant :

```json
{
  "data": {
    "id": 1,
    "matricule": "ETU-2026-001",
    "nom": "Diallo",
    "prenom": "Aminata",
    "email": "aminata.diallo@gestionu.edu",
    "telephone": "+223 70 00 0001",
    "date_naissance": "2001-01-10",
    "filiere_id": 1,
    "photo_url": "http://10.0.2.2:8000/storage/photos/fichier.jpg",
    "filiere": {
      "id": 1,
      "code": "INFO",
      "nom": "Informatique",
      "description": "Génie logiciel"
    }
  }
}
```

### Exemples de requêtes curl et réponses (Postman)

Une collection prête à importer se trouve à la racine : `gestionU.postman_collection.json`.

1. Connexion pour obtenir le jeton Sanctum :

```bash
curl -X POST http://127.0.0.1:8000/api/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password"}'
```

Réponse (`200 OK`) :

```json
{
  "message": "Connexion réussie.",
  "user": { "id": 1, "name": "Test User", "email": "test@example.com" },
  "token": "1|exempleDeJetonSanctum..."
}
```

2. Créer un enseignant (`201 Created`) :

```bash
curl -X POST http://127.0.0.1:8000/api/enseignants \
  -H "Authorization: Bearer VOTRE_JETON" \
  -H "Content-Type: application/json" \
  -d '{"nom":"Diakité","prenom":"Sékou","email":"sekou.diakite@gestionu.edu","specialite":"Sécurité","telephone":"+223 66 22 33 44"}'
```

3. Filtrer les cours par filière et enseignant (`200 OK`) :

```bash
curl -X GET "http://127.0.0.1:8000/api/cours?filiere_id=1&enseignant_id=1" \
  -H "Authorization: Bearer VOTRE_JETON"
```

4. Rechercher un étudiant par nom, prénom, matricule ou e-mail (`200 OK`) :

```bash
curl -X GET "http://127.0.0.1:8000/api/etudiants?q=aminata.diallo@gestionu.edu" \
  -H "Authorization: Bearer VOTRE_JETON"
```

5. Tenter de supprimer une filière ayant des étudiants ou cours (`409 Conflict`) :

```bash
curl -X DELETE http://127.0.0.1:8000/api/filieres/1 \
  -H "Authorization: Bearer VOTRE_JETON"
```

Réponse (`409 Conflict`) :

```json
{
  "message": "Impossible de supprimer cette filière car elle contient des étudiants ou des cours associés."
}
```

### Rôle des contrôleurs

- `AuthController` : formulaires web, hachage du mot de passe, session web, redirections.
- `HomeController` : compteurs des modèles et quatre derniers étudiants seulement pour un utilisateur connecté.
- `FiliereController` : charge les filières avec le nombre d'étudiants associés.
- `EtudiantController` : recherche, pagination, détails, création, modification et upload web.
- `AuthApiController` : inscription/connexion API, création du jeton Sanctum, révocation à la déconnexion.
- `FiliereApiController` : CRUD complet JSON des filières avec protection `409` en cas d'étudiants ou cours liés.
- `StatsApiController` : compte les étudiants et les filières.
- `EtudiantApiController` : recherche (nom, prénom, matricule, e-mail), pagination, détail, création, modification, suppression et photo API.
- `EnseignantApiController` : CRUD complet JSON des enseignants avec protection `409` en cas de cours liés.
- `CoursApiController` : CRUD complet JSON des cours et filtrage par `filiere_id` et `enseignant_id`.

### Rôle des modèles

- `User` : utilisateur connecté, hachage de mot de passe, jetons Sanctum.
- `Filiere` : code, nom, description, liste des étudiants et des cours.
- `Etudiant` : matricule, nom, prénom, e-mail, téléphone, date de naissance, filière, chemin de photo.
- `Enseignant` : nom, prénom, e-mail, spécialité, téléphone, liste des cours.
- `Cours` : code, intitulé, description, volume horaire, filière et enseignant.

### Rôle des Resources et Form Requests

- `EtudiantResource`, `FiliereResource`, `EnseignantResource`, `CoursResource` : transforment les modèles Eloquent en JSON propre.
- `Store*Request` et `Update*Request` : valident les champs obligatoires, l'unicité (`code`, `matricule`, `email`) et l'existence des clés étrangères (`filiere_id`, `enseignant_id`) avec des messages en français.

### Inscription, connexion et jeton

L'inscription web crée un utilisateur avec `Hash::make`, ouvre une session Laravel et redirige vers les étudiants.
L'inscription API crée le même utilisateur puis appelle `createToken('mobile-app')`.
Le texte renvoyé par `plainTextToken` est le jeton Sanctum envoyé dans l'en-tête `Authorization: Bearer ...`.
Android garde ce jeton dans `SharedPreferences`.
La connexion vérifie le mot de passe haché avec `Hash::check`.
La déconnexion API supprime le jeton courant. Le site web ferme la session classique.

### Recherche

Le paramètre `q` cherche dans `nom`, `prenom`, `matricule` et `email` avec quatre conditions `WHERE`.
La recherche web utilise 10 résultats par page.
La recherche API utilise `per_page` avec une limite maximale de 100.
Le tri API peut être alphabétique ou par date récente.

### Photos

Le champ fichier doit être obligatoire, être une vraie image, avoir une extension JPG/JPEG/PNG et peser au maximum 2048 kilo-octets.
Laravel stocke le fichier dans `storage/app/public/photos`.
La base conserve seulement son chemin relatif, par exemple `photos/abc.jpg`.
Avant d'enregistrer une nouvelle photo, l'application garde l'ancien chemin puis supprime uniquement cette ancienne photo après avoir enregistré la nouvelle.
`php artisan storage:link` crée `public/storage`, qui renvoie vers `storage/app/public`.
`photo_url` vaut `null` si aucune photo n'est enregistrée.

## 6. Site web

La page commune est `resources/views/layouts/app.blade.php`.
Elle contient le titre, le menu de navigation, les messages de succès ou d'erreur, le contenu et le pied de page.
Les pages principales sont :

- `home.blade.php` : accueil, compteurs et étudiants récents.
- `auth/login.blade.php` : connexion.
- `auth/register.blade.php` : inscription.
- `filieres/index.blade.php` : cartes des filières.
- `etudiants/index.blade.php` : recherche, tableau, pagination, bouton Ajouter.
- `etudiants/create.blade.php` : formulaire de création.
- `etudiants/edit.blade.php` : formulaire de modification.
- `etudiants/show.blade.php` : détails, photo ronde et formulaire d'upload.

Le thème est dans `public/css/style.css`.
Les couleurs sont déclarées au début dans `:root` avec `--primary`, `--accent`, `--bg-page`, `--text-main` et `--border-color`.
La police est déclarée dans `--font-family`.
Pour changer le bleu, modifier les variables et `colors.xml` Android afin de conserver la même apparence.

## 7. Application Android

### Écrans

| Onglet ou écran | Contenu |
|---|---|
| Accueil | message de bienvenue, statistiques, derniers étudiants |
| Recherche | champ de recherche, pagination, cartes, bouton Ajouter |
| Filières | liste des filières |
| Compte | connexion, inscription, profil, déconnexion |
| Détails | toutes les informations, photo, prise de photo, modification, retour |

La barre du bas est `BottomNavigationView` dans `activity_main.xml`.
Les quatre onglets sont créés en Java dans `MainActivity.addNavigationItems()`.
Les écrans sont remplacés dans `contentFrame`; ils ne sont pas quatre `Activity` séparées.

### Adresse du serveur

L'adresse centrale est dans `MainActivity.API_BASE` :

```java
public static final String API_BASE = "http://10.0.2.2:8000/api";
```

- `10.0.2.2` représente l'ordinateur hôte depuis l'émulateur Android.
- Si l'application est sur un vrai téléphone, remplacer cette adresse par l'adresse locale du PC, accessible depuis le Wi-Fi.

Les requêtes utilisent `HttpURLConnection`.
Chaque requête ajoute `Accept: application/json`.
Les routes privées ajoutent `Authorization: Bearer <jeton>`.
L'upload photo construit un corps multipart, comme une page web qui envoie un fichier.

### Jeton

`SharedPreferences` garde les valeurs `auth_token`, `user_name` et `user_email`.
Ces valeurs sont enregistrées après une inscription ou une connexion API.
Un code 401 efface le jeton et demande à l'utilisateur de se reconnecter.
La déconnexion envoie `/api/logout`, puis efface les données locales.

### Étudiant

`MainActivity.createStudentCard()` affiche une photo ronde à gauche grâce à Glide.
Une photo absente utilise `R.drawable.ic_default_avatar`.
`DetailActivity` charge tous les détails et affiche aussi la photo avec Glide.
Le bouton Modifier ouvre le même formulaire de création/modification utilisé dans Android.

### Caméra et photo

`AndroidManifest.xml` demande `android.permission.INTERNET`, `android.permission.CAMERA` et déclare un FileProvider.
`file_paths.xml` autorise les dossiers `Pictures` et `uploads`.
`DetailActivity.requestCameraPermission()` demande la permission.
`openCamera()` ouvre la caméra et enregistre un fichier temporaire.
Après la prise, `sendCapturedPhoto()` réduit l'image à environ 800 pixels de large.
La photo est envoyée à `POST /api/etudiants/{id}/photo`.

### Couleurs, textes, icônes

- Couleurs Android : `android/app/src/main/res/values/colors.xml`.
- Textes visibles : Java ou `res/values/strings.xml`.
- Icônes système : Java utilise principalement les icônes Android natives.
- Icône par défaut : `android/app/src/main/res/drawable/ic_default_avatar.xml`.
- Logo Android : dossiers `res/mipmap-*`.
- Barre du bas : `activity_main.xml` et `MainActivity.addNavigationItems()`.

## 8. Liste des modifications faites

| Commit | Grande étape |
|---|---|
| `ffe2f81` | premier projet gestionU avec le modèle Filiere |
| `40a772a` à `86a0ca2` | tables et pages de filières |
| `69a0334` | ajout de la table et des fonctions liées aux étudiants |
| `3a005d8` | site web complet, authentification, recherche, détails, pagination et seeders |
| `72249a0` | API REST Sanctum, migration des jetons, application Android initiale |
| `b0fce89` | configuration Laravel Boost |
| `773e252` | statistiques API et pagination/recherche des étudiants |
| `9f9843f`, `596b847` | corrections des routes et des erreurs françaises |
| `0b66f9d` | quatre onglets Android, accueil, recherche, filières, compte |
| `dd098f0` | ajout de l'index API avec les statistiques |
| `2cde0a9` | accueil web moderne, cartes filières, navigation mobile |
| `df8b3eb` | création/modification web et API des étudiants |
| `1489d00` | formulaires de création/modification dans Android |
| `9b15bdd` | colonne nullable `photo` sur les étudiants |
| `05c0edd` | upload photo API/web, remplacement, lien public, avatar |
| `bc62dca` | caméra Android, aperçu, envoi, Glide et photo ronde |

Avant ces derniers changements, le projet possédait déjà les modèles `Filiere` et `Etudiant`, les migrations principales, l'inscription web, la connexion web, une API JSON, Sanctum, la recherche et les détails d'étudiants. Android pouvait déjà se connecter, garder son jeton, rechercher et ouvrir les détails.

## 9. Comment lancer le projet

### Première installation

```powershell
cd C:\Projets\gestionU
composer install
npm install
php artisan key:generate
php artisan migrate
php artisan db:seed
php artisan storage:link
```

Si `.env` n'existe pas :

```powershell
copy .env.example .env
```

Puis configure les noms de variables nécessaires : `DB_CONNECTION`, `DB_HOST`, `DB_PORT`, `DB_DATABASE`, `DB_USERNAME`, `DB_PASSWORD`, `APP_URL`.
Ne lis pas, ne publie pas et ne copie pas les valeurs secrètes dans Git.

### Démarrer MySQL

1. Ouvre le panneau XAMPP.
2. Démarre MySQL.
3. Vérifie que MySQL utilise le port configuré 3307.
4. Vérifie que la base `db_gestion` existe.

### Démarrer Laravel

```powershell
cd C:\Projets\gestionU
php artisan serve --host=0.0.0.0 --port=8000
```

Site web : `http://127.0.0.1:8000`

API depuis Windows : `http://127.0.0.1:8000/api/stats`

API depuis l'émulateur : `http://10.0.2.2:8000/api/stats`

### Tester l'API dans le navigateur

- `http://127.0.0.1:8000/api`
- `http://127.0.0.1:8000/api/filieres`
- `http://127.0.0.1:8000/api/stats`
- Les routes étudiants exigent un jeton Sanctum.

### Android Studio

1. Ouvre le dossier `C:\Projets\gestionU\android`.
2. Attends que Gradle télécharge les dépendances.
3. Lance un AVD Android avec API 24 au minimum.
4. Vérifie que le serveur Laravel tourne sur `0.0.0.0:8000`.
5. Lance l'application avec le bouton Run.

Pour activer une caméra virtuelle :

1. Lance l'AVD.
2. Ouvre `⋮`.
3. Choisis `Extended controls`.
4. Choisis `Camera`.
5. Configure une caméra avant ou arrière sur `VirtualScene` ou `Webcam0`.
6. Dans Android, autorise la permission caméra.

### Erreurs courantes

| Problème | Vérifier |
|---|---|
| `SQLSTATE[HY000] [2002]` | MySQL XAMPP, port 3307, base créée |
| `Access denied for user` | noms `DB_USERNAME` et `DB_PASSWORD` dans `.env`, sans les publier |
| Android ne rejoint pas Laravel | serveur lancé avec `--host=0.0.0.0`, adresse `10.0.2.2:8000` |
| `401 Unauthorized` | connexion Android effectuée, jeton présent |
| `419` sur un formulaire web | cookie et jeton CSRF `@csrf` |
| `404` sur une photo | lancer `php artisan storage:link` |
| photo refusée | JPG/JPEG/PNG seulement, 2 Mo maximum |
| `GD extension is not installed` | lié aux tests artificiels; les tests actuels utilisent un PNG encodé pour éviter cette dépendance |
| émulateur hors ligne | `adb devices`, relancer l'émulateur si nécessaire |

### Comment vérifier le projet

Voici les étapes simples pour vérifier tout le projet (base de données, API, site web et application Android) :

1. **Vérifier les tests Laravel (sans toucher à `db_gestion`)** :
   ```powershell
   cd C:\Projets\gestionU
   php artisan test
   ```
   Résultat attendu : `26 passed` (`301 assertions`), car `phpunit.xml` utilise une base SQLite temporaire en mémoire (`:memory:`).

2. **Vérifier que le seeder est relançable sans doublons** :
   ```powershell
   php artisan db:seed --class=EtudiantSeeder
   ```
   Résultat attendu : `DONE`, et la table `etudiants` dans `db_gestion` reste à `245` lignes sans erreur ni modification.

3. **Démarrer MySQL et le serveur Laravel** :
   - Lance **MySQL** dans XAMPP (port `3307`, base `db_gestion`).
   - Démarre Laravel :
     ```powershell
     cd C:\Projets\gestionU
     php artisan serve --host=0.0.0.0 --port=8000
     ```

4. **Vérifier le site web et l'API dans le navigateur** :
   - Site web (thème crème, vert olive et cartes en verre dépoli) : ouvre `http://127.0.0.1:8000` (accueil avec `245` étudiants et `3` filières), puis `http://127.0.0.1:8000/filieres` et `http://127.0.0.1:8000/connexion`.
   - API JSON : ouvre `http://127.0.0.1:8000/api/stats` (doit afficher `{"data":{"etudiants":245,"filieres":3}}`) et `http://127.0.0.1:8000/api/filieres`.

5. **Compiler et vérifier l'application Android sur l'émulateur** :
   ```powershell
   cd C:\Projets\gestionU\android
   .\gradlew.bat assembleDebug
   ```
   Résultat attendu : `BUILD SUCCESSFUL` et création de `android\app\build\outputs\apk\debug\app-debug.apk`.
   - Ouvre l'émulateur dans Android Studio (ou vérifie qu'il est détecté avec `adb devices`), puis installe l'APK :
     ```powershell
     adb install -r C:\Projets\gestionU\android\app\build\outputs\apk\debug\app-debug.apk
     ```
   - Parcours attendu dans l'application :
     1. **Splash** : fond crème (`#EDEAE3`) avec logo chapeau + livre ouvert vert olive/sauge et année universitaire.
     2. **Accueil (non connecté)** : 4 cartes (`245` étudiants, `3` filières, `—` pour enseignants et cours).
     3. **Compte → Connexion** : connecte-toi avec `test@example.com` et `password`.
     4. **Accueil connecté** : les 4 cartes affichent `245`, `3`, `4`, `4`, suivies de la section **Derniers étudiants**.
     5. **Recherche** : liste paginée `Affichage de 20 sur 245 étudiants`; teste une recherche par nom (`Diallo`) puis par e-mail (`aminata.diallo@gestionu.edu`), et touche une carte pour ouvrir la fiche **Détails de l'étudiant**.
     6. **Filières** : affiche `Droit`, `Gestion` et `Informatique`.
     7. **Compte → Se déconnecter** : revient à l'écran de connexion et réinitialise les données privées.

## 10. Comment faire les modifications courantes

### Ajouter une colonne

Fichiers :

- nouvelle migration dans `database/migrations`
- propriété `$fillable` dans `app/Models`
- ressources/API et formulaires concernés

Commandes :

```powershell
php artisan make:migration add_nom_colonne_to_nom_table --table=nom_table
php artisan migrate
```

Ne jamais utiliser `migrate:fresh` ou `db:wipe`.

### Ajouter une route API

Fichiers :

- `routes/api.php`
- contrôleur dans `app/Http/Controllers/Api`
- request de validation si nécessaire
- tests dans `tests/Feature/ApiTest.php`

Exemple de test :

```powershell
php artisan test --compact tests\Feature\ApiTest.php
```

### Ajouter une page web

Fichiers :

- route dans `routes/web.php`
- contrôleur dans `app/Http/Controllers`
- vue dans `resources/views`
- style dans `public/css/style.css`
- test dans `tests/Feature/GestionUTest.php`

### Ajouter un écran Android

Fichiers :

- nouvelle `Activity` dans `android/app/src/main/java/com/example/gestionu`
- layout XML dans `android/app/src/main/res/layout`
- permissions dans `AndroidManifest.xml`
- accès API dans `MainActivity.java` ou dans une nouvelle classe

```powershell
cd C:\Projets\gestionU\android
.\gradlew.bat assembleDebug
```

### Changer les couleurs, la police ou le logo

- couleurs web : `public/css/style.css`, bloc `:root`
- police web : variable `--font-family`
- couleurs Android : `android/app/src/main/res/values/colors.xml`
- thème Android : `android/app/src/main/res/values/themes.xml`
- texte Android : `strings.xml` et fichiers Java
- logo Android : dossiers `res/mipmap-*`
- avatar par défaut Android : `res/drawable/ic_default_avatar.xml`

### Changer l'adresse du serveur Android

Modifier seulement :

```text
android/app/src/main/java/com/example/gestionu/MainActivity.java
API_BASE
```

Pour l'émulateur utiliser `10.0.2.2:8000`.
Pour un vrai téléphone utiliser l'adresse réseau du PC.

### Ajouter des étudiants de test

Fichier :

- `database/seeders/EtudiantSeeder.php`

Après ajout :

```powershell
php artisan db:seed --class=EtudiantSeeder
```

Le seeder utilise `firstOrCreate` pour éviter les doublons.
Ne pas lancer `migrate:fresh`.

## 11. Ce qui marche, ce qui ne marche pas et ce qui reste

### Ce qui marche

- lancement de Laravel et de l'API locale;
- 26 tests Laravel réussis avec 301 assertions au moment de la rédaction;
- liste, recherche, création, modification des filières et étudiants;
- inscription, connexion et déconnexion web;
- inscription, connexion, déconnexion et jeton Sanctum API;
- quatre onglets Android;
- recherche paginée, détails et formulaires Android;
- upload photo côté Laravel et affichage dans le site;
- lien public du stockage;
- suppression de l'ancien fichier photo lors du remplacement;
- Glide, permission caméra et FileProvider dans Android;
- compilation Android Debug réussie;
- branche `main` poussée sur GitHub au moment du guide.

### À vérifier ou limitations

- La prise réelle avec caméra virtuelle n'a pas encore été présentée comme entièrement réussie dans ce guide : la permission, l'écran et l'APK ont été vérifiés, mais une prise réelle doit être testée manuellement.
- La fermeture puis la réouverture de l'application après un envoi photo n'ont pas été automatiquement testées.
- Le fichier `android/.idea/` est local et reste non suivi; à vérifier avant une collaboration.
- L'écran Android ne dépend pas de Retrofit: `HttpURLConnection` est utilisé.
- Certains messages utilisent encore des textes Java simples plutôt qu'un fichier central de traduction.
- Il n'existe pas de suppression d'étudiant ni de filière dans l'interface actuelle.
- La route web `/filieres/{id}` affiche seulement le nom de la filière; elle n'utilise pas une vue dédiée.
- Sur un vrai téléphone, `10.0.2.2:8000` ne fonctionne pas; il faut utiliser l'adresse IP du PC.
- Le serveur de développement Laravel doit rester lancé pendant les tests Android.

### Idées d'amélioration

- supprimer un étudiant avec confirmation;
- ajouter une photo via galerie en plus de la caméra;
- compresser les photos côté serveur avec une bibliothèque image;
- ajouter des politiques d'autorisation plus précises;
- ajouter le champ adresse seulement si nécessaire;
- afficher une vraie pagination Android avec affichage infini;
- automatiser l'émulateur et les tests Android instrumentés;
- centraliser les textes français;
- remplacer `HttpURLConnection` par Retrofit si le projet grandit.

## 12. Règles pour la prochaine IA

1. Lire `GUIDE_PROJET.md` avant toute modification.
2. Lire `AGENTS.md` et les règles Boost présentes dans le dépôt.
3. Ne jamais lancer `migrate:fresh`, `db:wipe`, `migrate:refresh` ou toute commande supprimant les données.
4. Ne jamais publier `.env`, `.env.backup`, les clés, les mots de passe ou les jetons.
5. Ne jamais lire une valeur secrète pour la recopier dans un fichier Markdown.
6. Ne jamais publier les photos dans `storage/app/public/photos`.
7. Garder `storage/app/public/photos/*` dans `.gitignore`.
8. Ne jamais exécuter `git push --force`.
9. Faire une modification petite, tester, puis faire un commit avant une grosse nouvelle étape.
10. Lire le message exact d'une erreur avant de la corriger.
11. Préférer Laravel Pint pour les fichiers PHP modifiés.
12. Lancer les tests ciblés puis toute la suite Laravel après les changements back-end.
13. Compiler Android après chaque changement Gradle ou Java/XML.
14. Garder les couleurs web et Android cohérentes.
15. Ne pas supprimer les données existantes et ne pas relancer les seeders pour effacer quoi que ce soit.

## 13. Prompt de reprise

```text
Je reprends le projet gestionU situé dans C:\Projets\gestionU.
Lis d'abord GUIDE_PROJET.md avant de faire quoi que ce soit.
Ce projet contient un back-end Laravel, un site web Blade et une application Android Java.
Laravel utilise MySQL XAMPP sur le port 3307, la base db_gestion et Sanctum pour les jetons.
L'API est sous /api; Android appelle http://10.0.2.2:8000/api depuis l'émulateur.
Le projet gère les filières, les utilisateurs, les étudiants, la recherche, les modifications et les photos.
Les étudiants ont matricule, nom, prénom, filiere_id et photo.
Android possède quatre onglets: Accueil, Recherche, Filières, Compte.
Les détails permettent Modifier et Prendre une photo.
Glide affiche les photos; HttpURLConnection appelle l'API.
Les photos sont dans storage/app/public/photos et jamais dans Git.
Avant chaque modification, lis les fichiers concernés et vérifie l'historique Git.
Travaille uniquement dans C:\Projets\gestionU.
Ne lance jamais migrate:fresh, db:wipe ou une commande supprimant les données.
Ne publie jamais .env, les secrets, les mots de passe, les clés ou les jetons.
Ne lance jamais git push --force.
Fais une petite modification, teste-la, puis fais un commit avant la suite.
Utilise php artisan test pour Laravel et .\gradlew.bat assembleDebug pour Android.
Si tu n'es pas sûr de quelque chose, écris « à vérifier » et explique pourquoi.
Réponds en français simple et explique les mots techniques avec une comparaison courte.
```
