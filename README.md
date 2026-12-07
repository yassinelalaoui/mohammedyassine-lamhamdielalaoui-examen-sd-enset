# Examen Systèmes Distribués — ENSET

Repository : `https://github.com/yassinelalaoui/mohammedyassine-lamhamdielalaoui-examen-sd-enset.git`

## Stack technique vérifiée

- **Java** : 21.0.6 LTS (Eclipse Adoptium Temurin)
- **Maven** : 3.9.9
- **Spring Boot** : 3.4.2
- **Spring Cloud** : 2024.0.0 (Moorgate)
- **Axon Framework** : 4.11.3
- **Node.js / npm** : v25.9.0 / 11.13.0
- **Docker** : CLI 29.10.1

## Structure Maven multi-modules proposée

```text
examen-sd-enset/
├── pom.xml                  # POM parent multi-modules
├── common-api/              # Commandes, Événements, Requêtes et DTOs partagés (Axon)
├── discovery-service/       # Serveur de découverte (Eureka)
├── gateway-service/         # API Gateway (Spring Cloud Gateway)
├── config-service/          # Serveur de configuration centralisée (optionnel)
├── <services-metier>/       # Microservices métier (CQRS / Event Sourcing)
├── frontend/                # Application Web (Angular / React)
└── docker-compose.yml       # Infrastructure (Axon Server, Broker, Bases de données)
```
