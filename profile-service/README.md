# Profile and Interests service

Owns user display profiles, discoverability choice, hobby catalog, and selected interests. API requests use a JWT issued by Identity. Profile and interest updates are saved with outbox events and published to Kafka topic `profile.profile-events`.

## APIs

- `GET /api/v1/interests` - browse active interests.
- `GET /api/v1/me/profile` - read the caller's profile.
- `PUT /api/v1/me/profile` - create or replace the caller's profile.
- `GET /api/v1/me/interests` - read selected interests.
- `PUT /api/v1/me/interests` - replace selected interests; send an empty list to clear selections.

All `/me` routes require `Authorization: Bearer <access-token>`. The user ID comes from the signed token; clients cannot choose a different profile ID.

## Local run

Start Compose Kafka/PostgreSQL and run `ProfileServiceApplication` in IntelliJ on port 8082. Use the same local JWT signing key as Identity (the service defaults match for local development). Flyway creates `profile_db` schema and seeds the hobby catalog.

Profile events contain account ID, display name / discoverability or selected interest IDs. They do not contain passwords, birth date, or precise location. Consumers in Discovery are not implemented yet.
