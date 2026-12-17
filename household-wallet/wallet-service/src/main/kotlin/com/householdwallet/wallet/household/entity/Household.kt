package com.householdwallet.wallet.household.entity

import com.householdwallet.wallet.common.newId
import com.householdwallet.wallet.household.exception.DuplicateMemberException
import java.time.Instant
import java.util.UUID

/** A group that jointly owns Accounts. Every Household always has at least one Owner. */
data class Household(
    val id: UUID,
    val name: String,
    val members: List<Member>,
    val createdAt: Instant,
) {
    // The entity guards its own rules, so no caller (service, mapper, test) can build a Household that breaks them.
    init {
        // Can't come from the API (the creator is always added as Owner), so breaking it is a bug: plain require.
        require(members.any { it.role == Role.OWNER }) { "A Household needs at least one Owner" }

        // Can come from the API, so it gets its own exception and becomes a 422.
        val duplicate = members.groupBy { it.userId }.entries.firstOrNull { it.value.size > 1 }
        if (duplicate != null) throw DuplicateMemberException(duplicate.key)
    }

    companion object {
        /** The creator becomes the first Owner; [otherMembers] join with the Roles given. */
        fun create(name: String, ownerUserId: UUID, otherMembers: List<Member>, createdAt: Instant) = Household(
            id = newId(),
            name = name,
            members = listOf(Member(userId = ownerUserId, role = Role.OWNER)) + otherMembers,
            createdAt = createdAt,
        )
    }
}
