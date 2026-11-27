package com.householdwallet.wallet

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

// @ConfigurationPropertiesScan registers every @ConfigurationProperties class in this package and below as a bean.
@SpringBootApplication
@ConfigurationPropertiesScan
class WalletApplication

fun main(args: Array<String>) {
    runApplication<WalletApplication>(*args)
}
