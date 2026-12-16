# BFB Rental : gestion de locations automobiles

API REST de gestion des clients, des véhicules (voitures et motos) et des contrats de location.

## Technologies

Java 21, Spring Boot, Spring Data JPA, H2, Lombok, Maven, JUnit, Mockito.

## Lancement

```bash
./mvnw spring-boot:run     # Windows : .\mvnw.cmd spring-boot:run
./mvnw clean test          # tests
```

L'API écoute sur `http://localhost:8080`. La base H2 est enregistrée dans `data/`.

## Architecture en couches

```
com.bfb.rental
├── interfaces/        REST (contrôleurs, DTO), listener de panne, scheduler des retards
├── business/          modèles, services, validateurs
└── infrastructures/   entités JPA, repositories, publication d'événements
```

Dépendances : `interfaces → business → infrastructures`. Chaque couche est ensuite découpée par domaine.

Ce choix est standard et lisible, adapté à un seul point d'entrée et une seule base. Sa limite : la couche métier dépend de l'infrastructure. L'architecture hexagonale lèverait cette dépendance, au prix de ports et d'adaptateurs supplémentaires.

## API

| Ressource | Routes |
|---|---|
| Clients | `GET`, `POST /v1/clients` ; `GET`, `PUT`, `DELETE /v1/clients/{id}` |
| Véhicules | `GET`, `POST /v1/vehicles` ; `GET`, `PUT`, `PATCH`, `DELETE /v1/vehicles/{id}` |
| Contrats | `GET`, `POST /v1/contracts` ; `GET`, `PATCH`, `DELETE /v1/contracts/{id}` |

`PATCH` reçoit le nouveau statut, par exemple `{"status":"EN_COURS"}`.

### Véhicules : voitures et motos

Un véhicule est une voiture (`CAR`) ou une moto (`MOTORCYCLE`). Le champ `type` est obligatoire à la création, ainsi que le champ propre à son type :

| Type | Champ obligatoire | Autre champ |
|---|---|---|
| `CAR` | `doorCount` (nombre de portes, > 0) | `displacementCc` absent |
| `MOTORCYCLE` | `displacementCc` (cylindrée en cm3, > 0) | `doorCount` absent |

```json
{"type":"MOTORCYCLE","brand":"Yamaha","model":"MT-07","engine":"Essence","color":"Noir",
 "registrationNumber":"MM-001-TT","acquisitionDate":"2025-03-01","displacementCc":689}
```

Un `type` absent ou inconnu renvoie `400`. Un champ propre au type manquant renvoie `409`. Le type d'un véhicule ne peut pas être modifié.

### Hiérarchie des véhicules

`Vehicle` est une classe abstraite scellée dont héritent `Car` et `Motorcycle`. En base, les deux types partagent une seule table `vehicles` (héritage JPA `SINGLE_TABLE`, colonne discriminante `vehicle_type`). Les colonnes `door_count` et `displacement_cc` sont vides pour l'autre type.

Codes d'erreur : `400` (donnée invalide), `404` (ressource absente), `409` (règle métier non respectée).

## Règles métier

Règles du besoin :

- Un client est unique par nom, prénom et date de naissance.
- Un numéro de permis et une immatriculation sont uniques.
- Un client peut louer plusieurs véhicules ; un véhicule n'a qu'un contrat actif par période.
- Un véhicule en panne ne peut pas être loué.
- Une panne annule les contrats en attente du véhicule.
- Un contrat non restitué après sa date de fin passe en retard.
- Un contrat en attente bloqué par ce retard est annulé à sa date de début.

Règles proposées par l'équipe, à valider avec le métier :

- Le client doit être majeur.
- La date de début n'est pas passée et la date de fin ne la précède pas.
- Un client en retard ne peut pas créer de contrat.
- Une panne pendant une location termine le contrat.
- Le type d'un véhicule (voiture ou moto) ne peut pas être modifié.
- Un client ou un véhicule lié à des contrats ne peut pas être supprimé.
- Seul un contrat annulé peut être supprimé.

## Cycle de vie d'un contrat

| De | Vers |
|---|---|
| `EN_ATTENTE` | `EN_COURS`, `ANNULE` |
| `EN_COURS` | `EN_RETARD`, `TERMINE` |
| `EN_RETARD` | `TERMINE` |

Les retards sont traités chaque jour à 00 h 05.

## Patterns

| Pattern | Utilisation | Intérêt |
|---|---|---|
| Factory Method | création d'une voiture ou d'une moto (`VehicleFactory`, `CarFactory`, `MotorcycleFactory`, `VehicleFactoryRegistry`) | le code appelant ne connaît pas les classes concrètes ; un nouveau type = une classe et une factory |
| Observer | panne d'un véhicule (événement Spring `VehicleBrokenDown`) | le service véhicules ne pilote pas les contrats |
| Builder (généré par Lombok) | objets métier, `toBuilder()` pour les copies modifiées | construction lisible, objets modifiés sans setters |

## Principes SOLID

- **Single Responsibility :** une classe de validation par règle.
- **Open/Closed :** ajouter un validateur ne modifie pas le service de validation. Ajouter un type de véhicule revient à créer une classe et sa factory, sans modifier le registre.
- **Liskov Substitution :** les validateurs sont interchangeables, et une voiture ou une moto peut être utilisée partout où un `Vehicle` est attendu (location, panne, réparation).
- **Interface Segregation :** interfaces de validation à responsabilité unique.
- **Dependency Inversion :** les listes de validateurs dépendent d'interfaces. Les services dépendent encore de classes concrètes pour l'accès aux données.

## Limites et évolutions

- Pas d'authentification.
- Pas de scripts de migration de base (Flyway serait une évolution).
- Le traitement des retards suppose une seule instance de l'application.
- Le changement de statut après une panne en cours de location ne conserve pas le motif.