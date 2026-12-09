package com.householdwallet.wallet.household.dto

import com.householdwallet.wallet.household.entity.Role
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

// DTOs: the JSON contract of the API. Two checks guard every request before it reaches the service:
// Jackson's Kotlin module rejects a missing or null non-null field (400), then Bean Validation checks
// the annotated rules (400 with an `errors` list). `@field:` puts the annotation on the field,
// where the validator looks, instead of on the constructor parameter.

data class CreateHouseholdRequestDto(
    @field:NotBlank
    @field:Size(max = 100)
    val name: String,

    // Optional in the JSON: a missing `members` becomes an empty list. springdoc would list it as required
    // because it's non-null, so @Schema marks it optional in the API description.
    @field:Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @field:Size(max = 20)
    val members: List<NewMemberRequestDto> = emptyList(),
)

data class NewMemberRequestDto(
    val userId: UUID,
    val role: Role,
)

data class HouseholdResponseDto(
    val id: UUID,
    val name: String,
    val members: List<MemberResponseDto>,
    val createdAt: Instant,
)

data class MemberResponseDto(
    val userId: UUID,
    val role: Role,
)
