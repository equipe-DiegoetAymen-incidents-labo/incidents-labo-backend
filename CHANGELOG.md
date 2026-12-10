# Changelog

Toutes les modifications notables de ce projet sont décrites dans ce fichier.

Le format s'inspire de [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/) et le projet suit le [versionnage sémantique](https://semver.org/lang/fr/).

## [1.1.0] - 2026-12-10

Deuxième version : nouvelles fonctionnalités de suivi des incidents, déploiement sur Kubernetes et image multi-architecture.

### Ajouté

- Historique des changements de statut d'un incident, consultable avec `GET /api/incidents/{id}/historique` (#19).
- Filtrage de la liste des incidents par local, priorité, statut et période.
- Commentaires de suivi sur les incidents.
- Export CSV de la liste des incidents.
- Manifestes Kubernetes et chart Helm du backend (#23).
- Exposition du backend par un Ingress, avec un service interne (#23).
- Image Docker publiée en amd64 et arm64 (#15).

### Corrigé

- Le tag de version de l'image Docker (par exemple `v1.1.0`) est calculé avant la construction de l'image, donc il est bien publié (#16).

## [1.0.0] - 2026-12-08

Première version livrable : la base fournie est corrigée, réusinée et testée, avec un pipeline CI/CD complet.

### Corrigé

- Un incident ne peut plus être créé ni modifié avec un poste inexistant ; l'API répond 404 (#3).
- Le statut d'un incident fermé ne peut plus être changé ; l'API répond 409 (#4).
- L'assignation d'un technicien ne rouvre plus un incident résolu ou fermé ; l'API répond 409 (#5).
- Un corps JSON incomplet (poste ou local manquant) provoque une réponse 400 au lieu d'une erreur 500 (#6).
- Les valeurs de priorité, de statut et d'état invalides sont refusées (#10).

### Modifié (réusinage, sans changement de comportement)

- Extraction de la validation dupliquée dans la création et la modification d'un incident (#7).
- Constantes nommées dans `calculerDelaiCibleHeures` à la place des nombres magiques (#8).
- Découpage de `assignerTechnicien` en méthodes plus courtes, et journalisation avec SLF4J au lieu de `System.out.println` (#9).
- Ajout des énumérations `Priorite`, `Statut` et `EtatPoste` à la place des chaînes de caractères (#10).

### Ajouté

- Tests unitaires : les trois tests de l'énoncé et des tests de caractérisation du service, ainsi que des tests de contrôleur (#2).
- Pipeline d'intégration continue avec GitHub Actions : compilation et tests (#1).
- Rapport de couverture JaCoCo, publié comme artefact de la CI (#11).
- Analyse de la qualité du code avec SonarQube Cloud (#12).
- Analyse des vulnérabilités avec Trivy (#13).
- `Dockerfile` multi-étapes et `.dockerignore` (#14).
- Publication de l'image sur GitHub Container Registry (#15).
- Création automatique d'une Release GitHub et publication de l'image versionnée lors d'un tag `vX.Y.Z` (#16).

[1.1.0]: https://github.com/equipe-DiegoetAymen-incidents-labo/incidents-labo-backend/releases/tag/v1.1.0

[1.0.0]: https://github.com/equipe-DiegoetAymen-incidents-labo/incidents-labo-backend/releases/tag/v1.0.0

