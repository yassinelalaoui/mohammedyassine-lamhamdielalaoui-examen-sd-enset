# Architecture Technique Globale — Application Bancaire Distribuée

## 1. Vue d'ensemble

L'application repose sur une architecture **microservices événementielle** combinant **Spring Cloud**, **CQRS (Command Query Responsibility Segregation)**, **Event Sourcing** (via **Axon Framework** et **Axon Server**) et le protocole **MCP (Model Context Protocol)** pour l'assistant conversationnel.

Chaque microservice métier est autonome, possède sa propre base de données de lecture **PostgreSQL**, publie et consomme des événements via **Axon Server**, et s'enregistre auprès de **Netflix Eureka**.

---

## 2. Responsabilités des composants

| Composant | Rôle et responsabilités | Port par défaut |
|---|---|---|
| **Frontend React (TypeScript)** | Interface web bancaire (bénéficiaires, virements, dashboard, chatbot). Toutes les requêtes passent exclusivement par l'API Gateway. | `5173` / `80` |
| **API Gateway (`gateway-service`)** | Point d'entrée unique basé sur **Spring Cloud Gateway Reactive**. Routage dynamique via Eureka, CORS, validation JWT et gestion centralisée des erreurs. | `8080` |
| **Discovery Service (`discovery-service`)** | Serveur **Netflix Eureka** assurant l'enregistrement et la découverte dynamique des instances de microservices. | `8761` |
| **Config Service (`config-service`)** | **Spring Cloud Config Server** centralisant les configurations communes et spécifiques depuis `config-repo/` (sans secrets en clair). | `8888` |
| **Beneficiary Service (`beneficiary-service`)** | Microservice CQRS/ES gérant les bénéficiaires (`id`, `nom`, `prenom`, `rib`, `typePersonne`), la validation du RIB marocain (isolée derrière une interface) et sa projection PostgreSQL dédiée. | `8081` |
| **Transfer Service (`transfer-service`)** | Microservice CQRS/ES gérant les virements (`PENDING`, `EXECUTED`, `REJECTED`, `CANCELED`), la validation du montant (`> 100 DH`), la vérification simulée du solde, la vérification d'existence du bénéficiaire par contrat d'intégration et sa projection PostgreSQL dédiée. | `8082` |
| **Chat-Bot Service (`chat-bot-service`)** | Assistant conversationnel **en lecture seule** intégrant un fournisseur LLM configurable et des outils **MCP** appelant exclusivement les API REST Query de `beneficiary-service` et `transfer-service`. | `8083` |
| **Axon Server** | Event Store centralisé et Message Broker (Command Bus, Event Bus, Query Bus) via gRPC (`8124`) et UI/HTTP (`8024`). | `8024` / `8124` |
| **PostgreSQL (`beneficiary_db`)** | Base de données relationnelle dédiée uniquement aux projections de lecture de `beneficiary-service`. | `5433` |
| **PostgreSQL (`transfer_db`)** | Base de données relationnelle dédiée uniquement aux projections de lecture de `transfer-service`. | `5434` |

---

## 3. Flux de communication et principes d'indépendance

1. **Client → Backend** : Le frontend React communique uniquement avec `gateway-service` en REST/JSON sur HTTPS/HTTP. Aucun appel direct aux ports internes des microservices.
2. **Découverte & Configuration** : Au démarrage, chaque microservice récupère sa configuration auprès de `config-service` et s'enregistre dans `discovery-service`.
3. **CQRS & Event Sourcing** :
   - **Command Side** : Les commandes (`CreateBeneficiaryCommand`, `CreateTransferCommand`, etc.) sont routées vers les agrégats Axon qui valident les règles métier et publient des événements dans **Axon Server**.
   - **Query Side** : Les projections écoutent les événements et mettent à jour leur propre base **PostgreSQL** (cohérence éventuelle).
4. **Indépendance des bases de données** : `transfer-service` n'accède jamais directement à `beneficiary_db`. La vérification d'existence d'un bénéficiaire passe par un client d'intégration (REST/Query via Gateway ou Eureka).
5. **Chatbot & MCP** : `chat-bot-service` n'accède à aucune base de données. Il expose/consomme des outils MCP en lecture seule qui interrogent uniquement les endpoints Query des microservices métier.
