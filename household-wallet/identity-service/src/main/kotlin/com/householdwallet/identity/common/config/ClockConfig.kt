package com.householdwallet.identity.common.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock

// Code asks this bean for the time instead of calling Instant.now(), so tests can inject a fixed Clock.
@Configuration
class ClockConfig {

    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
