plugins {
    // Lets Gradle download the JDK requested by jvmToolchain() when it isn't installed.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "household-wallet"

// One Gradle build, one subproject per service. Each service still builds and runs on its own.
include("wallet-service")
include("identity-service")

// Not a service: wallet-service's Household API rewritten on WebFlux + coroutines, kept to compare the two models.
include("wallet-service-webflux")
