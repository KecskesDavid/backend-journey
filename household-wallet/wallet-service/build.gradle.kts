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
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    // Jakarta Bean Validation (Hibernate Validator): @NotBlank, @Size... checked by @Valid on request bodies.
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("tools.jackson.module:jackson-module-kotlin")
    // Generates the OpenAPI description from the controllers and DTOs, serves it at /v3/api-docs and Swagger UI
    // at /swagger-ui.html. Not in Boot's BOM, so its version comes from gradle/libs.versions.toml.
    implementation(libs.springdoc.webmvc.ui)

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
