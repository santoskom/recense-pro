# Recense Pro — API REST de recensement en ligne (Java Spring Boot)

API REST permettant à chaque citoyen camerounais de **se recenser en ligne** en renseignant ses informations
personnelles et son lieu de résidence (région, département, arrondissement, quartier). Backend réalisé pour le
BUCREP dans le cadre du TP « Création de l'API Recense Pro avec Java Spring Boot ».

| | |
|---|---|
| Langage | Java 17 (compatible 21) |
| Framework | Spring Boot 3.5 (Web, Data JPA, Validation) |
| Base de données | MySQL 8 / MariaDB (XAMPP, WAMP) |
| Documentation | springdoc-openapi 2.8 (Swagger UI) |
| Tests | JUnit 5, Mockito, AssertJ, MockMvc, H2, JaCoCo |

## Architecture

```
cm.recensepro
├── entity        Localisation, Person (+ enums Sexe, SituationMatrimoniale) — relation @ManyToOne
├── repository    LocalisationRepository, PersonRepository (méthodes dérivées)
├── dto           objets d'entrée (Request, validés) et de sortie (Response)
├── mapper        conversion DTO <-> entité
├── exception     exceptions métier + GlobalExceptionHandler (@RestControllerAdvice)
├── service       interfaces + impl (règles métier)
├── controller    PersonController, LocalisationController
└── config        OpenApiConfig (titre, version, contact de l'API)
```

**Règles métier** : une personne ne se recense qu'une seule fois (CNI unique, sinon 409) ; une localisation
identique n'est jamais dupliquée (elle est réutilisée) ; une localisation habitée ne peut pas être supprimée (400).

## Prérequis

- JDK 17 ou plus récent (`java -version`)
- MySQL 8 ou MariaDB (fourni par XAMPP / WAMP), démarré sur le port 3306
- Maven 3.9+ **ou** le wrapper fourni (`mvnw` / `mvnw.cmd`) qui le télécharge tout seul
- Postman (facultatif, pour rejouer la collection)

## Installation

1. Créer la base (phpMyAdmin → onglet SQL, ou en ligne de commande) — script `create-database.sql` :
   ```sql
   CREATE DATABASE recense_pro_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Si votre utilisateur MySQL n'est pas `root` sans mot de passe, adapter
   `src/main/resources/application.properties` (`spring.datasource.username` / `password`).
3. Les tables `localisation` et `person` sont créées automatiquement au premier lancement (`ddl-auto=update`).

## Lancement

```bash
# Linux / macOS
./mvnw spring-boot:run
# Windows
mvnw.cmd spring-boot:run
```
L'API démarre sur **http://localhost:8080**. On peut aussi l'ouvrir dans IntelliJ et lancer `RecenseProApplication`.

## Documentation Swagger

- Swagger UI : **http://localhost:8080/swagger-ui.html**
- Fichier OpenAPI (JSON) : **http://localhost:8080/v3/api-docs** — une copie exportée est fournie : [`openapi.json`](openapi.json)

## Endpoints

| Méthode | URL | Rôle | Succès |
|---|---|---|---|
| POST | `/api/v1/persons` | Se recenser | 201 |
| GET | `/api/v1/persons` | Lister toutes les personnes | 200 |
| GET | `/api/v1/persons/{id}` | Détail d'une personne | 200 |
| GET | `/api/v1/persons/cni/{numeroCni}` | Rechercher par CNI | 200 |
| GET | `/api/v1/persons/search?nom=...` | Rechercher par nom | 200 |
| GET | `/api/v1/persons/region/{region}` | Personnes d'une région | 200 |
| GET | `/api/v1/persons/region/{region}/count` | Nombre de recensés d'une région | 200 |
| GET | `/api/v1/persons/localisation/{id}` | Personnes d'une localisation | 200 |
| PUT | `/api/v1/persons/{id}` | Modifier une personne | 200 |
| DELETE | `/api/v1/persons/{id}` | Supprimer une personne | 204 |
| POST | `/api/v1/localisations` | Créer une localisation | 201 |
| GET | `/api/v1/localisations` | Lister les localisations | 200 |
| GET | `/api/v1/localisations/{id}` | Détail d'une localisation | 200 |
| GET | `/api/v1/localisations/region/{region}` | Localisations d'une région | 200 |
| PUT | `/api/v1/localisations/{id}` | Modifier une localisation | 200 |
| DELETE | `/api/v1/localisations/{id}` | Supprimer (si vide) | 204 |
| GET | `/api/v1/persons/page?page=0&size=5&sort=nom,asc` | *Bonus* : pagination et tri | 200 |
| GET | `/api/v1/persons/region/{region}/stats` | *Bonus* : répartition par sexe et tranche d'âge | 200 |

Codes d'erreur : **400** données invalides / JSON illisible / localisation habitée, **404** ressource introuvable,
**409** CNI ou localisation déjà existante. Toutes les erreurs ont le même format JSON
(`timestamp`, `status`, `message`, `path`, `errors`).

## Exemples de requêtes

Se recenser :
```bash
curl -X POST http://localhost:8080/api/v1/persons \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCni": "112233445", "nom": "Mballa", "prenom": "Jean Pierre",
    "dateNaissance": "1998-04-12", "sexe": "MASCULIN", "telephone": "677112233",
    "profession": "Enseignant", "situationMatrimoniale": "MARIE", "nombreEnfants": 2,
    "localisation": { "region": "Sud", "departement": "Mvila",
                      "arrondissement": "Ebolowa 1er", "quartier": "Nko'"'"'ovos" }
  }'
