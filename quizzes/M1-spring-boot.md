# M1 — Spring Boot with Kotlin

Write your answer under each question without looking anything up, then ask Claude to grade this file. Look things up after grading, not before.

## How Spring works

**1.** `HouseholdService` gets a `HouseholdRepository`, a `HouseholdMapper` and a `Clock` in its constructor but never creates any of them. Who creates them, and when? What would you lose if the service built them itself with `InMemoryHouseholdRepository()` and `Clock.systemUTC()`?

**Answer:** The one who creates them is the DI framework. Beans can be constructed in different manner: or as a singletone or as factory, depends on what the user wants. They are created when injected, meaning runtime, so they might fail during runtime. You would lose loose coupling, testability, and versatility, meaning as these objects are not statefull instead of stateless.

**2.** `InMemoryHouseholdRepository` is a singleton bean holding Households in a `ConcurrentHashMap`. (a) Why does the map have to be thread-safe? (b) What would happen to the stored Households if you annotated the repository with `@RequestScope`?

**Answer:**
A) because the repo is singleton, so it can be injected anywhere, and two concurrent calls could work on it.
B) It will be empty/default value on every request, as the scope is recreated every time

**3.** You added `spring-boot-starter-webmvc` and got Tomcat on port 8080 and a configured JSON mapper without writing any configuration class. What made that happen? If you declare your own JSON mapper bean, how does Spring Boot know not to create its own?

**Answer:** A default mapper that starter-webmvc brings? As Tomcat is used for webservers, the communication happens through JSON objects. So a default mapper is available


## Kotlin + Spring

**4.** You delete `kotlin("plugin.spring")` from `wallet-service/build.gradle.kts`. The app no longer starts, and it fails on `ClockConfig`. Why? What does Spring need to do with a `@Configuration` class that Kotlin forbids by default?

**Answer:** @Configurations are essentials for creating beans, it is an entry point for configuring your own beans. Also @Configuration makes the Kotlin class OPEN instead of FINAL. This is not an issu in Java though


**5.** Spot the bug. `@Transactional` comes in Phase 3; here it stands for any behaviour Spring adds around a bean. When the controller calls `pay` directly, it runs in a transaction. When it calls `payAll`, the Payments that `payAll` makes through `pay` run without a transaction. Why, and how would you fix it?

```kotlin
@Service
class PaymentService(private val accountRepository: AccountRepository) {

    fun payAll(payments: List<PaymentRequestDto>) {
        payments.forEach { pay(it) }
    }

    @Transactional
    fun pay(payment: PaymentRequestDto) {
        // debit one Account, credit another
    }
}
```

**Answer:** Well because payAll is not annotated with Transactional. @Transactional makes the code block - meaning the function run in a database transactional state. Even before the start of the function it is isolated. On the other hand, if a function that calls it, is not annotated, it will not run as transactional, menaing you lose all of it's effects.

**6.** `CreateHouseholdRequestDto.name` is a non-null `String` annotated `@field:NotBlank`. For each body, give the status code and say which part of the app rejects it: (a) `{}` (b) `{"name": null}` (c) `{"name": "   "}`. Why `@field:NotBlank` and not just `@NotBlank`?

**Answer:** A) HTTP level, jackson can't map -> 400 bad request B) Jackson can't map either, same error -> because this is a not nullable "name" C) Hibernate throws error as the field is blank.
@field:NotBlank -> works on fields -> @NotBlank on constructor

## Web layer and errors

**7.** `HouseholdController` takes a `CreateHouseholdRequestDto` and returns a `HouseholdResponseDto`, never the `Household` entity. Give two concrete things that would go wrong if it took and returned `Household` directly.

**Answer:** Well first of all everything would be exposed all at once. DTOs are used to hand out/in the necessary infos for a request. 
Second of all, the format they have is specific. What the database/service layer works with is none of it's business. Also it might happen that the data should come from multiple places not just Household, so the mapping is necessary

**8.** `POST /api/v1/households` with `{"name": ""}` gets a 400. With `{"name": "Home", "members": [{"userId": "<the caller's own id>", "role": "ADULT"}]}` it gets a 422. For each, which class decides the status code, and why is the second one not a 400 as well?

