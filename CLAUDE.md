# Backend Journey

A learning repo: Kotlin + Spring Boot backend skills, built through portfolio apps that end up public on GitHub.

- `roadmap.md` is the source of truth for the objective, phases, milestones and what comes next.
- `quizzes/` has one knowledge check per milestone.
- `household-wallet/` is the main app: `wallet-service/` now, `identity-service/` from Phase 5 (see `docs/adr/0001`). Domain language: `CONTEXT-MAP.md` there, plus one `CONTEXT.md` per service.

## How to work here

- The goal is learning, not output. You write the boilerplate, but the first time you introduce a tool, annotation or pattern, say in one or two sentences why it exists and what it trades off.
- Stay inside the current phase of `roadmap.md`. If something from a later phase is unavoidable, name that phase and keep it minimal.
- One topic or decision at a time. Don't ask design questions about topics I haven't reached in the roadmap; park them in the phase that teaches them.
- Use the glossary terms exactly. For example, say Money movement, never "transaction", which is reserved for database transactions; a Member is not a User; Account always means money. Keep the glossaries free of implementation details. Wallet refers to Users and Devices by ID only.
- Keep `roadmap.md` current: tick topics, update the Overview status, add Progress log rows. Don't keep abandoned ideas or history in it. Mark topics you suggest with (+).
- Quizzes: I write my answers under each question and you grade them (correct / partial / wrong, plus what's missing). Never write answers into a quiz file and never create answer keys.

## household-wallet

- Kotlin 2.4, Spring Boot 4.2, Java 21 via Gradle toolchain, Gradle 9 wrapper, PostgreSQL 18 in Docker Compose.
- One Gradle build with a subproject per service. Run every command from `household-wallet/`: `./gradlew build`, `./gradlew :wallet-service:bootRun`, `docker compose up -d`, `docker compose exec postgres psql -U wallet -d wallet`.
- Money is simulated; there are no real payment providers.
- The repo will be public: never commit secrets. The only credentials allowed in files are the local-dev ones in `compose.yaml`.