```
Autres exemples :
```bash
curl "http://localhost:8080/api/v1/persons/region/Sud"
curl "http://localhost:8080/api/v1/persons/search?nom=mba"
curl "http://localhost:8080/api/v1/persons/region/sud/count"
curl "http://localhost:8080/api/v1/persons/cni/112233445"
curl -X DELETE "http://localhost:8080/api/v1/localisations/1"     # 400 si habitée
```
Réponse d'erreur de validation (400) :
```json
{
  "timestamp": "2026-12-09T19:45:26.427",
  "status": 400,
  "message": "Données invalides",
  "path": "/api/v1/persons",
  "errors": {
    "telephone": "Le téléphone doit contenir 9 chiffres et commencer par 6",
    "nom": "Le nom est obligatoire"
  }
}
```

## Collection Postman

`postman/Recense_Pro.postman_collection.json` : Postman → *Import* → choisir le fichier, puis *Run collection*
**sur une base vide**. Elle contient 39 requêtes et 53 assertions automatiques :
1. les 10 scénarios de l'étape 8 ;
2. un jeu de données de 12 personnes réparties sur 8 régions (Centre, Littoral, Ouest, Nord, Extrême-Nord,
   Adamaoua, Sud-Ouest, Sud) ;
3. les autres endpoints (localisations, CNI, pagination, statistiques).

Pour vider la base avant de la rejouer : `DROP DATABASE recense_pro_db;` puis la recréer.
Le résultat d'exécution est dans `docs/newman-execution.txt`.

## Tests automatisés

```bash
./mvnw test      # 36 tests, base H2 en mémoire (MySQL n'a pas besoin d'être lancé)
./mvnw verify    # + vérification JaCoCo : au moins 70 % de lignes couvertes sur le package service
```
Rapport de couverture : `target/site/jacoco/index.html` (service : 99 %). Captures dans `docs/captures/`.

| Classe de test | Type | Contenu |
|---|---|---|
| `PersonServiceImplTest` | unitaire (Mockito) | recensement, CNI en double, introuvable, MAJ avec CNI prise, suppression, recherches, bonus |
| `LocalisationServiceImplTest` | unitaire (Mockito) | création, doublon, suppression refusée si habitée, findOrCreate, MAJ |
| `PersonRepositoryTest` | intégration `@DataJpaTest` + H2 | `existsByNumeroCni`, `findByLocalisationRegionIgnoreCase`, etc. |
| `PersonControllerTest` | `@WebMvcTest` + MockMvc | codes 201, 400 (validation et enum), 404, 409, 200, 204 |
| `RecenseProApplicationTests` | `@SpringBootTest` | démarrage du contexte complet |

## Livrables du dépôt

- Code source + `README.md`
- `postman/Recense_Pro.postman_collection.json`
- `openapi.json`
- `docs/Rapport_Recherche_Recense_Pro.pdf` (tests automatisés et documentation de l'API)
- `docs/captures/` (Swagger UI, JaCoCo, base de données, exécution Postman)

## Utilisation avec l'application mobile Android (sans MySQL)

1. Double-cliquer sur `lancer-api.bat` (clic droit → « Exécuter en tant qu'administrateur » pour ouvrir le port 8080 du pare-feu).
   L'API démarre avec une base H2 locale (dossier `data/`), MySQL n'est pas nécessaire. Au premier lancement, le script télécharge un Java 21 portable dans `jdk/` (rien n'est installé sur le PC).
2. Le script affiche l'adresse IPv4 du PC. Dans l'application, toucher « ⚙ Serveur » et saisir `http://<IP du PC>:8080/`
   (téléphone sur le même Wi-Fi).

Compatibilité mobile : `/api/v1/personnes` est un alias de `/api/v1/persons`, le recensement accepte `localisationID`
(identifiant d'une localisation existante) à la place de l'objet `localisation`, et chaque localisation renvoie aussi `localisationId`.