**Answer:** First one is decided by hibernate's annotation -> @NotEmpty or @NotBlank on class level. 
Second one would be the service layer, it decides that the data is not ok, and will throw the specific error. Im guessing that one goes to the controller, and furthermore an Exception handler, in our case GlobalExceptionHandler, will handle the format depending on the error type like in our case: RuleViolationException
Also already existing errors can be overriten like handleMethodArgumentNotValid

**9.** Spot the bug. Someone adds this to `GlobalExceptionHandler` "so no error is ever left unhandled". What is wrong with it?

```kotlin
@ExceptionHandler
fun handleEverything(e: Exception): ProblemDetail =
    ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, e.message)
```

**Answer:** That now everything that is actually not an internal exception is handled as an internal? like for example bad input from the client that is just not handled yet / a new error case will be handled as internal which is not correct

## Configuration

**10.** In `application-prod.yml`, `wallet.test-caller.user-id` is `${WALLET_TEST_CALLER_USER_ID}` with no default. (a) The platform forgets to set that variable: what happens, and when? (b) Why is that better than falling back to a default id? (c) Which environment variable would set `wallet.test-caller.user-id` even if that line weren't in any yml file?

**Answer:** A Im guessing it fails at startup. B Default values would not signal the actual issues, so the server would run without a fail and we wouldn't know what is wrong later on. C idk this one

## Spring MVC, WebFlux, coroutines, virtual threads

**11.** 10,000 requests arrive at once, and each one waits 200 ms on Postgres. What happens with (a) Tomcat's 200 platform threads, (b) virtual threads, (c) WebFlux? What does WebFlux cost you that virtual threads don't?

**Answer:** A) Well each request is worked on one thread. B with virtual threads enabled 10000 requests go to 10000 virtual threads and the framework handles them, so the ones that wait, don't block the main thread but are taken down, and put asside, so another virtual thread can be put on a real thread so they start working on what it can.
C) Webflux has a pool of constantly running thread loops, that

**12.** Spot the bug. This is in `wallet-service-webflux`. Under load the whole service stops answering, even on endpoints that never block. Why? Why would the same blocking call be fine in `wallet-service` with virtual threads?

```kotlin
@GetMapping("/{id}")
suspend fun get(@PathVariable id: UUID): HouseholdResponseDto {
    Thread.sleep(2_000) // stands in for a blocking call: JDBC, a blocking HTTP client
    return householdService.get(id)
}
```

**Answer:** Because we put thread sleep, we did not put delay or something, that would actually suspend the work. puting sleep on the thread blocks the thread for the CPU, that means that no other work can be done for 2 seconds on that CPU

## API docs and CI

**13.** springdoc builds the API description from the controllers and DTOs (code-first). What is the other approach, and when would a team choose it? Why is Swagger UI off in the `prod` profile?

**Answer:** IDK

**14.** A PR's CI run is green and it gets merged, then the next CI run on `develop` is red. How can that happen when nothing else was changed by hand?

**Answer:** IDK

## Interview question

**15.** "Walk me through what happens from the moment `POST /api/v1/households` reaches your server until the JSON response leaves it: which thread runs it, which Spring components run, and in what order."

**Answer:** Let's focus on this as this is the main topic to understand.
1. First of the server/device receives a call. The requester reaches the devices through a DNS server, that gives the address. The requester follows the address, host -> port -> then the path meaning api/v1/households.
2. This is then connected to our server through Tomcat http client, which tries to parse the request body using Jackson and give it to our server.
3. A thread is also assigned to this process as each request gets a thread if we are using MVC. If we enabled virtual threads, then it gets a virtual thread, that is than put to work on a real thread.
4. Our server receives the request through the Controller, that has the mapped DTO object already
5. Here we either map it to our domain models, or give it to a service that handles the whole business logic.
6. The service then calls the repository and the database that will give the response back
7. Then the same path happens until the mapping, where a DTO is created again, and a response is given back in a json format.









