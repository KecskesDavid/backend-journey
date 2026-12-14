package com.householdwallet.wallet.household.repository

import com.householdwallet.wallet.household.entity.Household
import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class InMemoryHouseholdRepository : HouseholdRepository {

    // A singleton shared by every request thread at once, so the map must be thread-safe.
    private val households = ConcurrentHashMap<UUID, Household>()

    override fun save(household: Household): Household {
        households[household.id] = household
        return household
    }

    override fun findById(id: UUID): Household? = households[id]

    override fun existsById(id: UUID): Boolean = households.containsKey(id)

    // Scans every Household: fine in memory, but a database will need an index on the member's user id (Phase 2).
    override fun findAllByMemberUserId(userId: UUID): List<Household> =
        households.values
            .filter { household -> household.members.any { it.userId == userId } }
            .sortedBy { it.createdAt }
}
