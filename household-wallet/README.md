# Household Wallet

Backend for a simulated shared household wallet: household members move money in, around and out of shared accounts from many devices at the same time. Built with Kotlin and Spring Boot as a learning and portfolio project.

| Service | Owns | Status |
|---|---|---|
| [wallet-service](wallet-service) | Households, Accounts, Money movements | In progress |
| [identity-service](identity-service) | Users, Devices, sign-in, tokens | Started: creating Users only, in memory |

Domain language: [CONTEXT-MAP.md](CONTEXT-MAP.md). Decisions: [docs/adr](docs/adr).

## Stack

Kotlin 2.4 · Spring Boot 4.2 · Java 21 · Gradle 9 (Kotlin DSL) · PostgreSQL 18 · Docker Compose

## Code layout

Both services use the same layout. Standard Spring layering, one package per feature: Controller → Service → Repository. The controller handles HTTP only; the service takes and returns DTOs and maps them to and from entities; the repository stores entities.

```text
wallet-service/src/main/kotlin/com/householdwallet/wallet/
├─ common/
│  ├─ config/       shared beans (Clock)
│  └─ exception/    base exceptions, GlobalExceptionHandler (every error becomes Problem Details)
├─ household/
│  ├─ controller/   REST endpoints
│  ├─ service/      the logic of each operation
│  ├─ dto/          request/response classes: the JSON contract
│  ├─ mapper/       DTO ⇄ entity conversion
│  ├─ entity/       Household, Member, Role and their rules
│  ├─ repository/   repository interface and its implementation
│  └─ exception/    Household-specific errors
└─ account/         same layout: Accounts, opened in a Household
```

Errors are thrown, never returned: the service and entities throw a `NotFoundException` or `RuleViolationException` subclass, and `GlobalExceptionHandler` turns it into a 404 or 422.

## Run locally

Requires Docker. Run everything from this folder.

```bash
docker compose up -d                  # start Postgres in the background
docker compose ps                     # STATUS should become "healthy"
./gradlew :wallet-service:bootRun     # start the wallet on http://localhost:8080
./gradlew :identity-service:bootRun   # start identity on http://localhost:8081 (another terminal)
```

With a service running, Swagger UI lists its endpoints and lets you call them: [wallet](http://localhost:8080/swagger-ui.html), [identity](http://localhost:8081/swagger-ui.html). The OpenAPI description behind it is at `/v3/api-docs`. Both are switched off in the `prod` profile.

Open a SQL shell inside the Postgres container:

```bash
docker compose exec postgres psql -U wallet -d wallet
```

Stop everything with `docker compose down`; add `-v` to also delete the database data.

## Configuration

Each service has two profiles. `dev` is the default, so a plain local run uses it. `prod` reads every value that differs per deployment from environment variables and refuses to start if one is missing.

| File | Holds |
|---|---|
| `application.yml` | settings shared by every profile |
| `application-dev.yml` | local values, written directly |
| `application-prod.yml` | `${ENV_VARIABLE}` placeholders filled by the platform |

Run the wallet as prod locally:

```bash
SPRING_PROFILES_ACTIVE=prod WALLET_TEST_CALLER_USER_ID=00000000-0000-0000-0000-000000000042 ./gradlew :wallet-service:bootRun
```

How Docker and Kubernetes would set those variables: [docs/examples](docs/examples).

## Test

```bash
./gradlew test
```

API checks against a running app live in [postman/collections](postman/collections) (Postman's Git-native format). Open this folder in Postman with **Open Folder**, or run them from the terminal:

```bash
postman collection run postman/collections/wallet-service
postman collection run postman/collections/identity-service
```
