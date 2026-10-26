# Nearby Hobbies local backend

This project is being built locally first. Each backend service is a separate Spring Boot application with its own data boundary. Kafka carries asynchronous domain events; PostgreSQL/PostGIS supports local data and nearby search.

## Services

- `identity-service`: signup, login, age categories, guardian approval state, and account events.
- `profile-service`: profile APIs, seeded hobby catalog, selected interests, and profile events.
- `discovery-service`: private discovery settings, Kafka projections, and age-band-safe nearby search (first local flow implemented).
- `connection-service`: requests, blocks, and reports (skeleton only).

## Local infrastructure

Requirements: Java 17+, Maven 3.9+, and Docker Desktop running.

From this directory:

```powershell
docker compose up -d kafka postgres
```

Start Identity with `SPRING_PROFILES_ACTIVE=local`, then Profile and Discovery in IntelliJ. They listen at `localhost:8081`, `localhost:8082`, and `localhost:8083`. Start Identity and Profile before Discovery so Kafka topics exist. The local database password is `localdev`; do not reuse it outside development.

Import `postman/Nearby-Hobbies-Identity-Local.postman_collection.json` to exercise signup, login, profile creation, browse the interest catalog, and save interests. The local profile returns a one-time guardian token because no email provider is connected. Never deploy with the local profile or use real children's information in this prototype.
