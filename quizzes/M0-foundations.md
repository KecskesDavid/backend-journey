# M0 — Foundations

Write your answer under each question without looking anything up, then ask Claude to grade this file. Look things up after grading, not before.

## HTTP

**1.** The app creates a Payment with `POST /payments`, the response is lost, and the app retries. Why is that retry dangerous, while retrying `PUT /accounts/42/name` is harmless?

**Answer:** the post usually would move/write a double entry somewhere, meaning duplicated subtractions/additions would happen for an account. A put on the other hand, is a modification, that is modified for an existing entry, which would not do harm, as it is the same modification.

**2.** Which status code would you return, and why? (a) Payment created · (b) Payment rejected because the Balance is too low · (c) request body has no amount · (d) caller isn't signed in · (e) caller is signed in but isn't a Member of that Household · (f) the Account doesn't exist.

**Answer:** A, 201, becuase it is a success and something was created. B, 400, as there was an issue while truing to do it. C, 400 as well, as the formatting was bad from the cleint. D. 401, unauthorized E, 403, it is forbidden. F 401 again as it is an account issue  

**3.** What is the difference between a *safe* and an *idempotent* HTTP method? Name one method that is idempotent but not safe.

**Answer:** Safe doesn't change the state on server side like a GET, idempotent means it will trigger the same results always with the same input. A PUT is a idempotent, as it updates, always in the same manner if the unput is the same

**4.** What do the `Content-Type` and `Accept` headers each tell the server? What should the server answer if it can't produce the format the client asked for?

**Answer:** Accept means what is the client expecting and can interpret, like for example a json, or a bitmap or something like this, or html. on the ather hand the "Content-Type" is what the server answered.

## REST API design

**5.** What is wrong with these endpoints? Rewrite them: `POST /createPayment` · `GET /getAccounts?householdId=7` · `POST /accounts/42/delete`

**Answer:** `POST /payment` ,  `GET /accounts?household=7`, `DELETE /accounts?household=42`

**6.** `GET /households/7/accounts` or `GET /accounts?householdId=7` — when would you pick each?

**Answer:** First I would use if there are multiple households and each household can have different reoutes like accounts etc. The second one if I need to find an account with a specific household

**7.** Three endpoints return errors in three different JSON shapes. Why is that a problem for the client app, and what does RFC 9457 (Problem Details) standardise?

**Answer:** Well, the client can't parse them properly, missing valuable information and/or struggles with multiple types. From what I understand this is standardized, so they client may get the same format, and the errors will be formatted in one list

## Gradle

**8.** The dependencies in `household-wallet/wallet-service/build.gradle.kts` have no version numbers. Where do their versions come from?

**Answer:** Some of them might come from the apps, one layer above, build.gradle.kts, also jvmToolchain I assume works as a BOM in android, meaning it contains multiple compatible versions, starting from JVM 21, meaning it brings all the available versions for that JVM

**9.** What is the difference between `implementation`, `testImplementation` and `testRuntimeOnly`? Why is `junit-platform-launcher` only needed at test runtime?

**Answer:** you can tell me, idk

**10.** Why does the repo contain `gradlew` and `gradle/wrapper/` instead of asking people to install Gradle? What does `jvmToolchain(21)` guarantee?

**Answer:** they are used so the developers machine will syncronise with the same params, like networkTimeout and so on, and they use the same gradle version and also jvmToolchains

## Docker & Compose

**11.** Explain image vs container using this project's Postgres. What happens to the data on `docker compose down` vs `docker compose down -v`, and which line in `compose.yaml` decides that?

**Answer:** the image itself is how it should look like, what params should it contain, the container is what will be created and will run in. On compose down I guess it will be saved, and if I use -v will be saved. - postgres-data:/var/lib/postgresql this is which tell it to, but I am curios how does the data survive at all? locally I understand but what about other devices/developers?

**12.** In `ports: "5432:5432"`, which number is the host and which is the container? If a Postgres installed on your Mac already uses 5432, what do you change?

**Answer:** host is first, container is second, I need to change the first one

**13.** Later the app runs as a second service in the same `compose.yaml` and connects to `localhost:5432`, which fails. Why, and which host should it use instead?

**Answer:** because the 5432 port is already is in use

## Interview question

**14.** "Why run the database in Docker for local development instead of installing Postgres with Homebrew?"

**Answer:** So all devs will have the same environment
