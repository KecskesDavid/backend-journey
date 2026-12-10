plugins {
    kotlin("jvm")
    // Kotlin classes are final by default; Spring must subclass @Component/@Configuration classes to proxy them.
    kotlin("plugin.spring")
    id("org.springframework.boot")
    // Imports Spring Boot's BOM, so the dependencies below need no version numbers.
    id("io.spring.dependency-management")
}

group = "com.householdwallet"
version = "0.0.1-SNAPSHOT"

kotlin {
    jvmToolchain(21)
}

dependencies {
    // WebFlux instead of WebMVC: Netty with a few event-loop threads instead of Tomcat with a thread per request.
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    // Jakarta Bean Validation (Hibernate Validator): @NotBlank, @Size... checked by @Valid on request bodies.
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")
    // Lets WebFlux call suspend functions and return Flow, by converting them to Reactor's Mono and Flux,
    // the types WebFlux works with underneath.
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")

    testImplementation("org.springframework.boot:spring-boot-starter-webflux-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
