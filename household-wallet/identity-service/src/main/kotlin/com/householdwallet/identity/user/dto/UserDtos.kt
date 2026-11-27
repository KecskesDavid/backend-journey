package com.householdwallet.identity.user.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

// DTOs: the JSON contract of the API. Jackson rejects a missing or null field (400), then Bean Validation
// checks the annotated rules (400 with an `errors` list). No id here: the server generates it.

data class CreateUserRequestDto(
    @field:NotBlank
    @field:Email
    @field:Size(max = 254)
    val email: String,

    @field:NotBlank
    @field:Size(max = 100)
    val displayName: String,
)

data class UserResponseDto(
    val id: UUID,
    val email: String,
    val displayName: String,
    val createdAt: Instant,
)
