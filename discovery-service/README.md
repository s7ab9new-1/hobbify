# Discovery service

Discovery owns a private searchable projection of account eligibility and profile/interest data, plus each user's discovery location and preferred radius. It consumes `identity.account-events` and `profile.profile-events`; it does not query those services' databases. Location coordinates stay in `discovery_db` and are never returned in search results.

## APIs

- `PUT /api/v1/me/discovery-settings` (Bearer token): save latitude, longitude, and preferred radius. Returns saved radius and the maximum allowed for the caller's age band.
- `POST /api/v1/discovery/search` (Bearer token): search by one or more saved interest IDs. Returns matching user IDs, display names, shared interest IDs, and approximate distance bands.

The local radius caps are configurable: CHILD 2 km, TEEN 5 km, ADULT 10 km, SENIOR 10 km. Search returns profiles from the same age band as the caller and requires both accounts to be active and discoverable. The caps are initial product defaults and should be reviewed before launch. Connection blocks and reports are not integrated until Connection & Safety is implemented.

## Kafka projections

Discovery consumes `identity.account-events` in group `discovery-service-identity` and `profile.profile-events` in group `discovery-service-profile`. The consumers update local projection tables idempotently. Start Identity and Profile first so they create their topics, then start Discovery. New consumer groups start at the earliest retained event; profile and interest updates arrive asynchronously.

## Local run

Start Kafka and PostgreSQL with Docker Compose. Run Identity and Profile first, then Discovery on port 8083. Flyway creates the `discovery_db` schema. The same local JWT signing key is used by all three services.
