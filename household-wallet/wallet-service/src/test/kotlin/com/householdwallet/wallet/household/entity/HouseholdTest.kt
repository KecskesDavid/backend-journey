package com.householdwallet.wallet.household.entity

import com.householdwallet.wallet.household.exception.DuplicateMemberException
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// A plain unit test: no Spring context, so it runs in milliseconds. The entity guards its own rules,
// so they can be checked here without going through HTTP.
class HouseholdTest {

    private val createdAt = Instant.parse("2026-12-10T10:00:00Z")

    @Test
    fun `the creator becomes the first Owner`() {
        val creator = UUID.randomUUID()

        val household = Household.create("Home", creator, otherMembers = emptyList(), createdAt)

        assertEquals(listOf(Member(creator, Role.OWNER)), household.members)
    }

    @Test
    fun `a User listed twice is rejected`() {
        val creator = UUID.randomUUID()

        assertFailsWith<DuplicateMemberException> {
            Household.create("Home", creator, otherMembers = listOf(Member(creator, Role.ADULT)), createdAt)
        }
    }
}
