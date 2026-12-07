# Configuration d'Axon Server — Phase 2

## 1. Rôle d'Axon Server

**Axon Server** joue un double rôle central dans l'architecture :
1. **Event Store** : persistance immuable de tous les événements métier (`BeneficiaryCreatedEvent`, `TransferCreatedEvent`, etc.) sur disque.
2. **Message Broker (Command / Event / Query Bus)** : routage des commandes, événements et requêtes entre les microservices via gRPC.

---

## 2. Configuration Docker (`infrastructure/docker-compose.yml`)

- **Image** : `axoniq/axonserver:2024.1.2`
- **Mode** : `AXONIQ_AXONSERVER_STANDALONE=true` (nœud unique pour l'environnement local/POC).
- **Ports exposés** :
  - `8024` : Interface Web (Dashboard Axon Server) et endpoint Actuator `/actuator/health`.
  - `8124` : Port **gRPC** utilisé par les microservices Spring Boot / Axon Framework.
- **Volumes persistants** :
  - `axonserver-data` (`/axonserver/data`) : métadonnées et index de contrôle.
  - `axonserver-events` (`/axonserver/events`) : segments de l'Event Store (garantit la persistance après redémarrage).
  - `axonserver-config` (`/axonserver/config`) : fichiers de configuration.

---

## 3. Connexion depuis les microservices

Chaque microservice utilisant Axon (`beneficiary-service`, `transfer-service`) se connecte à Axon Server via la dépendance `org.axonframework:axon-spring-boot-starter` et la propriété suivante :

```yaml
axon:
  axonserver:
    servers: ${AXON_SERVER_HOST:localhost}:${AXON_SERVER_GRPC_PORT:8124}
```

- En local (hors conteneur) : `localhost:8124`.
- Dans Docker Compose : `axon-server:8124`.

---

## 4. Commandes utiles

```bash
# Démarrer Axon Server
docker compose -f infrastructure/docker-compose.yml up -d axon-server

# Vérifier l'état et le healthcheck
docker compose -f infrastructure/docker-compose.yml ps

# Consulter les logs
docker compose -f infrastructure/docker-compose.yml logs -f axon-server
```
