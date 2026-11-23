# M0 — Foundations

Write your answer under each question without looking anything up, then ask Claude to grade this file. Look things up after grading, not before.

## HTTP

**1.** The app creates a Payment with `POST /payments`, the response is lost, and the app retries. Why is that retry dangerous, while retrying `PUT /accounts/42/name` is harmless?

**Answer:**

**2.** Which status code would you return, and why? (a) Payment created · (b) Payment rejected because the Balance is too low · (c) request body has no amount · (d) caller isn't signed in · (e) caller is signed in but isn't a Member of that Household · (f) the Account doesn't exist.

**Answer:**

**3.** What is the difference between a *safe* and an *idempotent* HTTP method? Name one method that is idempotent but not safe.

**Answer:**

**4.** What do the `Content-Type` and `Accept` headers each tell the server? What should the server answer if it can't produce the format the client asked for?

**Answer:**

## REST API design

**5.** What is wrong with these endpoints? Rewrite them: `POST /createPayment` · `GET /getAccounts?householdId=7` · `POST /accounts/42/delete`

**Answer:**

**6.** `GET /households/7/accounts` or `GET /accounts?householdId=7` — when would you pick each?

**Answer:**

**7.** Three endpoints return errors in three different JSON shapes. Why is that a problem for the client app, and what does RFC 9457 (Problem Details) standardise?

**Answer:**

## Gradle

**8.** The dependencies in `household-wallet/wallet-service/build.gradle.kts` have no version numbers. Where do their versions come from?

**Answer:**

**9.** What is the difference between `implementation`, `testImplementation` and `testRuntimeOnly`? Why is `junit-platform-launcher` only needed at test runtime?

**Answer:**

**10.** Why does the repo contain `gradlew` and `gradle/wrapper/` instead of asking people to install Gradle? What does `jvmToolchain(21)` guarantee?

**Answer:**

## Docker & Compose

**11.** Explain image vs container using this project's Postgres. What happens to the data on `docker compose down` vs `docker compose down -v`, and which line in `compose.yaml` decides that?

**Answer:**

**12.** In `ports: "5432:5432"`, which number is the host and which is the container? If a Postgres installed on your Mac already uses 5432, what do you change?

**Answer:**

**13.** Later the app runs as a second service in the same `compose.yaml` and connects to `localhost:5432`, which fails. Why, and which host should it use instead?

**Answer:**

## Interview question

**14.** "Why run the database in Docker for local development instead of installing Postgres with Homebrew?"

**Answer:**
