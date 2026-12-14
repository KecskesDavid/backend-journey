package com.householdwallet.wallet.household.repository

import com.householdwallet.wallet.household.entity.Household
import java.util.UUID

// The service depends on this interface, so Phase 3 can swap the in-memory store for Postgres
// by registering a different implementation, without touching the service.
interface HouseholdRepository {
    fun save(household: Household): Household
    fun findById(id: UUID): Household?
    fun existsById(id: UUID): Boolean

    /** The Households where [userId] is a Member, oldest first. */
    fun findAllByMemberUserId(userId: UUID): List<Household>
}
