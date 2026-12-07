# Application Bancaire Distribuée — Examen Systèmes Distribués (ENSET)

Repository : `https://github.com/yassinelalaoui/mohammedyassine-lamhamdielalaoui-examen-sd-enset.git`

## Description

Application bancaire web de gestion des **bénéficiaires** et des **virements**, avec **assistant conversationnel (MCP)**, construite selon une architecture microservices basée sur **CQRS**, **Event Sourcing** et **Spring Cloud**.

## Stack technique vérifiée

| Composant | Technologie & Version |
|---|---|
| Langage | Java 21 (`21.0.6` LTS Temurin) |
| Build | Apache Maven `3.9.9` |
| Framework Backend | Spring Boot `3.4.2` |
| Architecture distribuée | Spring Cloud `2024.0.0` (Moorgate) |
| CQRS / Event Sourcing | Axon Framework `4.11.3` & Axon Server |
| Base de données | PostgreSQL |
| Service Discovery | Netflix Eureka (`discovery-service`) |
| API Gateway | Spring Cloud Gateway Reactive (`gateway-service`) |
| Configuration centralisée | Spring Cloud Config Server (`config-service`) |
| Chatbot & MCP | Spring Boot + Model Context Protocol (`chat-bot-service`) |
| Frontend | React + TypeScript (Node.js `v25.9.0`, npm `11.13.0`) |
| Conteneurisation | Docker `29.10.1` & Docker Compose |
| CI/CD | GitHub Actions |

## Structure cible du projet

```text
examen-sd-enset/
├── pom.xml                  # POM parent multi-modules
├── README.md
├── .gitignore
├── .env.example             # Modèle des variables d'environnement (sans secrets)
│
├── beneficiary-service/     # Microservice gestion des bénéficiaires (CQRS / Event Sourcing)
├── transfer-service/        # Microservice gestion des virements (CQRS / Event Sourcing)
├── chat-bot-service/        # Microservice assistant conversationnel & serveur/client MCP
├── discovery-service/       # Serveur de découverte Netflix Eureka (port 8761)
├── gateway-service/         # API Gateway Spring Cloud Gateway Reactive
├── config-service/          # Serveur de configuration centralisée
│
├── frontend/                # Application Web React + TypeScript
├── config-repo/             # Fichiers de configuration centralisés
├── infrastructure/          # Dockerfiles & docker-compose.yml
├── docs/                    # Architecture, diagrammes (PlantUML/Mermaid), captures, rapport
└── .github/workflows/       # Pipelines CI/CD GitHub Actions
```

## Feuille de route des phases

- **Phase 0** : Préparation environnement, POM parent, `.gitignore`, `.env.example`, `README.md`.
- **Phase 1** : Architecture & Conception (`docs/diagrams/`).
- **Phase 2** : Infrastructure Axon Server.
- **Phases 3–5** : `beneficiary-service` (Domaine, CQRS/ES, validation RIB, Query/PostgreSQL, API REST, Tests).
- **Phases 6–8** : `transfer-service` (Domaine, CQRS/ES, transitions d'état, Query/PostgreSQL, API REST, Tests).
- **Phase 9** : Services techniques (`discovery-service`, `gateway-service`, `config-service`).
- **Phase 10** : `chat-bot-service` & protocole MCP.
- **Phase 11** : Frontend React + TypeScript.
- **Phase 12** : Sécurité (Spring Security & JWT).
- **Phase 13** : DevOps, Docker Compose & GitHub Actions.
- **Phase 14** : Tests globaux d'intégration, captures d'écran & rapport académique.
