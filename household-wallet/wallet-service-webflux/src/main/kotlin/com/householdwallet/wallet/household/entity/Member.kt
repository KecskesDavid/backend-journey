package com.householdwallet.wallet.household.entity

import java.util.UUID

/** A User's place in one Household, carrying that User's Role there. */
data class Member(
    val userId: UUID,
    val role: Role,
)
