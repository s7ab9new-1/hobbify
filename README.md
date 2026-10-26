# Nearby Hobbies local backend

This project is being built locally first. Each backend service is a separate Spring Boot application with its own data boundary. Kafka carries asynchronous domain events between services; PostgreSQL/PostGIS supports local data and nearby search.

## Services

- `identity-service`: signup, login, age category, guardian approval state, and account events. Its first API slice is implemented; see [identity-service/README.md](identity-service/README.md).
- `profile-service`: profile and hobby choices (skeleton only).
- `discovery-service`: nearby search and age/radius eligibility (skeleton only).
- `connection-service`: requests, blocks, and reports (skeleton only; currently separate in code even though the product diagram groups it with Discovery).

## Local infrastructure

Requirements: Java 17+, Maven 3.9+, and Docker Desktop running.

From this directory:

```powershell
docker compose up -d
```

Kafka is at `localhost:9092`; PostgreSQL is at `localhost:5432`. The local database password is `localdev`; never reuse it outside development. Start Identity in another terminal:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'local'
mvn -pl identity-service spring-boot:run
```

Identity creates its database tables through Flyway, creates the Kafka topic, and publishes account events through a transactional outbox.

The local profile uses a fixed development JWT secret and exposes a one-time guardian approval token because there is no email provider yet. Do not deploy with this profile. Production needs a managed identity provider, secure guardian verification and email delivery, encryption and access controls for birth dates, TLS, and managed secrets.
