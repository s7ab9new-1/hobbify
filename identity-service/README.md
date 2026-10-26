# Identity and Guardian service

This Spring Boot service owns login accounts, age bands, guardian approval state, and the `identity.account-events` Kafka topic. It stores only a password hash, never the raw password. The birth date is used to calculate the age band and is not returned by the API or included in Kafka events.

## Local run

From the `nearby-hobbies` project root, start local Kafka and PostgreSQL:

```powershell
docker compose up -d
```

Use Java 17+ and Maven 3.9+, then run the service with its local profile:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'local'
mvn -pl identity-service spring-boot:run
```

The local profile uses the Compose database and exposes a one-time guardian approval token in the signup response because no email provider is connected. It uses a fixed development-only JWT secret. Never deploy with the `local` profile. Production must provide a secret and deliver guardian approval links through a verified channel. The endpoint is a prototype consent flow, not a production guardian-verification system.

## APIs

- `POST /api/v1/auth/sign-up` — create an adult account or a minor account awaiting guardian approval.
- `POST /api/v1/auth/login` — issue a short-lived JWT only for an active account.
- `POST /api/v1/guardian/approval/decision` — accept or decline an approval using the one-time token and invited guardian email.
- `GET /api/v1/me` — return the authenticated account ID, email, age band, and status.
- `GET /actuator/health` — local health check.

Example adult signup:

```json
{
  "email": "person@example.com",
  "password": "a-long-local-password",
  "dateOfBirth": "1996-03-12"
}
```

For users under 18, `guardianEmail` is required. Their account stays `PENDING_GUARDIAN`, and login is blocked until approval. Age bands are CHILD (under 13), TEEN (13–17), ADULT (18–64), and SENIOR (65+). These cutoffs are initial product defaults and should become configuration before launch.

Example guardian decision:

```json
{
  "approvalToken": "token-from-local-signup-response",
  "guardianEmail": "guardian@example.com",
  "consentGranted": true
}
```

## Kafka event flow

Identity writes `AccountCreated` and `AccountStatusChanged` to a database outbox in the same transaction as the account change. A scheduled publisher sends them to `identity.account-events`. Events include event ID, type, schema version, account ID, age band, and status. They exclude password, birth date, and guardian email. Consumers should be idempotent because a publish can be retried after a timeout.

Profile can consume these events to create or update an account profile. Discovery can consume them to refresh account eligibility and age policy. Identity does not call either service directly.

## Production work still required

Integrate a managed identity provider such as Amazon Cognito for credential lifecycle, add verified email delivery and a proper guardian authentication/consent flow, rate-limit authentication endpoints, configure production key management and TLS, and encrypt/restrict access to date-of-birth data. The local JWT secret and token-return behavior are development-only.
