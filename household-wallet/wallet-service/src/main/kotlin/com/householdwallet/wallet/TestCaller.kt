package com.householdwallet.wallet

import org.springframework.boot.context.properties.ConfigurationProperties
import java.util.UUID

/**
 * Stands in for the signed-in caller until identity-service issues real tokens (Phase 5, ADR 0001).
 *
 * @ConfigurationProperties binds the `wallet.test-caller.*` keys into this typed class at startup, so the value
 * comes from configuration (a profile's yml or an environment variable) instead of being hard-coded.
 * A missing or malformed value stops the app at startup, not on the first request.
 */
@ConfigurationProperties(prefix = "wallet.test-caller")
data class TestCaller(
    val userId: UUID,
)
