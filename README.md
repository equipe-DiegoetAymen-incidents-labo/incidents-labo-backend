# LabDesk — Backend

[![Backend CI](https://github.com/equipe-DiegoetAymen-incidents-labo/incidents-labo-backend/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/equipe-DiegoetAymen-incidents-labo/incidents-labo-backend/actions/workflows/ci.yml)

## Présentation

LabDesk est une application de gestion et de suivi des incidents informatiques dans les laboratoires du Cégep Marie-Victorin.

Le backend fournit une API REST permettant de gérer les locaux, les postes informatiques et les incidents signalés. Il permet également de suivre leur résolution, de consulter leur historique et de produire des rapports.

Ce projet a été réalisé dans le cadre du cours 420-515 — Maintenance de logiciel.

## Technologies utilisées

- Java 25
- Spring Boot 4.1.0
- Maven
- Swagger / OpenAPI
- JUnit et Mockito
- JaCoCo
- SLF4J
- GitHub Actions
- SonarQube Cloud
- Trivy
- Docker et GitHub Container Registry
- Kubernetes et Helm

## Fonctionnalités

- Gestion des locaux et des postes informatiques.
- Création, modification et suppression des incidents.
- Assignation d'un technicien.
- Gestion des priorités et des statuts.
- Calcul du délai cible de résolution.
- Filtrage des incidents par local, priorité, statut et période.
- Historique des changements de statut.
- Ajout et consultation des commentaires de suivi horodatés.
- Export CSV des incidents avec application des filtres actifs.

## Installation et démarrage

### Prérequis

- Git
- JDK 25
- Docker pour l'exécution conteneurisée
- Kubernetes et Helm pour le déploiement sur un cluster

### Cloner le dépôt

```bash
git clone https://github.com/equipe-DiegoetAymen-incidents-labo/incidents-labo-backend.git
cd incidents-labo-backend
```

### Démarrer le backend

Sous Windows :

```powershell
.\mvnw.cmd spring-boot:run
```

Sous Linux ou macOS :

```bash
./mvnw spring-boot:run
```

L'API est accessible à l'adresse http://localhost:8080.

La documentation interactive Swagger est disponible à l'adresse http://localhost:8080/swagger-ui/index.html.

## Architecture

Le projet utilise une architecture en couches afin de séparer les responsabilités.

| Package | Responsabilité |
|---|---|
| `controller` | Exposition des endpoints REST |
| `service` | Logique métier et validation |
| `repository` | Accès et stockage des données |
| `model` | Modèles et énumérations |
| `exception` | Gestion centralisée des erreurs |

Les données sont stockées en mémoire à l'aide de collections Java. Des données d'exemple sont préchargées au démarrage. Les modifications ne sont pas conservées après un redémarrage du backend.

## Endpoints de l'API

### Locaux

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/locaux` | Lister les locaux |
| GET | `/api/locaux/{id}` | Consulter un local |
| POST | `/api/locaux` | Créer un local |
| PUT | `/api/locaux/{id}` | Modifier un local |
| DELETE | `/api/locaux/{id}` | Supprimer un local |

### Postes informatiques

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/postes` | Lister les postes |
| GET | `/api/postes?localId=1` | Filtrer les postes par local |
| GET | `/api/postes/{id}` | Consulter un poste |
| POST | `/api/postes` | Créer un poste |
| PATCH | `/api/postes/{id}/etat` | Modifier l'état d'un poste |
| DELETE | `/api/postes/{id}` | Supprimer un poste |

### Incidents

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/incidents` | Lister et filtrer les incidents |
| GET | `/api/incidents/{id}` | Consulter un incident |
| POST | `/api/incidents` | Signaler un incident |
| PUT | `/api/incidents/{id}` | Modifier un incident |
| PATCH | `/api/incidents/{id}/statut` | Modifier le statut |
| PATCH | `/api/incidents/{id}/assigner` | Assigner un technicien |
| DELETE | `/api/incidents/{id}` | Supprimer un incident |
| GET | `/api/incidents/{id}/delai-cible` | Calculer le délai cible |
| GET | `/api/incidents/{id}/historique` | Consulter l'historique |
| GET | `/api/incidents/{id}/commentaires` | Lister les commentaires |
| POST | `/api/incidents/{id}/commentaires` | Ajouter un commentaire |
| GET | `/api/incidents/export` | Exporter les incidents en CSV |

### Filtrage des incidents

Les paramètres suivants sont optionnels et peuvent être combinés.

| Paramètre | Description |
|---|---|
| `localId` | Identifiant du local |
| `priorite` | BASSE, MOYENNE ou HAUTE |
| `statut` | OUVERT, ASSIGNE, EN_COURS, RESOLU ou FERME |
| `du` | Date de début au format AAAA-MM-JJ |
| `au` | Date de fin au format AAAA-MM-JJ |

Exemple :

```http
GET /api/incidents?localId=1&priorite=HAUTE
```

### Création d'un incident

```http
POST /api/incidents
Content-Type: application/json
```

```json
{
  "description": "Le poste informatique ne démarre pas",
  "priorite": "HAUTE",
  "posteId": 1
}
```

### Ajout d'un commentaire

```http
POST /api/incidents/1/commentaires
Content-Type: application/json
```

```json
{
  "auteur": "Technicien",
  "texte": "Une vérification du poste est en cours."
}
```

### Export CSV

```http
GET /api/incidents/export?priorite=HAUTE
```

L'export utilise les mêmes filtres que la liste des incidents. Les virgules et les guillemets présents dans les champs textuels sont échappés.

Le fichier peut être importé dans Excel avec le séparateur virgule et l'encodage UTF-8.

### Calcul du délai cible

```http
GET /api/incidents/1/delai-cible?heuresEcoulees=2
```

## Maintenance et réusinage

### Bogues corrigés

- Validation de l'existence du poste lors de la création et de la modification d'un incident.
- Interdiction de modifier le statut d'un incident fermé.
- Interdiction d'assigner un technicien à un incident résolu ou fermé.
- Gestion des champs obligatoires manquants.
- Validation des valeurs de priorité, de statut et d'état.

### Code Smells corrigés

| Code Smell | Solution |
|---|---|
| Duplicated Code | Extraction de la validation commune dans `validerChamps` |
| Magic Numbers | Utilisation de constantes nommées pour le calcul du délai cible |
| Long Method | Découpage de `assignerTechnicien` en méthodes plus courtes |
| Primitive Obsession | Utilisation des énumérations `Priorite`, `Statut` et `EtatPoste` |

La journalisation utilise également SLF4J à la place de `System.out.println`.

## Tests et couverture

Les tests automatisés vérifient notamment les règles métier, les validations, les contrôleurs REST et les nouvelles fonctionnalités.

Sous Windows :

```powershell
.\mvnw.cmd test
```

Sous Linux ou macOS :

```bash
./mvnw test
```

Pour exécuter les vérifications et générer le rapport JaCoCo :

```bash
./mvnw clean verify
```

Le rapport de couverture est disponible dans `target/site/jacoco/index.html`.

## CI/CD

Le pipeline GitHub Actions est défini dans `.github/workflows/ci.yml`.

Il est déclenché lors des push et des Pull Requests vers `main` et `develop`, ainsi que lors de la publication d'un tag de version.

Le pipeline comprend :

1. Installation du JDK 25.
2. Compilation et exécution des tests avec Maven.
3. Génération et publication du rapport JaCoCo.
4. Analyse du code avec SonarQube Cloud sur `develop`.
5. Analyse des dépendances avec Trivy.
6. Construction et publication des images Docker sur GHCR.
7. Création automatique des releases GitHub lors des tags de version.

Les images sont construites pour les architectures AMD64 et ARM64.

## Docker

Le Dockerfile utilise une construction multi-étapes afin de séparer la compilation de l'environnement d'exécution.

### Construire l'image localement

```bash
docker build -t incidents-labo-backend .
```

### Exécuter le conteneur

```bash
docker run --rm -p 8080:8080 incidents-labo-backend
```

### Récupérer l'image publiée

```bash
docker pull ghcr.io/equipe-diegoetaymen-incidents-labo/incidents-labo-backend:v1.1.0
```

## Déploiement Kubernetes

Les manifestes Kubernetes sont disponibles dans le dossier `k8s/`.

Le chart Helm est disponible dans :

```text
helm/incidents-labo-backend/
```

Le backend est accessible par un service Kubernetes interne. L'Ingress permet de rediriger les requêtes `/api` vers le backend.

Le déploiement utilise Kubernetes, notamment Azure Kubernetes Service (AKS), et Helm pour la gestion des ressources.

## Gestion des versions

Le projet utilise GitFlow avec les branches `main`, `develop`, `feature/*`, `fix/*` et `release/*`.

| Version | Description |
|---|---|
| v1.0.0 | Correction des bogues, réusinage, tests et CI/CD |
| v1.1.0 | Nouvelles fonctionnalités et configuration Kubernetes |

Les modifications détaillées sont disponibles dans le fichier [CHANGELOG.md](CHANGELOG.md).

## Dépôts du projet

- [Backend](https://github.com/equipe-DiegoetAymen-incidents-labo/incidents-labo-backend)
- [Frontend](https://github.com/equipe-DiegoetAymen-incidents-labo/incidents-labo-frontend)

## Équipe

- Aymen Kermezli
- Diego

Cégep Marie-Victorin — Techniques de l'informatique — Maintenance de logiciel (420-515).