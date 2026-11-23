# Household Wallet

Backend for a simulated shared household wallet: household members move money in, around and out of shared accounts from many devices at the same time. Built with Kotlin and Spring Boot as a learning and portfolio project.

| Service | Owns | Status |
|---|---|---|
| [wallet-service](wallet-service) | Households, Accounts, Money movements | In progress |
| [identity-service](identity-service) | Users, Devices, sign-in, tokens | Planned |

Domain language: [CONTEXT-MAP.md](CONTEXT-MAP.md). Decisions: [docs/adr](docs/adr).

## Stack

Kotlin 2.4 · Spring Boot 4.2 · Java 21 · Gradle 9 (Kotlin DSL) · PostgreSQL 18 · Docker Compose

## Run locally

Requires Docker. Run everything from this folder.

```bash
docker compose up -d                  # start Postgres in the background
docker compose ps                     # STATUS should become "healthy"
./gradlew :wallet-service:bootRun     # start the wallet on http://localhost:8080
```

Open a SQL shell inside the Postgres container:

```bash
docker compose exec postgres psql -U wallet -d wallet
```

Stop everything with `docker compose down`; add `-v` to also delete the database data.

## Test

```bash
./gradlew test
```
