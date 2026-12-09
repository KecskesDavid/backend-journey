package com.householdwallet.wallet

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

// wallet-service's app on WebFlux + coroutines. Renamed only so the two run configurations can be told apart.
// @ConfigurationPropertiesScan registers every @ConfigurationProperties class in this package and below as a bean.
@SpringBootApplication
@ConfigurationPropertiesScan
class WalletWebfluxApplication

fun main(args: Array<String>) {
    runApplication<WalletWebfluxApplication>(*args)
}
