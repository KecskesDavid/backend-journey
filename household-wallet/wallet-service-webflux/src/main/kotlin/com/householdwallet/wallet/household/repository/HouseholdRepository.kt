package com.householdwallet.wallet.household.repository

import com.householdwallet.wallet.household.entity.Household
import kotlinx.coroutines.flow.Flow
import java.util.UUID

// The service depends on this interface, so a database can replace the in-memory store
// by registering a different implementation, without touching the service.
// On WebFlux that database driver must be non-blocking too (R2DBC, not JDBC/JPA), and these signatures
// are the ones Spring Data's coroutine repositories use: suspend for one result, Flow for many.
interface HouseholdRepository {
    suspend fun save(household: Household): Household
    suspend fun findById(id: UUID): Household?

    /** The Households where [userId] is a Member, oldest first. */
    fun findAllByMemberUserId(userId: UUID): Flow<Household>
}
