# Backend Roadmap

> Living document. Topics, order and scope will change as I learn and build.

## Objective

Learn backend development with **Kotlin + Spring Boot** by building one or more portfolio applications, published on GitHub and listed on my CV.

AI writes the boilerplate. My job is to understand the tools, frameworks and architecture behind it — well enough to make the decisions myself and defend them in an interview.

Ground rules:

- Every milestone ends with something running and pushed, not just read.
- For each topic: know **why** it exists, its **trade-offs**, and its **common failure modes** — not just which annotation to add.
- Every milestone has a knowledge check (see [Knowledge checks](#knowledge-checks)).

Starting point: Kotlin and the client side of HTTP are known (Android). The server side of everything is new.

## Legend

- `[ ]` not started · `[x]` done
- **(+)** = suggested addition, not in my original topic list

## Overview

| Phase | Topic | Milestone | Status |
|---|---|---|---|
| 0 | Foundations & tooling | M0 | Done |
| 1 | Spring Boot with Kotlin | M1 | Done |
| 2 | Databases, SQL & Postgres | M2 | In progress |
| 3 | Data access: JPA & DB frameworks | M3 | Not started |
| 4 | Pagination, filtering, search | M4 | Not started |
| 5 | Authentication & authorization | M5 | Not started |
| 6 | Security hardening | M6 | Not started |
| 7 | Caching & Redis | M7 | Not started |
| 8 | Files & images | M8 | Not started |
| 9 | Docker deep dive & deployment | M9 | Not started |
| 10 | Observability (+) | M10 | Not started |
| 11 | Async, messaging, background jobs (+) | M11 | Not started |
| 12 | Architecture & system design (+) | M12 | Not started |

**Why this order:** each phase needs the previous one — an API before you protect it, a database before you page through or cache it, a working app before you containerize, deploy and observe it. Docker is split: just enough early to run Postgres, the deep dive once there is a full stack to ship.

**Cross-cutting (every phase):** testing (from Phase 3), Git/GitHub hygiene (README, small PRs, CI green), API documentation, security mindset.

## Portfolio project — Shared household wallet (working name)

**One main app that grows milestone by milestone**, so every topic lands in real code instead of throwaway demos.

**Idea:** the backend of a shared household wallet. A household has members (owner, adult, child with limits). Each member uses several devices, and all of them can move money out of the same accounts at the same time. Money is simulated: no real payment providers or cards.

**Why money:** it is the domain where concurrency and security mistakes are most visible. A lost update is a wrong balance, a replayed request is a double payment, and a missing ownership check exposes someone else's money.

| Feature | Forces me to learn | Phase |
|---|---|---|
| Households and Accounts API, kept in memory | controllers, DTOs, validation, Problem Details, OpenAPI, CI | 1 |
| Households, members, roles, accounts | relational modelling, migrations | 2, 3 |
| Double-entry ledger, balance derived from entries | transactions, constraints, SQL | 2, 3 |
| Two devices paying from the same account at once | isolation levels, optimistic / pessimistic locking | 2, 3 |
| Idempotency keys on payments (retries, double taps) | idempotent APIs, unique constraints | 3 |
| Money movement history / statements | keyset pagination, indexing, filters | 4 |
| Login, device sessions, revoking a lost device | sessions vs JWT, refresh-token rotation | 5 |
| Identity as its own service, trusted by the wallet | authorization server vs resource server, token validation | 5 |
| Child spending limits, step-up auth for large transfers | authorization, method security, 2FA | 5, 6 |
| Audit log of every money movement | append-only data, security | 6 |
| Exchange-rate feed ingested on a schedule | scheduled jobs, caching in Redis | 7, 11 |
| Receipt photos attached to Payments | uploads, object storage, thumbnails | 8 |
| Scheduled / recurring payments | background jobs, locking across instances | 11 |
| Spend notifications | messaging, transactional outbox | 11 |

**Services:** two from Phase 5 on, each with its own database ([ADR 0001](household-wallet/docs/adr/0001-identity-and-wallet-as-separate-services.md)).

| Service | Owns |
|---|---|
| `identity-service` | Users, Devices, sign-in, tokens |
| `wallet-service` | Households, Accounts, Money movements, exchange rates |

Until Phase 5 the wallet runs alone with a fixed test caller. Phase 12 splits out more (exchange rates, notifications).

---

## Phase 0 — Foundations & tooling

- [x] HTTP from the server side: methods, status codes, headers, idempotency (+)
- [x] REST API design: resources, naming, versioning, error format (RFC 9457 Problem Details) (+)
- [x] Gradle with Kotlin DSL for a JVM server project (+)
- [x] Docker basics: images vs containers, ports, volumes
- [x] Docker Compose basics: a `compose.yaml` running Postgres

**M0:** repo on GitHub with README; `docker compose up` starts Postgres; can connect to it from a DB client.

## Phase 1 — Spring Boot with Kotlin

- [x] How Spring works: IoC container, dependency injection, beans, scopes, auto-configuration, starters
- [x] Kotlin + Spring specifics: `kotlin-spring` / all-open plugin, null-safety with Jackson, data classes as DTOs
- [x] Web layer: `@RestController`, request mapping, DTOs vs entities, JSON serialization
- [x] Validation (Jakarta Bean Validation) and global error handling (`@RestControllerAdvice`, `ProblemDetail`) (+)
- [x] Configuration: `application.yml`, profiles, `@ConfigurationProperties`, env variables (+)
- [x] Spring MVC vs WebFlux vs coroutines vs virtual threads — know the options, pick one (+)
- [x] OpenAPI / Swagger UI (springdoc) (+)
- [x] CI: GitHub Actions running build + tests on every PR and on merges to `develop` (+)

**M1:** Households and Accounts API with in-memory storage, validation, consistent error responses, Swagger UI, build green in CI.

## Phase 2 — Databases, SQL & Postgres

- [x] Relational modelling: keys, 1:1 / 1:N / N:M, normalization (and when to denormalize)
- [x] SQL: joins, grouping, aggregates, subqueries, CTEs, window functions
- [x] Postgres specifics: UUID, `timestamptz`, JSONB, enums, constraints
- [x] Indexing: B-tree, composite, partial, covering; reading `EXPLAIN ANALYZE`; when indexes hurt
- [x] Transactions: ACID, isolation levels, locks, deadlocks
- [ ] Schema migrations with Flyway (or Liquibase) (+)
- [ ] Connection pooling (HikariCP) (+)

**M2:** schema designed and versioned with Flyway, seeded with test data; query plans of the main queries explained.

## Phase 3 — Data access: JPA & DB frameworks

- [ ] Plain JDBC / `JdbcClient` — what everything else is built on
- [ ] JPA / Hibernate: entities, relationships, lazy vs eager, persistence context, dirty checking
- [ ] Spring Data JPA: repositories, derived queries, `@Query`, projections
- [ ] Classic pitfalls: N+1 queries, `LazyInitializationException`, open-session-in-view, Kotlin data classes as entities
- [ ] `@Transactional`: propagation, rollback rules, proxy gotchas
- [ ] Optimistic (`@Version`) vs pessimistic locking (+)
- [ ] Idempotency keys: safe retries of unsafe requests (+)
- [ ] Concurrency tests: N parallel payments on one account, balance invariant holds (+)
- [ ] Alternatives to compare: jOOQ, Exposed (Kotlin-native) (+)
- [ ] Testing: JUnit 5, MockK, `@WebMvcTest`, `@SpringBootTest` (+)
- [ ] Testcontainers: integration tests against a real Postgres (+)

**M3:** in-memory storage replaced by Postgres; integration tests via Testcontainers; no N+1 on list endpoints (verified in SQL logs).

## Phase 4 — Pagination, filtering, search

- [ ] Offset/limit pagination (`Pageable`) and why it gets slow at depth
- [ ] Keyset / cursor pagination — why feeds use it
- [ ] Dynamic filtering and sorting without SQL injection
- [ ] Response shape: page metadata, next cursor, total counts (and when not to count)
- [ ] Full-text search in Postgres (`tsvector`) (+)

**M4:** list endpoints support offset and cursor pagination with filters and sorting; backed by indexes, measured.

## Phase 5 — Authentication & authorization

- [ ] Spring Security architecture: filter chain, `SecurityFilterChain`, `AuthenticationManager`, `SecurityContext`
- [ ] Password storage: hashing (bcrypt / argon2), never encryption
- [ ] Session-based auth: server sessions, cookies (`HttpOnly`, `Secure`, `SameSite`), CSRF
- [ ] Token-based auth: JWT structure, signing (HS256 vs RS256), access + refresh tokens, rotation, the revocation problem
- [ ] Sessions vs JWT — when to use which
- [ ] OAuth 2.0 & OpenID Connect: Authorization Code + PKCE, "Login with Google/GitHub", resource server
- [ ] Device sessions: list and revoke a user's devices (+)
- [ ] 2FA (TOTP) and step-up auth for sensitive actions (+)
- [ ] Authorization: roles vs permissions, `@PreAuthorize`, ownership checks
- [ ] Managed / self-hosted identity providers: Keycloak, Auth0 (+)
- [ ] Identity as a separate service: authorization server (Spring Authorization Server) vs resource server (+)
- [ ] Revocation across services: short-lived tokens, introspection, revocation events (+)

**M5:** `identity-service` handles register, login and social login and issues tokens; `wallet-service` accepts only its tokens; revoking a Device blocks it in the wallet immediately; auth flows covered by tests.

## Phase 6 — Security hardening

- [ ] OWASP API Security Top 10 — map each item to the app (+)
- [ ] Broken object-level authorization (IDOR), mass assignment, injection
- [ ] CORS, CSRF, security headers
- [ ] Rate limiting and brute-force protection (+)
- [ ] Secrets management: env vars, nothing in Git, GitHub secrets
- [ ] Dependency scanning (Dependabot / OWASP dependency-check), HTTPS/TLS basics (+)

**M6:** security checklist applied and documented; rate-limited auth endpoints; dependency scanning in CI.

## Phase 7 — Caching & Redis

- [ ] When to cache, and what not to cache
- [ ] Patterns: cache-aside, read/write-through, write-behind; TTL, invalidation, cache stampede
- [ ] Spring Cache abstraction: `@Cacheable`, `@CacheEvict`
- [ ] Redis: data structures, expiry, eviction policies, persistence
- [ ] Redis beyond caching: session store (Spring Session), rate limiting, distributed locks, pub/sub (+)
- [ ] HTTP caching: `ETag`, `Cache-Control` (+)

**M7:** hot read endpoints cached in Redis with before/after latency measured; sessions or rate limiting backed by Redis.

## Phase 8 — Files & images

- [ ] Multipart uploads, size limits, streaming large files
- [ ] Where to store: DB blob vs filesystem vs object storage — trade-offs
- [ ] Object storage: S3 API, MinIO locally in Docker
- [ ] Presigned URLs for direct upload / download
- [ ] Image processing: resizing, thumbnails, formats (WebP/AVIF), stripping EXIF
- [ ] Upload safety: content-type sniffing, malicious files
- [ ] Serving: CDN, cache headers

**M8:** images uploaded → stored in MinIO → thumbnails generated → served via presigned URLs.

## Phase 9 — Docker deep dive & deployment

- [ ] Dockerfile for the app: multi-stage builds, Buildpacks (`bootBuildImage`), small images, non-root user
- [ ] Compose for the full stack: both services + Postgres + Redis + MinIO, networks, volumes, healthchecks
- [ ] Environment-specific config (dev / test / prod)
- [ ] CI/CD: GitHub Actions builds and pushes the image (+)
- [ ] Deploy publicly (Fly.io / Render / Railway / AWS) (+)
- [ ] Kubernetes basics — optional (+)

**M9:** `docker compose up` runs the whole stack; every push is built and tested; live URL in the README.

## Phase 10 — Observability (+)

- [ ] Structured logging, correlation IDs (MDC)
- [ ] Spring Boot Actuator: health, readiness / liveness
- [ ] Metrics: Micrometer → Prometheus → Grafana
- [ ] Distributed tracing: OpenTelemetry

**M10:** dashboard with request rate, latency, error rate, DB pool usage and cache hit ratio.

## Phase 11 — Async, messaging, background jobs (+)

- [ ] `@Scheduled`, `@Async`, coroutines on the server
- [ ] Message brokers: RabbitMQ vs Kafka — queues, topics, partitions, consumer groups, delivery guarantees
- [ ] Transactional outbox, idempotent consumers
- [ ] Emails / notifications as async jobs

**M11:** image processing and notifications moved to async workers via a broker.

## Phase 12 — Architecture & system design (+)

- [ ] Layered vs hexagonal / clean architecture; modular monolith (Spring Modulith)
- [ ] Monolith vs microservices — when splitting is worth it
- [ ] Splitting a service out: boundaries, a database per service, sync (HTTP) vs async (events) calls, API gateway (+)
- [ ] Consistency across services: why distributed transactions are hard, the saga pattern (+)
- [ ] Resilience: timeouts, retries, circuit breakers (Resilience4j)
- [ ] Scaling: stateless services, horizontal scaling, load balancing, read replicas, CAP basics
- [ ] API styles: REST vs GraphQL vs gRPC; WebSockets / SSE for real-time

**M12:** the exchange-rate feed (called over HTTP) and notifications (fed by events) run as separate services with their own databases; ADRs record why they were split.

## Backlog / maybe later

Ktor (as a comparison to Spring), WebFlux in depth, GraphQL, gRPC, Elasticsearch / OpenSearch, Kubernetes in depth, AWS specifics, multi-tenancy, feature flags.

---

## Knowledge checks

One file per milestone in [quizzes/](quizzes), e.g. `quizzes/M3-jpa.md`, each mixing:

- concept questions — "why does X exist?"
- trade-off questions — "when would you pick Y over Z?"
- spot-the-bug code snippets
- one interview-style open question

I write my answers under each question, then Claude grades them. There is no answer key to peek at. A milestone is done when the app part is shipped **and** its quiz is passed.

## Progress log

| Date | Milestone | Notes |
|---|---|---|
| 2026-11-24 | M0 | App part shipped (repo on GitHub, Postgres in Compose). Quiz graded (2 correct, 9 partial, 3 wrong); gaps in Gradle and Docker networking reviewed in chat. Phase 0 closed. |
| 2026-11-27 | M1 | Five Phase 1 topics done: Household API in memory (Controller → Service → Repository, DTOs, mapper, validation, Problem Details), dev/prod profiles. `identity-service` started early with in-memory User creation. Postman collections for both services. Chat quiz: 3 correct, 4 partial, 3 wrong (proxies and where 400 vs 422 come from). |
| 2026-12-09 | M1 | Picked Spring MVC with virtual threads (blocking JDBC/JPA ahead, plain blocking code) and enabled them in both services. WebFlux + coroutines version of the Household API kept as `wallet-service-webflux` for comparison. Swagger UI (springdoc, code-first) on both services: error responses documented per endpoint as Problem Details, off in prod. |
| 2026-12-10 | M1 | CI: GitHub Actions runs `./gradlew build` (compile, tests, package) on every PR and on pushes to `develop`. First tests on wallet-service: Household entity rules (unit) and the Household API through MockMvc. The full testing topic is deferred to Phase 3. M1 quiz graded: 2 correct, 9 partial, 4 wrong. Gaps: proxies again (all-open, self-invocation), auto-configuration and `@ConditionalOnMissingBean`, contract-first APIs, CI on merged code. |
| 2026-12-14 | M1 | Accounts API in memory: open in a Household, list per Household, get by id. Account is its own entity pointing to its Household by ID. Money as `BigDecimal` scaled to the currency, sent as a decimal string; Balance stays zero until Money movements (Phase 3). Owner-only opening deferred to Phase 5. M1 app part complete; Phase 1 closed. |
| 2026-12-14 | M2 | Relational modelling: wallet tables sketched (household, member, account). Member is the User–Household join table; `user_id` has no FK (Users live in identity-service). Rejected `owner_id` on Household (duplicates Role) and Member-owned Accounts (a Household of one covers it). Rules split: `UNIQUE`, `CHECK`, `NOT NULL` in the database; at least one Owner and fixed currency in Kotlin. |
| 2026-12-15 | M2 | SQL practised in chat on sample household, member and account tables, 9 questions: 1 correct, 6 partial, 2 wrong. Window functions went best. Gaps: join on the foreign key (not `id = id`), `WHERE` vs `HAVING`, "has none" with `NOT EXISTS`, `COUNT(*)` after a `LEFT JOIN`, and two 1:N joins multiplying rows. |
| 2026-12-16 | M2 | Postgres specifics in chat, tried out on the local Postgres. Schema choices: v7 IDs for Household, Account and Money movement (made in Kotlin, creation time kept as its own column), v4 for User because v7 would show other Members the sign-up time; `timestamptz` for every moment in time; `text` + `CHECK` for Role and rejection reason; no JSONB for now (candidate: Phase 6 audit log); deleting a Household removes its Members but is blocked by its Accounts. 6 questions: 1 correct, 3 partial, 2 wrong. Gaps: `NULL` as unknown (`CHECK` and `UNIQUE` let it in), and why check-then-insert needs `UNIQUE` (two requests at once). |
| 2026-12-17 | M2 | Transactions in chat, then two parallel payments of 80 from an Account with 100, run in two terminals (`household-wallet/playground/`). Read committed without a lock ends at -60; `SELECT … FOR UPDATE` makes the second wait and be rejected; serializable cancels it with `40001` and needs a retry. Deadlocks covered in chat only: lock Accounts in a fixed order. Needed a second look: isolation is not locking, and a repeatable read snapshot is only for reading. |
