package com.householdwallet.identity.user.entity

import java.time.Instant
import java.util.UUID

/** A person's login identity. One User can be a Member of many Households. */
data class User(
    val id: UUID,
    val email: String,
    val displayName: String,
    val createdAt: Instant,
) {
    companion object {
        /** The server generates the id. Emails are stored lowercased, so "Ann@x.com" and "ann@x.com" are one User. */
        fun create(email: String, displayName: String, createdAt: Instant) = User(
            id = UUID.randomUUID(),
            email = email.trim().lowercase(),
            displayName = displayName.trim(),
            createdAt = createdAt,
        )
    }
}
