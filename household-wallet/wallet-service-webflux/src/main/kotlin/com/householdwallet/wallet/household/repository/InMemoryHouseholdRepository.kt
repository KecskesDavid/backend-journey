package com.householdwallet.wallet.household.repository

import com.householdwallet.wallet.household.entity.Household
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class InMemoryHouseholdRepository : HouseholdRepository {

    // A singleton used by requests running in parallel on several event-loop threads, so the map must be thread-safe.
    private val households = ConcurrentHashMap<UUID, Household>()

    // A map never makes the caller wait, so these never actually suspend: they are suspend to match the interface.
    override suspend fun save(household: Household): Household {
        households[household.id] = household
        return household
    }

    override suspend fun findById(id: UUID): Household? = households[id]

    // Scans every Household: fine in memory, but a database will need an index on the member's user id (Phase 2).
    override fun findAllByMemberUserId(userId: UUID): Flow<Household> =
        households.values
            .filter { household -> household.members.any { it.userId == userId } }
            .sortedBy { it.createdAt }
            .asFlow()
}
