package com.householdwallet.wallet.account.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.Currency
import java.util.UUID

// java.util.Currency is read and written by Jackson as its ISO 4217 code ("EUR"). An unknown code ("ABC") fails
// while reading the JSON, so it's a 400 like an unknown Role. @Schema tells springdoc it's a plain string.

data class OpenAccountRequestDto(
    @field:NotBlank
    @field:Size(max = 100)
    val name: String,

    @field:Schema(type = "string", example = "EUR", description = "ISO 4217 code. Fixed once the Account is open.")
    val currency: Currency,
)

data class AccountResponseDto(
    val id: UUID,
    val householdId: UUID,
    val name: String,

    @field:Schema(type = "string", example = "EUR")
    val currency: Currency,

    // A decimal string, not a JSON number: JavaScript reads every JSON number as a double, which can't hold
    // most decimal amounts exactly. A string keeps the exact digits and the currency's decimal places ("0.00").
    @field:Schema(example = "0.00", description = "Decimal string with the currency's decimal places")
    val balance: String,

    val openedAt: Instant,
)
